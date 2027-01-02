package com.surfcast.surfforecast

import kotlin.math.roundToInt

/** Les heures prévues qui recouvrent le créneau [startMin, endMin) (minutes depuis minuit). */
fun sessionWindowHours(allHours: List<HourlyUiModel>, startMin: Int, endMin: Int): List<HourlyUiModel> =
    allHours.filter { it.rawTime.hour * 60 < endMin && (it.rawTime.hour + 1) * 60 > startMin }

/** La note prévue moyenne (0-100) du créneau, -1 si toutes les heures sont « trop gros » ; null sans heure. */
fun windowForecastScore(hours: List<HourlyUiModel>, ratingOf: (HourlyUiModel) -> SlotRating): Int? {
    if (hours.isEmpty()) return null
    val ratings = hours.map(ratingOf)
    val normal = ratings.filter { !it.tooBig }
    return if (normal.isEmpty()) -1 else normal.map { it.score }.average().roundToInt()
}

private fun strengthOf(kmh: Int): String = when {
    kmh < 10 -> "léger"
    kmh < 18 -> "modéré"
    kmh < 26 -> "soutenu"
    else -> "fort"
}

/** Le mot du vent par rapport à la plage : Offshore, Onshore, Side-off, Side-on, Vent de travers. */
private fun categoryWord(cat: String): String = when (cat) {
    "side" -> "Vent de travers"
    else -> cat.replaceFirstChar { it.uppercase() }
}

/** Les conditions moyennes d'un créneau : la houle, le vent (mot et force) et la phase de marée. */
data class SessionWindow(val height: Double, val period: Int, val wind: String, val windStrength: String?, val tidePhase: String?)

fun sessionWindowSummary(hours: List<HourlyUiModel>, beachFacing: Int?, tidePhase: String?): SessionWindow? {
    if (hours.isEmpty()) return null
    val windKmh = hours.map { windFeelKmh(it) }.average().roundToInt()
    val cat = hours.groupingBy { windCategoryFor(it.windDirectionStr, beachFacing) }.eachCount().maxByOrNull { it.value }?.key
    val windy = cat != null && windKmh >= 4
    return SessionWindow(
        height = hours.map { it.shownHeight }.average(),
        period = hours.map { it.wavePeriod }.average().roundToInt(),
        wind = if (windy) tr(categoryWord(cat!!)) else tr("Pas de vent"),
        windStrength = if (windy) tr(strengthOf(windKmh)) else null,
        tidePhase = tidePhase
    )
}

/**
 * La phrase des conditions prévues sur le créneau : « 1,3 m à 10 s · Offshore léger · Montant » (moyennes sur les heures du
 * créneau). Null sans heure.
 */
fun sessionSentence(hours: List<HourlyUiModel>, beachFacing: Int?, tidePhase: String?): String? {
    val w = sessionWindowSummary(hours, beachFacing, tidePhase) ?: return null
    val wind = listOfNotNull(w.wind, w.windStrength).joinToString(" ")
    val tide = when (tidePhase) {
        "rising" -> tr("Montant")
        "falling" -> tr("Descendant")
        "high" -> tr("Marée haute")
        "low" -> tr("Marée basse")
        else -> null
    }
    val swell = formatDecimal(w.height, 1).replace('.', ',') + " m " + tr("à") + " ${w.period} s"
    return listOfNotNull(swell, wind, tide).joinToString(" · ")
}

/**
 * La prochaine marée après [minute] (depuis minuit) : haute ou non, et dans combien de minutes. Null si le jour n'en a plus,
 * ou si elle est à plus de 7 h : une marée manque alors dans la liste, on ne l'invente pas.
 */
fun nextTideAfter(tide: DailyTideInfo?, minute: Int): Pair<Boolean, Int>? =
    tide?.extrema.orEmpty().mapNotNull { e ->
        val t = runCatching { kotlinx.datetime.LocalTime.parse(e.time) }.getOrNull() ?: return@mapNotNull null
        (e.type == "PM") to (t.hour * 60 + t.minute - minute)
    }.filter { it.second in 0..420 }.minByOrNull { it.second }

/** « Montante » ou « Descendante » ; aux étales sans prochaine marée connue, « Haute » ou « Basse ». */
fun tideDirectionWord(phase: String?, nextHigh: Boolean?): String? = when {
    nextHigh == true -> "Montante"
    nextHigh == false -> "Descendante"
    phase == "rising" -> "Montante"
    phase == "falling" -> "Descendante"
    phase == "high" -> "Haute"
    phase == "low" -> "Basse"
    else -> null
}

/** « 2 h avant haute », « 30 min avant basse » ; null si la session ne le sait pas. */
fun tideDistanceLabel(nextHigh: Boolean?, minutes: Int?): String? {
    if (nextHigh == null || minutes == null) return null
    val delay = if (minutes < 53) "${((minutes + 2) / 5 * 5).coerceAtLeast(5)} min" else "${(minutes + 30) / 60} h"
    return tr(if (nextHigh) "{0} avant haute" else "{0} avant basse", delay)
}

/** Le moment de la marée d'une session : « low » (basse), « mid » (mi-marée) ou « high » (haute), par tiers du montant ou du descendant. */
fun tideMoment(phase: String?, nextHigh: Boolean?, minutes: Int?): String? {
    if (phase == "high" || phase == "low") return phase
    if (nextHigh != null && minutes != null) return when {
        minutes <= 124 -> if (nextHigh) "high" else "low"
        minutes >= 248 -> if (nextHigh) "low" else "high"
        else -> "mid"
    }
    return if (phase == "rising" || phase == "falling") "mid" else null
}
