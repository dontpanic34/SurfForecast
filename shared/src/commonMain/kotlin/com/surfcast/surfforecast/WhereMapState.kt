package com.surfcast.surfforecast

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.Color
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Ce qu'on a touché. */
internal sealed class Touched {
    class Sector(val sector: MapSector) : Touched()
    class Spot(val spot: MapSpot) : Touched()
    class Sea(val lat: Double, val lon: Double) : Touched()
}

internal data class CardCell(val label: String, val value: String, val from: Float? = null, val color: Color = Refonte.Accent)
internal data class CardText(val title: String, val detail: String, val cells: List<CardCell>, val stars: Float? = null)
internal data class Advice(val title: String, val move: Boolean, val spot: MapSpot, val stars: Float)

/** Une étiquette à toucher sur la carte. */
internal class SpotHit(val spot: MapSpot, val l: Float, val r: Float, val y: Float)

/** L'état de la carte « Où surfer » : où on est, quelle heure, ce qui est montré et touché. Mesures en dp. */
@OptIn(ExperimentalTime::class)
internal class WhereMapState(val prefs: KeyValueStore, private val scope: CoroutineScope, private val conditions: SpotConditions) {
    var home by mutableStateOf<MapSpot?>(null, androidx.compose.runtime.referentialEqualityPolicy())
    /** Ouverte depuis la carte de l'accueil : la carte part sur la côte de ce spot, à son heure, et « retour » referme la page. */
    var from: HomeMapRequest? = null
    var favorites by mutableStateOf<List<MapSpot>>(emptyList())
    var windUnit by mutableStateOf("km/h")
    var site by mutableStateOf<ForecastSite?>(null)

    var w by mutableFloatStateOf(0f)
        private set
    var h by mutableFloatStateOf(0f)
        private set
    var density = 1f
    var rootX = 0f

    var view by mutableStateOf(SeaMapView(mercatorX(-9.0), mercatorY(42.0), 4.6))
        private set
    var mode by mutableStateOf(MapMode.SWELL)
        private set
    var waveModel by mutableStateOf(WhereMapSource.AVERAGE)
        private set
    var windModel by mutableStateOf(WhereMapSource.AVERAGE)
        private set
    val model: String get() = if (mode.kind == "vent") windModel else waveModel
    val grids = mutableStateMapOf<String, SeaGrid>()
    private var missing by mutableStateOf(setOf<String>())
    var reload by mutableIntStateOf(0)

    val today: LocalDate = nowLocalDateTime().date
    private val midnightS = today.atStartOfDayIn(TimeZone.currentSystemDefault()).epochSeconds
    var day by mutableIntStateOf(0)
    var hour by mutableDoubleStateOf(0.0)
    var playing by mutableStateOf(false)
    var speed by mutableIntStateOf(1)

    var legendOpen by mutableStateOf(true)
    var visibleStops by mutableStateOf<List<Int>>(emptyList())
    var modelsOpen by mutableStateOf(false)
    var modesOpen by mutableStateOf(false)
    var sheetOpen by mutableStateOf(false)
    var touched by mutableStateOf<Touched?>(null)
    /** Le secteur ouvert par un bouton, tant qu'on ne déplace pas la carte : il donne le titre. */
    private var opened by mutableStateOf<MapSector?>(null)

    /** Les barres de l'écran, où la carte n'écrit rien. */
    val panels = mutableStateMapOf<String, Box4>()
    var hits: List<SpotHit> = emptyList()
    private var flight: Job? = null
    private var placed = false

    init { goNow() }

    // --- Temps

    private fun nowHours() = (Clock.System.now().epochSeconds - midnightS) / 3600.0

    /** Maintenant, à l'heure pleine la plus proche comme partout dans l'appli : la carte montre les mêmes chiffres. */
    fun goNow() {
        val t = nowHours().roundToInt().toDouble().coerceIn(0.0, 167.9)
        day = (t / 24).toInt()
        hour = t % 24
        playing = false
    }

    val isNow: Boolean by derivedStateOf { abs(day * 24 + hour - nowHours()) < 1 }
    val hourShown: Int by derivedStateOf { hour.toInt() }
    val date: LocalDate get() = today.plus(day, DateTimeUnit.DAY)
    val epochS: Double get() = midnightS + (day * 24 + hour) * 3600
    /** L'heure dessinée : par pas de cinq minutes (fois la vitesse), pour ne pas tout recalculer à chaque image pendant la lecture. */
    val drawnS: Double by derivedStateOf { (300 * speed).let { (epochS / it).roundToLong() * it.toDouble() } }

    fun dayName(i: Int): String = today.plus(i, DateTimeUnit.DAY).let { d ->
        frenchShortDayName(d).removeSuffix(".").replaceFirstChar { it.uppercase() } + " " + d.day
    }

    /** Lecture : deux heures par seconde. Vues larges, les jours s'enchaînent ; façade et secteur, la journée tourne en boucle. */
    fun advance(seconds: Double) {
        var next = hour + seconds * 2 * speed
        if (next >= 24) {
            next -= 24
            if (view.level < 2) day = (day + 1) % 7
        }
        hour = next
    }

    // --- Prévisions

    /** La première ligne des modèles : « Surflog » (nos modèles réunis), ou le site choisi dans les réglages. */
    fun modelName(model: String): String = if (model == WhereMapSource.AVERAGE) site?.label ?: WhereMapSource.OURS else tr(model)

    /** Le fichier de la mer pour ce choix : avec un site, celui du modèle le plus proche. */
    fun fileOf(kind: String, model: String): String =
        site?.takeIf { model == WhereMapSource.AVERAGE }?.let { if (kind == "vent") it.mapWind else it.mapWaves } ?: model

    private fun key(kind: String, model: String) = "$kind-${fileOf(kind, model)}"
    fun gridOf(kind: String): SeaGrid? = grids[key(kind, if (kind == "vent") windModel else waveModel)]
    val grid: SeaGrid? get() = gridOf(mode.kind)
    val gridFailed: Boolean get() = grid == null && key(mode.kind, model) in missing

    suspend fun loadGrid(client: HttpClient, kind: String, model: String) {
        val k = key(kind, model)
        if (k in grids) return
        val g = WhereMapSource.load(client, kind, fileOf(kind, model), Clock.System.now().epochSeconds)
        if (g != null) { grids[k] = g; missing = missing - k } else missing = missing + k
    }

    fun pickModel(m: String) {
        if (mode.kind == "vent") windModel = m else waveModel = m
        modelsOpen = false
    }

    fun pickMode(m: MapMode) {
        mode = m
        visibleStops = emptyList()
        touched = null
        closeMenus()
    }

    fun closeMenus() { modelsOpen = false; modesOpen = false }

    fun at(spot: MapSpot): SpotAt? = conditions.at(spot.name, date, hourShown, waveModel, windModel)

    // --- Spots

    val country: MapCountry by derivedStateOf { countryAt(view) }
    val sector: MapSector by derivedStateOf {
        opened ?: nearestSector(view.x + 45 / view.scale, view.y - 30 / view.scale).first
    }

    private fun homeIn(c: MapCountry) = home?.takeIf { it.country == c.name }

    /** Les spots comparés dans le pays affiché, avec celui de l'appli s'il y est. */
    private fun compared(c: MapCountry): List<MapSpot> = (MAP_SPOTS.filter { it.country == c.name } + listOfNotNull(homeIn(c))).distinctBy { it.name }

    private fun sectorSpots(s: MapSector): List<MapSpot> = s.spots.mapNotNull { mapSpotNamed(it.name) }

    /** Les spots dessinés à ce zoom : repères, puis spots principaux et favoris, puis tous ceux du secteur. */
    val drawn: List<MapSpot> by derivedStateOf {
        when (view.level) {
            0 -> emptyList()
            1 -> MAP_LANDMARKS
            2 -> (MAP_SPOTS.filter { it.main } + favorites).distinctBy { it.name }
            else -> (sectorSpots(sector) + MAP_SPOTS + favorites).distinctBy { it.name }
        }
    }

    /** Les spots dont la prévision sert à l'écran affiché. */
    val neededSpots: List<String> by derivedStateOf {
        val t = touched
        val base = when (view.level) {
            0 -> emptyList()
            1 -> MAP_LANDMARKS
            2 -> MAP_SPOTS.filter { it.main } + favorites + compared(country)
            else -> sectorSpots(sector) + (MAP_SPOTS + favorites).filter { abs(it.x - view.x) * view.scale < w && abs(it.y - view.y) * view.scale < h }
        }
        (base + if (t is Touched.Sector) sectorSpots(t.sector) else emptyList()).map { it.name }.distinct()
    }

    val ranking: List<Pair<MapSpot, SpotAt>> by derivedStateOf { rank(compared(country)) }

    private fun rank(spots: List<MapSpot>) = spots.mapNotNull { sp -> at(sp)?.let { sp to it } }
        .sortedWith(compareByDescending<Pair<MapSpot, SpotAt>> { it.second.stars }.thenByDescending { it.second.heightM })

    val advice: Advice? by derivedStateOf {
        val best = ranking.firstOrNull() ?: return@derivedStateOf null
        val here = homeIn(country)?.let { h -> ranking.firstOrNull { it.first.name == h.name } }
        when (countryAdvice(best.second.stars, here?.second?.stars)) {
            CountryAdvice.BEST -> Advice("Meilleur ${country.inIt} :", false, best.first, best.second.stars)
            CountryAdvice.STAY -> Advice("Reste à", false, here!!.first, here.second.stars)
            CountryAdvice.MOVE -> Advice("Ça vaut le déplacement", true, best.first, best.second.stars)
        }
    }

    // --- Textes

    fun windText(kmh: Int) = SurfUnitsHelper.formatWindValue(kmh, windUnit) + " " + SurfUnitsHelper.getWindUnitSymbol(windUnit)
    val unit: String get() = if (mode == MapMode.WIND) SurfUnitsHelper.getWindUnitSymbol(windUnit) else mode.unit

    /** Une valeur de la carte sans son unité : « 2,4 », « 12 ». */
    fun amountText(v: Float): String = when (mode) {
        MapMode.SWELL -> heightText(v.toDouble()).removeSuffix(",0")
        MapMode.PERIOD -> v.roundToInt().toString()
        MapMode.WIND -> SurfUnitsHelper.formatWindValue(v.toDouble(), windUnit)
    }

    private fun windHead() = "Vent (${SurfUnitsHelper.getWindUnitSymbol(windUnit)})"

    private fun spotCells(c: SpotAt) = listOf(
        CardCell(if (c.offshore) "Au large" else "Au bord", heightText(c.heightM) + " m"),
        CardCell("Période", "${c.periodS.roundToInt()} s"),
        CardCell(windHead(), SurfUnitsHelper.formatWindValue(c.windKmh, windUnit), c.windFrom, c.windColor)
    )

    /** Le texte de l'encart : à l'heure choisie, pour le secteur, le spot ou la zone de mer. */
    fun card(t: Touched, zone: MapZone?): CardText = when (t) {
        is Touched.Spot -> at(t.spot).let { c -> CardText(t.spot.label, tr(t.spot.zone), c?.let { spotCells(it) } ?: waiting(), c?.stars) }
        is Touched.Sector -> {
            val all = sectorSpots(t.sector)
            val best = rank(all).firstOrNull()
            CardText(
                tr(t.sector.name), if (all.size == 1) "1 spot" else "${all.size} spots",
                if (best == null) waiting() else listOf(CardCell("Meilleur spot", best.first.label)) + spotCells(best.second)
            )
        }
        is Touched.Sea -> seaCard(t, zone)
    }

    private fun waiting() = listOf(CardCell("Prévision", tr("en chargement")))

    private fun seaCard(t: Touched.Sea, zone: MapZone?): CardText {
        val quarter = (epochS / 900).roundToLong() * 900.0
        val sea = gridOf("vagues")?.at(quarter)
        val air = gridOf("vent")?.at(quarter)
        // La valeur du mode reste entre les deux lignes de la zone, comme le titre.
        fun of(m: MapMode, from: SeaNow?): Float? = from?.read(m.variable, t.lat, t.lon)?.let { v ->
            if (m == mode && zone != null && !zone.outside) v.coerceIn(zone.min, maxOf(zone.min, zone.max)) else v
        }
        val here = of(mode, if (mode.kind == "vent") air else sea) ?: 0f
        val low = amountText(zone?.takeIf { !it.outside }?.min ?: here)
        val high = amountText(zone?.takeIf { !it.outside }?.max ?: here)
        val cells = buildList {
            of(MapMode.SWELL, sea)?.let { add(CardCell("Houle", heightText(it.toDouble()) + " m")) }
            of(MapMode.PERIOD, sea)?.let { add(CardCell("Période", "${it.roundToInt()} s")) }
            sea?.heading(t.lat, t.lon)?.let { add(CardCell("Direction", tr("vers " + TOWARDS[(((90 + it) % 360 + 360) % 360 / 45).roundToInt() % 8]))) }
            of(MapMode.WIND, air)?.let { v ->
                add(CardCell(windHead(), SurfUnitsHelper.formatWindValue(v.toDouble(), windUnit), ((270 + air!!.heading(t.lat, t.lon)) % 360 + 360) % 360))
            }
        }
        return CardText("${tr(mode.title)} " + (if (low == high) high else "$low ${tr("à")} $high") + " $unit", "", cells)
    }

    /** Quand la houle touchée au large arrive au spot de référence : son nom et « vers dim. 15 h », à 3 h près ; null si elle n'y va pas. */
    fun arrival(t: Touched.Sea, isSea: (Double, Double) -> Boolean): Pair<String, String>? {
        val spot = home ?: return null
        if (mode.kind == "vent") return null
        val sea = gridOf("vagues")?.at((epochS / 900).roundToLong() * 900.0) ?: return null
        val peak = sea.read(SeaVar.PERIOD, t.lat, t.lon) * if (waveModel == "GFS") 1.0 else SwellArrival.PEAK_RATIO
        val travel = SwellArrival.hours(t.lat, t.lon, spot.spot.latitude, spot.spot.longitude, sea.heading(t.lat, t.lon) + 90.0, peak, isSea) ?: return null
        val hour = (((epochS - midnightS) / 3600 + travel) / 3).roundToInt() * 3
        val day = today.plus(hour / 24, DateTimeUnit.DAY)
        val name = if (favorites.any { it.name == spot.name }) "${tr("Chez toi")} (${spot.label})" else spot.label
        return name to "${tr("vers")} ${frenchShortDayName(day)} ${hour % 24} h"
    }

    // --- Déplacements

    fun resize(width: Float, height: Float) {
        if (width == w && height == h) return
        w = width
        h = height
        if (!placed) {
            placed = true
            restore()
            view = oceanView()
            from?.let { openOn(it) }
        }
        view = clampView(view, w, h)
    }

    /** Au zoom x3 sur la côte du spot, la houle à l'heure choisie sur l'accueil. */
    private fun openOn(request: HomeMapRequest) {
        mode = MapMode.SWELL
        val days = (request.time.date.toEpochDays() - today.toEpochDays()).toInt()
        if (days in 0..6) { day = days; hour = request.time.hour.toDouble() }
        val spot = SurfDatabase.findSpotByName(request.spot) ?: return
        val sector = nearestSector(mercatorX(spot.longitude), mercatorY(spot.latitude)).first
        opened = sector
        view = sectorView(sector, w, h)
    }

    fun stopFlight() { flight?.cancel(); flight = null }

    private fun fly(to: SeaMapView) {
        stopFlight()
        val from = view
        flight = scope.launch {
            val start = withFrameNanos { it }
            var p = 0.0
            while (p < 1) {
                p = ((withFrameNanos { it } - start) / 650e6).coerceIn(0.0, 1.0)
                val e = p * p * (3 - 2 * p)
                val z = from.z + (to.z - from.z) * e
                val f = if (abs(to.z - from.z) < .01) e else (1 - 2.0.pow(-(z - from.z))) / (1 - 2.0.pow(-(to.z - from.z)))
                view = if (p >= 1) to else SeaMapView(from.x + (to.x - from.x) * f, from.y + (to.y - from.y) * f, z)
            }
            flight = null
        }
    }

    fun zoomAt(px: Float, py: Float, zoom: Double) {
        val g = MapFrameGeo(view, w, h)
        val ax = g.mx(px)
        val ay = g.my(py)
        // Au large, pas de zoom jusqu'au secteur : il n'y aurait que du bleu, sans houle ni spot.
        val coast = MAP_SPOTS.any { abs(it.x - ax) * view.scale < w && abs(it.y - ay) * view.scale < h }
        val next = view.copy(z = zoom.coerceIn(2.85, if (coast || view.level == 3) 11.0 else 7.9))
        opened = null
        view = clampView(next.copy(x = ax - (px - w / 2) / next.scale, y = ay - (py - h / 2) / next.scale), w, h)
    }

    /** Glisse la carte ; vrai si le bord ouest de l'Europe est passé : la vue Atlantique prend la suite. */
    fun drag(dx: Float, dy: Float, pinch: Boolean = false): Boolean {
        opened = null
        view = clampView(view.copy(x = view.x - dx / view.scale, y = view.y - dy / view.scale), w, h)
        if (pinch || dx <= 0 || view.ocean || MapFrameGeo(view, w, h).lon(0f) > OCEAN_EDGE) return false
        fly(oceanView())
        return true
    }

    /** Le niveau au-dessus ; faux à l'Atlantique (la page se ferme alors). */
    fun back(): Boolean {
        if (sheetOpen) { sheetOpen = false; return true }
        if (from != null) return false
        when (view.level) {
            3 -> fly(countryView(country, h))
            2 -> fly(europeView(h))
            1 -> fly(oceanView())
            else -> return false
        }
        return true
    }

    fun goSector(s: MapSector) {
        opened = s
        touched = null
        sheetOpen = false
        fly(sectorView(s, w, h))
    }

    /** Le chevron d'un secteur : sa page en Aquitaine ([openSector]), le zoom x3 ailleurs. */
    fun openTouchedSector(s: MapSector) {
        if (sectorById(s.id) != null) openSector(s.id) else goSector(s)
    }

    /** Un spot du classement : son secteur, avec l'encart du spot. */
    fun showSpot(spot: MapSpot) {
        goSector(spot.sector)
        touched = Touched.Spot(spot)
    }

    /** Les boutons x0,5 à x3. */
    fun zoomTo(n: Int) {
        sheetOpen = false
        if (n == 0) return fly(oceanView())
        if (n == 1) return fly(europeView(h))
        val sel = (touched as? Touched.Sector)?.sector ?: (touched as? Touched.Spot)?.spot?.sector
        opened?.let { if (n == 3 && view.level == 3 && sel == null) return goSector(it) }
        val wide = view.level < 2
        val g = MapFrameGeo(view, w, h)
        fun far(m: MapSpot) = hypot(m.x - view.x, m.y - view.y)
        // Le spot de l'appli d'abord, puis un favori à l'écran, puis le spot le plus proche du centre.
        val spot = (listOfNotNull(home) + favorites.sortedBy { far(it) }).firstOrNull { wide || (g.px(it.x) in 0f..w && g.py(it.y) in 0f..h) }
            ?: MAP_SPOTS.minBy { far(it) }
        if (n == 2) {
            val name = sel?.country ?: if (wide) spot.country else country.name
            return fly(countryView(MAP_COUNTRIES.first { it.name == name }, h))
        }
        goSector(sel ?: spot.sector)
    }

    // --- Toucher

    /** Un toucher allume un secteur, un spot (au zoom x3) ou une zone de mer ; il ne zoome pas. */
    fun tap(x: Float, y: Float, field: MapField?) {
        if (sheetOpen) { sheetOpen = false; return }
        val g = MapFrameGeo(view, w, h)
        // Si l'encart doit cacher l'endroit touché, la carte remonte juste ce qu'il faut.
        val limit = h - 255
        fun reveal() { if (y > limit) fly(view.copy(y = view.y + (y - limit + 20) / view.scale)) }
        hits.firstOrNull { x >= it.l && x <= it.r && abs(y - it.y) < 17 }?.let {
            touched = if (view.level == 3) Touched.Spot(it.spot) else Touched.Sector(it.spot.sector)
            return reveal()
        }
        val (near, d) = nearestSector(g.mx(x), g.my(y))
        val away = d * view.scale
        val sea = field?.isSea(x, y) ?: false
        if (away < (if (view.ocean) 12 else 30) || (!sea && away < 130)) {
            touched = Touched.Sector(near)
            return reveal()
        }
        if (!sea || field == null || grid == null) { touched = null; return }
        val (qx, qy) = field.highSide(x, y)
        touched = Touched.Sea(g.lat(qy), g.lon(qx))
        reveal()
    }

    // --- Rouvrir la carte avec les mêmes choix

    fun saved(): String = listOf(view.x, view.y, view.z, mode.name, waveModel, windModel).joinToString(";")

    /** Ce que montre la carte et les modèles choisis ; la vue, elle, repart toujours de x0,5. */
    private fun restore() {
        val f = prefs.getString(PREF, null)?.split(';')?.takeIf { it.size == 6 } ?: return
        mode = MapMode.entries.firstOrNull { it.name == f[3] } ?: return
        if (f[4] in WhereMapSource.models("vagues")) waveModel = f[4]
        if (f[5] in WhereMapSource.models("vent")) windModel = f[5]
    }

    companion object {
        const val PREF = "where_map_view"
        private val TOWARDS = arrayOf("le nord", "le nord-est", "l'est", "le sud-est", "le sud", "le sud-ouest", "l'ouest", "le nord-ouest")
    }
}
