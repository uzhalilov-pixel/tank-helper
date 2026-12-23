package com.example.tankhelper

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var overlayView: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val tankId = intent?.getStringExtra("tank_id") ?: return START_NOT_STICKY
        val tank = TankDB.byId(tankId) ?: return START_NOT_STICKY

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay(tank)
        return START_NOT_STICKY
    }

    private fun showOverlay(tank: Tank) {
        overlayView?.let { wm.removeView(it) }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 32, 40, 32)
            background = GradientDrawable().apply {
                cornerRadius = 28f
                setColor(Color.argb(220, 20, 20, 28))
                setStroke(2, Color.argb(180, 80, 200, 120))
            }
        }

        fun text(s: String, size: Int, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = s
                textSize = size * 1.2f
                setTextColor(color)
                setTypeface(typeface, if (bold) Typeface.BOLD else Typeface.NORMAL)
                setPadding(0, 6, 0, 6)
            }

        card.addView(text("Цель: ${tank.name} (ур. ${tank.tier})", 13, Color.WHITE, true))

        card.addView(text("Слабые места:", 11, Color.argb(255, 120, 220, 140), true))
        tank.weakSpots.forEach {
            card.addView(text("• ${it.name} — ~${it.armor} мм. ${it.note}", 10, Color.WHITE))
        }

        card.addView(text("Не пробьёшь:", 11, Color.argb(255, 230, 120, 120), true))
        tank.toughSpots.forEach {
            card.addView(text("X $it", 10, Color.argb(255, 240, 200, 200)))
        }

        card.addView(text("Совет: ${tank.tips}", 10, Color.argb(255, 200, 220, 255)))

        val params = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 60
            y = 200
        }

        wm.addView(card, params)
        overlayView = card
    }

    override fun onDestroy() {
        overlayView?.let { wm.removeView(it) }
        overlayView = null
        super.onDestroy()
    }
}
