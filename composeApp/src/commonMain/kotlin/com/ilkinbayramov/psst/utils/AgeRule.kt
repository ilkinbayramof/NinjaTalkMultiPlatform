package com.ilkinbayramov.psst.utils

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/** The backend enforces the same limits; see AuthService.isAdult there. */
object AgeRule {
    private const val MINIMUM_AGE = 18
    private const val MAXIMUM_AGE = 120

    /** Younger than this is a slip of the finger (wrong year), not a child signing up. */
    private const val YOUNGEST_BELIEVABLE_AGE = 5

    enum class Result {
        ADULT,
        UNDERAGE,
        NOT_BELIEVABLE
    }

    fun check(birthDate: LocalDate, today: LocalDate): Result =
            when {
                birthDate.plus(YOUNGEST_BELIEVABLE_AGE, DateTimeUnit.YEAR) > today ->
                        Result.NOT_BELIEVABLE
                birthDate.plus(MAXIMUM_AGE, DateTimeUnit.YEAR) <= today -> Result.NOT_BELIEVABLE
                adultOn(birthDate) > today -> Result.UNDERAGE
                else -> Result.ADULT
            }

    fun adultOn(birthDate: LocalDate): LocalDate = birthDate.plus(MINIMUM_AGE, DateTimeUnit.YEAR)
}

/**
 * Goes through milliseconds because iOS resolves a newer kotlinx-datetime than Android, and
 * kotlinx.datetime.Clock.System only exists in the older one.
 */
@OptIn(ExperimentalTime::class)
fun today(): LocalDate =
        Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds())
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
