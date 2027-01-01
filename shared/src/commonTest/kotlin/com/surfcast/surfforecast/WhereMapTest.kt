package com.surfcast.surfforecast

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WhereMapTest {
    /** Deux grilles de 4 x 4 points couvrant tout : [value] donne le code de chaque point à chaque pas. */
    private fun file(kind: String, mask: String = "1".repeat(16), value: (Int, Int, Int) -> Int): String {
        val vars = if (kind == "vagues") 3 else 2
        val sea = mask.indices.filter { mask[it] == '1' }
        val rows = (0 until vars).map { v ->
            sea.joinToString("") { i ->
                var before = 0
                (0 until 4).joinToString("") { t -> val c = value(v, i, t); val d = ((c - before) % 94 + 94) % 94; before = c; (33 + d).toChar().toString() }
            }
        }
        val grids = listOf("eu 24 -30 12 4 4 $mask", "atl -40 -90 30 4 4 $mask")
        return (listOf("surflog-carte 1 $kind moyenne 1000000 3 4 1000500") + grids + rows + rows).joinToString("\n") + "\n"
    }

    @Test
    fun lHeureDuReleveEstCourte() {
        val made = LocalDateTime(2027, 1, 1, 9, 47).toInstant(TimeZone.UTC).epochSeconds
        assertEquals("Update : 9h47", updateNote(made, LocalDateTime(2027, 1, 1, 15, 0), TimeZone.UTC))
        assertEquals("Update : hier 9h47", updateNote(made, LocalDateTime(2027, 1, 2, 1, 0), TimeZone.UTC))
    }

    @Test
    fun leFichierSeLitAvecSesCodesEtSesHeures() {
        // 2,4 m, direction 284° (code 71), 12 s (code 48) ; la hauteur gagne 0,1 m par pas.
        val g = assertNotNull(SeaGrid.parse(file("vagues") { v, _, t -> if (v == 0) 24 + t else if (v == 1) 71 else 48 }))
        assertEquals(2.4f, g.at(1_000_000.0).read(SeaVar.AMOUNT, 45.0, -5.0), 1e-4f)
        assertEquals(2.5f, g.at(1_000_000.0 + 3 * 3600).read(SeaVar.AMOUNT, 45.0, -5.0), 1e-3f)
        assertEquals(2.45f, g.at(1_000_000.0 + 1.5 * 3600).read(SeaVar.AMOUNT, 10.0, -50.0), 1e-3f)
        assertEquals(12f, g.at(1_000_000.0).read(SeaVar.PERIOD, 45.0, -5.0), 1e-4f)
        // Houle de 284° : elle va vers l'est et un peu vers le sud, donc vers la droite et un peu vers le bas de l'écran.
        assertEquals(14f, g.at(1_000_000.0).heading(45.0, -5.0), .1f)
        // Avant le début ou après la fin : la première ou la dernière heure.
        assertEquals(2.4f, g.at(0.0).read(SeaVar.AMOUNT, 45.0, -5.0), 1e-3f)
        assertEquals(2.7f, g.at(1e9).read(SeaVar.AMOUNT, 45.0, -5.0), 1e-3f)
        assertEquals(6.35f, SeaLayer.amountOf(61, true), 1e-4f)
        assertEquals(63f, SeaLayer.amountOf(61, false), 1e-4f)
    }

    @Test
    fun laTerrePrendLaMoyenneDeSesVoisinesEtUnFichierCasseEstRefuse() {
        val mask = "1111101111111111"
        val g = assertNotNull(SeaGrid.parse(file("vent", mask) { v, _, _ -> if (v == 0) 30 else 0 }))
        assertEquals(30f, g.at(1_000_000.0).read(SeaVar.AMOUNT, 36.0, -18.0), 1e-3f)
        assertNull(SeaGrid.parse("<html>404</html>"))
        assertNull(SeaGrid.parse(file("vent") { _, _, _ -> 1 }.dropLast(5)))
        assertNull(SeaGrid.parse(""))
    }

    private fun sloped(): MapField {
        // La houle grossit vers le nord : des lignes presque horizontales.
        val g = SeaGrid.parse(file("vagues") { v, i, _ -> if (v == 0) 10 + 15 * (i / 4) else 50 })!!
        val all = SeaMask(1, 1, booleanArrayOf(true), 0.0, 1.0, 0.0, 1.0)
        return MapField(MapFrameGeo(SeaMapView(mercatorX(-9.0), mercatorY(42.0), 4.6), 390f, 780f), MapMode.SWELL, g.at(1_000_000.0), all)
    }

    @Test
    fun lesContoursPassentParLaBonneValeurEtSeparentLesZones() {
        val f = sloped()
        assertTrue(f.lines.isNotEmpty())
        for (l in f.lines) for (k in 0 until l.size) {
            val x = l.points[2 * k]
            val y = l.points[2 * k + 1]
            if (x in 0f..390f && y in 0f..780f) assertTrue(abs(f.at(x, y) - l.value) < .05f, "${l.value} ${f.at(x, y)}")
        }
        val zone = f.zoneAt(195f, 400f)
        val here = f.at(195f, 400f)
        assertFalse(zone.outside)
        assertTrue(zone.min <= here && here <= zone.max)
        assertTrue(f.lines.any { f.touches(it, zone) })
        // Rien en mer : aucune ligne, et le voile ne couvre rien.
        val dry = MapField(f.geo, MapMode.SWELL, SeaGrid.parse(file("vagues") { v, i, _ -> if (v == 0) 10 + 15 * (i / 4) else 50 })!!.at(1_000_000.0), null)
        assertTrue(dry.lines.isEmpty())
    }

    @Test
    fun lesCouleursSuiventLesPaliers() {
        assertEquals(0x181943, MapMode.SWELL.tone(0f))
        assertEquals(0xFD9D27, MapMode.SWELL.tone(3f))
        assertEquals(0x401047, MapMode.SWELL.tone(30f))
        assertEquals(0x454545, MapMode.WIND.tone(0f))
        MapMode.entries.forEach { assertEquals(it.stops.size, it.colors.size) }
        assertEquals(10, MapMode.SWELL.nearestStop(3.2f))
    }

    @Test
    fun lesEtiquettesNeSeRecouvrentPas() {
        val room = MapRoom(360f, listOf(Box4(0f, 0f, 360f, 80f)))
        val boxes = (0..30).mapNotNull { room.place(180f + it % 3, 200f + it * 9f, 90f, 25f, listOf("g", "d", "h", "b")) }
        assertTrue(boxes.size > 3)
        boxes.forEachIndexed { i, a ->
            assertTrue(a.l >= 3 && a.r <= 357)
            boxes.drop(i + 1).forEach { assertFalse(a.hits(it)) }
        }
        assertNull(room.place(10f, 40f, 90f, 25f, listOf("g", "d")))
    }

    @Test
    fun lesSecteursOntLeursSpotsEtLesSeptDAquitaineOuvrentLeurPage() {
        assertEquals(20, MAP_SECTORS.size)
        MAP_SECTORS.forEach { assertTrue(it.spots.isNotEmpty(), it.id) }
        SURF_SECTORS.forEach { s -> assertEquals(s.spots.map { it.name }, MAP_SECTORS.single { it.id == s.id }.spots.map { it.name }) }
        MAP_SECTORS.forEach { assertEquals(it.country == "France", it.photo == null, it.id) }
        assertEquals("sud-medoc", nearestSector(mercatorX(-1.205), mercatorY(44.998)).first.id)
        assertEquals(7, MAP_LANDMARKS.size)
        assertEquals(31, MAP_SPOTS.size)
        // Chaque pays a au moins trois spots à comparer, et chaque spot montré a un secteur de son pays.
        MAP_COUNTRIES.forEach { c -> assertTrue(MAP_SPOTS.count { it.country == c.name } >= 3) }
        MAP_SPOTS.forEach { assertEquals(it.country, it.sector.country, it.name) }
    }

    @Test
    fun lesVuesMontrentLeBonNiveauEtRestentDansLesPhotos() {
        for ((w, h) in listOf(360f to 640f, 412f to 915f, 520f to 1000f)) {
            assertEquals(0, clampView(oceanView(), w, h).level)
            assertEquals(1, clampView(europeView(h), w, h).level)
            MAP_COUNTRIES.forEach { c ->
                val v = clampView(countryView(c, h), w, h)
                assertEquals(2, v.level)
                assertEquals(c.name, countryAt(v).name)
            }
            MAP_SECTORS.forEach { s ->
                val v = clampView(sectorView(s, w, h), w, h)
                assertEquals(3, v.level)
                assertEquals(s.country, countryAt(v).name, s.id)
                assertEquals(s.id, nearestSector(v.x + 45 / v.scale, v.y - 30 / v.scale).first.id)
            }
        }
    }

    @Test
    fun lesPhotosDeLIgnSontDemandeesEnFranceSeulement() {
        assertTrue(inFrance(45.0, -1.2))
        assertTrue(inFrance(43.48, -1.55))
        assertTrue(inFrance(47.8, -4.35))
        assertFalse(inFrance(43.32, -1.98))
        assertFalse(inFrance(43.29, -2.17))
        assertFalse(inFrance(39.3, -9.4))
    }

    @Test
    fun lImageEstUnPngLisible() {
        val png = MapImage(3, 2, IntArray(6) { 0x80102030.toInt() }).png()
        assertEquals(listOf(0x89, 0x50, 0x4E, 0x47), png.take(4).map { it.toInt() and 255 })
        // Somme de contrôle connue du bloc final, et tailles des blocs.
        assertEquals(listOf(0xAE, 0x42, 0x60, 0x82), png.takeLast(4).map { it.toInt() and 255 })
        assertEquals(8 + 25 + 12 + 2 + 5 + 2 * 13 + 4 + 12, png.size)
    }

    private fun hour(h: Int, voices: List<ModelVoice> = emptyList(), winds: List<ModelVoice> = emptyList()) = HourlyUiModel(
        timeFormatted = "$h:00", rawTime = LocalDateTime(2027, 1, 1, h, 0), waveHeight = 1.8, wavePeriod = 12.0, waveDirection = 280f,
        energyKj = 1000, windSpeedKmh = 8, windDirectionStr = "E", weatherCode = 0, temperature = 12, shoreHeight = 1.3,
        waveVoices = voices, windVoiceList = winds
    )

    @Test
    fun laCarteMontreLaMemeTailleQueLApplicationEtUnModeleSeulAuChoix() {
        val hours = (0..23).map { hour(it, listOf(ModelVoice("GFS", 2.4, 14.0, 300f, shore = 1.7)), listOf(ModelVoice("ICON", 20.0, direction = 270f))) }
        val conditions = SpotConditions({ if (it == "Lacanau") hours else null }, { 280 })
        val day = LocalDate(2027, 1, 1)
        val c = assertNotNull(conditions.at("Lacanau", day, 10, "Moyenne", "Moyenne"))
        assertEquals(hours[10].shownHeight, c.heightM)
        assertFalse(c.offshore)
        assertEquals("offshore", c.windWords)
        val alone = assertNotNull(conditions.at("Lacanau", day, 10, "GFS", "ICON"))
        assertEquals(1.7, alone.heightM)
        assertEquals(14.0, alone.periodS)
        assertEquals("onshore", alone.windWords)
        assertTrue(alone.stars < c.stars)
        // Un modèle qui ne dit rien à cette heure, un spot pas encore chargé : rien, jamais le chiffre d'un autre.
        assertNull(conditions.at("Lacanau", day, 10, "ECMWF", "Moyenne"))
        assertNull(conditions.at("Somo", day, 10, "Moyenne", "Moyenne"))
    }

    @Test
    fun laHouleDuLargeArriveAuSpotQuiEstSurSaRoute() {
        // De 48 N 20 O à Lacanau : environ 1 460 km, vers l'est-sud-est ; 15 s de pic = 42 km/h.
        fun go(toward: Double, peak: Double, isSea: (Double, Double) -> Boolean = { _, _ -> true }) = SwellArrival.hours(48.0, -20.0, 44.98, -1.2, toward, peak, isSea)
        assertEquals(34.5, assertNotNull(go(100.0, 15.0)), 1.0)
        assertEquals(assertNotNull(go(100.0, 15.0)), assertNotNull(go(460.0, 15.0)), 1e-6)
        assertNull(go(150.0, 15.0), "elle va vers le sud")
        assertNull(go(280.0, 15.0), "elle s'éloigne")
        assertNull(go(100.0, 9.0), "trop courte")
        assertNull(SwellArrival.hours(30.0, -60.0, 44.98, -1.2, 60.0, 15.0) { _, _ -> true }, "trop loin")
        assertNull(SwellArrival.hours(44.9, -1.9, 44.98, -1.2, 80.0, 15.0) { _, _ -> true }, "déjà là")
        assertNull(go(100.0, 15.0) { _, lon -> lon !in -11.0..-10.0 }, "une terre entre les deux")
        assertNotNull(go(100.0, 15.0) { _, lon -> lon !in -11.0..-10.85 }, "une petite île")
        assertNotNull(go(100.0, 15.0) { _, lon -> lon < -1.4 }, "la côte du spot")
    }
}
