package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NouveauVueTest {
    private fun hour(h: Int, height: Double = 1.5, day: Int = 1) = HourlyUiModel(
        timeFormatted = "$h h", rawTime = LocalDateTime(2027, 1, day, h, 0), waveHeight = height, wavePeriod = 12.0, waveDirection = 280f,
        energyKj = 400, windSpeedKmh = 10, windDirectionStr = "E", weatherCode = 0, temperature = 10
    )

    @Test
    fun lesFavorisMontrentLHeureEnCours() {
        val hours = (0..23).map { hour(it) }
        assertEquals(9, currentHourOf(hours, LocalDateTime(2027, 1, 1, 9, 40))?.rawTime?.hour)
        assertEquals(22, currentHourOf(hours, LocalDateTime(2027, 1, 1, 22, 0))?.rawTime?.hour)
        assertEquals(null, currentHourOf(hours, LocalDateTime(2027, 1, 2, 9, 0)))
    }

    private val nine = LocalDateTime(2027, 1, 1, 9, 0)

    @Test
    fun lePicEstLaPlusGrosseTailleApresUneMontee() {
        val hours = listOf(hour(9, 1.3), hour(19, 4.2, day = 4), hour(12, 2.0, day = 2), hour(12, 3.0, day = 6))
        assertEquals(4.2, swellPeak(hours, nine)?.shownHeight)
        // Au-delà de sept jours, ou avant maintenant : ignoré.
        assertEquals(2.0, swellPeak(listOf(hour(8, 5.0), hour(9, 1.0), hour(10, 2.0), hour(9, 6.0, day = 8)), nine)?.shownHeight)
    }

    @Test
    fun houleQuiBaisseOuPlatePasDePic() {
        assertEquals(null, swellPeak(listOf(hour(9, 3.6), hour(12, 2.0), hour(12, 1.0, day = 3)), nine))
        assertEquals(null, swellPeak(listOf(hour(9, 1.5), hour(12, 1.6)), nine))
        assertEquals(null, swellPeak(emptyList(), nine))
    }

    @Test
    fun uneRemonteeApresLaBaisseEstUnPicMemeSousLaTailleDuMoment() {
        val hours = listOf(hour(9, 4.0), hour(9, 1.0, day = 3), hour(9, 2.5, day = 5))
        assertEquals(2.5, swellPeak(hours, nine)?.shownHeight)
    }

    @Test
    fun quandTombeLePic() {
        assertEquals("dans 2 h", peakWhen(LocalDateTime(2027, 1, 1, 11, 0), nine))
        assertEquals("auj. 19 h", peakWhen(LocalDateTime(2027, 1, 1, 19, 0), nine))
        assertEquals("dem. 7 h", peakWhen(LocalDateTime(2027, 1, 2, 7, 0), nine))
        assertEquals("ven. 19 h", peakWhen(LocalDateTime(2027, 1, 8, 19, 0), nine))
        assertEquals("dans 2 h", peakWhen(LocalDateTime(2027, 1, 2, 1, 0), LocalDateTime(2027, 1, 1, 23, 0)))
    }

    private fun session(board: Long, minutes: Int) = SurfSessionWithRelations(
        SurfSession(id = board * 1000 + minutes, startTime = 0, endTime = minutes * 60_000L, microSpotId = 1, quiverId = board, conditionId = 1, rating = 3),
        MicroSpot(1, "Montalivet", "Plage"),
        QuiverBoard(board, "p$board", "fish", "", ""),
        ConditionSnapshot(
            energyKj = 400, waveHeight = 1.5, wavePeriod = 12.0, waveDirection = 280, windSpeedKmh = 10, windDirection = 90,
            tideCoeff = null, isNearHighTide = false
        )
    )

    @Test
    fun laPlancheLaPlusSurfee() {
        val most = mostSurfed(listOf(session(1, 60), session(2, 30), session(2, 30), session(3, 200)))!!
        assertEquals(listOf("P2"), most.names)
        assertEquals(2, most.count)
        assertEquals(4, most.total)
        // À égalité de sessions, le temps dans l'eau ; à égalité de tout, les deux.
        assertEquals(listOf("P3"), mostSurfed(listOf(session(1, 60), session(3, 200)))!!.names)
        assertEquals(listOf("P1", "P2"), mostSurfed(listOf(session(1, 60), session(2, 60)))!!.names)
        assertEquals(null, mostSurfed(emptyList()))
    }

    @Test
    fun laCarteDeLEncart() {
        val (w, h) = 398f to 420f
        val start = startSceneMap(45.38, -1.15, w, h)
        val geo = MapFrameGeo(start, w, h)
        // 34 degrés de large, le spot vers les sept dixièmes, le large à sa gauche.
        assertTrue(abs(geo.lon(w) - geo.lon(0f) - 34.0) < 0.01)
        assertTrue(abs(geo.px(mercatorX(-1.15)) / w - 0.7f) < 0.01f)
        // Le zoom va de la vue large à quatre fois, et la vue reste dans les photos.
        assertEquals(start.z, clampSceneMap(start.copy(z = 0.0), w, h).z)
        assertEquals(start.z + 2, clampSceneMap(start.copy(z = 12.0), w, h).z)
        val west = MapFrameGeo(clampSceneMap(start.copy(x = 0.0), w, h), w, h)
        assertTrue(abs(west.lon(0f) + 44.0) < 0.01)
    }
}
