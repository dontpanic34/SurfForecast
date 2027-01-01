package com.surfcast.surfforecast

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ShoreSizeTest {

    private fun near(expected: Double, actual: Double?, tol: Double = 0.02) =
        assertTrue(actual != null && abs(expected - actual) <= tol, "attendu $expected, obtenu $actual")

    @Test
    fun montalivetCalibrationPoint() {
        // Repère du propriétaire : 1,3 m à 14 s au large = 1,6 m au bord à Montalivet. Valeur recalculée à part en Python : 1,606.
        near(1.606, ShoreSize.height("Montalivet", SeaState(1.3, 11.7, 290f), 14.0))
    }

    @Test
    fun spotsGetTheirOwnShare() {
        // Même mer au large : Santosha (1,575) bien plus petit que La Gravière (2,022).
        near(1.575, ShoreSize.height("Santosha", SeaState(2.15, 11.0, 295f), 13.0))
        near(2.022, ShoreSize.height("La Gravière", SeaState(2.2, 11.0, 295f), 13.0))
    }

    @Test
    fun noShareNoShoreSize() {
        assertNull(ShoreSize.height("Nulle part", SeaState(1.5, 10.0, 290f), 12.0))
        assertNull(ShoreSize.height("Le Verdon", SeaState(1.5, 10.0, 290f), 12.0))   // part incertaine : affichage d'avant
        assertNotNull(ShoreSize.partFor("La Sud"))
        assertTrue(ShoreSize.partFor("La Sud")!!.dike)
    }

    @Test
    fun everyShareNamesASpotOfTheApp() {
        SHORE_PARTS.forEach { line ->
            val name = line.substringBefore("|")
            assertNotNull(SurfDatabase.findSpotByName(name), name)
        }
    }
}
