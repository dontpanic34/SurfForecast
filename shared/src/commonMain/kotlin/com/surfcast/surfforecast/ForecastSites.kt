package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt

/** Un modèle de vent qu'un site utilise seul. [apiParam] : son nom chez Open-Meteo. */
enum class WindSource(val label: String, val apiParam: String) {
    GFS("GFS", "gfs_seamless"),
    /** L'IFS à sa maille d'origine ; les autres écrans lisent la version à 25 km (`ecmwf_ifs025`). */
    ECMWF_9KM("ECMWF 9 km", "ecmwf_ifs"),
    AROME("AROME", "meteofrance_arome_france"),
    ARPEGE("ARPEGE", "meteofrance_arpege_europe")
}

/**
 * Réglage « Modèle » : le site que le surfeur consulte d'habitude, et les modèles que ce site affiche par défaut
 * (`docs/MODELES_PAR_SITE.md`). [waves] et [winds] se suivent dans l'ordre : le premier qui couvre l'heure l'emporte, et Auto
 * termine la semaine. [swellText], [windText] et [note] : l'encart du bas de la page. [mapWaves] et [mapWind] : le fichier de la
 * carte « Où surfer » le plus proche.
 */
enum class ForecastSite(
    val label: String,
    val swellText: String,
    val windText: String,
    val note: String,
    /** Sous le nom, dans la liste : comment ce site calcule sa prévision (deux lignes au plus). Seulement ce qui est établi, ou dit comme tel. */
    val how: String,
    val waves: List<WaveModel>,
    val winds: List<WindSource>,
    val mapWaves: String = "GFS",
    val mapWind: String = "GFS"
) {
    SURFLINE(
        "Surfline", "GFS Wave", "GFS", "Surfline garde son modèle privé : l'appli prend le plus ressemblant.",
        "Son modèle privé, LOTUS, parti de WaveWatch III, et l'avis de ses prévisionnistes.",
        listOf(WaveModel.GFS_WAVE), listOf(WindSource.GFS)
    ),
    // La moyenne GEFS n'est lue que dans le fichier commun (voir [GefsFile]) : tant qu'il n'est pas en service, l'encart le dit.
    SURF_FORECAST(
        "Surf-Forecast", if (GefsFile.ACTIVE) "GEFS" else "GFS Wave 25 km", "GFS",
        if (GefsFile.ACTIVE) "La moyenne de 31 calculs américains."
        else "Surf-Forecast prend la moyenne GEFS, pas encore disponible ici : l'appli lit GFS Wave, de la même famille.",
        "Sans doute la moyenne de 31 calculs américains (GEFS) : ce n'est pas confirmé.",
        if (GefsFile.ACTIVE) listOf(WaveModel.GEFS_WAVE, WaveModel.GFS_WAVE_25) else listOf(WaveModel.GFS_WAVE_25), listOf(WindSource.GFS)
    ),
    // Previmer a fermé en 2016. Sa suite, MARC (Ifremer), est en panne au 1er janvier 2027 (`docs/MODELES_PAR_SITE.md`) ; à l'afficher :
    // « MARC (Ifremer), ex-Previmer ». Elle se branche ici : un [WaveModel] de plus, devant GFS_WAVE, lu dans `SurfRepository.fetchSiteWave`.
    YADUSURF(
        "Yadusurf", "GFS Wave (WaveWatch III)", "AROME, ARPEGE puis GFS",
        "Son modèle français, MARC (Ifremer), ex-Previmer, est en panne : Yadusurf affiche l'américain, l'appli aussi.",
        "D'après sa notice : houle d'un modèle français puis américain, vent de trois modèles.",
        listOf(WaveModel.GFS_WAVE), listOf(WindSource.AROME, WindSource.ARPEGE, WindSource.GFS)
    ),
    WINDGURU(
        "Windguru", "GFS Wave 16 km", "GFS 13 km", "",
        "Le modèle américain seul, houle et vent : c'est son premier tableau.",
        listOf(WaveModel.GFS_WAVE), listOf(WindSource.GFS)
    ),
    WINDY(
        "Windy", "ECMWF WAM", "ECMWF 9 km", "Ceux de sa carte. Sa fiche d'un point (meteoblue) n'est pas disponible.",
        "Sa carte montre le modèle européen seul, houle et vent.",
        listOf(WaveModel.ECMWF_WAM), listOf(WindSource.ECMWF_9KM), mapWaves = "ECMWF", mapWind = "ECMWF"
    ),
    ALLOSURF(
        "Allosurf", "WaveWatch III 27 km", "GFS", "",
        "Le modèle américain seul, houle et vent, en plus grosses mailles.",
        listOf(WaveModel.GFS_WAVE_25), listOf(WindSource.GFS)
    ),
    SURF_REPORT(
        "Surf-report", "GFS Wave", "GFS", "D'après ses cartes : la source des fiches de spot n'est pas écrite.",
        "Ses cartes montrent le modèle américain. Pour ses fiches de spot, il ne dit rien.",
        listOf(WaveModel.GFS_WAVE), listOf(WindSource.GFS)
    ),
    LACANAU_SURF_INFO(
        "Lacanau Surf Info", "GFS Wave 16 km", "GFS 13 km", "",
        "Le tableau de Windguru, et un bulletin écrit par une personne.",
        listOf(WaveModel.GFS_WAVE), listOf(WindSource.GFS)
    )
}

/** La mer d'une heure selon un modèle. [windSea] null : ce modèle ne sépare pas le clapot, on garde celui d'Auto. */
internal class SiteSea(val swell: OffshoreSwell, val sea: SeaState?, val windSea: OffshoreSwell?, val secondary: OffshoreSwell)

/** Durée du passage d'un modèle au suivant : la houle change lentement, le vent plus vite. */
internal const val WAVE_FADE_HOURS = 12
internal const val WIND_FADE_HOURS = 6

/**
 * Un modèle dans la suite d'un site. [until] : première heure où il ne sert plus, même s'il a des valeurs (AROME : deux jours) ;
 * une liste courte doit le savoir pour donner les mêmes chiffres que la page du spot.
 */
internal class Stage<T>(val at: Map<LocalDateTime, T>, val until: LocalDateTime? = null) {
    fun covers(t: LocalDateTime) = t in at && (until == null || t < until)
}

/**
 * La suite des modèles d'un site, heure par heure : le premier qui couvre l'heure, puis le suivant, puis [auto]. Près d'un bord
 * (fin du modèle, trou), on glisse vers le suivant sur [fadeHours] heures : pas de saut, et jamais d'heure vide.
 */
internal fun <T> chainStages(times: List<LocalDateTime>, stages: List<Stage<T>>, auto: (Int) -> T, fadeHours: Int, mix: (T, T, Double) -> T): List<T> {
    fun missing(stage: Stage<T>, n: Int, step: Int): Boolean {
        val m = n + step
        if (m in times.indices) return !stage.covers(times[m])
        if (m < 0 || stage.until == null) return false
        return times[n].toInstant(TimeZone.UTC).plus(step, DateTimeUnit.HOUR).toLocalDateTime(TimeZone.UTC) >= stage.until
    }
    fun value(k: Int, n: Int): T {
        val stage = stages.getOrNull(k) ?: return auto(n)
        if (!stage.covers(times[n])) return value(k + 1, n)
        val own = stage.at.getValue(times[n])
        val edge = (1..fadeHours).firstOrNull { missing(stage, n, it) || missing(stage, n, -it) } ?: return own
        return mix(own, value(k + 1, n), 1.0 - edge / (fadeHours + 1.0))
    }
    return times.indices.map { value(0, it) }
}

private fun mixSea(a: SiteSea, b: SiteSea, share: Double): SiteSea {
    fun asSwell(s: SeaState) = OffshoreSwell(s.height, s.meanPeriod, s.direction)
    val sea = if (a.sea == null || b.sea == null) a.sea ?: b.sea
    else blendWithTotalSea(asSwell(a.sea), asSwell(b.sea), share).let { SeaState(it.height, it.period, it.direction) }
    return SiteSea(
        blendWithTotalSea(a.swell, b.swell, share), sea,
        if (a.windSea == null || b.windSea == null) a.windSea ?: b.windSea else mixTrain(a.windSea, b.windSea, share),
        mixTrain(a.secondary, b.secondary, share)
    )
}

/** Un train qui n'existe que d'un côté garde sa période et sa direction ; seule sa hauteur fond. */
private fun mixTrain(a: OffshoreSwell, b: OffshoreSwell, share: Double): OffshoreSwell = when {
    b.height <= 0.0 -> a.copy(height = a.height * (1 - share))
    a.height <= 0.0 -> b.copy(height = b.height * share)
    else -> blendWithTotalSea(a, b, share)
}

private fun mixWind(a: WindVoiceIn, b: WindVoiceIn, share: Double): WindVoiceIn {
    val speed = blendWithTotalSea(OffshoreSwell(a.speed, a.gust, a.dir.toFloat()), OffshoreSwell(b.speed, b.gust, b.dir.toFloat()), share)
    return WindVoiceIn(if (share < 0.5) a.label else b.label, speed.height, speed.direction.toDouble(), speed.period)
}

/**
 * Les heures d'Auto ([hours]), avec la houle et le vent des modèles du site. Le reste (ciel, température, ce que dit chaque modèle)
 * ne change pas. Le même calcul sert à la page du spot, au widget, aux listes et à la carte : ils donnent le même chiffre.
 */
internal fun withSiteModels(hours: List<HourlyUiModel>, waves: List<Stage<SiteSea>>, winds: List<Stage<WindVoiceIn>>): List<HourlyUiModel> {
    val times = hours.map { it.rawTime }
    val seas = chainStages(times, waves, { n ->
        val h = hours[n]
        SiteSea(
            OffshoreSwell(h.waveHeight, h.wavePeriod, h.waveDirection), h.sea,
            OffshoreSwell(h.windWaveHeight, h.windWavePeriod, h.windWaveDirection),
            OffshoreSwell(h.secondaryHeight, h.secondaryPeriod, h.secondaryDirection)
        )
    }, WAVE_FADE_HOURS, ::mixSea)
    val airs = chainStages(times, winds, { n ->
        val h = hours[n]
        val from = SurfUnitsHelper.cardinalToDegrees(h.windDirectionStr).toDouble()
        WindVoiceIn(h.windSource, h.windSpeedKmh.toDouble(), from, h.windGustKmh.toDouble())
    }, WIND_FADE_HOURS, ::mixWind)
    return hours.mapIndexed { n, h ->
        val s = seas[n]
        val w = airs[n]
        val sea = if (waves.none { it.covers(h.rawTime) }) h else h.copy(
            waveHeight = s.swell.height, wavePeriod = s.swell.period, waveDirection = s.swell.direction, sea = s.sea,
            windWaveHeight = s.windSea?.height ?: h.windWaveHeight, windWavePeriod = s.windSea?.period ?: h.windWavePeriod,
            windWaveDirection = s.windSea?.direction ?: h.windWaveDirection,
            secondaryHeight = s.secondary.height, secondaryPeriod = s.secondary.period, secondaryDirection = s.secondary.direction,
            energyKj = calculateWaveEnergyReal(s.swell.height, s.swell.period),
            // Un seul modèle affiché : plus de fourchette de périodes à la place du chiffre.
            periodMin = 0.0, periodMax = 0.0
        )
        if (winds.none { it.covers(h.rawTime) }) sea else sea.copy(
            windSpeedKmh = w.speed.roundToInt(), windGustKmh = maxOf(w.gust, w.speed).roundToInt(),
            windDirectionStr = getCardinalDirection(w.dir), windSource = w.label, windMinKmh = 0, windMaxKmh = 0
        )
    }
}

/** Les points de [SEA_POINTS], par nom de spot : celui à 16 km, puis celui à 25 km. */
private val seaPointsBySpot: Map<String, List<Pair<Double, Double>?>> by lazy {
    SEA_POINTS.trim().lines().associate { line ->
        val fields = line.split(';')
        fields[0] to fields.drop(1).map { p -> p.takeIf { it.isNotEmpty() }?.split(',')?.let { it[0].toDouble() to it[1].toDouble() } }
    }
}

/** Distance (km) jusqu'à laquelle un pic ajouté sur le téléphone suit le spot voisin du catalogue. */
private const val SEA_POINT_KM = 6.0

/** Où lire [model] pour ce spot quand sa case est sur la terre, ou à moitié ; null : le spot lui-même convient. */
internal fun seaPointFor(model: WaveModel, lat: Double, lon: Double): Pair<Double, Double>? {
    val column = when (model) {
        WaveModel.GFS_WAVE -> 0
        WaveModel.GFS_WAVE_25, WaveModel.GEFS_WAVE -> 1
        else -> return null
    }
    val spot = SurfDatabase.getAllSpots().minByOrNull { distanceKm(lat, lon, it.latitude, it.longitude) } ?: return null
    if (distanceKm(lat, lon, spot.latitude, spot.longitude) > SEA_POINT_KM) return null
    return seaPointsBySpot[spot.name]?.getOrNull(column)
}
