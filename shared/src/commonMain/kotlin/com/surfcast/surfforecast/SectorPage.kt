package com.surfcast.surfforecast

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Ce que la page d'un secteur garde : secteur, filtre, spot choisi, cran de la feuille et les deux tiroirs. */
internal class SectorPageState(start: SurfSector) {
    var sector by mutableStateOf(start)
    var filter by mutableStateOf(SectorFilter.TOUS)
    var chosen by mutableStateOf<String?>(null)
    var detent by mutableStateOf(1)
    var menu by mutableStateOf(false)
    var card by mutableStateOf<String?>(null)

    /** Le retour ferme d'abord un tiroir, puis redescend la feuille plein écran ; faux s'il n'y avait rien à fermer. */
    fun back(): Boolean {
        when {
            card != null -> card = null
            menu -> menu = false
            detent == 2 -> detent = 1
            else -> return false
        }
        return true
    }
}

/**
 * La page d'un secteur (maquette « carte de région », dessin E) : la carte, la feuille qu'on tire avec la liste des spots,
 * et en haut le nom du secteur, les secteurs voisins, le menu, la date et l'heure. [onChoose] ouvre un spot, [onStar] ajoute
 * ou retire un favori. Seuls les spots du secteur ouvert et les favoris sont chargés.
 */
@Composable
internal fun SectorPage(
    page: SectorPageState,
    favorites: List<String>,
    spotNow: (String) -> SpotNow?,
    onLoadSpots: (List<String>, Boolean) -> Unit,
    windUnit: String,
    stars: Boolean,
    onChoose: (String) -> Unit,
    onStar: (String) -> Unit,
    onClose: () -> Unit
) {
    val sector = page.sector
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(sector, favorites) {
        // Un secteur seulement traversé en faisant glisser la carte n'est pas demandé (quota d'Open-Meteo).
        if (!first) delay(600)
        first = false
        onLoadSpots((sector.spots.map { it.name } + favorites).distinct(), true)
    }

    BoxWithConstraints(Modifier.widthIn(max = 520.dp).fillMaxSize().clipToBounds()) {
        val w = maxWidth.value
        val h = maxHeight.value
        val density = LocalDensity.current.density
        val heights = sheetHeights(h)
        val scope = rememberCoroutineScope()
        val map = remember { SectorMapState(scope) }
        val list = rememberLazyListState()
        var drag by remember { mutableStateOf<Float?>(null) }
        var byFinger by remember { mutableStateOf(false) }
        val frame = MapFrame(w, h, heights[page.detent])
        map.frame = frame

        val best = bestSpot(sector.spots, spotNow)
        val rows = sectorList(sector.spots, page.filter, favorites, spotNow)
        val shownRows by rememberUpdatedState(rows)

        LaunchedEffect(w, h) { if (map.view == null) map.view = keepNearCoast(sectorView(page.sector.spots, map.frame), map.frame, map.coast) }
        // La carte qu'on fait glisser change de secteur.
        LaunchedEffect(map) {
            snapshotFlow { map.view }.collect { v ->
                if (v == null || !byFinger) return@collect
                val f = map.frame
                val s = sectorAt(v.x, v.y - (f.middle - f.visibleMiddle) / worldSize(v.z))
                if (s != page.sector) { page.sector = s; page.chosen = null; list.scrollToItem(0) }
            }
        }

        fun recadrer(s: SurfSector, millis: Int) {
            byFinger = false
            map.fly(sectorView(s.spots, map.frame), millis, s)
        }
        fun goTo(s: SurfSector) {
            page.sector = s
            page.chosen = null
            page.menu = false
            recadrer(s, 750)
            scope.launch { list.scrollToItem(0) }
        }
        fun detent(to: Int) {
            page.detent = to
            if (to < 2) {
                map.frame = MapFrame(w, h, heights[to])
                recadrer(page.sector, 350)
            }
        }
        fun approach(name: String) {
            val spot = sector.spots.firstOrNull { it.name == name } ?: SurfDatabase.findSpotByName(name) ?: return
            byFinger = false
            map.view?.let { map.fly(spotView(spot, it, map.frame), 450) }
        }
        // Premier toucher : choisir le spot et zoomer. Second toucher : ses prévisions.
        fun choose(name: String) {
            page.chosen = name
            if (page.detent == 2) { page.detent = 1; map.frame = MapFrame(w, h, heights[1]) }
            approach(name)
        }
        fun tapRow(name: String) {
            if (page.chosen == name) onChoose(name) else choose(name)
        }
        fun tapMap(names: List<String>) {
            val v = map.view ?: return
            byFinger = false
            if (names.size > 1) {
                // Un groupe : on approche jusqu'à ce qu'il s'ouvre.
                val spots = names.mapNotNull { SurfDatabase.findSpotByName(it) }
                val target = followView(spots, MapFrame(w, h, map.frame.sheet)) ?: return
                val z = target.z.coerceAtLeast(v.z + 1.2).coerceAtMost(SECTOR_ZOOM_MAX)
                val points = spots.map(::worldPoint)
                val x = (points.minOf { it.x } + points.maxOf { it.x }) / 2
                val y = (points.minOf { it.y } + points.maxOf { it.y }) / 2
                map.fly(MapView(x, y + (frame.middle - frame.visibleMiddle) / worldSize(z), z), 550)
                return
            }
            val name = names.firstOrNull() ?: return
            if (page.chosen == name) { onChoose(name); return }
            sectorOf(name)?.let { if (it != page.sector) page.sector = it }
            if (page.filter != SectorFilter.TOUS && sectorList(page.sector.spots, page.filter, favorites, spotNow).none { it.name == name }) page.filter = SectorFilter.TOUS
            page.chosen = name
            if (page.detent == 0) { page.detent = 1; map.frame = MapFrame(w, h, heights[1]) }
            val index = sectorList(page.sector.spots, page.filter, favorites, spotNow).indexOfFirst { it.name == name }
            if (index >= 0) scope.launch { delay(60); list.animateScrollToItem(max(index - 2, 0)) }
            if (v.z < SECTOR_ZOOM_NAMES + 0.5) approach(name)
        }

        SectorMap(
            state = map, sector = sector, favorites = favorites, best = best, chosen = page.chosen,
            listed = { list.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }.toSet() },
            spotNow = spotNow, onTap = ::tapMap, onMoved = { byFinger = true }, modifier = Modifier.fillMaxSize()
        )

        if (page.detent < 2) Text(
            "© IGN", fontSize = 11.sp, color = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = (heights[page.detent] + 6).dp)
        )

        // La feuille.
        val animated by animateFloatAsState(heights[page.detent], if (drag != null) snap() else tween(220))
        val sheet = drag ?: animated
        // Quand le doigt fait défiler la liste, la carte va en douceur sur les spots affichés.
        // Seuls le doigt et la molette : le défilement que la liste fait toute seule (ligne touchée ramenée à l'écran) ne compte pas.
        val gesture = remember { booleanArrayOf(false) }
        val follow = remember(map, list) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (gesture[0] && source == NestedScrollSource.UserInput && page.detent < 2 && abs(available.y) > 0f) {
                        byFinger = false
                        map.follow(target = {
                            val info = list.layoutInfo
                            val items = shownRows
                            val visible = info.visibleItemsInfo.filter {
                                val m = it.offset + it.size / 2
                                m > info.viewportStartOffset && m < info.viewportEndOffset
                            }
                            // Les cinq premiers de la liste affichée : assez près pour que les noms tiennent.
                            val from = visible.firstOrNull()?.index?.coerceAtMost(max(items.size - 5, 0))
                            if (from == null) null else followView(items.subList(min(from, items.size), min(from + 5, items.size)), map.frame)
                                ?.let { keepNearCoast(it, map.frame, map.coast) }
                        }, active = { list.isScrollInProgress })
                    }
                    return Offset.Zero
                }
            }
        }
        val sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        val dark = isDarkSurfaceTheme()
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(sheet.dp).hintAnchor(PageHints.SECTEUR).clip(sheetShape)
                .background(if (dark) Color(0xFF0A1C2A) else Refonte.fond())
                .border(BorderStroke(1.dp, if (dark) Color(0xFF2F6A7A) else Refonte.grise().copy(alpha = 0.4f)), sheetShape)
                .pointerInput(Unit) { detectTapGestures {} }
        ) {
            Column(
                Modifier.fillMaxWidth().pointerInput(heights) {
                    var moved = 0f
                    var start = 0f
                    detectVerticalDragGestures(
                        onDragStart = { moved = 0f; start = heights[page.detent]; map.stop() },
                        onDragCancel = { drag = null },
                        onDragEnd = {
                            val height = drag ?: start
                            drag = null
                            val near = heights.indices.minBy { abs(heights[it] - height) }
                            detent(if (near == page.detent) (page.detent + if (moved < 0) 1 else -1).coerceIn(0, 2) else near)
                        }
                    ) { change, amount ->
                        change.consume()
                        moved += amount / density
                        drag = (start - moved).coerceIn(min(80f, heights[2]), heights[2])
                    }
                }.pointerInput(heights) { detectTapGestures { detent((page.detent + 1) % 3) } }
                    .padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp).size(40.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF5F7A89)))
                Text(
                    tr("Dans le secteur") + " " + sector.afterSector, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold,
                    color = Refonte.grise(), modifier = Modifier.padding(start = 2.dp, end = 2.dp, bottom = 6.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(SectorFilter.TOUS to "Tous", SectorFilter.TOP to "Top", SectorFilter.FAVORIS to "Favoris").forEach { (f, label) ->
                        val on = page.filter == f
                        val pill = RoundedCornerShape(50)
                        Box(
                            Modifier.weight(1f).height(34.dp).clip(pill)
                                .background(if (on) Refonte.accent() else if (dark) Color(0xFF102A3A) else Color.Transparent)
                                .border(BorderStroke(1.dp, if (on) Refonte.accent() else Color(0xFF2A5566)), pill)
                                .clickable { byFinger = false; map.stop(); page.filter = f; scope.launch { list.scrollToItem(0) } },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tr(label), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = if (on) (if (dark) Color(0xFF08141C) else Color.White) else Refonte.texte())
                        }
                    }
                }
            }
            val watch = Modifier.pointerInput(Unit) {
                awaitPointerEventScope {
                    var from = Offset.Zero
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val at = event.changes.firstOrNull()?.position ?: continue
                        when (event.type) {
                            PointerEventType.Press -> { from = at; gesture[0] = false }
                            PointerEventType.Move -> if (event.changes.any { it.pressed } && (at - from).getDistance() > viewConfiguration.touchSlop) gesture[0] = true
                            PointerEventType.Scroll -> gesture[0] = true
                        }
                    }
                }
            }
            LazyColumn(state = list, modifier = Modifier.weight(1f).fillMaxWidth().nestedScroll(follow).then(watch)) {
                items(rows, key = { it.name }) { spot ->
                    SectorRow(
                        spot.name, spotNow(spot.name), windUnit, favorite = spot.name in favorites, best = spot.name == best,
                        chosen = spot.name == page.chosen, onClick = { tapRow(spot.name) },
                        onCard = { if (page.chosen != spot.name) choose(spot.name); page.card = spot.name }
                    )
                }
                if (rows.isEmpty()) item {
                    Text(
                        if (page.filter == SectorFilter.FAVORIS) tr("Aucun favori dans ce secteur.") else tr("Chargement des prévisions..."),
                        fontSize = 14.sp, color = Refonte.grise(), modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        SectorHeader(
            sector,
            onPrevious = { goTo(SURF_SECTORS[(SURF_SECTORS.indexOf(page.sector) + SURF_SECTORS.size - 1) % SURF_SECTORS.size]) },
            onNext = { goTo(SURF_SECTORS[(SURF_SECTORS.indexOf(page.sector) + 1) % SURF_SECTORS.size]) },
            onMenu = { page.menu = true },
            onClose = onClose
        )

        if (page.menu) SectorDrawer(tr("Zones"), onClose = { page.menu = false }) {
            SURF_SECTORS.forEach { s ->
                SeparateurCarte()
                Row(
                    Modifier.fillMaxWidth().clickable { goTo(s) }.heightIn(min = 46.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (s == page.sector) Refonte.accent() else Refonte.texte())
                    Text("${s.spots.size} spots", fontSize = 13.sp, color = Refonte.grise())
                }
            }
        }

        val card = page.card
        if (card != null) SectorDrawer(spotLabel(card), onClose = { page.card = null }) {
            val now = spotNow(card)
            if (now == null) Text(tr("Chargement des prévisions..."), fontSize = 15.sp, color = Refonte.grise(), modifier = Modifier.padding(vertical = 14.dp))
            else {
                Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        heightText(now.heightM) + " m", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                        color = if (now.color.red + now.color.green > 1.2f) Color(0xFF061018) else Color.White,
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(now.color).padding(horizontal = 12.dp, vertical = 3.dp)
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        now.band?.let { Text(tr(it.label), fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                        if (now.offshore) Text(tr("houle du large"), fontSize = 12.sp, color = Refonte.grise())
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Vent") + " " + SurfUnitsHelper.formatWindValue(now.windKmh, windUnit) + " " + SurfUnitsHelper.getWindUnitSymbol(windUnit), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.padding(horizontal = 6.dp)) { WindArrow(now.windFrom, now.windColor, 12.dp) }
                    Text(SurfUnitsHelper.formatCardinalFr(compassOf(now.windFrom)), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            BoutonRefonte(tr("Voir les prévisions"), principal = true, onClick = { onChoose(card) })
            if (stars) {
                Spacer(Modifier.height(8.dp))
                BoutonRefonte(if (card in favorites) tr("Retirer des favoris") else tr("Ajouter aux favoris"), onClick = { page.card = null; onStar(card) })
            }
        }

        // La petite bulle de la page, une seule fois : carte et notes du secteur là, rien d'ouvert par-dessus.
        PageHint(
            PageHints.SECTEUR,
            ready = map.view != null && page.sector.spots.any { spotNow(it.name) != null } && !page.menu && page.card == null && page.detent < 2
        ) {
            SpotMarkLegend()
            ColorLegend()
        }
    }
}

/** Une ligne : la couleur de la note, le nom, la taille au bord, le vent, la flèche, la direction ; le chevron ouvre la fiche. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectorRow(
    name: String, now: SpotNow?, windUnit: String, favorite: Boolean, best: Boolean, chosen: Boolean,
    onClick: () -> Unit, onCard: () -> Unit
) {
    val dark = isDarkSurfaceTheme()
    Box(Modifier.fillMaxWidth().height(1.dp).background(if (dark) Color(0x14FFFFFF) else Refonte.grise().copy(alpha = 0.2f)))
    Row(
        Modifier.fillMaxWidth().background(if (chosen) (if (dark) Color(0xFF12455A) else Refonte.accent().copy(alpha = 0.15f)) else Color.Transparent)
            .height(IntrinsicSize.Min).heightIn(min = 44.dp)
    ) {
        Box(Modifier.padding(start = 8.dp, top = 7.dp, bottom = 7.dp).width(4.dp).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(now?.color ?: Color(0xFF5F7A89)))
        FlowRow(
            Modifier.weight(1f).align(Alignment.CenterVertically).clickable(onClick = onClick).padding(start = 10.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically
        ) {
            if (favorite) SettingsIcon(SettingsIcons.StarFull, Refonte.Favori, 14.dp)
            if (best) BestMark()
            Text(spotLabel(name), fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            if (now != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("· ", fontSize = 13.sp, color = Refonte.grise())
                    Text(heightText(now.heightM) + " m", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
                    if (now.offshore) Text(" " + tr("large"), fontSize = 11.sp, color = Refonte.grise())
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "· " + SurfUnitsHelper.formatWindValue(now.windKmh, windUnit) + " " + SurfUnitsHelper.getWindUnitSymbol(windUnit),
                        fontSize = 13.sp, color = Refonte.grise()
                    )
                    Box(Modifier.padding(horizontal = 4.dp)) { WindArrow(now.windFrom, now.windColor, 11.dp) }
                    Text(SurfUnitsHelper.formatCardinalFr(compassOf(now.windFrom)), fontSize = 13.sp, color = Refonte.grise())
                }
            }
        }
        Box(
            Modifier.width(44.dp).fillMaxHeight().clickable(onClickLabel = tr("Fiche") + " : " + spotLabel(name), onClick = onCard),
            contentAlignment = Alignment.Center
        ) { Chevron(1, Refonte.grise(), 16f) }
    }
}

/** La coupe du meilleur spot du moment. */
@Composable
private fun BestMark() {
    val color = Refonte.texte()
    Canvas(Modifier.size(14.dp)) {
        val u = size.width / 24f
        val cup = Path().apply {
            moveTo(7 * u, 4 * u); lineTo(17 * u, 4 * u); lineTo(17 * u, 9 * u)
            cubicTo(17 * u, 15.6f * u, 7 * u, 15.6f * u, 7 * u, 9 * u); close()
            moveTo(7 * u, 5 * u); lineTo(4 * u, 5 * u); cubicTo(4 * u, 9 * u, 5.5f * u, 10 * u, 7.5f * u, 10 * u)
            moveTo(17 * u, 5 * u); lineTo(20 * u, 5 * u); cubicTo(20 * u, 9 * u, 18.5f * u, 10 * u, 16.5f * u, 10 * u)
            moveTo(12 * u, 14 * u); lineTo(12 * u, 19 * u); moveTo(8 * u, 20 * u); lineTo(16 * u, 20 * u)
        }
        drawPath(cup, color, style = Stroke(2 * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Un chevron au trait : 0 à gauche, 1 à droite, 2 vers le bas. */
@Composable
private fun Chevron(way: Int, color: Color, size: Float) {
    Canvas(Modifier.size(size.dp)) {
        val u = this.size.width / 24f
        val path = Path().apply {
            when (way) {
                0 -> { moveTo(15 * u, 5 * u); lineTo(8 * u, 12 * u); lineTo(15 * u, 19 * u) }
                1 -> { moveTo(9 * u, 5 * u); lineTo(16 * u, 12 * u); lineTo(9 * u, 19 * u) }
                else -> { moveTo(5 * u, 9 * u); lineTo(12 * u, 16 * u); lineTo(19 * u, 9 * u) }
            }
        }
        drawPath(path, color, style = Stroke(2 * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** « Vendredi 1er janvier · 14 h » : le jour et l'heure des conditions montrées (l'heure pleine la plus proche). */
internal fun sectorDateLine(now: kotlinx.datetime.LocalDateTime): String {
    val date = now.date
    val days = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    val day = tr(days[(((date.toEpochDays().toLong() + 3) % 7 + 7) % 7).toInt()])
    val number = if (date.day == 1) "1er" else "${date.day}"
    val hour = min(now.hour + if (now.minute >= 30) 1 else 0, 23)
    return "$day $number ${frenchMonthName(date)} · $hour h"
}

@Composable
private fun SectorHeader(sector: SurfSector, onPrevious: () -> Unit, onNext: () -> Unit, onMenu: () -> Unit, onClose: () -> Unit) {
    var line by remember { mutableStateOf(sectorDateLine(nowLocalDateTime())) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); line = sectorDateLine(nowLocalDateTime()) } }
    val grey = Refonte.grise()
    Box(
        Modifier.fillMaxWidth().height(SECTOR_HEADER.dp).background(Refonte.fond().copy(alpha = 0.92f))
            .pointerInput(Unit) { detectTapGestures {} }
    ) {
        Row(Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp, 54.dp).clickable(onClickLabel = tr("Zone précédente"), onClick = onPrevious), contentAlignment = Alignment.Center) { Chevron(0, Refonte.texte(), 22f) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Row(Modifier.clickable(onClick = onMenu).height(54.dp).padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.width(IntrinsicSize.Max)) {
                        Text(sector.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(Modifier.fillMaxWidth().height(3.dp).background(Refonte.Souligne))
                    }
                    Spacer(Modifier.width(7.dp))
                    Chevron(2, grey, 16f)
                }
            }
            Box(Modifier.size(48.dp, 54.dp).clickable(onClickLabel = tr("Zone suivante"), onClick = onNext), contentAlignment = Alignment.Center) { Chevron(1, Refonte.texte(), 22f) }
        }
        Text(line, fontSize = 13.sp, color = grey, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = 60.dp))
        Box(
            Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 52.dp).size(40.dp, 36.dp).clickable(onClickLabel = tr("Fermer"), onClick = onClose),
            contentAlignment = Alignment.Center
        ) { SettingsIcon(SettingsIcons.Close, grey, 19.dp) }
    }
}

/** Un tiroir posé en bas, sur la page assombrie : les zones, ou la fiche d'un spot. */
@Composable
private fun BoxScope.SectorDrawer(title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.matchParentSize().background(Color(0x8802080D)).pointerInput(Unit) { detectTapGestures { onClose() } })
    val shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    val dark = isDarkSurfaceTheme()
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = 560.dp).clip(shape)
            .background(if (dark) Color(0xFF0C2635) else Refonte.fond())
            .pointerInput(Unit) { detectTapGestures {} }
            .verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Box(Modifier.size(44.dp).clickable(onClickLabel = tr("Fermer"), onClick = onClose), contentAlignment = Alignment.Center) {
                SettingsIcon(SettingsIcons.Close, Refonte.grise(), 20.dp)
            }
        }
        content()
    }
}

/**
 * La page ouverte par [openSector], par-dessus l'écran affiché. La fermer y ramène ; ouvrir un spot appelle [onOpenSpot].
 */
@Composable
internal fun SectorRequestHost(
    currentFavorites: List<String?>,
    spotNow: (String) -> SpotNow?,
    onLoadSpots: (List<String>, Boolean) -> Unit,
    windUnit: String,
    onOpenSpot: (String) -> Unit,
    onToggleFavorite: (String) -> Boolean,
    onReplaceFavorite: (String, Int) -> Unit
) {
    val id = SectorRequest.id ?: return
    val sector = sectorById(id) ?: return
    val page = remember(id) { SectorPageState(sector) }
    var replacing by remember { mutableStateOf<String?>(null) }
    val favorites = currentFavorites.take(FAVORITE_SLOTS).filterNotNull()
    fun close() { SectorRequest.id = null }
    Dialog(
        onDismissRequest = { if (replacing != null) replacing = null else if (!page.back()) close() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Refonte.fond(), contentColor = Refonte.texte()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                SectorPage(
                    page, favorites, spotNow, onLoadSpots, windUnit, stars = true,
                    onChoose = { close(); onOpenSpot(it) },
                    onStar = { if (!onToggleFavorite(it)) replacing = it },
                    onClose = ::close
                )
                val pending = replacing
                if (pending != null) ReplaceSheet(favorites, onCancel = { replacing = null }) { name ->
                    onReplaceFavorite(pending, currentFavorites.take(FAVORITE_SLOTS).indexOf(name))
                    replacing = null
                }
            }
        }
    }
}
