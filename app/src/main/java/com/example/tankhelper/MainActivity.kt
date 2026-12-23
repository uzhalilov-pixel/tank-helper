package com.example.tankhelper

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }
        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "Tank Helper"
            textSize = 26f
            setPadding(0, 0, 0, 24)
        }
        root.addView(title)

        val permBtn = Button(this).apply {
            text = "Разрешить показ поверх окон"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }
        root.addView(permBtn)

        val info = TextView(this).apply {
            text = "Выберите танк — при запуске боя появится подсказка:"
            textSize = 14f
            setPadding(0, 24, 0, 16)
        }
        root.addView(info)

        TankDB.tanks.forEach { tank ->
            val btn = Button(this).apply {
                text = "${tank.name} (${tank.tier})"
                setOnClickListener { startOverlay(tank.id) }
            }
            root.addView(btn)
        }
    }

    private fun startOverlay(tankId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            !Settings.canDrawOverlays(this)
        ) {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
            return
        }
        val intent = Intent(this, OverlayService::class.java)
        intent.putExtra("tank_id", tankId)
        startService(intent)
    }
}
