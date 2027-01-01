package com.surfcast.surfforecast

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt

/**
 * Affichage Simple : le bandeau de la semaine, en haut, à la place des onglets Journée / Semaine (maquette jours-courbe.html).
 * En fond, le ciel de chaque jour (même dessin que la journée) ; en haut, le vent du jour (flèche et force, dans sa couleur) ;
 * une seule ligne lisse pour la tendance de la houle (couleur fondue d'une note à l'autre) ; en bas, le jour et sa houle maxi.
 * Le jour choisi est éclairé et glisse quand on change ; toucher un jour le choisit.
 */
@Composable
internal fun SimpleWeekStrip(
    selectedDate: LocalDate,
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>,
    dailySunInfo: Map<LocalDate, DailySunInfo>,
    idealSwellDirection: Int?,
    surferLevel: String,
    windUnit: String,
    isDark: Boolean,
    onSelectDate: (LocalDate) -> Unit
) {
    val dates = groupedByDate.keys.sorted().take(7)
    if (dates.size < 2) return
    class Day(val date: LocalDate, val wave: Double, val band: ScoreBand?, val wind: HourlyUiModel?)
    val days = dates.map { d ->
        val hours = daylightHoursFor(d, groupedByDate, dailySunInfo).ifEmpty { groupedByDate[d].orEmpty() }
        val scoring = hoursWithWindMemory(d, groupedByDate).associateBy { it.rawTime }
        val best = hours.map { conditionBand(calculateSlotRating(scoring[it.rawTime] ?: it, idealSwellDirection, surferLevel, displayedWind = it)) }
            .minByOrNull { BAND_RANK.indexOf(it).let { i -> if (i < 0) 99 else i } }
        // Le vent du jour : celui du milieu de la journée.
        val mid = hours.getOrNull(hours.size / 2)
        Day(d, hours.maxOfOrNull { it.shownHeight } ?: 0.0, best, mid)
    }
    val n = days.size
    val selIndex = dates.indexOf(selectedDate).coerceAtLeast(0)
    val slide by animateFloatAsState(selIndex.toFloat(), tween(350), label = "jour")
    val heightDp = when (SkyGraphSettings.simpleWeekSize) { 1 -> 54; 3 -> 96; else -> 72 }
    val density = LocalDensity.current
    val labelH = 15
    val windH = 15
    val maxWave = (days.maxOf { it.wave } * 1.1).coerceAtLeast(1.0)

    Box(
        // Collée en haut de la carte de la journée : la carte arrondit ses coins.
        modifier = Modifier.fillMaxWidth().height(heightDp.dp).background(Color(0xFF16222F))
            .pointerInput(dates) {
                detectTapGestures { p -> dates.getOrNull((p.x / size.width * n).toInt().coerceIn(0, n - 1))?.let(onSelectDate) }
            }
    ) {
        // Le ciel de la semaine, avec les mêmes images que la journée.
        val skyBottom = with(density) { (heightDp - labelH).dp.toPx() }
        SkyCanvas(modifier = Modifier.fillMaxWidth().height((heightDp - labelH).dp), isDark = isDark) { size ->
            weekSkyScene(size, density.density, dates, groupedByDate, dailySunInfo)?.let { sc ->
                SkyScene(
                    left = 0f, right = size.width, top = 0f, bottom = skyBottom, cover = sc.cover, rain = sc.rain, snow = sc.snow,
                    suns = sc.suns.map { SunSpot(it.x, 16f * density.density, 2f * density.density) },
                    animate = sc.animate, skyHeight = skyBottom
                )
            }
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val dw = size.width / n
            // Le jour choisi, éclairé ; il glisse quand on change de jour.
            // Bien visible : un fond clair et un contour blanc.
            drawRoundRect(Color.White.copy(alpha = 0.22f), Offset(slide * dw, 0f), Size(dw, size.height), CornerRadius(8.dp.toPx()))
            drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(slide * dw + 1.dp.toPx(), 1.dp.toPx()), Size(dw - 2.dp.toPx(), size.height - 2.dp.toPx()),
                CornerRadius(8.dp.toPx()), style = Stroke(1.6.dp.toPx()))
            val top = windH.dp.toPx() + 2.dp.toPx()
            val base = size.height - labelH.dp.toPx()
            fun y(v: Double) = base - ((v / maxWave).toFloat() * (base - top))
            // Une seule courbe lisse qui passe par la houle de chaque jour (au milieu du jour), prolongée aux deux bords.
            val px = FloatArray(n + 2) { i -> (i - 0.5f) * dw }
            val py = FloatArray(n + 2) { i -> y(days[(i - 1).coerceIn(0, n - 1)].wave) }
            val line = Path()
            val steps = 14
            for (i in 0 until n + 1) {
                val p0 = maxOf(0, i - 1); val p3 = minOf(n + 1, i + 2)
                for (k in 0..steps) {
                    if (i > 0 && k == 0) continue
                    val t = k / steps.toFloat(); val t2 = t * t; val t3 = t2 * t
                    fun cr(a: Float, b: Float, c: Float, d: Float) = 0.5f * (2 * b + (-a + c) * t + (2 * a - 5 * b + 4 * c - d) * t2 + (-a + 3 * b - 3 * c + d) * t3)
                    val xx = cr(px[p0], px[i], px[i + 1], px[p3])
                    val yy = cr(py[p0], py[i], py[i + 1], py[p3]).coerceIn(top, base)
                    if (i == 0 && k == 0) line.moveTo(xx, yy) else line.lineTo(xx, yy)
                }
            }
            val fill = Path().apply { addPath(line); lineTo(size.width + dw, base); lineTo(-dw, base); close() }
            drawPath(fill, Brush.verticalGradient(listOf(Color(0xBF2A8C97), Color(0xE60D3A47)), startY = top, endY = base))
            val cols = days.map { it.band?.color() ?: Color.Gray }
            val stops = cols.mapIndexed { i, c -> ((i + 0.5f) / n) to c }.toTypedArray()
            drawPath(line, Brush.horizontalGradient(*stops, startX = 0f, endX = size.width),
                style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            for (i in 1 until n) drawLine(Color.White.copy(alpha = 0.10f), Offset(i * dw, top), Offset(i * dw, base), 1f)
        }
        // Le vent du jour en haut, et le jour avec sa houle maxi en bas.
        Row(modifier = Modifier.fillMaxSize()) {
            days.forEachIndexed { i, d ->
                val on = i == selIndex
                Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    d.wind?.let { w ->
                        val wc = windFeelColor(w, idealSwellDirection, surferLevel)
                        val wt = SurfUnitsHelper.windTextColor(wc, isDark)
                        Row(modifier = Modifier.height(windH.dp).padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            // La flèche garde la couleur du vent ; le chiffre en blanc avec une ombre nette (le rouge sur les nuages se lisait mal).
                            NavArrow(wc, (SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(w.windDirectionStr)) + 180f) % 360f, 10.dp)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(SurfUnitsHelper.formatWindValue(windFeelKmh(w), windUnit), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1,
                                style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color(0xF00B1624), Offset(0f, 1f), 2.5f)))
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(buildAnnotatedString {
                        append(tr(dayShort(d.date.dayOfWeek)) + " ")
                        withStyle(SpanStyle(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = if (on) 0.95f else 0.62f))) {
                            append(formatDecimal(d.wave, 1).replace('.', ','))
                        }
                    }, fontSize = 10.5.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Bold,
                        color = Color.White.copy(alpha = if (on) 1f else 0.78f), maxLines = 1,
                        modifier = Modifier.height(labelH.dp))
                }
            }
        }
    }
}

// Du meilleur au moins bon, pour la couleur du jour.
private val BAND_RANK = listOf(
    ScoreBand.EXCELLENT, ScoreBand.VERY_GOOD, ScoreBand.GOOD, ScoreBand.CHALLENGING, ScoreBand.FAIR,
    ScoreBand.TOO_BIG, ScoreBand.TOO_SMALL, ScoreBand.POOR, ScoreBand.TOO_WINDY, ScoreBand.AVOID
)

private fun dayShort(d: DayOfWeek): String = when (d) {
    DayOfWeek.MONDAY -> "Lun"; DayOfWeek.TUESDAY -> "Mar"; DayOfWeek.WEDNESDAY -> "Mer"; DayOfWeek.THURSDAY -> "Jeu"
    DayOfWeek.FRIDAY -> "Ven"; DayOfWeek.SATURDAY -> "Sam"; else -> "Dim"
}
