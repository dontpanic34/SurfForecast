package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Les fonds Scène (A) et Graphique (C) de l'affichage Simple (maquette simple-onglets.html, ⚙ › Fond).
 * En attendant les images générées (docs/maquettes/textures-a-generer.md), formes simples : la surface de l'eau selon le vent
 * (lisse, ridée, hachée) et la vague de l'heure choisie, plus haute quand la houle grossit.
 */

/** L'état du plan d'eau : 0 lisse (offshore ou vent faible), 1 ridé (vent de travers), 2 haché (onshore). */
internal fun surfaceKind(hour: HourlyUiModel, beachFacing: Int?): Int {
    if (windFeelKmh(hour) < 8) return 0
    return when (windDirectionClass(hour.windDirectionStr, beachFacing)) { 0 -> 0; 1 -> 1; else -> 2 }
}

/** Les marques de la surface : rides obliques (ridé) ou petits moutons (haché), entre [top] et [bottom]. */
internal fun DrawScope.drawSurfaceMarks(kind: Int, left: Float, right: Float, top: Float, bottom: Float, alpha: Float = 1f) {
    val h = (bottom - top).coerceAtLeast(1f)
    val w = right - left
    when (kind) {
        1 -> for (i in 0 until 30) {
            val y = top + 6.dp.toPx() + ((i * 37) % h.toInt().coerceAtLeast(1)).toFloat().coerceAtMost(h - 4.dp.toPx())
            val x = left + (i * 53f * density) % w
            drawLine(Color.White.copy(alpha = 0.42f * alpha), Offset(x, y), Offset(x + 14.dp.toPx(), y - 3.dp.toPx()), 1.dp.toPx())
        }
        2 -> for (i in 0 until 40) {
            val y = top + 5.dp.toPx() + ((i * 29) % h.toInt().coerceAtLeast(1)).toFloat().coerceAtMost(h - 4.dp.toPx())
            val x = left + (i * 47f * density) % w
            val k = 1f + (y - top) / h
            val p = Path().apply { moveTo(x, y); quadraticTo(x + 4.dp.toPx() * k, y - 3.dp.toPx() * k, x + 8.dp.toPx() * k, y) }
            drawPath(p, Color.White.copy(alpha = 0.7f * alpha), style = Stroke(1.3.dp.toPx() * k, cap = StrokeCap.Round))
        }
        else -> for (i in 0 until 6) {
            // Lisse : quelques longues lignes de houle bien rangées.
            val y = top + h * (0.15f + 0.14f * i)
            drawLine(Color.White.copy(alpha = 0.16f * alpha), Offset(left, y), Offset(right, y + 2.dp.toPx()), 1.dp.toPx())
        }
    }
}

/** Une vague vue de profil qui déferle vers la droite : pied en [baseY], sommet à [vh] au-dessus, centrée vers [x]. */
internal fun DrawScope.drawSideWave(x: Float, baseY: Float, vh: Float, kind: Int, alpha: Float = 1f) {
    val bx = x - 70.dp.toPx() * (vh / 60.dp.toPx()).coerceIn(0.6f, 1.6f)
    val s = (vh / 60.dp.toPx()).coerceIn(0.6f, 1.6f)
    fun dx(v: Float) = bx + v.dp.toPx() * s
    val top = baseY - vh
    val lip = if (kind == 2) 0.55f else 1f
    val body = Path().apply {
        moveTo(dx(0f), baseY)
        cubicTo(dx(30f), baseY - vh * 0.4f, dx(50f), top + 4.dp.toPx(), dx(75f), top - 6.dp.toPx() * lip)
        cubicTo(dx(92f), top - 9.dp.toPx() * lip, dx(104f), top - 2.dp.toPx(), dx(106f), top + 8.dp.toPx())
        cubicTo(dx(98f), top + 4.dp.toPx(), dx(90f), top + 8.dp.toPx(), dx(88f), top + 18.dp.toPx())
        cubicTo(dx(104f), baseY - vh * 0.35f, dx(150f), baseY - 6.dp.toPx(), dx(170f), baseY)
        close()
    }
    drawPath(body, Brush.linearGradient(listOf(Color(0xFF3FB6B8), Color(0xFF137080), Color(0xFF062530)),
        start = Offset(dx(40f), top), end = Offset(dx(140f), baseY)), alpha = 0.6f * alpha)
    val crest = Path().apply {
        moveTo(dx(75f), top - 6.dp.toPx() * lip)
        cubicTo(dx(92f), top - 9.dp.toPx() * lip, dx(104f), top - 2.dp.toPx(), dx(106f), top + 8.dp.toPx())
    }
    drawPath(crest, Color(0xFFEAF6F6).copy(alpha = 0.8f * alpha), style = Stroke((if (kind == 2) 4f else 2f).dp.toPx(), cap = StrokeCap.Round))
    // Offshore : l'embrun soufflé vers l'arrière ; onshore : la mousse qui s'écroule.
    if (kind == 0) for (i in 0 until 10) drawCircle(Color.White.copy(alpha = (0.6f - i * 0.05f) * alpha), (2f - i * 0.12f).dp.toPx(),
        Offset(dx(76f) - i * 5.dp.toPx(), top - 8.dp.toPx() - i * 1.4f.dp.toPx()))
    if (kind == 2) for (i in 0 until 8) drawCircle(Color.White.copy(alpha = 0.55f * alpha), 2.6.dp.toPx(), Offset(dx(100f) + i * 3.dp.toPx(), top + 6.dp.toPx() + i * 3.dp.toPx()))
}

/**
 * Le fond Scène (A) : la mer vue de la plage derrière le haut de l'encart, de l'horizon (à 42 % de la hauteur) jusqu'en bas,
 * la surface selon le vent et la vague de l'heure choisie à droite. Le ciel au-dessus reste celui de la journée.
 */
@Composable
internal fun SceneBackdrop(height: Dp, hour: HourlyUiModel, beachFacing: Int?, night: Boolean) {
    val kind = surfaceKind(hour, beachFacing)
    Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
        val hz = size.height * 0.42f
        drawRect(Brush.verticalGradient(
            if (night) listOf(Color(0xFF0D2A33), Color(0xFF04121A)) else listOf(Color(0xFF2F8F99), Color(0xFF0A3442)),
            startY = hz, endY = size.height), Offset(0f, hz), Size(size.width, size.height - hz))
        drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, hz), Offset(size.width, hz), 1.dp.toPx())
        drawSurfaceMarks(kind, 0f, size.width, hz, size.height, if (night) 0.5f else 1f)
        val vh = ((18f + hour.waveHeight.toFloat() * 34f) * 1.35f).dp.toPx().coerceAtMost(size.height - hz * 0.35f)
        drawSideWave(size.width * 0.72f, size.height, vh, kind, if (night) 0.6f else 1f)
        // Un voile pour garder les chiffres lisibles.
        drawRect(Color(0xFF05101A).copy(alpha = 0.22f))
    }
}
