@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import kotlin.math.roundToInt
import com.surfcast.surfforecast.ui.theme.AppColors

// Familles de planches fixes : (id stocke en base, libelle affiche).
val BOARD_FAMILIES = listOf(
    "longboard" to "Longboard",
    "mousse" to "Mousse",
    "mid-length" to "Mid-length",
    "twin" to "Twin",
    "groveler" to "Groveler",
    "fish" to "Fish",
    "shortboard" to "Shortboard",
    "autre" to "Autre"
)

fun boardFamilyLabel(family: String): String = BOARD_FAMILIES.firstOrNull { it.first == family }?.second ?: family

@Composable
fun QuiverIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Silhouette de planche de surf : ovale allonge avec pointe en haut.
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.02f)
            cubicTo(w * 0.82f, h * 0.18f, w * 0.72f, h * 0.5f, w * 0.62f, h * 0.98f)
            cubicTo(w * 0.55f, h * 1.04f, w * 0.45f, h * 1.04f, w * 0.38f, h * 0.98f)
            cubicTo(w * 0.28f, h * 0.5f, w * 0.18f, h * 0.18f, w * 0.5f, h * 0.02f)
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = w * 0.07f))
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.18f),
            end = Offset(w * 0.5f, h * 0.88f),
            strokeWidth = w * 0.04f
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FamilySelector(selectedFamily: String?, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BOARD_FAMILIES.forEach { (id, label) -> PuceRefonte(label, id == selectedFamily) { onSelect(id) } }
    }
}

@Composable
private fun GearLabel(text: String) {
    Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise())
}

/** Pastilles à choix unique, sur plusieurs lignes si besoin : tout reste visible, rien ne se cache hors de l'écran. */
@Composable
internal fun PillRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val columns = when (options.size) {
        in 0..3 -> options.size.coerceAtLeast(1)
        4 -> 2
        else -> 3
    }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.withIndex().toList().chunked(columns).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowItems.forEach { (i, label) ->
                    val on = i == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (on) colors.primaryContainer else Color.Transparent)
                            .border(androidx.compose.foundation.BorderStroke(1.dp, if (on) colors.primary else colors.outlineVariant), RoundedCornerShape(10.dp))
                            .clickable { onSelect(i) }
                            .padding(horizontal = 6.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = if (on) colors.onPrimaryContainer else colors.onBackground
                        )
                    }
                }
                repeat(columns - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

/** Curseur de cote à la Alltroc : la valeur en grand (fraction, comme sur la planche), sa traduction décimale dessous. */
@Composable
private fun DimensionSlider(
    title: String,
    big: String,
    decimal: String,
    value: Int,
    range: IntRange,
    minLabel: String,
    maxLabel: String,
    onChange: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface.copy(alpha = 0.7f))
        Text(big, fontSize = 24.sp, color = colors.onSurface)
        Text(decimal, fontSize = 12.sp, color = colors.onSurface.copy(alpha = 0.65f))
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(range.first, range.last)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
            colors = SliderDefaults.colors(thumbColor = colors.primary, activeTrackColor = colors.primary, inactiveTrackColor = colors.outlineVariant, activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(minLabel, fontSize = 10.5.sp, color = colors.onSurface.copy(alpha = 0.55f))
            Text(maxLabel, fontSize = 10.5.sp, color = colors.onSurface.copy(alpha = 0.55f))
        }
    }
}

/** Barre de la fourchette recommandée sur une échelle de 15 à 90 litres. */
@Composable
private fun VolumeGauge(range: ClosedFloatingPointRange<Double>) {
    fun frac(v: Double) = ((v - 15.0) / 75.0).coerceIn(0.0, 1.0).toFloat()
    val start = frac(range.start)
    val end = frac(range.endInclusive).coerceAtLeast(start + 0.02f)
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Refonte.texte().copy(alpha = 0.12f))) {
        if (start > 0f) Spacer(modifier = Modifier.weight(start))
        Box(modifier = Modifier.weight(end - start).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(Refonte.Souligne))
        if (end < 1f) Spacer(modifier = Modifier.weight(1f - end))
    }
}

private fun volumeVerdict(volumeL: Double, range: ClosedFloatingPointRange<Double>): String = when {
    volumeL in range -> "Dans ta fourchette"
    volumeL > range.endInclusive -> "${formatFr(percentFromRecommended(volumeL, range.endInclusive), 0)} % au-dessus de ta fourchette"
    else -> "${formatFr(-percentFromRecommended(volumeL, range.start), 0)} % en dessous de ta fourchette"
}

/**
 * Mon matériel (maquette 13) : un seul chiffre de volume en gros, puis mon poids et mon âge (facultatif), puis mes planches.
 * Le détail (autres types de planche, calcul, pilotes pros de mon gabarit) est derrière « Aller plus loin ».
 * Le niveau vient du profil ; le volume ne définit jamais le niveau.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuiverScreen(
    quiverBoards: List<QuiverBoard>,
    surferLevel: String,
    body: BodyState,
    onBodyChanged: (BodyState) -> Unit,
    onAddBoard: (model: String, family: String, lengthLitrage: String, finSetup: String, volumeL: Double?, volumeEstimated: Boolean) -> Unit,
    onDeleteBoard: (QuiverBoard) -> Unit,
    onUpdateBoard: (QuiverBoard) -> Unit = {},
    onDismiss: () -> Unit,
    // « ✕ » : ferme aussi le carnet quand la page en vient ; « ‹ » ([onDismiss]) y revient.
    onClose: () -> Unit = onDismiss
) {
    val colors = MaterialTheme.colorScheme
    val levelIdx = volumeLevelIndex(surferLevel)
    fun rangeFamily(f: String?): String = when (f) {
        null, "mousse", "autre" -> "shortboard"
        "twin", "groveler" -> "fish"
        else -> f
    }
    // La famille du gros chiffre : celle choisie (ligne du détail, ou étoile d'une planche) ; à défaut, celle de la première planche.
    val mainFamily = rangeFamily(GearPrefs.mainFamily.ifBlank { quiverBoards.firstOrNull()?.family })
    val mainRange = recommendedVolumeRange(body, levelIdx, mainFamily)
    // L'étoile : la planche choisie ; à défaut, la première du type affiché.
    val mainBoard = quiverBoards.firstOrNull { it.id == GearPrefs.mainBoardId }
        ?: quiverBoards.firstOrNull { it.family != "mousse" && rangeFamily(it.family) == mainFamily }
    var showInfo by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }

    var showAddForm by remember { mutableStateOf(false) }
    var model by remember { mutableStateOf("") }
    var family by remember { mutableStateOf("shortboard") }
    var lengthIn by remember { mutableStateOf(68) }
    var widthEighths by remember { mutableStateOf(163) }
    var thicknessSixteenths by remember { mutableStateOf(40) }
    var exactText by remember { mutableStateOf("") }
    var finSetup by remember { mutableStateOf("") }
    var boardPendingDelete by remember { mutableStateOf<QuiverBoard?>(null) }
    var editingBoard by remember { mutableStateOf<QuiverBoard?>(null) }
    // Poids ou âge en cours de saisie : « weight », « age » ou null.
    var editingBody by remember { mutableStateOf<String?>(null) }

    fun resetForm() {
        model = ""; family = "shortboard"; lengthIn = 68; widthEighths = 163; thicknessSixteenths = 40; exactText = ""; finSetup = ""
        showAddForm = false; editingBoard = null
    }

    // Ouvre le formulaire rempli avec une planche déjà renseignée (cotes relues dans « 5'8 x 20 3/8 x 2 1/2 »).
    fun startEdit(b: QuiverBoard) {
        model = b.model; family = b.family; finSetup = b.finSetup
        val parts = b.lengthLitrage.split(" x ").map { it.trim() }
        parts.getOrNull(0)?.let { l ->
            val m = Regex("(\\d+)'(\\d+)").find(l)
            if (m != null) lengthIn = (m.groupValues[1].toInt() * 12 + m.groupValues[2].toInt()).coerceIn(60, 119)
        }
        parts.getOrNull(1)?.let { w -> parseInches(w)?.takeIf { it > 0.0 }?.let { widthEighths = (it * 8).roundToInt().coerceIn(136, 192) } }
        parts.getOrNull(2)?.let { t -> parseInches(t)?.takeIf { it > 0.0 }?.let { thicknessSixteenths = (it * 16).roundToInt().coerceIn(32, 64) } }
        exactText = if (b.volumeL != null && !b.volumeEstimated) formatFr(b.volumeL) else ""
        editingBoard = b; showAddForm = true
    }

    // Le formulaire a son propre défilement : il s'ouvre en haut, et la page retrouve sa place ensuite.
    val pageScroll = rememberScrollState()
    val formScroll = rememberScrollState()
    LaunchedEffect(showAddForm) { if (showAddForm) formScroll.scrollTo(0) }
    val back = { if (showAddForm) resetForm() else onDismiss() }

    PageRefonte(
        onDismissRequest = back,
        entete = { EnTetePage(tr("Mon matériel"), back, onClose) },
        defilement = if (showAddForm) formScroll else pageScroll,
        bas = if (showAddForm) null else ({
            BoutonRefonte("+ " + tr("Ajouter une planche"), principal = true, hauteur = 52.dp) { showAddForm = true }
        })
    ) {
        if (showAddForm) {
            CarteRefonte {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Nom vide : l'utilisateur écrit le nom de sa planche.
                OutlinedTextField(
                    value = model, onValueChange = { model = it },
                    placeholder = { Text("Nom de la planche (ex. Xero Gravity)", fontSize = 13.sp) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                GearLabel("Type de planche")
                FamilySelector(selectedFamily = family, onSelect = { family = it })

                val widthIn = widthEighths / 8.0
                val thicknessIn = thicknessSixteenths / 16.0
                DimensionSlider(
                    "Longueur", formatLengthFeet(lengthIn) + "\"",
                    "= ${formatFr(lengthIn * 2.54, 1)} cm · $lengthIn pouces", lengthIn, 60..119, "5'0\"", "9'11\""
                ) { lengthIn = it }
                DimensionSlider(
                    "Largeur", formatInchesFraction(widthEighths, 8) + "\"",
                    "= ${formatFr(widthIn, 3)} po · ${formatFr(widthIn * 2.54, 1)} cm", widthEighths, 136..192, "17\"", "24\""
                ) { widthEighths = it }
                DimensionSlider(
                    "Épaisseur", formatInchesFraction(thicknessSixteenths, 16) + "\"",
                    "= ${formatFr(thicknessIn, 3)} po · ${formatFr(thicknessIn * 2.54, 2)} cm", thicknessSixteenths, 32..64, "2\"", "4\""
                ) { thicknessSixteenths = it }

                GearLabel("Je connais le volume précis de ma planche")
                val typedExact = parseInches(exactText)
                OutlinedTextField(
                    value = exactText, onValueChange = { exactText = it },
                    placeholder = { Text("Ex. 31,5", fontSize = 12.sp) }, suffix = { Text("Litres") },
                    singleLine = true, isError = typedExact == null, modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Saisis-le tel qu'il est inscrit sur la planche : il remplace le calcul. Sinon, laisse vide : l'appli le calcule à partir des cotes.",
                    fontSize = 11.5.sp, color = colors.onSurface.copy(alpha = 0.6f)
                )

                val exact = typedExact?.takeIf { it > 0.0 }
                val estimated = estimateVolumeL(0.0, lengthIn.toDouble(), widthIn, thicknessIn, fillFactorFor(family))
                val volumeL = exact ?: estimated
                val isEstimated = exact == null
                volumeL?.let { v ->
                    val boardRange = recommendedVolumeRange(body, levelIdx, family)
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text((if (isEstimated) "≈ " else "") + formatFr(v) + " L", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                        Text(
                            if (isEstimated) "Calculé à partir des cotes (± 5 %)" else "Volume précis saisi par toi",
                            fontSize = 11.5.sp, color = colors.onSurface.copy(alpha = 0.65f)
                        )
                        if (boardRange != null) {
                            Text(volumeVerdict(v, boardRange) + ".", fontSize = 12.sp, color = colors.onSurface.copy(alpha = 0.75f))
                        }
                    }
                }

                GearLabel("Ailerons")
                OutlinedTextField(
                    value = finSetup, onValueChange = { finSetup = it },
                    placeholder = { Text("Twin, Thruster, Quad...", fontSize = 12.sp) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BoutonRefonte("Annuler", Modifier.weight(1f)) { resetForm() }
                        BoutonRefonte(if (editingBoard != null) "Enregistrer" else "Ajouter", Modifier.weight(1f), principal = true, actif = model.isNotBlank()) {
                            val dims = formatSliderDimensions(lengthIn, widthEighths, thicknessSixteenths)
                            val editing = editingBoard
                            if (editing != null) {
                                onUpdateBoard(editing.copy(model = model.trim(), family = family, lengthLitrage = dims, finSetup = finSetup.trim(), volumeL = volumeL, volumeEstimated = isEstimated && volumeL != null))
                            } else {
                                onAddBoard(model.trim(), family, dims, finSetup.trim(), volumeL, isEstimated && volumeL != null)
                            }
                            resetForm()
                        }
                    }
                }
            }
        } else {
            // --- Mon volume : un seul chiffre en gros ---
            CarteRefonte {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Ton volume"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise())
                        IconButton(onClick = { showInfo = !showInfo }, modifier = Modifier.size(32.dp)) {
                            Icon(SurfIcons.Info, contentDescription = "Comment ce volume est calculé", tint = Refonte.accent(), modifier = Modifier.size(18.dp))
                        }
                    }
                    if (mainRange != null) {
                        Text(
                            buildAnnotatedString {
                                append("${mainRange.start.roundToInt()} " + tr("à") + " ${mainRange.endInclusive.roundToInt()}")
                                withStyle(SpanStyle(fontSize = 24.sp)) { append(" L" + if (mainFamily == "longboard") " " + tr("et plus") else "") }
                            },
                            fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte()
                        )
                        VolumeGauge(mainRange)
                        Text(RECOMMENDATION_FAMILIES.firstOrNull { it.first == mainFamily }?.second.orEmpty(), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
                        if (body.ageYears <= 0) Text("Ajoute ton âge pour affiner.", fontSize = 12.sp, color = Refonte.accent())
                        Row(
                            modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(50)).clickable { showMore = !showMore }.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tr(if (showMore) "Masquer le détail" else "Aller plus loin"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.accent())
                            ChevronTrait(if (showMore) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, Refonte.accent(), 18.dp, Modifier.padding(start = 3.dp))
                        }
                    } else {
                        Text("Ajoute ton poids", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), modifier = Modifier.padding(top = 4.dp))
                        Text("Il suffit du poids pour voir ton volume conseillé.", fontSize = 13.sp, color = Refonte.grise())
                    }
                }
                if (showInfo) {
                    SeparateurCarte()
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Comment on l'a calculé", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
                Text("Volume = poids × ratio de ton niveau × petites corrections.", fontSize = 12.sp, color = Refonte.texte())
                Text(
                    "• Ratio de ton niveau (litres par kilo, shortboard) : débutant 0,66 · intermédiaire 0,48 · confirmé 0,41 · avancé 0,37 · expert 0,35.\n" +
                        "• Poids : les surfeurs légers ont besoin de plus de litres par kilo, jusqu'à +20 % à 55 kg, rien à partir de 85 kg.\n" +
                        "• Âge : aucune majoration jusqu'à 35 ans, puis un peu plus avec les années. Facultatif.\n" +
                        "• Forme : déduite de ton entraînement hors surf (profil).\n" +
                        "• Fish, twin, groveler : le shortboard + 1 à 2 L. Mid-length : 0,55 à 0,80 L par kilo. Longboard : 55 à 80 L et plus.",
                    fontSize = 12.sp, color = Refonte.texte()
                )
                Text(
                    "Vérifié sur les planches de pilotes pros de JS Industries (0,34 à 0,42 L/kg selon le poids). Une recommandation, pas une vérité : " +
                        "seul ton shaper connaît le bon volume pour toi. Le volume ne définit jamais ton niveau.",
                    fontSize = 11.5.sp, color = Refonte.grise()
                )
                    }
                }
                if (showMore && mainRange != null) {
                    SeparateurCarte()
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Touche une ligne pour l'afficher en haut.", fontSize = 12.sp, color = Refonte.grise(), modifier = Modifier.padding(horizontal = 6.dp))
                        RECOMMENDATION_FAMILIES.filter { it.first != "mousse" }.forEach { (fam, label) ->
                            recommendedVolumeRange(body, levelIdx, fam)?.let { r ->
                                val chosen = fam == mainFamily
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                        .background(if (chosen) Refonte.Souligne.copy(alpha = 0.18f) else Color.Transparent)
                                        .clickable { GearPrefs.chooseMainFamily(fam) }.padding(horizontal = 6.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, fontSize = 13.sp, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium, color = if (chosen) Refonte.texte() else Refonte.grise())
                                    Text(volumeRangeLabel(r, fam), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
                                }
                            }
                        }
                        val pros = nearestPros(mainFamily, body.weightKg)
                        if (pros.isNotEmpty()) {
                            Text("Des pros de ton gabarit (fiches JS Industries)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), modifier = Modifier.padding(start = 6.dp, top = 8.dp))
                            pros.forEach { pro ->
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${pro.name} · ${pro.weightKg} kg", fontSize = 12.5.sp, color = Refonte.grise())
                                    Text(formatFr(pro.volumeL) + " L", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
                                }
                            }
                        }
                    }
                }
            }

            // --- Poids et âge (facultatif) : une valeur inconnue n'est pas affichée ---
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BodyTile(tr("Poids"), body.weightKg, "kg", Modifier.weight(1f)) { editingBody = "weight" }
                BodyTile(tr("Âge"), body.ageYears, tr("ans"), Modifier.weight(1f)) { editingBody = "age" }
            }

            // --- Mes planches ---
            Text(tr("Mes planches"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.padding(start = 2.dp))
            if (quiverBoards.isEmpty()) {
                Text("Aucune planche pour l'instant. Ajoute ta première planche ci-dessous.", fontSize = 13.sp, color = Refonte.grise())
            }
            quiverBoards.forEach { board ->
                CarteRefonte {
                    Column(modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // La mousse n'est jamais la planche principale.
                            if (board.family != "mousse") {
                                val main = board.id == mainBoard?.id
                                IconeAction(if (main) SettingsIcons.StarFull else SettingsIcons.Star, "Principale", if (main) Refonte.Favori else Refonte.grise()) {
                                    GearPrefs.chooseMainBoard(board.id)
                                    GearPrefs.chooseMainFamily(rangeFamily(board.family))
                                }
                            } else Spacer(Modifier.width(10.dp))
                            Text(board.model, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), modifier = Modifier.weight(1f))
                            board.volumeL?.let { v ->
                                Text((if (board.volumeEstimated) "≈ " else "") + formatFr(v).removeSuffix(",0") + " L", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), modifier = Modifier.padding(end = 6.dp))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(boardFamilyLabel(board.family), fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = Refonte.grise(), modifier = Modifier.weight(1f).padding(start = 10.dp))
                            IconeAction(SettingsIcons.Pen, "Modifier", Refonte.grise()) { startEdit(board) }
                            IconeAction(SettingsIcons.Bin, "Supprimer", Refonte.grise()) { boardPendingDelete = board }
                        }
                    }
                }
            }
        }
    }

    editingBody?.let { which ->
        val weight = which == "weight"
        var text by remember(which) { mutableStateOf((if (weight) body.weightKg else body.ageYears).let { if (it > 0) it.toString() else "" }) }
        AlertDialog(
            onDismissRequest = { editingBody = null },
            title = { Text(if (weight) "Poids" else "Âge (facultatif)", fontSize = 18.sp) },
            text = {
                OutlinedTextField(
                    value = text, onValueChange = { v -> text = v.filter { it.isDigit() }.take(3) },
                    suffix = { Text(if (weight) "kg" else "ans") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val n = text.toIntOrNull() ?: 0
                    onBodyChanged(if (weight) body.copy(weightKg = n) else body.copy(ageYears = n))
                    editingBody = null
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { editingBody = null }) { Text("Annuler") } }
        )
    }

    boardPendingDelete?.let { board ->
        AlertDialog(
            onDismissRequest = { boardPendingDelete = null },
            title = { Text("Supprimer cette planche ?") },
            text = { Text("${board.model} sera retirée de ton matériel. Si elle a déjà servi dans une session, elle reste visible dans ton journal.") },
            confirmButton = {
                TextButton(onClick = { onDeleteBoard(board); boardPendingDelete = null }) { Text("Supprimer", color = AppColors.WindHigh) }
            },
            dismissButton = { TextButton(onClick = { boardPendingDelete = null }) { Text("Annuler") } }
        )
    }
}

@Composable
private fun BodyTile(label: String, value: Int, unit: String, modifier: Modifier, onClick: () -> Unit) {
    CarteRefonte(modifier) {
        Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.weight(1f))
            if (value > 0) Text(
                buildAnnotatedString {
                    append(value.toString())
                    withStyle(SpanStyle(fontSize = 12.sp, color = Refonte.grise())) { append(" $unit") }
                },
                fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), maxLines = 1
            )
            SettingsIcon(SettingsIcons.Pen, Refonte.grise(), 19.dp, Modifier.padding(start = 10.dp))
        }
    }
}
