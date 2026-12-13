# SCRUM-102 — Test Plan post-merge review response (11/12/2026)
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

## Baseline and history
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

This documentation follow-up was created on
`docs/SCRUM-102-test-plan-review-fixes` from main
`2497a01d0739e9940b9733c7273e7e913a637184`, the merge of [PR #158](https://github.com/ThanhDu14/WikiCook/pull/158).
Dự approved/merged v2.0 before the [post-merge review](https://github.com/ThanhDu14/WikiCook/pull/158#pullrequestreview-6291821547)
was posted. That approval remains historical; review of v2.1 is pending.

The [original v2.0 plan](https://github.com/ThanhDu14/WikiCook/blob/2497a01d0739e9940b9733c7273e7e913a637184/docs/test/test-plan.md)
remains immutable in Git (SHA-256 `d7b2f692bdfab5cc507f577df56dd6dfb082595d5f0ba7bc1b5e9e8f698f6c79`). The original PA2/v2.0 revision rows,
Section 4 schedule/owner table, case/execution documents, evidence and source code
are retained. Active corrected instructions are in [Test Plan v2.1](test-plan.md).
Historical schedule language is not new evidence of actual meetings, gates, Bug
Bash execution, RC tagging or the 11/12 Review/Retrospective.

## Five findings and corrections
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Review item | Correction | Verified source / boundary |
| --- | --- | --- |
| [R1 — rejected recipe lifecycle](https://github.com/ThanhDu14/WikiCook/pull/158#discussion_r4882205329) | `SMK-060-04` now covers only `REVISION_REQUESTED` editing/resubmission. New `SMK-060-05` checks `REJECTED` read-only state/reason with no resubmission of the original. | [060 US3 / FR-023–026](../../specs/060-recipe-editor/spec.md), [RecipeWizardPage](../../src/frontend/src/features/recipe-editor/RecipeWizardPage.tsx) and [MyRecipesPage](../../src/frontend/src/features/recipe-editor/MyRecipesPage.tsx). Expected results follow the specified lifecycle; this edit does not repair or accept production behavior. |
| [R2 — unverified UI versus server guard](https://github.com/ThanhDu14/WikiCook/pull/158#discussion_r4882205336) | `SMK-060-02` separately checks disabled Submit/verification guidance/no request and an explicit authenticated POST with current integer draft version, expecting `403 EMAIL_NOT_VERIFIED` and retained `DRAFT`. | [060 FR-001/003/025](../../specs/060-recipe-editor/spec.md), [RecipeDraftController](../../src/backend/wikicook-app/src/main/java/com/wikicook/recipe/controller/RecipeDraftController.java), [SubmitRequest](../../src/backend/wikicook-app/src/main/java/com/wikicook/recipe/dto/SubmitRequest.java) and the UI submit-disabled predicate. No HTTP status is expected from a disabled-button click. |
| [R3 — nonexistent Auth suites](https://github.com/ThanhDu14/WikiCook/pull/158#discussion_r4882205341) | PA2 TC-006/007 now link actual test files and name the specific methods/observations read. Remaining real-browser restart, cooldown and email delivery work stays pending. | [SessionLifecycleIT](../../src/backend/wikicook-app/src/test/java/com/wikicook/auth/controller/SessionLifecycleIT.java), [SignInIT](../../src/backend/wikicook-app/src/test/java/com/wikicook/auth/controller/SignInIT.java), [SignInServiceTest](../../src/backend/wikicook-app/src/test/java/com/wikicook/auth/service/SignInServiceTest.java). File/method/assertion existence was checked; no new execution/CI pass is inferred from reading code. |
| [R4 — emulation versus physical acceptance](https://github.com/ThanhDu14/WikiCook/pull/158#discussion_r4882205344) | Section 1.2 excludes an exhaustive lab, not targeted field checks. New Section 3.2.1 supplies a pending available-device/capability matrix and links all eight existing 050 protocols, including formal timer/voice measurements. | [050 quickstart](../../specs/050-cooking-mode/quickstart.md#4-proposed-manual-acceptance) and [NFR/SC criteria](../../specs/050-cooking-mode/spec.md). Device inventory, secure access, versions and the team-confirmed participant protocol must be recorded before execution. A responsive/mock check cannot close the physical/measurement requirement. |
| [R5 — blocked mandatory checks at exit](https://github.com/ThanhDu14/WikiCook/pull/158#discussion_r4882205347) | Section 5.3 requires completed mandatory final-RC runs; outstanding `Blocked`/`Not Run` keeps sign-off open, including designated live AI and device/measurement work. Historical rows remain; actual final-RC successor/retest evidence resolves a prerequisite without deleting the old row. | Existing Part A execution/defect policy and mandatory scope in this Test Plan. No scope exception or final acceptance is granted by this documentation update. |

## Preservation and documentation checks
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

- The plan preserves all original **32 smoke IDs** and adds only `SMK-060-05`, making **33 unique smoke checks**. The new check remains outside the five core use-case suite count.
- The complete PA2 08/10 v1.0 and PA5 08/12 v2.0 revision rows are unchanged; v2.1 records this correction. Original authorship is retained, with Hưng/Codex attribution only for edited material. Dự's earlier #158 approval is not represented as approval of v2.1.
- Static validation checks source paths/method definitions and relevant assertions, Markdown links/heading anchors, table structure, all-level section attribution, ID uniqueness, unchanged historical sections/files and whitespace. The existing Mermaid diagram is unchanged.
- Minor review nits also corrected: Vitest uses `happy-dom`, and the extra EOF blank line was removed. This is not a complete new audit of every remaining smoke expectation; in particular, current 040/by-dish reconciliation and any unmerged-feature/RC gaps remain follow-up work.
- No production source, Spec Kit checkbox, test case/execution row, old evidence artifact, Jira state or deadline was changed. No unit/integration/browser/Compose/provider/device or measurement run was performed in this documentation task; validation is source/documentation checking only.

## AI assistance and review handoff
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Hưng requested a separate main-based branch, the five corrections, history
preservation and Git/PR publication with Dự as reviewer. Codex read the review and
source/specs, edited the documents, ran the static checks and performed Git/GitHub
operations. Hưng has not confirmed independent editing or a rerun for this session.
[AI-089](../ai_log/ai_log_hung.md#ai-089) records all seven disclosure fields, with
unknown model/app-version/access-hour metadata left explicit.

The main-based branch preserves AI-001–087; the already published AI-088 history
is carried from [PR #146 at 341ec84](https://github.com/ThanhDu14/WikiCook/blob/341ec84b9f49714032da2829fb18968cbbcd48f6/docs/ai_log/ai_log_hung.md)
solely to keep chronology continuous. Its one output-report link is pinned to
that source rather than importing an unmerged report. No #146 implementation or
execution artifact is copied into this branch and no merge/acceptance is inferred.
AI-089 is the new session for this work.

Dự (`ThanhDu14`) is requested to review the follow-up PR into main. No automatic
approval/merge, parent Jira closure or actual 11/12 meeting outcome is claimed.
