package com.surfcast.surfforecast

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material3.Icon
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * L'en-tête du spot, épinglé en haut : une loupe (choix du spot, et « Où surfer ? » dedans), jusqu'à 3 favoris en pastilles de même
 * largeur (une place libre : « + ») (l'actif est plein, un tap passe à un autre, un balayage de l'en-tête aussi) et le thème. Le spot ouvert qui n'est pas un
 * favori prend une pastille active. Chaque pastille montre le nom le plus long qui tient (voir [shortSpotLabel]).
 */
/** Le fond des boutons posés sur la webcam. */
private val OVER_WEBCAM = Color(0xB808141F)

@Composable
fun SpotHeader(
    spotName: String,
    favorites: List<String?>,
    activeIndex: Int,
    updatedText: String = "",
    showHint: Boolean,
    onHintShown: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onOpenSpots: () -> Unit,
    onToggleFavorite: () -> Unit,
    // Point orange sur la loupe : la semaine est mauvaise ici, « Où surfer ? » (dans le choix du spot) a une idée.
    whereToSurfDot: Boolean = false,
    // Posé sur la webcam : sans fond, pastilles à moitié transparentes.
    overlay: Boolean = false,
    // Les boutons sont dans la colonne à droite de la webcam : la barre ne garde que les spots.
    rail: Boolean = false,
    // Vue Nouveau : les conditions de maintenant de chaque favori, sous son nom.
    conditions: Map<String, HeaderConditions> = emptyMap(),
    windUnit: String = "kmh",
    // Vue Nouveau : le thème sous la loupe, les Réglages en face.
    onTheme: () -> Unit = {},
    onSettings: () -> Unit = {},
    themeToggle: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val saved = favorites.mapIndexedNotNull { i, n -> if (n != null) i else null }
    // Vue Nouveau : les 3 premiers favoris ; les autres restent en mémoire.
    val tabs = SkyGraphSettings.simpleView && Scene3D.active
    val filled = if (tabs) saved.take(HEADER_FAVORITES) else saved
    val isFavorite = favorites.any { it == spotName }
    fun step(delta: Int) {
        if (filled.size < 2) return
        val pos = filled.indexOf(activeIndex).let { if (it < 0) 0 else it }
        onSelectIndex(filled[(pos + delta + filled.size) % filled.size])
    }
    // Mouvement d'accroche, une seule fois : l'en-tête se balance de côté pour dire « je me balaie ».
    val nudge = remember { Animatable(0f) }
    LaunchedEffect(showHint) {
        if (showHint) {
            nudge.animateTo(-14f, tween(260)); nudge.animateTo(14f, tween(420)); nudge.animateTo(0f, tween(260))
            onHintShown()
        }
    }
    var drag by remember { mutableStateOf(0f) }
    var menuOpen by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    Column(
        modifier = Modifier.fillMaxWidth().background(if (overlay) Color.Transparent else if (Scene3D.active && isDarkSurfaceTheme()) SCENE_DARK else colors.background).padding(horizontal = 4.dp, vertical = 2.dp)
            .pointerInput(filled, activeIndex) {
                detectHorizontalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = { if (drag < -60f) step(+1) else if (drag > 60f) step(-1); drag = 0f },
                    onDragCancel = { drag = 0f }
                ) { _, dx -> drag += dx }
            }
    ) {
        // Loupe à gauche, les favoris en pastilles au centre (l'actif est plein), le thème à droite. Plus de titre ni de chevrons :
        // le nom du spot actif est dans sa pastille ; la loupe ouvre le choix du spot.
        if (tabs) SpotTabs(spotName, filled.map { favorites[it]!! to it }, conditions, windUnit, whereToSurfDot, onOpenSpots, onSelectIndex,
            Modifier.offset { IntOffset(with(density) { nudge.value.dp.roundToPx() }, 0) }, onTheme, onSettings)
        else if (SkyGraphSettings.simpleView) SimpleBar(spotName, filled.map { favorites[it]!! to it }, activeIndex, overlay, whereToSurfDot, onOpenSpots, onSelectIndex,
            Modifier.offset { IntOffset(with(density) { nudge.value.dp.roundToPx() }, 0) }, themeToggle)
        else Row(
            modifier = Modifier.fillMaxWidth().offset { IntOffset(with(density) { nudge.value.dp.roundToPx() }, 0) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(if (overlay) 38.dp else 44.dp).clip(CircleShape).background(if (overlay) OVER_WEBCAM else Color.Transparent).clickable(onClick = onOpenSpots), contentAlignment = Alignment.Center) {
                Icon(SurfIcons.Search, contentDescription = tr("Choisir un spot"), tint = if (overlay) Color.White else colors.onBackground, modifier = Modifier.size(22.dp))
                if (whereToSurfDot) Box(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 9.dp, end = 8.dp).size(9.dp).clip(CircleShape)
                        .background(colors.background).padding(1.5.dp).clip(CircleShape).background(Color(0xFFF29A1A))
                )
            }
            val names = filled.map { favorites[it]!! to (it == activeIndex && favorites[it] == spotName) }.toMutableList()
            // Le spot ouvert n'est pas un favori : on l'ajoute, actif, pour toujours voir où on est.
            // Avec une place libre, on ne montre que les favoris et les « + » (maquette 05).
            val free = (FAVORITE_SLOTS - filled.size).coerceAtLeast(0)
            if (names.none { it.second } && free == 0) names += spotName to true
            val measurer = rememberTextMeasurer()
            // Mesuré avec la police de l'appli, en gras comme la pastille active : le nom choisi tient dans toutes.
            val pillStyle = androidx.compose.material3.LocalTextStyle.current.merge(TextStyle(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold))
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val gap = 5.dp
                val pad = 7.dp
                // Les pastilles se partagent la largeur à parts égales ; le nom s'adapte à la place de chacune.
                val places = (names.size + free).coerceAtLeast(1)
                val textWidthPx = with(density) { ((maxWidth - gap * (places - 1)) / places - pad * 2).toPx() }
                Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                    names.forEach { (name, on) ->
                        val idx = filled.firstOrNull { favorites[it] == name }
                        val label = remember(name, textWidthPx) {
                            shortSpotLabel(name) { t -> measurer.measure(t, pillStyle, maxLines = 1, softWrap = false).size.width <= textWidthPx }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            Text(
                                label, fontSize = 13.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Clip, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = if (on) colors.onPrimary else if (overlay) Color(0xFFDBE7EE) else colors.onBackground.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                                    .background(if (on) colors.primary else if (overlay) OVER_WEBCAM else colors.surfaceVariant)
                                    // Le spot actif ouvre un petit menu (changer de spot, voir où l'appli le place) ; un autre favori s'ouvre directement.
                                    .clickable { if (on) menuOpen = true else if (idx == null) onOpenSpots() else onSelectIndex(idx) }
                                    .padding(horizontal = pad, vertical = if (SkyGraphSettings.simpleView) 4.dp else 7.dp)
                            )
                            // Un pic à soi : un petit point vert dans le coin de la pastille.
                            if (MyPeaks.find(name) != null) Box(
                                modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 6.dp).size(6.dp).clip(CircleShape)
                                    .background(if (on) colors.onPrimary else Color(0xFF1E9E8A))
                            )
                            if (on) SpotMenu(spotName, menuOpen, { menuOpen = false }, onOpenSpots)
                        }
                    }
                    repeat(free) { PlaceLibre(onOpenSpots, Modifier.weight(1f)) }
                }
            }
            // Pas de largeur fixe : en affichage Simple il y a deux boutons (thème et Réglages), une case de 44 dp cachait le second.
            Box(modifier = Modifier.widthIn(min = if (overlay) 38.dp else 44.dp).clip(RoundedCornerShape(50)).background(if (overlay) OVER_WEBCAM else Color.Transparent), contentAlignment = Alignment.Center) { themeToggle() }
        }
    }
}

/**
 * Affichage Simple : deux capsules fines. À gauche la loupe et les spots, leurs noms toujours entiers (la capsule défile s'ils ne tiennent
 * pas tous) ; à droite le thème, le journal et les réglages.
 */
@Composable
private fun SimpleBar(
    spotName: String, spots: List<Pair<String, Int>>, activeIndex: Int, overlay: Boolean, dot: Boolean,
    onOpenSpots: () -> Unit, onSelectIndex: (Int) -> Unit, modifier: Modifier, actions: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val back = if (overlay) Color(0x8C08141F) else colors.surfaceVariant
    val ink = if (overlay) Color.White else colors.onBackground
    var menuOpen by remember { mutableStateOf(false) }
    // Le spot ouvert n'est pas un favori : on l'ajoute, actif, pour toujours voir où on est.
    val names: List<Pair<String, Int?>> = if (spots.any { it.first == spotName }) spots else spots + (spotName to null)
    val scroll = androidx.compose.foundation.rememberScrollState()
    var activeX by remember { mutableStateOf(0) }
    LaunchedEffect(spotName, activeX) { scroll.animateScrollTo(activeX.coerceIn(0, scroll.maxValue)) }
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.height(28.dp).clip(RoundedCornerShape(50)).background(back), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.fillMaxHeight().clickable(onClick = onOpenSpots).padding(start = 9.dp, end = 5.dp), contentAlignment = Alignment.Center) {
                    Icon(SurfIcons.Search, contentDescription = tr("Choisir un spot"), tint = ink, modifier = Modifier.size(17.dp))
                    if (dot) Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 5.dp).size(7.dp).clip(CircleShape).background(Color(0xFFF29A1A)))
                }
                Row(modifier = Modifier.weight(1f, fill = false).horizontalScroll(scroll).padding(end = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    names.forEach { (name, idx) ->
                        val on = name == spotName
                        Box(modifier = if (on) Modifier.onGloballyPositioned { activeX = (it.positionInParent().x).toInt() } else Modifier) {
                            Text(
                                name, fontSize = 11.5.sp, lineHeight = 15.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.SemiBold, maxLines = 1, softWrap = false,
                                color = if (on) Color(0xFF08141F) else ink,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) Color(0xFF92DCFB) else Color.Transparent)
                                    .clickable { if (on) menuOpen = true else if (idx == null) onOpenSpots() else onSelectIndex(idx) }.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            // Un pic à soi : un petit point vert dans le coin.
                            if (MyPeaks.find(name) != null) Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 3.dp).size(5.dp).clip(CircleShape).background(Color(0xFF1E9E8A)))
                            if (on) SpotMenu(spotName, menuOpen, { menuOpen = false }, onOpenSpots)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(modifier = Modifier.height(28.dp).clip(RoundedCornerShape(50)).background(back).padding(horizontal = 3.dp), contentAlignment = Alignment.Center) { actions() }
    }
}

/**
 * Vue Nouveau : la loupe puis les favoris, séparés par de fins filets dégradés ; sous chaque nom, les conditions de maintenant
 * (hauteur dans la couleur de la note, flèche et direction du vent, vitesse sans unité). L'actif est souligné.
 */
@Composable
private fun SpotTabs(
    spotName: String, spots: List<Pair<String, Int>>, conditions: Map<String, HeaderConditions>, windUnit: String, dot: Boolean,
    onOpenSpots: () -> Unit, onSelectIndex: (Int) -> Unit, modifier: Modifier, onTheme: () -> Unit, onSettings: () -> Unit
) {
    val dark = isDarkSurfaceTheme()
    val ink = if (dark) Color.White else MaterialTheme.colorScheme.onBackground
    var menuOpen by remember { mutableStateOf(false) }
    val tones = sceneTones()
    val idle = if (dark) Refonte.Grise else tones.grey
    val detail = if (dark) Color(0xFFC5D5DD) else ink
    val underline = if (dark) Refonte.Souligne else tones.blue
    val rule = if (dark) Color(0x558FD8FF) else ink.copy(alpha = 0.22f)
    // Une place libre : on ne montre que les favoris et les « + » (maquette 05). Les places prises, le spot ouvert qui n'est pas
    // un favori est ajouté, actif, pour toujours voir où on est.
    val free = (FAVORITE_SLOTS - spots.size).coerceAtLeast(0)
    val names: List<Pair<String, Int?>> = if (free > 0 || spots.any { it.first == spotName }) spots else spots + (spotName to null)
    val measurer = rememberTextMeasurer()
    val nameStyle = androidx.compose.material3.LocalTextStyle.current.merge(TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold))
    val density = LocalDensity.current
    Row(modifier = modifier.fillMaxWidth().height(CONDITIONS_HEADER_DP.dp), verticalAlignment = Alignment.CenterVertically) {
        // La loupe et, dessous, le thème ; les Réglages en face, à la hauteur de la loupe : les favoris restent au centre.
        Column(modifier = Modifier.width(44.dp).fillMaxHeight()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().clickable(onClick = onOpenSpots), contentAlignment = Alignment.Center) {
                SettingsIcon(SettingsIcons.Search, ink, 22.dp)
                // Le point « Où surfer » est sur le bouton de la carte ; ici seulement tant que la carte n'est pas là.
                if (dot && !Scene3D.active) Box(modifier = Modifier.align(Alignment.TopEnd).size(7.dp).clip(CircleShape).background(Color(0xFFF29A1A)))
            }
            val theme = tr("Thème")
            Box(modifier = Modifier.weight(1f).fillMaxWidth().clickable(onClick = onTheme).semantics { contentDescription = theme }, contentAlignment = Alignment.Center) {
                SettingsIcon(SettingsIcons.Theme, ink, 19.dp)
            }
        }
        names.forEachIndexed { i, (name, idx) ->
            val on = name == spotName
            if (i > 0) Box(modifier = Modifier.width(1.dp).height(28.dp).background(Brush.verticalGradient(listOf(Color.Transparent, rule, Color.Transparent))))
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxHeight().clickable { if (on) menuOpen = true else if (idx == null) onOpenSpots() else onSelectIndex(idx) }) {
                val room = with(density) { (maxWidth - 8.dp).toPx() }
                val label = remember(name, room) { shortSpotLabel(name) { t -> measurer.measure(t, nameStyle, maxLines = 1, softWrap = false).size.width <= room } }
                Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            label, style = nameStyle, maxLines = 1, softWrap = false, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                            color = if (on) ink else idle,
                            modifier = Modifier.drawBehind {
                                if (on) {
                                    val h = 2.5.dp.toPx()
                                    drawRect(underline, topLeft = Offset(0f, size.height + 1.dp.toPx()), size = Size(size.width, h))
                                }
                            }
                        )
                        // Un pic à soi : un petit point vert.
                        if (MyPeaks.find(name) != null) Box(modifier = Modifier.padding(start = 3.dp).size(5.dp).clip(CircleShape).background(Color(0xFF1E9E8A)))
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    // Colonne étroite (boutons dans l'en-tête, ou 4 noms) : la ligne rapetisse pour tenir.
                    ConditionsLine(conditions[name], windUnit, detail, (this@BoxWithConstraints.maxWidth / 100.dp).coerceIn(0.7f, 1f))
                }
                if (on) SpotMenu(spotName, menuOpen, { menuOpen = false }, onOpenSpots)
            }
        }
        repeat(free) { PlaceLibre(onOpenSpots, Modifier.weight(1f)) }
        Column(modifier = Modifier.width(44.dp).fillMaxHeight()) {
            val settings = tr("Réglages")
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().hintAnchor(Reperes.REGLAGES).clickable(onClick = onSettings).semantics { contentDescription = settings },
                contentAlignment = Alignment.Center
            ) { SettingsIcon(SettingsIcons.Gear, ink, 22.dp) }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/** Une place de favori libre : un « + » dans un contour en pointillés, qui ouvre le choix du spot. */
@Composable
private fun PlaceLibre(onClick: () -> Unit, modifier: Modifier) {
    val dark = isDarkSurfaceTheme()
    val trait = if (dark) Color(0xFF5F7F8E) else MaterialTheme.colorScheme.outline
    Box(
        modifier = modifier.padding(horizontal = 7.dp).height(28.dp).clip(RoundedCornerShape(50)).clickable(onClickLabel = tr("Choisir un spot"), onClick = onClick)
            .drawBehind {
                val w = 1.5.dp.toPx()
                drawRoundRect(
                    trait, topLeft = Offset(w / 2, w / 2), size = Size(size.width - w, size.height - w), cornerRadius = CornerRadius(size.height / 2),
                    style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text("+", fontSize = 20.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = if (dark) Color(0xFF8FD8FF) else MaterialTheme.colorScheme.primary)
    }
}

/** La hauteur de l'en-tête de la vue Nouveau, et ce qu'il prend de plus qu'avant (retiré à la webcam). */
internal const val CONDITIONS_HEADER_DP = 48
internal const val CONDITIONS_HEADER_EXTRA_DP = 14

/** « 5,0 m ▲ ONO 45 » sur une ligne ; vide (même hauteur) tant que la prévision n'est pas là. */
@Composable
private fun ConditionsLine(now: HeaderConditions?, windUnit: String, color: Color, k: Float) {
    val tones = sceneTones()
    Row(modifier = Modifier.height(16.dp), verticalAlignment = Alignment.CenterVertically) {
        if (now == null) return@Row
        val hour = now.hour
        Text(
            formatDecimal(hour.shownHeight, 1, ',') + " m", fontSize = (12.5f * k).sp, lineHeight = 15.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, softWrap = false, color = tones.bandText(conditionBand(now.rating))
        )
        if (hour.shoreHeight == null) Text(" " + tr("large"), fontSize = (8.5f * k).sp, lineHeight = 15.sp, maxLines = 1, softWrap = false, color = color.copy(alpha = 0.7f))
        val tint = tones.wind(windFeelColor(hour, now.facing, now.level))
        val angle = (SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(hour.windDirectionStr)) + 180f) % 360f
        Canvas(modifier = Modifier.padding(horizontal = 3.dp * k).size(9.dp * k)) {
            val u = size.width / 24f
            rotate(angle) {
                drawPath(Path().apply { moveTo(12f * u, 1f * u); lineTo(21f * u, 22f * u); lineTo(12f * u, 17f * u); lineTo(3f * u, 22f * u); close() }, tint)
            }
        }
        Text(
            SurfUnitsHelper.formatCardinalFr(hour.windDirectionStr) + " " + SurfUnitsHelper.formatWindValue(windFeelKmh(hour), windUnit),
            fontSize = (11f * k).sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false, color = color
        )
    }
}

/**
 * Le petit menu du spot actif : changer de spot, ou voir sur Google Maps l'endroit où l'appli le place (pour vérifier sa position), avec
 * les coordonnées et l'orientation de la plage utilisées pour la note.
 */
@Composable
private fun SpotMenu(spotName: String, open: Boolean, onClose: () -> Unit, onOpenSpots: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val uri = androidx.compose.ui.platform.LocalUriHandler.current
    // Un pic du téléphone : sa vraie position (la prévision, elle, vient du spot de référence).
    val spot = SurfDatabase.findSpotByName(spotName)?.let { sp ->
        MyPeaks.find(spotName)?.let { sp.copy(latitude = it.latitude, longitude = it.longitude) } ?: sp
    }
    val peakRef = MyPeaks.find(spotName)?.let { MyPeaks.info(it.latitude, it.longitude).reference.name }
    androidx.compose.material3.DropdownMenu(expanded = open, onDismissRequest = onClose) {
        androidx.compose.material3.DropdownMenuItem(text = { Text(tr("Changer de spot")) }, onClick = { onClose(); onOpenSpots() })
        if (spot != null) {
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(tr("Voir sur Google Maps")) },
                onClick = {
                    onClose()
                    uri.openUri("https://www.google.com/maps/search/?api=1&query=${spot.latitude},${spot.longitude}")
                }
            )
            Text(
                "${formatDecimal(spot.latitude, 4).replace('.', ',')} ; ${formatDecimal(spot.longitude, 4).replace('.', ',')}" +
                    (spot.idealSwellDirection?.let { " · " + tr("plage tournée vers") + " $it°" } ?: ""),
                fontSize = 11.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            if (peakRef != null) Text(
                tr("Mon pic · vent, marée et houle du large de") + " " + peakRef,
                fontSize = 11.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
            )
        }
    }
}
