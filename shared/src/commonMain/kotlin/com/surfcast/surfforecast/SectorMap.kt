package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val SEA = Color(0xFF0E5263)
private val VEIL = Color(0x33062235)
private val INK = Color(0xFF06202C)
private val UNKNOWN = Color(0xFF9FB0BB)
private val CHOSEN = Color(0xFF8FD8FF)

private const val TILES_URL = "https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS" +
    "&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg"

private data class Tile(val z: Int, val x: Int, val y: Int)

/** La vue de la carte, ses mouvements et ce qu'elle a dessiné en dernier (pour savoir ce qu'on touche). */
internal class SectorMapState(private val scope: CoroutineScope) {
    var view by mutableStateOf<MapView?>(null)
    var frame = MapFrame(0f, 0f, 0f)

    /** Le secteur où un glissement demandé arrive ; null hors d'un tel glissement. */
    var flyingTo by mutableStateOf<SurfSector?>(null)
        private set
    private var motion: Job? = null

    /** Vrai tant que la carte suit la liste. */
    var following = false
        private set
    val coast = coastOf(SURF_SECTORS.flatMap { it.spots })
    var clusters: List<MapCluster> = emptyList()
    var names: List<NameBox> = emptyList()
    val sides = HashMap<String, Int>()

    fun stop() {
        motion?.cancel()
        motion = null
        following = false
        flyingTo = null
    }

    /** Glisse en douceur vers [target]. */
    fun fly(target: MapView, millis: Int = 650, sector: SurfSector? = null) {
        val from = view
        stop()
        val to = keepNearCoast(target, frame, coast)
        if (from == null) { view = to; return }
        flyingTo = sector
        motion = scope.launch {
            var start = -1L
            while (true) {
                val t = withFrameMillis { it }
                if (start < 0) start = t
                val q = ((t - start).toFloat() / millis).coerceAtMost(1f)
                view = flightView(from, to, q)
                if (q >= 1f) break
            }
            view = to
            flyingTo = null
        }
    }

    /** Suit [target] tant qu'il bouge (la liste qu'on fait défiler). */
    fun follow(target: () -> MapView?, active: () -> Boolean) {
        if (following) return
        stop()
        following = true
        motion = scope.launch {
            var last = -1L
            while (true) {
                val t = withFrameMillis { it }
                val dt = if (last < 0) 16f else (t - last).toFloat().coerceAtMost(50f)
                last = t
                val now = view ?: break
                val goal = target() ?: break
                val next = easedView(now, goal, dt)
                view = next
                if (viewsClose(next, goal) && !active()) break
            }
            following = false
        }
    }

    /** Continue sur l'élan du doigt ; [vx], [vy] en dp par milliseconde. */
    fun fling(vx: Float, vy: Float) {
        stop()
        motion = scope.launch {
            var x = vx.coerceIn(-3f, 3f)
            var y = vy.coerceIn(-3f, 3f)
            var last = -1L
            while (hypot(x, y) >= 0.02f) {
                val t = withFrameMillis { it }
                val dt = if (last < 0) 16f else (t - last).toFloat().coerceAtMost(50f)
                last = t
                val v = view ?: break
                val e = worldSize(v.z)
                view = keepNearCoast(MapView(v.x - x * dt / e, v.y - y * dt / e, v.z), frame, coast)
                val f = exp(-dt / 300f)
                x *= f
                y *= f
            }
        }
    }

    /** Ce qui est sous le doigt : un point ou un groupe à moins de 24 dp, sinon le nom touché. */
    fun hit(x: Float, y: Float): List<String> {
        var best = 24f
        var found: MapCluster? = null
        for (c in clusters) {
            val d = hypot(c.x - x, c.y - y)
            if (d < best) { best = d; found = c }
        }
        val name = names.firstOrNull { x >= it.x - 3 && x <= it.x + it.w + 3 && y >= it.y - 4 && y <= it.y + it.h + 4 }
        return if (name != null && (found == null || best > 12)) listOf(name.name) else found?.names.orEmpty()
    }
}

/**
 * La carte : photos IGN, mer unie, un point par spot à la couleur de sa note (losange : le meilleur, étoile : un favori, anneau :
 * celui choisi), des groupes seulement quand c'est trop serré, puis, de près, les noms à côté des points.
 * [listed] : les spots des lignes visibles de la liste, dont les noms passent avant les autres.
 */
@Composable
internal fun SectorMap(
    state: SectorMapState,
    sector: SurfSector,
    favorites: List<String>,
    best: String?,
    chosen: String?,
    listed: () -> Set<String>,
    spotNow: (String) -> SpotNow?,
    onTap: (List<String>) -> Unit,
    onMoved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val measurer = rememberTextMeasurer()
    val base = LocalTextStyle.current
    val layouts = remember(density, base) { HashMap<String, TextLayoutResult>() }
    val scope = rememberCoroutineScope()

    var sea by remember { mutableStateOf<List<Path>>(emptyList()) }
    LaunchedEffect(Unit) { runCatching { seaPaths() }.onSuccess { sea = it } }

    val client = remember { defaultHttpClient() }
    DisposableEffect(client) { onDispose { client.close() } }
    val tiles = remember { mutableStateMapOf<Tile, ImageBitmap>() }
    val order = remember { ArrayDeque<Tile>() }
    val loading = remember { HashSet<Tile>() }
    val wanted by remember(state, density) {
        derivedStateOf {
            val v = state.view ?: return@derivedStateOf emptyList<Tile>()
            val f = state.frame
            if (f.w <= 0f) return@derivedStateOf emptyList<Tile>()
            val level = ceil(v.z + ln(min(density, 2f).toDouble()) / ln(2.0) - 0.5).toInt().coerceIn(6, 17)
            // Un niveau grossier d'abord (il couvre vite), puis le niveau net.
            tilesFor(v, f, level - 3) + tilesFor(v, f, level).take(72)
        }
    }
    LaunchedEffect(wanted) {
        delay(70) // pas de demande pour les images intermédiaires d'un glissement
        val missing = wanted.filter { it !in tiles && it !in loading }
        var next = 0
        repeat(min(6, missing.size)) {
            scope.launch {
                while (next < missing.size) {
                    val key = missing[next++]
                    if (key in tiles || !loading.add(key)) continue
                    runCatching {
                        val bytes: ByteArray = client.get("$TILES_URL&TILEMATRIX=${key.z}&TILECOL=${key.x}&TILEROW=${key.y}").body()
                        tiles[key] = bytes.decodeToImageBitmap()
                        order.addLast(key)
                        while (order.size > 220) tiles.remove(order.removeFirst())
                    }
                    loading.remove(key)
                }
            }
        }
    }

    Canvas(
        modifier = modifier.pointerInput(state) {
            var tapTime = 0L
            var tapAt = Offset.Zero
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                state.stop()
                val tracker = VelocityTracker()
                tracker.addPosition(down.uptimeMillis, down.position)
                var moved = false
                var fingers = 1
                var travel = Offset.Zero
                var upTime = down.uptimeMillis
                while (true) {
                    val event = awaitPointerEvent()
                    val pressed = event.changes.filter { it.pressed }
                    upTime = event.changes.first().uptimeMillis
                    if (pressed.isEmpty()) break
                    fingers = max(fingers, pressed.size)
                    val pan = event.calculatePan()
                    val zoom = event.calculateZoom()
                    travel += pan
                    if (!moved && (travel.getDistance() > viewConfiguration.touchSlop || pressed.size > 1)) moved = true
                    if (moved) {
                        var v = state.view ?: continue
                        if (zoom != 1f) {
                            val c = event.calculateCentroid()
                            v = zoomAround(v, state.frame, v.z + ln(zoom.toDouble()) / ln(2.0), c.x / density, c.y / density)
                        }
                        val e = worldSize(v.z)
                        state.view = keepNearCoast(MapView(v.x - pan.x / density / e, v.y - pan.y / density / e, v.z), state.frame, state.coast)
                        onMoved()
                        if (pressed.size == 1) tracker.addPosition(pressed[0].uptimeMillis, pressed[0].position)
                        event.changes.forEach { if (it.positionChange() != Offset.Zero) it.consume() }
                    }
                }
                if (!moved) {
                    val x = down.position.x / density
                    val y = down.position.y / density
                    val hit = state.hit(x, y)
                    if (hit.isNotEmpty()) { tapTime = 0L; onTap(hit) }
                    else if (upTime - tapTime < 330 && (down.position - tapAt).getDistance() < 40 * density) {
                        tapTime = 0L
                        state.view?.let { state.fly(zoomAround(it, state.frame, it.z + 1, x, y), 300); onMoved() }
                    } else { tapTime = upTime; tapAt = down.position }
                } else if (fingers == 1) {
                    val v = tracker.calculateVelocity()
                    val vx = v.x / density / 1000
                    val vy = v.y / density / 1000
                    if (hypot(vx, vy) > 0.12f) state.fling(vx, vy)
                }
            }
        }.pointerInput(state, "wheel") {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.type != PointerEventType.Scroll) continue
                    val change = event.changes.firstOrNull() ?: continue
                    val v = state.view ?: continue
                    state.stop()
                    val step = change.scrollDelta.y.coerceIn(-3f, 3f) * 0.3
                    state.view = keepNearCoast(zoomAround(v, state.frame, v.z - step, change.position.x / density, change.position.y / density), state.frame, state.coast)
                    onMoved()
                    change.consume()
                }
            }
        }
    ) {
        drawRect(SEA)
        val view = state.view ?: return@Canvas
        val f = state.frame
        drawTiles(view, f, tiles)
        drawSea(view, f, sea)
        drawRect(VEIL)
        drawDots(state, view, f, sector, favorites, best, chosen, spotNow, measurer, base, layouts)
        if (view.z >= SECTOR_ZOOM_NAMES) drawNames(state, f, sector, favorites, best, chosen, listed(), measurer, base, layouts)
        else state.names = emptyList()
    }
}

private fun tilesFor(view: MapView, frame: MapFrame, level: Int): List<Tile> {
    val n = 1 shl level.coerceAtLeast(0)
    val e = worldSize(view.z)
    val left = view.x - frame.w / 2 / e
    val top = view.y - frame.middle / e
    val out = mutableListOf<Tile>()
    for (x in floor(left * n).toInt()..floor((left + frame.w / e) * n).toInt())
        for (y in floor(top * n).toInt()..floor((top + frame.h / e) * n).toInt())
            if (x in 0 until n && y in 0 until n) out.add(Tile(level, x, y))
    return out
}

/** Les photos chargées qui touchent l'écran, des plus grossières aux plus nettes. */
private fun DrawScope.drawTiles(view: MapView, frame: MapFrame, tiles: Map<Tile, ImageBitmap>) {
    val e = worldSize(view.z) * density
    val cx = frame.w / 2.0 * density
    val cy = frame.middle.toDouble() * density
    val finest = ceil(view.z + ln(min(density, 2f).toDouble()) / ln(2.0) - 0.5).toInt().coerceIn(6, 17)
    for ((key, image) in tiles.entries.filter { it.key.z <= finest }.sortedBy { it.key.z }) {
        val side = e / (1 shl key.z)
        val l = key.x * side - view.x * e + cx
        val t = key.y * side - view.y * e + cy
        if (l > size.width || t > size.height || l + side < 0 || t + side < 0) continue
        val il = l.roundToInt()
        val it0 = t.roundToInt()
        drawImage(image, dstOffset = IntOffset(il, it0), dstSize = IntSize((l + side).roundToInt() - il, (t + side).roundToInt() - it0))
    }
}

/** La mer unie : moins de contours en vue large, tous en vue serrée (un tous les 4 pixels de fondu environ). */
private fun DrawScope.drawSea(view: MapView, frame: MapFrame, sea: List<Path>) {
    if (sea.isEmpty()) return
    val e = worldSize(view.z) * density
    val n = sea.size
    val m = (200 / (29e6 / worldSize(view.z)) / 4).roundToInt().coerceIn(min(4, n), n)
    val dx = ((SEA_X0 - view.x) * e + frame.w / 2 * density).toFloat()
    val dy = ((SEA_Y0 - view.y) * e + frame.middle * density).toFloat()
    val s = (e / SEA_SCALE).toFloat()
    withTransform({ translate(dx, dy); scale(s, s, Offset.Zero) }) {
        for (k in 0 until m) drawPath(sea[(k * (n - 1f) / max(m - 1, 1)).roundToInt()], SEA, alpha = 1f / (m - k))
    }
    // Au-delà de la grille des contours, vers l'ouest : la mer aussi (les dalles de l'IGN y sont blanches).
    val edge = ((mercatorX(-1.945) - view.x) * e + frame.w / 2 * density).toFloat()
    val top = ((mercatorY(45.72) - view.y) * e + frame.middle * density).toFloat()
    val bottom = ((mercatorY(43.40) - view.y) * e + frame.middle * density).toFloat()
    if (edge > 0) drawRect(SEA, Offset(0f, top), Size(edge, bottom - top))
}

private fun DrawScope.text(
    measurer: TextMeasurer, base: TextStyle, layouts: HashMap<String, TextLayoutResult>, value: String, fontSize: Float, weight: FontWeight
): TextLayoutResult = layouts.getOrPut("$value|$fontSize|${weight.weight}") {
    measurer.measure(value, base.merge(TextStyle(fontSize = (fontSize / fontScale).sp, fontWeight = weight, shadow = null)), maxLines = 1, softWrap = false)
}

private fun DrawScope.drawDots(
    state: SectorMapState, view: MapView, frame: MapFrame, sector: SurfSector, favorites: List<String>, best: String?, chosen: String?,
    spotNow: (String) -> SpotNow?, measurer: TextMeasurer, base: TextStyle, layouts: HashMap<String, TextLayoutResult>
) {
    val u = density
    val near = view.z >= SECTOR_ZOOM_NAMES
    val dots = mutableListOf<MapDot>()
    for (s in SURF_SECTORS) for (spot in s.spots) {
        val x = frame.screenX(view, mercatorX(spot.longitude))
        val y = frame.screenY(view, mercatorY(spot.latitude))
        if (x < -10 || x > frame.w + 10 || y < SECTOR_HEADER - 10 || y > frame.h + 10) continue
        dots.add(MapDot(spot.name, x, y, spot.name == best || spot.name in favorites))
    }
    val clusters = clusterDots(dots, group = !near)
    state.clusters = clusters
    for (c in clusters.sortedBy { it.alone }) {
        val center = Offset(c.x * u, c.y * u)
        if (c.names.size > 1) {
            val top = c.names.maxByOrNull { sectorRank(spotNow(it)) }
            drawCircle(Color.White, 12 * u, center)
            drawCircle(top?.let { spotNow(it)?.color } ?: UNKNOWN, 12 * u, center, style = Stroke(4 * u))
            val t = text(measurer, base, layouts, "${c.names.size}", 13f, FontWeight.ExtraBold)
            drawText(t, INK, Offset(center.x - t.size.width / 2f, center.y - t.size.height / 2f), drawStyle = Fill)
            continue
        }
        val name = c.names[0]
        val color = spotNow(name)?.color ?: UNKNOWN
        val shape = when {
            name in favorites -> Path().apply {
                for (i in 0 until 10) {
                    val r = (if (i % 2 == 1) 5f else 11f) * u
                    val a = i * kotlin.math.PI / 5
                    val x = center.x + (r * kotlin.math.sin(a)).toFloat()
                    val y = center.y - (r * kotlin.math.cos(a)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            name == best -> Path().apply {
                moveTo(center.x, center.y - 10 * u); lineTo(center.x + 9 * u, center.y)
                lineTo(center.x, center.y + 10 * u); lineTo(center.x - 9 * u, center.y); close()
            }
            else -> null
        }
        if (shape != null) {
            drawPath(shape, color)
            drawPath(shape, Color.White, style = Stroke(1.8f * u))
        } else {
            val r = (if (near) 5.5f else 6.5f) * u
            drawCircle(color, r, center)
            drawCircle(Color.White, r, center, style = Stroke(1.8f * u))
        }
    }
    val spot = chosen?.let { name -> sector.spots.firstOrNull { it.name == name } } ?: return
    val center = Offset(frame.screenX(view, mercatorX(spot.longitude)) * u, frame.screenY(view, mercatorY(spot.latitude)) * u)
    drawCircle(CHOSEN, (if (near) 10f else 15f) * u, center, style = Stroke((if (near) 2.5f else 3f) * u))
}

private fun DrawScope.drawNames(
    state: SectorMapState, frame: MapFrame, sector: SurfSector, favorites: List<String>, best: String?, chosen: String?,
    listed: Set<String>, measurer: TextMeasurer, base: TextStyle, layouts: HashMap<String, TextLayoutResult>
) {
    val u = density
    val bottom = frame.h - frame.sheet - 4
    val inSector = sector.spots.mapTo(HashSet()) { it.name }
    val laid = HashMap<String, TextLayoutResult>()
    val wanted = state.clusters.map { c ->
        val name = c.names[0]
        val isChosen = name == chosen
        val strong = isChosen || name == best || name in favorites
        val t = text(measurer, base, layouts, spotLabel(name), if (isChosen) 15f else 13f, if (strong) FontWeight.ExtraBold else FontWeight.Bold)
        laid[name] = t
        val rank = when {
            isChosen -> 0
            name == best || name in favorites -> 1
            name in listed -> 2
            name in inSector -> 3
            else -> 4
        }
        NameWanted(name, c.x, c.y, t.size.width / u + if (isChosen) 14 else 6, if (isChosen) 24f else 17f, if (isChosen) 12f else 9f, rank * 1000 + (c.y.toInt().coerceIn(0, 999)))
    }
    val boxes = placeNames(wanted, frame.w, bottom, state.sides)
    state.names = boxes
    for (b in boxes) {
        val t = laid[b.name] ?: continue
        if (b.line) {
            val right = b.x > b.dotX
            val left = b.x + b.w < b.dotX
            val end = Offset(
                (if (right) b.x + 2 else if (left) b.x + b.w - 2 else b.dotX) * u,
                (if (right || left) b.y + b.h / 2 else if (b.y > b.dotY) b.y + 2 else b.y + b.h - 2) * u
            )
            val from = Offset(b.dotX * u, (b.dotY + if (b.y + b.h / 2 > b.dotY) 5 else -5) * u)
            drawLine(Color(0xC0FFFFFF), from, end, 1.2f * u, StrokeCap.Round)
        }
        val y = (b.y + b.h / 2) * u - t.size.height / 2f
        if (b.name == chosen) {
            drawRoundRect(CHOSEN, Offset(b.x * u, b.y * u), Size(b.w * u, b.h * u), CornerRadius(12 * u))
            drawText(t, INK, Offset((b.x + 7) * u, y), drawStyle = Fill)
        } else {
            val at = Offset((b.x + 3) * u, y)
            drawText(t, Color(0xD904141C), at, drawStyle = Stroke(3.5f * u))
            drawText(t, if (b.name in favorites) Refonte.Favori else Color.White, at, drawStyle = Fill)
        }
    }
}
