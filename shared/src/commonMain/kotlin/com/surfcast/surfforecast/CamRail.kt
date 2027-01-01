package com.surfcast.surfforecast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** La colonne de boutons : à droite de la webcam, ou posée sur la scène quand il n'y a pas de webcam. */
@Composable
internal fun CamRail(
    dot: Boolean,
    onSettings: () -> Unit, onWhere: () -> Unit, onJournal: () -> Unit, onTheme: () -> Unit
) {
    val t = sceneTones()
    val ink = t.ink
    val shape = RoundedCornerShape(13.dp)
    // En colonne à côté de la webcam ; en rangée quand la place est plus large que haute (vue « Carte » sans webcam).
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val row = maxWidth > maxHeight
        @Composable fun keys(key: Modifier) {
        // Quatre touches encadrées, légèrement en relief : toute la touche se presse.
        @Composable fun button(label: String, modifier: Modifier, onClick: () -> Unit, icon: @Composable () -> Unit) =
            Column(
                modifier = modifier.shadow(3.dp, shape).clip(shape)
                    .background(Brush.verticalGradient(if (t.light) listOf(t.card, t.card) else listOf(KEY_TOP, KEY_BOTTOM)))
                    .border(1.dp, if (t.light) t.border else Color.White.copy(alpha = 0.22f), shape)
                    .clickable(onClick = onClick),
                verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                icon()
                Text(label, fontSize = 8.5.sp, lineHeight = 11.sp, fontWeight = FontWeight.SemiBold, color = ink, maxLines = 1, softWrap = false)
            }
        button(tr("Réglages"), key, onSettings) {
            SettingsIcon(SettingsIcons.Gear, ink, ICON)
        }
        button(tr("Où surfer"), key, onWhere) {
            Box {
                SettingsIcon(SettingsIcons.Where, ink, ICON + 2.dp)
                if (dot) Box(modifier = Modifier.align(Alignment.TopStart).size(7.dp).clip(CircleShape).background(Color(0xFFF29A1A)))
            }
        }
        button(tr("Carnet"), key, onJournal) {
            SettingsIcon(SettingsIcons.Journal, ink, ICON)
        }
        button(tr("Thème"), key, onTheme) {
            SettingsIcon(SettingsIcons.Theme, ink, ICON)
        }
        }
        if (row) Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(4.dp)) { keys(Modifier.weight(1f).fillMaxHeight()) }
        else Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) { keys(Modifier.weight(1f).fillMaxWidth()) }
    }
}

private val ICON = 20.dp

/** La hauteur la plus petite de la colonne : quatre touches avec leur icône et leur nom. */
internal const val RAIL_MIN_DP = 150

/** Posée sur la scène : sa largeur, sa hauteur (quatre touches de 40), et sa marge avec le bord. */
/** La rangée au-dessus de la vue « Carte », quand il n'y a pas de webcam. */
internal const val MAP_RAIL_ROW = 42
internal const val SOLO_RAIL_W = 48
internal const val SOLO_RAIL_H = 172
internal const val SOLO_RAIL_PAD = 6

private val KEY_TOP = Color(0xFF173343)
private val KEY_BOTTOM = Color(0xFF0E1F2A)
