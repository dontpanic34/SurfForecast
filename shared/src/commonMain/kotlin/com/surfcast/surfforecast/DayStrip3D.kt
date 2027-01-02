package com.surfcast.surfforecast

import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.text.TextLayoutResult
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
import kotlin.math.sin
import kotlinx.datetime.LocalDate

private class StripDay(
    val date: LocalDate, val hours: List<HourlyUiModel>, val cells: List<TimeCell>, val ratings: List<SlotRating>,
    val marks: List<Pair<Float, String>>, val sunrise: Float, val sunset: Float, val sun: DailySunInfo?
)

/** Un repère sous la bande des heures ; plus [priority] est petit, plus il passe devant. */
private class StripLabel(val text: TextLayoutResult, val left: Float, val priority: Int)

private val SUN_GOLD = Color(0xFFFFC857)

private val NOW_COLOR = Color(0xFF92DCFB)

/** Un coup sec : un geste plus court que ça. */
private const val FLICK_MS = 350L

/**
 * La journée sous la scène : le vent, la houle colorée par la note, le temps et les heures. Elle reste en place, de 0 h à 24 h, et le
 * curseur suit le doigt ; son heure est celle de la scène 3D. Parti de 22 h ou plus, un coup sec vers la droite passe au lendemain ;
 * parti de 2 h ou moins, un coup sec vers la gauche revient à la veille.
 */
@Composable
internal fun DayStrip3D(
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>, dailySunInfo: Map<LocalDate, DailySunInfo>, selectedDate: LocalDate,
    selectedHour: HourlyUiModel, windUnit: String, beachFacing: Int?, surferLevel: String,
    onSelectDate: (LocalDate) -> Unit, onHourSelected: (HourlyUiModel) -> Unit,
    // La hauteur de la courbe, et celle où les chiffres ont leur taille normale.
    curvesDp: Float, baseCurves: Float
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
            StripDay(date, hours, cells, ratings, weatherMarks(cells, hours, rise, set), rise, set, sun)
        }.filter { it.cells.isNotEmpty() }
    }
    if (days.isEmpty()) return
    val dayIndex = days.indexOfFirst { it.date == selectedDate }.coerceAtLeast(0)
    val day = days[dayIndex]
    fun cellOf(hour: HourlyUiModel) = cellIndexOf(day.cells, day.hours.indexOfFirst { it.rawTime == hour.rawTime }.coerceAtLeast(0)).coerceIn(0, day.cells.lastIndex)
    // L'heure du jour voisin, tant que l'appli ne l'a pas reprise : changer de jour remet d'abord son heure par défaut.
    var wanted by remember(days) { mutableStateOf<Pair<LocalDate, HourlyUiModel>?>(null) }
    val selectDate by rememberUpdatedState(onSelectDate)
    val selectHour by rememberUpdatedState(onHourSelected)
    val current by rememberUpdatedState(selectedHour)
    val currentDay by rememberUpdatedState(dayIndex)
    LaunchedEffect(wanted, selectedDate, selectedHour.rawTime) {
        val w = wanted ?: return@LaunchedEffect
        when {
            selectedDate != w.first -> { selectDate(w.first); selectHour(w.second) }
            selectedHour.rawTime != w.second.rawTime -> selectHour(w.second)
            else -> wanted = null
        }
    }

    val t = sceneTones()
    val measurer = rememberTextMeasurer()
    val now by produceState(nowLocalDateTime()) { while (true) { delay(30_000); value = nowLocalDateTime() } }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().clipToBounds().pointerInput(days) {
        val reach = 40.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true)
            var until = down.uptimeMillis
            var total = Offset.Zero
            var locked = false
            val from = current.rawTime.hour
            val d = currentDay
            fun pick(x: Float) {
                val shownDay = days[d]
                val k = (x / size.width * shownDay.cells.size).toInt().coerceIn(0, shownDay.cells.lastIndex)
                shownDay.hours.getOrNull(shownDay.cells[k].representativeIndex())?.let(selectHour)
            }
            while (true) {
                val ch = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                if (ch.isConsumed && !locked) return@awaitEachGesture
                if (!ch.pressed) break
                total += ch.positionChange()
                if (!locked && total.getDistance() > viewConfiguration.touchSlop) {
                    if (abs(total.x) > abs(total.y)) locked = true else return@awaitEachGesture
                }
                if (locked) {
                    until = ch.uptimeMillis
                    pick(ch.position.x)
                    ch.consume()
                }
            }
            if (!locked) { pick(down.position.x); return@awaitEachGesture }
            val quick = until - down.uptimeMillis <= FLICK_MS
            val to = when {
                from >= 22 && quick && total.x > reach -> d + 1
                from <= 2 && quick && total.x < -reach -> d - 1
                else -> return@awaitEachGesture
            }
            val next = days.getOrNull(to) ?: return@awaitEachGesture
            val cell = if (to > d) next.cells.first() else next.cells.last()
            wanted = next.date to next.hours[cell.representativeIndex()]
        }
    }) {
        val curves = curvesDp.dp
        val total = curves + 17.dp + 32.dp
        val width = maxWidth
        val cw = width / day.cells.size
        // La petite bulle de la page montre le liseré : un point de la courbe, vers le tiers gauche.
        var hintOrigin by remember { mutableStateOf<Offset?>(null) }
        var hintMark by remember { mutableStateOf<Offset?>(null) }
        LaunchedEffect(hintOrigin, hintMark) {
            val o = hintOrigin
            val m = hintMark
            if (o != null && m != null) PageHints.point(PageHints.NOUVEAU, o + m)
        }
        DisposableEffect(Unit) { onDispose { PageHints.anchors.remove(PageHints.NOUVEAU) } }
        Canvas(modifier = Modifier.fillMaxWidth().height(total).onGloballyPositioned { hintOrigin = it.positionInRoot() }) {
            val w = size.width
            val cellW = w / day.cells.size
            fun xOf(k: Float) = (k + 0.5f) * cellW
            val k = cellOf(selectedHour)
            val cell = day.cells[k]
            val shownAt = day.hours.indexOfFirst { it.rawTime == selectedHour.rawTime }.takeIf { it in cell.first..cell.last } ?: cell.representativeIndex()
            val shown = day.hours[shownAt]
            val selX = xOf(k.toFloat())
            val z = (curvesDp / baseCurves).pow(0.6f).coerceIn(0.85f, 1.5f)
            val dp = 1.dp.toPx() * z
            fun style(sp: Float, c: Color = t.ink, f: FontWeight = FontWeight.Bold) =
                TextStyle(color = c, fontSize = (sp * z).sp, fontWeight = f, shadow = if (t.light) null else Shadow(Color(0xE60A1820), Offset(0f, 0f), 4f))
            // Les chiffres déjà écrits : « Now » ne se pose sur aucun d'eux.
            val written = ArrayList<Rect>()
            fun place(text: String, x: Float, y: Float, st: TextStyle, left: Boolean): Pair<TextLayoutResult, Rect> {
                val lay = measurer.measure(text, st, maxLines = 1, softWrap = false)
                val at = Offset(if (left) x else x - lay.size.width / 2f, y - lay.firstBaseline)
                return lay to Rect(at, Size(lay.size.width.toFloat(), lay.size.height.toFloat()))
            }
            fun put(text: String, x: Float, y: Float, st: TextStyle, left: Boolean = false) {
                val (lay, box) = place(text, x, y, st, left)
                drawText(lay, topLeft = box.topLeft)
                written += box
            }
            /** « Now » à la première de ces places où il ne recouvre rien ; sinon il n'est pas écrit. */
            fun putNow(st: TextStyle, places: List<Offset>) {
                for (at in places) {
                    val (lay, box) = place("Now", at.x.coerceIn(14 * dp, size.width - 14 * dp), at.y, st, false)
                    // Un peu d'air autour ; le haut et le bas d'une ligne de texte sont vides.
                    if (written.none { it.inflate(1.5f * dp).overlaps(box.deflate(2f * dp)) }) { drawText(lay, topLeft = box.topLeft); return }
                }
            }

            val bottom = curves.toPx()
            val top = 53 * dp
            fun yS(v: Double) = bottom - 4 * dp - (bottom - 4 * dp - top).coerceAtLeast(8 * dp) * swellScale(v)
            // La houle : un point par heure, placé dans sa case, la ligne prolongée jusqu'aux deux bords.
            val xs = ArrayList<Float>(); val ys = ArrayList<Float>(); val colors = ArrayList<Color>()
            for ((c, slot) in day.cells.withIndex()) for (i in slot.first..slot.last) {
                xs += xOf(c - 0.5f + (i - slot.first + 0.5f) / slot.size); ys += yS(day.hours[i].shownHeight); colors += t.band(conditionBand(day.ratings[i]))
            }
            xs.add(0, 0f); ys.add(0, ys.first()); colors.add(0, colors.first())
            xs += w; ys += ys.last(); colors += colors.last()
            fun Path.seg(i: Int) { val m = (xs[i - 1] + xs[i]) / 2f; cubicTo(m, ys[i - 1], m, ys[i], xs[i], ys[i]) }
            val seen = (1 until xs.size).toList()
            val fill = Path().apply {
                moveTo(xs.first(), bottom); lineTo(xs.first(), ys.first())
                seen.forEach { seg(it) }
                lineTo(xs.last(), bottom); close()
            }
            // Le même bleu que sous la courbe de la semaine.
            drawPath(fill, Brush.verticalGradient(t.fill, startY = top, endY = bottom))
            for (i in seen) {
                val line = Path().apply { moveTo(xs[i - 1], ys[i - 1]); seg(i) }
                drawPath(line, Brush.horizontalGradient(listOf(colors[i - 1], colors[i]), startX = xs[i - 1], endX = max(xs[i], xs[i - 1] + 1f)), style = Stroke(2.8f * dp, cap = StrokeCap.Round))
            }

            if (!PageHints.seen(PageHints.NOUVEAU)) (1 until xs.size - 1).minByOrNull { abs(xs[it] - w * 0.3f) }?.let { i ->
                val mark = Offset(xs[i], ys[i])
                if (hintMark != mark) hintMark = mark
            }

            val selY = run {
                val j = xs.indexOfLast { it <= selX }.coerceIn(0, xs.size - 2)
                val f = ((selX - xs[j]) / (xs[j + 1] - xs[j]).coerceAtLeast(1f)).coerceIn(0f, 1f)
                ys[j] + (ys[j + 1] - ys[j]) * f * f * (3 - 2 * f)
            }

            // À gauche, la plus grande et la plus petite houle du jour sous le curseur.
            val atRight = selX < 80 * dp
            val side = if (atRight) w - 26 * dp else 7 * dp
            for (m in 1..5) drawLine(t.ink.copy(alpha = 0.4f), Offset(if (atRight) w - 4 * dp else 0f, yS(m.toDouble())), Offset(if (atRight) w else 4 * dp, yS(m.toDouble())), 1.2f * dp)
            val hi = day.hours.maxOf { it.shownHeight }; val lo = day.hours.minOf { it.shownHeight }
            val left = ys.indices.filter { if (atRight) xs[it] >= w - 40 * dp else xs[it] <= 40 * dp }.map { ys[it] }
            val yHi = min(yS(hi), left.minOrNull() ?: yS(hi)) - 5 * dp
            val yLo = max(yS(lo), left.maxOrNull() ?: yS(lo)) + 13 * dp
            put(formatDecimal(hi, 1, ','), side, yHi, style(10.5f, if (t.light) t.grey else Color(0xFFE6EEF2)), left = true)
            if (yLo - yHi > 11 * dp && yLo < bottom) put(formatDecimal(lo, 1, ','), side, yLo, style(10.5f, if (t.light) t.grey else Color(0xFFE6EEF2)), left = true)

            // Le vent, collé en haut : une flèche toutes les deux cases, l'heure choisie en plus gros.
            fun arrow(x: Float, hour: HourlyUiModel, s: Float): Color {
                val color = t.wind(windFeelColor(hour, beachFacing, surferLevel))
                val a = (SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(hour.windDirectionStr)) + 180f) % 360f
                val o = Offset(x, 10 * dp)
                rotate(a, o) {
                    drawPath(Path().apply { moveTo(o.x, o.y - 20f * s); lineTo(o.x + 14f * s, o.y + 18f * s); lineTo(o.x, o.y + 9f * s); lineTo(o.x - 14f * s, o.y + 18f * s); close() }, color)
                }
                return color
            }
            for (i in day.cells.indices) {
                if (i % 2 != 0 || abs(i - k) < 2) continue
                val hour = day.hours[day.cells[i].representativeIndex()]
                arrow(xOf(i.toFloat()), hour, 0.28f * dp)
                put(SurfUnitsHelper.formatWindValue(windFeelKmh(hour), windUnit), xOf(i.toFloat()), 26 * dp, style(10.5f, if (t.light) t.grey else Color(0xFFDBE7EE)))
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
            // Maintenant : à sa place exacte entre deux heures (4 h 32 : à mi-chemin entre 4 h et 5 h), elle avance toute seule.
            var nowX: Float? = null
            if (day.date == now.date) {
                fun hourX(i: Int): Float {
                    val c = cellIndexOf(day.cells, i)
                    val slot = day.cells[c]
                    return xOf(c - 0.5f + (i - slot.first + 0.5f) / slot.size)
                }
                val i = day.hours.indexOfLast { it.rawTime.hour <= now.hour }
                if (i >= 0) {
                    val from = if (day.cells[cellIndexOf(day.cells, i)].size == 1) xOf(cellIndexOf(day.cells, i).toFloat()) else hourX(i)
                    val to = if (i < day.hours.lastIndex) hourX(i + 1) else from + cellW
                    nowX = (from + (to - from) * now.minute / 60f).coerceIn(0f, w)
                }
            }
            fun curveY(x: Float): Float {
                val j = xs.indexOfLast { it <= x }.coerceIn(0, xs.size - 2)
                val t = ((x - xs[j]) / (xs[j + 1] - xs[j]).coerceAtLeast(1f)).coerceIn(0f, 1f)
                return ys[j] + (ys[j + 1] - ys[j]) * t * t * (3 - 2 * t)
            }
            // L'heure choisie est l'heure en cours : le curseur lui-même est à l'instant exact.
            val live = nowX != null && shown.rawTime.hour == now.hour
            val curX = if (live) nowX!! else selX
            val curY = if (live) curveY(curX) else selY
            var nowMark: Triple<Float, Float, Color>? = null
            nowX?.takeIf { !live }?.let { x ->
                val y = curveY(x)
                val nowColor = if (t.light) t.blue else NOW_COLOR
                drawCircle(if (t.light) Color.White else Color(0xFF0B1820), 4.6f * dp, Offset(x, y)); drawCircle(nowColor, 3.2f * dp, Offset(x, y))
                nowMark = Triple(x, y, nowColor)
            }
            for ((i, c) in day.cells.withIndex()) {
                val x = xOf(i.toFloat())
                val d = day
                val hour = d.hours[c.first].rawTime.hour
                val left = x - cellW / 2 + gap / 2
                drawRoundRect(t.night, Offset(left, barY), Size(cellW - gap, barH), round)
                // La case va de h - 30 min à h + 30 min : seule sa part de jour est dorée, à la minute.
                val from = max(hour - 0.5f, d.sunrise)
                val to = min(hour + 0.5f, d.sunset)
                if (!c.isBlock && to > from) {
                    val light = sin(PI * (((from + to) / 2 - d.sunrise) / (d.sunset - d.sunrise)).coerceIn(0f, 1f)).toFloat()
                    val gold = androidx.compose.ui.graphics.lerp(if (t.light) Color(0xFFE0D6B4) else Color(0xFF463E2D), if (t.light) Color(0xFFF0B020) else Color(0xFFFFC452), 0.35f + 0.65f * light.coerceIn(0f, 1f))
                    val shape = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(left, barY, left + cellW - gap, barY + barH, round)) }
                    clipPath(shape) {
                        drawRect(gold, Offset(x + (from - hour) * cellW, barY), Size(max((to - from) * cellW, 1.5.dp.toPx()), barH))
                    }
                }
            }
            // Sous les cases : l'heure choisie passe devant tout, puis le lever et le coucher (à leur place, en doré), puis les heures rondes.
            val lay = measurer.measure("${shown.rawTime.hour} h", TextStyle(color = if (t.light) Color.White else Color(0xFF08141F), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold), maxLines = 1, softWrap = false)
            val pw = lay.size.width + 14.dp.toPx()
            val pillX = selX.coerceIn(pw / 2, w - pw / 2)
            val labels = ArrayList<StripLabel>()
            day.sun?.let { sun ->
                for (sunTime in listOf(sun.sunrise, sun.sunset)) {
                    val text = measurer.measure(
                        "${sunTime.hour} h ${sunTime.minute.toString().padStart(2, '0')}", TextStyle(color = if (t.light) Color(0xFF8A6200) else SUN_GOLD, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold), maxLines = 1, softWrap = false
                    )
                    val at = midFraction(day.cells, day.hours, sunTime.hour + sunTime.minute / 60.0) * w
                    labels += StripLabel(text, (at - text.size.width / 2f).coerceIn(0f, w - text.size.width), 1)
                }
            }
            for ((i, c) in day.cells.withIndex()) {
                val hour = (c.first..c.last).map { day.hours[it].rawTime.hour }.firstOrNull { it % 3 == 0 } ?: continue
                val text = measurer.measure("$hour h", TextStyle(color = t.grey, fontSize = 10.5.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                labels += StripLabel(text, (xOf(i.toFloat()) - text.size.width / 2f).coerceIn(0f, w - text.size.width), 2)
            }
            val taken = arrayListOf(pillX - pw / 2 to pillX + pw / 2)
            val space = 3.dp.toPx()
            for (label in labels.sortedBy { it.priority }) {
                val right = label.left + label.text.size.width
                if (taken.any { (l, r) -> label.left < r + space && right > l - space }) continue
                taken += label.left to right
                drawText(label.text, topLeft = Offset(label.left, barY + barH + 13.dp.toPx() - label.text.firstBaseline))
            }
            drawRoundRect(t.ink, Offset(selX - cellW / 2 + gap / 2, barY), Size(cellW - gap, barH), round, style = Stroke(1.6.dp.toPx()))
            drawCircle(if (t.light) t.ink else Color(0xFF0B1820), 5.6f * dp, Offset(curX, curY)); drawCircle(Color.White, 3.8f * dp, Offset(curX, curY))
            // Le curseur est sur l'heure en cours : « Now » sous son point, la hauteur reste au-dessus. Courbe tout en haut : la
            // hauteur passe sous le point, et « Now » descend d'une ligne.
            val below = curY < top + 14 * dp
            // Au bord de la journée, la hauteur reste entière dans l'écran.
            val height = day.hours[shownAt].approxMark() + formatDecimal(day.hours[shownAt].shownHeight, 1, ',')
            val half = measurer.measure(height, style(12.5f, f = FontWeight.ExtraBold), maxLines = 1, softWrap = false).size.width / 2f
            put(height, curX.coerceIn(half + 2 * dp, w - half - 2 * dp), if (below) curY + 16.5f * dp else curY - 8 * dp, style(12.5f, f = FontWeight.ExtraBold))
            if (live) putNow(style(11f, if (t.light) t.blue else NOW_COLOR, FontWeight.ExtraBold), listOf(Offset(curX, curY + (if (below) 30 else 17) * dp)))
            // Pas l'heure en cours : « Now » au-dessus de son point, sinon dessous ; au bord, où sont les chiffres de la journée, à côté.
            nowMark?.let { (x, y, c) ->
                val side = if (x > size.width / 2) -46 * dp else 46 * dp
                putNow(style(11f, c, FontWeight.ExtraBold), listOf(Offset(x, y - 8 * dp), Offset(x, y + 16 * dp), Offset(x + side, y - 8 * dp), Offset(x + side, y + 16 * dp)))
            }
            drawRoundRect(t.blue, Offset(pillX - pw / 2, barY + barH + 2.dp.toPx()), Size(pw, lay.size.height.toFloat()), CornerRadius(6.dp.toPx()))
            drawText(lay, topLeft = Offset(pillX - pw / 2 + 7.dp.toPx(), barY + barH + 2.dp.toPx()))
        }
        // Les changements de temps, sur les mêmes cases.
        Box(modifier = Modifier.fillMaxWidth().height(total)) {
            for ((at, icon) in day.marks) {
                val x = cw * (at + 0.5f)
                val s = if (icon == "🌙") 12.dp else 16.dp
                WeatherIcon(icon, s, Modifier.offset(x = x - s / 2, y = curves + (17.dp - s) / 2))
            }
        }
    }
}
