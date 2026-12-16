package lv.konst.deathcounter

import android.annotation.SuppressLint
import android.content.Context

/**
 * One counter: that of a widget, or the one of the app screen while no widget is placed.
 *
 * A tap moves it to the next state: running, frozen, off, and then running again from zero.
 * The class uses no Android classes, so it runs in plain JVM unit tests.
 */
internal data class Timer(val state: State, val startedAt: Long, val frozenElapsed: Long) {

    enum class State {
        /** Counting: the number grows. */
        RUNNING,

        /** Stopped: the number and the time stay as they were at the tap. */
        FROZEN,

        /** Switched off: the number is struck through and nothing runs in the background. */
        OFF,
    }

    /** Milliseconds this timer has counted; grows only while it is running. */
    fun elapsed(now: Long): Long =
        if (state == State.RUNNING) (now - startedAt).coerceAtLeast(0L) else frozenElapsed

    /** Deaths counted so far. */
    fun count(now: Long): Long = DeathStats.count(startedAt + elapsed(now), startedAt)

    /** When the number grows next, or [NEVER] for a timer that is not running. */
    fun nextChange(now: Long): Long =
        if (state == State.RUNNING) DeathStats.nextChange(now, startedAt) else NEVER

    /** This timer after a tap at [now]. */
    fun tapped(now: Long): Timer = when (state) {
        State.RUNNING -> Timer(State.FROZEN, startedAt, elapsed(now))
        State.FROZEN -> copy(state = State.OFF)
        State.OFF -> started(now)
    }

    companion object {
        const val NEVER = Long.MAX_VALUE

        fun started(now: Long) = Timer(State.RUNNING, now, 0L)
    }
}

/** The timers, kept in SharedPreferences by widget id. */
internal object TimerStore {

    /** Id of the timer of the app screen; Android never gives this id to a widget. */
    const val APP_TIMER = 0

    private const val PREFS = "widget_resets"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // "reset_" is the key under which version 1 stored the time of the last tap.
    private fun startKey(id: Int) = "reset_$id"
    private fun stateKey(id: Int) = "state_$id"
    private fun frozenKey(id: Int) = "frozen_$id"

    /** The timer of [id]. One seen for the first time starts counting now. */
    fun get(context: Context, id: Int): Timer {
        val prefs = prefs(context)
        val startedAt = prefs.getLong(startKey(id), 0L)
        if (startedAt <= 0L) return start(context, id)
        val state = Timer.State.values().getOrElse(prefs.getInt(stateKey(id), 0)) { Timer.State.RUNNING }
        return Timer(state, startedAt, prefs.getLong(frozenKey(id), 0L))
    }

    /** Makes the timer of [id] count from zero, starting now. */
    fun start(context: Context, id: Int): Timer =
        save(context, id, Timer.started(System.currentTimeMillis()))

    /** Moves the timer of [id] to its next state. */
    fun tap(context: Context, id: Int): Timer =
        save(context, id, get(context, id).tapped(System.currentTimeMillis()))

    fun forget(context: Context, ids: IntArray) {
        val editor = prefs(context).edit()
        ids.forEach { editor.remove(startKey(it)).remove(stateKey(it)).remove(frozenKey(it)) }
        editor.apply()
    }

    /**
     * Written with commit(): once the last timer is switched off the process ends (see [App]),
     * and an asynchronous write might not be finished by then.
     */
    @SuppressLint("ApplySharedPref")
    private fun save(context: Context, id: Int, timer: Timer): Timer {
        prefs(context).edit()
            .putLong(startKey(id), timer.startedAt)
            .putInt(stateKey(id), timer.state.ordinal)
            .putLong(frozenKey(id), timer.frozenElapsed)
            .commit()
        return timer
    }
}
