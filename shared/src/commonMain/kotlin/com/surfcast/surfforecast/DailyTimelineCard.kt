@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import kotlin.random.Random
import kotlin.math.max
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.border
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.surfcast.surfforecast.ui.theme.AppColors
import kotlinx.datetime.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin


// Dimensions (dp) du déroulé : mêmes proportions que la maquette validée.
private const val SELECTED_WIND_DROP = 9 // la colonne de vent de l'heure choisie descend de ce nombre de dp pour la repérer
private const val WIND_ROW_H = 46 + SELECTED_WIND_DROP
// Simple : deux lignes, en haut le vent de l'heure choisie (seul sur sa ligne), dessous les autres heures.
private const val SIMPLE_TIDE_DP = 52f
private const val PLOT_TOP = 18      // haut de la zone de courbe (dp)
private const val PLOT_BOTTOM_MARGIN = 8 // marge sous la courbe (dp) ; la hauteur du graphique vient des réglages (SkyGraphSettings)
private const val SIDE_PAD = 4

/**
 * « Déroulé de la journée » : l'heure touchée, son libellé, sa phrase et sa jauge ; le vent en couleur toutes les 2 h (plus
 * l'heure choisie) ; la courbe de houle sur un fond météo vivant (taille au-dessus du point, période en dessous) ; une bande
 * jour et nuit découpée heure par heure avec le soleil levant et couchant à leur heure exacte ; une seule ligne d'heures.
 *
 * La fenêtre va d'une demi-heure avant le lever à une demi-heure après le coucher. Glisser ou taper sur la courbe OU sur la
 * bande déplace l'heure choisie ([selectedHour] / [onHourSelected]), partagée avec les encarts Houle/Vent/Météo plus bas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTimelineCard(
    onOpenModelSettings: () -> Unit = {},
    selectedDate: LocalDate,
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>,
    dailySunInfo: Map<LocalDate, DailySunInfo>,
    dailyTides: Map<LocalDate, DailyTideInfo>,
    windUnit: String,
    idealSwellDirection: Int?,
    surferLevel: String,
    // Gardé pour compatibilité : le déroulé n'a plus de vue simple.
    compact: Boolean = false,
    selectedHour: HourlyUiModel?,
    onHourSelected: (HourlyUiModel) -> Unit,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit,
    dragHandleModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
    // Motivation du jour (« Prudent » / « Normal » / « Motivé »), un tap la change ; null = pas de réglage affiché.
    motivationLabel: String? = null,
    onMotivationSelect: (Int) -> Unit = {},
    // Affichage « Simple » : la ligne « Au bord » sous le graphique (l'encart Houle n'est pas affiché).
    shoreSpotName: String? = null,
    // Vue « Carte » : le site de prévision choisi dans les réglages (null : Surflog).
    mapSite: ForecastSite? = null,
    // Simple : choisir un autre jour depuis la ligne des 7 jours ; null = pas de ligne.
    onSelectDate: ((LocalDate) -> Unit)? = null,
    // La dernière mesure de la bouée la plus proche : la bouée au loin de la vue du ciel.
    buoy: BuoyReading? = null,
    // Pas de webcam : la colonne de boutons, posée sur la scène ; null = elle est ailleurs.
    rail: (@Composable () -> Unit)? = null
) {
    if (groupedByDate.isEmpty()) return

    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val isDark = isDarkSurfaceTheme()
    val density = LocalDensity.current

    val sun = dailySunInfo[selectedDate]
    val sunrise = sun?.let { it.sunrise.hour + it.sunrise.minute / 60f } ?: 7f
    val sunset = sun?.let { it.sunset.hour + it.sunset.minute / 60f } ?: 20f
    // Le graphique couvre toute la journée, avec la même ligne de temps que la barre d'Actuellement (heures du jour, nuit en blocs) : le curseur est au même endroit partout.
    val ax0 = 0f
    val ax1 = 24f
    val dayTides = dailyTides[selectedDate]?.let { tidesForDay(it, 0f, 24f) } ?: emptyList()
    val tideCurve = dailyTides[selectedDate]?.let { tideCurveMarks(it) } ?: emptyList()
    val allDay = (groupedByDate[selectedDate] ?: emptyList()).sortedBy { it.rawTime }
    val curveHours = allDay

    // Notation avec la mémoire du vent : la mer ne devient pas « glacée » une heure après 30 km/h de vent de mer.
    val scoring = hoursWithWindMemory(selectedDate, groupedByDate).associateBy { it.rawTime }
    val ratings = curveHours.map { shown ->
        calculateSlotRating(scoring[shown.rawTime] ?: shown, idealSwellDirection, surferLevel, displayedWind = shown)
    }
    // Une heure choisie hors de la fenêtre (la nuit) se ramène à l'heure visible la plus proche.
    val selectedIndex = selectedHour?.let { sel ->
        val exact = curveHours.indexOfFirst { it.rawTime == sel.rawTime }
        if (exact >= 0) exact else curveHours.indices.minByOrNull { abs(curveHours[it].rawTime.hour - sel.rawTime.hour) } ?: -1
    } ?: -1

    // Simple : un seul encart, le ciel de la journée passe derrière tout (l'heure, la phrase, les chiffres, Motivation, le graphique).
    val bgVersion = SimpleDayBg.version.value
    var cardTopY by SimpleDayBg.cardTopY
    var cardLeftX by SimpleDayBg.cardLeftX
    val graphTopY = SimpleDayBg.graphTopY.value
    val graphLeftX = SimpleDayBg.graphLeftX.value
    val graphBottomY = SimpleDayBg.graphBottomY.value
    val fillDensity = LocalDensity.current
    Card(
        // Simple, page Jour : la journée descend jusqu'à la barre du bas (le graphique prend la place qui restait vide).
        modifier = modifier.fillMaxWidth().onGloballyPositioned { c ->
            if (!SkyGraphSettings.simpleView || SkyGraphSettings.simpleTab != "day" || CardGear.open != null || DayFill.listBottomY <= 0f) return@onGloballyPositioned
            // La vraie hauteur, pas rognée par la liste : sinon un encart trop grand ne rétrécissait que de 4 dp par image (ouverture « qui défile »).
            val gapPx = DayFill.listBottomY - (c.positionInRoot().y + c.size.height) - with(fillDensity) { 4.dp.toPx() }
            // Fond 3D : c'est la scène qui prend la place restante, entre la webcam et les courbes.
            if (Scene3D.active) {
                if (rail != null) { Scene3D.fillSolo(gapPx / fillDensity.density); return@onGloballyPositioned }
                val s = (Scene3D.sceneDp + gapPx / fillDensity.density).coerceIn(Scene3D.MIN_SCENE, 900f)
                if (abs(s - Scene3D.sceneDp) > 1.5f) { Scene3D.sceneDp = s; Scene3D.saveScene() }
                return@onGloballyPositioned
            }
            val next = (DayFill.extraDp + gapPx / fillDensity.density).coerceIn(0f, 400f)
            if (abs(next - DayFill.extraDp) > 1.5f) { DayFill.extraDp = next; SkyGraphSettings.saveDayFill(next) }
        },
        colors = CardDefaults.cardColors(containerColor = if (Scene3D.active) sceneTones().page else surfaceColor),
        shape = RoundedCornerShape(if (Scene3D.active) 0.dp else if (SkyGraphSettings.simpleView) 18.dp else 10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      if (Scene3D.active && selectedIndex in ratings.indices && curveHours.size >= 2) {
        val hour = curveHours[selectedIndex]
        val tides = dailyTides[selectedDate]
        val cells = remember(curveHours, sun) { buildTimeCells(curveHours, sun, tight = true) }
        val town = seaTown(shoreSpotName.orEmpty())
        val coef = tides?.coefficient?.takeIf { !tides.abroad }
        val json = remember(curveHours, sun, idealSwellDirection, tideCurve.size, shoreSpotName, coef) {
            seaDayJson(seaDayKey(shoreSpotName.orEmpty(), selectedDate), curveHours, hour.rawTime.hour, sunrise, sunset, idealSwellDirection, tideCurve, town, coef)
        }
        // Un nouveau tirage à chaque affichage : autre heure, autre spot, passage en 2D ou retour dans l'appli.
        var comeback by remember { mutableStateOf(0) }
        LaunchedEffect(Unit) { AppForeground.events.collect { comeback++ } }
        val draw = remember(shoreSpotName, selectedDate, hour.rawTime.hour, Scene3D.flat, comeback) { Random.nextInt(PRINT_DRAWS) }
        val print = printSceneJson(hour, conditionBand(ratings[selectedIndex]), sunrise, sunset, idealSwellDirection, draw)
        var showVoices by remember { mutableStateOf(false) }
        if (showVoices) ModelsExplorerDialog(
            groupedByDate = groupedByDate, dailySunInfo = dailySunInfo, dailyTides = dailyTides, windUnit = windUnit,
            idealSwellDirection = idealSwellDirection, surferLevel = surferLevel, initialHour = hour,
            onOpenSettings = onOpenModelSettings, onDismiss = { showVoices = false }
        )
        val solo = if (rail != null) Scene3D.solo else null
        SceneTheme {
            Column(modifier = Modifier.background(sceneTones().page), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                // Le pic de houle de la semaine, à droite de la phrase. Changer de jour remet d'abord son heure par défaut :
                // l'heure voulue est reposée ensuite.
                val clockNow = nowLocalDateTime()
                val peak = remember(groupedByDate, clockNow.date, clockNow.hour) { swellPeak(groupedByDate.values.flatten(), clockNow) }
                var wanted by remember { mutableStateOf<HourlyUiModel?>(null) }
                val selectDay by rememberUpdatedState(onSelectDate)
                val selectHour by rememberUpdatedState(onHourSelected)
                LaunchedEffect(wanted, selectedDate, hour.rawTime) {
                    val w = wanted ?: return@LaunchedEffect
                    when {
                        selectedDate != w.rawTime.date && selectDay != null -> { selectDay?.invoke(w.rawTime.date); selectHour(w) }
                        hour.rawTime != w.rawTime -> selectHour(w)
                        else -> wanted = null
                    }
                }
                Day3DPhraseCard(
                    hour, conditionBand(ratings[selectedIndex]), ratings[selectedIndex].why, idealSwellDirection, motivationLabel != null, onMotivationSelect,
                    peak = peak?.let { p -> PeakLabel(p, clockNow, selected = p.rawTime == hour.rawTime) { wanted = p } }
                )
                // Sans webcam, la carte ne porte pas les boutons : ils passent en rangée au-dessus d'elle.
                if (Scene3D.map && rail != null) Box(modifier = Modifier.fillMaxWidth().height(MAP_RAIL_ROW.dp)) { rail() }
                Day3DScene(
                    dayJson = json, printJson = print, town = town, hourly = hour,
                    best = bestWindow(curveHours.map { it.rawTime.hour }, ratings.map { conditionBand(it) }, sunrise, sunset),
                    windUnit = windUnit, beachFacing = idealSwellDirection, surferLevel = surferLevel, sunrise = sunrise, sunset = sunset,
                    spotName = shoreSpotName.orEmpty(), tides = tideMarks(dayTides, 0f, 24f), coef = coef,
                    approxTide = tides?.let { it.estimated || it.abroad } == true, onModels = { showVoices = true }, buoy = buoy,
                    sceneDp = solo?.scene ?: Scene3D.sceneDp, rail = rail.takeIf { !Scene3D.map }, mapSite = mapSite
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    val tones = sceneTones()
                    val shape = RoundedCornerShape(14.dp)
                    Column(modifier = Modifier.clip(shape).background(tones.card).then(if (tones.light) Modifier.border(1.dp, tones.border, shape) else Modifier)) {
                        // La semaine glisse sous le curseur ; sans choix du jour, la journée seule.
                        if (onSelectDate != null) DayStrip3D(
                            groupedByDate, dailySunInfo, selectedDate, hour, windUnit, idealSwellDirection, surferLevel, onSelectDate, onHourSelected,
                            curvesDp = solo?.curves ?: Scene3D.curvesDp, baseCurves = solo?.baseCurves ?: Scene3D.DEFAULT_CURVES
                        ) else {
                            Day3DCurves(
                                hours = curveHours, cells = cells, ratings = ratings, selectedIndex = selectedIndex, sunrise = sunrise, sunset = sunset,
                                windUnit = windUnit, beachFacing = idealSwellDirection, surferLevel = surferLevel, onHourSelected = onHourSelected,
                                curvesDp = solo?.curves ?: Scene3D.curvesDp, baseCurves = solo?.baseCurves ?: Scene3D.DEFAULT_CURVES
                            )
                            TimeRuler(curveHours, sun, hour, onHourSelected, Modifier.padding(horizontal = SIDE_PAD.dp, vertical = 1.dp), compact = true, tight = true)
                        }
                    }
                    SizeHandle(Modifier.align(Alignment.TopCenter).offset(y = (-11).dp).height(18.dp)) { dy -> if (rail != null) Scene3D.dragSolo(dy) else Scene3D.dragCurves(dy) }
                }
                if (onSelectDate != null) {
                    val bands = remember(groupedByDate, dailySunInfo, idealSwellDirection, surferLevel, ToleranceSettings.mode) {
                        dayBandsByDate(groupedByDate, dailySunInfo, idealSwellDirection, surferLevel)
                    }
                    WeekStrip3D(groupedByDate, dailySunInfo, selectedDate, bands, windUnit, idealSwellDirection, surferLevel, onSelectDate, solo?.week ?: WEEK_CURVE)
                }
            }
        }
      } else Column {
        // Pas assez d'heures pour la scène : les boutons restent accessibles.
        if (rail != null) Box(modifier = Modifier.align(Alignment.End).padding(SOLO_RAIL_PAD.dp).size(SOLO_RAIL_W.dp, SOLO_RAIL_H.dp)) { rail() }
        // Simple : plus de semaine dans la page Jour (elle a sa page, Semaine ; toucher un jour y revient ici).
        Box(modifier = Modifier.onGloballyPositioned { if (AppZoom.scale == 1f) { cardTopY = it.positionInRoot().y; cardLeftX = it.positionInRoot().x } }) {
        if (SkyGraphSettings.simpleView) {
            val f = SimpleDayBg.scene.takeIf { bgVersion >= 0 }
            val extY = graphTopY - cardTopY
            val extX = graphLeftX - cardLeftX
            val bgH = with(LocalDensity.current) { (graphBottomY - cardTopY).coerceAtLeast(0f).toDp() }
            if (f != null && extY > 0f && bgH > 0.dp) SkyCanvas(modifier = Modifier.fillMaxWidth().height(bgH), isDark = isDark) { size -> f(size, extY, extX) }
            // Fond Scène (A) : la mer et la vague de l'heure choisie derrière le haut de l'encart (jusqu'au graphique).
            if (SkyGraphSettings.simpleBg == "A" && extY > 0f) curveHours.getOrNull(selectedIndex)?.let { h ->
                val hh = h.rawTime.hour + 0.5f
                SceneBackdrop(with(LocalDensity.current) { extY.toDp() }, h, idealSwellDirection, night = hh < sunrise || hh > sunset, sunrise = sunrise, sunset = sunset)
            }
        }
        if (!SkyGraphSettings.simpleView) Row(modifier = Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 4.dp)) { CardInfoButton("day"); CollapseChevron(isCollapsed, onToggleCollapse) }
        // Simple : le graphique et la marée vont d'un bord à l'autre de l'encart (plus de rectangle posé dans l'encart).
        Column(modifier = if (SkyGraphSettings.simpleView) Modifier.padding(top = 8.dp) else Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            if (selectedIndex in ratings.indices) {
                var showVoices by remember { mutableStateOf(false) }
                if (showVoices) ModelsExplorerDialog(
                    groupedByDate = groupedByDate, dailySunInfo = dailySunInfo, dailyTides = dailyTides, windUnit = windUnit,
                    idealSwellDirection = idealSwellDirection, surferLevel = surferLevel, initialHour = curveHours[selectedIndex],
                    onOpenSettings = onOpenModelSettings, onDismiss = { showVoices = false }
                )
                val shownRating = ratings[selectedIndex]
                val shownBand = conditionBand(shownRating)
                if (SkyGraphSettings.simpleView) {
                    // Simple (maquette simple-onglets) : l'heure et la note en gros, la phrase avec la marée à droite, trois gros chiffres.
                    // Une pastille sombre à moitié transparente sous les textes du ciel et le vent (retour du propriétaire).
                    Column(modifier = Modifier.fillMaxWidth().drawBehind {
                        drawRoundRect(Color(0xFF08141F).copy(alpha = 0.5f), Offset(4.dp.toPx(), -4.dp.toPx()),
                            androidx.compose.ui.geometry.Size(size.width - 8.dp.toPx(), size.height + 4.dp.toPx()),
                            androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()))
                    }) {
                        SimpleHeader(
                            hourly = curveHours[selectedIndex], label = bandLabelWithTrend(shownRating, ratings.getOrNull(selectedIndex - 1)),
                            labelColor = shownBand.textColor(), why = shownRating.why, tideCurve = tideCurve,
                            coef = dailyTides[selectedDate]?.coefficient,
                            approx = dailyTides[selectedDate]?.let { it.estimated || it.abroad } == true,
                            windUnit = windUnit, beachFacing = idealSwellDirection, surferLevel = surferLevel,
                            isDark = true, onSurfaceColor = Color.White, band = shownBand,
                            showMotivation = motivationLabel != null, onMotivationSelect = onMotivationSelect
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TimelineWindRow(curveHours, sun, selectedIndex, windUnit, true, idealSwellDirection, surferLevel)
                    }
                } else
                Column(modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 60.dp, top = 2.dp, bottom = 2.dp)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        itemVerticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            curveHours[selectedIndex].rawTime.hour.toString() + " h", fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold, color = onSurfaceColor, maxLines = 1
                        )
                        Text(
                            bandLabelWithTrend(shownRating, ratings.getOrNull(selectedIndex - 1)), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                            color = shownBand.textColor(), maxLines = 1
                        )
                        // Quand les trois modèles de vagues se contredisent nettement sur la journée, on le dit sobrement.
                        val daySpread = curveHours.filter { it.modelSpread > 0.0 }.map { it.modelSpread }.average().takeIf { !it.isNaN() } ?: 0.0
                        if (daySpread >= MODELS_SPLIT_SPREAD) {
                            Text(
                                "Modèles partagés ›", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9A1F), maxLines = 1,
                                modifier = Modifier.clickable { showVoices = true }
                            )
                        }
                    }
                    // La phrase, sous l'heure et le libellé.
                    if (shownRating.why.isNotBlank()) {
                        Text(
                            shownRating.why, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            color = onSurfaceColor.copy(alpha = 0.7f), maxLines = 2, modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    // Coefficient puis les deux marées de la journée, sur une ligne sous la jauge.
                    dailyTides[selectedDate]?.let { info ->
                        val others = if (SkyGraphSettings.tideAll) info.extrema.filter { e -> dayTides.none { it.time == e.time } } else emptyList()
                        TideLine(dayTides, info.coefficient, onSurfaceColor, others)
                    }
                    if (motivationLabel != null) MotivationRow(motivationLabel, onMotivationSelect, onSurfaceColor, big = false)
                }
            } else {
                Text(
                    text = "Déroulé de la journée", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    color = onSurfaceColor.copy(alpha = 0.55f), maxLines = 1,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            if (!isCollapsed) {
                Spacer(modifier = Modifier.height(4.dp))
                if (curveHours.size < 2) {
                    Text(
                        text = "Pas de données diurnes disponibles pour cette sélection.", fontSize = 12.sp,
                        color = onSurfaceColor.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    DailyTimelineBody(
                        hours = curveHours, ratings = ratings, selectedIndex = selectedIndex, onHourSelected = onHourSelected,
                        sunrise = sunrise, sunset = sunset, sunInfo = sun, ax0 = ax0, ax1 = ax1, windUnit = windUnit,
                        isDark = isDark, onSurfaceColor = onSurfaceColor, tideMarks = tideMarks(dayTides, ax0, ax1), tideCurve = tideCurve, coefValue = dailyTides[selectedDate]?.coefficient, tidesEstimated = dailyTides[selectedDate]?.estimated == true, tidesAbroad = dailyTides[selectedDate]?.abroad == true,
                        beachFacing = idealSwellDirection, surferLevel = surferLevel
                    )
                }
                // Simple : la barre des heures de la vue avancée, en moins haute.
                if (SkyGraphSettings.simpleView) curveHours.getOrNull(selectedIndex)?.let { sel ->
                    TimeRuler(curveHours, sun, sel, onHourSelected, Modifier.padding(horizontal = SIDE_PAD.dp, vertical = 2.dp), compact = true)
                }
                // Simple : la rangée des jours (option A de la maquette) : un toucher affiche ce jour avec le même rendu.
                if (SkyGraphSettings.simpleView && onSelectDate != null) SimpleDayRow(
                    groupedByDate, selectedDate, dayBandsByDate(groupedByDate, dailySunInfo, idealSwellDirection, surferLevel), onSelectDate)
            }
            if (!isCollapsed && !SkyGraphSettings.simpleView) CardSettingsPanel("day")
        }
        }
    }
    }
}

/**
 * La bande du « Déroulé de la journée » seule (vent, courbe sur fond météo, marée, ligne des heures), pour un jour donné :
 * même dessin et même geste que dans l'encart. Sert à la fenêtre « Modèles ».
 */
@Composable
internal fun DayTimelineStrip(
    selectedDate: LocalDate,
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>,
    dailySunInfo: Map<LocalDate, DailySunInfo>,
    dailyTides: Map<LocalDate, DailyTideInfo>,
    windUnit: String,
    idealSwellDirection: Int?,
    surferLevel: String,
    selectedHour: HourlyUiModel?,
    onHourSelected: (HourlyUiModel) -> Unit
) {
    val hours = (groupedByDate[selectedDate] ?: emptyList()).sortedBy { it.rawTime }
    if (hours.size < 2) return
    val sun = dailySunInfo[selectedDate]
    val sunrise = sun?.let { it.sunrise.hour + it.sunrise.minute / 60f } ?: 7f
    val sunset = sun?.let { it.sunset.hour + it.sunset.minute / 60f } ?: 20f
    val dayTides = dailyTides[selectedDate]?.let { tidesForDay(it, 0f, 24f) } ?: emptyList()
    val tideCurve = dailyTides[selectedDate]?.let { tideCurveMarks(it) } ?: emptyList()
    val scoring = hoursWithWindMemory(selectedDate, groupedByDate).associateBy { it.rawTime }
    val ratings = hours.map { shown -> calculateSlotRating(scoring[shown.rawTime] ?: shown, idealSwellDirection, surferLevel, displayedWind = shown) }
    val selectedIndex = selectedHour?.let { sel ->
        val exact = hours.indexOfFirst { it.rawTime == sel.rawTime }
        if (exact >= 0) exact else hours.indices.minByOrNull { abs(hours[it].rawTime.hour - sel.rawTime.hour) } ?: -1
    } ?: -1
    DailyTimelineBody(
        hours = hours, ratings = ratings, selectedIndex = selectedIndex, onHourSelected = onHourSelected,
        sunrise = sunrise, sunset = sunset, sunInfo = sun, ax0 = 0f, ax1 = 24f, windUnit = windUnit,
        isDark = isDarkSurfaceTheme(), onSurfaceColor = MaterialTheme.colorScheme.onSurface, tideMarks = tideMarks(dayTides, 0f, 24f), tideCurve = tideCurve,
        coefValue = dailyTides[selectedDate]?.coefficient, tidesEstimated = dailyTides[selectedDate]?.estimated == true, tidesAbroad = dailyTides[selectedDate]?.abroad == true,
        beachFacing = idealSwellDirection, surferLevel = surferLevel
    )
}

/** Position horizontale d'une heure (décimale) sur la largeur [w] (px), avec une petite marge de chaque côté. */
private fun hourX(h: Float, ax0: Float, ax1: Float, w: Float, pad: Float): Float = pad + (w - 2 * pad) * (h - ax0) / (ax1 - ax0)

/** Hauteur du soleil de 0 (horizon) à 1 (zénith, à la mi-journée entre lever et coucher), ou -1 hors du jour. */
private fun sunAltitude(h: Float, sunrise: Float, sunset: Float): Float =
    if (h < sunrise || h > sunset) -1f else sin(PI.toFloat() * (h - sunrise) / (sunset - sunrise)).toDouble().pow(0.85).toFloat()

private fun formatHm(h: Float): String {
    var m = (h * 60f).roundToInt()
    val hh = m / 60
    m %= 60
    return hh.toString().padStart(2, '0') + ":" + m.toString().padStart(2, '0')
}

@Composable
private fun DailyTimelineBody(
    hours: List<HourlyUiModel>,
    ratings: List<SlotRating>,
    selectedIndex: Int,
    onHourSelected: (HourlyUiModel) -> Unit,
    sunrise: Float,
    sunset: Float,
    sunInfo: DailySunInfo?,
    ax0: Float,
    ax1: Float,
    windUnit: String,
    isDark: Boolean,
    onSurfaceColor: Color,
    tideMarks: List<TideMark>,
    tideCurve: List<TideMark> = emptyList(),
    coefValue: Int? = null,
    tidesEstimated: Boolean = false,
    tidesAbroad: Boolean = false,
    beachFacing: Int?,
    surferLevel: String
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val nacre = if (isDark) Color(0xFFF1F4F7) else Color(0xFF2A3A4A)
    val sunGold = if (isDark) Color(0xFFFFD9A0) else Color(0xFFB9740A)
    val selHour = hours.getOrNull(selectedIndex)?.rawTime?.hour
    val selH = selHour?.toFloat()
    // Heure actuelle (avec les minutes), mise à jour chaque minute ; seulement pour le jour en cours.
    val nowTick by produceState(nowLocalDateTime()) { while (true) { delay(60_000); value = nowLocalDateTime() } }
    val nowHour: Float? = hours.firstOrNull()?.rawTime?.date?.takeIf { it == nowTick.date }?.let { nowTick.hour + nowTick.minute / 60f }

    // Une indication de vent par heure d'ensoleillement ; on masque seulement ce qui toucherait l'heure choisie (mesuré en pixels).
    val sunnyHours = hours.map { it.rawTime.hour }.filter { it >= ceil(sunrise).toInt() && it <= floor(sunset).toInt() }
    val windFont = 10f // texte du vent : lisible, une colonne mesure environ 30 dp

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val wPx = with(density) { maxWidth.toPx() }
        val pad = with(density) { SIDE_PAD.dp.toPx() }
        // Même ligne de temps que la barre d'Actuellement : heures du jour une par une, nuit par blocs de 3 heures.
        val cells = remember(hours, sunInfo) { buildTimeCells(hours, sunInfo) }
        fun xOf(h: Float) = pad + (wPx - 2 * pad) * timeFraction(cells, hours, h.toDouble())
        // Le milieu de l'heure [h, h+1) : là où se pose son point, comme son curseur dans la barre d'Actuellement.
        fun xHr(h: Float) = xOf(h + 0.5f)

        fun pickHour(x: Float) {
            if (cells.isEmpty()) return
            val frac = ((x - pad) / (wPx - 2 * pad)).coerceIn(0f, 0.9999f)
            val cell = cells[(frac * cells.size).toInt().coerceIn(0, cells.lastIndex)]
            hours.getOrNull(cell.representativeIndex())?.let(onHourSelected)
        }

        // Simple : la position du doigt pendant qu'il glisse (le trait vertical le suit sans à-coups) ; null au repos.
        val dragX = remember { mutableStateOf<Float?>(null) }
        Box(
            modifier = Modifier.fillMaxWidth()
                // Le doigt se promène sur le graphique et l'heure le suit : dès que le geste est plutôt horizontal on le garde (la page ne
                // défile plus) ; un geste plutôt vertical est laissé à la liste sans changer l'heure ; un simple toucher choisit l'heure.
                .pointerInput(hours, cells) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var locked = false
                        var vertical = false
                        var total = androidx.compose.ui.geometry.Offset.Zero
                        val slop = viewConfiguration.touchSlop
                        while (true) {
                            val event = awaitPointerEvent()
                            val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!ch.pressed) break
                            total += ch.positionChange()
                            if (!locked && total.getDistance() > slop) {
                                if (kotlin.math.abs(total.x) > kotlin.math.abs(total.y)) locked = true else { vertical = true; break }
                            }
                            if (locked) { pickHour(ch.position.x); dragX.value = ch.position.x; ch.consume() }
                        }
                        dragX.value = null
                        if (!locked && !vertical) pickHour(down.position.x)
                    }
                }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // --- Vent : une flèche par case de la ligne de temps (heure du jour ou bloc de nuit), comme la barre d'Actuellement ---
                val simpleSky = SkyGraphSettings.simpleView
                val baseH = SkyGraphSettings.dayPlotDp() + (if (SkyGraphSettings.simpleView && SkyGraphSettings.simpleTab == "day") DayFill.extraDp else 0f)
                val skyExtra = 0
                if (!simpleSky) TimelineWindRow(hours, sunInfo, selectedIndex, windUnit, isDark, beachFacing, surferLevel)

                // --- Courbe sur son fond météo ---
                // Échelle fixe : seules les graduations changent (elles s'arrêtent à la houle la plus haute de la journée).
                val rawMax = (hours.maxOfOrNull { it.shownHeight } ?: 1.0).coerceAtLeast(0.3)
                val gridValues = swellAxisGrid(rawMax)
                // Part du graphique prise par l'eau, à la houle la plus haute de la journée ; au-dessus, c'est du ciel.
                val waterF = swellAxisFraction(rawMax)
                val plotHdp = baseH + skyExtra
                val plotBottomDp = if (SkyGraphSettings.simpleView) plotHdp else plotHdp - PLOT_BOTTOM_MARGIN
                // Simple : seulement 3, 2, 1 m (les demi-mètres chargeaient la marge).
                val gridShown = if (simpleSky) {
                    // Au moins 18 dp entre deux chiffres : au-dessus de 2 m l'échelle se resserre, les chiffres se tassaient (« 5 4 3 2 »).
                    val span = plotBottomDp - (PLOT_TOP + skyExtra)
                    val out = ArrayList<Double>()
                    for (v in gridValues.filter { it >= 1.0 && it % 1.0 == 0.0 })
                        if (out.isEmpty() || (swellAxisFraction(v) - swellAxisFraction(out.last())) * span >= 18f) out.add(v)
                    out
                } else gridValues
                val tideDp = if (simpleSky && tideCurve.size >= 2) SIMPLE_TIDE_DP else 0f
                Box(modifier = Modifier.fillMaxWidth().height((plotHdp + tideDp).dp).onGloballyPositioned {
                    if (AppZoom.scale == 1f) { val r = it.positionInRoot(); SimpleDayBg.graphTopY.value = r.y; SimpleDayBg.graphLeftX.value = r.x; SimpleDayBg.graphBottomY.value = r.y + it.size.height }
                }) {
                    val extPx = 0f
                    val topPx = with(density) { (PLOT_TOP + skyExtra).dp.toPx() }
                    val bottomPx = with(density) { plotBottomDp.dp.toPx() }
                    // Fond Photos : la courbe de houle est l'horizon, la mer en dessous suit le vent.
                    val photoBg = simpleSky && SkyGraphSettings.simpleBg == "P"
                    // La scène du ciel ; [ey] et [ex] la décalent quand elle est dessinée derrière tout l'encart (Simple).
                    val sceneFor: (androidx.compose.ui.geometry.Size, Float, Float) -> SkyScene = { size, ey, ex ->
                        val xs = FloatArray(hours.size) { ex + xHr(hours[it].rawTime.hour.toFloat()) }
                        // Lissage sur plusieurs heures : le ciel et la pluie passent d'un état à l'autre sans colonne.
                        val hourPx = if (xs.size > 1) (xs.last() - xs.first()) / (hours.last().rawTime.hour - hours.first().rawTime.hour).coerceAtLeast(1)
                            else with(density) { 30.dp.toPx() }
                        val cover = SkyCurve(xs, FloatArray(hours.size) { hours[it].cloudCover / 100f }, 1.6f * hourPx)
                        val rain = SkyCurve(xs, FloatArray(hours.size) { rainAmountForCode(hours[it].weatherCode) }, 1.0f * hourPx)
                        val snow = SkyCurve(xs, FloatArray(hours.size) { snowAmountForCode(hours[it].weatherCode) }, 1.0f * hourPx)
                        // Le soleil suit l'heure choisie : il se lève en bas à l'heure du lever, monte au zénith à la mi-journée
                        // près du vent, puis redescend et se couche en bas à l'heure du coucher.
                        val suns = ArrayList<SunSpot>()
                        if (selH != null) {
                            val alt = sunAltitude(selH, sunrise, sunset)
                            if (alt >= 0f) {
                                val sizePx = with(density) { 30.dp.toPx() }
                                // Le soleil reste dans le ciel : au plus bas, juste au-dessus de la ligne d'eau.
                                val waterline = bottomPx - (bottomPx - topPx) * waterF
                                val horizon = waterline - with(density) { 18.dp.toPx() }
                                val zenith = topPx + with(density) { 6.dp.toPx() }
                                val cy = horizon - (horizon - zenith) * alt
                                suns.add(SunSpot(ex + xHr(selH), sizePx, ey + extPx + cy - sizePx / 2f))
                            }
                        }
                        SkyScene(
                            left = if (simpleSky) 0f else pad, right = if (simpleSky) size.width else size.width - pad,
                            top = if (simpleSky) 0f else extPx + topPx, bottom = ey + extPx + bottomPx,
                            cover = cover, rain = rain, snow = snow, suns = suns, evenBase = simpleSky,
                            animate = hours.any { rainAmountForCode(it.weatherCode) > 0f || snowAmountForCode(it.weatherCode) > 0f },
                            skyHeight = (bottomPx - topPx) * (1f - waterF) + with(density) { 8.dp.toPx() } + (if (simpleSky) topPx + ey else 0f)
                        )
                    }
                    if (simpleSky) {
                        val k = listOf(hours.firstOrNull()?.rawTime, hours.size, selectedIndex, plotHdp, isDark)
                        SideEffect { SimpleDayBg.scene = sceneFor; if (SimpleDayBg.key != k) { SimpleDayBg.key = k; SimpleDayBg.version.value++ } }
                    }
                    else SkyCanvas(modifier = Modifier.fillMaxWidth().height(plotHdp.dp), isDark = isDark) { size -> sceneFor(size, 0f, 0f) }
                    DailyCurveCanvas(
                        modifier = Modifier.fillMaxSize(), hours = hours, ratings = ratings, selectedIndex = selectedIndex,
                        gridValues = gridShown, plotBottomDp = plotBottomDp, onSurfaceColor = onSurfaceColor, isDark = isDark,
                        nacre = nacre, textMeasurer = textMeasurer, xOf = ::xOf, edgeLeft = xOf(ax0), edgeRight = xOf(ax1), nowHour = nowHour,
                        topExtraDp = skyExtra,
                        bgKind = if (simpleSky && SkyGraphSettings.simpleBg == "C") hours.getOrNull(selectedIndex)?.let { surfaceKind(it, beachFacing) } else null,
                        graphImages = if (simpleSky && SkyGraphSettings.simpleBg == "C") rememberGraphBgImages() else null,
                        cursorX = if (simpleSky) dragX.value else null,
                        water = if (photoBg) rememberWaterImages() else null
                    )
                    // Simple : la température de l'eau en bas à droite de la mer (plus de « eau 13° » dans le haut).
                    if (simpleSky) (hours.getOrNull(selectedIndex)?.seaTemperature ?: hours.firstNotNullOfOrNull { it.seaTemperature })?.let { t ->
                        Text("🌡 ${t.roundToInt()}°", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD8F1F4),
                            style = TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color(0xCC0A3442), Offset(0f, 1f), 4f)),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = (12f + tideDp).dp))
                    }
                }

                // --- Encart Marée : une ligne (sens, coefficient ou hauteur d'eau, prochaine marée), repliable ; dessous, la courbe sur 24 h
                // régulières (son axe à elle, pas celui du graphique : la nuit n'y est pas comprimée). ---
                if (tideCurve.size >= 2) {
                    val simpleTide = SkyGraphSettings.simpleView
                    val open = SkyGraphSettings.tideOpen && !simpleTide
                    val rising = Color(0xFF4A9BF0)
                    val falling = Color(0xFF38C976)
                    val curveColor = if (isDark) Color(0xFF9FD3FF) else Color(0xFF2F6EA8)
                    val at = (selH?.plus(0.5f) ?: nowHour ?: 12f).coerceIn(0f, 24f)
                    fun seg(h: Float): Int = tideCurve.indexOfLast { it.hour <= h }.coerceIn(0, tideCurve.size - 2)
                    fun frac(h: Float): Float {
                        val i = seg(h)
                        return ((h - tideCurve[i].hour) / (tideCurve[i + 1].hour - tideCurve[i].hour).coerceAtLeast(1e-3f)).coerceIn(0f, 1f)
                    }
                    fun ease(f: Float) = ((1.0 - kotlin.math.cos(PI * f)) / 2.0).toFloat()
                    // Niveau entre 0 (plein bas) et 1 (plein haut) : un demi-cosinus entre deux marées.
                    fun level(h: Float): Float {
                        val e = ease(frac(h))
                        return if (tideCurve[seg(h) + 1].high) e else 1f - e
                    }
                    val up = tideCurve[seg(at) + 1].high
                    val next = tideCurve.firstOrNull { it.hour > at }
                    // La hauteur d'eau, seulement quand il n'y a pas de coefficient (Espagne, Portugal).
                    val waterM: Double? = if (coefValue == null || tidesAbroad) {
                        val i = seg(at); val a0 = tideCurve[i].height; val b0 = tideCurve[i + 1].height
                        if (a0 != null && b0 != null) a0 + (b0 - a0) * ease(frac(at)) else null
                    } else null
                    val sentence = buildAnnotatedString {
                        withStyle(SpanStyle(color = if (up) rising else falling)) { append(tr(if (up) "Montant" else "Descendant")) }
                        coefValue?.let { append(" · " + (if (tidesEstimated) "≈" else "") + it) }
                        waterM?.let { append(" · " + (if (tidesEstimated || tidesAbroad) "≈" else "") + formatDecimal(it, 1).replace('.', ',') + " m") }
                        if (next != null) {
                            val nh = next.hour.toInt(); val nm = ((next.hour - nh) * 60).roundToInt().coerceAtMost(59)
                            val clock = (if (tidesEstimated || tidesAbroad) "≈" else "") + nh.toString() + ":" + nm.toString().padStart(2, '0')
                            if (nowHour != null) {
                                // Aujourd'hui : le temps qui reste, puis l'heure.
                                val d = next.hour - at
                                val dh = d.toInt(); val dm = ((d - dh) * 60).roundToInt().coerceAtMost(59)
                                append(" · " + tr(if (next.high) "Plein haut dans" else "Plein bas dans") + " " + (if (dh == 0) "$dm min" else dh.toString() + " h " + dm.toString().padStart(2, '0')) + tr(" à ") + clock)
                            } else {
                                // Un autre jour : « dans » n'a pas de sens, on donne seulement l'heure.
                                append(" · " + tr(if (next.high) "Plein haut à" else "Plein bas à") + " " + clock)
                            }
                        }
                    }
                    if (simpleTide) {
                        // Simple : la mer de la houle continue en dessous, avec la courbe de marée en clair, sur le même axe des heures
                        // que la houle ; les heures des marées, le point Now (toujours) et le point de l'heure choisie, bleus si ça
                        // monte, verts si ça descend.
                        val approx = if (tidesEstimated || tidesAbroad) "≈" else ""
                        val markStyle = TextStyle(color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, shadow = androidx.compose.ui.graphics.Shadow(Color(0xF02E1F0A), Offset(0f, 1f), 4f))
                        val nowStyle = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, shadow = androidx.compose.ui.graphics.Shadow(Color(0xF02E1F0A), Offset(0f, 1f), 4f))
                        // Fond Graphique : le vrai sable (image générée) au lieu de l'aplat couleur sable.
                        val sandImg = if (SkyGraphSettings.simpleBg == "C" || SkyGraphSettings.simpleBg == "P") rememberGraphBgImages().sand else null
                        val shore = SkyGraphSettings.simpleBg == "P"
                        // Posée sur le bas de la mer (hauteur nulle dans la colonne, dessinée vers le haut) : l'eau de la houle continue
                        // au-dessus, et descend sur un sable fixe ; plus la mer est haute, plus l'eau couvre le sable (retour du propriétaire).
                        Canvas(modifier = Modifier.fillMaxWidth().layout { m, c ->
                            val pl = m.measure(c); layout(pl.width, 0) { pl.place(0, -pl.height) }
                        }.height(SIMPLE_TIDE_DP.dp)) {
                            val left = 0f; val right = size.width
                            // Le niveau relevé à chaque pixel puis lissé SUR L'ÉCRAN (moyenne en cloche) : la nuit, 3 h tiennent dans
                            // une case, et sans ce lissage la courbe s'y pliait en V. Hauteur fixe, quel que soit le coefficient.
                            val n = size.width.toInt().coerceAtLeast(2)
                            val raw = FloatArray(n + 1); run {
                                var h = 0f; var i = 0
                                while (i <= n) {
                                    while (h < 24f && xOf(h) < i) h += 0.02f
                                    raw[i] = level(h.coerceIn(0f, 24f)); i++
                                }
                            }
                            val sg = size.width * 13f / 360f; val rr = (sg * 2.3f).toInt().coerceAtLeast(1)
                            val wk = FloatArray(2 * rr + 1) { kotlin.math.exp(-((it - rr) * (it - rr)) / (2f * sg * sg)) }
                            val lv = FloatArray(n + 1) { x -> var s = 0f; var w = 0f; for (d in -rr..rr) { val k = wk[d + rr]; s += raw[(x + d).coerceIn(0, n)] * k; w += k }; s / w }
                            val top = 5.dp.toPx(); val amp = 26.dp.toPx()
                            fun yX(x: Float): Float { val xi = x.coerceIn(0f, n.toFloat()); val i = xi.toInt().coerceAtMost(n - 1); val u = xi - i; return top + amp * (1f - (lv[i] * (1 - u) + lv[i + 1] * u)) }
                            fun yAt(h: Float) = yX(xOf(h.coerceIn(0f, 24f)))
                            val line = Path()
                            for (x in 0..n step 2) { val y = yX(x.toFloat()); if (x == 0) line.moveTo(0f, y) else line.lineTo(x.toFloat(), y) }
                            line.lineTo(right, yX(right))
                            val sand = Path().apply { addPath(line); lineTo(right, size.height); lineTo(left, size.height); close() }
                            if (shore) {
                                // Le bord de mer (maquette bord-de-mer.html) : l'eau peu profonde, plus claire, juste avant le bord.
                                val water = Path().apply { addPath(line); lineTo(right, -40.dp.toPx()); lineTo(left, -40.dp.toPx()); close() }
                                clipPath(water) {
                                    for ((dy, w, a) in listOf(Triple(-10f, 22f, 0.08f), Triple(-7f, 14f, 0.10f), Triple(-4f, 8f, 0.12f), Triple(-2f, 4f, 0.16f)))
                                        translate(top = dy.dp.toPx()) { drawPath(line, Color(0xFFBFE6DE).copy(alpha = a), style = androidx.compose.ui.graphics.drawscope.Stroke(w.dp.toPx())) }
                                }
                            }
                            clipPath(sand) {
                                drawRect(Brush.verticalGradient(listOf(Color(0xFFCDB487), Color(0xFFA88B5E))))
                                if (sandImg != null) drawCover(sandImg, left, 0f, right - left, size.height)
                                if (shore) {
                                    // Le sable mouillé, plus foncé, contre l'eau ; un reflet clair juste sous le bord.
                                    for ((dy, w, a) in listOf(Triple(9f, 18f, 0.14f), Triple(6f, 12f, 0.16f), Triple(3f, 6f, 0.18f)))
                                        translate(top = dy.dp.toPx()) { drawPath(line, Color(0xFF5E4626).copy(alpha = a), style = androidx.compose.ui.graphics.drawscope.Stroke(w.dp.toPx())) }
                                    translate(top = 2.5f.dp.toPx()) { drawPath(line, Color(0xFFE9F2EF).copy(alpha = 0.22f), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx())) }
                                }
                            }
                            if (shore) {
                                // Le ressac : une fine ligne d'écume, et une seconde, plus légère et irrégulière, juste devant.
                                drawPath(line, Color.White.copy(alpha = 0.92f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.7.dp.toPx()))
                                translate(top = -3.5f.dp.toPx()) {
                                    drawPath(line, Color.White.copy(alpha = 0.55f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 4.dp.toPx(), 3.dp.toPx(), 6.dp.toPx(), 11.dp.toPx(), 5.dp.toPx()))))
                                }
                            } else
                            // Le bord de l'eau sur le sable : un liseré clair.
                            drawPath(line, Color.White.copy(alpha = 0.85f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.6.dp.toPx()))
                            for (m in tideMarks) {
                                val mh = m.hour.toInt(); val mm = ((m.hour - mh) * 60).roundToInt().coerceAtMost(59)
                                val txt = approx + mh + ":" + mm.toString().padStart(2, '0')
                                val w = textMeasurer.measure(txt, markStyle).size.width.toFloat()
                                var cm = xOf(m.hour).coerceIn(left + w / 2f + 2.dp.toPx(), right - w / 2f - 2.dp.toPx())
                                val gap = 28.dp.toPx()
                                for (dh in listOfNotNull(nowHour, selH?.let { it + 0.5f })) {
                                    val dx = xOf(dh)
                                    if (abs(dx - cm) < gap) cm = if (dx - gap >= left + w / 2f + 2.dp.toPx() && (cm < dx || dx + gap > right - w / 2f)) dx - gap else dx + gap
                                }
                                // L'heure toujours dans l'eau, au-dessus de la courbe ; le sable est pour « Montante ».
                                val y = yX(cm) - 9.dp.toPx()
                                drawText(textMeasurer, txt, Offset(cm - w / 2f, y - textMeasurer.measure(txt, markStyle).firstBaseline), style = markStyle)
                                // La flèche posée sur la courbe : vers le haut à la pleine mer, vers le bas à la basse mer.
                                val ax = cm
                                val ay = yX(cm); val s = if (m.high) 1f else -1f; val u = 0.7.dp.toPx()
                                val arrow = Path().apply {
                                    moveTo(ax, ay - 8f * u * s); lineTo(ax + 7f * u, ay); lineTo(ax + 2.5f * u, ay); lineTo(ax + 2.5f * u, ay + 7f * u * s)
                                    lineTo(ax - 2.5f * u, ay + 7f * u * s); lineTo(ax - 2.5f * u, ay); lineTo(ax - 7f * u, ay); close()
                                }
                                drawPath(arrow, Color(0xFF2E1F0A), style = androidx.compose.ui.graphics.drawscope.Stroke(2.2f * u))
                                drawPath(arrow, Color.White)
                            }
                            fun upAt(h: Float) = tideCurve[seg(h) + 1].high
                            if (nowHour != null) {
                                val c = Offset(xOf(nowHour), yAt(nowHour))
                                val col = if (upAt(nowHour)) rising else falling
                                drawCircle(col, 4.dp.toPx(), c)
                                drawCircle(Color.White, 4.dp.toPx(), c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                                val st = nowStyle.copy(color = col)
                                val lay = textMeasurer.measure(tr("Maint."), st)
                                // Le mot du côté opposé à l'heure de marée voisine : au-dessus près d'une basse mer, dessous près d'une pleine mer.
                                val ty = c.y - 6.dp.toPx() - lay.size.height
                                drawText(lay, topLeft = Offset(c.x - lay.size.width / 2f, ty))
                            }
                            // « Montante • 78 », une seule fois : sur la partie de la courbe de l'heure choisie, chaque lettre
                            // posée le long de la courbe, juste dessous.
                            val refH = selH?.let { it + 0.5f } ?: nowHour
                            if (refH != null) {
                                val i = seg(refH)
                                val word = tr(if (tideCurve[i + 1].high) "montante" else "descendante").replaceFirstChar { it.uppercase() }
                                val txt = word + (if (coefValue != null && !tidesAbroad) " • $approx$coefValue" else "")
                                val st = TextStyle(color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold,
                                    shadow = androidx.compose.ui.graphics.Shadow(Color(0xF02E1F0A), Offset(0f, 1f), 4f))
                                val letters = txt.map { textMeasurer.measure(it.toString(), st) }
                                val widths = letters.map { maxOf(it.size.width.toFloat(), 3.dp.toPx()) }
                                val total = widths.sum()
                                val mid = (xOf(tideCurve[i].hour.coerceIn(0f, 24f)) + xOf(tideCurve[i + 1].hour.coerceIn(0f, 24f))) / 2f
                                var x = (mid - total / 2f).coerceIn(4.dp.toPx(), maxOf(4.dp.toPx(), right - total - 4.dp.toPx()))
                                val d = 4.dp.toPx()
                                for (k in txt.indices) {
                                    val cx = x + widths[k] / 2f
                                    val at0 = Offset(cx, yX(cx))
                                    val angle = kotlin.math.atan2(yX(cx + d) - yX(cx - d), 2f * d) * (180f / PI.toFloat())
                                    if (txt[k] != ' ') rotate(angle, at0) { drawText(letters[k], topLeft = Offset(cx - letters[k].size.width / 2f, at0.y + 5.dp.toPx())) }
                                    x += widths[k]
                                }
                            }
                            if (selH != null && (nowHour == null || nowHour.toInt() != selH.toInt())) {
                                val h = selH + 0.5f
                                val c = Offset(xOf(h), yAt(h))
                                drawCircle(if (upAt(h)) rising else falling, 4.5.dp.toPx(), c)
                                drawCircle(Color.White, 4.5.dp.toPx(), c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                            }
                        }
                    } else Row(
                        modifier = Modifier.fillMaxWidth().clickable { SkyGraphSettings.chooseTideOpen(!open) }.padding(start = SIDE_PAD.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Marée") + " ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = onSurfaceColor.copy(alpha = 0.6f), maxLines = 1)
                        Text(sentence, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = onSurfaceColor, maxLines = 1, modifier = Modifier.weight(1f))
                        CollapseChevron(!open, { SkyGraphSettings.chooseTideOpen(!open) })
                    }
                    if (open) {
                        val tideStyle = TextStyle(color = onSurfaceColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        val tideHalo = if (isDark) Color(0xCC0B121A) else Color(0xCCFFFFFF)
                        Canvas(modifier = Modifier.fillMaxWidth().height((SkyGraphSettings.curveDp + 24).dp)) {
                            val padPx = SIDE_PAD.dp.toPx()
                            fun lx(h: Float) = padPx + (size.width - 2 * padPx) * (h / 24f)
                            val top = 12.dp.toPx()
                            val curveH = SkyGraphSettings.curveDp.dp.toPx()
                            val y0 = top + curveH
                            fun yAt(h: Float) = y0 - curveH * level(h)
                            // Les heures de jour un peu plus claires que la nuit.
                            drawRect(Color.White.copy(alpha = if (isDark) 0.06f else 0.35f), Offset(lx(sunrise), 0f), androidx.compose.ui.geometry.Size(lx(sunset) - lx(sunrise), y0 + 6.dp.toPx()))
                            val line = Path()
                            for (i in 0..120) {
                                val h = 24f * i / 120
                                if (i == 0) line.moveTo(lx(h), yAt(h)) else line.lineTo(lx(h), yAt(h))
                            }
                            drawPath(line, curveColor, style = androidx.compose.ui.graphics.drawscope.Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
                            for (m in tideMarks) {
                                val cx = lx(m.hour); val cy = yAt(m.hour)
                                drawCircle(if (m.high) rising else falling, 3.dp.toPx(), Offset(cx, cy))
                                drawCircle(Color.White, 3.dp.toPx(), Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(0.8.dp.toPx()))
                                val hh = m.hour.toInt()
                                val mm = ((m.hour - hh) * 60).roundToInt().coerceAtMost(59)
                                val txt = (if (tidesEstimated || tidesAbroad) "≈" else "") + hh.toString() + ":" + mm.toString().padStart(2, '0')
                                val w = textMeasurer.measure(txt, tideStyle).size.width.toFloat()
                                val tx = (cx - w / 2f).coerceIn(2.dp.toPx(), size.width - w - 2.dp.toPx())
                                drawHaloTextAtBaseline(textMeasurer, txt, tideStyle, tideHalo, tx, if (m.high) cy - 6.dp.toPx() else cy + 13.dp.toPx())
                            }
                            // Le point blanc : l'heure choisie (grand, avec un trait) ; l'heure actuelle (petit) quand elle est ailleurs.
                            fun dotAt(h: Float, r: Float, withLine: Boolean) {
                                val c = Offset(lx(h), yAt(h))
                                if (withLine) drawLine(Color.White.copy(alpha = 0.6f), Offset(c.x, 0f), Offset(c.x, y0 + 6.dp.toPx()), strokeWidth = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())))
                                drawCircle(Color.White, r, c)
                                drawCircle(Color(0xFF0B1519), r, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.3.dp.toPx()))
                            }
                            val selAt = selH?.plus(0.5f)
                            if (nowHour != null && (selAt == null || kotlin.math.abs(selAt - nowHour) > 0.4f)) dotAt(nowHour, 2.5.dp.toPx(), false)
                            if (selAt != null) dotAt(selAt, 4.dp.toPx(), true)
                        }
                    }
                }

            }

        }
    }
}

/** « Auj. 29 », « Dem. 30 », puis « jeu. 31 ». */
internal fun stripDayName(date: LocalDate, today: LocalDate): String = when (date.toEpochDays() - today.toEpochDays()) {
    0L -> tr("Auj."); 1L -> tr("Dem."); else -> frenchShortDayName(date)
} + " " + date.dayOfMonth

private fun dayBandsByDate(
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>, dailySunInfo: Map<LocalDate, DailySunInfo>, facing: Int?, level: String
): Map<LocalDate, List<ScoreBand>> = groupedByDate.keys.associateWith { d ->
    dayBandsInTimeOrder(daylightHoursFor(d, mapOf(d to hoursWithWindMemory(d, groupedByDate)), dailySunInfo), facing, level)
}

/** La semaine sous la journée : la courbe des hauteurs avec les périodes, le vent de chaque jour, puis les jours et leurs trois traits. */
@Composable
private fun WeekStrip3D(
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>, dailySunInfo: Map<LocalDate, DailySunInfo>, selected: LocalDate,
    bands: Map<LocalDate, List<ScoreBand>>, windUnit: String, beachFacing: Int?, surferLevel: String, onSelect: (LocalDate) -> Unit, curveDp: Float
) {
    val today = nowLocalDateTime().date
    val days = groupedByDate.keys.filter { it >= today }.sorted().take(7)
    if (days.isEmpty()) return
    // La même heure que la semaine de l'affichage Avancé : la plus grosse des heures de jour, et sa période.
    val peaks = days.map { d -> daylightHoursFor(d, groupedByDate, dailySunInfo).maxByOrNull { it.shownHeight } }
    val measurer = rememberTextMeasurer()
    val on = days.indexOf(selected)
    val t = sceneTones()
    val shape = RoundedCornerShape(14.dp)
    Box(modifier = Modifier.fillMaxWidth().clip(shape).background(t.card).then(if (t.light) Modifier.border(1.dp, t.border, shape) else Modifier)) {
        // Le voile du jour choisi et les pointillés entre les jours, arrêtés avant le haut et le bas.
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width / days.size
            if (on >= 0) drawRoundRect(if (t.light) t.hollow else Color(0xFF92DCFB).copy(alpha = 0.11f), Offset(w * on + 1.dp.toPx(), 0f),
                androidx.compose.ui.geometry.Size(w - 2.dp.toPx(), size.height), androidx.compose.ui.geometry.CornerRadius(9.dp.toPx()))
            val dash = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx()))
            for (i in 1 until days.size) drawLine(t.ink.copy(alpha = if (t.light) 0.22f else 0.33f), Offset(w * i, size.height * 0.14f), Offset(w * i, size.height * 0.84f), 1.dp.toPx(), pathEffect = dash)
        }
        Column {
            Canvas(modifier = Modifier.fillMaxWidth().height(curveDp.dp)) {
                val w = size.width / days.size
                val top = peaks.maxOf { it?.shownHeight ?: 0.0 }.coerceAtLeast(0.5)
                // L'échelle part de zéro : on voit d'un coup d'œil la différence entre 1,8 m et 4 m.
                val pts = peaks.indices.map { Offset(w * (it + 0.5f), (curveDp - 22f).dp.toPx() - (curveDp - 42f).dp.toPx() * ((peaks[it]?.shownHeight ?: 0.0) / top).toFloat()) }
                val all = listOf(Offset(0f, pts.first().y)) + pts + Offset(size.width, pts.last().y)
                fun Path.seg(a: Offset, b: Offset) { val m = (a.x + b.x) / 2f; cubicTo(m, a.y, m, b.y, b.x, b.y) }
                val fill = Path().apply { moveTo(0f, size.height); lineTo(all[0].x, all[0].y); for (i in 1 until all.size) seg(all[i - 1], all[i]); lineTo(size.width, size.height); close() }
                drawPath(fill, Brush.verticalGradient(t.fill))
                val line = Path().apply { moveTo(all[0].x, all[0].y); for (i in 1 until all.size) seg(all[i - 1], all[i]) }
                drawPath(line, t.curve, style = Stroke(2.dp.toPx()))
                fun put(t: String, x: Float, y: Float, sp: Float, c: Color) {
                    val lay = measurer.measure(t, TextStyle(color = c, fontSize = sp.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                    drawText(lay, topLeft = Offset(x - lay.size.width / 2f, y - lay.firstBaseline))
                }
                peaks.forEachIndexed { i, p ->
                    if (p == null) return@forEachIndexed
                    drawCircle(t.ink, (if (i == on) 4.5f else 2.3f).dp.toPx(), pts[i])
                    put(p.approxMark(today) + formatDecimal(p.shownHeight, 1, ',') + " m", pts[i].x, pts[i].y - 7.dp.toPx(), 12f, t.ink)
                    put("${p.wavePeriod.roundToInt()} s", pts[i].x, pts[i].y + 15.dp.toPx(), 10f, if (t.light) t.grey else Color(0xFFB7CCD8))
                }
            }
            // Le vent de chaque jour : le créneau de 13 h, comme la semaine de l'affichage Avancé avec un créneau par jour.
            Row(modifier = Modifier.fillMaxWidth().height(22.dp)) {
                for (d in days) Row(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    windSlots(groupedByDate[d].orEmpty(), hoursForDensity(1)).firstOrNull()?.let { h ->
                        val color = t.wind(windFeelColor(h, beachFacing, surferLevel))
                        NavArrow(color, (SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(h.windDirectionStr)) + 180f) % 360f, 12.dp)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(SurfUnitsHelper.formatWindValue(windFeelKmh(h), windUnit), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = color, maxLines = 1, softWrap = false)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp).padding(bottom = 3.dp)) {
                for (date in days) {
                    val here = date == selected
                    Column(
                        modifier = Modifier.weight(1f).padding(horizontal = 1.dp).clip(RoundedCornerShape(9.dp)).background(if (here) (if (t.light) t.blue else Color(0xFF93DCFF)) else Color.Transparent).padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stripDayName(date, today), fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false,
                            color = if (here) (if (t.light) Color.White else Color(0xFF0B1F2C)) else t.ink)
                        DayBars(bands[date].orEmpty(), here, t)
                    }
                }
            }
        }
        // Toute la colonne d'un jour se touche.
        Row(modifier = Modifier.matchParentSize()) {
            for (date in days) Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable { onSelect(date) })
        }
    }
}

/** Matin, midi, après-midi : les mêmes traits que la semaine de l'affichage Avancé. */
@Composable
private fun DayBars(bars: List<ScoreBand>, selected: Boolean, tones: SceneTones? = null) {
    val light = tones?.light == true
    if (bars.isEmpty()) return
    Row(modifier = Modifier.padding(top = 2.dp).fillMaxWidth(0.76f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (b in bars) Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (!selected) Color.Transparent else if (light) Color.White else Color(0xFF0B1F2C))
            .padding(if (selected) 0.7.dp else 0.dp).clip(RoundedCornerShape(2.dp)).background(if (light) b.lightColor() else b.color()))
    }
}

/** Simple : les 7 jours à venir, avec la plus grosse houle de la journée (7 h à 20 h) ; le jour affiché est en bleu. */
@Composable
private fun SimpleDayRow(groupedByDate: Map<LocalDate, List<HourlyUiModel>>, selected: LocalDate, bands: Map<LocalDate, List<ScoreBand>>, onSelect: (LocalDate) -> Unit) {
    val today = nowLocalDateTime().date
    val days = groupedByDate.keys.filter { it >= today }.sorted().take(7)
    Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF14252F)).padding(horizontal = 3.dp, vertical = 2.dp)) {
        for (date in days) {
            val isSel = date == selected
            val hours = groupedByDate[date].orEmpty()
            val height = (hours.filter { it.rawTime.hour in 7..20 }.ifEmpty { hours }).maxOfOrNull { it.shownHeight }
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                    .background(if (isSel) Color(0xFF93DCFF) else Color.Transparent)
                    .clickable { onSelect(date) }.padding(vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stripDayName(date, today), fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false, color = if (isSel) Color(0xFF0B1F2C) else Color.White)
                if (height != null) Text(formatDecimal(height, 1, ',') + " m", fontSize = 9.5.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, softWrap = false, color = if (isSel) Color(0xFF0B1F2C) else Color(0xFF93A6B4))
                DayBars(bands[date].orEmpty(), isSel)
            }
        }
    }
}

/** La rangée de vent : une flèche par case de la ligne de temps ; l'heure choisie descend, avec sa direction et un trait. */
@Composable
private fun TimelineWindRow(
    hours: List<HourlyUiModel>, sunInfo: DailySunInfo?, selectedIndex: Int, windUnit: String, isDark: Boolean, beachFacing: Int?, surferLevel: String
) {
    val density = LocalDensity.current
    val windFont = 10f
    val cells = remember(hours, sunInfo) { buildTimeCells(hours, sunInfo) }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val wPx = with(density) { maxWidth.toPx() }
        val pad = with(density) { SIDE_PAD.dp.toPx() }
        Box(modifier = Modifier.fillMaxWidth().height(WIND_ROW_H.dp)) {
                    val inner = wPx - 2 * pad
                    val cellW = if (cells.isEmpty()) 0f else inner / cells.size
                    val selK = cells.indexOfFirst { selectedIndex in it.first..it.last }
                    for ((k, cell) in cells.withIndex()) {
                        val idx = cell.representativeIndex()
                        val hourly = hours.getOrNull(idx) ?: continue
                        val isSel = selectedIndex in cell.first..cell.last
                        key(k) {
                            val dirFr = SurfUnitsHelper.formatCardinalFr(hourly.windDirectionStr)
                            val color = windFeelColor(hourly, beachFacing, surferLevel)
                            val textColor = SurfUnitsHelper.windTextColor(color, isDark)
                            val rotation = (SurfUnitsHelper.cardinalToDegrees(dirFr) + 180f) % 360f
                            // L'heure choisie : colonne plus large (direction et vitesse), un peu plus bas, soulignée ; les autres : flèche et vitesse.
                            val itemW = if (isSel) 36.dp else with(density) { cellW.toDp() }
                            val fs = if (isSel) windFont else 8.5f
                            val drop by animateDpAsState(if (isSel) SELECTED_WIND_DROP.dp else 0.dp, label = "windDrop")
                            val cx = pad + cellW * (k + 0.5f)
                            Column(
                                modifier = Modifier.offset { IntOffset((cx - itemW.toPx() / 2f).roundToInt(), drop.roundToPx()) }.width(itemW),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                NavArrow(if (isDark) textColor else color, rotation, (fs * 1.5f * windArrowScale(windFeelKmh(hourly))).dp)
                                if (isSel) Text(dirFr, fontSize = fs.sp, fontWeight = FontWeight.ExtraBold, color = textColor, maxLines = 1, lineHeight = (fs + 2f).sp)
                                Text(
                                    SurfUnitsHelper.formatWindValue(windFeelKmh(hourly), windUnit), fontSize = fs.sp,
                                    fontWeight = FontWeight.ExtraBold, color = textColor, maxLines = 1, softWrap = false, lineHeight = (fs + 2f).sp
                                )
                                if (isSel) Box(modifier = Modifier.padding(top = 2.dp).width(16.dp).height(2.dp).background(textColor, RoundedCornerShape(1.dp)))
                            }
                        }
                    }
                }
    }
}

/** Courbe de houle : graduations, remplissage, segments colorés par note, puis le petit point nacré avec sa taille et sa période. */
@Composable
private fun DailyCurveCanvas(
    modifier: Modifier,
    hours: List<HourlyUiModel>,
    ratings: List<SlotRating>,
    selectedIndex: Int,
    gridValues: List<Double>,
    plotBottomDp: Float,
    onSurfaceColor: Color,
    isDark: Boolean,
    nacre: Color,
    textMeasurer: TextMeasurer,
    xOf: (Float) -> Float,
    edgeLeft: Float,
    edgeRight: Float,
    nowHour: Float? = null,
    tideMarks: List<TideMark> = emptyList(),
    // Simple : le ciel monte derrière le vent, la courbe commence plus bas d'autant.
    topExtraDp: Int = 0,
    // Fond Graphique (C) : l'état du plan d'eau de l'heure choisie (0 lisse, 1 ridé, 2 haché) ; null = rien.
    bgKind: Int? = null,
    graphImages: GraphBgImages? = null,
    water: List<ImageBitmap>? = null,
    // Simple : la position du doigt quand il glisse (le trait suit le doigt) ; null = le trait est sur l'heure choisie.
    cursorX: Float? = null
) {
    val skyImages = LocalSkyImages.current
    val rainActive = hours.any { rainAmountForCode(it.weatherCode) > 0f }
    val clock = rememberRainClock(rainActive)
    val halo = if (isDark) Color(0xFF0B121A) else Color.White
    val weekTextHalo = Color(0xFF0B121A)
    val nowLabel = tr("Maint.")
    val labelColor = if (isDark) Color.White else Color(0xFF14202B)
    Canvas(modifier = modifier) {
        // Simple : la mer va d'un bord à l'autre de l'encart, sans marge.
        val leftEdge = if (SkyGraphSettings.simpleView) 0f else edgeLeft
        val rightEdge = if (SkyGraphSettings.simpleView) size.width else edgeRight
        val top = (PLOT_TOP + topExtraDp).dp.toPx()
        val bottom = plotBottomDp.dp.toPx()
        // Simple : l'eau continue sous le zéro de la houle jusqu'en bas (la marée s'y pose sur le sable).
        val fillBottom = if (SkyGraphSettings.simpleView) size.height else bottom
        fun yOf(v: Double): Float = bottom - (bottom - top) * swellAxisFraction(v)

        if (!SkyGraphSettings.simpleView) gridValues.forEach { v ->
            val y = yOf(v)
            // Pointillés au-dessus de 2 m, là où l'échelle est resserrée.
            val dash = if (v > SWELL_AXIS_BREAK) PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())) else null
            // Un trait sombre dessous et un trait clair dessus : lisible sur le ciel clair comme sur l'eau.
            drawLine(Color(0xFF0B121A).copy(alpha = 0.28f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2.6.dp.toPx(), pathEffect = dash)
            drawLine(Color.White.copy(alpha = 0.60f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2.dp.toPx(), pathEffect = dash)
        }

        val pts = hours.map { Offset(xOf(it.rawTime.hour + 0.5f), yOf(it.shownHeight)) }
        if (pts.size >= 2) {
            // La courbe va d'un bord à l'autre de la fenêtre (lever − 0,5 h → coucher + 0,5 h) : on prolonge à plat le premier
            // et le dernier point jusqu'aux bords.
            val line = ArrayList<Offset>(pts.size + 2)
            line.add(Offset(minOf(leftEdge, pts.first().x), pts.first().y))
            line.addAll(pts)
            line.add(Offset(maxOf(rightEdge, pts.last().x), pts.last().y))
            val fill = Path().apply {
                moveTo(line.first().x, fillBottom)
                lineTo(line.first().x, line.first().y)
                for (i in 1 until line.size) {
                    val p = line[i - 1]; val c = line[i]; val mx = (p.x + c.x) / 2f
                    cubicTo(mx, p.y, mx, c.y, c.x, c.y)
                }
                lineTo(line.last().x, fillBottom)
                close()
            }
            if (water != null) {
                // La mer : un plan d'eau dont l'état suit le vent, heure par heure, coupé à la courbe de houle.
                fun windAt(x: Float): Float {
                    if (x <= pts.first().x) return windFeelKmh(hours.first()).toFloat()
                    for (i in 1 until pts.size) if (x <= pts[i].x) {
                        val f = ((x - pts[i - 1].x) / (pts[i].x - pts[i - 1].x).coerceAtLeast(1e-3f)).coerceIn(0f, 1f)
                        val a = windFeelKmh(hours[i - 1]).toFloat()
                        return a + (windFeelKmh(hours[i]).toFloat() - a) * f
                    }
                    return windFeelKmh(hours.last()).toFloat()
                }
                val horizon = Path().apply {
                    moveTo(line.first().x, line.first().y)
                    for (i in 1 until line.size) {
                        val p = line[i - 1]; val c = line[i]; val mx = (p.x + c.x) / 2f
                        cubicTo(mx, p.y, mx, c.y, c.x, c.y)
                    }
                }
                clipPath(fill) {
                    // Le vent lissé sur la largeur : la nuit, plusieurs heures tiennent dans une case, et l'eau changeait d'un coup (marche).
                    fun smoothWind(x: Float): Float {
                        var sum = 0f
                        for (k in -5..5) sum += windAt(x + k * 9.dp.toPx())
                        return sum / 11f
                    }
                    // La mer monte toujours jusqu'à la courbe, même au-dessus de 3 m (sinon il restait du ciel sous la courbe).
                    drawWindWater(water, minOf(yOf(3.0), pts.minOf { it.y }) - 6.dp.toPx(), ::smoothWind)
                    // Une brume légère sous l'horizon, pour que la jonction avec le ciel ne fasse pas découpage.
                    for ((width, a) in listOf(22f to 0.10f, 13f to 0.14f, 6f to 0.20f))
                        drawPath(horizon, Color(0xFFC3CED6).copy(alpha = a), style = Stroke(width.dp.toPx()))
                }
                drawPath(horizon, Color(0xFF0B121A).copy(alpha = 0.40f), style = Stroke(4.6.dp.toPx(), cap = StrokeCap.Round))
                if (rainActive) {
                    fun surfaceY(x: Float): Float = curveYAt(line, x)
                    val rainCurve = SkyCurve(
                        FloatArray(hours.size) { pts[it].x }, FloatArray(hours.size) { rainAmountForCode(hours[it].weatherCode) },
                        0.75f * (if (pts.size > 1) (pts.last().x - pts.first().x) / (pts.size - 1) else 30.dp.toPx())
                    )
                    drawRainRipples(fill, rainCurve, ::surfaceY, line.first().x, line.last().x, fillBottom, clock.value)
                }
            } else if (skyImages != null) {
                val rainCurve = SkyCurve(
                    FloatArray(hours.size) { pts[it].x }, FloatArray(hours.size) { rainAmountForCode(hours[it].weatherCode) },
                    0.75f * (if (pts.size > 1) (pts.last().x - pts.first().x) / (pts.size - 1) else 30.dp.toPx())
                )
                drawWater(skyImages, rainCurve.takeIf { rainActive }, fill, line.first().x, line.last().x, pts.minOf { it.y } - 2.dp.toPx(), fillBottom)
                if (bgKind != null && selectedIndex in pts.indices) clipPath(fill) {
                    // La vraie eau, vue en coupe, dans la mer du graphique.
                    graphImages?.let { drawCover(it.water, line.first().x, pts.minOf { p -> p.y } - 2.dp.toPx(), line.last().x - line.first().x, fillBottom - pts.minOf { p -> p.y } + 2.dp.toPx(), 0.92f) }
                    drawSurfaceMarks(bgKind, line.first().x, line.last().x, pts.minOf { it.y }, bottom, 0.75f)
                    val p = pts[selectedIndex]
                    drawSideWave(p.x, bottom, (bottom - p.y) * 0.95f, bgKind, 0.9f)
                }
                if (rainActive) {
                    fun surfaceY(x: Float): Float {
                        for (i in 1 until line.size) if (x <= line[i].x) {
                            val a = line[i - 1]; val b = line[i]
                            return a.y + (b.y - a.y) * ((x - a.x) / (b.x - a.x).coerceAtLeast(1e-3f)).coerceIn(0f, 1f)
                        }
                        return line.last().y
                    }
                    drawRainRipples(fill, rainCurve, ::surfaceY, line.first().x, line.last().x, fillBottom, clock.value)
                }
            }
            for (i in 1 until line.size) {
                val p = line[i - 1]; val c = line[i]; val mx = (p.x + c.x) / 2f
                val seg = Path().apply { moveTo(p.x, p.y); cubicTo(mx, p.y, mx, c.y, c.x, c.y) }
                val ri = (i - 2).coerceIn(0, (ratings.size - 1).coerceAtLeast(0))
                val rating = ratings.getOrElse(ri) { SlotRating(50, false) }
                drawPath(seg, color = conditionBand(rating).color(), style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
            }
            // L'heure qu'il est : un petit point discret, sans texte, qui glisse sur la courbe. Le toucher choisit l'heure comme ailleurs.
            // Heure choisie = heure actuelle : un seul point, celui de l'heure choisie.
            if (nowHour != null && hours.getOrNull(selectedIndex)?.rawTime?.hour != nowHour.toInt()) {
                val nx = xOf(nowHour)
                if (nx >= line.first().x && nx <= line.last().x) {
                    val c = Offset(nx, curveYAt(line, nx))
                    drawCircle(halo.copy(alpha = 0.85f), radius = 4.dp.toPx(), center = c)
                    drawCircle(nacre.copy(alpha = 0.75f), radius = 2.6.dp.toPx(), center = c)
                    // « Now » au-dessus du point, tant que l'heure en cours n'est pas l'heure choisie : une fois choisie, ce sont la
                    // taille et la période qui s'affichent à sa place. On l'omet s'il toucherait la taille de l'heure choisie.
                    val nowIdx = hours.indices.minByOrNull { kotlin.math.abs(hours[it].rawTime.hour - nowHour) }
                    val selX = pts.getOrNull(selectedIndex)?.x
                    val style = TextStyle(color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    val w = textMeasurer.measure(nowLabel, style).size.width
                    if (selectedIndex != nowIdx && (selX == null || kotlin.math.abs(selX - nx) > w / 2f + 14.dp.toPx())) {
                        val tx = (nx - w / 2f).coerceIn(2.dp.toPx(), size.width - w - 2.dp.toPx())
                        drawHaloTextAtBaseline(textMeasurer, nowLabel, style, weekTextHalo, tx, c.y - 8.dp.toPx())
                    }
                }
            }
        }

        // Graduations par-dessus la courbe, sur un fond léger (comme la vue semaine).
        // Même style que la taille et la période : blanc, gras, contour sombre, sans encart derrière.
        val axisLabelStyle = TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        gridValues.forEach { v ->
            drawHaloTextAtBaseline(textMeasurer, formatAxisHeight(v), axisLabelStyle, weekTextHalo, 4.dp.toPx(), yOf(v) - 3.dp.toPx())
        }

        // Marées : un triangle dans l'eau, en bas de la courbe, à l'heure de chaque marée (bleu en haut = pleine mer, vert en bas = basse mer).
        for (m in tideMarks) {
            val c = Offset(xOf(m.hour), bottom - 11.dp.toPx())
            drawCircle(Color(0xFF0B121A).copy(alpha = 0.45f), radius = 9.dp.toPx(), center = c)
            drawTideTriangle(c, m.high, 9.dp.toPx())
        }

        // Le petit point nacré, avec la taille au-dessus et la période en dessous (contour de la couleur du fond, pas d'encart).
        if (selectedIndex in pts.indices) {
            val p = pts[selectedIndex]
            val hourly = hours[selectedIndex]
            // Même tracé que la semaine (drawHaloTextAtBaseline) : l'ancien double dessin laissait seul le contour sombre.
            fun haloText(text: String, cx: Float, topY: Float, sp: Float, weight: FontWeight, color: Color, outline: Color) {
                val style = TextStyle(color = color, fontSize = sp.sp, fontWeight = weight)
                val layout = textMeasurer.measure(text, style)
                // Jamais sur les graduations de gauche (1,5 / 1 / 0,5) : le texte se décale à droite, le point reste visible.
                val x = (cx - layout.size.width / 2f).coerceIn(38.dp.toPx(), size.width - layout.size.width - 2.dp.toPx())
                drawHaloTextAtBaseline(textMeasurer, text, style, outline, x, topY + layout.firstBaseline)
            }
            // Même style que la vue semaine (heightTextPaint / periodTextPaint) : blanc avec contour sombre, dans les deux thèmes.
            // La taille est au-dessus de la courbe (sur le ciel), la période dessous (sur l'eau).
            // Simple : la taille et la période sont déjà en gros au-dessus ; écrites ici, elles passaient sous le vent de l'heure choisie.
            if (!SkyGraphSettings.simpleView) {
                haloText(formatDecimal(hourly.shownHeight, 1, ',') + " m", p.x, p.y - 26.dp.toPx(), 12f, FontWeight.Bold, Color.White, weekTextHalo)
                haloText("${hourly.wavePeriod.roundToInt()} s", p.x, p.y + 8.dp.toPx(), 11f, FontWeight.Bold, Color.White.copy(alpha = 0.92f), weekTextHalo)
            }
            if (SkyGraphSettings.simpleView) {
                // Le curseur : le point sur la courbe (il suit le doigt quand il glisse) et l'heure juste dessous ; plus de trait vertical.
                val line = ArrayList<Offset>(pts.size + 2).apply { add(Offset(minOf(leftEdge, pts.first().x), pts.first().y)); addAll(pts); add(Offset(maxOf(rightEdge, pts.last().x), pts.last().y)) }
                val cx = (cursorX ?: p.x).coerceIn(0f, size.width)
                val cy = if (cursorX != null) curveYAt(line, cx) else p.y
                drawCircle(Color.White, radius = 5.dp.toPx(), center = Offset(cx, cy))
                drawCircle(Color(0xFF0B121A), radius = 5.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
                val hl = hourly.rawTime.hour.toString() + ":00"
                val hs = TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                val hw = textMeasurer.measure(hl, hs).size.width
                drawHaloTextAtBaseline(textMeasurer, hl, hs, weekTextHalo, (cx - hw / 2f).coerceIn(30.dp.toPx(), size.width - hw - 4.dp.toPx()), cy + 22.dp.toPx())
            } else {
                drawCircle(nacre.copy(alpha = 0.9f), radius = 3.6.dp.toPx(), center = p)
                drawCircle(nacre.copy(alpha = 0.35f), radius = 6.dp.toPx(), center = p, style = Stroke(1.2.dp.toPx()))
            }
        }
    }
}

/**
 * Hauteur de la courbe de houle à la position [x] : même tracé que le chemin dessiné (une cubique à tangentes horizontales
 * entre deux points, dont l'abscisse suit 1,5t − 1,5t² + t³ et l'ordonnée 3t² − 2t³), pour que le point colle à la courbe.
 */
internal fun curveYAt(line: List<Offset>, x: Float): Float {
    for (i in 1 until line.size) {
        val p = line[i - 1]; val c = line[i]
        if (x > c.x) continue
        val dx = c.x - p.x
        if (dx < 1e-3f) return c.y
        val u = ((x - p.x) / dx).coerceIn(0f, 1f)
        var lo = 0f; var hi = 1f
        repeat(24) {
            val t = (lo + hi) / 2f
            if (1.5f * t - 1.5f * t * t + t * t * t < u) lo = t else hi = t
        }
        val t = (lo + hi) / 2f
        return p.y + (c.y - p.y) * (3f * t * t - 2f * t * t * t)
    }
    return line.last().y
}

/** Heure la plus proche d'une position horizontale : les points de la courbe vont de 0 à la largeur (n - 1 intervalles). */
internal fun hourIndexAt(x: Float, width: Float, count: Int): Int {
    if (count <= 1 || width <= 0f) return 0
    return (x / (width / (count - 1))).roundToInt().coerceIn(0, count - 1)
}

/**
 * Formate une hauteur de houle pour l'axe, a la francaise (virgule) et sans decimale
 * inutile sur les valeurs rondes : 0.5 -> "0,5", 1.0 -> "1", 1.5 -> "1,5".
 * Les paliers en quart de metre (0.25 / 0.75...) gardent 2 decimales pour rester
 * exacts : arrondir "%.1f" en HALF_UP afficherait a tort "0,3" pour 0.25.
 */
/**
 * Échelle fixe des hauteurs de houle (déroulé de la journée et semaine) : un mètre a toujours la même hauteur à l'écran, d'une
 * semaine à l'autre. Une houle de 2 m arrive à la part d'eau réglée ([SkyGraphSettings.waterFraction]). Au-delà de 2 m l'échelle
 * se resserre : de 2 à 6 m, moitié moins de hauteur par mètre ; au-delà de 6 m, un quart. Renvoie la position de [v] mètres
 * entre 0 (bas du graphique) et 1 (haut).
 */
internal fun swellAxisFraction(v: Double, fraction: Float = SkyGraphSettings.waterFraction): Float {
    val a = fraction / 2.0
    val f = when {
        v <= 2.0 -> a * v
        v <= 6.0 -> a * 2.0 + a * 0.5 * (v - 2.0)
        else -> a * 4.0 + a * 0.25 * (v - 6.0)
    }
    return f.coerceIn(0.0, 1.0).toFloat()
}

/** Début de la partie resserrée de l'échelle : les lignes au-dessus sont en pointillés. */
internal const val SWELL_AXIS_BREAK = 2.0

/**
 * Graduations de l'axe : tous les 0,5 m jusqu'à 2 m, tous les mètres jusqu'à 6 m, tous les 2 m au-delà. On s'arrête à la
 * première qui atteint [rawMax] : pas de « 2 » si la houle ne dépasse pas 1,5 m.
 */
internal fun swellAxisGrid(rawMax: Double): List<Double> {
    val all = ArrayList<Double>()
    var v = 0.5
    while (v <= 2.0 + 1e-9) { all.add(v); v += 0.5 }
    for (m in 3..6) all.add(m.toDouble())
    var w = 8.0
    while (w <= 14.0) { all.add(w); w += 2.0 }
    var i = 0
    while (i < all.size - 1 && all[i] < rawMax - 1e-9) i++
    return all.subList(0, i + 1).toList()
}

internal fun formatAxisHeight(value: Double): String {
    val hundredths = (value * 100).roundToLong()
    return when {
        hundredths % 100 == 0L -> (hundredths / 100).toString()
        hundredths % 50 == 0L -> formatDecimal(value, 1, decimalSeparator = ',')
        else -> formatDecimal(value, 2, decimalSeparator = ',')
    }
}


/**
 * Lever / coucher de soleil dessiné à la main : horizon, demi-soleil et flèche (vers le haut = lever, vers le bas =
 * coucher), centré sur [center] ; [u] est l'unité de dessin (1,2 dp donne une icône d'environ 17 dp de large).
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSunEvent(center: Offset, isSunrise: Boolean, color: Color, u: Float) {
    val stroke = Stroke(width = 1.1f * u, cap = StrokeCap.Round)
    val horizonY = center.y + 3f * u
    drawLine(color, Offset(center.x - 7f * u, horizonY), Offset(center.x + 7f * u, horizonY), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawArc(
        color = color, startAngle = 180f, sweepAngle = 180f, useCenter = false,
        topLeft = Offset(center.x - 4.5f * u, horizonY - 4.5f * u), size = Size(9f * u, 9f * u), style = stroke
    )
    val tip = center.y + (if (isSunrise) -8f else -1f) * u
    val tail = center.y + (if (isSunrise) -1f else -8f) * u
    drawLine(color, Offset(center.x, tail), Offset(center.x, tip), strokeWidth = stroke.width, cap = StrokeCap.Round)
    val back = if (isSunrise) 2.5f else -2.5f
    val head = Path().apply {
        moveTo(center.x - 2.5f * u, tip + back * u)
        lineTo(center.x, tip)
        lineTo(center.x + 2.5f * u, tip + back * u)
    }
    drawPath(head, color, style = stroke)
}

private val TIDE_HIGH_COLOR = Color(0xFF4E9FEA)
private val TIDE_LOW_COLOR = Color(0xFF2BBF9E)

/** Petit triangle de marée : vers le haut et bleu pour la pleine mer, vers le bas et vert pour la basse mer. */
private fun DrawScope.drawTideTriangle(center: Offset, high: Boolean, size: Float) {
    val r = size / 2f
    val path = Path().apply {
        if (high) {
            moveTo(center.x, center.y - r)
            lineTo(center.x + r, center.y + r * 0.8f)
            lineTo(center.x - r, center.y + r * 0.8f)
        } else {
            moveTo(center.x, center.y + r)
            lineTo(center.x + r, center.y - r * 0.8f)
            lineTo(center.x - r, center.y - r * 0.8f)
        }
        close()
    }
    drawPath(path, color = if (high) TIDE_HIGH_COLOR else TIDE_LOW_COLOR)
    drawPath(path, color = Color(0xB30B121A), style = Stroke(width = 0.8.dp.toPx(), join = StrokeJoin.Round))
}

/**
 * Sous la jauge : le coefficient (pastille aux couleurs du vent : jaune doré sous 55, orange jusqu'à 80, rouge au-delà),
 * puis les deux marées de la journée, chacune avec son triangle et son heure.
 */
@Composable
private fun TideLine(tides: List<MareeExtremum>, coef: Int?, onSurfaceColor: Color, others: List<MareeExtremum> = emptyList()) {
    if (others.isEmpty()) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (others.isNotEmpty()) {
            Text("hors soleil", fontSize = 10.sp, color = onSurfaceColor.copy(alpha = 0.55f), maxLines = 1)
            for (t in others) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(9.dp)) { drawTideTriangle(Offset(size.width / 2f, size.height / 2f), t.type == "PM", size.minDimension * 0.85f) }
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(t.time, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = onSurfaceColor.copy(alpha = 0.85f), maxLines = 1)
                }
            }
        }
    }
}

/** Écart moyen (en part de la hauteur) entre les modèles de vagues au-delà duquel on écrit « Modèles partagés ». */
internal const val MODELS_SPLIT_SPREAD = 0.4

/** Flemme / Normal / Motivé : trois états visibles d'un coup, on touche celui qu'on veut. [big] : la version de l'affichage Simple. */
@Composable
private fun MotivationRow(motivationLabel: String?, onMotivationSelect: (Int) -> Unit, onSurfaceColor: Color, big: Boolean, gearKey: String? = null) {
    val fs = if (big) 12.5.sp else 11.sp
    Row(modifier = Modifier.padding(top = if (big) 3.dp else 6.dp, start = if (big) 4.dp else 0.dp, end = if (big) 4.dp else 0.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (motivationLabel != null) {
        Text(tr("Motivation"), fontSize = fs, fontWeight = FontWeight.Bold, color = onSurfaceColor.copy(alpha = 0.55f))
        Spacer(modifier = Modifier.width(8.dp))
        Row(modifier = (if (big) Modifier.weight(1f) else Modifier).clip(RoundedCornerShape(50)).background(if (big) Color(0x880B1624) else onSurfaceColor.copy(alpha = 0.08f)).padding(2.dp)) {
            listOf(-1, 0, 1).forEach { m ->
                val on = ToleranceSettings.label(m) == motivationLabel
                Text(
                    ToleranceSettings.label(m), fontSize = fs, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    color = if (on) MaterialTheme.colorScheme.onPrimaryContainer else onSurfaceColor.copy(alpha = 0.7f),
                    modifier = (if (big) Modifier.weight(1f) else Modifier).clip(RoundedCornerShape(50))
                        .background(if (on) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable { onMotivationSelect(m) }.padding(horizontal = 10.dp, vertical = if (big) 2.dp else 3.dp)
                )
            }
        }
        } else Spacer(modifier = Modifier.weight(1f))
        // Simple : l'engrenage du graphique (taille, etc.) au bout de la ligne, pour ne pas gêner le gros titre.
        if (gearKey != null) { Spacer(modifier = Modifier.width(4.dp)); CardInfoButton(gearKey) }
    }
}

/**
 * En-tête de l'affichage Simple (maquette `simple-onglets.html`) : « 17 h · Challengeant » en gros ; la phrase avec, à droite,
 * la marée (flèche bleue si ça monte, verte si ça descend, coefficient, heure de la prochaine marée) ; trois gros chiffres :
 * Houle (kJ à côté du titre, taille et flèche, la secondaire en plus petit ; toucher donne les directions en clair), Période, Vent.
 */
@Composable
private fun SimpleHeader(
    hourly: HourlyUiModel, label: String, labelColor: Color, why: String, tideCurve: List<TideMark>, coef: Int?, approx: Boolean,
    windUnit: String, beachFacing: Int?, surferLevel: String, isDark: Boolean, onSurfaceColor: Color, band: ScoreBand = ScoreBand.GOOD,
    showMotivation: Boolean = false, onMotivationSelect: (Int) -> Unit = {}
) {
    // Couleurs « Sobre » (décision du 28 décembre) : la couleur de la note pour la phrase seulement, les chiffres en blanc,
    // le secondaire en gris léger.
    val ink = if (isDark) Color.White else Color(0xFF0E1A26)
    val sky = ink
    val violet = ink.copy(alpha = 0.62f)
    val mute = ink.copy(alpha = 0.62f)
    // Une ombre nette : sombre et serrée en thème sombre, un liseré clair en thème clair (l'ancienne ombre floue bavait).
    val shadow = if (isDark) androidx.compose.ui.graphics.Shadow(Color(0xD9000000), Offset(0f, 1f), 2.5f)
        else androidx.compose.ui.graphics.Shadow(Color(0xE6FFFFFF), Offset(0f, 0f), 3f)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        // 1re ligne : l'heure, et la météo de l'heure à droite (ciel et ressenti, nuages ou pluie, UV).
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // L'heure n'est plus ici : elle est écrite sous le point de la houle (maquette journee-curseur.html).
            if (showMotivation) MotivationButton(onMotivationSelect)
            Spacer(modifier = Modifier.weight(1f))
            WeatherIcon(SurfUnitsHelper.resolveRealWeatherEmoji(hourly), 17.dp)
            Spacer(modifier = Modifier.width(3.dp))
            Text("${hourly.feelsLike}°", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = ink, maxLines = 1, style = TextStyle(shadow = shadow))
            Spacer(modifier = Modifier.width(9.dp))
            val raining = hourly.precipitationMm >= 0.05
            CloudCoverIcon(14.dp, if (raining) Color(0xFF5AA9E6) else ink.copy(alpha = 0.75f))
            Spacer(modifier = Modifier.width(3.dp))
            Text(if (raining) formatDecimal(hourly.precipitationMm, 1).replace('.', ',') + " mm" else "${hourly.cloudCover} %",
                fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, style = TextStyle(shadow = shadow))
            Spacer(modifier = Modifier.width(9.dp))
            Text("UV ${hourly.uvIndex.roundToInt()}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, style = TextStyle(shadow = shadow))
            // L'engrenage du graphique au bout de la ligne (la ligne Motivation n'existe plus).
            Spacer(modifier = Modifier.width(4.dp)); CardInfoButton("day")
        }
        // 2e ligne : la phrase seule, dans la couleur de la note (plus de titre « Challengeant », la couleur dit la note).
        Text(simpleWhy(why, band), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = labelColor, maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, style = TextStyle(shadow = shadow))
        var dirOpen by remember { mutableStateOf(false) }
        fun m1(v: Double) = formatDecimal(v, 1).replace('.', ',')
        val hasSecondary = hourly.secondaryHeight >= 0.2 && hourly.secondaryPeriod > 0.0
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(IntrinsicSize.Min)) {
            // Houle
            Column(modifier = Modifier.weight(1f).clickable { dirOpen = !dirOpen }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(buildAnnotatedString {
                    append(tr(if (hourly.shoreHeight != null) "Au bord" else "Houle") + "  ")
                    withStyle(SpanStyle(color = mute)) { append("${hourly.energyKj} kJ") }
                }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = mute, maxLines = 1)
                // La flèche se pose en bas, au niveau de l'unité « m » (centrée, elle flottait plus haut que le « m »).
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(buildAnnotatedString {
                        append(m1(hourly.shownHeight))
                        withStyle(SpanStyle(fontSize = 14.sp)) { append(" m") }
                    }, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = sky, maxLines = 1)
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(modifier = Modifier.padding(bottom = 6.dp)) { NavArrow(sky, (hourly.waveDirection.toFloat() + 180f) % 360f, 15.dp) }
                }
                if (hourly.shoreHeight != null) Text(tr("Large") + " " + m1(hourly.waveHeight) + " m", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = mute, maxLines = 1)
                if (hasSecondary) Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(m1(hourly.secondaryHeight) + " m", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = violet, maxLines = 1)
                    Spacer(modifier = Modifier.width(3.dp))
                    NavArrow(violet, (hourly.secondaryDirection.toFloat() + 180f) % 360f, 12.dp)
                }
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(onSurfaceColor.copy(alpha = 0.12f)))
            // Période
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Période"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = mute, maxLines = 1)
                Text(buildAnnotatedString {
                    append("${hourly.wavePeriod.roundToInt()}")
                    withStyle(SpanStyle(fontSize = 14.sp)) { append(" s") }
                }, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = sky, maxLines = 1)
                if (hasSecondary) Text("${hourly.secondaryPeriod.roundToInt()} s", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = violet, maxLines = 1)
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(onSurfaceColor.copy(alpha = 0.12f)))
            // Vent : la direction en petit devant le chiffre, la rafale en petit après l'unité (retour du propriétaire).
            Column(modifier = Modifier.weight(1.4f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Vent"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = mute, maxLines = 1)
                val gust = hourly.windGustKmh.takeIf { it > hourly.windSpeedKmh }?.let { SurfUnitsHelper.formatWindValue(it, windUnit) }
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(fontSize = 12.sp, color = mute)) { append(SurfUnitsHelper.formatCardinalFr(hourly.windDirectionStr) + " ") }
                    append(SurfUnitsHelper.formatWindValue(windFeelKmh(hourly), windUnit))
                    withStyle(SpanStyle(fontSize = 14.sp)) { append(" " + SurfUnitsHelper.getWindUnitSymbol(windUnit)) }
                    if (gust != null) withStyle(SpanStyle(fontSize = 10.5.sp, color = mute)) { append(" raf. $gust") }
                }, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = sky, maxLines = 1, softWrap = false)
            }
        }
        if (dirOpen) {
            Text(buildAnnotatedString {
                withStyle(SpanStyle(color = sky)) { append(compassName(hourly.waveDirection.roundToInt()) + " " + hourly.waveDirection.roundToInt() + "°") }
                if (hasSecondary) {
                    withStyle(SpanStyle(color = mute)) { append(" / ") }
                    withStyle(SpanStyle(color = violet)) { append(compassName(hourly.secondaryDirection.roundToInt()) + " " + hourly.secondaryDirection.roundToInt() + "°") }
                }
                if (hourly.windWaveHeight >= 0.1) withStyle(SpanStyle(color = mute)) { append(" · " + tr("clapot").replaceFirstChar { it.uppercase() } + " " + m1(hourly.windWaveHeight) + " m") }
            }, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/** Simple : le ciel du graphique, dessiné derrière tout l'encart de la journée (le graphique donne la scène, l'encart la dessine). */
/** Simple : la phrase de la nuit qui vient (« Cette nuit… au lever… »), donnée par l'écran principal pour le jour d'aujourd'hui. */
internal object SimpleNow {
    var phrase by mutableStateOf<String?>(null)
    var date by mutableStateOf<LocalDate?>(null)
}

internal object SimpleDayBg {
    // La fonction n'est pas un état (elle change à chaque recomposition : c'était une boucle sans fin dans la 1005) ;
    // [version] ne change que quand le jour, l'heure choisie ou la taille changent.
    var scene: ((androidx.compose.ui.geometry.Size, Float, Float) -> SkyScene?)? = null
    var key: Any? = null
    val version = mutableStateOf(0)
    val cardTopY = mutableStateOf(0f)
    val cardLeftX = mutableStateOf(0f)
    val graphTopY = mutableStateOf(0f)
    val graphLeftX = mutableStateOf(0f)
    val graphBottomY = mutableStateOf(0f)
}

/**
 * Simple : le bouton Motivation (maquette jours-courbe.html, validée). Toujours écrit « Motivation », avec une jauge à 3 barres
 * qui montre le niveau (1 Flemme, 2 Normal, 3 Motivé). Un appui passe au niveau suivant : le bouton écrit le niveau une seconde,
 * puis revient à « Motivation ».
 */
@Composable
internal fun MotivationButton(onSelect: (Int) -> Unit, light: Boolean = false) {
    // [light] : sur l'encart clair de la vue Nouveau ; sinon la pastille sombre posée sur le ciel.
    val tones = sceneTones()
    val ink = if (light) tones.ink else Color.White
    val mode = ToleranceSettings.mode
    var flash by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(tick) { if (tick > 0) { kotlinx.coroutines.delay(1100); flash = null } }
    val level = when (mode) { -1 -> 1; 1 -> 3; else -> 2 }
    Row(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (light) tones.hollow else Color(0x880B1624))
            .border(1.dp, if (light) tones.border else Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
            .clickable {
                val next = when (mode) { -1 -> 0; 0 -> 1; else -> -1 }
                onSelect(next); flash = ToleranceSettings.label(next); tick++
            }.padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(tr(flash ?: "Motivation"), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = ink, maxLines = 1,
            modifier = Modifier.widthIn(min = 62.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            listOf(6, 9, 12).forEachIndexed { i, h ->
                Box(modifier = Modifier.width(4.dp).height(h.dp).clip(RoundedCornerShape(1.dp))
                    .background(if (i < level) (if (light) tones.blue else Color(0xFF7CC7F0)) else if (light) tones.border else Color.White.copy(alpha = 0.2f)))
            }
        }
    }
}

/** Simple, page Jour : la hauteur ajoutée au graphique pour que la journée remplisse l'écran jusqu'à la barre du bas. */
internal object DayFill {
    var extraDp by mutableStateOf(0f)
    var listBottomY by mutableStateOf(0f)
}
