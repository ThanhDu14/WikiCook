# USE-CASE MODEL: WIKICOOK

**Course:** CS300 - CSC13002 - Introduction to Software Engineering  
**Project Name:** WikiCook — Intelligent Culinary & Meal Planning Ecosystem  
**Team:** Group 05  
**Document Title:** Use-Case Model (Mermaid) covering the 10 product features of Vision Document §5  
**Sprint Cycle:** Sprint 05 (Project Assignment 5 — final product documents, `SCRUM-109`); second edition Sprint 04 (PA4 Part A); first edition Sprint 03 (PA3 Part C)  
**Document Version:** 3.2 (Final Edition, synchronised with the RC candidate `89d5e8e`, which has no release tag yet, `SCRUM-109`)  
**Date:** December 25, 2026 (`v3.1`: December 16, 2026; `v3.0`: December 8, 2026; Second Edition: November 13, 2026; status updates November 19 and 20, 2026)

---

## DOCUMENT METADATA & RESPONSIBILITY MATRIX
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Section | Section Title | Performed by (Author) | Reviewed by | Edited by | Jira Task |
| :---: | :--- | :---: | :---: | :---: | :---: |
| **Section 1** | Introduction | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-49`, `SCRUM-70` |
| **Section 2** | Actors | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-49`, `SCRUM-70` |
| **Section 3** | System Overview Diagram | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-49`, `SCRUM-70` |
| **Section 4** | Use-Case Diagrams by Feature | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-49`, `SCRUM-70` |
| **Section 5** | Use-Case Catalogue & Traceability | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-49`, `SCRUM-70` |
| **Section 6** | Coverage Check & Open Issues | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | `SCRUM-49`, `SCRUM-70` |

*Version 3.0 (`SCRUM-109`, Final Edition):* Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT). It adds the implementation status of every use case on `main` (Sections 1.2, 3, 4 and 5), the status-aware diagram notation (Section 1.3) and the corrections listed in the Revision History row `v3.0`. No use-case ID is added, removed or renumbered.

*Version 3.1 (`SCRUM-109`, final sync):* Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn) and Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT). It re-checks every status against `main` at `9153e21` (16/12/2026) and changes the parts marked *(v3.1)*: Sections 1.2, 1.3, 1.5, 2.1, 3, 4.2 – 4.5, 4.7 – 4.11, 5, 6.1 and 6.2. No use-case ID is added, removed or renumbered.

*Version 3.2 (`SCRUM-109`, release-candidate sync):* Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT). It re-checks every status against the RC candidate `89d5e8e` (25/12/2026) and changes the parts marked *(v3.2)*: Sections 1.2, 1.5, 4.5, 4.7, 5, 6.1 and 6.2. No use-case ID is added, removed or renumbered.

*Version 2.0 (`SCRUM-70`):* besides the six section headers, the parts revised in this version carry their own attribution line: Revision History, 1.2, 1.4, 1.5, 2.1, 2.2, 4.1, 4.3, 4.7, 4.10, 4.11, 6.1 and 6.2. Sections 4.2, 4.4 – 4.6, 4.8 and 4.9 are unchanged from `v0.2`.

### Revision History
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507); Trần Nguyễn Công Chung (itzchugnn), row `v3.0`, pending; Trần Nguyễn Công Chung (itzchugnn) and Mai Văn Hiển (MaiHien3507), rows `v3.1` and `v3.1.1`, pending; Trần Nguyễn Công Chung (itzchugnn), row `v3.2`, pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT); Lê Quốc Hưng (LqHung06), rows `v2.0.1` and `v2.0.2`*

| Date | Version | Description | Author |
| :---: | :---: | :--- | :--- |
| **29/10/2026** | `v0.1` | Initial draft: 8 actors with generalization, system overview, 11 use-case diagrams (one per Vision §5 feature plus the shared Recipe Detail page), catalogue of 64 use cases with traceability to Vision §5, specs and user stories, and coverage check (`SCRUM-49`). | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **29/10/2026** | `v0.2` | Aligned with the Use-Case Specifications v1.1 (`SCRUM-51`): added `UC-060-05 «include» UC-060-02` (`OQ-060-01`), closed open issue 3, updated the status of the open issues. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **13/11/2026** | `v2.0` | Second Edition, PA4 Part A (`SCRUM-70`). No TA feedback on PA3 was received, so this is a self-audit against the Spec Kit artifacts of `010`, `011` and `070` on `main` (the two PA4 Part E groups F-01 and F-07), the other specifications, Vision `v2.0` and Use-Case Specifications `v1.4`. Four use cases added with the next free IDs (`UC-010-05` Sign Out, `UC-011-06` View Public Profile, `UC-070-07` Mark Review as Helpful, `UC-070-08` Update Recipe Rating Summary); no existing ID renumbered. Actors and relations corrected: Email Service on `UC-010-02` (lockout notice), Google OAuth on `UC-011-03` and `UC-011-04` (re-authentication), Moderator on `UC-100-03` and `UC-100-06`, `UC-011-05` also included by `UC-030-01` and `UC-031-05`, `UC-070-02` also extends `UC-070-03`, the post-cooking prompt `UC-070-06` is now extended by `UC-070-01` / `UC-070-03` instead of including `UC-070-01`, verified-email rule limited to reviews and Cooksnaps. Catalogue (68 use cases), coverage, sources and open issues updated. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **19/11/2026** | `v2.0.1` | Status update of open issue 6 only (Section 6.2): resolved by Use-Case Specifications `v2.0` (`SCRUM-71`, 18/11/2026), except that `UC-100-02` in the specification still describes the rating recalculation itself. No use case, actor, relation or diagram changed (`SCRUM-84`). | Lê Quốc Hưng (`LqHung06`) |
| **20/11/2026** | `v2.0.2` | Status update of open issue 6 only (Section 6.2): fully resolved, because `UC-100-02` in the specification (Section 13) now includes `UC-070-08` instead of describing the rating recalculation itself (`SCRUM-71`, PR #109). No use case, actor, relation or diagram changed (`SCRUM-84`). | Lê Quốc Hưng (`LqHung06`) |
| **08/12/2026** | `v3.0` | Final Edition (`SCRUM-109`): aligned with the final product on `main` at `d580fbb` (08/12/2026). **Added:** an implementation-status column in the catalogue (Section 5) and a status legend (Section 1.2); diagrams mark use cases that are partial, in progress in an open pull request, or not built (Section 1.3). **Corrected:** a Google-only account now re-authenticates with a one-time e-mail link, so `UC-011-03` and `UC-011-04` are associated with the Email Service instead of Google OAuth (`010` FR-022b, PR #139); proposed ingredients are decided in their own moderation queue (approve, merge, reject); recipe and user reports exist in the API. **Status recorded, not claimed done:** `080` (PR #134) and `090` (PR #143) are open pull requests; the full Recipe Detail page and the meal-plan import into the shopping list are in PR #119. Open issues 4, 7 and 9 resolved; issue 10 added. No use case added, removed or renumbered. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **16/12/2026** | `v3.1` | Final sync (`SCRUM-109`) with `main` at `9153e21`, after PR #119 (Recipe Detail page, meal-plan import, S3 media), #134 (`080`), #143 (`090`, including the administrator page of US7), #150 (Cooking Mode reads the recipe API), #187 (Cooksnaps kept on account deletion) and #188 (verified e-mail on reviews and reports) were merged. **Status:** the value *In progress* no longer occurs and *Not built* is renamed *Deferred*; totals are now 59 Implemented, 4 Partial, 5 Deferred (were 45 / 8 / 8 in progress / 7). `UC-020-06`, `UC-030-02`, `UC-030-05`, `UC-040-02`, `UC-050-01`, `UC-080-01` – `04` and `UC-090-01` – `05` become Implemented; `UC-040-05` becomes Partial (copy and print, no 2-column layout). Diagrams, catalogue and coverage updated. **Resolved:** open issue 8 (Cooksnaps of a deleted account are kept anonymously, `011` FR-031/FR-035 and `070` Edge Case 5 now agree). Section 2.1 states the four roles and what "staff" means. The `v3.0` row was approved and merged on GitHub by Nguyễn Thành Dự on 09/12/2026 (PR #151); no review by Trần Nguyễn Công Chung is recorded there. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **18/12/2026** | `v3.1.1` | Re-checked on `main` at `775b976` after Hiển's review of PR #194: `UC-040-03` / `05` wording follows the two shopping-list views of PR #189 and the "Sao chép" menu item. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |
| **25/12/2026** | `v3.2` | Release-candidate sync (`SCRUM-109`) with the RC candidate `89d5e8e` (no tag yet), after the pull requests #196 – #214. `UC-070-06` becomes Implemented (PR #209, 22/12/2026): totals are 60 Implemented, 4 Partial, 4 Deferred. Section 4.7 draws it as an implemented use case; catalogue, coverage and open issue 10 updated. No actor or relation changed. | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) |

---

## 1. INTRODUCTION
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 1.1. Purpose
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

This document is the Use-Case Model of WikiCook. It shows who interacts with the system (actors), what goals they achieve (use cases) and how the use cases depend on each other (`«include»`, `«extend»` and actor generalization). It is the index for the Use-Case Specifications in [`use-case-specification.md`](use-case-specification.md): every use case drawn here has exactly one owner who writes its specification (`SCRUM-50` – `SCRUM-54` in PA3, revised under `SCRUM-71` in PA4), and every use case ID used there must come from Section 5 of this document.

### 1.2. Scope
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The model covers all ten features of [Vision Document](vision-document.md) §5 and the twelve feature specifications in `specs/` (`010`, `011`, `020`, `030`, `031`, `040`, `050`, `060`, `070`, `080`, `090`, `100`). It describes the **complete** behaviour of each specification, not only the slice implemented in one sprint. The feature codes used in the Sprint reports map one-to-one to Vision §5: `F-01` = §5.1, …, `F-10` = §5.10. In PA4 (Sprint 04), Part E implements two groups end to end: **F-01** (specs `010` and `011`, Section 4.1) and **F-07** (spec `070`, Section 4.7); all other features stay in the model with their full scope even though they are not implemented in this sprint.

**Final product status (`v3.0`).** The model still describes the complete behaviour of every specification, because the Use-Case Specifications and the Spec Kit artifacts refer to all 68 IDs. What the final product on `main` (`d580fbb`, 08/12/2026) actually delivers is recorded per use case in the **Status** column of Section 5, with these values:

| Status | Meaning |
| :--- | :--- |
| **Implemented** | The flow of the use case works end to end on `main` (backend and frontend). |
| **Partial** | Part of the flow is on `main`; the missing part is named in the catalogue. |
| **In progress** | The code is in an open pull request that is not merged into `main` (`#134` for `080`, `#143` for `090`, `#119` for the full Recipe Detail page and the meal-plan import into the shopping list). |
| **Not built** | No code on `main` and no open pull request; the use case stays in the model as a planned increment. |

Totals on `main`: 45 Implemented, 8 Partial, 8 In progress, 7 Not built (68 use cases).

**Final sync *(v3.1, 16/12/2026)*.** Re-checked on `main` at `9153e21`, after PR #119, #134, #143 and #150 were merged; this replaces the `v3.0` totals above. No pull request that adds a use case is open, so the values are now:

| Status | Meaning |
| :--- | :--- |
| **Implemented** | The flow of the use case works end to end on `main`: the screen (route in `src/frontend/src/app/routes.tsx`) and the API (controller under `src/backend/wikicook-app/src/main/java/com/wikicook/`) both exist. |
| **Partial** | Part of the flow is on `main`; the missing part is named in the catalogue. |
| **Deferred** | No code on `main` (written "Not built" in `v3.0`). The use case stays in the model and in the specifications as a planned increment after the final release. |

Totals on `main` (`v3.1`): **59 Implemented, 4 Partial, 5 Deferred** (68 use cases). The test evidence of each use case is traced in Use-Case Specifications `v3.1`, Section 0.

**Release-candidate sync *(v3.2, 25/12/2026)*.** On the RC candidate `89d5e8e`: **60 Implemented, 4 Partial, 4 Deferred** (68 use cases). `UC-070-06` is the only status that changed (PR #209). Evidence: Use-Case Specifications `v3.2`, Section 0.

### 1.3. Notation
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Mermaid has no native UML use-case diagram, so the diagrams use `flowchart LR` with the following conventions:

| UML element | Mermaid representation |
| :--- | :--- |
| Actor | Rectangle labelled `«actor»` (person actors in blue, external systems in grey) |
| Use case | Rounded (stadium) node labelled with its ID and name |
| System boundary | `subgraph` titled with the feature name |
| Use case of another feature | Stadium node with a dashed border, placed outside the boundary |
| Association | Solid line without arrowhead (`---`) |
| `«include»` | Dashed arrow from the base use case to the included use case |
| `«extend»` | Dashed arrow from the extending use case to the base use case |
| Generalization | Thick arrow from the child actor to the parent actor |
| *(v3.0)* Use case **Partial** on `main` | Stadium node with an orange dashed border (class `partial`) |
| *(v3.0)* Use case **In progress** in an open PR or **Not built** | Stadium node with a grey dotted border and grey text (class `notbuilt`) |
| *(v3.1)* Use case **Deferred** | Same grey dotted node (class `notbuilt`); no use case is In progress any more |

Use cases without one of these two classes are **Implemented**. The classes are applied to the use cases inside each feature boundary (and to every node of Section 4.11); a use case of another feature drawn outside the boundary keeps the dashed `external` style. The exact status of each use case is in Section 5.

### 1.4. Use-Case Identifiers
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Every use case has the ID `UC-<spec>-<NN>`, where `<spec>` is the three-digit specification number and `<NN>` is a two-digit sequence inside that specification. The IDs `UC-040-01` – `UC-040-05` and `UC-050-01` – `UC-050-05` are kept exactly as already published in `use-case-specification.md` (`SCRUM-53`). IDs are never renumbered or reused: a use case added in a later version takes the next free number of its specification (in `v2.0`: `UC-010-05`, `UC-011-06`, `UC-070-07`, `UC-070-08`). In diagrams, the hyphens are written as underscores in node names (`UC020_01`) because Mermaid does not allow hyphens there; the visible label keeps the official ID.

### 1.5. Sources
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

- [Vision Document](vision-document.md) v2.0 — §3.2 User Summary, §5 Product Features, §5.11 Feature Traceability, §8 Traceability to the Use-Case Model.
- Feature specifications `specs/010` – `specs/100` — user stories, functional requirements and the permission matrix of `specs/010-user-authentication-roles/spec.md`.
- Spec Kit artifacts of the PA4 Part E groups as merged on `main` (13/11/2026): `specs/010-user-authentication-roles/` and `specs/011-user-profile-dietary/` (`spec.md`, `plan.md`, `data-model.md`, `contracts/`; `SCRUM-72`, PR #84) and `specs/070-review-cooksnap/` (`spec.md`, `plan.md`, `data-model.md`, `contracts/openapi.yaml`; PR #87, #88). Use cases of these features follow these files; behaviour they do not define is not modelled.
- `specs/100-admin-moderation/spec.md` — RBAC matrix (Moderator suspension and dashboard rights).
- [Use-Case Specifications](use-case-specification.md) v1.4 — all use cases of `010` – `100` (`SCRUM-50` – `SCRUM-54`).
- [Sprint 03 Report](../management/reports/sprint-03/sprint-03-report.md) — Meeting 1, Decision 3 (the model must cover all ten features).
- [Sprint 04 Report](../management/reports/sprint-04/sprint-04-report.md) — §1.1 (Part E groups F-01 and F-07), §1.2 (`SCRUM-69` – `SCRUM-71`).
- *(v3.0)* The final product on `main` at `d580fbb` (08/12/2026): backend controllers under `src/backend/wikicook-app/src/main/java/com/wikicook/`, frontend routes in `src/frontend/src/app/routes.tsx`, and the `tasks.md` of every Spec Kit folder. Open pull requests #119, #134 and #143 were read only to name the work that is still in progress.
- *(v3.1)* The final product on `main` at `9153e21` (16/12/2026): the same controllers and routes, the Flyway migrations `V001` – `V506` under `src/backend/wikicook-db/src/main/resources/db/migration/`, and the test evidence under `docs/test/` (`test-cases.md` and the per-feature reports). No open pull request adds a use case.
- *(v3.2)* The RC candidate `89d5e8e` (25/12/2026): the same sources, the Flyway migrations up to `V508`, and the test evidence committed under `docs/test/` until that date.

---

## 2. ACTORS
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 2.1. Actor Catalogue
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Actor | Type | Description | Source |
| :--- | :--- | :--- | :--- |
| **Guest** | Primary, person | Visitor without an account or session. Can search and read published recipes, read reviews and open Cooksnap photos at full size, view public profiles, and register, sign in or reset a password. Any Member-only action asks a Guest to sign in first. | `010` FR-020, permission matrix; `011` FR-005; `070` FR-017, FR-023 |
| **Member** | Primary, person | Signed-in user (the busy home cook of Vision §3.2). Owns a public profile, a dietary profile, meal plans, shopping lists, collections, reviews and recipe drafts. An unverified Member can sign in and use the personal features, but publishing content (submitting recipes, reviews, Cooksnaps) requires a verified email. | `010` FR-006, FR-020; `011` FR-001; `060` FR-001 |
| **Contributor** | Primary, person | Member granted the "Verified Contributor" badge by an Administrator. Has the same use cases as Member; the badge is shown on their recipes. Their recipes still go through moderation. | `010` permission matrix, `060` |
| **Moderator** | Primary, person | Reviews submitted recipes and proposed ingredients, processes reports about recipes, reviews, Cooksnaps and users (hide, restore, dismiss), suspends active Member or Contributor accounts for at most 30 days, and views the dashboard metrics. Cannot act on another Moderator or an Administrator. | `010` FR-022, FR-022a, permission matrix; `100` US1 – US3, RBAC matrix |
| **Administrator** | Primary, person | Has every Moderator capability and also bans accounts, lifts suspensions and bans, changes roles, manages taxonomies, featured recipes and nutrition estimates, and reads the audit trail. Actions on another Administrator need re-authentication; the last active Administrator can never be removed. | `010` FR-022 – FR-023; `100` US3 – US6; `090` US7 |
| **LLM Service** | Secondary, external system | Large language model and embedding API used to arrange AI meal plans, estimate nutrition and embed recipes for retrieval. | `031`, `090` |
| **Google OAuth** | Secondary, external system | Identity provider for "Sign in with Google". *(v3.0)* It no longer re-authenticates Google-only accounts: Google returned no `auth_time`, so that re-authentication uses a one-time e-mail link (see Email Service). | `010` US5, FR-018, FR-019 |
| **Email Service** | Secondary, external system | Sends verification, password-reset and sign-in lockout emails, the account-status emails (suspension, ban, end of a suspension, lifted ban) and, *(v3.0)*, the one-time re-authentication link of a Google-only account (valid 10 minutes, usable once, tied to the session that asked for it) before it sets a first password or deletes the account. | `010` FR-005, FR-012, FR-014, FR-022b, FR-024a; `011` FR-029, FR-031; `100` US3 |

*(v3.1)* **Roles in the code.** Every account has exactly one of four roles, `MEMBER`, `CONTRIBUTOR`, `MODERATOR` and `ADMINISTRATOR` (`common.security.Role`), with the hierarchy `ADMINISTRATOR > MODERATOR > CONTRIBUTOR > MEMBER` (`SecurityConfig.roleHierarchy`). A Moderator therefore also holds the Contributor rights; because Contributor adds no use case, Section 2.2 is unchanged. "Staff" in the specifications (for example `UC-100-03`) means a Moderator or an Administrator; it is not a fifth role. On `main` a Moderator may review recipes and proposed ingredients, process reports, search users, read a user's record and suspend an account for at most 30 days (`@ModeratorOnly`); changing roles, banning, lifting a suspension or ban (`POST /api/v1/admin/users/{id}/reinstatement`), taxonomies, featured recipes, nutrition estimates and the audit log are Administrator-only (`@AdministratorOnly`). Since PR #188 (`SCRUM-130`) the review, Cooksnap and report endpoints also require a verified e-mail (`403 EMAIL_NOT_VERIFIED`), as the Member row above states.

### 2.2. Actor Generalization
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The person actors form an inheritance chain that follows the permission matrix of spec `010`: each child actor can perform every use case of its parent. Contributor and Moderator both specialise Member, and Administrator specialises Moderator. Guest is not an account role (`010` FR-020: every account has exactly one of the four roles); the generalization from Member to Guest only states that a signed-in actor can still do everything a visitor can.

```mermaid
flowchart BT
    GUEST["«actor»<br/>Guest"]
    MEMBER["«actor»<br/>Member"]
    CONTRIB["«actor»<br/>Contributor"]
    MOD["«actor»<br/>Moderator"]
    ADMIN["«actor»<br/>Administrator"]

    MEMBER ==>|generalization| GUEST
    CONTRIB ==>|generalization| MEMBER
    MOD ==>|generalization| MEMBER
    ADMIN ==>|generalization| MOD

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    class GUEST,MEMBER,CONTRIB,MOD,ADMIN actor
```

Because of this generalization, the diagrams in Section 4 connect each use case only to the **lowest** actor that may perform it. For example, a use case associated with Guest is also available to every signed-in actor.

---

## 3. SYSTEM OVERVIEW DIAGRAM
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The overview shows the ten features of Vision §5 as use-case packages inside the WikiCook boundary and the actors that interact with each package. Each package is labelled with its Sprint feature code (`F-01` – `F-10`) and its Vision section. The detailed use cases of each package are drawn in Section 4; the PA4 Part E groups are `F-01` and `F-07`.

```mermaid
flowchart LR
    GUEST["«actor»<br/>Guest"]
    MEMBER["«actor»<br/>Member"]
    MOD["«actor»<br/>Moderator"]
    ADMIN["«actor»<br/>Administrator"]

    subgraph WIKICOOK["WikiCook"]
        direction TB
        F51(["F-01 · 5.1 Authentication<br/>& Dietary Profile<br/>(010, 011)"])
        F52(["F-02 · 5.2 Recipe Discovery<br/>& Filters (020)"])
        F53(["F-03 · 5.3 Meal Planner<br/>Manual + AI (030, 031)"])
        F54(["F-04 · 5.4 Smart Shopping<br/>List (040)"])
        F55(["F-05 · 5.5 Hands-free<br/>Cooking Mode (050)"])
        F56(["F-06 · 5.6 Community Recipe<br/>Contribution (060)"])
        F57(["F-07 · 5.7 Reviews &<br/>Cooksnaps (070)"])
        F58(["F-08 · 5.8 Recipe<br/>Collections (080)"])
        F59(["F-09 · 5.9 Nutrition &<br/>Allergen Analyzer (090)"])
        F510(["F-10 · 5.10 Admin Content<br/>Moderation (100)"])
    end

    LLM["«actor»<br/>LLM Service"]
    GOOGLE["«actor»<br/>Google OAuth"]
    EMAIL["«actor»<br/>Email Service"]

    GUEST --- F51
    GUEST --- F52
    GUEST --- F55
    GUEST --- F57
    GUEST --- F59
    MEMBER --- F51
    MEMBER --- F53
    MEMBER --- F54
    MEMBER --- F56
    MEMBER --- F57
    MEMBER --- F58
    MOD --- F510
    ADMIN --- F510
    ADMIN --- F59

    F51 --- GOOGLE
    F51 --- EMAIL
    F510 --- EMAIL
    F53 --- LLM
    F59 --- LLM

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef system fill:#eeeeee,stroke:#666666,color:#222222
    classDef pkg fill:#fff7e6,stroke:#c98a1b,color:#3d2a00
    class GUEST,MEMBER,MOD,ADMIN actor
    class LLM,GOOGLE,EMAIL system
    class F51,F52,F53,F54,F55,F56,F57,F58,F59,F510 pkg
```

Contributor is omitted from the overview because it has no use case of its own; it inherits every Member use case (Section 2.2).

*(v3.0)* `F-08` (`080`, PR #134) and `F-09` (`090`, PR #143) are drawn grey because their code is in open pull requests and not on `main`. The other eight packages are on `main`; the ones with partial or missing use cases (`F-02`, `F-03`, `F-04`, `F-05`, `F-06`, `F-07`) are marked use case by use case in Section 4.

*(v3.1)* PR #134 and PR #143 were merged on 09/12 and 13/12/2026, so `F-08` and `F-09` are drawn like the other packages. Partial and deferred use cases are marked in Section 4.

---

## 4. USE-CASE DIAGRAMS BY FEATURE
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

One diagram per Vision §5 feature (4.1 – 4.10), plus one cross-feature diagram for the shared Recipe Detail page (4.11). Use cases of another feature appear with a dashed border and only where a relationship crosses the feature boundary.

### 4.1. Feature 5.1 (F-01) — User Authentication & Dietary Profile (`010`, `011`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    GUEST["«actor»<br/>Guest"]
    MEMBER["«actor»<br/>Member"]

    subgraph SYS["WikiCook — Authentication & Dietary Profile"]
        direction TB
        UC010_01(["UC-010-01<br/>Register Account & Verify Email"])
        UC010_02(["UC-010-02<br/>Sign In with Email & Password"])
        UC010_03(["UC-010-03<br/>Reset Forgotten Password"])
        UC010_04(["UC-010-04<br/>Sign In with Google"])
        UC010_05(["UC-010-05<br/>Sign Out"])
        UC011_06(["UC-011-06<br/>View Public Profile"])
        UC011_01(["UC-011-01<br/>Set Up Dietary Profile"])
        UC011_02(["UC-011-02<br/>Edit Public Profile & Avatar"])
        UC011_03(["UC-011-03<br/>Change or Set Password"])
        UC011_04(["UC-011-04<br/>Delete Account"])
        UC011_05(["UC-011-05<br/>Apply Dietary Hard Rules"])
    end

    GOOGLE["«actor»<br/>Google OAuth"]
    EMAIL["«actor»<br/>Email Service"]

    GUEST --- UC010_01
    GUEST --- UC010_02
    GUEST --- UC010_03
    GUEST --- UC010_04
    GUEST --- UC011_06
    MEMBER --- UC010_05
    MEMBER --- UC011_01
    MEMBER --- UC011_02
    MEMBER --- UC011_03
    MEMBER --- UC011_04

    UC010_01 --- EMAIL
    UC010_02 --- EMAIL
    UC010_03 --- EMAIL
    UC010_04 --- GOOGLE
    UC011_03 --- EMAIL
    UC011_04 --- EMAIL

    UC010_04 -. "«extend»" .-> UC010_01
    UC011_01 -. "«include»" .-> UC011_05

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef system fill:#eeeeee,stroke:#666666,color:#222222
    class GUEST,MEMBER actor
    class GOOGLE,EMAIL system
```

**Authentication (`010`).**

- `UC-010-01` creates a **Member** account in the unverified state and sends a single-use verification link valid for 24 hours (`010` FR-001 – FR-005). Neither registering nor verifying signs the user in. Requesting a new link (limited to 3 per 15 minutes, `010` FR-017) invalidates the earlier ones, and an account still unverified 7 days after registration is deleted automatically (`010` FR-005); both are alternative flows of this use case, not separate user goals.
- `UC-010-02` covers "Remember me" (30 days, otherwise 24 hours of inactivity, `010` FR-009), the return to the requested internal page (`010` FR-011), the lock after 5 failed attempts in 15 minutes, the refusal of suspended or banned accounts with the single-use account-closure link for banned users (`010` FR-012, FR-013) and the one-time notice after a role change (`010` FR-024a). It is now associated with the **Email Service** because the lock sends a notice to the owner of a registered account (`010` FR-012).
- `UC-010-03` always gives the same answer whether or not the email is registered; Google-only, suspended and banned accounts receive no link (`010` FR-014). The link is valid for 30 minutes, and a successful reset signs out all other sessions (`010` FR-015, FR-016).
- `UC-010-04` extends `UC-010-01`: a first Google sign-in creates a verified Member account instead of the email registration form (`010` US5). A Google email that matches a verified account signs in to it; one that matches an unverified account resets that account all-or-nothing, unless it is suspended or banned (`010` FR-019).
- `UC-010-05` Sign Out *(new in v2.0)* ends the current session immediately; sessions on other devices stay signed in (`010` US1 AS4, FR-010, Edge Cases; `POST /auth/logout` in `contracts/openapi.yaml`). Version `0.2` had no use case for it and Use-Case Specifications `v1.4` describe it as an alternative flow of `UC-010-02`; it is now separate because its actor is a signed-in Member, not a Guest.
- Role-based access (`010` US3) still has no separate use case, as decided for `[OQ-010-01]` (Use-Case Specifications §9.3): it is modelled by the actor generalization in Section 2.2, by the permission checks inside every use case and by role changes, suspensions and bans in `UC-100-03`. The scheduled end of an expired suspension (`010` Integration Points) is a system rule without a user goal and is not modelled as a use case.

**Profile and dietary profile (`011`).**

- `UC-011-01` saves the whole dietary profile atomically (allergens from a fixed list, up to 50 excluded ingredients from the catalogue, one diet type, preferred cuisines, household size 1 – 20, maximum total time; `011` FR-008 – FR-017). It includes `UC-011-05` to apply the shared definitions.
- `UC-011-05` is the single definition of hard rules (allergens, excluded ingredients), preferences and default servings (`011` US5, FR-020 – FR-026). Besides `UC-011-01`, it is included by search (`UC-020-03`), the meal-plan recipe picker (`UC-030-01`), the AI planner (`UC-031-01`) and the single-slot suggestions (`UC-031-05`); see Sections 4.2 and 4.3.
- `UC-011-02` edits display name (1 – 50 characters), bio (up to 300 characters) and avatar (JPEG, PNG or WebP up to 5 MB) (`011` FR-001 – FR-004).
- `UC-011-06` View Public Profile *(new in v2.0)* lets anyone, including a Guest, see a user's display name, avatar, bio and published recipes, never the email or the dietary profile; the profile of a banned user answers like one that does not exist (`011` US2 AS6, FR-005; `GET /profiles/{id}`). In `v1.4` of the specifications it is Step 10 and `AF 2.6` of `UC-011-02`; it is separate now because its primary actor is a Guest.
- *(v3.0)* `UC-011-03` and `UC-011-04` are associated with the **Email Service**: a Google-only account re-authenticates with a one-time link sent to its e-mail address (valid 10 minutes, usable once, tied to the session that asked) before setting a first password or deleting the account (`011` FR-029, FR-031; `010` FR-022b; `POST /api/v1/auth/reauth/email-link`, `…/confirm`; PR #139). Version `2.0` associated them with Google OAuth; the Google variant `intent=reauth` was dropped because Google returned no `auth_time` (spec `010` clarification of 2026-12-05). Wrong passwords on both share one counter that never locks signing in (`011` FR-030).
- `UC-011-04` refuses a temporarily suspended account and the last active Administrator; a banned account may delete itself through the closure link of `UC-010-02`, and its email hash goes on the block list (`011` FR-037 – FR-037b; `010` FR-026). Reviews stay anonymous and rating totals do not change (`011` FR-035), so it does not include `UC-070-08`.

### 4.2. Feature 5.2 — Smart Recipe Discovery & Filters (`020`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    GUEST["«actor»<br/>Guest"]
    MEMBER["«actor»<br/>Member"]

    subgraph SYS["WikiCook — Recipe Discovery & Filters"]
        direction TB
        UC020_01(["UC-020-01<br/>Search Recipes by Keyword"])
        UC020_02(["UC-020-02<br/>Filter Search Results"])
        UC020_03(["UC-020-03<br/>Hide Recipes Conflicting<br/>with Dietary Profile"])
        UC020_04(["UC-020-04<br/>Sort, Paginate & Share Results"])
        UC020_05(["UC-020-05<br/>Find Recipes by<br/>Pantry Ingredients"])
        UC020_06(["UC-020-06<br/>View Recipe Details"])
    end

    UC011_05(["UC-011-05<br/>Apply Dietary Hard Rules"])

    GUEST --- UC020_01
    GUEST --- UC020_05
    GUEST --- UC020_06
    MEMBER --- UC020_03

    UC020_02 -. "«extend»" .-> UC020_01
    UC020_04 -. "«extend»" .-> UC020_01
    UC020_03 -. "«extend»" .-> UC020_01
    UC020_03 -. "«include»" .-> UC011_05

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class GUEST,MEMBER actor
    class UC011_05 external
    classDef partial fill:#fff7e6,stroke:#d97706,stroke-width:2px,stroke-dasharray:6 3,color:#3d2a00
    classDef notbuilt fill:#f5f5f5,stroke:#9e9e9e,stroke-dasharray:2 2,color:#757575
    class UC020_05 notbuilt
```

- Filters, sorting and paging extend the keyword search; homepage quick presets ("Under 30 minutes", "Vegetarian") are a shortcut into `UC-020-02` (`020` FR-001).
- `UC-020-03` extends the search only when a signed-in Member has a dietary profile, so it is associated with Member and not with Guest (`020` US3).
- `UC-020-05` comes from Vision §5.2 (pantry matching), which spec `020` currently lists as out of scope; see Section 6.2, issue 1.
- `UC-020-06` is the shared Recipe Detail page that many other features extend; see Section 4.11. *(v3.0)* **Partial** on `main`: `GET /api/v1/recipes/{id}` returns the full recipe, but the route `/recipes/:id` shows only the reviews block of `070`; the full page with its blocks is in PR #119.
- *(v3.0)* `UC-020-05` is **Not built**: pantry matching stays a planned increment.
- *(v3.1)* `UC-020-06` is **Implemented**: `/recipes/:id` shows the full page (PR #119) with all six blocks of Section 4.11. `UC-020-05` stays **Deferred**. The calories filter of `UC-020-02` is offered now that `090` is merged (`calories` parameter of `GET /api/v1/recipes/search`).

### 4.3. Feature 5.3 — Weekly Meal Planner, Manual and AI (`030`, `031`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    MEMBER["«actor»<br/>Member"]

    subgraph SYS["WikiCook — Weekly Meal Planner"]
        direction TB
        UC030_01(["UC-030-01<br/>Fill Meal Plan Slots"])
        UC030_03(["UC-030-03<br/>Rearrange, Replace &<br/>Remove Planned Dishes"])
        UC030_04(["UC-030-04<br/>Navigate Weeks &<br/>Start an Empty Week"])
        UC030_05(["UC-030-05<br/>Send Week to Shopping List"])
        UC031_01(["UC-031-01<br/>Generate AI Weekly Meal Plan"])
        UC031_02(["UC-031-02<br/>Review, Adjust &<br/>Confirm AI Draft"])
        UC031_03(["UC-031-03<br/>Validate AI Recipe Picks"])
        UC031_04(["UC-031-04<br/>Generate Backup Draft<br/>without AI"])
        UC031_05(["UC-031-05<br/>Suggest Recipes for One Slot"])
    end

    UC011_05(["UC-011-05<br/>Apply Dietary Hard Rules"])
    UC040_02(["UC-040-02<br/>Import Ingredients from<br/>Recipe or Meal Plan"])
    LLM["«actor»<br/>LLM Service"]

    MEMBER --- UC030_01
    MEMBER --- UC030_03
    MEMBER --- UC030_04
    MEMBER --- UC030_05
    MEMBER --- UC031_01
    MEMBER --- UC031_02
    UC031_01 --- LLM

    UC030_01 -. "«include»" .-> UC011_05
    UC031_01 -. "«include»" .-> UC011_05
    UC031_05 -. "«include»" .-> UC011_05
    UC031_01 -. "«include»" .-> UC031_03
    UC031_04 -. "«extend»" .-> UC031_01
    UC031_05 -. "«extend»" .-> UC030_01
    UC030_05 -. "«include»" .-> UC040_02

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef system fill:#eeeeee,stroke:#666666,color:#222222
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class MEMBER actor
    class LLM system
    class UC011_05,UC040_02 external
    classDef partial fill:#fff7e6,stroke:#d97706,stroke-width:2px,stroke-dasharray:6 3,color:#3d2a00
```

- `UC-030-02` (Add Recipe to Plan from Detail Page) belongs to this feature but is drawn in Section 4.11 because it extends `UC-020-06`.
- `UC-031-01` always includes the hard-rule filter and the validation of every AI pick against the catalogue (`031` US1, US3). Not enough suitable recipes (`031` US4) and the fair-use limit (`031` US5) are alternative flows of `UC-031-01`.
- `UC-031-04` extends `UC-031-01` when the LLM Service fails or times out, so the user still gets a draft (`031` US6).
- `UC-031-05` extends manual slot filling with recommendations for the selected meal (`031` US7).
- *(v2.0)* `UC-030-01` and `UC-031-05` now also include `UC-011-05`, as their specifications already state: the recipe picker labels and lists last the recipes that break a hard rule, and the slot suggestions remove them (`011` FR-020; Use-Case Specifications `UC-030-01` supporting use cases, `UC-031-05` Step 2).
- `UC-031-06` (Sync Recipe Embeddings, `031` US8) is triggered by moderation and is drawn in Section 4.10.
- *(v3.0)* On `main`, `UC-030-01`, `UC-030-03`, `UC-030-04` and `UC-031-01` – `UC-031-06` are implemented, including the backup draft without AI and the cancel of a running generation (PR #145). `UC-030-05` is **Partial**: `GET /api/v1/meal-plans/{weekStart}/shopping-handoff` and the "Đi chợ" button exist, but the shopping-list import page is not on `main` (the route `/shopping-list/import` opens the shopping list; meal-plan import is in PR #119). Dishes are moved with a "Move to" menu, not by drag-and-drop.
- *(v3.1)* All eleven use cases are **Implemented**. `UC-030-02`: "Thêm vào thực đơn" is mounted on `/recipes/:id`. `UC-030-05`: "Đi chợ" opens `/shopping-list/import?weekStart=…`, which opens the meal-plan import of `UC-040-02` (PR #119). The day totals of `090` US6 are shown in the planner.

### 4.4. Feature 5.4 — Smart Shopping List (`040`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    MEMBER["«actor»<br/>Member"]

    subgraph SYS["WikiCook — Smart Shopping List"]
        direction TB
        UC040_01(["UC-040-01<br/>Manage Active Shopping List<br/>& Custom Items"])
        UC040_02(["UC-040-02<br/>Import Ingredients from Recipe<br/>or Meal Plan with Scaling<br/>& Unit Conversion"])
        UC040_03(["UC-040-03<br/>In-Store Supermarket Checklist<br/>& Aisle Organization"])
        UC040_04(["UC-040-04<br/>Offline Shopping Mode &<br/>Background Synchronization"])
        UC040_05(["UC-040-05<br/>Export, Plaintext Copy &<br/>Print Shopping List"])
    end

    UC030_05(["UC-030-05<br/>Send Week to Shopping List"])
    UC020_06(["UC-020-06<br/>View Recipe Details"])

    MEMBER --- UC040_01
    MEMBER --- UC040_03
    MEMBER --- UC040_05

    UC040_02 -. "«extend»" .-> UC020_06
    UC030_05 -. "«include»" .-> UC040_02
    UC040_04 -. "«extend»" .-> UC040_03
    UC040_05 -. "«extend»" .-> UC040_01

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class MEMBER actor
    class UC030_05,UC020_06 external
    classDef partial fill:#fff7e6,stroke:#d97706,stroke-width:2px,stroke-dasharray:6 3,color:#3d2a00
    classDef notbuilt fill:#f5f5f5,stroke:#9e9e9e,stroke-dasharray:2 2,color:#757575
    class UC040_03,UC040_05 partial
    class UC040_04 notbuilt
```

- Use-case IDs and names are unchanged from `use-case-specification.md` (`SCRUM-53`).
- `UC-040-02` is reached in two ways: from the "Add to shopping list" button on the Recipe Detail page (extends `UC-020-06`, task T048) and from a confirmed meal plan (included by `UC-030-05`).
- `UC-040-04` extends the in-store checklist when the connection is lost (`040` US4).
- *(v3.0)* On `main`: `UC-040-01` is implemented (custom items, title, archive, history and restore). `UC-040-02` is **Partial**: import from one recipe with scaling, merging, unit conversion and provenance works in the API (`POST /api/v1/shopping-lists/active/import/recipe`, `GET …/items/{clientUuid}/provenance`) and its panel exists in the frontend, but no page on `main` opens that panel until the Recipe Detail page lands; import from a meal plan is not on `main` (both in PR #119). `UC-040-03` is **Partial**: items can be ticked on the checklist, but aisle reclassification, clearing purchased items and undo are not built. `UC-040-04` (offline sync) and `UC-040-05` (copy, print) are **Not built** (`040` tasks.md, reconciliation of 03/12/2026).
- *(v3.1)* `UC-040-02` is **Implemented**: the ingredient panel of `/recipes/:id` imports one recipe at the chosen servings, and the import dialog takes a planned week (`…/import/meal-plan/preview`, `…/import/meal-plan`; PR #119). `UC-040-03` stays **Partial**: the list has two views since PR #189, by dish ("Theo món") and by aisle ("Đi chợ (gộp theo quầy)") (spec `040` US3 revised 09/12/2026, Q14, still describes the by-dish layout only), ticks are saved on the server and the progress meter works; clearing purchased items, undo and moving an item to another aisle are not built (`040` T052 – T060). `UC-040-05` is now **Partial**: "Sao chép" and "In" are in the checklist options menu; the two-column print layout is not built (`040` T071, T073). `UC-040-04` stays **Deferred** (no sync endpoint or offline queue).

### 4.5. Feature 5.5 — Hands-free Cooking Mode & Timers (`050`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    GUEST["«actor»<br/>Guest"]

    subgraph SYS["WikiCook — Hands-free Cooking Mode"]
        direction TB
        UC050_01(["UC-050-01<br/>Launch Full-Screen Cooking Mode<br/>& Keep Display Awake"])
        UC050_02(["UC-050-02<br/>Step-by-Step Cooking Navigation<br/>& Ingredient View"])
        UC050_03(["UC-050-03<br/>Manage Concurrent<br/>Kitchen Timers & Alarms"])
        UC050_04(["UC-050-04<br/>Hands-Free Voice-Assisted<br/>Cooking Navigation"])
        UC050_05(["UC-050-05<br/>Session Recovery &<br/>Interruption Protection"])
    end

    UC020_06(["UC-020-06<br/>View Recipe Details"])
    UC070_06(["UC-070-06<br/>Respond to Post-Cooking<br/>Review Prompt"])

    GUEST --- UC050_01

    UC050_01 -. "«extend»" .-> UC020_06
    UC050_01 -. "«include»" .-> UC050_02
    UC050_03 -. "«extend»" .-> UC050_02
    UC050_04 -. "«extend»" .-> UC050_02
    UC050_05 -. "«extend»" .-> UC050_01
    UC070_06 -. "«extend»" .-> UC050_02

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class GUEST actor
    class UC020_06,UC070_06 external
    classDef partial fill:#fff7e6,stroke:#d97706,stroke-width:2px,stroke-dasharray:6 3,color:#3d2a00
```

- The primary actor is Guest, as in `UC-050-01` of `use-case-specification.md`: anyone who can read a published recipe can cook it. Signed-in actors inherit the use case.
- Timers (step with a duration) and voice commands are optional behaviour inside step navigation, so they extend `UC-050-02`.
- When the cook finishes the last step, `UC-070-06` extends the session with the review prompt (`070` US6).
- *(v3.0)* Cooking Mode is a frontend feature on `main` (route `/cooking/:recipeId`, open to Guests, which resolves open issue 4): step navigation, concurrent timers, voice commands, wake lock and session recovery work. `UC-050-01` is **Partial** because recipes are read from a bundled seed of the catalogue instead of `GET /api/v1/recipes/{id}`, and Cooking Mode is started from a meal-plan slot, not from the Recipe Detail page (PR #119). The review prompt `UC-070-06` is not built.
- *(v3.1)* `UC-050-01` is **Implemented** (PR #150): Cooking Mode reads the recipe from `GET /api/v1/recipes/{id}` and is started with "Bắt đầu nấu" on `/recipes/:id`, still open to Guests.
- *(v3.2)* The review prompt `UC-070-06` is connected since PR #209. Leaving Cooking Mode returns to the Recipe Detail page, and starting it with "Bắt đầu nấu" opens full screen where the browser allows it.

### 4.6. Feature 5.6 — Community Recipe Contribution (`060`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    MEMBER["«actor»<br/>Member"]

    subgraph SYS["WikiCook — Community Recipe Contribution"]
        direction TB
        UC060_01(["UC-060-01<br/>Create Recipe with Wizard<br/>& Submit for Review"])
        UC060_02(["UC-060-02<br/>Save & Resume Draft"])
        UC060_07(["UC-060-07<br/>Propose New Ingredient"])
        UC060_04(["UC-060-04<br/>Manage My Recipes"])
        UC060_03(["UC-060-03<br/>Revise Recipe after<br/>Moderator Decision"])
        UC060_05(["UC-060-05<br/>Edit Published Recipe"])
        UC060_06(["UC-060-06<br/>Archive, Restore or<br/>Delete Recipe"])
    end

    UC100_01(["UC-100-01<br/>Moderate Recipe Submission"])

    MEMBER --- UC060_01
    MEMBER --- UC060_04

    UC060_01 -. "«include»" .-> UC060_02
    UC060_07 -. "«extend»" .-> UC060_01
    UC060_03 -. "«extend»" .-> UC060_04
    UC060_05 -. "«extend»" .-> UC060_04
    UC060_06 -. "«extend»" .-> UC060_04
    UC060_03 -. "«include»" .-> UC060_02
    UC060_05 -. "«include»" .-> UC060_02

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class MEMBER actor
    class UC100_01 external
    classDef partial fill:#fff7e6,stroke:#d97706,stroke-width:2px,stroke-dasharray:6 3,color:#3d2a00
    classDef notbuilt fill:#f5f5f5,stroke:#9e9e9e,stroke-dasharray:2 2,color:#757575
    class UC060_03,UC060_04 partial
    class UC060_05,UC060_06 notbuilt
    UC100_01 ~~~ UC060_03
```

- Submitting requires a verified email (`060` FR-001, `010` FR-006); an unverified Member can only save drafts. This is a precondition of `UC-060-01`, not a separate actor.
- The wizard always includes draft saving and auto-save (`060` US2); revising a recipe after "Revision Requested" and editing a published recipe (a revision, `060` FR-027) reopen the wizard and also include it.
- `UC-060-07` extends the ingredient step when the ingredient is not in the shared catalogue; the Moderator decides it in `UC-100-01` (`060` clarification Q3). *(v3.0)* On `main` the decision is made in a separate "Nguyên liệu đề xuất" queue (`/admin/ingredient-proposals`): approve, merge into an existing ingredient, or reject with a reason; a rejection returns the pending recipes that use it to the author as "Cần sửa".
- Revising, editing a published recipe and archiving/restoring/deleting are actions offered on the "My Recipes" page, so they extend `UC-060-04`. The decision that triggers `UC-060-03` comes from `UC-100-01` (shown unconnected because it is a state change, not a use-case relationship).
- *(v3.0)* On `main` (PR #128, #129): the wizard, drafts with local recovery, submission (`DRAFT → PENDING`; an unverified e-mail gets `403 EMAIL_NOT_VERIFIED`), withdrawal (`PENDING → DRAFT`), resubmission from `REVISION_REQUESTED` and ingredient proposals are implemented. A submitted recipe stays `PENDING` until a Moderator decides. `UC-060-03` and `UC-060-04` are **Partial**: copying a rejected recipe to a new draft and deleting, archiving or restoring a recipe are not built. `UC-060-05` (author edits a published recipe) and `UC-060-06` are **Not built**; the moderation of a pending revision exists on the Moderator side only.

### 4.7. Feature 5.7 (F-07) — Social Cooksnaps & Reviews (`070`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    GUEST["«actor»<br/>Guest"]
    MEMBER["«actor»<br/>Member"]

    subgraph SYS["WikiCook — Reviews & Cooksnaps"]
        direction TB
        UC070_04(["UC-070-04<br/>Browse, Sort &<br/>Filter Reviews"])
        UC070_07(["UC-070-07<br/>Mark Review as Helpful"])
        UC070_01(["UC-070-01<br/>Rate & Review Recipe"])
        UC070_02(["UC-070-02<br/>Upload Cooksnap Photos"])
        UC070_03(["UC-070-03<br/>Edit or Delete Own Review"])
        UC070_05(["UC-070-05<br/>Report Review or Cooksnap"])
        UC070_06(["UC-070-06<br/>Respond to Post-Cooking<br/>Review Prompt"])
        UC070_08(["UC-070-08<br/>Update Recipe<br/>Rating Summary"])
    end

    UC050_02(["UC-050-02<br/>Step-by-Step Cooking Navigation"])
    UC100_02(["UC-100-02<br/>Process Content Reports"])

    GUEST --- UC070_04
    MEMBER --- UC070_07
    MEMBER --- UC070_01
    MEMBER --- UC070_03
    MEMBER --- UC070_05

    UC070_07 -. "«extend»" .-> UC070_04
    UC070_02 -. "«extend»" .-> UC070_01
    UC070_02 -. "«extend»" .-> UC070_03
    UC070_06 -. "«extend»" .-> UC050_02
    UC070_01 -. "«extend»" .-> UC070_06
    UC070_03 -. "«extend»" .-> UC070_06
    UC070_01 -. "«include»" .-> UC070_08
    UC070_03 -. "«include»" .-> UC070_08
    UC070_05 -. "«include»" .-> UC070_08
    UC100_02 -. "«include»" .-> UC070_08

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class GUEST,MEMBER actor
    class UC050_02,UC100_02 external
```

- **Access.** Guests read every visible review and open Cooksnap photos at full size in the lightbox; "Write a review", "Hữu ích" and "Report" ask a Guest to sign in (`070` FR-017, FR-023, US4 AS5). Writing a review and posting Cooksnaps publish content, so they also need a verified email (`010` FR-006, permission matrix). Marking a review as helpful and reporting need only a signed-in Member (`070` FR-015, FR-022). *(v2.0 correction: version `0.2` also required a verified email for reporting, which no specification states.)*
- **`UC-070-01` rules.** One review per user and recipe; once a review exists, "Write a review" becomes "Edit review" (`070` FR-002, US1 AS4). The author of the recipe cannot review it (`070` FR-020), a user can submit at most 5 reviews in 10 minutes (`070` FR-021), and only a published recipe can be reviewed (`070` Edge Case 4). A review has a required 1 – 5 star rating, a comment of 10 – 2,000 characters and an optional substitution tip of up to 500 characters (`070` FR-003 – FR-005).
- **Cooksnaps.** Up to 3 photos per review, JPEG, PNG or WebP, at most 5 MB each, with EXIF data stripped (`070` FR-006 – FR-008). Every Cooksnap belongs to a review (`070` data-model, `cooksnaps.review_id`), so `UC-070-02` extends `UC-070-01` and, *new in v2.0*, also `UC-070-03`, where photos can be added or removed while editing (`070` US3 AS2 – AS3).
- **`UC-070-03`.** Only the owner can edit or delete a review (`070` US3 AS5). Deleting removes the review with its Cooksnaps, helpful votes and reports, so the user may review the recipe again later; a review hidden by moderation cannot be edited or replaced (`070` FR-011).
- **`UC-070-07` Mark Review as Helpful** *(new in v2.0)* toggles the signed-in user's "Hữu ích" vote on a review written by someone else and updates its count, which feeds the "Most helpful" sort (`070` US4 AS6, FR-012, FR-022; `POST /reviews/{reviewId}/helpful`). It extends `UC-070-04`, where the button is shown; in `v1.4` of the specifications it is Step 6 of `UC-070-04`.
- **`UC-070-05`.** Reasons `SPAM`, `OFFENSIVE`, `COPYRIGHT`, `UNSAFE`, `OTHER`; one report per user and item; not on one's own content (`070` FR-015, FR-016). When a review or Cooksnap reaches 10 open reports it is hidden automatically until a Moderator decides (`070` FR-024); that flow includes `UC-070-08`. Reports are handled by the Moderator in `UC-100-02`.
- **`UC-070-08` Update Recipe Rating Summary** *(new in v2.0, included use case)* recalculates the recipe's average rating (1 decimal) and review count from its visible reviews without changing the recipe version (`070` FR-009, FR-024, NFR-003, Edge Case 1). It is included wherever the set of visible ratings changes: a new review (`UC-070-01`), a changed rating or a deletion (`UC-070-03`), the automatic hiding (`UC-070-05`) and a Moderator hiding or restoring a review (`UC-100-02`; `100` US2 AS6). Inside `UC-070-03`, `UC-070-05` and `UC-100-02` it runs only in the flow where the visible ratings change. The rule that a recipe needs at least 3 reviews to lead the "Top rated" ranking (`070` FR-025) uses this summary and is not a separate use case.
- **`UC-070-06`.** When a signed-in cook finishes the last step in Cooking Mode, the prompt extends the cooking session (`070` US6, FR-018). Writing the review is optional ("Để sau" dismisses the prompt and creates nothing), and a cook who already reviewed the recipe gets the edit form, so *in v2.0* `UC-070-01` and `UC-070-03` extend `UC-070-06`; version `0.2` drew an unconditional «include» of `UC-070-01` (`070` US6 AS3 – AS4).
- Moderators and Administrators hide, restore or delete reviews and Cooksnaps only through `UC-100-02` (`070` RBAC matrix).
- *(v3.0)* All use cases of this feature except `UC-070-06` are implemented on `main`. `UC-070-06` is **Not built**: Cooking Mode has no end-of-session review prompt yet. Besides reviews and Cooksnaps, the API also accepts reports about a recipe and about a user (`POST /api/v1/recipes/{recipeId}/reports`, `POST /api/v1/users/{userId}/reports`), handled in `UC-100-02`; no screen sends them yet, so no use case is added.
- *(v3.1)* Unchanged status (`UC-070-06` **Deferred**). Since PR #188 (`SCRUM-130`) creating, editing and reporting reviews and Cooksnaps needs a verified e-mail (`403 EMAIL_NOT_VERIFIED`). A deleted account's reviews, ratings and Cooksnaps stay, shown as "Người dùng đã xóa" (PR #187; see 6.2, issue 8). Reports about a recipe or a user are still API-only.
- *(v3.2)* `UC-070-06` is **Implemented** (PR #209): all eight use cases of this feature are on `main`. The prompt appears once on the Recipe Detail page after cooking, not on the completion screen; the author of the recipe and Guests do not get it.

### 4.8. Feature 5.8 — Custom Recipe Collections (`080`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    MEMBER["«actor»<br/>Member"]

    subgraph SYS["WikiCook — Recipe Collections"]
        direction TB
        UC080_01(["UC-080-01<br/>Save Recipe with One Tap"])
        UC080_02(["UC-080-02<br/>Add Recipe to Collections"])
        UC080_03(["UC-080-03<br/>Create, Rename &<br/>Delete Collection"])
        UC080_04(["UC-080-04<br/>Browse Saved Recipes<br/>& Collections"])
    end

    UC020_06(["UC-020-06<br/>View Recipe Details"])

    MEMBER --- UC080_01
    MEMBER --- UC080_03
    MEMBER --- UC080_04

    UC080_01 -. "«extend»" .-> UC020_06
    UC080_02 -. "«extend»" .-> UC080_01
    UC080_03 -. "«extend»" .-> UC080_02

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class MEMBER actor
    class UC020_06 external
    classDef notbuilt fill:#f5f5f5,stroke:#9e9e9e,stroke-dasharray:2 2,color:#757575
```

- *(v3.0)* **In progress:** the whole feature is in the open PR #134 (SCRUM-99) and is not on `main`.
- *(v3.1)* **Implemented:** PR #134 was merged on 09/12/2026. Routes `/saved` and `/saved/:id`; APIs `/api/v1/saved-recipes` and `/api/v1/collections`; migration `V502__collections.sql`. The meal-planner picker can also list saved recipes (scope "collections").
- Saving is a one-tap action on the Recipe Detail page; the "Save to collection" dialog that follows it is `UC-080-02` (`080` US1, US2).
- A new collection can be created directly from that dialog, so `UC-080-03` also extends `UC-080-02`.
- Recipes taken down after being saved (`080` US5) are an alternative flow of `UC-080-04`.

### 4.9. Feature 5.9 — Nutrition & Allergen Analyzer (`090`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    GUEST["«actor»<br/>Guest"]
    ADMIN["«actor»<br/>Administrator"]

    subgraph SYS["WikiCook — Nutrition & Allergen Analyzer"]
        direction TB
        UC090_01(["UC-090-01<br/>View Nutrition per Serving"])
        UC090_04(["UC-090-04<br/>View Allergen Warnings<br/>& AI Diet Labels"])
        UC090_02(["UC-090-02<br/>Estimate Nutrition on<br/>Publication or Change"])
        UC090_03(["UC-090-03<br/>Validate AI Nutrition Estimate"])
        UC090_05(["UC-090-05<br/>Review, Recalculate &<br/>Hide Estimates"])
    end

    UC100_01(["UC-100-01<br/>Moderate Recipe Submission"])
    LLM["«actor»<br/>LLM Service"]

    GUEST --- UC090_01
    GUEST --- UC090_04
    ADMIN --- UC090_05
    UC090_02 --- LLM

    UC100_01 -. "«include»" .-> UC090_02
    UC090_02 -. "«include»" .-> UC090_03
    UC090_05 -. "«include»" .-> UC090_02

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef system fill:#eeeeee,stroke:#666666,color:#222222
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class GUEST,ADMIN actor
    class LLM system
    class UC100_01 external
    classDef notbuilt fill:#f5f5f5,stroke:#9e9e9e,stroke-dasharray:2 2,color:#757575
```

- *(v3.0)* **In progress:** `UC-090-01` – `UC-090-04` (US1 – US4) are in the open PR #143 (SCRUM-97) and are not on `main`. `UC-090-05` is **Not built**: `/admin/nutrition` on `main` is an empty slot, and PR #143 leaves US7 (and US5 – US6) to a later pull request.
- *(v3.1)* **Implemented:** PR #143 was merged on 13/12/2026; with it, US1 – US7 of `090` are on `main` (the PR title names US1 – US4, but the administrator page of US7 is included). `GET /api/v1/recipes/{id}/nutrition` and `…/allergens` feed the nutrition block, the allergen warnings and the AI diet labels on `/recipes/:id`; an estimate is requested when a recipe is published or changed (`NutritionTriggerListener`); `/admin/nutrition` (Administrator only, `/api/v1/admin/nutrition`) reviews, recalculates, hides and unhides estimates (`UC-090-05`). Allergen warnings come from the curated ingredient–allergen links, not from the LLM. Migrations `V303__recipe_nutrition.sql` and `V506__nutrition_import_outbox.sql`.

- Estimation runs once when a recipe or an approved revision is published, without blocking publication (`090` US2, US5), so it is included by the moderation use case.
- Every LLM answer is checked for plausibility before it is stored; implausible output is discarded (`090` US3).
- Allergen badges come from the curated ingredient–allergen links, not from the LLM (`090` US4, `020` clarification Q1); AI diet labels are shown separately as suggestions.
- Calories used by the search filter and the planner (`090` US6) are read by `UC-020-02` and `UC-030-01`; they are not a separate user goal.

### 4.10. Feature 5.10 — Admin Content Moderation (`100`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

```mermaid
flowchart LR
    MOD["«actor»<br/>Moderator"]
    ADMIN["«actor»<br/>Administrator"]

    subgraph SYS["WikiCook — Admin Content Moderation"]
        direction TB
        UC100_01(["UC-100-01<br/>Moderate Recipe Submission"])
        UC100_02(["UC-100-02<br/>Process Content Reports"])
        UC100_03(["UC-100-03<br/>Manage User Accounts & Roles"])
        UC100_04(["UC-100-04<br/>Manage Categories &<br/>Taxonomies"])
        UC100_05(["UC-100-05<br/>Curate Featured Recipes"])
        UC100_06(["UC-100-06<br/>View Dashboard & Audit Trail"])
    end

    UC090_02(["UC-090-02<br/>Estimate Nutrition on<br/>Publication or Change"])
    UC031_06(["UC-031-06<br/>Sync Recipe Embeddings"])
    UC070_08(["UC-070-08<br/>Update Recipe<br/>Rating Summary"])
    LLM["«actor»<br/>LLM Service"]
    EMAIL["«actor»<br/>Email Service"]

    MOD --- UC100_01
    MOD --- UC100_02
    MOD --- UC100_03
    MOD --- UC100_06
    ADMIN --- UC100_04
    ADMIN --- UC100_05
    UC100_03 --- EMAIL
    UC031_06 --- LLM

    UC100_01 -. "«include»" .-> UC090_02
    UC100_01 -. "«include»" .-> UC031_06
    UC031_06 -. "«extend»" .-> UC100_02
    UC100_02 -. "«include»" .-> UC070_08

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    classDef system fill:#eeeeee,stroke:#666666,color:#222222
    classDef external fill:#ffffff,stroke:#888888,stroke-dasharray:5 5,color:#444444
    class MOD,ADMIN actor
    class LLM,EMAIL system
    class UC090_02,UC031_06,UC070_08 external
```

- Administrator inherits `UC-100-01`, `UC-100-02`, `UC-100-03` and `UC-100-06` from Moderator (Section 2.2).
- *(v2.0)* `UC-100-03` and `UC-100-06` are now associated with **Moderator** with limited rights, as in `100` RBAC matrix, `010` FR-022 and Use-Case Specifications `v1.4`: in `UC-100-03` a Moderator can view the user list and suspend an active Member or Contributor for at most 30 days; banning, lifting a suspension or ban and changing roles stay with the Administrator. In `UC-100-06` a Moderator sees the dashboard metrics; the audit log is for Administrators only. Version `0.2` associated both use cases with Administrator only.
- When a Moderator hides or restores a reported review (including one hidden automatically after 10 reports), `UC-100-02` includes `UC-070-08` to keep the recipe's rating summary correct (`100` US2 AS6, `070` FR-009).
- When a recipe is approved, `UC-100-01` includes the nutrition estimate and the embedding update, so the AI planner can suggest the new recipe (`031` US8). When a report leads to taking a recipe down, `UC-031-06` extends `UC-100-02` to remove it from the AI index.
- Proposed ingredients from `UC-060-07` are approved or rejected inside `UC-100-01`; *(v3.0)* on `main` this happens in the separate ingredient-proposal queue (approve, merge, reject).
- *(v3.0)* All six use cases are implemented on `main` (PR #123, admin pages under `/admin`), including bulk moderation and the audit log. The «include» of `UC-090-02` is not active until `090` is merged; `UC-031-06` listens to the publish, revision-approved and archive events and a reconcile job catches up missed ones.
- *(v3.1)* With `090` merged, the «include» of `UC-090-02` is active: publishing a recipe in `UC-100-01` requests its estimate. Lifting a suspension or ban is Administrator-only (Section 2.1).
- `UC-100-03` covers role changes, suspension and banning, including the rules of `010` FR-022a and FR-023 (role hierarchy, last active Administrator, re-authentication before acting on another Administrator); the account status itself is owned by spec `010`, which sends the suspension, ban, end-of-suspension and lifted-ban emails through the Email Service (`010` FR-024a). A role change sends no email; the user sees a notice at the next sign-in or request (`UC-010-02`).

### 4.11. Cross-Feature Diagram — Recipe Detail Page (`UC-020-06`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The Recipe Detail page is the shared screen where most features meet. Duy (`SCRUM-51`) owns the page frame; the other owners fill their blocks. This diagram is the contract for which use cases start from the page.

```mermaid
flowchart LR
    GUEST["«actor»<br/>Guest"]
    MEMBER["«actor»<br/>Member"]

    UC020_06(["UC-020-06<br/>View Recipe Details"])

    UC090_01(["UC-090-01<br/>View Nutrition per Serving<br/>(Dự)"])
    UC090_04(["UC-090-04<br/>View Allergen Warnings<br/>& AI Diet Labels (Dự)"])
    UC070_04(["UC-070-04<br/>Browse, Sort & Filter<br/>Reviews (Chung)"])
    UC050_01(["UC-050-01<br/>Launch Cooking Mode<br/>(Hưng)"])
    UC080_01(["UC-080-01<br/>Save Recipe with One Tap<br/>(Hiển)"])
    UC030_02(["UC-030-02<br/>Add Recipe to Plan<br/>from Detail Page (Dự)"])
    UC040_02(["UC-040-02<br/>Import Ingredients into<br/>Shopping List (Hưng)"])
    UC070_01(["UC-070-01<br/>Rate & Review Recipe<br/>(Chung)"])

    GUEST --- UC020_06
    MEMBER --- UC030_02
    MEMBER --- UC040_02
    MEMBER --- UC070_01
    MEMBER --- UC080_01

    UC090_01 -. "«extend»" .-> UC020_06
    UC090_04 -. "«extend»" .-> UC020_06
    UC070_04 -. "«extend»" .-> UC020_06
    UC050_01 -. "«extend»" .-> UC020_06
    UC080_01 -. "«extend»" .-> UC020_06
    UC030_02 -. "«extend»" .-> UC020_06
    UC040_02 -. "«extend»" .-> UC020_06
    UC070_01 -. "«extend»" .-> UC020_06

    classDef actor fill:#e8f1fb,stroke:#2f6db5,color:#0b2545
    class GUEST,MEMBER actor
    classDef partial fill:#fff7e6,stroke:#d97706,stroke-width:2px,stroke-dasharray:6 3,color:#3d2a00
    classDef notbuilt fill:#f5f5f5,stroke:#9e9e9e,stroke-dasharray:2 2,color:#757575
```

*(v3.0)* On `main` the route `/recipes/:id` shows only the reviews block (`UC-070-04`, `UC-070-01` and the review-card use cases), which are implemented. The full page with header, ingredients, steps and the slots for the other blocks is in PR #119; until it is merged, "Add to meal plan" and the shopping-list import panel exist as components that no page mounts, and Cooking Mode is started from a meal-plan slot. Nutrition (PR #143) and Save (PR #134) are in open pull requests.

*(v3.1)* On `main` at `9153e21` the route `/recipes/:id` (`RecipeDetailPage`) shows every block of the table below: header, ingredients with the serving selector and "Thêm vào danh sách đi chợ" (`040`), steps and video, "Bắt đầu nấu" (`050`), "Thêm vào thực đơn" (`030`), "Lưu" (`080`), the nutrition block, allergen warnings and AI diet labels (`090`) and the reviews (`070`). All use cases of the diagram are Implemented.

| Page block / button | Use case | Visible to | Owner |
| :--- | :--- | :--- | :--- |
| Recipe header, ingredients, steps, serving selector | `UC-020-06` | Guest and above | Nguyễn Đức Duy |
| Nutrition block, allergen badges, AI diet labels | `UC-090-01`, `UC-090-04` | Guest and above | Nguyễn Thành Dự |
| "Add to meal plan" | `UC-030-02` | Member and above | Nguyễn Thành Dự |
| "Add to shopping list" | `UC-040-02` | Member and above | Lê Quốc Hưng |
| "Start cooking" | `UC-050-01` | Guest and above | Lê Quốc Hưng |
| "Save" / "Save to collection" | `UC-080-01` | Member and above | Mai Văn Hiển |
| Reviews and Cooksnaps section (rating summary, sort, filter, Cooksnap lightbox), "Write a review" / "Edit review", "Hữu ích", "Report" | `UC-070-04`, `UC-070-01`, `UC-070-03`, `UC-070-07`, `UC-070-05` | Read and lightbox: Guest; write, vote, report: Member (writing needs a verified email) | Trần Nguyễn Công Chung |

When a Guest presses a Member-only button, the page asks them to sign in (screen `AU08-SignInPrompt`) and returns to the same recipe afterwards; this alternative flow belongs to `UC-020-06`. *(v2.0)* The diagram shows only the use cases that start directly from the page; `UC-070-03`, `UC-070-05` and `UC-070-07` start from a review card inside the reviews block and are drawn in Section 4.7.

---

## 5. USE-CASE CATALOGUE & TRACEABILITY
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

This table is the official list of use-case IDs. Every row must have a specification in `use-case-specification.md` written by the owner in the last column; every specification there must use an ID from this table. Rows marked *(new v2.0)* were added in this version; their specifications are written under `SCRUM-71` (see 6.2, issue 6).

| UC ID | Use Case Name | Primary Actor | Vision §5 | Spec · User Story | UC Spec Owner (Jira) | Status on `main` *(v3.1)* |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- |
| `UC-010-01` | Register Account & Verify Email | Guest | 5.1 | `010` US2 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-010-02` | Sign In with Email & Password | Guest | 5.1 | `010` US1 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-010-03` | Reset Forgotten Password | Guest | 5.1 | `010` US4 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-010-04` | Sign In with Google | Guest | 5.1 | `010` US5 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-010-05` | Sign Out *(new v2.0)* | Member | 5.1 | `010` US1 AS4, FR-010 | Nguyễn Đức Duy (`SCRUM-71`) | Implemented |
| `UC-011-01` | Set Up Dietary Profile | Member | 5.1 | `011` US1 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-011-02` | Edit Public Profile & Avatar | Member | 5.1 | `011` US2 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-011-03` | Change or Set Password | Member | 5.1 | `011` US3 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-011-04` | Delete Account | Member | 5.1 | `011` US4 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-011-05` | Apply Dietary Hard Rules *(included)* | — | 5.1 | `011` US5 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-011-06` | View Public Profile *(new v2.0)* | Guest | 5.1 | `011` US2 AS6, FR-005 | Nguyễn Đức Duy (`SCRUM-71`) | Implemented |
| `UC-020-01` | Search Recipes by Keyword | Guest | 5.2 | `020` US1 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-020-02` | Filter Search Results | Guest | 5.2 | `020` US2; `090` US6 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-020-03` | Hide Recipes Conflicting with Dietary Profile | Member | 5.2 | `020` US3 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-020-04` | Sort, Paginate & Share Results | Guest | 5.2 | `020` US4 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-020-05` | Find Recipes by Pantry Ingredients | Guest | 5.2 | Vision §5.2 only *(see 6.2, issue 1)* | Nguyễn Đức Duy (`SCRUM-51`) | Deferred (planned increment) |
| `UC-020-06` | View Recipe Details | Guest | 5.2 | Shared page (`SCRUM-51`); `030` US2, `040` T048 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-030-01` | Fill Meal Plan Slots | Member | 5.3 | `030` US1, US6, US7; `090` US6 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-030-02` | Add Recipe to Plan from Detail Page | Member | 5.3 | `030` US2 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-030-03` | Rearrange, Replace & Remove Planned Dishes | Member | 5.3 | `030` US3 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-030-04` | Navigate Weeks & Start an Empty Week | Member | 5.3 | `030` US4 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-030-05` | Send Week to Shopping List | Member | 5.3 | `030` US5 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-031-01` | Generate AI Weekly Meal Plan | Member | 5.3 | `031` US1, US4, US5 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-031-02` | Review, Adjust & Confirm AI Draft | Member | 5.3 | `031` US2 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-031-03` | Validate AI Recipe Picks *(included)* | — | 5.3 | `031` US3 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-031-04` | Generate Backup Draft without AI | Member | 5.3 | `031` US6 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-031-05` | Suggest Recipes for One Slot | Member | 5.3 | `031` US7 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-031-06` | Sync Recipe Embeddings *(included / extending)* | — | 5.3 | `031` US8 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-040-01` | Manage Active Shopping List & Custom Items | Member | 5.4 | `040` US1 | Lê Quốc Hưng (`SCRUM-53`) | Implemented |
| `UC-040-02` | Import Ingredients from Recipe or Meal Plan with Scaling & Unit Conversion | Member | 5.4 | `040` US2 | Lê Quốc Hưng (`SCRUM-53`) | Implemented |
| `UC-040-03` | In-Store Supermarket Checklist & Aisle Organization | Member | 5.4 | `040` US3 | Lê Quốc Hưng (`SCRUM-53`) | Partial — by-dish and by-aisle views, ticks saved; clear, undo, aisle change not built |
| `UC-040-04` | Offline Shopping Mode & Background Synchronization | Member | 5.4 | `040` US4 | Lê Quốc Hưng (`SCRUM-53`) | Deferred |
| `UC-040-05` | Export, Plaintext Copy & Print Shopping List | Member | 5.4 | `040` US5 | Lê Quốc Hưng (`SCRUM-53`) | Partial — copy (grouped by dish) and print; two-column print layout not built |
| `UC-050-01` | Launch Full-Screen Cooking Mode & Keep Display Awake | Guest | 5.5 | `050` US1 | Lê Quốc Hưng (`SCRUM-53`) | Implemented |
| `UC-050-02` | Step-by-Step Cooking Navigation & Ingredient View | Guest | 5.5 | `050` US2 | Lê Quốc Hưng (`SCRUM-53`) | Implemented |
| `UC-050-03` | Manage Concurrent Kitchen Timers & Alarms | Guest | 5.5 | `050` US3 | Lê Quốc Hưng (`SCRUM-53`) | Implemented |
| `UC-050-04` | Hands-Free Voice-Assisted Cooking Navigation | Guest | 5.5 | `050` US4 | Lê Quốc Hưng (`SCRUM-53`) | Implemented |
| `UC-050-05` | Session Recovery & Interruption Protection | Guest | 5.5 | `050` US5 | Lê Quốc Hưng (`SCRUM-53`) | Implemented |
| `UC-060-01` | Create Recipe with Wizard & Submit for Review | Member | 5.6 | `060` US1 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-060-02` | Save & Resume Draft | Member | 5.6 | `060` US2 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-060-03` | Revise Recipe after Moderator Decision | Member | 5.6 | `060` US3 | Nguyễn Đức Duy (`SCRUM-51`) | Partial — resubmit, withdraw; copy/delete not built |
| `UC-060-04` | Manage My Recipes | Member | 5.6 | `060` US4 | Nguyễn Đức Duy (`SCRUM-51`) | Partial — tabs, resume, withdraw; delete/archive/restore not built |
| `UC-060-05` | Edit Published Recipe | Member | 5.6 | `060` US5 | Nguyễn Đức Duy (`SCRUM-51`) | Deferred |
| `UC-060-06` | Archive, Restore or Delete Recipe | Member | 5.6 | `060` US6 | Nguyễn Đức Duy (`SCRUM-51`) | Deferred |
| `UC-060-07` | Propose New Ingredient | Member | 5.6 | `060` US1 scenario 4, FR-006, FR-007, clarification Q3 | Nguyễn Đức Duy (`SCRUM-51`) | Implemented |
| `UC-070-01` | Rate & Review Recipe | Member | 5.7 | `070` US1 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-070-02` | Upload Cooksnap Photos | Member | 5.7 | `070` US2 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-070-03` | Edit or Delete Own Review | Member | 5.7 | `070` US3 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-070-04` | Browse, Sort & Filter Reviews | Guest | 5.7 | `070` US4 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-070-05` | Report Review or Cooksnap | Member | 5.7 | `070` US5 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-070-06` | Respond to Post-Cooking Review Prompt | Member | 5.7 | `070` US6 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented *(v3.2)* |
| `UC-070-07` | Mark Review as Helpful *(new v2.0)* | Member | 5.7 | `070` US4 AS6, FR-022 | Nguyễn Đức Duy (`SCRUM-71`) | Implemented |
| `UC-070-08` | Update Recipe Rating Summary *(included; new v2.0)* | — | 5.7 | `070` FR-009, FR-024, FR-025; US1 AS3, US3 AS3 – AS4, US5 AS6 | Nguyễn Đức Duy (`SCRUM-71`) | Implemented |
| `UC-080-01` | Save Recipe with One Tap | Member | 5.8 | `080` US1 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-080-02` | Add Recipe to Collections | Member | 5.8 | `080` US2 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-080-03` | Create, Rename & Delete Collection | Member | 5.8 | `080` US3 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-080-04` | Browse Saved Recipes & Collections | Member | 5.8 | `080` US4, US5 | Mai Văn Hiển (`SCRUM-50`) | Implemented |
| `UC-090-01` | View Nutrition per Serving | Guest | 5.9 | `090` US1 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-090-02` | Estimate Nutrition on Publication or Change *(included)* | — | 5.9 | `090` US2, US5 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-090-03` | Validate AI Nutrition Estimate *(included)* | — | 5.9 | `090` US3 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-090-04` | View Allergen Warnings & AI Diet Labels | Guest | 5.9 | `090` US4 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-090-05` | Review, Recalculate & Hide Estimates | Administrator | 5.9 | `090` US7 | Nguyễn Thành Dự (`SCRUM-52`) | Implemented |
| `UC-100-01` | Moderate Recipe Submission | Moderator | 5.10 | `100` US1 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-100-02` | Process Content Reports | Moderator | 5.10 | `100` US2 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-100-03` | Manage User Accounts & Roles | Moderator *(suspend only)*; Administrator | 5.10 | `100` US3; `010` US3, FR-022 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-100-04` | Manage Categories & Taxonomies | Administrator | 5.10 | `100` US4 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-100-05` | Curate Featured Recipes | Administrator | 5.10 | `100` US5 | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |
| `UC-100-06` | View Dashboard & Audit Trail | Moderator *(dashboard only)*; Administrator | 5.10 | `100` US6, RBAC matrix | Trần Nguyễn Công Chung (`SCRUM-54`) | Implemented |

**Totals:** 68 use cases (64 in `v0.2` plus 4 new in `v2.0`; none added in `v3.0`) — Mai Văn Hiển 13, Nguyễn Đức Duy 17 (13 + the 4 new use cases under `SCRUM-71`), Nguyễn Thành Dự 16, Lê Quốc Hưng 10, Trần Nguyễn Công Chung 12. Feature split: `010` 5, `011` 6, `020` 6, `030` 5, `031` 6, `040` 5, `050` 5, `060` 7, `070` 8, `080` 4, `090` 5, `100` 6. Use cases marked *(included)* have no primary actor because they only run inside another use case; their specification is written at the Brief level with a "Trigger" instead of a primary actor and linked from the base use cases.

*(v3.0)* **Status on `main`** (08/12/2026, `d580fbb`; legend in Section 1.2): 45 Implemented, 8 Partial, 8 In progress, 7 Not built. By feature: `010`, `011`, `031`, `100` fully implemented; `020` 4 of 6; `030` 3 of 5; `040` 1 of 5; `050` 4 of 5; `060` 3 of 7; `070` 7 of 8; `080` and `090` in open pull requests (except `UC-090-05`, not built).

*(v3.1)* **Status on `main`** (16/12/2026, `9153e21`): **59 Implemented, 4 Partial, 5 Deferred**. By feature: `010`, `011`, `030`, `031`, `050`, `080`, `090` and `100` fully implemented; `020` 5 of 6 (`UC-020-05` deferred); `040` 2 of 5 (`UC-040-03`, `UC-040-05` partial, `UC-040-04` deferred); `060` 3 of 7 (`UC-060-03`, `UC-060-04` partial, `UC-060-05`, `UC-060-06` deferred); `070` 7 of 8 (`UC-070-06` deferred).

*(v3.2)* **Status on the RC candidate** (25/12/2026, `89d5e8e`): **60 Implemented, 4 Partial, 4 Deferred**. As in `v3.1`, except that `070` is now fully implemented (8 of 8).

---

## 6. COVERAGE CHECK & OPEN ISSUES
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 6.1. Coverage
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Vision features.** All ten features of Vision §5 have a diagram in Section 4 (5.1 → 4.1, …, 5.10 → 4.10) and at least four use cases in Section 5.

**PA4 Part E groups.** `F-01` (specs `010`, `011`) is covered by `UC-010-01` – `UC-010-05` and `UC-011-01` – `UC-011-06` (11 use cases, Section 4.1); `F-07` (spec `070`) by `UC-070-01` – `UC-070-08` (8 use cases, Section 4.7). Every user story, every endpoint group of the three `contracts/openapi.yaml` files that a user starts, and every permission row of the `010` permission matrix and the `070` RBAC matrix maps to one of these use cases or to `UC-100-02` / `UC-100-03` (moderation, suspension, bans, roles).

**Specification user stories.** Every user story of the twelve specifications maps to a use case; user stories that describe a system rule or an exception rather than a separate user goal are covered as an included use case, an alternative flow or the actor generalization:

| Spec | User stories | Covered by |
| :---: | :---: | :--- |
| `010` | 5 | `UC-010-01` – `05` (US1 → `02` and `05`); US3 (role-based access) by Section 2.2, the permission checks inside each use case and `UC-100-03` |
| `011` | 5 | `UC-011-01` – `06` (US2 → `02` and `06`) |
| `020` | 4 | `UC-020-01` – `04` |
| `030` | 7 | `UC-030-01` – `05`; US6 (unavailable recipes) and US7 (phone, lost connection) as alternative flows of `UC-030-01` |
| `031` | 8 | `UC-031-01` – `06`; US4 (not enough recipes) and US5 (fair-use limit) as alternative flows of `UC-031-01` |
| `040` | 5 | `UC-040-01` – `05` |
| `050` | 5 | `UC-050-01` – `05` |
| `060` | 6 | `UC-060-01` – `07` |
| `070` | 6 | `UC-070-01` – `08` (US4 → `04` and `07`; rating aggregation FR-009, FR-024 → `08`, included by `01`, `03`, `05` and `UC-100-02`) |
| `080` | 5 | `UC-080-01` – `04`; US5 (recipes no longer available) as an alternative flow of `UC-080-04` |
| `090` | 7 | `UC-090-01` – `05`; US6 (calories for search and planner) inside `UC-020-02` and `UC-030-01` |
| `100` | 6 | `UC-100-01` – `06` |

**Implementation coverage *(v3.0)*.** The final product on `main` realizes 45 use cases completely and 8 partly; 8 are in open pull requests (`080` in PR #134, `UC-090-01` – `04` in PR #143) and 7 are not built (`UC-020-05`, `UC-040-04`, `UC-040-05`, `UC-060-05`, `UC-060-06`, `UC-070-06`, `UC-090-05`). The status of each use case is in Section 5; open issue 10 lists what is carried over.

**Implementation coverage *(v3.1)*.** On `main` at `9153e21` the final product realizes 59 use cases completely and 4 partly (`UC-040-03`, `UC-040-05`, `UC-060-03`, `UC-060-04`); 5 are deferred (`UC-020-05`, `UC-040-04`, `UC-060-05`, `UC-060-06`, `UC-070-06`). Use-Case Specifications `v3.1`, Section 0, traces each use case to its screen, API and test evidence.

**Implementation coverage *(v3.2)*.** On the RC candidate `89d5e8e` the final product realizes 60 use cases completely and 4 partly (`UC-040-03`, `UC-040-05`, `UC-060-03`, `UC-060-04`); 4 are deferred (`UC-020-05`, `UC-040-04`, `UC-060-05`, `UC-060-06`).

**Old internal user stories.** The Sprint 3 plan in `project-plan.md` listed only US-01 – US-07. The model keeps all of them and adds the three features they did not cover:

| Old user story | Use cases |
| :--- | :--- |
| US-01 Register, sign in, set up dietary profile | `UC-010-01` – `05`, `UC-011-01` |
| US-02 Find recipes by ingredients at hand | `UC-020-01` – `05` |
| US-03 AI weekly meal plan | `UC-031-01` – `06` (manual planner `UC-030-01` – `05` as fallback) |
| US-04 Shopping list with merged ingredients | `UC-040-01` – `05` |
| US-05 Publish a recipe | `UC-060-01` – `07` |
| US-06 Hands-free cooking mode | `UC-050-01` – `05` |
| US-07 Moderate recipes and manage categories | `UC-100-01` – `06` |
| *(not covered before)* Reviews & Cooksnaps, Collections, Nutrition | `UC-070-01` – `08`, `UC-080-01` – `04`, `UC-090-01` – `05` |

### 6.2. Open Issues
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT); Lê Quốc Hưng (LqHung06), issue 6 status in `v2.0.1` and `v2.0.2`*

Issues 1 – 5 were raised in `v0.1` for the freeze of 02/11/2026; their status is updated to 13/11/2026. Issues 6 – 9 come from the `v2.0` self-audit (`SCRUM-70`). They concern other documents or specifications and do not block this model. The status of issue 6 was updated on 19/11/2026 (`v2.0.1`), after the Use-Case Specifications `v2.0` were merged, and on 20/11/2026 (`v2.0.2`), after `UC-100-02` was aligned. *(v3.0, 08/12/2026)* Issues 4, 7 and 9 are resolved against the final product and issue 10 is added. *(v3.1, 16/12/2026)* Issue 8 is resolved and the status of issue 10 is updated. *(v3.2, 25/12/2026)* The status of issue 10 is updated again.

| # | Issue | Proposal | Owner | Status (13/11) |
| :---: | :--- | :--- | :--- | :--- |
| 1 | Vision §5.2 promises pantry matching ("find recipes by the ingredients in my fridge", old US-02), but spec `020` lists it as out of scope, so `UC-020-05` has no functional requirements yet. | Keep `UC-020-05` in the model and write it at the Brief level, marked as a planned increment; state the same in Vision §5.2 during `SCRUM-60`. | Nguyễn Đức Duy (PO) | **Resolved** — `UC-020-05` written at Brief level in UC Spec v1.1; Vision §5.2 marks pantry matching as a planned increment (`SCRUM-60`, Vision v2.0). |
| 2 | Vision §5.11 refers to a specification `101-admin-analytics` that does not exist; analytics and the audit trail are `100` US6. | Map 5.10 to `100` only (`UC-100-06`) and correct §5.11 in `SCRUM-60`. | Nguyễn Đức Duy | **Resolved** — Vision §5.11 maps 5.10 to `100-admin-moderation` only (`SCRUM-60`, Vision v2.0). |
| 3 | `UC-020-06` View Recipe Details has no user story in `020` (detail content is out of scope there), although `SCRUM-51` assigns the page frame to Duy. | Specify it in `SCRUM-51` from the blocks agreed in Section 4.11; each block owner confirms their row of the table. | Nguyễn Đức Duy, all owners | **Resolved** — specified as `UC-020-06` with extension points `EP-1` – `EP-6` (UC Spec §6); owners confirm their rows (UC Spec `OQ-020-03`). |
| 4 | `UC-050-01` uses Guest as primary actor (as in `SCRUM-53`); spec `050` should confirm that cooking mode needs no account. | Hưng confirms; if sign-in is required, change the association to Member. | Lê Quốc Hưng | **Resolved** *(v3.0, 08/12/2026)* — the final product opens Cooking Mode at `/cooking/:recipeId` without sign-in (outside `RequireAuth` in `routes.tsx`), so Guest is correct. |
| 5 | Included use cases (`UC-011-05`, `UC-031-03`, `UC-031-06`, `UC-090-02`, `UC-090-03`) have no human primary actor. | Write them at the Brief level with "Trigger" instead of "Primary Actor"; the reviewer of each owner checks consistency. | Hiển, Dự | **Resolved** — Use-Case Specifications `v1.4` write all five with a Trigger instead of a primary actor. The new included use case `UC-070-08` follows the same rule (issue 6). |
| 6 | The four use cases added in `v2.0` (`UC-010-05`, `UC-011-06`, `UC-070-07`, `UC-070-08`) have no specification yet. In Use-Case Specifications `v1.4` their behaviour sits inside other use cases: Sign Out is `AF 2.13` of `UC-010-02`, the public profile is Step 10 and `AF 2.6` of `UC-011-02`, the helpful vote is Step 6 of `UC-070-04`, and the rating recalculation is repeated in `UC-070-01`, `UC-070-03`, `UC-070-05` and `UC-100-02`. | Under `SCRUM-71`, add the four specifications (`UC-070-08` with a Trigger, as in issue 5) and replace the moved steps by references; also reflect the changed relations of Section 4 (`UC-070-06` extended by `UC-070-01` / `UC-070-03`, `UC-070-02` extending `UC-070-03`, `UC-011-05` included by `UC-030-01` and `UC-031-05`, Moderator on `UC-100-03` and `UC-100-06`). | Nguyễn Đức Duy (`SCRUM-71`) | **Resolved** (19/11/2026; last point 20/11/2026) — Use-Case Specifications `v2.0` (`SCRUM-71`, 18/11/2026) specify the four use cases (`UC-070-08` with a Trigger), replace the moved steps of `UC-010-02`, `UC-011-02`, `UC-070-04` and the recalculation of `UC-070-01`, `UC-070-03`, `UC-070-05` by references, and state the changed relations of Section 4. The last point, `UC-100-02` (specification Section 13), was aligned on 20/11/2026: it now includes `UC-070-08` (`SCRUM-71`, PR #109). |
| 7 | Vision §8 (Traceability to the Use-Case Model) lists `UC-070-01` – `UC-070-06` and `UC-010` / `UC-011` use cases only up to `v0.2` of this model. | Add `UC-010-05`, `UC-011-06`, `UC-070-07` and `UC-070-08` to Vision §8 at its next revision. | Nguyễn Đức Duy (PO) | **Resolved** *(v3.0, 08/12/2026)* — Vision `v3.0` (`SCRUM-109`) lists the 68 use cases in §5.11, §8.1 and §8.2. |
| 8 | The specifications disagree on the Cooksnaps of a deleted account: `011` FR-031 lists Cooksnaps among the data that is deleted, while `070` Edge Case 5 keeps them visible with the author shown as "Người dùng đã xóa". Reviews and ratings are kept in both. | Clarify in `011` or `070` (`/speckit-clarify`). The model is not affected: `UC-011-04` does not change the rating summary either way, so it does not include `UC-070-08`. | Mai Văn Hiển, Trần Nguyễn Công Chung | ~~**Open**~~ **Resolved** *(v3.1, 16/12/2026)* — PO decision on PR #151 (09/12/2026), accepted by Mai Văn Hiển for `011`: Cooksnaps are kept with their photos and shown as "Người dùng đã xóa". Spec `011` FR-031 and FR-035 were changed on 09/12/2026 and the code on 15/12/2026 (PR #187, `SCRUM-124`): `cooksnaps.user_id` is set to `NULL` (`V501`, `ON DELETE SET NULL`) and the delete screen lists Cooksnaps among the data kept. Spec `070` Edge Case 5 already says the same. |
| 9 | `UC-070-02` extends `UC-070-01` and `UC-070-03` because every Cooksnap belongs to a review (`070` data-model, `cooksnaps.review_id`), but `cooksnaps.review_id` is marked in the `070` data model as a proposed addition not yet in `full-schema.md` §4.9. | Add the column to the full schema when `070` is implemented in Sprint 04 Part E. If it is dropped, revisit the two «extend» relations. | Trần Nguyễn Công Chung | **Resolved** *(v3.0, 08/12/2026)* — `cooksnaps.review_id` is `NOT NULL` with `ON DELETE CASCADE` in `V501__community.sql` and is listed in `full-schema.md`; the two «extend» relations stay. |
| 10 | *(v3.0)* The final product does not realize every modelled use case: `080` and `UC-090-01` – `04` are in open pull requests (#134, #143); the full Recipe Detail page and the meal-plan import into the shopping list are in PR #119; `UC-020-05`, `UC-040-04`, `UC-040-05`, `UC-060-05`, `UC-060-06`, `UC-070-06` and `UC-090-05` are not built; `UC-020-06`, `UC-030-02`, `UC-030-05`, `UC-040-02`, `UC-040-03`, `UC-050-01`, `UC-060-03` and `UC-060-04` are partial. | Keep all 68 use cases in the model with their status (Section 5) instead of deleting them, so the specifications and Spec Kit stay traceable; update the status when the pull requests are merged or the work is dropped. | Nguyễn Đức Duy (PO), feature owners | **Open** — *(v3.1, 16/12/2026)* PR #119, #134, #143 and #150 are merged; 4 use cases stay Partial (`UC-040-03`, `UC-040-05`, `UC-060-03`, `UC-060-04`) and 5 Deferred (`UC-020-05`, `UC-040-04`, `UC-060-05`, `UC-060-06`, `UC-070-06`). They are kept in the model as planned increments. *(v3.2, 25/12/2026)* `UC-070-06` is implemented (PR #209), so 4 stay Deferred. |
