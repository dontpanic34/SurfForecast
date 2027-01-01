package com.surfcast.surfforecast

import kotlin.math.ceil
import kotlin.math.floor

/**
 * Une case de la ligne de temps : une heure (le jour) ou un bloc de plusieurs heures (la nuit). [first] et [last] sont des
 * indices dans la liste des heures du jour (inclus).
 */
data class TimeCell(val first: Int, val last: Int, val isBlock: Boolean) { // isBlock : une case de nuit, même quand elle ne couvre qu'une heure
    val size: Int get() = last - first + 1
}

/** Largeur d'un bloc de nuit, en heures. */
const val NIGHT_BLOCK_HOURS = 3

/** Le jour garde l'heure par heure deux heures avant le lever et deux heures après le coucher. */
const val DAY_MARGIN_HOURS = 2

/**
 * Découpe les heures d'un jour en cases : heure par heure de (lever − 2 h) à (coucher + 2 h), le reste (la nuit) par blocs de
 * [NIGHT_BLOCK_HOURS] heures. Sans lever ni coucher connus, tout reste heure par heure.
 * [tight] (page Jour en 3D) : la nuit commence une demi-heure avant le lever et après le coucher, la journée a donc plus de place.
 */
fun buildTimeCells(hours: List<HourlyUiModel>, sun: DailySunInfo?, tight: Boolean = false): List<TimeCell> {
    if (hours.isEmpty()) return emptyList()
    if (sun == null) return hours.indices.map { TimeCell(it, it, false) }
    val rise = sun.sunrise.hour + sun.sunrise.minute / 60.0
    val set = sun.sunset.hour + sun.sunset.minute / 60.0
    val lowHour = if (tight) floor(rise - 0.5).toInt() else floor(rise).toInt() - DAY_MARGIN_HOURS
    val highHour = if (tight) floor(set + 0.5).toInt() else ceil(set).toInt() + DAY_MARGIN_HOURS
    val cells = ArrayList<TimeCell>()
    var i = 0
    // La nuit d'avant le lever.
    while (i < hours.size && hours[i].rawTime.hour < lowHour) {
        var j = i
        while (j + 1 < hours.size && hours[j + 1].rawTime.hour < lowHour && j + 1 - i < NIGHT_BLOCK_HOURS) j++
        cells += TimeCell(i, j, true)
        i = j + 1
    }
    // Le jour, heure par heure.
    while (i < hours.size && hours[i].rawTime.hour <= highHour) {
        cells += TimeCell(i, i, false)
        i++
    }
    // La nuit d'après le coucher.
    while (i < hours.size) {
        val j = minOf(i + NIGHT_BLOCK_HOURS - 1, hours.size - 1)
        cells += TimeCell(i, j, true)
        i = j + 1
    }
    return cells
}

/** L'indice de la case qui contient l'heure d'indice [hourIndex]. */
fun cellIndexOf(cells: List<TimeCell>, hourIndex: Int): Int =
    cells.indexOfFirst { hourIndex in it.first..it.last }.coerceAtLeast(0)

/** L'heure qui représente une case quand on la touche : l'heure même, ou l'heure du milieu d'un bloc. */
fun TimeCell.representativeIndex(): Int = (first + last) / 2

/** Position (0 à 1) d'une heure décimale [hour] (par exemple 8,28 pour 8 h 17) sur la ligne de temps. */
fun timeFraction(cells: List<TimeCell>, hours: List<HourlyUiModel>, hour: Double): Float {
    if (cells.isEmpty() || hours.isEmpty()) return 0f
    val k = cells.indexOfFirst { c -> hour < hours[c.last].rawTime.hour + 1.0 }.let { if (it < 0) cells.lastIndex else it }
    val c = cells[k]
    val start = hours[c.first].rawTime.hour.toDouble()
    val end = hours[c.last].rawTime.hour + 1.0
    val inside = ((hour - start) / (end - start)).coerceIn(0.0, 1.0)
    return ((k + inside) / cells.size).toFloat()
}

/**
 * Comme [timeFraction], mais chaque heure ronde est au milieu de sa case, comme le curseur : « 9 h » va de 8 h 30 à
 * 9 h 30. Pour le lever et le coucher du soleil sur la bande des heures de la vue Nouveau.
 */
fun midFraction(cells: List<TimeCell>, hours: List<HourlyUiModel>, hour: Double): Float {
    if (cells.isEmpty() || hours.isEmpty()) return 0f
    val nearest = floor(hour + 0.5).toInt()
    val i = hours.indexOfLast { it.rawTime.hour <= nearest }.coerceAtLeast(0)
    val k = cellIndexOf(cells, i)
    val c = cells[k]
    val inside = (i - c.first + 0.5 + (hour - hours[i].rawTime.hour)) / c.size
    return ((k + inside.coerceIn(0.0, 1.0)) / cells.size).toFloat()
}

/** La cellule de l'heure actuelle si les heures affichées sont celles d'aujourd'hui, sinon null (pour le petit point « maintenant »). */
fun nowCellIndex(cells: List<TimeCell>, hours: List<HourlyUiModel>): Int? {
    val now = nowLocalDateTime()
    val i = hours.indexOfFirst { it.rawTime.date == now.date && it.rawTime.hour == now.hour }
    return if (i < 0) null else cellIndexOf(cells, i)
}
