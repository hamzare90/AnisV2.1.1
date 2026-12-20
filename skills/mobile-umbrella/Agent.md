# AGENTS Guidelines for This Repository

This repository contains a mobile application project. The guidelines below are **framework-agnostic** and apply whether the app is built natively (Swift/Kotlin/Java), with a cross-platform framework (Flutter, React Native, Kotlin Multiplatform), or a hybrid stack. For stack-specific conventions, defer to the matching sibling skill pack.

## 1. Project Specifications
- **Target Platforms:** iOS 15+ and Android API 24+ unless explicitly scoped otherwise. Document minimum versions in a `PLATFORMS.md` or the project README.
- **Primary Form Factors:** phone-first, tablet-aware. Foldables, TV, and wear are additive, not assumed.
- **Delivery Channels:** public app stores (App Store, Play Store). Enterprise/MDM and sideloaded distributions must be called out explicitly.
- **Regulatory Surface:** assume at minimum GDPR, CCPA, COPPA (if under-13 is possible), and both store privacy disclosure programs.

## 2. Platform-Agnostic Decision Making
Before proposing code, agents must surface the decision shape:
- **Native vs cross-platform** -- cost of platform parity, team skillset, native API reach, binary size, startup time.
- **UI toolkit** -- declarative (SwiftUI, Compose, Flutter, React Native) vs imperative (UIKit, Android Views). Prefer declarative for new features.
- **Shared code strategy** -- no sharing (pure native), UI-only sharing (Flutter/RN), logic-only sharing (KMP), full sharing (Flutter/RN/KMP + Compose Multiplatform).
- **Distribution model** -- single binary per platform, flavored builds, or dynamic feature delivery.

When the user has not picked a stack, ask. When they have, stay within it.

## 3. Architecture Principles
- **Unidirectional data flow.** State flows one way; events flow the other. Applies to MVVM, MVI, TEA, Redux, BLoC, Riverpod, Flux-style RN, etc.
- **Layering.** Presentation depends on Domain; Domain is pure and testable; Data implements Domain-defined ports.
- **Boundaries.** Cross-module dependencies go through interfaces. Features do not import siblings directly.
- **Immutability by default.** State objects are immutable; use data classes, `struct`, `freezed`, or plain readonly TypeScript types.
- **Dependency injection.** Constructor injection preferred. Avoid ambient singletons outside platform glue.

## 4. App Lifecycle Awareness
Every mobile feature must answer:
- What happens when the app goes to **background**? (cancel work, release camera/audio, persist drafts)
- What happens when the OS **kills** the process? (state restoration, resume deep link, resume transactions)
- What happens on a **cold start** triggered by a notification or deep link?
- How are **foreground services / background tasks** constrained on the target OS version?

See the `lifecycle/` skills for platform-specific mechanics (BGTaskScheduler, WorkManager, Dart isolates, Headless JS).

## 5. Offline-First Defaults
- Treat the network as **unreliable**. The app must render meaningful UI without a connection.
- **Authoritative source** is the local store for user-owned data; remote is the sync target.
- **Reads** go through a repository that returns cached data first, then upgrades with fresh data.
- **Writes** queue locally, retry with backoff, and surface sync status in the UI.
- See `offline/` skills for sync strategies, conflict resolution, and caching tiers.

## 6. Concurrency and Background Work
- **Structured concurrency** everywhere it is available: Swift async/await + Tasks, Kotlin coroutines + scopes, Dart `Future`/`Stream` with proper cancellation, TS async/await with `AbortController`.
- Cancel on scope destruction (screen dispose, ViewModel clear, widget unmount).
- No network or disk I/O on the UI thread. CPU-heavy work goes to a background dispatcher, isolate, or worker.
- Respect platform budgets: iOS background time, Android Doze/App Standby, Battery Saver.

## 7. Testing Pyramid
- **Unit tests** (fastest, most) -- pure logic, view models, use cases, reducers.
- **Integration tests** (medium) -- repository + fake network, navigation flows.
- **UI/E2E tests** (fewest, slowest) -- critical user journeys on real or cloud devices.
- **Golden/snapshot tests** for visual regressions on the design system.
- **Target flake rate** under 1%. Quarantine, do not ignore.
- See `quality/mobile-testing-strategy` for devices and tooling.

## 8. Accessibility
- All tappable targets meet minimum platform sizes (44pt iOS, 48dp Android).
- Dynamic Type / font scaling is supported; no clipped text at 200%.
- Contrast meets WCAG AA for text and meaningful UI.
- Every interactive element has an accessible name, role, and state exposed to VoiceOver and TalkBack.

## 9. Privacy, Security, and Compliance
- No PII in logs, analytics, or crash reports without explicit review.
- Secrets live in the keychain/keystore, never in code or plist/manifest.
- Network traffic is TLS only; certificate pinning for high-risk endpoints.
- App Store privacy nutrition labels and Play Store Data Safety form must match actual collection. See `release/` skills.

## 10. Release Hygiene
- Every release has a **build number** that increases monotonically and a **version name** in semver or calendar form.
- **Staged rollouts** are the default on Play Store (start at 1%-5%) and Phased Release on App Store.
- **Kill switches and feature flags** gate any risky change so it can be reverted without resubmission.
- **Crash-free sessions SLO** is set and monitored; rollouts halt on breach.
- See `release/` and `operations/` skills.

## 11. External Documentation
When unsure of a platform API, consult the authoritative source:
- [Apple Developer](https://developer.apple.com/documentation/), [WWDC sessions](https://developer.apple.com/videos/).
- [Android Developers](https://developer.android.com/), [Jetpack docs](https://developer.android.com/jetpack).
- [Flutter API](https://api.flutter.dev), [pub.dev](https://pub.dev).
- [React Native docs](https://reactnative.dev/docs/), [Expo SDK](https://docs.expo.dev/).
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html).

## 12. Sibling Skill Packs
For stack-specific details, point the agent at the matching repo:

| When working in | Use |
| --- | --- |
| Flutter / Dart | `awesome-flutter-agent-skills` |
| Swift / SwiftUI / UIKit | `awesome-ios-agent-skills` |
| React Native / Expo | `awesome-react-native-agent-skills` |
| Kotlin / Jetpack Compose | `awesome-kotlin-android-agent-skills` |
| Java / legacy Android | `awesome-java-android-agent-skills` |
| Kotlin Multiplatform | `awesome-kotlin-multiplatform-agent-skills` |

## 13. Useful Agent Skills Recap

| Skill Folder     | Purpose                                                        |
| ---------------- | -------------------------------------------------------------- |
| `planning/`      | Scoping, stack selection, architecture decision records.       |
| `fundamentals/`  | UI, navigation, and state management patterns across stacks.   |
| `lifecycle/`     | App lifecycle, deep links, push notifications.                 |
| `offline/`       | Offline-first strategy, sync, conflict resolution.             |
| `quality/`       | Testing strategy and QA process.                               |
| `release/`       | Store submission and staged rollouts.                          |
| `operations/`    | CI/CD, crash reporting, observability.                         |

---

Following these practices keeps agent-assisted mobile work reliable, stack-portable, and store-ready. When in doubt, read the specific skill in `.github/skills/` and the matching framework-specific sibling pack.

*Note to developers: Update this file whenever the project makes architectural or platform shifts to ensure AI agents stay aligned with your conventions.*
