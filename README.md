# Extra Dim for ColorOS 17

**Use Android's native Extra Dim feature on ColorOS 17 — no screen overlay hacks, no background battery drain.**

Although ColorOS 17 hides Android's built-in **Extra Dim** (`ReduceBrightColors`) setting from the Settings app and Quick Settings panel by default, the underlying native display-dimming pipeline is still present in the OS. This lightweight app restores access to that native Android feature with a dedicated **Quick Settings drop-down tile** and direct intensity controls.

## Why Native Extra Dim?
Unlike third-party dimmer apps that draw a dark overlay over your screen, this app controls Android's built-in hardware color-matrix dimming (`ColorDisplayService`), meaning:
- **True system-wide dimming:** Lowers brightness below the hardware minimum across apps, status bar, and navigation UI.
- **No darkened screenshots:** Screenshots remain at normal brightness.
- **Zero background service:** ColorOS manages the dimming state natively without keeping the app running.
- **Zero external dependencies:** Built with pure Kotlin and standard Android Framework APIs.

## Features
- **Quick Settings Drop-Down Tile (`ExtraDimTileService`):** One-tap toggle directly from the ColorOS Quick Settings shade, with active/inactive state and intensity percentage subtitle.
- **Native Extra Dim Controls (`MainActivity`):**
  - On/off toggle (`reduce_bright_colors_activated`)
  - `0–100%` dimming intensity slider (`reduce_bright_colors_level`)
  - Persist across reboots toggle (`reduce_bright_colors_persist_across_reboots`)
  - One-tap **Add Quick Settings Tile** prompt (Android 13+)
  - Direct shortcut to ColorOS's hidden native Extra Dim settings page (`android.settings.REDUCE_BRIGHT_COLORS_SETTINGS`)

## Compatibility & Testing
- **Tested on:** OnePlus Pad 4 running ColorOS 17 (Android 17).
- **Minimum Android version:** Android 12 (`minSdk = 31`).

## Step-by-Step Installation Guide (For Non-Technical Users)

Normally, you can install an Android app just by tapping its `.apk` file on your phone or tablet. However, Android protects its hidden **Extra Dim** system setting so regular apps cannot change it—and ColorOS 17 removed the Developer Options switch that normally lets you grant that permission *after* installing.

Instead, you only need to install the app **once from a computer** using Google's official Android tool (`adb`) with a special flag (`-g`) that grants the permission during installation. After that one-time setup, **you never need the computer again** (the permission stays granted even after restarting your device).

---

### What You Need
- A **Windows, Mac, or Linux** computer
- A **USB cable** to connect your ColorOS 17 phone or tablet to the computer
- About **3–5 minutes**

---

### Step 1: Download the App and Google's Official Tool
1. On your computer, go to the [Releases page](https://github.com/icyb201299/Extra-Dim-ColorOS17/releases) and download **`ExtraDim-ColorOS17-debug.apk`**.
2. Download **Android SDK Platform-Tools** from Google's official website:  
   👉 https://developer.android.com/studio/releases/platform-tools  
   - Click **Download SDK Platform-Tools for Windows** (or **Mac** / **Linux**, depending on your computer), accept the license checkbox, and download the `.zip` file.
3. **Unzip** the `platform-tools` `.zip` file:
   - **Windows:** Right-click the downloaded `.zip` file → **Extract All...** → **Extract**.
   - **Mac:** Double-click the downloaded `.zip` file to extract it.
4. Open the extracted folder until you see the **`adb`** file inside it (`adb.exe` on Windows, `adb` on Mac/Linux).
   > **Important:** On Windows, extracting often creates a folder inside another folder (for example `platform-tools-latest-windows\platform-tools\`). Make sure you open the inner **`platform-tools`** folder where **`adb.exe`** actually sits.
5. **Move or copy `ExtraDim-ColorOS17-debug.apk`** into that same folder alongside `adb`.  
   *(Putting both files in the same folder saves you from typing long file paths later.)*

---

### Step 2: Turn On USB Debugging on Your Phone / Tablet
USB Debugging simply lets your computer send the install command over the USB cable.

1. Open the **Settings** app on your ColorOS 17 device.
2. Scroll down and tap **About device** → **Version**.
3. Tap **Version number** (or **Build number**) **7 times quickly** until a small message says **"You are now in developer mode"** *(enter your lock-screen PIN/password if asked)*.
4. Go back to the main **Settings** screen, then open **System & updates** *(or **Additional settings**)* → **Developer options**.
5. Scroll down and turn **ON** **USB debugging** *(tap **OK** on the confirmation popup)*.

---

### Step 3: Connect Your Device and Install the App
1. Plug your phone or tablet into your computer with a USB cable, and **unlock the screen**.
2. Watch your phone/tablet screen:
   - If a popup asks **"Use USB for..."**, choose **File transfer** (or **Transferring files**).
   - If a popup asks **"Allow USB debugging?"**, check **"Always allow from this computer"** and tap **Allow**.
3. Open a command window inside the `platform-tools` folder (the one containing both `adb` and `ExtraDim-ColorOS17-debug.apk`):
   - **Windows:** Open that folder in File Explorer, click once on the **address bar** at the top (where the folder path is shown), type **`cmd`**, and press **Enter**. A black Command Prompt window will open.
   - **Mac:** Open the **Terminal** app (press `Cmd + Space`, type `Terminal`, press **Enter**). Type `cd ` (with a space after `cd`), drag the `platform-tools` folder from Finder into the Terminal window, and press **Enter**.
4. Check that your computer sees your device by typing the command below and pressing **Enter**:
   - **Windows (Command Prompt):**
     ```bat
     adb devices
     ```
   - **Mac / Linux (or Windows PowerShell):**
     ```bash
     ./adb devices
     ```
   You should see something like:
   ```text
   List of devices attached
   2ae52e61        device
   ```
5. Now install the app with the permission flag (`-g`) by typing this command and pressing **Enter**:
   - **Windows (Command Prompt):**
     ```bat
     adb install -r -g ExtraDim-ColorOS17-debug.apk
     ```
   - **Mac / Linux (or Windows PowerShell):**
     ```bash
     ./adb install -r -g ExtraDim-ColorOS17-debug.apk
     ```
6. Wait a few seconds until you see:
   ```text
   Performing Streamed Install
   Success
   ```
7. You can now **unplug the USB cable** and close the command window. *(Optional: you can also turn off **USB debugging** in Developer options once done—the app will keep working.)*

---

### Step 4: Turn On the Quick Settings Tile
1. Open the newly installed **Extra Dim** app on your phone or tablet.
2. At the top, confirm it says:  
   **`WRITE_SECURE_SETTINGS: Granted (Quick Settings toggle ready)`**
3. Tap **Add Quick Settings Tile** and confirm the prompt.  
   *(If your device doesn't show the popup, swipe down from the top of your screen to open Quick Settings, tap the **Edit** pencil/tiles icon, and drag **Extra Dim** into your active tiles.)*
4. **Done!**
   - **Tap** the **Extra Dim** tile in Quick Settings anytime to turn Extra Dim on or off.
   - **Long-press** the tile (or open the app) to adjust the dimming intensity (`0–100%`) or turn on **Keep on after device restarts**.

---

### Troubleshooting
- **`'adb' is not recognized` (Windows) or `no such file` (Mac):** Make sure you opened the command window inside the folder that actually contains `adb.exe` / `adb` (not the outer extracted folder). On PowerShell or Mac/Linux, remember the `./` in front (`./adb ...`).
- **`unauthorized` next to your device in `adb devices`:** Unlock your phone/tablet screen and tap **Allow** on the *"Allow USB debugging?"* popup. If you didn't see the popup, unplug and replug the USB cable or tap **Revoke USB debugging authorisations** in Developer options and try again.
- **`adb devices` shows nothing at all:** Try a different USB cable (some charging-only cables don't carry data), switch USB ports, or change the USB mode on your device from *Charging only* to *File transfer*.
- **Tile says *"Tap to set up"*:** The `-g` flag wasn't applied during install. Re-run `adb install -r -g ExtraDim-ColorOS17-debug.apk` from your computer.

> **Technical note:** Starting with Android 12, non-system apps are restricted from *reading* `@hide` `Settings.Secure` keys directly, so the app mirrors your last written state locally in `SharedPreferences`.

## Building from Source
1. Clone the repository and open it in Android Studio (or use JDK 17 + Android SDK Platform 35).
2. Build the debug APK with the included Gradle wrapper:
   ```bash
   ./gradlew assembleDebug
   ```

## AI Disclosure
This project—including the Kotlin source code, adaptive vector icon (*Midnight Eclipse*), Gradle configuration, and documentation—was designed, generated, and tested with the assistance of an AI coding agent (**Google Antigravity**).
