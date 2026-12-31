package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** La colonne à droite de la webcam : Réglages, Où surfer, Carnet, Thème. */
@Composable
internal fun CamRail(
    dot: Boolean, coachTargets: MutableMap<String, androidx.compose.ui.geometry.Rect>?,
    onSettings: () -> Unit, onWhere: () -> Unit, onJournal: () -> Unit, onTheme: (Boolean) -> Unit
) {
    val dark = isDarkSurfaceTheme()
    val ink = Color.White
    val shape = RoundedCornerShape(13.dp)
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Quatre touches encadrées, légèrement en relief : toute la touche se presse.
        @Composable fun ColumnScope.button(label: String, modifier: Modifier, onClick: () -> Unit, icon: @Composable () -> Unit) =
            Column(
                modifier = modifier.weight(1f).fillMaxWidth().shadow(3.dp, shape).clip(shape)
                    .background(Brush.verticalGradient(listOf(KEY_TOP, KEY_BOTTOM)))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
                    .clickable(onClick = onClick),
                verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                icon()
                Text(label, fontSize = 8.5.sp, lineHeight = 11.sp, fontWeight = FontWeight.SemiBold, color = ink, maxLines = 1, softWrap = false)
            }
        button(tr("Réglages"), if (coachTargets != null) Modifier.coachTarget("settings", coachTargets) else Modifier, onSettings) {
            Icon(SurfIcons.Settings, contentDescription = tr("Réglages"), tint = ink, modifier = Modifier.size(17.dp))
        }
        button(tr("Où surfer"), Modifier, onWhere) {
            Box {
                GlobeIcon(color = ink, modifier = Modifier.size(17.dp))
                if (dot) Box(modifier = Modifier.align(Alignment.TopEnd).size(7.dp).clip(CircleShape).background(Color(0xFFF29A1A)))
            }
        }
        button(tr("Carnet"), (if (coachTargets != null) Modifier.coachTarget("add", coachTargets) else Modifier).repere("visite_carnet"), onJournal) {
            JournalIcon(color = ink, modifier = Modifier.size(17.dp))
        }
        button(tr("Thème"), Modifier, { onTheme(dark) }) {
            ThemeToggleIcon(isDarkActive = !dark, backgroundColor = lerp(KEY_TOP, KEY_BOTTOM, 0.5f), iconColor = ink, modifier = Modifier.size(17.dp))
        }
    }
}

/** Mappemonde de « Où surfer » : le cercle, un méridien et trois parallèles (repère 24 × 24). */
@Composable
private fun GlobeIcon(color: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val line = Stroke(1.4f * s)
        drawCircle(color, radius = 10f * s, style = Stroke(1.8f * s))
        drawOval(color, topLeft = Offset(7.6f * s, 2f * s), size = Size(8.8f * s, 20f * s), style = line)
        fun parallel(y: Float, x: Float) = drawLine(color, Offset(x * s, y * s), Offset((24f - x) * s, y * s), strokeWidth = line.width)
        parallel(12f, 2f)
        parallel(6.8f, 3.6f)
        parallel(17.2f, 3.6f)
    }
}

private val KEY_TOP = Color(0xFF173343)
private val KEY_BOTTOM = Color(0xFF0E1F2A)
