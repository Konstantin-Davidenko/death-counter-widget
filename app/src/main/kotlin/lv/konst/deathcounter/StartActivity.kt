package lv.konst.deathcounter

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle

/**
 * Invisible "configuration" step that the launcher runs when a widget is placed.
 *
 * It shows nothing. It exists because Android lets an activity start the foreground service,
 * while the plain "widget added" broadcast may not: with it the number ticks right after the
 * widget is placed, without waiting for the first tap.
 */
class StartActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED)
        } else {
            // The count starts at the moment the widget is added.
            TimerStore.start(this, id)
            WidgetRenderer.render(this, AppWidgetManager.getInstance(this), id)
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
        }
        TickService.sync(this, Diagnostics.Source.CONFIGURE)
        finish()
    }
}
