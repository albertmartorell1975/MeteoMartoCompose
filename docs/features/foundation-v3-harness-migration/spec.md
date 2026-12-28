# Feature Specification: Foundation v3.0 Harness Migration (`foundation-v3-harness-migration`)

- **Feature ID:** `foundation-v3-harness-migration`
- **Area:** `infrastructure`
- **Status:** `accepted`
- **Complexity:** `low`
- **UI Involved:** `no`
- **Base / Target Branch:** `feature/MM-02-design-system`
- **Owner:** `workflow-orchestrator` (root workspace — protected harness paths `.agents/**` and `AGENTS.md` are guarded against subagent worktree edits by `protect-harness-files.js`)

---

## 1. Goal & Scope

Upgrade the `MeteoMartoCompose` AI agent harness from Android AI Workflow Foundation `v2.x` to `v3.0.0`:

1. **Skills Update (`.agents/skills/` & `skills-lock.json`):**
   - Sync installed skills with `albertmartorell1975/android-ai-workflow-foundation` `v3.0.0`.
   - Remove retired `workflow-documenter` skill and unused `navigation-3` skill (per `feature_list.json`: *"No Navigation 3 migration"*).
   - Preserve Firebase optional catalog skills (`firebase-basics`, `firebase-auth-basics`, `firebase-remote-config-basics`) actively used by `MeteoMartoCompose`.
   - Ensure `workflow-validator/scripts/static-audit.mjs` is present and executable.
2. **Antigravity Subagents (`.agents/agents/`):**
   - Retire `.agents/agents/workflow-documenter.md`.
   - Refresh `workflow-planner.md`, `workflow-implementer.md`, and `workflow-validator.md` from Foundation `v3.0.0` (`gemini.md` + `SUBAGENT_SKILLS.json`), keeping Firebase skills on `workflow-implementer.md` and omitting `navigation-3`.
3. **Compact Live Harness Artifacts (`PROGRESS.md` & `feature_list.json`):**
   - Rewrite `PROGRESS.md` into the v3.0 compact live-board format (`Current State`, `Active Handoff`, `Recent Milestones` rolling FIFO max 5 rows) strictly **≤ 80 lines and ≤ 4 KB** (prior session history remains in `git log`).
   - Strip legacy `"evidence"` arrays from all entries in `feature_list.json`, preserving DAG (`depends_on`), `verification`, `notes`, and adding optional `"pr"` and `"last_verified_sha"` fields.
   - Register `foundation-v3-harness-migration` in `feature_list.json`.
4. **Safety Hooks (`.agents/hooks/` & `.agents/hooks.json`):**
   - Materialize v3.0 `block-rm-rf.js`, `protect-harness-files.js`, `check-agents-size.js`, and new `check-progress-size.js` from `.agents/skills/agent-safety-hooks/references/*.template.js`.
   - Wire all 4 hooks in `.agents/hooks.json` from `gemini_hooks.template.json`.
5. **Project Constitution (`AGENTS.md`):**
   - Update `AGENTS.md` to v3.0 (6-stage single-worktree pipeline, inline KDoc, `static-audit.mjs`, `check-progress-size.js`, Engineering Discipline guardrails), preserving `MeteoMartoCompose`-specific `preDebug` commands and context routing, strictly **≤ 120 lines and ≤ 6 KB**.
   - Preserve `CONSTRAINTS.md` intact.

---

## 2. Acceptance Criteria

- [x] **AC-1 (Skills Hygiene):** `.agents/skills/workflow-documenter/` and `.agents/skills/navigation-3/` are removed; `firebase-basics`, `firebase-auth-basics`, `firebase-remote-config-basics` remain installed; `.agents/skills/workflow-validator/scripts/static-audit.mjs` exists and runs cleanly.
- [x] **AC-2 (Subagent Alignment):** `.agents/agents/workflow-documenter.md` is removed; `workflow-planner.md`, `workflow-implementer.md`, and `workflow-validator.md` match Foundation v3.0 definitions (zero references to `workflow-documenter` or `navigation-3`; Firebase skills retained in `workflow-implementer.md`).
- [x] **AC-3 (Budgeted Live Artifacts):** `PROGRESS.md` is strictly **≤ 80 lines and ≤ 4,096 bytes**; `AGENTS.md` is strictly **≤ 120 lines and ≤ 6,144 bytes**; all file paths referenced in `AGENTS.md` exist.
- [x] **AC-4 (Clean Backlog Schema):** `feature_list.json` is valid JSON, contains **0** `"evidence"` keys, preserves all 16 prior accepted features + `foundation-v3-harness-migration`, and has a valid acyclic `depends_on` DAG.
- [x] **AC-5 (Deterministic Hooks & Static Audit):** All 4 hooks in `.agents/hooks/` are wired in `.agents/hooks.json` and pass smoke tests (including fail-closed malformed JSON, `check-agents-size.js`, `check-progress-size.js`, and `protect-harness-files.js`); `node .agents/skills/workflow-validator/scripts/static-audit.mjs --base feature/MM-02-design-system` exits cleanly (`0` blockers).
- [x] **AC-6 (Zero Production Code Regression):** Zero Kotlin, XML, or Gradle production files are modified (`git diff --name-only feature/MM-02-design-system` contains strictly harness/docs/skills/lock files).

---

## 3. Verification Plan

1. Size & path budget checks on `AGENTS.md` and `PROGRESS.md` (mirroring `.github/workflows/gate.yml`).
2. JSON syntax, zero-`"evidence"`, and DAG validation on `feature_list.json`.
3. Functional smoke tests of all 4 hooks in `.agents/hooks/` (`block-rm-rf.js`, `protect-harness-files.js`, `check-agents-size.js`, `check-progress-size.js`).
4. Execution of `node .agents/skills/workflow-validator/scripts/static-audit.mjs --base feature/MM-02-design-system`.
5. Independent review / PR CI Gate (`.github/workflows/gate.yml`) targeting `feature/MM-02-design-system`.
