package lv.konst.deathcounter

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.text.format.DateUtils
import android.util.SizeF
import android.widget.RemoteViews
import java.util.Locale

/**
 * Builds the RemoteViews of the widget (the app screen shows the same picture, see [card]).
 *
 * Every update is a complete one: number, label, elapsed-time chronometer and the tap action.
 * AppWidgetManager.partiallyUpdateAppWidget() must not be used here: Android merges only the
 * top-level actions of a partial update, and a RemoteViews made of several sizes keeps its actions
 * inside the per-size children, so such a partial update changes nothing on screen.
 */
internal object WidgetRenderer {

    /** The layouts; the launcher-reported size of the widget decides which one is used. */
    private enum class Shape(val layoutId: Int) {
        /** One cell high (2x1, 4x1): skull beside the number. */
        SHORT(R.layout.widget_short),

        /** Narrow and about square: skull above the number, as large as the space left. */
        STACK(R.layout.widget_stack),

        /** Narrow and tall: the same with a fixed-size skull, centred. */
        STACK_TALL(R.layout.widget_stack_tall),

        /** 2x2 on most phones, 4x2 and larger: skull on one side, texts on the other. */
        WIDE(R.layout.widget_wide),
    }

    // Size limits between the layouts, in dp.
    private const val STACK_MIN_HEIGHT = 130f
    private const val STACK_TALL_MIN_HEIGHT = 215f
    private const val WIDE_MIN_WIDTH = 200f

    // Share of the row width given to the number; must match layout_weight in the layouts.
    private const val SHORT_COUNT_WEIGHT = 0.74f
    private const val WIDE_COUNT_WEIGHT = 0.70f

    /**
     * Launchers report a widget a little larger than they draw it, so a label is used only
     * when it fits into this share of the computed width.
     */
    private const val LABEL_FIT = 0.9f

    /** Used until the launcher reports the real size of a widget. */
    private val FALLBACK_SIZE = SizeF(130f, 130f)

    /** Sizes last reported by the launcher for each widget id (portrait first). */
    private val sizeCache = HashMap<Int, List<SizeF>>()

    /** The number each widget shows now: a tick redraws a widget only when its number changes. */
    private val shownCount = HashMap<Int, Long>()

    /** Chronometer base of each timer, kept between ticks so the elapsed time does not jitter. */
    private val chronoCache = HashMap<Int, ChronoBase>()

    private class ChronoBase(val startedAt: Long, val base: Long)

    private var englishResources: Resources? = null
    private val labelPaint = Paint().apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    fun widgetIds(context: Context): IntArray = AppWidgetManager.getInstance(context)
        .getAppWidgetIds(ComponentName(context, DeathWidgetProvider::class.java))

    /** The widgets whose timer is counting. */
    fun runningIds(context: Context): List<Int> =
        widgetIds(context).filter { TimerStore.get(context, it).state == Timer.State.RUNNING }

    /** True when there are widgets and every one of them is switched off. */
    fun allOff(context: Context): Boolean {
        val ids = widgetIds(context)
        return ids.isNotEmpty() && ids.all { TimerStore.get(context, it).state == Timer.State.OFF }
    }

    fun renderAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        widgetIds(context).forEach { render(context, manager, it) }
    }

    /** Update of one widget after something changed: its size is read again. */
    fun render(context: Context, manager: AppWidgetManager, id: Int) {
        val sizes = readSizes(manager.getAppWidgetOptions(id))
        sizeCache[id] = sizes
        chronoCache.remove(id)
        update(context, manager, id, sizes, TimerStore.get(context, id), System.currentTimeMillis())
    }

    /**
     * Redraws the running widgets whose number has changed, with the sizes already known.
     * Returns the time at which the next number changes, or [Timer.NEVER] when no widget is
     * counting.
     */
    fun tickAll(context: Context): Long {
        val manager = AppWidgetManager.getInstance(context)
        val now = System.currentTimeMillis()
        var next = Timer.NEVER
        for (id in widgetIds(context)) {
            val timer = TimerStore.get(context, id)
            if (timer.state != Timer.State.RUNNING) continue
            if (shownCount[id] != timer.count(now)) {
                val sizes = sizeCache[id]
                    ?: readSizes(manager.getAppWidgetOptions(id)).also { sizeCache[id] = it }
                update(context, manager, id, sizes, timer, now)
            }
            next = minOf(next, timer.nextChange(now))
        }
        return next
    }

    fun forget(ids: IntArray) {
        ids.forEach {
            sizeCache.remove(it)
            shownCount.remove(it)
            chronoCache.remove(it)
        }
    }

    /** States, sizes and layouts of the placed widgets, for the app screen. */
    fun describe(context: Context): String {
        val manager = AppWidgetManager.getInstance(context)
        return widgetIds(context).joinToString("; ") { id ->
            val sizes = readSizes(manager.getAppWidgetOptions(id))
            "#$id ${TimerStore.get(context, id).state.name} " + sizes.joinToString(", ") {
                "${it.width.toInt()}x${it.height.toInt()} ${shapeOf(it).name}"
            }
        }.ifEmpty { context.getString(R.string.diag_none) }
    }

    /**
     * The picture of the timer [id] at one size, without a tap action: the app screen inflates
     * it, so the app shows exactly what the widget shows.
     */
    fun card(context: Context, id: Int, size: SizeF, now: Long): RemoteViews =
        build(context, id, TimerStore.get(context, id), now, size, tappable = false)

    private fun update(
        context: Context, manager: AppWidgetManager, id: Int, sizes: List<SizeF>, timer: Timer,
        now: Long
    ) {
        shownCount[id] = timer.count(now)
        manager.updateAppWidget(id, forSizes(context, sizes) { size ->
            build(context, id, timer, now, size, tappable = true)
        })
    }

    private fun build(
        context: Context, id: Int, timer: Timer, now: Long, size: SizeF, tappable: Boolean
    ): RemoteViews {
        val shape = shapeOf(size)
        val box = countBox(context.resources, shape, size)
        val count = timer.count(now)
        val text = DeathStats.format(count)
        return RemoteViews(context.packageName, shape.layoutId).also { views ->
            views.setImageViewBitmap(R.id.count, CountPainter.paint(context, text, box, timer.state))
            views.setContentDescription(R.id.count, text)
            views.setTextViewText(R.id.label, label(context, shape, timer.state, count, box.width))
            if (timer.state == Timer.State.RUNNING) {
                // The elapsed time ticks by itself inside the launcher.
                views.setChronometer(R.id.chrono, chronoBase(id, timer, now), null, true)
            } else {
                // A stopped chronometer shows the time since its base as of the moment its view
                // is created, which may be much later. The fixed text is set after it instead.
                views.setChronometer(R.id.chrono, SystemClock.elapsedRealtime(), null, false)
                views.setTextViewText(
                    R.id.chrono,
                    if (timer.state == Timer.State.FROZEN) {
                        DateUtils.formatElapsedTime(timer.frozenElapsed / 1000L)
                    } else {
                        context.getString(R.string.time_off)
                    }
                )
            }
            if (tappable) {
                views.setOnClickPendingIntent(android.R.id.background, tapIntent(context, id))
            }
        }
    }

    private fun chronoBase(id: Int, timer: Timer, now: Long): Long {
        chronoCache[id]?.let { if (it.startedAt == timer.startedAt) return it.base }
        val base = SystemClock.elapsedRealtime() - timer.elapsed(now)
        chronoCache[id] = ChronoBase(timer.startedAt, base)
        return base
    }

    /**
     * The longest label that fits. A running timer has the full label (label_since_last_tap),
     * a shorter one (label_since_tap_short) and the noun alone, with the noun in the plural form
     * that matches the number; a frozen or switched-off timer says so instead.
     */
    private fun label(
        context: Context, shape: Shape, state: Timer.State, count: Long, widthDp: Float
    ): String {
        val resources = english(context)
        val noun = resources.getQuantityString(R.plurals.deaths, DeathStats.pluralQuantity(count))
        // From the longest to the shortest.
        val labels = when (state) {
            Timer.State.RUNNING -> listOf(
                resources.getString(R.string.label_since_last_tap, noun),
                resources.getString(R.string.label_since_tap_short, noun),
                noun,
            )

            Timer.State.FROZEN -> listOf(
                resources.getString(R.string.label_paused, noun),
                resources.getString(R.string.label_paused_short),
            )

            Timer.State.OFF -> listOf(
                resources.getString(R.string.label_off),
                resources.getString(R.string.label_off_short),
            )
        }
        // The one-line layout has room for a single word next to the time.
        if (shape == Shape.SHORT) return labels.last()
        val textSize = if (shape == Shape.WIDE) R.dimen.text_label_wide else R.dimen.text_label
        // Measured in dp: a text size of N gives widths in the same unit.
        labelPaint.textSize = resources.getDimension(textSize) / resources.displayMetrics.density
        return labels.firstOrNull { labelPaint.measureText(it) <= widthDp * LABEL_FIT }
            ?: labels.last()
    }

    /**
     * The text is English whatever the phone language is, so the plural form must be chosen by
     * the English rules too (with a Russian system locale Android would say "21 death").
     */
    private fun english(context: Context): Resources = englishResources ?: run {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(Locale.ENGLISH)
        context.applicationContext.createConfigurationContext(configuration).resources
            .also { englishResources = it }
    }

    private fun tapIntent(context: Context, id: Int): PendingIntent {
        val intent = Intent(context, DeathWidgetProvider::class.java)
            .setAction(DeathWidgetProvider.ACTION_TAP)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        return PendingIntent.getBroadcast(
            context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    // ---- Sizes -------------------------------------------------------------------------------

    private fun shapeOf(size: SizeF): Shape = when {
        size.height < STACK_MIN_HEIGHT -> Shape.SHORT
        size.width >= WIDE_MIN_WIDTH -> Shape.WIDE
        size.height >= STACK_TALL_MIN_HEIGHT -> Shape.STACK_TALL
        else -> Shape.STACK
    }

    /**
     * One RemoteViews per reported size. On Android 12+ the launcher picks the one that matches
     * its current orientation; before that the current orientation is picked here.
     */
    private inline fun forSizes(
        context: Context, sizes: List<SizeF>, make: (SizeF) -> RemoteViews
    ): RemoteViews {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sizes.size > 1) {
            return RemoteViews(sizes.associateWith(make))
        }
        val landscape =
            context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        return make(if (landscape) sizes.last() else sizes.first())
    }

    /** Sizes of the widget in dp as reported by the launcher: portrait first, then landscape. */
    private fun readSizes(options: Bundle): List<SizeF> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            @Suppress("DEPRECATION")
            val exact: List<SizeF>? =
                options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES)
            if (!exact.isNullOrEmpty()) return exact.distinct()
        }
        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
        val maxWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH)
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
        val maxHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
        if (minWidth <= 0 || maxHeight <= 0) return listOf(FALLBACK_SIZE)
        val portrait = SizeF(minWidth.toFloat(), maxHeight.toFloat())
        if (maxWidth <= 0 || minHeight <= 0) return listOf(portrait)
        return listOf(portrait, SizeF(maxWidth.toFloat(), minHeight.toFloat())).distinct()
    }

    /**
     * Space left for the number in dp. Mirrors the paddings and weights of the layouts;
     * [CountPainter] makes the number as large as this box allows.
     */
    private fun countBox(resources: Resources, shape: Shape, size: SizeF): SizeF {
        fun dp(id: Int) = resources.getDimension(id) / resources.displayMetrics.density
        return when (shape) {
            Shape.SHORT -> SizeF(
                (size.width - 2 * dp(R.dimen.short_pad_h)) * SHORT_COUNT_WEIGHT
                    - dp(R.dimen.short_count_gap),
                size.height - dp(R.dimen.short_garland) - dp(R.dimen.short_pad_top)
                    - dp(R.dimen.short_pad_bottom) - dp(R.dimen.short_info_row),
            )

            Shape.STACK -> SizeF(
                size.width - 2 * dp(R.dimen.stack_pad_h),
                size.height - dp(R.dimen.stack_garland) - dp(R.dimen.stack_pad_top)
                    - dp(R.dimen.stack_pad_bottom) - dp(R.dimen.stack_label_row)
                    - dp(R.dimen.stack_chrono_row) - dp(R.dimen.stack_skull_min),
            )

            Shape.STACK_TALL -> SizeF(
                size.width - 2 * dp(R.dimen.stack_pad_h),
                size.height - dp(R.dimen.stack_garland) - dp(R.dimen.stack_pad_top)
                    - dp(R.dimen.stack_pad_bottom) - dp(R.dimen.stack_label_row)
                    - dp(R.dimen.stack_chrono_row) - dp(R.dimen.stack_tall_skull)
                    - dp(R.dimen.stack_tall_gap),
            )

            Shape.WIDE -> SizeF(
                (size.width - 2 * dp(R.dimen.wide_pad_h)) * WIDE_COUNT_WEIGHT
                    - dp(R.dimen.wide_count_gap),
                size.height - dp(R.dimen.wide_garland) - dp(R.dimen.wide_pad_top)
                    - dp(R.dimen.wide_pad_bottom) - dp(R.dimen.wide_label_row)
                    - dp(R.dimen.wide_chrono_row),
            )
        }
    }
}
