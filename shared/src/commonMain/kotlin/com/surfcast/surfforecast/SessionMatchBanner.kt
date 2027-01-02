package com.surfcast.surfforecast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.surfcast.surfforecast.ui.theme.AppColors

/** La prévision qui ressemble le plus à une session réussie du spot, et celle dont la comparaison est ouverte. */
internal object DayMatch {
    var match by mutableStateOf<PatternMatch?>(null)
    var compared by mutableStateOf<PatternMatch?>(null)
}

/** La place que le bandeau prend à la courbe de la semaine, qui ne descend pas sous [MATCH_WEEK] (en dp). */
internal const val MATCH_ROOM = 39f
internal const val MATCH_WEEK = 58f

/** Une ligne : « 90 % · dim. 3, 11 h comme le 30 nov. · Comparer › ». */
@Composable
internal fun SessionMatchBanner(match: PatternMatch, onCompare: () -> Unit) {
    val tones = sceneTones()
    val shape = RoundedCornerShape(14.dp)
    val at = match.hourlyModel.rawTime
    val ref = epochMillisToLocalDateTime(match.referenceSession.session.startTime).date
    Row(
        modifier = Modifier.fillMaxWidth().clip(shape).background(tones.card)
            .border(1.dp, if (tones.light) tones.border else Color(0x554FB8CC), shape)
            .clickable(onClick = onCompare).height(34.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(AppColors.TideLow))
        Text("${match.score} %", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = tones.ink, maxLines = 1, modifier = Modifier.padding(start = 8.dp, end = 8.dp))
        Text(
            tr("{0} comme le {1}", "${frenchShortDayName(at.date)} ${at.date.day}, ${at.hour} h", "${ref.day} ${frenchShortMonthName(ref)}"),
            fontSize = 12.5.sp, color = tones.ink.copy(alpha = .75f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        Text(tr("Comparer") + " ›", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TideLow, maxLines = 1, modifier = Modifier.padding(start = 6.dp))
    }
}
