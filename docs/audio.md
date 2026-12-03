# Audio and music roadmap

Implemented: native Dashboard transport routing, last-playing app selection and YouTube Music fallback. Play/Pause, Next/Previous and switching session targets passed temporary synthetic MediaSession callback tests. No audio was produced in those tests.

Not yet validated: actual player playback and car speakers. No EQ, DSP, gain, mixer, sample-rate or firmware audio tuning is included or claimed.

Next: establish a real player/car baseline while parked; validate track controls and audio focus through reconnect and calls; then explore optional reversible EQ profiles with conservative levels and measurements. Preserve stock settings and a documented restore operation before each experiment. Avoid simultaneous competing audio processors.
