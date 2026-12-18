package com.screenoff.tile

import android.app.Activity
import android.app.StatusBarManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var dpm: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private lateinit var statusText: TextView
    private lateinit var adminBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, ScreenOffAdminReceiver::class.java)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
        }

        val titleText = TextView(this).apply {
            text = "Screen Off Tile"
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }

        statusText = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }

        adminBtn = Button(this).apply {
            setOnClickListener { toggleDeviceAdmin() }
        }

        val addTileBtn = Button(this).apply {
            text = "Add Tile to Quick Settings"
            setOnClickListener { requestAddTile() }
        }

        layout.addView(titleText)
        layout.addView(statusText)
        layout.addView(adminBtn)
        layout.addView(addTileBtn)
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        refreshUI()
    }

    private fun refreshUI() {
        val isActive = dpm.isAdminActive(adminComponent)
        if (isActive) {
            statusText.text = "Status: Ready (Device Admin Active)"
            adminBtn.text = "Deactivate Device Admin (Before Uninstall)"
        } else {
            statusText.text = "Status: Setup Required"
            adminBtn.text = "Activate Device Admin"
        }
    }

    private fun toggleDeviceAdmin() {
        if (dpm.isAdminActive(adminComponent)) {
            dpm.removeActiveAdmin(adminComponent)
            refreshUI()
            Toast.makeText(this, "Device Admin deactivated", Toast.LENGTH_SHORT).show()
        } else {
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "Required solely to lock the screen when you tap the Quick Settings tile."
                )
            }
            startActivity(intent)
        }
    }

    private fun requestAddTile() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(StatusBarManager::class.java)
            statusBarManager.requestAddTileService(
                ComponentName(this, ScreenOffTileService::class.java),
                "Screen Off",
                Icon.createWithResource(this, R.drawable.ic_screen_off),
                mainExecutor
            ) { resultCode ->
                val msg = when (resultCode) {
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> "Tile added to Quick Settings!"
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> "Tile is already in Quick Settings."
                    else -> "You can also add it manually by editing Quick Settings."
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(
                this,
                "Pull down Quick Settings, tap Edit (pencil icon), and drag 'Screen Off' into your tiles.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
