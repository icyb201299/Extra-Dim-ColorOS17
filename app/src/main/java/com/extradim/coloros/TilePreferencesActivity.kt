package com.extradim.coloros

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle

/**
 * SystemUI starts this activity when the user touches and holds the tile.
 * It opens the system Extra Dim settings page and closes.
 * If the system page is not available, it opens MainActivity.
 */
class TilePreferencesActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            startActivity(ExtraDimStore.nativeSettingsIntent())
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(this, MainActivity::class.java))
        }
        finish()
    }
}
