package com.surfcast.surfforecast

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertTrue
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

    @Test fun une_tuile_ne_lit_que_quelques_spots_eloignes_les_uns_des_autres() {
        val spots = (0..9).map { SurfSpotItem("s$it", 44.0 + it * 0.1, -1.3, 270) }
        val sample = tileSample(spots)
        assertEquals(TILE_SAMPLE, sample.size)
        assertTrue("s0" in sample && "s9" in sample, "$sample")
        assertEquals(listOf("s0", "s1"), tileSample(spots.take(2)))
    }

    @Test fun les_spots_voisins_partagent_une_prevision() {
        val spots = listOf(SurfSpotItem("a", 43.660, -1.444), SurfSpotItem("b", 43.665, -1.444), SurfSpotItem("c", 43.720, -1.433))
        assertEquals(listOf(listOf("a", "b"), listOf("c")), shareScanPoints(spots).map { g -> g.map { it.name } })
    }

    @Test fun la_page_spots_reste_loin_de_la_limite_d_open_meteo() {
        // 600 appels par minute au plus : houle et vent pour chaque point des tuiles de France.
        val tiles = SurfDatabase.countries.first().regions.flatMap { it.subRegions }
        val sample = tiles.flatMap { tileSample(it.spots) }.map { SurfDatabase.findSpotByName(it)!! }
        assertTrue(shareScanPoints(sample).size * 2 < 200, "${shareScanPoints(sample).size}")
        tiles.forEach { assertTrue(shareScanPoints(it.spots).size * 2 < 100, it.name) }
    }
}
