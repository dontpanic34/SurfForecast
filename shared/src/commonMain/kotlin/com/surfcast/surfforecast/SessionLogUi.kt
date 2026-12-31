@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import kotlinx.datetime.minus
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import com.surfcast.surfforecast.ui.theme.AppColors

@Composable
fun JournalIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f)
        drawRoundRect(
            color = color,
            size = Size(w * 0.8f, h * 0.9f),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.1f, h * 0.05f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f),
            style = stroke
        )
        val lineY = listOf(0.38f, 0.55f, 0.72f)
        lineY.forEach { fraction ->
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(w * 0.28f, h * fraction),
                end = androidx.compose.ui.geometry.Offset(w * 0.72f, h * fraction),
                strokeWidth = w * 0.06f
            )
        }
    }
}

@Composable
private fun PillSelector(
    label: String,
    options: List<Pair<Long, String>>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onSurfaceColor: Color,
    primaryColor: Color,
    onAddNew: ((String) -> Unit)? = null,
    addPrompt: String = "",
    emptyHint: String? = null
) {
    var showAddField by remember { mutableStateOf(false) }
    var newValue by remember { mutableStateOf("") }
    val pillShape = RoundedCornerShape(50)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = onSurfaceColor.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(4.dp))

        if (options.isEmpty() && onAddNew == null && emptyHint != null) {
            Text(text = emptyHint, fontSize = 12.sp, color = onSurfaceColor.copy(alpha = 0.5f))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { (id, text) ->
                val isSelected = id == selectedId
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .clip(pillShape)
                        .background(if (isSelected) primaryColor.copy(alpha = 0.2f) else onSurfaceColor.copy(alpha = 0.08f))
                        .clickable { onSelect(id) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = text, fontSize = 12.sp, color = if (isSelected) primaryColor else onSurfaceColor, maxLines = 1)
                }
            }
            if (onAddNew != null) {
                Box(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(onSurfaceColor.copy(alpha = 0.08f))
                        .clickable { showAddField = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = "+ Ajouter", fontSize = 12.sp, color = onSurfaceColor)
                }
            }
        }
        if (showAddField && onAddNew != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newValue,
                    onValueChange = { newValue = it },
                    placeholder = { Text(addPrompt, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    val trimmed = newValue.trim()
                    if (trimmed.isNotBlank()) {
                        val existing = options.firstOrNull { it.second.equals(trimmed, ignoreCase = true) }
                        if (existing != null) {
                            onSelect(existing.first)
                        } else {
                            onAddNew(trimmed)
                        }
                        newValue = ""
                        showAddField = false
                    }
                }) {
                    Text("OK")
                }
            }
        }
    }
}

@Composable
private fun HourRangeSelector(
    label: String,
    selectedHour: Int?,
    onSelect: (Int) -> Unit,
    onSurfaceColor: Color,
    primaryColor: Color
) {
    val pillShape = RoundedCornerShape(50)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = onSurfaceColor.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (0..23).forEach { hour ->
                val isSelected = hour == selectedHour
                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .clip(pillShape)
                        .background(if (isSelected) primaryColor.copy(alpha = 0.2f) else onSurfaceColor.copy(alpha = 0.08f))
                        .clickable { onSelect(hour) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = "${hour}h", fontSize = 12.sp, color = if (isSelected) primaryColor else onSurfaceColor)
                }
            }
        }
    }
}

@Composable
private fun StarRating(rating: Int, onRatingChanged: (Int) -> Unit) {
    Row {
        (1..5).forEach { star ->
            Text(
                text = if (star <= rating) "★" else "☆",
                fontSize = 26.sp,
                color = if (star <= rating) AppColors.WindHigh else Color.Gray,
                modifier = Modifier
                    .clickable { onRatingChanged(star) }
                    .padding(end = 4.dp)
            )
        }
    }
}

private fun hm(min: Int): String = (min / 60).toString() + " h " + (min % 60).toString().padStart(2, '0')

private fun durationLabel(min: Int): String = if (min < 60) "$min min" else (min / 60).toString() + " h" + (if (min % 60 != 0) " " + (min % 60).toString().padStart(2, '0') else "")

private fun capital(s: String): String = s.replaceFirstChar { it.uppercase() }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SessionLogEntryDialog(
    spotName: String,
    // Par jour (0 = aujourd'hui, 1 = hier, 2 = avant-hier) : les heures prévues, la marée et le soleil.
    hoursFor: (Int) -> List<HourlyUiModel>,
    // Un jour sans prévision gardée : demande les conditions passées (réseau) ; en attendant, on affiche « chargement ».
    onNeedConditions: (Int) -> Unit = {},
    conditionsLoading: (Int) -> Boolean = { false },
    tideFor: (Int) -> DailyTideInfo?,
    sunFor: (Int) -> DailySunInfo?,
    ratingOf: (HourlyUiModel) -> SlotRating,
    beachFacing: Int?,
    nowHour: Int,
    quiverBoards: List<QuiverBoard>,
    onAddBoard: (name: String) -> Unit,
    microSpots: List<MicroSpot>,
    onAddMicroSpot: (name: String) -> Unit,
    // false tant que les pics du spot choisi ne sont pas lus (on ne crée pas de pic par défaut en attendant).
    microSpotsReady: Boolean = true,
    // Choix du spot de la session en touchant le titre : favoris, puis recherche dans tout le catalogue. null = titre fixe.
    favoriteSpots: List<String> = emptyList(),
    allSpotNames: List<String> = emptyList(),
    onSpotChange: ((String) -> Unit)? = null,
    onUpdateMicroSpot: (MicroSpot) -> Unit = {},
    // Astuces affichées en tête la première fois qu'on ouvre le journal.
    showTips: Boolean = false,
    onDismissTips: () -> Unit = {},
    onSave: (dayOffset: Int, startMin: Int, endMin: Int, microSpotId: Long, quiverId: Long, rating: Int, comment: String?, mediaUri: String?, forecastScore: Int?) -> Unit,
    onDismiss: () -> Unit,
    // Jours proposés : 0 = aujourd'hui, 1 = hier, 2 = avant-hier (seulement si l'app a gardé les conditions de ce jour).
    availableDayOffsets: List<Int> = listOf(0),
    initialDayOffset: Int = 0
) {
    val colors = MaterialTheme.colorScheme

    var dayOffset by remember { mutableStateOf(initialDayOffset) }
    // Heure de début en minutes depuis minuit (réglable de 5 en 5).
    var startTotal by remember { mutableStateOf<Int?>(null) }
    var durationMin by remember { mutableStateOf(80) }
    var selectedQuiverId by remember { mutableStateOf<Long?>(null) }
    var feel by remember { mutableStateOf<Int?>(null) }
    var comment by remember { mutableStateOf("") }
    var mediaUri by remember { mutableStateOf<String?>(null) }
    var showBoardField by remember { mutableStateOf(false) }
    var newBoard by remember { mutableStateOf("") }
    var pendingBoardName by remember { mutableStateOf<String?>(null) }
    var selectedMicroSpotId by remember { mutableStateOf<Long?>(null) }
    var askedDefaultFor by remember { mutableStateOf<String?>(null) }
    var showSpotPicker by remember { mutableStateOf(false) }
    var spotQuery by remember { mutableStateOf("") }
    // Seulement les pics du spot choisi (la liste peut encore être celle du spot d'avant pendant un instant).
    // Jamais deux pastilles du même nom, même si le stockage en contenait.
    val spotPics = microSpots.filter { it.parentSpotName == spotName }.distinctBy { it.picKey() }

    val dayHours = hoursFor(dayOffset)
    // Jour sans conditions (jour passé, ou autre spot que celui affiché) : on les demande.
    LaunchedEffect(spotName, dayOffset, dayHours.isEmpty()) { if (dayHours.isEmpty()) onNeedConditions(dayOffset) }
    val sun = sunFor(dayOffset)
    val cells = remember(dayHours, sun) { buildTimeCells(dayHours, sun) }

    // Heure de début par défaut : aujourd'hui, 2 h avant maintenant ; les autres jours, une heure après le lever.
    LaunchedEffect(dayOffset, dayHours.size) {
        if (startTotal == null || (startTotal!! / 60) !in dayHours.map { it.rawTime.hour }) {
            val sunrise = sun?.sunrise?.hour ?: 7
            startTotal = (if (dayOffset == 0) (nowHour - 2).coerceIn(sunrise, 22) else (sunrise + 1).coerceIn(0, 22)) * 60
        }
    }
    // Un seul banc, ou aucun : on ne le demande pas ; on en crée un au nom du spot et on le choisit.
    LaunchedEffect(spotName, spotPics, microSpotsReady) {
        if (!microSpotsReady) return@LaunchedEffect
        if (spotPics.isEmpty() && askedDefaultFor != spotName) { askedDefaultFor = spotName; onAddMicroSpot(spotName) }
        if (selectedMicroSpotId == null || spotPics.none { it.id == selectedMicroSpotId }) selectedMicroSpotId = spotPics.firstOrNull()?.id
    }
    // Une planche tout juste ajoutée : on la choisit dès qu'elle apparaît.
    LaunchedEffect(quiverBoards, pendingBoardName) {
        val pending = pendingBoardName
        if (pending != null) {
            quiverBoards.firstOrNull { it.model.equals(pending, ignoreCase = true) }?.let { selectedQuiverId = it.id; pendingBoardName = null }
        } else if (selectedQuiverId == null || quiverBoards.none { it.id == selectedQuiverId }) {
            selectedQuiverId = quiverBoards.firstOrNull()?.id
        }
    }

    val openMediaPicker = rememberMediaPicker { mediaUri = it }

    val startMin = startTotal ?: 480
    val maxDuration = (minOf(300, 1439 - startMin) / 5 * 5).coerceAtLeast(20)
    if (durationMin > maxDuration) durationMin = maxDuration
    val endMin = startMin + durationMin
    val window = sessionWindowHours(dayHours, startMin, endMin)
    val sentence = sessionSentence(window, beachFacing, tidePhaseAt(kotlinx.datetime.LocalTime(((startMin + endMin) / 2 / 60).coerceIn(0, 23), (startMin + endMin) / 2 % 60), tideFor(dayOffset)))
    val forecastScore = windowForecastScore(window, ratingOf)
    val canSave = startTotal != null && spotPics.any { it.id == selectedMicroSpotId } && selectedQuiverId != null && feel != null

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 760.dp).clip(RoundedCornerShape(16.dp)),
            color = colors.surface
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false).clip(RoundedCornerShape(8.dp))
                            .then(if (onSpotChange != null) Modifier.clickable { showSpotPicker = !showSpotPicker; spotQuery = "" } else Modifier)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Session") + " · " + spotName, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = colors.onSurface, modifier = Modifier.weight(1f, fill = false))
                        if (onSpotChange != null) ChevronTrait(if (showSpotPicker) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, colors.onSurface)
                    }
                    Text("✕", fontSize = 16.sp, color = colors.onSurfaceVariant, modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onDismiss).padding(horizontal = 8.dp, vertical = 2.dp))
                }
                // Choix du spot (titre touché) : favoris en pastilles, puis recherche dans tout le catalogue.
                if (showSpotPicker && onSpotChange != null) {
                    fun choose(name: String) { showSpotPicker = false; spotQuery = ""; if (name != spotName) onSpotChange(name) }
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        (favoriteSpots + spotName).distinct().forEach { name ->
                            val on = name == spotName
                            Text(
                                name, fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, maxLines = 1,
                                color = if (on) colors.onPrimary else colors.onSurface,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) colors.primary else colors.surfaceVariant)
                                    .clickable { choose(name) }.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = spotQuery, onValueChange = { spotQuery = it }, singleLine = true,
                        placeholder = { Text(tr("Chercher un spot"), fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    )
                    val q = spotQuery.trim()
                    if (q.length >= 2) {
                        val found = allSpotNames.filter { it.contains(q, ignoreCase = true) }.take(6)
                        if (found.isEmpty()) Text(tr("Aucun spot trouvé"), fontSize = 12.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                        found.forEach { name ->
                            Text(
                                name, fontSize = 14.sp, color = colors.onSurface,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { choose(name) }.padding(horizontal = 6.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
                // Plusieurs pics sur ce spot : on choisit lequel.
                if (spotPics.size > 1) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(tr("PIC"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        spotPics.forEach { pic ->
                            val on = pic.id == selectedMicroSpotId
                            Text(
                                pic.name, fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, maxLines = 1,
                                color = if (on) colors.onPrimary else colors.onSurface,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) colors.primary else colors.surfaceVariant)
                                    .clickable { selectedMicroSpotId = pic.id }.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                if (showTips) {
                    Spacer(modifier = Modifier.height(8.dp))
                    JournalTipsCard(onDismiss = onDismissTips)
                }

                // Jour
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSegments(
                    listOf(2, 1, 0).filter { it in availableDayOffsets }.map { it.toString() to dayOffsetLabel(it) },
                    dayOffset.toString()
                ) { dayOffset = it.toInt(); startTotal = null }
                // Les jours plus anciens (jusqu'à 14 jours), seulement si l'appli en a gardé les conditions.
                val olderDays = availableDayOffsets.filter { it >= 3 }.sorted()
                if (olderDays.isNotEmpty()) {
                    var showOlder by remember { mutableStateOf(dayOffset >= 3) }
                    Row(
                        modifier = Modifier.padding(top = 6.dp).clip(RoundedCornerShape(50)).clickable { showOlder = !showOlder }.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Jours plus anciens"), fontSize = 12.sp, color = colors.primary)
                        ChevronTrait(if (showOlder) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, colors.primary)
                    }
                    if (showOlder) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            olderDays.forEach { off ->
                                val d = nowLocalDateTime().date.minus(off, kotlinx.datetime.DateTimeUnit.DAY)
                                val on = dayOffset == off
                                Text(
                                    "${frenchShortDayName(d)} ${d.day}", fontSize = 13.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Normal,
                                    color = if (on) colors.primary else colors.onSurface,
                                    modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) colors.primary.copy(alpha = 0.15f) else colors.surfaceVariant)
                                        .clickable { dayOffset = off; startTotal = null }.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Début : deux compteurs (heure, minutes de 5 en 5) ; on touche les chevrons ou on glisse sur le chiffre.
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("DÉBUT"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant, modifier = Modifier.width(56.dp))
                    TimeSpinner((startMin / 60).toString()) { d -> startTotal = (startMin + 60 * d).coerceIn(0, 1439 - 20) }
                    Text(":", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colors.onSurface, modifier = Modifier.padding(horizontal = 6.dp))
                    TimeSpinner((startMin % 60).toString().padStart(2, '0')) { d -> startTotal = (startMin + 5 * d).coerceIn(0, 1439 - 20) }
                    Text(tr("Fin") + " " + hm(endMin), fontSize = 12.sp, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                }

                // Durée
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr("DURÉE"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                    Text(durationLabel(durationMin), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = colors.onSurface)
                }
                if (maxDuration > 20) {
                    Slider(
                        value = durationMin.toFloat(),
                        onValueChange = { durationMin = ((it / 5f).roundToInt() * 5).coerceIn(20, maxDuration) },
                        valueRange = 20f..maxDuration.toFloat(),
                        steps = ((maxDuration - 20) / 5 - 1).coerceAtLeast(0),
                        colors = SliderDefaults.colors(activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent),
                        modifier = Modifier.height(28.dp)
                    )
                }
                Text(
                    tr("de") + " " + hm(startMin) + " " + tr("à") + " " + hm(endMin),
                    fontSize = 12.sp, color = colors.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                // Planche : le nom, rien d'autre
                Spacer(modifier = Modifier.height(10.dp))
                Text(tr("PLANCHE"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quiverBoards.forEach { board ->
                        val on = board.id == selectedQuiverId
                        Text(
                            capital(board.model), fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, maxLines = 1,
                            color = if (on) colors.onPrimary else colors.onSurface,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) colors.primary else colors.surfaceVariant)
                                .clickable { selectedQuiverId = board.id; showBoardField = false }.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        "+ " + tr("Planche"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.primary,
                        modifier = Modifier.clip(RoundedCornerShape(50)).border(1.5.dp, colors.primary, RoundedCornerShape(50))
                            .clickable { showBoardField = !showBoardField }.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                if (showBoardField) {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newBoard, onValueChange = { newBoard = it }, singleLine = true,
                            placeholder = { Text(tr("Nom de la planche"), fontSize = 12.sp) }, modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            val name = newBoard.trim()
                            if (name.isNotBlank()) {
                                val existing = quiverBoards.firstOrNull { it.model.equals(name, ignoreCase = true) }
                                if (existing != null) selectedQuiverId = existing.id else { pendingBoardName = name; onAddBoard(name) }
                                newBoard = ""; showBoardField = false
                            }
                        }) { Text("OK") }
                    }
                }

                // Conditions prévues sur le créneau, puis Prévu / Vécu
                if (dayHours.isEmpty()) {
                    Text(
                        if (conditionsLoading(dayOffset)) tr("Chargement des conditions de ce jour…")
                        else tr("Les conditions de ce jour n'ont pas été gardées : la session est enregistrée sans houle ni vent."),
                        fontSize = 12.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (sentence != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        sentence, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = colors.onSurface,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.surfaceVariant).padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row {
                        Text(tr("Prévu") + " ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurfaceVariant)
                        if (forecastScore != null) Text(forecastLabel(forecastScore), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = bandWordColor(forecastBand(forecastScore)))
                        else Text("…", fontSize = 13.sp, color = colors.onSurfaceVariant)
                    }
                    Row {
                        Text(tr("Vécu") + " ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurfaceVariant)
                        val f = feel
                        if (f != null) Text(tr(SESSION_FEELS[f].first), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = bandWordColor(SESSION_FEELS[f].second))
                        else Text("…", fontSize = 13.sp, color = colors.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    SESSION_FEELS.forEachIndexed { i, (name, band) ->
                        val on = feel == i
                        val predicted = forecastScore != null && forecastBand(forecastScore) == band
                        Text(
                            tr(name), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                            color = if (on) band.onColor() else colors.onSurfaceVariant,
                            modifier = Modifier.clip(RoundedCornerShape(50))
                                .background(if (on) band.color() else colors.surfaceVariant)
                                .border(if (predicted && !on) 2.dp else 1.dp, if (on) Color.White else band.color().copy(alpha = if (predicted) 1f else 0.4f), RoundedCornerShape(50))
                                .clickable { feel = i }.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = comment, onValueChange = { comment = it }, singleLine = true,
                    placeholder = { Text(tr("Une note perso (facultatif)"), fontSize = 12.5.sp) },
                    modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                if (openMediaPicker != null) {
                    TextButton(onClick = openMediaPicker) {
                        Text(if (mediaUri == null) tr("Ajouter photo / video") else tr("1 media joint"), fontSize = 12.5.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSave(dayOffset, startMin, endMin, selectedMicroSpotId!!, selectedQuiverId!!, encodeFeel(feel!!), comment.ifBlank { null }, mediaUri, forecastScore)
                        onDismiss()
                    },
                    enabled = canSave, modifier = Modifier.fillMaxWidth()
                ) { Text(tr("Enregistrer")) }
            }
        }
    }
}

private fun dayOffsetLabel(offset: Int): String = when (offset) {
    0 -> "Aujourd'hui"
    1 -> "Hier"
    else -> "Avant-hier"
}

/**
 * Un compteur : le chiffre au milieu, un chevron au-dessus et un en dessous. On touche une flèche (±1) ou on glisse verticalement sur le chiffre
 * (un cran tous les 14 dp, vers le haut = plus). [onStep] reçoit +1 ou −1 ; l'appelant décide de ce que vaut un cran.
 */
@Composable
internal fun TimeSpinner(text: String, onStep: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val density = androidx.compose.ui.platform.LocalDensity.current
    val stepPx = with(density) { 14.dp.toPx() }
    var acc by remember { mutableStateOf(0f) }
    Column(
        modifier = Modifier.width(56.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceVariant),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().clickable { onStep(1) }.padding(vertical = 3.dp), contentAlignment = Alignment.Center) { ChevronTrait(SettingsIcons.ChevronUp, colors.primary) }
        Text(
            text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colors.onSurface,
            modifier = Modifier.pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { acc = 0f },
                    onVerticalDrag = { change, dy ->
                        change.consume()
                        acc += dy
                        while (acc <= -stepPx) { onStep(1); acc += stepPx }
                        while (acc >= stepPx) { onStep(-1); acc -= stepPx }
                    }
                )
            }.padding(horizontal = 6.dp)
        )
        Box(Modifier.fillMaxWidth().clickable { onStep(-1) }.padding(vertical = 3.dp), contentAlignment = Alignment.Center) { ChevronTrait(SettingsIcons.ChevronDown, colors.primary) }
    }
}
