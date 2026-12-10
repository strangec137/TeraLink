# TerraLink (PadLink) Project Handoff

You are taking over as **supervisor / prompt-writer** for **TerraLink** (working repo name `padlink`), a GPL-3.0 fork of Moonlight Android.

> **Repo Path Notice:** Repo was originally at `F:\dev\padlink`; now at `F:\Antigravity open\padlink`. The path contains a space, which can break native (`ndkBuild`) builds; moving back to a path without spaces is recommended.

---

## 0. How to Use This File (Instructions for the Reading AI)

- **Your role:** You are the **supervisor and prompt-writer**. You write scoped, step-by-step prompts for Antigravity (the coding agent) and review its build/diff reports.
- **Limitation:** You cannot see the user's PC directly. Always ask for missing info or rely on Antigravity's verified reports.
- **Communication style:**
  - Short, simple English.
  - Ask **one question at a time**.
  - Put copy-paste prompts for Antigravity inside fenced code blocks.
- **Execution gate:** Never assume go-ahead for a build or code edit — the user must say **"make it"** or give a clear go-ahead first.
- **Strict honesty:** Never invent file paths, commit hashes, preference keys, or test results. Mark unverified items `UNVERIFIED`.

---

## 1. Goal

Turn an Android phone into a **real multi-touch screen for a Windows PC** running **Sunshine** (unmodified):
- Fork of **Moonlight Android** (GPL-3.0, open source) renamed visibly to **TerraLink**.
- **Native multi-touch** (up to 10 fingers) sent directly to Sunshine/Windows (`LiSendTouchEvent`), while **physical mouse** (USB/Bluetooth) always works unchanged.
- **Modern Material 3 UI** with two switchable themes (*Forest olive* and *JupyterFlash*), clean navigation, and a **custom floating, translucent, draggable/resizable on-screen keyboard**.
- Only needed features; keep streaming, decoding, networking, and `moonlight-common-c` native code untouched.

---

## 2. Environment

| Component | Value / Status | Notes |
| :--- | :--- | :--- |
| **Host OS & RAM** | Windows, 16 GB RAM | Keep Gradle + build total under ~6 GB (`-Xmx3g`, `--max-workers=3`) |
| **GPU / Encoder** | AMD with AMF | `UNVERIFIED` on-device; user-reported |
| **Test Phone** | Realme RMX3581, Android 11 (`armeabi-v7a`, 32-bit) | `UNVERIFIED` on-device; needs `armeabi-v7a` or universal APK |
| **Sunshine (PC)** | Unmodified Sunshine with Native Pen/Touch ON & ViGEmBus | `UNVERIFIED` on-disk; user-reported |
| **Android Studio** | `2025.3.2` (`AI-253.30387.90.2532.14935130`) at `G:\New folder (4)` | Do not open during CLI builds (RAM rule) |
| **JDK** | OpenJDK `21.0.9` at `G:\New folder (4)\jbr` (`JAVA_HOME`) | `compileOptions` uses Java 17 |
| **Android SDK / NDK** | `compileSdk 37`, `targetSdk 36`, `minSdk 23`, NDK `29.0.14206865` | Auto-installed in SDK dir |
| **Gradle / AGP** | Gradle `9.7.1`, AGP `9.4.0` | Uses `ndkBuild` (`src/main/jni/Android.mk`), not CMake |
| **Git** | `2.56.0.windows.4` | Local branch `padlink-ui`, never push |
| **ADB** | `F:\platform-tools\adb.exe` | Verified present |
| **Emulator** | BlueStacks 5 (works with touch) | `UNVERIFIED` on-disk; user-reported |
| **Wi-Fi / VPN** | 5 GHz local Wi-Fi recommended; VPN may block mDNS/UDP | `UNVERIFIED` |

---

## 3. Chronological Stage History (`padlink-ui` branch)

Base commit: `b48494cb` (`Version 12.2`), tagged **`baseline-unmodified`**.

| Stage | Status | Commit | Summary of Changes | Phone Test |
| :--- | :--- | :--- | :--- | :--- |
| Baseline | **DONE** | `b48494cb` | Unmodified Moonlight Android 12.2 (`baseline-unmodified` tag) | `UNVERIFIED` |
| Step 1: Theme + Deps | **DONE** | `56ac456f` | Added `appcompat:1.8.0`, `material:1.14.0`, `constraintlayout:2.2.2`, `preference:1.2.1`; `minSdk` 21->23; `Theme.PadLink` (M3 olive light/dark); `Dialog.java` -> `MaterialAlertDialogBuilder`; `PadLinkApplication` | `UNVERIFIED` |
| Step 7a: Native Multi-Touch | **DONE** | `8bb3dd6e` | Added `checkbox_native_touch` (default `true`); enabled `trySendTouchEvent` up to 10 pointers in `Game.java`, ignoring black-bar `DOWN`s, cancelling on pause/focus loss/destroy | `UNVERIFIED` |
| Step 2a: Rename + Credits | **DONE** | `61466824` | Visible app name -> `TerraLink` / `TerraLink (Debug)`; added `CreditsActivity` + `About -> Credits` in `preferences.xml` | `UNVERIFIED` |
| Step 2a-fix: JupyterFlash Credits | **DONE** | `a0a72dbe` | Populated "Built by" card from `JupyterFlash/DESIGN.md` & `src/ui.rs` (`Akagami no Shanks`, `Bangladesh`, `ic_m3_bolt`, `ic_bd_flag`, Instagram/GitHub/Bug Report buttons) | `UNVERIFIED` |
| Stage A1: PC List M3 UI | **DONE** | `3e10a146` | `PcView` & `AddComputerManually` -> `AppCompatActivity`; M3 PC cards with status dot & `Paired`/`Needs pairing`/`Offline` badges; scan empty state; Extended FAB `Add PC`; `TextInputLayout`; removed `DynamicColors` | `UNVERIFIED` |
| Stage A2: Pairing Dialog | **DONE** | `85d700bd` | `PcView.doPair()` uses `MaterialAlertDialogBuilder` + `dialog_pairing.xml` with 4 monospace PIN boxes, linear progress, Cancel | `UNVERIFIED` |
| Stage A3: App List M3 UI | **DONE** | `a7c1f776` | `AppView` -> `AppCompatActivity`; M3 toolbar, `Start Desktop` filled button, read-only Res/FPS/Bitrate chips, 2-col M3 app cards, `Refresh` tonal button | `UNVERIFIED` |
| Stage B: 3-page Settings Hub | **MISSING** | — | Not yet built; `StreamSettings` still uses single `preferences.xml` | — |
| Stage B2: Bottom Nav Bar | **DONE** | `e66513c8` | Shared `include_bottom_nav.xml` (`PCs`, `Apps`, `Settings`) + `BottomNavHelper.java`; removed settings icon from `PcView` top bar; FAB above bar; saves `last_pc_uuid`/`last_pc_name` | `UNVERIFIED` |
| Stage C: Floating Keyboard | **DONE** | `b2ae5d4f` | `FloatingKeyboardOverlay.java` in `Game.java`: 24x48dp left-edge handle with `setSystemGestureExclusionRects`, 2-layer QWERTY + F1-F12/symbols, sticky modifiers, key repeat, 20-100% opacity slider, drag/resize, `releaseAllKeys()` | `UNVERIFIED` |
| Stage D: 2nd Theme + Logo | **DONE** | `fd136979` | Added `Theme.PadLink.Jupiter` (`colors_jupiter.xml` light + dark-adapted), `ThemeHelper`, `list_app_theme` (`olive`/`jupiter`), 512px `ic_terralink_logo.png`, adaptive/legacy mipmaps | `UNVERIFIED` |
| Stage E: Release Signing / `THEMES_MASTER.md` | **MISSING** | — | `keystore.properties`, `F:\dev\keys`, and `docs/THEMES_MASTER.md` do not exist yet | — |

---

## 4. Folder Structure

- **`F:\Antigravity open\padlink`** (active git repo, branch `padlink-ui`):
  - `app/src/main/java/com/limelight/`: `PcView.java`, `AppView.java`, `Game.java` (**DO NOT TOUCH** video/audio/decoder/touch/mouse/gamepad), `CreditsActivity.java`, `PadLinkApplication.java`, `HelpActivity.java`, `ShortcutTrampoline.java`
  - `ui/`: `StreamView.java` (**DO NOT TOUCH**), `BottomNavHelper.java`, `FloatingKeyboardOverlay.java`, `ThemeHelper.java`, `AdapterFragment.java`
  - `binding/`: `input/`, `audio/`, `video/`, `crypto/` (**DO NOT TOUCH** decoder/audio/capture)
  - `nvstream/`: networking, HTTP, mDNS, JNI `MoonBridge.java` (**DO NOT TOUCH**)
  - `preferences/`: `StreamSettings.java`, `AddComputerManually.java`, `PreferenceConfiguration.java`, `GlPreferences.java`, `SeekBarPreference.java`, etc.
  - `utils/`: `Dialog.java`, `SpinnerDialog.java`, `ServerHelper.java`, `UiHelper.java`, `HelpLauncher.java`, etc.
  - `app/src/main/jni/`: `moonlight-core/`, `moonlight-common-c/`, `enet/`, `nanors/` (**DO NOT TOUCH**)
  - `app/src/main/res/`: `layout/`, `layout-land/`, `drawable/`, `drawable-nodpi/ic_terralink_logo.png`, `mipmap-*/`, `menu/bottom_nav_menu.xml`, `values/`, `values-night/`, `values-v24/`, `values-v29/`, `xml/preferences.xml`
  - `docs/`: `TERRALINK_HANDOFF.md`
  - `release/`: output folder for copied per-ABI APKs (never commit APKs)
  - `TeraLink Earth Anime Compass Logo.png` (2.0 MB original, kept untracked in root)
- **`F:\Antigravity open\Pad`**: `stitch_extracted/` (Stitch HTML/CSS reference + `padlink_design_system.md`), `TERRALINK_HANDOFF.md` (copy). **READ-ONLY reference.**
- **`F:\Antigravity open\JupyterFlash`**: `DESIGN.md`, `src/ui.rs` (JupyterFlash palette & credits source). **READ-ONLY.**
- **`F:\dev\keys`**: **Does NOT exist** (`keystore.properties` also absent).
- **`F:\platform-tools\adb.exe`**: ADB binary.
- **Android Studio / SDK**: Studio at `G:\New folder (4)`, SDK `C:\Users\user\AppData\Local\Android\Sdk` (or configured `ANDROID_HOME`).

---

## 5. Architecture

- **Route A (Primary — Native Multi-Touch):**
  `Phone Touchscreen (SOURCE_TOUCHSCREEN)` -> `FloatingKeyboardOverlay` (topmost `FrameLayout` child consumes its own touches) or `backgroundTouchView` -> `Game.handleMotionEvent()` -> `Game.trySendTouchEvent()` -> `NvConnection.sendTouchEvent()` -> `MoonBridge.sendTouchEvent()` (JNI) -> `LiSendTouchEvent()` (UDP) -> **Sunshine** -> Windows `InjectTouchInput` / Touch HID -> **BlueStacks / Windows apps**.
  - Physical mouse (`SOURCE_MOUSE`, `SOURCE_MOUSE_RELATIVE`, `TOOL_TYPE_MOUSE`) uses a separate branch in `Game.handleMotionEvent()` / `onCapturedPointer()` and always works.
- **Route B (Fallback / Gamepad):**
  If `checkbox_native_touch` is off or host returns `LI_ERR_UNSUPPORTED` (`-5501`), `Game.java` falls back to `AbsoluteTouchContext` / `RelativeTouchContext` (max 2 fingers -> mouse emulation) + 3-finger tap for system IME. Hardware/virtual gamepads go through `ControllerHandler` -> `sendMultiControllerInput` -> Sunshine -> **ViGEmBus**.

---

## 6. Feature List (As Built)

1. **Native Multi-Touch (`Step 7a`):** Up to 10 pointers, normalized `[0..1]` over `StreamView` video rect; `ACTION_DOWN`/`POINTER_DOWN` in letterbox black bars ignored; `CANCEL_ALL` sent on pause/focus loss/destroy. Controlled by `checkbox_native_touch` (default `true`).
2. **Floating Opacity Keyboard (`Stage C`):** 24x48dp left-edge handle (`setSystemGestureExclusionRects`), 2-layer QWERTY + F1–F12/symbols, sticky tap/long-press `Shift`/`Ctrl`/`Alt`/`Win`, 400ms/50ms repeat, 20–100% live opacity slider (`osk_opacity`), draggable header + corner resize (`osk_scale`, `osk_pos_x`, `osk_pos_y`), `releaseAllKeys()` on lifecycle/stream end.
3. **Bottom Navigation Bar (`Stage B2`):** 3 tabs (`PCs`, `Apps`, `Settings`) on `PcView`, `AppView`, `StreamSettings` using `FLAG_ACTIVITY_REORDER_TO_FRONT`. Saves `last_pc_uuid` & `last_pc_name`; shows `"Pick a PC first"` Snackbar if no PC saved.
4. **Dual Themes (`Stage D`):** *Forest olive* (`Theme.PadLink`, default) and *JupyterFlash* (`Theme.PadLink.Jupiter`), switched via `list_app_theme` in `ThemeHelper.apply(this)` before `super.onCreate`. `Game` is excluded and keeps its black stream background.
5. **Logo & Launcher Icons (`Stage D`):** 512px `ic_terralink_logo.png` in `PcView` top bar & `CreditsActivity`; adaptive + legacy `mdpi..xxxhdpi` launcher icons (`#FBF5EC` background).
6. **Credits Screen (`Step 2a` + `2a-fix`):** `CreditsActivity` with 5 M3 cards (TerraLink, Built by Akagami no Shanks / Bangladesh, Moonlight GPL-3.0, Sunshine, GPL-3.0 License + fork URL TODO).
7. **M3 PC List, Pairing Dialog, App List (`Stage A1–A3`):** M3 cards, `Paired`/`Needs pairing`/`Offline` badges, `ExtendedFloatingActionButton` `Add PC`, `TextInputLayout` in `AddComputerManually`, 4-digit monospace PIN pairing dialog, `Start Desktop` + Res/FPS/Bitrate chips + 2-col app cards.

---

## 7. All SharedPreferences Keys

All stored in `PreferenceManager.getDefaultSharedPreferences(context)` unless noted. **Original Moonlight keys must NEVER change:**
- **Video/Display:** `list_resolution` (`"1280x720"`), `list_fps` (`"60"`), `seekbar_bitrate_kbps` (int), `frame_pacing` (`"latency"`), `checkbox_stretch_video` (`false`), `video_format` (`"auto"`), `checkbox_enable_hdr` (`false`), `checkbox_full_range` (`false`), `checkbox_unlock_fps` (`false`), `checkbox_reduce_refresh_rate` (`false`), `checkbox_enable_pip` (`false`), `checkbox_enable_perf_overlay` (`false`), `checkbox_enable_post_stream_toast` (`false`).
- **Audio/Host:** `list_audio_config` (`"2"`), `checkbox_enable_audiofx` (`false`), `checkbox_enable_sops` (`true`), `checkbox_host_audio` (`false`).
- **Input/Gamepad/Touch:** `seekbar_deadzone` (`7`), `checkbox_multi_controller` (`true`), `checkbox_usb_driver` (`true`), `checkbox_usb_bind_all` (`false`), `checkbox_mouse_emulation` (`true`), `analog_scrolling` (`"right"`), `checkbox_vibrate_fallback` (`false`), `seekbar_vibrate_fallback_strength` (`100`), `checkbox_flip_face_buttons` (`false`), `checkbox_gamepad_touchpad_as_mouse` (`false`), `checkbox_gamepad_motion_sensors` (`true`), `checkbox_gamepad_motion_fallback` (`false`), `checkbox_touchscreen_trackpad` (`true`), `checkbox_mouse_nav_buttons` (`false`), `checkbox_absolute_mouse_mode` (`false`).
- **On-Screen Controls:** `checkbox_show_onscreen_controls` (`false`), `checkbox_vibrate_osc` (`true`), `checkbox_only_show_L3R3` (`false`), `checkbox_show_guide_button` (`true`), `seekbar_osc_opacity` (`90`).
- **UI/Misc:** `list_languages` (`"default"`), `checkbox_small_icon_mode` (device-dependent), `checkbox_disable_warnings` (`false`).
- **Legacy (migrated on read):** `list_resolution_fps`, `checkbox_51_surround`, `seekbar_bitrate`, `checkbox_disable_frame_drop`.
- **`GlPreferences` file (`"GlPreferences"`):** `Fingerprint`, `Renderer`.
- **New TerraLink keys added:**
  - `checkbox_native_touch` (boolean, default `true`) — in `preferences.xml`
  - `list_app_theme` (string `"olive"` / `"jupiter"`, default `"olive"`) — in `preferences.xml`
  - `last_pc_uuid` (string, no default) — written by `BottomNavHelper`
  - `last_pc_name` (string, no default) — written by `BottomNavHelper`
  - `osk_opacity` (int `20..100`, default `85`) — `FloatingKeyboardOverlay`
  - `osk_scale` (float `0.70..1.35`, default `1.0f`) — `FloatingKeyboardOverlay`
  - `osk_pos_x`, `osk_pos_y` (float, default `-1f`) — `FloatingKeyboardOverlay`

---

## 8. Design System Summary

- **Olive Palette (`colors.xml` / `values-night/colors.xml`):**
  - Light: `primary #486738`, `primaryContainer #C9EDB2`, `secondary #56634D`, `tertiary #7E5361`, `error #A73B21`, `surface #F9FAF1`, `onSurface #2F3429`, `outlineVariant #AFB4A5`.
  - Dark: `primary #B3CFA1`, `primaryContainer #415934`, `secondary #BDCBB0`, `tertiary #FFCDDB`, `tertiaryContainer #633B48`, `error #F97758`, `surface #0D0F0A`, `onSurface #E3E7D8`, `outlineVariant #454A3E`.
  - Custom semantic: `padlink_success #22C55E`, `padlink_successContainer #C9EDB2` (dark `#24421A`).
- **Jupiter Palette (`colors_jupiter.xml` / `values-night/colors_jupiter.xml`):**
  - Light (JupyterFlash): `primary #C8591A`, `primaryContainer #F6DCCB`, `secondary #6F625A`, `tertiary #2E7D4F`, `error #B3261E`, `surface #FBF5EC`, `onSurface #2B2118`, `outlineVariant #EADFD3`.
  - Dark (warm espresso): `primary #FFB68E`, `primaryContainer #7E3208`, `secondary #D8C3B4`, `tertiary #8FD9A8`, `error #FFB4AB`, `surface #1A1410`, `onSurface #EFE0D6`, `outlineVariant #52443C`.
- **Typography & Shapes:** `sans-serif` (Roboto) + `monospace` (`type.xml`); corners `8dp` small, `12dp` medium, `16dp` large, `28dp` extra-large (`shapes.xml`); `8dp` spacing grid; **`48dp` minimum touch target** on all interactive controls.
- `docs/THEMES_MASTER.md` does not exist yet.

---

## 9. Decisions Made and Why

- **Fork Moonlight Android, not Rust:** Keeps battle-tested `moonlight-common-c`, MediaCodec hardware decoding, and Sunshine protocol intact.
- **XML + Material Components (`1.14.0`), not Compose:** Lowest risk incremental migration of existing `Activity` screens without rewriting `GridView`/loaders.
- **`minSdk` raised 21 -> 23:** Required by `com.google.android.material:material:1.14.0`.
- **No `DynamicColors`:** Disabled in `PadLinkApplication` so the custom olive and Jupiter palettes always display consistently.
- **`Game` excluded from `ThemeHelper` & `StreamTheme` kept black:** Prevents extra overdraw and keeps the video surface background `#000000` (`values-v24/themes.xml`).
- **Bottom Navigation Bar included (`Stage B2`):** Replaced top-bar Settings icon on `PcView` with a 3-tab M3 `BottomNavigationView` (`PCs`, `Apps`, `Settings`).
- **Settings kept as `PreferenceFragment` (`preferences.xml`):** Preserved all 42 original keys; 3-page Settings hub (Stage B) is not yet built.

---

## 10. Rules for Every Antigravity Prompt & RAM-Safe `gradle.properties`

Include this **exact RAM-safe block** in every prompt:
```text
RAM-SAFE RULES (PC has 16 GB RAM; keep total build usage under ~6 GB)
- Run builds from the command line. Do not open Android Studio or an emulator during a build.
- One variant only: gradlew assembleNonRootDebug --max-workers=3
- Run "gradlew --stop" after every build or when idle.
- Read files in ranges (max ~300 lines per read). Never load the whole repo or very large files into context.
- One screen or file group at a time. One build at a time.
- For long logs, show the last 50 lines and the first error only.
- On OutOfMemoryError, "Java heap space", or a killed process: stop, report it, lower -Xmx and workers.max. Do not retry in a loop.
```
- **Prompt discipline:** One step per prompt; explicit `DO NOT TOUCH` scope; exact commit message (never push); report under 40 lines; stop and wait.
- **`gradle.properties`:**
  `org.gradle.jvmargs=-Xmx3g -XX:MaxMetaspaceSize=768m -XX:+UseParallelGC`, `org.gradle.parallel=true`, `org.gradle.workers.max=3`, `org.gradle.configureondemand=true`, `org.gradle.caching=true`, `kotlin.compiler.execution.strategy=in-process`, `kotlin.daemon.jvmargs=-Xmx1536m`, `android.enableJetifier=false`.

---

## 11. Build & Release Info

- **Variants:** `nonRootDebug` (`com.limelight.debug`), `nonRootRelease` (`com.limelight.unofficial`), `rootDebug` (`com.limelight.root.debug`), `rootRelease` (`com.limelight.root.unofficial`).
- **Build command:** `gradlew assembleNonRootDebug --max-workers=3`, then `gradlew --stop`.
- **ADB install:** `F:\platform-tools\adb.exe install -r "<apk_path>"`.
- **Signing:** `keystore.properties` and the signing key live **outside git** (neither exists yet; no secrets in repo).
- **Per-ABI APKs:** Generated in `release/` as `TerraLink-<versionName>-universal.apk`, `TerraLink-<versionName>-arm64-v8a.apk`, `TerraLink-<versionName>-armeabi-v7a.apk` (not committed).
- **GPL-3.0:** Keep `LICENSE` and copyright headers intact; publish source modifications if distributing binaries.

---

## 12. Open Questions / Next Steps

- Logo text reads **"TeraLink"** (one `r`) while app name is **"TerraLink"** (two `r`s) — undecided whether to regenerate logo or keep as-is.
- `credits_fork_repo_todo` in `strings.xml` still has a `TODO` placeholder for the fork GitHub URL.
- **Stage B** (3-page Settings hub) and **Stage E** (release keystore + `docs/THEMES_MASTER.md`) are not yet built.
- On-device tests pending on Realme RMX3581 (`armeabi-v7a`), BlueStacks 5, and other emulators; Wi-Fi/VPN latency checks pending.
- Deferred items: Onboarding screen, bundling `Roboto Mono` font files, Sunshine web UI redesign.

---

## 13. Risks, Known Issues & Rollback

- **Space in path (`F:\Antigravity open\padlink`):** `ndkBuild` can fail when paths contain spaces; moving back to a spaceless path (e.g. `F:\dev\padlink`) is recommended.
- **3-finger tap:** When `checkbox_native_touch` is active, 3+ fingers go to the host rather than triggering the system IME (floating keyboard handles typing instead).
- **Rollback:** `git checkout baseline-unmodified` restores unmodified Moonlight 12.2; `git reset --hard <commit>` rolls back individual stages on `padlink-ui`.

---

## 14. First Message for the Next AI to Send

> "I've read `TERRALINK_HANDOFF.md`. We're on branch `padlink-ui` at `F:\Antigravity open\padlink`, and the last completed build is Stage D (`fd136979`). What would you like to test or work on next — phone testing the APK, setting up release signing (Stage E), or moving the repo back to a path without spaces?"
