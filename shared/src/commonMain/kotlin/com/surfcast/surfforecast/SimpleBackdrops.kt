package com.surfcast.surfforecast

import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.surfcast.surfforecast.resources.*
import org.jetbrains.compose.resources.imageResource
import kotlin.math.roundToInt
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Les fonds Scène (A) et Graphique (C) de l'affichage Simple (maquette simple-onglets.html, ⚙ › Fond).
 * Scène : images générées (docs/maquettes/images-generees). Graphique : le vrai sable et la vraie eau, et dans l'eau, en formes
 * simples (pas d'image de profil), l'état de la surface selon le vent et la vague de l'heure choisie.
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

/** Le sable de la bande de marée et l'eau de la coupe, pour le fond Graphique (C). */
internal class GraphBgImages(val sand: ImageBitmap, val water: ImageBitmap)

@Composable
internal fun rememberGraphBgImages() = GraphBgImages(imageResource(Res.drawable.bg_sable), imageResource(Res.drawable.bg_eau))

/** Une image en entier, mise à l'échelle et centrée pour couvrir le rectangle (les bords qui dépassent sont coupés par l'appelant). */
internal fun DrawScope.drawCover(img: ImageBitmap, left: Float, top: Float, w: Float, h: Float, alpha: Float = 1f, filter: ColorFilter? = null) {
    if (img.width < 2 || w < 1f || h < 1f) return
    val sc = maxOf(w / img.width, h / img.height)
    val dw = img.width * sc; val dh = img.height * sc
    drawImage(img, IntOffset.Zero, IntSize(img.width, img.height),
        IntOffset((left + (w - dw) / 2f).roundToInt(), (top + (h - dh) / 2f).roundToInt()), IntSize(dw.roundToInt(), dh.roundToInt()),
        alpha = alpha, colorFilter = filter, filterQuality = FilterQuality.Medium)
}

/**
 * Le fond Scène (A) : la mer vue de la plage derrière le haut de l'encart, de l'horizon (à 42 % de la hauteur) jusqu'en bas.
 * Images générées (docs/maquettes/images-generees) : le plan d'eau selon le vent (lisse, ridé, haché, démonté), le reflet selon
 * la lumière (matin et soir doré, jour blanc, couvert gris, nuit argenté) et la vague de l'heure choisie selon la houle (petite,
 * grosse, massive) et le vent (offshore, de travers, onshore). Le ciel au-dessus reste celui de la journée.
 *
 * [full] : seule dans la scène (3D en panne), la photo la remplit toute : un ciel, l'horizon près du haut, la vague dans la
 * moitié haute et l'eau dessous, sous les chiffres.
 */
@Composable
internal fun SceneBackdrop(height: Dp, hour: HourlyUiModel, beachFacing: Int?, night: Boolean, sunrise: Float = 7f, sunset: Float = 20f, full: Boolean = false) {
    val kind = surfaceKind(hour, beachFacing)
    val stormy = kind == 2 && windFeelKmh(hour) > 30
    val surface = imageResource(when { stormy -> Res.drawable.bg_surface_demontee; kind == 2 -> Res.drawable.bg_surface_hachee
        kind == 1 -> Res.drawable.bg_surface_ridee; else -> Res.drawable.bg_surface_lisse })
    // Où tombe l'horizon dans l'image du plan d'eau (la lisse a été faite avec un horizon plus bas).
    val horizonShare = if (!stormy && kind == 0) 0.314f else 0.17f
    val hm = hour.shownHeight
    val wave = if (hm < 0.3) null else imageResource(when {
        hm < 1.2 -> when (kind) { 0 -> Res.drawable.bg_vague_petite_off; 1 -> Res.drawable.bg_vague_petite_side; else -> Res.drawable.bg_vague_petite_on }
        hm < 2.5 -> when (kind) { 0 -> Res.drawable.bg_vague_grosse_off; 1 -> Res.drawable.bg_vague_grosse_side; else -> Res.drawable.bg_vague_grosse_on }
        else -> when (kind) { 0 -> Res.drawable.bg_vague_massive_off; 1 -> Res.drawable.bg_vague_massive_side; else -> Res.drawable.bg_vague_massive_on }
    })
    val hh = hour.rawTime.hour + 0.5f
    val golden = !night && (hh < sunrise + 1.5f || hh > sunset - 1.5f)
    val reflet = imageResource(when { hour.cloudCover >= 75 -> Res.drawable.bg_reflet_couvert; golden -> Res.drawable.bg_reflet_matin
        else -> Res.drawable.bg_reflet_jour })
    // La nuit : tout plus sombre et bleuté.
    val tint = if (night) ColorFilter.tint(Color(0xFF51637A), BlendMode.Modulate) else null
    Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
        val hz = size.height * (if (full) 0.17f else 0.42f)
        if (full) {
            val sky = when {
                night -> listOf(Color(0xFF07111F), Color(0xFF1D3147))
                hour.cloudCover >= 75 -> listOf(Color(0xFF56656F), Color(0xFF9AA8AE))
                golden -> listOf(Color(0xFF4F6C92), Color(0xFFE3B58A))
                else -> listOf(Color(0xFF3F78AE), Color(0xFFAFD0E2))
            }
            drawRect(Brush.verticalGradient(sky, 0f, hz), size = Size(size.width, hz))
        }
        clipRect(0f, hz - 1f, size.width, size.height) {
            // Le plan d'eau, recalé pour que son horizon tombe sur la ligne d'horizon de la scène.
            if (surface.width > 1) {
                // En plein cadre, le sable du bas de l'image sort de la scène : il n'y a que de l'eau.
                var sc = (size.height - hz) / (surface.height * ((if (full) 0.76f else 1f) - horizonShare))
                if (surface.width * sc < size.width) sc = size.width / surface.width
                val dw = surface.width * sc; val dh = surface.height * sc
                drawImage(surface, IntOffset.Zero, IntSize(surface.width, surface.height),
                    IntOffset(((size.width - dw) / 2f).roundToInt(), (hz - horizonShare * dh).roundToInt()), IntSize(dw.roundToInt(), dh.roundToInt()),
                    colorFilter = tint, filterQuality = FilterQuality.Medium)
            }
            // Le reflet de la lumière, du large jusqu'au bord, au milieu.
            if (reflet.width > 1) {
                val rh = size.height - hz; val rw = rh * reflet.width / reflet.height
                drawImage(reflet, IntOffset.Zero, IntSize(reflet.width, reflet.height),
                    IntOffset(((size.width - rw) / 2f).roundToInt(), hz.roundToInt()), IntSize(rw.roundToInt(), rh.roundToInt()),
                    alpha = if (night) 0.30f else 0.55f, colorFilter = tint, filterQuality = FilterQuality.Medium)
            }
        }
        // La vague, posée sur le bas de la scène (en plein cadre : au-dessus des chiffres), plus haute quand la houle grossit dans sa classe.
        if (wave != null && wave.width > 1) {
            val t = when { hm < 1.2 -> ((hm - 0.3) / 0.9); hm < 2.5 -> ((hm - 1.2) / 1.3); else -> ((hm - 2.5) / 2.0) }.toFloat().coerceIn(0f, 1f)
            val wh = size.height * (if (full) 0.36f + 0.20f * t else 0.42f + 0.22f * t) * (if (hm < 1.2) 0.85f else 1f)
            val base = if (full) size.height * 0.64f else size.height
            val ww = maxOf(size.width, wh * wave.width / wave.height)
            fun paint() = drawImage(wave, IntOffset.Zero, IntSize(wave.width, wave.height),
                IntOffset(((size.width - ww) / 2f).roundToInt(), (base - wh).roundToInt()), IntSize(ww.roundToInt(), wh.roundToInt()),
                colorFilter = tint, filterQuality = FilterQuality.Medium)
            if (!full) paint() else {
                // Le pied de la vague se fond dans l'eau du dessous, sans bord net.
                val area = Rect(0f, base - wh, size.width, base)
                drawIntoCanvas { it.saveLayer(area, Paint()) }
                paint()
                drawRect(Brush.verticalGradient(0.62f to Color.Black, 1f to Color.Transparent, startY = area.top, endY = area.bottom),
                    topLeft = area.topLeft, size = area.size, blendMode = BlendMode.DstIn)
                drawIntoCanvas { it.restore() }
            }
        }
        // Un voile pour garder les chiffres lisibles.
        drawRect(Color(0xFF05101A).copy(alpha = if (full) 0.18f else 0.28f))
    }
}

/**
 * Fond Photos (P) : l'horizon est la courbe de houle, et la mer est un plan d'eau sans vague dont l'état suit le vent
 * (glassy, peu venté, venté, démonté : 4 photos ChatGPT et 3 intermédiaires, `eau_<km/h>`). Toute la journée se lit
 * d'un coup d'œil : chaque tranche de la largeur prend le vent de son heure.
 */
internal val WATER_LEVELS = listOf(4f, 8f, 13f, 19f, 24f, 31f, 38f)

@Composable
internal fun rememberWaterImages(): List<ImageBitmap> = listOf(
    imageResource(Res.drawable.eau_4), imageResource(Res.drawable.eau_8), imageResource(Res.drawable.eau_13),
    imageResource(Res.drawable.eau_19), imageResource(Res.drawable.eau_24), imageResource(Res.drawable.eau_31),
    imageResource(Res.drawable.eau_38)
)

/** Dessine la mer dans le rectangle (0, [top]) – (largeur, bas) ; [windAt] donne le vent (km/h) à une position x. */
internal fun DrawScope.drawWindWater(images: List<ImageBitmap>, top: Float, windAt: (Float) -> Float) {
    val w = size.width; val h = size.height - top
    if (h < 1f || images.any { it.width < 2 }) { drawRect(Color(0xFF4E8085), Offset(0f, top), Size(w, h.coerceAtLeast(0f))); return }
    val step = 6.dp.toPx().roundToInt().coerceAtLeast(2)
    val dstOffset = IntOffset(0, top.roundToInt()); val dstSize = IntSize(w.roundToInt(), h.roundToInt())
    fun draw(img: ImageBitmap, alpha: Float) = drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), dstOffset, dstSize,
        alpha = alpha, filterQuality = FilterQuality.Medium)
    var x = 0
    while (x < w) {
        val v = windAt(x + step / 2f).coerceIn(WATER_LEVELS.first(), WATER_LEVELS.last())
        var i = 0
        while (i < WATER_LEVELS.size - 2 && v > WATER_LEVELS[i + 1]) i++
        val t = ((v - WATER_LEVELS[i]) / (WATER_LEVELS[i + 1] - WATER_LEVELS[i])).coerceIn(0f, 1f)
        clipRect(x.toFloat(), top, minOf(w, (x + step).toFloat()), size.height) {
            draw(images[i], 1f)
            if (t > 0.01f) draw(images[i + 1], t)
        }
        x += step
    }
}
