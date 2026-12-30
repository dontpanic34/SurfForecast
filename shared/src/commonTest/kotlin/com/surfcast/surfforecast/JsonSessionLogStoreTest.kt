package com.surfcast.surfforecast

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JsonSessionLogStoreTest {

    private val condition = ConditionSnapshot(
        energyKj = 300, waveHeight = 1.4, wavePeriod = 12.0, waveDirection = 280,
        windSpeedKmh = 5, windDirection = 90, tideCoeff = 93, isNearHighTide = true
    )

    @Test
    fun sessionsArePersistedWithTheirRelations() = runTest {
        val prefs = InMemoryKeyValueStore()
        val store = JsonSessionLogStore(prefs)
        val board = store.insertQuiverBoard(QuiverBoard(model = "Fish 5'8", family = "twin", lengthLitrage = "32L", finSetup = "twin"))
        val spot = store.insertMicroSpot(MicroSpot(parentSpotName = "Soulac", name = "Plage centrale"))
        store.logSession(1_000, 2_000, spot, board, condition, 5, "Glassy", null)
        store.logSession(3_000, 4_000, spot, board, condition, 2, null, null)

        // Relu depuis le stockage, comme après un rechargement de la page.
        val reloaded = JsonSessionLogStore(prefs)
        val all = reloaded.getAllSessions().first()
        assertEquals(listOf(3_000L, 1_000L), all.map { it.session.startTime })
        assertEquals("Plage centrale", all.last().microSpot.name)
        assertEquals(1, reloaded.getReferenceSessions(4).first().size)
        assertEquals(listOf("Plage centrale"), reloaded.getMicroSpotsForSpot("Soulac").first().map { it.name })
    }

    @Test
    fun editedBoardKeepsItsIdAndItsSessions() = runTest {
        val prefs = InMemoryKeyValueStore()
        val store = JsonSessionLogStore(prefs)
        val boardId = store.insertQuiverBoard(QuiverBoard(model = "Fish", family = "fish", lengthLitrage = "5'8 x 20 x 2 1/2", finSetup = "twin"))
        val spotId = store.insertMicroSpot(MicroSpot(parentSpotName = "Soulac", name = "Nord"))
        store.logSession(1_000, 2_000, spotId, boardId, condition, 4, null, null)
        val board = store.getAllQuiverBoards().first().single()
        store.updateQuiverBoard(board.copy(model = "Fish 2", volumeL = 31.5, volumeEstimated = false))
        val reloaded = JsonSessionLogStore(prefs)
        val boards = reloaded.getAllQuiverBoards().first()
        assertEquals(listOf("Fish 2"), boards.map { it.model })
        assertEquals(boardId, boards.single().id)
        assertEquals(31.5, boards.single().volumeL)
        assertEquals("Fish 2", reloaded.getAllSessions().first().single().quiverBoard.model)
    }

    @Test
    fun oldTabDoesNotEraseWhatAnotherTabSaved() = runTest {
        val prefs = InMemoryKeyValueStore()
        val first = JsonSessionLogStore(prefs)
        val board = first.insertQuiverBoard(QuiverBoard(model = "Fish", family = "fish", lengthLitrage = "5'8", finSetup = "twin"))
        val spot = first.insertMicroSpot(MicroSpot(parentSpotName = "Soulac", name = "Nord"))
        // L'onglet ouvert depuis longtemps a lu le journal avant les ajouts de l'autre.
        val oldTab = JsonSessionLogStore(prefs)
        first.logSession(1_000, 2_000, spot, board, condition, 4, "nouvel onglet", null)
        oldTab.logSession(3_000, 4_000, spot, board, condition, 3, "vieil onglet", null)
        val all = JsonSessionLogStore(prefs).getAllSessions().first()
        assertEquals(listOf("vieil onglet", "nouvel onglet"), all.map { it.session.comment })
        assertEquals(2, all.map { it.session.id }.toSet().size)
        assertEquals(2, oldTab.getAllSessions().first().size)
        // Une planche supprimée ailleurs mais encore choisie ici : la session reste visible.
        val gun = oldTab.insertQuiverBoard(QuiverBoard(model = "Gun", family = "gun", lengthLitrage = "7'2", finSetup = "thruster"))
        val other = JsonSessionLogStore(prefs)
        other.deleteQuiverBoard(other.getAllQuiverBoards().first().first { it.id == gun })
        oldTab.logSession(5_000, 6_000, spot, gun, condition, 5, "gun", null)
        assertEquals("Gun", JsonSessionLogStore(prefs).getAllSessions().first().first().quiverBoard.model)
    }

    @Test
    fun sessionCanBeEditedThenDeleted() = runTest {
        val prefs = InMemoryKeyValueStore()
        val store = JsonSessionLogStore(prefs)
        val boardId = store.insertQuiverBoard(QuiverBoard(model = "Fish", family = "fish", lengthLitrage = "5'8", finSetup = "twin"))
        val spotId = store.insertMicroSpot(MicroSpot(parentSpotName = "Soulac", name = "Nord"))
        store.logSession(1_000, 2_000, spotId, boardId, condition, 4, "avant", null)
        val s = store.getAllSessions().first().single().session
        store.updateSession(s.copy(rating = 15, comment = "après", endTime = 5_000))
        val edited = JsonSessionLogStore(prefs).getAllSessions().first().single().session
        assertEquals("après", edited.comment); assertEquals(15, edited.rating); assertEquals(5_000L, edited.endTime); assertEquals(s.id, edited.id)
        store.deleteSession(s.id)
        assertTrue(JsonSessionLogStore(prefs).getAllSessions().first().isEmpty())
        // La planche, libérée, peut maintenant être supprimée.
        store.deleteQuiverBoard(store.getAllQuiverBoards().first().single())
    }

    @Test
    fun boardUsedBySessionCannotBeDeleted() = runTest {
        val store = JsonSessionLogStore(InMemoryKeyValueStore())
        val boardId = store.insertQuiverBoard(QuiverBoard(model = "Longboard", family = "longboard", lengthLitrage = "9'2", finSetup = "single"))
        val spotId = store.insertMicroSpot(MicroSpot(parentSpotName = "Soulac", name = "Nord"))
        store.logSession(1_000, 2_000, spotId, boardId, condition, 4, null, null)
        val board = store.getAllQuiverBoards().first().single()
        assertFailsWith<IllegalStateException> { store.deleteQuiverBoard(board) }
    }

    @Test
    fun exportedJournalCanBeRestoredIntoAnotherStore() = runTest {
        val source = JsonSessionLogStore(InMemoryKeyValueStore())
        val board = source.insertQuiverBoard(QuiverBoard(model = "Fish", family = "twin", lengthLitrage = "32L", finSetup = "twin"))
        val spot = source.insertMicroSpot(MicroSpot(parentSpotName = "Soulac", name = "Plage centrale"))
        source.logSession(1_000, 2_000, spot, board, condition, 5, "Glassy", null)

        val target = JsonSessionLogStore(InMemoryKeyValueStore())
        assertTrue(target.importJson(source.exportJson()))
        assertEquals("Glassy", target.getAllSessions().first().single().session.comment)
    }

    @Test
    fun unreadableBackupLeavesJournalUntouched() = runTest {
        val store = JsonSessionLogStore(InMemoryKeyValueStore())
        store.insertQuiverBoard(QuiverBoard(model = "Fish", family = "twin", lengthLitrage = "32L", finSetup = "twin"))
        assertFalse(store.importJson("pas du json"))
        assertFalse(store.importJson("{}"))
        assertEquals(1, store.getAllQuiverBoards().first().size)
    }

    // Journal tel qu'il a pu être enregistré avec le bug : 40 pics « Montalivet », des sessions sur plusieurs d'entre eux.
    private fun journalWithDuplicates(): String {
        val pics = (1..40).joinToString(",") { id ->
            val extra = if (id == 7) ""","tidePhase":"falling","minHeight":1.0,"notes":"banc nord"""" else ""
            """{"id":$id,"parentSpotName":"Montalivet","name":"Montalivet"$extra}"""
        }
        val sessions = listOf(1, 7, 40).joinToString(",") {
            """{"id":${100 + it},"startTime":$it,"endTime":${it + 1},"microSpotId":$it,"quiverId":50,"conditionId":60,"rating":4}"""
        }
        return """{"boards":[{"id":50,"model":"Fish","family":"twin","lengthLitrage":"32L","finSetup":"twin"}],""" +
            """"microSpots":[$pics,{"id":41,"parentSpotName":"Soulac","name":"Montalivet"}],""" +
            """"conditions":[{"id":60,"energyKj":300,"waveHeight":1.4,"wavePeriod":12.0,"waveDirection":280,""" +
            """"windSpeedKmh":5,"windDirection":90,"tideCoeff":93,"isNearHighTide":true}],"sessions":[$sessions],"nextId":200}"""
    }

    private suspend fun assertCleaned(store: JsonSessionLogStore) {
        val pic = store.getMicroSpotsForSpot("Montalivet").first().single()
        assertEquals(1L, pic.id)
        assertEquals("falling", pic.tidePhase)
        assertEquals(1.0, pic.minHeight)
        assertEquals("banc nord", pic.notes)
        // Même nom sur un autre spot : ce n'est pas un double.
        assertEquals(41L, store.getMicroSpotsForSpot("Soulac").first().single().id)
        val sessions = store.getAllSessions().first()
        assertEquals(listOf(140L, 107L, 101L), sessions.map { it.session.id })
        assertTrue(sessions.all { it.session.microSpotId == 1L })
    }

    @Test
    fun duplicatePicsAreMergedOnLoadWithoutLosingSessions() = runTest {
        val prefs = InMemoryKeyValueStore()
        prefs.putString("session_log_json", journalWithDuplicates())
        assertCleaned(JsonSessionLogStore(prefs))
        // Le nettoyage est bien enregistré.
        assertCleaned(JsonSessionLogStore(prefs))
    }

    @Test
    fun duplicatePicsAreMergedOnImport() = runTest {
        val store = JsonSessionLogStore(InMemoryKeyValueStore())
        assertTrue(store.importJson(journalWithDuplicates()))
        assertCleaned(store)
    }

    @Test
    fun samePicIsNeverInsertedTwice() = runTest {
        val store = JsonSessionLogStore(InMemoryKeyValueStore())
        val ids = listOf("Montalivet", "Montalivet", " montalivet ").map { store.insertMicroSpot(MicroSpot(parentSpotName = "Montalivet", name = it)) }
        assertEquals(1, ids.distinct().size)
        assertEquals(1, store.getMicroSpotsForSpot("Montalivet").first().size)
    }
}
