package ru.casper.dynamicisland

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 24)
            setBackgroundColor(0xFF101114.toInt())
        }
        fun label(s: String, size: Float = 16f) = TextView(this).apply {
            text = s; textSize = size; setTextColor(0xFFF4F4F5.toInt())
            setPadding(0, 12, 0, 12)
        }
        box.addView(label("Dynamic Island", 28f))
        box.addView(label("HyperOS-inspired • POCO F3", 14f))
        box.addView(label("Лёгкий плавающий остров для музыки, уведомлений, зарядки и системных событий."))
        val overlay = Button(this).apply { text = "1. Разрешить отображение поверх окон" }
        overlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else Toast.makeText(this, "Разрешение уже выдано", Toast.LENGTH_SHORT).show()
        }
        box.addView(overlay)
        val listener = Button(this).apply { text = "2. Включить доступ к уведомлениям" }
        listener.setOnClickListener { startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")) }
        box.addView(listener)
        val start = Button(this).apply { text = "3. Запустить Dynamic Island" }
        start.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Сначала разрешите отображение поверх окон", Toast.LENGTH_LONG).show()
            } else {
                val i = Intent(this, IslandService::class.java)
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                Toast.makeText(this, "Dynamic Island запущен", Toast.LENGTH_SHORT).show()
            }
        }
        box.addView(start)
        val stop = Button(this).apply { text = "Остановить остров" }
        stop.setOnClickListener { stopService(Intent(this@MainActivity, IslandService::class.java)) }
        box.addView(stop)
        box.addView(label("Важно: доступ к уведомлениям нужен для названий треков и событий приложений. Остров не читает и не отправляет содержимое уведомлений в интернет.", 13f))
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
