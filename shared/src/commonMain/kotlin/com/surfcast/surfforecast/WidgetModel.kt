package com.surfcast.surfforecast

import androidx.compose.ui.graphics.toArgb
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.roundToInt

/** Une marée du widget : son instant, son horaire écrit et le coefficient de son jour. */
@Serializable
data class WidgetTide(val at: Long, val high: Boolean, val clock: String, val coef: Int? = null)

/**
 * Tout ce que le widget d'écran d'accueil écrit, calculé comme dans l'appli. Il est gardé sur le téléphone : le widget se
 * redessine sans réseau, et les marées passées sortent d'elles-mêmes.
 */
@Serializable
data class WidgetModel(
    val windColor: Int,
    /** L'angle de la flèche (degrés) : où va le vent, comme dans la bande. */
    val windAngle: Float,
    val windValue: String,
    val windUnit: String,
    val windDir: String,
    val windTrend: String? = null,
    val swell: String,
    val swellTrend: String? = null,
    val air: String,
    val tides: List<WidgetTide> = emptyList(),
    val updated: String
) {
    fun encode(): String = Json.encodeToString(serializer(), this)

    /** La prochaine marée après [now] (ms) et les deux qui la suivent. */
    fun nextTides(now: Long): List<WidgetTide> = tides.filter { it.at > now }.take(3)

    companion object {
        fun decode(text: String): WidgetModel? = runCatching { Json { ignoreUnknownKeys = true }.decodeFromString(serializer(), text) }.getOrNull()
    }
}

private enum class Way { UP, DOWN, SAME }

/** La tendance sur les trois prochaines heures, et dans les douze suivantes le premier moment où elle se voit vraiment. */
private fun trend(
    now: HourlyUiModel, forecast: List<HourlyUiModel>, index: Int, threshold: Double, value: (HourlyUiModel) -> Double
): Pair<Way, HourlyUiModel?> {
    val current = value(now)
    val ahead = (1..3).mapNotNull { forecast.getOrNull(index + it) }
    val diff = if (ahead.isEmpty()) 0.0 else ahead.map(value).average() - current
    val way = if (diff >= threshold) Way.UP else if (diff <= -threshold) Way.DOWN else Way.SAME
    val at = if (way == Way.SAME) null else (1..12).mapNotNull { forecast.getOrNull(index + it) }
        .firstOrNull { if (way == Way.UP) value(it) - current >= threshold else current - value(it) >= threshold }
    return way to at
}

private fun two(n: Int) = n.toString().padStart(2, '0')
private fun clockOf(t: LocalDateTime) = "${two(t.hour)}:${two(t.minute)}"

/** Le widget du spot [spotName] à l'heure [now] ; null sans prévision. */
fun widgetModel(
    store: KeyValueStore,
    spotName: String,
    forecast: List<HourlyUiModel>,
    tides: Map<LocalDate, DailyTideInfo>,
    now: LocalDateTime = nowLocalDateTime(),
    zone: TimeZone = TimeZone.currentSystemDefault()
): WidgetModel? {
    // La langue choisie dans l'appli, y compris quand le widget se met à jour appli fermée.
    I18n.language = store.getString("app_language_v2", null) ?: defaultAppLanguage()
    val windUnit = store.getString("wind_unit", "kmh") ?: "kmh"
    val level = store.getString("surfer_level", "intermediate") ?: "intermediate"
    val facingKey = "spot_facing_$spotName"
    val facing = if (store.contains(facingKey)) store.getInt(facingKey, 270) else SurfDatabase.findSpotByName(spotName)?.idealSwellDirection

    val today = forecast.filter { it.rawTime.date == now.date }
    val hour = today.minByOrNull { abs(it.rawTime.hour - now.hour) } ?: forecast.firstOrNull() ?: return null
    val index = forecast.indexOfFirst { it.rawTime == hour.rawTime }

    val unit = SurfUnitsHelper.getWindUnitSymbol(windUnit)
    val dirOf = { h: HourlyUiModel -> SurfUnitsHelper.formatCardinalFr(h.windDirectionStr) }
    val speedOf = { h: HourlyUiModel -> SurfUnitsHelper.formatWindValue(windFeelKmh(h), windUnit) }
    val dir = dirOf(hour)

    // Vent : il forcit, tombe ou vire ; vers quoi et à quelle heure.
    val (windWay, windAt) = trend(hour, forecast, index, 4.0) { windFeelKmh(it).toDouble() }
    val degrees = SurfUnitsHelper.cardinalToDegrees(hour.windDirectionStr)
    val turn = (1..12).mapNotNull { forecast.getOrNull(index + it) }.firstOrNull {
        val d = abs(SurfUnitsHelper.cardinalToDegrees(it.windDirectionStr) - degrees) % 360f
        minOf(d, 360f - d) >= 45f
    }?.takeIf { windFeelKmh(hour) >= 10 || windFeelKmh(it) >= 10 }
    val target = windAt ?: turn
    val verb = when { windWay == Way.UP -> tr("forcit"); windWay == Way.DOWN -> tr("tombe"); turn != null -> tr("vire"); else -> null }
    val windTrend = if (verb != null && target != null) "$verb · ${dirOf(target)} ${speedOf(target)} ${tr("à {0}", clockOf(target.rawTime))}" else verb

    // Houle : la hauteur qui change, à défaut la période.
    val metres = { h: Double -> formatDecimal(h, 1).replace('.', ',') }
    val (heightWay, heightAt) = trend(hour, forecast, index, 0.2) { it.shownHeight }
    val (periodWay, periodAt) = trend(hour, forecast, index, 1.5) { it.wavePeriod }
    val swellTrend = when {
        heightAt != null -> "${tr(if (heightWay == Way.UP) "monte" else "baisse")} · ${metres(heightAt.shownHeight)} m ${tr("à {0}", clockOf(heightAt.rawTime))}"
        periodAt != null && periodWay != Way.SAME -> "${tr(if (periodWay == Way.UP) "monte" else "baisse")} · ${periodAt.wavePeriod.roundToInt()} s ${tr("à {0}", clockOf(periodAt.rawTime))}"
        else -> null
    }

    // Les mêmes marées et le même coefficient que la bande de la vue Nouveau.
    val midnight = LocalDateTime(now.date, LocalTime(0, 0))
    val list = tideSeries(tides, now.date).map { mark ->
        val date = tideDay(now.date, mark)
        val minutes = (mark.hour * 60).roundToInt() % 1440
        val at = LocalDateTime(date, LocalTime(minutes / 60, minutes % 60))
        val info = tides[date]
        val approx = tides[midnight.date]?.let { it.estimated || it.abroad } == true
        WidgetTide(at.toInstant(zone).toEpochMilliseconds(), mark.high, (if (approx) "≈" else "") + clockOf(at), info?.coefficient?.takeIf { !info.abroad })
    }

    return WidgetModel(
        windColor = windFeelColor(hour, facing, level).toArgb(),
        windAngle = (degrees + 180f) % 360f,
        windValue = speedOf(hour), windUnit = unit, windDir = dir, windTrend = windTrend,
        swell = "${metres(hour.shownHeight)} m · ${hour.wavePeriod.roundToInt()} s",
        swellTrend = swellTrend,
        air = tr("Air {0}°", hour.temperature),
        tides = list,
        updated = clockOf(now)
    )
}
