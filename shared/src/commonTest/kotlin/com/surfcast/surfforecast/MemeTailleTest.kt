package com.surfcast.surfforecast

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Le même spot à la même heure doit donner le même chiffre sur tous les écrans. */
class MemeTailleTest {

    private val today = LocalDate(2026, 1, 1)
    // Des heures avant et après 36 h : le poids de GFS Wave change.
    private val times = listOf("2026-01-01T10:00", "2026-01-01T14:00", "2026-01-02T18:00", "2026-01-04T10:00")

    private class Model(val total: Double, val mean: Double, val swell: Double, val peak: Double, val direction: Double)

    private val models = mapOf(
        "meteofrance_wave" to Model(1.8, 9.0, 1.5, 12.0, 280.0),
        "ecmwf_wam" to Model(2.1, 10.0, 1.9, 13.0, 290.0),
        "ncep_gfswave016" to Model(1.4, 11.0, 1.2, 14.0, 300.0)
    )

    private fun column(v: Double) = times.joinToString(",", "[", "]") { v.toString() }
    private val timeColumn = times.joinToString(",", "[", "]") { "\"$it\"" }

    private fun variables(m: Model, suffix: String) = listOf(
        "wave_height" to m.total, "wave_period" to m.mean, "wave_direction" to m.direction,
        "swell_wave_height" to m.swell, "swell_wave_direction" to m.direction, "swell_wave_peak_period" to m.peak
    ).joinToString(",") { "\"${it.first}$suffix\":${column(it.second)}" }

    private val weather = """{"hourly":{"time":$timeColumn,"temperature_2m":${column(14.0)},"weather_code":${column(1.0)},
        "wind_speed_10m":${column(8.0)},"wind_direction_10m":${column(90.0)},"cloudcover":${column(20.0)}},
        "daily":{"time":["2026-01-01"],"sunrise":["2026-01-01T08:40"],"sunset":["2026-01-01T17:25"]}}"""

    private val engine = MockEngine { request ->
        val asked = request.url.parameters["models"].orEmpty().split(",")
        val body = if (request.url.host != "marine-api.open-meteo.com") weather
        else {
            val known = asked.filter { it in models }
            val hourly = known.joinToString(",") { variables(models.getValue(it), if (asked.size > 1) "_$it" else "") }
            """{"hourly":{"time":$timeColumn${if (hourly.isEmpty()) "" else ",$hourly"}}}"""
        }
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }

    private val repository = SurfRepository(HttpClient(engine))

    private suspend fun main(spot: String) = ShoreSize.apply(spot, repository.getHybridForecast(45.0, -1.0, ForecastEngineConfig(), today).hourly)
    private suspend fun scan(spot: String, config: ForecastEngineConfig = ForecastEngineConfig()) =
        ShoreSize.apply(spot, repository.fetchRegionScan(listOf(45.0 to -1.0), today = today, config = config).single()!!)

    @Test
    fun listsMapAndWhereToSurfShowTheMainScreensNumber() = runTest {
        val screen = main("Montalivet")
        val list = scan("Montalivet")
        assertEquals(screen.map { it.rawTime }, list.map { it.rawTime })
        screen.zip(list).forEach { (a, b) ->
            assertNotNull(a.shoreHeight)
            assertEquals(a.waveHeight, b.waveHeight, 1e-9)
            assertEquals(a.wavePeriod, b.wavePeriod, 1e-9)
            assertEquals(a.shownHeight, b.shownHeight, 1e-9)
        }
        val now = LocalDateTime(2026, 1, 1, 14, 0)
        val spotPage = spotNowFrom(list, now, 270, "intermediate")!!
        assertEquals(screen[1].shownHeight, spotPage.heightM, 1e-9)
        assertFalse(spotPage.offshore)
    }

    @Test
    fun manualModelChoiceIsFollowedByTheLists() = runTest {
        val config = ForecastEngineConfig(consensus = false)
        val screen = ShoreSize.apply("Montalivet", repository.getHybridForecast(45.0, -1.0, config, today).hourly)
        val list = scan("Montalivet", config)
        screen.zip(list).forEach { (a, b) -> assertEquals(a.shownHeight, b.shownHeight, 1e-9) }
    }

    @Test
    fun aSpotWithoutShareKeepsTheOffshoreSwellAndSaysSo() = runTest {
        val hours = scan("Le Verdon")
        assertNull(hours.first().shoreHeight)
        assertEquals(hours.first().waveHeight, hours.first().shownHeight)
        assertEquals(main("Le Verdon").first().shownHeight, hours.first().shownHeight, 1e-9)
        val spot = spotNowFrom(hours, LocalDateTime(2026, 1, 1, 10, 0), 270, "intermediate")!!
        assertTrue(spot.offshore)
        // Une tuile de région ne mélange jamais les deux mesures.
        val shore = spot.copy(heightM = 0.9, offshore = false)
        assertEquals(listOf(shore), regionPool(listOf(spot, shore)))
        assertEquals(listOf(spot), regionPool(listOf(spot)))
        // Un seul spot au bord parmi dix (Somo en Cantabrie) ne résume pas la région.
        assertEquals(List(9) { spot }, regionPool(List(9) { spot } + shore))
    }

    @Test
    fun eachModelIsShownAtTheShoreToo() = runTest {
        val hour = main("Montalivet").first()
        assertTrue(hour.waveVoices.size >= 2)
        assertTrue(hour.waveVoices.all { it.shore != null && it.shown == it.shore })
    }

    @Test
    fun anOldLogbookSessionStaysReadableAndANewOneKeepsBoth() {
        val old = kotlinx.serialization.json.Json.decodeFromString(
            ConditionSnapshot.serializer(),
            """{"energyKj":120,"waveHeight":1.6,"wavePeriod":11.0,"waveDirection":285,"windSpeedKmh":9,"windDirection":90,"tideCoeff":70,"isNearHighTide":false}"""
        )
        assertNull(old.shoreHeight)
        assertEquals(1.6, old.shownHeight)
        val new = old.copy(shoreHeight = 1.2)
        assertEquals(1.2, new.shownHeight)
        assertEquals(1.6, new.waveHeight)
    }
}
