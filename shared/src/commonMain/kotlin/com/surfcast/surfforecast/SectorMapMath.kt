package com.surfcast.surfforecast

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/*
 * Les calculs de la carte d'un secteur, sans rien dessiner. Les positions à l'écran sont en dp ; celles du monde en Web Mercator,
 * de 0 à 1. Repris de la maquette `docs/refonte-suite/carte-regions/` (dessin E).
 */

/** Hauteur de l'en-tête : la carte utile commence dessous. */
internal const val SECTOR_HEADER = 92f
internal const val SECTOR_ZOOM_MIN = 8.0
internal const val SECTOR_ZOOM_MAX = 16.5

/** Toucher un spot approche la carte à ce niveau au moins. */
internal const val SECTOR_ZOOM_SPOT = 13.3

/** À partir de ce niveau : des noms, plus de groupes. */
internal const val SECTOR_ZOOM_NAMES = 12.0

/** Les spots de large (ou de l'estuaire) ne comptent pas dans le trait de côte ni dans les cadrages. */
private val HORS_COTE = setOf("La Chambrette", "Belharra")

/** La vue : le point du monde au milieu de l'écran, et le niveau de zoom. */
internal data class MapView(val x: Double, val y: Double, val z: Double)

internal data class WorldPoint(val x: Double, val y: Double)

internal fun worldPoint(spot: SurfSpotItem) = WorldPoint(mercatorX(spot.longitude), mercatorY(spot.latitude))

/** La taille du monde entier en dp au niveau [z]. */
internal fun worldSize(z: Double): Double = 256.0 * 2.0.pow(z)

private fun log2(v: Double) = ln(v) / ln(2.0)

/** Les trois hauteurs de la feuille : aperçu, moitié, plein écran (jusqu'à l'en-tête). */
internal fun sheetHeights(screenH: Float): List<Float> {
    val a = max(screenH - SECTOR_HEADER, 0f)
    return listOf(min(max(130f, a * 0.15f), a), a * 0.5f, a)
}

/** La forme de l'écran au moment d'un calcul : largeur, hauteur et hauteur de la feuille, en dp. */
internal data class MapFrame(val w: Float, val h: Float, val sheet: Float) {
    /** Le point de l'écran où tombe le centre de la vue. */
    val middle: Float get() = (SECTOR_HEADER + h) / 2

    /** Le milieu de la carte restée visible au-dessus de la feuille (à moitié au plus). */
    val visibleMiddle: Float get() = (SECTOR_HEADER + h - min(sheet, (h - SECTOR_HEADER) * 0.5f)) / 2

    fun screenX(view: MapView, x: Double): Float = ((x - view.x) * worldSize(view.z)).toFloat() + w / 2
    fun screenY(view: MapView, y: Double): Float = ((y - view.y) * worldSize(view.z)).toFloat() + middle
}

/** Zoomer en gardant sous le doigt le point ([px], [py]) de l'écran. */
internal fun zoomAround(view: MapView, frame: MapFrame, z: Double, px: Float, py: Float): MapView {
    val next = z.coerceIn(SECTOR_ZOOM_MIN, SECTOR_ZOOM_MAX)
    val f = 1 / worldSize(view.z) - 1 / worldSize(next)
    return MapView(view.x + (px - frame.w / 2) * f, view.y + (py - frame.middle) * f, next)
}

/** La côte, du nord au sud : le trait que la vue ne quitte pas. */
internal fun coastOf(spots: List<SurfSpotItem>): List<WorldPoint> =
    spots.filter { it.name !in HORS_COTE }.map(::worldPoint).sortedBy { it.y }

/** La carte suit la côte : son centre ne s'en éloigne pas de plus de 28 % de la largeur, ni au-delà de ses bouts. */
internal fun keepNearCoast(view: MapView, frame: MapFrame, coast: List<WorldPoint>): MapView {
    if (coast.size < 2) return view
    val z = view.z.coerceIn(SECTOR_ZOOM_MIN, SECTOR_ZOOM_MAX)
    val e = worldSize(z)
    var x = view.x
    var y = view.y
    var best = Double.MAX_VALUE
    var qx = x
    var qy = y
    for (i in 0 until coast.lastIndex) {
        val a = coast[i]
        val b = coast[i + 1]
        val dx = b.x - a.x
        val dy = b.y - a.y
        val t = (((x - a.x) * dx + (y - a.y) * dy) / (dx * dx + dy * dy).let { if (it == 0.0) 1.0 else it }).coerceIn(0.0, 1.0)
        val d = hypot(x - a.x - t * dx, y - a.y - t * dy)
        if (d < best) { best = d; qx = a.x + t * dx; qy = a.y + t * dy }
    }
    val r = min(frame.w, 700f) * 0.28 / e
    if (best > r) { x = qx + (x - qx) * r / best; y = qy + (y - qy) * r / best }
    val margin = -(frame.h - SECTOR_HEADER) * 0.35 / e
    val low = coast.first().y + margin
    val high = coast.last().y - margin
    if (low < high) y = y.coerceIn(low, high)
    return MapView(x, y, z)
}

/** La vue d'un secteur : ses spots dans la carte visible au-dessus de la feuille. */
internal fun sectorView(spots: List<SurfSpotItem>, frame: MapFrame): MapView {
    val points = spots.filter { it.name !in HORS_COTE }.ifEmpty { spots }.map(::worldPoint)
    val a = points.minOf { it.x }
    val b = points.maxOf { it.x }
    val c = points.minOf { it.y }
    val d = points.maxOf { it.y }
    val h = 2 * (frame.visibleMiddle - SECTOR_HEADER)
    val wide = (min(frame.w, 700f) - 56).coerceAtLeast(40f) / max(b - a, 1e-9)
    val tall = (h - 36).coerceAtLeast(40f) / max(d - c, 1e-9)
    val z = min(SECTOR_ZOOM_SPOT, log2(min(wide, tall) / 256)).coerceAtLeast(SECTOR_ZOOM_MIN)
    return MapView((a + b) / 2, (c + d) / 2 + (frame.middle - frame.visibleMiddle) / worldSize(z), z)
}

/** La vue qui amène un spot au milieu de la carte visible, assez près pour lire les noms. */
internal fun spotView(spot: SurfSpotItem, view: MapView, frame: MapFrame): MapView {
    val p = worldPoint(spot)
    val z = max(view.z, SECTOR_ZOOM_SPOT)
    return MapView(p.x, p.y + (frame.middle - frame.visibleMiddle) / worldSize(z), z)
}

/** La vue qui montre les premiers spots affichés de la liste (cinq), dans la carte laissée par la feuille. */
internal fun followView(shown: List<SurfSpotItem>, frame: MapFrame): MapView? {
    val spots = shown.filter { it.name != "Belharra" || shown.size == 1 }
    if (spots.isEmpty()) return null
    val points = spots.map(::worldPoint)
    val a = points.minOf { it.x }
    val b = points.maxOf { it.x }
    val c = points.minOf { it.y }
    val d = points.maxOf { it.y }
    val h = frame.h - SECTOR_HEADER - frame.sheet
    val wide = (frame.w - 150).coerceAtLeast(40f) / max(b - a, 1e-9)
    val tall = (h - 30).coerceAtLeast(40f) / max(d - c, 1e-9)
    val z = log2(min(wide, tall) / 256).coerceIn(SECTOR_ZOOM_MIN, 14.2)
    // Le centre de ces spots tombe au milieu de la carte découverte, pas au milieu de l'écran.
    val shift = (frame.middle - (SECTOR_HEADER + frame.h - frame.sheet) / 2) / worldSize(z)
    return MapView((a + b) / 2, (c + d) / 2 + shift, z)
}

/** Un pas d'un glissement : la vue à la fraction [q] (de 0 à 1) du chemin de [from] à [to]. */
internal fun flightView(from: MapView, to: MapView, q: Float): MapView {
    val t = q.coerceIn(0f, 1f).toDouble()
    val k = if (t < 0.5) 4 * t * t * t else 1 - (2 - 2 * t).pow(3) / 2
    val z = from.z + (to.z - from.z) * k
    val f = if (abs(to.z - from.z) < 0.01) 1 - k
    else (2.0.pow(-z) - 2.0.pow(-to.z)) / (2.0.pow(-from.z) - 2.0.pow(-to.z))
    return MapView(to.x + (from.x - to.x) * f, to.y + (from.y - to.y) * f, z)
}

/** Un pas d'un suivi en douceur, [dt] en millisecondes. */
internal fun easedView(current: MapView, target: MapView, dt: Float): MapView {
    val k = 1 - exp(-dt / 200.0)
    return MapView(current.x + (target.x - current.x) * k, current.y + (target.y - current.y) * k, current.z + (target.z - current.z) * k)
}

internal fun viewsClose(a: MapView, b: MapView): Boolean = abs(a.z - b.z) + hypot(a.x - b.x, a.y - b.y) * worldSize(b.z) / 100 < 0.004

/** Le secteur du bout de côte le plus proche d'un point du monde (la carte qu'on fait glisser change de secteur). */
internal fun sectorAt(x: Double, y: Double): SurfSector =
    SURF_SECTORS.minBy { s -> s.spots.filter { it.name !in HORS_COTE }.minOfOrNull { hypot(mercatorX(it.longitude) - x, mercatorY(it.latitude) - y) } ?: Double.MAX_VALUE }

/** Le secteur à montrer quand on touche la tuile d'une sous-région ; null : cette sous-région garde son ancienne carte. */
internal fun sectorForSubRegion(subRegion: String, currentSpot: String?, favorites: List<String>): SurfSector? {
    val here = SURF_SECTORS.filter { it.subRegion == subRegion }
    if (here.isEmpty()) return null
    val usual = mapOf("Gironde" to "sud-medoc", "Landes" to "sud-landes", "Pays Basque" to "bab")
    return (listOfNotNull(currentSpot) + favorites).firstNotNullOfOrNull { name -> sectorOf(name)?.takeIf { it in here } }
        ?: sectorById(usual[subRegion]) ?: here.first()
}

/* ---------- Notes ---------- */

/** De quoi classer les spots : la note, « trop gros » (−1) juste sous « Correct » ; sans prévision, en dernier. */
internal fun sectorRank(now: SpotNow?): Int = when {
    now == null -> -1
    now.score < 0 -> FAIR_MIN - 1
    else -> now.score
}

/** Le meilleur spot du moment parmi ceux du secteur ; null tant que rien n'est chargé. */
internal fun bestSpot(spots: List<SurfSpotItem>, now: (String) -> SpotNow?): String? =
    spots.mapNotNull { s -> now(s.name)?.takeIf { it.score > 0 }?.let { s.name to it } }
        .maxWithOrNull(compareBy<Pair<String, SpotNow>> { it.second.score }.thenBy { it.second.heightM })?.first

internal enum class SectorFilter { TOUS, TOP, FAVORIS }

/** Les lignes de la liste : tous (du nord au sud), les cinq meilleurs, ou les favoris du secteur. */
internal fun sectorList(spots: List<SurfSpotItem>, filter: SectorFilter, favorites: List<String>, now: (String) -> SpotNow?): List<SurfSpotItem> =
    when (filter) {
        SectorFilter.TOUS -> spots
        SectorFilter.FAVORIS -> spots.filter { it.name in favorites }
        SectorFilter.TOP -> spots.filter { now(it.name) != null }
            .sortedWith(compareByDescending<SurfSpotItem> { sectorRank(now(it.name)) }.thenByDescending { now(it.name)?.heightM ?: 0.0 })
            .take(5)
    }

/* ---------- Points et groupes ---------- */

internal data class MapDot(val name: String, val x: Float, val y: Float, val keep: Boolean)

/** Un point de la carte : un seul spot, ou un groupe de spots trop serrés. */
internal class MapCluster(var x: Float, var y: Float, val names: MutableList<String>, val alone: Boolean)

/**
 * Réunit les points à moins de [near] dp, seulement quand la carte est large ([group]). Un favori, le meilleur spot ([MapDot.keep])
 * restent seuls, et un groupe s'en écarte pour ne pas passer dessous.
 */
internal fun clusterDots(dots: List<MapDot>, group: Boolean, near: Float = 25f): List<MapCluster> {
    val out = mutableListOf<MapCluster>()
    for (d in dots) {
        val a = if (group && !d.keep) out.firstOrNull { !it.alone && hypot(it.x - d.x, it.y - d.y) < near } else null
        if (a != null) {
            a.names.add(d.name)
            a.x += (d.x - a.x) / a.names.size
            a.y += (d.y - a.y) / a.names.size
        } else out.add(MapCluster(d.x, d.y, mutableListOf(d.name), d.keep))
    }
    for (a in out) if (!a.alone && a.names.size > 1) for (q in out) if (q.alone) {
        val d = hypot(a.x - q.x, a.y - q.y).let { if (it == 0f) 1f else it }
        if (d < 24) { a.x = q.x + (a.x - q.x) / d * 24; a.y = q.y + (a.y - q.y) / d * 24 }
    }
    return out
}

/* ---------- Noms ---------- */

/** Un nom à poser : son point, la place qu'il prend, et son rang (le plus petit passe d'abord). */
internal data class NameWanted(val name: String, val x: Float, val y: Float, val w: Float, val h: Float, val gap: Float, val rank: Int)

/** Un nom posé. [line] : un petit trait le relie à son point. */
internal data class NameBox(val name: String, val x: Float, val y: Float, val w: Float, val h: Float, val dotX: Float, val dotY: Float, val line: Boolean)

private class Rect4(val x: Float, val y: Float, val w: Float, val h: Float) {
    fun hits(g: Float, t: Float, ww: Float, hh: Float) = g < x + w && x < g + ww && t < y + h && y < t + hh
}

/**
 * Pose les noms collés à leur point, à droite (la terre) ou à gauche (la mer), à peine décalés s'il le faut. En dernier recours,
 * quand deux noms se toucheraient, il s'écarte et un court trait le relie. Les points hors de l'écran (de large [width], de
 * l'en-tête à [bottom]) n'ont pas de nom. [sides] garde le côté de chacun d'une image à l'autre.
 */
internal fun placeNames(wanted: List<NameWanted>, width: Float, bottom: Float, sides: MutableMap<String, Int>): List<NameBox> {
    val taken = mutableListOf<Rect4>()
    for (q in wanted) taken.add(Rect4(q.x - 7, q.y - 7, 14f, 14f))
    val dots = taken.size
    val out = mutableListOf<NameBox>()
    val near = floatArrayOf(0f, -7f, 7f)
    val further = floatArrayOf(-18f, 18f)
    val all = floatArrayOf(0f, -7f, 7f, -18f, 18f)
    val far = floatArrayOf(-27f, 27f, -36f, 36f, -48f, 48f, -60f, 60f, -74f, 74f)
    for (q in wanted.sortedBy { it.rank }) {
        if (q.x < 0 || q.x > width || q.y < SECTOR_HEADER + 4 || q.y > bottom - 4) continue
        val first = sides[q.name] ?: 1
        var found: NameBox? = null
        // Au premier tour on évite tout ; aux derniers, un nom peut couvrir un point plutôt que disparaître.
        for ((pass, shifts) in listOf(near, further, all, far).withIndex()) {
            for (d in shifts) {
                val choices = if (abs(d) > 9) intArrayOf(first, -first, 0) else intArrayOf(first, -first)
                for (side in choices) {
                    val g = when {
                        side > 0 -> q.x + q.gap
                        side < 0 -> q.x - q.gap - q.w
                        else -> (q.x - q.w / 2).coerceIn(3f, max(3f, width - 3 - q.w))
                    }
                    val t = q.y + d - q.h / 2
                    if (g < 2 || g + q.w > width - 2 || t < SECTOR_HEADER + 1 || t + q.h > bottom + 2) continue
                    var free = true
                    for (i in (if (pass >= 2) dots else 0) until taken.size) if (taken[i].hits(g, t, q.w, q.h)) { free = false; break }
                    if (!free) continue
                    found = NameBox(q.name, g, t, q.w, q.h, q.x, q.y, abs(d) > 9)
                    if (side != 0) sides[q.name] = side
                    break
                }
                if (found != null) break
            }
            if (found != null) break
        }
        // Aucun nom masqué : sans la moindre place, il se pose à côté de son point, quitte à toucher un voisin.
        val box = found ?: NameBox(
            q.name, (if (q.x + q.gap + q.w <= width - 2) q.x + q.gap else q.x - q.gap - q.w),
            q.y - q.h / 2, q.w, q.h, q.x, q.y, false
        )
        taken.add(Rect4(box.x, box.y, box.w, box.h))
        out.add(box)
    }
    return out
}
