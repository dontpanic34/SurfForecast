package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Les éléments que la visite met en évidence (posés par [hintAnchor]). */
internal object Reperes {
    const val COURBE = "visite_courbe"
    const val JOURNEE = "visite_journee"
    const val MOTIVATION = "visite_motivation"
    const val OU_SURFER = "visite_ou"
    const val VENT = "visite_vent"
    const val MODELES = "visite_modeles"
    const val REGLAGES = "visite_reglages"
    const val CARNET = "visite_carnet"
}

private class Etape(val titre: String, val texte: String, val reperes: List<String>)

private val ETAPES = listOf(
    Etape("Ton niveau", "Le liseré suit ton niveau.", listOf(Reperes.COURBE)),
    Etape("Ta motivation", "Flemme, Normal, Motivé : elle retire ou ajoute des points à ton score, le liseré change de couleur.", listOf(Reperes.MOTIVATION)),
    Etape("The Search", "La carte des vagues.", listOf(Reperes.OU_SURFER)),
    Etape("Glisse et touche", "Le doigt change l'heure. Un toucher sur le vent change l'unité.", listOf(Reperes.VENT, Reperes.JOURNEE)),
    Etape("Les modèles", "Compare et choisis. La pastille dit la confiance.", listOf(Reperes.MODELES)),
    Etape("Les réglages", "Ils sont ici.", listOf(Reperes.REGLAGES)),
    Etape("Ton carnet", "Note tes sessions ici. Quand un créneau ressemble à l'une d'elles, cet encart te le dit.", listOf(Reperes.CARNET))
)

private val CYAN = Color(0xFF27C4E8)
private val FOND = Color(0xFF0F2530)
private const val PAGE = "visite"

/**
 * La visite guidée de la vue Nouveau : sept encarts, montrés une seule fois à tous. La page est assombrie sauf ce que l'encart
 * explique ; un toucher passe au suivant. [ready] : la page est chargée et rien n'est ouvert par-dessus. [sansNiveau] : le
 * questionnaire n'est pas rempli, le premier encart propose d'y répondre.
 */
@Composable
internal fun Visite(ready: Boolean, sansNiveau: Boolean, onRepondre: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    if (PageHints.seen(PAGE) || !ready) return
    val etape = ETAPES[step]
    var origin by remember { mutableStateOf(Offset.Zero) }
    fun next() { if (step < ETAPES.lastIndex) step++ else PageHints.close(PAGE) }
    val holes = etape.reperes.mapNotNull { PageHints.anchors[it] }.filter { it.height > 0f }
        .map { Rect(it.left - origin.x, it.top - origin.y, it.right - origin.x, it.bottom - origin.y) }
    val ask = step == 0 && sansNiveau
    Box(
        Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(Unit) { detectTapGestures { next() } }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(12.dp.toPx())
            val m = 3.dp.toPx()
            val shade = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                holes.forEach { addRoundRect(RoundRect(it.inflate(m), r)) }
            }
            drawPath(shade, Color(0xC2030A10))
            holes.forEach { h ->
                val o = h.inflate(m)
                drawRoundRect(CYAN, o.topLeft, o.size, r, style = Stroke(2.5.dp.toPx()))
            }
        }
        Layout(
            modifier = Modifier.fillMaxSize(),
            content = {
                Encart(etape, step, ::next)
                if (ask) QuestionNiveau(onRepondre)
            }
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val gap = 12.dp.roundToPx()
            val card = measurables[0].measure(loose)
            val question = measurables.getOrNull(1)?.measure(loose)
            val height = constraints.maxHeight
            val top = holes.minOfOrNull { it.top } ?: height.toFloat()
            val bottom = holes.maxOfOrNull { it.bottom } ?: 0f
            // En bas ; en haut seulement quand il recouvrirait ce qu'il explique.
            val low = height - card.height - gap
            val high = 64.dp.roundToPx()
            val y = if (bottom + gap <= low || holes.isEmpty()) low else if (high + card.height + gap <= top) high else low
            layout(constraints.maxWidth, height) {
                card.place((constraints.maxWidth - card.width) / 2, y.coerceAtLeast(0))
                // La question, juste au-dessus du liseré.
                question?.place((constraints.maxWidth - question.width) / 2, (top.roundToInt() - question.height - gap).coerceIn(0, (height - question.height).coerceAtLeast(0)))
            }
        }
    }
}

@Composable
private fun Encart(etape: Etape, step: Int, onNext: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.padding(horizontal = 14.dp).widthIn(max = 420.dp).fillMaxWidth().clip(shape).background(FOND).border(1.5.dp, CYAN, shape)
            .clickable(onClick = onNext).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(tr(etape.titre), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text(tr(etape.texte), fontSize = 14.5.sp, lineHeight = 20.sp, color = Color(0xFFDBE9EF))
        if (step == 0) Row(horizontalArrangement = Arrangement.spacedBy(22.dp), modifier = Modifier.padding(top = 2.dp)) {
            Column { listOf(ScoreBand.EXCELLENT, ScoreBand.VERY_GOOD, ScoreBand.GOOD, ScoreBand.FAIR).forEach { Couleur(it, it.label) } }
            Column {
                Couleur(ScoreBand.CHALLENGING, "Taille limite")
                Couleur(ScoreBand.POOR, "Médiocre, venté")
                Couleur(ScoreBand.AVOID, "Mauvais")
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${step + 1} / ${ETAPES.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8AA5B3))
            Text(tr(if (step == ETAPES.lastIndex) "Terminer" else "Suivant") + " ›", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = CYAN)
        }
    }
}

@Composable
private fun Couleur(band: ScoreBand, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.padding(5.dp)) { drawCircle(band.color(), 5.dp.toPx()) }
        Text(tr(label), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
    }
}

@Composable
private fun QuestionNiveau(onRepondre: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.padding(horizontal = 24.dp).widthIn(max = 320.dp).fillMaxWidth().clip(shape).background(FOND).border(1.5.dp, CYAN, shape)
            .pointerInput(Unit) { detectTapGestures { } }.padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(tr("Quel est ton niveau ?"), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center)
        Text(tr("Quelques questions"), fontSize = 12.5.sp, color = Color(0xFF8AA5B3))
        Text(
            tr("Répondre"), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF06141D), textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(50)).background(CYAN).clickable(onClick = onRepondre).padding(horizontal = 40.dp, vertical = 8.dp)
        )
    }
}
