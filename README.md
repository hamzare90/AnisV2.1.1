# أنيس · Anis

An Islamic companion app for Android: prayer times computed on the device, the adhan, the full Quran
with recitation and offline downloads, adhkar, the tasbih, the qibla compass and the Hijri calendar.
Arabic first, with an English translation of the interface.

- Package: `com.anis.app2`, versionCode 100 and up
- Build: `./gradlew :app:assembleDebug`, tests: `./gradlew :app:testDebugUnitTest`
- Audio sources and their terms: `docs/AUDIO-SOURCES.md`
- Everything the app credits: `docs/ATTRIBUTIONS.md`

## Development tooling under `skills/`

`skills/` holds vendored copies of agent-skill packs, used while working on this repository. They are
reference material for how the app is written: markdown skills, templates and small standard-library
Python utilities. **None of it is part of the Android app.** Nothing under `skills/` is in a Gradle
source set, in the test source sets, or in the APK, and no file there is executed by the build or by CI.

Each folder keeps its upstream structure, carries the upstream licence verbatim, and has an
`ATTRIBUTION.md` naming the source, the copyright line, the licence, the date it was vendored and the
commit it was taken from. The upstream `README.md` is kept as `UPSTREAM-README.md` so it cannot be
mistaken for this repository's own.

| Folder | Source | Licence | Skills |
| --- | --- | --- | --- |
| `skills/replica/` | [Jakeschincariol/replica-skill](https://github.com/Jakeschincariol/replica-skill) | MIT | 11 |
| `skills/kotlin-android/` | [almasumdev/awesome-kotlin-android-agent-skills](https://github.com/almasumdev/awesome-kotlin-android-agent-skills) | MIT (code) and CC BY 4.0 (docs) | 20 |
| `skills/mobile-umbrella/` | [almasumdev/awesome-mobile-agent-skills](https://github.com/almasumdev/awesome-mobile-agent-skills) | MIT (code) and CC BY 4.0 (docs) | 20 |
| `skills/android-community/` | [lennonpetrick/android-agent-skills](https://github.com/lennonpetrick/android-agent-skills) | MIT | 3 |
| `skills/agent-skills-android/` | [GuillemRoca/agent-skills-android](https://github.com/GuillemRoca/agent-skills-android) | MIT | 30 |
| `skills/performance-compose/` | [santimattius/performance-compose-skills](https://github.com/santimattius/performance-compose-skills) | Apache 2.0 | 10 |
| `skills/android-senior/` | [KarshC/android-senior-agent](https://github.com/KarshC/android-senior-agent) | MIT | 3 |
| `skills/awesome-android-agent-skills/` | [new-silvermoon/awesome-android-agent-skills](https://github.com/new-silvermoon/awesome-android-agent-skills) | Apache 2.0 | 17 |
| `skills/android-review/` | [liuyi0808/android-review](https://github.com/liuyi0808/android-review) | MIT | 6 |
| `skills/android-agent-engineering/` | [siifii/android-agent-engineering](https://github.com/siifii/android-agent-engineering) | MIT | 24 |
| `skills/mobile-design/` | [RubenGlez/mobile-design](https://github.com/RubenGlez/mobile-design) | MIT | 1 |
| `skills/imagegen/` | [leonxlnx/imagegen-skills](https://github.com/leonxlnx/imagegen-skills) | MIT | 4 (unused, needs an external service) |
| `skills/ui-ux-pro-max/` | [yuusakuri/agent-skills](https://github.com/yuusakuri/agent-skills) (one skill of 101) | MIT | 1 |

Every entry was read at its own LICENSE before it was copied: MIT, Apache 2.0 and CC BY 4.0 all allow
redistribution with the notice kept, which is what the `LICENSE` and `ATTRIBUTION.md` files do.
