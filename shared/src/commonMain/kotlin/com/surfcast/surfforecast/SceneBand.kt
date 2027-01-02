package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * La bande sous l'image de la vue Nouveau (2D, 3D et Carte) : vent, houle, marée de l'heure choisie, en trois colonnes.
 * Toucher le vent change d'unité, toucher la houle ouvre le détail de chaque houle.
 */
@Composable
internal fun SceneBand(
    hourly: HourlyUiModel, windUnit: String, beachFacing: Int?, surferLevel: String,
    tides: List<TideMark>, coef: Int?, approxTide: Boolean, onSwell: () -> Unit
) {
    val t = sceneTones()
    val settings = LocalCardSettings.current
    val shape = RoundedCornerShape(14.dp)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        // La bande a trois colonnes fixes : le texte rétrécit avec l'écran et ne grandit que peu avec les réglages du téléphone.
        val fontScale = LocalDensity.current.fontScale
        val k = (maxWidth / 400.dp).coerceIn(0.84f, 1.05f) * min(fontScale, 1.15f) / fontScale
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(shape).background(t.card)
                .then(if (t.light) Modifier.border(1.dp, t.border, shape) else Modifier).padding(vertical = 5.dp)
        ) {
            val rule: @Composable () -> Unit = { Box(Modifier.width(1.dp).fillMaxHeight().background(if (t.light) t.border else Color(0xFF2B4655))) }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().hintAnchor(Reperes.VENT).clickable { settings?.onWindUnit?.invoke(nextWindUnit(windUnit)) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) { BandWind(hourly, windUnit, beachFacing, surferLevel, t, k) }
            rule()
            Column(modifier = Modifier.weight(1.5f).fillMaxHeight().clickable(onClick = onSwell), horizontalAlignment = Alignment.CenterHorizontally) { BandSwell(hourly, t, k) }
            rule()
            Column(modifier = Modifier.weight(1.14f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                BandTide(tides, hourly.rawTime.hour.toFloat(), coef, approxTide, t, k)
            }
        }
    }
}

@Composable
private fun BandText(
    text: String, size: Float, k: Float, color: Color, weight: FontWeight = FontWeight.Bold, line: Float = size * 1.2f, modifier: Modifier = Modifier, spacing: Float = 0f
) = Text(
    text, fontSize = (size * k).sp, lineHeight = (line * k).sp, fontWeight = weight, color = color, letterSpacing = spacing.sp,
    maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = modifier
)

@Composable
private fun Title(text: String, t: SceneTones, k: Float) = BandText(text.uppercase(), 10f, k, t.grey, FontWeight.ExtraBold, line = 13f, spacing = 1f)

/** La flèche du vent et de la houle : elle montre où ça va. */
@Composable
private fun BandArrow(size: Dp, color: Color, angle: Float) = Canvas(Modifier.size(size)) {
    val u = this.size.width / 24f
    val c = center
    rotate(angle - 90f, c) {
        drawPath(Path().apply {
            moveTo(c.x - 9f * u, c.y - 8f * u); lineTo(c.x + 11f * u, c.y); lineTo(c.x - 9f * u, c.y + 8f * u); lineTo(c.x - 4f * u, c.y); close()
        }, color)
    }
}

/** La dernière ligne des trois colonnes (rafales, large, marées suivantes) : même hauteur, sur la même ligne. */
@Composable
private fun BottomLine(k: Float, content: @Composable RowScope.() -> Unit) = Row(
    modifier = Modifier.padding(top = 2.dp).height((14 * k * LocalDensity.current.fontScale).dp),
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp), content = content
)

@Composable
private fun ColumnScope.BandWind(hourly: HourlyUiModel, windUnit: String, beachFacing: Int?, surferLevel: String, t: SceneTones, k: Float) {
    val dir = SurfUnitsHelper.formatCardinalFr(hourly.windDirectionStr)
    val feel = windFeelColor(hourly, beachFacing, surferLevel)
    val unit = SurfUnitsHelper.getWindUnitSymbol(windUnit)
    val value = SurfUnitsHelper.formatWindValue(windFeelKmh(hourly), windUnit)
    Title(tr("Vent"), t, k)
    // La valeur du vent au milieu de la hauteur libre, au-dessus des rafales.
    Spacer(Modifier.weight(1f))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        BandArrow((17 * k).dp, t.wind(feel), (SurfUnitsHelper.cardinalToDegrees(dir) + 180f) % 360f)
        BandText(value, if (value.length > 2) 20f else 23f, k, t.ink, FontWeight.ExtraBold, line = 22f)
        Column {
            BandText(unit, 10.5f, k, t.grey, line = 11f)
            BandText(dir, 10.5f, k, t.grey, line = 11f)
        }
    }
    Spacer(Modifier.weight(1f))
    BottomLine(k) {
        if (hourly.windGustKmh > hourly.windSpeedKmh) BandText(
            tr("rafales").replaceFirstChar { it.uppercase() } + " " + SurfUnitsHelper.formatWindValue(hourly.windGustKmh, windUnit) + " " + unit,
            11f, k, t.grey, line = 14f
        )
    }
}

@Composable
private fun ColumnScope.BandSwell(hourly: HourlyUiModel, t: SceneTones, k: Float) {
    val one = { v: Double -> formatDecimal(v, 1).replace('.', ',') }
    val shore = hourly.shoreHeight
    val dir = hourly.waveDirection
    Title(if (shore != null) tr("Au bord") else tr("Houle"), t, k)
    // « 1,8 m · 10 s » et l'énergie à côté, sur une ligne.
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        BandText((if (shore != null) hourly.approxMark() + one(shore) else one(hourly.waveHeight)) + " m · ${hourly.wavePeriod.roundToInt()} s", 17.5f, k, t.ink, FontWeight.ExtraBold, line = 22f)
        BandText("${hourly.energyKj} kJ", 10.5f, k, t.grey, line = 14f)
    }
    // La houle secondaire, seulement quand elle compte ; sa place reste, pour que la bande garde la même hauteur.
    val violet = if (t.light) Color(0xFF5B3FA8) else SECOND_SWELL
    Row(
        modifier = Modifier.height((20 * k * LocalDensity.current.fontScale).dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (secondSwellBothers(hourly.secondaryHeight, hourly.secondaryPeriod, hourly.secondaryDirection, hourly.waveHeight, hourly.waveDirection)) {
            val d = hourly.secondaryDirection
            BandText("${one(hourly.secondaryHeight)} m · ${hourly.secondaryPeriod.roundToInt()} s", 13f, k, violet, FontWeight.ExtraBold)
            BandArrow((11 * k).dp, violet, (d + 180f) % 360f)
            Column {
                BandText(rose16(d), 9.5f, k, violet, FontWeight.ExtraBold, line = 10f)
                BandText("${d.roundToInt()}°", 9.5f, k, violet, FontWeight.ExtraBold, line = 10f)
            }
        }
    }
    if (hourly.shoreDike) BandText(tr("Abri du port non compté"), 9.5f, k, t.grey, line = 11f)
    Spacer(Modifier.weight(1f))
    // En bas : la taille au large quand « Au bord » est connu, et d'où vient la houle.
    BottomLine(k) {
        if (shore != null) BandText(tr("Large") + " " + one(hourly.waveHeight) + " m", 11f, k, t.grey, line = 14f)
        BandArrow((10 * k).dp, t.ink, (dir + 180f) % 360f)
        BandText("${rose16(dir)} ${dir.roundToInt()}°", 11f, k, t.grey, line = 14f)
    }
}

/** Un chevron : vers le haut, la mer pleine ; vers le bas, la mer basse. */
@Composable
private fun Chevron(high: Boolean, color: Color, width: Dp) = Canvas(Modifier.size(width, width * 0.75f)) {
    val u = size.width / 12f
    val (ends, tip) = if (high) 7f to 2f else 2f to 7f
    val path = Path().apply { moveTo(1f * u, ends * u); lineTo(6f * u, tip * u); lineTo(11f * u, ends * u) }
    drawPath(path, color, style = Stroke(2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** La prochaine marée après [q] (heure décimale) et les deux qui la suivent ; au-delà des marées connues, une toutes les 6 h 12. */
internal fun nextTides(day: List<TideMark>, q: Float): List<TideMark> {
    if (day.isEmpty()) return emptyList()
    val l = day.sortedBy { it.hour }.toMutableList()
    while (l.count { it.hour > q } < 3) l += TideMark(l.last().hour + 6.21f, !l.last().high)
    return l.filter { it.hour > q }.take(3)
}

@Composable
private fun ColumnScope.BandTide(tides: List<TideMark>, q: Float, coef: Int?, approx: Boolean, t: SceneTones, k: Float) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Title(tr("Marée"), t, k)
        if (coef != null) BandText(
            "$coef", 10f, k, t.ink, FontWeight.ExtraBold, line = 12f,
            modifier = Modifier.clip(RoundedCornerShape(7.dp)).background(t.ink.copy(alpha = 0.12f)).padding(horizontal = 5.dp)
        )
    }
    val marks = nextTides(tides, q)
    val next = marks.firstOrNull() ?: return
    fun clock(m: TideMark): String {
        val min = (m.hour * 60).roundToInt() % 1440
        return (if (approx) "≈" else "") + "${(min / 60).toString().padStart(2, '0')}:${(min % 60).toString().padStart(2, '0')}"
    }
    val amber = if (t.light) Color(0xFF8A6200) else Color(0xFFFFD873)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Chevron(next.high, amber, (12 * k).dp)
        BandText(clock(next), 19f, k, amber, FontWeight.ExtraBold, line = 22f)
    }
    val left = max(0, ((next.hour - q) * 60).roundToInt())
    BandText(tr("dans {0}", if (left < 60) "$left min" else "${left / 60} h ${(left % 60).toString().padStart(2, '0')}"), 12f, k, t.ink, line = 14f)
    Spacer(Modifier.weight(1f))
    Row(modifier = Modifier.padding(top = 2.dp).height((14 * k * LocalDensity.current.fontScale).dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        for (m in marks.drop(1)) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Chevron(m.high, t.grey, (9 * k).dp)
            BandText(clock(m), 11.5f, k, t.grey, line = 13f)
        }
    }
}
