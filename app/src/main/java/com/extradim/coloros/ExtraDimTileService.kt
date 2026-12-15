package com.extradim.coloros

import android.app.PendingIntent
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/**
 * Quick Settings tile that toggles native Extra Dim via Settings.Secure when permitted,
 * or opens setup if WRITE_SECURE_SETTINGS has not been granted yet.
 */
class ExtraDimTileService : TileService() {

    private var observing = false

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            syncTile()
        }
    }

    override fun onTileAdded() {
        syncTile()
    }

    override fun onStartListening() {
        if (!observing) {
            try {
                contentResolver.registerContentObserver(
                    Settings.Secure.getUriFor(ExtraDimStore.KEY_ACTIVATED),
                    false,
                    observer,
                )
                contentResolver.registerContentObserver(
                    Settings.Secure.getUriFor(ExtraDimStore.KEY_LEVEL),
                    false,
                    observer,
                )
                observing = true
            } catch (_: SecurityException) {
                // Restricted @hide keys cannot be observed on some builds; local prefs still track state.
            }
        }
        syncTile()
    }

    override fun onStopListening() {
        if (observing) {
            contentResolver.unregisterContentObserver(observer)
            observing = false
        }
    }

    override fun onClick() {
        if (ExtraDimStore.hasPermission(this)) {
            ExtraDimStore.setActivated(this, !ExtraDimStore.isActivated(this))
            syncTile()
            return
        }
        launchSetup()
    }

    private fun syncTile() {
        val tile = qsTile ?: return
        val active = ExtraDimStore.isActivated(this)
        val level = ExtraDimStore.getLevel(this)
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = ExtraDimStore.getTileLabel(this)
        tile.subtitle = if (ExtraDimStore.hasPermission(this)) {
            "$level%"
        } else {
            getString(R.string.tile_needs_setup)
        }
        tile.updateTile()
    }

    private fun launchSetup() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            startActivityAndCollapse(pi)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
