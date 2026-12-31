package com.surfcast.surfforecast

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PrintSceneTest {
    private val day = LocalDate(2026, 8, 12)
    private fun hour(h: Int = 14, height: Double = 1.3, period: Double = 10.0, wind: Int = 8, dir: String = "E", code: Int = 0, cover: Int = 0, rain: Double = 0.0, gust: Int = wind, sea: Double? = null) =
        HourlyUiModel(
            timeFormatted = "$h:00", rawTime = LocalDateTime(2026, 8, 12, h, 0), waveHeight = height, wavePeriod = period, waveDirection = 290f,
            energyKj = 400, windSpeedKmh = wind, windDirectionStr = dir, weatherCode = code, temperature = 22, cloudCover = cover, precipitationMm = rain,
            windGustKmh = gust, seaTemperature = sea
        )
    private fun sky(h: HourlyUiModel, facing: Int? = 270) = printSky(h, 7f, 21f, facing)

    @AfterTest fun remise() { Scene3D.flat = false }

    @Test fun la_taille_suit_le_deferlement_par_demi_metre() {
        assertEquals(0, printSize(hour(height = 0.3)))
        assertEquals(15, printSize(hour(height = 1.3, period = 14.0)))
        assertEquals(35, printSize(hour(height = 6.0, period = 16.0)))
        for (i in 4..80) assertTrue(printSize(hour(height = i / 10.0)) in setOf(5, 10, 15, 20, 25, 30, 35))
    }

    @Test fun le_plan_d_eau_suit_le_vent_et_la_plage() {
        assertEquals("sansvent", printWind(hour(wind = 2), 270))
        assertEquals("offleger", printWind(hour(wind = 12, dir = "E"), 270))
        assertEquals("offfort", printWind(hour(wind = 40, dir = "E"), 270))
        assertEquals("on", printWind(hour(wind = 18, dir = "O"), 270))
        assertEquals("onfort", printWind(hour(wind = 40, dir = "O"), 270))
        assertEquals("travers", printWind(hour(wind = 15, dir = "N"), 270))
        assertEquals("traversfort", printWind(hour(wind = 40, dir = "N"), 270))
        // La même direction sur une plage qui regarde l'est.
        assertEquals("on", printWind(hour(wind = 18, dir = "E"), 90))
    }

    @Test fun le_ciel_suit_la_meteo_et_le_soleil() {
        assertEquals("degage", sky(hour()).key)
        assertEquals("peu", sky(hour(cover = 30)).key)
        assertEquals("nuages", sky(hour(cover = 60)).key)
        assertEquals("couvert", sky(hour(cover = 95)).key)
        assertEquals(PrintSky("pluie", rain = true), sky(hour(code = 61)))
        assertEquals("orage", sky(hour(code = 95)).key)
        assertEquals("brume", sky(hour(code = 45)).key)
        assertEquals("soir", sky(hour(h = 20)).key)
        assertEquals("degage", sky(hour(h = 20), facing = 100).key)
        assertEquals("degage", sky(hour(h = 7)).key)
        assertEquals(PrintSky("nuit"), sky(hour(h = 23)))
        assertEquals(PrintSky("nuit", overcast = true, rain = true), sky(hour(h = 23, code = 61)))
    }

    @Test fun le_personnage_suit_la_note_de_la_personne() {
        val clear = PrintSky("degage"); val rain = PrintSky("pluie", rain = true)
        assertEquals("longboard", printPerson(ScoreBand.GOOD, 10, "offleger", clear, 10))
        assertEquals("court", printPerson(ScoreBand.EXCELLENT, 15, "offleger", clear, 10))
        assertEquals("court", printPerson(ScoreBand.GOOD, 15, "sansvent", rain, 10))
        // La même vague, trop grosse pour quelqu'un d'autre.
        assertEquals("filme", printPerson(ScoreBand.TOO_BIG, 15, "offleger", clear, 10))
        assertEquals("cerf", printPerson(ScoreBand.TOO_WINDY, 10, "onfort", clear, 45))
        assertEquals("balade", printPerson(ScoreBand.POOR, 15, "on", clear, 20))
        assertEquals("parapluie", printPerson(ScoreBand.POOR, 15, "on", rain, 20))
        assertEquals("parapluie", printPerson(ScoreBand.EXCELLENT, 15, "offleger", PrintSky("orage", rain = true), 20))
        assertEquals("etoiles", printPerson(ScoreBand.EXCELLENT, 15, "offleger", PrintSky("nuit"), 10))
        assertEquals("balle", printPerson(ScoreBand.TOO_SMALL, 0, "sansvent", clear, 5))
        assertEquals("", printPerson(ScoreBand.TOO_WINDY, 20, "onfort", clear, STORM_GUST))
    }

    @Test fun on_se_baigne_seulement_si_plat_beau_sans_vent_et_eau_pas_froide() {
        val clear = PrintSky("degage")
        assertTrue(printBathers(0, clear, "sansvent", 3, 20.0))
        assertFalse(printBathers(5, clear, "sansvent", 3, 20.0))
        assertFalse(printBathers(0, PrintSky("couvert"), "sansvent", 3, 20.0))
        assertFalse(printBathers(0, clear, "offleger", 22, 20.0))
        assertFalse(printBathers(0, clear, "sansvent", 3, 13.0))
        assertFalse(printBathers(0, clear, "sansvent", 3, null))
    }

    @Test fun la_meme_heure_donne_toujours_la_meme_image() {
        fun scene(spot: String, h: Int) = printSceneJson(spot, day, hour(h = h, height = 0.2, wind = 3, sea = 21.0), ScoreBand.TOO_SMALL, 7f, 21f, 270)
        assertEquals(scene("L'Amélie \"x\"", 14), scene("L'Amélie \"x\"", 14))
        assertNotEquals(printSeed("Montalivet", day, 14), printSeed("Montalivet", day, 15))
        assertNotEquals(printSeed("Montalivet", day, 14), printSeed("Lacanau", day, 14))
        val o = Json.parseToJsonElement(scene("L'Amélie \"x\"", 14)).jsonObject
        assertEquals("00", o["t"]!!.jsonPrimitive.content)
        assertEquals("balle", o["k"]!!.jsonPrimitive.content)
        assertTrue(o["bain"]!!.jsonPrimitive.boolean)
        assertFalse(o["vide"]!!.jsonPrimitive.boolean)
        assertTrue("\"vide\":true" in printSceneJson("x", day, hour(wind = 50, gust = 95), ScoreBand.TOO_WINDY, 7f, 21f, 270))
    }

    @Test fun la_3d_d_abord_puis_le_choix_est_garde() {
        val kept = HashMap<String, Int>()
        Scene3D.load { k, d -> kept[k] ?: d }
        assertFalse(Scene3D.flat)
        kept["s3d_flat"] = 1
        Scene3D.load { k, d -> kept[k] ?: d }
        assertTrue(Scene3D.flat)
    }
}
