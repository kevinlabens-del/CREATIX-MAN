package com.creatix.man.overlay

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.creatix.man.CreatixApplication
import com.creatix.man.MainActivity
import com.creatix.man.R
import com.creatix.man.engine.CreatixManEngine
import com.creatix.man.engine.EngineEvent
import com.creatix.man.render.CreatixManView
import com.creatix.man.render.RetroSoundPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class OverlayAnimationService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val engine = CreatixManEngine()
    private val soundPlayer = RetroSoundPlayer()
    private lateinit var windowManager: WindowManager
    private var animationView: CreatixManView? = null
    private var stopView: TextView? = null
    private var soundEnabled = true

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WindowManager::class.java)
        createNotificationChannel()
        observeEngine()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val animationId = intent?.getStringExtra(EXTRA_ANIMATION_ID)
        if (animationId.isNullOrBlank() || !OverlayPermissionManager.canDraw(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        startAsForeground(animationId)
        if (animationView == null) addOverlayViews()
        serviceScope.launch {
            val application = application as CreatixApplication
            soundEnabled = application.container.settingsRepository.settings.first().soundEnabled
            val animation = application.container.catalogRepository.resolve(animationId)
            if (animation == null || !animation.available) {
                stopSelf()
                return@launch
            }
            engine.play(animation.sketch)
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        engine.close()
        soundPlayer.release()
        animationView?.let(::removeSafely)
        stopView?.let(::removeSafely)
        animationView = null
        stopView = null
        serviceScope.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun observeEngine() {
        serviceScope.launch {
            engine.frames.collect { animationView?.updateFrame(it) }
        }
        serviceScope.launch {
            engine.events.collect { event ->
                when (event) {
                    is EngineEvent.Sound -> if (soundEnabled) soundPlayer.play(event.cue)
                    is EngineEvent.Completed -> {
                        delay(220L)
                        stopSelf()
                    }
                    is EngineEvent.Stopped -> Unit
                }
            }
        }
    }

    private fun addOverlayViews() {
        val animation = CreatixManView(this)
        val animationParams = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        windowManager.addView(animation, animationParams)
        animationView = animation

        val stop = TextView(this).apply {
            text = getString(R.string.overlay_stop)
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(dp(12), 0, dp(12), 0)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(3).toFloat()
                setColor(Color.argb(225, 20, 23, 36))
                setStroke(dp(2), Color.rgb(255, 60, 172))
            }
            contentDescription = "Arrêter immédiatement l'animation CREATIX'MAN"
            setOnClickListener { stopSelf() }
        }
        val stopParams = WindowManager.LayoutParams(
            dp(108),
            dp(42),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(46)
        }
        windowManager.addView(stop, stopParams)
        stopView = stop
    }

    private fun startAsForeground(animationId: String) {
        val openIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stopIntent = PendingIntent.getService(
            this,
            11,
            Intent(this, OverlayAnimationService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.overlay_running))
            .setContentText(animationId)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, getString(R.string.overlay_stop), stopIntent)
            .build()
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.overlay_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.overlay_channel_description)
            setSound(null, null)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun removeSafely(view: android.view.View) {
        runCatching { windowManager.removeViewImmediate(view) }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val CHANNEL_ID = "creatix_overlay"
        private const val NOTIFICATION_ID = 9101
        private const val ACTION_START = "com.creatix.man.action.START_OVERLAY"
        private const val ACTION_STOP = "com.creatix.man.action.STOP_OVERLAY"
        private const val EXTRA_ANIMATION_ID = "animation_id"

        fun start(context: Context, animationId: String): Boolean {
            if (!OverlayPermissionManager.canDraw(context)) return false
            val intent = Intent(context, OverlayAnimationService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_ANIMATION_ID, animationId)
            ContextCompat.startForegroundService(context, intent)
            return true
        }

        fun stop(context: Context) {
            context.startService(Intent(context, OverlayAnimationService::class.java).setAction(ACTION_STOP))
        }
    }
}
