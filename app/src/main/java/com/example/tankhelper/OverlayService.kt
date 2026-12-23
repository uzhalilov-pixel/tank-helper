package com.example.tankhelper

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private var overlay: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlay != null) return START_STICKY

        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 40
        params.y = 200

        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setBackgroundColor(Color.argb(200, 20, 20, 20))
        box.setPadding(24, 24, 24, 24)

        val text = TextView(this)
        text.setTextColor(Color.WHITE)
        text.textSize = 14f
        text.text = "ИС-7: люк на крыше башни\nОбъект 268: борта рубки\nE-100: крыша башни\nТ-62А: верх башни"
        box.addView(text)

        val close = TextView(this)
        close.setTextColor(Color.RED)
        close.textSize = 16f
        close.text = "закрыть"
        close.setPadding(0, 16, 0, 0)
        close.setOnClickListener {
            wm.removeView(overlay)
            overlay = null
            stopSelf()
        }
        box.addView(close)

        overlay = box
        try {
            wm.addView(overlay, params)
        } catch (e: Exception) {
            overlay = null
        }
        return START_STICKY
    }

    override fun onDestroy() {
        if (overlay != null) {
            try {
                (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(overlay)
            } catch (e: Exception) {
            }
            overlay = null
        }
        super.onDestroy()
    }
}
