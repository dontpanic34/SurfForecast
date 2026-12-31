package com.surfcast.surfforecast

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RedressementTest {
    private val droit = Cadre(270.0, 45.0, -1.2, DoubleArray(201))
    private fun geo(c: Cadre, x: Double, z: Double): Pair<Double, Double> {
        var p = 0.0 to 0.0
        c.geo(x, z) { la, lo -> p = la to lo }
        return p
    }

    @Test fun face_a_l_ouest_le_large_est_a_l_ouest_et_la_droite_de_l_image_au_nord() {
        val (la0, lo0) = geo(droit, 0.0, 0.0)
        val (laLarge, loLarge) = geo(droit, 0.0, 100.0)
        val (laDroite, loDroite) = geo(droit, -100.0, 0.0)
        assertTrue(loLarge < lo0 && abs(laLarge - la0) < 1e-9)
        assertTrue(laDroite > la0 && abs(loDroite - lo0) < 1e-9)
        assertEquals(100.0 / 111320, laDroite - la0, 1e-9)
    }

    @Test fun le_recul_du_rivage_deplace_la_photo_vers_le_large() {
        val recule = Cadre(270.0, 45.0, -1.2, DoubleArray(201) { 45.0 })
        assertEquals(geo(droit, 0.0, 45.0), geo(recule, 0.0, 0.0))
    }

    @Test fun la_photo_est_remplie_avec_les_seules_tuiles_demandees() {
        val cadre = Cadre(300.0, 43.5, -1.53, DoubleArray(201) { it * 0.5 - 50 })
        val demandees = tuilesDe(cadre, 512, 160).toSet()
        val gris = IntArray(TUILE * TUILE) { 0xFF808080.toInt() }
        var total = 0
        redresse(cadre, { x, y -> assertTrue(x to y in demandees, "$x $y"); gris }, 512, 160) { _, large, pixels ->
            total += large
            assertTrue(pixels.all { it == 0xFF808080.toInt() })
        }
        assertEquals(512, total)
    }
}
