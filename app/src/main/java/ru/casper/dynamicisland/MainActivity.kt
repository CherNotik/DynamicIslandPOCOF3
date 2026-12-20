package ru.casper.dynamicisland

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val bg = 0xFF090A0E.toInt()
    private val card = 0xFF171920.toInt()
    private val white = 0xFFF7F7FA.toInt()
    private val purple = 0xFF9B8CFF.toInt()

    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
            setBackgroundColor(bg)
        }

        fun text(value: String, size: Float, color: Int = white) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                setPadding(0, dp(7), 0, dp(7))
            }

        fun button(value: String, color: Int, action: () -> Unit) =
            Button(this).apply {
                text = value
                textSize = 14f
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    setColor(color)
                    cornerRadius = dp(18).toFloat()
                }
                setOnClickListener { action() }
            }

        page.addView(text("Dynamic Island", 29f))
        page.addView(
            text("HYPEROS 3 EDITION  •  POCO F3", 12f, purple)
        )

        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(25), dp(20), dp(25))
            background = GradientDrawable().apply {
                setColor(card)
                cornerRadius = dp(25).toFloat()
            }
        }

        preview.addView(text("●  Dynamic Island", 18f))
        preview.addView(
            text("События появляются возле камеры", 12f, 0xFFB5B6C2.toInt())
        )

        page.addView(preview)

        val space = { ViewSpacer(this, dp(12)) }

        page.addView(space())

        page.addView(
            button("✦  ТЕСТ DYNAMIC ISLAND", 0xFF7565D9.toInt()) {
                if (!Settings.canDrawOverlays(this)) {
                    Toast.makeText(
                        this,
                        "Сначала разреши отображение поверх окон",
                        Toast.LENGTH_LONG
                    ).show()
                    return@button
                }

                val i = Intent(this, IslandService::class.java)
                    .setAction(IslandService.ACTION_TEST)

                if (Build.VERSION.SDK_INT >= 26)
                    startForegroundService(i)
                else
                    startService(i)
            }
        )

        page.addView(space())

        page.addView(
            text("РАЗРЕШЕНИЯ", 13f, purple)
        )

        page.addView(
            button("Разрешить отображение поверх окон", card) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        )

        page.addView(space())

        page.addView(
            button("Доступ к уведомлениям", card) {
                startActivity(
                    Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
                )
            }
        )

        page.addView(space())

        page.addView(
            text("УПРАВЛЕНИЕ", 13f, purple)
        )

        page.addView(
            button("Запустить Dynamic Island", card) {
                if (!Settings.canDrawOverlays(this)) {
                    Toast.makeText(
                        this,
                        "Необходимо разрешение поверх окон",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val i = Intent(this, IslandService::class.java)
                    if (Build.VERSION.SDK_INT >= 26)
                        startForegroundService(i)
                    else
                        startService(i)
                }
            }
        )

        page.addView(space())

        page.addView(
            button("Остановить Dynamic Island", 0xFF39242B.toInt()) {
                stopService(Intent(this, IslandService::class.java))
            }
        )

        page.addView(space())

        page.addView(
            text(
                "Остров скрыт, пока нет событий. " +
                "Анимация появляется только при уведомлениях, " +
                "зарядке или ручном тестировании.",
                12f,
                0xFF999BA8.toInt()
            )
        )

        setContentView(
            ScrollView(this).apply {
                setBackgroundColor(bg)
                addView(page)
            }
        )
    }

    private fun ViewSpacer(activity: Activity, height: Int): android.view.View =
        android.view.View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                1,
                height
            )
        }
}
