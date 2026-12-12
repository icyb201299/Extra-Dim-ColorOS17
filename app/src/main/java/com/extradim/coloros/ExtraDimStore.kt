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
