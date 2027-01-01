@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val LENGTHS = 60..119
private val WIDTHS = 136..192
private val THICKNESSES = 32..64

/** La saisie du formulaire de planche (ajout et modification) : cotes en pouces, huitièmes et seizièmes. */
internal class BoardDraft {
    var model by mutableStateOf("")
    var family by mutableStateOf("shortboard")
    var lengthIn by mutableStateOf(68)
    var widthEighths by mutableStateOf(163)
    var thicknessSixteenths by mutableStateOf(40)
    var exactText by mutableStateOf("")
    var finSetup by mutableStateOf("")
    var editing by mutableStateOf<QuiverBoard?>(null)
        private set

    private val typed: Double? get() = parseInches(exactText)
    val exactUnreadable: Boolean get() = typed == null
    private val exact: Double? get() = typed?.takeIf { it > 0.0 }
    val volumeL: Double?
        get() = exact ?: estimateVolumeL(0.0, lengthIn.toDouble(), widthEighths / 8.0, thicknessSixteenths / 16.0, fillFactorFor(family))
    val volumeEstimated: Boolean get() = exact == null && volumeL != null
    val dimensions: String get() = formatSliderDimensions(lengthIn, widthEighths, thicknessSixteenths)

    fun reset() {
        model = ""; family = "shortboard"; lengthIn = 68; widthEighths = 163; thicknessSixteenths = 40; exactText = ""; finSetup = ""
        editing = null
    }

    /** Reprend une planche déjà renseignée (cotes relues dans « 5'8 x 20 3/8 x 2 1/2 »). */
    fun load(b: QuiverBoard) {
        reset()
        model = b.model; family = b.family; finSetup = b.finSetup
        val parts = b.lengthLitrage.split(" x ").map { it.trim() }
        parts.getOrNull(0)?.let { l ->
            val m = Regex("(\\d+)'(\\d+)").find(l)
            if (m != null) lengthIn = (m.groupValues[1].toInt() * 12 + m.groupValues[2].toInt()).coerceIn(LENGTHS)
        }
        parts.getOrNull(1)?.let { w -> parseInches(w)?.takeIf { it > 0.0 }?.let { widthEighths = (it * 8).roundToInt().coerceIn(WIDTHS) } }
        parts.getOrNull(2)?.let { t -> parseInches(t)?.takeIf { it > 0.0 }?.let { thicknessSixteenths = (it * 16).roundToInt().coerceIn(THICKNESSES) } }
        exactText = if (b.volumeL != null && !b.volumeEstimated) formatFr(b.volumeL) else ""
        editing = b
    }
}

/** Le formulaire (maquette « Écrans restants », planche A) : nom, type, trois curseurs, volume précis, ailerons. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ColumnScope.BoardFormFields(draft: BoardDraft) {
    var showExactHelp by remember { mutableStateOf(false) }

    // Nom vide : l'utilisateur écrit le nom de sa planche.
    ChampRefonte(draft.model, { draft.model = it }, "Nom de la planche (ex. Xero Gravity)")

    LabelChamp("Type de planche")
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Quatre par ligne comme la maquette ; deux quand le texte est grand, pour qu'aucun nom ne soit coupé.
        val columns = if (maxWidth / LocalDensity.current.fontScale >= 320.dp) 4 else 2
        // Écran étroit : un peu plus petit, pour que « Shortboard » tienne.
        val narrow = columns == 4 && maxWidth < 360.dp
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BOARD_FAMILIES.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { (id, label) ->
                        PuceRefonte(label, id == draft.family, Modifier.weight(1f), if (narrow) 13.sp else 14.sp, if (narrow) 2.dp else 6.dp) { draft.family = id }
                    }
                }
            }
        }
    }

    CarteRefonte {
        LigneCote(
            "Longueur", "${formatFr(draft.lengthIn * 2.54, 1)} cm · ${draft.lengthIn} pouces",
            formatLengthFeet(draft.lengthIn) + "\"", draft.lengthIn, LENGTHS, "5'0\"", "9'11\""
        ) { draft.lengthIn = it }
        SeparateurCarte()
        val widthIn = draft.widthEighths / 8.0
        LigneCote(
            "Largeur", "${formatFr(widthIn, 3)} po · ${formatFr(widthIn * 2.54, 1)} cm",
            formatInchesFraction(draft.widthEighths, 8) + "\"", draft.widthEighths, WIDTHS, "17\"", "24\""
        ) { draft.widthEighths = it }
        SeparateurCarte()
        val thicknessIn = draft.thicknessSixteenths / 16.0
        LigneCote(
            "Épaisseur", "${formatFr(thicknessIn, 3)} po · ${formatFr(thicknessIn * 2.54, 2)} cm",
            formatInchesFraction(draft.thicknessSixteenths, 16) + "\"", draft.thicknessSixteenths, THICKNESSES, "2\"", "4\""
        ) { draft.thicknessSixteenths = it }
    }

    // L'explication du volume précis est derrière le « i » : toute la ligne se touche.
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .clickable(onClickLabel = tr("Explication")) { showExactHelp = !showExactHelp }.padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Je connais le volume précis de ma planche", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.weight(1f, fill = false))
        Icon(SurfIcons.Info, contentDescription = tr("Explication"), tint = Refonte.accent(), modifier = Modifier.padding(start = 6.dp).size(18.dp))
    }
    if (showExactHelp) Text(
        "Saisis-le tel qu'il est inscrit sur la planche : il remplace le calcul. Sinon, laisse vide : l'appli le calcule à partir des cotes.",
        fontSize = 12.5.sp, color = Refonte.grise(), modifier = Modifier.padding(horizontal = 2.dp)
    )
    ChampRefonte(
        draft.exactText, { draft.exactText = it }, "Ex. 31,5", suffix = "Litres", error = draft.exactUnreadable,
        keyboard = KeyboardType.Decimal
    )

    LabelChamp("Ailerons")
    ChampRefonte(draft.finSetup, { draft.finSetup = it }, "Twin, Thruster, Quad...")
}

/** Le bas fixe du formulaire : le volume et son verdict, puis Annuler et Ajouter (ou Enregistrer). */
@Composable
internal fun BoardFormBottom(draft: BoardDraft, range: ClosedFloatingPointRange<Double>?, onCancel: () -> Unit, onConfirm: () -> Unit) {
    draft.volumeL?.let { v ->
        CarteRefonte(Modifier.padding(bottom = 8.dp)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    buildAnnotatedString {
                        append((if (draft.volumeEstimated) "≈ " else "") + formatFr(v))
                        withStyle(SpanStyle(fontSize = 20.sp)) { append(" L") }
                    },
                    fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte()
                )
                Text(
                    if (draft.volumeEstimated) "Calculé à partir des cotes (± 5 %)" else "Volume précis saisi par toi",
                    fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = Refonte.grise()
                )
                if (range != null) Text(
                    volumeVerdict(v, range) + ".", fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    color = if (v !in range) Refonte.texte() else if (isDarkSurfaceTheme()) Color(0xFF6FD3A5) else Color(0xFF1B7A53)
                )
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BoutonRefonte("Annuler", Modifier.weight(1f), hauteur = 50.dp, onClick = onCancel)
        BoutonRefonte(
            if (draft.editing != null) "Enregistrer" else "Ajouter", Modifier.weight(1.4f),
            principal = true, actif = draft.model.isNotBlank(), hauteur = 50.dp, onClick = onConfirm
        )
    }
}

@Composable
private fun LabelChamp(text: String) {
    Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.padding(horizontal = 2.dp))
}

/** Un champ de saisie au style de la refonte, avec son exemple quand il est vide. */
@Composable
private fun ChampRefonte(
    value: String, onChange: (String) -> Unit, placeholder: String,
    suffix: String? = null, error: Boolean = false, keyboard: KeyboardType = KeyboardType.Text
) {
    val dark = isDarkSurfaceTheme()
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
    val border = when {
        error -> colors.error
        dark -> Color(0xFF2A5566)
        else -> colors.outlineVariant
    }
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = true, textStyle = style,
        cursorBrush = SolidColor(Refonte.accent()), keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { field ->
            Row(
                modifier = Modifier.fillMaxWidth().clip(shape).background(if (dark) Color(0xFF102A3A) else colors.surface)
                    .border(BorderStroke(1.dp, border), shape).defaultMinSize(minHeight = 46.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
                    field()
                }
                if (suffix != null) Text(suffix, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Refonte.grise(), modifier = Modifier.padding(start = 8.dp))
            }
        }
    )
}

/** Une cote : nom et conversion à gauche, la valeur en grand à droite, le curseur et ses bornes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LigneCote(
    title: String, detail: String, big: String, value: Int, range: IntRange,
    minLabel: String, maxLabel: String, onChange: (Int) -> Unit
) {
    val dark = isDarkSurfaceTheme()
    val accent = Refonte.accent()
    val filled = if (dark) Refonte.Souligne else accent
    val empty = Refonte.texte().copy(alpha = 0.12f)
    val ring = if (dark) Color(0xFF0A2233) else androidx.compose.material3.MaterialTheme.colorScheme.surface
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.padding(end = 8.dp, bottom = 3.dp))
            Text(detail, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Refonte.grise(), modifier = Modifier.weight(1f).padding(bottom = 4.dp))
            Text(big, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte(), maxLines = 1, modifier = Modifier.padding(start = 6.dp))
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(range)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
            modifier = Modifier.fillMaxWidth().height(32.dp),
            thumb = { Box(Modifier.size(20.dp).background(Color(0xFF8FD8FF), CircleShape).border(3.dp, ring, CircleShape)) },
            track = {
                val fraction = (value - range.first).toFloat() / (range.last - range.first)
                Canvas(Modifier.fillMaxWidth().height(4.dp)) {
                    val radius = CornerRadius(size.height / 2)
                    drawRoundRect(empty, cornerRadius = radius)
                    drawRoundRect(filled, size = Size(size.width * fraction, size.height), cornerRadius = radius)
                }
            }
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(minLabel, fontSize = 11.sp, color = Refonte.grise())
            Text(maxLabel, fontSize = 11.sp, color = Refonte.grise())
        }
    }
}
