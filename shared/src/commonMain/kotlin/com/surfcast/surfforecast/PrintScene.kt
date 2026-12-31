package com.surfcast.surfforecast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

/** La vue 2D en estampe : une image fixe de l'heure choisie, fournie par la plateforme (Android). */
object Print2DHost {
    /** (la scène en JSON, la place). */
    var content: (@Composable (scene: String, modifier: Modifier) -> Unit)? = null
    /** La 2D ne marche pas sur ce téléphone : l'encart reste en 3D et le bouton disparaît. */
    var failed by mutableStateOf(false)
}

/** Température de l'eau (°C) à partir de laquelle des gens se baignent sur l'image quand la mer est plate. */
internal const val PRINT_BATH_SEA = 18.0

/** La taille dessinée, en dixièmes de mètre : 0 (plat), puis de 5 à 35 par demi-mètre, d'après la hauteur au déferlement. */
internal fun printSize(h: HourlyUiModel): Int {
    // « Plat » au même seuil que la phrase du jour.
    if (h.waveHeight < 0.4) return 0
    return ((breakingHeight(h.waveHeight, h.wavePeriod) * 2).roundToInt() * 5).coerceIn(5, 35)
}

/** Le plan d'eau dessiné, d'après la force ressentie et la direction du vent par rapport à la plage. */
internal fun printWind(h: HourlyUiModel, beachFacing: Int?): String {
    val v = windFeelKmh(h)
    if (v < 5) return "sansvent"
    return when (windCategoryFor(h.windDirectionStr, beachFacing)) {
        "offshore" -> if (v >= 25) "offfort" else "offleger"
        // Un souffle de la mer ride l'eau sans la blanchir.
        "onshore", "side-on" -> if (v >= 28) "onfort" else if (v >= 10) "on" else "travers"
        else -> if (v >= 28) "traversfort" else "travers"
    }
}

/** Le ciel dessiné. [overcast] : la nuit est couverte ; [rain] : la pluie tombe sur l'image. */
internal data class PrintSky(val key: String, val overcast: Boolean = false, val rain: Boolean = false)

internal fun printSky(h: HourlyUiModel, sunrise: Float, sunset: Float, beachFacing: Int?): PrintSky {
    val t = h.rawTime.hour + 0.5f
    val storm = h.weatherCode >= 95
    val snow = h.weatherCode in setOf(71, 73, 75, 77, 85, 86)
    val rain = storm || (!snow && (rainAmountForCode(h.weatherCode) > 0f || h.precipitationMm >= 0.2))
    val fog = h.weatherCode == 45 || h.weatherCode == 48
    return when {
        storm -> PrintSky("orage", rain = true)
        t < sunrise - 0.5f || t > sunset + 0.5f -> PrintSky("nuit", overcast = rain || snow || fog || h.cloudCover >= 70, rain = rain)
        rain -> PrintSky("pluie", rain = true)
        fog -> PrintSky("brume")
        snow || h.cloudCover >= 80 -> PrintSky("couvert")
        // Le soleil se couche dans la mer : seulement pour une plage qui regarde l'ouest.
        t > sunset - 1f && abs(((beachFacing ?: 270) - 270 + 540) % 360 - 180) <= 80 -> PrintSky("soir")
        h.cloudCover >= 50 -> PrintSky("nuages")
        h.cloudCover >= 20 -> PrintSky("peu")
        else -> PrintSky("degage")
    }
}

/**
 * Qui est au bord de l'eau : il dit ce que vaut l'heure pour cette personne, d'après la note de l'appli (son niveau et sa motivation
 * y sont déjà comptés). "" : personne.
 */
internal fun printPerson(band: ScoreBand, size: Int, wind: String, sky: PrintSky, gustKmh: Int): String {
    val hard = wind == "onfort" || wind == "traversfort"
    return when {
        gustKmh >= STORM_GUST -> ""
        sky.key == "orage" -> "parapluie"
        sky.key == "nuit" -> if (sky.rain) "parapluie" else "etoiles"
        size > 0 && band in setOf(ScoreBand.FAIR, ScoreBand.GOOD, ScoreBand.VERY_GOOD, ScoreBand.EXCELLENT, ScoreBand.CHALLENGING) -> if (size <= 10) "longboard" else "court"
        sky.rain -> "parapluie"
        band == ScoreBand.TOO_BIG -> "filme"
        band == ScoreBand.TOO_WINDY || (hard && size <= 15) -> "cerf"
        size == 0 -> "balle"
        else -> "balade"
    }
}

/** Des gens se baignent : mer plate, beau temps, peu de vent, et une eau pas trop froide (inconnue : personne). */
internal fun printBathers(size: Int, sky: PrintSky, wind: String, windKmh: Int, seaTemperature: Double?): Boolean =
    size == 0 && sky.key in setOf("degage", "peu", "nuages", "soir") && windKmh < 20 && wind != "onfort" && wind != "traversfort" &&
        seaTemperature != null && seaTemperature >= PRINT_BATH_SEA

/** Le tirage d'une heure : toujours la même image pour le même spot, le même jour et la même heure. */
internal fun printSeed(spot: String, date: LocalDate, hour: Int): Int =
    "$spot $date $hour".fold(7) { a, c -> (a * 31 + c.code) % 9973 }

/** L'heure telle que la page de l'estampe la lit (assets/estampe/index.html). */
internal fun printSceneJson(spot: String, date: LocalDate, h: HourlyUiModel, band: ScoreBand, sunrise: Float, sunset: Float, beachFacing: Int?): String {
    val size = printSize(h)
    val wind = printWind(h, beachFacing)
    val sky = printSky(h, sunrise, sunset, beachFacing)
    val person = printPerson(band, size, wind, sky, h.windGustKmh)
    val bath = printBathers(size, sky, wind, windFeelKmh(h), h.seaTemperature)
    // « vide » : tempête, personne à l'eau.
    return "{\"t\":\"${size.toString().padStart(2, '0')}\",\"w\":\"$wind\",\"c\":\"${sky.key}\",\"couv\":${sky.overcast},\"pluie\":${sky.rain}," +
        "\"k\":\"$person\",\"bain\":$bath,\"vide\":${h.windGustKmh >= STORM_GUST},\"g\":${printSeed(spot, date, h.rawTime.hour)}}"
}
