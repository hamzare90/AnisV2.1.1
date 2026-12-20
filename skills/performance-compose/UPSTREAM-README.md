# Compose Performance Skills

Agent skills for writing, reviewing, and auditing **Jetpack Compose** and **Compose Multiplatform** code. They help your coding agent identify where work happens—**Composition → Layout → Drawing**—and choose fixes that target the right phase.

[Quick start](#quick-start) · [Skill catalog](#skill-catalog) · [Installation guide](docs/INSTALL.md) · [Changelog](CHANGELOG.md)

## Quick start

**1. Install the skills in your project.** Run this from your project directory. Replace `cursor` with the agent you use: `claude-code`, `cursor`, `gemini-cli`, `antigravity`, `opencode`, or `codex`.

```bash
npx skills add santimattius/performance-compose-skills --skill '*' -a cursor -y
```

**2. Give your agent a focused task.** For an existing project, start with [`compose-audit`](skills/compose-audit/SKILL.md):

> Audit the product list screen for unnecessary recomposition and layout work. Cite the relevant code, rank each finding by severity, and suggest the smallest fix. Don't edit files yet.

The audit classifies findings as `critical`, `warning`, or `suggestion` and points each one to the skill that explains the fix. If you already know the problem, go straight to the relevant skill below.

### Other installation options

| If you want to… | Use… |
| --- | --- |
| Install from Claude Code | [Plugin marketplace](docs/INSTALL.md#claude-code-plugin-marketplace) |
| Install from Gemini CLI | [Native extension](docs/INSTALL.md#gemini-cli) |
| Install from Codex | [Plugin marketplace](docs/INSTALL.md#codex) |
| Install only the audit skill | [Audit-only setup](docs/INSTALL.md#audit-skill-only) |
| Install for multiple agents or at global scope | [Multi-agent installation guide](docs/INSTALL.md#recommended-install-all-agents-at-once) |

## Skill catalog

| Skill | Reach for it when you need to… | Platform scope |
| --- | --- | --- |
| [Audit](skills/compose-audit/SKILL.md) | Find and prioritize performance and correctness issues across a project | Android + CMP |
| [Composition core](skills/compose-composition-core/SKILL.md) | Diagnose recomposition, state reads, stability, or lazy item identity | Android + CMP |
| [Modifier system](skills/compose-modifier-system/SKILL.md) | Write custom modifiers or move work into layout or drawing | Android + CMP |
| [Effects](skills/compose-effects/SKILL.md) | Choose effect keys, collect flows, or manage resource lifetimes | Android + CMP¹ |
| [Animations](skills/compose-animations/SKILL.md) | Choose animation APIs and avoid unnecessary work on each frame | Android + CMP |
| [Architecture](skills/compose-architecture/SKILL.md) | Structure screens, state, events, and ViewModel ownership | Android + CMP¹ |
| [Navigation 3](skills/compose-navigation-nav3/SKILL.md) | Model navigation keys, restore a back stack, or migrate from Navigation 2 | Android + CMP¹ |
| [Views interop](skills/compose-views-interop/SKILL.md) | Mix Views and Compose without lifecycle or performance regressions | Android only |
| [Previews and tooling](skills/compose-previews-tooling/SKILL.md) | Build useful previews or measure performance with platform tooling | Android + CMP¹ |
| [Quality](skills/compose-quality/SKILL.md) | Improve accessibility semantics and test UI behavior | Android + CMP¹ |

¹ Some APIs are version-gated or platform-specific. Check the skill's **CMP Applicability** table before using an API in `commonMain`.

## Working in a multiplatform project?

Use the [shared CMP reference](skills/_shared/cmp-platform.md) for source-set boundaries, version requirements, and platform alternatives. Generic skill installers do not automatically copy `_shared/`; follow the [shared resources setup](docs/INSTALL.md#shared-resources) if your agent needs those references locally.

## Contributing

Use [AGENTS.md](AGENTS.md) to find the right skill and its trigger. Skills follow the [Agent Skills specification](https://agentskills.io). When updating Compose API guidance, update the corresponding eval if it covers the changed behavior and record the validation date in the skill's Validation footer.

Maintained by Santiago Mattiauda · [Apache-2.0](LICENSE)
