# Changelog

All notable changes to this project are documented here. Versions follow [Semantic Versioning](https://semver.org/); the version lives in every packaging manifest (`plugin.json`, `.claude-plugin/plugin.json`, `.claude-plugin/marketplace.json`, `gemini-extension.json`), checked by `scripts/check-manifests.sh`.

## [1.3.1]

First tagged stable release.

### Changed

- **compose-audit**: the `NAV-NAVKEY-NOT-PARCELABLE` pattern is renamed `NAV-NAVKEY-NOT-SERIALIZABLE`. Nav3's `rememberNavBackStack` needs `@Serializable` NavKeys, not `@Parcelize`, so the old rule flagged correct code. The pattern now applies to any source set. Audit consumers that match on the old ID must update.

### Fixed

- **compose-audit**: the detection catalog now includes `CMP-NAV-COMMONMAIN`, matching the routing table.
- **compose-audit**: the canonical skills list now includes `compose-views-interop`.
- **compose-audit evals**: eval 37 now tests a NavKey that is missing `@Serializable`, and the resolved source discrepancies are documented in `evals/coverage.md`.

## [1.3.0]

### Added

- Official Gemini CLI extension (`gemini-extension.json`) and Codex plugin packaging.
- `scripts/check-manifests.sh` validates manifests (JSON objects, names, identical versions, descriptions, `contextFileName`) and the skills layout.
- Phase-aware performance guidance and `evals/` suites (with `coverage.md`) for all ten skills.

## [1.2.0]

### Added

- `compose-audit` skill: classifies findings by severity and routes them to the canonical skill.
- `compose-views-interop` skill.
- Compose Multiplatform guidance: `skills/_shared/cmp-platform.md` and a `## CMP Applicability` table in every skill.

## [1.1.0]

### Added

- Initial plugin with the Compose performance skills and multi-agent install docs and script.

[1.3.1]: https://github.com/santimattius/performance-compose-skills/releases/tag/v1.3.1
