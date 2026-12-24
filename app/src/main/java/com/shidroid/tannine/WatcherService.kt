package com.shidroid.tannine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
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
import android.os.SystemClock
import androidx.core.content.ContextCompat

class WatcherService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: Prefs
    private lateinit var controller: TimeoutController
    private lateinit var detector: ForegroundAppDetector

    private var screenOn = true

    /** When the grace wait ends, in elapsedRealtime. 0 means no grace wait. */
    private var graceEndsAt = 0L

    private val graceTick = Runnable { evaluate() }

    private val poll = object : Runnable {
        override fun run() {
            evaluate()
            schedulePoll()
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> onScreenOff()
                Intent.ACTION_SCREEN_ON -> onScreenOn()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        controller = TimeoutController(this)
        detector = ForegroundAppDetector(this)
        startInForeground()

        screenOn = getSystemService(PowerManager::class.java).isInteractive

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        ContextCompat.registerReceiver(this, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        DetectionBridge.listener = {
            handler.post { if (prefs.detectionMethod == DetectionMethod.ACCESSIBILITY) evaluate() }
        }

        if (screenOn) startEvaluating() else controller.restore()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startEvaluating()
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(poll)
        handler.removeCallbacks(graceTick)
        DetectionBridge.listener = null
        runCatching { unregisterReceiver(screenReceiver) }
        controller.restore()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun onScreenOff() {
        screenOn = false
        handler.removeCallbacks(poll)
        cancelGrace()
        detector.reset()
        DetectionBridge.clearForeground()
        controller.restore()
    }

    private fun onScreenOn() {
        screenOn = true
        startEvaluating()
    }

    private fun startEvaluating() {
        handler.removeCallbacks(poll)
        evaluate()
        schedulePoll()
    }

    private fun schedulePoll() {
        handler.removeCallbacks(poll)
        if (prefs.enabled && WatchPolicy.shouldPoll(screenOn, prefs.universalMode, prefs.detectionMethod)) {
            handler.postDelayed(poll, WatchPolicy.POLL_MS)
        }
    }

    private fun cancelGrace() {
        graceEndsAt = 0L
        handler.removeCallbacks(graceTick)
    }

    /** Checks whether a chosen app is in front, using the active detection method. */
    private fun isChosenAppInFront(method: DetectionMethod): Boolean {
        val pkg = when (method) {
            DetectionMethod.ACCESSIBILITY -> DetectionBridge.foreground
            DetectionMethod.USAGE_ACCESS ->
                if (ForegroundAppDetector.hasAccess(this)) detector.poll() else null
            DetectionMethod.NONE -> null
        }
        return pkg != null && pkg in prefs.triggerApps
    }

    /** In accessibility mode, use one usage-history read to find an app that is already in front. */
    private fun seedAccessibilityForeground() {
        val needed = WatchPolicy.shouldSeedFromHistory(
            screenOn = screenOn,
            universalMode = prefs.universalMode,
            method = prefs.detectionMethod,
            knownForeground = DetectionBridge.foreground
        )
        if (!needed || !ForegroundAppDetector.hasAccess(this)) return
        val pkg = detector.recentForeground() ?: return
        DetectionBridge.seedForeground(pkg)
    }

    private fun evaluate() {
        if (!prefs.enabled) {
            cancelGrace()
            controller.restore()
            return
        }
        seedAccessibilityForeground()
        val universal = prefs.universalMode
        val method = prefs.detectionMethod
        val inFront = if (universal || !screenOn) false else isChosenAppInFront(method)
        val now = SystemClock.elapsedRealtime()
        val gracePending = graceEndsAt != 0L
        val action = WatchPolicy.decide(
            screenOn = screenOn,
            universalMode = universal,
            chosenAppInFront = inFront,
            overridden = controller.isOverridden,
            gracePending = gracePending,
            graceExpired = gracePending && now >= graceEndsAt
        )
        when (action) {
            WatchPolicy.Action.KEEP_AWAKE -> {
                cancelGrace()
                controller.applyNever()
            }
            WatchPolicy.Action.RESTORE -> {
                cancelGrace()
                controller.restore()
            }
            WatchPolicy.Action.WAIT_GRACE -> {
                if (!gracePending) {
                    graceEndsAt = now + WatchPolicy.GRACE_MS
                    handler.removeCallbacks(graceTick)
                    handler.postDelayed(graceTick, WatchPolicy.GRACE_MS)
                }
            }
            WatchPolicy.Action.IGNORE -> cancelGrace()
        }
    }

    private fun startInForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.app_name), NotificationManager.IMPORTANCE_MIN)
        )
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_tea)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
    }

    companion object {
        private const val CHANNEL = "watcher"

        fun start(context: Context) {
            context.startForegroundService(Intent(context, WatcherService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, WatcherService::class.java))
        }
    }
}
