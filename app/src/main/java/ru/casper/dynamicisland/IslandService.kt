package ru.casper.dynamicisland

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.view.*
import android.view.animation.OvershootInterpolator
import android.widget.*
import kotlin.math.max

class IslandService : Service() {

    private lateinit var wm: WindowManager
    private var island: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null
    private var hideTask: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())
    private var receiver: BroadcastReceiver? = null

    private val channel = "dynamic_island_service"

    override fun onCreate() {
        super.onCreate()

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val notificationChannel = NotificationChannel(
            channel,
            "Dynamic Island",
            NotificationManager.IMPORTANCE_MIN
        )

        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(notificationChannel)

        val notification = Notification.Builder(this, channel)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Dynamic Island")
            .setContentText("Ожидание событий")
            .setOngoing(true)
            .build()

        startForeground(41, notification)

        IslandNotificationListener.callback = { title, detail ->
            showEvent(title, detail)
        }

        registerPowerEvents()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        if (intent?.action == ACTION_TEST) {
            showEvent("Dynamic Island", "Тест анимации POCO F3")
        }

        return START_STICKY
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun registerPowerEvents() {
        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_POWER_CONNECTED ->
                        showEvent("⚡ Зарядка", "Устройство подключено")

                    Intent.ACTION_POWER_DISCONNECTED ->
                        showEvent("Батарея", "Зарядное устройство отключено")
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }

        registerReceiver(receiver, filter)
    }

    private fun createIsland() {
        if (island != null) return

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(7), dp(18), dp(7))

            background = GradientDrawable().apply {
                setColor(Color.rgb(5, 6, 9))
                cornerRadius = dp(50).toFloat()
                setStroke(dp(1), 0xFF25262B.toInt())
            }

            elevation = dp(12).toFloat()
            alpha = 0f
            scaleX = 0.65f
            scaleY = 0.65f
        }

        val title = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            maxLines = 1
            typeface = Typeface.create(
                "sans-serif-medium",
                Typeface.NORMAL
            )
        }

        val detail = TextView(this).apply {
            setTextColor(0xFFB7BAC4.toInt())
            textSize = 10f
            gravity = Gravity.CENTER
            maxLines = 2
            visibility = View.GONE
        }

        root.addView(title)
        root.addView(detail)

        val p = WindowManager.LayoutParams(
            dp(116),
            dp(38),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(5)

            if (Build.VERSION.SDK_INT >= 28) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams
                        .LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }

        wm.addView(root, p)

        island = root
        params = p

        root.post {
            positionAtCamera()
            root.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(380)
                .setInterpolator(OvershootInterpolator(0.8f))
                .start()
        }

        root.setOnClickListener {
            val expanded = root.layoutParams.width == dp(116)

            p.width = if (expanded) dp(280) else dp(116)
            p.height = if (expanded) dp(76) else dp(38)

            detail.visibility =
                if (expanded) View.VISIBLE else View.GONE

            wm.updateViewLayout(root, p)
        }

        root.tag = Pair(title, detail)
    }

    private fun positionAtCamera() {
        val root = island ?: return
        val p = params ?: return

        if (Build.VERSION.SDK_INT >= 28) {
            val rect = root.rootWindowInsets
                ?.displayCutout
                ?.boundingRects
                ?.firstOrNull()

            if (rect != null) {
                p.y = max(0, rect.centerY() - dp(38) / 2)
                wm.updateViewLayout(root, p)
                return
            }
        }

        // POCO F3: центральная камера в верхней части дисплея.
        p.y = dp(5)
        wm.updateViewLayout(root, p)
    }

    fun showEvent(titleText: String, detailText: String) {
        handler.post {
            hideTask?.let { handler.removeCallbacks(it) }

            if (island == null) createIsland()

            val root = island ?: return@post
            val labels = root.tag as Pair<TextView, TextView>

            labels.first.text = titleText
            labels.second.text = detailText
            labels.second.visibility = View.VISIBLE

            val p = params ?: return@post
            p.width = dp(280)
            p.height = dp(76)

            wm.updateViewLayout(root, p)

            root.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(280)
                .setInterpolator(OvershootInterpolator())
                .start()

            hideTask = Runnable {
                root.animate()
                    .alpha(0f)
                    .scaleX(0.75f)
                    .scaleY(0.75f)
                    .setDuration(250)
                    .withEndAction {
                        if (island === root) {
                            try {
                                wm.removeView(root)
                            } catch (_: Exception) {}
                            island = null
                            params = null
                        }
                    }
                    .start()
            }

            handler.postDelayed(hideTask!!, 5000)
        }
    }

    override fun onDestroy() {
        hideTask?.let { handler.removeCallbacks(it) }

        receiver?.let {
            try {
                unregisterReceiver(it)
            } catch (_: Exception) {}
        }

        island?.let {
            try {
                wm.removeView(it)
            } catch (_: Exception) {}
        }

        island = null
        params = null

        IslandNotificationListener.callback = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null

    companion object {
        const val ACTION_TEST =
            "ru.casper.dynamicisland.ACTION_TEST"
    }
}
