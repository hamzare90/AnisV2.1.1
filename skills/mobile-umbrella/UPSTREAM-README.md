# Awesome Mobile Agent Skills

[![Agent Skills](https://img.shields.io/badge/Agent-Skills-blue?style=flat&logo=github)](https://agentskills.io)
[![Mobile](https://img.shields.io/badge/Mobile-iOS%20%7C%20Android-black?style=flat)](https://developer.apple.com/ios/)
[![Cross-Platform](https://img.shields.io/badge/Cross--Platform-Flutter%20%7C%20RN%20%7C%20KMP-purple?style=flat)](https://flutter.dev)
[![License: MIT](https://img.shields.io/badge/Code-MIT-green?style=flat)](LICENSE-CODE)
[![License: CC BY 4.0](https://img.shields.io/badge/Docs-CC%20BY%204.0-lightgrey?style=flat)](LICENSE-DOCS)

A collection of **20 framework-agnostic agent skills** that give AI coding assistants (GitHub Copilot, Claude, Gemini, Cursor, etc.) expert-level knowledge of modern mobile development across Android, iOS, Flutter, React Native, and Kotlin Multiplatform.

This is the **umbrella pack**. It focuses on concerns every mobile app shares regardless of stack: planning, architecture decisions, app lifecycle, offline, testing, release, and operations. For framework-specific guidance (widgets, UIKit, Jetpack Compose, native APIs), use the matching sibling repository.

Drop the `.github/skills/` folder into your project and your agent automatically follows mobile best practices and ships code that passes review.

> Learn more about the Agent Skills standard at [agentskills.io](https://agentskills.io).

---

## Why use this

- **Stack-neutral** -- guidance that holds whether the app is Swift, Kotlin, Dart, or TypeScript.
- **Decision-oriented** -- ADRs, tradeoff tables, and rollout gates rather than framework tutorials.
- **Cross-platform parallels** -- code snippets show the same idea in Kotlin, Swift, Dart, and TypeScript side-by-side.
- **Actionable checklists** -- every skill ends with a verification checklist the agent can self-audit against.

---

## How it works

The `Agent.md` file is the foundation. Every AI agent reads it first to understand cross-cutting mobile conventions. Individual skills layer on top for specific tasks.

```text
       ┌───────────────────────────────────────────┐
       │                  Agent.md                 │
       │     (read by all AI agents implicitly)    │
       └─────────────────────┬─────────────────────┘
                             │
     ┌──────────┬────────────┼────────────┬──────────┐
     ▼          ▼            ▼            ▼          ▼
┌─────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐ ┌──────────┐
│Planning │ │Lifecycle │ │ Offline  │ │Quality │ │Release + │
├─────────┤ ├──────────┤ ├──────────┤ ├────────┤ │Operations│
│scoping  │ │fg/bg     │ │caching   │ │testing │ ├──────────┤
│stack    │ │deeplinks │ │sync      │ │qa      │ │stores    │
│ADRs     │ │push      │ │conflict  │ │        │ │rollouts  │
│         │ │          │ │          │ │        │ │ci/crash  │
└─────────┘ └──────────┘ └──────────┘ └────────┘ └──────────┘
```

---

## Sibling Repositories

This umbrella pack complements the framework-specific skill collections. Install alongside whichever stack you use.

| Repository | Scope |
|------------|-------|
| [awesome-flutter-agent-skills](https://github.com/awesome-agent-skills/awesome-flutter-agent-skills) | Flutter, Dart, Riverpod, go_router |
| [awesome-ios-agent-skills](https://github.com/awesome-agent-skills/awesome-ios-agent-skills) | Swift, SwiftUI, UIKit, Combine |
| [awesome-react-native-agent-skills](https://github.com/awesome-agent-skills/awesome-react-native-agent-skills) | React Native, Expo, TypeScript |
| [awesome-kotlin-android-agent-skills](https://github.com/awesome-agent-skills/awesome-kotlin-android-agent-skills) | Kotlin, Jetpack Compose, Hilt |
| [awesome-java-android-agent-skills](https://github.com/awesome-agent-skills/awesome-java-android-agent-skills) | Java, legacy Android, AndroidX |
| [awesome-kotlin-multiplatform-agent-skills](https://github.com/awesome-agent-skills/awesome-kotlin-multiplatform-agent-skills) | KMP, Compose Multiplatform, shared logic |

---

## Available Skills

All skills live in `.github/skills/<category>/<skill-name>/SKILL.md`.

### Planning

| Skill | What it covers |
|-------|----------------|
| [Mobile Project Planning](.github/skills/planning/mobile-project-planning/SKILL.md) | Scoping, MVP cuts, platform prioritization, milestone planning |
| [Mobile Tech Stack Selection](.github/skills/planning/mobile-tech-stack-selection/SKILL.md) | Native vs Flutter vs React Native vs KMP, decision framework |
| [Mobile Architecture Decisions](.github/skills/planning/mobile-architecture-decisions/SKILL.md) | ADRs for mobile teams, common architectural decisions |

### Fundamentals

| Skill | What it covers |
|-------|----------------|
| [Mobile UI Patterns](.github/skills/fundamentals/mobile-ui-patterns/SKILL.md) | Lists, detail, tab, sheet, master-detail across platforms |
| [Mobile Navigation Patterns](.github/skills/fundamentals/mobile-navigation-patterns/SKILL.md) | Stack, tab, modal, drawer; platform conventions |
| [Mobile State Management Patterns](.github/skills/fundamentals/mobile-state-management-patterns/SKILL.md) | MVVM, MVI, Redux-style, comparison across stacks |

### Lifecycle

| Skill | What it covers |
|-------|----------------|
| [App Lifecycle](.github/skills/lifecycle/app-lifecycle/SKILL.md) | Foreground, background, killed, state restoration, process death |
| [Deep Links & Universal Links](.github/skills/lifecycle/deep-links-universal-links/SKILL.md) | App Links, Universal Links, custom schemes, attribution |
| [Push Notifications Overview](.github/skills/lifecycle/push-notifications-overview/SKILL.md) | FCM, APNs, payload patterns, notification vs data |

### Offline

| Skill | What it covers |
|-------|----------------|
| [Offline-First Strategy](.github/skills/offline/offline-first-strategy/SKILL.md) | Caching tiers, sync boundaries, authoritative sources |
| [Sync Strategies](.github/skills/offline/sync-strategies/SKILL.md) | Pull, push, delta, CRDT comparison for mobile |
| [Conflict Resolution](.github/skills/offline/conflict-resolution/SKILL.md) | Last-write-wins, three-way merge, vector clocks |

### Quality

| Skill | What it covers |
|-------|----------------|
| [Mobile Testing Strategy](.github/skills/quality/mobile-testing-strategy/SKILL.md) | Pyramid, devices, flake reduction, device clouds |
| [Mobile QA Process](.github/skills/quality/mobile-qa-process/SKILL.md) | Release checklists, regression suites, bug bash |

### Release

| Skill | What it covers |
|-------|----------------|
| [App Store Submission](.github/skills/release/app-store-submission/SKILL.md) | Review guidelines, metadata, privacy nutrition labels |
| [Play Store Submission](.github/skills/release/play-store-submission/SKILL.md) | Data safety, target API policy, staged rollout |
| [Staged Rollouts](.github/skills/release/staged-rollouts/SKILL.md) | Percentage rollouts, halt criteria, feature flags |

### Operations

| Skill | What it covers |
|-------|----------------|
| [Mobile CI/CD Overview](.github/skills/operations/mobile-ci-cd-overview/SKILL.md) | Branching, signing, artifact caching, build matrices |
| [Crash Reporting Strategy](.github/skills/operations/crash-reporting-strategy/SKILL.md) | Symbolication, SLOs, tagging, triage |
| [Mobile Observability Overview](.github/skills/operations/mobile-observability-overview/SKILL.md) | Metrics, traces, logs in a constrained runtime |

---

## Quick Start

1. **Copy** the `.github/skills/` folder and `Agent.md` to your project root.
2. **Verify** the structure:
   ```text
   my-mobile-project/
   ├── Agent.md
   ├── .github/
   │   └── skills/
   │       ├── planning/
   │       ├── fundamentals/
   │       ├── lifecycle/
   │       ├── offline/
   │       ├── quality/
   │       ├── release/
   │       └── operations/
   └── ...
   ```
3. **Reload** your editor (Copilot and similar extensions may need a window reload to index new skills).

Then just ask your agent naturally:

> "Should we build this in Flutter or go native?"
> "Design a sync strategy for our offline notes feature."
> "Draft a release checklist for the 2.0 rollout."

The agent picks the right skill automatically.

---

## Other Environments

- **Claude**: copy or symlink `.github/skills` to `.claude/skills/`.
- **OpenCode**: supports `.opencode/skill/` and `.claude/skills/`. Global skills go in `~/.config/opencode/skill/`.

---

## Adding Custom Skills

Create a folder in `.github/skills/` with a `SKILL.md` containing the required frontmatter:

```markdown
---
name: my-custom-skill
description: What this skill does
---
# Instructions
...
```

---

## License

Dual-licensed:

- **Code** (snippets, configs, scripts) -- [MIT](LICENSE-CODE)
- **Documentation** (SKILL.md, README, Agent.md) -- [CC BY 4.0](LICENSE-DOCS)

See [LICENSE](LICENSE) for details.
