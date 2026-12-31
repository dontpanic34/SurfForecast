package com.surfcast.surfforecast

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class SpotsNowTest {
    private fun spot(height: Double, score: Int, color: Color, wind: Int = 10) = SpotNow(height, wind, 290f, score, color, color)

    @Test fun lesFavorisSontResserresSansEnPerdre() {
        assertEquals(listOf("A", "B", "C", "D", null), compactFavorites(listOf("A", null, "B", "C", "D")))
        assertEquals(listOf(null, null, null, null, null), compactFavorites(List(5) { null }))
    }

    @Test fun deuxVaguesDesQueLEcartAtteintUnDemiMetre() {
        val waves = regionWaves(listOf(spot(2.0, 10, Color.Red), spot(1.5, 80, Color.Green)))
        assertEquals(listOf(1.5 to Color.Green, 2.0 to Color.Red), waves)
    }

    @Test fun uneSeuleVagueALaMoyenneSousUnDemiMetreCouleurDuMeilleurSpot() {
        val waves = regionWaves(listOf(spot(1.4, 20, Color.Red), spot(1.6, 80, Color.Green)))
        assertEquals(1, waves.size)
        assertEquals(1.5, waves[0].first, 1e-9)
        assertEquals(Color.Green, waves[0].second)
    }

    @Test fun leVentDUneRegionEstCeluiDuSpotDuMilieu() {
        val spots = listOf(spot(1.0, 0, Color.Red, 40), spot(1.0, 0, Color.Red, 10), spot(1.0, 0, Color.Red, 20))
        assertEquals(20, regionWind(spots)?.windKmh)
        assertEquals(null, regionWind(emptyList()))
    }

    @Test fun lesEtiquettesDeLaCarteNeSeChevauchentPas() {
        assertEquals(listOf(100f, 131f, 162f), spreadLabels(listOf(100f, 102f, 104f), 31f, 50f, 400f))
        // En bas de l'écran, elles remontent.
        assertEquals(listOf(338f, 369f, 400f), spreadLabels(listOf(390f, 395f, 399f), 31f, 50f, 400f))
    }

    @Test fun laProvenanceDuVentEnLettres() {
        assertEquals("WNW", compassOf(294f))
        assertEquals("N", compassOf(355f))
    }
}
