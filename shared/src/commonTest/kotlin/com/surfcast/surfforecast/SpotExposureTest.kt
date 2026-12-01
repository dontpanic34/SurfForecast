package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpotExposureTest {
    private fun near(e: Double, a: Double) = assertTrue(abs(e - a) < 1e-9, "attendu $e, obtenu $a")

    @Test
    fun capbretonIsSmallerByNorthWestSwell() {
        near(0.65, SpotExposure.factor("Capbreton", 310.0))
        near(0.80, SpotExposure.factor("Capbreton", 270.0))
        near(0.90, SpotExposure.factor("Capbreton", 230.0))
        near(0.725, SpotExposure.factor("Capbreton", 285.0))
        near(1.0, SpotExposure.factor("Hossegor", 310.0))
        near(1.0, SpotExposure.factor("La Gravière", 310.0))
        near(0.65, SpotExposure.factor("Santocha", 300.0))
    }

    @Test
    fun hoursAreScaledOnlyForShelteredSpots() {
        val h = HourlyUiModel(
            timeFormatted = "14:00", rawTime = LocalDateTime(2026, 12, 1, 14, 0), waveHeight = 2.0, wavePeriod = 12.0, waveDirection = 300f,
            secondaryHeight = 0.5, secondaryDirection = 240f, windWaveHeight = 0.4, windWaveDirection = 270f,
            waveVoices = listOf(ModelVoice("MF-WAM", 2.2, 12.0, 300f), ModelVoice("ECMWF", 1.8, 12.0)),
            energyKj = 1000, windSpeedKmh = 10, windDirectionStr = "E", weatherCode = 0, temperature = 12
        )
        val cap = SpotExposure.apply("Capbreton", listOf(h)).single()
        near(1.3, cap.waveHeight)
        near(0.45, cap.secondaryHeight)
        near(0.32, cap.windWaveHeight)
        assertEquals(423, cap.energyKj)
        near(2.2 * 0.65, cap.waveVoices[0].value)
        near(1.8 * 0.65, cap.waveVoices[1].value)
        assertEquals(h, SpotExposure.apply("Hossegor", listOf(h)).single())
    }

    @Test
    fun spotNamesStayUnique() {
        val names = SurfDatabase.getAllSpots().map { it.name }
        assertEquals(names.size, names.toSet().size)
        listOf("La Nord", "La Gravière", "Santocha", "La Piste", "Le Prévent", "Les Estagnots").forEach { assertTrue(it in names, it) }
    }
}
