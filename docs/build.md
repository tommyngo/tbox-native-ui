# Source integration preview

For executable commands and prerequisites, start with [How to run](quickstart.md). `tools/build_icons.py` has been tested against the private known base and reproduces the installed icon build byte-for-byte; full stock-to-UI build automation remains pending.

The public tree contains original native additions and narrow method wrappers, not a complete OEM application. No ready-to-install APK is distributed.

## Icon patch

`patches/launcher/icons/src/` contains the renderer and compile-time wrapper shells. These shells must NEVER replace entire OEM classes. `PatchIcons.java` merges only three methods into the supplied original DEX, retains original method bodies under new names and adds GlassIcons.

Provide Android SDK API 33 compile stubs and matching OEM compile-time signatures privately. TaskIconCache needs a matching Task type and its nested cache entry. Compile shells and renderer to a patch DEX, excluding compile-only stubs. The original build used ECJ Java 6 classfiles and DX; host merger requires Java 17 and dexlib2 in the `com.android.tools.smali.dexlib2` namespace (from JADX 1.5.7). Tools are not bundled.

Run the host merger with arguments: original classes2.dex, patch.dex, output.dex. Reject unfamiliar firmware rather than adapting by assumption. Repackage only classes2.dex, retain all other APK entries, align, and sign with an authorized matching certificate. Verify signer equality and changed-entry scope before any installation.

## Other native additions

- `music/MediaSessionControl.java`: integrate with existing OEM music lifecycle/control bindings; privileged media-session access is required.
- `maps/TaskViewManagerPatch.java`: method-level integration specimen. Retain the original class and all unrelated methods/fields.
- `systemui/CarplayDockPolicy.java` and `PatchDock.java`: build-specific integration into the existing Dock refresh method. SystemUI requires separate recovery and signing checks.

Do not compile these snippets as standalone replacement applications. Public build automation, integration stubs and clean-room reproduction are pending. In particular the icon base hash identifies a privately patched launcher, not stock firmware.

Preserve `MediaSessionControl.applyDashboardClearance(View)` as a no-op. Translating content by another 104px duplicates the native inset. Keep old external UI/runtime helpers disabled.
