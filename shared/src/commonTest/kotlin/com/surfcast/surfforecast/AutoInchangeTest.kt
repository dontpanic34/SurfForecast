package com.surfcast.surfforecast

import kotlinx.coroutines.test.runTest
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Auto ne change aucun chiffre. Les valeurs figées ci-dessous ont été relevées sur le code d'avant le réglage « Modèle »
 * (commit 162055eb), avec ce même fichier de test. Si elles changent, c'est qu'Auto a changé : ne les refaire que si c'est voulu.
 * Le point de test (45, -1) est loin de tout spot corrigé : ces valeurs n'ont pas bougé avec le point de mer.
 */
class AutoInchangeTest {
    private fun n(v: Double?) = v?.let { (it * 1000).roundToInt().toString() } ?: "-"

    private fun line(h: HourlyUiModel) = listOf(
        h.rawTime.toString(), n(h.waveHeight), n(h.wavePeriod), n(h.waveDirection.toDouble()), n(h.sea?.height), n(h.sea?.meanPeriod), n(h.windWaveHeight),
        n(h.secondaryHeight), h.energyKj, h.windSpeedKmh, h.windGustKmh, h.windDirectionStr, h.windSource, h.temperature, n(h.modelSpread),
        n(h.periodMin), n(h.periodMax), h.windMinKmh, h.windMaxKmh, n(h.shoreHeight), h.waveVoices.size, h.windVoiceList.size
    ).joinToString(" ")

    /** Une somme de contrôle stable d'une plateforme à l'autre, sur toutes les heures. */
    private fun sum(hours: List<HourlyUiModel>) = hours.joinToString("\n", transform = ::line).fold(7L) { a, c -> (a * 31 + c.code) % 1_000_000_007L }

    private fun check(name: String, hours: List<HourlyUiModel>, expected: String) {
        val got = "${hours.size} ${sum(hours)}\n" + listOf(0, 40, 60, 110).filter { it < hours.size }.joinToString("\n") { line(hours[it]) }
        assertEquals(expected.trimIndent().trim(), got, name)
    }

    @Test
    fun theSpotPageKeepsEveryNumberAndEveryRequest() = runTest {
        val meteo = FauxOpenMeteo()
        check("page", ShoreSize.apply("Montalivet", meteo.page(ForecastEngineConfig())), PAGE)
        assertEquals(PAGE_REQUESTS.trimIndent().trim(), meteo.requests.sorted().joinToString("\n"))
    }

    @Test
    fun theListsKeepEveryNumberAndEveryRequest() = runTest {
        val meteo = FauxOpenMeteo()
        check("liste", ShoreSize.apply("Montalivet", meteo.list(ForecastEngineConfig())), LIST)
        check("liste courte", ShoreSize.apply("Montalivet", meteo.list(ForecastEngineConfig(), days = 2, allWinds = false)), SHORT_LIST)
        assertEquals(LIST_REQUESTS.trimIndent().trim(), meteo.requests.sorted().joinToString("\n"))
    }

    @Test
    fun modelsPickedByHandKeepEveryNumberToo() = runTest {
        val config = ForecastEngineConfig(WeatherModel.ARPEGE, WaveModel.GFS_WAVE, WeatherModel.GFS, WaveModel.ECMWF_WAM, consensus = false)
        check("à la main", ShoreSize.apply("Montalivet", FauxOpenMeteo().page(config)), MANUAL)
    }

    /**
     * Seul changement voulu dans Auto (accord du propriétaire, 1er janvier 2027) : aux spots de [SEA_POINTS], GFS Wave n'est plus lu
     * sur sa case de terre. Le résultat est celui qu'on aurait si la case était bonne, sur la page comme dans les listes.
     */
    @Test
    fun aCellOnLandNoLongerPullsAutoDown() = runTest {
        val spot = SurfDatabase.findSpotByName("Montalivet")!!
        val at = spot.latitude to spot.longitude
        for (config in listOf(ForecastEngineConfig(), ForecastEngineConfig(WeatherModel.ARPEGE, WaveModel.GFS_WAVE, WeatherModel.GFS, WaveModel.GFS_WAVE, consensus = false))) {
            val land = FauxOpenMeteo(landAt = mapOf("ncep_gfswave016" to at))
            val page = land.repository.getHybridForecast(at.first, at.second, config, land.today).hourly
            val pageRequests = land.requests.sorted()
            val sound = FauxOpenMeteo()
            val right = sound.repository.getHybridForecast(at.first, at.second, config, sound.today).hourly
            assertEquals(right.map(::line), page.map(::line))
            val list = land.repository.fetchRegionScan(listOf(at), today = land.today, config = config).single()!!
            page.zip(list).forEach { (a, b) -> assertEquals(a.waveHeight, b.waveHeight, 1e-9); assertEquals(a.wavePeriod, b.wavePeriod, 1e-9) }
            // La page ne fait pas une demande de plus.
            assertEquals(sound.requests.sorted(), pageRequests)
        }
    }

    private companion object {
        const val PAGE = """
            168 866772636
            2026-01-01T00:00 1745 11500 288500 1855 9100 330 320 790 35 54 SSE ECMWF+GFS+AROME HD+AROME+ARPEGE 20 219 11500 12500 29 44 1993 5 5
            2026-01-02T16:00 1897 11695 288735 2029 9238 330 320 966 43 64 SSE ECMWF+GFS+AROME HD+AROME+ARPEGE 20 220 11667 12667 37 52 2129 5 5
            2026-01-03T12:00 1983 11917 289914 2148 9174 0 320 1096 44 63 S ECMWF+GFS+ARPEGE 21 220 11750 12750 41 50 2224 5 3
            2026-01-05T14:00 2167 12125 289914 2356 9376 0 320 1355 48 66 S ECMWF+GFS 22 221 11958 12958 45 51 2380 4 2
        """
        const val PAGE_REQUESTS = """
            api.open-meteo.com ecmwf_ifs025 temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover,apparent_temperature,uv_index,precipitation 7
            api.open-meteo.com gfs_seamless wind_speed_10m,wind_direction_10m,wind_gusts_10m 7
            api.open-meteo.com meteofrance_arome_france temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover,apparent_temperature,uv_index,precipitation 2
            api.open-meteo.com meteofrance_arome_france_hd wind_speed_10m,wind_direction_10m,wind_gusts_10m 2
            api.open-meteo.com meteofrance_arpege_europe temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover,apparent_temperature,uv_index,precipitation 7
            api.open-meteo.com null uv_index 7
            marine-api.open-meteo.com dwd_ewam wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_direction,swell_wave_peak_period,wave_peak_period,wind_wave_height,wind_wave_direction,wind_wave_peak_period,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction 7
            marine-api.open-meteo.com dwd_gwam wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_direction,swell_wave_peak_period,wave_peak_period,wind_wave_height,wind_wave_direction,wind_wave_peak_period,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction 7
            marine-api.open-meteo.com ecmwf_wam wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_direction,swell_wave_peak_period,wave_peak_period,wind_wave_height,wind_wave_direction,wind_wave_peak_period,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction 7
            marine-api.open-meteo.com meteofrance_wave wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_direction,swell_wave_peak_period,wave_peak_period,wind_wave_height,wind_wave_direction,wind_wave_peak_period,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction 7
            marine-api.open-meteo.com ncep_gfswave016 wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_direction,swell_wave_peak_period,wave_peak_period,wind_wave_height,wind_wave_direction,wind_wave_peak_period,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction 7
            marine-api.open-meteo.com null sea_surface_temperature 7
        """
        const val LIST = """
            168 587941904
            2026-01-01T00:00 1745 11500 288500 1855 9100 330 320 790 35 54 SSE ECMWF+GFS+AROME HD+AROME+ARPEGE 12 0 0 0 0 0 1993 3 5
            2026-01-02T16:00 1897 11695 288735 2029 9238 330 320 966 43 64 SSE ECMWF+GFS+AROME HD+AROME+ARPEGE 12 0 0 0 0 0 2129 3 5
            2026-01-03T12:00 1983 11917 289914 2148 9174 0 320 1096 44 63 S ECMWF+GFS+ARPEGE 12 0 0 0 0 0 2224 3 3
            2026-01-05T14:00 2167 12125 289914 2356 9376 0 320 1355 48 66 S ECMWF+GFS 12 0 0 0 0 0 2380 3 2
        """
        const val SHORT_LIST = """
            48 248193809
            2026-01-01T00:00 1745 11500 288500 1855 9100 330 320 790 8 14 ENE Open-Meteo 12 0 0 0 0 0 1993 3 0
            2026-01-02T16:00 1897 11695 288735 2029 9238 330 320 966 16 24 ENE Open-Meteo 12 0 0 0 0 0 2129 3 0
        """
        const val LIST_REQUESTS = """
            api.open-meteo.com ecmwf_ifs025,gfs_seamless,meteofrance_arome_france_hd,meteofrance_arome_france,meteofrance_arpege_europe wind_speed_10m,wind_direction_10m,wind_gusts_10m 7
            api.open-meteo.com null temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover 2
            api.open-meteo.com null temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloudcover 7
            marine-api.open-meteo.com meteofrance_wave,ecmwf_wam,ncep_gfswave016 wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_peak_period,swell_wave_direction,wave_peak_period,wind_wave_height,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction 2
            marine-api.open-meteo.com meteofrance_wave,ecmwf_wam,ncep_gfswave016 wave_height,wave_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_peak_period,swell_wave_direction,wave_peak_period,wind_wave_height,wind_wave_period,secondary_swell_wave_height,secondary_swell_wave_period,secondary_swell_wave_direction 7
        """
        const val MANUAL = """
            168 179480738
            2026-01-01T00:00 1850 9700 297000 2110 8083 390 360 632 40 59 S ECMWF+GFS+AROME+ARPEGE 21 0 0 0 35 44 2117 0 4
            2026-01-02T16:00 1983 9867 297000 2277 8223 390 360 751 48 69 S ECMWF+GFS+AROME+ARPEGE 21 0 0 0 43 52 2242 0 4
            2026-01-03T12:00 2190 9950 288000 2190 9550 0 0 932 50 69 S ECMWF+GFS+ARPEGE 21 0 0 0 41 50 2176 0 3
            2026-01-05T14:00 2398 10158 288000 2398 9758 0 0 1164 51 70 SSO ECMWF+GFS 24 0 0 0 51 51 2330 0 2
        """
    }
}
