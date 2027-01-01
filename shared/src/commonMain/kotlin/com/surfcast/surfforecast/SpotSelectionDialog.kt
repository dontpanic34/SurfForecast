@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

/**
 * La page « Spots » (maquettes 04 à 08) : recherche, favoris (3 places), onglets des pays, une tuile par région qui ouvre sa carte,
 * « Mes pics » et « Ajouter mon pic ». Un tap sur un spot l'ouvre ; l'étoile l'ajoute aux favoris ou le retire, et demande
 * lequel remplacer quand les 3 places sont prises. Toucher « Favoris » (ou appuyer longtemps sur un favori) permet de les
 * réordonner. À la première ouverture ([mandatory]), pas de bouton de fermeture : il faut choisir un spot.
 * « Où surfer ? » reste accessible en bas de la page (la vue Classique n'a pas d'autre bouton).
 */
@Composable
fun SpotSelectionDialog(
    currentFavorites: List<String?>,
    currentSpot: String?,
    spotNow: (String) -> SpotNow?,
    onLoadSpots: (List<String>, Boolean) -> Unit,
    windUnit: String,
    onDismiss: () -> Unit,
    onSpotSelected: (String) -> Unit = {},
    onToggleFavorite: (String) -> Boolean = { true },
    onReplaceFavorite: (String, Int) -> Unit = { _, _ -> },
    onMoveFavorite: (Int, Int) -> Unit = { _, _ -> },
    mandatory: Boolean = false,
    onChosen: ((String) -> Unit)? = null,
    onOpenWhereToSurf: (() -> Unit)? = null,
    whereToSurfDot: Boolean = false,
    onAddPeak: (() -> Unit)? = null,
    onDeletePeak: ((String) -> Unit)? = null
) {
    val countries = SurfDatabase.countries
    var query by remember { mutableStateOf("") }
    var countryName by remember {
        mutableStateOf(
            countries.firstOrNull { c -> c.regions.any { r -> r.subRegions.any { s -> s.spots.any { it.name == currentSpot } } } }?.name
                ?: countries.first().name
        )
    }
    var region by remember { mutableStateOf<SurfSubRegionItem?>(null) }
    // Gironde, Landes et Pays basque ouvrent la carte d'un secteur ; les autres régions gardent leur carte.
    var sectorPage by remember { mutableStateOf<SectorPageState?>(null) }
    var managing by remember { mutableStateOf(false) }
    // Le spot à mettre en favori quand les 3 places sont prises.
    var replacing by remember { mutableStateOf<String?>(null) }

    val favorites = currentFavorites.take(FAVORITE_SLOTS).filterNotNull()
    val country = countries.first { it.name == countryName }
    // En France, les régions du nord au sud, comme sur la maquette.
    val regions = country.regions.flatMap { it.subRegions }.let { list ->
        if (country.name == "France") list.sortedByDescending { s -> s.spots.map { it.latitude }.average() } else list
    }
    // Une tuile ne lit que quelques spots répartis dans sa région ; la carte d'une région charge tous les siens.
    val samples = remember(countryName) { regions.associate { it.name to tileSample(it.spots) } }
    LaunchedEffect(countryName, favorites) {
        // Favoris et région ouverte : le vent des cinq modèles ; les tuiles et la recherche : un seul (quota d'Open-Meteo).
        onLoadSpots(favorites, true)
        onLoadSpots(samples.values.flatten(), false)
    }
    LaunchedEffect(region) { region?.let { r -> onLoadSpots(r.spots.map { it.name }, true) } }
    val found = remember(query, MyPeaks.items.size) {
        if (query.isBlank()) emptyList() else (MyPeaks.items.map { it.name } + SurfDatabase.getAllSpots().map { it.name })
            .filter { it.contains(query.trim(), ignoreCase = true) }.distinct().take(SEARCH_LIMIT)
    }
    // La recherche attend la fin de la frappe avant de demander les prévisions.
    LaunchedEffect(found) { if (found.isNotEmpty()) { delay(400); onLoadSpots(found, false) } }

    fun open(name: String) {
        if (mandatory) onChosen?.invoke(name) else onSpotSelected(name)
        onDismiss()
    }
    fun star(name: String) {
        if (!onToggleFavorite(name)) replacing = name
    }
    fun back() {
        when {
            replacing != null -> replacing = null
            managing -> managing = false
            sectorPage != null -> { if (sectorPage?.back() == false) sectorPage = null }
            region != null -> region = null
            !mandatory -> onDismiss()
        }
    }

    Dialog(onDismissRequest = { back() }, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Refonte.fond(), contentColor = Refonte.texte()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val shownRegion = region
                val page = sectorPage
                if (page != null) {
                    SectorPage(
                        page, favorites, spotNow, onLoadSpots, windUnit, stars = !mandatory,
                        onChoose = ::open, onStar = ::star, onClose = { sectorPage = null }
                    )
                } else if (shownRegion != null) {
                    RegionMapPage(
                        region = shownRegion, favorites = favorites, spotNow = spotNow, windUnit = windUnit, stars = !mandatory,
                        onSpot = ::open, onStar = ::star, onBack = { region = null }, onClose = if (mandatory) null else onDismiss
                    )
                } else Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp)) {
                    if (mandatory) Text(
                        tr("Où tu surfes ?"), fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    ) else EnTetePage(tr("Spots"), onBack = { back() }, onClose = onDismiss)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        if (managing) {
                            Etiquette("Favoris")
                            ManageFavorites(favorites, spotNow, onStar = ::star, onMove = onMoveFavorite)
                        } else {
                            SearchField(query) { query = it }
                            if (query.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                if (found.isEmpty()) Text(tr("Aucun spot trouvé."), fontSize = 14.sp, color = Refonte.grise(), modifier = Modifier.padding(12.dp))
                                else CarteRefonte {
                                    found.forEachIndexed { i, name ->
                                        if (i > 0) SeparateurCarte()
                                        SpotRow(name, name in favorites, spotNow(name), if (mandatory) null else ({ star(name) }), onOpen = { open(name) })
                                    }
                                }
                            } else {
                                if (!mandatory && favorites.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Etiquette("Favoris", onClick = { managing = true })
                                    CarteRefonte {
                                        favorites.forEachIndexed { i, name ->
                                            if (i > 0) SeparateurCarte()
                                            SpotRow(name, true, spotNow(name), { star(name) }, onOpen = { open(name) }, onLong = { managing = true })
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                CountryTabs(countries.map { it.name }, countryName) { countryName = it }
                                Spacer(modifier = Modifier.height(8.dp))
                                regions.chunked(2).forEach { pair ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { r ->
                                            RegionTile(
                                                r.name, samples[r.name].orEmpty().mapNotNull { spotNow(it) }, windUnit,
                                                chosen = r.spots.any { it.name == currentSpot }, modifier = Modifier.weight(1f)
                                            ) {
                                                val sector = sectorForSubRegion(r.name, currentSpot, favorites)
                                                if (sector != null) sectorPage = SectorPageState(sector) else region = r
                                            }
                                        }
                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                if (!mandatory && MyPeaks.items.isNotEmpty()) {
                                    Etiquette("Mes pics")
                                    CarteRefonte {
                                        MyPeaks.items.toList().forEachIndexed { i, peak ->
                                            if (i > 0) SeparateurCarte()
                                            PeakRow(peak, peak.name in favorites, spotNow(peak.name), { star(peak.name) }, onDeletePeak) { open(peak.name) }
                                        }
                                    }
                                    LaunchedEffect(MyPeaks.items.size) { onLoadSpots(MyPeaks.items.map { it.name }, true) }
                                }
                            }
                        }
                    }
                    if (!mandatory && !managing) Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onAddPeak != null) BoutonRefonte("+ " + tr("Ajouter mon pic"), principal = true, onClick = onAddPeak)
                        if (onOpenWhereToSurf != null) Box {
                            BoutonRefonte(tr("Où surfer ?"), hauteur = 40.dp, onClick = onOpenWhereToSurf)
                            if (whereToSurfDot) Box(
                                modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 16.dp).size(9.dp)
                                    .clip(RoundedCornerShape(50)).background(Color(0xFFF29A1A))
                            )
                        }
                    }
                }
                val pending = replacing
                if (pending != null) ReplaceSheet(favorites, onCancel = { replacing = null }) { name ->
                    onReplaceFavorite(pending, currentFavorites.take(FAVORITE_SLOTS).indexOf(name))
                    replacing = null
                }
            }
        }
    }
}

/** Le petit titre gris au-dessus d'une carte. */
@Composable
private fun Etiquette(text: String, onClick: (() -> Unit)? = null) {
    Text(
        tr(text), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(),
        modifier = (if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(start = 4.dp, end = 4.dp, bottom = 4.dp)
    )
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    val dark = isDarkSurfaceTheme()
    val forme = RoundedCornerShape(50)
    val fond = if (dark) Color(0xFF102A3A) else MaterialTheme.colorScheme.surfaceVariant
    val bord = if (dark) Color(0xFF2A5566) else MaterialTheme.colorScheme.outlineVariant
    BasicTextField(
        value = query, onValueChange = onChange, singleLine = true,
        textStyle = TextStyle(fontSize = 16.sp, color = Refonte.texte(), fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
        cursorBrush = SolidColor(Refonte.accent()),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { field ->
            Row(
                modifier = Modifier.clip(forme).background(fond).border(BorderStroke(1.dp, bord), forme).height(46.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsIcon(SettingsIcons.Search, Refonte.grise(), 20.dp)
                Box(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                    if (query.isEmpty()) Text(tr("Rechercher un spot"), fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Refonte.grise(), maxLines = 1)
                    field()
                }
                if (query.isNotEmpty()) Box(modifier = Modifier.size(32.dp).clickable { onChange("") }, contentAlignment = Alignment.Center) {
                    SettingsIcon(SettingsIcons.Close, Refonte.grise(), 18.dp)
                }
            }
        }
    )
}

/** L'étoile à toucher : pleine et jaune pour un favori, au trait sinon. */
@Composable
internal fun SpotStar(favorite: Boolean, onClick: () -> Unit, size: Dp = 20.dp, outline: Color = Refonte.grise()) {
    Box(
        modifier = Modifier.size(size + 14.dp).clip(RoundedCornerShape(50)).clickable(onClickLabel = tr("Mettre en favori"), onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        SettingsIcon(if (favorite) SettingsIcons.StarFull else SettingsIcons.Star, if (favorite) Refonte.Favori else outline, size)
    }
}

internal fun heightText(heightM: Double): String = formatDecimal(heightM, 1).replace('.', ',')

/** La taille d'un spot dans une liste ; « large » en petit quand c'est la houle du large (spot sans part sûre). */
@Composable
private fun ListHeight(now: SpotNow, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        Text(heightText(now.heightM) + " m", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Refonte.accent(), modifier = Modifier.alignByBaseline())
        if (now.offshore) Text(" " + tr("large"), fontSize = 11.sp, color = Refonte.grise(), modifier = Modifier.alignByBaseline())
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpotRow(name: String, favorite: Boolean, now: SpotNow?, onStar: (() -> Unit)?, onOpen: () -> Unit, onLong: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().combinedClickable(onLongClick = onLong, onClick = onOpen).height(52.dp).padding(start = 5.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onStar != null) SpotStar(favorite, onStar) else Spacer(modifier = Modifier.width(8.dp))
        Text(spotLabel(name), fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 5.dp))
        if (now != null) ListHeight(now, Modifier.padding(horizontal = 8.dp))
        ChevronTrait(SettingsIcons.Chevron, Refonte.grise(), 16.dp)
    }
}

/** La ligne d'un pic à soi : la même qu'un spot, avec son spot de référence et la suppression. */
@Composable
private fun PeakRow(peak: MyPeak, favorite: Boolean, now: SpotNow?, onStar: () -> Unit, onDelete: ((String) -> Unit)?, onOpen: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val info = MyPeaks.info(peak.latitude, peak.longitude)
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen).defaultMinSize(minHeight = 52.dp).padding(start = 5.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SpotStar(favorite, onStar)
        Column(modifier = Modifier.weight(1f).padding(start = 5.dp)) {
            Text(spotLabel(peak.name), fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (info.computed) tr("près de") + " " + spotLabel(info.reference.name) + " · " +
                    MyPeaks.formatFactor(MyPeaks.factor(info, 290.0, 12.0, 1.5)) + " " + tr("par houle d'ouest-nord-ouest")
                else tr("prévision de") + " " + spotLabel(info.reference.name) + " · " + tr("hors de la zone calculée"),
                fontSize = 12.sp, color = Refonte.grise()
            )
        }
        if (now != null) ListHeight(now, Modifier.padding(start = 8.dp))
        Box {
            IconeAction(SettingsIcons.Bin, tr("Supprimer ce pic"), Refonte.grise()) { menu = true }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(tr("Supprimer ce pic")) }, onClick = { menu = false; onDelete?.invoke(peak.name) })
            }
        }
    }
}

/** « Gérer » (maquette 08) : l'étoile retire, la poignée déplace. */
@Composable
private fun ManageFavorites(favorites: List<String>, spotNow: (String) -> SpotNow?, onStar: (String) -> Unit, onMove: (Int, Int) -> Unit) {
    val rowPx = with(LocalDensity.current) { 62.dp.toPx() }
    val current by rememberUpdatedState(favorites)
    val grip = Refonte.grise()
    CarteRefonte {
        favorites.forEachIndexed { i, name ->
            key(name) {
                if (i > 0) SeparateurCarte()
                Row(modifier = Modifier.fillMaxWidth().height(62.dp).padding(start = 3.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    SpotStar(true, { onStar(name) }, size = 24.dp)
                    Text(spotLabel(name), fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 5.dp))
                    spotNow(name)?.let { ListHeight(it) }
                    Canvas(
                        modifier = Modifier.padding(start = 6.dp).size(40.dp).pointerInput(name) {
                            var moved = 0f
                            detectDragGestures(onDragStart = { moved = 0f }) { change, amount ->
                                change.consume()
                                moved += amount.y
                                val from = current.indexOf(name)
                                if (moved > rowPx / 2 && from < current.lastIndex) { onMove(from, from + 1); moved -= rowPx }
                                else if (moved < -rowPx / 2 && from > 0) { onMove(from, from - 1); moved += rowPx }
                            }
                        }
                    ) {
                        val w = 14.dp.toPx()
                        for (k in -1..1) {
                            val y = size.height / 2 + k * 4.5.dp.toPx()
                            drawLine(grip, Offset((size.width - w) / 2, y), Offset((size.width + w) / 2, y), 1.6.dp.toPx(), StrokeCap.Round)
                        }
                    }
                }
            }
        }
    }
}

/** « Remplacer lequel ? » : les 3 favoris, posés en bas de la page assombrie. */
@Composable
internal fun BoxScope.ReplaceSheet(favorites: List<String>, onCancel: () -> Unit, onPick: (String) -> Unit) {
    Box(modifier = Modifier.matchParentSize().background(Color(0xCC02080D)).clickable(onClick = onCancel))
    Column(modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 520.dp).padding(horizontal = 6.dp, vertical = 12.dp)) {
        CarteRefonte(modifier = Modifier.border(BorderStroke(1.dp, Color(0xFF4FB8CC)), RoundedCornerShape(16.dp))) {
            Text(tr("Remplacer lequel ?"), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp))
            favorites.forEach { name ->
                SeparateurCarte()
                Row(modifier = Modifier.fillMaxWidth().clickable { onPick(name) }.height(52.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    SettingsIcon(SettingsIcons.StarFull, Refonte.Favori, 20.dp)
                    Text(spotLabel(name), fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 12.dp))
                }
            }
            Text(
                tr("Annuler"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable(onClick = onCancel).padding(vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun CountryTabs(names: List<String>, selected: String, onSelect: (String) -> Unit) {
    val trait = if (isDarkSurfaceTheme()) Color(0x1CFFFFFF) else MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = Modifier.fillMaxWidth().drawBehind { drawRect(trait, Offset(0f, size.height - 1.dp.toPx())) },
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        names.forEach { name ->
            val on = name == selected
            Text(
                tr(name), fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = if (on) Refonte.texte() else Refonte.grise(),
                modifier = Modifier.clickable { onSelect(name) }
                    .drawBehind { if (on) drawRect(Refonte.Souligne, Offset(0f, size.height - 3.dp.toPx())) }
                    .padding(start = 2.dp, end = 2.dp, top = 4.dp, bottom = 11.dp)
            )
        }
    }
}

/** La tuile d'une région : son nom, son vent en haut à droite, ses vagues (mini et maxi, ou une seule à la moyenne). */
@Composable
private fun RegionTile(name: String, spots: List<SpotNow>, windUnit: String, chosen: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val wind = regionWind(spots)
    val waves = regionWaves(spots)
    val offshore = regionPool(spots).any { it.offshore }
    Box(
        modifier = modifier.height(128.dp).fondCarte()
            .then(if (chosen) Modifier.border(BorderStroke(1.dp, Refonte.accent()), RoundedCornerShape(16.dp)) else Modifier)
            .clickable(onClick = onClick).padding(start = 12.dp, end = 9.dp, top = 8.dp, bottom = 10.dp)
    ) {
        // Le nom laisse la place du vent ; trop long, il passe sur deux lignes.
        Text(
            tr(name), fontSize = 17.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(end = 70.dp, top = 3.dp)
        )
        if (wind != null) Row(modifier = Modifier.align(Alignment.TopEnd), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 3.dp)) {
                WindArrow(wind.windFrom, wind.windColor, 17.dp)
                Text(SurfUnitsHelper.formatCardinalFr(compassOf(wind.windFrom)), fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(SurfUnitsHelper.formatWindValue(wind.windKmh, windUnit), fontSize = 20.sp, lineHeight = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(SurfUnitsHelper.getWindUnitSymbol(windUnit), fontSize = 10.sp, lineHeight = 11.sp, color = Refonte.grise())
            }
        }
        Row(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
            waves.forEachIndexed { i, (height, color) ->
                if (i > 0) Text(tr("à"), fontSize = 14.sp, color = Refonte.grise(), modifier = Modifier.padding(bottom = 2.dp))
                val single = waves.size == 1
                Column {
                    Box(modifier = Modifier.height(30.dp), contentAlignment = Alignment.BottomStart) { WaveDrawing(height, color) }
                    Row(modifier = Modifier.padding(top = 2.dp)) {
                        Text(heightText(height), fontSize = if (single) 30.sp else 24.sp, lineHeight = if (single) 32.sp else 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.alignByBaseline())
                        Text(if (single) " " + tr("m en moy.") else " m", fontSize = 13.sp, color = Refonte.grise(), modifier = Modifier.alignByBaseline())
                        if (offshore) Text(" " + tr("large"), fontSize = 10.sp, color = Refonte.grise(), maxLines = 1, softWrap = false, modifier = Modifier.alignByBaseline())
                    }
                }
            }
        }
    }
}

private val COMPASS_16 = arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")

/** La provenance en lettres (abréviation anglaise, que [SurfUnitsHelper.formatCardinalFr] met en français). */
internal fun compassOf(degrees: Float): String = COMPASS_16[(((degrees % 360 + 360) % 360 + 11.25f) / 22.5f).toInt() % 16]

/** La petite flèche du vent : elle pointe là où il va. */
@Composable
internal fun WindArrow(from: Float, color: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val u = this.size.width / 24f
        val path = Path().apply { moveTo(2 * u, 3 * u); lineTo(23 * u, 12 * u); lineTo(2 * u, 21 * u); lineTo(7 * u, 12 * u); close() }
        rotate(from + 90f) { drawPath(path, color) }
    }
}

private fun wavePath(start: Float, end: Float): Path = Path().apply {
    moveTo(start, 0f); lineTo(0f, 0f)
    cubicTo(14f, 0f, 20f, -18f, 34f, -19f)
    cubicTo(42f, -20f, 48f, -14f, 45f, -9f)
    cubicTo(43f, -13f, 36f, -13f, 36f, -8f)
    cubicTo(36f, -3f, 41f, 0f, 48f, 0f)
    lineTo(end, 0f)
}

/** Une petite vague posée sur sa ligne de base ([baseline]), de [width] de large (48 unités de dessin) à partir de [left]. */
internal fun DrawScope.drawWave(left: Float, baseline: Float, width: Float, color: Color, stroke: Float, margin: Float = 0f) {
    val k = width / 48f
    val path = wavePath(-margin, 48f + margin)
    translate(left, baseline) {
        scale(k, k, Offset.Zero) {
            drawPath(path, color.copy(alpha = 0.3f))
            drawPath(path, color, style = Stroke(stroke / k, cap = StrokeCap.Round))
        }
    }
}

/** La vague d'une tuile, dans une des trois tailles. */
@Composable
private fun WaveDrawing(heightM: Double, color: Color) {
    val k = floatArrayOf(0.75f, 0.95f, 1.15f)[waveSizeStep(heightM)]
    Canvas(modifier = Modifier.size((58 * k).dp, (24 * k).dp)) {
        val unit = size.width / 58f
        drawWave(left = 5 * unit, baseline = size.height - 2 * unit, width = 48 * unit, color = color, stroke = 2.dp.toPx(), margin = 5f)
    }
}
