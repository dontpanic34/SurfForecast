package com.surfcast.surfforecast

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Journal de bord stocké en JSON dans un KeyValueStore (localStorage dans le navigateur,
 * où Room n'existe pas). Mêmes règles que la base Room : ids auto-incrémentés, planche
 * non supprimable si une session l'utilise.
 */
class JsonSessionLogStore(private val prefs: KeyValueStore) : SessionLogStore {

    @Serializable
    private data class Data(
        val boards: List<QuiverBoard> = emptyList(),
        val microSpots: List<MicroSpot> = emptyList(),
        val conditions: List<ConditionSnapshot> = emptyList(),
        val sessions: List<SurfSession> = emptyList(),
        val nextId: Long = 1
    )

    private val json = Json { ignoreUnknownKeys = true }
    private val state = MutableStateFlow(load() ?: Data())

    /**
     * Le journal tel qu'il est enregistré maintenant. À relire avant chaque écriture : un autre onglet a pu le changer
     * depuis, et repartir de la copie en mémoire effacerait ses sessions. Enregistrement absent ou illisible : la copie en mémoire.
     */
    private fun latest(): Data = load() ?: state.value

    private fun load(): Data? {
        val stored = prefs.getString(KEY, null)
            ?.let { runCatching { json.decodeFromString(Data.serializer(), it) }.getOrNull() }
            ?: return null
        val clean = stored.withoutDuplicatePics()
        if (clean !== stored) prefs.putString(KEY, json.encodeToString(Data.serializer(), clean))
        return clean
    }

    /** Pics en double : fusionnés, et leurs sessions rattachées au pic gardé. */
    private fun Data.withoutDuplicatePics(): Data {
        val merge = mergeDuplicatePics(microSpots)
        if (merge.replaced.isEmpty()) return this
        return copy(
            microSpots = merge.kept,
            sessions = sessions.map { s -> merge.replaced[s.microSpotId]?.let { s.copy(microSpotId = it) } ?: s }
        )
    }

    private fun save(data: Data) {
        prefs.putString(KEY, json.encodeToString(Data.serializer(), data))
        state.value = data
    }

    private fun Data.withRelations(): List<SurfSessionWithRelations> = sessions.mapNotNull { s ->
        SurfSessionWithRelations(
            session = s,
            microSpot = microSpots.firstOrNull { it.id == s.microSpotId } ?: return@mapNotNull null,
            quiverBoard = boards.firstOrNull { it.id == s.quiverId } ?: return@mapNotNull null,
            condition = conditions.firstOrNull { it.id == s.conditionId } ?: return@mapNotNull null
        )
    }.sortedByDescending { it.session.startTime }

    override fun getAllQuiverBoards(): Flow<List<QuiverBoard>> = state.map { d -> d.boards.sortedBy { it.model } }

    override fun getMicroSpotsForSpot(parentSpotName: String): Flow<List<MicroSpot>> =
        state.map { d -> d.microSpots.filter { it.parentSpotName == parentSpotName }.sortedBy { it.name } }

    override fun getReferenceSessions(minRating: Int): Flow<List<SurfSessionWithRelations>> =
        state.map { d -> d.withRelations().filter { it.session.rating >= minRating } }

    override fun getAllSessions(): Flow<List<SurfSessionWithRelations>> = state.map { it.withRelations() }

    override suspend fun insertQuiverBoard(board: QuiverBoard): Long {
        val d = latest()
        save(d.copy(boards = d.boards + board.copy(id = d.nextId), nextId = d.nextId + 1))
        return d.nextId
    }

    override suspend fun updateQuiverBoard(board: QuiverBoard) {
        val d = latest()
        save(d.copy(boards = d.boards.map { if (it.id == board.id) board else it }))
    }

    override suspend fun deleteQuiverBoard(board: QuiverBoard) {
        val d = latest()
        check(d.sessions.none { it.quiverId == board.id }) { "Planche utilisée par une session" }
        save(d.copy(boards = d.boards.filterNot { it.id == board.id }))
    }

    override suspend fun insertMicroSpot(spot: MicroSpot): Long {
        val d = latest()
        d.microSpots.firstOrNull { it.picKey() == spot.picKey() }?.let { return it.id }
        save(d.copy(microSpots = d.microSpots + spot.copy(id = d.nextId), nextId = d.nextId + 1))
        return d.nextId
    }

    override suspend fun updateMicroSpot(spot: MicroSpot) {
        val d = latest()
        save(d.copy(microSpots = d.microSpots.map { if (it.id == spot.id) spot else it }))
    }

    override suspend fun logSession(
        startTime: Long,
        endTime: Long,
        microSpotId: Long,
        quiverId: Long,
        condition: ConditionSnapshot,
        rating: Int,
        comment: String?,
        mediaUri: String?
    ): Long {
        val d = latest()
        // Planche ou pic supprimé entre-temps dans un autre onglet : remis, sinon la session enregistrée serait invisible.
        val board = state.value.boards.firstOrNull { it.id == quiverId }?.takeIf { d.boards.none { b -> b.id == quiverId } }
        val pic = state.value.microSpots.firstOrNull { it.id == microSpotId }?.takeIf { d.microSpots.none { m -> m.id == microSpotId } }
        val conditionId = d.nextId
        val sessionId = d.nextId + 1
        val session = SurfSession(
            id = sessionId,
            startTime = startTime,
            endTime = endTime,
            microSpotId = microSpotId,
            quiverId = quiverId,
            conditionId = conditionId,
            rating = rating,
            comment = comment,
            mediaUri = mediaUri
        )
        save(
            d.copy(
                boards = d.boards + listOfNotNull(board),
                microSpots = d.microSpots + listOfNotNull(pic),
                conditions = d.conditions + condition.copy(id = conditionId),
                sessions = d.sessions + session,
                nextId = d.nextId + 2
            )
        )
        return sessionId
    }

    override suspend fun updateSession(session: SurfSession) {
        val d = latest()
        save(d.copy(sessions = d.sessions.map { if (it.id == session.id) session else it }))
    }

    override suspend fun deleteSession(sessionId: Long) {
        val d = latest()
        val gone = d.sessions.firstOrNull { it.id == sessionId } ?: return
        val rest = d.sessions.filterNot { it.id == sessionId }
        save(d.copy(sessions = rest, conditions = d.conditions.filterNot { c -> c.id == gone.conditionId && rest.none { it.conditionId == c.id } }))
    }

    /** Copie complète du journal (fichier de sauvegarde). */
    fun exportJson(): String = json.encodeToString(Data.serializer(), latest())

    /** Remplace tout le journal par une sauvegarde ; false (rien modifié) si le fichier est illisible. */
    fun importJson(text: String): Boolean {
        val data = runCatching { json.decodeFromString(Data.serializer(), text) }.getOrNull() ?: return false
        // Un fichier quelconque (JSON valide mais autre chose) donnerait un journal vide : refusé.
        if (data.boards.isEmpty() && data.sessions.isEmpty() && data.microSpots.isEmpty()) return false
        // Une ancienne sauvegarde peut contenir des pics en double : on les fusionne avant de l'installer.
        save(data.withoutDuplicatePics())
        return true
    }

    private companion object {
        const val KEY = "session_log_json"
    }
}
