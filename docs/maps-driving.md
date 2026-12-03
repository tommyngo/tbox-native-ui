# Native Maps driving view

The launcher method patch is in `patches/launcher/maps/TaskViewManagerPatch.java`.

On a fresh Maps session it sends ACTION_VIEW with `google.navigation:/?free=1&mode=d`, targeted to the installed Maps launch component. It supplies no destination. This behavior was exercised on the maintained Android 13 Box; the URI is build-dependent and should not be assumed to work on every Maps release.

If a Maps task or navigation service already exists, the launcher reuses that session with NEW_TASK and SINGLE_TOP. It does not force a running journey or a manually selected map view to restart. On lookup errors it conservatively preserves the existing session.

Driving view and Satellite are separate: the private device had Maps native Start maps in satellite view preference enabled. The source patch does not write Maps private data or guarantee every layer choice persists across all versions.

To verify while parked with navigation stopped, first check a fresh Maps launch enters a location-centered driving view without a route, then switch Dashboard → full Maps → Dashboard and confirm the session and chosen layer remain. Existing-session preservation means opening Dashboard alone may not convert an already open browsing session to driving view.

The source preview is not an installer. The Box was not visible over ADB during the screenshot update; no live device change or new driving-view test was performed in that update. Vehicle mode remains the last verified handoff state.
