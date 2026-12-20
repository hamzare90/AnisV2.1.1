# Fonts

Three families, all SIL Open Font License 1.1, all vendored in `app/src/main/res/font/`. Nothing is
fetched at runtime: the app renders correctly with no network.

| File | Family | Cut | Used for |
| --- | --- | --- | --- |
| `cairo.ttf` | Cairo | variable, weights 300–700 | the interface: every heading, label, body line and number |
| `amiri_quran.ttf` | Amiri Quran | regular | the mushaf text in the reader and any Quranic ayah shown elsewhere |
| `amiri_regular.ttf`, `amiri_bold.ttf` | Amiri | regular and bold | hadith, long Arabic quotations, and the adhkar text |

Why the two Amiri cuts: Amiri Quran carries the Quranic annotation marks and wider, more open spacing,
which is right for the mushaf and too loose for small text. Amiri is the same design without those
marks, so hadith and adhkar stay compact at 18–19sp. If the split looks wrong at small sizes anywhere,
the fix is one line in `ui/theme/Type.kt`, not a new font.

Cairo ships as a single variable file, so the five weights the theme uses (300, 400, 500, 600, 700) come
from one 585 KB resource instead of five files. Amiri has no variable cut upstream, so regular and bold
are the two files the app actually needs.

The typography scale lives in `ui/theme/Type.kt` (`AnisType`), and no screen names a font family by
hand: screens read `MaterialTheme.typography` or `AnisType`. Arabic line height is 1.55 and Latin 1.35,
with the mushaf at 2.0.

## Licences

The OFL texts travel with the copy, in two places:

- `app/src/main/assets/licenses/` — shipped inside the APK, so the licence is on the device that has the
  font.
- `docs/fonts/` — the same three files in the repository, so the licence is readable without building.

- `cairo-OFL.txt`: Copyright 2009 The Cairo Project Authors (https://github.com/Gue3bara/Cairo)
- `amiri-OFL.txt`: Copyright 2010-2024 The Amiri Project Authors (https://github.com/alif-type/amiri)
- `amiriquran-OFL.txt`: Copyright 2010-2024 The Amiri Project Authors (https://github.com/alif-type/amiri)

The Settings screen credits the fonts alongside the adhan recording, the Quran text and mp3quran.
