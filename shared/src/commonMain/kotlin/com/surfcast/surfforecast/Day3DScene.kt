package com.surfcast.surfforecast

import androidx.compose.animation.core.Animatable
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
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/** La page et les cartes de la maquette : toujours sombres. */
internal val SCENE_DARK = Color(0xFF0A151C)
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

/** Un doigt longe la côte (et laisse filer), deux doigts montent ou descendent la caméra. L'heure, elle, se choisit sur les courbes. */
private fun Modifier.seaGestures(minZoom: Float): Modifier = pointerInput(minZoom) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        var total = Offset.Zero
        var locked = false; var pinched = false; var gone = false
        var speed = 0f; var last = down.uptimeMillis
        // Deux doigts : pincer ou pivoter (vue du ciel), le premier des deux mouvements qui se voit.
        var turning: Boolean? = null; var angle = 0f; var spread = 1f
        Sea3DHost.pan(0f)
        while (true) {
            val ev = awaitPointerEvent()
            if (ev.changes.none { it.pressed }) { if (!locked && !pinched && !gone && ev.changes.none { it.isConsumed }) Scene3D.editing = null; break }
            // Un bloc en réglage : la caméra ne bouge pas ; un simple toucher à côté termine.
            if (Scene3D.editing != null) {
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

/** La carte au-dessus de la 3D : Motivation, la météo de l'heure, l'engrenage ; dessous la phrase et la pastille de la note. */
@Composable
internal fun Day3DPhraseCard(hourly: HourlyUiModel, band: ScoreBand, why: String, showMotivation: Boolean, onMotivationSelect: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SCENE_CARD).padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (showMotivation) MotivationButton(onMotivationSelect)
            Spacer(modifier = Modifier.weight(1f))
            val st = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            WeatherIcon(SurfUnitsHelper.resolveRealWeatherEmoji(hourly), 16.dp)
            Spacer(modifier = Modifier.width(2.dp))
            Text("${hourly.feelsLike}°", style = st, maxLines = 1, softWrap = false)
            hourly.seaTemperature?.let {
                Spacer(modifier = Modifier.width(8.dp))
                Text("${tr("Eau")} ${it.roundToInt()}°", style = st, maxLines = 1, softWrap = false)
            }
            Spacer(modifier = Modifier.width(8.dp))
            val raining = hourly.precipitationMm >= 0.05
            CloudCoverIcon(14.dp, if (raining) Color(0xFF5AA9E6) else Color.White.copy(alpha = 0.85f))
            Spacer(modifier = Modifier.width(2.dp))
            Text(if (raining) oneDecimal(hourly.precipitationMm) + " mm" else "${hourly.cloudCover} %", style = st, maxLines = 1, softWrap = false)
            Spacer(modifier = Modifier.width(8.dp))
            Text("UV ${hourly.uvIndex.roundToInt()}", style = st, maxLines = 1, softWrap = false)
            CardInfoButton("day")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF05090E)).padding(1.7.dp).clip(CircleShape).background(band.color()))
            Spacer(modifier = Modifier.width(6.dp))
            // Le danger passe avant la note des vagues.
            val phrase = when {
                hourly.windGustKmh >= STORM_GUST -> tr("Tempête, reste chez toi !")
                hourly.weatherCode >= 95 -> tr("Orage, sors de l'eau")
                else -> simpleWhy(why, band)
            }
            Text(phrase, maxLines = 1, overflow = TextOverflow.Ellipsis, style = TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold))
        }
    }
}

/** La scène 3D de l'heure choisie, avec l'heure, la vue, et les blocs Houle, Période et Vent que la personne place où elle veut. */
@Composable
internal fun Day3DScene(
    dayJson: String, town: String, hourly: HourlyUiModel, best: Pair<Int, Int>?,
    windUnit: String, beachFacing: Int?, surferLevel: String, sunrise: Float, sunset: Float
) {
    // Quitter la page ou changer d'affichage referme le réglage en cours.
    DisposableEffect(Unit) { onDispose { Scene3D.editing = null; Scene3D.rect = null } }
    val editing = Scene3D.editing
    val minZoom = if (town.isEmpty()) 1f else 0f
    var detail by remember { mutableStateOf(false) }
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(Scene3D.sceneDp.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF0D1A22))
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
                            raw = (raw * ev.calculateZoom()).coerceIn(50f, 250f)
                            item.pct = raw.roundToInt()
                            ev.changes.forEach { it.consume() }
                        }
                    } while (ev.changes.any { it.pressed })
                    if (raw >= 0f) Scene3D.editing?.let { Scene3D.save(it) }
                }
            }
            .seaGestures(minZoom)
    ) {
        val wPx = constraints.maxWidth.toFloat()
        val density = LocalDensity.current
        val hPx = with(density) { Scene3D.sceneDp.dp.toPx() }
        val u = wPx / CARD_UNITS
        fun d(v: Float): Dp = with(density) { (v * u).toDp() }
        val host = Sea3DHost.content
        val threeD = host != null && !Sea3DHost.failed
        val hh = hourly.rawTime.hour + 0.5f
        if (host != null && threeD) host(dayJson, hourly.rawTime.hour, Modifier.fillMaxSize())
        else SceneBackdrop(Scene3D.sceneDp.dp, hourly, beachFacing, night = hh < sunrise || hh > sunset, sunrise = sunrise, sunset = sunset)
        LaunchedEffect(minZoom, threeD) { if (threeD) Sea3DHost.zoom(max(Scene3D.zoom, minZoom)) }

        // Un voile sombre sous les chiffres : ils se lisent aussi sur l'écume et le sable.
        Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(d(200f))
            .background(Brush.verticalGradient(0f to Color.Transparent, 0.4f to Color(0x80061018), 1f to Color(0xD0061018))))

        val pad = with(density) { BLOCK_PAD.dp.toPx() }
        // Trois colonnes égales, comme la maquette : Houle, Période, Vent ; les intitulés sur la même ligne.
        fun home(column: Float): (Float, Float) -> Offset = { _, h -> Offset(wPx * column, hPx - 178f * u - pad + h / 2f) }
        if (Scene3D.swell.x < 0 && Scene3D.period.x < 0 && Scene3D.wind.x < 0) for (i in 1..2)
            Box(modifier = Modifier.align(Alignment.BottomStart).offset(x = d(CARD_UNITS * i / 3f)).padding(bottom = d(14f)).width(1.dp).height(d(150f)).background(Color.White.copy(alpha = 0.15f)))
        SwellBlock(hourly, u, wPx, hPx, onTap = { detail = !detail }, home = home(1f / 6f))
        PeriodBlock(hourly, u, wPx, hPx, home(0.5f))
        WindBlock(hourly, u, wPx, hPx, windUnit, beachFacing, surferLevel, home(5f / 6f))

        // L'heure choisie et le meilleur moment.
        Column(modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
            Text("${hourly.rawTime.hour}:00", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xBB08141F)).padding(horizontal = 9.dp, vertical = 3.dp))
            best?.let {
                Text(tr("Meilleur : {0} h à {1} h", it.first, it.second), maxLines = 1,
                    style = TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, shadow = inkShadow), modifier = Modifier.padding(top = 3.dp, start = 2.dp))
            }
        }
        // La vue du moment ; un toucher passe à la suivante.
        if (threeD) Text(
            tr(listOf("Vue du ciel", "Dune", "Bord")[max(Scene3D.zoom, minZoom).roundToInt()]), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).clip(RoundedCornerShape(50)).background(Color(0xAA08141F))
                .border(1.dp, Color.White.copy(alpha = 0.33f), RoundedCornerShape(50))
                .clickable {
                    val now = max(Scene3D.zoom, minZoom).roundToInt()
                    Scene3D.zoom = if (now >= 2) minZoom else now + 1f
                    if (Scene3D.zoom > 0.5f) Scene3D.cap = 0f
                    Sea3DHost.zoom(Scene3D.zoom); Scene3D.saveZoom()
                }.padding(horizontal = 11.dp, vertical = 4.dp)
        )
        // Photo, relief et bâtiments de l'IGN (Licence Ouverte) : la source reste écrite sur la vue.
        if (threeD && town.isNotEmpty()) Text(
            SEA_TOWN_CREDIT, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 1, style = TextStyle(color = Color.White.copy(alpha = 0.9f), shadow = inkShadow),
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 38.dp, end = 12.dp)
        )
        // Un toucher sur la houle : hauteur, secondes et direction de chaque houle.
        if (detail) Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = d(18f), bottom = d(196f)).clip(RoundedCornerShape(10.dp))
                .background(Color(0xE00A1822)).border(1.dp, Color.White.copy(alpha = 0.19f), RoundedCornerShape(10.dp))
                .clickable { detail = false }.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            @Composable fun line(h: Double, p: Double, dir: Float, c: Color) = Text(
                "${oneDecimal(h)} m · ${p.roundToInt()} s · ${rose16(dir)} (${dir.roundToInt()}°)", fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = c, maxLines = 1)
            line(hourly.waveHeight, hourly.wavePeriod, hourly.waveDirection, Color.White)
            if (hourly.hasSecondSwell()) line(hourly.secondaryHeight, hourly.secondaryPeriod, hourly.secondaryDirection, SECOND_SWELL)
            if (hourly.windWaveHeight >= 0.1) Text(tr("clapot") + " " + oneDecimal(hourly.windWaveHeight) + " m", fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9FB1BD), maxLines = 1)
        }
        if (editing != null) Text(
            tr("Remettre en place"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = d(200f)).clip(RoundedCornerShape(50)).background(Color(0xCC0B1624))
                .clickable { Scene3D.resetItems(); Scene3D.editing = null }.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/** Marge autour d'un bloc (dp) : elle agrandit la zone à toucher. */
private const val BLOCK_PAD = 5
internal val SECOND_SWELL = Color(0xFFC9B3FF)
private fun HourlyUiModel.hasSecondSwell() = secondaryHeight >= 0.2 && secondaryPeriod > 0.0

/**
 * Un bloc posé sur la scène. Appui long : il se détache et suit le doigt ; il reste ensuite entouré, et le rond de son coin (ou deux
 * doigts) change sa taille. Un toucher ailleurs termine. Sa place et sa taille sont gardées.
 */
@Composable
private fun SceneBlock(item: SceneItem, w: Float, h: Float, home: (Float, Float) -> Offset, onTap: () -> Unit = {}, content: @Composable () -> Unit) {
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
                    if (early == 2) { Scene3D.editing = null; tap() }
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
                        raw = (raw * (1f + (d.x + d.y) / max(60f, centre[2] + centre[3]) * 2f)).coerceIn(50f, 250f)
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
    Text(text, maxLines = 1, softWrap = false, modifier = modifier,
        style = TextStyle(color = color, fontSize = sz(units), lineHeight = sz(units * line), letterSpacing = sz(spacing), fontWeight = weight, shadow = inkShadow))
}

@Composable
private fun SwellBlock(hourly: HourlyUiModel, u: Float, w: Float, h: Float, onTap: () -> Unit, home: (Float, Float) -> Offset) {
    val k = u * Scene3D.swell.pct / 100f
    val density = LocalDensity.current
    fun d(v: Float): Dp = with(density) { (v * k).toDp() }
    SceneBlock(Scene3D.swell, w, h, home, onTap = onTap) {
        // La flèche avant les chiffres : elle ne se confond pas avec celle du vent, à côté.
        Row {
            Box(modifier = Modifier.padding(top = d(40f))) { NavArrow(Color.White, (hourly.waveDirection + 180f) % 360f, d(40f)) }
            Spacer(modifier = Modifier.width(d(8f)))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                UText(tr("Houle"), 23f, k)
                BigValue(oneDecimal(hourly.waveHeight), "m", k)
                if (hourly.hasSecondSwell()) Row(verticalAlignment = Alignment.CenterVertically) {
                    NavArrow(SECOND_SWELL, (hourly.secondaryDirection + 180f) % 360f, d(22f))
                    Spacer(modifier = Modifier.width(d(6f)))
                    UText(oneDecimal(hourly.secondaryHeight) + " m", 27f, k, FontWeight.Bold, SECOND_SWELL)
                }
            }
        }
    }
}

@Composable
private fun BigValue(value: String, unit: String, k: Float, size: Float = 64f, unitSize: Float = 30f) {
    val density = LocalDensity.current
    Row {
        UText(value, size, k, FontWeight.ExtraBold, spacing = -2f, line = 1f, modifier = Modifier.alignByBaseline())
        Spacer(modifier = Modifier.width(with(density) { (8f * k).toDp() }))
        UText(unit, unitSize, k, FontWeight.Bold, line = 1f, modifier = Modifier.alignByBaseline())
    }
}

@Composable
private fun PeriodBlock(hourly: HourlyUiModel, u: Float, w: Float, h: Float, home: (Float, Float) -> Offset) {
    val k = u * Scene3D.period.pct / 100f
    SceneBlock(Scene3D.period, w, h, home) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            UText(tr("Période"), 23f, k)
            BigValue("${hourly.wavePeriod.roundToInt()}", "s", k)
            if (hourly.hasSecondSwell()) UText("${hourly.secondaryPeriod.roundToInt()} s", 27f, k, FontWeight.Bold, SECOND_SWELL)
            UText("${hourly.energyKj} kJ", 23f, k)
        }
    }
}

/** Le vent : la flèche (elle montre où il va et tourne en douceur) sous un petit N, sa direction en abrégé, la force. Un toucher change l'unité. */
@Composable
private fun WindBlock(
    hourly: HourlyUiModel, u: Float, w: Float, h: Float, windUnit: String, beachFacing: Int?, surferLevel: String, home: (Float, Float) -> Offset
) {
    val k = u * Scene3D.wind.pct / 100f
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
    val measurer = rememberTextMeasurer()
    val settings = LocalCardSettings.current
    SceneBlock(Scene3D.wind, w, h, home, onTap = { settings?.onWindUnit?.invoke(nextWindUnit(windUnit)) }) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            UText(tr("Vent"), 23f, k)
            BigValue(SurfUnitsHelper.formatWindValue(windFeelKmh(hourly), windUnit), SurfUnitsHelper.getWindUnitSymbol(windUnit), k)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.width(d(40f)).height(d(54f))) {
                    val c = Offset(size.width / 2f, size.height * 0.65f)
                    val lay = measurer.measure("N", TextStyle(color = Color.White.copy(alpha = 0.8f), fontSize = (15f * k).toSp(), fontWeight = FontWeight.ExtraBold, shadow = inkShadow))
                    drawText(lay, topLeft = Offset(c.x - lay.size.width / 2f, -2f * k))
                    rotate(angle.value, c) { windArrow(c, 0.95f * k, color) }
                }
                Spacer(modifier = Modifier.width(d(6f)))
                UText(dir, 26f, k, FontWeight.Bold)
            }
            if (hourly.windGustKmh > hourly.windSpeedKmh) UText("raf. " + SurfUnitsHelper.formatWindValue(hourly.windGustKmh, windUnit), 23f, k)
        }
    }
}

/** km/h, puis nœuds, puis Beaufort. */
internal fun nextWindUnit(unit: String): String = when (unit) { "kmh" -> "knots"; "knots" -> "bft"; else -> "kmh" }

/** La flèche de vent de la maquette, pointe vers le haut avant rotation ; [s] : pixels par unité. */
private fun DrawScope.windArrow(c: Offset, s: Float, color: Color) {
    val p = Path().apply { moveTo(c.x, c.y - 20f * s); lineTo(c.x + 14f * s, c.y + 18f * s); lineTo(c.x, c.y + 9f * s); lineTo(c.x - 14f * s, c.y + 18f * s); close() }
    drawPath(p, Color(0xFF0A141C), style = Stroke(2.5f * s))
    drawPath(p, color)
}

/**
 * La carte sous la scène : la marée, le vent, la houle colorée par la note (avec la pastille Modèles), puis les changements de temps.
 * Même ligne de temps que la barre des heures (la nuit en blocs). Sa hauteur suit la poignée ([Scene3D.curvesDp]).
 */
@Composable
internal fun Day3DCurves(
    hours: List<HourlyUiModel>, cells: List<TimeCell>, ratings: List<SlotRating>, selectedIndex: Int, nowHour: Float?,
    tideCurve: List<TideMark>, tideMarks: List<TideMark>, sunrise: Float, sunset: Float, approxTide: Boolean, windUnit: String, beachFacing: Int?, surferLevel: String,
    onHourSelected: (HourlyUiModel) -> Unit, coef: Int?, sun: DailySunInfo?, onModels: () -> Unit
) {
    val measurer = rememberTextMeasurer()
    val green = Color(0xFF45E07F)
    val spot = hours.getOrNull(selectedIndex)
    Column(modifier = Modifier.fillMaxWidth().hourSlide(hours, cells, tapPicks = true, onTap = { Scene3D.editing = null }, onHour = onHourSelected)) {
        // Le coefficient, le sens de la marée et le soleil.
        Row(modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 10.dp, top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            val small = TextStyle(color = Color(0xFFDBE7EE), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            coef?.let {
                Text((if (approxTide) "≈ " else "") + "Coef. $it", style = small.copy(color = Color(0xFF8FDCFB)), maxLines = 1,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF163A4D)).padding(horizontal = 8.dp, vertical = 1.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(tr("Marée").uppercase(), style = small.copy(color = Color(0xFF8EA3B0)), maxLines = 1)
            spot?.let { h -> tideCurve.firstOrNull { it.hour > h.rawTime.hour }?.high }?.let {
                Spacer(modifier = Modifier.width(8.dp))
                Text((if (it) "↗ " else "↘ ") + tr(if (it) "Montante" else "Descendante"), style = small, maxLines = 1)
            }
            Spacer(modifier = Modifier.weight(1f))
            if (sun != null) {
                fun hm(t: kotlinx.datetime.LocalTime) = "${t.hour} h ${t.minute.toString().padStart(2, '0')}"
                WeatherIcon("☀️", 13.dp); Spacer(modifier = Modifier.width(3.dp))
                Text(hm(sun.sunrise) + " – " + hm(sun.sunset), style = small, maxLines = 1)
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(Scene3D.curvesDp.dp)) {
            if (cells.isEmpty() || hours.size < 2) return@Canvas
            val pad = 4.dp.toPx()
            val inner = size.width - 2 * pad
            val cellW = inner / cells.size
            fun xOf(h: Float) = pad + inner * timeFraction(cells, hours, h.toDouble())
            fun style(sp: Float, c: Color = Color.White) = TextStyle(color = c, fontSize = sp.sp, fontWeight = FontWeight.Bold, shadow = Shadow(Color(0xE60A1820), Offset(0f, 0f), 4f))
            // Texte centré sur x, sa ligne de base sur y, jamais coupé par les bords.
            fun put(t: String, x: Float, y: Float, st: TextStyle, left: Boolean = false) {
                val lay = measurer.measure(t, st, maxLines = 1, softWrap = false)
                val x0 = if (left) x else (x - lay.size.width / 2f).coerceIn(2.dp.toPx(), max(2.dp.toPx(), size.width - lay.size.width - 2.dp.toPx()))
                drawText(lay, topLeft = Offset(x0, y - lay.firstBaseline))
            }
            val windH = 32.dp.toPx()
            val rest = size.height - windH
            val tideH = rest * 0.4f
            val windTop = tideH
            val swellTop = tideH + windH
            val tideTop = 0f

            // Un trait fin toutes les trois heures.
            for (h in 3..21 step 3) cells.indexOfFirst { h in hours[it.first].rawTime.hour..hours[it.last].rawTime.hour }.takeIf { it >= 0 }?.let { c ->
                val x = pad + cellW * (c + 0.5f); drawLine(Color.White.copy(alpha = 0.10f), Offset(x, 2.dp.toPx()), Offset(x, size.height), 1.dp.toPx())
            }

            // La houle : l'échelle ne descend jamais sous 4,5 m, une petite journée reste petite.
            val swellH = size.height
            val top = swellTop + 24.dp.toPx()
            val maxH = max(4.5, hours.maxOf { it.waveHeight })
            fun yS(v: Double) = swellH - 4.dp.toPx() - ((swellH - 4.dp.toPx() - top) * (v / maxH)).toFloat()
            val pts = hours.indices.map { Offset(xOf(hours[it].rawTime.hour + 0.5f), yS(hours[it].waveHeight)) }
            val all = listOf(Offset(0f, pts.first().y)) + pts + Offset(size.width, pts.last().y)
            fun Path.seg(a: Offset, b: Offset) { val m = (a.x + b.x) / 2f; cubicTo(m, a.y, m, b.y, b.x, b.y) }
            val fill = Path().apply { moveTo(0f, swellH); lineTo(all[0].x, all[0].y); for (i in 1 until all.size) seg(all[i - 1], all[i]); lineTo(size.width, swellH); close() }
            drawPath(fill, Brush.verticalGradient(listOf(Color(0xBF2A8C97), Color(0x8C0D3A47)), startY = top, endY = swellH))
            val whole = Path().apply { moveTo(all[0].x, all[0].y); for (i in 1 until all.size) seg(all[i - 1], all[i]) }
            drawPath(whole, Color(0xFF0C171D), style = Stroke(5.2.dp.toPx(), cap = StrokeCap.Round))
            fun col(i: Int) = conditionBand(ratings[i.coerceIn(0, ratings.lastIndex)]).color()
            for (i in 1 until all.size) {
                val p = Path().apply { moveTo(all[i - 1].x, all[i - 1].y); seg(all[i - 1], all[i]) }
                drawPath(p, Brush.horizontalGradient(listOf(col(i - 2), col(i - 1)), startX = all[i - 1].x, endX = max(all[i].x, all[i - 1].x + 1f)), style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round))
            }
            val selX = selectedIndex.takeIf { it in hours.indices }?.let { xOf(hours[it].rawTime.hour + 0.5f) }
            // Trois tailles écrites : le début, le plus gros, la fin ; pas celles que l'heure choisie toucherait.
            val hi = hours.indices.maxBy { hours[it].waveHeight }
            val taken = ArrayList<Float>(); selX?.let { taken += it }
            for (i in listOf(hi, 3.coerceAtMost(hours.lastIndex), (hours.size - 3).coerceAtLeast(0))) {
                val x = pts[i].x
                if (taken.any { abs(it - x) < 44.dp.toPx() }) continue
                taken += x; put(oneDecimal(hours[i].waveHeight) + " m", x, pts[i].y - 6.dp.toPx(), style(10f))
            }

            // Le vent : une flèche toutes les deux cases ; l'heure choisie en plus gros, sans voisine collée.
            val selK = cells.indexOfFirst { selectedIndex in it.first..it.last }
            for ((c, cell) in cells.withIndex()) {
                if (c != selK && (c % 2 != 0 || abs(c - selK) < 2)) continue
                val hr = hours.getOrNull(cell.representativeIndex()) ?: continue
                val shown = if (c == selK) hours[selectedIndex] else hr
                val x = pad + cellW * (c + 0.5f)
                val color = windFeelColor(shown, beachFacing, surferLevel)
                val a = (SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(shown.windDirectionStr)) + 180f) % 360f
                val at = Offset(x, windTop + 11.dp.toPx())
                val s = (if (c == selK) 0.44f else 0.36f).dp.toPx()
                rotate(a, at) {
                    drawPath(Path().apply { moveTo(at.x, at.y - 20f * s); lineTo(at.x + 14f * s, at.y + 18f * s); lineTo(at.x, at.y + 9f * s); lineTo(at.x - 14f * s, at.y + 18f * s); close() }, color)
                }
                put(SurfUnitsHelper.formatWindValue(windFeelKmh(shown), windUnit), x, windTop + 29.dp.toPx(), style(if (c == selK) 12.5f else 11f, if (c == selK) Color.White else color))
            }

            // La marée : lissée à l'écran, car la nuit trois heures tiennent dans une case.
            var yT: ((Float) -> Float)? = null
            if (tideCurve.size >= 2) {
                fun level(h: Float): Float {
                    val i = tideCurve.indexOfLast { it.hour <= h }.coerceIn(0, tideCurve.size - 2)
                    val f = ((h - tideCurve[i].hour) / (tideCurve[i + 1].hour - tideCurve[i].hour).coerceAtLeast(1e-3f)).coerceIn(0f, 1f)
                    val e = ((1.0 - cos(PI * f)) / 2.0).toFloat()
                    return if (tideCurve[i + 1].high) e else 1f - e
                }
                val step = 2.dp.toPx(); val n = (size.width / step).toInt().coerceAtLeast(2)
                val raw = FloatArray(n + 1); var h = 0f
                for (i in 0..n) { while (h < 24f && xOf(h) < i * step) h += 0.04f; raw[i] = level(h.coerceIn(0f, 24f)) }
                val sg = n * 13f / 360f; val rr = (sg * 2.3f).toInt().coerceAtLeast(1)
                val wk = FloatArray(2 * rr + 1) { exp(-((it - rr) * (it - rr)) / (2f * sg * sg)) }
                val lv = FloatArray(n + 1) { x -> var s = 0f; var wt = 0f; for (q in -rr..rr) { s += raw[(x + q).coerceIn(0, n)] * wk[q + rr]; wt += wk[q + rr] }; s / wt }
                val t0 = tideTop + 15.dp.toPx(); val amp = tideH - 29.dp.toPx()
                val y: (Float) -> Float = { x -> val p = (x / step).coerceIn(0f, n.toFloat()); val i = p.toInt().coerceAtMost(n - 1); val f = p - i; t0 + amp * (1f - (lv[i] * (1 - f) + lv[i + 1] * f)) }
                yT = y
                val line = Path().apply { moveTo(0f, y(0f)); for (i in 1..n) lineTo(i * step, y(i * step)); lineTo(size.width, y(size.width)) }
                drawPath(Path().apply { addPath(line); lineTo(size.width, tideH); lineTo(0f, tideH); close() }, Color(0x335AA9DD))
                drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, tideH), Offset(size.width, tideH), 1.dp.toPx())
                drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, swellTop), Offset(size.width, swellTop), 1.dp.toPx())
                drawPath(line, Color(0xFF8FCDF5), style = Stroke(1.9.dp.toPx()))
                val sign = if (approxTide) "≈" else ""
                val busy = listOfNotNull(selX, nowHour?.let { xOf(it) })
                for (m in tideMarks) {
                    val mh = m.hour.toInt(); val mm = ((m.hour - mh) * 60).roundToInt().coerceAtMost(59)
                    var x = xOf(m.hour).coerceIn(16.dp.toPx(), size.width - 16.dp.toPx())
                    // Quatre marées toujours écrites : celle que le trait couvrirait se décale.
                    val gap = 23.dp.toPx()
                    for (b in busy) if (abs(b - x) < gap) x = if ((x <= b && b - gap > 14.dp.toPx()) || b + gap > size.width - 14.dp.toPx()) b - gap else b + gap
                    val yy = y(x)
                    put("$sign$mh:" + mm.toString().padStart(2, '0'), x, if (m.high) yy - 5.dp.toPx() else yy + 12.dp.toPx(), style(9.5f, Color(0xFFD5ECFB)))
                }
            }

            // L'heure choisie traverse tout, l'heure qu'il est reste marquée.
            if (selX != null) {
                val y = pts[selectedIndex].y
                drawLine(Color.White, Offset(selX, y), Offset(selX, swellH), 1.4.dp.toPx())
                drawLine(Color.White, Offset(selX, tideTop + 2.dp.toPx()), Offset(selX, tideH), 1.4.dp.toPx())
                drawCircle(Color(0xFF111111), 5.6.dp.toPx(), Offset(selX, y)); drawCircle(Color.White, 4.dp.toPx(), Offset(selX, y))
                put(oneDecimal(hours[selectedIndex].waveHeight) + " m", selX, y - 8.dp.toPx(), style(12.5f))
            }
            yT?.let { y ->
                if (nowHour != null) {
                    val c = Offset(xOf(nowHour), y(xOf(nowHour)))
                    drawCircle(Color.White, 4.8.dp.toPx(), c); drawCircle(Color(0xFF2ECC71), 3.4.dp.toPx(), c)
                    if (selX == null || abs(selX - c.x) > 24.dp.toPx()) put("Now", c.x + 13.dp.toPx(), c.y - 5.dp.toPx(), style(9f, green))
                }
                if (selX != null) { val c = Offset(selX, y(selX)); drawCircle(Color(0xFF111111), 4.6.dp.toPx(), c); drawCircle(Color.White, 3.3.dp.toPx(), c) }
            }
        }
        // La pastille Modèles, près de la courbe (du côté où elle est basse) : verte si les modèles s'accordent, orange, rouge.
        if (hours.size >= 2 && spot != null) {
            val left = hours.take(8).maxOf { it.waveHeight } <= hours.takeLast(8).maxOf { it.waveHeight }
            val swellTop = (Scene3D.curvesDp - 32f) * 0.4f + 32f
            val tone = when { spot.modelSpread <= 0.0 -> Color(0xFF8EA3B0); spot.modelSpread < 0.2 -> Color(0xFF2BD47A); spot.modelSpread < MODELS_SPLIT_SPREAD -> Color(0xFFFF9A1F); else -> Color(0xFFFF5A55) }
            Row(
                modifier = Modifier.align(if (left) Alignment.TopStart else Alignment.TopEnd).padding(top = swellTop.dp, start = 4.dp, end = 4.dp)
                    .clickable(onClick = onModels).padding(4.dp).clip(RoundedCornerShape(50)).background(Color(0xFF1B3340))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(tone))
                Spacer(modifier = Modifier.width(5.dp))
                Text(tr("Modèles"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
            }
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

/** Les couleurs sombres de la scène, même quand l'appli est en thème clair : les textes sont posés sur le ciel et sur un fond foncé. */
@Composable
internal fun SceneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(surface = SCENE_CARD, onSurface = Color.White),
        typography = MaterialTheme.typography, shapes = MaterialTheme.shapes, content = content
    )
}
