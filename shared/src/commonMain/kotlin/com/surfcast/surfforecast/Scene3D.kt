package com.surfcast.surfforecast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/** La mer et le ciel en 3D : fournis par la plateforme (Android), posés par l'encart de la journée. */
object Sea3DHost {
    /** (la journée en JSON, l'heure choisie, la place). */
    var content: (@Composable (day: String, hour: Int, modifier: Modifier) -> Unit)? = null
    /** La 3D ne marche pas sur ce téléphone : l'encart garde sa disposition, avec le fond « Scène » en images. */
    var failed by mutableStateOf(false)
    /** Oublier les échecs passés, quand la personne rechoisit « 3D ». */
    var retry: () -> Unit = {}
    /** Longer la côte : [pan] suit le doigt (en largeurs d'écran), [fling] laisse filer (largeurs d'écran par milliseconde). */
    var pan: (Float) -> Unit = {}
    var fling: (Float) -> Unit = {}
    /** 0 : vue du ciel, 1 : dune, 2 : bord (les pieds dans le sable). */
    var zoom: (Float) -> Unit = {}
    /** Vue du ciel : pivoter la caméra autour du bord de plage (radians). */
    var turn: (Float) -> Unit = {}
}

/** Un bloc que la personne déplace et agrandit : son centre en millièmes de la scène (-1 : sa place d'origine) et sa taille en %. */
class SceneItem(val key: String) {
    var x by mutableStateOf(-1)
    var y by mutableStateOf(-1)
    var pct by mutableStateOf(100)
}

/**
 * Le fond 3D de l'affichage Simple : tailles des trois parties de l'écran (webcam, 3D, courbes) et place des blocs Houle, Vent
 * et Période. Tout est gardé d'une ouverture à l'autre.
 */
object Scene3D {
    const val MIN_PCT = 50
    const val MAX_PCT = 115
    const val MIN_CAM = 70f
    const val MIN_SCENE = 170f
    const val MIN_CURVES = 80f
    const val DEFAULT_CURVES = 118f

    /** La ligne de chiffres posée sur le sable : vent, houle, marée. Elle se déplace et change de taille d'un bloc. */
    val stats = SceneItem("sable")
    private val items = listOf(stats)

    /** La hauteur de la caméra : 0 vue du ciel, 1 dune, 2 bord. */
    var zoom by mutableStateOf(1f)
    /** La vue 2D (l'estampe) à la place de la 3D : le choix de la personne, gardé d'une ouverture à l'autre. */
    var flat by mutableStateOf(false)
    /** L'angle du pivot en vue du ciel (radians), le même que dans la page : il dit quel sens du doigt longe la côte. */
    var cap = 0f
    /** La place de la scène à l'écran, pour que le zoom de l'appli la laisse tranquille. */
    var rect: androidx.compose.ui.geometry.Rect? = null

    /** Le bloc en cours de réglage (appui long) ; null : la scène est au repos. */
    var editing by mutableStateOf<SceneItem?>(null)

    /** Hauteur de la webcam (dp) ; 0 : la taille choisie dans l'engrenage. */
    var camDp by mutableStateOf(0f)
    var sceneDp by mutableStateOf(300f)
    var curvesDp by mutableStateOf(DEFAULT_CURVES)

    /** Le fond 3D est affiché (page Jour de l'affichage Simple). */
    val active: Boolean get() = SkyGraphSettings.simpleView && SkyGraphSettings.simpleTab == "day" && SkyGraphSettings.simpleBg == "3"

    fun load(get: (String, Int) -> Int) {
        for (i in items) {
            i.x = get("s3d_${i.key}_x", -1).coerceIn(-1, 1000)
            i.y = get("s3d_${i.key}_y", -1).coerceIn(-1, 1000)
            i.pct = get("s3d_${i.key}_pct", 100).coerceIn(MIN_PCT, MAX_PCT)
        }
        zoom = get("s3d_zoom", 100).coerceIn(0, 200) / 100f
        flat = get("s3d_flat", 0) != 0
        camDp = get("s3d_cam_dp", 0).coerceIn(0, 600).toFloat()
        sceneDp = get("s3d_scene_dp", 300).coerceIn(MIN_SCENE.toInt(), 900).toFloat()
        curvesDp = get("s3d_curves2_dp", (get("s3d_curves_dp", 150) * DEFAULT_CURVES / 150f).roundToInt()).coerceIn(MIN_CURVES.toInt(), 500).toFloat()
    }

    fun save(i: SceneItem) {
        SkyGraphSettings.persist("s3d_${i.key}_x", i.x)
        SkyGraphSettings.persist("s3d_${i.key}_y", i.y)
        SkyGraphSettings.persist("s3d_${i.key}_pct", i.pct)
    }

    fun resetItems() { for (i in items) { i.x = -1; i.y = -1; i.pct = 100; save(i) } }

    /** Glisser la poignée sous la webcam : ce que la webcam gagne, la 3D le perd. [shown] : la hauteur actuelle de la webcam. */
    fun dragCam(shown: Float, dy: Float) {
        val d = dy.coerceIn(min(0f, MIN_CAM - shown), max(0f, sceneDp - MIN_SCENE))
        camDp = shown + d; sceneDp -= d
    }

    /** Glisser la poignée au-dessus des courbes : vers le haut, les courbes grandissent et la 3D rétrécit. */
    fun dragCurves(dy: Float) {
        val d = dy.coerceIn(min(0f, MIN_SCENE - sceneDp), max(0f, curvesDp - MIN_CURVES))
        curvesDp -= d; sceneDp += d
    }

    fun saveSizes() {
        SkyGraphSettings.persist("s3d_cam_dp", camDp.roundToInt())
        SkyGraphSettings.persist("s3d_curves2_dp", curvesDp.roundToInt())
        saveScene()
    }

    fun chooseFlat(v: Boolean) { flat = v; SkyGraphSettings.persist("s3d_flat", if (v) 1 else 0) }

    fun saveZoom() = SkyGraphSettings.persist("s3d_zoom", (zoom * 100).roundToInt())

    fun saveScene() = SkyGraphSettings.persist("s3d_scene_dp", sceneDp.roundToInt())

    fun resetSizes() { camDp = 0f; curvesDp = DEFAULT_CURVES; saveSizes() }
}

/** Hauteur de la vague au moment de casser : la loi de Komar et Gaughan, calée comme « Au bord » sur Montalivet (1,3 m à 14 s donne 1,6 m). */
internal fun breakingHeight(heightM: Double, periodS: Double): Double =
    if (heightM <= 0.0 || periodS <= 0.0) 0.0 else 1.6 * (periodS * heightM * heightM / (14.0 * 1.3 * 1.3)).pow(0.4)

/** La meilleure plage de la journée, entre le lever et le coucher : (première heure, heure de fin), ou null si rien n'est « Bon ». */
internal fun bestWindow(hours: List<Int>, bands: List<ScoreBand>, sunrise: Float, sunset: Float): Pair<Int, Int>? {
    fun rank(b: ScoreBand) = when (b) { ScoreBand.GOOD -> 1; ScoreBand.VERY_GOOD -> 2; ScoreBand.EXCELLENT -> 3; else -> 0 }
    val r = hours.indices.map { if (hours[it] + 0.5f in sunrise..sunset) rank(bands[it]) else 0 }
    val best = r.maxOrNull() ?: 0
    if (best == 0) return null
    var a = r.indexOf(best); var b = a
    while (a > 0 && r[a - 1] > 0) a--
    while (b < r.lastIndex && r[b + 1] > 0) b++
    return hours[a] to hours[b] + 1
}

/** Les quatre marées autour de l'heure [q] : [marks] dans l'ordre, la prochaine, et la part déjà écoulée depuis la précédente. */
internal class TideWindow(val marks: List<TideMark>, val next: TideMark, val done: Float)

internal fun tideWindow(day: List<TideMark>, q: Float): TideWindow? {
    if (day.isEmpty()) return null
    val l = day.sortedBy { it.hour }.toMutableList()
    // Après la dernière marée du jour : la suivante, environ 6 h 12 plus tard.
    while (l.size < 4 || l.last().hour <= q) l += TideMark(l.last().hour + 6.21f, !l.last().high)
    val p = l.indexOfFirst { it.hour > q }
    val first = max(0, p - 3)
    val before = l.getOrNull(p - 1)?.hour ?: (l[p].hour - 6.21f)
    return TideWindow(l.subList(first, first + 4).toList(), l[p], ((q - before) / (l[p].hour - before)).coerceIn(0f, 1f))
}

/** Hauteur d'une houle sur la courbe, en parts de 0 à 1 : l'écart entre 3 et 5 m est resserré, au-delà de 5 m la courbe ne monte plus. */
internal fun swellScale(h: Double): Float = ((330 * min(h, 3.0) + 125 * max(0.0, min(h, 5.0) - 3)) / 1240).toFloat()

/** La journée telle que la scène 3D la lit : 24 valeurs par série (une heure absente reprend la plus proche). */
internal fun seaDayJson(
    key: String, hours: List<HourlyUiModel>, selectedHour: Int, sunrise: Float, sunset: Float, beachFacing: Int?, tides: List<TideMark>, town: String = "", coef: Int? = null
): String {
    val at = (0..23).map { h -> hours.minByOrNull { abs(it.rawTime.hour - h) } }
    fun num(v: Double) = ((v * 100).roundToInt() / 100.0).toString()
    fun serie(f: (HourlyUiModel) -> Double) = at.joinToString(",", "[", "]") { num(it?.let(f) ?: 0.0) }
    val safeKey = key.filter { it.isLetterOrDigit() || it == ' ' || it == '-' }
    return buildString {
        append("{\"cle\":\"").append(safeKey).append("\",\"heure\":").append(selectedHour)
        append(",\"h\":").append(serie { it.waveHeight.coerceIn(0.05, 12.0) })
        append(",\"p\":").append(serie { it.wavePeriod.coerceIn(4.0, 22.0) })
        append(",\"wind\":").append(serie { windFeelKmh(it).toDouble() })
        append(",\"raf\":").append(serie { it.windGustKmh.toDouble() })
        append(",\"dir\":").append(serie { ((SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(it.windDirectionStr)) + 180f) % 360f).toDouble() })
        append(",\"cover\":").append(serie { it.cloudCover.toDouble() })
        append(",\"rain\":").append(serie { rainAmountForCode(it.weatherCode).toDouble().coerceIn(0.0, 1.0) })
        append(",\"lever\":").append(num(sunrise.toDouble())).append(",\"coucher\":").append(num(sunset.toDouble()))
        append(",\"face\":").append(beachFacing ?: 270).append(",\"ville\":\"").append(town).append('"')
        append(",\"maree\":").append(tides.joinToString(",", "[", "]") { "[" + num(it.hour.toDouble()) + "," + (if (it.high) 1 else 0) + "]" })
        // La mer monte et descend plus ou moins selon le coefficient ; sans coefficient, une marée moyenne.
        if (coef != null) append(",\"coef\":").append(coef)
        append("}")
    }
}

/** Clé d'une journée : quand elle change, la scène se place d'un coup au lieu de glisser. */
internal fun seaDayKey(spot: String, date: LocalDate): String = "$spot $date"

/** Une plage photographiée du ciel : son fichier (assets/villes) et la direction que regarde le rivage, mesurée sur l'image. */
private class SeaTown(val key: String, val facing: Int?)

/**
 * Les spots français, fabriqués par docs/maquettes/journee-3d/cote (photo, relief et bâtiments IGN). Les trois premières plages, plus
 * anciennes, ont été cadrées sur l'orientation de la base : elles la gardent.
 */
private val SEA_TOWNS: Map<String, SeaTown> = mapOf(
    "montalivet" to SeaTown("montalivet", null), "soulac" to SeaTown("soulac", null), "le verdon" to SeaTown("verdon", null),
    "l'amélie" to SeaTown("l_amelie", 286), "le gurp" to SeaTown("le_gurp", 283), "hourtin" to SeaTown("hourtin", 276),
    "carcans" to SeaTown("carcans", 275), "lacanau" to SeaTown("lacanau", 275), "le porge" to SeaTown("le_porge", 276),
    "la jenny" to SeaTown("la_jenny", 279), "le grand crohot" to SeaTown("le_grand_crohot", 277), "le truc vert" to SeaTown("le_truc_vert", 277),
    "le cap ferret" to SeaTown("le_cap_ferret", 274), "la salie" to SeaTown("la_salie", 270), "biscarrosse" to SeaTown("biscarrosse", 275),
    "mimizan" to SeaTown("mimizan", 278), "contis" to SeaTown("contis", 279), "vielle-saint-girons" to SeaTown("vielle_saint_girons", 283),
    "moliets" to SeaTown("moliets", 281), "messanges" to SeaTown("messanges", 283), "hossegor" to SeaTown("hossegor", 281),
    "capbreton" to SeaTown("capbreton", 285), "seignosse" to SeaTown("seignosse", 276), "tarnos" to SeaTown("tarnos", 297),
    "boucau" to SeaTown("boucau", 292), "anglet" to SeaTown("anglet", 298), "biarritz" to SeaTown("biarritz", 320),
    "bidart" to SeaTown("bidart", 297), "guéthary" to SeaTown("guethary", 335), "saint-jean-de-luz" to SeaTown("saint_jean_de_luz", 331),
    "hendaye" to SeaTown("hendaye", 354), "la tranche-sur-mer" to SeaTown("la_tranche_sur_mer", 167), "longeville" to SeaTown("longeville", 219),
    "jard-sur-mer" to SeaTown("jard_sur_mer", 183), "les sables-d'olonne" to SeaTown("les_sables_d_olonne", 234), "saint-gilles-croix-de-vie" to SeaTown("saint_gilles_croix_de_vie", 236),
    "la torche" to SeaTown("la_torche", 296), "gâvres" to SeaTown("gavres", 168), "quiberon" to SeaTown("quiberon", 256),
    "porspoder" to SeaTown("porspoder", 281), "morgat" to SeaTown("morgat", 100),
)

/** La mention demandée par la licence des données de l'IGN, écrite sur la vue. */
internal const val SEA_TOWN_CREDIT = "© IGN"

/** La ville photographiée du ciel pour ce spot (assets/villes), ou "" : la vue du ciel n'existe que là. */
internal fun seaTown(spot: String): String = spot.trim().lowercase().let {
    when {
        it.startsWith("montalivet") -> "montalivet"
        it.startsWith("soulac") -> "soulac"
        it.startsWith("le verdon-") || it.startsWith("le verdon sur") -> "verdon"
        else -> SEA_TOWNS[it]?.key.orEmpty()
    }
}

/** La direction que regarde le rivage de cette ville dans la scène, ou null : on garde alors celle du spot. */
internal fun seaTownFacing(town: String): Int? = SEA_TOWNS.values.firstOrNull { it.key == town }?.facing

/** Icône « tempête » : rafales de 90 km/h et plus. */
internal const val STORM_WIND = "T"
internal const val STORM_GUST = 90

private const val MOON = "🌙"
private fun weatherWeight(x: String) = when (x) { STORM_WIND -> 5; "⛈️" -> 4; "🌧️", "❄️" -> 3; else -> 1 }
private fun cloudRank(x: String) = when (x) { "☀️" -> 0; "🌤️" -> 1; else -> 2 }

/** Le temps d'une heure, en peu de familles : c'est le changement qui compte, pas la nuance. */
internal fun weatherKind(h: HourlyUiModel, sunrise: Float, sunset: Float): String {
    val t = h.rawTime.hour + 0.5f
    return when {
        h.windGustKmh >= STORM_GUST -> STORM_WIND
        h.weatherCode >= 95 -> "⛈️"
        h.weatherCode in setOf(71, 73, 75, 77, 85, 86) -> "❄️"
        rainAmountForCode(h.weatherCode) > 0f || h.precipitationMm >= 0.2 -> "🌧️"
        h.weatherCode == 45 || h.weatherCode == 48 -> "🌫️"
        t < sunrise - 0.5f || t > sunset + 0.5f -> if (h.cloudCover < 50) MOON else "☁️"
        h.cloudCover < 30 -> "☀️"
        h.cloudCover < 70 -> "🌤️"
        else -> "☁️"
    }
}

/**
 * Les icônes de météo de la journée : (place en cases, icône). Une icône au milieu de chaque période de même temps ; une heure sans
 * danger isolée rejoint sa voisine (jamais la pluie, l'orage ni la tempête) ; répétée si la période est longue ; jamais deux collées
 * (la plus grave gagne) ; au moins quatre par jour quand la place le permet.
 */
internal fun weatherMarks(cells: List<TimeCell>, hours: List<HourlyUiModel>, sunrise: Float, sunset: Float): List<Pair<Float, String>> {
    class P(val k: Int, var x: String, var n: Int)
    if (cells.isEmpty()) return emptyList()
    fun join(l: List<P>): MutableList<P> {
        val out = ArrayList<P>()
        for (q in l) { val d = out.lastOrNull(); if (d != null && d.x == q.x) d.n += q.n else out += P(q.k, q.x, q.n) }
        return out
    }
    var p = join(cells.mapIndexed { k, c ->
        val all = (c.first..c.last).map { weatherKind(hours[it], sunrise, sunset) }
        P(k, all.maxBy { weatherWeight(it) }.takeIf { weatherWeight(it) > 1 } ?: weatherKind(hours[c.representativeIndex()], sunrise, sunset), 1)
    })
    while (p.size >= 2) {
        val a = p.indexOfFirst { weatherWeight(it.x) == 1 && it.x != MOON && it.n == 1 && cells[it.k].size == 1 }
        if (a < 0) break
        val m = p[a]
        fun cost(b: P?) = when {
            b == null -> 99f
            b.x == MOON -> 50f
            weatherWeight(b.x) > 1 -> 20f
            else -> abs(cloudRank(b.x) - cloudRank(m.x)) + b.n / 100f
        }
        val b = if (cost(p.getOrNull(a - 1)) <= cost(p.getOrNull(a + 1))) a - 1 else a + 1
        val v = p[b]; val first = p[min(a, b)]
        val x = if (v.n > m.n || weatherWeight(v.x) > 1 || v.x == MOON) v.x else if (cloudRank(v.x) > cloudRank(m.x)) v.x else m.x
        val merged = P(first.k, x, v.n + m.n)
        p.removeAt(max(a, b)); p[min(a, b)] = merged
        p = join(p)
    }
    val parts = IntArray(p.size) { (p[it].n + 5) / 6 }
    while (parts.sum() < 4) {
        val m = p.indices.maxBy { p[it].n.toFloat() / parts[it] }
        if (p[m].n <= parts[m]) break
        parts[m]++
    }
    val l = ArrayList<Pair<Float, String>>()
    p.forEachIndexed { k, q -> for (e in 0 until parts[k]) l += (q.k + q.n * (e + 0.5f) / parts[k] - 0.5f) to q.x }
    var a = 0
    while (a < l.size - 1) if (l[a + 1].first - l[a].first < 1.4f) l.removeAt(if (weatherWeight(l[a + 1].second) > weatherWeight(l[a].second)) a else a + 1) else a++
    while (l.size in 2..3) {
        val m = (0 until l.size - 1).maxBy { l[it + 1].first - l[it].first }
        val x = (l[m].first + l[m + 1].first) / 2f
        val q = p.firstOrNull { x + 0.5f >= it.k && x + 0.5f <= it.k + it.n }
        if (l[m + 1].first - l[m].first < 2.8f || q == null) break
        l.add(m + 1, x to q.x)
    }
    return l
}

/** Les seize directions, toujours en abrégé (ESE, SSO), dans la langue de l'appli. */
internal fun rose16(degrees: Float): String =
    SurfUnitsHelper.formatCardinalFr(ROSE16[(((degrees % 360f + 360f) % 360f) / 22.5f).roundToInt() % 16])
private val ROSE16 = listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
