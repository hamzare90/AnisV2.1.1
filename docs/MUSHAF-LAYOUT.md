# The mushaf page layout

The page reader draws the Quran as a page: a cream ground on a dark surround, justified lines filling
the width, an ornate vector medallion around each ayah number, and page turning by swipe or by tapping
the edge. The page number, juz and hizb are shown, and bookmarks and the resume position are stored
against the ayah, so they survive a change of page size or font scale.

## Where the layout comes from

Our own text, our own lines. The app already ships the complete Uthmani text (1.4 MB asset) and Amiri
Quran, so the page is laid out from that: each page holds the ayahs of a standard 604-page division, and
the lines inside a page are set by the app, filling the width.

**It is not a facsimile of the Madinah print.** The line breaks are ours, not the printed page's, and
that is stated plainly wherever the reader is described. A true facsimile needs the printed line
positions, and every dataset that carries them either forbids what we need or asks for something the
app will not do:

- **Quran.com / Quran Foundation API** exposes page and line per word, but its Developer Terms
  (20 November 2026) forbid including their content or raw API data in a repository, package or
  downloadable data file, and require their Content Sync APIs with a re-sync at least every 7 days.
- **Zad Almuslim's mushaf-lines.json** is line-accurate and CC BY-NC 4.0, and it was vendored for one
  commit. It was then removed: its licence requires crediting a named author, and this app does not put
  personal names in its interface or its credits. The rule is recorded here so the decision is not
  reopened by accident.
- **zonetecde/mushaf-layout** and **MohamadHajjRabee/quran-qcf4** carry no licence file, so nothing was
  copied from them.
- **mushafdatabase/MushafDatabase-Ligature-Based-SVG** is permissively licensed, but its pages are SVG
  documents rather than text, which would cost text selection, search and per-ayah bookmarks.

## Tajweed

The red colouring in a tajweed mushaf is a separate layer over the base page. The model keeps a place for
it. The QCF V4 tajweed font belongs to the King Fahd Complex and carries its own terms, and no open
per-word tajweed dataset has been verified yet, so the toggle is not promised until one is.
