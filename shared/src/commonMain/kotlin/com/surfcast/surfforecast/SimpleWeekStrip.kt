package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

/**
 * Affichage Simple : les 7 jours sous la marée (maquette simple-onglets.html). Pour chaque jour, une petite cheminée :
 * sa hauteur montre la plus grosse houle de la journée, sa couleur la meilleure note de la journée (houle, vent, etc.).
 * Le jour choisi est encadré ; toucher un jour le choisit.
 */
@Composable
internal fun SimpleWeekStrip(
    selectedDate: LocalDate,
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>,
    dailySunInfo: Map<LocalDate, DailySunInfo>,
    idealSwellDirection: Int?,
    surferLevel: String,
    onSelectDate: (LocalDate) -> Unit
) {
    val dates = groupedByDate.keys.sorted().take(7)
    if (dates.size < 2) return
    val days = dates.map { d ->
        val hours = daylightHoursFor(d, groupedByDate, dailySunInfo).ifEmpty { groupedByDate[d].orEmpty() }
        val scoring = hoursWithWindMemory(d, groupedByDate).associateBy { it.rawTime }
        val best = hours.map { conditionBand(calculateSlotRating(scoring[it.rawTime] ?: it, idealSwellDirection, surferLevel, displayedWind = it)) }
            .maxByOrNull { BAND_RANK.indexOf(it).let { i -> if (i < 0) -1 else BAND_RANK.size - i } }
        Triple(d, hours.maxOfOrNull { it.waveHeight } ?: 0.0, best)
    }
    val maxWave = days.maxOf { it.second }.coerceAtLeast(1.0)
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp)) {
        days.forEach { (d, wave, band) ->
            val on = d == selectedDate
            val col = band?.color() ?: Color.Gray
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                    .background(if (on) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelectDate(d) }.padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(tr(dayShort(d.dayOfWeek)), fontSize = 11.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Bold,
                    color = Color.White.copy(alpha = if (on) 1f else 0.7f), maxLines = 1)
                Canvas(modifier = Modifier.width(14.dp).height(20.dp)) {
                    val h = (size.height * (wave / maxWave).toFloat()).coerceIn(3.dp.toPx(), size.height)
                    drawRoundRect(col, Offset(0f, size.height - h), Size(size.width, h), CornerRadius(3.dp.toPx()))
                }
                Text(formatDecimal(wave, 1).replace('.', ','), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = if (on) 0.95f else 0.65f), maxLines = 1)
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
