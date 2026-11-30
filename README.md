# Liberty Studio

**A focused, open-source Android controller for Soundcore Liberty 4 NC (A3947).**

[Releases](https://github.com/amir-al/LibertyStudio/releases) · [Builds](https://github.com/amir-al/LibertyStudio/actions/workflows/liberty-studio-debug.yml) · [Issues](https://github.com/amir-al/LibertyStudio/issues) · [Architecture and testing](LIBERTY_STUDIO.md)

Liberty Studio is a UI/UX-focused fork of [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with selected presentation components adapted from [PairFree](https://github.com/Omega-Destroyer/PairFree). It retains OpenSCQ30's Rust Bluetooth engine, UniFFI bindings, Android services and hardware settings.

## Project status

| Track | Version | Status |
| --- | --- | --- |
| Recommended development preview | **0.5.0-dev** | All eight CI runs passed; API 30/35 targeted UI tests passed at 1080 × 2340. Physical-device review pending. [Build](https://github.com/amir-al/LibertyStudio/actions/runs/46496721699) · [PR #4](https://github.com/amir-al/LibertyStudio/pull/4) |
| Master application baseline | 0.3.0 | Automated checks passed; known visual glitches reported. Retained until physical review of the repair series. |
| Earlier user-tested baseline | 0.2.0-dev | Positive physical-earbud feedback; useful for regression comparison. [Build](https://github.com/amir-al/LibertyStudio/actions/runs/46322286438) |

**All distributed APKs are development/debug builds, not production-signed stable releases.** A passing CI build is not evidence that every physical earbud feature works, that UI defects are gone, or that performance has improved.

## Installation

1. Open [GitHub Releases](https://github.com/amir-al/LibertyStudio/releases) and choose the desired version. The prototype is published; the remaining historical releases are prepared but publication was stopped by GitHub's integration permission error. Until they are published, use the matching CI build links below and the [complete prepared release notes](https://github.com/amir-al/LibertyStudio/blob/release-management/historical-archive/RELEASE_NOTES.md).
2. Download `liberty-studio-arm64-debug.apk` and its `SHA256SUMS`; verify the checksum using `sha256sum -c SHA256SUMS` from the directory containing both files. Actions artifacts are ZIP files containing the same APK and verification reports.
3. Install on a compatible ARM64 Android phone. Pair Liberty 4 NC in Android Bluetooth settings, then add it in Liberty Studio. Force-stop other earbud controllers during testing.

Debug certificates may differ across CI runs. If Android refuses an update, back up/export any available local profiles before uninstalling; uninstalling removes local application settings. Liberty Studio has a separate app identity and can coexist with OpenSCQ30 or official Soundcore. Changing hardware EQ can disable HearID. Firmware updates and HearID calibration are not provided.

## Features and current direction

- Native Jetpack Compose interface: Home, Sound, Controls and Device.
- Reported battery and charging state, noise cancellation, transparency, normal mode, ANC intensity and wind suppression when exposed by the device.
- Hardware EQ preset selection, staged custom adjustment and saved profiles; v0.5.0-dev adds the compact preset grid and fine adjustment controls.
- Left/right gesture configuration, LDAC setting when supported, volume protection, quick presets and notification settings.
- PairFree-derived shared presentation primitives, amber/graphite and warm-light palettes; family-level artwork in the development branch is illustrative, not model-exact.
- No direct INTERNET permission, accounts, advertising, added analytics or added runtime dependencies.
- Existing advanced categories and other supported models remain available.

## Release history and exact source provenance

The archive records each distinct Liberty Studio app version, plus the original prototype. Historical tags must point to the exact source of the corresponding APK; do not relabel an earlier binary with a later version number. Older versions are for regression comparison and are not recommended over the latest preview.

| Version | Code | Main change / validation | Exact source | APK build |
| --- | ---: | --- | --- | --- |
| Prototype (APK 2.13.0) | 1029 | Initial native dashboard; original owner-tested baseline | [0bd3e53](https://github.com/amir-al/LibertyStudio/commit/0bd3e53729ab352caabb912c13422cf05b151bd9) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46320099571) |
| 0.1.0 | 1030 | Independent app version and documentation; successful CI | [f69afa4](https://github.com/amir-al/LibertyStudio/commit/f69afa43e00e8d855b0210bbbeb8f2b2f5992c16) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46321711560) |
| 0.2.0-dev | 1031 | Four tabs, staged EQ; all eight runs passed, owner-tested | [167bbfc](https://github.com/amir-al/LibertyStudio/commit/167bbfca5e513a35c8cf1cf70682d54ac1d4d4ad) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46322286438) |
| 0.2.0 | 1032 | Four-tab milestone promotion; successful CI | [949fd50](https://github.com/amir-al/LibertyStudio/commit/949fd50db3a8504d355354c43e6ca43c4150bb3e) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46324518398) |
| 0.3.0-dev | 1033 | Direct graph EQ experiment, improved noise/gesture controls; all eight passed | [fc60352](https://github.com/amir-al/LibertyStudio/commit/fc603526ec27eda56c7166a41779fb765d6d5417) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46324806744) |
| 0.3.0-dev.2 | 1034 | Precision Studio theme and onboarding; all eight passed | [680d19e](https://github.com/amir-al/LibertyStudio/commit/680d19e8c4321cf66577aeaa8852d384a85786e7) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46436365126) |
| 0.3.0 | 1035 | Precision Studio master baseline; successful CI, known UI glitches | [1f93166](https://github.com/amir-al/LibertyStudio/commit/1f931660a5c705584eeacce58b8f81016753f528) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46438247530) |
| 0.3.1-dev | 1036 | PairFree UI repair, staged sliders, targeted emulator tests; all eight passed | [24942bf](https://github.com/amir-al/LibertyStudio/commit/24942bfd3be9407f2ac77b1390b72f1fb4b9ab84) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46442335936) |
| 0.3.2-dev | 1037 | Consistent detail screens, API 30/35 smoke coverage; all eight passed | [6842870](https://github.com/amir-al/LibertyStudio/commit/68428701b736d8873e560fc8aa3e3d3516d6c7c8) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46453699133) |
| 0.3.3-dev | 1038 | Compact onboarding; successful APK/tests, **lint failed** | [2f87fc9](https://github.com/amir-al/LibertyStudio/commit/2f87fc9369343f28677f8ddbf800c641c2a773f4) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46484497936) |
| 0.4.0-dev | 1039 | Consolidated tabs, adaptive layouts, preceding lint fix; all eight passed | [d915a53](https://github.com/amir-al/LibertyStudio/commit/d915a5364260c4d1e64c11a8bcc321656c327828) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46487735469) |
| **0.5.0-dev** | 1040 | Shared dialogs, navigation, EQ/profile workflow, contrast, discovery; all eight passed | [241e038](https://github.com/amir-al/LibertyStudio/commit/241e0389a3d3d54a6b160eca804c872a5b626c45) | [CI](https://github.com/amir-al/LibertyStudio/actions/runs/46496721699) |

For the full development-branch changelog and technical decisions, see [LIBERTY_STUDIO.md at the v0.5.0-dev source commit](https://github.com/amir-al/LibertyStudio/blob/241e0389a3d3d54a6b160eca804c872a5b626c45/LIBERTY_STUDIO.md).

## Development and release policy

- **Master:** reviewed application baseline; promote only after automated validation and physical/visual review of major redesigns.
- **Development PRs:** preserve original hardware settings and callbacks; use exact source commits and CI artifacts.
- **Releases:** archive each distinct version with source, changelog, known issues, debug APK and original checksum/verification reports. Use prerelease status until production signing and hardware validation are established.
- **Protected infrastructure:** Rust, UniFFI, Bluetooth transport, Android services, ViewModels, connection lifecycle, persistence, SDK/NDK and runtime dependencies remain upstream. The scope guard compares against pinned upstream and permits only explicitly reviewed paths and frozen app-identity exceptions.
- **Build:** see [upstream Android build instructions](docs/build-android.md). The ARM64 APK budget is 100 MB for current development; upstream tests remain enabled. Do not equate APK size with runtime memory consumption.

## Roadmap

Physical review of v0.5.0-dev on Liberty 4 NC, including noise modes, EQ/profile persistence, touch actions, LDAC, missing earbud states and reconnection. Then improve remaining artwork, accessibility and localization, and benchmark startup, frame time, memory and background battery use. Production signing/reproducibility remains a future milestone.

## License and attribution

GPL-3.0; independently maintained, not affiliated with Anker or Soundcore. Upstream copyright and license notices are preserved.

- [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30/tree/c941bc465786e8ec8d66367efb263e3df62ed9d4): pinned infrastructure and original UI; thanks to Oppzippy and all contributors.
- [PairFree](https://github.com/Omega-Destroyer/PairFree/tree/e420b72761da69b70a085c4ed8d646415606e825): GPL-3.0-or-later presentation adaptations and family artwork in the repair series; thanks to Omega-Destroyer and contributors. No PairFree Bluetooth protocol or connection infrastructure imported.
