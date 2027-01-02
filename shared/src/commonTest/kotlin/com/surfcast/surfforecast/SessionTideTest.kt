package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** La marée d'une session : « 2 h avant haute » et le moment (basse, mi-marée, haute). */
class SessionTideTest {
    private val tide = DailyTideInfo(extrema = listOf(MareeExtremum("BM", "04:00"), MareeExtremum("PM", "10:10"), MareeExtremum("BM", "16:30")))

    @Test
    fun nextTideAndItsDistance() {
        assertEquals(true to 120, nextTideAfter(tide, 8 * 60 + 10))
        assertEquals(false to 330, nextTideAfter(tide, 11 * 60))
        assertNull(nextTideAfter(tide, 17 * 60))
        // Une marée manque dans la liste : rien plutôt qu'une distance fausse.
        assertNull(nextTideAfter(DailyTideInfo(extrema = listOf(MareeExtremum("PM", "23:00"))), 8 * 60))
        assertEquals("2 h avant haute", tideDistanceLabel(true, 120))
        assertEquals("30 min avant basse", tideDistanceLabel(false, 31))
        assertNull(tideDistanceLabel(null, null))
    }

    @Test
    fun momentByThirds() {
        assertEquals("high", tideMoment("rising", true, 90))
        assertEquals("mid", tideMoment("rising", true, 190))
        assertEquals("low", tideMoment("rising", true, 300))
        assertEquals("low", tideMoment("falling", false, 90))
        // Anciennes sessions : seulement la phase.
        assertEquals("mid", tideMoment("falling", null, null))
        assertEquals("high", tideMoment("high", null, null))
        assertNull(tideMoment(null, null, null))
    }
}
