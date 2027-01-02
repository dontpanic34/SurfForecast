package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tan

/** Les photos aériennes de l'IGN (Licence Ouverte, sans clé) ; hors de France, le fond reste uni. */
private const val IGN_TILES = "https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS" +
    "&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg"

private val MAP_BACK = Color(0xFF0B2233)
private val MAP_INK = Color(0xFF06202C)

/** Position Web Mercator d'un point, de 0 à 1 sur le monde entier. */
internal fun mercatorX(lon: Double): Double = (lon + 180) / 360
internal fun mercatorY(lat: Double): Double = (1 - ln(tan(PI / 4 + lat * PI / 360)) / PI) / 2

/**
 * Les hauteurs des étiquettes : au plus près de celles des spots ([wanted], triées), à [spacing] au moins les unes des autres
 * et entre [top] et [bottom] ; l'écart se resserre s'il n'y a pas la place.
 */
internal fun spreadLabels(wanted: List<Float>, spacing: Float, top: Float, bottom: Float): List<Float> {
    if (wanted.isEmpty()) return emptyList()
    val gap = if (wanted.size < 2) spacing else min(spacing, (bottom - top).coerceAtLeast(0f) / (wanted.size - 1))
    val out = wanted.toMutableList()
    for (i in out.indices) out[i] = maxOf(out[i], if (i == 0) top else out[i - 1] + gap)
    for (i in out.indices.reversed()) out[i] = minOf(out[i], if (i == out.lastIndex) bottom else out[i + 1] - gap)
    return out
}

/**
 * La carte d'une région (maquette 07) : la photo IGN et une ligne par spot (étoile, nom, vitesse du vent, flèche, direction, trait
 * avec une petite vague, hauteur au-dessus). Les favoris sont en jaune. Elle se cadre sur les spots, la côte à droite et les
 * étiquettes à gauche ; pour une côte qui va d'est en ouest, elles sont alignées en colonne et reliées à leur point.
 */
@Composable
internal fun RegionMapPage(
    region: SurfSubRegionItem,
    favorites: List<String>,
    spotNow: (String) -> SpotNow?,
    windUnit: String,
    stars: Boolean,
    onSpot: (String) -> Unit,
    onStar: (String) -> Unit,
    onBack: () -> Unit,
    onClose: (() -> Unit)?,
    /** Les régions réunies sous la même ligne de « Spots » (Finistère Sud, Morbihan) : on passe de l'une à l'autre. */
    parts: List<String> = emptyList(),
    onPart: (String) -> Unit = {}
) {
    BoxWithConstraints(modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().background(MAP_BACK).clipToBounds()) {
        val w = maxWidth.value
        val density = LocalDensity.current
        val spots = region.spots.sortedByDescending { it.latitude }
        // Trop de spots pour l'écran (Landes) : la carte s'allonge et on la fait glisser, les noms ne se chevauchent pas.
        val head = if (parts.size > 1) 44f else 0f
        val h = maxOf(maxHeight.value, 96f + head + 34f + (spots.size - 1) * 31f)
        val xs = spots.map { mercatorX(it.longitude) }
        val ys = spots.map { mercatorY(it.latitude) }
        val spanX = xs.max() - xs.min()
        val spanY = ys.max() - ys.min()
        val top = 96f + head
        val bottom = h - 34f
        val right = w - 12f
        val measurer = rememberTextMeasurer()
        val base = LocalTextStyle.current
        val nameStyle = base.merge(TextStyle(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold))
        // Toutes les étiquettes sont à gauche de leur point : un nom trop long est coupé, et l'échelle laisse à chacun sa place.
        val fixed = (if (stars) 29f else 0f) + 92f + 116f
        val nameMax = (right - fixed - 24f).coerceAtLeast(60f)
        val needs = spots.map { minOf(with(density) { measurer.measure(spotLabel(it.name), nameStyle, maxLines = 1, softWrap = false).size.width.toDp().value }, nameMax) + fixed }
        // Côte d'est en ouest : les étiquettes s'alignent en colonne à gauche du point le plus à l'ouest, et des traits les relient.
        val column = spanX > spanY
        // Taille du monde en dp : les spots tiennent dans le cadre, sans agrandir plus qu'environ 0,6° de large.
        var world = w * 360 / 0.6
        if (spanY > 0) world = minOf(world, (bottom - top) / spanY)
        for (i in spots.indices) {
            val span = if (column) spanX else xs.max() - xs[i]
            if (span > 0) world = minOf(world, maxOf(right - needs[i], 40f) / span)
        }
        // Coin haut gauche de l'écran, en coordonnées du monde : la côte à droite.
        val x0 = xs.max() - right / world
        val y0 = (ys.max() + ys.min()) / 2 - (top + bottom) / 2 / world

        // Les photos : un niveau de tuiles adapté, gardées en mémoire tant que la carte est ouverte.
        val zoom = (ln(world * min(density.density, 2f) * 0.75 / 256) / ln(2.0)).roundToInt().coerceIn(5, 13)
        val n = 2.0.pow(zoom)
        val keys = buildList {
            for (tx in floor(x0 * n).toInt()..floor((x0 + w / world) * n).toInt())
                for (ty in floor(y0 * n).toInt()..floor((y0 + h / world) * n).toInt())
                    if (tx >= 0 && ty >= 0 && tx < n && ty < n) add(Triple(zoom, tx, ty))
        }.take(80)
        val client = remember { defaultHttpClient() }
        DisposableEffect(client) { onDispose { client.close() } }
        val tiles = remember { mutableStateMapOf<Triple<Int, Int, Int>, ImageBitmap>() }
        val loading = remember { HashSet<Triple<Int, Int, Int>>() }
        val scope = rememberCoroutineScope()
        LaunchedEffect(keys) {
            keys.filter { it !in tiles && loading.add(it) }.forEach { key ->
                scope.launch {
                    runCatching {
                        val bytes: ByteArray = client.get("$IGN_TILES&TILEMATRIX=${key.first}&TILECOL=${key.second}&TILEROW=${key.third}").body()
                        tiles[key] = bytes.decodeToImageBitmap()
                    }
                    loading.remove(key)
                }
            }
        }

        val dots = spots.indices.map { Offset(((xs[it] - x0) * world).toFloat(), ((ys[it] - y0) * world).toFloat()) }
        val labelY = spreadLabels(dots.map { it.y }, 31f, top, bottom)
        // Le bout droit du trait de chaque étiquette (au point, ou à la colonne).
        val ends = dots.map { if (column) dots.minOf { d -> d.x } else it.x }
        val shadow = Shadow(Color.Black, Offset(0f, 2f), 10f)
        val ink = base.merge(TextStyle(color = Color.White, shadow = shadow))
        Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
          Box(modifier = Modifier.fillMaxWidth().height(h.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val u = 1.dp.toPx()
                keys.forEach { key ->
                    val image = tiles[key] ?: return@forEach
                    val side = (world / n).toFloat() * u
                    val l = ((key.second / n - x0) * world).toFloat() * u
                    val t = ((key.third / n - y0) * world).toFloat() * u
                    drawImage(image, dstOffset = IntOffset(floor(l).toInt(), floor(t).toInt()), dstSize = IntSize(ceil(side).toInt() + 1, ceil(side).toInt() + 1))
                }
                drawRect(Brush.horizontalGradient(0f to Color(0x99062235), 0.6f to Color(0x33062235), 1f to Color.Transparent))
                spots.forEachIndexed { i, spot ->
                    val dot = Offset(dots[i].x * u, dots[i].y * u)
                    val ly = labelY[i] * u
                    val end = ends[i] * u
                    if (abs(labelY[i] - dots[i].y) > 6f || dot.x - end > 6 * u) drawLine(Color(0x99FFFFFF), Offset(end - 8 * u, ly), dot, u)
                    val now = spotNow(spot.name)
                    if (now != null) {
                        val wave = 48 * floatArrayOf(0.55f, 0.75f, 0.95f)[waveSizeStep(now.heightM)] * u
                        drawLine(now.color, Offset(end - 111 * u, ly), Offset(end - 9 * u, ly), 2 * u, StrokeCap.Round)
                        drawWave(end - 11 * u - wave, ly, wave, now.color, 1.8f * u)
                    }
                    val favorite = spot.name in favorites
                    val radius = (if (favorite) 6f else 4.5f) * u
                    drawCircle(if (favorite) Refonte.Favori else Color.White, radius, dot)
                    drawCircle(MAP_INK, radius, dot, style = Stroke(1.5f * u))
                }
            }

            spots.forEachIndexed { i, spot ->
                val favorite = spot.name in favorites
                val now = spotNow(spot.name)
                // Le nom et le vent, au bout du trait.
                Row(
                    modifier = Modifier.anchor(ends[i] - 116f, labelY[i]).height(30.dp).clickable { onSpot(spot.name) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (stars) SpotStar(favorite, { onStar(spot.name) }, size = 15.dp, outline = Color.White)
                    Text(
                        spotLabel(spot.name), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = nameMax.dp),
                        style = ink.merge(TextStyle(fontSize = 13.sp, fontWeight = if (favorite) FontWeight.ExtraBold else FontWeight.Medium, color = if (favorite) Refonte.Favori else Color.White))
                    )
                    if (now != null) {
                        Text(SurfUnitsHelper.formatWindValue(now.windKmh, windUnit), style = ink.merge(TextStyle(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)), modifier = Modifier.padding(start = 6.dp))
                        Text(" " + SurfUnitsHelper.getWindUnitSymbol(windUnit), style = ink.merge(TextStyle(fontSize = 10.sp)))
                        Box(modifier = Modifier.padding(horizontal = 3.dp)) { WindArrow(now.windFrom, now.windColor, 9.dp) }
                        Text(SurfUnitsHelper.formatCardinalFr(compassOf(now.windFrom)), style = ink.merge(TextStyle(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)))
                    }
                }
                // La hauteur au-dessus du trait ; toute la longueur du trait ouvre le spot.
                Box(
                    modifier = Modifier.anchor(ends[i] - 7f, labelY[i]).size(104.dp, 30.dp).clickable { onSpot(spot.name) }
                ) {
                    if (now != null) Row(modifier = Modifier.align(Alignment.TopStart).offset(y = (-2).dp)) {
                        Text(heightText(now.heightM) + " m", style = ink.merge(TextStyle(fontSize = 13.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.ExtraBold)), modifier = Modifier.alignByBaseline())
                        if (now.offshore) Text(" " + tr("large"), style = ink.merge(TextStyle(fontSize = 9.5.sp, lineHeight = 14.sp)), modifier = Modifier.alignByBaseline())
                    }
                }
            }
          }
        }

        Column(modifier = Modifier.fillMaxWidth().background(Refonte.fond().copy(alpha = 0.9f)).padding(horizontal = 6.dp, vertical = 8.dp)) {
            if (onClose != null) EnTetePage(tr(region.name), onBack = onBack, onClose = onClose)
            else EnTetePage(tr(region.name), onBack = onBack, onClose = onBack)
            if (parts.size > 1) Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                parts.forEach { name -> PuceRefonte(tr(name), name == region.name, Modifier.weight(1f), taille = 13.sp) { onPart(name) } }
            }
        }
        if (keys.any { it in tiles }) Text("© IGN", fontSize = 11.sp, style = ink, modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp))
    }
}

/** Pose un élément à gauche d'un point (en dp), centré en hauteur, sans sortir de l'écran. */
private fun Modifier.anchor(x: Float, y: Float): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(Constraints())
    layout(constraints.maxWidth, constraints.maxHeight) {
        placeable.place((x.dp.roundToPx() - placeable.width).coerceAtLeast(0), y.dp.roundToPx() - placeable.height / 2)
    }
}
