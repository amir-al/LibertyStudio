# Liberty Studio

**A focused, open-source Android controller for Soundcore Liberty 4 NC (A3947).**

Liberty Studio is a UI/UX-focused fork of [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30). It retains the upstream Rust Bluetooth engine, UniFFI bindings, Android services and hardware settings, while building a dedicated, modern Android experience.

## Status

**v0.2.0 — user-tested development baseline.** The four-tab redesign passed all eight CI runs, including upstream integrity, ARM64 APK verification and the 50 MB size gate. The project owner reported a positive experience on physical Liberty 4 NC earbuds. Exhaustive feature coverage and performance measurements are still pending.

## Features

- Four dedicated native screens: Home, Sound, Controls and Device.
- Live left, right and charging-case battery information when reported by the earbuds.
- Noise cancellation, transparency, normal mode, ANC intensity and wind suppression, as exposed by the device.
- Staged graphical hardware EQ editing with explicit Apply and Discard; existing presets and saved profiles remain available.
- Left/right gesture configuration, LDAC status and advanced settings via existing upstream interfaces.
- AMOLED dark background; independent Android app identity.
- No direct INTERNET permission, accounts, advertising or added analytics.
- Other supported models retain upstream settings pages; Liberty Studio is designed and tested primarily for A3947.

## Installation

Open [GitHub Actions](https://github.com/amir-al/LibertyStudio/actions/workflows/liberty-studio-debug.yml), select a successful **master** build and download the ARM64 debug artifact. Extract the ZIP and install the APK. The [tested v0.2 development build](https://github.com/amir-al/LibertyStudio/actions/runs/46322286438) is available while its artifact is retained.

Debug APKs are not production releases. CI-generated debug certificates may differ across runs; an update may require uninstalling the previous debug APK, which removes its local app settings and pairing association. Force-stop other earbud controllers while testing. Firmware updates and HearID calibration are not provided. Changing hardware EQ can disable HearID.

## Development

- Android: Kotlin and Jetpack Compose.
- Transport: unchanged upstream Rust and UniFFI.
- [Build instructions](docs/build-android.md) and [project architecture and testing](LIBERTY_STUDIO.md).
- [Issue tracker](https://github.com/amir-al/LibertyStudio/issues).

The protected-path CI check compares against pinned upstream source and permits only explicitly reviewed presentation, branding, version and CI changes. Upstream tests remain enabled. Do not duplicate or rewrite the Bluetooth protocol.

## Roadmap

Refine the dedicated noise-control experience, EQ and gesture editor, visual hierarchy, artwork, accessibility and localization. Measure startup, frame time, RAM and background battery use. Each new screen must preserve existing hardware functionality and pass hardware validation. See the [performance contract](LIBERTY_STUDIO.md#performance-contract-v02-and-later).

## License and attribution

GPL-3.0. Liberty Studio is independently maintained and is not affiliated with Anker or Soundcore. All upstream copyright and license notices are preserved. Thanks to Oppzippy and all [OpenSCQ30 contributors](https://github.com/Oppzippy/OpenSCQ30/graphs/contributors). Upstream source and original documentation remain available at [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30/tree/c941bc465786e8ec8d66367efb263e3df62ed9d4).
