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

/** Ressemblance (0-100) à partir de laquelle des conditions passées sont « proches » : la planche se propose. */
internal const val CLOSE_BOARD_THRESHOLD = 50.0

/** Au-delà de ce rapport d'énergie (deux fois plus petit ou plus gros), ce n'est plus la même mer, quel que soit le reste. */
private const val CLOSE_ENERGY_RATIO = 2.0

/** Une planche proposée, et la ressemblance (0-100) de sa meilleure session proche. */
data class CloseBoard(val name: String, val score: Double)

/**
 * Les planches (3 au plus, la plus proche d'abord) des sessions bien notées de [spotName] faites dans des conditions
 * proches de [hour]. [references] : les sessions bien notées. Vide sans session proche.
 */
internal fun closeBoards(
    hour: HourlyUiModel, spotName: String, references: List<SurfSessionWithRelations>, boards: List<QuiverBoard>,
    facing: Int?, tideCoeff: Int?
): List<CloseBoard> {
    val owned = boards.associateBy { it.id }
    val candidate = sessionVectorFromForecast(hour, facing, tideCoeff)
    return references.asSequence()
        .filter { it.microSpot.parentSpotName.equals(spotName, ignoreCase = true) && it.condition.hasConditions }
        .mapNotNull { session ->
            val energies = listOf(session.condition.energyKj.coerceAtLeast(1), hour.energyKj.coerceAtLeast(1))
            if (energies.max().toDouble() / energies.min() > CLOSE_ENERGY_RATIO) return@mapNotNull null
            val board = owned[session.session.quiverId]?.takeIf { it.model.isNotBlank() } ?: return@mapNotNull null
            board to matchScore(sessionVectorFromCondition(session.condition, facing), candidate)
        }
        .filter { it.second >= CLOSE_BOARD_THRESHOLD }
        .sortedByDescending { it.second }
        .distinctBy { it.first.id }
        .take(3)
        .map { CloseBoard(it.first.model, it.second) }
        .toList()
}
