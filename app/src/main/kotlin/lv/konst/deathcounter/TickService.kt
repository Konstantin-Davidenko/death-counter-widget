package lv.konst.deathcounter

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager

/**
 * Redraws the running widgets at every death (about twice a second) while the screen is on.
 * It runs only while at least one widget is counting; see [sync].
 *
 * It has to be a foreground service to stay alive, and a foreground service needs a notification.
 * The app never declares POST_NOTIFICATIONS, so on Android 13+ that notification is not shown in
 * the shade; Android only lists the app under "Active apps" in Quick Settings.
 */
class TickService : Service() {

    private val handler = Handler(Looper.getMainLooper())

    private val tick = Runnable {
        val next = try {
            WidgetRenderer.tickAll(this).also { Diagnostics.tickDone() }
        } catch (e: RuntimeException) {
            // One failed update must not end the ticking; the reason is kept for the app screen.
            Diagnostics.tickFailed(this, e)
            System.currentTimeMillis() + MAX_DELAY
        }
        schedule(next)
    }

    /** No ticking while the screen is off. */
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> stopTicking()
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> startTicking()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        Diagnostics.serviceCreatedAt = System.currentTimeMillis()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenReceiver, filter)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Always first: a service started as a foreground one must enter the foreground.
        val refused = enterForeground()
        Diagnostics.foregroundEntered(this, refused)
        if (refused != null || WidgetRenderer.runningIds(this).isEmpty()) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (getSystemService(PowerManager::class.java).isInteractive) startTicking()
        return START_STICKY
    }

    override fun onDestroy() {
        instance = null
        stopTicking()
        unregisterReceiver(screenReceiver)
        App.exitWhenIdle(this)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /** Returns the reason when Android refuses the foreground start, null when it worked. */
    private fun enterForeground(): RuntimeException? {
        val channel = NotificationChannel(
            CHANNEL_ID, getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW
        ).apply { setShowBadge(false) }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_counter)
            .setContentTitle(getString(R.string.app_name))
            .setOngoing(true)
            .build()

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            null
        } catch (e: RuntimeException) {
            // ForegroundServiceStartNotAllowedException or SecurityException.
            e
        }
    }

    private fun startTicking() {
        handler.removeCallbacks(tick)
        // Redraw at once: the number is correct immediately and the sizes are read again.
        try {
            WidgetRenderer.renderAll(this)
        } catch (e: RuntimeException) {
            Diagnostics.tickFailed(this, e)
        }
        handler.post(tick)
    }

    private fun stopTicking() {
        handler.removeCallbacks(tick)
    }

    /** Waits until the number of some widget changes; ends the service when none is counting. */
    private fun schedule(next: Long) {
        if (next == Timer.NEVER) {
            stopSelf()
            return
        }
        val delay = (next - System.currentTimeMillis()).coerceIn(MIN_DELAY, MAX_DELAY)
        handler.postDelayed(tick, delay)
    }

    companion object {
        private const val CHANNEL_ID = "ticker"
        private const val NOTIFICATION_ID = 1

        // Limits of the wait between two redraws, in milliseconds.
        private const val MIN_DELAY = 20L
        private const val MAX_DELAY = 1000L

        @Volatile
        private var instance: TickService? = null

        val running: Boolean
            get() = instance != null

        /**
         * Makes the service run exactly when some widget is counting: starts it if one is,
         * stops it if none is.
         *
         * Android allows the start from the background only after a tap on the widget, after
         * boot, after an app update, or from an activity. Everywhere else the call is refused;
         * the outcome is kept in [Diagnostics].
         */
        internal fun sync(context: Context, source: Diagnostics.Source) {
            if (WidgetRenderer.runningIds(context).isEmpty()) {
                // The service stops itself, so it can never be stopped before it has entered
                // the foreground (Android treats that as a crash).
                instance?.stopSelf()
                return
            }
            if (instance != null) return
            try {
                context.startForegroundService(Intent(context, TickService::class.java))
                Diagnostics.startRequested(context, source, null)
            } catch (e: RuntimeException) {
                // ForegroundServiceStartNotAllowedException (an IllegalStateException) on API 31+.
                Diagnostics.startRequested(context, source, e)
            }
        }
    }
}
