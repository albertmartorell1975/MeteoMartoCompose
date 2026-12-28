# Expert Skills Index

This index describes the Foundation's skills by **operational status** and **role**.

A skill has one canonical location in the Foundation repository:

* `.agents/skills/` → **Active Foundation Skills**, installed by default.
* `.agents/catalog/` → **Optional Catalog Skills**, available on demand.

The categories within each location describe the **role** of a skill, not its origin or installation status.

A catalog skill becomes active in a consuming project only when it is explicitly installed or activated.

---

## 1. Active Foundation Skills

Skills installed automatically under `.agents/skills/` when the Foundation is added to a project.
These provide the mandatory core multi-agent workflow engine and the shared technical standards.

### 1.1 Core Workflow Engine & Multi-Agent Pipeline
The operational backbone responsible for project discovery, harness state, `git worktree` subagent orchestration, compilation, and governance.

* **workflow-initializer**: Project bootstrapping, stack diagnosis, GitHub CLI tooling inspection, safety hooks, context exclusions, and provider-specific subagent setup (`.claude/agents/`, `.cursor/agents/`, Antigravity).
* **build-brief**: Guided product discovery for new apps, MVPs, or significant modules (`CONTEXT.md`, `docs/build-brief.md`, `docs/domain-model.md`, `DESIGN.md`).
* **harness-starter**: Derives and maintains the project startup harness (`AGENTS.md`, `PROGRESS.md`, `CONSTRAINTS.md`, `feature_list.json`, `.gitattributes`, and least-privilege `.github/workflows/gate.yml` with Gradle `verify` + parallel pinned Gitleaks CLI `secrets-scan`), slices work into atomic human-reviewable PR units (`depends_on`), and creates unified feature folders (`docs/features/<feature-id>/`).
* **workflow-orchestrator** (🟣): Master multi-agent orchestrator supporting **Standalone Feature Mode**, **Backlog Queue Mode (`feature_list.json`)**, and **GitHub Delivery across 4 operational modes (`plan`, `execute`, `publish`, `review-fix`)**, coordinating a single hydrated `git worktree` per feature (`.worktrees/impl-<id>`), Two-Phase isolated validation (`Phase 3A: bug-hunt` fail-fast across all code/XML/Gradle diffs -> `Phase 3B: qa-verify` with Fast Path for `complexity: low` non-UI and bounded `review-fix` rounds), compatible emulator auto-start (`scripts/ensure-emulator.mjs`), mandatory Zero-Silent-ANR surfacing of `§2.4` runtime anomalies in Output Reports, trust-filtered GitHub PR review extraction (`scripts/fetch-pr-review.mjs` with `<untrusted_pr_comment>` delimiters), strict `require_review_after` human-checkpoint parity (`"implementer"` / `"validator"`) across both initial loops and `review-fix` rounds, strict `depends_on` PR-clean gating, bounded repair loops (`MAX_REPAIR_ATTEMPTS = 2`) with a Human Decision Gate (`needs_human_review`), Stage 4 protected-path consolidation diff guard, exclusive ownership of `PROGRESS.md` & `feature_list.json`, atomic `@git-governance` commits, structured PR publication (staying on `feature/<id>` until merge), and post-merge `<base_branch>` sync.
* **workflow-planner** (🔵): Feature Planner and Specification Architect subagent that diagnoses semantic PR reviewability via `Expected File Changes` (splitting multi-concern slices into sequential `depends_on` entries in `feature_list.json` while excluding visual/snapshot/schema assets) and produces the unified feature contract at `docs/features/<feature-id>/spec.md`.
* **workflow-implementer** (🟡): Implementer subagent executing in an isolated `git worktree` (`.worktrees/impl-<id>`) to build Clean Architecture layers, concise English KDoc on public contracts, pure JVM tests, and `static-audit.mjs` + `@compiler` verification.
* **workflow-validator** (🟢/🔴): Independent read-only Validator subagent executing in two clean-context phases inside the shared feature worktree (`.worktrees/impl-<id>`): **Phase 3A (`mode: bug-hunt`)** performs an incisive blast-radius audit without `spec.md` or Gradle/emulator noise via 3 mandatory mechanical traces (Untouched-Caller Ripple, SDK Callback & Failure-Path, State/Data Continuity & Preview) with fail-fast `REVISE` on concrete failure chains; **Phase 3B (`mode: qa-verify`)** verifies all 4 levels (Spec & Anti-Slop, Security & Scope, `static-audit.mjs` + scoped `@compiler`/Lint XML + PITest + Roborazzi visual audit + Architecture/SOLID/Compose Perf/Memory, and deterministic `scripts/run-probe.mjs` runtime probes with DropBox `data_app_anr` / logcat ANR detection and mandatory `§2.4` Zero-Silent-ANR surfacing) with strict severity separation, reviewer scope convergence, and SHA-tied verification tables.
* **compiler**: Centralized project verification, compilation, Lint, and deployment engine.
* **git-governance**: Enforces Git Flow conventions, branching rules, atomic layer-specific Conventional Commits, idempotent GitHub PR publication, and parallel wave rebase reconciliation.
* **foundation-evolve**: Synchronizes useful skills and improvements from working projects back to the Foundation.

### 1.2 Shared Engineering Guardrails
Technical standards shared by the active Foundation environment across all subagents.

* **agent-safety-hooks**: Automated, fail-closed safety and context-size guards installed automatically during project setup (`block-rm-rf.js` blocking destructive commands and shell secret-read/exfiltration while preserving safe hydration; `protect-harness-files.js` blocking subagent worktree mutations to protected governance/hook/CI files; `check-agents-size.js` enforcing the 120-line / 6 KB `AGENTS.md` budget; and `check-progress-size.js` enforcing the 80-line / 4 KB `PROGRESS.md` compact live-board budget) tailored to your active AI provider (Gemini, Cursor, or Claude Code).
* **ai-context-exclusion**: Provider-agnostic AI context exclusion governance across Gemini (`.aiexclude`), Cursor (`.cursorignore`), and Claude Code (`.claude/settings.json`), recursively excluding secrets (`local.properties`, `.env`/`.env.*`, `keystore.properties`, keystores, `service-account*.json`) and build/IDE artifacts without blinding `.worktrees/` or `.env.example`.
* **dependency-manager**: Governance for `libs.versions.toml` and dependency compatibility.
* **design-system-governance**: Design System standards covering Material 3, accessibility, RTL, adaptive UI, and reusability.
* **kotlin-style**: Kotlin coding conventions, concise English KDoc standards, function ownership, and branch exhaustiveness.
* **module-architecture-governance**: Automation and standards for multi-module creation, Java/Kotlin alignment, and Clean Architecture enforcement (Layer-Based and Feature-First).
* **repository-pattern-governance**: Data layer, repository pattern, SSOT, and typed domain error governance (`DomainError`).
* **testing-setup**: Pragmatic high-value testing strategy, anti-overengineering rules, and strict test budgets.
* **viewmodel-architecture-governance**: Architectural rules for ViewModels, Hybrid UI State, Passive Initialization Mandate, and Single-Activity Process Death resilience (`SavedStateHandle`).
* **visual-assets**: Just-In-Time (JIT) governance for generating, editing, and converting Android visual assets (VectorDrawable vs. Nano Banana `image-generator`, Stitch alignment, multi-provider fallbacks, batch caps, and `.webp` conversion; zero context load on non-visual features).

### 1.3 Android & System Patterns
Active technical knowledge for Android, Kotlin, Compose, and platform-specific engineering.

* **adaptive**: Adaptive UI across phones, tablets, foldables, laptops, TV, and XR.
* **android-cli**: Android CLI commands, SDK management, emulators, and related tooling.
* **android-intent-security**: Secure communication between Android components and Intent Redirection prevention.
* **compose-modifier-and-layout-style**: Compose layout APIs, modifier chains, and custom layout decisions.
* **compose-navigation-architecture**: AppState and Destinations pattern for Jetpack Compose Navigation.
* **compose-side-effects**: Safe handling of Compose side effects.
* **compose-state-authoring**: Patterns for creating and managing Compose state.
* **compose-state-hoisting**: State ownership and coordination patterns.
* **edge-to-edge**: Modern system bar and IME inset handling.
* **kotlin-coroutines-structured-concurrency**: Structured coroutine design and lifecycle safety.
* **kotlin-flow-state-event-modeling**: State, event, and Flow modelling patterns.

### 1.4 Stack Essentials (DI & Persistence)
* **hilt**: Dependency Injection boundaries and optimizations.
* **room-schema-governance**: Room database integrity, non-destructive migrations, and unapplied-PR migration discipline.

### 1.5 Installed Optional Catalog Skills (`MeteoMartoCompose`)
Activated from `.agents/catalog/` because `MeteoMartoCompose` uses Firebase Auth and Remote Config:
* **firebase-basics**: Firebase CLI setup, project configuration, and app config downloads.
* **firebase-auth-basics**: Firebase Authentication integration patterns.
* **firebase-remote-config-basics**: Firebase Remote Config templates, feature flags, and parameter governance.

The active set in this repository consists of the 33 core Foundation skills plus the 3 activated Firebase catalog skills (36 total under `.agents/skills/`).

---

## 2. Optional Catalog Skills

Additional specialized technology, profiling, diagnostic, and planning skills are available on demand from the Foundation's `.agents/catalog/` (e.g., `navigation-3`, `camerax`, `compose-recomposition-performance`, `compose-stability-diagnostics`, `r8-analyzer`, `perfetto-trace-analysis`, `skill-creator`, `hook-creator`).

---

## Credits & Provenance

The Foundation incorporates knowledge from:
* **Foundation Methodology & Clean Architecture Guardrails**: Albert Martorell Garcia.
* **Harness & Multi-Agent Spec/Validator Patterns**: **Antonio Leiva** / **Nino Ruano** (AI Expert course, integrated and unified with permission).
* **Expert Patterns**: **Chris Banes** and others.
* **Official Docs**: Google Android & Firebase.

Included skills retain their original authorship and source metadata. Please respect the corresponding licenses and attribution requirements.

---
**Note**: Active skills must follow the *Mandatory Planning Protocol* defined in `AGENTS.md`.
