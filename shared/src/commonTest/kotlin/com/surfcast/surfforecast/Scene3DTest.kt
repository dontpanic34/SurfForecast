package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Scene3DTest {
    private fun hour(h: Int, wind: String = "SSO") = HourlyUiModel(
        timeFormatted = "$h:00", rawTime = LocalDateTime(2026, 12, 29, h, 0), waveHeight = 1.4, wavePeriod = 11.0, waveDirection = 290f,
        energyKj = 400, windSpeedKmh = 8, windDirectionStr = wind, weatherCode = 0, temperature = 12
    )

    @AfterTest fun remise() { Scene3D.camDp = 0f; Scene3D.roomDp = 512f; Scene3D.curvesDp = Scene3D.DEFAULT_CURVES; Scene3D.soloRoomDp = 560f; Scene3D.soloCurvesDp = 0f }

    @Test fun la_periode_compte_dans_la_taille_au_deferlement() {
        assertEquals(1.6, breakingHeight(1.3, 14.0), 0.01)
        assertEquals(1.29, breakingHeight(1.4, 7.0), 0.05)
        assertEquals(1.79, breakingHeight(1.4, 16.0), 0.05)
        assertEquals(0.0, breakingHeight(0.0, 10.0))
    }

    @Test fun la_journee_envoyee_a_la_scene_est_du_json_complet() {
        // Seulement 6 h à 20 h : les heures absentes reprennent la plus proche.
        val json = seaDayJson("L'Alexandrin \"x\" 2026-12-29", (6..20).map { hour(it) }, 10, 8.7f, 17.5f, 278, listOf(TideMark(2.5f, false), TideMark(9f, true)), coef = 47)
        assertTrue("\"coef\":47" in json)
        val o = Json.parseToJsonElement(json).jsonObject
        for (k in listOf("h", "p", "wind", "dir", "cover", "rain")) assertEquals(24, o[k]!!.jsonArray.size, k)
        // Vent de sud-sud-ouest (202,5°) : il souffle vers 22,5°.
        assertEquals(22.5, o["dir"]!!.jsonArray[0].jsonPrimitive.double)
        assertEquals(1.0, o["maree"]!!.jsonArray[1].jsonArray[1].jsonPrimitive.double)
    }

    @Test fun le_meilleur_moment_reste_de_jour_et_suit_la_meilleure_heure() {
        val hours = (0..23).toList()
        val bands = hours.map { when (it) { 3 -> ScoreBand.EXCELLENT; 9, 10 -> ScoreBand.GOOD; 11 -> ScoreBand.VERY_GOOD; else -> ScoreBand.POOR } }
        assertEquals(9 to 12, bestWindow(hours, bands, 8f, 18f))
        assertNull(bestWindow(hours, hours.map { ScoreBand.POOR }, 8f, 18f))
    }

    @Test fun sans_webcam_la_scene_est_plus_basse_et_rend_sa_place() {
        // La maquette A2 : 398 dp de scène deviennent 275, les heures et la semaine se partagent le reste.
        val s = soloSplit(398f + Scene3D.DEFAULT_CURVES + WEEK_CURVE)
        assertEquals(275f, s.scene, 0.1f); assertEquals(230.25f, s.curves, 0.1f); assertEquals(92.75f, s.week, 0.1f)
        // Petit écran : la scène prend un peu aux courbes, la hauteur totale ne change pas.
        val small = soloSplit(240f + Scene3D.DEFAULT_CURVES + WEEK_CURVE)
        assertEquals(SOLO_SAFE, small.scene, 0.1f)
        assertEquals(240f + Scene3D.DEFAULT_CURVES + WEEK_CURVE, small.scene + small.curves + small.week, 0.1f)
        val tiny = soloSplit(170f + Scene3D.DEFAULT_CURVES + WEEK_CURVE)
        assertEquals(Scene3D.MIN_CURVES, tiny.curves, 0.1f); assertEquals(56f, tiny.week, 0.1f)
        Scene3D.soloRoomDp = 610f
        Scene3D.dragSolo(-9999f)
        assertEquals(SOLO_SAFE, Scene3D.solo.scene, 0.1f)
        Scene3D.dragSolo(9999f)
        assertEquals(Scene3D.MIN_CURVES, Scene3D.solo.curves, 0.1f)
        // La vue avec webcam n'a pas bougé.
        assertEquals(312f, Scene3D.sizes.scene); assertEquals(Scene3D.DEFAULT_CURVES, Scene3D.curvesDp)
    }

    @Test fun les_poignees_gardent_la_hauteur_totale_et_les_minimums() {
        Scene3D.roomDp = 512f; Scene3D.curvesDp = Scene3D.DEFAULT_CURVES
        Scene3D.dragCam(200f, 50f)
        assertEquals(250f, Scene3D.camDp); assertEquals(262f, Scene3D.sizes.scene)
        Scene3D.dragCam(250f, 500f)
        assertEquals(Scene3D.MIN_SCENE, Scene3D.sizes.scene); assertEquals(342f, Scene3D.camDp)
        Scene3D.dragCurves(-40f)
        assertEquals(Scene3D.MIN_SCENE, Scene3D.sizes.scene)
        Scene3D.dragCurves(999f)
        assertEquals(Scene3D.MIN_CURVES, Scene3D.curvesDp)
        // Image, webcam, heures et semaine : la place est la même.
        assertEquals(512f - WEEK_CURVE + 200f, Scene3D.sizes.scene + Scene3D.curvesDp + Scene3D.camDp, 0.1f)
    }
}
