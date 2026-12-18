package com.extradim.coloros

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings

/**
 * Direct Settings.Secure wrapper for AOSP / ColorOS 17 Reduce Bright Colors ("Extra Dim").
 */
object ExtraDimStore {
    const val KEY_ACTIVATED = "reduce_bright_colors_activated"
    const val KEY_LEVEL = "reduce_bright_colors_level"
    const val KEY_PERSIST = "reduce_bright_colors_persist_across_reboots"
    const val ACTION_NATIVE_SETTINGS = "android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"
    private const val KEY_TILE_LABEL = "tile_label"
    private const val KEY_LONG_PRESS_SYSTEM = "long_press_opens_system_settings"

    private val SYSTEM_LABELS = listOf(
        "com.android.systemui" to "quick_settings_reduce_bright_colors_label",
        "com.android.settings" to "reduce_bright_colors_preference_title",
    )

    fun hasPermission(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun isActivated(context: Context): Boolean =
        getSecureInt(context, KEY_ACTIVATED, 0) == 1

    fun getLevel(context: Context): Int =
        getSecureInt(context, KEY_LEVEL, 50).coerceIn(0, 100)

    fun isPersistAcrossReboots(context: Context): Boolean =
        getSecureInt(context, KEY_PERSIST, 0) == 1

    fun setActivated(context: Context, enabled: Boolean): Boolean =
        putSecureInt(context, KEY_ACTIVATED, if (enabled) 1 else 0)

    fun setLevel(context: Context, level: Int): Boolean =
        putSecureInt(context, KEY_LEVEL, level.coerceIn(0, 100))

    fun setPersistAcrossReboots(context: Context, persist: Boolean): Boolean =
        putSecureInt(context, KEY_PERSIST, if (persist) 1 else 0)

    /** Label of the tile: the saved custom name, or the system name of Extra Dim. */
    fun getTileLabel(context: Context): String =
        prefs(context).getString(KEY_TILE_LABEL, null)?.takeIf { it.isNotBlank() }
            ?: systemTileLabel(context)

    /** Save a custom tile name. A blank name removes the custom name. */
    fun setTileLabel(context: Context, label: String?) {
        val value = label?.trim().orEmpty()
        prefs(context).edit().apply {
            if (value.isEmpty()) remove(KEY_TILE_LABEL) else putString(KEY_TILE_LABEL, value)
        }.apply()
    }

    /** True: touch and hold on the tile opens the system Extra Dim page. False: it opens this app. */
    fun isLongPressSystemSettings(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LONG_PRESS_SYSTEM, true)

    fun setLongPressSystemSettings(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_LONG_PRESS_SYSTEM, enabled).apply()
    }

    /**
     * Read the localized Extra Dim name from SystemUI or Settings.
     * Use the app string if the system packages do not have it.
     */
    fun systemTileLabel(context: Context): String {
        for ((pkg, name) in SYSTEM_LABELS) {
            try {
                val res = context.packageManager.getResourcesForApplication(pkg)
                @Suppress("DiscouragedApi")
                val id = res.getIdentifier(name, "string", pkg)
                if (id != 0) {
                    val text = res.getString(id).trim()
                    if (text.isNotEmpty()) return text
                }
            } catch (_: Exception) {
                // Package is not visible or has no such string. Try the next source.
            }
        }
        return context.getString(R.string.tile_label)
    }

    fun adbGrantCommand(context: Context): String =
        "adb shell pm grant ${context.packageName} ${Manifest.permission.WRITE_SECURE_SETTINGS}"

    fun nativeSettingsIntent(): Intent =
        Intent(ACTION_NATIVE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    // ponytail: Android 12+ blocks reading @hide Settings.Secure keys from non-system apps,
    // so fall back to local SharedPreferences mirrored on each write.
    private fun getSecureInt(context: Context, key: String, defaultValue: Int): Int =
        try {
            Settings.Secure.getInt(context.contentResolver, key, defaultValue)
        } catch (_: SecurityException) {
            prefs(context).getInt(key, defaultValue)
        }

    private fun putSecureInt(context: Context, key: String, value: Int): Boolean =
        try {
            val ok = Settings.Secure.putInt(context.contentResolver, key, value)
            if (ok) {
                prefs(context).edit().putInt(key, value).apply()
            }
            ok
        } catch (_: SecurityException) {
            false
        }

    private fun prefs(context: Context) =
        context.getSharedPreferences("extra_dim", Context.MODE_PRIVATE)
}
