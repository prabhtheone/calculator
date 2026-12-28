# Smart Calculator — Device Compatibility Report

## Target

Vivo Android smartphone (exact model / Android version not provided).

## Compatibility by construction

- **minSdk 24 (Android 7.0)**, targetSdk 34 (Android 14), compileSdk 34.
  Any Vivo phone from roughly 2017 onward can install it.
- Pure Kotlin/Compose app; no native libraries of its own, no Google
  Play Services dependency, no account, no internet permission.
  Works on Funtouch OS / OriginOS like any standard Android app.
- Responsive layout verified at 411×891dp and 360×640dp; display and
  keypad adapt to screen height. Portrait-first; rotation keeps state
  (ViewModel + configChanges handling).
- History in Room/SQLite in app-private storage: survives app close,
  phone restart, and app updates signed with the same key. It is
  removed only by AC + confirmation, clearing app data, or uninstall.
- Settings in DataStore, also app-private and offline.
- Release APK is 1.2 MB; negligible battery/memory use (no background
  work, no network).

## What was actually tested

- ✅ Compiled, R8-minified, signed release APK; signature verified
  with apksigner (v2 scheme).
- ✅ 28 automated tests: engine, state machine, history rules,
  Room persistence across database close/reopen, MainActivity launch,
  and Compose UI tests pressing real keys (including AC cancel/confirm,
  history navigation, theme switching, small screen).
- ✅ Actual rendered screenshots inspected (dark, light, small screen);
  a clipped-result layout bug found this way was fixed and re-verified.
- ✅ Android lint: 0 errors, 0 warnings.
- ✅ Instrumented (on-device) test APK compiles.

## What was NOT tested — honest limits

- ❌ **Not installed on the physical Vivo phone** — it is not connected
  to this environment.
- ❌ **No emulator run** — this machine has no KVM (`/dev/kvm` absent),
  so an Android emulator cannot run at usable speed. Robolectric with
  native graphics was used instead; it renders the real Compose UI but
  is not a substitute for the phone's exact Funtouch OS behaviour.
- ❌ Vivo-specific install prompts ("Install unknown apps", virus
  scan prompts) not observed.
- ❌ Button sound/vibration verified in code paths only, not felt/heard
  on hardware.

## First-run checklist on the Vivo (2 minutes)

1. Install `SmartCalculator-release.apk`; allow unknown-app install if asked.
2. `75 + 25 =` → shows `= 100`, "Saved to history".
3. `+ 25 =` → expression `75 + 25 + 25`, `= 125`.
4. Tap **History** → both entries, newest first.
5. Close app (swipe away), reopen → History still has both entries.
6. Restart phone (optional) → History still there.
7. AC → Cancel → history intact. AC → Clear All → history empty.
8. Settings → Theme Light/Dark, Font Size Extra Large — check readability.

If anything differs, note the Vivo model + Android/Funtouch version
(Settings → About phone) and it can be debugged from there.
