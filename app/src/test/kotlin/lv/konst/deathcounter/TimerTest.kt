package lv.konst.deathcounter

import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TimerTest {

    // Mid-year, so the year (and with it the rate) is the same in every time zone.
    private val start: Long =
        ZonedDateTime.of(2026, 6, 15, 12, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli()

    @Test
    fun aNewTimerRunsFromZero() {
        val timer = Timer.started(start)
        assertEquals(Timer.State.RUNNING, timer.state)
        assertEquals(0L, timer.count(start))
        assertEquals(20L, timer.count(start + 10_000L)) // floor(10 * 2.016586)
        assertEquals(10_000L, timer.elapsed(start + 10_000L))
    }

    @Test
    fun aRunningTimerChangesAtTheNextDeath() {
        assertEquals(start + 496, Timer.started(start).nextChange(start))
    }

    @Test
    fun theFirstTapFreezesTheNumberAndTheTime() {
        val frozen = Timer.started(start).tapped(start + 10_000L)
        assertEquals(Timer.State.FROZEN, frozen.state)
        assertEquals(20L, frozen.count(start + 10_000L))
        // An hour later nothing has moved.
        assertEquals(20L, frozen.count(start + 3_610_000L))
        assertEquals(10_000L, frozen.elapsed(start + 3_610_000L))
        assertEquals(Timer.NEVER, frozen.nextChange(start + 3_610_000L))
    }

    @Test
    fun theSecondTapSwitchesOffAndKeepsTheFrozenNumber() {
        val off = Timer.started(start).tapped(start + 10_000L).tapped(start + 20_000L)
        assertEquals(Timer.State.OFF, off.state)
        assertEquals(20L, off.count(start + 3_600_000L))
        assertEquals(10_000L, off.elapsed(start + 3_600_000L))
        assertEquals(Timer.NEVER, off.nextChange(start + 3_600_000L))
    }

    @Test
    fun theThirdTapStartsAgainFromZero() {
        val restart = start + 30_000L
        val timer = Timer.started(start).tapped(start + 10_000L).tapped(start + 20_000L).tapped(restart)
        assertEquals(Timer.started(restart), timer)
        assertEquals(0L, timer.count(restart))
        assertEquals(2L, timer.count(restart + 1_000L))
    }

    @Test
    fun aClockSetBackNeverGivesNegativeTime() {
        val timer = Timer.started(start)
        assertEquals(0L, timer.elapsed(start - 5_000L))
        assertEquals(0L, timer.count(start - 5_000L))
    }
}
