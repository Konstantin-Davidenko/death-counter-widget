package lv.konst.deathcounter

import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.Process

/**
 * Records crashes for [Diagnostics], and ends the process once every widget is switched off.
 *
 * Android would keep the idle process in memory for a while. The user wants it gone while the
 * counter is off, and the next tap on a widget starts it again.
 */
class App : Application() {

    private val handler = Handler(Looper.getMainLooper())

    private val exit = Runnable {
        if (!MainActivity.visible && !TickService.running && WidgetRenderer.allOff(this)) {
            Process.killProcess(Process.myPid())
        }
    }

    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                Diagnostics.crashed(this, error)
            } catch (ignored: Throwable) {
                // Nothing more can be done here; let Android handle the crash.
            }
            previous?.uncaughtException(thread, error)
        }
    }

    companion object {
        /** Long enough for the work in progress (a redraw, a stopping service) to finish. */
        private const val EXIT_DELAY = 1000L

        /**
         * Call after anything that may have been the last piece of work: a handled broadcast,
         * the end of the service, the app screen being left. The process ends shortly after,
         * unless something is still on screen or still counting.
         */
        fun exitWhenIdle(context: Context) {
            val app = context.applicationContext as? App ?: return
            app.handler.removeCallbacks(app.exit)
            app.handler.postDelayed(app.exit, EXIT_DELAY)
        }
    }
}
