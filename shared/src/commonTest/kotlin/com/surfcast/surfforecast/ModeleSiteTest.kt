package com.surfcast.surfforecast

import kotlinx.coroutines.test.runTest
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Réglage « Modèle » : l'appli prend la houle et le vent du site choisi, et le même chiffre sort sur tous les écrans. */
class ModeleSiteTest {
    private fun config(site: ForecastSite) = ForecastEngineConfig(site = site)

    private fun assertSameNumbers(a: HourlyUiModel, b: HourlyUiModel, what: String) {
        assertEquals(a.rawTime, b.rawTime, what)
        assertEquals(a.waveHeight, b.waveHeight, 1e-9, what)
        assertEquals(a.wavePeriod, b.wavePeriod, 1e-9, what)
        assertEquals(a.waveDirection, b.waveDirection, 1e-3f, what)
        assertEquals(a.shownHeight, b.shownHeight, 1e-9, what)
        assertEquals(a.windWaveHeight, b.windWaveHeight, 1e-9, what)
        assertEquals(a.secondaryHeight, b.secondaryHeight, 1e-9, what)
        assertEquals(a.energyKj, b.energyKj, what)
        assertEquals(a.windSpeedKmh, b.windSpeedKmh, what)
        assertEquals(a.windGustKmh, b.windGustKmh, what)
        assertEquals(a.windDirectionStr, b.windDirectionStr, what)
    }

    @Test
    fun forEverySiteTheListsShowTheSpotPagesNumbers() = runTest {
        for (site in ForecastSite.entries) {
            val page = ShoreSize.apply("Montalivet", FauxOpenMeteo().page(config(site)))
            val week = ShoreSize.apply("Montalivet", FauxOpenMeteo().list(config(site)))
            // Le relevé des favoris et des secteurs : deux jours, et parfois sans les cinq vents.
            val two = ShoreSize.apply("Montalivet", FauxOpenMeteo().list(config(site), days = 2, allWinds = false))
            assertEquals(168, page.size); assertEquals(168, week.size); assertEquals(48, two.size)
            page.zip(week).forEach { (a, b) -> assertSameNumbers(a, b, "$site ${a.rawTime}") }
            page.zip(two).forEach { (a, b) -> assertSameNumbers(a, b, "$site, liste de deux jours, ${a.rawTime}") }
        }
    }

    @Test
    fun heightAndPeriodComeFromTheSitesOwnModel() = runTest {
        for (site in ForecastSite.entries) {
            val meteo = FauxOpenMeteo()
            val page = meteo.page(config(site))
            val model = site.waves.first().apiParam
            for (h in listOf(0, 50, 167)) {
                val total = model == "ecmwf_wam"
                val height = meteo.value(if (total) "wave_height" else "swell_wave_height", model, h)!!
                val period = meteo.value(if (total) "wave_peak_period" else "swell_wave_peak_period", model, h)!!
                assertEquals(height, page.at(h).waveHeight, 1e-3, "$site $h h")
                assertEquals(period, page.at(h).wavePeriod, 1e-3, "$site $h h")
                assertEquals(0.0, page.at(h).periodMin)
            }
        }
    }

    @Test
    fun windComesFromOneModelWithItsGusts() = runTest {
        for (site in ForecastSite.entries.filter { it.winds.size == 1 }) {
            val meteo = FauxOpenMeteo()
            val source = site.winds.single()
            val hour = meteo.page(config(site)).at(100)
            assertEquals(meteo.value("wind_speed_10m", source.apiParam, 100)!!.roundToInt(), hour.windSpeedKmh, "$site")
            assertEquals(meteo.value("wind_gusts_10m", source.apiParam, 100)!!.roundToInt(), hour.windGustKmh, "$site")
            assertEquals(source.label, hour.windSource)
        }
    }

    @Test
    fun windyReadsEcmwfAt9Kilometres() = runTest {
        val meteo = FauxOpenMeteo()
        meteo.page(config(ForecastSite.WINDY))
        assertTrue(meteo.requests.any { it.startsWith("api.open-meteo.com ecmwf_ifs wind_speed_10m") })
    }

    @Test
    fun yadusurfChainsThreeWinds() = runTest {
        val page = FauxOpenMeteo().page(config(ForecastSite.YADUSURF))
        assertEquals("AROME", page.at(20).windSource)
        assertEquals("ARPEGE", page.at(60).windSource)
        assertEquals("GFS", page.at(130).windSource)
    }

    /** Le plus grand saut d'une heure à la suivante, hors pente normale du modèle. */
    private fun jump(hours: List<HourlyUiModel>, v: (HourlyUiModel) -> Double) = hours.zipWithNext { a, b -> abs(v(b) - v(a)) }.max()

    @Test
    fun aModelThatStopsEarlyHandsOverToAutoWithoutAJump() = runTest {
        val stops = mapOf("ncep_gfswave016" to 90, "gfs_seamless" to 90)
        val page = FauxOpenMeteo(ends = stops).page(config(ForecastSite.WINDGURU))
        val auto = FauxOpenMeteo(ends = stops).page(ForecastEngineConfig())
        assertEquals(168, page.size)
        assertTrue(page.all { it.waveHeight > 0.0 && it.wavePeriod > 0.0 })
        assertSameNumbers(auto.at(90), page.at(90), "Auto prend la suite")
        assertSameNumbers(auto.at(167), page.at(167), "Auto termine la semaine")
        assertNotEquals(auto.at(60).waveHeight, page.at(60).waveHeight)
        val gap = abs(page.at(60).waveHeight - auto.at(60).waveHeight)
        assertTrue(jump(page.subList(70, 100)) { it.waveHeight } < gap / 3 + 0.02, "pas de saut de hauteur")
        // De 2 h à 22 h le même jour : le faux vent retombe à minuit.
        assertTrue(jump(page.subList(74, 95)) { it.windSpeedKmh.toDouble() } <= 6.0, "pas de saut de vent")
    }

    @Test
    fun aHoleInTheMiddleIsFilledByAuto() = runTest {
        val page = FauxOpenMeteo(holes = mapOf("ncep_gfswave016" to 70..75)).page(config(ForecastSite.SURFLINE))
        assertEquals(168, page.size)
        assertTrue(page.all { it.waveHeight > 0.5 && it.wavePeriod > 5.0 })
        assertTrue(jump(page.subList(50, 100)) { it.waveHeight } < 0.1)
    }

    @Test
    fun aMissingModelGivesAutosPage() = runTest {
        val silent = mapOf("ncep_gfswave025" to 0, "gfs_seamless" to 0)
        val auto = FauxOpenMeteo(ends = silent).page(ForecastEngineConfig())
        FauxOpenMeteo(ends = silent).page(config(ForecastSite.ALLOSURF)).zip(auto).forEach { (a, b) -> assertSameNumbers(b, a, "modèle muet ${a.rawTime}") }
        // Une demande en panne ne vide pas la page non plus.
        val down = FauxOpenMeteo(broken = setOf("ncep_gfswave025", "ecmwf_ifs"))
        assertEquals(168, down.page(config(ForecastSite.ALLOSURF)).size)
        val windy = FauxOpenMeteo(broken = setOf("ecmwf_ifs")).page(config(ForecastSite.WINDY))
        assertEquals(FauxOpenMeteo(broken = setOf("ecmwf_ifs")).page(ForecastEngineConfig()).at(30).windSpeedKmh, windy.at(30).windSpeedKmh)
    }

    /** La case de GFS Wave la plus proche de Montalivet est à moitié sur la terre : un site la lit un peu au large, sur tous les écrans. */
    @Test
    fun aCellOnLandIsReadFurtherOut() = runTest {
        val spot = SurfDatabase.findSpotByName("Montalivet")!!
        val at = spot.latitude to spot.longitude
        fun meteo() = FauxOpenMeteo(landAt = mapOf("ncep_gfswave016" to at, "ncep_gfswave025" to at))
        for (site in listOf(ForecastSite.WINDGURU, ForecastSite.ALLOSURF, ForecastSite.YADUSURF)) {
            val meteo = meteo()
            val page = meteo.repository.getHybridForecast(at.first, at.second, config(site), meteo.today).hourly
            assertEquals(meteo.value("swell_wave_height", site.waves.first().apiParam, 30)!!, page.at(30).waveHeight, 1e-3, "$site")
            val other = SurfDatabase.findSpotByName("Capbreton")!!
            val lists = meteo().repository.fetchRegionScan(listOf(other.latitude to other.longitude, at), days = 2, today = meteo.today, config = config(site))
            page.zip(lists[1]!!).forEach { (a, b) -> assertSameNumbers(a, b, "$site ${a.rawTime}") }
        }
    }

    @Test
    fun everySeaPointBelongsToASpotOfTheCatalogue() {
        val names = SurfDatabase.getAllSpots().map { it.name }.toSet()
        for (line in SEA_POINTS.trim().lines()) {
            val (name, near, far) = line.split(';')
            assertTrue(name in names, name)
            val spot = SurfDatabase.findSpotByName(name)!!
            for (p in listOf(near, far).filter { it.isNotEmpty() }) {
                val (lat, lon) = p.split(',').map { it.toDouble() }
                assertTrue(distanceKm(spot.latitude, spot.longitude, lat, lon) < 60.0, line)
            }
        }
        assertNull(seaPointFor(WaveModel.ECMWF_WAM, 45.38, -1.16))
        assertNull(seaPointFor(WaveModel.GFS_WAVE, 10.0, -60.0))
    }

    @Test
    fun theChoiceIsKeptAndAnUnknownOneFallsBackToAuto() {
        val prefs = InMemoryKeyValueStore()
        assertEquals(ForecastEngineConfig(), loadEngineConfigFromPrefs(prefs))
        prefs.putString("forecast_site", "WINDY")
        assertEquals(ForecastSite.WINDY, loadEngineConfigFromPrefs(prefs).site)
        prefs.putString("forecast_site", "SITE_DISPARU")
        assertNull(loadEngineConfigFromPrefs(prefs).site)
    }

    /** Tant que Previmer et GEFS ne sont pas branchés, la page ne les donne pas comme source et dit ce qui est lu à la place. */
    @Test
    fun theCardNeverNamesASourceThatIsNotRead() {
        val yadusurf = ForecastSite.YADUSURF
        assertFalse("Previmer" in yadusurf.swellText || "MARC" in yadusurf.swellText)
        assertTrue("n'existe plus : ici on lit GFS" in yadusurf.how)
        val sf = ForecastSite.SURF_FORECAST
        assertEquals(WaveModel.GEFS_WAVE in sf.waves, sf.swellText == "GEFS")
        if (!GefsFile.ACTIVE) assertTrue("Ici on lit GFS" in sf.how)
    }

    /** « Perso » : un modèle de houle et un de vent ; l'ancien choix à la main le devient. */
    @Test
    fun persoIsKeptAndReplacesTheOldManualChoice() {
        val prefs = InMemoryKeyValueStore()
        prefs.putString("perso_wave", "ECMWF_WAM")
        prefs.putString("perso_wind", "GFS")
        assertEquals(ForecastEngineConfig(perso = PersoModels(WaveModel.ECMWF_WAM, PersoWind.GFS)), loadEngineConfigFromPrefs(prefs))
        val old = InMemoryKeyValueStore()
        old.putString("short_wave", "GFS_WAVE")
        old.putString("short_weather", "ECMWF_IFS")
        old.putBoolean("wave_consensus", false)
        assertEquals(ForecastEngineConfig(perso = PersoModels(WaveModel.GFS_WAVE, PersoWind.ECMWF)), loadEngineConfigFromPrefs(old))
        prefs.putString("forecast_site", "WINDY")
        assertNull(loadEngineConfigFromPrefs(prefs).perso)
    }

    /** La phrase de chaque site tient dans l'encart de la page Modèles, et tout est traduit. */
    @Test
    fun everyChoiceSaysHowItIsComputed() {
        val texts = ForecastSite.entries.map { it.how } + SURFLOG_HOW
        assertTrue(texts.all { it.length in 30..105 })
        try {
            I18n.language = "en"
            texts.forEach { assertNotEquals(it, tr(it)) }
        } finally { I18n.language = "fr" }
    }

    @Test
    fun theGefsFileIsReadHourByHour() {
        // Trois échéances de 3 h ; la direction passe par le nord (350, puis 10).
        val text = "surflog-gefs 1 1767222000 3 3 1767225600\n45 -1.25;200 30 -30;120 6 0;350 -340 0\n48 -5;100 0 0;100 0 0;270 0 0"
        val file = assertNotNull(GefsFile.parse(text))
        val seas = file.at(45.0, -1.0, utcOffsetS = 3600)
        assertEquals(7, seas.size)
        val first = seas.getValue(kotlinx.datetime.LocalDateTime(2026, 1, 1, 0, 0))
        assertEquals(2.0, first.swell.height, 1e-9)
        assertEquals(12.0, first.swell.period, 1e-9)
        val between = seas.getValue(kotlinx.datetime.LocalDateTime(2026, 1, 1, 1, 0))
        assertTrue(between.swell.height in 2.05..2.15)
        assertTrue(between.swell.direction > 350f || between.swell.direction < 10f, "direction ${between.swell.direction}")
        // Loin de toute case : rien, et Auto garde la place.
        assertTrue(file.at(30.0, -10.0, 0).isEmpty())
        // Un fichier abîmé ou coupé n'est pas lu.
        assertNull(GefsFile.parse(text.dropLast(4)))
        assertNull(GefsFile.parse("<html>404</html>"))
    }
}
