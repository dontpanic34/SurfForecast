package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.math.abs
import kotlin.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NouveauVueTest {
    private fun hour(h: Int, height: Double = 1.5, day: Int = 1) = HourlyUiModel(
        timeFormatted = "$h h", rawTime = LocalDateTime(2027, 1, day, h, 0), waveHeight = height, wavePeriod = 12.0, waveDirection = 280f,
        energyKj = 400, windSpeedKmh = 10, windDirectionStr = "E", weatherCode = 0, temperature = 10
    )

    @Test
    fun lesFavorisMontrentLHeureEnCours() {
        val hours = (0..23).map { hour(it) }
        assertEquals(9, currentHourOf(hours, LocalDateTime(2027, 1, 1, 9, 40))?.rawTime?.hour)
        assertEquals(22, currentHourOf(hours, LocalDateTime(2027, 1, 1, 22, 0))?.rawTime?.hour)
        assertEquals(null, currentHourOf(hours, LocalDateTime(2027, 1, 2, 9, 0)))
    }

    private fun session(board: Long, minutes: Int) = SurfSessionWithRelations(
        SurfSession(id = board * 1000 + minutes, startTime = 0, endTime = minutes * 60_000L, microSpotId = 1, quiverId = board, conditionId = 1, rating = 3),
        MicroSpot(1, "Montalivet", "Plage"),
        QuiverBoard(board, "p$board", "fish", "", ""),
        ConditionSnapshot(
            energyKj = 400, waveHeight = 1.5, wavePeriod = 12.0, waveDirection = 280, windSpeedKmh = 10, windDirection = 90,
            tideCoeff = null, isNearHighTide = false
        )
    )

    @Test
    fun laPlancheLaPlusSurfee() {
        val most = mostSurfed(listOf(session(1, 60), session(2, 30), session(2, 30), session(3, 200)))!!
        assertEquals(listOf("P2"), most.names)
        assertEquals(2, most.count)
        assertEquals(4, most.total)
        // À égalité de sessions, le temps dans l'eau ; à égalité de tout, les deux.
        assertEquals(listOf("P3"), mostSurfed(listOf(session(1, 60), session(3, 200)))!!.names)
        assertEquals(listOf("P1", "P2"), mostSurfed(listOf(session(1, 60), session(2, 60)))!!.names)
        assertEquals(null, mostSurfed(emptyList()))
    }

    @Test
    fun laCarteDeLEncart() {
        val (w, h) = 398f to 420f
        val start = startSceneMap(45.38, -1.15, w, h)
        val geo = MapFrameGeo(start, w, h)
        // 23 degrés de large, le spot près du bord droit, le large à sa gauche.
        assertTrue(abs(geo.lon(w) - geo.lon(0f) - 23.0) < 0.01)
        assertTrue(abs(geo.px(mercatorX(-1.15)) / w - 0.88f) < 0.01f)
        // La vue reste dans les photos.
        val west = MapFrameGeo(clampSceneMap(start.copy(x = 0.0), w, h), w, h)
        assertTrue(abs(west.lon(0f) + 44.0) < 0.01)
    }

    @Test
    fun laVueNouveauPourTousUneSeuleFois() {
        val kept = HashMap<String, Any>()
        val store = object : KeyValueStore {
            override fun getString(key: String, default: String?) = kept[key] as? String ?: default
            override fun putString(key: String, value: String?) { if (value != null) kept[key] = value }
            override fun getInt(key: String, default: Int) = kept[key] as? Int ?: default
            override fun putInt(key: String, value: Int) { kept[key] = value }
            override fun getBoolean(key: String, default: Boolean) = kept[key] as? Boolean ?: default
            override fun putBoolean(key: String, value: Boolean) { kept[key] = value }
            override fun contains(key: String) = key in kept
            override fun remove(key: String) { kept.remove(key) }
        }
        // Une appli installée en vue Classique passe à Nouveau ; le retour à Classique est ensuite gardé.
        store.putInt("simple_view", 0)
        assertEquals(1, startView(store))
        store.putInt("simple_view", 0)
        assertEquals(0, startView(store))
    }

    @Test
    fun laProchaineMareeEtLesDeuxSuivantes() {
        val day = listOf(TideMark(7.2f, true), TideMark(1f, false), TideMark(13.4f, false), TideMark(19.6f, true))
        assertEquals(listOf(13.4f, 19.6f), nextTides(day, 9f).take(2).map { it.hour })
        // Après la dernière connue : environ 6 h 12 plus tard, haute et basse en alternance.
        val late = nextTides(day, 20f)
        assertEquals(3, late.size)
        assertEquals(listOf(false, true, false), late.map { it.high })
        assertTrue(abs(late.first().hour - 25.81f) < 0.01f)
        assertEquals(emptyList(), nextTides(emptyList(), 9f))
    }

    @Test
    fun leLeverTombeASaMinuteDansLaCaseDeSonHeure() {
        val hours = (0..23).map { hour(it) }
        val cells = hours.indices.map { TimeCell(it, it, false) }
        // « 9 h » est au milieu de sa case : 8 h 43 y tombe un peu après le début (8 h 30).
        assertTrue(abs(midFraction(cells, hours, 9.0) * 24 - 9.5f) < 0.001f)
        assertTrue(abs(midFraction(cells, hours, 8 + 43 / 60.0) * 24 - (9 + 13 / 60f)) < 0.001f)
        assertTrue(abs(midFraction(cells, hours, 17.5) * 24 - 18f) < 0.001f)
    }


    @Test
    fun laPageTientSurUnPetitEcran() {
        // Grand écran : rien ne change.
        val large = SoloSizes(300f, 118f, 94f, 118f)
        assertEquals(large, fitSizes(512f, large))
        // Écran bas : les courbes rendent de la place à l'image, et la somme reste celle de l'écran.
        val low = fitSizes(250f, SoloSizes(250f - 118f - 94f, 118f, 94f, 118f))
        assertTrue(low.scene >= 100f && low.curves < 118f && low.week < 94f)
        assertTrue(abs(low.scene + low.curves + low.week - 250f) < 0.5f)
    }

    @Test
    fun laBoueeDansLEncart() {
        val b = BuoyReading(Buoy("03302", "Cap Ferret", 44.65, -1.45), 43, 1.92, 2.8, 11.2, 280, LocalDateTime(2027, 1, 1, 13, 0))
        val now = Instant.parse("2027-01-01T14:30:00Z")
        val (name, values) = buoyCorner(b, now, TimeZone.UTC)
        assertTrue(name.contains("Cap Ferret"))
        assertEquals("1,9 m · 11 s · 13 h", values)
        assertEquals(tr("pas de relevé"), buoyCorner(b, Instant.parse("2027-01-02T02:00:00Z"), TimeZone.UTC).second)
    }


    @Test
    fun leWidgetEtLaBandeOntLesMemesMarees() {
        val date = { d: Int -> kotlinx.datetime.LocalDate(2027, 1, d) }
        val days = mapOf(
            date(1) to DailyTideInfo(coefficient = 47, extrema = listOf(MareeExtremum("PM", "05:30"), MareeExtremum("BM", "11:45"), MareeExtremum("PM", "17:57"))),
            date(2) to DailyTideInfo(coefficient = 45, extrema = listOf(MareeExtremum("BM", "00:46"), MareeExtremum("PM", "06:40")))
        )
        // Après la dernière marée du jour : la vraie du lendemain, avec son coefficient.
        val next = nextTides(tideSeries(days, date(1)), 21f).first()
        assertTrue(abs(next.hour - (24f + 46 / 60f)) < 0.001f)
        assertEquals(45, days[tideDay(date(1), next)]?.coefficient)
        val store = object : KeyValueStore {
            override fun getString(key: String, default: String?) = if (key == "app_language_v2") "fr" else default
            override fun putString(key: String, value: String?) {}
            override fun getInt(key: String, default: Int) = default
            override fun putInt(key: String, value: Int) {}
            override fun getBoolean(key: String, default: Boolean) = default
            override fun putBoolean(key: String, value: Boolean) {}
            override fun contains(key: String) = false
            override fun remove(key: String) {}
        }
        val hours = (0..23).map { hour(it) }
        val now = LocalDateTime(2027, 1, 1, 21, 5)
        val model = widgetModel(store, "Montalivet", hours, days, now, TimeZone.UTC)!!
        val shown = model.nextTides(now.toInstant(TimeZone.UTC).toEpochMilliseconds())
        assertEquals("00:46", shown.first().clock)
        assertEquals(45, shown.first().coef)
        assertEquals("1,5 m · 12 s", model.swell)
        assertEquals(model, WidgetModel.decode(model.encode()))
    }


    @Test
    fun lHeureLaPlusProcheNeChangePasDeJour() {
        assertEquals(LocalDateTime(2027, 1, 1, 11, 0), nearestHour(LocalDateTime(2027, 1, 1, 10, 44)))
        assertEquals(LocalDateTime(2027, 1, 1, 23, 0), nearestHour(LocalDateTime(2027, 1, 1, 23, 40)))
    }

}
