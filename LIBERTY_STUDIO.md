# Liberty Studio

A GPL-3.0 derivative of OpenSCQ30, optimized for the Soundcore Liberty 4 NC (A3947). Upstream copyright and license notices remain intact.

## v0.1.0 — working baseline

- Native Compose dashboard with real battery state, sound modes, ANC intensity, wind suppression, EQ preview and available quick controls.
- Existing device pairing, protocol, advanced categories, presets, widgets and equalizer editor preserved. Other models retain the original interface.
- Separate Android application ID, OLED dark background, no direct INTERNET permission. Original Kotlin/Rust namespace retained for compatibility.
- Upstream base: c941bc465786e8ec8d66367efb263e3df62ed9d4.

The original v0.1 dashboard passed all eight CI runs and was reported working on physical Liberty 4 NC earbuds by the project owner. Exhaustive feature and firmware coverage is not yet established. LDAC is exposed through existing settings when available. Multipoint, firmware updates and HearID calibration are not promised. Changing EQ can disable HearID. Initial interface strings are English.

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
