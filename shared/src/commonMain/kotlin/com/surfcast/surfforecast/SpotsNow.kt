package com.surfcast.surfforecast

import androidx.compose.ui.graphics.Color
import kotlinx.datetime.LocalDateTime
import kotlin.math.abs

/** Combien de temps les conditions d'un spot de la page « Spots » sont gardées. */
internal const val SPOT_SCAN_MS = 30 * 60 * 1000L

/** Spots de la page « Spots » demandés à la fois. */
internal const val SPOT_SCAN_BATCH = 25

/**
 * Les conditions de l'heure en cours à un spot, pour la page « Spots » et la carte d'une région. [score] et [color] : le calcul
 * de la vue semaine (niveau du profil, houle, vent) ; [score] vaut -1 quand c'est trop gros.
 */
data class SpotNow(
    val heightM: Double,
    val windKmh: Int,
    /** D'où vient le vent, en degrés. */
    val windFrom: Float,
    val score: Int,
    val color: Color,
    val windColor: Color
)

internal fun spotNowFrom(hours: List<HourlyUiModel>, now: LocalDateTime, facing: Int?, level: String): SpotNow? {
    // Heure pleine la plus proche, comme partout dans l'appli.
    val target = now.date.toEpochDays().toInt() * 24 + now.hour + if (now.minute >= 30) 1 else 0
    val shown = hours.minByOrNull { abs(it.rawTime.date.toEpochDays().toInt() * 24 + it.rawTime.hour - target) } ?: return null
    val grouped = hours.groupBy { it.rawTime.date }
    val scoring = hoursWithWindMemory(shown.rawTime.date, grouped).firstOrNull { it.rawTime == shown.rawTime } ?: shown
    val rating = calculateSlotRating(scoring, facing, level, displayedWind = shown)
    return SpotNow(
        heightM = shown.waveHeight,
        windKmh = shown.windSpeedKmh,
        windFrom = SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(shown.windDirectionStr)),
        score = if (rating.tooBig) -1 else rating.score,
        color = conditionBand(rating).color(),
        windColor = windFeelColor(shown, facing, level)
    )
}

/** Resserre les favoris en tête de liste, dans le même ordre : la longueur ne change pas, rien n'est perdu. */
internal fun compactFavorites(saved: List<String?>): List<String?> {
    val names = saved.filterNotNull().distinct()
    return names + List(saved.size - names.size) { null }
}

/**
 * Les vagues d'une tuile de région : la plus petite et la plus grosse, chacune à la couleur de son spot ; si l'écart est
 * inférieur à 0,5 m, une seule vague à la moyenne, couleur du meilleur spot.
 */
internal fun regionWaves(spots: List<SpotNow>): List<Pair<Double, Color>> {
    if (spots.isEmpty()) return emptyList()
    val low = spots.minBy { it.heightM }
    val high = spots.maxBy { it.heightM }
    return if (high.heightM - low.heightM < 0.5) listOf(spots.map { it.heightM }.average() to spots.maxBy { it.score }.color)
    else listOf(low.heightM to low.color, high.heightM to high.color)
}

/** Le vent d'une région : celui du spot du milieu (ni le plus venté, ni le plus abrité). */
internal fun regionWind(spots: List<SpotNow>): SpotNow? = spots.sortedBy { it.windKmh }.getOrNull(spots.size / 2)

/** Taille du dessin d'une vague : trois tailles seulement (maquettes 04 et 07). */
internal fun waveSizeStep(heightM: Double): Int = when {
    heightM < 1.5 -> 0
    heightM < 2.8 -> 1
    else -> 2
}
