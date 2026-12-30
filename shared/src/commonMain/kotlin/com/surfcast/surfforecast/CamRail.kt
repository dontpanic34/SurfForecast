package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
    Column(
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).background(SCENE_CARD).padding(vertical = 2.dp),
        verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        @Composable fun button(label: String, modifier: Modifier, onClick: () -> Unit, icon: @Composable () -> Unit) =
            Column(modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                icon()
                Text(label, fontSize = 8.5.sp, lineHeight = 11.sp, fontWeight = FontWeight.SemiBold, color = ink, maxLines = 1, softWrap = false)
            }
        button(tr("Réglages"), if (coachTargets != null) Modifier.coachTarget("settings", coachTargets) else Modifier, onSettings) {
            Icon(SurfIcons.Settings, contentDescription = tr("Réglages"), tint = ink, modifier = Modifier.size(19.dp))
        }
        button(tr("Où surfer"), Modifier, onWhere) {
            Box {
                Canvas(modifier = Modifier.size(19.dp)) {
                    val s = size.width / 24f
                    val wave = Path().apply {
                        moveTo(2f * s, 18f * s)
                        cubicTo(4f * s, 11f * s, 9f * s, 6f * s, 15f * s, 6f * s)
                        cubicTo(19f * s, 6f * s, 21f * s, 8f * s, 21f * s, 11f * s)
                        cubicTo(19f * s, 9.5f * s, 16f * s, 9.5f * s, 15f * s, 11.5f * s)
                        cubicTo(14f * s, 14f * s, 15f * s, 16f * s, 18f * s, 16f * s)
                        cubicTo(14f * s, 20f * s, 7f * s, 20f * s, 2f * s, 18f * s)
                        close()
                    }
                    drawPath(wave, ink, style = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                if (dot) Box(modifier = Modifier.align(Alignment.TopEnd).size(7.dp).clip(CircleShape).background(Color(0xFFF29A1A)))
            }
        }
        button(tr("Carnet"), if (coachTargets != null) Modifier.coachTarget("add", coachTargets) else Modifier, onJournal) {
            JournalIcon(color = ink, modifier = Modifier.size(17.dp))
        }
        button(tr("Thème"), Modifier, { onTheme(dark) }) {
            ThemeToggleIcon(isDarkActive = !dark, backgroundColor = SCENE_CARD, iconColor = ink, modifier = Modifier.size(19.dp))
        }
    }
}
