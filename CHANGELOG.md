# Changelog — CALCULATOR

All versions were built on 28 December 2026.

> **Release continuity:** v1.1 introduced the continuous calculation workspace and result reuse. From v1.1 through v1.8, the calculation engine, History behaviour and result-reuse logic remained unchanged; later releases focused on interface, layout, theme and app branding. The recorded automated suite reports **31/31 tests passed**. All releases use the same signing key so updates can be installed over the previous version without losing the app's local History.

## v1.8 — CALCULATOR branding (versionCode 9)

- Renamed the app label, Settings footer and About title to **CALCULATOR**.
- No calculator behaviour or visual layout changes.

## v1.7 — Bigger buttons, same symbol size (versionCode 8)

- Increased keypad button size and usable button area.
- Kept digit/operator symbols at **42sp** (00 at 36sp), as requested.
- Retained the black-and-emerald theme, glass effect, press feedback and no-overlap layout.
- Calculation, History and result-reuse behaviour unchanged.
- **31/31 automated tests passed**; layout bounds and screenshots checked.

## v1.6 — Black + emerald theme and security review (versionCode 7)

- Replaced the charcoal-and-orange palette with deep black and emerald green.
- Removed orange accents, including the launcher icon; **AC remains red** as the destructive action.
- Added green glass highlights and ripple feedback.
- Increased keypad digits to **46sp** (00 at 40sp).
- Security review: no INTERNET permission, no app logging, ads, trackers or analytics; vibration is the only app-requested permission.
- Calculation, History and result-reuse behaviour unchanged.
- **31/31 automated tests passed**; dark/light layouts checked.

## v1.5 — Wide pill-oval keypad (versionCode 6)

- Changed keypad controls to wide pill-oval buttons that use the available cell space.
- Set a consistent **6dp gap** and checked button bounds for overlap.
- Preserved the existing layout identity, colours, glass effect, History, DEL and AC controls.
- Calculation, History and result-reuse behaviour unchanged.
- **31/31 automated tests passed**.

## v1.4 — Keypad uses the available space (versionCode 5)

- Expanded buttons to consume the available keypad space instead of leaving large unused gaps.
- Kept a uniform **8dp gap**.
- Set digit symbols to **42sp**.
- Calculation, History and result-reuse behaviour unchanged.
- **31/31 automated tests passed**.

## v1.3 — Responsive layout and contrast fixes (versionCode 4)

- Fixed layout problems identified from Pixel 8 screenshots: cramped keypad buttons, a clipped workspace step and glass surfaces that were too faint in the light theme.
- Made display height responsive to screen height.
- Made keypad buttons fill their cells and improved spacing/contrast.
- Prevented the calculation workspace from clipping its latest step.
- These were screenshot/layout corrections; this changelog does not claim a physical Vivo-device test.
- Calculation, History and result-reuse behaviour unchanged.
- **31/31 automated tests passed**.

## v1.2 — Larger controls, glassmorphism and press feedback (versionCode 3)

- Increased digit and icon sizes and made the calculation display taller.
- Added subtle glassmorphism: translucent panels, soft shadows and highlight borders.
- Added a quick **0.95 scale / 120ms** press animation and ripple feedback to controls.
- Calculation, History and result-reuse behaviour unchanged.
- **31/31 automated tests passed**.

## v1.1 — Continuous calculation workspace (versionCode 2)

- Removed the main-screen heading, moved Settings to the top-right and enlarged the calculation display.
- Added a persistent workspace where each completed step stays visible.
- Example: `75 + 25 = 100`, then `+ 25 =` adds a separate `100 + 25 = 125` step.
- Any older or newer visible result can be tapped and reused as the next starting value. Tapping is optional; pressing an operator continues from the latest result automatically.
- Restores the workspace from saved History when the app reopens.
- **31/31 automated tests passed**, including tap/no-tap/older-result sequences and persistent History.

## v1.0 — First release (versionCode 1)

- Native Android application built with **Kotlin, Jetpack Compose and Material 3**.
- Room-based History: completed calculations do not disappear or get overwritten automatically; only **AC + confirmation** clears History.
- Settings for theme, font size, button sound, vibration and decimal precision.
- BigDecimal calculation engine for reliable decimal arithmetic.
- Fully offline, with no INTERNET permission, account or ads.
- Initial charcoal-and-orange theme and the **Smart Calculator** heading.
- **28 automated tests passed** in the initial test report.
