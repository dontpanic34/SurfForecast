package com.surfcast.surfforecast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** La prévision qui ressemble le plus à une session réussie du spot, et celle dont la comparaison est ouverte. */
internal object DayMatch {
    var match by mutableStateOf<PatternMatch?>(null)
    var compared by mutableStateOf<PatternMatch?>(null)
    /** Posés par la page : ouvrir le carnet, noter une session. */
    var onLog: () -> Unit = {}
    var onNote: () -> Unit = {}
}

/** La hauteur de l'encart Carnet (en dp). */
private const val CARD_H = 44

/**
 * L'encart Carnet, toujours là entre la courbe du jour et la semaine. L'icône ouvre le carnet. Avec une prévision qui ressemble à
 * une session réussie : « 90 % · dim. 3, 11 h comme le 30 nov. · Comparer › » ; sinon « Carnet de sessions · Noter › ».
 */
@Composable
internal fun SessionCard(match: PatternMatch?) {
    val tones = sceneTones()
    val shape = RoundedCornerShape(14.dp)
    val teal = if (tones.light) tones.blue else Color(0xFF27C4E8)
    Row(
        modifier = Modifier.fillMaxWidth().hintAnchor(Reperes.CARNET).clip(shape).background(tones.card)
            .border(1.dp, if (tones.light) tones.border else Color(0x884FB8CC), shape)
            .clickable { if (match != null) DayMatch.compared = match else DayMatch.onNote() }.height(CARD_H.dp).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val log = tr("Carnet")
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tones.hollow).clickable { DayMatch.onLog() }
                .semantics { contentDescription = log },
            contentAlignment = Alignment.Center
        ) { SettingsIcon(SettingsIcons.Journal, tones.ink, 22.dp) }
        if (match == null) Text(
            tr("Carnet de sessions"), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = tones.ink, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 10.dp)
        ) else {
            val at = match.hourlyModel.rawTime
            val ref = epochMillisToLocalDateTime(match.referenceSession.session.startTime).date
            Text("${match.score} %", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = tones.ink, maxLines = 1, modifier = Modifier.padding(start = 10.dp, end = 7.dp))
            Text(
                tr("{0} comme le {1}", "${frenchShortDayName(at.date)} ${at.date.day}, ${at.hour} h", "${ref.day} ${frenchShortMonthName(ref)}"),
                fontSize = 12.sp, lineHeight = 14.sp, color = tones.ink.copy(alpha = .75f), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
        }
        Text(tr(if (match == null) "Noter" else "Comparer") + " ›", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = teal, maxLines = 1, modifier = Modifier.padding(start = 6.dp, end = 4.dp))
    }
}
