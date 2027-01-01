package com.surfcast.surfforecast

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Montalivet, 1er janvier 2027 (MF-WAM) : la houle seule s'effondre quand la mer grossit. */
class OffshoreSeaTest {

    private val today = LocalDate(2027, 1, 1)
    private val times = """"time":["2027-01-01T06:00","2027-01-01T12:00","2027-01-01T18:00"]"""

    private val storm = """
        {"hourly":{$times,
        "wave_height":[3.44,4.76,5.06],"wave_period":[11.3,10.95,12.25],"wave_direction":[285,273,283],
        "swell_wave_height":[2.68,0.72,4.74],"swell_wave_period":[11.15,11.55,10.45],"swell_wave_direction":[295,309,287],
        "wind_wave_height":[1.88,4.66,0.28],"wind_wave_period":[7.5,10.45,5.45],"wind_wave_direction":[265,271,285],
        "secondary_swell_wave_height":[0.8,0.54,1.32],"secondary_swell_wave_period":[8.5,11.6,6.25],"secondary_swell_wave_direction":[290,300,285]}}
    """.trimIndent()

    // Clapot ordinaire : houle 1,0 m, mer totale 1,3 m à cause du vent.
    private val chop = """
        {"hourly":{$times,
        "wave_height":[1.3,1.3,1.3],"wave_period":[7.0,7.0,7.0],"wave_direction":[275,275,275],
        "swell_wave_height":[1.0,1.0,1.0],"swell_wave_period":[9.0,9.0,9.0],"swell_wave_direction":[290,290,290],
        "wind_wave_height":[0.83,0.83,0.83],"wind_wave_period":[3.8,3.8,3.8],"wind_wave_direction":[250,250,250],
        "secondary_swell_wave_height":[0.3,0.3,0.3],"secondary_swell_wave_period":[8.0,8.0,8.0],"secondary_swell_wave_direction":[280,280,280]}}
    """.trimIndent()

    // ECMWF : mer totale seulement.
    private val ecmwf = """
        {"hourly":{$times,"wave_height":[5.02,6.7,6.18],"wave_period":[10.65,10.45,11.45],"wave_peak_period":[13.4,12.35,13.45],"wave_direction":[284,274,283]}}
    """.trimIndent()

    // GFS Wave : pas de houle vue, donc 0 m, 0 s et 0° ; une houle secondaire à ne pas ajouter à la mer totale.
    private val gfs = """
        {"hourly":{$times,"wave_height":[2.1,2.3,1.98],"wave_period":[14.35,11.75,13.45],"wave_direction":[275,272,273],
        "swell_wave_height":[0,0,0],"swell_wave_period":[0,0,0],"swell_wave_direction":[0,0,0],
        "wind_wave_height":[2.1,2.3,1.98],"wind_wave_period":[14.35,11.75,13.45],"wind_wave_direction":[270,266,272],
        "secondary_swell_wave_height":[0.9,0.9,0.9],"secondary_swell_wave_period":[12,12,12],"secondary_swell_wave_direction":[280,280,280]}}
    """.trimIndent()

    private val weather = """
        {"hourly":{$times,"temperature_2m":[12,12,12],"weather_code":[3,3,3],"wind_speed_10m":[45,78,40],"wind_direction_10m":[270,270,290],
        "wind_gusts_10m":[70,110,60],"cloudcover":[90,90,90],"apparent_temperature":[8,8,8]},
        "daily":{"time":["2027-01-01"],"sunrise":["2027-01-01T08:40"],"sunset":["2027-01-01T17:25"]}}
    """.trimIndent()

    private fun repository(marine: (String?) -> String) = SurfRepository(HttpClient(MockEngine { request ->
        val models = request.url.parameters["models"]
        val body = when {
            request.url.host != "marine-api.open-meteo.com" -> weather
            // Plusieurs modèles dans une demande : Open-Meteo suffixe chaque variable. Ici seul MF-WAM a des données.
            models != null && "," in models -> marine(models).replace(Regex("\"((?:wave|swell|wind_wave|secondary_swell)_[a-z_]+)\":"), "\"$1_meteofrance_wave\":")
            else -> marine(models)
        }
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }))

    private fun rating(h: HourlyUiModel, level: String) = calculateSlotRating(h, 270, level, bandShift = 0)

    @Test
    fun shareIsFullInTheStormAndNullOnOrdinaryDays() {
        assertEquals(1.0, totalSeaShare(0.72, 4.76, 4.66, 10.45))
        assertEquals(0.0, totalSeaShare(4.74, 5.06, 0.28, 5.45))      // la houle est revenue
        assertEquals(0.0, totalSeaShare(1.0, 1.3, 0.83, 3.8))         // clapot ordinaire
        assertEquals(0.0, totalSeaShare(0.3, 1.95, 1.9, 9.0))         // rien sous 2 m de mer totale
        assertEquals(0.0, totalSeaShare(1.44, 2.86, 2.4, 5.45))       // mistral à Marseille : grosse mer, mais courte
        assertEquals(0.0, totalSeaShare(Double.NaN, 4.76, 4.66, 10.45))
        assertEquals(0.0, totalSeaShare(0.72, 4.76, 4.66, Double.NaN))
    }

    @Test
    fun blendKeepsHeightPeriodAndDirectionTogether() {
        val swell = OffshoreSwell(2.0, 14.0, 350f)
        val total = OffshoreSwell(4.0, 12.0, 10f)
        assertEquals(swell, blendWithTotalSea(swell, total, 0.0))
        assertEquals(total, blendWithTotalSea(swell, total, 1.0))
        val half = blendWithTotalSea(swell, total, 0.5)
        assertEquals(3.0, half.height, 1e-9)
        assertEquals(13.0, half.period, 1e-9)
        assertTrue(angularDifference(half.direction.toDouble(), 0.0) < 0.01, "direction ${half.direction}")
    }

    @Test
    fun stormShowsTheTotalSeaInTheForecast() = runTest {
        val hours = repository { storm }.getHybridForecast(45.38, -1.20, ForecastEngineConfig(consensus = false), today).hourly
        assertEquals(listOf(3.44, 4.76, 4.74), hours.map { it.waveHeight })
        assertEquals(273f, hours[1].waveDirection)
        assertEquals(287f, hours[2].waveDirection)
        assertEquals(0.0, hours[1].secondaryHeight)
        assertEquals(1.32, hours[2].secondaryHeight)
        assertEquals(4.66, hours[1].windWaveHeight)
    }

    @Test
    fun consensusAveragesTotalSeasAndIgnoresGfsSecondarySwell() = runTest {
        val hours = repository { model ->
            when (model) { "meteofrance_wave" -> storm; "ecmwf_wam" -> ecmwf; "ncep_gfswave016" -> gfs; else -> ecmwf }
        }.getHybridForecast(45.38, -1.20, ForecastEngineConfig(), today).hourly
        val noon = hours[1]
        assertEquals((4.76 + 6.7) / 2, noon.waveHeight, 1e-6)          // avant : (0,72 + 6,7) / 2 = 3,7 m
        assertEquals((10.95 * 1.2 + 12.35) / 2, noon.wavePeriod, 1e-6)
        assertEquals(273.5, noon.waveDirection.toDouble(), 0.1)
        assertEquals(0.0, noon.secondaryHeight)
        // La mer totale qui sert à la taille au bord ne bouge pas.
        assertEquals((4.76 + 6.7) / 2, noon.sea!!.height, 1e-6)
        // GFS Wave sans houle : la direction de la mer totale, pas le nord.
        assertEquals(272f, noon.waveVoices.first { it.label == "GFS" }.direction)
    }

    @Test
    fun ordinaryChopDoesNotChange() = runTest {
        val repo = repository { chop }
        val forecast = repo.getHybridForecast(45.38, -1.20, ForecastEngineConfig(consensus = false), today).hourly
        val past = repo.fetchPastDay(45.38, -1.20, today)!!.first
        for (h in forecast + past) {
            assertEquals(1.0, h.waveHeight)
            assertEquals(290f, h.waveDirection)
            assertEquals(0.3, h.secondaryHeight)
        }
        past.forEach { assertEquals(9.0 * 1.2, it.wavePeriod, 1e-9) }
    }

    @Test
    fun pastDayAndRegionScanFollowTheSameRule() = runTest {
        val repo = repository { storm }
        val past = repo.fetchPastDay(45.38, -1.20, today)!!.first
        val scan = repo.fetchRegionScan(listOf(45.38 to -1.20), today = today).single()!!
        for (hours in listOf(past, scan)) {
            assertEquals(listOf(3.44, 4.76, 4.74), hours.map { it.waveHeight })
            assertEquals(10.95 * 1.2, hours[1].wavePeriod, 1e-9)
            assertEquals(273f, hours[1].waveDirection)
            assertEquals(0.0, hours[1].secondaryHeight)
        }
    }

    @Test
    fun stormHourIsRatedAsABigDangerousSea() = runTest {
        val noon = repository { storm }.fetchPastDay(45.38, -1.20, today)!!.first[1]
        for (level in listOf("beginner", "intermediate", "confirmed")) {
            val r = rating(noon, level)
            assertEquals(0, r.score, level)
            assertEquals(ConditionKind.TOO_BIG, r.kind, level)
        }
        for (level in listOf("expert", NEUTRAL_LEVEL)) {
            val r = rating(noon, level)
            assertTrue(r.kind != ConditionKind.TOO_SMALL, "$level : ${r.kind}")
            assertTrue(r.score < 20, "$level : ${r.score}")
        }
    }
}
