package com.surfcast.surfforecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** « Modèles partagés » : ce que dit chaque modèle pour l'heure choisie (lecture seule ; le choix des modèles est dans Réglages). */
@Composable
fun ModelVoicesDialog(hour: HourlyUiModel, windUnit: String, onOpenSettings: (() -> Unit)? = null, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val unit = SurfUnitsHelper.getWindUnitSymbol(windUnit)
    @Composable
    fun Line(label: String, value: String) {
        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 14.sp, color = colors.onSurface)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer") } },
        title = { Text("Modèles à ${hour.rawTime.hour} h", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (hour.waveVoices.isNotEmpty()) {
                    Text("Houle", fontSize = 12.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                    hour.waveVoices.forEach { v ->
                        val per = if (v.period > 0.0) " · ${v.period.roundToInt()} s" else ""
                        val dir = if (!v.direction.isNaN()) " · ${SurfUnitsHelper.formatCardinalFr(getCardinalDirection(v.direction.toDouble()))}" else ""
                        Line(v.label, "${formatDecimal(v.value, 1).replace('.', ',')} m$per$dir")
                    }
                }
                if (hour.windVoiceList.isNotEmpty()) {
                    Text("Vent", fontSize = 12.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    hour.windVoiceList.forEach { v ->
                        val dir = if (!v.direction.isNaN()) " ${SurfUnitsHelper.formatCardinalFr(getCardinalDirection(v.direction.toDouble()))}" else ""
                        Line(v.label, "${SurfUnitsHelper.formatWindValue(v.value, windUnit)} $unit$dir")
                    }
                }
                val link = onOpenSettings != null
                Text(
                    "Pour changer de modèle : Réglages.", fontSize = 13.sp,
                    color = if (link) colors.primary else colors.onSurfaceVariant,
                    textDecoration = if (link) androidx.compose.ui.text.style.TextDecoration.Underline else null,
                    modifier = Modifier.padding(top = 10.dp).let { m -> if (onOpenSettings != null) m.clickable { onDismiss(); onOpenSettings() } else m }
                )
            }
        }
    )
}

/** Petite icône « Modèles » de la barre du bas : trois barres de longueurs différentes, comme des modèles qui ne disent pas tout à fait la même chose. */
@Composable
fun ModelsIcon(color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width; val h = size.height; val sw = h * 0.13f
        listOf(0.25f to 0.78f, 0.5f to 0.55f, 0.75f to 0.92f).forEach { (y, len) ->
            drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.08f, h * y), androidx.compose.ui.geometry.Offset(w * (0.08f + 0.84f * len), h * y), sw, androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

/**
 * « Modèles » : ce que dit chaque modèle (houle, vent) à l'heure choisie. On choisit le jour en haut, et l'heure en bas avec la
 * même bande que le « Déroulé de la journée » (on touche ou on glisse) : les chiffres suivent. Ouverte par le bouton « Modèles »
 * de la barre du bas, ou par « Modèles partagés › » du déroulé.
 */
@Composable
fun ModelsExplorerDialog(
    groupedByDate: Map<kotlinx.datetime.LocalDate, List<HourlyUiModel>>,
    dailySunInfo: Map<kotlinx.datetime.LocalDate, DailySunInfo>,
    dailyTides: Map<kotlinx.datetime.LocalDate, DailyTideInfo>,
    windUnit: String,
    idealSwellDirection: Int?,
    surferLevel: String,
    initialHour: HourlyUiModel?,
    onOpenSettings: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val today = nowLocalDateTime().date
    val dates = groupedByDate.keys.filter { it >= today }.sorted().ifEmpty { groupedByDate.keys.sorted() }
    if (dates.isEmpty()) { onDismiss(); return }
    var date by remember { mutableStateOf(initialHour?.rawTime?.date?.takeIf { it in dates } ?: dates.first()) }
    var hour by remember { mutableStateOf(initialHour) }
    val dayHours = (groupedByDate[date] ?: emptyList()).sortedBy { it.rawTime }
    // L'heure gardée quand on change de jour : la même heure, ou la plus proche.
    val shown = hour?.let { h -> dayHours.firstOrNull { it.rawTime == h.rawTime } ?: dayHours.minByOrNull { kotlin.math.abs(it.rawTime.hour - h.rawTime.hour) } }
        ?: dayHours.minByOrNull { kotlin.math.abs(it.rawTime.hour - nowLocalDateTime().hour) }
    val unit = SurfUnitsHelper.getWindUnitSymbol(windUnit)

    @Composable
    fun Header(label: String, spread: String?) {
        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
            if (spread != null) Text(spread, fontSize = 12.sp, color = colors.onSurfaceVariant)
        }
    }
    @Composable
    fun Line(label: String, value: String) {
        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 14.sp, color = colors.onSurface)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
        }
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null, onClick = onDismiss
        )) {
            // Remontée en haut de l'écran : la bande des heures, en bas de la fenêtre, reste à portée de pouce.
            androidx.compose.material3.Surface(
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter).padding(top = 16.dp).fillMaxWidth(0.95f)
                    .heightIn(max = 760.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                    .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {},
                color = colors.surface
            ) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            tr("Modèles") + (shown?.let { " · " + it.rawTime.hour + " h" } ?: ""),
                            fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = colors.onSurface
                        )
                        Text("✕", fontSize = 18.sp, color = colors.onSurfaceVariant, modifier = Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).clickable(onClick = onDismiss).padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                    // Les jours : nom court et numéro, en pastilles.
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dates.forEach { d ->
                            val on = d == date
                            Column(
                                Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                                    .background(if (on) colors.primary else colors.surfaceVariant)
                                    .clickable { date = d }.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                            ) {
                                Text(if (d == today) tr("Auj.") else frenchShortDayName(d), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                    color = if (on) colors.onPrimary.copy(alpha = 0.85f) else colors.onSurfaceVariant)
                                Text(d.day.toString(), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = if (on) colors.onPrimary else colors.onSurface)
                            }
                        }
                    }
                    if (shown == null) {
                        Text(tr("Pas de prévision pour ce jour."), fontSize = 13.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        val waves = shown.waveVoices
                        Header(tr(if (shown.shoreHeight != null) "Au bord" else "Houle"), waves.takeIf { it.size >= 2 }?.let { v -> tr("écart") + " " + formatDecimal(v.maxOf { it.shown } - v.minOf { it.shown }, 1).replace('.', ',') + " m" })
                        if (waves.isEmpty()) Line(tr("Prévision"), formatDecimal(shown.shownHeight, 1).replace('.', ',') + " m")
                        // Les cinq modèles toujours dans le même ordre ; un modèle sans donnée à cette heure (EWAM au-delà de 3 jours et demi) : « — ».
                        val order = listOf("MF-WAM", "ECMWF", "GFS", "EWAM", "GWAM")
                        if (waves.isNotEmpty()) order.forEach { name ->
                            val v = waves.firstOrNull { it.label == name }
                            if (v == null) Line(name, "—") else {
                                val per = if (v.period > 0.0) " · ${v.period.roundToInt()} s" else ""
                                val dir = if (!v.direction.isNaN()) " · ${SurfUnitsHelper.formatCardinalFr(getCardinalDirection(v.direction.toDouble()))}" else ""
                                Line(name, "${formatDecimal(v.shown, 1).replace('.', ',')} m$per$dir")
                            }
                        }
                        val winds = shown.windVoiceList
                        Header(tr("Vent"), winds.takeIf { it.size >= 2 }?.let { v ->
                            tr("écart") + " " + SurfUnitsHelper.formatWindValue(v.maxOf { it.value } - v.minOf { it.value }, windUnit) + " " + unit
                        })
                        winds.forEach { v ->
                            val dir = if (!v.direction.isNaN()) " ${SurfUnitsHelper.formatCardinalFr(getCardinalDirection(v.direction.toDouble()))}" else ""
                            Line(v.label, "${SurfUnitsHelper.formatWindValue(v.value, windUnit)} $unit$dir")
                        }
                    }
                    // La bande du déroulé : on touche ou on glisse pour changer d'heure.
                    Spacer(Modifier.height(10.dp))
                    DayTimelineStrip(
                        selectedDate = date, groupedByDate = groupedByDate, dailySunInfo = dailySunInfo, dailyTides = dailyTides,
                        windUnit = windUnit, idealSwellDirection = idealSwellDirection, surferLevel = surferLevel,
                        selectedHour = shown, onHourSelected = { hour = it }
                    )
                    // La barre d'ensoleillement d'« Actuellement » (même dessin, même geste) : on touche ou on glisse pour changer d'heure.
                    if (shown != null && dayHours.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        TimeRuler(hours = dayHours, sun = dailySunInfo[date], selected = shown, onHourSelected = { hour = it })
                    }
                    if (onOpenSettings != null) {
                        Text(
                            tr("Pour changer de modèle : Réglages."), fontSize = 13.sp, color = colors.primary,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                            modifier = Modifier.padding(top = 10.dp).clickable { onDismiss(); onOpenSettings() }
                        )
                    }
                }
            }
        }
    }
}
