package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.roundToInt

private val THUMB_W = 70.dp
private val THUMB_H = 54.dp

/** Une région : sa vignette satellite (la zone encadrée), son nom, ses vagues (mini à maxi) et son vent. */
@Composable
internal fun RegionLine(row: RegionRow, now: List<SpotNow>, windUnit: String, photos: MapPhotos, chosen: Boolean, onClick: () -> Unit) {
    val wind = regionWind(now)
    val waves = regionWaves(now)
    val offshore = regionPool(now).any { it.offshore }
    Row(
        modifier = Modifier.fillMaxWidth().background(if (chosen) Refonte.accent().copy(alpha = .14f) else Color.Transparent)
            .clickable(onClick = onClick).heightIn(min = 66.dp).padding(start = 7.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RegionThumb(row.spots, photos)
        WordName(tr(row.name), Modifier.weight(1f).padding(horizontal = 8.dp))
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(80.dp)) {
            if (waves.isNotEmpty()) {
                val text = waves.joinToString(" " + tr("à") + " ") { heightText(it.first) } + " m"
                Text(text, fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.accent(), maxLines = 1, softWrap = false)
                if (offshore) Text(tr("large"), fontSize = 10.sp, lineHeight = 12.sp, color = Refonte.grise(), maxLines = 1)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(44.dp)) {
            if (wind != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    WindArrow(wind.windFrom, wind.windColor, 11.dp)
                    Text(SurfUnitsHelper.formatWindValue(wind.windKmh, windUnit), fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                }
                Text(
                    SurfUnitsHelper.getWindUnitSymbol(windUnit) + " " + SurfUnitsHelper.formatCardinalFr(compassOf(wind.windFrom)),
                    fontSize = 9.5.sp, lineHeight = 12.sp, color = Refonte.grise(), maxLines = 1, softWrap = false
                )
            }
        }
        ChevronTrait(SettingsIcons.Chevron, Refonte.grise(), 14.dp)
    }
}

/** Le nom, coupé entre deux mots seulement : l'écriture rapetisse tant que le plus long mot ne tient pas sur la ligne. */
@Composable
private fun WordName(name: String, modifier: Modifier) {
    BoxWithConstraints(modifier = modifier) {
        val measurer = rememberTextMeasurer()
        val base = LocalTextStyle.current.merge(TextStyle(fontWeight = FontWeight.Bold))
        val width = constraints.maxWidth
        val words = name.split(' ', '-')
        val size = remember(name, width) {
            listOf(16f, 15f, 14f, 13f, 12f).firstOrNull { s ->
                words.all { measurer.measure("$it-", base.merge(TextStyle(fontSize = s.sp)), maxLines = 1, softWrap = false).size.width <= width }
            } ?: 11f
        }
        Text(name, style = base, fontSize = size.sp, lineHeight = (size + 3).sp, maxLines = 3)
    }
}

/** La terre vue du ciel autour des spots, et un cadre sur leur zone. */
@Composable
private fun RegionThumb(spots: List<SurfSpotItem>, photos: MapPhotos) {
    val xs = spots.map { mercatorX(it.longitude) }
    val ys = spots.map { mercatorY(it.latitude) }
    val cx = (xs.min() + xs.max()) / 2
    val cy = (ys.min() + ys.max()) / 2
    // Le cadre : la zone des spots, jamais un point. La vignette la montre avec de quoi la situer (au moins 8° de large).
    val boxW = max(xs.max() - xs.min(), 0.6 / 360)
    val boxH = max(ys.max() - ys.min(), 0.6 / 360)
    val ratio = (THUMB_H.value / THUMB_W.value).toDouble()
    val wide = maxOf(8.0 / 360, boxW * 1.5, boxH * 1.35 / ratio)
    val x0 = cx - wide / 2
    val y0 = cy - wide * ratio / 2
    val photo = photos.photoOver(x0, x0 + wide, y0, y0 + wide * ratio)
    Canvas(modifier = Modifier.size(THUMB_W, THUMB_H).clip(RoundedCornerShape(9.dp))) {
        drawRect(MAP_SEA)
        if (photo != null) {
            val img = photo.image
            val pxX = img.width / (photo.x1 - photo.x0)
            val pxY = img.height / (photo.y1 - photo.y0)
            drawImage(
                img,
                srcOffset = IntOffset(((x0 - photo.x0) * pxX).roundToInt(), ((y0 - photo.y0) * pxY).roundToInt()),
                srcSize = IntSize((wide * pxX).roundToInt(), (wide * ratio * pxY).roundToInt()),
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
            )
        }
        val k = size.width / wide
        val pad = 2.dp.toPx()
        drawRect(
            Color(0xFFFFD21F), Offset(((cx - boxW / 2 - x0) * k).toFloat() - pad, ((cy - boxH / 2 - y0) * k).toFloat() - pad),
            Size((boxW * k).toFloat() + 2 * pad, (boxH * k).toFloat() + 2 * pad), style = Stroke(1.6.dp.toPx())
        )
    }
}
