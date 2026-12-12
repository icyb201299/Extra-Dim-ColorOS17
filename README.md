# Extra Dim for ColorOS 17

A minimal, zero-dependency Android app that restores a **Quick Settings drop-down tile** and intensity slider for ColorOS 17's hidden native Extra Dim (`ReduceBrightColors`) hardware color-matrix pipeline.

## Features
- **Quick Settings Tile (`ExtraDimTileService`):** One-tap toggle in the ColorOS Quick Settings panel with active/inactive state and intensity percentage subtitle.
- **Native System Controls (`MainActivity`):**
  - On/off toggle (`reduce_bright_colors_activated`)
  - `0–100%` intensity slider (`reduce_bright_colors_level`)
  - Keep on after restart toggle (`reduce_bright_colors_persist_across_reboots`)
  - One-tap **Add Quick Settings Tile** prompt (Android 13+)
  - Shortcut to ColorOS's hidden system Extra Dim menu (`android.settings.REDUCE_BRIGHT_COLORS_SETTINGS`)
- **Zero-Bloat Architecture:** Pure Kotlin + standard Android Framework APIs only (no third-party libraries, no overlay hack, no background service).

## Compatibility & Testing
- **Tested on:** OnePlus Pad 4 running ColorOS 17 (Android 17).
- Requires Android 12+ (`minSdk = 31`).

## Installation & Permission Setup
Because `WRITE_SECURE_SETTINGS` is a protected permission—and ColorOS 17 removes the *"Disable permission monitoring"* Developer Options toggle that `adb shell pm grant` normally relies on—install the APK using ADB's `-g` flag to grant the permission during installation:

```bash
adb install -r -g ExtraDim-ColorOS17-debug.apk
```

After installing:
1. Open **Extra Dim** and confirm `WRITE_SECURE_SETTINGS: Granted`.
2. Tap **Add Quick Settings Tile** (or add **Extra Dim** from the Quick Settings edit menu).
3. Tap the tile to toggle Extra Dim, or long-press the tile to adjust intensity.

> **Note:** Android 12+ restricts non-system apps from *reading* `@hide` `Settings.Secure` keys, so the app mirrors state locally in `SharedPreferences` when writing changes.

## Building from Source
1. Open the repository in Android Studio (or build with Gradle 8.11.1 + JDK 17 + Android SDK Platform 35).
2. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```

## AI Disclosure
This project—including the Kotlin source code, adaptive vector icon (*Midnight Eclipse*), Gradle configuration, and documentation—was designed, generated, and tested with the assistance of an AI coding agent (**Google Antigravity**).
