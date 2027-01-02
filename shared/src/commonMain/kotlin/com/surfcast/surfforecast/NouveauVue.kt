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


