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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
            if (ev.changes.none { it.pressed }) break
            // L'image fixe (2D) : rien ne bouge.
            if (!camera) continue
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
                    if (Scene3D.zoom > 0.5f) Scene3D.cap = Scene3D.skyTurn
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
internal fun Day3DPhraseCard(hourly: HourlyUiModel, band: ScoreBand, why: String, beachFacing: Int?, showMotivation: Boolean, onMotivationSelect: (Int) -> Unit, onModels: () -> Unit, buoy: BuoyReading? = null) {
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
                    if (showMotivation) Box(Modifier.hintAnchor(Reperes.MOTIVATION)) { MotivationButton(onMotivationSelect, light = t.light) }
                    Box(Modifier.hintAnchor(Reperes.MODELES)) { ModelsPill(hourly.modelSpread, t, onModels) }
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
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // La bouée la plus proche, en bas à droite : ce que la mer mesure en ce moment.
            Box(Modifier.weight(1f)) { Phrase(tr(phrase.feel), tr(phrase.detail), band, lines = if (buoy != null) 2 else 1) }
            if (buoy != null) {
                val (name, values) = buoyCorner(buoy, kotlin.time.Clock.System.now())
                Column(horizontalAlignment = Alignment.End) {
                    Text(name, fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = if (t.light) t.grey else Color(0xFF8FD8FF), maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 130.dp))
                    Text(values, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.ExtraBold, color = t.ink, maxLines = 1, softWrap = false)
                }
            }
        }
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

/** La phrase dans la couleur de la note, et son détail. */
@Composable
private fun Phrase(feel: String, detail: String, band: ScoreBand, lines: Int = 1) {
    val base = androidx.compose.material3.LocalTextStyle.current
    val t = sceneTones()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(feel, maxLines = lines, overflow = TextOverflow.Ellipsis,
            style = base.merge(TextStyle(color = t.bandText(band), fontSize = 14.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.ExtraBold)))
        Text(detail, maxLines = 1, overflow = TextOverflow.Ellipsis,
            style = base.merge(TextStyle(color = if (t.light) t.grey else Color(0xFFB9C8D2), fontSize = 10.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)))
    }
}

/** La scène 3D de l'heure choisie, avec le nom du spot, l'heure, la vue, et dessous la bande vent, houle, marée. */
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
    DisposableEffect(Unit) { onDispose { Scene3D.rect = null } }
    val minZoom = if (town.isEmpty()) 1f else 0f
    var detail by remember(hourly.rawTime) { mutableStateOf(false) }
    val printHost = Print2DHost.content?.takeIf { !Print2DHost.failed }
    val map = Scene3D.map
    val flat = !map && printHost != null && Scene3D.flat
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(sceneDp.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF0D1A22))
            .onGloballyPositioned { Scene3D.rect = it.boundsInRoot() }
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
                Scene3D.chooseMap(i == last)
                if (printHost != null && i < last) Scene3D.chooseFlat(i == 0)
            }
            if (threeD) Box(modifier = Modifier.padding(top = 4.dp)) {
                ScenePill(tr(listOf("Vue large", "Vue Dune", "Vue Bord")[max(Scene3D.zoom, minZoom).roundToInt()])) {
                    val now = max(Scene3D.zoom, minZoom).roundToInt()
                    Scene3D.zoom = if (now >= 2) minZoom else now + 1f
                    if (Scene3D.zoom > 0.5f) Scene3D.cap = Scene3D.skyTurn
                    Sea3DHost.zoom(Scene3D.zoom); Scene3D.saveZoom()
                }
            }
        }
        // « Où surfer » : la grande carte, sur les trois vues ; son point orange quand la semaine est mauvaise ici.
        val where = tr("Où surfer")
        val corner = RoundedCornerShape(11.dp)
        Box(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 12.dp).size(40.dp).hintAnchor(Reperes.OU_SURFER)
                .clip(corner).background(Color(0xD90A1620)).border(1.dp, Color(0x994FB8CC), corner)
                .clickable(onClickLabel = where) { HomeMapOpen.request = HomeMapRequest(spotName, hourly.rawTime) }
                .semantics { contentDescription = where },
            contentAlignment = Alignment.Center
        ) {
            SettingsIcon(SettingsIcons.Where, Color.White, 23.dp)
            if (HomeMapOpen.dot) Box(Modifier.align(Alignment.TopEnd).padding(3.dp).size(9.dp).clip(CircleShape).background(Color(0xFFF29A1A)))
        }
        // Photo, relief et bâtiments de l'IGN (Licence Ouverte) : la source reste écrite sur la vue.
        if (threeD && town.isNotEmpty()) Text(
            SEA_TOWN_CREDIT, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 1, style = TextStyle(color = Color.White.copy(alpha = 0.9f), shadow = inkShadow),
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 66.dp, end = 12.dp)
        )
        // Un toucher sur la houle : hauteur, secondes et direction de chaque houle.
        if (detail) Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).clip(RoundedCornerShape(10.dp))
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
    }
    SceneBand(hourly, windUnit, beachFacing, surferLevel, tides, coef, approxTide) { detail = !detail }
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

internal val SECOND_SWELL = Color(0xFFC9B3FF)
private fun HourlyUiModel.hasSecondSwell() = secondaryHeight >= 0.2 && secondaryPeriod > 0.0

/** La secondaire gêne quand elle est assez longue, assez grosse face à la primaire et d'une autre direction. */
internal fun secondSwellBothers(height: Double, period: Double, direction: Float, mainHeight: Double, mainDirection: Float): Boolean =
    height >= 0.2 && period >= 7.0 && height >= mainHeight / 3 && abs(((direction - mainDirection) % 360f + 540f) % 360f - 180f) >= 45f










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
    Column(modifier = Modifier.fillMaxWidth().hourSlide(hours, cells, tapPicks = true, onHour = onHourSelected)) {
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
