# Smart Calculator — Automated Testing Report

Date: 28 December 2026
Environment: JDK 17 (Temurin), Android SDK 34, Gradle 8.7,
Kotlin 2.0.20, Compose BOM 2024.09.03. No physical Vivo device and no
KVM emulator were available in this environment (see COMPATIBILITY.md),
so device-level behaviour was verified with Robolectric (real Android
framework shadows + native graphics rendering) and Compose UI tests
driving the actual app UI with real key presses.

## Result summary

**28 automated tests run, 28 passed, 0 failed.**

| Suite | Tests | Result |
|---|---|---|
| CalculatorEngineTest (BigDecimal engine) | 10 | ✅ all pass |
| CalculatorStateMachineTest (key-press logic) | 8 | ✅ all pass |
| HistoryLogicTest (history rules) | 3 | ✅ all pass |
| RoomPersistenceRobolectricTest (Room + activity launch) | 2 | ✅ all pass |
| ComposeUiTest (real UI key presses + screenshots) | 4 | ✅ all pass |
| (containers) | — | ✅ |

Plus: `:app:assembleDebug`, `:app:assembleRelease` (R8 minified,
lint-vital), `:app:assembleDebugAndroidTest` (instrumented test APK
compiles), and `:app:lintDebug` — **0 errors, 0 warnings**.

Note on test execution: this sandbox blocks Java TCP sockets, which
Gradle's test-worker process needs, so `./gradlew :app:testDebugUnitTest`
cannot run here. The same compiled test classes were executed with the
JUnit Platform Console on the exact Gradle test classpath. On a normal
machine, `./gradlew :app:testDebugUnitTest` runs them directly
(Robolectric downloads its android-all jar on first run, or set
`ROBOLECTRIC_DEPS_DIR` to a folder containing it for offline runs).

## Spec tests 1–18 mapping

| # | Scenario | How verified | Result |
|---|---|---|---|
| 1 | 75 + 25 = 100 | Engine unit test + Compose UI test | ✅ |
| 2 | 75 + 25 + 25 = 125 | Engine + state machine (continuation keeps full expression) + UI | ✅ |
| 3 | 75 × 25 = 1875 | Engine unit test | ✅ |
| 4 | 500 ÷ 10 = 50 | Engine unit test | ✅ |
| 5 | 100 − 25 = 75 | Engine unit test | ✅ |
| 6 | 12.5 + 7.5 = 20 | Engine unit test | ✅ |
| 7 | ≥10 calculations, all remain | HistoryLogicTest (10 entries, newest first, expressions intact) | ✅ |
| 8 | Close/reopen app, history remains | Robolectric: Room DB closed and reopened from same file, 10/10 entries restored | ✅ |
| 9 | Restart persistence | Same Room file reopen test (SQLite file survives process death / phone restart by design); instrumented version included for device | ✅* |
| 10 | DEL removes last character only | State machine unit test (digit, then operator token) | ✅ |
| 11 | AC clears after confirmation | HistoryLogicTest + Compose UI test (AC → Clear All) | ✅ |
| 12 | Cancel AC, history intact | HistoryLogicTest + Compose UI test (AC → Cancel → entry still in History) | ✅ |
| 13 | Division by zero | Engine + state machine ("Cannot divide by zero", nothing saved) | ✅ |
| 14 | Decimals + large numbers | 0.1+0.2=0.3 exactly; 1÷3 at 2/4 dp; 99999999² exact; 20-digit integer | ✅ |
| 15 | Switch calculator ↔ history | Compose UI test (both entries visible, back navigation) | ✅ |
| 16 | Offline | APK declares **no INTERNET permission** (verified with aapt2); all logic/storage local | ✅ |
| 17 | Light + dark themes | Compose UI test switches Dark→Light→Dark; screenshots both | ✅ |
| 18 | Screen sizes + restart | Compose UI test at 411×891dp and 360×640dp; restart = test 8/9 | ✅* |

\* Phone-restart and on-device behaviour could not be executed here
(no device/KVM). `HistoryPersistenceTest` (androidTest) is included
and compiles; run it on the Vivo with
`./gradlew :app:connectedDebugAndroidTest`.

## Extra cases covered

- Operator precedence and brackets: `2 + 3 × 4 = 14`, `(2 + 3) × 4 = 20`
- Percent: `50% = 0.5`, `200 × 10% = 20`
- Invalid expressions rejected; double `=` creates no duplicate entry
- New digit after `=` starts fresh; history untouched
- Reopening a saved expression and continuing it
- Leading-zero and double-decimal-point handling
- MainActivity launches without crashing (Robolectric)
- Screenshot inspection caught and fixed a clipped result display

## APK verification

- Release APK: 1.2 MB, R8-minified, resource-shrunk
- `apksigner verify`: **Verifies** (APK Signature Scheme v2, RSA 2048,
  CN=Prabhjot Singh)
- `aapt2 dump badging`: package `com.prabhjot.smartcalculator`,
  versionCode 1, versionName 1.0, minSdk 24, targetSdk 34
- Permissions: only `VIBRATE` (+ AndroidX dynamic-receiver permission).
  No INTERNET.
- SHA-256 (release): `d6ea99e213522c4823d847777ccfb754a38c187c643d51eb3fd36dc53b62637f`
- SHA-256 (debug): `5a1630fca5774294a0f0b50a66789e5fa448c4e2cd926b6e5ea656806edfafbd`

## Update v1.1 (28 December 2026) — continuous workspace

Changes: heading removed, larger display/workspace, Settings top-right,
keypad moved down; completed steps stay visible on the main screen;
operator continues from latest result (`100 + 25 = 125`); any displayed
result tappable to reuse (older results included); workspace restored
from History on reopen; versionCode 2 / versionName 1.1, signed with
the SAME release key (certificate SHA-256
`d3232810147e3e19bc45c44dcc6f881f1ba481b8db0e57e5c1243d1f9cb11636`)
so it installs as an update without wiping history.

**31 automated tests run, 31 passed, 0 failed** (3 new state-machine
tests for tap/no-tap/older-result sequences; Compose UI test rewritten
for the workspace). Mandatory sequences verified:
1. `75 + 25 = 100` ✅ (unit + UI)
2. Continue without tapping `+ 25` → `100 + 25 = 125` ✅
3. Tap `100`, `× 25 = 2500` ✅ (unit + UI)
4. Tap `125`, `× 2 = 250` ✅
5. No tap, `× 2 = 250` from latest ✅
6. Older result selected and reused ✅ (unit + UI)
7. All previous steps remain visible ✅ (asserted in UI test)
8. Every step independently saved in History ✅ (UI + history logic;
   tapping a result creates no entry ✅)
9. Close/reopen persistence ✅ (Room close/reopen; workspace restored
   from History)
10. Keypad, History, DEL, AC still work ✅ (UI tests)

One flaky failure during this update exposed a real race (async AC
clear vs. immediate new calculation); history writes are now serialized
with a Mutex and the full suite re-ran green. Lint: 0 errors/warnings.
Still NOT tested on the physical Vivo or an emulator (no device/KVM).

- SHA-256 (release v1.1): `2d23f642e2a048bd0f1ed2292a3ca94c4143856e6bb02b7348745f0cf7b36c75`
- SHA-256 (debug v1.1): `7d2fb66ca8bcd5c7a1b7d1cab70498f13af9f8bc9508f472cbe7951ea9a36b70`

## Update v1.2 (28 December 2026) — UI only

Bigger number/operator glyphs (36sp, 00 at 32sp), larger History/DEL/AC/
Settings icons and text, taller display (335dp; 195dp on small screens),
subtle glassmorphism (translucent vertical gradients, 1dp highlight
borders, soft shadows) on display panel, keypad, pills and AC, and a
press animation on every control (scale to 0.95 over 120ms + ripple).
No calculation, history, workspace or result-reuse logic changed.
versionCode 3 / versionName 1.2, same signing key/certificate as before.

**31 automated tests run, 31 passed, 0 failed.** Lint 0 errors/warnings.
Fresh screenshots inspected: glass effect subtle, contrast preserved.
Still NOT tested on the physical Vivo or an emulator (no device/KVM).

- SHA-256 (release v1.2): `c0ea245ad5b40a69cf2297f0fed295d38318e26241859e171a1527b90b943691`
- SHA-256 (debug v1.2): `18edfe808258b617f45b6b614eed81f8736b541f7b93eb4d6add30639907cdeb`

## Update v1.3 (28 December 2026) — real-device layout fixes

Prabhjot installed v1.2 on a real phone (light theme) and sent a
screenshot showing: keypad buttons far too small/squeezed with digits
overflowing, top workspace step clipped, light glass nearly invisible.
Root causes: fixed 335dp display starved keypad rows on a tall phone;
LazyColumn bottom-arrangement clipped overflow; light surfaces too pale.

Fixes (UI only, logic unchanged): display height now responsive
(screenHeight − 545dp, clamped 170–335dp) reserving ~68dp per keypad
row; buttons sized to fill their cell via BoxWithConstraints; workspace
list uses reverseLayout with padding (newest at bottom, no clipping,
auto-scroll to newest); light-theme buttons/surface darkened with
adaptive glass borders/shadows for visible contrast.

**31 automated tests run, 31 passed, 0 failed.** Lint 0 errors/warnings.
New regression screenshots inspected: tall phone 360×800dp (buttons
large, digits inside) and light-theme calculator (visible glass
contrast). versionCode 4 / versionName 1.3, same signing key.

- SHA-256 (release v1.3): `e242f63029428fb2d7a85076138800e599196aae35c947b340fbe6983c52ad12`
- SHA-256 (debug v1.3): `ff836d06943d83960d76dff857d6832f735cec488cb610674978bd69bca6dc28`
Pixel 8 validation: layout re-tested at 412×915dp in dark and light
themes (31/31 passed, screenshots inspected — buttons large, digits
inside, no clipping). The v1.2 screenshot was from Prabhjot's Pixel 8;
father's Vivo install remains untested.

## Update v1.4 (28 December 2026) — full-space keypad buttons

Prabhjot confirmed v1.3 fine on his Pixel 8, asked buttons to consume
the whole space with no wasted gaps. Keypad buttons now fill their grid
cells edge-to-edge (weight + full height, uniform 8dp gap, 26dp rounded
glass), digits 42sp (00 at 36sp). Logic/history/result-reuse unchanged.
**31/31 tests passed**, lint clean, dark + Pixel 8 light screenshots
inspected: minimal gaps, no clipping/squeezing. versionCode 5 /
versionName 1.4, same signing key.

- SHA-256 (release v1.4): `880c17f23439ebae7a1125d3ea5bc6d318bb807487084cd2d29e80c212efdb76`
- SHA-256 (debug v1.4): `2c9830fcb339c700bb3aaded597ce1baf94dec6c95dd36bfcabd2e9db61c26f8`

## Update v1.5 (28 December 2026) — pill-oval buttons like reference

Matched Prabhjot's Google Calculator reference sizing: wide pill-oval
buttons (50% corner radius) filling cells edge-to-edge, 6dp uniform
gap. Own layout/colours/glass/orange/History/DEL/AC and logic unchanged.
**31/31 tests passed**, lint clean, screenshot inspected.
versionCode 6 / versionName 1.5, same signing key.
SHA-256 (release v1.5): `5c6704dba1e7e8389f8008d1c53a38da6aef6f6680107a4198a780acc519d197`

## Update v1.6 (28 December 2026) — black + emerald theme, security review

Theme: ALL orange removed (code + launcher icon verified by search:
no Orange/F57C00/FF8F00 remaining). Deep matte black backgrounds,
emerald operators/equals/results/highlights, green glass borders and
ripple, digits 46sp (00 at 40sp), pill-oval full-space buttons with
6dp gap and zero overlap (bounds asserted in UI test), press animation
0.95/120ms. AC stays red as the clearly destructive action. Light
theme adapted to green accents. Logic/history/result-reuse unchanged.
**31/31 tests passed**, lint clean, dark + light Pixel 8 screenshots
inspected. versionCode 7 / versionName 1.6, same signing key.
SHA-256 (release v1.6): `bfe9b8d0c75318b3f50f415f14eb8e7bd4d625b383e7063d7e07bbb9c8b0d8eb`

Security/privacy checks actually performed (not a formal audit):
- Manifest + APK permissions (aapt2): only `VIBRATE` (+ AndroidX
  dynamic-receiver permission). **No INTERNET permission** — the app
  cannot send data anywhere; fully offline, no ads/trackers/analytics.
- No `Log.*`/println calls in app code: no sensitive logging.
- History/settings only in app-private Room/DataStore storage;
  AC confirmation retained against accidental deletion.
- Dependencies reviewed: only official AndroidX (Compose, Material3,
  Room, DataStore, Lifecycle, Activity, Core) + Kotlin coroutines —
  all necessary, nothing unnecessary to remove. No auth/cloud.

## Update v1.7 (28 December 2026) — bigger buttons, same symbol size

Per Prabhjot's final correction: button size increased (more vertical
space reserved for keypad rows, display height formula adjusted),
digit/symbol font back to v1.5 size (42sp, 00 at 36sp). Black+emerald
theme, glass, animation, security posture and all functionality
unchanged. **31/31 tests passed** (incl. zero-overlap bounds), lint
clean, screenshot inspected. versionCode 8 / versionName 1.7, same key.
SHA-256 (release v1.7): `445926de88cafc4bc7c7992e158d9bbb15487f721a52bdecab8eedae597bdeed`

## Update v1.8 (28 December 2026) — renamed to CALCULATOR

App label, Settings footer and About title changed from
"Smart Calculator" to "CALCULATOR" (verified: aapt2
application-label:'CALCULATOR'). Nothing else changed.
**31/31 tests passed**, lint clean. versionCode 9 / versionName 1.8,
same signing key, history preserved on update.
SHA-256 (release v1.8): `5763c726a8d4b8a5267418d777a1ec40c742a432e9c2cc6083be73ef581a7fab`
