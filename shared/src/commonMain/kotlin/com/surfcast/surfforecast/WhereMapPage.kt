package com.surfcast.surfforecast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.roundToInt

// « Où surfer » : la houle, la période ou le vent sur l'Atlantique et l'Europe, puis la façade d'un pays, puis un secteur et ses spots.
// Maquette validée le 1er janvier 2027 : `docs/refonte-suite/europe/proto.html` (branche des documents).

private val PANEL = Color(0xF00A1C2A)
private val PANEL_EDGE = Color(0xFF2A5566)
private val CHOSEN = Color(0xFF0E6F82)
private val FAR_DAY = Color(0xFF8C9EA9)

private fun lineIcon(name: String, width: Float, vararg paths: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        paths.forEach {
            addPath(addPathNodes(it), stroke = SolidColor(Color.Black), strokeLineWidth = width, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        }
    }.build()

private val SwellIcon by lazy { lineIcon("houle", 1.7f, "M3 15c3 0 4-7 9-7 3 0 4 2 3 4-1-1-3-1-3 1s2 3 4 3h5", "M3 19h18") }
private val PeriodIcon by lazy { lineIcon("periode", 1.7f, "M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0", "M12 8v4l3 2") }
private val WindIcon by lazy { lineIcon("vent", 1.7f, "M3 8h10a2.5 2.5 0 1 0-2.5-2.5", "M3 12h15a2.5 2.5 0 1 1-2.5 2.5", "M3 16h7") }
private val NowIcon by lazy { lineIcon("maintenant", 2f, "M4 5v5h5", "M4.5 10a8 8 0 1 1-.4 4", "M12 8v4.5l3 1.7") }
private val ThinClose by lazy { lineIcon("fermer", 2.4f, "M6 6l12 12M18 6L6 18") }
private val RightIcon by lazy { lineIcon("ouvrir", 2.4f, "M9 6l6 6-6 6") }
private val LeftIcon by lazy { lineIcon("replier", 2.4f, "M15 6l-6 6 6 6") }
private val DownIcon by lazy { lineIcon("choisir", 2.6f, "M6 9l6 6 6-6") }
private val PlayIcon by lazy {
    ImageVector.Builder("lecture", 24.dp, 24.dp, 24f, 24f).addPath(addPathNodes("M7 4l13 8-13 8z"), fill = SolidColor(Color.Black)).build()
}
private val PauseIcon by lazy {
    ImageVector.Builder("pause", 24.dp, 24.dp, 24f, 24f).addPath(addPathNodes("M6 4h4v16H6zM14 4h4v16h-4z"), fill = SolidColor(Color.Black)).build()
}

private fun iconOf(m: MapMode) = when (m) { MapMode.SWELL -> SwellIcon; MapMode.PERIOD -> PeriodIcon; MapMode.WIND -> WindIcon }

@Composable
fun WhereMapPage(
    prefs: KeyValueStore,
    /** Le spot ouvert dans l'appli : la référence de « Reste à … » et « Ça vaut le déplacement ». */
    homeSpot: String?,
    favorites: List<String>,
    windUnit: String,
    /** Le réglage « Modèle » : les spots suivent ce site, et la mer prend le fichier le plus proche. null = Auto. */
    site: ForecastSite? = null,
    hoursOf: (String) -> List<HourlyUiModel>?,
    facingOf: (String) -> Int?,
    spotsFailed: Boolean,
    onLoadSpots: (List<String>) -> Unit,
    onOpenSpot: (String) -> Unit,
    onSearch: () -> Unit,
    onClose: () -> Unit,
    from: HomeMapRequest? = null
) {
    val scope = rememberCoroutineScope()
    val conditions = remember { SpotConditions(hoursOf, facingOf) }
    val s = remember { WhereMapState(prefs, scope, conditions) }
    s.from = from
    s.home = homeSpot?.let { mapSpotNamed(it) }
    s.favorites = favorites.mapNotNull { mapSpotNamed(it) }
    s.windUnit = windUnit
    s.site = site
    Dialog(onDismissRequest = { if (!s.back()) onClose() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Refonte.Fond), contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(Modifier.widthIn(max = 520.dp).fillMaxSize().clipToBounds()) {
                s.resize(maxWidth.value, maxHeight.value)
                val images = rememberMapImages(s)
                MapLoads(s, onLoadSpots)
                Box(Modifier.fillMaxSize().mapGestures(s, images)) { WhereMapCanvas(s, images) }
                // La partie tactile sous l'en-tête : la petite bulle s'y pose, sans cacher le titre ni le modèle.
                Box(Modifier.fillMaxSize().padding(top = (MAP_TOP_H - 8).dp).hintAnchor(PageHints.OU_SURFER))
                MapTop(s, onSearch, onClose)
                MapLegend(s)
                MapBottom(s, images, spotsFailed, onOpenSpot)
                if (s.sheetOpen) CountrySheet(s, Modifier.align(Alignment.BottomCenter))
                PageHint(PageHints.OU_SURFER, "Touche la côte ou la mer : la zone s'allume avec ses infos.", ready = images.fieldCount > 0 && !s.sheetOpen)
            }
        }
    }
}

/** Les chargements et minuteries de la page : grilles, spots utiles à la vue, lecture, légende, dernière position gardée. */
@Composable
private fun MapLoads(s: WhereMapState, onLoadSpots: (List<String>) -> Unit) {
    val client = remember { defaultHttpClient() }
    DisposableEffect(client) { onDispose { client.close() } }
    LaunchedEffect(s.waveModel, s.site, s.reload) { s.loadGrid(client, "vagues", s.waveModel) }
    LaunchedEffect(s.windModel, s.site, s.reload) { s.loadGrid(client, "vent", s.windModel) }
    val names = s.neededSpots
    LaunchedEffect(names) { delay(250); onLoadSpots(names) }
    LaunchedEffect(s.playing) {
        if (!s.playing) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) withFrameNanos { now -> s.advance(minOf(.05, (now - last) / 1e9)); last = now }
    }
    LaunchedEffect(Unit) { snapshotFlow { s.saved() }.collectLatest { delay(700); prefsSave(s, it) } }
}

private fun prefsSave(s: WhereMapState, text: String) = s.prefs.putString(WhereMapState.PREF, text)

/** Glisser, pincer, molette et toucher. */
private fun Modifier.mapGestures(s: WhereMapState, images: MapImages): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        var moved = 0f
        var ignore = false
        while (true) {
            val e = awaitPointerEvent()
            val u = density
            if (e.type == PointerEventType.Scroll) {
                val c = e.changes.first()
                s.stopFlight()
                s.zoomAt(c.position.x / u, c.position.y / u, s.view.z - (c.scrollDelta.y * .4f).coerceIn(-.5f, .5f))
                continue
            }
            val down = e.changes.filter { it.pressed }
            if (e.type == PointerEventType.Press && down.size == 1) {
                moved = 0f
                ignore = false
                s.stopFlight()
                s.closeMenus()
            }
            if (down.isEmpty()) {
                if (e.type == PointerEventType.Release && !ignore && moved <= 8f)
                    e.changes.firstOrNull()?.let { s.tap(it.position.x / u, it.position.y / u, images.field) }
                continue
            }
            if (ignore) continue
            val before = down.filter { it.previousPressed }
            if (down.size == 1 && before.size == 1) {
                val d = down[0].positionChange()
                moved += kotlin.math.abs(d.x / u) + kotlin.math.abs(d.y / u)
                if (d != Offset.Zero && s.drag(d.x / u, d.y / u)) ignore = true
            } else if (down.size >= 2) {
                moved = 99f
                if (before.size >= 2) {
                    val (a, b) = before
                    val now = (a.position + b.position) / 2f
                    val old = (a.previousPosition + b.previousPosition) / 2f
                    val far = hypot(a.position.x - b.position.x, a.position.y - b.position.y)
                    val was = hypot(a.previousPosition.x - b.previousPosition.x, a.previousPosition.y - b.previousPosition.y)
                    s.drag((now.x - old.x) / u, (now.y - old.y) / u, pinch = true)
                    if (was > 1f && far > 1f) s.zoomAt(now.x / u, now.y / u, s.view.z + ln(far / was.toDouble()) / ln(2.0))
                }
            }
            down.forEach { it.consume() }
        }
    }
}

/** Retient où se trouve une barre, pour que la carte n'y écrive rien et ne reçoive pas ses touchers. */
private fun Modifier.mapPanel(s: WhereMapState, key: String): Modifier = this
    .onGloballyPositioned { c ->
        val p = c.positionInRoot()
        val u = s.density
        val root = s.rootX
        s.panels[key] = Box4(p.x / u - root - 3, p.y / u - 3, (p.x + c.size.width) / u - root + 3, (p.y + c.size.height) / u + 3)
    }
    .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }

@Composable
private fun Forget(s: WhereMapState, key: String) = DisposableEffect(Unit) { onDispose { s.panels.remove(key) } }

private fun Modifier.panelLook(radius: Dp = 14.dp): Modifier =
    clip(RoundedCornerShape(radius)).background(PANEL).border(1.dp, PANEL_EDGE, RoundedCornerShape(radius))

@Composable
private fun RoundButton(icon: ImageVector, label: String, size: Dp, iconSize: Dp, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(size).clip(CircleShape).clickable(onClickLabel = label, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** La hauteur prise par l'en-tête, fondu compris. */
internal const val MAP_TOP_H = 54

/** « ECMWF · modèle européen » : le nom en couleur, ce que c'est à côté. Avec un site choisi dans les réglages : « Windy · modèle européen ». */
private fun modelWords(s: WhereMapState, model: String, nameColor: Color, wordsColor: Color): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = nameColor, fontWeight = FontWeight.Bold)) { append(s.modelName(model)) }
    withStyle(SpanStyle(color = wordsColor, fontWeight = FontWeight.Medium)) { append(" · " + tr(WhereMapSource.about(s.fileOf(s.mode.kind, model)))) }
}

/** Une seule ligne : retour, le modèle et ce que c'est (le toucher en change), recherche, fermer. */
@Composable
private fun BoxScope.MapTop(s: WhereMapState, onSearch: () -> Unit, onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Brush.verticalGradient(0f to Color(0xF508141C), .75f to Color(0xE008141C), 1f to Color(0x0008141C)))
            .height(MAP_TOP_H.dp).padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!s.view.ocean) RoundButton(SettingsIcons.Back, tr("Retour"), 36.dp, 26.dp, Color.White) { s.back() }
        Box(Modifier.weight(1f)) {
            Row(
                Modifier.height(36.dp).clip(RoundedCornerShape(10.dp))
                    .clickable(onClickLabel = tr("Modèle de prévision")) { s.modelsOpen = !s.modelsOpen; s.modesOpen = false }.padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(modelWords(s, s.model, Refonte.Accent, Color.White), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                Icon(DownIcon, null, tint = Refonte.Accent, modifier = Modifier.padding(start = 5.dp).size(12.dp))
            }
        }
        RoundButton(SettingsIcons.Search, tr("Rechercher"), 36.dp, 20.dp, Color.White, Modifier.background(Color(0xE60A1C2A), CircleShape).border(1.dp, PANEL_EDGE, CircleShape), onSearch)
        Spacer(Modifier.width(6.dp))
        RoundButton(SettingsIcons.Close, tr("Fermer"), 36.dp, 24.dp, Color.White, onClick = onClose)
    }
    if (s.modelsOpen) Box(Modifier.padding(start = if (s.view.ocean) 10.dp else 46.dp, top = 46.dp).mapPanel(s, "modeles").panelLook()) {
        Forget(s, "modeles")
        Column(Modifier.width(IntrinsicSize.Max)) {
            WhereMapSource.models(s.mode.kind).forEach { m ->
                val on = m == s.model
                Box(Modifier.fillMaxWidth().height(40.dp).background(if (on) CHOSEN else Color.Transparent).clickable { s.pickModel(m) }.padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                    Text(modelWords(s, m, Color.White, if (on) Color.White else Refonte.Grise), fontSize = 14.sp, maxLines = 1)
                }
            }
        }
    }
}

/** La légende à gauche : les couleurs visibles seulement, repliable, aux vues larges. */
@Composable
private fun MapLegend(s: WhereMapState) {
    if (s.view.z >= 7.2 || s.grid == null) return
    if (!s.legendOpen) {
        Box(
            Modifier.padding(top = (MAP_TOP_H + 4).dp).mapPanel(s, "legende").clip(RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp)).background(PANEL)
                .clickable(onClickLabel = tr("Légende")) { s.legendOpen = true }.size(24.dp, 76.dp),
            contentAlignment = Alignment.Center
        ) {
            Forget(s, "legende")
            Text(
                tr("Légende"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, softWrap = false,
                modifier = Modifier.requiredWidth(70.dp).rotate(-90f), textAlign = TextAlign.Center
            )
        }
        return
    }
    val m = s.mode
    val shown = s.visibleStops.filter { it in m.stops.indices }.ifEmpty { m.stops.indices.toList() }
    val stops = (shown.min()..shown.max()).reversed().toList()
    val style = TextStyle(fontSize = 11.sp, lineHeight = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, shadow = Shadow(Color.Black, Offset(0f, 1f), 6f))
    Column(Modifier.padding(start = 8.dp, top = (MAP_TOP_H + 4).dp).mapPanel(s, "legende"), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Forget(s, "legende")
        Box(Modifier.size(28.dp, 24.dp).panelLook(8.dp).clickable(onClickLabel = tr("Cacher la légende")) { s.legendOpen = false }, contentAlignment = Alignment.Center) {
            Icon(LeftIcon, tr("Cacher la légende"), tint = Color.White, modifier = Modifier.size(13.dp))
        }
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val bar = stops.map { Color(0xFF000000 or m.colors[it].toLong()) }
            val brush = if (bar.size == 1) SolidColor(bar[0]) else Brush.verticalGradient(*bar.mapIndexed { k, c -> (k + .5f) / bar.size to c }.toTypedArray())
            Box(Modifier.width(7.dp).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(brush).border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(4.dp)))
            Column { stops.forEach { Text(s.amountText(m.stops[it]), style = LocalTextStyle.current.merge(style), modifier = Modifier.height(17.dp)) } }
        }
        Text(s.unit, style = LocalTextStyle.current.merge(style))
    }
}

@Composable
private fun BoxScope.MapBottom(s: WhereMapState, images: MapImages, spotsFailed: Boolean, onOpenSpot: (String) -> Unit) {
    Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PlayControls(s)
        MapNotes(s, images, spotsFailed)
        if (s.view.level == 2 && s.touched == null) CountryCard(s)
        s.touched?.let { TouchedCard(s, it, images, onOpenSpot) }
        TimePanel(s)
    }
}

/** Sur la carte, juste au-dessus de l'heure du relevé : lecture ou pause, et les vitesses x1, x2, x4. */
@Composable
private fun PlayControls(s: WhereMapState) {
    Row(Modifier.mapPanel(s, "lecture"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        RoundButton(if (s.playing) PauseIcon else PlayIcon, tr("Lecture"), 38.dp, 15.dp, Refonte.Accent,
            Modifier.clip(CircleShape).background(Color(0xD60A202E)).border(1.dp, Color(0xFF4FB8CC), CircleShape)) { s.playing = !s.playing }
        Row(
            Modifier.height(30.dp).clip(RoundedCornerShape(50)).background(Color(0xD60A202E)).border(1.dp, Color(0xFF4FB8CC), RoundedCornerShape(50)).padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (n in listOf(1, 2, 4)) {
                val on = s.speed == n
                Box(
                    Modifier.width(30.dp).fillMaxHeight().clip(RoundedCornerShape(50)).background(if (on) Refonte.Accent else Color.Transparent)
                        .clickable(onClickLabel = tr("Vitesse de lecture")) { s.speed = n },
                    contentAlignment = Alignment.Center
                ) { Text("x$n", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = if (on) Color(0xFF06202C) else Color.White, maxLines = 1) }
            }
        }
    }
}

/** Au-dessus des barres : ce qui manque ou l'heure du dernier relevé, et d'où viennent les photos. */
@Composable
private fun MapNotes(s: WhereMapState, images: MapImages, spotsFailed: Boolean) {
    val note = when {
        s.gridFailed -> "Carte de houle indisponible pour le moment"
        spotsFailed -> "Chiffres des spots indisponibles pour le moment"
        s.view.z < 7.5 -> s.grid?.let { updateNote(it.madeS, nowLocalDateTime()) }
        else -> null
    }
    val shadow = TextStyle(shadow = Shadow(Color.Black, Offset(0f, 1f), 6f))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        if (note != null) Text(
            tr(note), maxLines = 2, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDBE7EE), style = LocalTextStyle.current.merge(shadow),
            modifier = Modifier.mapPanel(s, "note").clickable(enabled = s.gridFailed) { s.reload++ }.padding(vertical = 2.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            images.credit, fontSize = 8.sp, lineHeight = 9.sp, color = Color(0xCCFFFFFF), textAlign = TextAlign.End,
            style = LocalTextStyle.current.merge(shadow), modifier = Modifier.weight(1f).mapPanel(s, "credit")
        )
    }
    if (note == null) SideEffect { s.panels.remove("note") }
}

@Composable
private fun Stars(value: Float, size: Int = 15) = Text(buildAnnotatedString {
    append(starsText(value))
    withStyle(SpanStyle(color = Refonte.Favori, fontSize = (size - 3).sp)) { append(" ★") }
}, fontSize = size.sp, lineHeight = (size + 3).sp, fontWeight = FontWeight.ExtraBold, color = Color.White)

/** L'encart du pays : « Meilleur en … », « Reste à … » ou « Ça vaut le déplacement » ; il ouvre le classement. */
@Composable
private fun CountryCard(s: WhereMapState) {
    val advice = s.advice ?: return
    Row(
        Modifier.fillMaxWidth().mapPanel(s, "pays").panelLook().clickable { s.sheetOpen = true }.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Forget(s, "pays")
        Text(tr(advice.title), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (advice.move) Color(0xFF2BD47A) else Refonte.Grise)
        Text(advice.spot.label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
        Stars(advice.stars)
        Icon(RightIcon, null, tint = Refonte.Grise, modifier = Modifier.padding(start = 4.dp).size(14.dp))
    }
}

/** L'encart de ce qu'on a touché : un secteur, un spot ou une zone de mer, à l'heure choisie. */
@Composable
private fun TouchedCard(s: WhereMapState, touched: Touched, images: MapImages, onOpenSpot: (String) -> Unit) {
    val open: (() -> Unit)? = when (touched) {
        is Touched.Sector -> ({ s.openTouchedSector(touched.sector) })
        is Touched.Spot -> ({ onOpenSpot(touched.spot.name) })
        is Touched.Sea -> null
    }
    Column(
        Modifier.fillMaxWidth().mapPanel(s, "fiche").panelLook().then(if (open != null) Modifier.clickable(onClick = open) else Modifier)
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 9.dp)
    ) {
        Forget(s, "fiche")
        val card by remember(touched) { derivedStateOf { s.card(touched, images.zone) } }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(card.title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
            Text(card.detail, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Refonte.Grise, maxLines = 1, modifier = Modifier.weight(1f).padding(start = 8.dp))
            card.stars?.let { Stars(it, 14) }
            RoundButton(ThinClose, tr("Fermer"), 34.dp, 16.dp, Refonte.Grise) { s.touched = null }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                card.cells.forEach { c ->
                    Column((if (c.label == "Meilleur spot") Modifier.weight(1f, fill = false) else Modifier).padding(end = 6.dp)) {
                        Text(tr(c.label), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Refonte.Grise, maxLines = 1)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(c.value, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            if (c.from != null) {
                                Box(Modifier.padding(horizontal = 3.dp)) { WindArrow(c.from, c.color, 12.dp) }
                                Text(SurfUnitsHelper.formatCardinalFr(compassOf(c.from)), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                            }
                        }
                    }
                }
            }
            if (open != null) RoundButton(RightIcon, tr("Ouvrir"), 34.dp, 18.dp, Refonte.Accent, onClick = open)
        }
        val arrival by remember(touched) { derivedStateOf { (touched as? Touched.Sea)?.let { s.arrival(it, images::isSea) } } }
        arrival?.let { (who, whenIt) ->
            Text(buildAnnotatedString {
                withStyle(SpanStyle(color = Refonte.Grise, fontWeight = FontWeight.Medium)) { append("$who ") }
                withStyle(SpanStyle(color = Refonte.Accent, fontWeight = FontWeight.Bold)) { append(whenIt) }
            }, fontSize = 13.5.sp, maxLines = 1, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

/** La barre du bas : maintenant, zooms, ce que montre la carte, puis les jours et l'heure. */
@Composable
private fun TimePanel(s: WhereMapState) {
    Column(Modifier.fillMaxWidth().mapPanel(s, "temps").panelLook().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            RoundButton(NowIcon, tr("Revenir à maintenant"), 36.dp, 17.dp, if (s.isNow) Color(0xFF56707D) else Refonte.Accent, Modifier.border(1.dp, PANEL_EDGE, CircleShape)) { s.goNow() }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                listOf("x0,5", "x1", "x2", "x3").forEachIndexed { i, t ->
                    val on = i == s.view.level
                    Box(
                        Modifier.size(if (on) 38.dp else 31.dp).clip(CircleShape).background(if (on) CHOSEN else Color(0xFF102A3A))
                            .border(if (on) 2.dp else 1.dp, if (on) Refonte.Accent else PANEL_EDGE, CircleShape).clickable { s.zoomTo(i) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(t, fontSize = if (on) 13.sp else 10.5.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Bold, color = if (on) Color.White else FAR_DAY, softWrap = false)
                    }
                }
            }
            Box(Modifier.size(50.dp, 46.dp)) {
                ModeButton(s.mode, true) { s.modesOpen = !s.modesOpen; s.modelsOpen = false }
                if (s.modesOpen) androidx.compose.ui.window.Popup(alignment = Alignment.BottomEnd, offset = with(LocalDensity.current) { androidx.compose.ui.unit.IntOffset(0, -60.dp.roundToPx()) }, onDismissRequest = { s.modesOpen = false }) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        MapMode.entries.filter { it != s.mode }.forEach { m -> ModeButton(m, false) { s.pickMode(m) } }
                    }
                }
            }
        }
        DayBar(s)
    }
}

@Composable
private fun ModeButton(m: MapMode, on: Boolean, onClick: () -> Unit) {
    val ink = if (on) Color.White else Refonte.Grise
    Column(
        Modifier.size(50.dp, 46.dp).clip(RoundedCornerShape(12.dp)).background(if (on) CHOSEN else Color(0xF50A1C2A))
            .border(1.dp, if (on) Refonte.Accent else PANEL_EDGE, RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(iconOf(m), null, tint = ink, modifier = Modifier.size(20.dp))
        Text(tr(m.title), fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
    }
}

/** Les sept jours ; le jour ouvert est large et porte l'heure : le toucher ou le glisser la règle. Un autre jour garde la même heure. */
@Composable
private fun DayBar(s: WhereMapState) {
    val day = s.day
    BoxWithConstraints(Modifier.fillMaxWidth().height(46.dp)) {
        val w = maxWidth.value
        val unit = (w - 6 * 3f) / (6 + 3.6f)
        fun left(i: Int) = i * (unit + 3) + if (i > day) 2.6f * unit else 0f
        Row(
            Modifier.fillMaxSize().semantics { contentDescription = "Jours et heures" }.pointerInput(day, w) {
                awaitPointerEventScope {
                    var held = false
                    while (true) {
                        val e = awaitPointerEvent()
                        val c = e.changes.first()
                        val x = c.position.x / density
                        fun setHour() { s.hour = ((x - left(day)) / (3.6f * unit) * 24.0).coerceIn(0.0, 23.9) }
                        when {
                            e.type == PointerEventType.Press -> {
                                s.playing = false
                                val i = (0..6).lastOrNull { x >= left(it) } ?: 0
                                if (i == day) { held = true; setHour() } else s.day = i
                            }
                            !c.pressed -> held = false
                            held -> setHour()
                        }
                        c.consume()
                    }
                }
            },
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (i in 0..6) {
                val on = i == day
                Box(
                    Modifier.weight(if (on) 3.6f else 1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(Color(0xE6102A3A))
                        .drawBehind {
                            if (!on) return@drawBehind
                            val p = (s.hour / 24).toFloat() * size.width
                            drawRect(Brush.verticalGradient(listOf(CHOSEN, Color(0xFF0A4256))), size = Size(p, size.height))
                            drawRect(Refonte.Souligne, Offset(p - 1.5.dp.toPx(), 24.dp.toPx()), Size(3.dp.toPx(), size.height))
                        }
                        .border(1.dp, if (on) Refonte.Accent else PANEL_EDGE, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val name = s.dayName(i)
                    if (!on) Text(name, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (i > 4) FAR_DAY else Color.White, maxLines = 1, softWrap = false)
                    else {
                        val hour by remember { derivedStateOf { s.hour.toInt() } }
                        Text("$name · $hour h", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp))
                        listOf(6, 12, 18).forEach {
                            Text("$it h", fontSize = 10.sp, lineHeight = 11.sp, fontWeight = FontWeight.Medium, color = Refonte.Grise, softWrap = false,
                                modifier = Modifier.align(androidx.compose.ui.BiasAlignment(it / 12f - 1f, 1f)).padding(bottom = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

/** Le classement du pays à l'heure choisie, et le conseil du coin. */
@Composable
private fun CountrySheet(s: WhereMapState, modifier: Modifier) {
    val ranking = s.ranking.take(5)
    Column(
        modifier.fillMaxWidth().heightIn(max = (s.h * .72f).dp).clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).background(Color(0xFF0A1C2A))
            .border(1.dp, Color(0xFF4FB8CC), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
            .verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${s.dayName(s.day)} · ${s.hourShown} h · ${tr(s.country.name)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.weight(1f))
            RoundButton(SettingsIcons.Close, tr("Fermer"), 36.dp, 22.dp, Color.White) { s.sheetOpen = false }
        }
        ranking.forEachIndexed { i, (spot, c) ->
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x14FFFFFF)))
            Row(Modifier.fillMaxWidth().clickable { s.showSpot(spot) }.padding(vertical = 9.dp, horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(26.dp).background(Refonte.Accent, CircleShape), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF061018))
                }
                Column(Modifier.weight(1f)) {
                    Text(spot.label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    Text("${tr(c.windWords)} ${s.windText(c.windKmh)} · ${tr(spot.zone)}", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = Refonte.Grise, maxLines = 1)
                }
                Text(heightText(c.heightM) + " m" + if (c.offshore) " " + tr("large") else "", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Stars(c.stars, 16)
            }
        }
        ranking.firstOrNull()?.let { (spot, c) ->
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x14FFFFFF)))
            Text(tr("Le conseil du coin"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 12.dp))
            Text(
                "${tr("Vent")} ${tr(c.windWords)} ${tr("à")} ${spot.label} : ${s.windText(c.windKmh)}, ${heightText(c.heightM)} m, ${c.periodS.roundToInt()} s.",
                fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = Refonte.Grise, modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
