package com.surfcast.surfforecast

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

// Équivalents multiplateformes de LocalDateTime.now() / format("HH:mm") (java.time).

@OptIn(ExperimentalTime::class)
fun nowLocalDateTime(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

/** Heure pleine la plus proche (10h44 -> 11h00), pour le "maintenant" affiché. */
@OptIn(ExperimentalTime::class)
fun nearestHourLocalDateTime(): LocalDateTime = nearestHour(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()))

/** L'heure pleine la plus proche, sans changer de jour : à 23 h 30 passées on reste à 23 h (0 h serait celui du matin même). */
internal fun nearestHour(now: LocalDateTime): LocalDateTime =
    LocalDateTime(now.date, LocalTime(minOf(now.hour + if (now.minute >= 30) 1 else 0, 23), 0))

fun LocalDateTime.formatHHmm(): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

fun LocalTime.formatHHmm(): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

/** Instant stocké en base (millisecondes) -> date/heure locale du téléphone. */
@OptIn(ExperimentalTime::class)
fun epochMillisToLocalDateTime(millis: Long): LocalDateTime =
    kotlin.time.Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault())

/** Date/heure locale du téléphone -> millisecondes (format stocké en base, comme Android). */
@OptIn(ExperimentalTime::class)
fun LocalDateTime.toEpochMillis(): Long = toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()

fun firstOfMonth(date: LocalDate): LocalDate = LocalDate(date.year, date.month, 1)
