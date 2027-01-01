package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.surfcast.surfforecast.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/** La mer sous les couleurs : celle des photos de l'IGN au large, pour qu'on ne voie pas de bord au zoom x3. */
internal val MAP_SEA = Color(0xFF0A3B59)
private val INK = Color(0xFF06202C)

/** Une photo de la terre (la mer y est transparente) et ses bords, en Web Mercator. */
/** [fade] : le bas s'efface, pour se fondre dans la photo d'en dessous (frontière espagnole). */
internal class MapPhoto(val image: ImageBitmap, val x0: Double, val x1: Double, val y0: Double, val y1: Double, val fade: Boolean = false)

private class PhotoSpec(val file: String, val west: Double, val east: Double, val north: Double, val south: Double)

private val OCEAN_PHOTO = PhotoSpec("fond_atlantique", -92.0, 22.0, 76.0, -40.0)
private val EUROPE_PHOTO = PhotoSpec("fond_europe", -44.0, 22.0, 62.0, 20.0)
private val COAST_PHOTO = PhotoSpec("fond_facade", -12.0, 2.0, 50.0, 29.0)

/** Les photos embarquées et les masques de la mer, chargés quand ils servent : « Où surfer » et la vue « Carte ». */
internal open class MapPhotos(protected val scope: CoroutineScope) {
    private val photos = mutableStateMapOf<String, MapPhoto>()
    protected val asked = HashSet<Any>()
    private val masks = mutableStateMapOf<String, SeaMask>()

    private fun photo(p: PhotoSpec): MapPhoto? = photo(p.file, mercatorX(p.west), mercatorX(p.east), mercatorY(p.north), mercatorY(p.south))

    protected fun photo(file: String, x0: Double, x1: Double, y0: Double, y1: Double): MapPhoto? {
        photos[file]?.let { return it }
        if (asked.add(file)) scope.launch {
            runCatching { Res.readBytes("files/carte/$file.webp").let { withContext(Dispatchers.Default) { it.decodeToImageBitmap() } } }
                .onSuccess { photos[file] = MapPhoto(it, x0, x1, y0, y1) }.onFailure { asked.remove(file) }
        }
        return null
    }

    private fun mask(p: PhotoSpec): SeaMask? {
        masks[p.file]?.let { return it }
        if (asked.add(p.file + "_mer")) scope.launch {
            runCatching {
                val bytes = Res.readBytes("files/carte/${p.file}_mer.png")
                masks[p.file] = withContext(Dispatchers.Default) {
                    val image = bytes.decodeToImageBitmap()
                    val px = IntArray(image.width * image.height)
                    image.readPixels(px)
                    SeaMask(image.width, image.height, BooleanArray(px.size) { px[it] and 255 > 127 }, mercatorX(p.west), mercatorX(p.east), mercatorY(p.north), mercatorY(p.south))
                }
            }.onFailure { asked.remove(p.file + "_mer") }
        }
        return null
    }

    /** Le masque de la mer qui va avec la vue. */
    fun maskFor(view: SeaMapView): SeaMask? = mask(if (view.ocean) OCEAN_PHOTO else EUROPE_PHOTO)

    /** Mer ou terre en un point, sur le masque le plus fin qui le couvre ; faux tant qu'aucun n'est chargé. */
    fun isSea(lat: Double, lon: Double): Boolean {
        val x = mercatorX(lon)
        val y = mercatorY(lat)
        val m = listOf(EUROPE_PHOTO, OCEAN_PHOTO).firstNotNullOfOrNull { p -> mask(p)?.takeIf { x in it.x0..it.x1 && y in it.y0..it.y1 } }
        return m?.isSea(x, y) ?: false
    }

    /** Les photos de la terre à dessiner, de la plus large à la plus nette. */
    fun land(view: SeaMapView): List<MapPhoto> = buildList {
        if (view.z < 4.2) photo(OCEAN_PHOTO)?.let(::add)
        if (!view.ocean) photo(EUROPE_PHOTO)?.let(::add)
        if (view.z > 5.6) photo(COAST_PHOTO)?.takeIf { view.z > 6.1 }?.let(::add)
    }
}

/** Les images de la carte « Où surfer » : les mêmes, plus les secteurs et les photos de l'IGN en France au zoom x3. */
internal class MapImages(private val s: WhereMapState, scope: CoroutineScope, private val client: HttpClient) : MapPhotos(scope) {
    private val tiles = mutableStateMapOf<Triple<Int, Int, Int>, ImageBitmap>()

    /** Le dernier champ calculé (contours, chiffres) et la zone touchée : lus au toucher et par l'encart. */
    var field: MapField? = null
        private set
    var zone by mutableStateOf<MapZone?>(null)
    private var fieldKey: Any? = null
    /** Change à chaque champ calculé : la légende s'y accroche. */
    var fieldCount by mutableIntStateOf(0)
        private set
    private var colors: ImageBitmap? = null

    fun sectors(geo: MapFrameGeo): List<MapPhoto> = if (geo.view.z <= 7.9) emptyList() else MAP_SECTORS.mapNotNull { m ->
        val (x0, x1, y0, y1) = m.photo?.map { it / 1024.0 } ?: return@mapNotNull null
        if (geo.px(x1) < 0 || geo.px(x0) > geo.w || geo.py(y1) < 0 || geo.py(y0) > geo.h) null else photo("secteur-${m.id}", x0, x1, y0, y1)
    }

    /** Les photos de l'IGN, en France seulement (ailleurs leur licence n'est pas confirmée). */
    fun ign(geo: MapFrameGeo, density: Float): List<MapPhoto> {
        if (geo.view.z <= 7.9) return emptyList()
        val zoom = (geo.view.z + ln(minOf(density, 2f) * 0.75) / ln(2.0)).roundToInt().coerceIn(8, 12)
        val n = 2.0.pow(zoom)
        val out = ArrayList<MapPhoto>()
        for (tx in floor(geo.mx(0f) * n).toInt()..floor(geo.mx(geo.w) * n).toInt())
            for (ty in floor(geo.my(0f) * n).toInt()..floor(geo.my(geo.h) * n).toInt()) {
                val lon = mercatorLon((tx + .5) / n)
                if (!inFrance(mercatorLat((ty + .5) / n), lon)) continue
                val fade = !inFrance(mercatorLat((ty + 1.5) / n), lon)
                val key = Triple(zoom, tx, ty)
                val image = tiles[key]
                if (image != null) { out.add(MapPhoto(image, tx / n, (tx + 1) / n, ty / n, (ty + 1) / n, fade)); continue }
                if (asked.add(key)) scope.launch {
                    runCatching {
                        val bytes: ByteArray = client.get("$IGN_TILES&TILEMATRIX=$zoom&TILECOL=$tx&TILEROW=$ty").body()
                        if (tiles.size > 120) { asked.removeAll(tiles.keys.toSet()); tiles.clear() }
                        tiles[key] = bytes.decodeToImageBitmap()
                    }.onFailure { asked.remove(key) }
                }
            }
        return out
    }

    /** La mention des sources, selon ce qui est à l'écran. */
    val credit: String get() {
        val ign = if (s.view.z > 7.9 && tiles.isNotEmpty() && s.sector.photo == null) "© IGN · " else ""
        return "$ign© ESA WorldCover 2021, Copernicus Sentinel\nPrévisions Open-Meteo"
    }

    /** Le champ à l'heure affichée, recalculé seulement si la vue, l'heure, la carte ou le modèle changent. */
    fun fieldAt(geo: MapFrameGeo, epochS: Double): Pair<MapField, ImageBitmap>? {
        val grid = s.grid ?: return null
        val mask = maskFor(geo.view)
        val key = listOf(geo.view, geo.w, geo.h, epochS, s.mode, grid, mask)
        if (key != fieldKey) {
            val f = MapField(geo, s.mode, grid.at(epochS), mask)
            colors = f.colorImage(if (geo.view.ocean) grid.south else -90.0).png().decodeToImageBitmap()
            field = f
            fieldKey = key
            fieldCount++
        }
        return field!! to colors!!
    }

    /** Les couleurs visibles à l'écran, pour la légende. */
    fun visibleStops(): List<Int> {
        val f = field ?: return emptyList()
        val count = IntArray(f.mode.stops.size)
        var n = 0
        var y = 110f
        while (y < f.geo.h - 100) {
            var x = 6f
            while (x < f.geo.w) {
                if (f.isSea(x, y)) { count[f.mode.nearestStop(f.at(x, y))]++; n++ }
                x += 12
            }
            y += 12
        }
        return count.indices.filter { count[it] > n * .004 }
    }
}

private const val IGN_TILES = "https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS" +
    "&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg"

@Composable
internal fun rememberMapImages(s: WhereMapState): MapImages {
    val scope = rememberCoroutineScope()
    val client = remember { defaultHttpClient() }
    DisposableEffect(client) { onDispose { client.close() } }
    val images = remember { MapImages(s, scope, client) }
    // La légende suit l'écran, cinq fois par seconde au plus.
    LaunchedEffect(s.legendOpen) {
        if (s.legendOpen) snapshotFlow { images.fieldCount }.collect {
            delay(200)
            s.visibleStops = images.visibleStops()
        }
    }
    return images
}

/** Un texte écrit sur la carte : rempli, et son contour sombre. */
private class MapText(val fill: TextLayoutResult, val edge: TextLayoutResult)

/** Les textes de la carte, mesurés une fois. */
private class MapTexts(private val measurer: TextMeasurer, private val base: TextStyle, private val density: Density) {
    private val kept = HashMap<String, MapText>()
    private fun style(size: Float, weight: Int, color: Color, edge: Float?) = with(density) {
        base.merge(TextStyle(
            fontSize = size.dp.toSp(), fontWeight = FontWeight(weight), color = color,
            drawStyle = edge?.let { Stroke(it.dp.toPx(), join = StrokeJoin.Round) }
        ))
    }

    fun of(text: String, size: Float, weight: Int, color: Color, edge: Float): MapText = keep("$text\t$size\t$weight\t$color") {
        MapText(
            measurer.measure(text, style(size, weight, color, null), softWrap = false, maxLines = 1),
            measurer.measure(text, style(size, weight, INK.copy(alpha = if (size > 10 && weight == 800) .8f else .72f), edge), softWrap = false, maxLines = 1)
        )
    }

    /** « Lacanau • 1,8 m ». */
    fun spot(name: String, favorite: Boolean, value: String): MapText = keep("$name\t$favorite\t$value") {
        fun line(fill: Boolean) = buildAnnotatedString {
            fun span(weight: Int, color: Color) = if (fill) SpanStyle(fontWeight = FontWeight(weight), color = color) else SpanStyle(fontWeight = FontWeight(weight))
            withStyle(span(if (favorite) 800 else 700, if (favorite) Refonte.Favori else Color.White)) { append(name) }
            if (value.isNotEmpty()) {
                withStyle(span(500, Color(0xFFB9CBD6))) { append(" • ") }
                withStyle(span(800, Color.White)) { append(value) }
            }
        }
        MapText(
            measurer.measure(line(true), style(10.5f, 700, Color.White, null), softWrap = false, maxLines = 1),
            measurer.measure(line(false), style(10.5f, 700, INK.copy(alpha = .72f), 2.6f), softWrap = false, maxLines = 1)
        )
    }

    private inline fun keep(key: String, make: () -> MapText): MapText {
        kept[key]?.let { return it }
        if (kept.size > 500) kept.clear()
        return make().also { kept[key] = it }
    }
}

/** Écrit un texte : [x] à gauche et [baseline] en dp. */
private fun DrawScope.write(t: MapText, x: Float, baseline: Float) {
    val at = Offset(x.dp.toPx(), baseline.dp.toPx() - t.fill.firstBaseline)
    drawText(t.edge, topLeft = at)
    // Fill en toutes lettres : sur Android les deux textes partagent le même pinceau, qui garderait sinon le trait du contour.
    drawText(t.fill, topLeft = at, drawStyle = Fill)
}

/** Un spot posé : son point, et son étiquette si elle a trouvé sa place. */
private class PlacedSpot(val spot: MapSpot, val x: Float, val y: Float, val favorite: Boolean, val radius: Float, val line: MapText, val under: MapText?, val box: Box4)

private class SpotPoint(val spot: MapSpot, var x: Float, var y: Float, val favorite: Boolean, val now: SpotAt?, var sides: List<String>, val facing: Int)

@Composable
internal fun WhereMapCanvas(s: WhereMapState, images: MapImages) {
    val measurer = rememberTextMeasurer(64)
    val base = LocalTextStyle.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val texts = remember(base, density) { MapTexts(measurer, base, density) }
    s.density = density.density
    Canvas(Modifier.fillMaxSize().onGloballyPositioned { s.rootX = it.positionInRoot().x / density.density }) {
        if (s.w <= 0f) return@Canvas
        val geo = MapFrameGeo(s.view, s.w, s.h)
        val z = s.view.z
        drawRect(MAP_SEA)
        val alpha = ((7.5 - z) / .6).coerceIn(0.0, 1.0).toFloat()
        val touched = s.touched
        // Les contours servent aussi, sans couleurs, à la zone touchée au zoom x3.
        val made = if (alpha > 0f || touched is Touched.Sea) images.fieldAt(geo, s.drawnS) else null
        val field = made?.first
        if (made != null && alpha > 0f) drawImage(
            made.second, dstSize = IntSize((made.second.width * MapField.COLOR_CELL).dp.roundToPx(), (made.second.height * MapField.COLOR_CELL).dp.roundToPx()), alpha = alpha
        )
        // Places : les spots d'abord, puis les chiffres des lignes, puis les flèches.
        val bottom = listOf("pays", "fiche", "temps", "note", "credit", "lecture").mapNotNull { s.panels[it]?.t }.minOrNull() ?: s.h
        val room = MapRoom(s.w, listOf(Box4(0f, 0f, s.w, MAP_TOP_H.toFloat())) + s.panels.values)
        val spots = placeSpots(s, geo, room, texts, bottom)
        s.hits = spots.map { SpotHit(it.spot, minOf(it.box.l, it.x - 8), maxOf(it.box.r, it.x + 8), (it.box.t + it.box.b) / 2) }
        val zone = if (field != null && touched is Touched.Sea) field.zoneAt(geo.px(mercatorX(touched.lon)), geo.py(mercatorY(touched.lat))) else null
        if (images.zone !== zone && !(images.zone == null && zone == null)) images.zone = zone
        val labels = field?.lines?.mapNotNull { line -> placeNumber(s, field, line, room, texts, bottom) }.orEmpty()
        val seaLayer: () -> Unit = { if (field != null) drawSea(s, field, zone, room, if (zone != null && alpha < .01f) 1f else alpha, bottom) }
        if (z <= 7.9) seaLayer()
        (images.land(s.view) + images.sectors(geo) + images.ign(geo, density.density)).forEach { drawPhoto(it, geo) }
        if (z > 7.9) seaLayer()
        // Les chiffres par-dessus la terre : un bout de chiffre près de la côte n'est pas coupé.
        labels.forEach { (text, box) -> write(text, box.l + 3, (box.t + box.b) / 2 + 3.8f) }
        (touched as? Touched.Sector)?.let { drawSector(it.sector, geo) }
        spots.forEach { drawSpot(it, (touched as? Touched.Spot)?.spot?.name == it.spot.name) }
    }
}

internal fun DrawScope.drawPhoto(p: MapPhoto, geo: MapFrameGeo) {
    if (p.fade) {
        val box = Rect(geo.px(p.x0) * density, geo.py(p.y0) * density, geo.px(p.x1) * density, geo.py(p.y1) * density).inflate(2f)
        drawIntoCanvas { it.saveLayer(box, Paint()) }
        drawPhoto(MapPhoto(p.image, p.x0, p.x1, p.y0, p.y1), geo)
        drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent), box.top, box.bottom), box.topLeft, box.size, blendMode = BlendMode.DstIn)
        drawIntoCanvas { it.restore() }
        return
    }
    val u = density
    val l = geo.px(p.x0) * u
    val t = geo.py(p.y0) * u
    val r = geo.px(p.x1) * u
    val b = geo.py(p.y1) * u
    if (r < 0 || b < 0 || l > size.width || t > size.height) return
    // Seule la partie visible est dessinée : une grande image très agrandie déborde des limites de certains téléphones.
    val iw = p.image.width
    val ih = p.image.height
    val sl = floor(maxOf(0f, -l) / (r - l) * iw).toInt().coerceIn(0, iw - 1)
    val st = floor(maxOf(0f, -t) / (b - t) * ih).toInt().coerceIn(0, ih - 1)
    val sr = (floor(minOf(1f, (size.width - l) / (r - l)) * iw).toInt() + 2).coerceIn(sl + 1, iw)
    val sb = (floor(minOf(1f, (size.height - t) / (b - t)) * ih).toInt() + 2).coerceIn(st + 1, ih)
    val x0 = l + (r - l) * sl / iw
    val y0 = t + (b - t) * st / ih
    val x1 = l + (r - l) * sr / iw
    val y1 = t + (b - t) * sb / ih
    val at = IntOffset(floor(x0).toInt(), floor(y0).toInt())
    drawImage(p.image, IntOffset(sl, st), IntSize(sr - sl, sb - st), at, IntSize((x1 - at.x).roundToInt() + 1, (y1 - at.y).roundToInt() + 1))
}

/** Le chiffre d'une ligne, au point le plus haut où il tient. */
private fun DrawScope.placeNumber(s: WhereMapState, field: MapField, line: ContourLine, room: MapRoom, texts: MapTexts, bottom: Float): Pair<MapText, Box4>? {
    line.label = null
    if (line.short && !line.closed) return null
    val text = texts.of(s.amountText(line.value.toFloat()) + " " + s.unit, 10.5f, 800, Color.White, 3.5f)
    val half = text.fill.size.width / density / 2 + 3
    for (k in (0 until line.size).sortedBy { line.points[2 * it + 1] }) {
        val x = line.points[2 * k]
        val y = line.points[2 * k + 1]
        if (y < 92 || y > bottom - 10) continue
        val box = Box4(x - half, y - 7, x + half, y + 7)
        if (field.isSea(x, y) && room.free(box)) {
            room.take(box)
            line.label = box
            return text to box
        }
    }
    return null
}

/** Le voile hors de la zone, les lignes de contour et les flèches de direction. */
private fun DrawScope.drawSea(s: WhereMapState, field: MapField, zone: MapZone?, room: MapRoom, alpha: Float, bottom: Float) {
    val u = density
    val step = MapField.STEP
    if (zone != null) drawImage(
        field.veil(zone).png().decodeToImageBitmap(), dstOffset = IntOffset((-1.5f * step * u).roundToInt(), (-1.5f * step * u).roundToInt()),
        dstSize = IntSize((field.nx * step * u).roundToInt(), (field.ny * step * u).roundToInt())
    )
    val thin = Path()
    val strong = Path()
    for (line in field.lines) {
        val path = if (zone != null && field.touches(line, zone)) strong else thin
        // La ligne s'arrête de chaque côté de son chiffre.
        val gap = if (zone == null) line.label else null
        var pen = false
        val n = if (line.closed) line.size + 1 else line.size
        for (i in 0 until n) {
            val k = i % line.size
            val x = line.points[2 * k]
            val y = line.points[2 * k + 1]
            if (gap != null && x > gap.l && x < gap.r && y > gap.t && y < gap.b) { pen = false; continue }
            if (pen) path.lineTo(x * u, y * u) else path.moveTo(x * u, y * u)
            pen = true
        }
    }
    fun stroke(p: Path, width: Float, c: Color) = drawPath(p, c, alpha = alpha, style = Stroke(width * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    stroke(thin, 3f, INK.copy(alpha = .33f))
    stroke(thin, 1.3f, Color.White)
    stroke(strong, 5f, INK.copy(alpha = .33f))
    stroke(strong, 2.6f, Color.White)

    val now = s.grid?.at(s.drawnS) ?: return
    val arrows = Path()
    var row = 0
    while (100 + row * 54 < bottom) {
        val y = 100f + row * 54
        var x = if (row % 2 == 1) 48f else 20f
        while (x < s.w) {
            if (field.isSea(x, y) && !room.near(x, y)) {
                val a = now.heading(field.geo.lat(y), field.geo.lon(x)) * PI / 180
                val c = cos(a).toFloat()
                val d = sin(a).toFloat()
                fun p(px: Float, py: Float) = Offset((x + px * c - py * d) * u, (y + px * d + py * c) * u)
                p(-6f, 0f).let { arrows.moveTo(it.x, it.y) }
                p(6f, 0f).let { arrows.lineTo(it.x, it.y) }
                p(2f, -3.5f).let { arrows.moveTo(it.x, it.y) }
                p(6f, 0f).let { arrows.lineTo(it.x, it.y) }
                p(2f, 3.5f).let { arrows.lineTo(it.x, it.y) }
            }
            x += 56
        }
        row++
    }
    stroke(arrows, 3f, INK.copy(alpha = .35f))
    stroke(arrows, 1.3f, Color.White.copy(alpha = .85f))
}

/** Le secteur choisi : une bande claire au contour net, le long de la côte. */
private fun DrawScope.drawSector(m: MapSector, geo: MapFrameGeo) {
    val u = density
    val wide = when (geo.view.level) { 0 -> 12f; 3 -> 30f; else -> 22f }
    val path = Path()
    m.coast.forEachIndexed { i, (x, y) -> if (i == 0) path.moveTo(geo.px(x) * u, geo.py(y) * u) else path.lineTo(geo.px(x) * u, geo.py(y) * u) }
    fun stroke(width: Float) = Stroke(width * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawIntoCanvas { it.saveLayer(Rect(Offset.Zero, size), Paint()) }
    drawPath(path, INK.copy(alpha = .6f), style = stroke(wide + 7))
    drawPath(path, Color.White, style = stroke(wide + 4))
    drawPath(path, Color.Black, style = stroke(wide), blendMode = BlendMode.Clear)
    drawPath(path, Color(0x5927C5E8), style = stroke(wide))
    drawIntoCanvas { it.restore() }
}

private fun DrawScope.drawSpot(p: PlacedSpot, chosen: Boolean) {
    val u = density
    val at = Offset(p.x * u, p.y * u)
    if (chosen) drawCircle(Refonte.Souligne, (p.radius + 4) * u, at, style = Stroke(2.5f * u))
    drawCircle(if (p.favorite) Refonte.Favori else Color.White, p.radius * u, at)
    drawCircle(INK, p.radius * u, at, style = Stroke(1.5f * u))
    val x = p.box.l + 4.5f
    val dot = Offset((x + 2.2f) * u, (p.box.t + 8.8f) * u)
    drawCircle(INK.copy(alpha = .72f), 2.5f * u, dot, style = Stroke(2.6f * u))
    drawCircle(Refonte.Souligne, 2.5f * u, dot)
    write(p.line, x + 8, p.box.t + 12.4f)
    p.under?.let { write(it, x + 8, p.box.t + 22.5f) }
}

private val SIDES_EUROPE = listOf("d", "bd", "hd", "b", "h", "bg", "hg", "g", "bb", "hh")
private val SIDES_COAST = listOf("g", "d", "hg", "bg", "h", "b", "hd", "bd", "hh", "bb")
private const val LABEL_H = 25f
private const val MAX_SLIDE = 36f

/** Pose les spots : favoris d'abord, aucune étiquette coupée ni superposée ; celles qui n'ont pas la place ne sont pas montrées. */
private fun DrawScope.placeSpots(s: WhereMapState, geo: MapFrameGeo, room: MapRoom, texts: MapTexts, bottom: Float): List<PlacedSpot> {
    val level = geo.view.level
    if (level == 0) return emptyList()
    val favorites = s.favorites.map { it.name }.toSet()
    var list = s.drawn.map { m ->
        SpotPoint(m, geo.px(m.x), geo.py(m.y), m.name in favorites, s.at(m), if (level == 1) SIDES_EUROPE else SIDES_COAST, m.spot.idealSwellDirection ?: 0)
    }
    val order = compareByDescending<SpotPoint> { if (it.spot.main) (if (it.favorite) 2 else 1) else if (it.favorite) 1 else 0 }.thenBy { it.y }
    if (level == 3) list = spreadAlongCoast(list, s.w, bottom, order)
    if (level > 1) list = list.sortedWith(order)
    val radius = when (level) { 1 -> 3.5f; 3 -> 4f; else -> 4.5f }
    val seen = list.filter { it.x > 4 && it.x < s.w - 4 && it.y > 82 && it.y < bottom - 4 && !room.covers(it.x, it.y) }
    seen.forEach { room.take(Box4(it.x - radius - 1, it.y - radius - 1, it.x + radius + 1, it.y + radius + 1)) }
    val wind = s.mode == MapMode.WIND
    return seen.mapNotNull { p ->
        val c = p.now
        val value = if (c == null) "" else if (wind) s.windText(c.windKmh) else heightText(c.heightM) + " m"
        val under = if (c == null) null else if (wind) SurfUnitsHelper.formatCardinalFr(compassOf(c.windFrom))
        else "${c.periodS.roundToInt()} s" + if (c.offshore) " · " + tr("large") else ""
        val line = texts.spot(p.spot.label, p.favorite, value)
        val box = room.place(p.x, p.y, line.fill.size.width / density + 17, LABEL_H, p.sides) ?: return@mapNotNull null
        PlacedSpot(p.spot, p.x, p.y, p.favorite, radius, line, under?.let { texts.of(it, 9.5f, 700, Color(0xFFDBE7EE), 2.6f) }, box)
    }
}

/** Au secteur : les spots d'une côte tournée vers l'ouest glissent un peu le long d'elle pour que tous les noms tiennent, sans traits. */
private fun spreadAlongCoast(all: List<SpotPoint>, w: Float, bottom: Float, order: Comparator<SpotPoint>): List<SpotPoint> {
    val top = 96f
    val low = bottom - 21
    val gap = 27.5f
    var row = all.filter { it.facing in 240..320 && it.y > 50 && it.y < low + 90 && it.x > 0 && it.x < w }
    if (row.size < 2 || low <= top) return all
    val coast = row.map { it.x to it.y }.sortedBy { it.second }
    val places = ((low - top) / gap).toInt() + 1
    val dropped = row.sortedWith(order).drop(places).toMutableSet()
    row = row.filter { it !in dropped }.sortedBy { it.y }
    fun xAt(y: Float): Float {
        val i = coast.indexOfFirst { it.second >= y }.let { if (it < 0) coast.lastIndex else it }.coerceAtLeast(1)
        val (ax, ay) = coast[i - 1]
        val (bx, by) = coast[i]
        return ax + (bx - ax) * (if (by == ay) 0f else ((y - ay) / (by - ay)).coerceIn(0f, 1f))
    }
    // Un point ne s'éloigne pas de sa plage : si la côte est trop chargée, les spots les moins suivis attendent un zoom plus fort.
    while (row.size > 1) {
        val ys = spreadLabels(row.map { it.y }, gap, top, low)
        val moved = row.indices.filter { abs(ys[it] - row[it].y) > MAX_SLIDE }.map { row[it] }
        if (moved.isEmpty()) {
            row.forEachIndexed { i, p -> p.x = xAt(ys[i]); p.y = ys[i]; p.sides = listOf("g", "d") }
            break
        }
        val out = moved.maxWith(order)
        dropped += out
        row = row - out
    }
    return all.filter { it !in dropped }
}
