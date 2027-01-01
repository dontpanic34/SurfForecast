package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.time.Instant

/**
 * La moyenne GEFS (31 calculs américains), modèle par défaut de Surf-Forecast, lue dans un fichier commun à tous les téléphones
 * et refait par `scripts/gefs/gefs.py` (branche `gefs`). Open-Meteo annonce bien ce modèle, mais ses 31 séries y sont vides
 * (constaté le 1er janvier 2027), et elles seraient trop lourdes pour un téléphone.
 */
internal class GefsFile private constructor(private val startS: Long, private val stepH: Int, val madeS: Long, private val cells: List<Cell>) {
    private class Cell(val lat: Double, val lon: Double, val heights: IntArray, val periods: IntArray, val directions: IntArray)

    /** La mer des heures pleines du fichier, à l'heure du spot ([utcOffsetS] : son décalage avec l'heure universelle) ; vide loin de toute case. */
    fun at(lat: Double, lon: Double, utcOffsetS: Int): Map<LocalDateTime, SiteSea> {
        fun far(c: Cell) = hypot(c.lat - lat, (c.lon - lon) * cos(lat * PI / 180.0))
        val cell = cells.minByOrNull(::far)?.takeIf { far(it) <= MAX_DEGREES } ?: return emptyMap()
        fun sea(i: Int) = OffshoreSwell(cell.heights[i] / 100.0, cell.periods[i] / 10.0, cell.directions[i].toFloat())
        return buildMap {
            for (h in 0..(cell.heights.size - 1) * stepH) {
                val i = h / stepH
                val part = h % stepH / stepH.toDouble()
                val s = if (part == 0.0) sea(i) else blendWithTotalSea(sea(i), sea(i + 1), part)
                if (s.height <= 0.0 || s.period <= 0.0) continue
                val time = Instant.fromEpochSeconds(startS + h * 3600L + utcOffsetS).toLocalDateTime(TimeZone.UTC)
                // La mer totale, comme ECMWF : la moyenne de 31 calculs ne sépare pas des trains qui n'ont pas le même rang d'un calcul à l'autre.
                put(time, SiteSea(s, SeaState(s.height, s.period / MEAN_TO_PEAK_PERIOD, s.direction), null, OffshoreSwell(0.0, 0.0, 0f)))
            }
        }
    }

    companion object {
        /**
         * Faux tant que la tâche qui fabrique le fichier n'est pas planifiée (accord du propriétaire, voir `docs/A_FAIRE.md`).
         * Vrai : Surf-Forecast passe sur GEFS, et l'encart du réglage « Modèle » le dit.
         */
        const val ACTIVE = false

        const val URL = "https://raw.githubusercontent.com/dontpanic34/SurfForecast/gefs/gefs.txt"

        /** Un fichier plus vieux que ça n'est plus lu. */
        const val MAX_AGE_S = 36 * 3600L

        private const val MAX_DEGREES = 0.75

        /** Null si le texte n'est pas un fichier GEFS entier. Le format est décrit dans `scripts/gefs/gefs.py`. */
        fun parse(text: String): GefsFile? = runCatching {
            val lines = text.trim().lines()
            val head = lines.first().split(' ')
            require(head[0] == "surflog-gefs" && head[1] == "1")
            val count = head[4].toInt()
            fun series(s: String): IntArray {
                var v = 0
                return s.split(' ').map { v += it.toInt(); v }.toIntArray().also { require(it.size == count) }
            }
            GefsFile(head[2].toLong(), head[3].toInt(), head[5].toLong(), lines.drop(1).map { line ->
                val (place, h, p, d) = line.split(';')
                val (lat, lon) = place.split(' ').map { it.toDouble() }
                Cell(lat, lon, series(h), series(p), series(d))
            })
        }.getOrNull()
    }
}
