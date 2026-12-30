package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CamWavesTest {
    @Test
    fun choiceIsKeptBetweenOpenings() {
        val c = CamWaves(true, 0.2f, 0.7f)
        assertEquals(c, CamWaves.load(c.save()))
    }

    @Test
    fun missingOrBrokenChoiceFallsBackToLive() {
        for (t in listOf(null, "", "1;x;y", "1;0.8;0.2", "1;NaN;0.9")) assertEquals(CamWaves(), CamWaves.load(t))
    }

    @Test
    fun handlesNeverCross() {
        assertEquals(CamWaves.MIN_WIDTH, CamWaves().moveFrom(1f).let { it.to - it.from }, 0.001f)
        assertEquals(CamWaves.MIN_WIDTH, CamWaves().moveTo(0f).let { it.to - it.from }, 0.001f)
        val narrow = CamWaves(true).moveFrom(1f)
        assertEquals(narrow, CamWaves.load(narrow.save()))
    }

    @Test
    fun onlyARealReplayIsLabelledAsDelayed() {
        assertEquals("Vagues · il y a 70 s", CamWaves.label("rejoue", 70))
        assertEquals("Direct", CamWaves.label("perdu", 25))
    }

    @Test
    fun recordedCamIsNeverCalledLive() {
        val today = "2026-12-30"
        assertEquals("Direct", CamWaves.source("live|", today))
        assertEquals("Filmé à 16 h 00", CamWaves.source("video|2026-12-30T16:00:09+01:00", today))
        assertEquals("Filmé le 10/11 à 17 h 30", CamWaves.source("video|2026-11-10T17:30:07+01:00", today))
        for (t in listOf("", "null", "video|", "autre|2026-12-30T16:00:09+01:00")) assertEquals("", CamWaves.source(t, today))
    }

    @Test
    fun rotatingCamIsInTheCatalog() {
        val urls = SurfWebcamHelper.getCamerasForSpot("Montalivet").cameras.map { it.pageUrl }
        assertTrue(CamWaves.cams.keys.all { it in urls })
    }
}
