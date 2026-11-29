# Liberty Studio

A GPL-3.0 derivative of OpenSCQ30, optimized for the Soundcore Liberty 4 NC (A3947). Upstream copyright and license notices remain intact.

## v0.1 — development preview

- Native Compose dashboard with real battery state, sound modes, ANC intensity, wind suppression, EQ preview and available quick controls.
- Existing device pairing, protocol, advanced categories, presets, widgets and equalizer editor preserved. Other models retain the original interface.
- Separate Android application ID, OLED dark background, no direct INTERNET permission. Original Kotlin/Rust namespace retained for compatibility.
- Upstream base: c941bc465786e8ec8d66367efb263e3df62ed9d4.

This is uncompiled development code until CI succeeds; not hardware validated. LDAC is exposed through existing settings when available. Multipoint, firmware updates and HearID calibration are not promised. Changing EQ can disable HearID. Initial interface strings are English.

## Build and validate

Follow [upstream instructions](docs/build-android.md) and the pinned versions in .build-tool-versions. In android/, run ./gradlew assembleArm64-v8aDebug and ./gradlew testArm64-v8aDebugUnitTest. Debug signing is not production signing.

Install alongside OpenSCQ30 or official Soundcore. Close other controllers, pair A3947, test battery availability (including one missing earbud), all ANC modes, EQ/profile persistence, touch controls, LDAC and reconnection. Verify the merged APK manifest has no INTERNET permission. Measure storage, background battery and memory before claiming performance gains.

## Next milestones

Dedicated interactive EQ and gesture editor, accessibility/localization, model-specific artwork, hardware regression tests, then reproducible release builds and stable signing. Retain all upstream license notices and corresponding source when distributing binaries.
