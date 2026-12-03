# How to run this source preview

## What you can run today

The read-only device inspector and public-tree checker run directly after cloning. The icon patch builder runs with privately supplied tools, the exact pre-icons launcher and authorized matching signing material. It never installs or touches a device. There is no standalone app or complete public firmware build yet.

## 1. Clone and check

Install Git, Python 3, Java 17 and Android SDK platform-tools. Add `adb` to PATH. Obtain tools from their upstream distributions, outside this repository.

```sh
git clone https://github.com/tommyngo/tbox-native-ui.git
cd tbox-native-ui
python3 tools/check_public_tree.py
python3 tools/build_icons.py --help
```

## 2. Inspect your Box

Park the vehicle and stop navigation. Connect the Box to a computer using its existing OEM maintenance procedure; authorize debugging if prompted. Switching maintenance modes is firmware-specific. This repository does not supply a root exploit or a universal mode-switch tool.

```sh
adb devices -l
python3 tools/inspect/device.py
```

For multiple devices, use `python3 tools/inspect/device.py --serial YOUR_DEVICE_SERIAL`. The inspector reads model, Android version, root identity and Vehicle-mode property; it does not change settings. Keep raw serials and fingerprints out of public issues. An empty ADB list means stop and resolve connection/maintenance access before continuing.

## 3. Prepare private build inputs

Place inputs under ignored `local/`, never in a commit:

- `base.apk`: exact pre-icons native launcher, SHA-256 `7d66605b8f26cc43dc129933b51f804424c23506d8dafc27a2f70453c2c1744a`. It already contains Maps/music/layout changes. A stock APK is not interchangeable. This privately maintained input is not distributed, so most new users cannot complete this step yet.
- `android.jar`: Android SDK API 33 compile stubs.
- `ecj.jar`: Eclipse ECJ supporting both Java 6 target output and Java 17 host compilation; the tested tool was ECJ 3.38.0.
- `dx.jar`: Android DX providing `com.android.dx.command.Main`, compatible with Java 6 classfiles.
- `jadx-all.jar`: JADX 1.5.7 library containing dexlib2 under `com.android.tools.smali.dexlib2`.
- `apksigner.jar`: Android SDK APK signer.
- Authorized matching PKCS#8 signing key and X.509 certificate. A new random key will not update the OEM package. No keys are provided or downloaded by this project.

Compile-only Task signatures are supplied under `patches/launcher/icons/stubs`; the builder excludes them from the merged DEX. Wrapper shells never replace whole OEM classes.

## 4. Build the incremental icon patch

```sh
python3 tools/build_icons.py \
  --base local/base.apk \
  --android-jar local/android.jar \
  --ecj local/ecj.jar \
  --dx local/dx.jar \
  --dexlib local/jadx-all.jar \
  --apksigner local/apksigner.jar \
  --key local/signing.pk8 \
  --cert local/signing.x509.pem \
  --output build/launcher-glass.apk
```

Use `--java /path/to/java` if Java 17 is not the default. The builder rejects unknown base hashes, retains original method bodies, changes only classes2.dex, checks signer equality and writes a candidate without installing it. It refuses to overwrite an output. Missing inputs, compile errors or signer mismatch must be resolved before proceeding; do not bypass the guards.

The maintainer tested this command using private inputs. This does not establish a clean end-to-end build of the full UI from stock firmware. Read [integration details](build.md) for native music, Maps and SystemUI patches. Resource overlays and their artwork are not shipped.

## 5. Optional device install — supported target only

Only after an independent recovery path and an exact previous launcher APK are available, inspect candidate identity/signature and install the compatible launcher update with `adb install -r build/launcher-glass.apk`. Restart the launcher normally or reboot during maintenance. Do not uninstall or clear launcher data. To roll back, reinstall your exact saved previous launcher with `adb install -r local/previous-launcher.apk`.

This command is for the launcher only. SystemUI has a different staged procedure; see [recovery](root-and-recovery.md). Do not install the Java snippets as standalone apps or apply the launcher command to SystemUI.

## 6. Acceptance and Vehicle-mode handoff

Check Grid 5×2, Dashboard 68:32, all icon pages, Home/Recents, Maps driving startup and session preservation, AutoKit Dock hide/restore and actual music controls. Preserve the native 104px safe area.

On the tested firmware only, an authorized root maintenance shell restores production mode as follows:

```sh
adb shell 'setprop persist.sdcarplay.reverse.disable 0; sync; getprop persist.sdcarplay.reverse.disable'
```

Require readback `0`; loss of maintenance ADB may follow. Cold-unplug all Box cables for 30 seconds, reconnect only to the parked vehicle and verify detection, actual iPhone CarPlay and music through car speakers. See [Vehicle mode](vehicle-mode.md). Do not assume a software reboot proves car compatibility.
