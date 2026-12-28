<div align="center">

# CALCULATOR

### A practical Android calculator built around one real-life need: never lose the working.

Made for everyday use by my father, with an elderly-friendly interface, a persistent calculation workspace, and a history that stays until the user explicitly clears it.

<p>
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Storage-Room%20%2B%20DataStore-527FFF" alt="Room and DataStore" />
  <img src="https://img.shields.io/badge/Network-Fully%20offline-20232A" alt="Fully offline" />
  <img src="https://img.shields.io/badge/Version-v1.8-00A86B" alt="Version 1.8" />
</p>

<p>
  <a href="#why-this-exists">Why it exists</a> ·
  <a href="#try-the-workflow">Try the workflow</a> ·
  <a href="#designed-for-real-people">Accessibility</a> ·
  <a href="#privacy--data">Privacy</a> ·
  <a href="#build-it">Build</a> ·
  <a href="#version-history">Version history</a>
</p>

</div>

---

## Why this exists

This project started with a simple, practical problem at home: my father needed a calculator where previous working and results would not disappear after every calculation.

For an older user, a calculator can become frustrating when its buttons are small, the display is cramped, the previous answer gets replaced, or one accidental tap clears everything. This app is built around those everyday frustrations—not around adding features for the sake of having features.

**The core idea:** keep the working visible, make the controls comfortable to use, and never silently throw away a completed calculation.

## What makes it different

| Everyday problem | What this calculator does |
|---|---|
| The previous answer disappears | Keeps completed steps visible in the main workspace |
| The user needs an earlier result again | Tap any visible result to use it in the next calculation |
| The user forgets to tap the answer first | Pressing an operator continues from the latest result automatically |
| History gets cleared accidentally | AC asks for confirmation before clearing history |
| Small buttons are difficult to use | Large, cell-filling keypad buttons and clear symbols |
| Too many screens or labels cause confusion | Minimal calculator screen, Settings at the top, dedicated History screen |
| Internet is unnecessary for arithmetic | Calculation and history work offline |

## Try the workflow

The main screen behaves like a small calculation notebook. Each completed step remains visible while the next one is added.

<details open>
<summary><strong>Example 1 — Continue normally without tapping the result</strong></summary>

1. Enter `75 + 25` and press `=`.
2. The workspace keeps `75 + 25 = 100`.
3. Press `+ 25 =` without tapping the answer.
4. A second step is added: `100 + 25 = 125`.

The first calculation remains on screen. The next calculation does not overwrite it.

</details>

<details>
<summary><strong>Example 2 — Tap an earlier result and reuse it</strong></summary>

1. The workspace contains `75 + 25 = 100` and `100 + 25 = 125`.
2. Tap the older result `100`.
3. Press `× 25 =`.
4. The next step becomes `100 × 25 = 2500`.

Tapping a result selects it; it does not perform an operation by itself. The user chooses the next operator.

</details>

<details>
<summary><strong>Example 3 — Keep using the latest result</strong></summary>

If the latest result is `125`, simply press `× 2 =`. The calculator continues from `125` and adds `125 × 2 = 250` as another step. Tapping the result is optional.

</details>

### How the calculation workspace works

```mermaid
flowchart TD
    A[Enter an expression] --> B[Preview the result]
    B --> C[Press equals]
    C --> D[Save the completed step to Room History]
    D --> E[Keep the step visible in the workspace]
    E --> F{How to continue?}
    F -->|Press an operator| G[Continue from the latest result]
    F -->|Tap any visible result| H[Select that exact result]
    G --> A
    H --> A
```

## Designed for real people

This is an elderly-friendly utility first. Its interface is intentionally straightforward and gives more space to the numbers and calculations than to decoration.

- **Readable keypad:** large number and operator symbols; the v1.7 keypad uses 42sp symbols (36sp for the `00` key).
- **Comfortable touch areas:** buttons fill their keypad cells with consistent spacing, reducing tiny or awkward targets.
- **Responsive layout:** the calculation display and keypad adapt to available screen height instead of assuming every phone has the same dimensions.
- **Adjustable appearance:** Dark/Light themes and Small–Extra Large font settings.
- **Clear visual hierarchy:** emerald operators and results on a black/charcoal theme, with strong contrast in the light theme too.
- **Simple controls:** Settings stays at the top; History and DEL are easy to find; AC is separate because it is destructive.
- **Subtle feedback:** glass-like surfaces, a short press scale animation and ripple provide feedback without turning every tap into a distraction.

The Compose UI tests cover compact and taller layouts (including 360×640dp and 411×891dp configurations). See [COMPATIBILITY.md](COMPATIBILITY.md) for the distinction between automated layout checks and physical-device testing.

## Features

<details open>
<summary><strong>Calculator</strong></summary>

- Addition, subtraction, multiplication, division and percentage.
- Brackets, decimals and normal operator precedence.
- `DEL` removes the last character.
- `BigDecimal` arithmetic avoids common floating-point surprises (for example, `0.1 + 0.2 = 0.3`).
- Clear division-by-zero and invalid-expression errors.

</details>

<details>
<summary><strong>History and persistence</strong></summary>

- Every successful calculation is stored separately in a local Room (SQLite) database.
- Newest calculations appear first with the full expression, result and date/time.
- History remains after closing and reopening the app.
- The main calculation workspace is restored from saved history.
- Tapping a result never creates a duplicate history entry.
- History is cleared only through AC followed by an explicit confirmation. Choosing Cancel keeps it intact.

</details>

<details>
<summary><strong>Settings</strong></summary>

- Dark or Light theme.
- Font size: Small, Normal, Large or Extra Large.
- Optional button sound and vibration.
- Decimal display precision: 0, 2, 4, 6 or 8 places.
- About screen.

Settings are stored locally with DataStore.

</details>

## Privacy & data

- The app declares **no INTERNET permission**. It has no account, ads, analytics or in-app tracking.
- Calculations and preferences are stored locally using Room and DataStore.
- The app does not send calculation history to a server.
- The manifest requests vibration feedback only; it does not request access to contacts, location, microphone or files.

<blockquote>
<strong>Backup note:</strong> the current Android manifest has <code>android:allowBackup="true"</code>. The app itself has no network permission, but Android's device-backup settings may still manage app data. For a strict no-system-backup requirement, disable app backup and configure Android data-extraction rules before distribution.
</blockquote>

This is a practical privacy review, not a claim of absolute security or a formal security certification.

## Technology and project structure

| Layer | Implementation | Responsibility |
|---|---|---|
| UI | Kotlin, Jetpack Compose, Material 3 | Calculator, workspace, History and Settings |
| Engine | `CalculatorEngine`, `BigDecimal` | Expression parsing and arithmetic |
| State | `CalculatorStateMachine` | Key presses, chaining and result reuse |
| Persistence | Room / SQLite | Permanent calculation history |
| Preferences | DataStore | Theme, font, sound, vibration and precision |

```mermaid
flowchart LR
    UI[Compose UI] --> VM[Calculator ViewModel]
    VM --> ENGINE[Calculator Engine]
    VM --> STATE[State Machine]
    VM --> ROOM[Room History]
    VM --> STORE[DataStore Settings]
```

## Build it

**Requirements:** JDK 17, Android SDK platform 34 and Build Tools 34.0.0.

```bash
# Build a debug APK
./gradlew :app:assembleDebug

# Run unit, Robolectric and Compose UI tests
./gradlew :app:testDebugUnitTest

# Build a release APK
./gradlew :app:assembleRelease
```

APK output locations:

- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

Release signing reads `../signing/keystore.properties` when present (keys: `storeFile`, `storePassword`, `keyAlias`, `keyPassword`). The keystore is intentionally not committed to this repository. Without it, the release build is unsigned.

> **Important for updates:** keep the original release keystore safe. Future APK updates must use the same application ID and signing key so Android can install them over the existing app without requiring an uninstall. Uninstalling or clearing app data can remove local history.

## Verification and honest limitations

- **31 automated tests passed, 0 failed** in the latest documented test suite; see [TEST_REPORT.md](TEST_REPORT.md) for the test breakdown and version notes.
- The recorded tests cover arithmetic, chained calculations, result selection, History, AC confirmation/cancel, persistence, themes and responsive Compose layouts.
- Android lint and release APK checks are recorded in the test report.
- **The app has not been installed on the target Vivo phone in the documented test environment.** Automated/Robolectric tests are useful, but they do not replace a real Vivo/Funtouch OS install check.

Before relying on it daily, install the release APK on the actual phone and check the first-run steps in [COMPATIBILITY.md](COMPATIBILITY.md).

## Version history

The detailed release notes live in [CHANGELOG.md](CHANGELOG.md). Expand a version below for a quick overview.

<details>
<summary><strong>v1.0 — First release</strong></summary>

Native Kotlin/Compose app, Room-based persistent history, Settings, BigDecimal engine, fully offline, charcoal-and-orange theme and the original Smart Calculator heading.

</details>

<details>
<summary><strong>v1.1 — Calculation workspace</strong></summary>

Removed the main heading, moved Settings to the top-right, enlarged the display and added continuous calculation steps. Any previous or current result can be tapped to reuse; the workspace restores from History.

</details>

<details>
<summary><strong>v1.2 — Glass UI and touch feedback</strong></summary>

Larger digits and icons, taller display, glassmorphism surfaces, and a 0.95 press-scale animation (120ms) with ripple feedback.

</details>

<details>
<summary><strong>v1.3 — Layout and contrast corrections</strong></summary>

Fixed layout issues reported in Pixel 8 screenshots: responsive display height, larger cell-filling buttons, no clipped workspace step, and stronger light-theme glass contrast.

</details>

<details>
<summary><strong>v1.4 — Full-space keypad</strong></summary>

Buttons use the available keypad space with a uniform 8dp gap; digits are 42sp.

</details>

<details>
<summary><strong>v1.5 — Pill-oval buttons</strong></summary>

Wide pill-shaped keys, 6dp spacing and automated bounds checks for overlap.

</details>

<details>
<summary><strong>v1.6 — Black and emerald theme</strong></summary>

Removed orange in favour of emerald green accents and green glass/ripple styling; keypad digits increased to 46sp. Security review recorded no INTERNET permission, no logging, ads, trackers or analytics; AC remains red.

</details>

<details>
<summary><strong>v1.7 — Button-size correction</strong></summary>

Increased button size while returning digit/operator symbols to 42sp, as requested. Black-and-green styling and no-overlap layout retained.

</details>

<details>
<summary><strong>v1.8 — CALCULATOR branding</strong></summary>

Renamed the app label, Settings footer and About title to CALCULATOR.

</details>

Across releases, the calculator engine, permanent-history behaviour and result-reuse workflow were kept intact. Releases use the same signing key so an update can preserve the existing app installation and its local history.

## Repository reports

- [CHANGELOG.md](CHANGELOG.md) — version-by-version changes.
- [TEST_REPORT.md](TEST_REPORT.md) — automated tests, verification and APK details.
- [COMPATIBILITY.md](COMPATIBILITY.md) — Android compatibility, device-testing limits and Vivo first-run checklist.

---

<div align="center">

**Built for everyday calculations. Designed so the working stays visible.**

</div>
