package com.surfcast.surfforecast

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** La règle bretonne (MF-WAM seul jusqu'à J+3) sur de vraies réponses : la page du spot et les listes donnent le même chiffre. */
class BretagneTest {
    private val lat = 47.84
    private val lon = -4.35      // La Torche

    @Test
    fun aBretonSpotReadsMfwamOnThePageAndInTheLists() = runTest {
        val auto = FauxOpenMeteo()
        val page = auto.repository.getHybridForecast(lat, lon, ForecastEngineConfig(), auto.today).hourly
        val hand = FauxOpenMeteo()
        val mfwam = hand.repository.getHybridForecast(lat, lon, ForecastEngineConfig(shortTermWave = WaveModel.MFWAM, longTermWave = WaveModel.MFWAM, consensus = false), hand.today).hourly
        val near = page.zip(mfwam).take(96)
        near.forEach { (a, b) -> assertEquals(b.waveHeight, a.waveHeight, 1e-9, a.rawTime.toString()) }
        val lists = FauxOpenMeteo()
        val list = lists.repository.fetchRegionScan(listOf(lat to lon), today = lists.today, config = ForecastEngineConfig()).single()!!
        page.zip(list).forEach { (a, b) -> assertEquals(a.waveHeight, b.waveHeight, 1e-9, a.rawTime.toString()) }
    }
}
