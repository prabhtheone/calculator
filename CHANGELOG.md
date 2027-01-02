# Changelog — CALCULATOR

Versions v1.0–v1.8 built 28 December 2026. Each future version will be
committed, tagged (`vX.Y`) and pushed to GitHub.

## v1.9 (versionCode 10) — 2 January 2027
- Backup fully off: `allowBackup=false`, no full-backup content, and
  data-extraction rules excluding every domain from cloud backup and
  device transfer, so history/settings never leave the phone.
- No UI, calculation, or history behaviour change.

## v1.8 (versionCode 9)
- App renamed to **CALCULATOR** (label, Settings footer, About).

## v1.7 (versionCode 8)
- Bigger/taller keypad buttons; digit/symbol size kept at 42sp.

## v1.6 (versionCode 7)
- Black + emerald green theme; all orange removed (AC stays red).
- Security review: no INTERNET permission (only VIBRATE), no logging,
  no ads/trackers/analytics, AndroidX-only dependencies.

## v1.5 (versionCode 6)
- Wide pill-oval buttons filling the keypad, 6dp gap, zero overlap
  (bounds asserted in UI tests), matching Google Calculator sizing.

## v1.4 (versionCode 5)
- Buttons consume the whole keypad space, minimal uniform gap.

## v1.3 (versionCode 4)
- Real-device (Pixel 8) layout fixes: responsive display height,
  large cell-filling buttons, no clipped workspace step,
  stronger light-theme contrast.

## v1.2 (versionCode 3)
- Bigger digits/icons, taller display, glassmorphism,
  press animation (0.95 scale, 120ms) + ripple on all controls.

## v1.1 (versionCode 2)
- Heading removed, Settings top-right, larger display.
- Continuous calculation workspace: steps stay visible
  (75 + 25 = 100, then + 25 = 100 + 25 = 125), any displayed
  result tappable to reuse, workspace restored from History.

## v1.0 (versionCode 1)
- Initial release: Kotlin/Compose/Material3, Room history that never
  disappears automatically (only AC + confirmation clears it),
  DataStore settings, BigDecimal engine, fully offline.
