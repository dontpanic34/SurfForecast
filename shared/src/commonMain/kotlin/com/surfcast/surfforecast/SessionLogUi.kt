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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.border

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
    // « ✕ » : ferme aussi le carnet quand la saisie en vient ; « ‹ » ([onDismiss]) y revient.
    onClose: () -> Unit = onDismiss,
    // Jours proposés : 0 = aujourd'hui, 1 = hier, 2 = avant-hier (seulement si l'app a gardé les conditions de ce jour).
    availableDayOffsets: List<Int> = listOf(0),
    initialDayOffset: Int = 0
) {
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
    var showOlder by remember { mutableStateOf(initialDayOffset >= 3) }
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
    val middle = (startMin + endMin) / 2
    val conditions = sessionWindowSummary(window, beachFacing, tidePhaseAt(kotlinx.datetime.LocalTime((middle / 60).coerceIn(0, 23), middle % 60), tideFor(dayOffset)))
    val tideWord = tideDirectionWord(conditions?.tidePhase, nextTideAfter(tideFor(dayOffset), middle)?.first)
    val forecastScore = windowForecastScore(window, ratingOf)
    val canSave = startTotal != null && spotPics.any { it.id == selectedMicroSpotId } && selectedQuiverId != null && feel != null

    PageRefonte(
        onDismissRequest = onDismiss,
        entete = {
            EnTetePage(
                spotName, onDismiss, onClose,
                onTitre = if (onSpotChange != null) ({ showSpotPicker = !showSpotPicker; spotQuery = "" }) else null,
                titreOuvert = showSpotPicker
            )
        },
        bas = {
            BoutonRefonte(tr("Enregistrer"), principal = true, actif = canSave, hauteur = 52.dp) {
                onSave(dayOffset, startMin, endMin, selectedMicroSpotId!!, selectedQuiverId!!, encodeFeel(feel!!), comment.ifBlank { null }, mediaUri, forecastScore)
                onDismiss()
            }
        }
    ) {
        // Choix du spot (titre touché) : favoris en puces, puis recherche dans tout le catalogue.
        if (showSpotPicker && onSpotChange != null) {
            fun choose(name: String) { showSpotPicker = false; spotQuery = ""; if (name != spotName) onSpotChange(name) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (favoriteSpots + spotName).distinct().forEach { name -> PuceRefonte(name, name == spotName) { choose(name) } }
            }
            OutlinedTextField(
                value = spotQuery, onValueChange = { spotQuery = it }, singleLine = true,
                placeholder = { Text(tr("Chercher un spot"), fontSize = 13.sp) }, modifier = Modifier.fillMaxWidth()
            )
            val q = spotQuery.trim()
            if (q.length >= 2) {
                val found = allSpotNames.filter { it.contains(q, ignoreCase = true) }.take(6)
                if (found.isEmpty()) Text(tr("Aucun spot trouvé"), fontSize = 13.sp, color = Refonte.grise())
                else CarteRefonte {
                    found.forEach { name ->
                        Text(name, fontSize = 15.sp, color = Refonte.texte(), modifier = Modifier.fillMaxWidth().clickable { choose(name) }.padding(horizontal = 14.dp, vertical = 11.dp))
                    }
                }
            }
        }
        // Plusieurs pics sur ce spot : on choisit lequel.
        if (spotPics.size > 1) {
            SectionLabel(tr("Pic"))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                spotPics.forEach { pic -> PuceRefonte(pic.name, pic.id == selectedMicroSpotId) { selectedMicroSpotId = pic.id } }
            }
        }
        if (showTips) JournalTipsCard(onDismiss = onDismissTips)

        // Jour : avant-hier, hier, aujourd'hui, ou plus tôt (jusqu'à 14 jours).
        val olderDays = availableDayOffsets.filter { it >= 3 }.sorted()
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(2, 1, 0).filter { it in availableDayOffsets }.forEach { off ->
                PuceRefonte(tr(dayOffsetLabel(off)), dayOffset == off && !showOlder, Modifier.weight(1f)) { dayOffset = off; showOlder = false; startTotal = null }
            }
            if (olderDays.isNotEmpty()) PuceRefonte(tr("Plus tôt"), showOlder || dayOffset >= 3, Modifier.weight(1f)) { showOlder = !showOlder }
        }
        if (olderDays.isNotEmpty() && (showOlder || dayOffset >= 3)) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                olderDays.forEach { off ->
                    val d = nowLocalDateTime().date.minus(off, kotlinx.datetime.DateTimeUnit.DAY)
                    PuceRefonte("${capital(frenchShortDayName(d))} ${d.day}", dayOffset == off) { dayOffset = off; showOlder = true; startTotal = null }
                }
            }
        }

        // Début et durée : heures et minutes (de 5 en 5) séparées ; on touche les chevrons ou on glisse sur le chiffre.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            fun moveStart(delta: Int) { startTotal = (startMin + delta).coerceIn(0, 1439 - 20) }
            fun moveDuration(delta: Int) { durationMin = (durationMin + delta).coerceIn(20, maxDuration) }
            TimeCard(tr("Début"), startMin, Modifier.weight(1f), ::moveStart)
            TimeCard(tr("Durée"), durationMin, Modifier.weight(1f), ::moveDuration)
        }

        // Conditions prévues sur le créneau.
        if (conditions != null) {
            CarteRefonte {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                    ConditionColumn(tr("Houle"), formatDecimal(conditions.height, 1).replace('.', ',') + " m", "${conditions.period} s", Modifier.weight(1f))
                    ConditionColumn(tr("Vent"), conditions.wind, conditions.windStrength.orEmpty(), Modifier.weight(1.15f))
                    ConditionColumn(tr("Marée"), tideWord?.let { tr(it) } ?: "–", "", Modifier.weight(1f))
                }
            }
        } else if (dayHours.isEmpty()) {
            Text(
                if (conditionsLoading(dayOffset)) tr("Chargement des conditions de ce jour…")
                else tr("Les conditions de ce jour n'ont pas été gardées : la session est enregistrée sans houle ni vent."),
                fontSize = 13.sp, color = Refonte.grise()
            )
        }

        // Planche : le nom, rien d'autre, quatre par rangée ; « + » pour en ajouter une.
        SectionLabel(tr("Planche"))
        (quiverBoards.map { it as QuiverBoard? } + listOf(null)).chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { board ->
                    if (board == null) PuceRefonte("+", showBoardField, Modifier.weight(1f)) { showBoardField = !showBoardField }
                    else PuceRefonte(capital(board.model), board.id == selectedQuiverId, Modifier.weight(1f)) { selectedQuiverId = board.id; showBoardField = false }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        if (showBoardField) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newBoard, onValueChange = { newBoard = it }, singleLine = true,
                    placeholder = { Text(tr("Nom de la planche"), fontSize = 13.sp) }, modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    val name = newBoard.trim()
                    if (name.isNotBlank()) {
                        val existing = quiverBoards.firstOrNull { it.model.equals(name, ignoreCase = true) }
                        if (existing != null) selectedQuiverId = existing.id else { pendingBoardName = name; onAddBoard(name) }
                        newBoard = ""; showBoardField = false
                    }
                }) { Text("OK", color = Refonte.accent()) }
            }
        }

        // Ressenti, avec la note prévue en face.
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)) {
            Text(tr("C'était comment ?"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.weight(1f))
            Text(tr("Prévu") + " ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise())
            if (forecastScore != null) Text(forecastLabel(forecastScore), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = bandWordColor(forecastBand(forecastScore)))
            else Text("…", fontSize = 14.sp, color = Refonte.grise())
        }
        SESSION_FEELS.indices.toList().chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { i -> FeelChoice(i, feel == i, Modifier.weight(1f)) { feel = i } }
            }
        }

        CarteRefonte {
            BasicTextField(
                value = comment, onValueChange = { comment = it },
                textStyle = LocalTextStyle.current.copy(fontSize = 15.sp, color = Refonte.texte()),
                cursorBrush = SolidColor(Refonte.accent()),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 68.dp).padding(horizontal = 14.dp, vertical = 12.dp),
                decorationBox = { field ->
                    Box {
                        if (comment.isEmpty()) Text(tr("Une note"), fontSize = 15.sp, color = Refonte.grise())
                        field()
                    }
                }
            )
        }
        if (openMediaPicker != null) {
            BoutonRefonte(tr(if (mediaUri == null) "Photo ou vidéo" else "1 média joint"), icone = SettingsIcons.Camera, hauteur = 44.dp, onClick = openMediaPicker)
        }
    }
}

private fun dayOffsetLabel(offset: Int): String = when (offset) {
    0 -> "Aujourd'hui"
    1 -> "Hier"
    else -> "Avant-hier"
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.padding(start = 2.dp))
}

/** « Début » ou « Durée » : les heures et les minutes, chacune avec son compteur. [onMove] reçoit des minutes. */
@Composable
private fun TimeCard(label: String, minutes: Int, modifier: Modifier, onMove: (Int) -> Unit) {
    CarteRefonte(modifier) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 5.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            TimeSpinner((minutes / 60).toString()) { onMove(60 * it) }
            Text("h", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.grise(), modifier = Modifier.padding(horizontal = 8.dp))
            TimeSpinner((minutes % 60).toString().padStart(2, '0')) { onMove(5 * it) }
        }
    }
}

/**
 * Un compteur : le chiffre au milieu, un chevron au-dessus et un en dessous. On touche un chevron (±1) ou on glisse verticalement sur le chiffre
 * (un cran tous les 14 dp, vers le haut = plus). [onStep] reçoit +1 ou −1 ; l'appelant décide de ce que vaut un cran.
 */
@Composable
internal fun TimeSpinner(text: String, onStep: (Int) -> Unit) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val stepPx = with(density) { 14.dp.toPx() }
    var acc by remember { mutableStateOf(0f) }
    // Le glissement reste branché d'une image à l'autre : il doit toujours appeler le dernier [onStep].
    val step by rememberUpdatedState(onStep)
    Column(modifier = Modifier.width(54.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        SpinnerArrow(SettingsIcons.ChevronUp) { step(1) }
        Text(
            text, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { acc = 0f },
                    onVerticalDrag = { change, dy ->
                        change.consume()
                        acc += dy
                        while (acc <= -stepPx) { step(1); acc += stepPx }
                        while (acc >= stepPx) { step(-1); acc -= stepPx }
                    }
                )
            }
        )
        SpinnerArrow(SettingsIcons.ChevronDown) { step(-1) }
    }
}

@Composable
private fun SpinnerArrow(icon: ImageVector, onClick: () -> Unit) {
    Box(Modifier.width(52.dp).fondChoix(false, 10.dp).clickable(onClick = onClick).padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
        ChevronTrait(icon, Refonte.accent(), 20.dp)
    }
}

@Composable
private fun ConditionColumn(label: String, value: String, detail: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.grise())
        Text(
            buildAnnotatedString {
                append(value)
                if (detail.isNotEmpty()) withStyle(SpanStyle(fontSize = 13.sp, color = Refonte.grise())) { append(" $detail") }
            },
            fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), textAlign = TextAlign.Center
        )
    }
}

/** Un ressenti : un point de sa couleur et son mot ; choisi, la puce prend sa couleur. */
@Composable
private fun FeelChoice(index: Int, chosen: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val (name, band) = SESSION_FEELS[index]
    val color = bandWordColor(band)
    val shape = RoundedCornerShape(12.dp)
    val look = if (chosen) Modifier.clip(shape).background(color.copy(alpha = 0.2f)).border(1.5.dp, color, shape) else Modifier.fondChoix(false)
    Row(
        modifier = modifier.then(look).clickable(onClick = onClick).defaultMinSize(minHeight = 44.dp).padding(horizontal = 3.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(tr(name), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 5.dp))
    }
}
