# Liberty Studio

**A focused, open-source Android controller for Soundcore Liberty 4 NC (A3947).**

Liberty Studio is a UI/UX-focused fork of [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30). It retains the upstream Rust Bluetooth engine, UniFFI bindings, Android services and hardware settings, while building a dedicated, modern Android experience.

## Status

**v0.1.0 — working development baseline.** The initial build passed automated Android/Rust tests, lint, ARM64 APK signature and permission checks, and was reported working on physical Liberty 4 NC earbuds. Full hardware feature coverage is not yet established. A substantial UI redesign is being developed separately.

## Features

- Live left, right and charging-case battery information when reported by the earbuds.
- Noise cancellation, transparency, normal mode, ANC intensity and wind suppression, as exposed by the device.
- Hardware EQ profiles, gesture configuration and advanced settings via the existing upstream interfaces.
- AMOLED dark background; independent Android app identity.
- No direct INTERNET permission, accounts, advertising or added analytics.
- Other supported models retain upstream settings pages; Liberty Studio is designed and tested primarily for A3947.

## Installation

Open [GitHub Actions](https://github.com/amir-al/LibertyStudio/actions/workflows/liberty-studio-debug.yml), select a successful **master** build and download the ARM64 debug artifact. Extract the ZIP and install the APK. The [original tested build](https://github.com/amir-al/LibertyStudio/actions/runs/46320099571) is available while its artifact is retained.

Debug APKs are not production releases. CI-generated debug certificates may differ across runs; an update may require uninstalling the previous debug APK, which removes its local app settings and pairing association. Force-stop other earbud controllers while testing. Firmware updates and HearID calibration are not provided. Changing hardware EQ can disable HearID.

## Development

- Android: Kotlin and Jetpack Compose.
- Transport: unchanged upstream Rust and UniFFI.
- [Build instructions](docs/build-android.md) and [project architecture and testing](LIBERTY_STUDIO.md).
- [Issue tracker](https://github.com/amir-al/LibertyStudio/issues).

The protected-path CI check compares against pinned upstream source and permits only explicitly reviewed presentation, branding, version and CI changes. Upstream tests remain enabled. Do not duplicate or rewrite the Bluetooth protocol.

## Roadmap

A new navigation structure, dedicated noise-control experience, graphical equalizer, gesture editor, accessibility, localization and measured performance. Each new screen must preserve the existing hardware functionality and pass hardware validation.

## License and attribution

GPL-3.0. Liberty Studio is independently maintained and is not affiliated with Anker or Soundcore. All upstream copyright and license notices are preserved. Thanks to Oppzippy and all [OpenSCQ30 contributors](https://github.com/Oppzippy/OpenSCQ30/graphs/contributors). Upstream source and original documentation remain available at [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30/tree/c941bc465786e8ec8d66367efb263e3df62ed9d4).
