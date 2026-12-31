package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Une étape de la visite guidée : l'élément à éclairer (clé enregistrée par [coachTarget]) + son explication. */
data class CoachStep(
    val key: String,
    val title: String,
    val text: String,
    // Bouton d'action facultatif (ex. « Renseigner mon profil ») : ferme la visite puis exécute l'action.
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

/** Enregistre la position à l'écran de cet élément pour que la visite guidée puisse l'éclairer. */
fun Modifier.coachTarget(key: String, targets: MutableMap<String, Rect>): Modifier =
    onGloballyPositioned { targets[key] = it.boundsInRoot() }

/** Les positions des éléments éclairés par la visite de la vue Nouveau. */
internal val REPERES = mutableStateMapOf<String, Rect>()

/** Comme [coachTarget], sans avoir à passer la table ; la position est oubliée quand l'élément disparaît. */
@Composable
fun Modifier.repere(key: String): Modifier {
    DisposableEffect(key) { onDispose { REPERES.remove(key) } }
    return coachTarget(key, REPERES)
}

/** Les bulles de la vue Nouveau (maquette `docs/refonte/maquettes/03-visite-guidee.png`) : repère, titre, texte. */
private val VISITE = listOf(
    Triple("visite_spots", "Tes spots", "Touche un nom. La loupe pour en chercher un."),
    Triple("visite_webcam", "La webcam", "Le spot en direct."),
    Triple("visite_scene", "La scène", "Vent, houle et marée à l'heure choisie. Le bouton en haut change 2D / 3D."),
    Triple("visite_semaine", "La semaine", "Touche un jour pour voir ses heures."),
    Triple("visite_carnet", "Le carnet", "Note ta session : l'appli garde les conditions.")
)

/**
 * Visite guidée de la vue Nouveau : voile sombre, l'élément expliqué laissé clair et cerné, une bulle avec « Passer »,
 * les points et « Suivant » (« C'est parti » à la fin). Une bulle dont l'élément n'est pas à l'écran (pas de webcam)
 * est sautée. Rien ne s'affiche tant que la scène n'est pas là. À placer en dernier dans un Box plein écran.
 */
@Composable
fun VisiteNouveau(onFinish: () -> Unit) {
    val targets: Map<String, Rect> = REPERES
    var origin by remember { mutableStateOf(Offset.Zero) }
    var index by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val visible = VISITE.filter { (key, _, _) ->
            targets[key]?.let { r -> r.height > 0f && r.bottom > origin.y && r.top < origin.y + heightPx } == true
        }
        if (visible.none { it.first == "visite_scene" }) return@BoxWithConstraints
        val at = index.coerceIn(0, visible.lastIndex)
        val (key, title, text) = visible[at]
        val rect = targets.getValue(key)
        val hole = Rect(
            (rect.left - origin.x).coerceAtLeast(0f), (rect.top - origin.y).coerceAtLeast(0f),
            (rect.right - origin.x).coerceAtMost(widthPx), (rect.bottom - origin.y).coerceAtMost(heightPx)
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // Absorbe les touches : on ne clique pas l'appli à travers la visite.
                .pointerInput(Unit) { detectTapGestures { } }
                // Calque séparé : nécessaire pour que le trou (BlendMode.Clear) perce vraiment le voile.
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            val corner = CornerRadius(14.dp.toPx())
            drawRect(Color(0xCC02080D))
            drawRoundRect(Color.Black, hole.topLeft, hole.size, corner, blendMode = BlendMode.Clear)
            drawRoundRect(Color(0xFF4FB8CC), hole.topLeft, hole.size, corner, style = Stroke(2.dp.toPx()))
        }

        // Sous l'élément s'il y reste plus de place qu'au-dessus, sinon au-dessus ; toujours entière à l'écran.
        val below = heightPx - hole.bottom >= hole.top
        val gap = with(density) { 14.dp.toPx() }
        Box(
            modifier = Modifier.fillMaxSize().layout { measurable, constraints ->
                val bubble = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                val wanted = if (below) hole.bottom + gap else hole.top - gap - bubble.height
                val y = wanted.coerceAtMost(heightPx - bubble.height).coerceAtLeast(0f)
                layout(constraints.maxWidth, constraints.maxHeight) { bubble.place((constraints.maxWidth - bubble.width) / 2, y.roundToInt()) }
            }
        ) {
            val shape = RoundedCornerShape(18.dp)
            val last = at == visible.lastIndex
            Column(
                modifier = Modifier.padding(horizontal = 24.dp).widthIn(max = 352.dp).fillMaxWidth()
                    .shadow(8.dp, shape).fondCarte(18.dp).border(1.dp, Color(0x884FB8CC), shape)
                    // Un toucher sur la bulle ne traverse pas non plus.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(16.dp)
            ) {
                Text(tr(title), fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte())
                Text(
                    tr(text), fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium,
                    color = if (isDarkSurfaceTheme()) Color(0xFFDBE9EF) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        tr("Passer"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(),
                        modifier = Modifier.clickable(onClick = onFinish).padding(vertical = 8.dp)
                    )
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                        val off = Refonte.texte().copy(alpha = 0.27f)
                        visible.indices.forEach { i ->
                            Box(Modifier.size(width = if (i == at) 18.dp else 7.dp, height = 7.dp).clip(RoundedCornerShape(50)).background(if (i == at) Refonte.accent() else off))
                        }
                    }
                    Box(modifier = Modifier.fondChoix(true, 20.dp).clickable { if (last) onFinish() else index = at + 1 }.padding(horizontal = 18.dp, vertical = 9.dp)) {
                        Text(
                            tr(if (last) "C'est parti" else "Suivant"), fontSize = 15.sp, fontWeight = FontWeight.Bold,
                            color = if (isDarkSurfaceTheme()) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

/**
 * Visite guidée de la vue Classique : écran assombri, un trou lumineux sur l'élément
 * expliqué et une bulle avec « Suivant » / « Passer ». Les étapes dont l'élément n'est pas
 * visible à l'écran sont sautées. À placer en dernier dans un Box plein écran.
 */
@Composable
fun CoachMarkOverlay(
    steps: List<CoachStep>,
    targets: Map<String, Rect>,
    onFinish: () -> Unit
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    var index by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.positionInRoot() }
            // Absorbe les touches : on ne clique pas l'appli à travers la visite.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        val heightPx = with(density) { maxHeight.toPx() }
        val visible = steps.filter { step ->
            targets[step.key]?.let { r -> r.height > 0f && r.bottom > origin.y && r.top < origin.y + heightPx } == true
        }
        if (visible.isEmpty()) return@BoxWithConstraints
        val step = visible[index.coerceIn(0, visible.lastIndex)]
        val rect = targets.getValue(step.key)
        val pad = with(density) { 6.dp.toPx() }
        val hole = Rect(
            rect.left - origin.x - pad, rect.top - origin.y - pad,
            rect.right - origin.x + pad, rect.bottom - origin.y + pad
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // Calque séparé : nécessaire pour que le trou (BlendMode.Clear) perce vraiment le voile.
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(Color.Black.copy(alpha = 0.78f))
            drawRoundRect(
                color = Color.Black,
                topLeft = hole.topLeft,
                size = Size(hole.width, hole.height),
                cornerRadius = CornerRadius(12.dp.toPx()),
                blendMode = BlendMode.Clear
            )
        }

        val bubbleBelow = hole.center.y < heightPx / 2f
        val bubbleModifier = if (bubbleBelow) {
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = with(density) { (hole.bottom + 12.dp.toPx()).toDp() })
        } else {
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = with(density) { (heightPx - hole.top + 12.dp.toPx()).toDp() })
        }

        Card(
            modifier = bubbleModifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(step.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text(step.text, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(8.dp))
                if (step.actionLabel != null && step.onAction != null) {
                    Button(onClick = { onFinish(); step.onAction.invoke() }, modifier = Modifier.fillMaxWidth()) { Text(step.actionLabel) }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${index.coerceIn(0, visible.lastIndex) + 1}/${visible.size}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onFinish) { Text("Passer") }
                    val last = index >= visible.lastIndex
                    Button(onClick = { if (last) onFinish() else index++ }) { Text(if (last) "Terminé" else "Suivant") }
                }
            }
        }
    }
}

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
