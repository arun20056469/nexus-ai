package com.nexusai.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.nexusai.app.MainActivity
import com.nexusai.app.R
import com.nexusai.app.data.Preferences
import com.nexusai.app.data.Recommendation
import com.nexusai.app.data.RecommendationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.abs

class AssistantService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var detector: ForegroundDetector
    private lateinit var repository: RecommendationRepository
    private lateinit var prefs: Preferences

    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val autoShown = mutableSetOf<String>()

    private var bubble: View? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panel: View? = null
    private var panelBody: LinearLayout? = null
    private var panelSubtitle: TextView? = null

    private var lastPackage: String? = null
    private var fetchJob: Job? = null

    private val pollRunnable = object : Runnable {
        override fun run() {
            pollForeground()
            handler.postDelayed(this, POLL_INTERVAL_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        detector = ForegroundDetector(this)
        repository = RecommendationRepository(this)
        prefs = Preferences(this)

        startAsForeground()
        addBubble()
        handler.post(pollRunnable)
    }

    private fun startAsForeground() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "NEXUS Assistant",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Keeps the technical recommendation assistant ready."
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("NEXUS AI is active")
            .setContentText("Technical recommendations ready for supported apps")
            .setSmallIcon(R.drawable.ic_stat_nexus)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun addBubble() {
        if (bubble != null) return
        val size = dp(56)
        val view = TextView(this).apply {
            text = "N"
            setTextColor(Color.WHITE)
            textSize = 22f
            gravity = Gravity.CENTER
            setTypeface(typeface, Typeface.BOLD)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                colors = intArrayOf(Color.parseColor("#4F7CFF"), Color.parseColor("#25D0C0"))
                gradientType = GradientDrawable.LINEAR_GRADIENT
            }
            elevation = dp(10).toFloat()
        }

        val params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(16)
            y = dp(180)
        }

        attachDrag(view, params)

        try {
            windowManager.addView(view, params)
            bubble = view
            bubbleParams = params
        } catch (t: Throwable) {
            stopSelf()
        }
    }

    private fun attachDrag(view: View, params: WindowManager.LayoutParams) {
        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) moved = true
                    params.x = initialX - dx
                    params.y = initialY + dy
                    try {
                        windowManager.updateViewLayout(view, params)
                    } catch (_: Throwable) {
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) togglePanel()
                    true
                }

                else -> false
            }
        }
    }

    private fun togglePanel() {
        if (panel != null) {
            hidePanel()
            return
        }
        showPanel()
        requestRecommendations(lastPackage)
    }

    private fun showPanel() {
        if (panel != null) return

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor("#F7F9FF"))
                setStroke(dp(1), Color.parseColor("#4F7CFF"))
            }
            elevation = dp(12).toFloat()
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "NEXUS AI"
            setTextColor(Color.parseColor("#0B1020"))
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
        }

        val close = TextView(this).apply {
            text = "  X  "
            setTextColor(Color.parseColor("#4F7CFF"))
            textSize = 16f
            setOnClickListener { hidePanel() }
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
        )
        header.addView(close)
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "Preparing recommendations..."
            setTextColor(Color.parseColor("#5A6478"))
            textSize = 12f
            setPadding(0, dp(2), 0, dp(8))
        }
        panelSubtitle = subtitle
        root.addView(subtitle)

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        panelBody = body
        scroll.addView(body)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(300),
            ),
        )

        val params = WindowManager.LayoutParams(
            dp(320),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
        }

        try {
            windowManager.addView(root, params)
            panel = root
        } catch (t: Throwable) {
            panel = null
            panelBody = null
            panelSubtitle = null
        }
    }

    private fun hidePanel() {
        panel?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Throwable) {
            }
        }
        panel = null
        panelBody = null
        panelSubtitle = null
    }

    private fun requestRecommendations(packageName: String?) {
        fetchJob?.cancel()
        panelSubtitle?.text = "Fetching personalized picks..."

        fetchJob = scope.launch {
            val result = repository.fetch(
                packageName = packageName ?: "",
                domains = prefs.selectedDomains.toList(),
                difficulty = prefs.difficulty,
                limit = 10,
            )
            renderItems(result.items, result.offline, packageName)
        }
    }

    private fun renderItems(
        items: List<Recommendation>,
        offline: Boolean,
        packageName: String?,
    ) {
        val body = panelBody ?: return
        val label = packageName?.let { Preferences.PACKAGE_LABELS[it] ?: it }
        panelSubtitle?.text = when {
            label != null -> "Technical picks while using $label"
            offline -> "Free offline technical picks"
            else -> "Personalized technical picks"
        }

        body.removeAllViews()
        if (items.isEmpty()) {
            body.addView(
                TextView(this).apply {
                    text = "No recommendations yet. Set a live API URL in the app."
                    setTextColor(Color.parseColor("#5A6478"))
                    textSize = 12f
                },
            )
            return
        }

        items.forEach { item -> body.addView(buildRow(item)) }
    }

    private fun buildRow(item: Recommendation): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }

        val domain = TextView(this).apply {
            text = "${item.domain} · ${item.difficulty}"
            setTextColor(Color.parseColor("#4F7CFF"))
            textSize = 10f
            setTypeface(typeface, Typeface.BOLD)
        }

        val title = TextView(this).apply {
            text = item.title
            setTextColor(Color.parseColor("#0B1020"))
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(2), 0, dp(2))
        }

        val description = TextView(this).apply {
            text = item.description
            setTextColor(Color.parseColor("#5A6478"))
            textSize = 11f
            maxLines = 3
        }

        container.addView(domain)
        container.addView(title)
        container.addView(description)

        if (item.url.isNotBlank()) {
            container.setOnClickListener { openUrl(item.url) }
        }
        return container
    }

    private fun pollForeground() {
        val packageName = detector.foregroundPackage() ?: return
        if (packageName == this.packageName) {
            bubble?.visibility = View.GONE
            return
        }
        if (packageName == lastPackage) return

        lastPackage = packageName
        val supported = prefs.enabledPackages.contains(packageName)
        bubble?.visibility = if (supported) View.VISIBLE else View.GONE

        if (supported) {
            hidePanel()
            if (autoShown.add(packageName)) {
                showPanel()
            }
            requestRecommendations(packageName)
        }
    }

    private fun openUrl(url: String) {
        if (url.isBlank()) return
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: Throwable) {
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(pollRunnable)
        fetchJob?.cancel()
        scope.cancel()
        hidePanel()
        bubble?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Throwable) {
            }
        }
        bubble = null
        bubbleParams = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val CHANNEL_ID = "nexus_assistant"
        private const val NOTIFICATION_ID = 1001
        private const val POLL_INTERVAL_MS = 6_000L
    }
}
