# أنيس · Anis

An Islamic companion app for Android: prayer times computed on the device, the adhan, the full Quran
with recitation and offline downloads, adhkar, the tasbih, the qibla compass and the Hijri calendar.
Arabic first, with an English translation of the interface.

- Package: `com.anis.app2`, versionCode 100 and up
- Build: `./gradlew :app:assembleDebug`, tests: `./gradlew :app:testDebugUnitTest`
- Audio sources and their terms: `docs/AUDIO-SOURCES.md`
- Everything the app credits: `docs/ATTRIBUTIONS.md`

## Development tooling: `skills/replica/`

This folder holds a vendored copy of the [replica-skill](https://github.com/Jakeschincariol/replica-skill)
pack by Jake Schincariol, MIT licensed, vendored on 20 December 2026 from commit
`77c9436fb3d18c3d58169efb8caf4fe906b0dc51`. It is a set of agent skills (markdown plus small
standard-library Python utilities) used while working on this repository.

It is **not part of the Android app**: nothing under `skills/` is compiled, packaged into the APK, or
picked up by the test source sets. The licence and the exact provenance are in
`skills/replica/LICENSE` and `skills/replica/ATTRIBUTION.md`.
