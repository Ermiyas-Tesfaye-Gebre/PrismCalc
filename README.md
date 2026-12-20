# PrismCalc — Switchable Simple & Scientific Android Calculator

A modern, tactile, persistent **Kotlin + Jetpack Compose + Material 3** Android calculator built with **Clean Architecture (MVVM, Hilt, Room, DataStore, Coroutines/Flow)**.

## Highlights

- **Switchable Simple & Scientific Modes**
  - Animated sliding mode switcher pill (`Simple` ↔ `Scientific`) with horizontal swipe support on the top bar.
  - Landscape orientation automatically opens an expanded side-by-side scientific layout.
  - Full `2nd` and `HYP` toggle layers covering trig, inverse trig, hyperbolic, inverse hyperbolic, `ln`, `log`, `log₂`, `eˣ`, `10ˣ`, `2ˣ`, `x²`, `x³`, `xʸ`, `√`, `∛`, `x!`, `|x|`, `1/x`, `mod`, `π`, `e`, `φ`, and `Ans`.
  - Angle unit toggle cycling `DEG` → `RAD` → `GRAD`.

- **Memorable & Persistent**
  - **Auto-Restoring Session**: Reopens with your last expression, cursor position, mode, angle unit, toggles, `Ans`, quick memory value, and theme (toggleable in Settings).
  - **Room Calculation History**: Every `=` is persisted with mode, angle unit, and timestamp. Includes full-text search, **Pinned favorites**, custom **labels & notes** (e.g. *Trip Budget*), tap-to-recall full expression, tap `Insert` to drop a result at your cursor, delete individual items, or clear unpinned entries.
  - **Classic Memory + Named Memory Vault**: Quick `MC / MR / M+ / M− / MS` strip with active badge plus unlimited **named memory slots** (`Tax`, `Rate`, `Rent`, etc.) with descriptions, inline `+/−` adjustment, and one-tap reuse.

- **Interactive Precision Engine**
  - Exact `BigDecimal` (decimal128) arithmetic (`0.1 + 0.2 = 0.3`), smart percentage (`200 + 10% = 220`), implicit multiplication (`2π`, `2(3+4)`, `4sin(30)`), exact trig identities, and auto-closing trailing parentheses with translucent ghost hints.
  - **Interactive cursor editing**: Tap anywhere in the expression display to place the blinking accent caret and edit mid-expression without popping up the system keyboard.
  - Full **Undo / Redo** stack (up to 40 steps).
  - Atomic token backspace (deleting `sin⁻¹(` or `Ans` in one tap; long-press clears all).
  - Live result preview while typing, one-tap clipboard copy, haptic feedback, and optional key-click sound.

- **5 Switchable Themes**
  - **Obsidian** (Periwinkle glow on deep slate)
  - **Editorial** (Warm archival paper & crisp cobalt ink)
  - **Solar** (Volcanic graphite & burnished gold)
  - **Emerald** (Botanical slate & luminous jade)
  - **Dynamic** (Android 12+ Material You wallpaper colors)
  - Independent `System` / `Light` / `Dark` brightness switcher, smooth crossfade transitions, and tabular numerals (`tnum`) throughout.

## Project Structure

```text
app/src/main/java/com/prismcalc/app/
├── domain/
│   ├── engine/        # Pure-Kotlin MathLexer, MathEngine, NumberFormatter, ExpressionEditor
│   ├── model/         # CalculatorMode, AngleUnit, AppThemeStyle, HistoryEntry, MemorySlot, UserPreferences
│   ├── repository/    # HistoryRepository, MemoryRepository, PreferencesRepository
│   └── usecase/       # EvaluateExpressionUseCase, SaveHistoryEntryUseCase, ManageMemoryUseCase
├── data/
│   ├── local/         # Room DB, HistoryDao, MemorySlotDao, PreferencesDataStore
│   ├── mapper/        # Entity <-> Domain mappers
│   └── repository/    # Repository implementations with injected IoDispatcher
├── di/                # Hilt AppModule & RepositoryModule
└── presentation/
    ├── theme/         # 5 curated dark/light palettes, Material You dynamic color, tabular typography
    ├── feedback/      # Tactile haptics & optional click sound helper
    ├── components/    # Display, Keypad, ModeSwitcherPill, MemoryBar, HistorySheet, MemorySlotsSheet, SettingsSheet
    └── calculator/    # CalculatorUiState, CalculatorViewModel, CalculatorScreen
```

## Opening & Building

> **Note:** Shell execution (`gradlew`) was unavailable when the project was generated (`fork/exec .../bash: permission denied`), so please sync and build in Android Studio or a terminal with shell permissions.

1. Open the `Calculator` folder in **Android Studio** (Meerkat / Narwhal / Otter or newer, JDK 17).
2. Let Gradle sync (wrapper targets **Gradle 8.10.2**, **AGP 8.8.0**, **Kotlin 2.1.20**, **KSP 2.1.20-1.0.31**, **Compose BOM 2025.04.01**, `compileSdk 35`, `minSdk 26`).
   - If building from CLI and `gradlew` / `gradle-wrapper.jar` is not yet present, run `gradle wrapper --gradle-version 8.10.2` once, then:
     ```bash
     ./gradlew testDebugUnitTest
     ./gradlew assembleDebug
     ```
3. Run on any Android 8.0+ (API 26+) device or emulator. Android 12+ enables live Material You Dynamic Color under the **Dynamic** theme swatch.

## Cloud Build via GitHub Actions

This repo includes [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) so you can build and download the APK without needing a PC or compiling locally:

1. Create a new repository on GitHub and push this `Calculator` folder to `main`.
2. Open the **Actions** tab (the workflow runs automatically on push to `main`/`master`, or click **Build PrismCalc APK → Run workflow**).
3. Wait ~3–5 minutes for **Test & Build Debug APK** to finish.
4. Download **PrismCalc-debug-apk**, unzip it on your phone, and tap `app-debug.apk` to install (allow *Install unknown apps* if prompted).

## Tests Included

- `app/src/test/.../MathEngineTest.kt` — decimal accuracy, precedence, smart `%`, implicit multiply, `DEG/RAD/GRAD` trig, logs/roots/factorial/`Ans`, auto-close parens, typed errors, superscript normalization.
- `app/src/test/.../ExpressionEditorTest.kt` — mid-expression cursor insertion, decimal guard, operator replacement, unary minus, atomic function deletion, smart parentheses.
- `app/src/test/.../CalculatorViewModelTest.kt` — MockK + Turbine + Truth tests for live preview, evaluate + history save, undo/redo, and mode persistence.
- `app/src/androidTest/.../CalculatorScreenTest.kt` — Compose UI test verifying result rendering and `Simple` → `Scientific` mode switching.
