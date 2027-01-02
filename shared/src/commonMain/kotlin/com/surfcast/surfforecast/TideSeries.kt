package com.surfcast.surfforecast

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.math.floor

/**
 * Les marées connues du jour [day] et des deux suivants, en heures depuis minuit de [day] (25,5 : le lendemain à 1 h 30).
 * La bande de la vue Nouveau et le widget lisent la même suite : les mêmes horaires et le même coefficient partout.
 */
internal fun tideSeries(days: Map<LocalDate, DailyTideInfo>, day: LocalDate): List<TideMark> = (0..2).flatMap { k ->
    val info = days[day.plus(k, DateTimeUnit.DAY)] ?: return@flatMap emptyList()
    tideMarks(tidesForDay(info, 0f, 24f), 0f, 24f).map { TideMark(it.hour + 24f * k, it.high) }
}

/** Le jour d'une marée de [tideSeries] : son coefficient est celui à montrer à côté d'elle. */
internal fun tideDay(day: LocalDate, mark: TideMark): LocalDate = day.plus(floor(mark.hour / 24f).toInt(), DateTimeUnit.DAY)
