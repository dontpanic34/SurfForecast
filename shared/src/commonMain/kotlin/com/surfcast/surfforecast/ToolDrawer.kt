package com.surfcast.surfforecast

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Le retour d'Android referme ce qui est ouvert par-dessus la page ; sur le web, rien à faire. */
@Composable
internal expect fun PlatformBack(enabled: Boolean, onBack: () -> Unit)

/** La marge à droite de la webcam : la languette s'y loge. */
internal const val TOOL_TAB_ROOM = 9

/**
 * Réglages, Où surfer, Carnet et Thème, dans un encart qui glisse depuis le bord droit (vue Nouveau). Une languette au
 * bord de l'écran l'ouvre ; toucher ailleurs le referme. [top] : le haut de la webcam, le même avec ou sans webcam.
 * [dot] : le point orange de « Où surfer ».
 */
@Composable
internal fun ToolDrawer(
    top: Dp, dot: Boolean,
    onSettings: () -> Unit, onWhere: () -> Unit, onJournal: () -> Unit, onTheme: () -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val p by animateFloatAsState(if (open) 1f else 0f, tween(220))
    val density = LocalDensity.current
    var width by remember { mutableStateOf(with(density) { 158.dp.roundToPx() }) }
    PlatformBack(open) { open = false }
    // Les couleurs des encarts de la vue : sombres, ou la « Brume marine » en thème clair.
    val t = sceneTones()
    val ink = t.ink
    val edge = if (t.light) t.border else Color(0x884FB8CC)
    val rule = if (t.light) t.border else Color(0xFF2A5566)
    Box(modifier = Modifier.fillMaxSize()) {
        if (open) Box(modifier = Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { open = false } })
        val shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
        // Fermé, l'encart n'existe pas : rien d'invisible ne prend les touchers ni le lecteur d'écran.
        if (p > 0f) Column(
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(((1f - p) * width).roundToInt(), top.roundToPx()) }
                .onSizeChanged { width = it.width }
                .shadow(8.dp, shape).clip(shape)
                .background(Brush.verticalGradient(if (t.light) listOf(t.card, t.card) else listOf(Color(0xF70A2A3A), Color(0xFA0A1C2A))))
                .border(1.dp, edge, shape)
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(5.dp).width(IntrinsicSize.Max).widthIn(min = 148.dp)
        ) {
            @Composable fun line(label: String, first: Boolean, onClick: () -> Unit, icon: @Composable () -> Unit) {
                if (!first) Box(Modifier.fillMaxWidth().height(1.dp).background(rule))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).clickable { open = false; onClick() }
                        .padding(horizontal = 10.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    icon()
                    Text(label, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, softWrap = false)
                }
            }
            line(tr("Réglages"), true, onSettings) { SettingsIcon(SettingsIcons.Gear, ink, 22.dp) }
            line(tr("Où surfer"), false, onWhere) {
                Box {
                    SettingsIcon(SettingsIcons.Where, ink, 22.dp)
                    if (dot) Box(Modifier.size(7.dp).clip(CircleShape).background(DOT))
                }
            }
            line(tr("Carnet"), false, onJournal) { SettingsIcon(SettingsIcons.Journal, ink, 22.dp) }
            line(tr("Thème"), false, onTheme) { SettingsIcon(SettingsIcons.Theme, ink, 22.dp) }
        }
        // La languette : 14 de large à l'œil, 44 sous le doigt.
        val label = tr("Réglages, où surfer, carnet, thème")
        Box(
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-(p * width).roundToInt(), (top + 12.dp).roundToPx()) }
                .hintAnchor(PageHints.OUTILS)
                .size(width = 32.dp, height = 52.dp)
                .clickable(interactionSource = null, indication = null) { open = !open }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.CenterEnd
        ) {
            val tab = RoundedCornerShape(topStart = 11.dp, bottomStart = 11.dp)
            Box(
                modifier = Modifier.size(width = 14.dp, height = 52.dp).shadow(4.dp, tab).clip(tab)
                    .background(if (t.light) t.card else Color(0xFF123447)).border(1.dp, if (t.light) t.blue else Color(0xFF4FB8CC), tab),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(width = 7.dp, height = 12.dp)) {
                    val (tip, base) = if (open) size.width to 0f else 0f to size.width
                    val arrow = Path().apply { moveTo(base, 0f); lineTo(tip, size.height / 2f); lineTo(base, size.height) }
                    drawPath(arrow, ink, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            if (dot && !open) Box(Modifier.align(Alignment.TopEnd).offset(x = (-11).dp, y = (-2).dp).size(8.dp).clip(CircleShape).background(DOT))
        }
    }
}

private val DOT = Color(0xFFF29A1A)
