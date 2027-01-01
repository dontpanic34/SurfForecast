package com.surfcast.surfforecast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.surfcast.surfforecast.ui.theme.AppColors

/**
 * Journal des previsions (Parametres > "Voir les logs d'actualisation") : chaque
 * chargement des 2 derniers jours, avec ce qui etait annonce heure par heure (vent et
 * modele d'ou il vient, houle). Permet de comparer apres coup avec la realite.
 */
@Composable
fun ForecastHistoryScreen(
    snapshots: List<ForecastHistoryStore.Snapshot>,
    currentSpotName: String?,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    var onlyCurrentSpot by remember { mutableStateOf(currentSpotName != null) }
    var expanded by remember { mutableStateOf<ForecastHistoryStore.Snapshot?>(null) }

    val shown = if (onlyCurrentSpot && currentSpotName != null) {
        snapshots.filter { it.spotName == currentSpotName }
    } else {
        snapshots
    }

    Dialog(onDismissRequest = onBack, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Refonte.fond(), contentColor = Refonte.texte()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().systemBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp)) {
            EnTetePage(titre = tr("Historique des relevés"), onBack = onBack, onClose = onClose)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ce que l'appli annonçait, un relevé par jour et par spot (gardé 14 jours).",
                fontSize = 13.5.sp,
                color = Refonte.grise(),
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (currentSpotName != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PuceRefonte(labelSpots(currentSpotName), onlyCurrentSpot, Modifier.weight(1f)) { onlyCurrentSpot = true }
                    PuceRefonte(tr("Tous les spots"), !onlyCurrentSpot, Modifier.weight(1f)) { onlyCurrentSpot = false }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (shown.isEmpty()) {
                Text(
                    text = "Rien d'enregistré pour l'instant : le journal se remplit à chaque actualisation.",
                    fontSize = 13.sp,
                    color = Refonte.grise(),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 16.dp)
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shown) { snap ->
                    val isOpen = expanded == snap
                    val missing = snap.hours.count { it.windSource == WIND_SOURCE_MISSING }
                    CarteRefonte {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = if (isOpen) null else snap }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${snap.spotName} · ${frenchShortDayName(snap.loadedAt.date)} ${snap.loadedAt.date.day} ${frenchShortMonthName(snap.loadedAt.date)} à ${snap.loadedAt.formatHHmm()}",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Refonte.texte(),
                                modifier = Modifier.weight(1f)
                            )
                            SettingsIcon(if (isOpen) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, Refonte.grise(), 18.dp)
                        }
                        Text(text = snap.models, fontSize = 12.5.sp, color = Refonte.grise())
                        if (missing > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SettingsIcon(SettingsIcons.Alert, AppColors.WindHigh, 15.dp)
                                Text(
                                    text = "Vent manquant sur $missing h",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.WindHigh,
                                    modifier = Modifier.padding(start = 5.dp)
                                )
                            }
                        }
                        if (isOpen) {
                            Spacer(modifier = Modifier.height(6.dp))
                            snap.hours.groupBy { it.time.date }.forEach { (date, hours) ->
                                Text(
                                    text = "${frenchShortDayName(date)} ${date.day}".replaceFirstChar { it.uppercase() },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Refonte.accent(),
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                )
                                // Les modèles du vent : sur leur ligne, et seulement quand ils changent (cinq noms ne tiennent pas en colonne).
                                var modeles = ""
                                hours.filter { it.time.hour in 6..21 }.forEach { h ->
                                    if (h.windSource != WIND_SOURCE_MISSING && h.windSource != modeles) {
                                        modeles = h.windSource
                                        Text(modeles.replace("+", " + "), fontSize = 11.5.sp, lineHeight = 15.sp, color = Refonte.grise(), modifier = Modifier.padding(top = 3.dp))
                                    }
                                    HistoryHourRow(h)
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
        }
        }
    }
}

@Composable
private fun HistoryHourRow(h: ForecastHistoryStore.HourEntry) {
    val colors = MaterialTheme.colorScheme
    val isMissing = h.windSource == WIND_SOURCE_MISSING
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(
            text = "${h.time.hour.toString().padStart(2, '0')}h",
            fontSize = 12.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier.width(34.dp)
        )
        Text(
            text = if (isMissing) "vent : manquant" else "${h.windDir} ${h.windKmh} km/h",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isMissing) AppColors.WindHigh else colors.onSurface,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = "${formatDecimal(h.shoreHeight ?: h.waveHeight, 1)}m${if (h.shoreHeight == null) " " + tr("large") else ""} ${h.wavePeriod.toInt()}s ${h.waveDirection.toInt()}°",
            fontSize = 12.sp,
            color = colors.onSurface
        )
    }
}
