# Root, backup and recovery

This project does not supply an exploit or a universal root installer. The test Box already provided root ADB (`adb shell id`). Root installation remains firmware-specific and unimplemented in this repository.

Before modifying anything, record device/firmware identity, installed APK paths and hashes, signer identities and enabled overlays. Keep exact original APKs and private data backups outside Git. Establish independent recovery access across a reboot.

Launcher: use a compatible same-signer ordinary /data/app update only. Tested rollback reinstalls the exact previous APK with `adb install -r`, then restarts the launcher. Do not uninstall or clear launcher data.

SystemUI: persistent-package updates on the test build require `adb install --staged --enable-rollback`, verification that the staging session is ready, then a maintenance reboot. Recovery uses the exact stock same-signer APK through the same staged path. Do not uninstall SystemUI or clear its data. Do not apply this procedure without matching firmware and independently tested recovery.

Never modify system partitions, framework, AutoKit signing identity or USB gadget descriptors to reproduce these UI changes. No signing keys are supplied; a different certificate cannot ordinarily update an existing package.
