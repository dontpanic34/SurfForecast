package com.surfcast.surfforecast

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** La mémoire des petites bulles : chacune n'est montrée qu'une fois par page. Branchée sur les réglages par [SurfController]. */
object PageHints {
    const val NOUVEAU = "nouveau"
    const val SECTEUR = "secteur"
    const val OU_SURFER = "ou_surfer"

    private var store: KeyValueStore? = null
    private val dismissed = mutableStateMapOf<String, Boolean>()
    internal val anchors = mutableStateMapOf<String, Rect>()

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

/**
 * La petite bulle d'une page, montrée une seule fois et fermée en touchant n'importe où (le toucher agit quand même
 * sur la page). À poser en dernier dans un Box qui couvre toute la page ; l'élément expliqué porte [hintAnchor].
 * [ready] : la page est chargée et rien n'est ouvert par-dessus. [text] est en français, traduit ici.
 * [gap] : l'écart avec l'élément, à agrandir pour ne pas cacher ce qui le borde.
 */
@Composable
fun PageHint(page: String, text: String, ready: Boolean = true, gap: Dp = 10.dp) {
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
        val shape = RoundedCornerShape(18.dp)
        val top = anchor.top - origin.y
        val bottom = anchor.bottom - origin.y
        Box(
            modifier = Modifier.layout { measurable, constraints ->
                val space = gap.roundToPx()
                val bubble = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                // Au-dessus de l'élément, sinon au-dessous ; s'il remplit l'écran, dedans, en haut.
                val wanted = when {
                    top >= bubble.height + space -> top - bubble.height - space
                    constraints.maxHeight - bottom >= bubble.height + space -> bottom + space
                    else -> top + space
                }
                val y = wanted.roundToInt().coerceIn(0, (constraints.maxHeight - bubble.height).coerceAtLeast(0))
                layout(constraints.maxWidth, constraints.maxHeight) { bubble.place((constraints.maxWidth - bubble.width) / 2, y) }
            }
        ) {
            Text(
                tr(text), fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDarkSurfaceTheme()) Color(0xFFDBE9EF) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 24.dp).widthIn(max = 320.dp)
                    .shadow(8.dp, shape).fondCarte(18.dp).border(1.dp, Color(0x884FB8CC), shape)
                    // Un toucher sur la bulle la ferme sans actionner ce qui est dessous.
                    .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
                    // Lecteur d'écran : la bulle est annoncée quand elle apparaît, et peut être fermée.
                    .semantics { liveRegion = LiveRegionMode.Polite; dismiss { PageHints.close(page); true } }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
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
