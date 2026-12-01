# Sprint 05 Report — WikiCook
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

- **Course** CS300 / CSC13002 — Introduction to Software Engineering
- **Assignment** PA5-2026, Group 05
- **Version** 0.1 — Planning baseline and verified Jira backlog
- **Snapshot** 01/12/2026 (ICT)

## Document Responsibility and Revision History
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

| Date | Version | Scope | Issue |
| --- | --- | --- | --- |
| 01/12/2026 | 0.1 | Initialized Sections 1 and 2.1 from the PA5 assignment plan, Jira backlog and GitHub baseline. | [SCRUM-91](https://wikicook.atlassian.net/browse/SCRUM-91) |

## 1. Sprint 05 Overview and Jira Backlog
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

### 1.1. Goal and Acceptance Scope
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

Prepare an integrated release candidate for WikiCook's final product demo, execute and report the functional tests, complete the team reflection, and assemble the final PA1–PA5 submission. The PA5 brief lists 130 points in its section headings and 160 in its grading criteria. The Scrum Master and Product Owner will confirm the scoring, submission deadline and demo schedule with the TA.

All ten functional groups stay in the acceptance matrix. Prioritize delivery by dependency and track each requirement from Vision through use case, acceptance criteria, PR and test evidence on the release candidate. Record any proposed deferral for TA confirmation.

| Group | Planning baseline and acceptance evidence | Jira |
| --- | --- | --- |
| `010/011` Authentication, roles and dietary profile | Confirm re-authentication, password management, account closure and CSP around the existing sign-in and profile flows. | `SCRUM-100` |
| `020` Search and recipe detail | Find a published recipe by keyword and open its detail page, including after moderation publishes a new recipe. | `SCRUM-101`, `SCRUM-105` |
| `030/031` Manual and AI meal planning | Create or save a plan, enforce dietary constraints, exercise the AI fallback and verify the shopping-list handoff. | `SCRUM-103`, `SCRUM-108` |
| `040` Shopping list | Import ingredients from a meal plan and verify the resulting list on the integrated build. | `SCRUM-101`, `SCRUM-108` |
| `050` Cooking Mode | Open Cooking Mode from recipe detail and verify navigation, timers and browser fallbacks. | `SCRUM-106` |
| `060` Recipe contribution | An active account can save and recover a draft. Submission requires verified email and sends the recipe to moderation. | `SCRUM-93`, `SCRUM-94` |
| `070` Reviews and Cooksnaps | Verify review submission and image persistence after an app restart. Confirm report resolution updates the visible rating summary. | `SCRUM-95`, `SCRUM-101`, `SCRUM-107` |
| `080` Collections | Save, reopen and manage recipe collections from the integrated recipe detail page. | `SCRUM-99` |
| `090` Nutrition and allergens | Verify nutrition per serving, invalid output and fallback behavior. Keep profile-based allergen warnings separate from AI labels. | `SCRUM-97`, `SCRUM-98`, `SCRUM-105` |
| `100` Moderation | Review and integrate the existing admin implementation. Verify access by role, publication/reindexing, report resolution and rating recomputation. | `SCRUM-95`, `SCRUM-96` |

The repository baseline is [`main @ da8ed04`](https://github.com/ThanhDu14/WikiCook/commit/da8ed04a018bd4a0c6170af392dcde3fb059db38). [PR #123](https://github.com/ThanhDu14/WikiCook/pull/123) contains the moderation implementation and is open for review. [Draft PR #119](https://github.com/ThanhDu14/WikiCook/pull/119) has merge conflicts. Extract the recipe detail API and page first, followed by the shopping-list import work required for the demo. The first integration check is draft → submit → moderate → search → open recipe detail. Confirm it on a clean Compose stack, then add the collections, nutrition and shopping-list handoffs.

### 1.2. Jira Backlog and Schedule
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

The [WikiCook - PA5 sprint backlog](https://wikicook.atlassian.net/issues/?jql=project%20%3D%20SCRUM%20AND%20sprint%20%3D%2038%20ORDER%20BY%20key%20ASC) contains **27 issues**, `SCRUM-91`–`SCRUM-117`. On 01/12/2026, the Jira entries matched the assignment plan for summary, assignee, due date and reviewers named in the issue descriptions. The issue start-date field was empty for all 27 items. Jira showed `SCRUM-91` in **In Review**, `SCRUM-92` in **In Progress** and the other 25 items in **To Do**.

The Jira sprint is active. Jira records its start as **1 December 2026 at 14:43 ICT** and its current scheduled end as **11 December 2026 at 15:11 ICT**. The internal plan has closeout work through 13 December, and Five issues have due dates on 12 or 13 December (`SCRUM-111`, `SCRUM-112`, `SCRUM-113`, `SCRUM-116` and `SCRUM-117`). Confirm the closeout schedule with the team and keep the course submission deadline separate from Jira's sprint end.

| Issue | Summary | Assignee | Reviewer(s) | Due date |
| --- | --- | --- | --- | --- |
| [SCRUM-91](https://wikicook.atlassian.net/browse/SCRUM-91) | `[Ceremony]` Organize Sprint 5 Planning & Establish PA5 Jira Backlog | Lê Quốc Hưng | Nguyễn Đức Duy | 01/12/2026 |
| [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92) | `[Management]` Reconcile Off-Jira Work & Spec Kit Artifacts with the Code | Lê Quốc Hưng | Nguyễn Đức Duy | 05/12/2026 |
| [SCRUM-93](https://wikicook.atlassian.net/browse/SCRUM-93) | `[Implementation]` Spec Kit Refresh & Backend: `060` Recipe Wizard, Drafts & Submit (US1, US2) | Nguyễn Đức Duy | Mai Văn Hiển | 07/12/2026 |
| [SCRUM-94](https://wikicook.atlassian.net/browse/SCRUM-94) | `[Implementation]` Frontend: `060` Recipe Wizard, Draft Autosave & My Recipes | Lê Quốc Hưng | Nguyễn Đức Duy | 08/12/2026 |
| [SCRUM-95](https://wikicook.atlassian.net/browse/SCRUM-95) | `[Integration]` Review and Integrate PR #123: Moderation, Publish & Reports | Trần Nguyễn Công Chung | Mai Văn Hiển | 07/12/2026 |
| [SCRUM-96](https://wikicook.atlassian.net/browse/SCRUM-96) | `[Integration]` Validate Admin UI and Connect Recipe Contribution | Nguyễn Đức Duy | Lê Quốc Hưng | 08/12/2026 |
| [SCRUM-97](https://wikicook.atlassian.net/browse/SCRUM-97) | `[Implementation]` Spec Kit and Backend for 090 Nutrition and Allergens | Nguyễn Thành Dự | Lê Quốc Hưng | 07/12/2026 |
| [SCRUM-98](https://wikicook.atlassian.net/browse/SCRUM-98) | `[Implementation]` Frontend: `090` Nutrition Panel, Allergen Warnings & Diet Labels | Nguyễn Thành Dự | Trần Nguyễn Công Chung | 08/12/2026 |
| [SCRUM-99](https://wikicook.atlassian.net/browse/SCRUM-99) | `[Implementation]` Spec Kit & Full-Stack: `080` Bookmarks & Custom Collections | Mai Văn Hiển | Nguyễn Thành Dự | 08/12/2026 |
| [SCRUM-100](https://wikicook.atlassian.net/browse/SCRUM-100) | `[Implementation]` Close `010/011` Gaps: Re-auth, Password Change/Set, Account Deletion & CSP | Mai Văn Hiển | Lê Quốc Hưng | 06/12/2026 |
| [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101) | `[DevOps]` Integrate Recipe Detail and Shopping Import, Verify Compose & Tag RCs | Nguyễn Thành Dự | Mai Văn Hiển | 10/12/2026 |
| [SCRUM-102](https://wikicook.atlassian.net/browse/SCRUM-102) | `[Testing]` Author PA5 Test Plan & Smoke Checklist (Objectives, Scope, Environment, Schedule, Entry/Exit) | Trần Nguyễn Công Chung | Nguyễn Thành Dự | 02/12/2026 |
| [SCRUM-103](https://wikicook.atlassian.net/browse/SCRUM-103) | `[Testing]` Test Cases & Execution: `UC-031-01` AI Weekly Meal Plan (AI) | Lê Quốc Hưng | Nguyễn Thành Dự | 11/12/2026 |
| [SCRUM-104](https://wikicook.atlassian.net/browse/SCRUM-104) | `[Testing]` Test Cases & Execution: `UC-010-01` Register Account & Verify Email | Nguyễn Đức Duy | Mai Văn Hiển | 11/12/2026 |
| [SCRUM-105](https://wikicook.atlassian.net/browse/SCRUM-105) | `[Testing]` Search UC-020-01 and Verify AI Nutrition 090 | Mai Văn Hiển | Nguyễn Đức Duy (020), Nguyễn Thành Dự (090) | 11/12/2026 |
| [SCRUM-106](https://wikicook.atlassian.net/browse/SCRUM-106) | `[Testing]` Test Cases & Execution: `UC-050-01` Full-Screen Cooking Mode | Trần Nguyễn Công Chung | Lê Quốc Hưng | 11/12/2026 |
| [SCRUM-107](https://wikicook.atlassian.net/browse/SCRUM-107) | `[Testing]` Test Cases & Execution: `UC-070-01` Rate & Review Recipe | Nguyễn Thành Dự | Trần Nguyễn Công Chung | 11/12/2026 |
| [SCRUM-108](https://wikicook.atlassian.net/browse/SCRUM-108) | `[Testing]` Run Bug Bash, Consolidate Test Execution, Bug Report & Test Summary | Trần Nguyễn Công Chung | Nguyễn Đức Duy | 11/12/2026 |
| [SCRUM-109](https://wikicook.atlassian.net/browse/SCRUM-109) | `[Documentation]` Finalize Vision, Proposal, Use-Case Model & Specification to Final Product | Nguyễn Đức Duy | Trần Nguyễn Công Chung | 11/12/2026 |
| [SCRUM-110](https://wikicook.atlassian.net/browse/SCRUM-110) | `[Architecture]` Lead Contract Freeze; Finalize Architecture, C4, Deployment & Schema to Final Code | Mai Văn Hiển | Nguyễn Thành Dự | 11/12/2026 |
| [SCRUM-111](https://wikicook.atlassian.net/browse/SCRUM-111) | `[Demo]` Write Final Demo Script, Assign Presenters & Run Three Rehearsals | Nguyễn Đức Duy | Lê Quốc Hưng | 12/12/2026 |
| [SCRUM-112](https://wikicook.atlassian.net/browse/SCRUM-112) | `[Documentation]` Compile Reflective Report (Team, Spec Kit, AI, SDLC, Individual) | Mai Văn Hiển | Nguyễn Đức Duy | 12/12/2026 |
| [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) | `[Compliance]` Compile Final AI Usage Report & 5-Member AI Log Check | Nguyễn Đức Duy | Trần Nguyễn Công Chung | 12/12/2026 |
| [SCRUM-114](https://wikicook.atlassian.net/browse/SCRUM-114) | `[Ceremony]` Conduct & Document Weekly Scrum Standups 01 & 02 | Lê Quốc Hưng | Nguyễn Đức Duy | 08/12/2026 |
| [SCRUM-115](https://wikicook.atlassian.net/browse/SCRUM-115) | `[Ceremony]` Conduct Sprint 5 Review & Retrospective; Finalize Sprint Report, Project Plan & Management Docs | Lê Quốc Hưng | Trần Nguyễn Công Chung | 11/12/2026 |
| [SCRUM-116](https://wikicook.atlassian.net/browse/SCRUM-116) | `[QA]` Final QA Audit of PA1–PA5 Package, Document Consistency & Demo Readiness | Trần Nguyễn Công Chung | Lê Quốc Hưng | 12/12/2026 |
| [SCRUM-117](https://wikicook.atlassian.net/browse/SCRUM-117) | `[Release]` Prepare PDF Pipeline, Export Git Log & Package `PA5-Group05.zip` | Nguyễn Thành Dự | Mai Văn Hiển | 13/12/2026 |

## 2. Scrum Meetings
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

### 2.1. Meeting 1 — Sprint 05 Planning
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

- **Planned slot** 30 November 2026, 20:00 ICT, per the team assignment.
- **Meeting record** Pending confirmation from the Scrum Master. The actual time, meeting channel, attendance and decisions are awaiting source notes.

#### Planning Agenda and Proposed Milestones
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

| Topic | Planning baseline for confirmation |
| --- | --- |
| Scope | Confirm acceptance for each of the ten groups and identify any proposed deferral for discussion with the TA. Review the GitHub baseline and the integration work in PRs #123 and #119. |
| Contract freeze (02/12, 22:00 ICT) | Hiển leads the review of the editor, collections, nutrition, recipe detail and import contracts. Confirm the publication event and endpoint handoffs. |
| Integration day (06/12) | Run on clean Compose fixtures. Verify submission, moderation, search and recipe detail first, then run the remaining demo handoffs. |
| Code freeze (08/12, 23:59 ICT) | Recheck the integrated demo and testing status. Tag the first release candidate on 09/12 and use Bug Bash findings to prioritize fixes. |
| Internal ready gate (11/12) | Confirm RC testing, regressions and the packaging dry run. Review and Retrospective are planned for 20:00 ICT. Package QA and rehearsal continue on 12/12, with 13/12 as the internal submission target. |
| Part A testing | Plan at least ten manual cases per core use case (50 minimum). Start on suitable builds and confirm on the RC. Add integrated nutrition verification and smoke coverage. Link failed cases to actual Jira keys. |
| Part B demo | Target 15 minutes. Hưng introduces the product. Hưng, Duy and Chung show contribution and publication; Hiển, Dự and Duy show meal preparation; Hưng, Duy and Chung show cooking and feedback; Hiển closes with stack, C4 and Spec Kit. |

#### Cross-Testing Assignments
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

| Use case | Writer / tester | Reviewer | Issue |
| --- | --- | --- | --- |
| `UC-031-01` Generate AI Weekly Meal Plan | Lê Quốc Hưng | Nguyễn Thành Dự | `SCRUM-103` |
| `UC-010-01` Register Account and Verify Email | Nguyễn Đức Duy | Mai Văn Hiển | `SCRUM-104` |
| `UC-020-01` Search Recipes by Keyword | Mai Văn Hiển | Nguyễn Đức Duy | `SCRUM-105` |
| `UC-050-01` Launch Full-Screen Cooking Mode | Trần Nguyễn Công Chung | Lê Quốc Hưng | `SCRUM-106` |
| `UC-070-01` Rate and Review Recipe | Nguyễn Thành Dự | Trần Nguyễn Công Chung | `SCRUM-107` |

Mai Văn Hiển also verifies the integrated `090` feature. Nguyễn Thành Dự reviews that verification under `SCRUM-105`.

#### Follow-up and Evidence
*Performed by: Lê Quốc Hưng (task owner) | Reviewed by: Nguyễn Đức Duy (assigned, pending) | Edited by: Codex (draft support)*

| Follow-up | Owner | Evidence or next action |
| --- | --- | --- |
| Verify the Jira backlog | Lê Quốc Hưng | All 27 issues and their assignment fields were checked against Jira on 01/12/2026. |
| Record the meeting and route it for review | Lê Quốc Hưng and Nguyễn Đức Duy | Add the actual meeting details and confirmed decisions when available. The Jira status is In Review. |
| Prepare defect tracking for test execution | Trần Nguyễn Công Chung and Lê Quốc Hưng | The project currently has no `Bug` issue type. Confirm the Jira type for defect logging before Bug Bash and record the actual issue key for each failed test. Apply `retroactive` when an issue records earlier work. |
| Confirm timing and proposed scope changes | Lê Quốc Hưng, Nguyễn Đức Duy and Mai Văn Hiển | Reconcile the Jira sprint end with the closeout days. Record the TA response on the scoring, official dates and any proposed deferrals. |

**AI usage note** Codex assisted with drafting this planning baseline and comparing Jira fields with the assignment. The Jira snapshot and linked repository commit are the evidence for the reported facts.
