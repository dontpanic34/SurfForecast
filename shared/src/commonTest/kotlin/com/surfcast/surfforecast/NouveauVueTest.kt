package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NouveauVueTest {
    private fun hour(h: Int, height: Double = 1.5, energy: Int = 400) = HourlyUiModel(
        timeFormatted = "$h h", rawTime = LocalDateTime(2026, 12, 31, h, 0), waveHeight = height, wavePeriod = 12.0, waveDirection = 280f,
        energyKj = energy, windSpeedKmh = 10, windDirectionStr = "E", weatherCode = 0, temperature = 10
    )

    private fun session(boardId: Long, energy: Int, spot: String = "Montalivet") = SurfSessionWithRelations(
        SurfSession(id = boardId * 1000 + energy, startTime = 0, endTime = 0, microSpotId = 1, quiverId = boardId, conditionId = 1, rating = 5),
        MicroSpot(1, spot, "Plage"),
        QuiverBoard(boardId, "ancien nom", "fish", "", ""),
        ConditionSnapshot(
            energyKj = energy, waveHeight = 1.5, wavePeriod = 12.0, waveDirection = 280, windSpeedKmh = 10, windDirection = 90,
            tideCoeff = null, isNearHighTide = false
        )
    )

    private val boards = (1L..4L).map { QuiverBoard(it, "p$it", "fish", "", "") }

    @Test
    fun lesPlanchesProchesDuMemeSpotLaPlusProcheDAbord() {
        val refs = listOf(session(1, 560), session(2, 400), session(3, 450), session(4, 400, spot = "Hossegor"), session(2, 4000))
        val found = closeBoards(hour(12), "Montalivet", refs, boards, 270, null)
        assertEquals(listOf("p2", "p3", "p1"), found.map { it.name })
        assertTrue(found.zipWithNext().all { (a, b) -> a.score >= b.score })
    }

    @Test
    fun sansSessionProcheRien() {
        assertTrue(closeBoards(hour(12), "Montalivet", listOf(session(1, 4000)), boards, 270, null).isEmpty())
    }

    @Test
    fun lesFavorisMontrentLHeureEnCours() {
        val hours = (0..23).map { hour(it) }
        assertEquals(9, currentHourOf(hours, LocalDateTime(2026, 12, 31, 9, 40))?.rawTime?.hour)
        assertEquals(22, currentHourOf(hours, LocalDateTime(2026, 12, 31, 22, 0))?.rawTime?.hour)
        assertEquals(null, currentHourOf(hours, LocalDateTime(2027, 1, 1, 9, 0)))
    }
}
