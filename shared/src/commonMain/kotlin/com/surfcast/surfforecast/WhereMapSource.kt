package com.surfcast.surfforecast

import com.surfcast.surfforecast.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Où l'appli lit la houle de la carte « Où surfer ».
 *
 * EXEMPLE EMBARQUÉ : tant que [FILES_URL] est vide, l'appli lit les prévisions figées de la maquette (semaine du 31 décembre 2026),
 * recalées sur la semaine en cours, et l'écran le dit. Quand la tâche `.github/workflows/carte-houle.yml` tournera sur `main`, mettre ici
 * `https://raw.githubusercontent.com/dontpanic34/surfforecast/carte` et supprimer `composeResources/files/carte/exemple`.
 */
internal object WhereMapSource {
    const val FILES_URL = ""

    val isExample: Boolean get() = FILES_URL.isEmpty()

    /** Un fichier plus vieux que ça n'est plus montré. */
    private const val MAX_AGE_S = 36 * 3600L

    const val AVERAGE = "Moyenne"

    /** Les modèles au choix : la moyenne de l'appli d'abord, puis ceux de la maquette. */
    fun models(kind: String): List<String> =
        if (kind == "vent") listOf(AVERAGE, "ECMWF", "GFS", "ICON") else listOf(AVERAGE, "ECMWF", "MF-WAM", "GFS")

    /** La grille d'un modèle ; null sans réseau, sans fichier ou si le fichier est trop vieux. [midnightS] : minuit aujourd'hui, ici. */
    suspend fun load(client: HttpClient, kind: String, model: String, midnightS: Long, nowS: Long): SeaGrid? {
        val name = "$kind-${model.lowercase()}.txt"
        if (isExample) return runCatching { SeaGrid.parse(Res.readBytes("files/carte/exemple/$name").decodeToString()) }.getOrNull()?.startingAt(midnightS)
        val text = runCatching { client.get("$FILES_URL/$name").let { if (it.status.isSuccess()) it.body<String>() else null } }.getOrNull() ?: return null
        return SeaGrid.parse(text)?.takeIf { nowS - it.madeS < MAX_AGE_S }
    }
}

/** Un spot à une heure, tel que la carte le montre : la même taille que partout ([shownHeight]) et les étoiles de la vue semaine. */
internal class SpotAt(
    val heightM: Double, val offshore: Boolean, val periodS: Double, val windKmh: Int, val windFrom: Float,
    val windWords: String, val windColor: androidx.compose.ui.graphics.Color, val stars: Float
)

/** Une heure vue par un seul modèle ; null si ce modèle ne dit rien à cette heure. « Moyenne » : l'heure de l'appli. */
internal fun HourlyUiModel.seenBy(waves: String, wind: String): HourlyUiModel? {
    var h = this
    if (waves != WhereMapSource.AVERAGE) {
        val v = waveVoices.firstOrNull { it.label == waves } ?: return null
        h = h.copy(waveHeight = v.value, shoreHeight = v.shore, wavePeriod = v.period, waveDirection = if (v.direction.isNaN()) h.waveDirection else v.direction)
    }
    if (wind != WhereMapSource.AVERAGE) {
        val v = windVoiceList.firstOrNull { it.label == wind } ?: return null
        val kmh = v.value.roundToInt()
        h = h.copy(windSpeedKmh = kmh, windGustKmh = maxOf(kmh, minOf(h.windGustKmh, (kmh * 1.5).roundToInt())), windDirectionStr = compassOf(v.direction))
    }
    return h
}

/** Les conditions des spots de la carte, calculées une fois par jour et par modèle. */
internal class SpotConditions(private val hoursOf: (String) -> List<HourlyUiModel>?, private val facingOf: (String) -> Int?) {
    private class Day(val from: List<HourlyUiModel>, val hours: Map<Int, SpotAt>)
    private val days = HashMap<String, Day>()

    /** Null tant que la prévision n'est pas chargée, ou si le modèle choisi ne couvre pas cette heure. */
    fun at(name: String, date: LocalDate, hour: Int, waves: String, wind: String): SpotAt? {
        val hours = hoursOf(name) ?: return null
        val key = "$name\t$date\t$waves\t$wind"
        val day = days[key]?.takeIf { it.from === hours } ?: Day(hours, compute(name, hours, date, waves, wind)).also { days[key] = it }
        return day.hours[hour]
    }

    private fun compute(name: String, all: List<HourlyUiModel>, date: LocalDate, waves: String, wind: String): Map<Int, SpotAt> {
        val facing = facingOf(name)
        val near = all.filter { abs(it.rawTime.date.toEpochDays() - date.toEpochDays()) <= 1 }
            .mapNotNull { it.seenBy(waves, wind) }.groupBy { it.rawTime.date }
        val scored = hoursWithWindMemory(date, near).associateBy { it.rawTime }
        return near[date].orEmpty().associate { h: HourlyUiModel ->
            val time: LocalDateTime = h.rawTime
            val rating = calculateSlotRating(scored[time] ?: h, facing, NEUTRAL_LEVEL, displayedWind = h, bandShift = 0)
            time.hour to SpotAt(
                heightM = h.shownHeight, offshore = h.shoreHeight == null, periodS = h.wavePeriod, windKmh = windFeelKmh(h),
                windFrom = SurfUnitsHelper.cardinalToDegrees(SurfUnitsHelper.formatCardinalFr(h.windDirectionStr)),
                windWords = windCategoryFor(h.windDirectionStr, facing), windColor = windFeelColor(h, facing, NEUTRAL_LEVEL),
                stars = if (rating.tooBig) 0.5f else starsForScore(rating.score, 0)
            )
        }
    }
}
