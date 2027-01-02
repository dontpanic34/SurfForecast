package com.surfcast.surfforecast

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VillesTest {
    @Test fun chaque_ville_embarquee_porte_le_repere_de_sa_photo() {
        val villes = File("../app/src/main/assets/villes").listFiles().orEmpty().filter { it.name.endsWith(".js") }
        assertEquals(41, villes.size)
        for (f in villes) {
            val m = Regex("\"cadre\": \\{\"f\":([0-9.]+),\"la\":([0-9.]+),\"lo\":(-?[0-9.]+),\"c\":\\[([^\\]]+)]").find(f.readText())
            assertTrue(m != null, f.name)
            assertEquals(201, m.groupValues[4].split(",").size, f.name)
            assertTrue(m.groupValues[2].toDouble() in 42.0..51.5 && m.groupValues[3].toDouble() in -5.5..0.0, f.name)
        }
    }
}
