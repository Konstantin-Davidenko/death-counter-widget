package lv.konst.deathcounter

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle

/**
 * The home-screen widget. A tap moves that widget's timer to its next state (running, frozen,
 * off). Every update recomputes the number from the stored timer, so the widget is correct even
 * when [TickService] is not running.
 */
class DeathWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TAP -> {
                val id = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
                )
                if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    TimerStore.tap(context, id)
                    WidgetRenderer.render(context, AppWidgetManager.getInstance(context), id)
                }
                // A tap on a widget is one of the cases where Android allows starting the service.
                TickService.sync(context, Diagnostics.Source.TAP)
            }

            // Both broadcasts are allowed to start a foreground service from the background.
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                WidgetRenderer.renderAll(context)
                TickService.sync(context, Diagnostics.Source.BOOT)
            }

            else -> super.onReceive(context, intent)
        }
        App.exitWhenIdle(context)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { WidgetRenderer.render(context, manager, it) }
        // Usually refused here (background start); harmless, and the next tap starts it.
        TickService.sync(context, Diagnostics.Source.UPDATE)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle
    ) {
        // The widget was resized: lay it out again for the new size.
        WidgetRenderer.render(context, manager, id)
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        TimerStore.forget(context, ids)
        WidgetRenderer.forget(ids)
        // Stops the service if the removed widget was the last one counting.
        TickService.sync(context, Diagnostics.Source.UPDATE)
    }

    companion object {
        const val ACTION_TAP = "lv.konst.deathcounter.action.TAP"
    }
}
