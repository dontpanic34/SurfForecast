package com.surfcast.surfforecast

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch

/**
 * « Ajouter mon pic » (maquette `docs/maquettes/mes-pics-v2.html`) : la position du téléphone ou un point GPS (coordonnées ou lien
 * Google Maps), un nom, et c'est enregistré sur le téléphone. L'écran montre ce que le calcul SWAN donne à cet endroit par rapport au
 * spot voisin, dont le pic prend la houle du large, le vent et la marée.
 */
@Composable
fun AddPeakDialog(
    platform: SatellitePlatform,
    freeFavorite: Boolean,
    onSave: (MyPeak, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val canLocate = platform.locate != null
    var useGps by remember { mutableStateOf(!canLocate) }
    var coordsText by remember { mutableStateOf("") }
    var position by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var favorite by remember { mutableStateOf(freeFavorite) }

    fun readCoords() {
        message = null
        val direct = SatelliteModel.parseCoordinates(coordsText)
        val resolve = platform.resolveLink
        when {
            direct != null -> position = direct
            coordsText.contains("http") && resolve != null -> {
                busy = true
                scope.launch {
                    val c = resolve(coordsText)
                    busy = false
                    if (c == null) message = tr("Ce lien ne donne pas de coordonnées. Dans Google Maps : appui long sur la carte, puis copie les deux nombres.")
                    else position = c
                }
            }
            coordsText.contains("http") -> message = tr("Ce lien court ne se lit que dans l'appli Android. Colle plutôt les deux nombres (appui long sur la carte dans Google Maps).")
            else -> message = tr("Coordonnées illisibles. Exemple : 45.31, -1.16, ou un lien Google Maps.")
        }
    }

    val cleanName = MyPeaks.cleanName(name)
    val catalogueName = cleanName.isNotEmpty() && SurfDatabase.getAllSpots().any { it.name.equals(cleanName, ignoreCase = true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)), color = colors.background) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Ajouter mon pic"), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = colors.onBackground, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(SurfIcons.Close, contentDescription = tr("Fermer"), tint = colors.onSurfaceVariant)
                    }
                }
                if (canLocate) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SourceChip(tr("Ma position"), !useGps, Modifier.weight(1f)) { useGps = false; message = null }
                        SourceChip(tr("Point GPS"), useGps, Modifier.weight(1f)) { useGps = true; message = null }
                    }
                }
                if (useGps) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = coordsText, onValueChange = { coordsText = it }, singleLine = true, modifier = Modifier.weight(1f),
                            label = { Text(tr("Coordonnées ou lien Google Maps"), fontSize = 12.sp) },
                            placeholder = { Text("45.3255, -1.1615", fontSize = 13.sp) }
                        )
                        Button(onClick = { readCoords() }, enabled = coordsText.isNotBlank() && !busy) { Text(tr("Lire")) }
                    }
                } else {
                    Button(
                        onClick = {
                            message = null; busy = true
                            platform.locate?.invoke { pos, msg -> busy = false; if (pos != null) position = pos else message = msg }
                        },
                        enabled = !busy, modifier = Modifier.fillMaxWidth()
                    ) { Text(if (busy) tr("Recherche de la position…") else tr("Prendre ma position")) }
                }
                message?.let { Text(it, fontSize = 12.5.sp, color = Color(0xFFC25E00)) }

                position?.let { (lat, lon) ->
                    val info = remember(lat, lon) { MyPeaks.info(lat, lon) }
                    Text(
                        tr("Position") + " : " + formatDecimal(lat, 4).replace('.', ',') + " ; " + formatDecimal(lon, 4).replace('.', ','),
                        fontSize = 12.5.sp, color = colors.onSurfaceVariant
                    )
                    if (info.computed) {
                        val west = MyPeaks.formatFactor(MyPeaks.factor(info, 290.0, 12.0, 1.5))
                        val north = MyPeaks.formatFactor(MyPeaks.factor(info, 310.0, 12.0, 1.5))
                        InfoBox(
                            Color(0xFF1E9E8A), "✓", tr("Calculé ici"),
                            tr("Par rapport à") + " " + info.reference.name + " : " + west + " " + tr("par houle d'ouest-nord-ouest") + ", " +
                                north + " " + tr("par houle de nord-ouest") + ". " + tr("Houle du large, vent et marée : ceux de") + " " + info.reference.name + "."
                        )
                    } else {
                        InfoBox(
                            Color(0xFFC25E00), "!", tr("Hors de la zone calculée"),
                            tr("Le calcul au bord existe pour la côte aquitaine. Ici, ton pic prend la prévision de") + " " + info.reference.name + "."
                        )
                    }
                }

                OutlinedTextField(
                    value = name, onValueChange = { name = it.take(40) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Nom"), fontSize = 12.sp) }, placeholder = { Text(tr("Le virage de l'impasse"), fontSize = 13.sp) },
                    isError = catalogueName
                )
                if (catalogueName) Text(tr("Ce nom est déjà celui d'un spot : choisis-en un autre."), fontSize = 12.sp, color = Color(0xFFC25E00))

                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.surfaceVariant)
                        .clickable(enabled = freeFavorite) { favorite = !favorite }.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("Mettre en favori"), fontSize = 14.sp, color = colors.onBackground)
                        if (!freeFavorite) Text(tr("Les 5 places sont prises : retire un favori pour le mettre en haut."), fontSize = 11.5.sp, color = colors.onSurfaceVariant)
                    }
                    Switch(checked = favorite && freeFavorite, onCheckedChange = { favorite = it }, enabled = freeFavorite)
                }
                InfoBox(colors.onSurfaceVariant, "•", tr("Gardé sur ce téléphone"), tr("Le nom et la position ne partent nulle part : la prévision demandée est celle du spot voisin."))

                Button(
                    onClick = { position?.let { (lat, lon) -> onSave(MyPeak(cleanName, lat, lon), favorite && freeFavorite) } },
                    enabled = position != null && cleanName.isNotEmpty() && !catalogueName,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(tr("Enregistrer")) }
            }
        }
    }
}

@Composable
private fun SourceChip(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        modifier = modifier.clip(RoundedCornerShape(50)).background(if (selected) colors.primary else colors.surfaceVariant)
            .clickable(onClick = onClick).padding(vertical = 9.dp)
    )
}

@Composable
private fun InfoBox(tint: Color, sign: String, title: String, text: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.surfaceVariant).padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(50)).background(tint), contentAlignment = Alignment.Center) {
            Text(sign, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Column {
            Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = colors.onBackground)
            Text(text, fontSize = 12.5.sp, color = colors.onSurfaceVariant)
        }
    }
}
