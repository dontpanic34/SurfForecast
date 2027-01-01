package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WeatherMarksTest {
    private val sun = DailySunInfo(LocalTime(8, 42), LocalTime(17, 29))

    private fun day(cover: (Int) -> Int = { 10 }, code: (Int) -> Int = { 0 }, gust: (Int) -> Int = { 20 }) = (0..23).map {
        HourlyUiModel(
            timeFormatted = "$it:00", rawTime = LocalDateTime(2026, 12, 29, it, 0), waveHeight = 1.4, wavePeriod = 11.0, waveDirection = 290f,
            energyKj = 400, windSpeedKmh = 15, windDirectionStr = "ESE", weatherCode = code(it), temperature = 12, cloudCover = cover(it), windGustKmh = gust(it)
        )
    }

    private fun marks(h: List<HourlyUiModel>) = weatherMarks(buildTimeCells(h, sun, tight = true), h, 8.7f, 17.48f)

    @Test fun la_journee_est_heure_par_heure_entre_le_lever_et_le_coucher() {
        val cells = buildTimeCells(day(), sun, tight = true)
        assertEquals((8..17).toList(), cells.filter { !it.isBlock }.map { it.first })
        assertEquals(listOf(TimeCell(0, 2, true), TimeCell(3, 5, true), TimeCell(6, 7, true)), cells.take(3))
        assertEquals(24, cells.sumOf { it.size })
    }

    @Test fun un_beau_jour_a_au_moins_quatre_icones_jamais_collees() {
        val m = marks(day())
        assertTrue(m.size >= 4, "$m")
        assertTrue(m.zipWithNext().all { (a, b) -> b.first - a.first >= 1.4f }, "$m")
        assertEquals("🌙", m.first().second)
    }

    @Test fun un_nuage_d_une_heure_disparait_mais_pas_une_averse_ni_un_orage() {
        assertTrue(marks(day(cover = { if (it == 12) 50 else 10 })).none { it.second == "🌤️" })
        assertTrue(marks(day(code = { if (it == 12) 80 else 0 })).any { it.second == "🌧️" })
        assertTrue(marks(day(code = { if (it == 12) 95 else if (it in 11..14) 63 else 0 })).any { it.second == "⛈️" })
        assertTrue(marks(day(gust = { if (it == 2) 95 else 20 })).any { it.second == STORM_WIND })
    }

    @Test fun chaque_ville_a_son_nom_et_les_autres_spots_n_ont_pas_de_photo() {
        assertEquals(listOf("montalivet", "soulac", "verdon", "lacanau", "guethary", ""),
            listOf("Montalivet", "Soulac", "Le Verdon", " LACANAU ", "Guéthary", "Mon pic").map { seaTown(it) })
    }

    @Test fun quarante_et_un_spots_francais_ont_chacun_leur_vue_du_ciel_et_les_autres_pays_aucune() {
        val (france, others) = SurfDatabase.countries.partition { it.name == "France" }
        fun names(l: List<SurfCountryItem>) = l.flatMap { c -> c.regions.flatMap { r -> r.subRegions.flatMap { it.spots } } }
        // Les spots ajoutés les 31 décembre n'ont pas de photo.
        val towns = names(france).map { seaTown(it.name) }.filter { it.isNotEmpty() }
        assertEquals(403, names(france).size)
        assertEquals(41, towns.size)
        assertEquals(41, towns.toSet().size)
        assertTrue(towns.all { t -> t.all { it in 'a'..'z' || it == '_' } })
        assertEquals(emptyList(), names(others).filter { seaTown(it.name).isNotEmpty() }.map { it.name })
        val all = SurfDatabase.getAllSpots().map { it.name.lowercase() }
        assertEquals(all.size, all.toSet().size)
    }

    @Test fun les_directions_sont_en_abrege_sur_seize_points() {
        assertEquals(listOf("N", "ESE", "SSO", "ONO", "N"), listOf(0f, 112f, 202.5f, 295f, 355f).map { rose16(it) })
    }

    @Test fun le_vent_passe_du_kmh_aux_noeuds_puis_au_beaufort() {
        assertEquals(listOf("knots", "bft", "kmh"), listOf("kmh", "knots", "bft").map { nextWindUnit(it) })
    }
}
