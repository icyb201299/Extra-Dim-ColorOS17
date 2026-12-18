package com.extradim.coloros

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle

/**
 * SystemUI starts this activity when the user touches and holds the tile.
 * The app setting selects the target: the system Extra Dim page or MainActivity.
 * If the system page is not available, it opens MainActivity.
 */
class TilePreferencesActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appIntent = Intent(this, MainActivity::class.java)
        if (ExtraDimStore.isLongPressSystemSettings(this)) {
            try {
                startActivity(ExtraDimStore.nativeSettingsIntent())
            } catch (_: ActivityNotFoundException) {
                startActivity(appIntent)
            }
        } else {
            startActivity(appIntent)
        }
        finish()
    }
}
