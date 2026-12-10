# TerraLink Master Design & Theme Guide (`THEMES_MASTER`)

A reusable design reference extracted from TerraLink (`padlink-ui`). Every color value below is copied verbatim from the Android resource XML files.

---

## 1. Overview

TerraLink ships two Material 3 themes:

1. **Forest Olive** (`olive`, default) — Sage/olive greens on warm off-white (`#F9FAF1`) in light mode and deep forest charcoal (`#0D0F0A`) in dark mode.
2. **JupyterFlash** (`jupiter`) — Warm cream (`#FBF5EC`) and terracotta orange (`#C8591A`) in light mode, paired with a warm espresso dark mode (`#1A1410`).

- **Preference key:** `list_app_theme` (`"olive"` or `"jupiter"`, default `"olive"`).
- **Stream screen rule:** The streaming `Game` activity uses `Theme.PadLink.Stream` (`android:windowBackground` = `@android:color/transparent`) and never applies `ThemeHelper.apply(...)`, keeping the video surface background pure black.

---

## 2. Color Token Tables

### 2A. Forest Olive (`values/colors.xml` & `values-night/colors.xml`) — 39 tokens

| Token | Light | Dark |
| --- | --- | --- |
| `primary` | `#486738` | `#B3CFA1` |
| `onPrimary` | `#ECFFDC` | `#304624` |
| `primaryContainer` | `#C9EDB2` | `#415934` |
| `onPrimaryContainer` | `#3C592C` | `#D0ECBC` |
| `secondary` | `#56634D` | `#BDCBB0` |
| `onSecondary` | `#EFFEE0` | `#37442F` |
| `secondaryContainer` | `#D8E7CB` | `#333F2B` |
| `onSecondaryContainer` | `#495640` | `#B5C4A9` |
| `tertiary` | `#7E5361` | `#FFCDDB` |
| `onTertiary` | `#FFF7F7` | `#69414E` |
| `tertiaryContainer` | `#F4BDCE` | `#633B48` |
| `onTertiaryContainer` | `#5F3845` | `#FFD9E3` |
| `error` | `#A73B21` | `#F97758` |
| `onError` | `#FFF7F6` | `#450900` |
| `errorContainer` | `#FD795A` | `#85230A` |
| `onErrorContainer` | `#6E1400` | `#FF9B82` |
| `background` | `#F9FAF1` | `#0D0F0A` |
| `onBackground` | `#2F3429` | `#E3E7D8` |
| `surface` | `#F9FAF1` | `#0D0F0A` |
| `onSurface` | `#2F3429` | `#E3E7D8` |
| `surfaceVariant` | `#E0E4D5` | `#23271D` |
| `onSurfaceVariant` | `#5C6155` | `#A8AD9F` |
| `surfaceDim` | `#D7DCCC` | `#0D0F0A` |
| `surfaceBright` | `#F9FAF1` | `#292E23` |
| `surfaceContainerLowest` | `#FFFFFF` | `#000000` |
| `surfaceContainerLow` | `#F3F5E9` | `#11140E` |
| `surfaceContainer` | `#ECEFE2` | `#171B13` |
| `surfaceContainerHigh` | `#E6EADC` | `#1D2118` |
| `surfaceContainerHighest` | `#E0E4D5` | `#23271D` |
| `outline` | `#787C6F` | `#72776A` |
| `outlineVariant` | `#AFB4A5` | `#454A3E` |
| `inverseSurface` | `#0D0F0A` | `#F9FAF1` |
| `inverseOnSurface` | `#9C9E96` | `#54564F` |
| `inversePrimary` | `#DAFFC2` | `#4E6640` |
| `scrim` | `#000000` | `#000000` |
| `padlink_success` *(custom)* | `#22C55E` | `#22C55E` |
| `padlink_onSuccess` *(custom)* | `#002109` | `#002109` |
| `padlink_successContainer` *(custom)* | `#C9EDB2` | `#24421A` |
| `padlink_onSuccessContainer` *(custom)* | `#3C592C` | `#C9EDB2` |

### 2B. JupyterFlash (`values/colors_jupiter.xml` & `values-night/colors_jupiter.xml`) — 35 tokens

> **Note:** The JupyterFlash **Dark** palette was **Invented for TerraLink, not reviewed yet**.

| Token | Light | Dark *(Invented for TerraLink, not reviewed yet)* |
| --- | --- | --- |
| `primary` | `#C8591A` | `#FFB68E` |
| `onPrimary` | `#FFFFFF` | `#562000` |
| `primaryContainer` | `#F6DCCB` | `#7E3208` |
| `onPrimaryContainer` | `#A94812` | `#FFDBCA` |
| `secondary` | `#6F625A` | `#D8C3B4` |
| `onSecondary` | `#FFFFFF` | `#3B2E24` |
| `secondaryContainer` | `#EFE3D6` | `#4A3B30` |
| `onSecondaryContainer` | `#2B2118` | `#F5E0D0` |
| `tertiary` | `#2E7D4F` | `#8FD9A8` |
| `onTertiary` | `#FFFFFF` | `#00391D` |
| `tertiaryContainer` | `#D4EBDC` | `#1B5133` |
| `onTertiaryContainer` | `#1B4D30` | `#ABF5C3` |
| `error` | `#B3261E` | `#FFB4AB` |
| `onError` | `#FFFFFF` | `#690005` |
| `errorContainer` | `#F9DEDC` | `#93000A` |
| `onErrorContainer` | `#410E0B` | `#FFDAD6` |
| `background` | `#FBF5EC` | `#1A1410` |
| `onBackground` | `#2B2118` | `#EFE0D6` |
| `surface` | `#FBF5EC` | `#1A1410` |
| `onSurface` | `#2B2118` | `#EFE0D6` |
| `surfaceVariant` | `#F2E9DF` | `#362B24` |
| `onSurfaceVariant` | `#6F625A` | `#CEBFB5` |
| `surfaceDim` | `#EADFD3` | `#1A1410` |
| `surfaceBright` | `#FFFDF9` | `#3E322A` |
| `surfaceContainerLowest` | `#FFFFFF` | `#140F0C` |
| `surfaceContainerLow` | `#FFFDF9` | `#221B16` |
| `surfaceContainer` | `#F7EFE5` | `#271F1A` |
| `surfaceContainerHigh` | `#F1E6DA` | `#312822` |
| `surfaceContainerHighest` | `#EADFD3` | `#3B312A` |
| `outline` | `#8C7D72` | `#97897F` |
| `outlineVariant` | `#EADFD3` | `#52443C` |
| `inverseSurface` | `#2B2118` | `#EFE0D6` |
| `inverseOnSurface` | `#FBF5EC` | `#2B2118` |
| `inversePrimary` | `#FFB68E` | `#C8591A` |
| `scrim` | `#000000` | `#000000` |
| `padlink_success` *(custom, inherited from Forest Olive)* | `#22C55E` | `#22C55E` |
| `padlink_onSuccess` *(custom, inherited from Forest Olive)* | `#002109` | `#002109` |
| `padlink_successContainer` *(custom, inherited from Forest Olive)* | `#C9EDB2` | `#24421A` |
| `padlink_onSuccessContainer` *(custom, inherited from Forest Olive)* | `#3C592C` | `#C9EDB2` |

> JupyterFlash has no own success tokens in TerraLink, so it uses the Forest Olive ones. The original JupyterFlash success green `#2E7D4F` is used as `tertiary` instead.

---

## 3. Typography (`values/type.xml`)

- **Text font:** system Roboto (`sans-serif` regular, `sans-serif-medium` for titles/labels).
- **Technical font:** system `monospace` for IP addresses and PIN digits.

| Style | Font | Size / Line Height | Letter Spacing |
| --- | --- | --- | --- |
| `DisplayMedium` | `sans-serif` | `45sp` / `52sp` | — |
| `DisplaySmall` | `sans-serif` | `36sp` / `44sp` | — |
| `HeadlineMedium` | `sans-serif` | `28sp` / `36sp` | — |
| `HeadlineSmall` | `sans-serif` | `24sp` / `32sp` | — |
| `TitleLarge` | `sans-serif` | `22sp` / `28sp` | — |
| `TitleMedium` | `sans-serif-medium` | `16sp` / `24sp` | `0.009` |
| `BodyLarge` | `sans-serif` | `16sp` / `24sp` | `0.031` |
| `BodyMedium` | `sans-serif` | `14sp` / `20sp` | `0.018` |
| `BodySmall` | `sans-serif` | `12sp` / `16sp` | `0.033` |
| `LabelLarge` | `sans-serif-medium` | `14sp` / `20sp` | `0.007` |
| `LabelMedium` | `sans-serif-medium` | `12sp` / `16sp` | `0.042` |
| `LabelSmall` | `sans-serif-medium` | `11sp` / `16sp` | `0.045` |
| `MonoMedium` | `monospace` | `14sp` / `20sp` | — |
| `MonoSmall` | `monospace` | `12sp` / `16sp` | — |
| PIN digits (`dialog_pairing.xml`) | `monospace` | `28sp` | — |

---

## 4. Shapes & Spacing (`values/shapes.xml`, `values/dimens.xml`)

- **Corner radii:**
  - `SmallComponent`: `8dp`
  - `MediumComponent`: `12dp`
  - `LargeComponent`: `16dp`
  - `ExtraLargeComponent`: `28dp`
- **Grid & margins:** `8dp` base spacing grid; `16dp` screen margins (`activity_horizontal_margin`, `activity_vertical_margin`).
- **Touch targets:** minimum `48dp` x `48dp` on all interactive buttons, icon buttons, and links.

---

## 5. Component Recipes

- **PC Card (`pc_grid_item.xml`)**
  - `com.google.android.material.card.MaterialCardView` with `style="@style/Widget.Material3.CardView.Filled"`, `android:minHeight="72dp"`, `app:cardBackgroundColor="?attr/colorSurfaceContainerHighest"`, `app:shapeAppearanceOverlay="?attr/shapeAppearanceMediumComponent"`, `app:strokeWidth="0dp"`, inner `padding="16dp"`.
- **Status Chip (`pc_grid_item.xml`)**
  - `TextView` with `android:background="@drawable/pc_badge_pill"`, `paddingHorizontal="10dp"`, `paddingVertical="4dp"`, `textAppearance="?attr/textAppearanceLabelSmall"`, `textColor="?attr/colorOnSurfaceVariant"`.
- **PIN Boxes Dialog (`dialog_pairing.xml`)**
  - Header `40dp` pill (`backgroundTint="?attr/colorSecondaryContainer"`), `24dp` dialog padding, 4 equal-weight `TextView` boxes (`height="64dp"`, `marginEnd="8dp"`, `@drawable/pairing_pin_box`, `fontFamily="monospace"`, `textSize="28sp"`, `textColor="?attr/colorPrimary"`), indeterminate `LinearProgressIndicator` (`app:trackCornerRadius="4dp"`).
- **Bottom Navigation Bar (`include_bottom_nav.xml`)**
  - `1dp` top divider (`?attr/colorOutlineVariant`) above `BottomNavigationView` (`minHeight="80dp"`, `app:backgroundTint="?attr/colorSurfaceContainer"`, `app:elevation="0dp"`, `app:itemIconSize="22dp"`, `app:labelVisibilityMode="labeled"`).
- **Extended FAB (`activity_pc_view.xml`)**
  - `ExtendedFloatingActionButton` (`minHeight="56dp"`, `layout_marginBottom="96dp"`, `layout_marginEnd="16dp"`, `app:backgroundTint="?attr/colorPrimaryContainer"`, `app:iconTint="?attr/colorOnPrimaryContainer"`, `textColor="?attr/colorOnPrimaryContainer"`, `app:shapeAppearanceOverlay="?attr/shapeAppearanceLargeComponent"`).
- **Credits Card (`activity_credits.xml`)**
  - `MaterialCardView` with `style="@style/Widget.Material3.CardView.Filled"`, `layout_marginBottom="12dp"`, `app:cardBackgroundColor="?attr/colorSurfaceContainer"`, `app:shapeAppearanceOverlay="?attr/shapeAppearanceMediumComponent"`, inner `padding="16dp"`.

---

## 6. Theme Switching Code (`ThemeHelper.java`)

Call `ThemeHelper.apply(this)` **before** `super.onCreate(savedInstanceState)` in every themed Activity:

```java
String appliedTheme = ThemeHelper.apply(this);
super.onCreate(savedInstanceState);
```

- **Applies to:** `PcView`, `AppView`, `AddComputerManually`, `StreamSettings`, `CreditsActivity`.
- **Never apply to `Game`:** `Game` keeps `Theme.PadLink.Stream` so the video surface stays pure black without theme overdraw.
- **Live refresh:** Save the `appliedTheme` string in `onCreate`; in `onResume`, if `!appliedTheme.equals(ThemeHelper.getCurrentTheme(this))`, call `recreate()`.

---

## 7. Logo & Launcher Icon Recipe

- **In-app logo:** Place a `512 px` downscaled PNG at `res/drawable-nodpi/ic_terralink_logo.png` (keep large originals out of `res/`).
- **Adaptive icon (`mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml`):**
  - `<background android:drawable="@color/ic_launcher_background" />` (`#FBF5EC`)
  - `<foreground android:drawable="@mipmap/ic_launcher_foreground" />` scaled inside a **64% safe zone** so launcher masks never clip the emblem.
  - Omit `<monochrome>` unless a dedicated single-color vector silhouette exists.

---

## 8. Porting Snippets

### Jetpack Compose (`ColorScheme`)

```kotlin
val OliveLightColorScheme = lightColorScheme(
    primary = Color(0xFF486738), onPrimary = Color(0xFFECFFDC),
    primaryContainer = Color(0xFFC9EDB2), onPrimaryContainer = Color(0xFF3C592C),
    secondary = Color(0xFF56634D), onSecondary = Color(0xFFEFFEE0),
    secondaryContainer = Color(0xFFD8E7CB), onSecondaryContainer = Color(0xFF495640),
    tertiary = Color(0xFF7E5361), onTertiary = Color(0xFFFFF7F7),
    tertiaryContainer = Color(0xFFF4BDCE), onTertiaryContainer = Color(0xFF5F3845),
    error = Color(0xFFA73B21), onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFD795A), onErrorContainer = Color(0xFF6E1400),
    background = Color(0xFFF9FAF1), onBackground = Color(0xFF2F3429),
    surface = Color(0xFFF9FAF1), onSurface = Color(0xFF2F3429),
    surfaceVariant = Color(0xFFE0E4D5), onSurfaceVariant = Color(0xFF5C6155),
    outline = Color(0xFF787C6F), outlineVariant = Color(0xFFAFB4A5),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF3F5E9),
    surfaceContainer = Color(0xFFECEFE2), surfaceContainerHigh = Color(0xFFE6EADC),
    surfaceContainerHighest = Color(0xFFE0E4D5),
)

val OliveDarkColorScheme = darkColorScheme(
    primary = Color(0xFFB3CFA1), onPrimary = Color(0xFF304624),
    primaryContainer = Color(0xFF415934), onPrimaryContainer = Color(0xFFD0ECBC),
    secondary = Color(0xFFBDCBB0), onSecondary = Color(0xFF37442F),
    secondaryContainer = Color(0xFF333F2B), onSecondaryContainer = Color(0xFFB5C4A9),
    tertiary = Color(0xFFFFCDDB), onTertiary = Color(0xFF69414E),
    tertiaryContainer = Color(0xFF633B48), onTertiaryContainer = Color(0xFFFFD9E3),
    error = Color(0xFFF97758), onError = Color(0xFF450900),
    errorContainer = Color(0xFF85230A), onErrorContainer = Color(0xFFFF9B82),
    background = Color(0xFF0D0F0A), onBackground = Color(0xFFE3E7D8),
    surface = Color(0xFF0D0F0A), onSurface = Color(0xFFE3E7D8),
    surfaceVariant = Color(0xFF23271D), onSurfaceVariant = Color(0xFFA8AD9F),
    outline = Color(0xFF72776A), outlineVariant = Color(0xFF454A3E),
    surfaceContainerLowest = Color(0xFF000000), surfaceContainerLow = Color(0xFF11140E),
    surfaceContainer = Color(0xFF171B13), surfaceContainerHigh = Color(0xFF1D2118),
    surfaceContainerHighest = Color(0xFF23271D),
)

val JupiterLightColorScheme = lightColorScheme(
    primary = Color(0xFFC8591A), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6DCCB), onPrimaryContainer = Color(0xFFA94812),
    secondary = Color(0xFF6F625A), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFE3D6), onSecondaryContainer = Color(0xFF2B2118),
    tertiary = Color(0xFF2E7D4F), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD4EBDC), onTertiaryContainer = Color(0xFF1B4D30),
    error = Color(0xFFB3261E), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFBF5EC), onBackground = Color(0xFF2B2118),
    surface = Color(0xFFFBF5EC), onSurface = Color(0xFF2B2118),
    surfaceVariant = Color(0xFFF2E9DF), onSurfaceVariant = Color(0xFF6F625A),
    outline = Color(0xFF8C7D72), outlineVariant = Color(0xFFEADFD3),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFDF9),
    surfaceContainer = Color(0xFFF7EFE5), surfaceContainerHigh = Color(0xFFF1E6DA),
    surfaceContainerHighest = Color(0xFFEADFD3),
)

val JupiterDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB68E), onPrimary = Color(0xFF562000),
    primaryContainer = Color(0xFF7E3208), onPrimaryContainer = Color(0xFFFFDBCA),
    secondary = Color(0xFFD8C3B4), onSecondary = Color(0xFF3B2E24),
    secondaryContainer = Color(0xFF4A3B30), onSecondaryContainer = Color(0xFFF5E0D0),
    tertiary = Color(0xFF8FD9A8), onTertiary = Color(0xFF00391D),
    tertiaryContainer = Color(0xFF1B5133), onTertiaryContainer = Color(0xFFABF5C3),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1410), onBackground = Color(0xFFEFE0D6),
    surface = Color(0xFF1A1410), onSurface = Color(0xFFEFE0D6),
    surfaceVariant = Color(0xFF362B24), onSurfaceVariant = Color(0xFFCEBFB5),
    outline = Color(0xFF97897F), outlineVariant = Color(0xFF52443C),
    surfaceContainerLowest = Color(0xFF140F0C), surfaceContainerLow = Color(0xFF221B16),
    surfaceContainer = Color(0xFF271F1A), surfaceContainerHigh = Color(0xFF312822),
    surfaceContainerHighest = Color(0xFF3B312A),
)
```

### CSS Custom Properties

```css
/* Default: Forest Olive */
:root {
  --md-primary: #486738; --md-on-primary: #ECFFDC;
  --md-primary-container: #C9EDB2; --md-on-primary-container: #3C592C;
  --md-secondary: #56634D; --md-on-secondary: #EFFEE0;
  --md-tertiary: #7E5361; --md-on-tertiary: #FFF7F7;
  --md-error: #A73B21; --md-on-error: #FFF7F6;
  --md-surface: #F9FAF1; --md-on-surface: #2F3429;
  --md-surface-container: #ECEFE2; --md-surface-container-highest: #E0E4D5;
  --md-outline: #787C6F; --md-success: #22C55E;
}

@media (prefers-color-scheme: dark) {
  :root {
    --md-primary: #B3CFA1; --md-on-primary: #304624;
    --md-primary-container: #415934; --md-on-primary-container: #D0ECBC;
    --md-secondary: #BDCBB0; --md-on-secondary: #37442F;
    --md-tertiary: #FFCDDB; --md-on-tertiary: #69414E;
    --md-error: #F97758; --md-on-error: #450900;
    --md-surface: #0D0F0A; --md-on-surface: #E3E7D8;
    --md-surface-container: #171B13; --md-surface-container-highest: #23271D;
    --md-outline: #72776A; --md-success: #22C55E;
  }
}

/* JupyterFlash */
[data-theme="jupiter"] {
  --md-primary: #C8591A; --md-on-primary: #FFFFFF;
  --md-primary-container: #F6DCCB; --md-on-primary-container: #A94812;
  --md-secondary: #6F625A; --md-on-secondary: #FFFFFF;
  --md-tertiary: #2E7D4F; --md-on-tertiary: #FFFFFF;
  --md-error: #B3261E; --md-on-error: #FFFFFF;
  --md-surface: #FBF5EC; --md-on-surface: #2B2118;
  --md-surface-container: #F7EFE5; --md-surface-container-highest: #EADFD3;
  --md-outline: #8C7D72;
}

@media (prefers-color-scheme: dark) {
  [data-theme="jupiter"] {
    --md-primary: #FFB68E; --md-on-primary: #562000;
    --md-primary-container: #7E3208; --md-on-primary-container: #FFDBCA;
    --md-secondary: #D8C3B4; --md-on-secondary: #3B2E24;
    --md-tertiary: #8FD9A8; --md-on-tertiary: #00391D;
    --md-error: #FFB4AB; --md-on-error: #690005;
    --md-surface: #1A1410; --md-on-surface: #EFE0D6;
    --md-surface-container: #271F1A; --md-surface-container-highest: #3B312A;
    --md-outline: #97897F;
  }
}
```

### JSON Tokens

```json
{
  "olive": {
    "light": {
      "primary": "#486738", "onPrimary": "#ECFFDC", "primaryContainer": "#C9EDB2", "onPrimaryContainer": "#3C592C",
      "secondary": "#56634D", "onSecondary": "#EFFEE0", "secondaryContainer": "#D8E7CB", "onSecondaryContainer": "#495640",
      "tertiary": "#7E5361", "onTertiary": "#FFF7F7", "tertiaryContainer": "#F4BDCE", "onTertiaryContainer": "#5F3845",
      "error": "#A73B21", "onError": "#FFF7F6", "surface": "#F9FAF1", "onSurface": "#2F3429",
      "surfaceContainer": "#ECEFE2", "surfaceContainerHighest": "#E0E4D5", "outline": "#787C6F", "success": "#22C55E"
    },
    "dark": {
      "primary": "#B3CFA1", "onPrimary": "#304624", "primaryContainer": "#415934", "onPrimaryContainer": "#D0ECBC",
      "secondary": "#BDCBB0", "onSecondary": "#37442F", "secondaryContainer": "#333F2B", "onSecondaryContainer": "#B5C4A9",
      "tertiary": "#FFCDDB", "onTertiary": "#69414E", "tertiaryContainer": "#633B48", "onTertiaryContainer": "#FFD9E3",
      "error": "#F97758", "onError": "#450900", "surface": "#0D0F0A", "onSurface": "#E3E7D8",
      "surfaceContainer": "#171B13", "surfaceContainerHighest": "#23271D", "outline": "#72776A", "success": "#22C55E"
    }
  },
  "jupiter": {
    "light": {
      "primary": "#C8591A", "onPrimary": "#FFFFFF", "primaryContainer": "#F6DCCB", "onPrimaryContainer": "#A94812",
      "secondary": "#6F625A", "onSecondary": "#FFFFFF", "secondaryContainer": "#EFE3D6", "onSecondaryContainer": "#2B2118",
      "tertiary": "#2E7D4F", "onTertiary": "#FFFFFF", "tertiaryContainer": "#D4EBDC", "onTertiaryContainer": "#1B4D30",
      "error": "#B3261E", "onError": "#FFFFFF", "surface": "#FBF5EC", "onSurface": "#2B2118",
      "surfaceContainer": "#F7EFE5", "surfaceContainerHighest": "#EADFD3", "outline": "#8C7D72"
    },
    "dark": {
      "primary": "#FFB68E", "onPrimary": "#562000", "primaryContainer": "#7E3208", "onPrimaryContainer": "#FFDBCA",
      "secondary": "#D8C3B4", "onSecondary": "#3B2E24", "secondaryContainer": "#4A3B30", "onSecondaryContainer": "#F5E0D0",
      "tertiary": "#8FD9A8", "onTertiary": "#00391D", "tertiaryContainer": "#1B5133", "onTertiaryContainer": "#ABF5C3",
      "error": "#FFB4AB", "onError": "#690005", "surface": "#1A1410", "onSurface": "#EFE0D6",
      "surfaceContainer": "#271F1A", "surfaceContainerHighest": "#3B312A", "outline": "#97897F"
    }
  }
}
```

---

## 9. Lessons Learned

- Keep **all** hex colors in `res/values/colors*.xml` and `res/values-night/colors*.xml`; reference `?attr/color*` in layouts so theme switching works everywhere without code edits.
- Remove `DynamicColors.applyToActivitiesIfAvailable(...)` if your app has a brand palette, otherwise Android 12+ wallpaper colors override your theme.
- Keep full-screen video/stream activities (`Game`) on a dedicated transparent/black theme (`Theme.PadLink.Stream`) and out of `ThemeHelper.apply(...)`.

---

## 10. New-App Checklist

1. Define `values/colors.xml` and `values-night/colors.xml` for the default theme.
2. Add `values/colors_<alt>.xml` and `values-night/colors_<alt>.xml` for any second theme.
3. Map all M3 color attributes in `values/themes.xml` (`Theme.Material3.DayNight.NoActionBar`).
4. Define `shapes.xml` (`8dp`, `12dp`, `16dp`, `28dp`) and `type.xml` (plus `monospace` styles).
5. Enforce `48dp` minimum touch targets and `8dp` spacing / `16dp` margins.
6. Call `ThemeHelper.apply(this)` before `super.onCreate` in every UI Activity (excluding full-screen video Activities).
7. Add `recreate()` check in `onResume` when the theme preference changes.
8. Downscale the in-app logo to `512 px` in `res/drawable-nodpi/`.
9. Build the adaptive launcher icon with a `64%` safe-zone foreground and solid background color.
10. Verify both themes in Light and Dark mode before shipping.
