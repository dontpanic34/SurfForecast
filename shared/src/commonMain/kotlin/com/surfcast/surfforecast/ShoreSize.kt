package com.surfcast.surfforecast

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/** La mer au large telle que la calculent nos modèles : hauteur totale (m), période moyenne (s), direction (°). */
data class SeaState(val height: Double, val meanPeriod: Double, val direction: Float)

/**
 * La taille au bord, spot par spot (`docs/TAILLE_AU_BORD.md`, branche des documents) :
 * 1. au large, la moyenne des modèles de l'appli ;
 * 2. devant la plage (12 m de fond), la part de cette houle qui arrive au spot, apprise sur le modèle côtier WW3 de Météo-France et du Shom ;
 * 3. à la casse, Komar et Gaughan, sans compter deux fois la remontée déjà faite à 12 m, calé sur Montalivet.
 * Hors de France, seuls les spots vérifiés ont une part (`docs/TAILLE_AU_BORD_ETRANGER.md`) ; les autres gardent le large.
 * La note des sessions reste calculée sur la houle du large.
 */
object ShoreSize {
    internal class Part(val face: Int, val c: DoubleArray, val min: Double, val max: Double, val dike: Boolean)

    private val parts: Map<String, Part> by lazy {
        (SHORE_PARTS + SHORE_PARTS_ABROAD).associate { line ->
            val p = line.split("|")
            p[0] to Part(p[1].toInt(), p[2].split(";").map { it.toDouble() }.toDoubleArray(), p[3].toDouble(), p[4].toDouble(), p[5] == "1")
        }
    }

    private const val G = 9.81
    /** L'eau au point de calcul : 12 m sous les plus basses mers, plus une marée moyenne. */
    private const val DEPTH = 14.5

    internal fun partFor(spotName: String): Part? = parts[spotName]

    private fun share(p: Part, sea: SeaState): Double {
        val a = (sea.direction - p.face) * PI / 180.0
        val x = p.c[0] + p.c[1] * (cos(a) - 1) + p.c[2] * sin(a) +
            p.c[3] * ln(maxOf(sea.meanPeriod, 3.0) / 9.0) + p.c[4] * ln(maxOf(sea.height, 0.3) / 2.0)
        return exp(x).coerceIn(p.min, p.max)
    }

    /** De combien la houle de période [period] a déjà grandi (ou rapetissé) en arrivant sur [DEPTH] m d'eau. */
    internal fun shoaling(period: Double, depth: Double = DEPTH): Double {
        val w = 2 * PI / period
        var k = w * w / G / sqrt(tanh(w * w / G * depth))
        repeat(20) {
            val t = tanh(k * depth)
            k -= (G * k * t - w * w) / (G * t + G * k * depth * (1 - t * t))
        }
        val n = 0.5 * (1 + 4 * k * depth / (exp(2 * k * depth) - exp(-2 * k * depth)))
        return sqrt((G * period / (2 * PI)) / (2 * n * w / k))
    }

    /** La taille des séries au bord (m) ; null si le spot n'a pas de part sûre. [period] : la période affichée (de pic). */
    fun height(spotName: String, sea: SeaState, period: Double): Double? {
        val part = parts[spotName] ?: return null
        if (sea.height <= 0.0 || period <= 0.0) return null
        val t = period.coerceIn(3.0, 25.0)
        val h = sea.height * share(part, sea) / shoaling(t)
        return SHORE_BREAK_FACTOR * 0.39 * G.pow(0.2) * (t * h * h).pow(0.4)
    }

    fun apply(spotName: String, hours: List<HourlyUiModel>): List<HourlyUiModel> {
        val part = parts[spotName] ?: return hours
        return hours.map { h ->
            val sea = h.sea ?: return@map h
            h.copy(
                shoreHeight = height(spotName, sea, h.wavePeriod), shoreDike = part.dike,
                waveVoices = h.waveVoices.map { v -> v.copy(shore = v.sea?.let { height(spotName, it, v.period) }) }
            )
        }
    }

    /** Les annonces de chaque modèle (page des sources), ramenées au bord du spot. */
    fun apply(spotName: String, preview: ModelPreview): ModelPreview {
        if (spotName !in parts) return preview
        return preview.copy(waves = preview.waves.mapValues { (_, days) ->
            days.mapValues { (_, w) -> w.copy(shore = w.sea?.let { height(spotName, it, w.period) }) }
        })
    }

    /** À partir de J+4, la taille au bord est moins sûre : un « ≈ » le dit. */
    fun uncertainFrom(today: LocalDate): LocalDate = today.plus(4, DateTimeUnit.DAY)
}

/** La hauteur montrée : au bord quand on la connaît, sinon celle du large. */
val HourlyUiModel.shownHeight: Double get() = shoreHeight ?: waveHeight

/** « ≈ » devant une taille au bord lointaine, rien sinon. */
internal fun HourlyUiModel.approxMark(today: LocalDate = nowLocalDateTime().date): String =
    if (shoreHeight != null && rawTime.date >= ShoreSize.uncertainFrom(today)) "≈ " else ""
