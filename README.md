# Smart Calculator

A simple, reliable Android calculator built for an elderly user.
Its defining feature: **every calculation is saved in History and stays
there until the user presses AC and confirms clearing it.** History is
never deleted, overwritten, or reset automatically.

## Features

- Continuous calculation workspace (v1.8): completed steps stay visible
  on the main screen. `75 + 25 = 100`, then `+ 25 =` adds
  `100 + 25 = 125` below it. Tapping any displayed result (even an older
  one) selects it as the next starting operand — tapping is optional,
  pressing an operator continues from the latest result automatically.
  No heading on the main screen; large display area, Settings top-right.
  Workspace steps are restored from History when the app reopens.
- Dedicated **History** button: scrollable list, newest first, with
  complete expression, result, date/time, copy button, and
  tap-to-continue a previous calculation.
- History persists in a Room (SQLite) database across app restarts and
  phone restarts. The **only** way to clear it is the red **AC** button
  plus the confirmation dialog (Cancel keeps everything).
- `+  −  ×  ÷  %`, brackets, decimals, operator precedence,
  DEL (removes last character only).
- Decimal arithmetic via `BigDecimal` (0.1 + 0.2 = 0.3 exactly),
  division-by-zero and invalid-expression errors shown clearly.
- Settings: Dark/Light theme, font size (Small–Extra Large, default
  Large), button sound, vibration, decimal places (0/2/4/6/8),
  About. Saved locally with DataStore.
- Large touch targets, high contrast, simple navigation.
- Fully offline: no account, no ads, **no INTERNET permission**.

## Install on the Vivo phone

1. Copy `SmartCalculator-release.apk` to the phone (USB, WhatsApp,
   Bluetooth, etc.).
2. Tap the APK file. If Android asks, allow "Install unknown apps"
   for the file manager / WhatsApp, then tap **Install**.
3. Open **Smart Calculator** from the home screen / app drawer.
4. First check: do `75 + 25 =`, then `+ 25 =`, then open **History** —
   both calculations must be listed. Close and reopen the app;
   history must still be there.

Requires Android 7.0 (API 24) or newer.

## Build from source

Requirements: JDK 17, Android SDK platform 34 + build-tools 34.0.0.

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:testDebugUnitTest      # unit + Robolectric + Compose UI tests
./gradlew :app:assembleRelease        # release APK
```

Release signing is read from `../signing/keystore.properties` when that
file exists (keys: `storeFile`, `storePassword`, `keyAlias`,
`keyPassword`). The keystore itself is intentionally **not** in this
project. Without it, the release build is unsigned.

> Note: keep the release keystore safe. Future updates must be signed
> with the same key, or Android will refuse to install them over the
> existing app (history would be lost on uninstall/reinstall).

## Tech stack

Kotlin, Jetpack Compose, Material 3, Room (history), DataStore
(settings). Clean layers:

- `engine/` — `CalculatorEngine` (BigDecimal parser) and
  `CalculatorStateMachine` (pure key-press logic, unit-tested)
- `data/` — Room entity/DAO/repository, DataStore settings
- `ui/` — Compose screens, theme, ViewModel

## Percent behaviour

`%` is postfix: `50% = 0.5`, `200 × 10% = 20`.

## Reports

- `TEST_REPORT.md` — automated test results mapped to the 18 spec tests
- `COMPATIBILITY.md` — device/Android compatibility and what was /
  was not tested on real hardware
- `screenshots/` — actual app screenshots (Robolectric native rendering)
