package com.surfcast.surfforecast

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Nettoyage des pics en double côté Android, avec un DAO en mémoire (la vraie base SQLite n'est pas lancée ici). */
class SessionLogRoomStoreTest {

    private class FakeDao : SessionLogDao {
        val pics = mutableListOf<MicroSpotEntity>()
        val sessions = mutableListOf<SurfSessionEntity>()

        override suspend fun insertMicroSpot(spot: MicroSpotEntity): Long {
            val id = (pics.maxOfOrNull { it.id } ?: 0L) + 1
            pics += spot.copy(id = id)
            return id
        }
        override suspend fun updateMicroSpot(spot: MicroSpotEntity) { pics.replaceAll { if (it.id == spot.id) spot else it } }
        override suspend fun allMicroSpots() = pics.toList()
        override suspend fun moveSessionsToMicroSpot(replacedId: Long, keptId: Long) {
            sessions.replaceAll { if (it.microSpotId == replacedId) it.copy(microSpotId = keptId) else it }
        }
        override suspend fun deleteMicroSpotById(id: Long) {
            // Comme la clé étrangère de la vraie base : impossible tant qu'une session utilise le pic.
            check(sessions.none { it.microSpotId == id })
            pics.removeAll { it.id == id }
        }
        override fun getMicroSpotsForSpot(parentSpotName: String): Flow<List<MicroSpotEntity>> =
            flow { emit(pics.filter { it.parentSpotName == parentSpotName }) }

        override suspend fun insertQuiverBoard(board: QuiverBoardEntity): Long = error("inutile")
        override suspend fun updateQuiverBoard(board: QuiverBoardEntity) = error("inutile")
        override suspend fun deleteQuiverBoard(board: QuiverBoardEntity) = error("inutile")
        override suspend fun insertCondition(condition: ConditionSnapshotEntity): Long = error("inutile")
        override suspend fun insertSession(session: SurfSessionEntity): Long = error("inutile")
        override fun getAllQuiverBoards(): Flow<List<QuiverBoardEntity>> = error("inutile")
        override suspend fun updateSession(session: SurfSessionEntity) = error("inutile")
        override suspend fun deleteSessionById(id: Long) = error("inutile")
        override suspend fun deleteOrphanCondition(id: Long) = error("inutile")
        override suspend fun conditionIdOfSession(id: Long): Long? = error("inutile")
        override fun getReferenceSessions(minRating: Int): Flow<List<SurfSessionWithRelationsEntity>> = error("inutile")
        override fun getAllSessions(): Flow<List<SurfSessionWithRelationsEntity>> = error("inutile")
    }

    private fun session(id: Long, picId: Long) = SurfSessionEntity(
        id = id, startTime = id, endTime = id + 1, microSpotId = picId, quiverId = 1, conditionId = 1, rating = 4
    )

    @Test
    fun existingDuplicatesAreMergedAndSessionsKept() = runTest {
        val dao = FakeDao()
        repeat(40) { dao.insertMicroSpot(MicroSpotEntity(parentSpotName = "Montalivet", name = "Montalivet")) }
        dao.sessions += listOf(session(1, 1), session(2, 17), session(3, 40))

        val pics = SessionLogRoomStore(dao).getMicroSpotsForSpot("Montalivet").first()

        assertEquals(listOf(1L), pics.map { it.id })
        assertEquals(listOf(1L, 2L, 3L), dao.sessions.map { it.id })
        assertEquals(listOf(1L, 1L, 1L), dao.sessions.map { it.microSpotId })
    }

    @Test
    fun samePicIsNeverInsertedTwice() = runTest {
        val dao = FakeDao()
        val store = SessionLogRoomStore(dao)
        val first = store.insertMicroSpot(MicroSpot(parentSpotName = "Montalivet", name = "Montalivet"))
        assertEquals(first, store.insertMicroSpot(MicroSpot(parentSpotName = "Montalivet", name = "montalivet")))
        assertEquals(1, dao.pics.size)
    }

    /** Une colonne oubliée dans la lecture jointe revient vide sans aucune erreur (c'était le cas de la note prévue). */
    @Test
    fun everySavedColumnIsReadBack() {
        fun missing(prefix: String, entity: Class<*>) = entity.declaredFields
            .filterNot { it.isSynthetic || java.lang.reflect.Modifier.isStatic(it.modifiers) }
            .map { " AS $prefix${it.name}" }
            .filterNot { Regex(Regex.escape(it) + "\\b").containsMatchIn(SESSION_WITH_RELATIONS_SELECT) }
        assertEquals(emptyList(), missing("spot_", MicroSpotEntity::class.java))
        assertEquals(emptyList(), missing("quiver_", QuiverBoardEntity::class.java))
        assertEquals(emptyList(), missing("cond_", ConditionSnapshotEntity::class.java))
    }
}
