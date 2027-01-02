package com.surfcast.surfforecast

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

// Modèles du journal de bord, indépendants du stockage : Room sur Android/iOS
// (SessionLogRoomStore), JSON dans le navigateur (JsonSessionLogStore).

// family : "longboard" / "mousse" / "mid-length" / "twin" / "groveler" / "shortboard"
@Serializable
data class QuiverBoard(
    val id: Long = 0,
    val model: String,
    val family: String,
    val lengthLitrage: String,
    val finSetup: String,
    // Volume en litres (null = inconnu) ; [volumeEstimated] = calculé depuis les cotes, pas lu sur la planche.
    val volumeL: Double? = null,
    val volumeEstimated: Boolean = false
)

@Serializable
data class MicroSpot(
    val id: Long = 0,
    val parentSpotName: String,
    val name: String,
    // Fiche du banc : conditions où il marche (tout est facultatif).
    // tidePhase : "any" / "rising" (montant) / "falling" (descendant) / "high" (pleine mer) / "low" (basse mer)
    val tidePhase: String = "any",
    val minHeight: Double? = null,
    val maxHeight: Double? = null,
    val notes: String = ""
)

@Serializable
data class ConditionSnapshot(
    val id: Long = 0,
    val energyKj: Int,
    val waveHeight: Double,
    val wavePeriod: Double,
    val waveDirection: Int,
    val windSpeedKmh: Int,
    val windDirection: Int,
    val tideCoeff: Int?,
    val isNearHighTide: Boolean,
    // Phase de marée pendant la session : "rising" / "falling" / "high" / "low" (null = inconnue).
    val tidePhase: String? = null,
    // Note prévue par l'appli pour ce créneau (0-100, -1 = « trop gros »), null = session ancienne.
    val forecastScore: Int? = null,
    // Prochaine marée après le milieu de la session : haute ou basse, et dans combien de minutes (null = session ancienne).
    val tideNextHigh: Boolean? = null,
    val tideNextMin: Int? = null,
    // Taille au bord relevée à côté de [waveHeight] (qui reste la houle du large) ; null = spot sans part sûre ou session ancienne.
    val shoreHeight: Double? = null
)

/** Vrai si les conditions ont été relevées ; une session saisie à la main pour un jour sans prévision gardée n'en a pas (tout à zéro). */
val ConditionSnapshot.hasConditions: Boolean get() = energyKj > 0 || waveHeight > 0.0

/** La taille montrée d'une session : au bord si elle a été relevée, sinon la houle du large enregistrée. */
val ConditionSnapshot.shownHeight: Double get() = shoreHeight ?: waveHeight

@Serializable
data class SurfSession(
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long,
    val microSpotId: Long,
    val quiverId: Long,
    val conditionId: Long,
    val rating: Int,
    val comment: String? = null,
    val mediaUri: String? = null
)

data class SurfSessionWithRelations(
    val session: SurfSession,
    val microSpot: MicroSpot,
    val quiverBoard: QuiverBoard,
    val condition: ConditionSnapshot
)

/** Deux pics sont le même s'ils ont le même spot et le même nom (sans tenir compte de la casse ni des espaces autour). */
fun MicroSpot.picKey(): Pair<String, String> = parentSpotName to name.trim().lowercase()

/** [kept] : les pics fusionnés à garder ; [replaced] : identifiant supprimé -> identifiant du pic gardé. */
data class PicMerge(val kept: List<MicroSpot>, val replaced: Map<Long, Long>)

/**
 * Fusionne les pics en double : on garde le plus ancien (plus petit identifiant) et on lui ajoute
 * les réglages de fiche (marée, hauteurs, notes) que seul un double portait.
 */
fun mergeDuplicatePics(pics: List<MicroSpot>): PicMerge {
    val replaced = mutableMapOf<Long, Long>()
    val kept = pics.sortedBy { it.id }.groupBy { it.picKey() }.values.map { same ->
        same.drop(1).forEach { replaced[it.id] = same.first().id }
        same.reduce { keep, other ->
            keep.copy(
                tidePhase = if (keep.tidePhase == "any") other.tidePhase else keep.tidePhase,
                minHeight = keep.minHeight ?: other.minHeight,
                maxHeight = keep.maxHeight ?: other.maxHeight,
                notes = if (other.notes.isBlank() || other.notes in keep.notes) keep.notes
                else listOf(keep.notes, other.notes).filter { it.isNotBlank() }.joinToString("\n")
            )
        }
    }
    return PicMerge(kept, replaced)
}

/** Accès au journal de bord (mêmes opérations que l'ancien SessionLogDao Room). */
interface SessionLogStore {
    fun getAllQuiverBoards(): Flow<List<QuiverBoard>>
    fun getMicroSpotsForSpot(parentSpotName: String): Flow<List<MicroSpot>>
    fun getReferenceSessions(minRating: Int = 4): Flow<List<SurfSessionWithRelations>>
    fun getAllSessions(): Flow<List<SurfSessionWithRelations>>
    suspend fun insertQuiverBoard(board: QuiverBoard): Long
    /** Modifie une planche (même identifiant : les sessions déjà enregistrées gardent leur lien). */
    suspend fun updateQuiverBoard(board: QuiverBoard)
    /** Échoue si la planche est utilisée par une session enregistrée. */
    suspend fun deleteQuiverBoard(board: QuiverBoard)
    /** Ajoute un pic ; si le spot en a déjà un de ce nom, rien n'est ajouté et son identifiant est rendu. */
    suspend fun insertMicroSpot(spot: MicroSpot): Long
    /** Met à jour la fiche d'un banc (marée, hauteur, notes). */
    suspend fun updateMicroSpot(spot: MicroSpot)
    /** Modifie une session (même identifiant ; les conditions relevées au départ restent celles d'origine). */
    suspend fun updateSession(session: SurfSession)
    /** Supprime une session (et les conditions qu'elle avait relevées). */
    suspend fun deleteSession(sessionId: Long)
    suspend fun logSession(
        startTime: Long,
        endTime: Long,
        microSpotId: Long,
        quiverId: Long,
        condition: ConditionSnapshot,
        rating: Int,
        comment: String?,
        mediaUri: String?
    ): Long
}
