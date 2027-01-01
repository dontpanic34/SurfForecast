package com.surfcast.surfforecast

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Le style des réglages : listes groupées, séparateurs fins, icônes au trait de même épaisseur, valeur à droite et
 * aide courte sous le réglage (maquette `reglages-pro`). Tous les écrans de réglages et les ⚙ des encarts l'utilisent.
 */
private const val STAR_PATH = "M12 3l2.700 5.700 6.300.900-4.500 4.400 1 6.200L12 17.300 6.500 20.200l1-6.200L3 9.600l6.300-.900Z"

object SettingsIcons {
    private fun icon(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach { d ->
                addPath(
                    pathData = addPathNodes(d), stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f,
                    strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
                )
            }
        }.build()

    val User = icon(
        "user",
        "M8 7.5a4 4 0 1 0 8 0a4 4 0 1 0 -8 0",
        "M4 20.5v-2a5 5 0 0 1 5-5h6a5 5 0 0 1 5 5v2Z"
    )
    val Board = icon(
        "board",
        "M12 2c2.6 2.8 4 6.5 4 10.5 0 3.500-.7 6.5-1.8 9L12 20l-2.2 1.5C8.700 19 8 16 8 12.5 8 8.500 9.400 4.800 12 2Z",
        "M12 2v18"
    )
    val Tune = icon(
        "tune",
        "M4 7h10M18 7h2M4 17h2M10 17h10",
        "M14 7a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        "M6 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0"
    )
    val Layers = icon(
        "layers",
        "M12 3l9 4.500-9 4.500-9-4.500Z",
        "M3 12l9 4.500 9-4.500",
        "M3 16.500l9 4.500 9-4.500"
    )
    val Ruler = icon("ruler", "M4.5 8h15a1.5 1.5 0 0 1 1.5 1.5v5a1.5 1.5 0 0 1-1.5 1.5h-15A1.5 1.5 0 0 1 3 14.5v-5A1.5 1.5 0 0 1 4.5 8Z", "M7 8v3M11 8v4M15 8v3M19 8v4")
    val Chart = icon("chart", "M4 20V5M4 20h16", "m7 15 4-5 3 3 5-6")
    val Widget = icon(
        "widget",
        "M5 3h4a2 2 0 0 1 2 2v4a2 2 0 0 1 -2 2h-4a2 2 0 0 1 -2 -2v-4a2 2 0 0 1 2 -2Z",
        "M15 3h4a2 2 0 0 1 2 2v4a2 2 0 0 1 -2 2h-4a2 2 0 0 1 -2 -2v-4a2 2 0 0 1 2 -2Z",
        "M5 13h4a2 2 0 0 1 2 2v4a2 2 0 0 1 -2 2h-4a2 2 0 0 1 -2 -2v-4a2 2 0 0 1 2 -2Z",
        "M17 13.500v7M13.500 17h7"
    )
    val Save = icon("save", "M12 4v11M7.5 10.5 12 15l4.5-4.5M5 19h14")
    val Book = icon(
        "book",
        "M12 6c-2-1.500-5-2-9-1.500v14c4-.5 7 0 9 1.500 2-1.500 5-2 9-1.500v-14c-4-.5-7 0-9 1.500Z",
        "M12 6v14"
    )
    val Compass = icon(
        "compass",
        "M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0 -19 0",
        "M15.500 8.500l-2 5-5 2 2-5Z"
    )
    val Globe = icon(
        "globe",
        "M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0 -19 0",
        "M2.500 12h19",
        "M12 2.500c-6 5-6 14 0 19",
        "M12 2.500c6 5 6 14 0 19"
    )
    val Heart = icon(
        "heart",
        "M12 20S3 14.500 3 8.500A4.500 4.500 0 0 1 12 6.500a4.500 4.500 0 0 1 9 2C21 14.500 12 20 12 20Z"
    )
    val Search = icon(
        "search",
        "M3.5 10a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0 -13 0",
        "M15 15l6 6"
    )
    val ChevronDown = icon(
        "chevrondown",
        "m6 9.500 6 6 6-6"
    )
    val ChevronUp = icon(
        "chevronup",
        "m6 14.500 6-6 6 6"
    )
    val Where = icon(
        "where",
        "M17 2.500a3.800 3.800 0 0 1 3.800 3.800c0 2.700-3.800 6.200-3.800 6.200s-3.800-3.500-3.800-6.200A3.800 3.800 0 0 1 17 2.500Z",
        "M15.8 6.3a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0",
        "M2 16c1.500-4 5-7 9-6-2.500.5-3 3.500-.5 4.500s4.500 1.500 7 .5",
        "M2 19.500c2-1.500 3.500-1.500 5.500 0s3.500 1.500 5.500 0 3.500-1.500 5.500 0 2.500 1 3.500.5"
    )
    val Journal = icon(
        "journal",
        "M6 3h10a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-10a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2Z",
        "M2.500 7h3M2.500 12h3M2.500 17h3M8 7.500h6M8 11h4",
        "M11 18l1-3 8-8 2 2-8 8Z"
    )
    val Theme = icon(
        "theme",
        "M13 3a9 9 0 0 1 0 18Z",
        "M13 3c0 5 1 9 6 11",
        "M13 7a5 5 0 0 0 0 10",
        "M2.500 12h2.500M4.500 5.500l2 2M4.500 18.500l2-2"
    )
    val Refresh = icon(
        "refresh",
        "M20 12a8 8 0 1 1-2.500-5.800",
        "M20 3v4.500h-4.500"
    )
    val FullScreen = icon(
        "fullscreen",
        "M4 9V4h5M15 4h5v5M20 15v5h-5M9 20H4v-5",
        "M4 4l5 5M20 4l-5 5M20 20l-5-5M4 20l5-5"
    )
    val Webcam = icon(
        "webcam",
        "M5 9.5a7 7 0 1 0 14 0a7 7 0 1 0 -14 0",
        "M9 9.5a3 3 0 1 0 6 0a3 3 0 1 0 -6 0",
        "M9.500 16.100 8.500 19h7l-1-2.900",
        "M7 19h10a1 1 0 0 1 1 1v0.5a1 1 0 0 1 -1 1h-10a1 1 0 0 1 -1 -1v-0.5a1 1 0 0 1 1 -1Z"
    )
    val Plus = icon(
        "plus",
        "M10.500 3h3v7.500H21v3h-7.500V21h-3v-7.500H3v-3h7.500Z"
    )
    val Clock = icon(
        "clock",
        "M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0 -19 0",
        "M12 7v5l3.500 2"
    )
    val Code = icon(
        "code",
        "M8 7l-5 5 5 5M16 7l5 5-5 5"
    )
    val Pen = icon("pen", "M4 20h4L19 9l-4-4L4 16Z")
    val Bin = icon("bin", "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13")
    val Camera = icon("camera", "M3 8h4l2-3h6l2 3h4v11H3Z", "M8.5 13a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0")
    val Upload = icon("upload", "M12 16V5M7 9l5-5 5 5M5 20h14")
    val Star = icon("star", STAR_PATH)
    val StarFull: ImageVector = ImageVector.Builder("starfull", 24.dp, 24.dp, 24f, 24f)
        .addPath(pathData = addPathNodes(STAR_PATH), fill = SolidColor(Color.Black)).build()
    val ArrowRight = icon("arrowright", "M4 12h15M14 7l5 5-5 5")
    val Chevron = icon("chevron", "m9 6 6 6-6 6")
    val Back = icon("back", "m15 6-6 6 6 6")
    val Close = icon("close", "M6 6l12 12M18 6 6 18")
    val Wind = icon("wind", "M3 9h10a2.5 2.5 0 1 0-2.5-2.5M3 14h14a2.5 2.5 0 1 1-2.5 2.5M3 19h7")
    val Wave = icon("wave", "M2.5 9c2.5-3 4.5-3 7 0s4.5 3 7 0 3.5-2 5 0M2.5 15c2.5-3 4.5-3 7 0s4.5 3 7 0 3.5-2 5 0")
    val Cloud = icon("cloud", "M7 18a4 4 0 0 1-.5-8A5.5 5.5 0 0 1 17 8.5 4.8 4.8 0 0 1 17.5 18H7Z")
    val Gear = icon(
        "gear",
        "M8.8 12a3.2 3.2 0 1 0 6.4 0a3.2 3.2 0 1 0 -6.4 0",
        "M10.300 3h3.400l.5 2.400 1.700.7 2.100-1.300 2.400 2.400-1.300 2.100.7 1.700 2.400.5v3.400l-2.400.5-.7 1.700 1.300 2.100-2.400 2.400-2.100-1.300-1.700.7-.5 2.400h-3.400l-.5-2.400-1.700-.7-2.100 1.300-2.400-2.400 1.300-2.100-.7-1.700-2.400-.5v-3.400l2.400-.5.7-1.700-1.300-2.100L6 3.600l2.100 1.300 1.700-.7Z"
    )
    val TextSize = icon("text", "M4 18 9 6l5 12M5.8 14h6.4M15 18l3-7 3 7M16 16h4")
}

@Composable
fun SettingsIcon(icon: ImageVector, tint: Color = MaterialTheme.colorScheme.primary, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = modifier.size(size))
}

/** Barre du haut d'un écran de réglages : retour (si [onBack]) à gauche, titre au centre, fermer à droite. */
@Composable
fun SettingsTopBar(title: String, onBack: (() -> Unit)?, onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(44.dp).clickable(enabled = onBack != null) { onBack?.invoke() }, contentAlignment = Alignment.Center) {
            if (onBack != null) SettingsIcon(SettingsIcons.Back, colors.primary)
        }
        Text(tr(title), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = colors.onBackground, modifier = Modifier.weight(1f), maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Box(modifier = Modifier.size(44.dp).clickable { onClose() }, contentAlignment = Alignment.Center) {
            SettingsIcon(SettingsIcons.Close, colors.onSurfaceVariant)
        }
    }
}

/** Un groupe de réglages : un titre en petites capitales au-dessus d'une liste arrondie à fin contour. */
@Composable
fun SettingsSection(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (title != null) {
            Text(tr(title).uppercase(), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
        }
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surface)
                .border(BorderStroke(1.dp, colors.outlineVariant), RoundedCornerShape(14.dp)),
            content = content
        )
    }
}

@Composable
fun SettingsDivider() {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
}

/** Une rangée : icône, titre, aide en dessous, valeur à droite et chevron si elle ouvre un écran. [top] = trait au-dessus (faux pour la première). */
@Composable
fun SettingsRow(
    title: String, subtitle: String? = null, icon: ImageVector? = null, value: String? = null, badge: String? = null,
    chevron: Boolean = true, top: Boolean = true, accentValue: Boolean = false, onClick: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    if (top) SettingsDivider()
    Row(
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            SettingsIcon(icon)
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(tr(title), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = colors.onSurface)
            if (subtitle != null) Text(tr(subtitle), fontSize = 12.5.sp, lineHeight = 17.sp, color = colors.onSurfaceVariant)
        }
        if (badge != null) {
            Text(tr(badge), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.onPrimaryContainer,
                modifier = Modifier.padding(start = 8.dp).clip(RoundedCornerShape(50)).background(colors.primaryContainer).padding(horizontal = 8.dp, vertical = 2.dp))
        }
        if (value != null) {
            if (accentValue) Text(value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.primary, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
            else Text(value, fontSize = 13.5.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp))
        }
        if (onClick != null && chevron) {
            Spacer(Modifier.width(4.dp))
            SettingsIcon(SettingsIcons.Chevron, colors.onSurfaceVariant, 18.dp)
        }
    }
}

/** Un champ à plusieurs lignes dans un groupe : titre et valeur en haut, contrôle dessous, aide en bas. */
@Composable
fun SettingsField(title: String, value: String? = null, hint: String? = null, top: Boolean = true, control: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    if (top) SettingsDivider()
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(tr(title), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = colors.onSurface, modifier = Modifier.weight(1f))
            if (value != null) Text(value, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
        }
        control()
        if (hint != null) Text(tr(hint), fontSize = 12.5.sp, lineHeight = 17.sp, color = colors.onSurfaceVariant)
    }
}

/** La taille du texte des choix : plus petite dans les lignes de réglage compactes (tiroir de l'engrenage). */
val LocalSegmentFontSize = androidx.compose.runtime.compositionLocalOf { 13.sp }

/** Choix entre quelques options sur une seule ligne, l'option choisie cernée. */
@Composable
fun SettingsSegments(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) = Segments(options, selected, false, onSelect)

/** Comme [SettingsSegments], mais une case passe à la ligne suivante plutôt que de couper son nom. */
@Composable
fun SettingsSegmentsWrap(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) = Segments(options, selected, true, onSelect)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Segments(options: List<Pair<String, String>>, selected: String, wrap: Boolean, onSelect: (String) -> Unit) {
    val fontSize = LocalSegmentFontSize.current
    val colors = MaterialTheme.colorScheme
    val box = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.background)
        .border(BorderStroke(1.dp, colors.outlineVariant), RoundedCornerShape(10.dp)).padding(2.dp)
    val segment: @Composable RowScope.(String, String) -> Unit = { key, label ->
        val on = key == selected
        Box(
            // En passant à la ligne, chaque case a la largeur de son nom ; sinon toutes la même.
            modifier = (if (wrap) Modifier else Modifier.weight(1f)).defaultMinSize(minHeight = 36.dp).clip(RoundedCornerShape(8.dp))
                .background(if (on) colors.primaryContainer else Color.Transparent)
                .then(if (on) Modifier.border(BorderStroke(1.dp, colors.primary), RoundedCornerShape(8.dp)) else Modifier)
                .clickable { onSelect(key) }.padding(horizontal = if (wrap) 6.dp else 4.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // [wrap] : le nom garde sa largeur entière, la case passe à la ligne suivante au lieu de le couper.
            Text(tr(label), fontSize = fontSize, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1,
                softWrap = !wrap, color = if (on) colors.onPrimaryContainer else colors.onSurfaceVariant)
        }
    }
    if (wrap) FlowRow(modifier = box, horizontalArrangement = Arrangement.SpaceEvenly, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        options.forEach { (key, label) -> segment(key, label) }
    } else Row(modifier = box, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        options.forEach { (key, label) -> segment(key, label) }
    }
}

/** Un curseur avec son titre, sa valeur lue en clair et une aide. */
@Composable
fun SettingsSliderField(title: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, hint: String? = null, top: Boolean = true, onChange: (Float) -> Unit) {
    SettingsField(title, valueText, hint, top) {
        val cs = MaterialTheme.colorScheme
        Slider(
            value = value, onValueChange = onChange, valueRange = range,
            colors = SliderDefaults.colors(thumbColor = cs.primary, activeTrackColor = cs.primary, inactiveTrackColor = cs.outlineVariant, activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent)
        )
    }
}

@Composable
fun SettingsSwitchRow(title: String, subtitle: String? = null, checked: Boolean, top: Boolean = true, onChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    if (top) SettingsDivider()
    Row(
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).clickable { onChange(!checked) }.padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(tr(title), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = colors.onSurface)
            if (subtitle != null) Text(tr(subtitle), fontSize = 12.5.sp, lineHeight = 17.sp, color = colors.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** Un lien d'aide qui ouvre une leçon ou une explication. */
@Composable
fun SettingsHelpLink(text: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surface)
            .border(BorderStroke(1.dp, colors.outlineVariant), RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(SettingsIcons.Book)
        Spacer(Modifier.width(12.dp))
        Text(tr(text), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = colors.primary, modifier = Modifier.weight(1f))
        SettingsIcon(SettingsIcons.Chevron, colors.primary, 18.dp)
    }
}

/** Un petit texte d'explication sous un groupe. */
@Composable
fun SettingsNote(text: String) {
    Text(tr(text), fontSize = 12.5.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
}

/** Un cadre en pointillés pour l'aperçu en direct sous un réglage. */
@Composable
fun SettingsPreviewBox(label: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.background)
            .border(BorderStroke(1.dp, colors.outlineVariant), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(tr(label).uppercase(), fontSize = 11.sp, letterSpacing = 0.8.sp, color = colors.onSurfaceVariant)
        content()
    }
}

/** Une réponse à choisir (un seul choix : rond ; plusieurs : case) avec son titre et une aide. */
@Composable
fun SettingsChoiceRow(title: String, hint: String? = null, selected: Boolean, multi: Boolean = false, top: Boolean = true, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    if (top) SettingsDivider()
    Row(
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp)
            .background(if (selected) colors.primaryContainer.copy(alpha = 0.35f) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(tr(title), fontSize = 15.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = colors.onSurface)
            if (!hint.isNullOrBlank()) Text(tr(hint), fontSize = 12.5.sp, lineHeight = 17.sp, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.width(10.dp))
        val shape = if (multi) RoundedCornerShape(6.dp) else RoundedCornerShape(50)
        Box(
            modifier = Modifier.size(22.dp).clip(shape)
                .background(if (selected) colors.primary else Color.Transparent)
                .border(BorderStroke(2.dp, if (selected) colors.primary else colors.outline), shape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Box(modifier = Modifier.size(if (multi) 10.dp else 8.dp).clip(if (multi) RoundedCornerShape(2.dp) else RoundedCornerShape(50)).background(colors.onPrimary))
        }
    }
}

/** Un bouton : plein pour l'action principale, cerné pour une action secondaire. */
@Composable
fun SettingsButton(text: String, primary: Boolean = true, enabled: Boolean = true, modifier: Modifier = Modifier.fillMaxWidth(), onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val bg = if (!enabled) colors.onSurface.copy(alpha = 0.08f) else if (primary) colors.primary else Color.Transparent
    val fg = if (!enabled) colors.onSurface.copy(alpha = 0.38f) else if (primary) colors.onPrimary else colors.primary
    Box(
        modifier = modifier.defaultMinSize(minHeight = 46.dp).clip(RoundedCornerShape(12.dp)).background(bg)
            .then(if (!primary) Modifier.border(BorderStroke(1.dp, if (enabled) colors.primary else colors.outlineVariant), RoundedCornerShape(12.dp)) else Modifier)
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) { Text(tr(text), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = fg) }
}

/** Une barre de progression fine. */
@Composable
fun SettingsProgress(fraction: Float) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(colors.outlineVariant)) {
        Box(modifier = Modifier.fillMaxWidth(fraction.coerceIn(0.02f, 1f)).height(4.dp).background(colors.primary))
    }
}

/** Un titre de bloc en petites capitales, hors liste. */
@Composable
fun SettingsLabel(text: String) {
    Text(tr(text).uppercase(), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
}
