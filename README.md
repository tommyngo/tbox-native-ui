# TBox Native UI

Independent Android customization research for Carlinkit TBox devices: root/recovery documentation, native launcher performance work, music controls, and a CarPlay-style Android interface.

**Initial public release: v1.0.0-rc.1 source preview.** The private device build passed local software checks and reboot/rollback tests. This repository is a curated source extraction, not a complete OEM launcher or a one-click firmware installer. A clean end-to-end public build has not yet been verified.

## Interface v1.0

- Dashboard 68:32 and app grid 5×2 retained from the existing resource theme.
- Cached glass icon fallback for apps missing from the theme; matching Recents icons.
- Native Google Maps free-driving launch without a destination; reuse existing Maps sessions.
- Event-driven Dashboard music controls, last-playing app preference and YouTube Music fallback.
- Native AutoKit Dock hide/restore policy inside SystemUI.
- Existing rounded Dock, dynamic Home icon, dark theme and 0.5× animations preserved on the test device.
- Native **104px Dock safe area retained**. Imagery beneath the Dock is outside v1.0 scope.

The original resource overlays and their artwork are not distributed. The Java icon renderer is included; existing glyphs, package names and app identities do not grant trademark rights.

## Screenshots

Actual screenshots from the maintained test-device build, not mockups. The original resource theme is not distributed with this source preview.

![Native 5×2 app grid and rounded Dock](docs/screenshots/app-grid.png)

![Glass icons for media and additional apps](docs/screenshots/glass-icons.png)

### Dashboard with native Maps driving view

![Dashboard driving-view preview with map location redacted](docs/screenshots/dashboard-driving-redacted.png)

Privacy-redacted, AI-edited reference derived from a real earlier Dashboard driving-view capture. The map geography and saved-place details are hidden. This is not an untouched, pixel-exact screenshot or the final glass-icon build; the two app-grid captures above show the later icon styling. The original capture stays private.

## Google Maps driving view

The native launcher patch requests Maps free-driving view on a fresh session, without starting a route. An already open Maps session is preserved rather than reset. This is native Maps behavior on the tested build, not a separate Google Assistant Driving Mode app. See [driving-view behavior and verification](docs/maps-driving.md).

## Run the project

Start with the [step-by-step setup and build guide](docs/quickstart.md). It includes cloning, device inspection, private prerequisites, the guarded icon build, rollback and Vehicle-mode handoff. The full UI remains a source preview, not a ready-to-install app.

## Start here

1. [Supported devices and current evidence](docs/supported-devices.md)
2. [Root, backup and recovery](docs/root-and-recovery.md)
3. [Vehicle mode handoff](docs/vehicle-mode.md)
4. [Source integration and signing](docs/build.md)
5. [Performance](docs/performance.md) and [audio roadmap](docs/audio.md)

`python3 tools/inspect/device.py` is read-only. No script in this repository roots, installs an APK, changes USB mode or changes audio settings automatically.

## Release status

| Check | Private test-device result |
|---|---|
| 27 installed package icons, Grid/Dock/Recents | Passed local review |
| Dashboard/full-screen Maps session reuse | Passed |
| Synthetic music callbacks and session selection | Passed; no actual audio playback |
| AutoKit waiting screen Dock hide/Android restore | Passed |
| Launcher reinstall rollback and maintenance reboot | Passed |
| Final vehicle cold reconnect | Pending |
| Actual iPhone CarPlay projection | Pending |
| Real music app and car speakers | Pending |

These results describe the maintained device build; they do not establish that this source preview reproduces that build on other firmware.

## Roadmap

- RC: reproducible local source build and firmware guards; parked vehicle acceptance.
- v1.0: release after real vehicle, iPhone projection and music/audio checks pass.
- Next: measure launch latency, memory and frame timing; investigate reversible audio profiles with baseline listening/measurement tests.
- Root installation guides only after firmware-specific recovery paths are documented and tested.

## License and attribution

Original project contributions are under Apache-2.0. Android APIs, OEM class names and compile-time integration signatures are used to describe compatibility. OEM firmware, decompiled application bodies, APKs, resource overlay packages, third-party tool binaries and signing keys are excluded. Users must obtain their own authorized inputs and compatible signing material. Dependencies keep their own licenses.

Not affiliated with Apple, Google or Carlinkit. This Android interface is not Apple's CarPlay implementation; AutoKit interoperability is a separate feature.
