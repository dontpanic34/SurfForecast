package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.datetime.LocalDate

/** La page « Modèles » demandée, de n'importe où (carte du jour, barre du bas, Réglages) ; dessinée par [MainScreen]. */
internal object ModelsOpen {
    var shown by mutableStateOf(false)
        private set
    var hour: HourlyUiModel? = null
        private set
    fun show(at: HourlyUiModel?) { hour = at; shown = true }
    fun close() { shown = false }
}

/** Une case de la grille : Surflog, un site, ou « Perso ». */
private enum class Choix { SURFLOG, SITE, PERSO }

private class Case(val kind: Choix, val site: ForecastSite?, val label: String)

private val CASES: List<Case> by lazy {
    listOf(Case(Choix.SURFLOG, null, SURFLOG)) +
        ForecastSite.entries.map {
            Case(Choix.SITE, it, when (it) { ForecastSite.SURF_FORECAST -> "S-Forecast"; ForecastSite.LACANAU_SURF_INFO -> "Lacanau SI"; else -> it.label })
        } +
        Case(Choix.PERSO, null, "Perso")
}

private const val PERSO_HOW = "Choisis un modèle de houle et un de vent : Météo-France, européen ou américain."

/** Les trois familles des colonnes : Météo-France, européen, américain. */
private enum class Famille { MF, ECMWF, GFS }

private fun famille(m: WaveModel) = when (m) {
    WaveModel.MFWAM -> Famille.MF
    WaveModel.ECMWF_WAM -> Famille.ECMWF
    else -> Famille.GFS
}

private fun famille(w: WindSource) = when (w) {
    WindSource.AROME, WindSource.ARPEGE -> Famille.MF
    WindSource.ECMWF_9KM -> Famille.ECMWF
    WindSource.GFS -> Famille.GFS
}

/** Une colonne : son titre, sa valeur (null : rien à cette heure), et si la prévision affichée s'en sert. */
private class Colonne(val famille: Famille, val titre: String, val valeur: String, val detail: String, val teinte: Color?, val pris: Boolean)

private fun un(v: Double) = formatDecimal(v, 1).replace('.', ',')

/**
 * La page « Modèles » (maquette finale) : le seul endroit où le modèle se choisit. En haut les sites et « Perso », dessous ce que
 * disent les modèles à l'heure choisie, puis la semaine et la journée au doigt. Tout tient sur l'écran, sans défiler.
 * [loading] : un choix vient d'être fait, la prévision se recharge.
 */
@Composable
internal fun ModelsPage(
    spotName: String,
    groupedByDate: Map<LocalDate, List<HourlyUiModel>>,
    dailySunInfo: Map<LocalDate, DailySunInfo>,
    windUnit: String,
    beachFacing: Int?,
    surferLevel: String,
    config: ForecastEngineConfig,
    onConfig: (ForecastEngineConfig) -> Unit,
    loading: Boolean,
    initialHour: HourlyUiModel?,
    onDismiss: () -> Unit
) {
    val today = nowLocalDateTime().date
    val dates = groupedByDate.keys.filter { it >= today }.sorted().take(7)
    if (dates.isEmpty()) return
    var date by remember { mutableStateOf(initialHour?.rawTime?.date?.takeIf { it in dates } ?: dates.first()) }
    var hourOfDay by remember { mutableStateOf(initialHour?.rawTime?.hour ?: nowLocalDateTime().hour) }
    val dayHours = (groupedByDate[date] ?: emptyList()).sortedBy { it.rawTime }
    val shown = dayHours.minByOrNull { kotlin.math.abs(it.rawTime.hour - hourOfDay) } ?: return
    // Le dernier « Perso » choisi, retrouvé quand on y revient.
    var perso by remember { mutableStateOf(config.perso ?: PersoModels()) }
    val choix = if (config.site != null) Choix.SITE else if (config.perso != null) Choix.PERSO else Choix.SURFLOG

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        SceneTheme {
            val t = sceneTones()
            Box(Modifier.fillMaxSize().background(t.page), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.fillMaxSize().widthIn(max = 460.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(Modifier.fillMaxWidth().height(28.dp)) {
                        Text(
                            tr("Modèles") + " · " + spotName, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = t.ink, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.align(Alignment.Center).padding(horizontal = 36.dp)
                        )
                        val close = tr("Fermer")
                        Box(
                            Modifier.align(Alignment.CenterEnd).size(28.dp).clip(RoundedCornerShape(50)).clickable(onClick = onDismiss)
                                .semantics { contentDescription = close },
                            contentAlignment = Alignment.Center
                        ) { Text("✕", fontSize = 18.sp, color = t.grey) }
                    }
                    CASES.chunked(5).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { c ->
                                val on = c.kind == choix && c.site == config.site
                                val shape = RoundedCornerShape(11.dp)
                                Column(
                                    Modifier.weight(1f).clip(shape).background(if (on) (if (t.light) t.hollow else Color(0xFF0F6B7D)) else t.card)
                                        .border(1.5.dp, if (on) t.blue else t.border, shape)
                                        .clickable {
                                            val next = when (c.kind) {
                                                Choix.SURFLOG -> ForecastEngineConfig()
                                                Choix.SITE -> ForecastEngineConfig(site = c.site)
                                                Choix.PERSO -> ForecastEngineConfig(perso = perso)
                                            }
                                            if (next != config) onConfig(next)
                                        }.padding(top = 4.dp, bottom = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (c.kind == Choix.PERSO) Box(Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(t.hollow), contentAlignment = Alignment.Center) {
                                        Text("+", fontSize = 19.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = t.ink)
                                    } else LogoSite(c.site)
                                    Text(c.label, fontSize = 9.5.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = t.ink, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(2.dp)) {
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), color = t.blue, trackColor = t.page)
                    }
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 39.dp).carte(t).padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val nom = config.site?.label ?: if (choix == Choix.PERSO) "Perso" else SURFLOG
                        val phrase = tr(config.site?.how ?: if (choix == Choix.PERSO) PERSO_HOW else SURFLOG_HOW)
                        Text(
                            buildAnnotatedString {
                                withStyle(SpanStyle(color = t.blue, fontWeight = FontWeight.ExtraBold)) { append(nom) }
                                append(" · $phrase")
                            },
                            fontSize = 11.5.sp, lineHeight = 14.5.sp, color = t.grey, maxLines = 3, overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(Modifier.alpha(if (loading) .45f else 1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Houle(shown, config) { f ->
                            perso = perso.copy(wave = when (f) { Famille.MF -> WaveModel.MFWAM; Famille.ECMWF -> WaveModel.ECMWF_WAM; Famille.GFS -> WaveModel.GFS_WAVE })
                            onConfig(ForecastEngineConfig(perso = perso))
                        }
                        Vent(shown, config, windUnit, beachFacing, surferLevel) { f ->
                            perso = perso.copy(wind = when (f) { Famille.MF -> PersoWind.METEO_FRANCE; Famille.ECMWF -> PersoWind.ECMWF; Famille.GFS -> PersoWind.GFS })
                            onConfig(ForecastEngineConfig(perso = perso))
                        }
                    }
                    Semaine(dates, groupedByDate, dailySunInfo, date, Modifier.weight(.45f)) { date = it }
                    Journee(
                        dates, date, dayHours, shown, dailySunInfo[date], windUnit, beachFacing, surferLevel, Modifier.weight(.55f),
                        onDate = { date = it }, onHour = { hourOfDay = it }
                    )
                }
            }
        }
    }
}

private fun Modifier.carte(t: SceneTones): Modifier {
    val shape = RoundedCornerShape(14.dp)
    return clip(shape).background(t.card).border(1.dp, t.border, shape)
}

@Composable
private fun Houle(hour: HourlyUiModel, config: ForecastEngineConfig, onPick: (Famille) -> Unit) {
    val t = sceneTones()
    val own = config.ownWaves?.map { famille(it) }?.distinct()
    val large = config.ownWaves?.any { it == WaveModel.GFS_WAVE_25 || it == WaveModel.GEFS_WAVE } == true
    val colonnes = Famille.entries.map { f ->
        val pris = own?.contains(f) ?: true
        val voice = hour.waveVoices.firstOrNull { it.label == when (f) { Famille.MF -> "MF-WAM"; Famille.ECMWF -> "ECMWF"; Famille.GFS -> "GFS" } }
        // Un seul modèle choisi : la colonne montre exactement ce que la page du spot affiche.
        val seul = pris && own?.size == 1
        val h = if (seul) hour.shownHeight else voice?.shown
        val p = if (seul) hour.wavePeriod else voice?.period
        Colonne(
            f, when (f) { Famille.MF -> "Météo-France"; Famille.ECMWF -> "ECMWF"; Famille.GFS -> if (large) "GFS 25 km" else "GFS 16 km" },
            h?.let { un(it) + " m" } ?: "—", p?.takeIf { it > 0.0 }?.let { "${it.roundToInt()} s" }.orEmpty(), null, pris
        )
    }
    Carte(tr("Houle"), colonnes, config.perso != null, onPick) {
        Text(un(hour.shownHeight) + " m", fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold, color = t.ink, maxLines = 1)
        Text("${hour.wavePeriod.roundToInt()} s", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = t.grey, maxLines = 1, modifier = Modifier.padding(start = 7.dp, bottom = 3.dp))
    }
}

@Composable
private fun Vent(hour: HourlyUiModel, config: ForecastEngineConfig, windUnit: String, beachFacing: Int?, surferLevel: String, onPick: (Famille) -> Unit) {
    val t = sceneTones()
    val unit = SurfUnitsHelper.getWindUnitSymbol(windUnit)
    val own = config.ownWinds?.map { famille(it) }?.distinct()
    fun dirDe(d: Float) = if (d.isNaN()) hour.windDirectionStr else getCardinalDirection(d.toDouble())
    fun teinte(speed: Int, dir: String) = t.wind(windFeelColor(hour.copy(windSpeedKmh = speed, windGustKmh = speed, windDirectionStr = dir), beachFacing, surferLevel))
    fun fr(dir: String) = SurfUnitsHelper.formatCardinalFr(dir)
    val colonnes = Famille.entries.map { f ->
        val pris = own?.contains(f) ?: true
        val labels = when (f) { Famille.MF -> listOf("AROME HD", "AROME", "ARPEGE"); Famille.ECMWF -> listOf("ECMWF"); Famille.GFS -> listOf("GFS") }
        val voices = hour.windVoiceList.filter { it.label in labels }
        val merged = windConsensus(voices.map { WindVoiceIn(it.label, it.value, if (it.direction.isNaN()) 0.0 else it.direction.toDouble(), it.value) })
        val seul = pris && own?.size == 1
        val speed = if (seul) hour.windSpeedKmh else merged?.speed?.roundToInt()
        val dir = if (seul) hour.windDirectionStr else merged?.let { dirDe(it.dir.toFloat()) }
        Colonne(
            f, when (f) { Famille.MF -> "Météo-France"; Famille.ECMWF -> if (own?.size == 1 && pris) "ECMWF 9 km" else "ECMWF"; Famille.GFS -> "GFS 13 km" },
            speed?.let { SurfUnitsHelper.formatWindValue(it, windUnit) } ?: "—",
            if (dir != null) "$unit ${fr(dir)}" else "", if (speed != null && dir != null) teinte(speed, dir) else null, pris
        )
    }
    Carte(tr("Vent"), colonnes, config.perso != null, onPick) {
        Text(
            // Le même chiffre que sur l'accueil : le ressenti, rafales comprises ; les colonnes donnent le vent de chaque modèle.
            SurfUnitsHelper.formatWindValue(windFeelKmh(hour), windUnit), fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold,
            color = t.wind(windFeelColor(hour, beachFacing, surferLevel)), maxLines = 1
        )
        Text(
            "$unit ${fr(hour.windDirectionStr)} · " + tr("Rafales") + " " + SurfUnitsHelper.formatWindValue(hour.windGustKmh, windUnit),
            fontSize = 11.sp, fontWeight = FontWeight.Bold, color = t.grey, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 7.dp, bottom = 3.dp)
        )
    }
}

/** Un encart : le titre et la valeur affichée, puis une colonne par famille de modèles. [choisir] : « Perso », on touche une colonne. */
@Composable
private fun Carte(titre: String, colonnes: List<Colonne>, choisir: Boolean, onPick: (Famille) -> Unit, tete: @Composable () -> Unit) {
    val t = sceneTones()
    Column(Modifier.fillMaxWidth().carte(t).padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp)) {
        Row(Modifier.padding(horizontal = 3.dp), verticalAlignment = Alignment.Bottom) {
            Text(titre, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = t.grey, maxLines = 1, modifier = Modifier.width(46.dp).padding(bottom = 3.dp))
            tete()
        }
        Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            colonnes.forEach { c ->
                val shape = RoundedCornerShape(9.dp)
                val on = choisir && c.pris
                Column(
                    Modifier.weight(1f).alpha(if (c.pris || choisir) 1f else .38f).clip(shape).background(if (on) (if (t.light) t.card else Color(0xFF0F6B7D)) else t.hollow)
                        .border(if (on) 1.5.dp else 1.dp, if (on) t.blue else t.border, shape)
                        .then(if (choisir) Modifier.clickable { onPick(c.famille) } else Modifier)
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(c.titre, fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, color = t.grey, maxLines = 1, softWrap = false)
                    Text(c.valeur, fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.ExtraBold, color = c.teinte ?: t.ink, maxLines = 1, softWrap = false)
                    Text(c.detail.ifEmpty { " " }, fontSize = 9.5.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = t.grey, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

/** La courbe de la semaine (la plus grosse houle de jour), puis les jours. */
@Composable
private fun Semaine(
    dates: List<LocalDate>, groupedByDate: Map<LocalDate, List<HourlyUiModel>>, dailySunInfo: Map<LocalDate, DailySunInfo>,
    selected: LocalDate, modifier: Modifier, onDate: (LocalDate) -> Unit
) {
    val t = sceneTones()
    val today = nowLocalDateTime().date
    val peaks = dates.map { d -> daylightHoursFor(d, groupedByDate, dailySunInfo).maxOfOrNull { it.shownHeight } ?: 0.0 }
    val on = dates.indexOf(selected)
    val measurer = rememberTextMeasurer()
    val base = androidx.compose.material3.LocalTextStyle.current
    val pick by rememberUpdatedState(onDate)
    Column(modifier.fillMaxWidth().carte(t).padding(horizontal = 3.dp, vertical = 2.dp)) {
        Canvas(Modifier.fillMaxWidth().weight(1f).pointerInput(dates) {
            awaitEachGesture { val d = awaitFirstDown(); pick(dates[(d.position.x / size.width * dates.size).toInt().coerceIn(0, dates.lastIndex)]) }
        }) {
            courbe(peaks, on, 1, measurer, base.merge(TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold)), t)
        }
        Row(Modifier.fillMaxWidth()) {
            dates.forEachIndexed { i, d ->
                val sel = i == on
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(if (sel) t.blue else Color.Transparent).clickable { onDate(d) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val ink = if (sel) (if (t.light) Color.White else Color(0xFF06141D)) else t.grey
                    Text(if (d == today) tr("Auj.") else frenchShortDayName(d), fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
                    Text(d.day.toString(), fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.ExtraBold, color = if (sel) ink else t.ink, maxLines = 1)
                }
            }
        }
    }
}

/** Une courbe en colonnes égales : un chiffre toutes les [every] colonnes et sur la colonne [on]. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.courbe(
    values: List<Double>, on: Int, every: Int, measurer: androidx.compose.ui.text.TextMeasurer, style: TextStyle, t: SceneTones
) {
    if (values.isEmpty()) return
    val step = size.width / values.size
    val hi = values.max(); val lo = values.min()
    val top = 17.dp.toPx(); val bottom = 4.dp.toPx()
    val pts = values.mapIndexed { i, v ->
        Offset(step * (i + .5f), (top + (size.height - top - bottom) * (1 - ((v - lo) / max(hi - lo, .3)))).toFloat())
    }
    val line = Path().apply { moveTo(pts[0].x, pts[0].y); for (p in pts.drop(1)) lineTo(p.x, p.y) }
    val fill = Path().apply { addPath(line); lineTo(pts.last().x, size.height); lineTo(pts.first().x, size.height); close() }
    drawPath(fill, t.curve.copy(alpha = .14f))
    drawPath(line, t.curve, style = Stroke(2.dp.toPx()))
    if (every > 1 && on in pts.indices) drawLine(t.ink, Offset(pts[on].x, 0f), Offset(pts[on].x, size.height), 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())))
    pts.forEachIndexed { i, p ->
        if (i != on && (i % every != 0 || (every > 1 && kotlin.math.abs(i - on) < every / 2f + 1))) return@forEachIndexed
        drawCircle(if (i == on) t.ink else t.curve, (if (i == on) 4 else 2).dp.toPx(), p)
        val text = measurer.measure(un(values[i]), style.copy(color = if (i == on) t.ink else t.grey), maxLines = 1, softWrap = false)
        val x = (p.x - text.size.width / 2f).coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f))
        val y = (p.y - text.size.height - 4.dp.toPx()).coerceAtLeast(0f)
        if (every > 1 && i == on) drawRoundRect(t.card, Offset(x - 3.dp.toPx(), y), Size(text.size.width + 6.dp.toPx(), text.size.height.toFloat()), CornerRadius(6.dp.toPx()))
        drawText(text, topLeft = Offset(x, y))
    }
}

/** La journée : le vent toutes les trois heures, la houle au doigt, le jour et la nuit, les heures. */
@Composable
private fun Journee(
    dates: List<LocalDate>, date: LocalDate, hours: List<HourlyUiModel>, shown: HourlyUiModel, sun: DailySunInfo?,
    windUnit: String, beachFacing: Int?, surferLevel: String, modifier: Modifier, onDate: (LocalDate) -> Unit, onHour: (Int) -> Unit
) {
    val t = sceneTones()
    val today = nowLocalDateTime().date
    val i = dates.indexOf(date)
    val rise = sun?.let { it.sunrise.hour + it.sunrise.minute / 60f } ?: 7f
    val set = sun?.let { it.sunset.hour + it.sunset.minute / 60f } ?: 20f
    val measurer = rememberTextMeasurer()
    val base = androidx.compose.material3.LocalTextStyle.current
    val pick by rememberUpdatedState(onHour)
    Column(modifier.fillMaxWidth().carte(t).padding(horizontal = 3.dp, vertical = 2.dp)) {
        Row(Modifier.fillMaxWidth().height(22.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            @Composable fun fleche(text: String, label: String, to: Int) {
                val can = to in dates.indices
                Box(
                    Modifier.width(44.dp).height(22.dp).clip(RoundedCornerShape(8.dp)).then(if (can) Modifier.clickable { onDate(dates[to]) } else Modifier)
                        .semantics { contentDescription = label },
                    contentAlignment = Alignment.Center
                ) { Text(text, fontSize = 18.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = if (can) t.ink else t.grey.copy(alpha = .4f)) }
            }
            fleche("‹", tr("Jour précédent"), i - 1)
            Text(
                (if (date == today) tr("Auj.") else frenchShortDayName(date)) + " ${date.day} · ${shown.rawTime.hour} h", fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold, color = t.ink, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 120.dp), maxLines = 1
            )
            fleche("›", tr("Jour suivant"), i + 1)
        }
        Row(Modifier.fillMaxWidth()) {
            (0..21 step 3).forEach { h ->
                val at = hours.firstOrNull { it.rawTime.hour == h }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (at != null) {
                        val color = t.wind(windFeelColor(at, beachFacing, surferLevel))
                        val angle = (SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(at.windDirectionStr)) + 180f) % 360f
                        Canvas(Modifier.size(10.dp)) {
                            val u = size.width / 24f
                            rotate(angle) {
                                drawPath(Path().apply { moveTo(12f * u, 1f * u); lineTo(21f * u, 22f * u); lineTo(12f * u, 17f * u); lineTo(3f * u, 22f * u); close() }, color)
                            }
                        }
                        Text(SurfUnitsHelper.formatWindValue(windFeelKmh(at), windUnit), fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = t.grey, maxLines = 1)
                    }
                }
            }
        }
        // La courbe sur 24 cases : le doigt posé ou glissé choisit l'heure, comme sur l'accueil.
        val heights = (0..23).map { h -> hours.minByOrNull { kotlin.math.abs(it.rawTime.hour - h) }?.shownHeight ?: 0.0 }
        Canvas(Modifier.fillMaxWidth().weight(1f).pointerInput(date) {
            awaitEachGesture {
                val down = awaitFirstDown()
                fun at(x: Float) = pick(floor(x / size.width * 24f).toInt().coerceIn(0, 23))
                at(down.position.x); down.consume()
                while (true) {
                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    at(change.position.x); change.consume()
                }
            }
        }) {
            courbe(heights, shown.rawTime.hour, 3, measurer, base.merge(TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold)), t)
        }
        Canvas(Modifier.fillMaxWidth().height(22.dp)) {
            val cell = size.width / 24f
            for (h in 0..23) {
                val color = if (h == shown.rawTime.hour) t.ink else if (h + .5f in rise..set) Color(0xFFD9A84A) else t.hollow
                drawRoundRect(color, Offset(cell * h + 1.dp.toPx(), 1.dp.toPx()), Size(cell - 1.5.dp.toPx(), 7.dp.toPx()), CornerRadius(2.dp.toPx()))
            }
            fun hm(h: Float): String { val m = (h * 60).roundToInt(); return "${m / 60} h " + (m % 60).toString().padStart(2, '0') }
            val sunStyle = base.merge(TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (t.light) Color(0xFF8A5A00) else Color(0xFFFFC95E)))
            val style = base.merge(TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = t.grey))
            val used = mutableListOf<ClosedFloatingPointRange<Float>>()
            // Le lever et le coucher d'abord ; une heure ronde qui les toucherait ne s'écrit pas.
            for ((label, h, st) in listOf(
                Triple(hm(rise), rise, sunStyle), Triple(hm(set), set, sunStyle),
                Triple("0 h", .5f, style), Triple("6 h", 6.5f, style), Triple("12 h", 12.5f, style), Triple("15 h", 15.5f, style), Triple("21 h", 21.5f, style)
            )) {
                val text = measurer.measure(label, st, maxLines = 1, softWrap = false)
                val x = (h * cell - text.size.width / 2f).coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f))
                val range = x..(x + text.size.width + 3.dp.toPx())
                if (used.any { it.start < range.endInclusive && range.start < it.endInclusive }) continue
                used += range
                drawText(text, topLeft = Offset(x, 9.dp.toPx()))
            }
        }
    }
}
