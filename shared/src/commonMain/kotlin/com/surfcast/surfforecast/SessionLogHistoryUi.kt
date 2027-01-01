@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import com.surfcast.surfforecast.ui.theme.AppColors

/** Le carnet (maquette 10) et la liste des sessions du mois (maquette 12), en page pleine. */
@Composable
fun SessionLogHistoryScreen(
    allSessions: List<SurfSessionWithRelations>,
    onOpenNewEntry: () -> Unit,
    onOpenQuiver: () -> Unit,
    onDismiss: () -> Unit,
    quiverBoards: List<QuiverBoard> = emptyList(),
    onUpdateSession: (SurfSession) -> Unit = {},
    onDeleteSession: (Long) -> Unit = {},
    // Sauvegarde / restauration du journal (version web seulement).
    backup: SessionLogBackup? = null
) {
    var editing by remember { mutableStateOf<SurfSessionWithRelations?>(null) }
    var deleting by remember { mutableStateOf<SurfSessionWithRelations?>(null) }
    var currentMonth by remember { mutableStateOf(firstOfMonth(nowLocalDateTime().date)) }
    var listOpen by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var filter by remember { mutableStateOf("all") }
    var importMessage by remember { mutableStateOf<String?>(null) }

    val today = nowLocalDateTime().date
    val monthSessions = remember(allSessions, currentMonth) {
        allSessions.filter { dateOf(it).let { d -> d.year == currentMonth.year && d.month == currentMonth.month } }
    }
    val closeList = { listOpen = false; selectedDate = null; importMessage = null }

    if (!listOpen) {
        val weekStart = today.minus(today.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        val weekMin = allSessions.filter { dateOf(it).let { d -> d >= weekStart && d <= today } }.sumOf { sessionMinutes(it) }
        PageRefonte(
            onDismissRequest = onDismiss,
            entete = { EnTetePage(tr("Carnet"), onDismiss, onDismiss) },
            bas = {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
                    BoutonRefonte(tr("Mon matériel"), Modifier, onClick = onOpenQuiver)
                    BoutonRefonte("+ " + tr("Ajouter une session"), Modifier.weight(1f), principal = true, onClick = onOpenNewEntry)
                }
            }
        ) {
            MonthCard(
                currentMonth, monthSessions, weekMin,
                isThisMonth = currentMonth.year == today.year && currentMonth.month == today.month,
                onPrevious = { currentMonth = currentMonth.minus(1, DateTimeUnit.MONTH) },
                onNext = { currentMonth = currentMonth.plus(1, DateTimeUnit.MONTH) }
            )
            if (monthSessions.isEmpty()) {
                CarteRefonte {
                    Text(tr("Pas encore de session ce mois-ci."), fontSize = 14.sp, color = Refonte.grise(), modifier = Modifier.padding(16.dp))
                }
            } else {
                DaysCard(monthSessions) { selectedDate = it; filter = "all"; listOpen = true }
                SharesCard(monthSessions)
                BestCard(monthSessions)
            }
            MostSurfedCard(allSessions)
            CarteRefonte {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { listOpen = true; filter = "all" }.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        when (monthSessions.size) { 0 -> tr("Les sessions"); 1 -> tr("La session"); else -> tr("Les {0} sessions", monthSessions.size) },
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), modifier = Modifier.weight(1f)
                    )
                    ChevronTrait(SettingsIcons.Chevron, Refonte.accent(), 20.dp)
                }
            }
        }
    } else {
        val boards = monthSessions.map { boardName(it) }.distinct()
        val shown = monthSessions.filter { se ->
            (selectedDate == null || dateOf(se) == selectedDate) && when (filter) {
                "all" -> true
                "good" -> feelIndexOf(se.session.rating) in 3..5
                "motiv" -> isMotivation(se)
                else -> boardName(se) == filter
            }
        }.sortedByDescending { it.session.startTime }
        PageRefonte(onDismissRequest = closeList, entete = { EnTetePage(tr("Sessions"), closeList, onDismiss) }) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                selectedDate?.let { d ->
                    PuceRefonte("${frenchShortDayName(d).capitalized()} ${d.day}  ×", true) { selectedDate = null }
                }
                (listOf("all" to tr("Tout"), "good" to tr("Bon et mieux"), "motiv" to tr("Motivation")) + boards.map { it to it }).forEach { (k, label) ->
                    PuceRefonte(label, filter == k, Modifier.widthIn(min = 56.dp)) { filter = k }
                }
            }
            if (shown.isEmpty()) {
                Text(tr("Aucune session avec ce filtre."), fontSize = 14.sp, color = Refonte.grise(), modifier = Modifier.padding(8.dp))
            } else {
                shown.forEach { session ->
                    SessionRecapCard(session, onEdit = { editing = session }, onDelete = { deleting = session })
                }
            }
            if (backup != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)) {
                    BoutonRefonte(tr("Sauvegarder"), Modifier.weight(1f), icone = SettingsIcons.Save, hauteur = 44.dp) { backup.export() }
                    BoutonRefonte(tr("Restaurer"), Modifier.weight(1f), icone = SettingsIcons.Upload, hauteur = 44.dp) {
                        backup.import { ok -> importMessage = if (ok) "Journal restauré." else "Fichier non reconnu." }
                    }
                }
                importMessage?.let { Text(tr(it), fontSize = 13.sp, color = Refonte.grise(), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
            }
        }
    }

    // Après la page : ces fenêtres s'ouvrent par-dessus.
    editing?.let { e -> SessionEditDialog(e, quiverBoards, { onUpdateSession(it); editing = null }) { editing = null } }
    deleting?.let { d ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Supprimer cette session ?") },
            text = { Text("Elle sera définitivement retirée de ton journal.") },
            confirmButton = { TextButton(onClick = { onDeleteSession(d.session.id); deleting = null }) { Text("Supprimer", color = AppColors.WindHigh) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Annuler") } }
        )
    }
}

private fun dateOf(s: SurfSessionWithRelations): LocalDate = epochMillisToLocalDateTime(s.session.startTime).date

private fun boardName(s: SurfSessionWithRelations): String = s.quiverBoard.model.capitalized()

private fun String.capitalized(): String = replaceFirstChar { it.uppercase() }

/** Une session « motivation » : dans l'eau alors que les vagues n'étaient pas terribles (Mauvais à Correct). */
private fun isMotivation(s: SurfSessionWithRelations): Boolean = feelIndexOf(s.session.rating).let { it != null && it <= 2 }

/** Du meilleur au moins bon : Parfait, Très bon, Bon, Challengeant, Correct, Médiocre, Mauvais (rangs de [SESSION_FEELS]). */
private val FEEL_QUALITY_ORDER = listOf(5, 4, 3, 6, 2, 1, 0)

private fun sessionMinutes(s: SurfSessionWithRelations): Int = ((s.session.endTime - s.session.startTime) / 60_000L).toInt().coerceAtLeast(0)

/** « 2 h 30 » : une durée en minutes. */
private fun durationHm(min: Int): String = (min / 60).toString() + " h " + (min % 60).toString().padStart(2, '0')

private fun dec(x: Double): String = formatDecimal(x, 1).replace('.', ',').removeSuffix(",0")

/** Le trait vertical fin entre deux colonnes d'une carte. */
@Composable
private fun ColumnDivider(height: Int) {
    Box(Modifier.width(1.dp).height(height.dp).background(Refonte.grise().copy(alpha = 0.3f)))
}

/** Un grand chiffre suivi de son unité en petit : « 16 h 30 ». */
@Composable
private fun BigValue(big: String, small: String, size: Int = 36) {
    Text(
        buildAnnotatedString {
            append(big)
            if (small.isNotEmpty()) withStyle(SpanStyle(fontSize = (size / 2).sp)) { append(" $small") }
        },
        fontSize = size.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), maxLines = 1
    )
}

/** Les trois barres du temps « motivation ». */
@Composable
private fun MotivationBars(color: Color) {
    Canvas(Modifier.size(14.dp, 13.dp)) {
        val w = size.width / 5f
        listOf(0.45f, 0.72f, 1f).forEachIndexed { i, h ->
            drawRoundRect(color, Offset(i * 2 * w, size.height * (1 - h)), Size(w, size.height * h), CornerRadius(w / 3))
        }
    }
}

@Composable
private fun MonthCard(
    month: LocalDate, sessions: List<SurfSessionWithRelations>, weekMin: Int, isThisMonth: Boolean, onPrevious: () -> Unit, onNext: () -> Unit
) {
    val total = sessions.sumOf { sessionMinutes(it) }
    val days = sessions.map { dateOf(it) }.distinct().size
    val motiv = sessions.filter { isMotivation(it) }.sumOf { sessionMinutes(it) }
    CarteRefonte {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clickable(onClick = onPrevious), contentAlignment = Alignment.Center) { ChevronTrait(SettingsIcons.Back, Refonte.texte(), 20.dp) }
            Text(
                frenchMonthName(month).capitalized() + " ${month.year}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(),
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
            )
            Box(Modifier.size(44.dp).clickable(onClick = onNext), contentAlignment = Alignment.Center) { ChevronTrait(SettingsIcons.Chevron, Refonte.texte(), 20.dp) }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            StatColumn(tr(if (isThisMonth) "Ce mois-ci" else "Ce mois"), Modifier.weight(1f)) {
                BigValue((total / 60).toString(), "h " + (total % 60).toString().padStart(2, '0'))
                Text(tr("dans l'eau"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), maxLines = 1)
            }
            ColumnDivider(76)
            StatColumn(tr("Sessions"), Modifier.weight(1f)) {
                BigValue(sessions.size.toString(), "")
                Text(tr(if (days == 1) "en {0} jour" else "en {0} jours", days), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), maxLines = 1)
            }
            ColumnDivider(76)
            StatColumn(tr("Cette semaine"), Modifier.weight(1f)) {
                BigValue((weekMin / 60).toString(), "h " + (weekMin % 60).toString().padStart(2, '0'))
                // Le temps « motivation » du mois affiché ; rien s'il n'y en a pas.
                if (motiv > 0) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MotivationBars(Refonte.accent())
                    Text(tr("{0} ce mois", durationHm(motiv)), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), maxLines = 1)
        content()
    }
}

/** Les jours surfés du mois, chacun avec la couleur de son meilleur ressenti ; neuf par rangée. */
@Composable
private fun DaysCard(sessions: List<SurfSessionWithRelations>, onDay: (LocalDate) -> Unit) {
    val byDate = sessions.groupBy { dateOf(it) }
    val dashed = Refonte.grise().copy(alpha = 0.25f)
    CarteRefonte {
        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
            byDate.keys.sorted().chunked(9).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { date ->
                        val best = byDate.getValue(date).mapNotNull { feelIndexOf(it.session.rating) }.minByOrNull { FEEL_QUALITY_ORDER.indexOf(it) }
                        Column(
                            modifier = Modifier.weight(1f)
                                .drawBehind {
                                    drawLine(dashed, Offset(0f, 0f), Offset(0f, size.height), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
                                }
                                .clickable { onDay(date) }.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(frenchShortDayName(date), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), maxLines = 1)
                            Text(date.day.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte())
                            Box(
                                Modifier.padding(top = 6.dp).width(28.dp).height(8.dp).clip(RoundedCornerShape(4.dp))
                                    .background(if (best != null) bandWordColor(SESSION_FEELS[best].second) else Refonte.grise())
                            )
                        }
                    }
                    repeat(9 - row.size) { if (byDate.size > 9) Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** La répartition du temps du mois par ressenti : une barre, puis les durées sur trois colonnes. */
@Composable
private fun SharesCard(sessions: List<SurfSessionWithRelations>) {
    val byFeel = FEEL_QUALITY_ORDER.map { i -> i to sessions.filter { feelIndexOf(it.session.rating) == i }.sumOf { sessionMinutes(it) } }.filter { it.second > 0 }
    if (byFeel.isEmpty()) return
    CarteRefonte {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                byFeel.forEach { (i, m) -> Box(Modifier.weight(m.toFloat()).fillMaxHeight().background(bandWordColor(SESSION_FEELS[i].second))) }
            }
            byFeel.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    row.forEach { (i, m) ->
                        Column(Modifier.weight(1f)) {
                            Text(durationHm(m), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = bandWordColor(SESSION_FEELS[i].second))
                            Text(tr(SESSION_FEELS[i].first), fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Le nom entier d'une direction simple (« Est ») ; les directions à trois lettres restent en lettres. */
private fun windDirectionName(cardinal: String): String = when (cardinal) {
    "N" -> tr("Nord"); "S" -> tr("Sud"); "E" -> tr("Est"); "O" -> tr("Ouest")
    "NE" -> tr("Nord-Est"); "NO" -> tr("Nord-Ouest"); "SE" -> tr("Sud-Est"); "SO" -> tr("Sud-Ouest")
    else -> SurfUnitsHelper.formatCardinalFr(cardinal)
}

/** La planche la plus surfée, toutes sessions confondues : son nom (les ex æquo ensemble), ses sessions et le total. */
internal class MostSurfed(val names: List<String>, val count: Int, val total: Int)

/** Au nombre de sessions, puis au temps dans l'eau ; null sans session avec une planche nommée. */
internal fun mostSurfed(sessions: List<SurfSessionWithRelations>): MostSurfed? {
    val named = sessions.filter { it.quiverBoard.model.isNotBlank() }
    val boards = named.groupBy { it.quiverBoard.id }.values
    val best = boards.maxWithOrNull(compareBy({ it.size }, { list -> list.sumOf { sessionMinutes(it) } })) ?: return null
    val minutes = best.sumOf { sessionMinutes(it) }
    val names = boards.filter { list -> list.size == best.size && list.sumOf { sessionMinutes(it) } == minutes }.map { boardName(it.first()) }
    return MostSurfed(names.sorted(), best.size, named.size)
}

/** Une ligne discrète : un constat du carnet, pas un conseil. */
@Composable
private fun MostSurfedCard(sessions: List<SurfSessionWithRelations>) {
    val most = mostSurfed(sessions) ?: return
    CarteRefonte {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(tr("Planche la plus surfée"), fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
            Text(
                most.names.joinToString(", ") + " · " + tr(if (most.count > 1) "{0} sessions sur {1}" else "{0} session sur {1}", most.count, most.total),
                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Refonte.texte()
            )
        }
    }
}

/** « Tes meilleures sessions » (Bon, Très bon, Parfait) : houle, vent, moment de la marée et planche. */
@Composable
private fun BestCard(sessions: List<SurfSessionWithRelations>) {
    val good = sessions.filter { feelIndexOf(it.session.rating) in 3..5 && it.condition.hasConditions }
    if (good.isEmpty()) return
    // Au bord seulement si toutes ces sessions l'ont : on ne mélange pas les deux mesures dans un même écart.
    val allShore = good.all { it.condition.shoreHeight != null }
    val heights = good.map { if (allShore) it.condition.shownHeight else it.condition.waveHeight }
    val periods = good.map { it.condition.wavePeriod.roundToInt() }
    val windDir = good.groupingBy { getCardinalDirection(it.condition.windDirection.toDouble()) }.eachCount().maxByOrNull { it.value }?.key
    val windAvg = good.map { it.condition.windSpeedKmh }.average().roundToInt()
    val moments = good.mapNotNull { tideMoment(it.condition.tidePhase, it.condition.tideNextHigh, it.condition.tideNextMin) }
    val moment = moments.groupingBy { it }.eachCount().maxByOrNull { it.value }
    val board = good.groupingBy { boardName(it) }.eachCount().maxByOrNull { it.value }
    CarteRefonte {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(tr("Tes meilleures sessions"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.grise())
            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                StatColumn(tr("Houle"), Modifier.weight(1f)) {
                    val low = dec(heights.min()); val high = dec(heights.max())
                    BigValue(if (low == high) low else "$low–$high", "m", 32)
                    if (!allShore) Text(tr("large"), fontSize = 11.sp, color = Refonte.grise())
                    Text(
                        if (periods.min() == periods.max()) "${periods.min()} s" else "${periods.min()} " + tr("à") + " ${periods.max()} s",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte()
                    )
                }
                ColumnDivider(76)
                StatColumn(tr("Vent"), Modifier.weight(1f)) {
                    BigValue("~$windAvg", "km/h", 32)
                    Text(windDir?.let { windDirectionName(it) }.orEmpty(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
                }
                ColumnDivider(76)
                StatColumn(tr("Marée"), Modifier.weight(1f)) {
                    Text(
                        when (moment?.key) { "low" -> tr("Basse"); "high" -> tr("Haute"); "mid" -> tr("Mi-marée"); else -> "–" },
                        fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), maxLines = 1, modifier = Modifier.padding(vertical = 7.dp)
                    )
                    if (moment != null) Text(tr("{0} fois sur {1}", moment.value, moments.size), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
                }
            }
            if (board != null) Text(
                tr("Planche") + " ${board.key} · " + tr("{0} sur {1}", board.value, good.size),
                fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.accent(), modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

/** Une session de la liste (maquette 12) : liseré de la couleur du ressenti, houle, vent, marée, note, planche. */
@Composable
private fun SessionRecapCard(session: SurfSessionWithRelations, onEdit: () -> Unit, onDelete: () -> Unit) {
    val start = epochMillisToLocalDateTime(session.session.startTime)
    val end = epochMillisToLocalDateTime(session.session.endTime)
    val feel = feelIndexOf(session.session.rating)
    val stripe = if (feel != null) bandWordColor(SESSION_FEELS[feel].second) else Color.Transparent
    val c = session.condition
    CarteRefonte {
        Column(
            modifier = Modifier.fillMaxWidth()
                .drawBehind { drawRect(stripe, size = Size(4.dp.toPx(), size.height)) }
                .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    buildAnnotatedString {
                        append(frenchShortDayName(start.date).capitalized() + " ${start.date.day} ")
                        withStyle(SpanStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())) {
                            // Le pic quand il porte un autre nom que le spot.
                            val spot = session.microSpot.parentSpotName
                            append(if (session.microSpot.name == spot) spot else "$spot · ${session.microSpot.name}")
                        }
                    },
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), modifier = Modifier.weight(1f)
                )
                if (feel != null) Text(tr(SESSION_FEELS[feel].first), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = stripe)
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                // La flèche est dessinée : la police embarquée ne l'a pas.
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text("${start.hour} h ${start.minute.toString().padStart(2, '0')}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
                    SettingsIcon(SettingsIcons.ArrowRight, Refonte.grise(), 14.dp, Modifier.padding(horizontal = 3.dp))
                    Text("${end.hour} h ${end.minute.toString().padStart(2, '0')}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
                }
                val forecast = c.forecastScore
                if (forecast != null) {
                    Text(tr("Prévu") + " ", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
                    Text(forecastLabel(forecast), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = bandWordColor(forecastBand(forecast)))
                }
            }
            if (!c.hasConditions) {
                Text(tr("Conditions non gardées (saisie à la main)."), fontSize = 12.5.sp, color = Refonte.grise(), modifier = Modifier.padding(top = 8.dp))
            } else {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val swellDir = SurfUnitsHelper.formatCardinalFr(getCardinalDirection(c.waveDirection.toDouble()))
                    RecapColumn(dec(c.shownHeight) + " m", (if (c.shoreHeight == null) tr("large") + " · " else "") + "${c.wavePeriod.roundToInt()} s", "$swellDir ${c.waveDirection}° · ${c.energyKj} kJ", Modifier.weight(1.12f))
                    ColumnDivider(36)
                    val windDir = SurfUnitsHelper.formatCardinalFr(getCardinalDirection(c.windDirection.toDouble()))
                    RecapColumn("$windDir ${c.windSpeedKmh}", "km/h", tr("vent"), Modifier.weight(0.9f))
                    ColumnDivider(36)
                    val word = tideDirectionWord(c.tidePhase, c.tideNextHigh)
                    val detail = listOfNotNull(tideDistanceLabel(c.tideNextHigh, c.tideNextMin), c.tideCoeff?.let { tr("coef") + " $it" }).joinToString(" · ")
                    RecapColumn(word?.let { tr(it) } ?: "", "", detail, Modifier.weight(1.3f))
                }
            }
            if (!session.session.comment.isNullOrBlank()) {
                Text(session.session.comment, fontSize = 13.5.sp, color = Refonte.texte().copy(alpha = 0.85f), modifier = Modifier.padding(top = 6.dp))
            }
            val media = session.session.mediaUri
            if (!media.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                SessionMediaView(media)
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(boardName(session), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.accent(), modifier = Modifier.weight(1f))
                IconeAction(SettingsIcons.Pen, tr("Modifier"), Refonte.grise(), onEdit)
                IconeAction(SettingsIcons.Bin, tr("Supprimer"), Refonte.grise(), onDelete)
            }
        }
    }
}

@Composable
private fun RecapColumn(value: String, unit: String, detail: String, modifier: Modifier) {
    Column(modifier) {
        Text(
            buildAnnotatedString {
                append(value)
                if (unit.isNotEmpty()) withStyle(SpanStyle(fontSize = 11.5.sp, color = Refonte.grise())) { append(" $unit") }
            },
            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (detail.isNotEmpty()) Text(detail, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium, color = Refonte.grise(), maxLines = 2)
    }
}
