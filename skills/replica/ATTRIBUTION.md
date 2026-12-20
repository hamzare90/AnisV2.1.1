# Attribution

This folder is a vendored copy of the **replica-skill** pack.

- Source: https://github.com/Jakeschincariol/replica-skill
- Copyright (c) 2026 Jake Schincariol
- Licence: MIT (the full text is in `LICENSE` in this folder, copied verbatim)
- Vendored on: 20 December 2026
- Upstream commit: `77c9436fb3d18c3d58169efb8caf4fe906b0dc51`

What was copied: the eleven `replica-*` skill folders with their templates and standard-library Python
utilities, the upstream `README.md` (kept as `UPSTREAM-README.md` so it cannot be mistaken for this
repository's own), the upstream `tests/`, and the `.claude-plugin` metadata. Nothing was edited.

This is development tooling for agents working on this repository. It is not part of the Android app:
nothing under `skills/` is compiled, packaged into the APK, or run by Gradle or CI.

MIT requires the copyright notice and permission notice to travel with copies of the software, which is
why `LICENSE` sits here next to the copy rather than only at the repository root.
