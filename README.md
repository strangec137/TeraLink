<p align="center">
  <img src="docs/images/logo.png" width="160" alt="TeraLink logo">
</p>

<h1 align="center">TeraLink</h1>

<p align="center">Use your phone as a real multi-touch screen for your Windows PC.</p>

## What it is

TeraLink is a Material 3 fork of Moonlight Android that works with unmodified [Sunshine](https://github.com/LizardByte/Sunshine). It was made to play games like eFootball in an Android emulator on your PC using real multi-touch from your phone. MuMu Player is the recommended emulator; BlueStacks 5 also works as a second option.

## Features

- **Native multi-touch**: sends up to 10 real touch fingers to your Windows PC.
- **Floating PC keyboard**: unfoldable, translucent QWERTY + F-keys keyboard with Shift/Ctrl/Alt/Win, opacity slider, drag, and resize.
- **Material 3 UI**: modern cards, pairing PIN dialog, and a 3-tab bottom navigation bar (`PCs`, `Apps`, `Settings`).
- **Two themes**: **Forest olive** (default) and **JupyterFlash**.
- **Existing input preserved**: physical mouse and gamepad input continue to work normally.

## Screenshots

### Phone app

| Pairing PIN | App List | Settings |
| :---: | :---: | :---: |
| <img src="docs/screenshots/02-pairing-pin.png" width="220" alt="Pairing PIN dialog"> | <img src="docs/screenshots/03-app-list.png" width="220" alt="App list"> | <img src="docs/screenshots/04-settings.png" width="220" alt="Settings"> |
| **Forest Olive theme** | **JupyterFlash theme** | **Credits** |
| <img src="docs/screenshots/06-theme-olive.png" width="220" alt="Forest olive theme"> | <img src="docs/screenshots/07-theme-jupiter.png" width="220" alt="JupyterFlash theme"> | <img src="docs/screenshots/08-credits.png" width="220" alt="Credits"> |

### Streaming & Sunshine

| Floating Keyboard in Stream | Sunshine Web UI |
| :---: | :---: |
| <img src="docs/screenshots/05-stream-keyboard.png" width="420" alt="Floating keyboard during stream"> | <img src="docs/screenshots/10-sunshine-home.png" width="420" alt="Sunshine web UI"> |

## Download

Download the latest APKs from [GitHub Releases](https://github.com/strangec137/TeraLink/releases/latest).

Pick the APK that matches your phone:

- **`arm64-v8a`**: most modern 64-bit Android phones.
- **`armeabi-v7a`**: older 32-bit Android phones.
- **`universal`**: works on both if you are unsure (larger file).

See [Release Notes 1.1.1](docs/RELEASE_NOTES_1.1.1.md) for file sizes and SHA-256 checksums.

## PC setup (Sunshine)

1. Install Sunshine for Windows from https://github.com/LizardByte/Sunshine (see the [Sunshine documentation](https://docs.lizardbyte.dev/projects/sunshine/) for details).
2. Open `https://localhost:47990` in your browser and create a username and password.
3. Go to **Configuration > Input**, turn ON **Native Pen/Touch Support**, click **Save**, then **Apply** (Sunshine restarts).
4. Keep your PC and phone on the same Wi-Fi network (5 GHz is best; connecting the PC with a LAN cable is better).

## Phone setup

1. Install the TeraLink APK on your phone.
2. Open TeraLink. Your PC should appear on the **PCs** tab. If it does not, tap **Add PC** and type the PC's IP address.
3. A 4-digit PIN appears on your phone. Enter it in Sunshine's **PIN** tab.
4. Tap **Start Desktop** (or your game).

## Using it

- **Touch**: touching the stream sends real multi-touch events to your PC.
- **Floating keyboard**: tap or swipe the handle on the left edge of the screen to open or close it.
- **Themes**: switch between **Forest olive** and **JupyterFlash** in **Settings > UI Settings > App theme**.
- **Black bars**: turn on **Stretch video to full-screen** in Settings to remove black bars. When letterboxing is shown, touches on black bars are ignored.

## Troubleshooting

| Problem | Fix |
| --- | --- |
| Touch acts like a mouse | Turn on **Native Pen/Touch Support** in Sunshine and **Native multi-touch** in TeraLink settings. |
| Lag or stutter | Use 5 GHz Wi-Fi, connect the PC with a LAN cable, turn off any VPN, and lower resolution or bitrate. |
| Touch does not work in admin apps | Windows may block touch injection into elevated (Administrator) windows; run the game normally. |
| Xiaomi `INSTALL_FAILED_USER_RESTRICTED` | Enable **Install via USB** in Developer options. |
| "Not enough space" during install | Free some storage space and clear app caches. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Uninstall the other TeraLink build first (debug and release are separate apps and need separate pairing). |

## Build from source

1. Clone with submodules: `git clone --recursive <repo-url>`
2. Install JDK 21, Android SDK, and NDK 29.
3. Build the debug APK: `gradlew assembleNonRootDebug`
4. Release signing uses a local signing properties file (not stored in this repository).

## Credits

- Based on [Moonlight Android](https://github.com/moonlight-stream/moonlight-android)
- Works with [Sunshine](https://github.com/LizardByte/Sunshine) by LizardByte
- TeraLink by Akagami no Shanks

## License

TeraLink is licensed under **GPL-3.0**, the same as Moonlight. The source code must remain public whenever the APK is shared. See [LICENSE.txt](LICENSE.txt).
