package com.surfcast.surfforecast

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.alpha
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.surfcast.surfforecast.resources.Res
import com.surfcast.surfforecast.resources.bg_eau
import org.jetbrains.compose.resources.imageResource
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Les composants communs de la refonte (maquettes `docs/refonte`) : couleurs, carte « eau profonde », puces,
 * en-tête de page et chevron au trait. Le thème clair n'est pas dessiné : il reprend les couleurs du thème.
 */
internal object Refonte {
    val Fond = Color(0xFF08141C)
    val Accent = Color(0xFF8FD8FF)
    val Souligne = Color(0xFF27C5E8)
    val Favori = Color(0xFFFFD21F)
    val Grise = Color(0xFF9FB0BB)
    val GriseSombre = Color(0xFF8C9EA9)

    @Composable fun fond(): Color = if (isDarkSurfaceTheme()) Fond else MaterialTheme.colorScheme.background
    @Composable fun texte(): Color = if (isDarkSurfaceTheme()) Color.White else MaterialTheme.colorScheme.onSurface
    @Composable fun accent(): Color = if (isDarkSurfaceTheme()) Accent else MaterialTheme.colorScheme.primary
    @Composable fun grise(): Color = if (isDarkSurfaceTheme()) Grise else MaterialTheme.colorScheme.onSurfaceVariant
}

/** La texture « eau profonde » recadrée au centre (ou à [hauteur] de l'image), sous un dégradé. */
private fun DrawScope.eau(image: ImageBitmap, degrade: Brush, hauteur: Float = 0.5f) {
    val echelle = max(size.width / image.width, size.height / image.height)
    val w = (size.width / echelle).roundToInt().coerceIn(1, image.width)
    val h = (size.height / echelle).roundToInt().coerceIn(1, image.height)
    drawImage(
        image, srcOffset = IntOffset((image.width - w) / 2, ((image.height - h) * hauteur).roundToInt()), srcSize = IntSize(w, h),
        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
    )
    drawRect(degrade)
}

/** Le fond d'une carte : texture, dégradé bleu nuit, fin bord et coins arrondis. */
@Composable
internal fun Modifier.fondCarte(rayon: Dp = 16.dp): Modifier {
    val forme = RoundedCornerShape(rayon)
    if (!isDarkSurfaceTheme()) {
        val colors = MaterialTheme.colorScheme
        return clip(forme).background(colors.surface).border(BorderStroke(1.dp, colors.outlineVariant), forme)
    }
    val image = imageResource(Res.drawable.bg_eau)
    return clip(forme).background(Color(0xFF0A2030))
        .drawBehind {
            eau(image, Brush.linearGradient(listOf(Color(0xCC0A2A3A), Color(0xF20A1C2A)), Offset.Zero, Offset(size.width * 0.36f, size.height)))
        }
        .border(BorderStroke(1.dp, Color(0x662F6A7A)), forme)
}

/** Le fond d'un choix (puce, tuile, bouton) : éclairé par l'eau quand il est sélectionné. */
@Composable
internal fun Modifier.fondChoix(choisi: Boolean, rayon: Dp = 12.dp): Modifier {
    val forme = RoundedCornerShape(rayon)
    if (!isDarkSurfaceTheme()) {
        val colors = MaterialTheme.colorScheme
        return clip(forme).background(if (choisi) colors.primaryContainer else colors.surfaceVariant)
            .border(BorderStroke(1.dp, if (choisi) colors.primary else colors.outlineVariant), forme)
    }
    if (!choisi) return clip(forme).background(Color(0xFF102A3A)).border(BorderStroke(1.dp, Color(0xFF2A5566)), forme)
    val image = imageResource(Res.drawable.bg_eau)
    return clip(forme).background(Color(0xFF0A3A4C))
        .drawBehind { eau(image, Brush.verticalGradient(listOf(Color(0x660E6F82), Color(0x99062235))), 0.35f) }
        .border(BorderStroke(1.dp, Color(0xFF4FB8CC)), forme)
}

/** Une carte : son contenu est empilé, en blanc sur le fond sombre. */
@Composable
internal fun CarteRefonte(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalContentColor provides Refonte.texte()) {
        Column(modifier = modifier.fillMaxWidth().fondCarte(), content = content)
    }
}

/** Le trait fin entre deux lignes d'une carte. */
@Composable
internal fun SeparateurCarte() {
    val couleur = if (isDarkSurfaceTheme()) Color(0x14FFFFFF) else MaterialTheme.colorScheme.outlineVariant
    Box(Modifier.fillMaxWidth().height(1.dp).background(couleur))
}

/** Une ligne d'une carte : icône au trait (facultative), titre et sous-titre, valeur à droite (facultative) et chevron. */
@Composable
internal fun LigneRefonte(icone: ImageVector?, titre: String, valeur: String? = null, sous: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).defaultMinSize(minHeight = 50.dp).padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icone != null) SettingsIcon(icone, Refonte.texte(), 26.dp)
        Column(modifier = Modifier.weight(1f).padding(start = if (icone != null) 14.dp else 0.dp)) {
            Text(tr(titre), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
            if (sous != null) Text(tr(sous), fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, color = Refonte.grise())
        }
        if (valeur != null) Text(valeur, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.accent(), maxLines = 1, modifier = Modifier.padding(horizontal = 8.dp))
        ChevronTrait(SettingsIcons.Chevron, Refonte.grise(), 18.dp)
    }
}

/** Une puce à choisir. Dans une rangée, lui donner `Modifier.weight(1f)` et 6 dp d'écart. */
@Composable
internal fun PuceRefonte(
    texte: String, choisie: Boolean, modifier: Modifier = Modifier,
    taille: TextUnit = 14.sp, marge: Dp = 6.dp, onClick: () -> Unit
) {
    val couleur = if (isDarkSurfaceTheme()) Color.White else if (choisie) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier.fondChoix(choisie).clickable(onClick = onClick).defaultMinSize(minHeight = 40.dp).padding(horizontal = marge, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texte, fontSize = taille, fontWeight = FontWeight.Bold, color = couleur, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * En-tête d'une page pleine : retour (si [onBack]), titre centré souligné, fermer. Avec [onTitre], le titre se touche
 * et porte un chevron (ouvert ou fermé selon [titreOuvert]).
 */
@Composable
internal fun EnTetePage(
    titre: String, onBack: (() -> Unit)?, onClose: () -> Unit, modifier: Modifier = Modifier,
    onTitre: (() -> Unit)? = null, titreOuvert: Boolean = false
) {
    val texte = Refonte.texte()
    val trait = Refonte.Souligne
    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(44.dp).clickable(enabled = onBack != null) { onBack?.invoke() }, contentAlignment = Alignment.Center) {
            if (onBack != null) SettingsIcon(SettingsIcons.Back, texte, 28.dp)
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = (if (onTitre != null) Modifier.clickable(onClick = onTitre) else Modifier).drawBehind {
                    drawRect(trait, topLeft = Offset(0f, size.height - 3.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width, 3.dp.toPx()))
                }.padding(bottom = 8.dp)
            ) {
                Text(titre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = texte, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (onTitre != null) ChevronTrait(if (titreOuvert) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, Refonte.accent(), 20.dp, Modifier.padding(start = 6.dp))
            }
        }
        Box(modifier = Modifier.size(44.dp).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
            SettingsIcon(SettingsIcons.Close, texte, 24.dp)
        }
    }
}

/** Une page pleine : l'en-tête, le contenu qui défile, et les boutons de [bas] fixés en bas. */
@Composable
internal fun PageRefonte(
    onDismissRequest: () -> Unit,
    entete: @Composable () -> Unit,
    bas: (@Composable ColumnScope.() -> Unit)? = null,
    defilement: ScrollState = rememberScrollState(),
    contenu: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Refonte.fond(), contentColor = Refonte.texte()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 8.dp, vertical = 8.dp)) {
                    entete()
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(defilement),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = contenu
                    )
                    if (bas != null) Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp), content = bas)
                }
            }
        }
    }
}

/** Un bouton arrondi : éclairé (action principale) ou au contour, avec une icône facultative. */
@Composable
internal fun BoutonRefonte(
    texte: String, modifier: Modifier = Modifier.fillMaxWidth(), principal: Boolean = false, actif: Boolean = true,
    icone: ImageVector? = null, hauteur: Dp = 48.dp, onClick: () -> Unit
) {
    val couleur = if (isDarkSurfaceTheme()) Color.White else if (principal) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val forme = RoundedCornerShape(50)
    val fond = if (principal) Modifier.fondChoix(true, 26.dp)
    else Modifier.clip(forme).border(BorderStroke(1.dp, if (isDarkSurfaceTheme()) Color(0xFF2A5566) else MaterialTheme.colorScheme.outlineVariant), forme)
    Row(
        modifier = modifier.alpha(if (actif) 1f else 0.45f).then(fond).clickable(enabled = actif, onClick = onClick)
            .defaultMinSize(minHeight = hauteur).padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (icone != null) SettingsIcon(icone, couleur, 20.dp, Modifier.padding(end = 8.dp))
        Text(texte, fontSize = if (principal) 17.sp else 15.sp, fontWeight = FontWeight.Bold, color = couleur, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Une petite icône à toucher (crayon, corbeille, étoile). */
@Composable
internal fun IconeAction(icone: ImageVector, description: String, couleur: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(50)).clickable(onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icone, contentDescription = description, tint = couleur, modifier = Modifier.size(21.dp))
    }
}

/** Le chevron au trait (à la place des petites flèches pleines). */
@Composable
internal fun ChevronTrait(sens: ImageVector, couleur: Color, taille: Dp = 16.dp, modifier: Modifier = Modifier) {
    SettingsIcon(sens, couleur, taille, modifier)
}
