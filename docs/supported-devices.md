# Supported devices and evidence

Test target: owner-identified Carlinkit TBox Plus, Android 13 / SDK 33; reported product S10A, model DSB_0230. Marketing name alone is insufficient for compatibility.

The icon merger is tailored to classes2.dex and exact method signatures on this firmware. The tested pre-icon launcher SHA-256 was:
`7d66605b8f26cc43dc129933b51f804424c23506d8dafc27a2f70453c2c1744a`.

It already contained private native Maps/music/layout changes. Those changes must be ported before this incremental icon patch can reproduce the device build. Original theme overlays are required for the same appearance and are not included.

No other firmware is supported yet. Record build fingerprint and APK hashes privately before porting; do not publish serial numbers or personal app data.
