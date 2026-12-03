# Vehicle mode: mandatory handoff

Only test while parked, with navigation stopped.

On the tested OEM firmware:

- `persist.sdcarplay.reverse.disable=1`: maintenance ADB mode; OEM reverse startup bypasses vehicle projection.
- `persist.sdcarplay.reverse.disable=0`: Vehicle mode required for car use.

Leaving maintenance mode enabled previously caused the powered Box to be undetected by the car. Vehicle detection returned after restoring 0.

For an authorized production handoff on this exact firmware, restore 0, sync and verify readback before disconnecting. USB ADB may disappear; do not blindly restore 1. Do not change startup scripts or gadget descriptors.

Cold-unplug all Box cables for 30 seconds, then connect only to the previously working car data/CarPlay USB port and wait up to 90 seconds. Confirm detection, touch, actual iPhone CarPlay Dock hiding/restoration, and real Dashboard music controls through car speakers.

A maintenance reboot or unchanged USB configuration is not evidence of successful vehicle detection. The final RC physical acceptance remains pending.
