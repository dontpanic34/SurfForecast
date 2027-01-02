package com.surfcast.surfforecast

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Encart d'astuces affiché en tête du journal la première fois qu'on l'ouvre. */
@Composable
fun JournalTipsCard(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Comment ça marche", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            val tip = TextStyle12
            Text("1. Règle l'heure de début et la durée avec les chevrons (ou en glissant sur le chiffre).", style = tip)
            Text("2. Choisis ta planche (« + » pour en ajouter une).", style = tip)
            Text("3. L'appli te dit ce qui était prévu sur ton créneau : touche la couleur de ce que tu as vécu.", style = tip)
            Text("4. Avec tes sessions Très bon ou Parfait, l'appli te signale les prévisions qui leur ressemblent.", style = tip)
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Compris") }
        }
    }
}

private val TextStyle12 @Composable get() = MaterialTheme.typography.bodySmall.copy(
    fontSize = 12.sp,
    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
)
