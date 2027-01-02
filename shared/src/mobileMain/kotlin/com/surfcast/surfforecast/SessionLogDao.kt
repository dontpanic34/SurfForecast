package com.surfcast.surfforecast

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class SurfSessionWithRelationsEntity(
    @Embedded val session: SurfSessionEntity,
    @Embedded(prefix = "spot_") val microSpot: MicroSpotEntity,
    @Embedded(prefix = "quiver_") val quiverBoard: QuiverBoardEntity,
    @Embedded(prefix = "cond_") val condition: ConditionSnapshotEntity
) {
    fun toModel() = SurfSessionWithRelations(session.toModel(), microSpot.toModel(), quiverBoard.toModel(), condition.toModel())
}

internal const val SESSION_WITH_RELATIONS_SELECT = """
    SELECT
        s.*,
        m.id AS spot_id, m.parentSpotName AS spot_parentSpotName, m.name AS spot_name,
        m.tidePhase AS spot_tidePhase, m.minHeight AS spot_minHeight, m.maxHeight AS spot_maxHeight, m.notes AS spot_notes,
        q.id AS quiver_id, q.model AS quiver_model, q.family AS quiver_family, q.lengthLitrage AS quiver_lengthLitrage, q.finSetup AS quiver_finSetup, q.volumeL AS quiver_volumeL, q.volumeEstimated AS quiver_volumeEstimated,
        c.id AS cond_id, c.energyKj AS cond_energyKj, c.waveHeight AS cond_waveHeight, c.wavePeriod AS cond_wavePeriod,
        c.waveDirection AS cond_waveDirection, c.windSpeedKmh AS cond_windSpeedKmh, c.windDirection AS cond_windDirection,
        c.tideCoeff AS cond_tideCoeff, c.isNearHighTide AS cond_isNearHighTide, c.tidePhase AS cond_tidePhase,
        c.forecastScore AS cond_forecastScore, c.tideNextHigh AS cond_tideNextHigh, c.tideNextMin AS cond_tideNextMin, c.shoreHeight AS cond_shoreHeight
    FROM sessions s
    INNER JOIN micro_spots m ON m.id = s.microSpotId
    INNER JOIN quiver q ON q.id = s.quiverId
    INNER JOIN condition_snapshots c ON c.id = s.conditionId
"""

@Dao
interface SessionLogDao {

    @Insert
    suspend fun insertQuiverBoard(board: QuiverBoardEntity): Long

    @androidx.room.Update
    suspend fun updateQuiverBoard(board: QuiverBoardEntity)

    @Delete
    suspend fun deleteQuiverBoard(board: QuiverBoardEntity)

    @Insert
    suspend fun insertMicroSpot(spot: MicroSpotEntity): Long

    @Query("SELECT * FROM micro_spots")
    suspend fun allMicroSpots(): List<MicroSpotEntity>

    @Query("UPDATE sessions SET microSpotId = :keptId WHERE microSpotId = :replacedId")
    suspend fun moveSessionsToMicroSpot(replacedId: Long, keptId: Long)

    @Query("DELETE FROM micro_spots WHERE id = :id")
    suspend fun deleteMicroSpotById(id: Long)

    /** Lecture et ajout dans la même transaction : deux demandes en même temps ne font qu'un pic. */
    @Transaction
    suspend fun insertMicroSpotIfAbsent(spot: MicroSpotEntity): Long {
        val key = spot.toModel().picKey()
        return allMicroSpots().firstOrNull { it.toModel().picKey() == key }?.id ?: insertMicroSpot(spot)
    }

    /** Nettoie les pics en double déjà enregistrés ; les sessions passent sur le pic gardé avant la suppression. */
    @Transaction
    suspend fun mergeDuplicateMicroSpots() {
        val all = allMicroSpots()
        val merge = mergeDuplicatePics(all.map { it.toModel() })
        if (merge.replaced.isEmpty()) return
        merge.kept.filter { it.id in merge.replaced.values }.forEach { updateMicroSpot(it.toEntity()) }
        merge.replaced.forEach { (replaced, kept) ->
            moveSessionsToMicroSpot(replaced, kept)
            deleteMicroSpotById(replaced)
        }
    }

    @androidx.room.Update
    suspend fun updateMicroSpot(spot: MicroSpotEntity)

    @Insert
    suspend fun insertCondition(condition: ConditionSnapshotEntity): Long

    @Insert
    suspend fun insertSession(session: SurfSessionEntity): Long

    @Query("SELECT * FROM quiver ORDER BY model")
    fun getAllQuiverBoards(): Flow<List<QuiverBoardEntity>>

    @Query("SELECT * FROM micro_spots WHERE parentSpotName = :parentSpotName ORDER BY name")
    fun getMicroSpotsForSpot(parentSpotName: String): Flow<List<MicroSpotEntity>>

    @androidx.room.Update
    suspend fun updateSession(session: SurfSessionEntity)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    @Query("DELETE FROM condition_snapshots WHERE id = :id AND id NOT IN (SELECT conditionId FROM sessions)")
    suspend fun deleteOrphanCondition(id: Long)

    @Query("SELECT conditionId FROM sessions WHERE id = :id")
    suspend fun conditionIdOfSession(id: Long): Long?

    @Transaction
    suspend fun deleteSession(id: Long) {
        val conditionId = conditionIdOfSession(id)
        deleteSessionById(id)
        if (conditionId != null) deleteOrphanCondition(conditionId)
    }

    @Transaction
    suspend fun logSession(
        startTime: Long,
        endTime: Long,
        microSpotId: Long,
        quiverId: Long,
        condition: ConditionSnapshotEntity,
        rating: Int,
        comment: String?,
        mediaUri: String?
    ): Long {
        val conditionId = insertCondition(condition)
        return insertSession(
            SurfSessionEntity(
                startTime = startTime,
                endTime = endTime,
                microSpotId = microSpotId,
                quiverId = quiverId,
                conditionId = conditionId,
                rating = rating,
                comment = comment,
                mediaUri = mediaUri
            )
        )
    }

    @Query("$SESSION_WITH_RELATIONS_SELECT WHERE s.rating >= :minRating ORDER BY s.startTime DESC")
    fun getReferenceSessions(minRating: Int = 4): Flow<List<SurfSessionWithRelationsEntity>>

    @Query("$SESSION_WITH_RELATIONS_SELECT ORDER BY s.startTime DESC")
    fun getAllSessions(): Flow<List<SurfSessionWithRelationsEntity>>
}
