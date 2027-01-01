package com.surfcast.surfforecast

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** Les favoris montrés en haut de la vue Nouveau (les suivants restent en mémoire). */
internal const val HEADER_FAVORITES = 3

/** Les conditions de maintenant : l'heure en cours aujourd'hui (la plus proche si elle manque) ; null sans prévision du jour. */
internal fun currentHourOf(hours: List<HourlyUiModel>, now: LocalDateTime): HourlyUiModel? =
    hours.filter { it.rawTime.date == now.date }.minByOrNull { kotlin.math.abs(it.rawTime.hour - now.hour) }

/** Ce qu'un favori montre sous son nom. */
data class HeaderConditions(val hour: HourlyUiModel, val rating: SlotRating, val facing: Int?, val level: String)

internal fun headerConditions(hours: List<HourlyUiModel>, facing: Int?, surferLevel: String, now: LocalDateTime): HeaderConditions? {
    val hour = currentHourOf(hours, now) ?: return null
    val byDate = hours.groupBy { it.rawTime.date }
    // La note garde la mémoire du vent, comme la bande des heures.
    val scoring = hoursWithWindMemory(now.date, byDate).firstOrNull { it.rawTime == hour.rawTime } ?: hour
    return HeaderConditions(hour, calculateSlotRating(scoring, facing, surferLevel, displayedWind = hour), facing, surferLevel)
}

/** La montée (en mètres) à partir de laquelle la houle remonte vraiment : en dessous, ce n'est que du bruit. */
private const val PEAK_RISE_M = 0.2

/**
 * Le pic de houle à venir : la plus grosse taille montrée, atteinte après une montée, dans les sept jours à partir de [now].
 * Null quand la houle ne fait plus que baisser ou reste au même niveau.
 */
internal fun swellPeak(hours: List<HourlyUiModel>, now: LocalDateTime): HourlyUiModel? {
    val last = now.date.toEpochDays() + 6
    val coming = hours.filter { (it.rawTime.date > now.date || it.rawTime.date == now.date && it.rawTime.hour >= now.hour) && it.rawTime.date.toEpochDays() <= last }
        .sortedBy { it.rawTime }
    var low = coming.firstOrNull()?.shownHeight ?: return null
    var best: HourlyUiModel? = null
    for (h in coming) {
        // La marge évite qu'une montée de 0,2 m tout juste soit perdue à l'arrondi.
        if (h.shownHeight - low >= PEAK_RISE_M - 1e-6 && h.shownHeight > (best?.shownHeight ?: 0.0)) best = h
        low = minOf(low, h.shownHeight)
    }
    return best
}

/** Quand tombe le pic : « dans 2 h » à moins de 3 h, sinon « auj. 19 h », « dem. 7 h », « ven. 19 h ». */
internal fun peakWhen(at: LocalDateTime, now: LocalDateTime): String {
    val days = (at.date.toEpochDays() - now.date.toEpochDays()).toInt()
    val ahead = days * 24 + at.hour - now.hour
    if (ahead < 3) return tr("dans {0} h", maxOf(1, ahead))
    val day = when (days) { 0 -> tr("auj."); 1 -> tr("dem."); else -> frenchShortDayName(at.date) }
    return "$day ${at.hour} h"
}
