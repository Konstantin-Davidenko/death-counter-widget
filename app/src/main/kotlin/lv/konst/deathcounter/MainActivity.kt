package lv.konst.deathcounter

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.SizeF
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * The app screen: the same timers as on the home screen, how to add the widget, and what the
 * ticking service is doing.
 *
 * Every placed widget is shown as a card that is the widget itself: the card is inflated from the
 * RemoteViews the widget gets, and a tap on it does what a tap on the widget does. While no
 * widget is placed there is one card with a timer of its own.
 */
class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var timers: LinearLayout
    private lateinit var status: TextView
    private var statusShownAt = 0L

    /** What a card shows: the timer, and the layout its content was inflated from. */
    private class Card(val id: Int, var layoutId: Int = 0)

    private val refresh = object : Runnable {
        override fun run() {
            val now = System.currentTimeMillis()
            val next = showTimers(now)
            if (now - statusShownAt >= STATUS_PERIOD) {
                status.text = Diagnostics.report(this@MainActivity)
                statusShownAt = now
            }
            handler.postDelayed(this, (next - now).coerceIn(MIN_DELAY, STATUS_PERIOD))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        timers = findViewById(R.id.timers)
        status = findViewById(R.id.status)
    }

    override fun onStart() {
        super.onStart()
        visible = true
    }

    override fun onResume() {
        super.onResume()
        // Android always lets a visible activity start the service.
        WidgetRenderer.renderAll(this)
        TickService.sync(this, Diagnostics.Source.APP)
        handler.post(refresh)
    }

    override fun onPause() {
        handler.removeCallbacks(refresh)
        super.onPause()
    }

    override fun onStop() {
        visible = false
        App.exitWhenIdle(this)
        super.onStop()
    }

    /** Redraws the cards. Returns the time at which the first of the numbers changes. */
    private fun showTimers(now: Long): Long {
        val widgets = WidgetRenderer.widgetIds(this)
        val ids = if (widgets.isEmpty()) intArrayOf(TimerStore.APP_TIMER) else widgets
        val shown = IntArray(timers.childCount) { (timers.getChildAt(it).tag as Card).id }
        if (!ids.contentEquals(shown)) {
            timers.removeAllViews()
            ids.forEach { timers.addView(newCard(it)) }
        }
        val density = resources.displayMetrics.density
        var next = Timer.NEVER
        for (i in ids.indices) {
            val holder = timers.getChildAt(i) as FrameLayout
            if (holder.width == 0) {
                // Not laid out yet: look again in a moment.
                next = now
                continue
            }
            val card = holder.tag as Card
            val size = SizeF(holder.width / density, holder.height / density)
            val views = WidgetRenderer.card(this, card.id, size, now)
            val content = holder.getChildAt(0)
            if (content != null && card.layoutId == views.layoutId) {
                views.reapply(this, content)
            } else {
                holder.removeAllViews()
                holder.addView(views.apply(this, holder))
                card.layoutId = views.layoutId
            }
            next = minOf(next, TimerStore.get(this, card.id).nextChange(now))
        }
        return next
    }

    private fun newCard(id: Int): FrameLayout = FrameLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            resources.getDimensionPixelSize(R.dimen.app_timer_height)
        ).apply { bottomMargin = resources.getDimensionPixelSize(R.dimen.app_timer_gap) }
        tag = Card(id)
        setOnClickListener { tap(id) }
    }

    /** The same as a tap on the widget: the timer moves to its next state. */
    private fun tap(id: Int) {
        TimerStore.tap(this, id)
        if (id != TimerStore.APP_TIMER) {
            WidgetRenderer.render(this, AppWidgetManager.getInstance(this), id)
        }
        TickService.sync(this, Diagnostics.Source.APP)
        handler.removeCallbacks(refresh)
        refresh.run()
    }

    companion object {
        // Limits of the wait between two redraws, in milliseconds.
        private const val MIN_DELAY = 20L
        private const val STATUS_PERIOD = 1000L

        /** True while the app screen is on screen; the process must not end then (see [App]). */
        @Volatile
        var visible = false
            private set
    }
}
