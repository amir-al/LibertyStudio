# Liberty Studio

**A focused, open-source Android controller for Soundcore Liberty 4 NC (A3947).**

Liberty Studio is a UI/UX-focused fork of [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30). It retains the upstream Rust Bluetooth engine, UniFFI bindings, Android services and hardware settings, while building a dedicated, modern Android experience.

## Status

**v0.3.0 — Precision Studio development baseline.** The redesigned onboarding and connected interface passed all eight CI runs at commit `680d19e`, including upstream integrity, ARM64 APK verification and the updated 100 MB size gate. The verified development APK was 41,541,958 bytes (41.54 MB). The preceding v0.2 interface received positive physical-device feedback; v0.3 hardware validation and runtime performance measurements remain pending.

## Features

- Liberty 4 NC-first welcome, model selection and pairing screens.
- Four dedicated native screens: Home, Sound, Controls and Device.
- Shared Precision Studio amber/graphite and warm-light palettes, compact controls and original schematic vector artwork.
- Live left, right and charging-case battery information at the reported device resolution; charging indicators where available.
- Noise cancellation, transparency, normal mode, ANC intensity and wind suppression, as exposed by the device.
- Direct graphical hardware EQ point editing with explicit Apply and Discard, preset selection and retained access to saved profiles.
- Left/right gesture configuration, LDAC status and advanced settings via existing upstream interfaces.
- Independent Android app identity and versioning; native light and dark themes.
- No direct INTERNET permission, accounts, advertising or added analytics.
- Other supported models remain available through an explicit legacy selection. Existing device records and backend support are preserved.

## Installation

Open [GitHub Actions](https://github.com/amir-al/LibertyStudio/actions/workflows/liberty-studio-debug.yml), select a successful **master** build and download the ARM64 debug artifact. Extract the ZIP and install the APK. The [verified v0.3.0-dev.2 APK build](https://github.com/amir-al/LibertyStudio/actions/runs/46436365126) and the [previous user-tested v0.2 build](https://github.com/amir-al/LibertyStudio/actions/runs/46322286438) are available while their artifacts are retained. The v0.3.0 master build carries the same application source with updated version metadata.

Debug APKs are not production releases. CI-generated debug certificates may differ across runs; an update may require uninstalling the previous debug APK, which removes its local app settings and pairing association. Force-stop other earbud controllers while testing. Firmware updates and HearID calibration are not provided. Changing hardware EQ can disable HearID.

## Development

- Android: Kotlin and Jetpack Compose.
- Transport: unchanged upstream Rust and UniFFI.
- [Build instructions](docs/build-android.md) and [project architecture and testing](LIBERTY_STUDIO.md).
- [Issue tracker](https://github.com/amir-al/LibertyStudio/issues).

The protected-path CI check compares against pinned upstream source and permits only explicitly reviewed presentation, branding, version and CI changes. Upstream tests remain enabled. Do not duplicate or rewrite the Bluetooth protocol.

## Roadmap

Validate the new onboarding and connected UI on physical Liberty 4 NC earbuds. Refine artwork, accessibility, localization and interaction polish. Measure startup, frame time, RAM and background battery use against the tested baseline. The 100 MB APK ceiling is not a target for runtime memory consumption. See the [performance contract](LIBERTY_STUDIO.md#performance-contract-v02-and-later).

## License and attribution

GPL-3.0. Liberty Studio is independently maintained and is not affiliated with Anker or Soundcore. All upstream copyright and license notices are preserved. Thanks to Oppzippy and all [OpenSCQ30 contributors](https://github.com/Oppzippy/OpenSCQ30/graphs/contributors). Upstream source and original documentation remain available at [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30/tree/c941bc465786e8ec8d66367efb263e3df62ed9d4).
