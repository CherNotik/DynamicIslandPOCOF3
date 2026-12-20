package ru.casper.dynamicisland

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.*
import android.view.*
import android.widget.*
import kotlin.math.max

class IslandService : Service() {
    private lateinit var wm: WindowManager
    private var island: LinearLayout? = null
    private var title: TextView? = null
    private var detail: TextView? = null
    private var expanded = false
    private var batteryReceiver: BroadcastReceiver? = null
    private val channel = "dynamic_island_service"

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val n = Notification.Builder(this, channel).setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Dynamic Island активен").setContentText("Лёгкий режим отображения").build()
        startForeground(41, n)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        buildIsland()
        registerBattery()
        IslandNotificationListener.callback = { a, b -> showEvent(a, b) }
    }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val c = NotificationChannel(channel, "Работа острова", NotificationManager.IMPORTANCE_MIN)
            getSystemService(NotificationManager::class.java).createNotificationChannel(c)
        }
    }
    private fun buildIsland() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(22, 10, 22, 10)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.BLACK); cornerRadius = 100f
            }
            elevation = 14f
        }
        val t = TextView(this).apply {
            text = "●  Dynamic Island"; setTextColor(Color.WHITE); textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); gravity = Gravity.CENTER
        }
        val d = TextView(this).apply {
            text = "Ожидание событий"; setTextColor(0xFFBDBDBD.toInt()); textSize = 10f
            gravity = Gravity.CENTER; visibility = View.GONE
        }
        root.addView(t); root.addView(d)
        root.setOnClickListener {
            expanded = !expanded
            d.visibility = if (expanded) View.VISIBLE else View.GONE
            root.animate().scaleX(if (expanded) 1.04f else 1f).scaleY(if (expanded) 1.04f else 1f).setDuration(160).start()
        }
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(7)
        }
        wm.addView(root, p); island = root; title = t; detail = d
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun registerBattery() {
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                if (i?.action != Intent.ACTION_BATTERY_CHANGED) return
                val level = i.getIntExtra("level", -1)
                val status = i.getIntExtra("status", -1)
                val charging = status == 2 || status == 5
                showEvent(if (charging) "⚡ Зарядка • $level%" else "Батарея • $level%", if (charging) "Устройство подключено к питанию" else "Зарядка отключена")
            }
        }
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }
    fun showEvent(a: String, b: String) {
        Handler(Looper.getMainLooper()).post {
            title?.text = a
            detail?.text = b
            detail?.visibility = View.VISIBLE
            expanded = true
            island?.animate()?.scaleX(1.05f)?.scaleY(1.05f)?.setDuration(140)?.withEndAction {
                island?.animate()?.scaleX(1f)?.scaleY(1f)?.setDuration(160)?.start()
            }?.start()
            Handler(Looper.getMainLooper()).postDelayed({
                if (!expanded) detail?.visibility = View.GONE
            }, 5000)
        }
    }
    override fun onDestroy() {
        batteryReceiver?.let { try { unregisterReceiver(it) } catch (_: Exception) {} }
        island?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        island = null
        IslandNotificationListener.callback = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?) = null
}
