package lv.konst.deathcounter

import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeathStatsTest {

    private val utc = ZoneOffset.UTC

    private fun millis(year: Int, month: Int = 6, day: Int = 15, hour: Int = 12): Long =
        ZonedDateTime.of(year, month, day, hour, 0, 0, 0, utc).toInstant().toEpochMilli()

    // ---- rate per year ----

    @Test
    fun rateOf2026IsAboutTwoPerSecond() {
        // 63,637,314 deaths / 31,556,952 seconds
        assertEquals(2.016586, DeathStats.deathsPerSecond(2026), 0.000001)
    }

    @Test
    fun everyYearOfTheTableHasItsOwnRate() {
        assertEquals(63_135_984 / 31_556_952.0, DeathStats.deathsPerSecond(2025), 1e-12)
        assertEquals(64_625_684 / 31_556_952.0, DeathStats.deathsPerSecond(2027), 1e-12)
        assertEquals(65_677_933 / 31_556_952.0, DeathStats.deathsPerSecond(2028), 1e-12)
    }

    // ---- clamping ----

    @Test
    fun yearsBeforeTheTableUseItsFirstYear() {
        assertEquals(DeathStats.deathsPerSecond(2025), DeathStats.deathsPerSecond(2024), 0.0)
        assertEquals(DeathStats.deathsPerSecond(2025), DeathStats.deathsPerSecond(1999), 0.0)
    }

    @Test
    fun yearsAfterTheTableUseItsLastYear() {
        assertEquals(DeathStats.deathsPerSecond(2028), DeathStats.deathsPerSecond(2029), 0.0)
        assertEquals(DeathStats.deathsPerSecond(2028), DeathStats.deathsPerSecond(2100), 0.0)
    }

    // ---- count: floor ----

    @Test
    fun countIsRoundedDown() {
        val reset = millis(2026)
        // One death takes 1 / 2.016586 = 0.49589 s in 2026.
        assertEquals(0L, DeathStats.count(reset + 495, reset, utc))
        assertEquals(1L, DeathStats.count(reset + 496, reset, utc))
        assertEquals(1L, DeathStats.count(reset + 991, reset, utc))
        assertEquals(2L, DeathStats.count(reset + 992, reset, utc))
        assertEquals(2L, DeathStats.count(reset + 1000, reset, utc))
    }

    @Test
    fun countGrowsByAboutTwoEverySecond() {
        val reset = millis(2026)
        var previous = 0L
        for (second in 1..600) {
            val current = DeathStats.count(reset + second * 1000L, reset, utc)
            assertTrue("step at second $second", current - previous in 2L..3L)
            previous = current
        }
        assertEquals(1209L, previous) // floor(600 * 2.016586)
    }

    @Test
    fun countOfOneDay() {
        val reset = millis(2026)
        // 63,637,314 / 365.2425 = 174,233.05
        assertEquals(174_233L, DeathStats.count(reset + 86_400_000L, reset, utc))
    }

    @Test
    fun countUsesTheRateOfTheCurrentYear() {
        val elapsed = 3_600_000L // one hour
        val in2026 = DeathStats.count(millis(2026) + elapsed, millis(2026), utc)
        val in2027 = DeathStats.count(millis(2027) + elapsed, millis(2027), utc)
        assertEquals(7_259L, in2026) // floor(3600 * 2.016586)
        assertEquals(7_372L, in2027) // floor(3600 * 2.047907)
    }

    @Test
    fun yearChangesAtMidnightOfTheGivenZone() {
        val newYear = ZonedDateTime.of(2027, 1, 1, 0, 0, 0, 0, utc).toInstant().toEpochMilli()
        assertEquals(2026, DeathStats.yearOf(newYear - 1, utc))
        assertEquals(2027, DeathStats.yearOf(newYear, utc))
        // Still 2026 two hours further west.
        assertEquals(2026, DeathStats.yearOf(newYear, ZoneOffset.ofHours(-2)))
    }

    // ---- reset ----

    @Test
    fun countIsZeroRightAfterReset() {
        val now = millis(2026)
        assertEquals(0L, DeathStats.count(now, now, utc))
    }

    @Test
    fun resetStartsTheCountAgain() {
        val firstReset = millis(2026)
        val secondReset = firstReset + 3_600_000L
        val now = secondReset + 10_000L
        assertEquals(7_279L, DeathStats.count(now, firstReset, utc))  // floor(3610 * 2.016586)
        assertEquals(20L, DeathStats.count(now, secondReset, utc))    // floor(10 * 2.016586)
    }

    @Test
    fun clockSetBackNeverGivesANegativeCount() {
        val reset = millis(2026)
        assertEquals(0L, DeathStats.count(reset - 5_000L, reset, utc))
    }

    // ---- formatting ----

    @Test
    fun numbersAreGroupedWithNarrowNoBreakSpaces() {
        assertEquals("0", DeathStats.format(0))
        assertEquals("999", DeathStats.format(999))
        assertEquals("1 234", DeathStats.format(1_234))
        assertEquals("12 345", DeathStats.format(12_345))
        assertEquals("1 234 567", DeathStats.format(1_234_567))
        assertEquals("63 637 314", DeathStats.format(63_637_314))
    }

    @Test
    fun pluralQuantityIsOneOnlyForExactlyOne() {
        assertEquals(1, DeathStats.pluralQuantity(1))
        for (count in longArrayOf(0, 2, 5, 11, 21, 101, 1_000_001, 5_000_000_001L)) {
            assertTrue("count $count", DeathStats.pluralQuantity(count) != 1)
        }
    }

    // ---- next change: the number grows by one ----

    @Test
    fun nextChangeIsTheMomentOfTheNextDeath() {
        val reset = millis(2026)
        // One death takes 0.49589 s in 2026: the deaths fall on 496 ms, 992 ms, 1488 ms...
        assertEquals(reset + 496, DeathStats.nextChange(reset, reset, utc))
        assertEquals(reset + 496, DeathStats.nextChange(reset + 495, reset, utc))
        assertEquals(reset + 992, DeathStats.nextChange(reset + 496, reset, utc))
        assertEquals(reset + 992, DeathStats.nextChange(reset + 700, reset, utc))
        assertEquals(reset + 1488, DeathStats.nextChange(reset + 992, reset, utc))
    }

    @Test
    fun redrawingAtEveryNextChangeCountsOneByOne() {
        val reset = millis(2026)
        var now = reset
        for (expected in 1L..5_000L) {
            val next = DeathStats.nextChange(now, reset, utc)
            assertTrue("death $expected is in the future", next > now)
            assertEquals("just before death $expected", expected - 1, DeathStats.count(next - 1, reset, utc))
            assertEquals("at death $expected", expected, DeathStats.count(next, reset, utc))
            now = next
        }
        // 5000 deaths take 5000 / 2.016586 = 2479.4 s.
        assertEquals(2_479_438L, now - reset)
    }

    @Test
    fun nextChangeIsInTheFutureEvenIfTheClockWasSetBack() {
        val reset = millis(2026)
        assertTrue(DeathStats.nextChange(reset - 5_000L, reset, utc) > reset - 5_000L)
    }
}
