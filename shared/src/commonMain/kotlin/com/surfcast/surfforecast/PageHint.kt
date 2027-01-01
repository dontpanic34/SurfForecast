package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

/** La mémoire des petites bulles : chacune n'est montrée qu'une fois par page. Branchée sur les réglages par [SurfController]. */
object PageHints {
    const val NOUVEAU = "nouveau"
    const val CLASSIQUE = "classique"
    const val SECTEUR = "secteur"
    const val OU_SURFER = "ou_surfer"
    const val OUTILS = "outils"

    private var store: KeyValueStore? = null
    private val dismissed = mutableStateMapOf<String, Boolean>()
    internal val anchors = mutableStateMapOf<String, Rect>()

    /** Vise un point précis (en coordonnées de la fenêtre) : un endroit d'un dessin, comme le liseré de la houle. */
    internal fun point(page: String, at: Offset) { anchors[page] = Rect(at.x - 1f, at.y - 1f, at.x + 1f, at.y + 1f) }

    fun attach(prefs: KeyValueStore) {
        store = prefs
        dismissed.clear()
    }

    private fun key(page: String) = "hint_${page}_v1"
    internal fun seen(page: String): Boolean = dismissed[page] ?: (store?.getBoolean(key(page), false) ?: true)

    internal fun close(page: String) {
        dismissed[page] = true
        store?.putBoolean(key(page), true)
    }
}

/** Marque l'élément que la bulle de la page [page] explique : elle se pose à côté de lui. */
@Composable
fun Modifier.hintAnchor(page: String): Modifier {
    DisposableEffect(page) { onDispose { PageHints.anchors.remove(page) } }
    return onGloballyPositioned { PageHints.anchors[page] = it.boundsInRoot() }
}

/** Une bulle d'une simple phrase ; [text] est en français, traduit ici. */
@Composable
fun PageHint(page: String, text: String, ready: Boolean = true) {
    PageHint(page, ready) { HintText(text) }
}

/**
 * La petite bulle d'une page, montrée une seule fois et fermée en touchant n'importe où (le toucher agit quand même
 * sur la page). À poser en dernier dans un Box qui couvre toute la page ; l'élément expliqué porte [hintAnchor].
 * [ready] : la page est chargée et rien n'est ouvert par-dessus. [pointer] : un trait va de la bulle à un curseur posé
 * sur l'élément, pour qu'on sache exactement de quoi elle parle. [beside] : la bulle se pose à gauche d'un élément collé
 * au bord droit.
 */
@Composable
fun PageHint(page: String, ready: Boolean = true, pointer: Boolean = false, beside: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    if (PageHints.seen(page)) return
    val anchor = PageHints.anchors[page]
    var origin by remember { mutableStateOf(Offset.Zero) }
    var pageHeight by remember { mutableIntStateOf(0) }
    // Visible seulement quand la page est là et que l'élément expliqué est à l'écran.
    val onScreen = anchor != null && anchor.height > 0f && anchor.bottom > origin.y && anchor.top < origin.y + pageHeight
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(ready, onScreen) {
        settled = false
        if (ready && onScreen) {
            delay(600)
            settled = true
        }
    }
    val shown = ready && onScreen && settled
    Box(
        modifier = Modifier.fillMaxSize()
            .onGloballyPositioned { origin = it.positionInRoot(); pageHeight = it.size.height }
            .then(if (shown) AnyTouchElement { PageHints.close(page) } else Modifier)
    ) {
        if (!shown || anchor == null) return@Box
        val target = anchor.center - origin
        val top = anchor.top - origin.y
        val bottom = anchor.bottom - origin.y
        Layout(
            content = {
                HintBubble(page, content)
                if (pointer) Pointer()
            }
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            if (beside) {
                // Collée à la languette (14 de large, au bord de l'élément) : la marge de 24 de la bulle passe par-dessus, il reste 6.
                val limit = (anchor.right - origin.x).roundToInt() + 4.dp.roundToPx()
                val side = measurables[0].measure(loose.copy(maxWidth = limit.coerceAtLeast(0)))
                val sy = (target.y.roundToInt() - side.height / 2).coerceIn(0, (constraints.maxHeight - side.height).coerceAtLeast(0))
                return@Layout layout(constraints.maxWidth, constraints.maxHeight) { side.place((limit - side.width).coerceAtLeast(0), sy) }
            }
            val bubble = measurables[0].measure(loose)
            val x = (constraints.maxWidth - bubble.width) / 2
            val space = (if (pointer) 34.dp else 10.dp).roundToPx()
            val maxY = (constraints.maxHeight - bubble.height).coerceAtLeast(0)
            val y = if (pointer) {
                // Sous le curseur, sinon au-dessus : le trait reste court et l'élément reste visible.
                val below = target.y.roundToInt() + space
                (if (below <= maxY) below else target.y.roundToInt() - space - bubble.height).coerceIn(0, maxY)
            } else {
                // Au-dessus de l'élément, sinon au-dessous ; s'il remplit l'écran, dedans, en haut.
                val wanted = when {
                    top >= bubble.height + space -> top - bubble.height - space
                    constraints.maxHeight - bottom >= bubble.height + space -> bottom + space
                    else -> top + space
                }
                wanted.roundToInt().coerceIn(0, maxY)
            }
            // Le trait, du centre du curseur au bord de la bulle.
            val under = y > target.y
            val ring = 8.dp.roundToPx()
            val length = (if (under) y - target.y else target.y - (y + bubble.height)).roundToInt().coerceAtLeast(0)
            val line = measurables.getOrNull(1)?.measure(Constraints.fixed(ring * 2, length + ring))
            layout(constraints.maxWidth, constraints.maxHeight) {
                bubble.place(x, y)
                line?.placeWithLayer(target.x.roundToInt() - ring, if (under) target.y.roundToInt() - ring else y + bubble.height) {
                    // Bulle au-dessus : le même dessin, retourné.
                    if (!under) rotationZ = 180f
                }
            }
        }
    }
}

@Composable
private fun HintBubble(page: String, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    CompositionLocalProvider(LocalContentColor provides if (isDarkSurfaceTheme()) Color(0xFFDBE9EF) else MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp).widthIn(max = 320.dp)
                .shadow(8.dp, shape).fondCarte(18.dp).border(1.dp, Color(0x884FB8CC), shape)
                // Un toucher sur la bulle la ferme sans actionner ce qui est dessous.
                .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
                // Lecteur d'écran : la bulle est annoncée quand elle apparaît, et peut être fermée.
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite; dismiss { PageHints.close(page); true } }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

/** Le curseur (un anneau, en haut) et son trait jusqu'à la bulle, blancs cernés de sombre pour se voir partout. */
@Composable
private fun Pointer() {
    Canvas(modifier = Modifier) {
        val c = Offset(size.width / 2f, size.width / 2f)
        val r = size.width / 2f - 2.dp.toPx()
        val start = Offset(c.x, c.y + r)
        val end = Offset(c.x, size.height)
        val dark = Color(0xE608141C)
        drawLine(dark, start, end, 5.dp.toPx())
        drawCircle(dark, r, c, style = Stroke(5.dp.toPx()))
        drawLine(Color.White, start, end, 2.dp.toPx())
        drawCircle(Color.White, r, c, style = Stroke(2.dp.toPx()))
    }
}

@Composable
fun HintText(text: String, bold: Boolean = false) {
    Text(
        tr(text), style = MaterialTheme.typography.bodyLarge, fontSize = 16.sp, lineHeight = 21.sp,
        fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium
    )
}

/** Ce que veut dire chaque couleur, du meilleur au moins bon (les couleurs de [ScoreBand]). */
@Composable
fun ColorLegend() {
    HintText("La couleur suit ton niveau", bold = true)
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column {
            listOf(ScoreBand.EXCELLENT, ScoreBand.VERY_GOOD, ScoreBand.GOOD, ScoreBand.FAIR).forEach { ColorKey(it, it.label) }
        }
        Column {
            ColorKey(ScoreBand.CHALLENGING, "Taille limite")
            ColorKey(ScoreBand.POOR, "Médiocre, venté")
            ColorKey(ScoreBand.AVOID, "Mauvais")
        }
    }
}

@Composable
private fun ColorKey(band: ScoreBand, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(width = 18.dp, height = 6.dp).clip(RoundedCornerShape(3.dp)).background(sceneTones().band(band)))
        HintText(label)
    }
}

/** Les deux formes des points de la carte d'un secteur, dessinées comme sur la carte. */
@Composable
fun SpotMarkLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        SpotMarkKey(star = false, label = "Top")
        SpotMarkKey(star = true, label = "Favori")
    }
}

@Composable
private fun SpotMarkKey(star: Boolean, label: String) {
    val fill = if (isDarkSurfaceTheme()) Color(0xFF4FB8CC) else MaterialTheme.colorScheme.primary
    val edge = if (isDarkSurfaceTheme()) Color.White else MaterialTheme.colorScheme.onSurface
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.size(22.dp)) {
            val c = center
            val u = size.width / 22f
            val shape = Path().apply {
                if (star) for (i in 0 until 10) {
                    val r = (if (i % 2 == 1) 5f else 11f) * u
                    val a = i * PI / 5
                    val x = c.x + (r * sin(a)).toFloat()
                    val y = c.y - (r * cos(a)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                } else {
                    moveTo(c.x, c.y - 10 * u); lineTo(c.x + 9 * u, c.y); lineTo(c.x, c.y + 10 * u); lineTo(c.x - 9 * u, c.y)
                }
                close()
            }
            drawPath(shape, fill)
            drawPath(shape, edge, style = Stroke(1.8f * u))
        }
        HintText(label, bold = true)
    }
}

/** Voit chaque doigt posé sur la page sans le prendre : ce qui est dessous le reçoit aussi. */
private data class AnyTouchElement(val onTouch: () -> Unit) : ModifierNodeElement<AnyTouchNode>() {
    override fun create() = AnyTouchNode(onTouch)
    override fun update(node: AnyTouchNode) { node.onTouch = onTouch }
}

private class AnyTouchNode(var onTouch: () -> Unit) : Modifier.Node(), PointerInputModifierNode {
    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
        if (pass == PointerEventPass.Initial && pointerEvent.changes.any { it.changedToDownIgnoreConsumed() }) onTouch()
    }

    override fun onCancelPointerInput() {}
    override fun sharePointerInputWithSiblings() = true
}
