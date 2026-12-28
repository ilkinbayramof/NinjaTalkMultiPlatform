package com.ilkinbayramov.psst

import com.ilkinbayramov.psst.utils.AgeRule
import com.ilkinbayramov.psst.utils.AgeRule.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class AgeRuleTest {
    private val today = LocalDate(2026, 12, 28)

    private fun check(year: Int, month: Int, day: Int) =
            AgeRule.check(LocalDate(year, month, day), today)

    @Test fun adultFromThe18thBirthday() = assertEquals(Result.ADULT, check(2008, 12, 28))

    @Test fun underageTheDayBefore() = assertEquals(Result.UNDERAGE, check(2008, 12, 29))

    @Test fun recentYearIsATypo() = assertEquals(Result.NOT_BELIEVABLE, check(2025, 1, 1))

    @Test fun futureIsATypo() = assertEquals(Result.NOT_BELIEVABLE, check(2027, 1, 1))

    @Test fun ancientIsATypo() = assertEquals(Result.NOT_BELIEVABLE, check(1900, 1, 1))

    @Test
    fun leapDayBirthday() =
            assertEquals(LocalDate(2026, 2, 28), AgeRule.adultOn(LocalDate(2008, 2, 29)))
}
