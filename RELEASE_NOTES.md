# Liberty Studio historical release notes

This catalog preserves the exact source commit and CI build for each independently versioned APK, plus the first prototype. Every entry is a debug prerelease, not a production release. The archive job published the prototype but GitHub denied the next release creation (HTTP 403). The remaining notes are prepared for manual publication by an authorized maintainer. Never substitute a later build or move a historical tag.

[Releases](https://github.com/amir-al/LibertyStudio/releases) · [Archive workflow run](https://github.com/amir-al/LibertyStudio/actions/runs/46514970315) · [Project README](https://github.com/amir-al/LibertyStudio/blob/master/README.md)

- [prototype-2026-11-29](#prototype-2026-11-29)
- [v0.1.0](#v010)
- [v0.2.0-dev](#v020-dev)
- [v0.2.0](#v020)
- [v0.3.0-dev](#v030-dev)
- [v0.3.0-dev.2](#v030-dev2)
- [v0.3.0](#v030)
- [v0.3.1-dev](#v031-dev)
- [v0.3.2-dev](#v032-dev)
- [v0.3.3-dev](#v033-dev)
- [v0.4.0-dev](#v040-dev)
- [v0.5.0-dev](#v050-dev)

---

<a id="prototype-2026-11-29"></a>

# prototype-2026-11-29 — Original Liberty Studio prototype

## Original Liberty Studio prototype

First Liberty 4 NC-first native dashboard: battery, ANC, wind suppression, EQ preview and quick controls. Separate app identity, no direct Internet permission, original OpenSCQ30 pairing and settings retained. CI: all eight runs passed; owner reported the original dashboard working on physical earbuds. This archival tag is not an independent semantic app version: its APK still displays upstream 2.13.0. Superseded by v0.1.0.

### Provenance
- App version: `2.13.0` (version code 1029).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/0bd3e53729ab352caabb912c13422cf05b151bd9)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46320099571)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `0bd3e53729ab352caabb912c13422cf05b151bd9`  
**Original build:** [Actions run 46320099571](https://github.com/amir-al/LibertyStudio/actions/runs/46320099571)  
**Release classification:** prerelease (debug)

---

<a id="v010"></a>

# v0.1.0 — First independent baseline

## First independent baseline

Formal independent Liberty Studio version and documentation, preserving the original native dashboard and upstream settings. CI: successful APK, lint, test and Android test runs on this commit; one duplicate APK run was cancelled. The preceding dashboard was user-tested; exhaustive firmware and feature coverage remains open.

### Provenance
- App version: `0.1.0` (version code 1030).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/f69afa43e00e8d855b0210bbbeb8f2b2f5992c16)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46321711560)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `f69afa43e00e8d855b0210bbbeb8f2b2f5992c16`  
**Original build:** [Actions run 46321711560](https://github.com/amir-al/LibertyStudio/actions/runs/46321711560)  
**Release classification:** prerelease (debug)

---

<a id="v020-dev"></a>

# v0.2.0-dev — Four-tab development candidate

## Four-tab development candidate

Introduces Home, Sound, Controls and Device with dedicated light/dark palette, staged EQ, gesture selectors and original advanced settings access. Memoized UI lookups and 50 MB APK gate. All eight CI runs passed; owner reported a better experience on physical earbuds. Runtime efficiency was not benchmarked.

### Provenance
- App version: `0.2.0-dev` (version code 1031).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/167bbfca5e513a35c8cf1cf70682d54ac1d4d4ad)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46322286438)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `167bbfca5e513a35c8cf1cf70682d54ac1d4d4ad`  
**Original build:** [Actions run 46322286438](https://github.com/amir-al/LibertyStudio/actions/runs/46322286438)  
**Release classification:** prerelease (debug)

---

<a id="v020"></a>

# v0.2.0 — Four-tab baseline

## Four-tab baseline

Promotes the tested four-tab candidate, with version metadata and project documentation updated. Successful APK, lint, test and Android test runs; duplicate APK run cancelled. Physical feedback applies to the preceding development candidate. No production signing or measured performance guarantee.

### Provenance
- App version: `0.2.0` (version code 1032).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/949fd50db3a8504d355354c43e6ca43c4150bb3e)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46324518398)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `949fd50db3a8504d355354c43e6ca43c4150bb3e`  
**Original build:** [Actions run 46324518398](https://github.com/amir-al/LibertyStudio/actions/runs/46324518398)  
**Release classification:** prerelease (debug)

---

<a id="v030-dev"></a>

# v0.3.0-dev — Direct interaction experiment

## Direct interaction experiment

Adds compact battery and charging summary, capability-driven noise controls, direct graph-point EQ editing staged until Apply, and left/right gesture views. All eight CI runs passed. Later iterations replaced the direct graph interaction after visual and usability issues. Historical experiment, not recommended for current testing.

### Provenance
- App version: `0.3.0-dev` (version code 1033).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/fc603526ec27eda56c7166a41779fb765d6d5417)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46324806744)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `fc603526ec27eda56c7166a41779fb765d6d5417`  
**Original build:** [Actions run 46324806744](https://github.com/amir-al/LibertyStudio/actions/runs/46324806744)  
**Release classification:** prerelease (debug)

---

<a id="v030-dev2"></a>

# v0.3.0-dev.2 — Precision Studio candidate

## Precision Studio candidate

Shared amber/graphite and warm-light palettes, Liberty-first onboarding, schematic artwork and compact controls. APK ceiling raised to 100 MB. All eight CI runs passed. The subsequently promoted v0.3.0 interface received reports of severe UI glitches; automated success did not establish visual correctness.

### Provenance
- App version: `0.3.0-dev.2` (version code 1034).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/680d19e8c4321cf66577aeaa8852d384a85786e7)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46436365126)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `680d19e8c4321cf66577aeaa8852d384a85786e7`  
**Original build:** [Actions run 46436365126](https://github.com/amir-al/LibertyStudio/actions/runs/46436365126)  
**Release classification:** prerelease (debug)

---

<a id="v030"></a>

# v0.3.0 — Precision Studio baseline

## Precision Studio baseline

Promotes the Precision Studio development candidate with final milestone metadata. Successful APK, lint, test and Android test runs; duplicate APK run cancelled. Known issue: owner reported severe UI glitches, motivating the PairFree repair series. Retained for history and regression comparison, not recommended as the current preview.

### Provenance
- App version: `0.3.0` (version code 1035).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/1f931660a5c705584eeacce58b8f81016753f528)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46438247530)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `1f931660a5c705584eeacce58b8f81016753f528`  
**Original build:** [Actions run 46438247530](https://github.com/amir-al/LibertyStudio/actions/runs/46438247530)  
**Release classification:** prerelease (debug)

---

<a id="v031-dev"></a>

# v0.3.1-dev — PairFree presentation repair

## PairFree presentation repair

Direct adaptation of PairFree Studio panels, buttons, switches, segments and tabs. Replaces unstable graphical EQ interaction with staged native sliders. Adds UI smoke tests and repairs demo-device test navigation. All eight CI runs passed; targeted emulator coverage is not full physical validation.

### Provenance
- App version: `0.3.1-dev` (version code 1036).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/24942bfd3be9407f2ac77b1390b72f1fb4b9ab84)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46442335936)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `24942bfd3be9407f2ac77b1390b72f1fb4b9ab84`  
**Original build:** [Actions run 46442335936](https://github.com/amir-al/LibertyStudio/actions/runs/46442335936)  
**Release classification:** prerelease (debug)

---

<a id="v032-dev"></a>

# v0.3.2-dev — Consistent detail screens

## Consistent detail screens

Unifies legacy detail screens with Studio rows, panels, sliders, preset cards and dialogs; preserves original dispatch and copy actions. Extends UI smoke coverage to Android 11 and 15 and fixes intermediate slider compatibility/lint issues. All eight CI runs passed.

### Provenance
- App version: `0.3.2-dev` (version code 1037).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/68428701b736d8873e560fc8aa3e3d3516d6c7c8)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46453699133)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `68428701b736d8873e560fc8aa3e3d3516d6c7c8`  
**Original build:** [Actions run 46453699133](https://github.com/amir-al/LibertyStudio/actions/runs/46453699133)  
**Release classification:** prerelease (debug)

---

<a id="v033-dev"></a>

# v0.3.3-dev — Compact onboarding and presentation

## Compact onboarding and presentation

Reduces padding and duplicate navigation, aligns battery order, styles permission rationale, explains demo mode and improves diagnostics and empty states based on owner screenshots. APK and test workflows passed, but both lint runs failed. Historical prerelease with a known lint failure; fixed in v0.4.0-dev. Not recommended for installation.

### Provenance
- App version: `0.3.3-dev` (version code 1038).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/2f87fc9369343f28677f8ddbf800c641c2a773f4)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46484497936)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `2f87fc9369343f28677f8ddbf800c641c2a773f4`  
**Original build:** [Actions run 46484497936](https://github.com/amir-al/LibertyStudio/actions/runs/46484497936)  
**Release classification:** prerelease (debug)

---

<a id="v040-dev"></a>

# v0.4.0-dev — Consolidated A3947 navigation

## Consolidated A3947 navigation

Consolidates Home, Sound, Controls and Device; retains Advanced settings, direct discovery, per-tab scroll state, staged EQ, adaptive segments and exact graph labels. Corrects preceding lint error. All eight CI runs passed, including representative 1080 x 2340 API 30/35 UI tests. Owner's subsequent video informed v0.5.0-dev; visual issues remained.

### Provenance
- App version: `0.4.0-dev` (version code 1039).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/d915a5364260c4d1e64c11a8bcc321656c327828)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46487735469)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `d915a5364260c4d1e64c11a8bcc321656c327828`  
**Original build:** [Actions run 46487735469](https://github.com/amir-al/LibertyStudio/actions/runs/46487735469)  
**Release classification:** prerelease (debug)

---

<a id="v050-dev"></a>

# v0.5.0-dev — PairFree professional refinement

## PairFree professional refinement

Destination-owned toolbars, shared PairFree pickers/dialogs, contrast-safe primary buttons, compact real preset grid, staged EQ fine adjustment and reset, saved profiles, discovery retry, quick presets on Home, compact information and expandable legal notices. Family artwork is not model-exact; demo identity is conservative. Seven additional regression tests. All eight CI runs passed including scope guard and 1080 x 2340 API 30/35 UI smoke tests. Latest recommended development preview; physical v0.5 review and performance measurements still pending.

### Provenance
- App version: `0.5.0-dev` (version code 1040).
- [Exact source commit](https://github.com/amir-al/LibertyStudio/commit/241e0389a3d3d54a6b160eca804c872a5b626c45)
- [Verified APK workflow](https://github.com/amir-al/LibertyStudio/actions/runs/46496721699)

### Installation and limitations
- ARM64 Android debug APK, not a production-signed release. Debug signing keys can differ between CI runs; back up local profiles before uninstalling an incompatible previous build.
- Pair in Android Bluetooth settings first and close other earbud controllers while testing. A3947 is the focus; physical firmware coverage is not exhaustive. Changing hardware EQ may disable HearID; firmware updates and HearID calibration are not provided.
- The APK, SHA256SUMS, badging and permission report are preserved from the exact successful build run. GitHub source archives point to this release's source commit. Verify with `sha256sum -c SHA256SUMS`.
- GPL-3.0; based on [OpenSCQ30](https://github.com/Oppzippy/OpenSCQ30), with PairFree presentation adaptations beginning in v0.3.1-dev ([source](https://github.com/Omega-Destroyer/PairFree)). No affiliation with Soundcore/Anker.

**Tag target:** `241e0389a3d3d54a6b160eca804c872a5b626c45`  
**Original build:** [Actions run 46496721699](https://github.com/amir-al/LibertyStudio/actions/runs/46496721699)  
**Release classification:** prerelease (debug)
