package com.surfcast.surfforecast

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt

@Serializable
data class MareeSite(
    @SerialName("site_id") val siteId: String,
    @SerialName("site_name") val siteName: String = "",
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class MareeSitesResponse(val sites: List<MareeSite>? = null)

@Serializable
data class MareeExtremum(
    val type: String,
    val time: String,
    val height: Double = 0.0,
    val coef: Int? = null
)

@Serializable
data class MareeDayData(val date: String, val extrema: List<MareeExtremum>? = null)

@Serializable
data class MareeExtremaResponse(
    @SerialName("site_id") val siteId: String? = null,
    val data: List<MareeDayData>? = null
)

/**
 * Portage multiplateforme de SurfRepository (app/) : même fusion court terme / long terme,
 * mêmes replis, mêmes calculs. HttpURLConnection + org.json (JVM) remplacés par Ktor +
 * kotlinx.serialization ; le JSON reste lu "à la main" pour garder à l'identique les
 * replis sur clés suffixées par modèle et valeurs nulles.
 */
private const val AROME_HD_MODEL = "meteofrance_arome_france_hd"
private const val GFS_MODEL = "gfs_seamless"

/** Les modèles de vagues demandés en Auto : les trois du consensus, puis les deux seulement montrés. */
private val CONSENSUS_BLOCKS = listOf(WaveModel.MFWAM, WaveModel.ECMWF_WAM, WaveModel.GFS_WAVE, WaveModel.DWD_EWAM, WaveModel.DWD_GWAM)

/** Les cinq modèles de vent de l'écran principal, pour les relevés de la carte et de « Où surfer ? ». */
private val SCAN_WIND_MODELS = listOf(
    "ECMWF" to WeatherModel.ECMWF_IFS.apiParam, "GFS" to GFS_MODEL, "AROME HD" to AROME_HD_MODEL,
    "AROME" to WeatherModel.AROME.apiParam, "ARPEGE" to WeatherModel.ARPEGE.apiParam
)

/** Relais Cloudflare des marées (functions/api/maree) : jeton côté serveur + cache. Repli : appel direct. */
const val MAREE_RELAY_BASE = "https://surflog.fr/api/maree"

/** Source du vent quand aucun modèle n'a de valeur pour cette heure (vent affiché : 0). */
const val WIND_SOURCE_MISSING = "manquant"

/** Rapport approximatif période de pic / période moyenne d'une houle (spectre type). */
internal const val MEAN_TO_PEAK_PERIOD = 1.2

/** Ce qu'un relevé demande à chaque modèle de vagues. */
private const val SCAN_WAVE_VARIABLES = "wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_peak_period,swell_wave_direction," +
    "wave_peak_period,wind_wave_height,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction"

/** Nombre de points par appel Open-Meteo pour « Où surfer ? ». */
private const val SCAN_BATCH = 25

/** Modèle de vagues dont on affiche la période (même source que Windguru, Windy, Surf-Forecast). */
private const val REFERENCE_WAVE_MODEL = "ncep_gfswave016"

class SurfRepository(
    private val httpClient: HttpClient,
    // Cache hors réseau (navigateur) : la dernière réponse de chaque appel sert de repli quand le réseau
    // ou l'API tombe. null = pas de cache (tests, Android qui a le sien).
    private val cache: KeyValueStore? = null,
    // Relais Cloudflare des marées (ex. https://surflog.fr/api/maree) : garde le jeton côté serveur et met
    // les réponses en cache. null = appel direct à api-maree.fr.
    private val mareeRelayBase: String? = MAREE_RELAY_BASE
) {

    constructor() : this(defaultHttpClient())

    /** Date (ms) de la plus ancienne réponse servie depuis le cache depuis le dernier [resetStale] ; null = tout est frais. */
    var staleSinceMillis: Long? = null
        private set

    fun resetStale() {
        staleSinceMillis = null
    }

    private fun cacheKey(url: String) = "hc_" + url.hashCode().toUInt().toString(16)

    private fun markStale(savedAt: Long) {
        val current = staleSinceMillis
        if (current == null || savedAt < current) staleSinceMillis = savedAt
    }

    private fun readCached(url: String): Pair<Long, String>? {
        val raw = cache?.getString(cacheKey(url), null) ?: return null
        val sep = raw.indexOf('\n')
        if (sep <= 0) return null
        val savedAt = raw.substring(0, sep).toLongOrNull() ?: return null
        return savedAt to raw.substring(sep + 1)
    }

    @OptIn(ExperimentalTime::class)
    private fun writeCached(url: String, text: String) {
        val store = cache ?: return
        if (text.length > 400_000) return
        try {
            val key = cacheKey(url)
            val index = (store.getString("hc_index", "") ?: "").split(',').filter { it.isNotEmpty() && it != key }.toMutableList()
            index.add(key)
            // 20 réponses au plus (quelques spots) : le stockage du navigateur est limité (~5 Mo).
            while (index.size > 20) store.remove(index.removeAt(0))
            store.putString(key, "${Clock.System.now().toEpochMilliseconds()}\n$text")
            store.putString("hc_index", index.joinToString(","))
        } catch (e: Exception) {
            // Stockage plein ou refusé : le cache est un confort, pas une obligation.
        }
    }

    /** Texte d'une réponse : réseau d'abord, sinon dernière réponse en cache (marquée périmée). */
    private suspend fun getTextWithFallback(url: String, essential: Boolean = true, fetch: suspend () -> String): String {
        return try {
            val text = fetch()
            writeCached(url, text)
            text
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = readCached(url) ?: throw e
            // Seules les réponses qui portent la prévision (houle, météo) déclenchent « Pas de réseau » ; UV, température de l'eau,
            // vents annexes… se rabattent sur leur copie sans rien afficher.
            if (essential) markStale(cached.first)
            cached.second
        }
    }

    /** Envoie les statistiques anonymes (niveau, version) au relais surflog.fr/api/stats ; true si bien reçu. */
    suspend fun postStats(json: String): Boolean {
        val response = httpClient.post("https://surflog.fr/api/stats/report") {
            contentType(ContentType.Application.Json)
            setBody(json)
        }
        return response.status.value in 200..299
    }

    private suspend fun httpGet(url: String, essential: Boolean = false): JsonObject {
        val text = getTextWithFallback(url, essential) {
            // Open-Meteo répond parfois « trop de requêtes » (429) ou une erreur passagère (5xx) : on réessaie une fois avant de se rabattre sur la copie.
            var attempt = 0
            while (true) {
                attempt++
                try {
                    val response = httpClient.get(url)
                    val body = response.bodyAsText()
                    val code = response.status.value
                    if (code in 200..299) return@getTextWithFallback body
                    if (attempt < 2 && (code == 429 || code >= 500)) { delay(700); continue }
                    val reason = runCatching {
                        Json.parseToJsonElement(body).jsonObject["reason"]?.jsonPrimitive?.contentOrNull
                    }.getOrNull() ?: body
                    throw IllegalStateException("API Open-Meteo ($code): $reason")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IllegalStateException) {
                    throw e
                } catch (e: Throwable) {
                    if (attempt < 2) { delay(700); continue }
                    throw e
                }
            }
            @Suppress("UNREACHABLE_CODE") ""
        }
        return Json.parseToJsonElement(text).jsonObject
    }

    private class RawMarineHourly(
        val times: List<LocalDateTime>,
        val waveHeights: List<Double>,
        val wavePeriods: List<Double>,
        val waveDirections: List<Float>,
        // Mer de vent : 0 est une valeur légitime (pas de clapot), pas de repli sur le total.
        val windWaveHeights: List<Double>,
        val windWavePeriods: List<Double>,
        val windWaveDirections: List<Float>,
        // Houle secondaire (Open-Meteo secondary_swell_wave_*) : 0 = pas de seconde houle.
        val secHeights: List<Double> = emptyList(),
        val secPeriods: List<Double> = emptyList(),
        val secDirections: List<Float> = emptyList(),
        // Désaccord des modèles par heure (consensus) : (max - min) / moyenne des hauteurs ; vide hors consensus.
        val spreads: List<Double> = emptyList(),
        // Période la plus courte et la plus longue entre les modèles (consensus) ; vide hors consensus.
        val periodMins: List<Double> = emptyList(),
        val periodMaxs: List<Double> = emptyList(),
        // Ce que dit chaque modèle pour chaque heure (consensus) ; vide hors consensus.
        val voices: List<List<ModelVoice>> = emptyList(),
        // La mer totale (hauteur, période moyenne, direction) par heure, pour la taille au bord.
        val sea: List<SeaState?> = emptyList(),
        // Part de mer totale déjà mise dans la hauteur (voir [totalSeaShare]) : 0 = houle seule.
        val totalShares: List<Double> = emptyList(),
        // « wave_period » tel que reçu : la période de référence quand le modèle est choisi à la main.
        val rawPeriods: List<Double> = emptyList()
    ) {
        /** Décalage (s) entre l'heure du spot et l'heure universelle, quand la réponse le donne. */
        var utcOffsetS: Int = 0

        /** Les heures où ce modèle voit des vagues, pour les sites qui l'affichent seul. */
        fun siteSeas(model: WaveModel): Map<LocalDateTime, SiteSea> {
            // ECMWF ne donne que la mer totale : ni clapot, ni houle secondaire.
            val split = model != WaveModel.ECMWF_WAM
            return buildMap {
                for (i in times.indices) {
                    if (waveHeights[i] <= 0.0 || wavePeriods[i] <= 0.0) continue
                    put(times[i], SiteSea(
                        OffshoreSwell(waveHeights[i], wavePeriods[i], waveDirections[i]), sea[i],
                        if (split) OffshoreSwell(windWaveHeights[i], windWavePeriods[i], windWaveDirections[i]) else null,
                        OffshoreSwell(secHeights[i], secPeriods[i], secDirections[i])
                    ))
                }
            }
        }
    }

    private class RawWeatherHourly(
        val times: List<LocalDateTime>,
        val temperatures: List<Double>,
        val weatherCodes: List<Int>,
        val windSpeeds: List<Double>,
        val windDirections: List<Double>,
        val windGusts: List<Double>,
        val cloudCovers: List<Int>,
        val apparentTemperatures: List<Double>,
        val sunriseByDate: Map<LocalDate, LocalTime>,
        val sunsetByDate: Map<LocalDate, LocalTime>,
        val uvIndexes: List<Double> = emptyList(),
        val precipitations: List<Double> = emptyList()
    )

    private suspend fun fetchMarineBlock(lat: Double, lon: Double, waveModel: WaveModel, days: Int, essential: Boolean = true): RawMarineHourly {
        // Près de la terre, GFS Wave se lit un peu au large (voir [seaPointFor]).
        val (seaLat, seaLon) = seaPointFor(waveModel, lat, lon) ?: (lat to lon)
        val url = "https://marine-api.open-meteo.com/v1/marine?" +
            "latitude=$seaLat&longitude=$seaLon" +
            "&hourly=wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_direction,swell_wave_peak_period,wave_peak_period,wind_wave_height,wind_wave_direction,wind_wave_peak_period,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction" +
            "&models=${waveModel.apiParam}" +
            "&forecast_days=$days" +
            "&timezone=auto"

        val root = httpGet(url, essential)
        return parseMarine(root.getValue("hourly").jsonObject, waveModel).also { it.utcOffsetS = root.utcOffset() }
    }

    /**
     * Le bloc « hourly » d'un modèle de vagues. [suffix] : quand un même appel demande plusieurs modèles, Open-Meteo ajoute
     * « _modèle » à chaque nom de variable.
     */
    private fun parseMarine(hourly: JsonObject, waveModel: WaveModel, suffix: String = ""): RawMarineHourly {
        fun column(name: String) = hourly.optArray(name + suffix)
        val timeArr = hourly.getValue("time").jsonArray
        val meanToPeak = if (waveModel.givesPeakPeriods) 1.0 else MEAN_TO_PEAK_PERIOD

        val swellHArr = column("swell_wave_height")
        val swellPArr = column("swell_wave_period")
        val swellPeakArr = column("swell_wave_peak_period")
        val totalPeakArr = column("wave_peak_period")
        val windPeakArr = column("wind_wave_peak_period")
        val windMeanPArr = column("wind_wave_period")
        val swellDArr = column("swell_wave_direction")
        val windWaveHArr = column("wind_wave_height")
        val windWaveDArr = column("wind_wave_direction")
        val waveHeightArr = hourly.getValue("wave_height$suffix").jsonArray
        val wavePeriodArr = hourly.getValue("wave_period$suffix").jsonArray
        val waveDirArr = hourly.getValue("wave_direction$suffix").jsonArray

        val times = mutableListOf<LocalDateTime>()
        val waveHeights = mutableListOf<Double>()
        val wavePeriods = mutableListOf<Double>()
        val waveDirs = mutableListOf<Float>()
        val windWaveHeights = mutableListOf<Double>()
        val windWavePeriods = mutableListOf<Double>()
        val windWaveDirs = mutableListOf<Float>()
        val secHArr = column("secondary_swell_wave_height")
        val secPArr = column("secondary_swell_wave_period")
        val secDArr = column("secondary_swell_wave_direction")
        val secHeights = mutableListOf<Double>()
        val secPeriods = mutableListOf<Double>()
        val secDirs = mutableListOf<Float>()
        val sea = mutableListOf<SeaState?>()
        val totalShares = mutableListOf<Double>()

        for (i in timeArr.indices) {
            // Moyenne comme celle de la houle principale : même conversion en période de pic.
            secPeriods.add((secPArr.doubleAt(i) ?: 0.0) * meanToPeak)
            secDirs.add(secDArr.doubleAt(i)?.toFloat() ?: 0f)
            times.add(LocalDateTime.parse(timeArr[i].jsonPrimitive.content))

            val swellH = swellHArr.doubleAt(i) ?: Double.NaN
            val swellP = swellPArr.doubleAt(i) ?: Double.NaN
            val swellPeak = swellPeakArr.doubleAt(i) ?: Double.NaN
            val windPeak = windPeakArr.doubleAt(i) ?: Double.NaN
            val swellD = swellDArr.doubleAt(i)?.toFloat() ?: Float.NaN

            val totalH = waveHeightArr.doubleAt(i) ?: 0.0
            val totalP = wavePeriodArr.doubleAt(i) ?: 0.0
            val totalD = waveDirArr.doubleAt(i)?.toFloat() ?: 0f

            val finalH = if (!swellH.isNaN() && swellH > 0.0) swellH else totalH
            // Période de PIC, comme l'affichent Windy, Windguru, Surfline et Surf-Forecast : la plus longue des
            // périodes de pic disponibles (houle, ou total des vagues). Jamais la période de la mer de vent
            // (clapot, 4-8 s) : associée à la hauteur de houle, elle ne correspondrait à rien.
            // Si le modèle (ECMWF) ne donne que des périodes MOYENNES, plus courtes d'environ 20 %,
            // on les convertit en période de pic : sinon l'appli afficherait 6 s là où tout le monde lit 10.
            val totalPeak = totalPeakArr.doubleAt(i) ?: Double.NaN
            val finalP = when {
                // Cas habituel (MFWAM) : la période de pic de la houle, comme avant.
                !swellPeak.isNaN() && swellPeak > 0.0 -> swellPeak
                !totalPeak.isNaN() && totalPeak > 0.0 -> maxOf(totalPeak, if (!swellP.isNaN()) swellP else 0.0)
                // GFS Wave donne déjà des périodes de pic : aucune conversion.
                !swellP.isNaN() && swellP > 0.0 -> swellP * meanToPeak
                else -> totalP * meanToPeak
            }
            // GFS Wave écrit 0 m, 0 s et 0° quand il ne voit pas de houle : ce 0° n'est pas un plein nord.
            val noSwell = swellH == 0.0 && swellP == 0.0
            val finalD = if (!swellD.isNaN() && !noSwell) swellD else totalD

            // GFS Wave donne une période de pic là où les autres donnent la moyenne.
            val meanP = if (waveModel.givesPeakPeriods) totalP / MEAN_TO_PEAK_PERIOD else totalP
            sea.add(if (totalH > 0.0 && meanP > 0.0) SeaState(totalH, meanP, totalD) else null)
            // Tempête : la houle seule s'effondre, on montre la mer totale (voir [totalSeaShare]).
            val windMeanP = windMeanPArr.doubleAt(i) ?: Double.NaN
            val share = if (totalP > 0.0) totalSeaShare(
                swellH, totalH, windWaveHArr.doubleAt(i) ?: 0.0,
                if (waveModel.givesPeakPeriods) windMeanP / MEAN_TO_PEAK_PERIOD else windMeanP
            ) else 0.0
            val totalPeriod = if (!totalPeak.isNaN() && totalPeak > 0.0) totalPeak else totalP * meanToPeak
            val offshore = blendWithTotalSea(OffshoreSwell(finalH, finalP, finalD), OffshoreSwell(totalH, totalPeriod, totalD), share)
            totalShares.add(share)
            waveHeights.add(offshore.height)
            wavePeriods.add(offshore.period)
            waveDirs.add(offshore.direction)
            // La houle secondaire est déjà dans la mer totale : on ne la compte pas deux fois.
            secHeights.add((secHArr.doubleAt(i) ?: 0.0) * (1.0 - share))

            windWaveHeights.add(windWaveHArr.doubleAt(i) ?: 0.0)
            // Période du clapot : pic, sinon moyenne, sinon 0 = inconnue (affichée "—").
            windWavePeriods.add(
                when {
                    !windPeak.isNaN() && windPeak > 0.0 -> windPeak
                    !windMeanP.isNaN() && windMeanP > 0.0 -> windMeanP
                    else -> 0.0
                }
            )
            windWaveDirs.add(windWaveDArr.doubleAt(i)?.toFloat() ?: 0f)
        }

        return RawMarineHourly(times, waveHeights, wavePeriods, waveDirs, windWaveHeights, windWavePeriods, windWaveDirs, secHeights, secPeriods, secDirs, sea = sea, totalShares = totalShares,
            rawPeriods = timeArr.indices.map { wavePeriodArr.doubleAt(it) ?: 0.0 })
    }

    /**
     * Les valeurs de chaque modèle pour un même moment (14 h aujourd'hui, demain et J+3), pour les montrer sous le choix
     * manuel des sources : on voit ce que chaque modèle annonce avant de le choisir. Un modèle qui échoue ou qui ne
     * couvre pas l'échéance est simplement absent.
     */
    suspend fun fetchModelPreview(latitude: Double, longitude: Double, today: LocalDate): ModelPreview = coroutineScope {
        val waveJobs = listOf("MF-WAM" to WaveModel.MFWAM, "ECMWF Wave" to WaveModel.ECMWF_WAM, "GFS Wave" to WaveModel.GFS_WAVE).map { (label, m) ->
            async { label to runCatching { fetchMarineBlock(latitude, longitude, m, 4, essential = false) }.getOrNull() }
        }
        val windJobs = listOf("AROME" to WeatherModel.AROME, "ARPEGE" to WeatherModel.ARPEGE, "ECMWF" to WeatherModel.ECMWF_IFS, "GFS" to WeatherModel.GFS).map { (label, m) ->
            async { label to runCatching { fetchWeatherBlock(latitude, longitude, m, 4, essential = false) }.getOrNull() }
        }
        val waves = HashMap<String, Map<Int, PreviewWave>>()
        waveJobs.forEach { j ->
            val (label, b) = j.await()
            if (b != null) {
                val byDay = HashMap<Int, PreviewWave>()
                for (d in 0..3) {
                    val i = b.times.indexOfFirst { it.date == today.plus(d, DateTimeUnit.DAY) && it.hour == 14 }
                    val h = b.waveHeights.getOrNull(i)
                    if (i >= 0 && h != null && h > 0.0) byDay[d] = PreviewWave(h, b.wavePeriods.getOrNull(i) ?: 0.0, b.sea.getOrNull(i))
                }
                if (byDay.isNotEmpty()) waves[label] = byDay
            }
        }
        val winds = HashMap<String, Map<Int, PreviewWind>>()
        windJobs.forEach { j ->
            val (label, b) = j.await()
            if (b != null) {
                val byDay = HashMap<Int, PreviewWind>()
                for (d in 0..3) {
                    val i = b.times.indexOfFirst { it.date == today.plus(d, DateTimeUnit.DAY) && it.hour == 14 }
                    val v = b.windSpeeds.getOrNull(i)
                    if (i >= 0 && v != null && !v.isNaN()) {
                        byDay[d] = PreviewWind(
                            speedKmh = v.roundToInt(), directionDeg = (b.windDirections.getOrNull(i) ?: Double.NaN).takeIf { !it.isNaN() }?.roundToInt(),
                            temperature = b.temperatures.getOrNull(i)?.takeIf { !it.isNaN() }?.roundToInt(),
                            cloudCover = b.cloudCovers.getOrNull(i), rainMm = b.precipitations.getOrNull(i)?.takeIf { !it.isNaN() }
                        )
                    }
                }
                if (byDay.isNotEmpty()) winds[label] = byDay
            }
        }
        ModelPreview(waves, winds)
    }

    /**
     * Dernière mesure de la bouée de référence du point, lue par le relais surflog.fr/api/bouee (cache de 15 minutes).
     * Null sans bouée proche, sans réseau ou sans mesure : la carte n'affiche alors rien.
     */
    suspend fun fetchBuoyReading(latitude: Double, longitude: Double): BuoyReading? {
        val (buoy, km) = BuoyCatalog.referenceFor(latitude, longitude) ?: return null
        return try {
            val points = httpGet("https://surflog.fr/api/bouee/${buoy.code}")["points"]?.jsonArray ?: return null
            val last = points.mapNotNull { it as? JsonObject }.lastOrNull { it["hs"]?.jsonPrimitive?.doubleOrNull != null } ?: return null
            BuoyReading(
                buoy = buoy, distanceKm = km,
                significantHeight = last["hs"]!!.jsonPrimitive.double,
                maxHeight = last["hmax"]?.jsonPrimitive?.doubleOrNull,
                period = last["th"]?.jsonPrimitive?.doubleOrNull,
                direction = last["dir"]?.jsonPrimitive?.doubleOrNull?.roundToInt(),
                timeUtc = LocalDateTime.parse(last["t"]!!.jsonPrimitive.content)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {   // sur le web, un échec réseau est une kotlin.Error, pas une Exception
            null
        }
    }

    /**
     * Dernière mesure de la station Météo-France la plus proche qui mesure le vent, lue par le relais surflog.fr/api/obs
     * (cache de 10 minutes). Null sans station à moins de 35 km, sans réseau, ou si la mesure date de plus de 3 heures.
     */
    suspend fun fetchObservedNow(latitude: Double, longitude: Double): ObservedNow? {
        return try {
            val o = httpGet("https://surflog.fr/api/obs/near?lat=$latitude&lon=$longitude")
            val time = LocalDateTime.parse(o["time"]!!.jsonPrimitive.content.removeSuffix("Z"))
            val age = nowLocalDateTime().toInstant(TimeZone.currentSystemDefault()).let { it - time.toInstant(TimeZone.UTC) }.inWholeHours
            if (age >= OBSERVED_MAX_AGE_HOURS) return null
            val st = o["station"]!!.jsonObject
            ObservedNow(
                stationName = st["name"]!!.jsonPrimitive.content,
                distanceKm = st["km"]!!.jsonPrimitive.double,
                timeUtc = time,
                windKmh = o["windKmh"]!!.jsonPrimitive.int,
                gustKmh = o["gustKmh"]?.jsonPrimitive?.intOrNull,
                directionDeg = o["dirDeg"]?.jsonPrimitive?.intOrNull,
                rainMm = o["rainMm"]?.jsonPrimitive?.doubleOrNull,
                tempC = o["tempC"]?.jsonPrimitive?.doubleOrNull
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {   // sur le web, un échec réseau est une kotlin.Error, pas une Exception
            null
        }
    }

    /**
     * Consensus des trois modèles de vagues, heure par heure : la hauteur, la période et la direction viennent du même
     * calcul. Court terme (jusqu'à 36 h) : MF-WAM et ECMWF à parts égales, GFS Wave écarté (il surestimait la période
     * de près de 2 s sur la bouée de Cap Ferret). Long terme (dès 60 h) : GFS Wave pour un sixième, les deux autres à parts égales. Entre les deux,
     * un fondu, pour ne pas voir un saut. En Bretagne, MF-WAM seul jusqu'à J+3 (voir [waveConsensusWeights]). Clapot et houle secondaire : du modèle le plus pesant qui les donne.
     */
    private suspend fun fetchConsensusBlocks(lat: Double, lon: Double): List<RawMarineHourly?> = coroutineScope {
        // Les trois premiers font le consensus ; EWAM et GWAM (DWD) sont seulement montrés dans la fenêtre « Modèles ».
        val consensusCount = 3
        CONSENSUS_BLOCKS.mapIndexed { k, m -> async { runCatching { fetchMarineBlock(lat, lon, m, 7, essential = k < consensusCount) }.getOrNull() } }.map { it.await() }
    }

    private var gefs: Pair<Long, GefsFile>? = null

    /** Le fichier commun GEFS, gardé une heure ; null s'il n'est pas en service, absent ou trop vieux. */
    private suspend fun gefsFile(): GefsFile? {
        if (!GefsFile.ACTIVE) return null
        val now = Clock.System.now().epochSeconds
        gefs?.takeIf { now - it.first < 3600 }?.let { return it.second }
        return try {
            GefsFile.parse(httpGetText(GefsFile.URL))?.takeIf { now - it.madeS < GefsFile.MAX_AGE_S }?.also { gefs = now to it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            null
        }
    }

    /**
     * La houle d'un modèle de site pour l'écran principal : reprise de [consensus] quand Auto l'a déjà demandée. Vide en cas de panne
     * (Auto prend alors la place). C'est ici que se lit une source qui ne vient pas d'Open-Meteo : GEFS, et Previmer plus tard.
     */
    private suspend fun fetchSiteWave(lat: Double, lon: Double, model: WaveModel, consensus: List<RawMarineHourly?>, utcOffsetS: Int): Map<LocalDateTime, SiteSea> {
        if (model == WaveModel.GEFS_WAVE) return (seaPointFor(model, lat, lon) ?: (lat to lon)).let { gefsFile()?.at(it.first, it.second, utcOffsetS) }.orEmpty()
        val block = consensus.getOrNull(CONSENSUS_BLOCKS.indexOf(model))
            ?: try { fetchMarineBlock(lat, lon, model, 7, essential = false) } catch (e: CancellationException) { throw e } catch (e: Throwable) { null }
        return block?.siteSeas(model).orEmpty()
    }

    /**
     * Le calcul du consensus, le même pour l'écran principal et pour les relevés des listes et de la carte. [blocks] : MF-WAM,
     * ECMWF, GFS Wave, puis s'ils sont là EWAM et GWAM ; null = modèle absent.
     */
    private fun consensusOf(blocks: List<RawMarineHourly?>, today: LocalDate, brittany: Boolean): RawMarineHourly {
        val consensusCount = 3
        val models = blocks
        val ok = (0 until consensusCount).filter { blocks[it] != null }
        if (ok.isEmpty()) throw IllegalStateException("aucun modèle de vagues disponible")
        val base = blocks[ok.first()]!!
        val maps = blocks.map { b -> b?.times?.indices?.associateBy { b.times[it] } }
        val times = base.times
        val heights = ArrayList<Double>(); val periods = ArrayList<Double>(); val dirs = ArrayList<Float>()
        val wwH = ArrayList<Double>(); val wwP = ArrayList<Double>(); val wwD = ArrayList<Float>()
        val sH = ArrayList<Double>(); val sP = ArrayList<Double>(); val sD = ArrayList<Float>()
        val spreads = ArrayList<Double>()
        val periodMins = ArrayList<Double>(); val periodMaxs = ArrayList<Double>()
        val voices = ArrayList<List<ModelVoice>>()
        val voiceLabels = listOf("MF-WAM", "ECMWF", "GFS", "EWAM", "GWAM")
        val seas = ArrayList<SeaState?>()
        for (t in times) {
            val leadHours = ((t.date.toEpochDays() - today.toEpochDays()) * 24L + t.hour).toDouble()
            // La règle bretonne ne vaut que si MF-WAM a cette heure ; sinon, la moyenne ordinaire.
            val mfwamHere = maps[0]?.get(t)?.let { (blocks[0]?.waveHeights?.getOrNull(it) ?: 0.0) > 0.0 } == true
            val weights = waveConsensusWeights(leadHours, brittany && mfwamHere)
            var sw = 0.0; var hSum = 0.0; var pSum = 0.0; var pw = 0.0; var vx = 0.0; var vy = 0.0
            var hMin = Double.MAX_VALUE; var hMax = 0.0; var hCount = 0; var hMean = 0.0
            var pMin = Double.MAX_VALUE; var pMax = 0.0; var pCount = 0
            var best = -1
            val hourVoices = ArrayList<ModelVoice>()
            for (k in models.indices) {
                val b = blocks[k] ?: continue
                val idx = maps[k]?.get(t) ?: continue
                val h = b.waveHeights.getOrNull(idx) ?: continue
                if (h.isNaN() || h <= 0.0) continue
                hourVoices += ModelVoice(voiceLabels[k], h, b.wavePeriods.getOrNull(idx) ?: 0.0, b.waveDirections.getOrNull(idx) ?: Float.NaN, sea = b.sea.getOrNull(idx))
                if (k >= consensusCount) continue   // affiché seulement : ni poids, ni écart entre modèles
                val w = weights[k]
                if (w > 0.0) {
                    sw += w; hSum += w * h
                    val p = b.wavePeriods.getOrNull(idx) ?: 0.0
                    if (p > 0.0) { pSum += w * p; pw += w }
                    val d = (b.waveDirections.getOrNull(idx) ?: Float.NaN).toDouble()
                    if (!d.isNaN()) { vx += w * cos(d * PI / 180.0); vy += w * sin(d * PI / 180.0) }
                    if (best < 0 || w > weights[best]) best = k
                }
                hMin = minOf(hMin, h); hMax = maxOf(hMax, h); hMean += h; hCount++
                (b.wavePeriods.getOrNull(idx) ?: 0.0).let { pp -> if (pp > 0.0) { pMin = minOf(pMin, pp); pMax = maxOf(pMax, pp); pCount++ } }
            }
            // La mer totale, avec les mêmes poids que la houle affichée.
            var tw = 0.0; var th = 0.0; var tp = 0.0; var tx = 0.0; var ty = 0.0
            for (k in 0 until consensusCount) {
                val w = weights[k]
                val s = maps[k]?.get(t)?.let { blocks[k]?.sea?.getOrNull(it) } ?: continue
                tw += w; th += w * s.height; tp += w * s.meanPeriod
                tx += w * cos(s.direction * PI / 180.0); ty += w * sin(s.direction * PI / 180.0)
            }
            seas += if (tw > 0.0) SeaState(th / tw, tp / tw, ((atan2(ty, tx) * 180.0 / PI + 360.0) % 360.0).toFloat()) else null
            if (sw <= 0.0) {
                // Aucun modèle pesant n'a cette heure : on prend le premier qui l'a, sans consensus.
                val k = ok.firstOrNull { maps[it]?.containsKey(t) == true }
                val idx = k?.let { maps[it]?.get(t) }
                val b = k?.let { blocks[it] }
                heights += b?.waveHeights?.getOrNull(idx ?: -1) ?: 0.0
                periods += b?.wavePeriods?.getOrNull(idx ?: -1) ?: 0.0
                dirs += b?.waveDirections?.getOrNull(idx ?: -1) ?: 0f
                wwH += 0.0; wwP += 0.0; wwD += 0f; sH += 0.0; sP += 0.0; sD += 0f; spreads += 0.0
                periodMins += 0.0; periodMaxs += 0.0; voices += emptyList<ModelVoice>()
                continue
            }
            heights += hSum / sw
            periods += if (pw > 0.0) pSum / pw else 0.0
            dirs += ((atan2(vy, vx) * 180.0 / PI + 360.0) % 360.0).toFloat()
            // Clapot et houle secondaire : du modèle le plus pesant (à égalité, MF-WAM en court terme, ECMWF ensuite).
            val order = (if (leadHours < 48 || weights[0] > weights[1]) listOf(0, 1, 2) else listOf(1, 0, 2)).filter { blocks[it] != null && maps[it]?.containsKey(t) == true }
            // Tempête : la houle secondaire est déjà dans la mer totale, on ne va pas la reprendre à un autre modèle.
            val storm = order.firstOrNull { k -> (blocks[k]!!.totalShares.getOrNull(maps[k]!![t]!!) ?: 0.0) > 0.0 }
            val src = storm ?: order.firstOrNull { k -> (maps[k]!![t]!!).let { i -> (blocks[k]!!.secHeights.getOrNull(i) ?: 0.0) > 0.0 } } ?: order.firstOrNull() ?: best
            val bs = blocks[src]!!; val si = maps[src]!![t]!!
            val wsrc = blocks[order.firstOrNull() ?: best]!!; val wi = maps[order.firstOrNull() ?: best]!![t]!!
            wwH += wsrc.windWaveHeights.getOrNull(wi) ?: 0.0; wwP += wsrc.windWavePeriods.getOrNull(wi) ?: 0.0; wwD += wsrc.windWaveDirections.getOrNull(wi) ?: 0f
            sH += bs.secHeights.getOrNull(si) ?: 0.0; sP += bs.secPeriods.getOrNull(si) ?: 0.0; sD += bs.secDirections.getOrNull(si) ?: 0f
            spreads += if (hCount >= 2 && hMean > 0.0) (hMax - hMin) / (hMean / hCount) else 0.0
            periodMins += if (pCount >= 2) pMin else 0.0; periodMaxs += if (pCount >= 2) pMax else 0.0
            voices += hourVoices
        }
        return RawMarineHourly(times, heights, periods, dirs, wwH, wwP, wwD, sH, sP, sD, spreads, periodMins, periodMaxs, voices, seas)
    }

    /**
     * Température de la mer par heure (°C), sans modèle de vagues imposé : appel isolé, un échec ou une
     * donnée absente (point trop côtier) laisse simplement la température inconnue.
     */
    /**
     * Indice UV par heure. AROME et ECMWF ne le fournissent pas (Open-Meteo renvoie des valeurs vides, d'où un « UV 0 » en plein soleil) :
     * on le demande à part, au modèle par défaut d'Open-Meteo qui le calcule. Échec ou donnée absente : map vide.
     */
    private suspend fun fetchUvIndex(lat: Double, lon: Double, days: Int): Map<LocalDateTime, Double> = runCatching {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&hourly=uv_index&forecast_days=$days&timezone=auto"
        val hourly = httpGet(url).getValue("hourly").jsonObject
        val timeArr = hourly.getValue("time").jsonArray
        val uvArr = hourly.optArray("uv_index")
        buildMap {
            for (i in timeArr.indices) {
                val v = uvArr.doubleAt(i) ?: continue
                put(LocalDateTime.parse(timeArr[i].jsonPrimitive.content), v)
            }
        }
    }.getOrDefault(emptyMap())

    private suspend fun fetchSeaTemperature(lat: Double, lon: Double, days: Int): Map<LocalDateTime, Double> = runCatching {
        val url = "https://marine-api.open-meteo.com/v1/marine?" +
            "latitude=$lat&longitude=$lon&hourly=sea_surface_temperature&forecast_days=$days&timezone=auto"
        val hourly = httpGet(url).getValue("hourly").jsonObject
        val timeArr = hourly.getValue("time").jsonArray
        val tempArr = hourly.optArray("sea_surface_temperature")
        buildMap {
            for (i in timeArr.indices) {
                val t = tempArr.doubleAt(i) ?: continue
                put(LocalDateTime.parse(timeArr[i].jsonPrimitive.content), t)
            }
        }
    }.getOrDefault(emptyMap())

    /**
     * Période « de référence » par heure : la période de GFS Wave 0,16° (NOAA WW3), exactement celle que lisent les
     * surfeurs sur Windguru, Windy, Surf-Forecast et sur la partie NOAA de Yadusurf. On la préfère à celle de
     * MFWAM / ECMWF, plus courte de 1 à 3 s. Échec ou donnée absente : on garde le modèle de base (map vide).
     * (Open-Meteo ne fournit pas de période de pic pour ce modèle : `wave_period` EST la valeur de Windguru.)
     */
    private suspend fun fetchReferencePeriods(lat: Double, lon: Double, days: Int): Map<LocalDateTime, Double> = runCatching {
        val (seaLat, seaLon) = seaPointFor(WaveModel.GFS_WAVE, lat, lon) ?: (lat to lon)
        val url = "https://marine-api.open-meteo.com/v1/marine?" +
            "latitude=$seaLat&longitude=$seaLon&hourly=wave_period&models=$REFERENCE_WAVE_MODEL" +
            "&forecast_days=$days&timezone=auto"
        val hourly = httpGet(url).getValue("hourly").jsonObject
        val timeArr = hourly.getValue("time").jsonArray
        val periodArr = hourly.optArray("wave_period")
        buildMap {
            for (i in timeArr.indices) {
                val period = periodArr.doubleAt(i)?.takeIf { it > 0.0 } ?: continue
                put(LocalDateTime.parse(timeArr[i].jsonPrimitive.content), period)
            }
        }
    }.getOrDefault(emptyMap())

    private suspend fun fetchWeatherBlock(
        lat: Double,
        lon: Double,
        weatherModel: WeatherModel,
        days: Int,
        includeDailySun: Boolean = false,
        essential: Boolean = true
    ): RawWeatherHourly {
        val safeDays = if (weatherModel == WeatherModel.AROME) days.coerceAtMost(2) else days
        val modelParam = if (weatherModel.apiParam.isNotEmpty()) "&models=${weatherModel.apiParam}" else ""
        val dailyParam = if (includeDailySun) "&daily=sunrise,sunset" else ""

        val url = "https://api.open-meteo.com/v1/forecast?" +
            "latitude=$lat&longitude=$lon" +
            "&hourly=temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover,apparent_temperature,uv_index,precipitation" +
            modelParam +
            dailyParam +
            "&forecast_days=$safeDays" +
            "&timezone=auto"

        val root = httpGet(url, essential)
        val hourly = root.getValue("hourly").jsonObject
        val timeArr = hourly.getValue("time").jsonArray

        // Certains modèles suffixent les clés (ex : temperature_2m_meteofrance_arome_france).
        fun getArray(baseKey: String): JsonArray {
            hourly[baseKey]?.let { return it.jsonArray }
            hourly["${baseKey}_${weatherModel.apiParam}"]?.let { return it.jsonArray }
            hourly.entries.firstOrNull { it.key.startsWith(baseKey) }?.let { return it.value.jsonArray }
            return JsonArray(emptyList())
        }

        val tempArr = getArray("temperature_2m")
        val codeArr = getArray("weather_code")
        val windSpeedArr = getArray("wind_speed_10m")
        val windDirArr = getArray("wind_direction_10m")
        val windGustArr = getArray("wind_gusts_10m")
        val cloudArr = getArray("cloudcover")
        val apparentArr = getArray("apparent_temperature")
        val uvArr = getArray("uv_index")
        val precipArr = getArray("precipitation")
        val uvs = mutableListOf<Double>()
        val precips = mutableListOf<Double>()

        val times = mutableListOf<LocalDateTime>()
        val temps = mutableListOf<Double>()
        val codes = mutableListOf<Int>()
        val windSpeeds = mutableListOf<Double>()
        val windDirs = mutableListOf<Double>()
        val windGusts = mutableListOf<Double>()
        val clouds = mutableListOf<Int>()
        val apparentTemps = mutableListOf<Double>()

        for (i in timeArr.indices) {
            times.add(LocalDateTime.parse(timeArr[i].jsonPrimitive.content))
            val temp = tempArr.doubleAt(i) ?: 20.0
            temps.add(temp)
            codes.add(codeArr.doubleAt(i)?.toInt() ?: 0)
            // NaN = pas de valeur : la fusion choisira un autre modèle au lieu d'inventer
            // un vent (ancien défaut : 10 km/h de Nord).
            windSpeeds.add(windSpeedArr.doubleAt(i) ?: Double.NaN)
            windDirs.add(windDirArr.doubleAt(i) ?: Double.NaN)
            windGusts.add(windGustArr.doubleAt(i) ?: Double.NaN)
            clouds.add(cloudArr.doubleAt(i)?.toInt() ?: 0)
            // Repli sur la température de l'air si le ressenti manque pour cette heure.
            apparentTemps.add(apparentArr.doubleAt(i) ?: temp)
            uvs.add(uvArr.doubleAt(i) ?: 0.0)
            precips.add(precipArr.doubleAt(i) ?: 0.0)
        }

        val sunriseByDate = mutableMapOf<LocalDate, LocalTime>()
        val sunsetByDate = mutableMapOf<LocalDate, LocalTime>()
        if (includeDailySun) {
            val daily = root["daily"] as? JsonObject
            val dTimeArr = daily?.optArray("time")
            val sunriseArr = daily?.optArray("sunrise")
            val sunsetArr = daily?.optArray("sunset")
            if (dTimeArr != null && sunriseArr != null && sunsetArr != null) {
                for (i in dTimeArr.indices) {
                    try {
                        val date = LocalDate.parse(dTimeArr[i].jsonPrimitive.content)
                        sunriseByDate[date] = LocalDateTime.parse(sunriseArr[i].jsonPrimitive.content).time
                        sunsetByDate[date] = LocalDateTime.parse(sunsetArr[i].jsonPrimitive.content).time
                    } catch (e: IllegalArgumentException) {
                        // Jour ignoré, le repli 7h-21h prend le relais en amont.
                    } catch (e: IndexOutOfBoundsException) {
                        // Idem si les tableaux daily n'ont pas la même longueur.
                    }
                }
            }
        }

        return RawWeatherHourly(times, temps, codes, windSpeeds, windDirs, windGusts, clouds, apparentTemps, sunriseByDate, sunsetByDate, uvs, precips)
    }

    /**
     * Vent AROME HD (maille ~1.3 km au lieu de 2.5 km), plus fin près des côtes. Ne demande
     * que le vent (ce modèle ne fournit pas toutes les autres variables). Un échec ne doit
     * jamais faire échouer la prévision : on retombe simplement sur AROME standard.
     */
    private suspend fun fetchAromeHdWind(lat: Double, lon: Double): Map<LocalDateTime, Triple<Double, Double, Double>> {
        return try {
            val url = "https://api.open-meteo.com/v1/forecast?" +
                "latitude=$lat&longitude=$lon" +
                "&hourly=wind_speed_10m,wind_direction_10m,wind_gusts_10m" +
                "&models=$AROME_HD_MODEL" +
                "&forecast_days=2" +
                "&timezone=auto"
            val hourly = httpGet(url).getValue("hourly").jsonObject
            val timeArr = hourly.getValue("time").jsonArray
            val speedArr = hourly.optArray("wind_speed_10m") ?: hourly.optArray("wind_speed_10m_$AROME_HD_MODEL")
            val dirArr = hourly.optArray("wind_direction_10m") ?: hourly.optArray("wind_direction_10m_$AROME_HD_MODEL")
            val gustArr = hourly.optArray("wind_gusts_10m") ?: hourly.optArray("wind_gusts_10m_$AROME_HD_MODEL")
            if (speedArr == null || dirArr == null) return emptyMap()
            buildMap {
                for (i in timeArr.indices) {
                    val speed = speedArr.doubleAt(i) ?: continue
                    val dir = dirArr.doubleAt(i) ?: continue
                    put(LocalDateTime.parse(timeArr[i].jsonPrimitive.content), Triple(speed, dir, gustArr.doubleAt(i) ?: speed))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyMap()
        }
    }

    /**
     * Vent d'un modèle mondial (vitesse, direction, rafales) sur [days] jours : GFS pour le consensus, ECMWF 9 km pour Windy. Un échec
     * ne fait jamais échouer la prévision : on garde alors les autres modèles.
     */
    private suspend fun fetchModelWind(lat: Double, lon: Double, days: Int, model: String): Map<LocalDateTime, Triple<Double, Double, Double>> {
        return try {
            val url = "https://api.open-meteo.com/v1/forecast?" +
                "latitude=$lat&longitude=$lon" +
                "&hourly=wind_speed_10m,wind_direction_10m,wind_gusts_10m" +
                "&models=$model" +
                "&forecast_days=$days" +
                "&timezone=auto"
            val hourly = httpGet(url).getValue("hourly").jsonObject
            val timeArr = hourly.getValue("time").jsonArray
            val speedArr = hourly.optArray("wind_speed_10m") ?: hourly.optArray("wind_speed_10m_$model")
            val dirArr = hourly.optArray("wind_direction_10m") ?: hourly.optArray("wind_direction_10m_$model")
            val gustArr = hourly.optArray("wind_gusts_10m") ?: hourly.optArray("wind_gusts_10m_$model")
            if (speedArr == null || dirArr == null) return emptyMap()
            buildMap {
                for (i in timeArr.indices) {
                    val speed = speedArr.doubleAt(i) ?: continue
                    val dir = dirArr.doubleAt(i) ?: continue
                    put(LocalDateTime.parse(timeArr[i].jsonPrimitive.content), Triple(speed, dir, gustArr.doubleAt(i) ?: speed))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyMap()
        }
    }

    /**
     * `today` est injectable pour les tests ; par défaut, la date du jour du téléphone
     * (comme LocalDate.now() côté Android).
     */
    @OptIn(ExperimentalTime::class)
    suspend fun getHybridForecast(
        lat: Double,
        lon: Double,
        config: ForecastEngineConfig,
        today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
    ): HybridForecastResult = withContext(Dispatchers.Default) {
            val cutoffDate = today.plus(2, DateTimeUnit.DAY)

            // Court terme (J0-J1) : AROME + MFWAM, plus précis sur la côte française.
            // Long terme : ECMWF prend le relais. Les 4 appels partent en parallèle.
            val blocksDeferred = if (config.consensus) async { fetchConsensusBlocks(lat, lon) } else null
            val consensusDeferred = blocksDeferred?.let { async { consensusOf(it.await(), today, isBrittanyCoast(lat, lon)) } }
            val shortMarineDeferred = async { consensusDeferred?.await() ?: fetchMarineBlock(lat, lon, config.shortTermWave, 2) }
            val longMarineDeferred = async { consensusDeferred?.await() ?: fetchMarineBlock(lat, lon, config.longTermWave, 7) }
            // AROME ne couvre que la France et ses abords : ailleurs (Portugal, Maroc…) Open-Meteo répond « pas de données » ; on se rabat alors sur le modèle long terme.
            val shortWeatherDeferred = async { runCatching { fetchWeatherBlock(lat, lon, config.shortTermWeather, 2) }.getOrNull() }
            val aromeHdWindDeferred = async {
                if (config.shortTermWeather == WeatherModel.AROME) fetchAromeHdWind(lat, lon) else emptyMap()
            }
            // Lever/coucher du soleil : donnée astronomique, demandée une seule fois (appel 7 jours).
            val longWeatherDeferred = async {
                fetchWeatherBlock(lat, lon, config.longTermWeather, 7, includeDailySun = true)
            }

            // Le ciel, la température, la pluie et les nuages viennent de Météo-France : AROME en court terme, puis ARPEGE aussi loin qu'il va
            // (environ 4 jours) ; au-delà, ECMWF prend le relais. Le vent reste la moyenne ECMWF + GFS.
            val mfWeatherDeferred = async {
                runCatching { fetchWeatherBlock(lat, lon, WeatherModel.ARPEGE, 7, essential = false) }.getOrNull()
            }
            val gfsWindDeferred = async { fetchModelWind(lat, lon, 7, GFS_MODEL) }
            // Les modèles choisis (site ou « Perso ») ; null : Auto seul.
            val ownWaves = config.ownWaves
            val ownWinds = config.ownWinds
            val siteWindDeferred = async { if (ownWinds?.contains(WindSource.ECMWF_9KM) == true) fetchModelWind(lat, lon, 7, WindSource.ECMWF_9KM.apiParam) else emptyMap() }
            val seaTempDeferred = async { fetchSeaTemperature(lat, lon, 7) }
            val uvDeferred = async { fetchUvIndex(lat, lon, 7) }
            val referencePeriodsDeferred = async { if (config.consensus) emptyMap() else fetchReferencePeriods(lat, lon, 7) }

            val shortMarine = shortMarineDeferred.await()
            val longMarine = longMarineDeferred.await()
            val longWeather = longWeatherDeferred.await()
            val shortWeatherOrNull = shortWeatherDeferred.await()
            val shortWeather = shortWeatherOrNull ?: longWeather
            val shortModelAvailable = shortWeatherOrNull != null
            val mfWeather = mfWeatherDeferred.await()
            val aromeHdWind = aromeHdWindDeferred.await()
            val gfsWind = gfsWindDeferred.await()
            val seaTemps = seaTempDeferred.await()
            val uvByTime = uvDeferred.await()
            val referencePeriods = referencePeriodsDeferred.await()

            val marineMapShort = shortMarine.times.indices.associateBy { shortMarine.times[it] }
            val weatherMapShort = shortWeather.times.indices.associateBy { shortWeather.times[it] }
            val weatherMapLong = longWeather.times.indices.associateBy { longWeather.times[it] }
            val weatherMapMf = mfWeather?.let { mf -> mf.times.indices.associateBy { mf.times[it] } }.orEmpty()

            val resultList = mutableListOf<HourlyUiModel>()

            for (i in longMarine.times.indices) {
                val t = longMarine.times[i]
                val isShortTerm = t.date < cutoffDate

                val shortMarineIndex = marineMapShort[t]
                val (mIndex, mData) = if (isShortTerm && shortMarineIndex != null) {
                    shortMarineIndex to shortMarine
                } else {
                    i to longMarine
                }

                val shortWeatherIndex = weatherMapShort[t]
                val (wIndex, wData) = if (isShortTerm && shortWeatherIndex != null) {
                    shortWeatherIndex to shortWeather
                } else {
                    (weatherMapLong[t] ?: 0) to longWeather
                }

                // Source du ciel de cette heure : le modèle court terme (AROME), sinon ARPEGE s'il a l'heure, sinon le long terme.
                val mfIndex = weatherMapMf[t]
                val mfHasHour = mfWeather != null && mfIndex != null && !mfWeather.windSpeeds.getOrElse(mfIndex) { Double.NaN }.isNaN()
                val (wxData, wxIndex) = when {
                    wData === shortWeather -> wData to wIndex
                    mfHasHour -> mfWeather!! to mfIndex!!
                    else -> wData to wIndex
                }

                // Nuages : ceux du modèle européen (le 29 décembre, Météo-France annonçait 100 % sous un ciel à moitié dégagé).
                // Pluie et température restent celles de Météo-France.
                val euIndex = weatherMapLong[t]?.takeIf { config.longTermWeather == WeatherModel.ECMWF_IFS }
                val mfCode = wxData.weatherCodes.getOrElse(wxIndex) { 0 }
                // Temps sec (codes 0 à 3, qui ne disent que la nébulosité) : l'icône suit les mêmes nuages.
                val skyCode = euIndex?.let { longWeather.weatherCodes.getOrNull(it) }?.takeIf { mfCode <= 3 && it <= 3 } ?: mfCode

                val h = mData.waveHeights[mIndex]
                // Période : celle de GFS Wave (comme Windguru / Yadusurf / Surf-Forecast) ; à défaut, le modèle de la façade.
                val basePeriod = mData.wavePeriods[mIndex]
                val refPeriod = referencePeriods[t]
                val p = refPeriod ?: basePeriod
                // Vent : AROME HD en court terme si dispo, sinon le modèle météo de cette
                // heure, sinon le long terme. Jamais de valeur inventée.
                val longIndex = weatherMapLong[t]
                val hd = if (isShortTerm) aromeHdWind[t] else null
                val primarySpeed = wData.windSpeeds.getOrElse(wIndex) { Double.NaN }
                val primaryDir = wData.windDirections.getOrElse(wIndex) { Double.NaN }
                val longSpeed = longIndex?.let { longWeather.windSpeeds.getOrElse(it) { Double.NaN } } ?: Double.NaN
                val longDir = longIndex?.let { longWeather.windDirections.getOrElse(it) { Double.NaN } } ?: Double.NaN
                // Rafales : celles du modèle météo de l'heure, sinon du long terme ; jamais
                // inférieures au vent moyen affiché.
                val primaryGust = wData.windGusts.getOrElse(wIndex) { Double.NaN }
                val longGust = longIndex?.let { longWeather.windGusts.getOrElse(it) { Double.NaN } } ?: Double.NaN
                val gfsGust = gfsWind[t]?.third
                val gustRaw = when {
                    !longGust.isNaN() && gfsGust != null && ecmwfOkEarly(longSpeed, longDir) -> (longGust + gfsGust) / 2.0
                    gfsGust != null && longGust.isNaN() -> gfsGust
                    !longGust.isNaN() && ecmwfOkEarly(longSpeed, longDir) -> longGust
                    !primaryGust.isNaN() -> primaryGust
                    !longGust.isNaN() -> longGust
                    else -> Double.NaN
                }
                // Vent affiché : le consensus de tous les modèles qui ont l'heure (ECMWF, GFS, AROME HD, AROME, ARPEGE) : médiane des vitesses,
                // rafales les plus fortes (voir [windConsensus]). Hors de France et au-delà de 4 jours, il n'en reste souvent que deux.
                val gfs = gfsWind[t]
                val ecmwfOk = !longSpeed.isNaN() && !longDir.isNaN()
                val aromeOk = shortModelAvailable && isShortTerm && wData === shortWeather && !primarySpeed.isNaN() && !primaryDir.isNaN()
                val arpegeSpeed = if (mfHasHour) mfWeather!!.windSpeeds.getOrElse(mfIndex!!) { Double.NaN } else Double.NaN
                val arpegeDir = if (mfHasHour) mfWeather!!.windDirections.getOrElse(mfIndex!!) { Double.NaN } else Double.NaN
                val arpegeGust = if (mfHasHour) mfWeather!!.windGusts.getOrElse(mfIndex!!) { Double.NaN } else Double.NaN
                val arpegeOk = !arpegeSpeed.isNaN() && !arpegeDir.isNaN()
                val consensus = windConsensus(
                    listOfNotNull(
                        if (ecmwfOk) WindVoiceIn("ECMWF", longSpeed, longDir, if (longGust.isNaN()) longSpeed else longGust) else null,
                        gfs?.let { WindVoiceIn("GFS", it.first, it.second, it.third) },
                        hd?.let { WindVoiceIn("AROME HD", it.first, it.second, it.third) },
                        if (aromeOk) WindVoiceIn("AROME", primarySpeed, primaryDir, if (primaryGust.isNaN()) primarySpeed else primaryGust) else null,
                        if (arpegeOk) WindVoiceIn("ARPEGE", arpegeSpeed, arpegeDir, if (arpegeGust.isNaN()) arpegeSpeed else arpegeGust) else null
                    )
                )
                val (windSpeedRaw, windDirDeg, windSource) = when {
                    consensus != null -> Triple(consensus.speed, consensus.dir, consensus.source)
                    !primarySpeed.isNaN() && !primaryDir.isNaN() -> Triple(
                        primarySpeed,
                        primaryDir,
                        if (wData === shortWeather) config.shortTermWeather.name else config.longTermWeather.name
                    )
                    !longSpeed.isNaN() && !longDir.isNaN() -> Triple(longSpeed, longDir, config.longTermWeather.name)
                    else -> Triple(0.0, 0.0, WIND_SOURCE_MISSING)
                }
                val gustFinal = consensus?.gust ?: gustRaw

                // Les vents annoncés par chaque modèle pour cette heure (ECMWF, GFS, AROME HD, AROME) : leur écart dit si le vent est incertain.
                val windVoices = listOfNotNull(
                    longSpeed.takeIf { ecmwfOk },
                    gfs?.first,
                    hd?.first,
                    primarySpeed.takeIf { aromeOk },
                    arpegeSpeed.takeIf { arpegeOk }
                )
                resultList.add(
                    HourlyUiModel(
                        timeFormatted = formatHour(t),
                        rawTime = t,
                        waveHeight = h,
                        wavePeriod = p,
                        waveDirection = mData.waveDirections[mIndex],
                        windWaveHeight = mData.windWaveHeights.getOrElse(mIndex) { 0.0 },
                        windWavePeriod = mData.windWavePeriods.getOrElse(mIndex) { 0.0 },
                        windWaveDirection = mData.windWaveDirections.getOrElse(mIndex) { 0f },
                        secondaryHeight = mData.secHeights.getOrElse(mIndex) { 0.0 },
                        secondaryPeriod = mData.secPeriods.getOrElse(mIndex) { 0.0 },
                        secondaryDirection = mData.secDirections.getOrElse(mIndex) { 0f },
                        modelSpread = mData.spreads.getOrElse(mIndex) { 0.0 },
                        periodMin = mData.periodMins.getOrElse(mIndex) { 0.0 },
                        periodMax = mData.periodMaxs.getOrElse(mIndex) { 0.0 },
                        windMinKmh = if (windVoices.size >= 2) windVoices.min().roundToInt() else 0,
                        windMaxKmh = if (windVoices.size >= 2) windVoices.max().roundToInt() else 0,
                        waveVoices = mData.voices.getOrElse(mIndex) { emptyList() }.takeIf { it.size >= 2 } ?: emptyList(),
                        windVoiceList = listOfNotNull(
                            if (ecmwfOk) ModelVoice("ECMWF", longSpeed, direction = longDir.toFloat()) else null,
                            gfs?.let { ModelVoice("GFS", it.first, direction = it.second.toFloat()) },
                            hd?.let { ModelVoice("AROME HD", it.first, direction = it.second.toFloat()) },
                            if (aromeOk) ModelVoice("AROME", primarySpeed, direction = primaryDir.toFloat()) else null,
                            if (arpegeOk) ModelVoice("ARPEGE", arpegeSpeed, direction = arpegeDir.toFloat()) else null
                        ).takeIf { it.size >= 2 } ?: emptyList(),
                        energyKj = calculateWaveEnergyReal(h, p),
                        windSpeedKmh = windSpeedRaw.roundToInt(),
                        windGustKmh = (if (gustFinal.isNaN()) windSpeedRaw else maxOf(gustFinal, windSpeedRaw)).roundToInt(),
                        windDirectionStr = getCardinalDirection(windDirDeg),
                        windSource = windSource,
                        weatherCode = skyCode,
                        temperature = wxData.temperatures.getOrElse(wxIndex) { 20.0 }.roundToInt(),
                        cloudCover = euIndex?.let { longWeather.cloudCovers.getOrNull(it) } ?: wxData.cloudCovers.getOrElse(wxIndex) { 0 },
                        // L'indice UV : celui de Météo-France s'il en donne un, sinon celui du long terme.
                        uvIndex = wxData.uvIndexes.getOrElse(wxIndex) { 0.0 }.takeIf { it > 0.0 }
                            ?: wData.uvIndexes.getOrElse(wIndex) { 0.0 }.takeIf { it > 0.0 }
                            ?: uvByTime[t] ?: 0.0,
                        precipitationMm = wxData.precipitations.getOrElse(wxIndex) { 0.0 },
                        feelsLike = wxData.apparentTemperatures.getOrElse(wxIndex) {
                            wxData.temperatures.getOrElse(wxIndex) { 20.0 }
                        }.roundToInt(),
                        seaTemperature = seaTemps[t],
                        sea = mData.sea.getOrNull(mIndex)
                    )
                )
            }

            val dailySun = longWeather.sunriseByDate.keys.associateWith { date ->
                DailySunInfo(
                    sunrise = longWeather.sunriseByDate[date] ?: LocalTime(7, 0),
                    sunset = longWeather.sunsetByDate[date] ?: LocalTime(21, 0)
                )
            }

            val hourly = resultList.sortedBy { it.rawTime }
            if (ownWaves == null || ownWinds == null) return@withContext HybridForecastResult(hourly = hourly, dailySun = dailySun)

            // Le réglage « Modèle » : par-dessus Auto, qui reste en dessous pour les heures que le site ne couvre pas.
            fun voices(block: RawWeatherHourly?, label: String): Map<LocalDateTime, WindVoiceIn> = buildMap {
                if (block != null) for (i in block.times.indices) {
                    val speed = block.windSpeeds[i]
                    if (speed.isNaN() || block.windDirections[i].isNaN()) continue
                    put(block.times[i], WindVoiceIn(label, speed, block.windDirections[i], block.windGusts[i].let { if (it.isNaN()) speed else it }))
                }
            }
            fun voices(wind: Map<LocalDateTime, Triple<Double, Double, Double>>, label: String) = wind.mapValues { (_, w) -> WindVoiceIn(label, w.first, w.second, w.third) }
            val siteWind9 = siteWindDeferred.await()
            val blocks = blocksDeferred?.await().orEmpty()
            val utcOffsetS = blocks.firstNotNullOfOrNull { it?.utcOffsetS } ?: 0
            val waves = ownWaves.map { m -> async { Stage(fetchSiteWave(lat, lon, m, blocks, utcOffsetS)) } }.map { it.await() }
            val winds = ownWinds.map { w ->
                when (w) {
                    WindSource.GFS -> Stage(voices(gfsWind, w.label))
                    WindSource.ECMWF_9KM -> Stage(voices(siteWind9, w.label))
                    WindSource.AROME -> Stage(voices(shortWeatherOrNull.takeIf { config.shortTermWeather == WeatherModel.AROME }, w.label), until = LocalDateTime(cutoffDate, LocalTime(0, 0)))
                    WindSource.ARPEGE -> Stage(voices(mfWeather, w.label))
                }
            }
            HybridForecastResult(hourly = withSiteModels(hourly, waves, winds), dailySun = dailySun)
    }

    /**
     * dailyByDate : une PM + une BM "de jour" par date (ce qu'affiche l'appli).
     * rawByDate : toutes les marées du jour, nuit comprise (pour la vraie prochaine marée du widget).
     */
    data class TidesBundle(
        val dailyByDate: Map<LocalDate, DailyTideInfo>,
        val rawByDate: Map<LocalDate, List<MareeExtremum>>
    )

    /**
     * Les conditions d'un jour PASSÉ (jusqu'à 92 jours) quand l'appli n'en a pas gardé la prévision : houle et vent d'Open-Meteo,
     * heure par heure, et la marée du jour. Version simple (un seul modèle, celui par défaut du service) : ce sont les valeurs
     * d'analyse, proches de ce que l'appli affichait mais pas identiques. null si le réseau ne répond pas.
     */
    suspend fun fetchPastDay(lat: Double, lon: Double, date: LocalDate): Pair<List<HourlyUiModel>, DailyTideInfo?>? =
        withContext(Dispatchers.Default) {
            runCatching {
                val d = date.toString()
                val marine = httpGet(
                    "https://marine-api.open-meteo.com/v1/marine?latitude=$lat&longitude=$lon" +
                        "&hourly=wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_peak_period,swell_wave_direction," +
                        "wave_peak_period,wind_wave_height,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction" +
                        "&start_date=$d&end_date=$d&timezone=auto"
                ).getValue("hourly").jsonObject
                val wx = httpGet(
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                        "&hourly=temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover" +
                        "&start_date=$d&end_date=$d&timezone=auto"
                ).getValue("hourly").jsonObject
                val times = marine.getValue("time").jsonArray
                val hours = times.indices.mapNotNull { i -> openMeteoHour(marine, wx, i, LocalDateTime.parse(times[i].jsonPrimitive.content)) }
                if (hours.isEmpty()) return@runCatching null
                val tide = runCatching { getTides(lat, lon, d, d).dailyByDate[date] }.getOrNull()
                hours to tide
            }.getOrNull()
        }

    /** Une heure d'après les blocs « hourly » de la houle et du vent d'Open-Meteo (un seul modèle) ; null sans hauteur de vague. */
    private fun openMeteoHour(marine: JsonObject, wx: JsonObject, i: Int, t: LocalDateTime): HourlyUiModel? {
        fun arr(o: JsonObject, k: String) = o.optArray(k)
        val swellH = arr(marine, "swell_wave_height").doubleAt(i)
        val totalH = arr(marine, "wave_height").doubleAt(i) ?: return null
        val swellPeak = arr(marine, "swell_wave_peak_period").doubleAt(i)
        val totalPeak = arr(marine, "wave_peak_period").doubleAt(i)
        val swellP = arr(marine, "swell_wave_period").doubleAt(i)
        val totalP = arr(marine, "wave_period").doubleAt(i) ?: 0.0
        // Même règle que les prévisions : la période de pic, sinon la moyenne convertie en pic.
        val swellPeriod = when {
            swellPeak != null && swellPeak > 0.0 -> swellPeak
            totalPeak != null && totalPeak > 0.0 -> maxOf(totalPeak, swellP ?: 0.0)
            swellP != null && swellP > 0.0 -> swellP * MEAN_TO_PEAK_PERIOD
            else -> totalP * MEAN_TO_PEAK_PERIOD
        }
        val totalDir = arr(marine, "wave_direction").doubleAt(i)?.toFloat() ?: 0f
        val noSwell = swellH == 0.0 && swellP == 0.0
        val swellDir = arr(marine, "swell_wave_direction").doubleAt(i)?.toFloat()?.takeIf { !noSwell } ?: totalDir
        // Tempête : la houle seule s'effondre, on montre la mer totale, comme les prévisions (voir [totalSeaShare]).
        val windWaveH = arr(marine, "wind_wave_height").doubleAt(i) ?: 0.0
        val share = if (totalP > 0.0) totalSeaShare(swellH ?: 0.0, totalH, windWaveH, arr(marine, "wind_wave_period").doubleAt(i) ?: 0.0) else 0.0
        val (h, p, dir) = blendWithTotalSea(
            OffshoreSwell(if (swellH != null && swellH > 0.0) swellH else totalH, swellPeriod, swellDir),
            OffshoreSwell(totalH, if (totalPeak != null && totalPeak > 0.0) totalPeak else totalP * MEAN_TO_PEAK_PERIOD, totalDir),
            share
        )
        val speed = arr(wx, "wind_speed_10m").doubleAt(i) ?: 0.0
        val gust = arr(wx, "wind_gusts_10m").doubleAt(i) ?: speed
        return HourlyUiModel(
            timeFormatted = formatHour(t), rawTime = t, waveHeight = h, wavePeriod = p, waveDirection = dir,
            windWaveHeight = windWaveH,
            secondaryHeight = (arr(marine, "secondary_swell_wave_height").doubleAt(i) ?: 0.0) * (1.0 - share),
            secondaryPeriod = (arr(marine, "secondary_swell_wave_period").doubleAt(i) ?: 0.0) * MEAN_TO_PEAK_PERIOD,
            secondaryDirection = arr(marine, "secondary_swell_wave_direction").doubleAt(i)?.toFloat() ?: 0f,
            energyKj = calculateWaveEnergyReal(h, p),
            windSpeedKmh = speed.roundToInt(),
            windDirectionStr = getCardinalDirection(arr(wx, "wind_direction_10m").doubleAt(i) ?: 0.0),
            weatherCode = arr(wx, "weather_code").doubleAt(i)?.roundToInt() ?: 0,
            temperature = arr(wx, "temperature_2m").doubleAt(i)?.roundToInt() ?: 0,
            cloudCover = arr(wx, "cloudcover").doubleAt(i)?.roundToInt() ?: 0,
            windGustKmh = gust.roundToInt(), windSource = "Open-Meteo",
            sea = arr(marine, "wave_period").doubleAt(i)?.takeIf { totalH > 0.0 && it > 0.0 }
                ?.let { SeaState(totalH, it, arr(marine, "wave_direction").doubleAt(i)?.toFloat() ?: 0f) }
        )
    }

    /** Réponse d'Open-Meteo pour plusieurs points : une liste de réponses (une seule réponse, non listée, quand il n'y a qu'un point). Une panne donne null. */
    private suspend fun scanGet(url: String): List<JsonObject>? {
        repeat(2) { attempt ->
            try {
                val response = httpClient.get(url)
                val body = response.bodyAsText()
                if (response.status.value in 200..299) {
                    return when (val e = Json.parseToJsonElement(body)) {
                        is JsonArray -> e.map { it.jsonObject }
                        is JsonObject -> listOf(e)
                        else -> null
                    }
                }
                if (attempt == 0 && (response.status.value == 429 || response.status.value >= 500)) delay(700) else return null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                if (attempt == 0) delay(700) else return null
            }
        }
        return null
    }

    /**
     * Les prévisions de plusieurs points (listes de spots, carte, « Où surfer ? ») : un appel de houle et un de vent par lot de
     * [SCAN_BATCH] points. La houle est celle de l'écran principal (mêmes modèles, même calcul, réglage [config] compris) : le
     * même spot à la même heure donne le même chiffre partout. Les points à moins de [shareKm] les uns des autres partagent le
     * vent et le ciel, jamais la houle. Résultat dans l'ordre des points ; null pour un point sans réponse. Rien n'est gardé
     * en cache : ce sont des relevés de passage.
     */
    suspend fun fetchRegionScan(
        points: List<Pair<Double, Double>>, days: Int = 7,
        // Le vent de l'écran principal (médiane des cinq modèles) : une demande de plus, pour les favoris, la région ouverte et « Où surfer ? ».
        allWindModels: Boolean = false,
        today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
        config: ForecastEngineConfig = ForecastEngineConfig(),
        shareKm: Double = 0.0,
        // Modèles de vent demandés en plus, montrés seuls sur la carte « Où surfer » : ils n'entrent pas dans la moyenne.
        extraWind: List<Pair<String, String>> = emptyList()
    ): List<List<HourlyUiModel>?> = withContext(Dispatchers.Default) {
        val groups = mutableListOf<MutableList<Int>>()
        points.forEachIndexed { i, p ->
            val near = groups.firstOrNull { g -> distanceKm(points[g[0]].first, points[g[0]].second, p.first, p.second) < shareKm }
            if (near != null) near.add(i) else groups.add(mutableListOf(i))
        }
        // GFS Wave est toujours demandé : hors consensus, c'est lui qui donne la période affichée.
        val models = if (config.consensus) listOf(WaveModel.MFWAM, WaveModel.ECMWF_WAM, WaveModel.GFS_WAVE)
        else listOf(config.shortTermWave, config.longTermWave, WaveModel.GFS_WAVE).distinct()
        // Le réglage « Modèle » : les modèles du site en plus de ceux d'Auto, et toujours le vent complet, pour finir la semaine comme la page du spot.
        val ownWaves = config.ownWaves
        val ownWinds = config.ownWinds
        val gefs = if (ownWaves?.contains(WaveModel.GEFS_WAVE) == true) gefsFile() else null
        val asked = models + ownWaves.orEmpty().filter { it !in models && it != WaveModel.GEFS_WAVE }
        val windModels = (SCAN_WIND_MODELS + extraWind).map { it.second }.let { ids -> ids + ownWinds.orEmpty().map { it.apiParam }.filter { it !in ids } }
        // Près de la terre, GFS Wave se lit un peu au large (voir [seaPointFor]), comme sur la page du spot : une demande de plus pour ces spots.
        val seaModels = asked.filter { it == WaveModel.GFS_WAVE || it == WaveModel.GFS_WAVE_25 }
        val seaPoints = seaModels.associateWith { m -> points.map { (lat, lon) -> seaPointFor(m, lat, lon) } }
        val result = arrayOfNulls<List<HourlyUiModel>>(points.size)
        groups.chunked(SCAN_BATCH).forEach { batch ->
            val members = batch.flatten()
            val lats = members.joinToString(",") { points[it].first.toString() }
            val lons = members.joinToString(",") { points[it].second.toString() }
            val wxLats = batch.joinToString(",") { points[it[0]].first.toString() }
            val wxLons = batch.joinToString(",") { points[it[0]].second.toString() }
            var seaRoots: Map<WaveModel, Map<Pair<Double, Double>, JsonObject>> = emptyMap()
            val (marineList, wxList, windList) = coroutineScope {
                val s = seaModels.map { m ->
                    val at = members.mapNotNull { seaPoints.getValue(m)[it] }.distinct()
                    async {
                        m to (if (at.isEmpty()) null else scanGet(
                            "https://marine-api.open-meteo.com/v1/marine?latitude=${at.joinToString(",") { it.first.toString() }}&longitude=${at.joinToString(",") { it.second.toString() }}" +
                                "&hourly=$SCAN_WAVE_VARIABLES&models=${m.apiParam}&forecast_days=$days&timezone=auto"
                        ))?.let { at.zip(it).toMap() }.orEmpty()
                    }
                }
                val m = async {
                    scanGet(
                        "https://marine-api.open-meteo.com/v1/marine?latitude=$lats&longitude=$lons" +
                            "&hourly=$SCAN_WAVE_VARIABLES" +
                            "&models=${asked.joinToString(",") { it.apiParam }}" +
                            "&forecast_days=$days&timezone=auto"
                    )
                }
                val w = async {
                    scanGet(
                        "https://api.open-meteo.com/v1/forecast?latitude=$wxLats&longitude=$wxLons" +
                            "&hourly=temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover" +
                            "&forecast_days=$days&timezone=auto"
                    )
                }
                val c = async {
                    if (!allWindModels && ownWinds == null) null else scanGet(
                        "https://api.open-meteo.com/v1/forecast?latitude=$wxLats&longitude=$wxLons" +
                            "&hourly=wind_speed_10m,wind_direction_10m,wind_gusts_10m&models=${windModels.joinToString(",")}" +
                            "&forecast_days=$days&timezone=auto"
                    )
                }
                seaRoots = s.map { it.await() }.toMap()
                Triple(m.await(), w.await(), c.await())
            }
            var position = 0
            batch.forEachIndexed { g, group ->
                val wx = wxList?.getOrNull(g)?.get("hourly") as? JsonObject
                val wind = windList?.getOrNull(g)?.get("hourly") as? JsonObject
                group.forEach { index ->
                    val root = marineList?.getOrNull(position++)
                    val marine = root?.get("hourly") as? JsonObject
                    if (marine != null && wx != null) result[index] = runCatching {
                        // Les modèles lus ailleurs qu'au spot, et leur réponse (null : elle a manqué, le modèle est alors absent).
                        val elsewhere = seaModels.mapNotNull { m -> seaPoints.getValue(m)[index]?.let { m to (seaRoots[m]?.get(it)?.get("hourly") as? JsonObject) } }.toMap()
                        val brittany = points[index].let { (lat, lon) -> isBrittanyCoast(lat, lon) }
                        val hours = scanHours(marine, wx, models, config, today, several = asked.size > 1, elsewhere = elsewhere, brittany = brittany)
                        val auto = if (wind != null) withWindConsensus(hours, wind, today, extraWind) else hours
                        if (ownWaves == null || ownWinds == null) auto else {
                            val (lat, lon) = points[index]
                            val waves = ownWaves.map { m ->
                                Stage(
                                    if (m == WaveModel.GEFS_WAVE) (seaPointFor(m, lat, lon) ?: (lat to lon)).let { gefs?.at(it.first, it.second, root?.utcOffset() ?: 0) }.orEmpty()
                                    else runCatching {
                                        scanBlock(marine, m, several = asked.size > 1, elsewhere)?.siteSeas(m).orEmpty()
                                    }.getOrDefault(emptyMap())
                                )
                            }
                            withSiteModels(auto, waves, ownWinds.map { scanWind(wind, it, today) })
                        }
                    }.getOrNull()?.takeIf { it.isNotEmpty() }
                }
            }
        }
        result.toList()
    }

    /** Le bloc d'un modèle dans un relevé : dans la réponse commune [marine], ou dans la sienne s'il est lu un peu au large. */
    private fun scanBlock(marine: JsonObject, m: WaveModel, several: Boolean, elsewhere: Map<WaveModel, JsonObject?>): RawMarineHourly? =
        if (m in elsewhere) elsewhere[m]?.let { parseMarine(it, m) } else parseMarine(marine, m, if (several) "_${m.apiParam}" else "")

    /** Les heures d'un point relevé : houle assemblée comme à l'écran principal, vent et ciel du modèle par défaut d'Open-Meteo. */
    internal fun scanHours(
        marine: JsonObject, wx: JsonObject, models: List<WaveModel>, config: ForecastEngineConfig, today: LocalDate,
        // Vrai quand l'appel demandait plusieurs modèles : leurs noms suivent ceux des variables.
        several: Boolean = models.size > 1,
        elsewhere: Map<WaveModel, JsonObject?> = emptyMap(),
        brittany: Boolean = false
    ): List<HourlyUiModel> {
        val blocks = models.map { m -> runCatching { scanBlock(marine, m, several, elsewhere) }.getOrNull() }
        fun block(m: WaveModel) = blocks.getOrNull(models.indexOf(m))
        val short: RawMarineHourly
        val long: RawMarineHourly
        if (config.consensus) {
            short = consensusOf(blocks, today, brittany)
            long = short
        } else {
            short = block(config.shortTermWave) ?: return emptyList()
            long = block(config.longTermWave) ?: return emptyList()
        }
        val reference = if (config.consensus) null else block(WaveModel.GFS_WAVE)
        val referenceIndex = reference?.times?.indices?.associateBy { reference.times[it] }.orEmpty()
        val shortIndex = short.times.indices.associateBy { short.times[it] }
        val cutoff = today.plus(2, DateTimeUnit.DAY)
        val wxIndex = wx.getValue("time").jsonArray.let { times -> times.indices.associateBy { LocalDateTime.parse(times[it].jsonPrimitive.content) } }
        return long.times.indices.mapNotNull { i ->
            val t = long.times[i]
            val inShort = shortIndex[t].takeIf { t.date < cutoff }
            val data = if (inShort != null) short else long
            val k = inShort ?: i
            val h = data.waveHeights[k]
            val sea = data.sea.getOrNull(k)
            if (h <= 0.0 && sea == null) return@mapNotNull null
            val p = reference?.let { r -> referenceIndex[t]?.let { r.rawPeriods[it] }?.takeIf { it > 0.0 } } ?: data.wavePeriods[k]
            val j = wxIndex[t] ?: return@mapNotNull null
            val speed = wx.optArray("wind_speed_10m").doubleAt(j) ?: 0.0
            HourlyUiModel(
                timeFormatted = formatHour(t), rawTime = t, waveHeight = h, wavePeriod = p, waveDirection = data.waveDirections[k],
                windWaveHeight = data.windWaveHeights.getOrNull(k) ?: 0.0,
                secondaryHeight = data.secHeights.getOrNull(k) ?: 0.0,
                secondaryPeriod = data.secPeriods.getOrNull(k) ?: 0.0,
                secondaryDirection = data.secDirections.getOrNull(k) ?: 0f,
                energyKj = calculateWaveEnergyReal(h, p),
                windSpeedKmh = speed.roundToInt(),
                windDirectionStr = getCardinalDirection(wx.optArray("wind_direction_10m").doubleAt(j) ?: 0.0),
                weatherCode = wx.optArray("weather_code").doubleAt(j)?.roundToInt() ?: 0,
                temperature = wx.optArray("temperature_2m").doubleAt(j)?.roundToInt() ?: 0,
                cloudCover = wx.optArray("cloudcover").doubleAt(j)?.roundToInt() ?: 0,
                windGustKmh = (wx.optArray("wind_gusts_10m").doubleAt(j) ?: speed).roundToInt(), windSource = "Open-Meteo",
                waveVoices = data.voices.getOrElse(k) { emptyList() },
                sea = sea
            )
        }
    }

    /** Le vent d'un seul modèle dans un relevé, avec la même limite de deux jours pour AROME que sur l'écran principal. */
    private fun scanWind(wind: JsonObject?, source: WindSource, today: LocalDate): Stage<WindVoiceIn> {
        val times = wind?.optArray("time") ?: return Stage(emptyMap())
        fun column(name: String) = wind.optArray(name + "_" + source.apiParam)
        val speeds = column("wind_speed_10m"); val dirs = column("wind_direction_10m"); val gusts = column("wind_gusts_10m")
        return Stage(buildMap {
            for (i in times.indices) {
                val speed = speeds.doubleAt(i) ?: continue
                val dir = dirs.doubleAt(i) ?: continue
                put(LocalDateTime.parse(times[i].jsonPrimitive.content), WindVoiceIn(source.label, speed, dir, gusts.doubleAt(i) ?: speed))
            }
        }, until = if (source == WindSource.AROME) LocalDateTime(today.plus(2, DateTimeUnit.DAY), LocalTime(0, 0)) else null)
    }

    /** Remplace le vent d'un relevé par le consensus de l'écran principal ; une heure qu'aucun modèle ne couvre garde le sien. */
    internal fun withWindConsensus(hours: List<HourlyUiModel>, wind: JsonObject, today: LocalDate, extraWind: List<Pair<String, String>> = emptyList()): List<HourlyUiModel> {
        val times = wind["time"]?.jsonArray ?: return hours
        val index = times.indices.associateBy { LocalDateTime.parse(times[it].jsonPrimitive.content) }
        val shortEnd = today.plus(2, DateTimeUnit.DAY)
        val columns = (SCAN_WIND_MODELS + extraWind).map { (label, id) ->
            Triple(label, wind.optArray("wind_speed_10m_$id"), wind.optArray("wind_direction_10m_$id") to wind.optArray("wind_gusts_10m_$id"))
        }
        return hours.map { hour ->
            val i = index[hour.rawTime] ?: return@map hour
            val voices = columns.mapNotNull { (label, speeds, rest) ->
                // AROME et AROME HD : aujourd'hui et demain seulement, comme sur l'écran principal.
                if (label.startsWith("AROME") && hour.rawTime.date >= shortEnd) return@mapNotNull null
                val speed = speeds.doubleAt(i) ?: return@mapNotNull null
                val dir = rest.first.doubleAt(i) ?: return@mapNotNull null
                WindVoiceIn(label, speed, dir, rest.second.doubleAt(i) ?: speed)
            }
            val consensus = windConsensus(voices.filter { v -> extraWind.none { it.first == v.label } }) ?: return@map hour
            hour.copy(
                windSpeedKmh = consensus.speed.roundToInt(),
                windGustKmh = maxOf(consensus.gust, consensus.speed).roundToInt(),
                windDirectionStr = getCardinalDirection(consensus.dir),
                windSource = consensus.source,
                windVoiceList = voices.map { ModelVoice(it.label, it.speed, direction = it.dir.toFloat()) }
            )
        }
    }

    /**
     * Dates au format ISO (yyyy-MM-dd). Erreur réseau -> bundle vide, comme côté Android.
     *
     * France (site de marée à moins de [MAX_FRENCH_TIDE_KM]) : horaires, hauteurs et coefficients de
     * api-maree.fr (SHOM). Plus loin (Espagne, Portugal) : horaires et hauteurs ESTIMÉS à partir de la
     * hauteur d'eau Open-Meteo, et coefficient repris de la France (voir [tideExtremaFromSeaLevel]).
     */
    suspend fun getTides(lat: Double, lon: Double, fromDate: String, toDate: String): TidesBundle =
        withContext(Dispatchers.Default) {
            try {
                val sites = fetchMareeSites()
                val nearest = sites.minByOrNull { distanceKm(lat, lon, it.latitude, it.longitude) }
                val distance = nearest?.let { distanceKm(lat, lon, it.latitude, it.longitude) }
                var estimated = false
                var abroad = false
                val rawDays: List<MareeDayData> = if (nearest == null || (distance ?: 0.0) <= MAX_FRENCH_TIDE_KM) {
                    // Le service des marées en panne (et pas de copie de secours) : on estime les marées plutôt que de n'en montrer aucune.
                    runCatching { fetchMareeExtrema(nearest?.siteId ?: "cordouan", fromDate, toDate) }.getOrNull()
                        ?: estimatedTideDays(lat, lon, runCatching { estimatedBrestCoefs() }.getOrDefault(emptyList())).also { estimated = true }
                } else {
                    // Hors France : on lit le coefficient chez le port français le plus proche (même date,
                    // PM la plus proche en heure). Le SHOM le définit à partir de Brest, mais chaque port
                    // le publie rattaché à sa propre marée : le port voisin est le plus fidèle.
                    val referenceSite = nearest
                    abroad = true
                    val french = runCatching { fetchMareeExtrema(referenceSite.siteId, fromDate, toDate) }.getOrDefault(emptyList())
                    estimatedTideDays(lat, lon, french)
                }

                // Le site de référence peut être dans l'estuaire alors que le spot est sur la côte ouverte : la marée y arrive plus tard.
                val shiftMinutes = nearest?.takeIf { (distance ?: 0.0) in 15.0..MAX_FRENCH_TIDE_KM }?.let { SITE_TIDE_SHIFT_MINUTES[it.siteId] } ?: 0
                val days = if (shiftMinutes != 0 && !estimated) shiftMareeDays(rawDays, shiftMinutes) else rawDays

                val dailyMap = mutableMapOf<LocalDate, DailyTideInfo>()
                val rawMap = mutableMapOf<LocalDate, List<MareeExtremum>>()

                days.forEach { dayData ->
                    val parsedDate = LocalDate.parse(dayData.date)
                    val extrema = dayData.extrema ?: emptyList()
                    rawMap[parsedDate] = extrema

                    val dayPm = extrema.firstOrNull { it.type == "PM" && it.time >= "06:00" && it.time <= "21:30" }
                        ?: extrema.firstOrNull { it.type == "PM" }
                    val dayBm = extrema.firstOrNull { it.type == "BM" && it.time >= "06:00" && it.time <= "21:30" }
                        ?: extrema.firstOrNull { it.type == "BM" }
                    // L'API ne met le coefficient que sur les PM.
                    val coef = dayPm?.coef ?: extrema.firstNotNullOfOrNull { it.coef }

                    dailyMap[parsedDate] = DailyTideInfo(
                        highTideTime = dayPm?.time,
                        lowTideTime = dayBm?.time,
                        coefficient = coef,
                        extrema = extrema,
                        estimated = estimated,
                        abroad = abroad
                    )
                }
                TidesBundle(dailyMap, rawMap)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                TidesBundle(emptyMap(), emptyMap())
            }
        }

    private val mareeJson = Json { ignoreUnknownKeys = true }

    /**
     * Réponse du service de marées : par le relais Cloudflare (le jeton api-maree.fr reste côté serveur, variable
     * MAREE_TOKEN du projet Pages). Seule la liste des sites, publique, a un appel direct de secours.
     */
    private suspend fun mareeText(path: String, params: List<Pair<String, String>>, ttlMillis: Long): String {
        val query = params.joinToString("&") { (k, v) -> "$k=$v" }
        val suffix = if (query.isEmpty()) "" else "?$query"
        val relayUrl = mareeRelayBase?.let { "$it/$path$suffix" }
        // /sites est public : appel direct possible. Les marées demandent le jeton, qui n'est plus dans l'appli.
        val directUrl = if (path == "sites") "https://api-maree.fr/$path$suffix" else null
        val cacheId = "maree:$path?$query"
        return cachedText(cacheId, ttlMillis) {
            val relayResult = relayUrl?.let { url ->
                runCatching {
                    val response = httpClient.get(url)
                    if (response.status.value !in 200..299) error("relais ${response.status.value}")
                    response.bodyAsText()
                }.getOrNull()
            }
            relayResult ?: run {
                if (directUrl == null) error("relais des marées indisponible")
                val response = httpClient.get(directUrl)
                if (response.status.value !in 200..299) error("api-maree ${response.status.value}")
                response.bodyAsText()
            }
        }
    }

    private suspend fun fetchMareeSites(): List<MareeSite> =
        mareeJson.decodeFromString<MareeSitesResponse>(mareeText("sites", emptyList(), 7 * 24 * 3600_000L)).sites ?: emptyList()

    private suspend fun fetchMareeExtrema(siteId: String, from: String, to: String): List<MareeDayData> =
        mareeJson.decodeFromString<MareeExtremaResponse>(
            mareeText("tide-extrema", listOf("site" to siteId, "from" to from, "to" to to, "tz" to "Europe/Paris"), 12 * 3600_000L)
        ).data ?: emptyList()

    /** Marées estimées pour un spot hors France, avec le coefficient français de même date. */
    private suspend fun estimatedTideDays(lat: Double, lon: Double, french: List<MareeDayData>): List<MareeDayData> {
        val url = "https://marine-api.open-meteo.com/v1/marine?latitude=$lat&longitude=$lon" +
            "&hourly=sea_level_height_msl&past_days=1&forecast_days=8&timezone=auto"
        val root = Json.parseToJsonElement(cachedText(url, 6 * 3600_000L) { httpGetText(url) }).jsonObject
        val hourly = root["hourly"]?.jsonObject ?: return emptyList()
        val times = hourly.getValue("time").jsonArray.map { LocalDateTime.parse(it.jsonPrimitive.content) }
        val levels = hourly.optArray("sea_level_height_msl") ?: return emptyList()
        val heights = times.indices.map { levels.doubleAt(it) }
        val frenchCoefs = french.flatMap { day ->
            day.extrema.orEmpty().filter { it.type == "PM" && it.coef != null }.map { Triple(day.date, it.time, it.coef!!) }
        }
        // La hauteur d'eau d'Open-Meteo est celle du large : la marée y arrive plus tôt que sur la plage (retard de la côte).
        val shift = estimatedTideShiftMinutes(lat, lon)
        val shifted = if (shift == 0) times else times.map {
            it.toInstant(TimeZone.UTC).plus(shift, DateTimeUnit.MINUTE, TimeZone.UTC).toLocalDateTime(TimeZone.UTC)
        }
        return tideDaysFromSeaLevel(shifted, heights, frenchCoefs)
    }

    /**
     * Coefficients estimés quand api-maree.fr ne répond pas : le SHOM définit le coefficient à partir du marnage de Brest
     * (marnage ÷ 6,1 m × 100). On lit la hauteur d'eau d'Open-Meteo à Brest et on en tire le marnage de chaque pleine mer.
     */
    private suspend fun estimatedBrestCoefs(): List<MareeDayData> {
        val url = "https://marine-api.open-meteo.com/v1/marine?latitude=48.38&longitude=-4.49" +
            "&hourly=sea_level_height_msl&past_days=1&forecast_days=8&timezone=auto"
        val root = Json.parseToJsonElement(cachedText(url, 6 * 3600_000L) { httpGetText(url) }).jsonObject
        val hourly = root["hourly"]?.jsonObject ?: return emptyList()
        val times = hourly.getValue("time").jsonArray.map { LocalDateTime.parse(it.jsonPrimitive.content) }
        val levels = hourly.optArray("sea_level_height_msl") ?: return emptyList()
        return brestCoefDays(times, times.indices.map { levels.doubleAt(it) })
    }

    private suspend fun httpGetText(url: String): String {
        val response = httpClient.get(url)
        val body = response.bodyAsText()
        if (response.status.value !in 200..299) error("API Open-Meteo (${response.status.value})")
        return body
    }

    /** Réponse en cache encore fraîche (moins de [ttlMillis]) sinon réseau, avec repli sur un cache périmé. */
    @OptIn(ExperimentalTime::class)
    private suspend fun cachedText(id: String, ttlMillis: Long, fetch: suspend () -> String): String {
        val cached = readCached(id)
        if (cached != null && Clock.System.now().toEpochMilliseconds() - cached.first < ttlMillis) return cached.second
        return getTextWithFallback(id, fetch = fetch)
    }

    companion object {
        /** Au-delà, le site de marée français n'est plus représentatif du spot : on estime. */
        const val MAX_FRENCH_TIDE_KM = 80.0
    }
}

/** Distance approximative (km) entre deux points, suffisante pour choisir un port. */
internal fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = (lat2 - lat1) * kotlin.math.PI / 180.0
    val dLon = (lon2 - lon1) * kotlin.math.PI / 180.0
    val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
        kotlin.math.cos(lat1 * kotlin.math.PI / 180.0) * kotlin.math.cos(lat2 * kotlin.math.PI / 180.0) *
        kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
    return 2 * r * kotlin.math.asin(kotlin.math.sqrt(a))
}

/**
 * Pleines et basses mers déduites d'une série horaire de hauteur d'eau (Open-Meteo, marée comprise).
 * Maximums et minimums locaux, affinés par une parabole sur 3 points (précision de l'ordre de 15 min).
 * Chaque PM reçoit le coefficient français de la même date le plus proche en heure ([frenchCoefs] :
 * date ISO, heure "HH:mm", coefficient). Hauteurs relatives (0 = plus basse mer de la période).
 */
internal fun tideDaysFromSeaLevel(
    times: List<LocalDateTime>,
    heights: List<Double?>,
    frenchCoefs: List<Triple<String, String, Int>>
): List<MareeDayData> {
    data class Raw(val date: LocalDate, val minutes: Int, val isHigh: Boolean, val height: Double)
    val raws = mutableListOf<Raw>()
    for (i in 1 until times.size - 1) {
        val a = heights[i - 1] ?: continue
        val b = heights[i] ?: continue
        val c = heights[i + 1] ?: continue
        val isHigh = b >= a && b > c
        val isLow = b <= a && b < c
        if (!isHigh && !isLow) continue
        val denom = a - 2 * b + c
        val offsetHours = if (denom != 0.0) (0.5 * (a - c) / denom).coerceIn(-0.5, 0.5) else 0.0
        val peak = b - 0.25 * (a - c) * offsetHours
        var minutes = times[i].hour * 60 + times[i].minute + (offsetHours * 60).roundToInt()
        var date = times[i].date
        if (minutes < 0) { minutes += 1440; date = date.plus(-1, DateTimeUnit.DAY) }
        if (minutes >= 1440) { minutes -= 1440; date = date.plus(1, DateTimeUnit.DAY) }
        raws.add(Raw(date, minutes, isHigh, peak))
    }
    // Une marée alterne PM / BM : si deux extremums du même type se suivent, on garde le plus marqué.
    val alternating = mutableListOf<Raw>()
    for (r in raws) {
        val last = alternating.lastOrNull()
        if (last != null && last.isHigh == r.isHigh) {
            val better = if (r.isHigh) r.height > last.height else r.height < last.height
            if (better) alternating[alternating.size - 1] = r
        } else {
            alternating.add(r)
        }
    }
    if (alternating.isEmpty()) return emptyList()
    val floor = alternating.minOf { it.height }
    fun hhmm(minutes: Int) = "${(minutes / 60).toString().padStart(2, '0')}:${(minutes % 60).toString().padStart(2, '0')}"
    return alternating.groupBy { it.date }.entries.sortedBy { it.key }.map { (date, list) ->
        MareeDayData(
            date = date.toString(),
            extrema = list.sortedBy { it.minutes }.map { r ->
                val time = hhmm(r.minutes)
                val coef = if (r.isHigh) {
                    frenchCoefs.filter { it.first == date.toString() }
                        .minByOrNull { kotlin.math.abs(minutesOf(it.second) - r.minutes) }?.third
                } else null
                MareeExtremum(
                    type = if (r.isHigh) "PM" else "BM",
                    time = time,
                    height = ((r.height - floor) * 100).roundToInt() / 100.0,
                    coef = coef
                )
            }
        )
    }
}

/**
 * Retard (minutes) à ajouter aux marées estimées avec la hauteur d'eau du large d'Open-Meteo. Mesuré le 13 octobre 2026 à Montalivet
 * contre les horaires du SHOM : pleines mers estimées à 06:03 et 18:22 pour 07:11 et 19:28, basse mer 12:04 pour 13:18, soit environ
 * 1 h 08 de retard. Appliqué à la côte des Landes et de la Gironde ; ailleurs, aucune correction connue (à mesurer quand api-maree.fr revient).
 */
internal fun estimatedTideShiftMinutes(lat: Double, lon: Double): Int =
    if (lat in 43.3..46.1 && lon in -2.1..-0.9) 68 else 0

/**
 * Écart (minutes) entre l'horaire d'un site de référence d'api-maree.fr et celui d'une plage voisine sur la côte ouverte.
 * Richards est dans l'estuaire de la Gironde : pour Montalivet, l'appli donnait 13 h 48 pour une basse mer annoncée à 13 h 11
 * ailleurs (13 octobre 2026), soit environ 33 minutes de trop.
 */
internal val SITE_TIDE_SHIFT_MINUTES: Map<String, Int> = mapOf("richards" to -33)

/** Décale tous les horaires de marée de [minutes] (les dates changent si on passe minuit). Hauteurs et coefficients restent. */
internal fun shiftMareeDays(days: List<MareeDayData>, minutes: Int): List<MareeDayData> {
    class T(val at: LocalDateTime, val e: MareeExtremum)
    val shifted = days.flatMap { day ->
        val date = LocalDate.parse(day.date)
        day.extrema.orEmpty().map { e ->
            val base = LocalDateTime(date, LocalTime(e.time.substringBefore(':').toInt(), e.time.substringAfter(':').toInt()))
            T(base.toInstant(TimeZone.UTC).plus(minutes, DateTimeUnit.MINUTE, TimeZone.UTC).toLocalDateTime(TimeZone.UTC), e)
        }
    }
    return shifted.groupBy { it.at.date }.entries.sortedBy { it.key }.map { (date, list) ->
        MareeDayData(date.toString(), list.sortedBy { it.at }.map { t ->
            t.e.copy(time = t.at.hour.toString().padStart(2, '0') + ":" + t.at.minute.toString().padStart(2, '0'))
        })
    }
}

/** Le marnage de référence du SHOM : un coefficient de 100 vaut 6,1 m de marnage à Brest. */
internal const val BREST_REFERENCE_RANGE_M = 6.1

/**
 * Les pleines mers de Brest avec leur coefficient estimé : marnage (pleine mer moins la moyenne des basses mers voisines)
 * divisé par [BREST_REFERENCE_RANGE_M], entre 20 et 120. Sert de coefficient de secours, repris par les ports voisins.
 */
internal fun brestCoefDays(times: List<LocalDateTime>, heights: List<Double?>): List<MareeDayData> {
    class T(val date: String, val time: String, val isHigh: Boolean, val height: Double)
    val all = tideDaysFromSeaLevel(times, heights, emptyList()).flatMap { day ->
        day.extrema.orEmpty().map { T(day.date, it.time, it.type == "PM", it.height) }
    }
    val withCoef = ArrayList<Pair<T, Int>>()
    for (i in all.indices) {
        if (!all[i].isHigh) continue
        val lows = listOfNotNull(all.getOrNull(i - 1)?.takeIf { !it.isHigh }, all.getOrNull(i + 1)?.takeIf { !it.isHigh })
        if (lows.isEmpty()) continue
        val range = all[i].height - lows.map { it.height }.average()
        withCoef += all[i] to (range / BREST_REFERENCE_RANGE_M * 100).roundToInt().coerceIn(20, 120)
    }
    return withCoef.groupBy { it.first.date }.map { (date, list) ->
        MareeDayData(date, list.map { (t, c) -> MareeExtremum(type = "PM", time = t.time, coef = c) })
    }.sortedBy { it.date }
}

private fun minutesOf(hhmm: String): Int {
    val parts = hhmm.split(':')
    return (parts.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (parts.getOrNull(1)?.toIntOrNull() ?: 0)
}

internal fun defaultHttpClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    // Délai max par requête (pas de socketTimeout : non géré par le moteur du navigateur).
    install(HttpTimeout) {
        requestTimeoutMillis = 20_000
    }
}

private fun JsonObject.utcOffset(): Int = this["utc_offset_seconds"]?.jsonPrimitive?.intOrNull ?: 0

private fun JsonObject.optArray(key: String): JsonArray? = this[key] as? JsonArray

// Valeur numérique à l'index i, null si absente, JSON null ou hors limites (≈ org.json isNull).
private fun JsonArray?.doubleAt(i: Int): Double? =
    (this?.getOrNull(i) as? kotlinx.serialization.json.JsonPrimitive)?.doubleOrNull

private fun ecmwfOkEarly(speed: Double, dir: Double) = !speed.isNaN() && !dir.isNaN()
