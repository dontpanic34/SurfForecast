package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.time.Clock

/** La vue large : 34 degrés de longitude sur la largeur de l'écran ; le pincement va jusqu'à 4 fois. */
private const val WIDE_DEGREES = 34.0

/** La carte ne sort pas des photos de l'Europe. */
private const val WEST = -44.0
private const val EAST = 14.0
private const val NORTH = 62.0
private const val SOUTH = 22.0

private fun wideZoom(w: Float): Double = ln(360.0 / WIDE_DEGREES * w / 256) / ln(2.0)

/** La vue reste dans les photos ; plus large qu'elles, elle se centre dessus. Mesures en dp. */
internal fun clampSceneMap(v: SeaMapView, w: Float, h: Float): SeaMapView {
    val view = v.copy(z = v.z.coerceIn(wideZoom(w), wideZoom(w) + 2))
    fun within(x: Double, from: Double, to: Double, half: Double) = if (to - from < 2 * half) (from + to) / 2 else x.coerceIn(from + half, to - half)
    return view.copy(
        x = within(view.x, mercatorX(WEST), mercatorX(EAST), w / 2 / view.scale),
        y = within(view.y, mercatorY(NORTH), mercatorY(SOUTH), h / 2 / view.scale)
    )
}

/** À l'ouverture : le spot aux sept dixièmes de la largeur, le large à sa gauche. */
internal fun startSceneMap(lat: Double, lon: Double, w: Float, h: Float): SeaMapView {
    val view = SeaMapView(mercatorX(lon), mercatorY(lat), wideZoom(w))
    return clampSceneMap(view.copy(x = view.x - w * .2 / view.scale, y = view.y + h * .03 / view.scale), w, h)
}

/** Les fichiers de la mer déjà lus, gardés une heure : changer d'heure ou de vue ne les redemande pas. */
private object SceneSeaCache {
    private val kept = HashMap<String, Pair<Long, SeaGrid>>()
    fun fresh(model: String, nowS: Long): SeaGrid? = kept[model]?.takeIf { nowS - it.first < 3600 }?.second
    suspend fun load(model: String): SeaGrid? {
        val nowS = Clock.System.now().epochSeconds
        fresh(model, nowS)?.let { return it }
        val client = defaultHttpClient()
        return try {
            WhereMapSource.load(client, "vagues", model, nowS)?.also { kept[model] = nowS to it } ?: kept[model]?.second
        } finally { client.close() }
    }
}

/** Les couleurs et les contours d'une vue à une heure : recalculés seulement quand l'une des deux change. */
private class SceneField {
    private var key: Any? = null
    private var made: Pair<MapField, ImageBitmap>? = null
    fun of(geo: MapFrameGeo, grid: SeaGrid, epochS: Double, mask: SeaMask?): Pair<MapField, ImageBitmap> {
        val next = listOf(geo.view, geo.w, geo.h, epochS, grid, mask)
        made?.let { if (next == key) return it }
        val field = MapField(geo, MapMode.SWELL, grid.at(epochS), mask)
        key = next
        return (field to field.colorImage(grid.south).png().decodeToImageBitmap()).also { made = it }
    }
}

/**
 * La vue « Carte » de l'encart : la mer colorée par la taille de la houle à [time], les contours et leurs chiffres, et le spot en
 * point jaune. Mêmes fichiers communs et mêmes photos que « Où surfer » : le téléphone ne demande aucune grille.
 * Un doigt déplace la carte, deux doigts zooment.
 */
@Composable
internal fun SceneMap(spotName: String, site: ForecastSite?, time: LocalDateTime, modifier: Modifier = Modifier) {
    val spot = remember(spotName) { SurfDatabase.findSpotByName(spotName) }
    val model = site?.mapWaves ?: WhereMapSource.AVERAGE
    var grid by remember(model) { mutableStateOf(SceneSeaCache.fresh(model, Clock.System.now().epochSeconds)) }
    var failed by remember(model) { mutableStateOf(false) }
    LaunchedEffect(model, time) {
        val g = SceneSeaCache.load(model)
        grid = g
        failed = g == null
    }
    val scope = rememberCoroutineScope()
    val photos = remember { MapPhotos(scope) }
    val fields = remember { SceneField() }
    val epochS = time.toInstant(TimeZone.currentSystemDefault()).epochSeconds.toDouble()
    val measurer = rememberTextMeasurer(32)
    val labelStyle = LocalTextStyle.current.merge(TextStyle(color = Color(0xFF06202C), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold))
    val density = LocalDensity.current.density

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val w = constraints.maxWidth / density
        val h = constraints.maxHeight / density
        var moved by remember(spotName, Scene3D.recenter, w) { mutableStateOf<SeaMapView?>(null) }
        val view = moved?.let { clampSceneMap(it, w, h) } ?: startSceneMap(spot?.latitude ?: 45.4, spot?.longitude ?: -1.15, w, h)
        val current by rememberUpdatedState(view)
        // Le point sous les doigts reste sous eux.
        fun move(from: Offset, pan: Offset, zoom: Float) {
            val geo = MapFrameGeo(current, w, h)
            val x = from.x / density
            val y = from.y / density
            val ax = geo.mx(x)
            val ay = geo.my(y)
            val z = (current.z + ln(zoom.toDouble()) / ln(2.0)).coerceIn(wideZoom(w), wideZoom(w) + 2)
            val next = current.copy(z = z)
            moved = clampSceneMap(next.copy(x = ax - (x + pan.x / density - w / 2) / next.scale, y = ay - (y + pan.y / density - h / 2) / next.scale), w, h)
        }
        Canvas(
            modifier = Modifier.fillMaxSize()
                .pointerInput(w, h, spotName, Scene3D.recenter) { detectTransformGestures { centre, pan, zoom, _ -> move(centre, pan, zoom) } }
                // La molette, sur le site.
                .pointerInput(w, h, spotName, Scene3D.recenter) {
                    awaitPointerEventScope {
                        while (true) {
                            val ev = awaitPointerEvent()
                            if (ev.type != PointerEventType.Scroll) continue
                            val ch = ev.changes.firstOrNull() ?: continue
                            move(ch.position, Offset.Zero, if (ch.scrollDelta.y > 0) .85f else 1.18f)
                            ch.consume()
                        }
                    }
                }
        ) {
            val geo = MapFrameGeo(view, w, h)
            drawRect(MAP_SEA)
            val made = grid?.let { fields.of(geo, it, epochS, photos.maskFor(view)) }
            if (made != null) {
                val image = made.second
                drawImage(image, dstSize = IntSize((image.width * MapField.COLOR_CELL).dp.roundToPx(), (image.height * MapField.COLOR_CELL).dp.roundToPx()), alpha = .92f)
                val path = Path()
                for (line in made.first.lines) {
                    val n = if (line.closed) line.size + 1 else line.size
                    for (i in 0 until n) {
                        val k = i % line.size
                        val x = line.points[2 * k] * density
                        val y = line.points[2 * k + 1] * density
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                }
                drawPath(path, Color.White.copy(alpha = .6f), style = Stroke(1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            photos.land(view).forEach { drawPhoto(it, geo) }
            val sx = spot?.let { geo.px(mercatorX(it.longitude)) }
            val sy = spot?.let { geo.py(mercatorY(it.latitude)) }
            if (made != null) for (label in sceneMapLabels(made.first, sx, sy)) {
                val text = measurer.measure("${label.value} m", labelStyle, maxLines = 1, softWrap = false)
                val wide = text.size.width + 12.dp.toPx()
                val tall = 16.dp.toPx()
                val at = Offset(label.x * density - wide / 2, label.y * density - tall / 2)
                drawRoundRect(Color.White, at, Size(wide, tall), CornerRadius(tall / 2))
                drawText(text, topLeft = Offset(at.x + 6.dp.toPx(), at.y + (tall - text.size.height) / 2))
            }
            if (sx != null && sy != null) {
                val at = Offset(sx * density, sy * density)
                drawCircle(Color(0xFFFFD21F), 6.dp.toPx(), at)
                drawCircle(Color(0xFF08141C), 6.dp.toPx(), at, style = Stroke(2.5.dp.toPx()))
            }
            // Deux voiles pour que le titre et les chiffres du bas se lisent sur les couleurs.
            drawRect(Brush.verticalGradient(listOf(Color(0xC006131C), Color.Transparent), 0f, 92.dp.toPx()), size = Size(size.width, 92.dp.toPx()))
            val low = 118.dp.toPx()
            drawRect(
                Brush.verticalGradient(0f to Color.Transparent, .55f to Color(0xD906131C), 1f to Color(0xD906131C), startY = size.height - low, endY = size.height),
                Offset(0f, size.height - low), Size(size.width, low)
            )
        }
        if (grid == null && failed) Text(
            tr("Carte indisponible"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
            style = TextStyle(shadow = Shadow(Color.Black, Offset(0f, 2f), 6f)), modifier = Modifier.align(Alignment.Center)
        )
        // Les sources, en tout petit, là où elles ne gênent pas.
        Text(
            "© ESA WorldCover, Copernicus Sentinel · Open-Meteo", fontSize = 6.5.sp, lineHeight = 8.sp, maxLines = 1, color = Color.White.copy(alpha = .55f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 5.dp, bottom = 2.dp)
        )
    }
}

/** Un chiffre posé sur sa ligne : « 2 » mètres, en dp. */
internal class MapLabel(val value: Int, val x: Float, val y: Float)

private const val LABEL_CELL = 110f

/**
 * Les chiffres des contours, un par ligne et par case de la carte (pour qu'ils ne sautent pas quand on la déplace), en mer,
 * hors du titre, du choix de la vue, des chiffres du bas et du point du spot, jamais les uns sur les autres.
 */
internal fun sceneMapLabels(field: MapField, spotX: Float?, spotY: Float?): List<MapLabel> {
    val geo = field.geo
    val originX = geo.view.x * geo.view.scale - geo.w / 2
    val originY = geo.view.y * geo.view.scale - geo.h / 2
    val best = HashMap<Triple<Int, Int, Int>, Pair<Double, MapLabel>>()
    for (line in field.lines) for (k in 0 until line.size) {
        val x = line.points[2 * k]
        val y = line.points[2 * k + 1]
        val worldX = originX + x
        val worldY = originY + y
        val i = floor(worldX / LABEL_CELL).toInt()
        val j = floor(worldY / LABEL_CELL).toInt()
        val d = hypot(worldX - (i + .5) * LABEL_CELL, worldY - (j + .5) * LABEL_CELL)
        val cell = Triple(line.value, i, j)
        if (d < (best[cell]?.first ?: Double.MAX_VALUE)) best[cell] = d to MapLabel(line.value, x, y)
    }
    val placed = ArrayList<MapLabel>()
    for ((_, label) in best.values.sortedBy { it.first }) {
        val x = label.x
        val y = label.y
        val free = x > 18 && x < geo.w - 18 && y > 12 && y < geo.h - 112 &&
            !(x < 190 && y < 40) && !(x > geo.w - 165 && y < 44) &&
            (spotX == null || spotY == null || hypot(x - spotX, y - spotY) > 30) &&
            field.isSea(x, y) && placed.none { hypot(it.x - x, it.y - y) < 62 }
        if (free) placed.add(label)
    }
    return placed
}
