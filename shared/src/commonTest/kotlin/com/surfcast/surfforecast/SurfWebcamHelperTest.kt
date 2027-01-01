package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertEquals

class SurfWebcamHelperTest {

    @Test
    fun liveCamUrlWithoutKnownCameraIsASearch() {
        assertEquals(
            "https://duckduckgo.com/?q=%21ducky%20webcam%20gosurf%20Montalivet",
            SurfWebcamHelper.liveCamUrl("Montalivet")
        )
    }

    @Test
    fun cameraSearchAddsNameOnlyWhenSeveralCameras() {
        val nord = SurfWebcamHelper.getCamerasForSpot("Mimizan").cameras.first { it.camName == "Plage Nord" }
        assertEquals(
            "https://surflog.fr/api/cam?u=https%3A%2F%2Fgosurf.fr%2Fwebcam%2Ffr%2F183%2FMimizan-Plage-Nord&q=webcam%20gosurf%20Mimizan%20Plage%20Nord",
            SurfWebcamHelper.liveCamUrl("Mimizan", nord)
        )
        // Lacanau a maintenant deux caméras (lecteur Viewsurf ajouté le 13 novembre) : le cas « une seule caméra » passe à Contis.
        val contis = SurfWebcamHelper.getCamerasForSpot("Contis").cameras.single()
        assertEquals(
            "https://surflog.fr/api/cam?u=https%3A%2F%2Fgosurf.fr%2Fwebcam%2Ffr%2F163%2FContis-Plage-de-Contis&q=webcam%20gosurf%20Contis",
            SurfWebcamHelper.liveCamUrl("Contis", contis)
        )
    }

    @Test
    fun accentsAreEncodedAsUtf8() {
        assertEquals(
            "https://duckduckgo.com/?q=%21ducky%20webcam%20gosurf%20Gu%C3%A9thary",
            SurfWebcamHelper.liveCamUrl("Guéthary")
        )
    }

    @Test
    fun viewsurfPlayerIsOpenedDirectly() {
        val cam = SurfWebcamHelper.getCamerasForSpot("Montalivet").cameras.first()
        kotlin.test.assertTrue(cam.isViewsurfPlayer)
        assertEquals("Viewsurf", cam.sourceName)
        assertEquals("https://pv.viewsurf.com/1704/Vendays-Montalivet-Plage", SurfWebcamHelper.liveCamUrl("Montalivet", cam))
    }

    @Test
    fun spotsAroundAreSortedByDistanceWithoutTheSpotItself() {
        val around = SurfWebcamHelper.camSpotsAround("Montalivet")
        kotlin.test.assertTrue(around.isNotEmpty())
        kotlin.test.assertTrue(around.none { it.name == "Montalivet" })
        kotlin.test.assertTrue(around.all { SurfWebcamHelper.hasCamera(it.name) })
        assertEquals(around.sortedBy { it.distanceKm }, around)
        assertEquals("Lacanau", around.first().name)
    }

    @Test
    fun favoriteToggleUsesTheFirstFreeSlotAndRemovesOnSecondTap() {
        val prefs = InMemoryKeyValueStore()
        SurfWebcamHelper.setWebcamFavorite(prefs, 0, "Lacanau")
        kotlin.test.assertTrue(SurfWebcamHelper.toggleWebcamFavorite(prefs, "Montalivet"))
        assertEquals(listOf("Lacanau", "Montalivet", null, null), SurfWebcamHelper.getWebcamFavorites(prefs))
        kotlin.test.assertTrue(SurfWebcamHelper.toggleWebcamFavorite(prefs, "Montalivet"))
        kotlin.test.assertFalse(SurfWebcamHelper.isWebcamFavorite(prefs, "Montalivet"))
    }

    @Test
    fun viewsurfImageFollowsTheViewOfTheAddress() {
        val html = """
            <meta property="og:image" content="https://filmspv.viewsurf.com/montalivet01_live/media.jpg" />
            "collection": [{ "id": "6592", "default": false, "media": { "thumbnail": "//filmspv.viewsurf.com/m/panoramique/media_1_tn.jpg" } },
            { "id": "6594", "default": true, "media": { "thumbnail": "//filmspv.viewsurf.com/m/plage/media_2_tn.jpg", "poster": "//filmspv.viewsurf.com/m/plage/media_2.jpg" } },
            { "id": "6596", "default": false, "media": { "thumbnail": "//filmspv.viewsurf.com/m/plage_nord/media_3_tn.jpg", "poster": "//filmspv.viewsurf.com/m/plage_nord/media_3.jpg" } }]
        """
        assertEquals("6596", SurfWebcamHelper.decodeBase64Id("NjU5Njp1bmRlZmluZWQ"))
        assertEquals(
            "https://filmspv.viewsurf.com/m/plage_nord/media_3.jpg",
            SurfWebcamHelper.viewsurfImageFromPlayerHtml(html, "https://pv.viewsurf.com/1704/Vendays-Montalivet-Plage?i=NjU5Njp1bmRlZmluZWQ")
        )
        assertEquals(
            "https://filmspv.viewsurf.com/m/plage/media_2.jpg",
            SurfWebcamHelper.viewsurfImageFromPlayerHtml(html, "https://pv.viewsurf.com/1704/Vendays-Montalivet-Plage")
        )
        assertEquals(
            "https://filmspv.viewsurf.com/montalivet01_live/media.jpg",
            SurfWebcamHelper.viewsurfImageFromPlayerHtml("""<meta property="og:image" content="https://filmspv.viewsurf.com/montalivet01_live/media.jpg" />""", "https://pv.viewsurf.com/1704/x")
        )
    }

    @Test
    fun medocAtlantiqueIsGone() {
        kotlin.test.assertTrue(SurfWebcamHelper.allSpotsWithCameras.flatMap { it.cameras }.none { "medoc" in it.pageUrl })
    }

    @Test
    fun adsAreBlockedButNotTheWebcams() {
        kotlin.test.assertTrue(SurfWebcamHelper.isAdUrl("https://static.admysports.com/hb/site/gosurf/hb_gosurf.js"))
        kotlin.test.assertTrue(SurfWebcamHelper.isAdUrl("https://securepubads.g.doubleclick.net/tag/js/gpt.js"))
        kotlin.test.assertFalse(SurfWebcamHelper.isAdUrl("https://gosurf.fr/page?u=doubleclick.net"))
        for (c in SurfWebcamHelper.allSpotsWithCameras.flatMap { it.cameras }) kotlin.test.assertFalse(SurfWebcamHelper.isAdUrl(c.pageUrl))
    }

    @Test
    fun viewsurfComesFirstAndGoSurfOnlyWhenItFails() {
        val all = SurfWebcamHelper.getCamerasForSpot("Montalivet").cameras
        assertEquals(listOf("Montalivet"), SurfWebcamHelper.visibleCameras(all).map { it.camName })
        val broken = setOf(all.first().pageUrl)
        assertEquals(listOf("Plage Centrale (GoSurf)"), SurfWebcamHelper.visibleCameras(all, broken).map { it.camName })
        // Sans caméra Viewsurf : GoSurf. Sans secours GoSurf : Viewsurf reste.
        assertEquals("GoSurf", SurfWebcamHelper.visibleCameras(SurfWebcamHelper.getCamerasForSpot("Contis").cameras).single().sourceName)
        val tranche = SurfWebcamHelper.getCamerasForSpot("La Tranche-sur-Mer").cameras
        assertEquals(tranche, SurfWebcamHelper.visibleCameras(tranche, setOf(tranche.single().pageUrl)))
    }

    @Test
    fun staleOrMissingViewsurfViewIsBroken() {
        val url = "https://pv.viewsurf.com/1704/x?i=NjU5Njp1bmRlZmluZWQ"
        val html = """playerOptions "maintenance": { "active": false }, "id": "6596", "default": true, "date": "2027-01-01T13:00:11+01:00" """
        val filmed = SurfWebcamHelper.isoMinutes("2027-01-01T12:00:00Z")!!
        assertEquals(29_979_360L, SurfWebcamHelper.isoMinutes("2027-01-01T00:00:00Z"))
        kotlin.test.assertFalse(SurfWebcamHelper.isViewsurfBroken(html, url, filmed + 60))
        kotlin.test.assertTrue(SurfWebcamHelper.isViewsurfBroken(html, url, filmed + 25 * 60))
        kotlin.test.assertTrue(SurfWebcamHelper.isViewsurfBroken(html.replace("\"active\": false", "\"active\": true"), url, filmed))
        kotlin.test.assertTrue(SurfWebcamHelper.isViewsurfBroken(html.replace("6596", "1111"), url, filmed))
        kotlin.test.assertTrue(SurfWebcamHelper.isViewsurfBroken("<html>404</html>", url, filmed))
    }

    @Test
    fun slideHintOnlyWhenSlidingWorks() {
        kotlin.test.assertTrue(CamWaves.canSlide("direct", "0.500"))
        kotlin.test.assertFalse(CamWaves.canSlide("direct", ""))
        kotlin.test.assertFalse(CamWaves.canSlide("cherche", "0.500"))
        kotlin.test.assertFalse(CamWaves.canSlide("perdu", "0.500"))
    }

    @Test
    fun playerStateReadsPositionAndDelay() {
        assertEquals("0:12 / 1:00", CamState.parse("0;0;12.0;60.0;0")!!.label)
        assertEquals("−24 s", CamState.parse("1;0;80.0;110.0;24")!!.label)
        kotlin.test.assertFalse(CamState.parse("1;0;110.0;110.0;0")!!.rewound)
        assertEquals(null, CamState.parse(""))
    }
}
