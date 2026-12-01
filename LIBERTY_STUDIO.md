# Liberty Studio

A GPL-3.0 derivative of OpenSCQ30, optimized for the Soundcore Liberty 4 NC (A3947). Upstream copyright and license notices remain intact.

## v0.1.0 — working baseline

- Native Compose dashboard with real battery state, sound modes, ANC intensity, wind suppression, EQ preview and available quick controls.
- Existing device pairing, protocol, advanced categories, presets, widgets and equalizer editor preserved. Other models retain the original interface.
- Separate Android application ID, OLED dark background, no direct INTERNET permission. Original Kotlin/Rust namespace retained for compatibility.
- Upstream base: c941bc465786e8ec8d66367efb263e3df62ed9d4.

The original v0.1 dashboard passed all eight CI runs and was reported working on physical Liberty 4 NC earbuds by the project owner. Exhaustive feature and firmware coverage is not yet established. LDAC is exposed through existing settings when available. Multipoint, firmware updates and HearID calibration are not promised. Changing EQ can disable HearID. Initial interface strings are English.

## v0.2.0 — four-tab interface

- Home, Sound, Controls and Device tabs with a dedicated light/dark palette.
- Staged EQ changes, gesture selectors and retained access to all original settings.
- Memoized presentation lookups; CI enforces an actual APK size of at most 50,000,000 bytes.
- All eight runs for commit 167bbfc passed. The verified development APK was 41,492,806 bytes; the owner reported an improved experience on physical earbuds. Runtime efficiency has not yet been benchmarked.

## Build and validate

Follow [upstream instructions](docs/build-android.md) and the pinned versions in .build-tool-versions. In android/, run ./gradlew assembleArm64-v8aDebug on an ARM64-target build environment. Use the existing upstream ./gradlew testX86_64DebugUnitTest workflow for JVM tests on x86-64 hosts. Debug signing is not production signing.

Install alongside OpenSCQ30 or official Soundcore. Close other controllers, pair A3947, test battery availability (including one missing earbud), all ANC modes, EQ/profile persistence, touch controls, LDAC and reconnection. Verify the merged APK manifest has no INTERNET permission. Measure storage, background battery and memory before claiming performance gains.

## Next milestones

Dedicated interactive EQ and gesture editor, accessibility/localization, model-specific artwork, hardware regression tests, then reproducible release builds and stable signing. Retain all upstream license notices and corresponding source when distributing binaries.

## Protected scope

Do not change the Rust backend, UniFFI bindings, Bluetooth transport, Android services,
ViewModels, connection lifecycle, dependencies, SDK/NDK versions, or persistence.
The CI scope guard compares the current tree with the pinned upstream revision and
rejects every changed path outside an explicit allowlist. The existing app-ID and
manifest exceptions are frozen against the first Liberty Studio commit, except the explicitly authorized versionCode and versionName fields. Independent app version codes start at 1030 to exceed the initial test APK's 1029.
Any new UI file or intentional upstream sync requires an explicit reviewed allowlist
or baseline update. This is a review safeguard, not an immutable branch protection rule.
Keep upstream lint and tests enabled. The x86-64 unit-test job and ARM64 APK job are
separate to avoid running ARM64 JNI code in an x86-64 JVM.

## Performance contract (v0.2 and later)

Efficiency is a first-class product requirement. The ARM64 APK budget is 100 MB
(100,000,000 bytes), measured on the APK itself, not the artifact ZIP. Installed
storage and memory footprint are separate metrics. Do not trade responsiveness,
idle power or reliability for small APK-size improvements.

- Preserve upstream Rust, UniFFI, Bluetooth, Android services and persistence.
  Do not add a native module or rewrite protected infrastructure without a measured
  bottleneck, a reproducible benchmark and explicit scope review.
- Keep the presentation native Compose, with no WebView, analytics, added polling,
  background workers, network requests or continuously animated idle dashboards.
- Consume existing device snapshots, derive display state once per snapshot,
  avoid duplicate subscriptions, keep transient UI state local, and compose
  only the visible page. Never synthesize hardware state.
- Keep slider edits local where appropriate and commit via the upstream setting
  API; do not generate additional protocol traffic merely for animations.
- Use small vector assets and bounded caches. Avoid per-frame object allocations
  in hot drawing paths if profiling shows they matter.
- Prefer readable, focused modules with pure display transformations; avoid
  premature abstractions and JNI crossings. Native code is justified only by
  measured improvement, not by language preference.

### Acceptance and measurement

Use the same physical phone, firmware, app settings, Bluetooth conditions,
refresh rate and battery/thermal state for upstream, v0.1 and new builds.
Compare equivalent release-optimized builds when available; debug CI artifacts
are functional previews, not representative performance benchmarks.
Record device, OS, commit, build type, test conditions, raw results and repetitions.

| Metric | Proposed target / gate |
| --- | --- |
| ARM64 APK | <= 100 MB; CI checks actual APK bytes |
| Cold launch to first displayed frame | Median <= 1 s on reference phone; compare against baseline |
| Tab switch / local touch response | p95 <= 100 ms; exclude Bluetooth round-trip |
| Animation frame time | At least 95% within the device refresh-period budget during representative interactions |
| Connected idle CPU and wakeups | No new app-induced polling; no material regression against baseline |
| Background power | No material regression during matched screen-off tests |
| Memory PSS | No material regression against comparable baseline; stable after repeated navigation |
| Hardware round-trip / reconnection | No material regression against unchanged upstream behavior |

Use Android Studio Profiler or Perfetto for traces, adb shell dumpsys meminfo for
PSS, adb shell dumpsys gfxinfo for frame metrics, adb shell am start -W for
launch timing, and batterystats plus repeated matched screen-off sessions for
power trends. Collect multiple cold starts (at least 10), repeated navigation
and a 30-minute idle session; investigate noise before interpreting differences.
Do not claim speed or battery savings until measured. A performance regression
or changed hardware behavior blocks promotion of a redesign to master.

## v0.3.0-dev — refined interaction

- Compact device summary with charging status when reported; new selectable noise-mode cards and transportation/environment controls driven by existing capabilities.
- Direct graphical EQ point editing stays local until Apply. Band selection and slider remain available for accessibility. Preset selection uses backend-provided options; all original profile tools remain reachable.
- Left/right earbud gesture views with a consistent selection dialog and no additional protocol logic.
- Dashboard follows the enclosing app theme. No dependencies, network operations, polling or background work added. Performance and hardware testing remain required.

## v0.3.0 — Precision Studio

Shared amber/graphite and warm-light palettes, compact technical geometry, system monospace labels, original schematic device artwork and discrete battery and ANC controls. The intro, device picker, pairing screen and connected settings use the same presentation theme. Liberty 4 NC is the primary entry experience; existing other models remain available through an explicit legacy choice. No device registrations, pairing callbacks, permission checks or connection code are removed. The APK budget is now 100 MB per owner direction; runtime targets remain unchanged. No external fonts or graphics dependencies added. Artwork is schematic, not yet validated against physical dimensions.

The development candidate `680d19e` passed all eight CI runs, with a 41,541,958-byte ARM64 APK, verified signature and no direct INTERNET permission. At the owner's request, it was merged into master following automated validation. Version name is now 0.3.0 and version code is 1035 (above the candidate's 1034). Physical v0.3 validation, visual inspection, accessibility and runtime benchmarking remain open; this is a debug development baseline, not a production release.

## v0.3.1-dev — PairFree presentation repair

The owner reported severe UI glitches in v0.3.0. Compilation was not sufficient evidence of visual or interaction correctness. This repair directly adapts PairFree's Studio Panel, AppButton, StepBar, Segmented, SwitchMark, SwitchRow and TabBar from commit e420b72761da69b70a085c4ed8d646415606e825, GPL-3.0-or-later, with source attribution in PairFreeStudioComponents.kt. Original sources: [Components.kt](https://github.com/Omega-Destroyer/PairFree/blob/e420b72761da69b70a085c4ed8d646415606e825/android/app/src/main/kotlin/io/github/omegadestroyer/pairfree/ui/Components.kt) and [ConnectedScreen.kt](https://github.com/Omega-Destroyer/PairFree/blob/e420b72761da69b70a085c4ed8d646415606e825/android/app/src/main/kotlin/io/github/omegadestroyer/pairfree/ui/ConnectedScreen.kt). Only presentation primitives are adapted; no PairFree device protocol, state machine, services or dependencies are imported. The existing Material theme supplies the palette; touch targets are 48 dp minimum, and a selected segment never writes the same value again. The custom draggable EQ is disabled in this repair; the upstream read-only graph and staged slider editor remain, as do the original EQ screens. Android instrumentation tests cover the adapted controls. They must be executed on an emulator or device, not inferred from JVM compilation. Do not merge this branch until user confirms the glitches are resolved. No performance gains are claimed without measurements.

The repair workflow also runs targeted Compose UI smoke tests on an x86_64 Android emulator (API 35), using a commit-pinned emulator-runner CI action. This adds no application runtime dependency. Tests cover no duplicate segment writes, tab selection, narrow-width noise controls and the introductory add-device action. Physical device and full visual verification remain necessary.

The shared upstream demo-device test helper was updated to follow the Liberty-first welcome and explicit legacy model selection using stable UI test tags; its hardware/error assertions are unchanged. The full upstream instrumentation suite has not yet been rerun.

## v0.3.2-dev — consistent detail screens

Owner screenshots from Redmi Note 8 Pro (Android 11) show the remaining generic OpenSCQ30 screens: Sound Modes, Equalizer, Button Configuration, Miscellaneous, Device Information, Status Notification and Limit High Volume. This revision retains their original settings dispatch and callbacks, reuses PairFree's ValueRow and BasicText treatment, and applies the shared Studio panels, switches, selection dialogs, and thin native Material slider with PairFree-style visuals. Preset cards no longer use gradients or blur. The EQ preview is a line-only graph with empty/range guards; the editor remains slider-based. Gesture rows are grouped in one panel rather than repeated oversized cards. Status notification slots, quick preset actions and app-settings actions use the same presentation language. Firmware, serial, gesture and battery values are never inferred from screenshots; demo or unavailable values remain backend-provided. UI smoke tests now run on both API 30 and 35. No changes to backend, Bluetooth, data storage, dependencies or permissions. Do not merge before device review.

The remaining preset migration list and quick-preset editor also use the shared controls. The app information screen identifies Liberty Studio and retains original source attribution. The LDAC toggle uses the existing `ldac` setting callback. Invalid manual ANC values are shown as unreported instead of selecting a fabricated level.

## v0.3.3-dev — compact presentation and onboarding review

Based on the owner's three Android 11 screenshot batches. Reuse the PairFree-adapted panel and outlined selection styles, reduce padding and tab height without going below 48 dp touch targets, consolidate the device route list, remove the duplicate EQ preview from the Sound editor, align battery order with artwork, and replace marketing subtitles with concise headings. Permission rationale now uses the Precision Studio palette with the existing permission callback and no permission changes. Pairing explains demo mode and clears stale discovery rows when its mode changes; welcome labels a saved demo explicitly. The dashboard uses a neutral session label because the connection wrapper does not expose a reliable demo flag. App settings have preference and diagnostics groups; About is scrollable and retains upstream legal text; quick presets have an explanatory empty state. A new smoke test covers the permission rationale callback; API 30/35 validation is retained. The source remains a development candidate, not a measured runtime improvement. The 100 MB ceiling and protected backend are unchanged.

## v0.4.0-dev — consolidated A3947 navigation

Native device resolution reported by owner: 1080 x 2340; compressed screen recording is not the native resolution. Layout uses dp and sp, with responsive segments falling back to full-width rows at narrow widths or larger font scales. Stable typography avoids selected-label reflow. Home retains noise control and adds quick presets; Sound houses the staged EQ editor, audio flags, and profile import/export/migration; Controls includes mode cycling, touch settings and confirmed gesture reset; Device groups wear/power, volume protection, device information and notifications. The complete original category list is still available under Advanced / all settings to avoid hiding unverified or future settings. The existing exhaustive setting renderer is shared between these pages; hardware setting dispatch is identical. EQ draft and selected band survive tab changes while the same device EQ state remains; per-tab scroll state is saveable. Full-screen slide/fade transitions are removed from the root and both navigation hosts. The welcome page avoids duplicate open actions. Fixed preceding pairing lint error. No backend, permission, storage, dependency or service changes; only explicitly reviewed root presentation path added to scope guard. API 30/35 tests and 100 MB ceiling remain. Physical feature parity and runtime benchmarks still pending.

The default Add Liberty 4 NC route now goes directly to device discovery; the legacy catalogue remains available via Other models. Equalizer preview uses actual metadata endpoints and selected band highlighting. Segment sizing uses measured text widths; at narrow widths or large font sizes it switches to stacked options. UI tests cover large text, direct hardware callbacks and staged EQ across tab changes. The emulator uses 1080 x 2340 pixels and an assumed 440 dpi (approximately 393 dp wide) on both API levels; this is a representative test configuration, not a measured MIUI density. No physical-device results or performance gains are claimed.

## v0.5.0-dev — PairFree professional refinement

Based on the owner's four-minute v0.4.0 Redmi Note 8 Pro video. Each navigation destination owns its toolbar and content; the separate back-stack title observer and root AnimatedContent are removed. PairFree AppDialog and RadioMark are directly adapted from pinned commit e420b72761da69b70a085c4ed8d646415606e825, with a lazy PickerDialog variant and native text fields. Shared buttons use a contrast-checked foreground; blank preset/profile names cannot be submitted. Sound contains the existing hardware preset curves in an adaptive grid and the original saved EQ profile commands alongside a single staged curve editor, with exact metadata-based limits, fine adjustment and local reset. The original advanced category screens remain for parity and legacy devices. Short information rows are compact, volume protection clearly indicates off state, pairing can retry using the existing discovery callback, legal notices are expandable but preserved, and Home offers actual saved quick presets. Demo status is displayed only when the existing Connecting event matches an explicitly selected saved device and the subsequent manager is the same verified session; unknown/auto-connected sessions remain neutral. Family art is adapted from PairFree's A3947-mapped [Liberty artwork](https://github.com/Omega-Destroyer/PairFree/tree/e420b72761da69b70a085c4ed8d646415606e825/assets/devices/soundcore/liberty/studio), [source metadata](https://github.com/Omega-Destroyer/PairFree/blob/e420b72761da69b70a085c4ed8d646415606e825/tools/device_art/soundcore/liberty.json), GPL-3.0-or-later. The family illustration uses Liberty 5 buds and Liberty 4 Pro case; it is not exact Liberty 4 NC artwork. No new runtime dependencies, services, protocol code, storage or permission changes. Existing 1080 x 2340 API 30/35 emulator and APK size/integrity gates retained. Physical Bluetooth, visual review and measured performance remain pending.


## v0.6.0-dev — Graphite foundation

Graphite replaces the amber Precision Studio visual tokens with a monochrome, product-focused design system while retaining the existing Compose architecture and PairFree-derived interaction primitives. The theme is applied at the application root so onboarding, settings, permissions, connected-device screens and legacy fallbacks share the same light/dark foreground contract. Panels become borderless tonal surfaces, buttons use rounded filled/tonal treatments, segmented controls use an inset selection surface, switches and sliders are simplified, and the bottom tab bar becomes a floating graphite control. Dynamic device colour does not enter the Graphite layer, preventing inconsistent accent and foreground inheritance. No Bluetooth, Rust, service, binding, persistence, SDK/NDK or hardware-setting behavior is changed. Version: 0.6.0-dev (1041).

Graphite also replaces the inherited green launcher artwork with an original monochrome Liberty Studio adaptive-icon foreground/background. The mark is authored in this repository and does not reuse proprietary product artwork.


## v0.6.0-dev.2 — Graphite product-language refinement

This revision deepens Graphite after the initial foundation. The palette is neutral graphite/porcelain rather than amber, with larger radii and restrained tonal hierarchy. PairFree-derived controls remain the interaction base, but primary buttons and selected segments use monochrome pill treatments, dialogs drop utility-style borders, and the connected navigation becomes a floating high-contrast control. The Home hero is product-first with larger Liberty-family artwork, concise session state and compact battery tiles. Onboarding and saved-device rows remove redundant action chrome; the whole saved-device surface opens the device while preserving the original callbacks and test tags. Pairing uses the same product hierarchy and retains exact demo/discovery behavior. Noise control foregrounds the current listening mode, Sound/Controls/Device use explanatory product language, the legacy EQ library uses compact curve rows, and quick presets use the same scene-card language.

Nothing X and Samsung Galaxy Wearable are aesthetic/usability benchmarks only. No proprietary source, artwork, fonts or assets are copied. Direct code and artwork reuse remains limited to the already documented GPL-compatible PairFree material. OpenSCQ30 Rust, Bluetooth, UniFFI, Android services, persistence and device-setting dispatch remain unchanged.

Visual validation now captures five rendered screens (welcome, Home, Sound, Controls and Device) on both API 30 and API 35 at the representative 1080 x 2340 / 440 dpi emulator configuration. These screenshots are CI artifacts for manual visual review; they are not golden-image assertions yet. Version: 0.6.0-dev.2 (1042).

## v0.6.0-dev.3 — Graphite Edition

The connected and welcome screens use shaded Liberty-family artwork, and Home shows approximate battery percentages derived from reported steps. Listening modes and transport options use selectable tiles that stack at narrow widths. The EQ band meters select a frequency, while the native slider edits its draft gain and Apply sends it to the device.

The Android emulator journey now switches the app theme through Settings and captures Settings, welcome, Home, Sound, Controls and Device in both themes. Version: 0.6.0-dev.3 (1043).
