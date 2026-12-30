package com.surfcast.surfforecast

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private class StripDay(
    val date: LocalDate, val hours: List<HourlyUiModel>, val cells: List<TimeCell>, val ratings: List<SlotRating>,
    val marks: List<Pair<Float, String>>, val sunrise: Float, val sunset: Float
)

/** Une case de la frise : son jour et sa case dans ce jour. */
private class StripCell(val day: Int, val cell: Int)

/**
 * La frise des sept jours sous la scène : le vent, la houle colorée par la note, le temps et les heures. Elle glisse sous un curseur
 * fixe au milieu et passe d'un jour au suivant ; l'heure sous le curseur est celle de la scène 3D.
 */
@Composable
internal fun DayStrip3D(
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>, dailySunInfo: Map<LocalDate, DailySunInfo>, selectedDate: LocalDate,
    selectedHour: HourlyUiModel, windUnit: String, beachFacing: Int?, surferLevel: String,
    onSelectDate: (LocalDate) -> Unit, onHourSelected: (HourlyUiModel) -> Unit
) {
    val today = nowLocalDateTime().date
    val days = remember(groupedByDate, dailySunInfo, beachFacing, surferLevel, ToleranceSettings.mode) {
        groupedByDate.keys.filter { it >= today }.sorted().take(7).map { date ->
            val hours = groupedByDate[date].orEmpty().sortedBy { it.rawTime }
            val sun = dailySunInfo[date]
            val rise = sun?.let { it.sunrise.hour + it.sunrise.minute / 60f } ?: 7f
            val set = sun?.let { it.sunset.hour + it.sunset.minute / 60f } ?: 20f
            val cells = buildTimeCells(hours, sun, tight = true)
            val scoring = hoursWithWindMemory(date, groupedByDate).associateBy { it.rawTime }
            val ratings = hours.map { calculateSlotRating(scoring[it.rawTime] ?: it, beachFacing, surferLevel, displayedWind = it) }
            StripDay(date, hours, cells, ratings, weatherMarks(cells, hours, rise, set), rise, set)
        }.filter { it.cells.isNotEmpty() }
    }
    val strip = remember(days) { days.flatMapIndexed { d, day -> day.cells.indices.map { StripCell(d, it) } } }
    if (strip.isEmpty()) return
    val last = strip.lastIndex
    fun hourOf(k: Int): HourlyUiModel = days[strip[k].day].let { it.hours[it.cells[strip[k].cell].representativeIndex()] }
    // La case qui contient une heure.
    fun cellOf(date: LocalDate, hour: HourlyUiModel): Int {
        val d = days.indexOfFirst { it.date == date }
        if (d < 0) return 0
        val i = days[d].hours.indexOfFirst { it.rawTime == hour.rawTime }.coerceAtLeast(0)
        return strip.indexOfFirst { it.day == d && it.cell == cellIndexOf(days[d].cells, i) }.coerceAtLeast(0)
    }

    val pos = remember(days) { Animatable(cellOf(selectedDate, selectedHour).toFloat()) }
    val scope = rememberCoroutineScope()
    // L'heure posée par la frise, tant que l'appli ne l'a pas reprise : changer de jour remet d'abord son heure par défaut.
    var wanted by remember(days) { mutableStateOf<Pair<LocalDate, HourlyUiModel>?>(null) }
    var held by remember { mutableStateOf(false) }
    val selectDate by rememberUpdatedState(onSelectDate)
    val selectHour by rememberUpdatedState(onHourSelected)

    fun push() {
        val k = pos.value.roundToInt().coerceIn(0, last)
        val date = days[strip[k].day].date
        val hour = hourOf(k)
        val current = wanted
        if (current != null && current.second.rawTime == hour.rawTime) return
        wanted = date to hour
    }
    LaunchedEffect(wanted, selectedDate, selectedHour.rawTime) {
        val w = wanted
        if (w != null) {
            when {
                selectedDate != w.first -> { selectDate(w.first); selectHour(w.second) }
                selectedHour.rawTime != w.second.rawTime -> selectHour(w.second)
                else -> if (!held && !pos.isRunning) wanted = null
            }
        } else if (!held && !pos.isRunning) {
            // Choisi ailleurs (la semaine) : la frise y va.
            val k = pos.value.roundToInt().coerceIn(0, last)
            val here = days[strip[k].day]
            val cell = here.cells[strip[k].cell]
            val i = here.hours.indexOfFirst { it.rawTime == selectedHour.rawTime }
            if (here.date != selectedDate || i !in cell.first..cell.last) pos.animateTo(cellOf(selectedDate, selectedHour).toFloat(), tween(450))
        }
    }

    fun settle(target: Float, millis: Int) {
        scope.launch {
            pos.animateTo(target.roundToInt().coerceIn(0, last).toFloat(), tween(millis, easing = LinearOutSlowInEasing)) { push() }
            push()
        }
    }

    val measurer = rememberTextMeasurer()
    val perDay = days.first().cells.size
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().clipToBounds().pointerInput(days) {
        val cw = size.width.toFloat() / perDay
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true)
            val tracker = VelocityTracker()
            var total = Offset.Zero
            var locked = false
            var at = pos.value
            scope.launch { pos.stop() }
            while (true) {
                val ch = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                if (ch == null || (ch.isConsumed && !locked)) { held = false; return@awaitEachGesture }
                if (!ch.pressed) break
                val move = ch.positionChange()
                total += move
                if (!locked && total.getDistance() > viewConfiguration.touchSlop) {
                    if (abs(total.x) > abs(total.y)) { locked = true; held = true; at = pos.value } else return@awaitEachGesture
                }
                if (locked) {
                    tracker.addPosition(ch.uptimeMillis, ch.position)
                    at = (at - move.x / cw).coerceIn(0f, last.toFloat())
                    val to = at
                    scope.launch { pos.snapTo(to); push() }
                    ch.consume()
                }
            }
            held = false
            if (locked) settle(at - tracker.calculateVelocity().x / cw * 0.3f, 600)
            else { Scene3D.editing = null; settle(pos.value + (down.position.x - size.width / 2f) / cw, 320) }
        }
    }) {
        val curves = Scene3D.curvesDp.dp
        val total = curves + 17.dp + 32.dp
        val width = maxWidth
        val cw = width / perDay
        val p = pos.value
        Canvas(modifier = Modifier.fillMaxWidth().height(total)) {
            val w = size.width
            val cellW = w / perDay
            val mid = w / 2f
            fun xOf(k: Float) = mid + (k - p) * cellW
            val z = (Scene3D.curvesDp / Scene3D.DEFAULT_CURVES).pow(0.6f).coerceIn(0.85f, 1.5f)
            val dp = 1.dp.toPx() * z
            fun style(sp: Float, c: Color = Color.White, f: FontWeight = FontWeight.Bold) =
                TextStyle(color = c, fontSize = (sp * z).sp, fontWeight = f, shadow = Shadow(Color(0xE60A1820), Offset(0f, 0f), 4f))
            fun put(t: String, x: Float, y: Float, st: TextStyle, left: Boolean = false) {
                val lay = measurer.measure(t, st, maxLines = 1, softWrap = false)
                drawText(lay, topLeft = Offset(if (left) x else x - lay.size.width / 2f, y - lay.firstBaseline))
            }

            val bottom = curves.toPx()
            val top = 53 * dp
            fun yS(v: Double) = bottom - 4 * dp - (bottom - 4 * dp - top).coerceAtLeast(8 * dp) * swellScale(v)
            // La houle : un point par heure, placé dans sa case, d'un bout à l'autre de la semaine.
            val xs = ArrayList<Float>(); val ys = ArrayList<Float>(); val colors = ArrayList<Color>()
            var start = 0
            for (day in days) {
                for ((c, cell) in day.cells.withIndex()) for (i in cell.first..cell.last) {
                    val x = xOf(start + c - 0.5f + (i - cell.first + 0.5f) / cell.size)
                    xs += x; ys += yS(day.hours[i].waveHeight); colors += conditionBand(day.ratings[i]).color()
                }
                start += day.cells.size
            }
            fun Path.seg(i: Int) { val m = (xs[i - 1] + xs[i]) / 2f; cubicTo(m, ys[i - 1], m, ys[i], xs[i], ys[i]) }
            val seen = (1 until xs.size).filter { xs[it] > -cellW && xs[it - 1] < w + cellW }
            if (seen.isNotEmpty()) {
                val fill = Path().apply {
                    moveTo(xs[seen.first() - 1], bottom); lineTo(xs[seen.first() - 1], ys[seen.first() - 1])
                    seen.forEach { seg(it) }
                    lineTo(xs[seen.last()], bottom); close()
                }
                // Le même bleu que sous la courbe de la semaine.
                drawPath(fill, Brush.verticalGradient(listOf(Color(0x803AA9C4), Color(0x0A3AA9C4)), startY = top, endY = bottom))
                for (i in seen) {
                    val line = Path().apply { moveTo(xs[i - 1], ys[i - 1]); seg(i) }
                    drawPath(line, Brush.horizontalGradient(listOf(colors[i - 1], colors[i]), startX = xs[i - 1], endX = max(xs[i], xs[i - 1] + 1f)), style = Stroke(2.8f * dp, cap = StrokeCap.Round))
                }
            }
            // Minuit.
            val dash = PathEffect.dashPathEffect(floatArrayOf(2 * dp, 5 * dp))
            var edge = 0
            for (d in 0 until days.lastIndex) {
                edge += days[d].cells.size
                val x = xOf(edge - 0.5f)
                if (x in 0f..w) drawLine(Color.White.copy(alpha = 0.45f), Offset(x, total.toPx() * 0.1f), Offset(x, total.toPx() * 0.9f), 1.3f * dp, StrokeCap.Round, dash)
            }

            val k = p.roundToInt().coerceIn(0, last)
            val day = days[strip[k].day]
            val cell = day.cells[strip[k].cell]
            val shown = selectedHour.takeIf { s -> day.date == selectedDate && day.hours.indexOfFirst { it.rawTime == s.rawTime } in cell.first..cell.last } ?: hourOf(k)
            val shownAt = day.hours.indexOfFirst { it.rawTime == shown.rawTime }.coerceAtLeast(0)
            val selX = mid
            val selY = run {
                val j = xs.indexOfLast { it <= selX }.coerceIn(0, xs.size - 2)
                val f = ((selX - xs[j]) / (xs[j + 1] - xs[j]).coerceAtLeast(1f)).coerceIn(0f, 1f)
                ys[j] + (ys[j + 1] - ys[j]) * f * f * (3 - 2 * f)
            }

            // À gauche, la plus grande et la plus petite houle du jour sous le curseur.
            for (m in 1..5) drawLine(Color(0x66FFFFFF), Offset(0f, yS(m.toDouble())), Offset(4 * dp, yS(m.toDouble())), 1.2f * dp)
            val hi = day.hours.maxOf { it.waveHeight }; val lo = day.hours.minOf { it.waveHeight }
            val left = ys.indices.filter { xs[it] in 0f..(40 * dp) }.map { ys[it] }
            val yHi = min(yS(hi), left.minOrNull() ?: yS(hi)) - 5 * dp
            val yLo = max(yS(lo), left.maxOrNull() ?: yS(lo)) + 13 * dp
            put(formatDecimal(hi, 1, ','), 7 * dp, yHi, style(10.5f, Color(0xFFE6EEF2)), left = true)
            if (yLo - yHi > 11 * dp && yLo < bottom) put(formatDecimal(lo, 1, ','), 7 * dp, yLo, style(10.5f, Color(0xFFE6EEF2)), left = true)

            // Le vent, collé en haut : une flèche toutes les deux cases, l'heure choisie en plus gros.
            fun arrow(x: Float, hour: HourlyUiModel, s: Float): Color {
                val color = windFeelColor(hour, beachFacing, surferLevel)
                val a = (SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(hour.windDirectionStr)) + 180f) % 360f
                val o = Offset(x, 10 * dp)
                rotate(a, o) {
                    drawPath(Path().apply { moveTo(o.x, o.y - 20f * s); lineTo(o.x + 14f * s, o.y + 18f * s); lineTo(o.x, o.y + 9f * s); lineTo(o.x - 14f * s, o.y + 18f * s); close() }, color)
                }
                return color
            }
            for (i in strip.indices) {
                if (i % 2 != 0 || abs(i - p) < 1.6f) continue
                val x = xOf(i.toFloat())
                if (x < -cellW || x > w + cellW) continue
                val hour = hourOf(i)
                arrow(x, hour, 0.28f * dp)
                put(SurfUnitsHelper.formatWindValue(windFeelKmh(hour), windUnit), x, 26 * dp, style(10.5f, Color(0xFFDBE7EE)))
            }
            val color = arrow(selX, shown, 0.36f * dp)
            put(SurfUnitsHelper.formatCardinalFr(shown.windDirectionStr), selX, 26 * dp, style(9.5f, color, FontWeight.ExtraBold))
            put(SurfUnitsHelper.formatWindValue(windFeelKmh(shown), windUnit), selX, 38 * dp, style(12f, f = FontWeight.ExtraBold))
            drawLine(color, Offset(selX - 10 * dp, 42.5f * dp), Offset(selX + 10 * dp, 42.5f * dp), 2.3f * dp, StrokeCap.Round)

            // Les cases des heures, dorées le jour, et les heures de trois en trois.
            val barY = bottom + 17.dp.toPx()
            val barH = 12.dp.toPx()
            val round = CornerRadius(3.dp.toPx())
            val gap = 2.dp.toPx()
            drawLine(Color.White.copy(alpha = 0.75f), Offset(selX, selY), Offset(selX, barY), 1.2f * dp)
            var i = 0
            for (d in days) for (c in d.cells) {
                val x = xOf(i.toFloat()); i++
                if (x < -cellW || x > w + cellW) continue
                val hour = d.hours[c.first].rawTime.hour
                var tone = Color(0xFF1A2D38)
                if (!c.isBlock && hour + 0.5f > d.sunrise && hour - 0.5f < d.sunset) {
                    val light = sin(PI * ((hour - d.sunrise) / (d.sunset - d.sunrise)).coerceIn(0f, 1f)).toFloat()
                    tone = androidx.compose.ui.graphics.lerp(Color(0xFF463E2D), Color(0xFFFFC452), light.coerceIn(0f, 1f))
                }
                drawRoundRect(tone, Offset(x - cellW / 2 + gap / 2, barY), Size(cellW - gap, barH), round)
                val label = (c.first..c.last).map { d.hours[it].rawTime.hour }.firstOrNull { it % 3 == 0 }
                if (label != null && abs(x - selX) > cellW * 1.4f) put("$label h", x, barY + barH + 13.dp.toPx(), TextStyle(color = Color(0xFF9FB1BD), fontSize = 10.5.sp, fontWeight = FontWeight.Bold))
            }
            drawRoundRect(Color.White, Offset(selX - cellW / 2 + gap / 2, barY), Size(cellW - gap, barH), round, style = Stroke(1.6.dp.toPx()))
            drawCircle(Color(0xFF0B1820), 5.6f * dp, Offset(selX, selY)); drawCircle(Color.White, 3.8f * dp, Offset(selX, selY))
            put(formatDecimal(day.hours[shownAt].waveHeight, 1, ','), selX, if (selY < top + 14 * dp) selY + 16.5f * dp else selY - 8 * dp, style(12.5f, f = FontWeight.ExtraBold))
            val lay = measurer.measure("${shown.rawTime.hour} h", TextStyle(color = Color(0xFF08141F), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold), maxLines = 1, softWrap = false)
            val pw = lay.size.width + 14.dp.toPx()
            drawRoundRect(Color(0xFF92DCFB), Offset(selX - pw / 2, barY + barH + 2.dp.toPx()), Size(pw, lay.size.height.toFloat()), CornerRadius(6.dp.toPx()))
            drawText(lay, topLeft = Offset(selX - pw / 2 + 7.dp.toPx(), barY + barH + 2.dp.toPx()))
        }
        // Les changements de temps, sur les mêmes cases.
        Box(modifier = Modifier.fillMaxWidth().height(total)) {
            var start = 0
            for (day in days) {
                for ((at, icon) in day.marks) {
                    val x = width / 2 + cw * (start + at - p)
                    if (x > -cw && x < width + cw) {
                        val s = if (icon == "🌙") 12.dp else 16.dp
                        WeatherIcon(icon, s, Modifier.offset(x = x - s / 2, y = curves + (17.dp - s) / 2))
                    }
                }
                start += day.cells.size
            }
        }
    }
}
