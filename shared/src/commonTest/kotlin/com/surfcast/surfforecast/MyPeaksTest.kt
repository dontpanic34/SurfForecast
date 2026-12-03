package com.surfcast.surfforecast

import kotlin.math.abs
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MyPeaksTest {
    @AfterTest
    fun clean() = MyPeaks.items.clear()

    /** Une « police » simple : chaque caractère fait 1, la place est de [n] caractères. */
    private fun label(name: String, n: Int) = shortSpotLabel(name) { it.length <= n }

    @Test
    fun nomEntierQuandIlTient() = assertEquals("Montalivet", label("Montalivet", 12))

    @Test
    fun sansArticlePuisMotsEntiers() {
        assertEquals("Océanides", label("Les Océanides", 10))
        assertEquals("Virage", label("Le virage de l'impasse", 12))     // « Virage de » ne finit pas sur « de »
        assertEquals("Virage de l'impasse", label("Le virage de l'impasse", 19))
    }

    @Test
    fun debutEtPointAuMoinsTroisLettres() {
        assertEquals("Montal.", label("Montalivet", 7))
        assertEquals("Mon.", label("Montalivet", 4))
        assertEquals("Mon.", label("Montalivet", 2))   // jamais moins de 3 lettres
    }

    @Test
    fun enregistrementAllerRetour() {
        val list = listOf(MyPeak("Le virage de l'impasse", 45.3255, -1.1615), MyPeak("CHM\tnord", 45.35, -1.16))
        val back = MyPeaks.decode(MyPeaks.encode(list))
        assertEquals(2, back.size)
        assertEquals("Le virage de l'impasse", back[0].name)
        assertEquals("CHM nord", back[1].name)   // la tabulation est retirée du nom
        assertEquals(45.3255, back[0].latitude)
    }

    @Test
    fun coefficientLuDansLeTableau() {
        // Point c0053 (45.3255, -1.1615), houle du 290°, 12 s : 0,90 pour 2,5 m et 0,89 pour 1 m dans coefficients.json.
        val i = MyPeaks.nearestPoint(45.3255, -1.1615, 0.3)!!
        assertTrue(abs(MyPeaks.coefficient(i, 290.0, 12.0, 2.5) - 0.90) < 0.006)
        assertTrue(abs(MyPeaks.coefficient(i, 290.0, 12.0, 1.0) - 0.89) < 0.006)
        // Entre deux tailles : interpolé.
        val mid = MyPeaks.coefficient(i, 290.0, 12.0, 1.75)
        assertTrue(mid in 0.885..0.905)
    }

    @Test
    fun picAuSudDeMontalivetPrendPlusDeHoule() {
        val info = MyPeaks.info(45.3255, -1.1615)
        assertEquals("Montalivet", info.reference.name)
        assertTrue(info.computed)
        val f = MyPeaks.factor(info, 290.0, 12.0, 2.5)
        assertTrue(f in 1.02..1.15, "rapport $f")
    }

    @Test
    fun horsZoneRapportUn() {
        val info = MyPeaks.info(47.80, -4.20)   // Bretagne : pas de calcul SWAN
        assertFalse(info.computed)
        assertEquals(1.0, MyPeaks.factor(info, 290.0, 12.0, 2.0))
    }

    @Test
    fun picVuCommeUnSpot() {
        MyPeaks.items.add(MyPeak("Mon pic test", 45.3255, -1.1615))
        val spot = SurfDatabase.findSpotByName("mon pic test")!!
        // La position envoyée aux services est celle du spot de référence, pas celle du pic.
        assertEquals(45.3800, spot.latitude)
        assertEquals(-1.1590, spot.longitude)
        val hours = listOf(HourlyUiModel(timeFormatted = "12:00", rawTime = kotlinx.datetime.LocalDateTime(2026, 12, 3, 12, 0),
            waveHeight = 2.0, wavePeriod = 12.0, waveDirection = 290f, energyKj = 0, windSpeedKmh = 10, windDirectionStr = "E",
            weatherCode = 0, temperature = 12))
        val adjusted = MyPeaks.adjust("Mon pic test", hours)
        assertTrue(adjusted[0].waveHeight > 2.0)
        assertEquals(calculateWaveEnergyReal(adjusted[0].waveHeight, 12.0), adjusted[0].energyKj)
        assertEquals(2.0, MyPeaks.adjust("Montalivet", hours)[0].waveHeight)
    }

    @Test
    fun formatDuRapport() = assertEquals("× 1,08", MyPeaks.formatFactor(1.081))
}
