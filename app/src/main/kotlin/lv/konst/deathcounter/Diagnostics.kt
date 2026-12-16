package lv.konst.deathcounter

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.PowerManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * What the ticking service did last, shown on the app screen ([MainActivity]).
 *
 * A widget has no screen of its own to report problems on, and Android may refuse to start the
 * service without telling the user. This makes such a case visible instead of silent.
 */
internal object Diagnostics {

    private const val PREFS = "diagnostics"
    private const val KEY_START = "start_"
    private const val KEY_FOREGROUND = "foreground"
    private const val KEY_TICK_ERROR = "tick_error"
    private const val KEY_CRASH = "crash"

    /** Every way the service gets started; [TickService.sync] records the outcome of each. */
    enum class Source { CONFIGURE, TAP, BOOT, UPDATE, APP }

    // Live state of this process; reset when the process dies.
    @Volatile var serviceCreatedAt = 0L
    @Volatile var ticks = 0L
    @Volatile var lastTickAt = 0L
    private var lastTickError: String? = null

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun clock(millis: Long): String =
        SimpleDateFormat("dd.MM HH:mm:ss", Locale.ROOT).format(Date(millis))

    private fun describe(e: Throwable): String = "${e.javaClass.simpleName}: ${e.message}"

    private fun note(context: Context, key: String, text: String) {
        prefs(context).edit().putString(key, "${clock(System.currentTimeMillis())}  $text").apply()
    }

    /** Result of asking Android to start the service; [error] is null when it was accepted. */
    fun startRequested(context: Context, source: Source, error: Throwable?) {
        note(context, KEY_START + source.name, error?.let(::describe) ?: "OK")
    }

    /** Result of Service.startForeground(); [error] is null when it worked. */
    fun foregroundEntered(context: Context, error: Throwable?) {
        note(context, KEY_FOREGROUND, error?.let(::describe) ?: "OK")
    }

    fun tickDone() {
        ticks++
        lastTickAt = System.currentTimeMillis()
    }

    fun tickFailed(context: Context, error: Throwable) {
        val text = describe(error)
        // A failing tick fails every second; store the message only when it changes.
        if (text != lastTickError) {
            lastTickError = text
            note(context, KEY_TICK_ERROR, text)
        }
    }

    /**
     * Keeps the reason of a crash, which would otherwise be lost with the process. Written with
     * commit(): the process ends right after this, an asynchronous write would not finish.
     */
    @SuppressLint("ApplySharedPref")
    fun crashed(context: Context, error: Throwable) {
        val where = error.stackTrace.firstOrNull { it.className.startsWith(context.packageName) }
        prefs(context).edit()
            .putString(KEY_CRASH, "${clock(System.currentTimeMillis())}  ${describe(error)} at $where")
            .commit()
    }

    /** The whole state as text for the app screen. */
    fun report(context: Context): String {
        val prefs = prefs(context)
        val none = context.getString(R.string.diag_none)
        val lines = ArrayList<String>()
        lines += if (TickService.running) {
            context.getString(R.string.diag_service_running, clock(serviceCreatedAt))
        } else {
            context.getString(R.string.diag_service_stopped)
        }
        lines += context.getString(
            R.string.diag_foreground, prefs.getString(KEY_FOREGROUND, null) ?: none
        )
        lines += context.getString(
            R.string.diag_ticks, ticks, if (lastTickAt > 0L) clock(lastTickAt) else none
        )
        for (source in Source.values()) {
            val result = prefs.getString(KEY_START + source.name, null) ?: continue
            lines += context.getString(R.string.diag_start, source.name, result)
        }
        lines += context.getString(
            R.string.diag_tick_error, prefs.getString(KEY_TICK_ERROR, null) ?: none
        )
        lines += context.getString(R.string.diag_crash, prefs.getString(KEY_CRASH, null) ?: none)
        lines += context.getString(R.string.diag_widgets, WidgetRenderer.describe(context))
        val interactive = context.getSystemService(PowerManager::class.java).isInteractive
        lines += context.getString(R.string.diag_screen, interactive.toString())
        lines += context.getString(
            R.string.diag_system, Build.VERSION.RELEASE, Build.VERSION.SDK_INT, Build.MODEL,
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        )
        return lines.joinToString("\n\n")
    }
}
