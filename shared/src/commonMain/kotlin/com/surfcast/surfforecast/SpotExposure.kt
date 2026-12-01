package com.surfcast.surfforecast

/**
 * Taille de la houle propre à un spot (« houle du spot »). Les modèles de vagues travaillent sur des cases de 8 à 25 km : des spots
 * voisins (Capbreton, Hossegor, Seignosse) y reçoivent exactement les mêmes chiffres. Pour les spots abrités, on corrige la hauteur
 * selon la direction d'où vient la houle.
 *
 * Capbreton : la fosse de Capbreton (canyon sous-marin) dévie la houle, surtout celle de nord-ouest ; les plages au sud de
 * l'estacade reçoivent des vagues plus petites qu'à Hossegor. Valeurs de départ estimées (pas mesurées), à ajuster avec le
 * propriétaire : nord-ouest 35 % plus petit, ouest 20 %, sud-ouest 10 %.
 */
object SpotExposure {
    /** Part de la houle du large qui arrive au spot, par houle de nord-ouest (300° et plus), d'ouest (270°) et de sud-ouest (240° et moins). */
    class Shelter(val northWest: Double, val west: Double, val southWest: Double)

    private val capbreton = Shelter(northWest = 0.65, west = 0.80, southWest = 0.90)

    private val shelters: Map<String, Shelter> = mapOf(
        "Capbreton" to capbreton,
        "Le Prévent" to capbreton,
        "Santocha" to capbreton,
        "La Piste" to capbreton,
        "Les Océanides" to capbreton
    )

    fun shelterOf(spotName: String): Shelter? = shelters[spotName]

    /** Part de la houle qui arrive au spot pour une houle venant de [directionDeg] (1 = plage ouverte, pas de correction). */
    fun factor(spotName: String, directionDeg: Double): Double {
        val s = shelters[spotName] ?: return 1.0
        if (directionDeg.isNaN()) return s.west
        val d = ((directionDeg % 360) + 360) % 360
        return when {
            d >= 300.0 || d < 60.0 -> s.northWest
            d >= 270.0 -> s.west + (s.northWest - s.west) * (d - 270.0) / 30.0
            d >= 240.0 -> s.southWest + (s.west - s.southWest) * (d - 240.0) / 30.0
            else -> s.southWest
        }
    }

    /** Les heures de prévision ramenées à la taille du spot (houle, houle secondaire, mer du vent, valeurs de chaque modèle). */
    fun apply(spotName: String, hours: List<HourlyUiModel>): List<HourlyUiModel> {
        if (spotName !in shelters) return hours
        return hours.map { h ->
            val k = factor(spotName, h.waveDirection.toDouble())
            val kSec = factor(spotName, h.secondaryDirection.toDouble())
            val kWind = factor(spotName, h.windWaveDirection.toDouble())
            h.copy(
                waveHeight = h.waveHeight * k,
                // L'énergie suit le carré de la hauteur.
                energyKj = (h.energyKj * k * k).let { kotlin.math.floor(it + 0.5).toInt() },
                secondaryHeight = h.secondaryHeight * kSec,
                windWaveHeight = h.windWaveHeight * kWind,
                waveVoices = h.waveVoices.map { v -> v.copy(value = v.value * factor(spotName, v.direction.toDouble().takeUnless { it.isNaN() } ?: h.waveDirection.toDouble())) }
            )
        }
    }
}
