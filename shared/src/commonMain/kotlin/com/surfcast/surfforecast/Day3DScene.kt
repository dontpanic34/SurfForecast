package com.surfcast.surfforecast

import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/** La page et les cartes de la maquette : toujours sombres. */
internal val SCENE_DARK = Color(0xFF08121A)
internal val SCENE_CARD = Color(0xFF10222D)

/** Les mesures de la maquette : la carte fait 868 unités de large. */
private const val CARD_UNITS = 868f

private val inkShadow = Shadow(Color(0xB3000000), Offset(0f, 2f), 7f)

private fun oneDecimal(v: Double) = formatDecimal(v, 1).replace('.', ',')

/** Sur les courbes : glisser à l'horizontale change l'heure ; un geste vertical est laissé à la page. */
private fun Modifier.hourSlide(hours: List<HourlyUiModel>, cells: List<TimeCell>, tapPicks: Boolean, onTap: () -> Unit = {}, onHour: (HourlyUiModel) -> Unit): Modifier =
    pointerInput(hours, cells, tapPicks) {
        fun pick(x: Float) {
            if (cells.isEmpty()) return
            val k = (x / size.width * cells.size).toInt().coerceIn(0, cells.lastIndex)
            hours.getOrNull(cells[k].representativeIndex())?.let(onHour)
        }
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true)
            var total = Offset.Zero
            var locked = false
            while (true) {
                val ch = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                if (ch.isConsumed) return@awaitEachGesture
                if (!ch.pressed) break
                total += ch.positionChange()
                if (!locked && total.getDistance() > viewConfiguration.touchSlop) {
                    if (abs(total.x) > abs(total.y)) locked = true else return@awaitEachGesture
                }
                if (locked) { pick(ch.position.x); ch.consume() }
            }
            if (!locked) { onTap(); if (tapPicks) pick(down.position.x) }
        }
    }

/** La poignée entre deux parties de l'écran : on la glisse vers le haut ou le bas pour changer les tailles. */
@Composable
internal fun SizeHandle(modifier: Modifier = Modifier, onDrag: (Float) -> Unit) {
    val density = LocalDensity.current
    val current by rememberUpdatedState(onDrag)
    Box(
        modifier = modifier.width(120.dp).pointerInput(Unit) {
            detectVerticalDragGestures(onDragEnd = { Scene3D.saveSizes() }, onDragCancel = { Scene3D.saveSizes() }) { ch, dy ->
                ch.consume(); current(dy / density.density)
            }
        },
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.width(44.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.75f)).border(1.dp, Color(0x99000000), CircleShape))
    }
}

/** En 3D ([camera]) : un doigt longe la côte (et laisse filer), deux doigts montent ou descendent la caméra. L'heure, elle, se choisit sur les courbes. */
private fun Modifier.seaGestures(minZoom: Float, camera: Boolean): Modifier = pointerInput(minZoom, camera) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        var total = Offset.Zero
        var locked = false; var pinched = false; var gone = false
        var speed = 0f; var last = down.uptimeMillis
        // Deux doigts : pincer ou pivoter (vue du ciel), le premier des deux mouvements qui se voit.
        var turning: Boolean? = null; var angle = 0f; var spread = 1f
        if (camera) Sea3DHost.pan(0f)
        while (true) {
            val ev = awaitPointerEvent()
            if (ev.changes.none { it.pressed }) { if (!locked && !pinched && !gone && ev.changes.none { it.isConsumed }) Scene3D.editing = null; break }
            // Un bloc en réglage, ou l'image fixe : rien ne bouge ; un simple toucher à côté termine le réglage.
            if (Scene3D.editing != null || !camera) {
                if (ev.changes.size > 1 || ev.changes.any { it.isConsumed }) gone = true
                total += ev.changes.first().positionChange()
                if (total.getDistance() > viewConfiguration.touchSlop) gone = true
                continue
            }
            if (ev.changes.count { it.pressed } >= 2) {
                pinched = true
                val z = ev.calculateZoom()
                val a = ev.calculateRotation() * PI.toFloat() / 180f
                if (turning == null) {
                    if (Scene3D.zoom < 0.3f && minZoom == 0f) {
                        angle += a; if (z > 0f) spread *= z
                        val l = ln(spread) / LN2
                        if (abs(angle) > 0.12f && abs(angle) > abs(l) * 0.6f) turning = true else if (abs(l) > 0.2f) turning = false
                    } else turning = false
                }
                if (turning == true) { Scene3D.cap -= a; Sea3DHost.turn(a) }
                else if (turning == false && z > 0f && z != 1f) {
                    Scene3D.zoom = (max(Scene3D.zoom, minZoom) + ln(z) / LN2 * 0.9f).coerceIn(minZoom, 2f); Sea3DHost.zoom(Scene3D.zoom)
                    if (Scene3D.zoom > 0.5f) Scene3D.cap = 0f
                }
                ev.changes.forEach { it.consume() }
                continue
            }
            val ch = ev.changes.firstOrNull { it.id == down.id } ?: continue
            if (pinched || gone) continue
            if (ch.isConsumed) { gone = true; continue }
            val d = ch.positionChange(); total += d
            // Caméra pivotée : la côte n'est plus horizontale, le doigt la suit aussi de haut en bas.
            val cap = if (Scene3D.zoom < 0.3f) Scene3D.cap else 0f
            if (!locked && total.getDistance() > viewConfiguration.touchSlop) { if (abs(total.x) > abs(total.y) || abs(cap) > 0.2f) locked = true else gone = true }
            if (locked) {
                val dx = (d.x * cos(cap) - d.y * 1.4f * sin(cap)) / size.width; val dt = (ch.uptimeMillis - last).coerceAtLeast(1L)
                Sea3DHost.pan(dx); speed = speed * 0.6f + dx / dt * 0.4f; ch.consume()
            }
            last = ch.uptimeMillis
        }
        if (pinched) Scene3D.saveZoom() else if (locked) Sea3DHost.fling(speed)
    }
}
private const val LN2 = 0.6931472f

/** La carte au-dessus de la 3D : Motivation, la météo de l'heure ; la phrase dans la couleur de la note ; la houle et le vent en mots, le soleil. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Day3DPhraseCard(hourly: HourlyUiModel, band: ScoreBand, why: String, beachFacing: Int?, showMotivation: Boolean, onMotivationSelect: (Int) -> Unit, onModels: () -> Unit, peak: PeakLabel? = null) {
    val phrase = remember(hourly, band, why, beachFacing) { scenePhrase(hourly, band, why, beachFacing, hourly.rawTime.date.toEpochDays().toInt()) }
    val t = sceneTones()
    val shape = RoundedCornerShape(14.dp)
    Column(modifier = Modifier.fillMaxWidth().clip(shape).background(t.card).then(if (t.light) Modifier.border(1.dp, t.border, shape) else Modifier).padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp)) {
        // Motivation et « Modèles » à gauche, la météo de l'heure à droite ; sur un écran étroit, écrites un point plus petit,
        // et la météo passe à la ligne plutôt que d'être coupée (très grand texte).
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val small = maxWidth / LocalDensity.current.fontScale < 350.dp
            val st = TextStyle(color = t.ink, fontSize = if (small) 11.5.sp else 12.5.sp, fontWeight = FontWeight.Bold)
            val gap = if (small) 6.dp else 9.dp
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (small) 4.dp else 6.dp)) {
                    if (showMotivation) MotivationButton(onMotivationSelect, light = t.light)
                    ModelsPill(hourly.modelSpread, t, onModels)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WeatherIcon(SurfUnitsHelper.resolveRealWeatherEmoji(hourly), if (small) 14.dp else 16.dp)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("${hourly.feelsLike}°", style = st, maxLines = 1, softWrap = false)
                    hourly.seaTemperature?.let {
                        Spacer(modifier = Modifier.width(gap))
                        Text("${tr("Eau")} ${it.roundToInt()}°", style = if (t.light) st.copy(color = t.blue) else st, maxLines = 1, softWrap = false)
                    }
                    Spacer(modifier = Modifier.width(gap))
                    val raining = hourly.precipitationMm >= 0.05
                    CloudCoverIcon(if (small) 12.dp else 14.dp, if (raining) (if (t.light) t.curve else Color(0xFF5AA9E6)) else t.ink.copy(alpha = 0.85f))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(if (raining) oneDecimal(hourly.precipitationMm) + " mm" else "${hourly.cloudCover} %", style = st, maxLines = 1, softWrap = false)
                    Spacer(modifier = Modifier.width(gap))
                    Text("UV ${hourly.uvIndex.roundToInt()}", style = st, maxLines = 1, softWrap = false)
                }
            }
        }
        PhraseAndPeak(tr(phrase.feel), tr(phrase.detail), band, peak)
    }
}

/** « Modèles » : le point dit si les modèles s'accordent (vert), un peu moins (orange) ou pas (rouge) ; un toucher les compare. */
@Composable
private fun ModelsPill(spread: Double, t: SceneTones, onClick: () -> Unit) {
    val tone = when { spread <= 0.0 -> Color(0xFF8EA3B0); spread < 0.2 -> Color(0xFF2BD47A); spread < MODELS_SPLIT_SPREAD -> Color(0xFFFF9A1F); else -> Color(0xFFFF5A55) }
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier.clip(shape).background(if (t.light) t.hollow else Color(0x880B1624)).border(1.dp, t.border, shape)
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(tone))
        Spacer(modifier = Modifier.width(5.dp))
        Text(tr("Modèles"), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = t.ink, maxLines = 1)
    }
}

/**
 * La phrase et son détail, avec à droite le pic de houle de la semaine sur deux lignes. La phrase n'est jamais coupée pour lui :
 * s'il ne tient pas à côté (petit écran, phrase longue), il passe sur une ligne au bout du détail.
 */
@Composable
private fun PhraseAndPeak(feel: String, detail: String, band: ScoreBand, peak: PeakLabel?) {
    val base = androidx.compose.material3.LocalTextStyle.current
    val tones = sceneTones()
    val feelStyle = base.merge(TextStyle(color = tones.bandText(band), fontSize = 14.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.ExtraBold))
    val detailStyle = base.merge(TextStyle(color = if (tones.light) tones.grey else Color(0xFFB9C8D2), fontSize = 10.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium))
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        fun width(t: String, st: TextStyle): Dp = with(density) { measurer.measure(t, st, maxLines = 1, softWrap = false).size.width.toDp() }
        val title = peak?.let { tr("Pic") + " " + it.height }
        val mark = if (peak?.selected == true) TextDecoration.Underline else TextDecoration.None
        val peakInk = if (tones.light) tones.blue else Refonte.Accent
        val titleStyle = base.merge(TextStyle(color = peakInk, fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.ExtraBold))
        val whenStyle = base.merge(TextStyle(color = if (tones.light) tones.grey else Color(0xFFB7C8D1), fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold))
        val beside = peak != null && maxOf(width(feel, feelStyle), width(detail, detailStyle)) +
            maxOf(width("$title ›", titleStyle), width(peak.time, whenStyle)) + PEAK_GAP <= maxWidth
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(feel, maxLines = 1, overflow = TextOverflow.Ellipsis, style = feelStyle)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(detail, maxLines = 1, overflow = TextOverflow.Ellipsis, style = detailStyle, modifier = Modifier.weight(1f))
                    if (peak != null && !beside) Text(
                        "$title ${peak.time} ›", maxLines = 1, softWrap = false,
                        style = detailStyle.merge(TextStyle(color = peakInk, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, textDecoration = mark)),
                        modifier = Modifier.clickable(onClick = peak.onClick).padding(start = PEAK_GAP)
                    )
                }
            }
            if (peak != null && beside) Column(modifier = Modifier.clickable(onClick = peak.onClick).padding(start = PEAK_GAP), horizontalAlignment = Alignment.End) {
                Text("$title ›", maxLines = 1, softWrap = false, style = titleStyle.merge(TextStyle(textDecoration = mark)))
                Text(peak.time, maxLines = 1, softWrap = false, style = whenStyle)
            }
        }
    }
}

private val PEAK_GAP = 11.dp

/** Le pic de houle tel que l'encart l'écrit : « 4,2 m », « ven. 19 h » (ou « dans 2 h »), souligné quand l'écran y est. */
internal class PeakLabel(val height: String, val time: String, val selected: Boolean, val onClick: () -> Unit) {
    constructor(peak: HourlyUiModel, now: LocalDateTime, selected: Boolean, onClick: () -> Unit) :
        this(peak.approxMark() + oneDecimal(peak.shownHeight) + " m", peakWhen(peak.rawTime, now), selected, onClick)
}

/** La scène 3D de l'heure choisie, avec le nom du spot, l'heure, la vue, et sur le sable la ligne vent, houle, marée que la personne place où elle veut. */
@Composable
internal fun Day3DScene(
    dayJson: String, printJson: String, town: String, hourly: HourlyUiModel, best: Pair<Int, Int>?,
    windUnit: String, beachFacing: Int?, surferLevel: String, sunrise: Float, sunset: Float,
    spotName: String, tides: List<TideMark>, coef: Int?, approxTide: Boolean, buoy: BuoyReading? = null,
    // La hauteur de la scène.
    sceneDp: Float,
    // Vue « Carte » : le site de prévision choisi (null : Surflog).
    mapSite: ForecastSite? = null
) {
    // Quitter la page ou changer d'affichage referme le réglage en cours.
    DisposableEffect(Unit) { onDispose { Scene3D.editing = null; Scene3D.rect = null } }
    val editing = Scene3D.editing
    val minZoom = if (town.isEmpty()) 1f else 0f
    var detail by remember { mutableStateOf(false) }
    val printHost = Print2DHost.content?.takeIf { !Print2DHost.failed }
    val map = Scene3D.map
    val flat = !map && printHost != null && Scene3D.flat
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(sceneDp.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF0D1A22))
            .onGloballyPositioned { Scene3D.rect = it.boundsInRoot() }
            // Un bloc choisi : deux doigts n'importe où sur la scène changent sa taille.
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var raw = -1f
                    do {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        val item = Scene3D.editing
                        if (item != null && ev.changes.count { it.pressed } >= 2) {
                            if (raw < 0f) raw = item.pct.toFloat()
                            raw = (raw * ev.calculateZoom()).coerceIn(Scene3D.MIN_PCT.toFloat(), Scene3D.MAX_PCT.toFloat())
                            item.pct = raw.roundToInt()
                            ev.changes.forEach { it.consume() }
                        }
                    } while (ev.changes.any { it.pressed })
                    if (raw >= 0f) Scene3D.editing?.let { Scene3D.save(it) }
                }
            }
            .then(if (map) Modifier else Modifier.seaGestures(minZoom, camera = !flat))
    ) {
        val wPx = constraints.maxWidth.toFloat()
        val density = LocalDensity.current
        val hPx = with(density) { sceneDp.dp.toPx() }
        val u = wPx / CARD_UNITS
        fun d(v: Float): Dp = with(density) { (v * u).toDp() }
        val host = Sea3DHost.content
        val threeD = !map && !flat && host != null && !Sea3DHost.failed
        val hh = hourly.rawTime.hour + 0.5f
        if (map) SceneMap(spotName, mapSite, hourly.rawTime, Modifier.fillMaxSize())
        else if (flat && printHost != null) printHost(printJson, Modifier.fillMaxSize())
        else if (host != null && threeD) host(dayJson, hourly.rawTime.hour, Modifier.fillMaxSize())
        else SceneBackdrop(sceneDp.dp, hourly, beachFacing, night = hh < sunrise || hh > sunset, sunrise = sunrise, sunset = sunset, full = true)
        LaunchedEffect(minZoom, threeD) { if (threeD) Sea3DHost.zoom(max(Scene3D.zoom, minZoom)) }

        // La bouée la plus proche, au loin : des chiffres secondaires, qu'on ne voit qu'en la touchant.
        val far = buoy?.takeIf { threeD && town.isNotEmpty() }
        LaunchedEffect(far, threeD) { if (threeD) Sea3DHost.buoy(if (far == null) -1.0 else far.period ?: 8.0) }
        var buoyOpen by remember(far?.buoy) { mutableStateOf(false) }
        val at = Sea3DHost.buoyAt
        if (far != null && at != null) BuoyOnSea(far, at, wPx, hPx, buoyOpen) { buoyOpen = !buoyOpen }

        SandStats(hourly, u, wPx, hPx, windUnit, beachFacing, surferLevel, tides, coef, approxTide, pinned = map, onDetail = { detail = !detail })

        // Le spot, l'heure choisie et le meilleur moment.
        Column(modifier = Modifier.align(Alignment.TopStart).padding(start = 11.dp, top = 9.dp, end = if (printHost != null) 142.dp else 110.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(spotName, fontSize = 15.sp, lineHeight = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                    style = TextStyle(color = Color.White, fontWeight = FontWeight.ExtraBold, shadow = inkShadow))
                // Du texte simple, pas une pastille : l'heure ne se touche pas.
                Text(" " + tr("à {0} h", hourly.rawTime.hour), fontSize = 14.sp, lineHeight = 19.sp, maxLines = 1, softWrap = false,
                    style = TextStyle(color = Color.White, fontWeight = FontWeight.SemiBold, shadow = inkShadow))
            }
            // La carte n'a que son titre : pas de meilleur moment.
            if (!map) best?.let {
                Text(tr("Meilleur : {0} h à {1} h", it.first, it.second), maxLines = 1,
                    style = TextStyle(color = Color.White, fontSize = 10.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, shadow = inkShadow), modifier = Modifier.padding(top = 2.dp))
            }
        }
        // Dans l'angle, le choix de la vue : 2D, 3D, Carte ; dessous, en 3D, la vue du moment : un toucher passe à la suivante.
        Column(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp), horizontalAlignment = Alignment.End) {
            ViewChoice(
                buildList {
                    add("2D" to (!map && (printHost == null || flat)))
                    if (printHost != null) add("3D" to (!map && !flat))
                    add(tr("Carte") to map)
                }
            ) { i ->
                val last = if (printHost != null) 2 else 1
                Scene3D.editing = null
                Scene3D.chooseMap(i == last)
                if (printHost != null && i < last) Scene3D.chooseFlat(i == 0)
            }
            if (threeD) Box(modifier = Modifier.padding(top = 4.dp)) {
                ScenePill(tr(listOf("Vue large", "Vue Dune", "Vue Bord")[max(Scene3D.zoom, minZoom).roundToInt()])) {
                    val now = max(Scene3D.zoom, minZoom).roundToInt()
                    Scene3D.zoom = if (now >= 2) minZoom else now + 1f
                    if (Scene3D.zoom > 0.5f) Scene3D.cap = 0f
                    Sea3DHost.zoom(Scene3D.zoom); Scene3D.saveZoom()
                }
            }
        }
        // Photo, relief et bâtiments de l'IGN (Licence Ouverte) : la source reste écrite sur la vue.
        if (threeD && town.isNotEmpty()) Text(
            SEA_TOWN_CREDIT, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 1, style = TextStyle(color = Color.White.copy(alpha = 0.9f), shadow = inkShadow),
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 66.dp, end = 12.dp)
        )
        // Un toucher sur la houle : hauteur, secondes et direction de chaque houle.
        if (detail) Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = d(230f), bottom = d(204f)).clip(RoundedCornerShape(10.dp))
                .background(Color(0xE00A1822)).border(1.dp, Color.White.copy(alpha = 0.19f), RoundedCornerShape(10.dp))
                .clickable { detail = false }.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            @Composable fun line(h: Double, p: Double, dir: Float, c: Color) = Text(
                "${oneDecimal(h)} m · ${p.roundToInt()} s · ${rose16(dir)} (${dir.roundToInt()}°)", fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = c, maxLines = 1)
            hourly.shoreHeight?.let { Text(tr("Au bord") + " " + hourly.approxMark() + oneDecimal(it) + " m · " + tr("Large") + " :", fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8FD8FF), maxLines = 1) }
            line(hourly.waveHeight, hourly.wavePeriod, hourly.waveDirection, Color.White)
            if (hourly.hasSecondSwell()) line(hourly.secondaryHeight, hourly.secondaryPeriod, hourly.secondaryDirection, SECOND_SWELL)
            if (hourly.windWaveHeight >= 0.1) Text(tr("clapot").replaceFirstChar { it.uppercase() } + " " + oneDecimal(hourly.windWaveHeight) + " m", fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9FB1BD), maxLines = 1)
        }
        if (editing != null) Text(
            tr("Remettre en place"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = d(200f)).clip(RoundedCornerShape(50)).background(Color(0xCC0B1624))
                .clickable { Scene3D.resetItems(); Scene3D.editing = null }.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/** La zone à toucher sur la bouée (plus large que son dessin) et, ouverte, sa bulle de deux lignes juste dessous. */
@Composable
private fun BuoyOnSea(b: BuoyReading, at: Offset, wPx: Float, hPx: Float, open: Boolean, onTap: () -> Unit) {
    val half = with(LocalDensity.current) { 22.dp.toPx() }
    Box(modifier = Modifier.offset { IntOffset((at.x * wPx - half).roundToInt(), (at.y * hPx - half).roundToInt()) }.size(44.dp).clickable(onClick = onTap))
    if (!open) return
    val local = b.timeUtc.toInstant(TimeZone.UTC).toLocalDateTime(TimeZone.currentSystemDefault())
    val values = listOfNotNull(
        oneDecimal(b.significantHeight).replace('.', ',') + " m", b.period?.let { "${it.roundToInt()} s" }, b.direction?.let { rose16(it.toFloat()) }
    ).joinToString(" · ")
    Column(
        modifier = Modifier.layout { m, c ->
            val p = m.measure(c.copy(minWidth = 0, minHeight = 0))
            val x = (at.x * wPx - p.width / 2f).coerceIn(0f, (wPx - p.width).coerceAtLeast(0f))
            layout(p.width, p.height) { p.place(x.roundToInt(), (at.y * hPx + 14.dp.toPx()).roundToInt()) }
        }.clip(RoundedCornerShape(10.dp)).background(Color(0xD60A202E)).border(1.dp, Color(0x732F6A7A), RoundedCornerShape(10.dp))
            .clickable(onClick = onTap).padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(values, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1)
        Text("${b.buoy.name} · ${b.distanceKm} km · ${local.hour} h ${local.minute.toString().padStart(2, '0')}",
            fontSize = 10.5.sp, lineHeight = 14.sp, color = Color(0xFF9FB0BB), maxLines = 1)
    }
}

/** « 2D | 3D | Carte » : la vue affichée est remplie. */
@Composable
private fun ViewChoice(choices: List<Pair<String, Boolean>>, onPick: (Int) -> Unit) = Row(
    modifier = Modifier.clip(RoundedCornerShape(50)).background(if (isDarkSurfaceTheme()) Color(0xD90A1C2A) else Color(0xD9FFFFFF))
        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50)).padding(2.dp),
    horizontalArrangement = Arrangement.spacedBy(1.dp)
) {
    val light = !isDarkSurfaceTheme()
    val filled = if (light) sceneTones().blue else Color(0xFF27C5E8)
    val onFilled = if (light) Color.White else Color(0xFF04131B)
    val idle = if (light) Color(0xFF0A2233) else Color(0xFFC3D0D8)
    choices.forEachIndexed { i, (label, on) ->
        Box(
            modifier = Modifier.height(26.dp).widthIn(min = 34.dp).clip(RoundedCornerShape(50)).background(if (on) filled else Color.Transparent)
                .clickable { onPick(i) }.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontSize = 12.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Bold, color = if (on) onFilled else idle, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun ScenePill(text: String, onClick: () -> Unit) = Text(
    text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = scenePillColors().second, maxLines = 1, softWrap = false,
    modifier = Modifier.clip(RoundedCornerShape(50)).background(scenePillColors().first)
        .border(1.dp, Color.White.copy(alpha = 0.33f), RoundedCornerShape(50))
        .clickable(onClick = onClick).padding(horizontal = 11.dp, vertical = 4.dp)
)

/** Le fond et l'encre des pastilles posées sur l'image (Modèles, 2D, vue). */
@Composable
private fun scenePillColors(): Pair<Color, Color> =
    if (isDarkSurfaceTheme()) Color(0xAA08141F) to Color.White else Color(0xD9FFFFFF) to Color(0xFF0A2233)

/** Marge autour d'un bloc (dp) : elle agrandit la zone à toucher. */
private const val BLOCK_PAD = 5
internal val SECOND_SWELL = Color(0xFFC9B3FF)
private fun HourlyUiModel.hasSecondSwell() = secondaryHeight >= 0.2 && secondaryPeriod > 0.0

/** La secondaire gêne quand elle est assez longue, assez grosse face à la primaire et d'une autre direction. */
internal fun secondSwellBothers(height: Double, period: Double, direction: Float, mainHeight: Double, mainDirection: Float): Boolean =
    height >= 0.2 && period >= 7.0 && height >= mainHeight / 3 && abs(((direction - mainDirection) % 360f + 540f) % 360f - 180f) >= 45f

/**
 * Un bloc posé sur la scène. Appui long : il se détache et suit le doigt ; il reste ensuite entouré, et le rond de son coin (ou deux
 * doigts) change sa taille. Un toucher ailleurs termine. Sa place et sa taille sont gardées.
 */
@Composable
private fun SceneBlock(item: SceneItem, w: Float, h: Float, home: (Float, Float) -> Offset, onTap: (Float) -> Unit = {}, content: @Composable () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val on = Scene3D.editing === item
    val centre = remember { floatArrayOf(0f, 0f, 0f, 0f) } // le centre posé, puis la taille du bloc
    val tap by rememberUpdatedState(onTap)
    val sceneW by rememberUpdatedState(w)
    val sceneH by rememberUpdatedState(h)
    fun place(x: Float, y: Float) {
        item.x = (x / sceneW * 1000f).roundToInt().coerceIn(0, 1000)
        item.y = (y / sceneH * 1000f).roundToInt().coerceIn(0, 1000)
    }
    Box(
        modifier = Modifier.layout { m, _ ->
            val p = m.measure(Constraints())
            val c = if (item.x >= 0 && item.y >= 0) Offset(item.x / 1000f * w, item.y / 1000f * h) else home(p.width.toFloat(), p.height.toFloat())
            // Jamais hors de la scène, même après un changement de taille.
            val x = if (p.width < w) c.x.coerceIn(p.width / 2f, w - p.width / 2f) else w / 2f
            val y = if (p.height < h) c.y.coerceIn(p.height / 2f, h - p.height / 2f) else h / 2f
            centre[0] = x; centre[1] = y; centre[2] = p.width.toFloat(); centre[3] = p.height.toFloat()
            layout(p.width, p.height) { p.place((x - p.width / 2f).roundToInt(), (y - p.height / 2f).roundToInt()) }
        }.pointerInput(item) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = true)
                // Déjà choisi : il suit le doigt tout de suite. Sinon il faut un appui long, sans bouger.
                if (Scene3D.editing !== item) {
                    val early = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                        while (true) {
                            val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                            if (c == null || c.isConsumed) return@withTimeoutOrNull 1
                            if (!c.pressed) return@withTimeoutOrNull 2
                            if ((c.position - down.position).getDistance() > viewConfiguration.touchSlop) return@withTimeoutOrNull 1
                        }
                        @Suppress("UNREACHABLE_CODE") 1
                    }
                    if (early == 2) { Scene3D.editing = null; tap(down.position.x / size.width) }
                    if (early != null) return@awaitEachGesture
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    Scene3D.editing = item
                }
                var x = centre[0]; var y = centre[1]; var moved = false
                while (true) {
                    val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                    if (c.isConsumed) { x = centre[0]; y = centre[1]; if (!c.pressed) break; continue }
                    if (!c.pressed) { c.consume(); break }
                    // Le bloc se déplace sous le doigt : la position est relative à lui, on ajoute donc l'écart au point de départ.
                    val d = c.positionChange()
                    c.consume()
                    if (d != Offset.Zero) {
                        x = (x + d.x).coerceIn(0f, sceneW); y = (y + d.y).coerceIn(0f, sceneH)
                        moved = true; place(x, y)
                    }
                }
                if (moved) { place(centre[0], centre[1]); Scene3D.save(item) }
            }
        }
    ) {
        Box(
            modifier = (if (on) Modifier.border(1.5.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(12.dp)).background(Color(0x40081018), RoundedCornerShape(12.dp)) else Modifier)
                .padding(BLOCK_PAD.dp)
        ) { content() }
        if (on) Box(
            modifier = Modifier.align(Alignment.BottomEnd).size(34.dp).pointerInput(item) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    down.consume()
                    var raw = item.pct.toFloat()
                    // La place reste celle du centre : on la fixe avant d'agrandir, sinon un bloc jamais déplacé glisserait.
                    while (true) {
                        val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (!c.pressed) { c.consume(); break }
                        val d = c.positionChange()
                        c.consume()
                        raw = (raw * (1f + (d.x + d.y) / max(60f, centre[2] + centre[3]) * 2f)).coerceIn(Scene3D.MIN_PCT.toFloat(), Scene3D.MAX_PCT.toFloat())
                        item.pct = raw.roundToInt()
                    }
                    Scene3D.save(item)
                }
            },
            contentAlignment = Alignment.BottomEnd
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                drawCircle(Color(0xFF7CC3EC)); drawCircle(Color(0xFF08141F), style = Stroke(1.5.dp.toPx()))
                val a = size.width * 0.32f; val b = size.width * 0.68f; val t = size.width * 0.2f
                val ink = Color(0xFF08141F); val sw = 1.8.dp.toPx()
                drawLine(ink, Offset(a, a), Offset(b, b), sw, StrokeCap.Round)
                drawLine(ink, Offset(a, a), Offset(a + t, a), sw, StrokeCap.Round); drawLine(ink, Offset(a, a), Offset(a, a + t), sw, StrokeCap.Round)
                drawLine(ink, Offset(b, b), Offset(b - t, b), sw, StrokeCap.Round); drawLine(ink, Offset(b, b), Offset(b, b - t), sw, StrokeCap.Round)
            }
        }
    }
}

/** Un texte mesuré en unités de la maquette, à la taille du bloc. */
@Composable
private fun UText(text: String, units: Float, u: Float, weight: FontWeight = FontWeight.SemiBold, color: Color = Color.White, spacing: Float = 0f, line: Float = 1.16f, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    fun sz(v: Float): TextUnit = with(density) { (v * u).toSp() }
    val style = TextStyle(color = color, fontSize = sz(units), lineHeight = sz(units * line), letterSpacing = sz(spacing), fontWeight = weight)
    // Un contour sombre sous chaque lettre : une couleur (orange sur le sable, violet sur l'eau) se lit sur tous les fonds.
    Box(modifier = modifier) {
        Text(text, maxLines = 1, softWrap = false, style = style.copy(color = Color(0xD9081018), shadow = inkShadow,
            drawStyle = Stroke(width = with(density) { (3f * u + units * u * 0.05f).coerceAtLeast(2.dp.toPx()) }, join = androidx.compose.ui.graphics.StrokeJoin.Round)))
        Text(text, maxLines = 1, softWrap = false, style = style)
    }
}

/** Une flèche blanche ou colorée de la maquette, qui montre où ça va ; [units] : sa largeur. */
@Composable
private fun SandArrow(units: Float, k: Float, color: Color, angle: () -> Float) {
    val density = LocalDensity.current
    Canvas(modifier = with(density) { Modifier.width((units * k).toDp()).height((units * 1.17f * k).toDp()) }) {
        rotate(angle(), center) { windArrow(center, size.width / 34f, color) }
    }
}

/** Le chiffre au milieu de sa colonne, sa flèche à gauche et son unité à droite : le chiffre ne bouge jamais. */
@Composable
private fun CentredValue(left: @Composable () -> Unit, right: @Composable () -> Unit, gap: Dp, value: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(content = { Box { left() }; Box { value() }; Box { right() } }) { ms, c ->
        val p = ms.map { it.measure(Constraints()) }
        val g = gap.roundToPx(); val w = if (c.hasBoundedWidth) c.maxWidth else p.sumOf { it.width } + 2 * g
        val hh = p.maxOf { it.height }
        val x = (w - p[1].width) / 2
        layout(w, hh) {
            p[0].place((x - g - p[0].width), (hh - p[0].height) / 2)
            p[1].place(x, (hh - p[1].height) / 2)
            p[2].place(x + p[1].width + g, (hh - p[2].height) / 2)
        }
    }
}

/**
 * La ligne posée sur le sable, sans voile : vent (toucher : l'unité), houle (toucher : le détail) et marée. Un appui long la détache ;
 * elle se déplace et se redimensionne d'un bloc.
 */
@Composable
private fun SandStats(
    hourly: HourlyUiModel, u: Float, w: Float, h: Float, windUnit: String, beachFacing: Int?, surferLevel: String,
    tides: List<TideMark>, coef: Int?, approxTide: Boolean,
    // Sur la carte : toujours en bas, à sa taille d'origine, sans rien à toucher (le doigt déplace la carte).
    pinned: Boolean, onDetail: () -> Unit
) {
    val k = u * (if (pinned) 100 else Scene3D.stats.pct) / 100f
    val density = LocalDensity.current
    fun d(v: Float): Dp = with(density) { (v * k).toDp() }
    val settings = LocalCardSettings.current
    val pad = with(density) { BLOCK_PAD.dp.toPx() }
    val tide = tideWindow(tides, hourly.rawTime.hour.toFloat())
    // Au plus la largeur de la scène : au-delà de 100 %, seuls les chiffres grandissent.
    val width = with(density) { (min(CARD_UNITS * k, w - 2f)).toDp() } - (BLOCK_PAD * 2).dp
    val line: @Composable () -> Unit = {
        Row(modifier = Modifier.width(width).height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.weight(210f), contentAlignment = Alignment.TopCenter) { SandWind(hourly, k, windUnit, beachFacing, surferLevel) }
            SandLine(k)
            Box(modifier = Modifier.weight(390f), contentAlignment = Alignment.TopCenter) { SandSwell(hourly, k) }
            SandLine(k)
            Box(modifier = Modifier.weight(268f), contentAlignment = Alignment.TopCenter) { if (tide != null) SandTide(tide, hourly.rawTime.hour.toFloat(), coef, approxTide, k) }
        }
    }
    if (pinned) Box(modifier = Modifier.fillMaxSize().padding(bottom = with(density) { (14f * u).toDp() }), contentAlignment = Alignment.BottomCenter) { line() }
    else SceneBlock(Scene3D.stats, w, h, home = { _, bh -> Offset(w / 2f, h - 14f * u + pad - bh / 2f) },
        onTap = { x -> if (x < 0.25f) settings?.onWindUnit?.invoke(nextWindUnit(windUnit)) else if (x < 0.7f) onDetail() }) {
        line()
    }
}

@Composable
private fun SandLine(k: Float) {
    val white = Color(0xB0FFFFFF)
    Box(modifier = with(LocalDensity.current) { Modifier.fillMaxHeight().padding(top = (6f * k).toDp()).width((2f * k).toDp()) }
        .background(Brush.verticalGradient(0f to Color.Transparent, 0.18f to white, 0.82f to white, 1f to Color.Transparent)))
}

/** Le vent : la flèche (elle montre où il va et tourne en douceur) et sa direction à gauche, la force au milieu, les rafales dessous. */
@Composable
private fun SandWind(hourly: HourlyUiModel, k: Float, windUnit: String, beachFacing: Int?, surferLevel: String) {
    val density = LocalDensity.current
    fun d(v: Float): Dp = with(density) { (v * k).toDp() }
    val dir = SurfUnitsHelper.formatCardinalFr(hourly.windDirectionStr)
    val target = (SurfUnitsHelper.cardinalToDegrees(dir) + 180f) % 360f
    val angle = remember { Animatable(target) }
    LaunchedEffect(target) {
        // Par le chemin le plus court : de 350° à 10°, elle passe par le nord.
        val delta = ((target - angle.value) % 360f + 540f) % 360f - 180f
        angle.animateTo(angle.value + delta, tween(450))
        angle.snapTo(target)
    }
    val color = windFeelColor(hourly, beachFacing, surferLevel)
    val value = SurfUnitsHelper.formatWindValue(windFeelKmh(hourly), windUnit)
    val unit = SurfUnitsHelper.getWindUnitSymbol(windUnit)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        UText(tr("Vent"), 23f, k)
        CentredValue(
            left = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SandArrow(42f, k, color) { angle.value }
                    UText(dir, 23f, k, FontWeight.ExtraBold, if (color == SurfUnitsHelper.WIND_RED) SurfUnitsHelper.WIND_RED_ON_DARK else color)
                }
            }, right = {}, gap = d(6f)
        ) { UText(value, if (value.length > 2) 60f else 72f, k, FontWeight.ExtraBold, spacing = -2f, line = 1f) }
        UText(unit, 22f, k, FontWeight.Bold, line = 1.05f)
        if (hourly.windGustKmh > hourly.windSpeedKmh) CentredValue(
            left = { UText(tr("rafales"), 17f, k) }, right = { UText(unit, 15f, k) }, gap = d(5f)
        ) { UText(SurfUnitsHelper.formatWindValue(hourly.windGustKmh, windUnit), 32f, k, FontWeight.ExtraBold, line = 1.05f) }
    }
}

/** La houle : une seule, en grand ; ou la primaire et la secondaire côte à côte. */
@Composable
private fun SandSwell(hourly: HourlyUiModel, k: Float) {
    val density = LocalDensity.current
    fun d(v: Float): Dp = with(density) { (v * k).toDp() }
    @Composable fun value(height: Double, period: Double, size: Float, unit: Float, c: Color) = Row {
        val s = if (height >= 9.95) size * 0.86f else size
        UText(oneDecimal(height), s, k, FontWeight.ExtraBold, c, spacing = -1.5f, line = 1f, modifier = Modifier.alignByBaseline())
        UText(" m", unit, k, FontWeight.Bold, c, line = 1f, modifier = Modifier.alignByBaseline())
        Spacer(modifier = Modifier.width(d(if (size > 60f) 14f else 9f)))
        UText("${period.roundToInt()}", s, k, FontWeight.ExtraBold, c, spacing = -1.5f, line = 1f, modifier = Modifier.alignByBaseline())
        UText(" s", unit, k, FontWeight.Bold, c, line = 1f, modifier = Modifier.alignByBaseline())
    }
    val second = secondSwellBothers(hourly.secondaryHeight, hourly.secondaryPeriod, hourly.secondaryDirection, hourly.waveHeight, hourly.waveDirection)
    val shore = hourly.shoreHeight
    if (shore != null) Column(horizontalAlignment = Alignment.CenterHorizontally) {
        UText(tr("Au bord"), 23f, k)
        if (hourly.shoreDike) UText(tr("Abri du port non compté"), 16f, k, color = Color(0xFFDBE8EE))
        Spacer(modifier = Modifier.height(d(if (hourly.shoreDike) 2f else 8f)))
        Row {
            val mark = hourly.approxMark()
            if (mark.isNotEmpty()) UText(mark, 34f, k, FontWeight.Bold, Color(0xFFB4C5CE), line = 1f, modifier = Modifier.alignByBaseline())
            Box(modifier = Modifier.alignByBaseline()) { value(shore, hourly.wavePeriod, if (mark.isEmpty()) 76f else 66f, 24f, Color.White) }
        }
        Spacer(modifier = Modifier.height(d(4f)))
        UText(tr("Large") + " " + oneDecimal(hourly.waveHeight) + " m", 27f, k, FontWeight.Bold, Color(0xFFDBE8EE))
        Spacer(modifier = Modifier.height(d(3f)))
        Row(verticalAlignment = Alignment.CenterVertically) {
            UText("${hourly.energyKj} kJ · ", 19f, k, color = Color(0xFFB4C5CE))
            SandArrow(15f, k, Color(0xFFB4C5CE)) { (hourly.waveDirection + 180f) % 360f }
            Spacer(modifier = Modifier.width(d(5f)))
            UText("${rose16(hourly.waveDirection)} ${hourly.waveDirection.roundToInt()}°", 19f, k, color = Color(0xFFB4C5CE))
        }
        // La houle secondaire qui gêne reste dite, sur une ligne.
        if (second) UText("+ ${oneDecimal(hourly.secondaryHeight)} m ${hourly.secondaryPeriod.roundToInt()} s ${rose16(hourly.secondaryDirection)}", 19f, k, FontWeight.Bold, SECOND_SWELL)
    } else if (!second) Column(horizontalAlignment = Alignment.CenterHorizontally) {
        UText(tr("Houle"), 23f, k)
        Spacer(modifier = Modifier.height(d(8f)))
        value(hourly.waveHeight, hourly.wavePeriod, 76f, 24f, Color.White)
        Spacer(modifier = Modifier.height(d(6f)))
        UText("${hourly.energyKj} kJ", 23f, k, FontWeight.Bold)
        Spacer(modifier = Modifier.height(d(3f)))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SandArrow(20f, k, Color.White) { (hourly.waveDirection + 180f) % 360f }
            Spacer(modifier = Modifier.width(d(7f)))
            UText("${rose16(hourly.waveDirection)} ${hourly.waveDirection.roundToInt()}°", 21f, k, FontWeight.ExtraBold)
        }
    } else Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        @Composable fun one(title: String, height: Double, period: Double, kj: Int, dir: Float, c: Color) =
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                UText(title, 23f, k, color = c)
                Spacer(modifier = Modifier.height(d(9f)))
                value(height, period, 52f, 19f, c)
                Spacer(modifier = Modifier.height(d(5f)))
                UText("$kj kJ", 22f, k, FontWeight.Bold, c)
                Spacer(modifier = Modifier.height(d(3f)))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SandArrow(17f, k, c) { (dir + 180f) % 360f }
                    Spacer(modifier = Modifier.width(d(6f)))
                    UText("${rose16(dir)} ${dir.roundToInt()}°", 18f, k, FontWeight.Bold, c)
                }
            }
        Box(modifier = Modifier.weight(1f)) { one(tr("Primaire"), hourly.waveHeight, hourly.wavePeriod, hourly.energyKj, hourly.waveDirection, Color.White) }
        Box(modifier = Modifier.fillMaxHeight().padding(top = d(30f), bottom = d(8f)).width(d(1.5f)).background(Color.White.copy(alpha = 0.4f)))
        Box(modifier = Modifier.weight(1f)) {
            one(tr("Secondaire"), hourly.secondaryHeight, hourly.secondaryPeriod, calculateWaveEnergyReal(hourly.secondaryHeight, hourly.secondaryPeriod), hourly.secondaryDirection, SECOND_SWELL)
        }
    }
}

/** La marée : les deux hautes, le sens (deux chevrons qui avancent, vers le haut si la mer monte), le temps qui reste, le coefficient, les deux basses ; la prochaine en grand. */
@Composable
private fun SandTide(tide: TideWindow, q: Float, coef: Int?, approx: Boolean, k: Float) {
    val density = LocalDensity.current
    fun d(v: Float): Dp = with(density) { (v * k).toDp() }
    val rising = tide.next.high
    @Composable fun times(high: Boolean) = Row(modifier = Modifier.width(d(212f)).height(d(33f)), verticalAlignment = Alignment.CenterVertically) {
        for (m in tide.marks.filter { it.high == high }) Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            val min = (m.hour * 60).roundToInt() % 1440
            val on = m === tide.next
            UText((if (approx) "≈" else "") + "${min / 60}:${(min % 60).toString().padStart(2, '0')}", if (on) (if (approx) 28f else 32f) else (if (approx) 23f else 26f), k, if (on) FontWeight.ExtraBold else FontWeight.Bold, if (on) Color(0xFFFFE9A3) else Color(0xFF9DAAB3), line = 1f)
        }
    }
    val slide = androidx.compose.animation.core.rememberInfiniteTransition()
    val step = slide.animateFloat(0f, 1f, androidx.compose.animation.core.infiniteRepeatable(tween(1400, easing = androidx.compose.animation.core.LinearEasing)))
    val left = max(0, ((tide.next.hour - q) * 60).roundToInt())
    val rest = if (left < 60) "$left min" else "${left / 60} h ${(left % 60).toString().padStart(2, '0')}"
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        UText(tr("Marée"), 23f, k)
        UText(tr("Haute"), 18f, k, FontWeight.Bold, line = 1.05f)
        times(true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.width(d(44f)), contentAlignment = Alignment.Center) {
                // Plus haut que la ligne : le dessin déborde sans écarter les heures.
                Canvas(modifier = Modifier.width(d(44f)).height(d(28f))) {
                    val s = 1.74f * k; val way = if (rising) 1f else -1f
                    for (n in -1..2) {
                        // y : 15 à l'arrivée, -15 au départ ; bleu derrière, blanc devant, effacé aux deux bouts.
                        val y = 15f - (n + step.value) * 11f
                        val a = 1f - abs(y / 15f).let { it * it * it }
                        if (a <= 0f) continue
                        val path = Path().apply {
                            moveTo(center.x - 9f * s, center.y + (y + 4f) * way * s); lineTo(center.x, center.y + (y - 4f) * way * s); lineTo(center.x + 9f * s, center.y + (y + 4f) * way * s)
                        }
                        fun line(c: Color, w: Float) = drawPath(path, c, alpha = a, style = Stroke(w * s, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                        line(Color(0x73000000), 5.4f)
                        line(androidx.compose.ui.graphics.lerp(Color(0xFF8FD8FF), Color.White, (1f - (y + 15f) / 30f).coerceIn(0f, 1f)), 3.6f)
                    }
                }
            }
            Spacer(modifier = Modifier.width(d(4f)))
            Box(modifier = Modifier.width(d(160f)).height(d(28f)).clip(RoundedCornerShape(50)).background(Color(0xB80A141C))) {
                val part = tide.done.coerceIn(0.02f, 0.98f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = size.width * part
                    drawRect(Color(0xFF1C86C9), size = Size(x, size.height))
                    drawLine(Color.White.copy(alpha = 0.28f), Offset(x, 0f), Offset(x, size.height), 12f * k); drawLine(Color.White, Offset(x, 0f), Offset(x, size.height), 4f * k)
                    drawRoundRect(Color.White, Offset(k, k), Size(size.width - 2 * k, size.height - 2 * k), androidx.compose.ui.geometry.CornerRadius(size.height / 2f), style = Stroke(2f * k))
                }
                // Le temps qui reste, dans la partie la plus large.
                Box(modifier = Modifier.align(if (part > 0.5f) Alignment.CenterStart else Alignment.CenterEnd).fillMaxWidth(max(part, 1f - part)), contentAlignment = Alignment.Center) {
                    UText(rest, 21f, k, FontWeight.Bold, line = 1f)
                }
            }
            Spacer(modifier = Modifier.width(d(4f)))
            Box(modifier = Modifier.width(d(44f)), contentAlignment = Alignment.Center) { if (coef != null) UText("$coef", if (coef > 99) 22f else 24f, k, FontWeight.ExtraBold, spacing = -0.5f, line = 1f) }
        }
        times(false)
        UText(tr("Basse"), 18f, k, FontWeight.Bold, line = 1.05f)
    }
}

/** km/h, puis nœuds, puis Beaufort. */
internal fun nextWindUnit(unit: String): String = when (unit) { "kmh" -> "knots"; "knots" -> "bft"; else -> "kmh" }

/** La flèche de vent de la maquette, pointe vers le haut avant rotation ; [s] : pixels par unité. */
private fun DrawScope.windArrow(c: Offset, s: Float, color: Color) {
    val p = Path().apply { moveTo(c.x, c.y - 20f * s); lineTo(c.x + 14f * s, c.y + 18f * s); lineTo(c.x, c.y + 9f * s); lineTo(c.x - 14f * s, c.y + 18f * s); close() }
    drawPath(p, Color(0xFF0A141C), style = Stroke(maxOf(2.5f * s, 2.dp.toPx())))
    drawPath(p, color)
}

/**
 * La carte sous la scène : le vent, la houle colorée par la note, puis les changements de temps. Même ligne de temps que la barre des
 * heures (la nuit en blocs). Sa hauteur suit la poignée ([curvesDp]) et tout ce qu'elle contient grandit avec elle.
 */
@Composable
internal fun Day3DCurves(
    hours: List<HourlyUiModel>, cells: List<TimeCell>, ratings: List<SlotRating>, selectedIndex: Int,
    sunrise: Float, sunset: Float, windUnit: String, beachFacing: Int?, surferLevel: String, onHourSelected: (HourlyUiModel) -> Unit,
    curvesDp: Float, baseCurves: Float
) {
    val measurer = rememberTextMeasurer()
    Column(modifier = Modifier.fillMaxWidth().hourSlide(hours, cells, tapPicks = true, onTap = { Scene3D.editing = null }, onHour = onHourSelected)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(curvesDp.dp)) {
            if (cells.isEmpty() || hours.size < 2) return@Canvas
            val pad = SIDE_DP.dp.toPx()
            val inner = size.width - 2 * pad
            val cellW = inner / cells.size
            // Tirer la poignée agrandit aussi les flèches et les chiffres.
            val z = (curvesDp / baseCurves).pow(0.6f).coerceIn(0.85f, 1.5f)
            val dp = 1.dp.toPx() * z
            fun xOf(h: Float) = pad + inner * timeFraction(cells, hours, h.toDouble())
            fun style(sp: Float, c: Color = Color.White, w: FontWeight = FontWeight.Bold) = TextStyle(color = c, fontSize = (sp * z).sp, fontWeight = w, shadow = Shadow(Color(0xE60A1820), Offset(0f, 0f), 4f))
            // Texte centré sur x, sa ligne de base sur y, jamais coupé par les bords.
            fun put(t: String, x: Float, y: Float, st: TextStyle, left: Boolean = false) {
                val lay = measurer.measure(t, st, maxLines = 1, softWrap = false)
                val x0 = if (left) x else (x - lay.size.width / 2f).coerceIn(2.dp.toPx(), max(2.dp.toPx(), size.width - lay.size.width - 2.dp.toPx()))
                drawText(lay, topLeft = Offset(x0, y - lay.firstBaseline))
            }

            // La houle : 1 m au-dessus du bas, l'écart resserré de 3 à 5 m.
            val bottom = size.height
            val top = 53 * dp
            fun yS(v: Double) = bottom - 4 * dp - (bottom - 4 * dp - top).coerceAtLeast(8 * dp) * swellScale(v)
            val pts = hours.indices.map { Offset(xOf(hours[it].rawTime.hour + 0.5f), yS(hours[it].shownHeight)) }
            val all = listOf(Offset(0f, pts.first().y)) + pts + Offset(size.width, pts.last().y)
            fun Path.seg(a: Offset, b: Offset) { val m = (a.x + b.x) / 2f; cubicTo(m, a.y, m, b.y, b.x, b.y) }
            for (m in 1..5) drawLine(Color(0x66FFFFFF), Offset(0f, yS(m.toDouble())), Offset(4 * dp, yS(m.toDouble())), 1.2f * dp)
            val fill = Path().apply { moveTo(0f, bottom); lineTo(all[0].x, all[0].y); for (i in 1 until all.size) seg(all[i - 1], all[i]); lineTo(size.width, bottom); close() }
            drawPath(fill, Color(0x472A8C97))
            fun col(i: Int) = conditionBand(ratings[i.coerceIn(0, ratings.lastIndex)]).color()
            for (i in 1 until all.size) {
                val p = Path().apply { moveTo(all[i - 1].x, all[i - 1].y); seg(all[i - 1], all[i]) }
                drawPath(p, Brush.horizontalGradient(listOf(col(i - 2), col(i - 1)), startX = all[i - 1].x, endX = max(all[i].x, all[i - 1].x + 1f)), style = Stroke(2.8f * dp, cap = StrokeCap.Round))
            }
            val sel = selectedIndex.takeIf { it in hours.indices }
            val selY = sel?.let { pts[it].y }
            val low = sel != null && (selY!! < top + 14 * dp)
            val selText = selY?.let { if (low) it + 16.5f * dp else it - 8 * dp }
            // À gauche, la plus grande et la plus petite de la journée, à leur hauteur, sans unité.
            val hi = hours.maxOf { it.shownHeight }; val lo = hours.minOf { it.shownHeight }
            val yHi = yS(hi) - 5 * dp
            val yLo = (yS(lo) + 13 * dp).let { if (it > bottom - 2 * dp) yS(lo) - 5.5f * dp else it }
            for ((v, y) in if (yLo - yHi < 11 * dp && yLo > yHi - 11 * dp) listOf(hi to yHi) else listOf(hi to yHi, lo to yLo))
                if (sel == null || pts[sel].x > 50 * dp || abs(y - selText!!) > 12 * dp) put(oneDecimal(v), 7 * dp, y, style(10.5f, Color(0xFFE6EEF2)), left = true)
            if (sel != null) {
                val at = Offset(pts[sel].x, selY!!)
                drawCircle(Color(0xFF0B1820), 5.6f * dp, at); drawCircle(Color.White, 3.8f * dp, at)
                put(hours[sel].approxMark() + oneDecimal(hours[sel].shownHeight), at.x, selText!!, style(12.5f, w = FontWeight.ExtraBold))
            }

            // Le vent, collé en haut : une flèche toutes les deux cases ; l'heure choisie en plus gros, avec sa direction et un trait dessous.
            val selK = cells.indexOfFirst { selectedIndex in it.first..it.last }
            for ((c, cell) in cells.withIndex()) {
                if (c != selK && (c % 2 != 0 || abs(c - selK) < 2)) continue
                val hr = hours.getOrNull(cell.representativeIndex()) ?: continue
                val on = c == selK
                val shown = if (on) hours[selectedIndex] else hr
                val x = (pad + cellW * (c + 0.5f)).coerceIn(14 * dp, size.width - 14 * dp)
                val color = windFeelColor(shown, beachFacing, surferLevel)
                val dir = SurfUnitsHelper.formatCardinalFr(shown.windDirectionStr)
                val a = (SurfUnitsHelper.cardinalToDegrees(dir) + 180f) % 360f
                val at = Offset(x, 10 * dp)
                val s = (if (on) 0.36f else 0.28f) * dp
                rotate(a, at) {
                    drawPath(Path().apply { moveTo(at.x, at.y - 20f * s); lineTo(at.x + 14f * s, at.y + 18f * s); lineTo(at.x, at.y + 9f * s); lineTo(at.x - 14f * s, at.y + 18f * s); close() }, color)
                }
                val value = SurfUnitsHelper.formatWindValue(windFeelKmh(shown), windUnit)
                if (on) {
                    put(dir, x, 26 * dp, style(9.5f, color, FontWeight.ExtraBold)); put(value, x, 38 * dp, style(12f, w = FontWeight.ExtraBold))
                    drawLine(color, Offset(x - 10 * dp, 42.5f * dp), Offset(x + 10 * dp, 42.5f * dp), 2.3f * dp, StrokeCap.Round)
                } else put(value, x, 26 * dp, style(10.5f, Color(0xFFDBE7EE)))
            }
        }
        // Les changements de temps de la journée, sur les mêmes cases.
        val marks = remember(cells, hours, sunrise, sunset) { weatherMarks(cells, hours, sunrise, sunset) }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(17.dp).padding(horizontal = SIDE_DP.dp)) {
            val cell = maxWidth / cells.size.coerceAtLeast(1)
            for ((at, icon) in marks) {
                val s = if (icon == "🌙") 12.dp else 16.dp
                WeatherIcon(icon, s, Modifier.align(Alignment.CenterStart).offset(x = cell * (at + 0.5f) - s / 2))
            }
        }
    }
}

private const val SIDE_DP = 4

/** En sombre, les couleurs de la scène ; en clair, le thème de l'appli reste (les textes posés sur l'image sont écrits en blanc). */
@Composable
internal fun SceneTheme(content: @Composable () -> Unit) {
    if (!isDarkSurfaceTheme()) content()
    else MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(surface = SCENE_CARD, onSurface = Color.White),
        typography = MaterialTheme.typography, shapes = MaterialTheme.shapes, content = content
    )
}
