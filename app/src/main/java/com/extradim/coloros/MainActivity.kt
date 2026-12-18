package com.extradim.coloros

import android.app.Activity
import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.database.ContentObserver
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.TileService
import android.text.InputType
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

/**
 * Single-screen controller for native Extra Dim settings, Quick Settings tile placement,
 * and one-time ADB WRITE_SECURE_SETTINGS setup.
 */
class MainActivity : Activity() {

    private lateinit var permissionBanner: LinearLayout
    private lateinit var permissionStatusText: TextView
    private lateinit var activeSwitch: Switch
    private lateinit var levelLabel: TextView
    private lateinit var levelSlider: SeekBar
    private lateinit var persistSwitch: Switch
    private var syncing = false

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            syncUi()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildContentView())
    }

    private var observing = false

    override fun onStart() {
        super.onStart()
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
                contentResolver.registerContentObserver(
                    Settings.Secure.getUriFor(ExtraDimStore.KEY_PERSIST),
                    false,
                    observer,
                )
                observing = true
            } catch (_: SecurityException) {
            }
        }
    }

    override fun onResume() {
        super.onResume()
        syncUi()
    }

    override fun onStop() {
        if (observing) {
            contentResolver.unregisterContentObserver(observer)
            observing = false
        }
        super.onStop()
    }

    private fun buildContentView(): View {
        val pad = dp(20)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setOnApplyWindowInsetsListener { v, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                v.setPadding(pad + bars.left, pad + bars.top, pad + bars.right, pad + bars.bottom)
                insets
            }
        }

        val title = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
        }
        root.addView(title)

        permissionStatusText = TextView(this).apply {
            textSize = 14f
            setPadding(0, dp(8), 0, dp(12))
        }
        root.addView(permissionStatusText)

        permissionBanner = buildPermissionBanner()
        root.addView(permissionBanner)

        activeSwitch = Switch(this).apply {
            text = "Extra Dim"
            textSize = 16f
            setPadding(0, dp(12), 0, dp(12))
            setOnCheckedChangeListener { _, checked ->
                if (syncing) return@setOnCheckedChangeListener
                if (ExtraDimStore.setActivated(this@MainActivity, checked)) {
                    requestTileSync()
                } else {
                    syncUi()
                }
            }
        }
        root.addView(activeSwitch)

        levelLabel = TextView(this).apply {
            textSize = 15f
            setPadding(0, dp(8), 0, dp(4))
        }
        root.addView(levelLabel)

        levelSlider = SeekBar(this).apply {
            max = 100
            setPadding(0, dp(4), 0, dp(16))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (!fromUser || syncing) return
                    levelLabel.text = "Intensity: $progress%"
                    if (ExtraDimStore.setLevel(this@MainActivity, progress)) {
                        requestTileSync()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    if (!ExtraDimStore.hasPermission(this@MainActivity)) syncUi()
                }
            })
        }
        root.addView(levelSlider)

        persistSwitch = Switch(this).apply {
            text = "Keep on after device restarts"
            textSize = 16f
            setPadding(0, dp(8), 0, dp(20))
            setOnCheckedChangeListener { _, checked ->
                if (syncing) return@setOnCheckedChangeListener
                if (!ExtraDimStore.setPersistAcrossReboots(this@MainActivity, checked)) {
                    syncUi()
                }
            }
        }
        root.addView(persistSwitch)

        // Local app setting. It does not need WRITE_SECURE_SETTINGS.
        val longPressSwitch = Switch(this).apply {
            text = "Touch and hold tile opens system settings"
            textSize = 16f
            setPadding(0, dp(8), 0, dp(20))
            isChecked = ExtraDimStore.isLongPressSystemSettings(this@MainActivity)
            setOnCheckedChangeListener { _, checked ->
                ExtraDimStore.setLongPressSystemSettings(this@MainActivity, checked)
            }
        }
        root.addView(longPressSwitch)

        root.addView(buildTileNameSection())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val addTileButton = Button(this).apply {
                text = "Add Quick Settings Tile"
                setOnClickListener { promptAddTile() }
            }
            root.addView(addTileButton)
        }

        val nativeSettingsButton = Button(this).apply {
            text = "Open System Extra Dim Menu"
            setOnClickListener { openNativeSettings() }
        }
        root.addView(nativeSettingsButton)

        return ScrollView(this).apply { addView(root) }
    }

    private fun buildTileNameSection(): LinearLayout {
        val nameInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            isSingleLine = true
            hint = ExtraDimStore.systemTileLabel(this@MainActivity)
            setText(ExtraDimStore.getTileLabel(this@MainActivity))
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(Button(this@MainActivity).apply {
                text = "Save name"
                setOnClickListener {
                    ExtraDimStore.setTileLabel(this@MainActivity, nameInput.text.toString())
                    nameInput.setText(ExtraDimStore.getTileLabel(this@MainActivity))
                    requestTileSync()
                    Toast.makeText(this@MainActivity, "Tile name saved", Toast.LENGTH_SHORT).show()
                }
            })
            addView(Button(this@MainActivity).apply {
                text = "Use system name"
                setOnClickListener {
                    ExtraDimStore.setTileLabel(this@MainActivity, null)
                    nameInput.setText(ExtraDimStore.getTileLabel(this@MainActivity))
                    requestTileSync()
                }
            })
        }

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(16))
            addView(TextView(this@MainActivity).apply {
                text = "Tile name"
                textSize = 15f
            })
            addView(nameInput)
            addView(buttons)
        }
    }

    private fun buildPermissionBanner(): LinearLayout {
        val adbCmd = ExtraDimStore.adbGrantCommand(this)
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(16))

            addView(TextView(this@MainActivity).apply {
                text = "Run once from PC to enable 1-tap toggling:\n$adbCmd"
                textSize = 13f
                setTypeface(Typeface.MONOSPACE)
                setPadding(0, 0, 0, dp(8))
            })

            addView(Button(this@MainActivity).apply {
                text = "Copy ADB Command"
                setOnClickListener {
                    val clipboard = getSystemService(ClipboardManager::class.java)
                    clipboard.setPrimaryClip(ClipData.newPlainText("ADB command", adbCmd))
                    Toast.makeText(this@MainActivity, "Copied ADB command", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun syncUi() {
        val granted = ExtraDimStore.hasPermission(this)
        val level = ExtraDimStore.getLevel(this)

        syncing = true
        try {
            permissionStatusText.text = if (granted) {
                "WRITE_SECURE_SETTINGS: Granted (Quick Settings toggle ready)"
            } else {
                "WRITE_SECURE_SETTINGS: Not granted yet"
            }
            permissionBanner.visibility = if (granted) View.GONE else View.VISIBLE

            activeSwitch.isEnabled = granted
            activeSwitch.isChecked = ExtraDimStore.isActivated(this)

            levelSlider.isEnabled = granted
            levelSlider.progress = level
            levelLabel.text = "Intensity: $level%"

            persistSwitch.isEnabled = granted
            persistSwitch.isChecked = ExtraDimStore.isPersistAcrossReboots(this)
        } finally {
            syncing = false
        }
        requestTileSync()
    }

    private fun requestTileSync() {
        TileService.requestListeningState(
            this,
            ComponentName(this, ExtraDimTileService::class.java),
        )
    }

    private fun promptAddTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val statusBarManager = getSystemService(StatusBarManager::class.java) ?: return
        statusBarManager.requestAddTileService(
            ComponentName(this, ExtraDimTileService::class.java),
            ExtraDimStore.getTileLabel(this),
            Icon.createWithResource(this, R.drawable.ic_extra_dim),
            mainExecutor,
        ) { result ->
            val msg = when (result) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> "Extra Dim tile added"
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> "Tile is already in Quick Settings"
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> "Tile not added"
                else -> "Could not add tile (code $result)"
            }
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openNativeSettings() {
        try {
            startActivity(ExtraDimStore.nativeSettingsIntent())
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "System Extra Dim menu not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
