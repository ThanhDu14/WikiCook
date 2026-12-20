# Sprint 05 Report — WikiCook
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (SCRUM-114) and Trần Nguyễn Công Chung (SCRUM-115), pending for this revision | Edited by: Lê Quốc Hưng (LqHung06)*

- **Course** CS300 / CSC13002 — Introduction to Software Engineering
- **Assignment** PA5-2026, Group 05
- **Version** 0.23-draft — 20/12/2026. The previous draft merged in [#199](https://github.com/ThanhDu14/WikiCook/pull/199). Chung’s review of this update is pending.
- **Reading guide** — §1 and §2.1 retain the planning baseline. §2.2 records Standup 01. §2.3 and §2.4 cover the shared session on 11 December. The original Standup 02 preparation follows §2.4 for historical reference.

- **Current status** — [§1.5](#15-sprint-counts-on-20-december-2026) gives the latest Jira totals. [§3.12](#312-integration-and-retests-on-20-december-2026) records the merged changes and pre-RC tests. Earlier entries retain the original failures and meeting records.

## Document Responsibility and Revision History
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (SCRUM-114) and Trần Nguyễn Công Chung (SCRUM-115), pending for this revision | Edited by: Lê Quốc Hưng (LqHung06)*

| Date | Version | Scope | Issue |
| --- | --- | --- | --- |
| 01/12/2026 | 0.1 | Initialized Sections 1 and 2.1 from the PA5 assignment plan, Jira backlog and GitHub baseline. | [SCRUM-91](https://wikicook.atlassian.net/browse/SCRUM-91) |
| 01/12/2026 | 0.2 | Recorded Meeting 1 (`01/12/2026, 18:01 – 19:23 ICT`, 5/5 present) and its sequence relative to Jira sprint activation. Documented the team decisions on scope, schedule, integration, testing and demo assignments, and verified that Jira's `Bug` issue type was added. | [SCRUM-91](https://wikicook.atlassian.net/browse/SCRUM-91) |
| 03/12/2026 | 0.3 | Added the source audit, work outside Jira, owner handoff and 040/050 mirror reconciliation. Completed the live Jira duplicate check, created six historical records and five assigned subtasks; peer reconciliation/review remains in progress. | [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92) |
| 04/12/2026 | 0.4 | Corrected 030/031 commit attribution after PR #125 review, completed the reconciliation-creation follow-up, distinguished the 27-item planning snapshot from 38 tracked items including subtasks, expanded AI usage disclosure and confirmed the subtask reviewer. | [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92), [PR #125](https://github.com/ThanhDu14/WikiCook/pull/125) |
| 04/12/2026 | 0.5-draft | Drafted Standup 01 minutes from Hưng’s confirmation: 03/12, 19:30–21:00 ICT, Google Meet, five members present; member updates/next steps, unchanged owners/deadlines and outstanding TA questions recorded. Confirmed 060 draft/submission eligibility, 080 scope/contract follow-up and non-blocking 090 processing. Recorded the 03/12 agreement to use PENDING, confirmed by Hưng on 04/12; peer review remains pending and Standup 02 stays planned. | [SCRUM-114](https://wikicook.atlassian.net/browse/SCRUM-114) |
| 05/12/2026 | 0.6-draft | Prepared the Standup 02 logistics, member-update, readiness, decision and action templates using the current main/PR/Jira evidence; no future attendance, decisions or Code Freeze result asserted. | [SCRUM-114](https://wikicook.atlassian.net/browse/SCRUM-114) |
| 07/12/2026 | 0.7-draft | Refreshed the Standup 02 preparation snapshot after #123/#126/#128/#127/#145 merges; retained actual-meeting blanks and listed open integration/review gates. | [SCRUM-114](https://wikicook.atlassian.net/browse/SCRUM-114), PR #141 |
| 08/12/2026 | 0.8-draft | Refreshed Standup 02 preparation after #135/#136 merged; corrected Q22/mirror follow-up and AI-log section ownership after review. Actual meeting fields remain blank. | [SCRUM-114](https://wikicook.atlassian.net/browse/SCRUM-114), PR #141 |
| 09/12/2026 | 0.9-draft | Added a main/Jira/PR reconciliation follow-up with file hashes, owner handoff and explicit remaining gates; retained earlier snapshots, all child workflows and unconfirmed meeting fields. | [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92) |
| 09/12/2026 | 0.9-draft | Added §4, the Contract Freeze record: contract inventory, package and attach-position check and publication handoff verified against `main @ 4fc9622`. Items without evidence are marked `TBC`; no Gate 1 meeting, time or approval is asserted. | [SCRUM-110](https://wikicook.atlassian.net/browse/SCRUM-110) |
| 11/12/2026 | 0.10-draft | Recorded actual Standup 02 (11/12, 19:15–21:30 ICT, Google Meet, 5/5 present), confirmed member updates and unchanged estimated targets. Recorded the freeze decision with unknown effective hour and kept detailed scope as a current proposal. Retained old preparation; added a separate, unexecuted verification guide. | [SCRUM-114](https://wikicook.atlassian.net/browse/SCRUM-114) |
| 11/12/2026 | 0.11-draft | Recorded Hưng’s supplementary manual demo on main 2497a01 after the meeting, with source/startup metadata, screenshots, outcomes and limits. Preserved the initial timer fixture, later API observation and additional user confirmation of cooking completion/review in another session. No meeting-time demo, RC acceptance or Jira completion inferred. | [SCRUM-114](https://wikicook.atlassian.net/browse/SCRUM-114) |
| 11/12/2026 | 0.12-draft | Added a separately operated Codex browser audit on an isolated baseline/modified build, with UI screenshots and bounded header/Admin fixes. Recorded the reproduced shopping-checkbox reload failure without rewriting Hưng’s manual results or asserting meeting-time demo/RC acceptance. | SCRUM-94 / SCRUM-114 |
| 11/12/2026 | 0.13-draft | Added the separately executed online shopping tick persistence repair/retest, preserving earlier Fail evidence and manual reports. Server-backed check/uncheck, reload/new-session readback and failure rollback verified; full offline sync/RC and assigned review remain pending. | SCRUM-94 / SCRUM-114; 040 follow-up |
| 13/12/2026 | 0.14-draft | Updated §2.3 from Hưng’s confirmations and added §2.4 covering the PA5 review, both retrospectives and follow-up responsibilities. Kept the later demo evidence separate. | SCRUM-114 / SCRUM-115 |
| 13/12/2026 | 0.15-draft | Added §3.7: the SCRUM-126 result for 030/031 (task decisions with evidence, contract comparison on a Compose build of `main @ 2249b29`, mirrors synchronized, gaps and owners). | [SCRUM-126](https://wikicook.atlassian.net/browse/SCRUM-126) |
| 14/12/2026 | 0.16-draft | Added §1.3 (14 December Jira evidence), §3.8 (`SCRUM-92` reconciliation update on `main @ 4ff7481`: 12/12 mirror parity, 5-subtask readiness matrix and exact PR #160 conflict resolution steps) and §4.7 (post-merge contract/attach status). Synced version header; preserved the earlier snapshots. | [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92), [SCRUM-115](https://wikicook.atlassian.net/browse/SCRUM-115) |
| 14/12/2026 | 0.17-draft | Updated §3.8 after [#160](https://github.com/ThanhDu14/WikiCook/pull/160) merged. Recorded the local deletion test, the 011/070 handoff and remaining RC checks. | [SCRUM-128](https://wikicook.atlassian.net/browse/SCRUM-128), [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124?focusedCommentId=10080) |
| 15/12/2026 | 0.18-draft | Added §3.9 after #186 and #187 merged. Updated task counts, review evidence and outstanding checks. | [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124), [SCRUM-128](https://wikicook.atlassian.net/browse/SCRUM-128) |
| 15/12/2026 | 0.19-draft | Reconciled search packaging and Recipe Detail integration. Recorded the Jira closure of SCRUM-126 and the current child states. | [SCRUM-125](https://wikicook.atlassian.net/browse/SCRUM-125), [SCRUM-126](https://wikicook.atlassian.net/browse/SCRUM-126) |
| 16/12/2026 | 0.20-draft | Recorded the reviewer’s decision on SCRUM-125 and the remaining dependency for SCRUM-92. | [SCRUM-125](https://wikicook.atlassian.net/browse/SCRUM-125), [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124) |
| 18/12/2026 | 0.21-draft | Recorded the closure of [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92), approval of [#184](https://github.com/ThanhDu14/WikiCook/pull/184), current test evidence and remaining RC work. | [SCRUM-115](https://wikicook.atlassian.net/browse/SCRUM-115) |
| 19/12/2026 | 0.22-draft | Recorded the addition of 13 existing bugs to Sprint 38 in §1.4 and verified assignees and statuses. | [SCRUM-115](https://wikicook.atlassian.net/browse/SCRUM-115) |
| 20/12/2026 | 0.23-draft | Reconciled 13 closed bugs, merged PRs and pre-RC checks at `fce8a54` in §§1.5 and 3.12. | [SCRUM-115](https://wikicook.atlassian.net/browse/SCRUM-115) |

## 1. Sprint 05 Overview and Jira Backlog
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

### 1.1. Goal and Acceptance Scope
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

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
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

In the **01/12/2026 planning snapshot**, the [WikiCook - PA5 sprint backlog](https://wikicook.atlassian.net/issues/?jql=project%20%3D%20SCRUM%20AND%20sprint%20%3D%2038%20ORDER%20BY%20key%20ASC) contained **27 planned issues**, `SCRUM-91`–`SCRUM-117`. On 01/12/2026, the Jira entries matched the assignment plan for summary, assignee, due date and reviewers named in the issue descriptions. The issue start-date field was empty for all 27 items. Jira showed `SCRUM-91` in **In Review**, `SCRUM-92` in **In Progress** and the other 25 items in **To Do**.

**Reconciliation update (03/12/2026; verified again on 04/12).** SCRUM-92 added six retrospective tasks (`SCRUM-118`–`SCRUM-123`) and five reconciliation subtasks (`SCRUM-124`–`SCRUM-128`). Sprint 38 tracking therefore covers **38 work items: 27 planned + 6 retrospective + 5 subtasks**. The direct `sprint = 38` query returns 33 parent-level issues; the five children are listed under `parent = SCRUM-92` in §3.4. Count both when comparing the expanded work with the original 27-item planning snapshot.

The Jira sprint is active. Jira records its start as **1 December 2026 at 14:43 ICT** and its current scheduled end as **11 December 2026 at 15:11 ICT**. The internal plan has closeout work through 13 December, and five issues have due dates on 12 or 13 December (`SCRUM-111`, `SCRUM-112`, `SCRUM-113`, `SCRUM-116` and `SCRUM-117`). At Meeting 1 (01/12/2026), the team decided to keep Jira's sprint end at `11/12` (extending later if needed) while prioritizing early completion ahead of internal targets and keeping the official course submission deadline separate once announced.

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

### 1.3. Jira snapshot on 14 December 2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Codex captured the live [WikiCook - PA5 board](https://wikicook.atlassian.net/jira/software/projects/SCRUM/boards/1?sprint=38) and [backlog](https://wikicook.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog) on 14 December, after the 11 December meeting. Jira still showed the sprint open with scheduled dates of 1–11 December. All times below are ICT (UTC+7). The captures exclude the browser controls and account sidebar.

| Scope | To Do | In Progress | In Review | Done | Total |
| --- | ---: | ---: | ---: | ---: | ---: |
| Planned tasks (SCRUM-91–117) | 1 | 13 | 7 | 6 | 27 |
| Retrospective records (SCRUM-118–123) | 0 | 0 | 0 | 6 | 6 |
| Sprint 38 board | 1 | 13 | 7 | 12 | 33 |

The query `project = SCRUM AND sprint = 38` returned these 33 tasks. The five children of SCRUM-92 and six Bugs (SCRUM-129–134) are outside this count. SCRUM-115 was In Progress. See §3.8 for the child issues.

![Board at 14:00:04 ICT, with the PA5 sprint filter and SCRUM-92 showing one of five subtasks done](../../../assets/jira/sprint-05/board.jpg)

The three backlog views overlap so that rows can be followed across screenshots. Open the [sprint header and first rows at 14:00:43](../../../assets/jira/sprint-05/backlog.jpg), [middle rows at 14:01:02](../../../assets/jira/sprint-05/backlog-middle.jpg) and [last rows including SCRUM-115 at 14:00:52](../../../assets/jira/sprint-05/backlog-end.jpg).

### 1.4. Sprint scope on 19 December 2026
*Performed by: Codex at Lê Quốc Hưng’s request | Reviewed by: Trần Nguyễn Công Chung (pending) | Edited by: Codex*

On 19 December, Codex moved [13 existing bugs](https://wikicook.atlassian.net/issues/?jql=project%20%3D%20SCRUM%20AND%20sprint%20%3D%2038%20AND%20issuetype%20%3D%20Bug%20ORDER%20BY%20key) from the backlog into the still-active WikiCook - PA5 sprint (38). The team logged these defects during testing after the 1 December planning meeting. The original commitment remains 27 tasks.

| Work included in the sprint query | To Do | In Progress | In Review | Done | Total |
| --- | ---: | ---: | ---: | ---: | ---: |
| Planned tasks (SCRUM-91–117) | 1 | 12 | 7 | 7 | 27 |
| Retrospective records (SCRUM-118–123) | 0 | 0 | 0 | 6 | 6 |
| Chung’s bugs (SCRUM-129–130 and SCRUM-135–139) | 7 | 0 | 0 | 0 | 7 |
| Hiển’s bugs (SCRUM-131–134) | 4 | 0 | 0 | 0 | 4 |
| Hưng’s bugs (SCRUM-140–141) | 0 | 0 | 2 | 0 | 2 |
| **Sprint 38** | 12 | 12 | 9 | 13 | 46 |

The [sprint query](https://wikicook.atlassian.net/issues/?jql=project%20%3D%20SCRUM%20AND%20sprint%20%3D%2038%20ORDER%20BY%20key) returned 33 tasks and 13 bugs. Counting the five completed [SCRUM-92 subtasks](https://wikicook.atlassian.net/issues/?jql=parent%20%3D%20SCRUM-92%20ORDER%20BY%20key) separately brings the reconciliation total to 51 records, including 18 Done. Codex compared the assignee account ID and status ID for each bug before and after the move. All 13 pairs matched.

### 1.5. Sprint counts on 20 December 2026
*Performed and edited by Codex at Lê Quốc Hưng’s request. Review by Trần Nguyễn Công Chung is pending.*

All 13 bugs are Done. Of the [46 items in Sprint 38](https://wikicook.atlassian.net/issues/?jql=project%3DSCRUM%20AND%20sprint%3D38%20ORDER%20BY%20key), 29 are Done and 17 planned tasks remain open. The original commitment remains 27 tasks.

| Scope | To Do | In Progress | In Review | Done | Total |
| --- | ---: | ---: | ---: | ---: | ---: |
| Planned tasks (91–117) | 1 | 12 | 4 | 10 | 27 |
| Retrospective records (118–123) | 0 | 0 | 0 | 6 | 6 |
| Bugs (129–141) | 0 | 0 | 0 | 13 | 13 |
| **Sprint 38** | **1** | **12** | **4** | **29** | **46** |

![Sprint 38 issue counts from Jira on 20 December](../../../assets/jira/sprint-05/status-2026-12-20.png)

Codex generated this chart from the [issue-level export](../../../assets/jira/sprint-05/status-2026-12-20.csv) using JQL `(sprint = 38 OR parent = SCRUM-92) ORDER BY key`. The original board screenshots remain historical. The three closures since the earlier count of 26 are documented in [§3.12](#312-integration-and-retests-on-20-december-2026).

Including the five completed [SCRUM-92 subtasks](https://wikicook.atlassian.net/issues/?jql=parent%3DSCRUM-92) gives 34 Done out of 51 records. The [audit](scrum-115-management-audit.md#bug-closure-on-20-december-2026) distinguishes Jira closure from tests run on the current build.

## 2. Scrum Meetings
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (§2.3) and Trần Nguyễn Công Chung (§2.4), pending for this revision | Edited by: Lê Quốc Hưng (LqHung06)*

### 2.1. Meeting 1 — Sprint 05 Planning (`SCRUM-91`)
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

- **Planned slot:** 30 November 2026, 20:00 ICT, per the team assignment.
- **Actual date & time:** 01 December 2026, 18:01 – 19:23 ICT (82 minutes).
- **Timing relative to sprint activation:** Jira activated Sprint 5 at 14:43 ICT on 1 December. Planning began later that day at 18:01 ICT. The course's Weekly Reports guide (p. 1) calls for Planning before the next sprint begins.
- **Modality / channel:** Online team meeting (exact call platform not separately logged).
- **Facilitator / minute taker:** Lê Quốc Hưng (`@LqHung06` — Project Manager & Scrum Master).
- **Team members present (5/5 — full attendance):**
  - Lê Quốc Hưng (`@LqHung06`) — PM & Scrum Master
  - Nguyễn Đức Duy (`@DucDuyNguyen15-IT`) — Product Owner & Requirements Lead
  - Mai Văn Hiển (`@MaiHien3507`) — Tech Lead & Architect
  - Trần Nguyễn Công Chung (`@itzchugnn`) — QA Lead
  - Nguyễn Thành Dự (`@ThanhDu14`) — DevOps & Release Lead
- **Team members absent:** None (0/5).

#### Confirmed Decisions (Agenda a–d)
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

1. **Scope, Acceptance & TA Clarification (Agenda a — report §1.1 and PA5 team assignment §1.3):**
   - **Full 10-group target:** The team agreed to aim for full completion of all **10 functional groups** (`010`–`100`), with no deferral proposed at kickoff. The kickoff repository baseline was `main @ da8ed04`. Acceptance will be assessed on the integrated PA5 release candidate.
   - **Acceptance baseline:** Confirmed `060` (draft save/restore for active signed-in users; submit to `PENDING_REVIEW` (the original Planning terminology, superseded by `PENDING` at Standup 01; see §2.2 D06) requires verified email), `080` (full save/reopen/manage collection workflow), `090` (US1–US4 on `V303`, keeping publication independent of AI failures/timeouts), and `100` (integrate and validate PR #123 US1–US6).
   - **TA confirmation items:** Hưng and Duy will confirm the PA5 scoring split (`130` in section headings vs. `160` in grading criteria), official Moodle submission deadline, and live demo schedule with the TA.
2. **Jira Schedule & Sprint End Policy:**
   - The team agreed to keep Jira Sprint 5's scheduled end at **11 December 2026, 15:11 ICT**, with an extension if needed, and prioritize finishing tasks ahead of internal deadlines. Review and Retrospective are planned for **20:00 ICT** that day. Closeout issues `SCRUM-111`, `112`, `113`, `116`, and `117` retain their `12–13/12` target due dates pending official course dates.
3. **Control Gates, Critical Path & Publishing Contract (Agenda b):**
   - Confirmed the 4 integration gates (`02/12 22:00` Contract Freeze, `06/12` Integration Day, `08/12 23:59` Code Freeze, `11/12` Ready Gate & Review/Retro) and `PR #123` publishing contract (`RecipePublishedEvent`, `V204` `f_recipe_search_vector`), with Recipe Detail (`060`) and Shopping Import (`040`) extracted first from Draft `PR #119` using local media.
4. **Part A Testing & Jira `Bug` Issue Type (Agenda c):**
   - All 5 members agreed to the 5 core use cases (`>= 10` manual cases each, `>= 50` total) plus `090` verification (`Cross-Testing Assignments` below), test case ID convention `TC-<UC>-<NN>`, bug IDs `BUG-<NNN>`, and reviewing/refining existing PA3/PA4 Spec Kit tests.
   - **Jira defect tracking:** The team agreed to add the `Bug` issue type to the Jira `SCRUM` project and link failed test cases to the corresponding Bug issue keys (`SCRUM-…`). `BUG-<NNN>` is the internal report ID.
5. **Part B Demo Assignments & Off-Jira Traceability (Agenda d, `SCRUM-92`):**
   - All 5 members agreed to the 15-minute live demo split (Intro `Hưng` 1:30; Contribution & Moderation `Hưng/Duy/Chung` 3:30; Meal Preparation `Hiển/Dự/Duy` 4:00; Cooking & Feedback `Hưng/Duy/Chung` 3:30; Technical Overview `Hiển` 2:30) using separate signed-in fixtures and fallback AI/nutrition fixtures prepared by Dự.
   - Confirmed all **27 Jira items** (`SCRUM-91`–`SCRUM-117`) with Assignee, Reviewer, Due Date, and Definition of Done. Under `SCRUM-92`, the team agreed to create `[Retroactive]` issues with the `retroactive` label and Spec Kit reconciliation subtasks.

#### Milestones and Critical Path
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

| Topic | Confirmed milestone / plan |
| --- | --- |
| Scope | Attempt all ten groups (`010`–`100`); integrate PR #123 (`100`) and extract recipe detail + shopping import from PR #119 (`060`/`040`). |
| Contract freeze (02/12, 22:00 ICT) | Hiển leads the review of the editor, collections, nutrition, recipe detail and import contracts. Confirm the publication event and endpoint handoffs. |
| Integration day (06/12) | Run on clean Compose fixtures. Verify submission, moderation, search and recipe detail first, then run the remaining demo handoffs. |
| Code freeze (08/12, 23:59 ICT) | Recheck the integrated demo and testing status. Tag the first release candidate on 09/12 and use Bug Bash findings to prioritize fixes. |
| Internal ready gate (11/12) | Confirm RC testing, regressions and the packaging dry run. Jira's scheduled sprint end is 15:11 ICT. Review and Retrospective are planned for 20:00 ICT. Package QA and rehearsal continue on 12/12, with 13/12 as the internal submission target. |
| Part A testing | Plan at least ten manual cases per core use case (50 minimum). Start on suitable builds and confirm on the RC. Add integrated nutrition verification and smoke coverage. Link failed cases to actual Jira `Bug` keys. |
| Part B demo | Target 15 minutes. Hưng introduces the product. Hưng, Duy and Chung show contribution and publication; Hiển, Dự and Duy show meal preparation; Hưng, Duy and Chung show cooking and feedback; Hiển closes with stack, C4 and Spec Kit. |

#### Cross-Testing Assignments
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

| Use case | Writer / tester | Reviewer | Issue |
| --- | --- | --- | --- |
| `UC-031-01` Generate AI Weekly Meal Plan | Lê Quốc Hưng | Nguyễn Thành Dự | `SCRUM-103` |
| `UC-010-01` Register Account and Verify Email | Nguyễn Đức Duy | Mai Văn Hiển | `SCRUM-104` |
| `UC-020-01` Search Recipes by Keyword | Mai Văn Hiển | Nguyễn Đức Duy | `SCRUM-105` |
| `UC-050-01` Launch Full-Screen Cooking Mode | Trần Nguyễn Công Chung | Lê Quốc Hưng | `SCRUM-106` |
| `UC-070-01` Rate and Review Recipe | Nguyễn Thành Dự | Trần Nguyễn Công Chung | `SCRUM-107` |

Mai Văn Hiển also verifies the integrated `090` feature. Nguyễn Thành Dự reviews that verification under `SCRUM-105`.

#### Follow-up and Evidence
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

| Follow-up | Owner | Evidence or next action |
| --- | --- | --- |
| Verify the Jira backlog | Lê Quốc Hưng | All 27 issues and their assignment fields were checked against Jira on 01/12/2026 (`SCRUM-91` In Review, `SCRUM-92` In Progress, 25 To Do). |
| Record the meeting and route it for review | Lê Quốc Hưng and Nguyễn Đức Duy | Meeting 1 (`01/12/2026`, `18:01 – 19:23 ICT`, 5/5 present) and confirmed decisions are recorded in `v0.2`. Duy's review is pending under `SCRUM-91`. |
| Add `Bug` issue type on Jira for test execution | Trần Nguyễn Công Chung and Lê Quốc Hưng | **Completed on 01/12/2026.** Jira lists [Bug under WikiCook work types](https://wikicook.atlassian.net/jira/software/projects/SCRUM/settings/issuetypes/10034). [SCRUM-108](https://wikicook.atlassian.net/browse/SCRUM-108) now instructs the team to log failures against Bug issues using their `SCRUM-…` keys. |
| Record earlier work and reconcile Spec Kit | Lê Quốc Hưng | **Issue creation completed on 03/12/2026:** six `[Retroactive]` tasks (`SCRUM-118`–`123`) and five reconciliation subtasks (`SCRUM-124`–`128`) under [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92). Expanded tracking is 38 items including subtasks (see §1.2 and §3.4). Owner reconciliation and peer approval remain open; issue creation does not close SCRUM-92. |
| Confirm the course schedule and scoring | Lê Quốc Hưng and Nguyễn Đức Duy | Confirm the scoring (`130` vs. `160`), official Moodle deadline and demo date with the TA. |
| Decide whether to extend the Jira sprint for closeout | Lê Quốc Hưng | Check the remaining closeout work with the team before 15:11 ICT on 11/12. If it requires more time in Sprint 5, record the decision and update Jira before the scheduled end. |

**Evidence note** The Scrum Master's meeting notes are the source for the meeting time, attendance and team decisions. Jira is the source for the sprint activation and end times, backlog and work type configuration.

**AI usage note** Codex assisted with drafting the initial `v0.1` planning baseline, comparing Jira fields with the assignment and cross-checking `v0.2` against Jira. Google Antigravity assisted with formatting the `v0.2` Meeting 1 minutes from the Scrum Master's meeting notes. For `v0.3` on 03/12/2026, Codex assisted with the source/PR audit in §3, the 040/050 Spec Kit and mirror reconciliation, the live Jira duplicate check and creation/read-back of six retrospective tasks plus five subtasks. That session and its verification boundaries are recorded in the **PA5 session — SCRUM-92 repository reconciliation (2026-12-03)** entry of [Hưng's AI log](../../../ai_log/ai_log_hung.md). Codex assisted with the `v0.4` review corrections on 04/12; its hashes, authorship and issue counts were checked against git, GitHub and Jira. These checks do not constitute peer approval or RC acceptance.

### 2.2. Meeting 2 — Standup 01 (`SCRUM-114`) — DRAFT MINUTES
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

**Record status:** Draft prepared on 04/12/2026. Hưng confirms the meeting took place on 03/12/2026, 19:30–21:00 ICT, on Google Meet, with all five members present throughout. Each member took notes for their own update; Hưng consolidates the minutes. Member progress and next steps, unchanged owners/deadlines, and the TA follow-up are confirmed by Hưng. Hưng reports work continuing according to plan; no specific blocker was identified in his confirmation. The 060/080/090 agreements below are confirmed by Hưng; the technical status `PENDING` was also agreed on 03/12, as Hưng subsequently confirmed on 04/12. Some detailed handoffs and agenda outcomes remain unconfirmed. `TBC` marks those remaining gaps.

#### Meeting Logistics and Attendance
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

| Field | Record |
| --- | --- |
| Planned slot | 03/12/2026, 22:00 ICT (from the PA5 assignment and Jira SCRUM-114). |
| Meeting held / postponed | Held on 03/12/2026, earlier than the planned 22:00 slot. |
| Actual date and start–end time | 03/12/2026, 19:30–21:00 ICT. |
| Platform / location | Google Meet. |
| Actual facilitator / minute taker | Shared discussion with no fixed facilitator. Each member noted their own update; Hưng consolidates the minutes. |
| Notes source / confirmation | Hưng’s confirmation in this drafting session on 04/12/2026. Individual notes have not been supplied for verification. |

Hưng confirms that all five members attended, with no late arrivals or early departures.

| Participant | Attendance (present / absent / partial) | Late arrival / early departure, if relevant |
| --- | --- | --- |
| Lê Quốc Hưng (`LqHung06`) | Present | None |
| Nguyễn Đức Duy (`DucDuyNguyen15-IT`) | Present | None |
| Mai Văn Hiển (`MaiHien3507`) | Present | None |
| Nguyễn Thành Dự (`ThanhDu14`) | Present | None |
| Trần Nguyễn Công Chung (`itzchugnn`) | Present | None |

#### Member Round-Robin — Completed / To-do / Blockers
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

Hưng confirms that all five members gave updates. He identifies his topics as Planning/Jira, SCRUM-92 reconciliation and SCRUM-94 frontend, and Duy’s topics as backend 060 and Admin UI integration (SCRUM-93/96). Hưng subsequently confirmed the completed-work and next-step summaries for himself and Duy below; the team-level blocker update is recorded below. He also confirmed the in-progress work and next steps for Hiển, Dự and Chung below. Hưng’s team-level update is that work continued according to plan; this is not a separate no-blocker declaration from each member. Evidence notes distinguish repository reconstruction from confirmed meeting statements.

| Member | Progress since Planning | To-do before the next checkpoint | Blockers / help needed |
| --- | --- | --- | --- |
| Hưng | Planning/Jira setup and SCRUM-91 minutes prepared (#124 awaiting review/merge); SCRUM-92 reconciliation underway; SCRUM-94 wizard and draft recovery implemented on mock. | Complete reconciliation, prepare the frontend PR and connect the real API when ready. | Work continuing according to plan per Hưng’s team-level update; no individual blocker detail provided. |
| Duy | Working on backend 060 and preparing Admin UI integration (SCRUM-93/96); no claim of the final integrated build or completed acceptance at the meeting. | Complete the API, resolve outstanding contract details and verify submit → moderation. | Work continuing according to plan per Hưng’s team-level update; no individual blocker detail provided. |
| Hiển | Contracts/C4, bookmarks 080 and 010/011 gap work underway (SCRUM-110/99/100). | Continue contract agreement, implement 080, close 010/011 gaps and update C4 against the code. | Work continuing according to plan per Hưng’s team-level update; no individual blocker detail provided. |
| Dự | Nutrition 090, the recipe-detail/import split from #119 and Compose work underway (SCRUM-97/98/101). | Continue 090, split recipe detail/import from #119 and prepare Compose/data for integration. | Work continuing according to plan per Hưng’s team-level update; no individual blocker detail provided. |
| Chung | PR #123 open for review; Test Plan and Cooking Mode cases in progress (SCRUM-95/102/106). | Address #123 review, complete the Test Plan and Cooking Mode cases, and submit them for review. | Work continuing according to plan per Hưng’s team-level update; no individual blocker detail provided. |

#### Historical Evidence and Later Follow-ups
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

The reconstruction cutoff is **03/12/2026, 21:00 ICT**. Git commit dates show recorded source history; they do not prove when a branch was pushed, demonstrated or discussed. Jira statuses below come from complete issue changelogs, not the current board.

| Member / issue | Evidence available in the historical record | Interpretation / remaining limit |
| --- | --- | --- |
| Hưng — SCRUM-91 | Planning report commit `385e732` dated 01/12; [PR #124](https://github.com/ThanhDu14/WikiCook/pull/124) opened 01/12, 20:20 ICT. Jira was In Review by the meeting. | Planning/Jira setup and minutes prepared; report awaiting review/merge. |
| Hưng — SCRUM-92 | Jira In Progress since 01/12. Five reconciliation children were created on 03/12 at 22:52 ICT, after the meeting. [PR #125](https://github.com/ThanhDu14/WikiCook/pull/125) opened at 22:56 ICT. | Reconciliation underway; exact audit progress and remaining issue creation at the meeting TBC. Do not report the five children as already created during the meeting. |
| Hưng — SCRUM-94 | Wizard/mock source commit `432af50` dated 01/12, 21:33 ICT. Jira In Progress at the meeting. [PR #128](https://github.com/ThanhDu14/WikiCook/pull/128) opened 04/12, 00:19 ICT. | Wizard and draft recovery implemented on mock; preparing review and real-API integration. Exact test results reported at the meeting TBC. |
| Duy — SCRUM-93 | [PR #129](https://github.com/ThanhDu14/WikiCook/pull/129) contains initial 060 commits dated 09/11 ICT, but opened only on 04/12, 08:46 ICT. Its main merge, JWT/security integration and resubmission updates are dated 04/12. Jira remained To Do through the meeting. | Work on backend 060 discussed; implementation extent as of the meeting TBC. Ongoing work and next steps confirmed by Hưng; exact implementation extent remains unspecified. Do not claim the final #129 build was integrated or verified at the meeting. |
| Duy — SCRUM-96 | Jira remained To Do. [PR #132](https://github.com/ThanhDu14/WikiCook/pull/132), its integration report and 38/39 result are dated 04/12, after the meeting. | Admin UI/API integration discussed as ongoing/upcoming work, confirmed by Hưng; blockers TBC. The 38/39 result is a later follow-up, not meeting evidence. |

The SCRUM-103 manual-case commit `32b7850` is dated 01/12, but Hưng has not confirmed discussing it at this meeting. PRs #126 (PDF) and #127 (test cases) opened at 23:14 and 23:21 ICT on 03/12, respectively. Neither is evidence of a PR already open during this Standup. Current In Review transitions for SCRUM-92/94/103 occurred on 04/12 and do not describe the meeting-time board.

#### Planned Agenda and Actual Outcomes
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

The first column comes from the plan. Outcomes below reflect Hưng’s confirmation; “TBC” does not mean the item was omitted from the meeting.

| Planned topic | Actual discussion / outcome | Evidence as of the meeting / unresolved question |
| --- | --- | --- |
| Contract Freeze: 060 / 080 / 090 and publication; submission status naming (`PENDING` / `PENDING_REVIEW`) | Agreed the 060 eligibility rule, 080 scope/contract follow-up, non-blocking 090 processing and technical status `PENDING` (D03–D06 below). | `PENDING` means “Chờ kiểm duyệt”; `PENDING_REVIEW` was the earlier planning terminology and is superseded. These agreements do not establish that the whole Contract Freeze gate passed or that implementation/acceptance was complete. |
| Moderation integration: PR #123 and the recipe-detail / shopping-import split from #119 | Chung and Dự reported ongoing work; see member updates. | Specific handoff decisions/blockers TBC. Whether the team discussed or reaffirmed the planned integration priority is unconfirmed. |
| Implementation progress: 060, 080, 090 and 010/011 gaps | Member progress and next steps confirmed above; original owners/deadlines retained. | No additional completion or RC acceptance claim. |
| Test Plan, five core use cases (at least 50 manual cases), and 090 verification | Chung’s Test Plan and Cooking Mode cases in progress. | Aggregate case counts, other case reviews and 090 verification results at the meeting TBC. |
| Five-member AI log check and off-Jira / Spec Kit reconciliation | Hưng reported SCRUM-92 reconciliation underway. Members were reminded to update their AI logs; no full five-member log audit was completed in the meeting. | No log-completeness or individual deficiency findings asserted. |
| TA clarification: scoring discrepancy, official deadline, demo schedule and scope questions | No TA answers yet on scoring, official submission deadline or demo schedule; Hưng and Duy continue to seek confirmation. | No official dates or scoring resolution asserted. Any additional scope discussion TBC. |

#### Confirmed Decisions and Action Items
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

Hưng confirms that existing task owners and Jira target dates were retained. He clarifies that Jira dates are estimates: members may finish later with the team’s agreement. This does not change the official course deadline. No specific replacement date or individual delay approval was supplied. Dates below are the existing PA5/Jira targets from §1.2, not new commitments inferred by the drafter. Work reported in progress against an earlier target remains in progress; retaining the target does not imply timely completion. The planned integration priority is not recorded as a new meeting decision because Hưng could not confirm that discussion.

| Decision ID | Decision actually agreed | Reason / scope | Confirmed by / evidence |
| --- | --- | --- | --- |
| S5-SU1-D01 | Retain existing owners and Jira target dates; treat the dates as estimates, with later completion subject to team agreement. | No specific replacement dates or individual delay approvals confirmed. Official course dates remain separate. | Hưng’s confirmation on 04/12. |
| S5-SU1-D02 | Hưng and Duy continue seeking TA answers on scoring, the official submission deadline and demo schedule. | Answers were still outstanding at the end of the meeting. | Hưng’s confirmation on 04/12. |
| S5-SU1-D03 | 060: active signed-in accounts can create/save drafts; submitting for review requires verified email. | Use `PENDING` per D06; this decision does not certify real-API integration. | Hưng’s explicit confirmation on 04/12 of the 03/12 agreement. |
| S5-SU1-D04 | 080: support save/unsave and management of private collections; Hiển continues completing the contract before connecting dependent parts. | Scope and next step agreed; no claim of a completed OpenAPI or implementation at the meeting. | Hưng’s explicit confirmation on 04/12 of the 03/12 agreement. |
| S5-SU1-D05 | 090: process nutrition/AI after the publication transaction commits; AI failure or quota exhaustion must not fail recipe publication. | Agreed integration principle; no claim that listeners, processing or acceptance tests were complete. | Hưng’s explicit confirmation on 04/12 of the 03/12 agreement. |
| S5-SU1-D06 | Use `PENDING` as the technical recipe status for “Chờ kiểm duyệt”, consistently across 060/100 and the plan/Jira descriptions. | Supersedes `PENDING_REVIEW` in earlier planning text; not a second review state. | Hưng explicitly recalled and confirmed on 04/12 that this was agreed at the 03/12 meeting. |

| Action ID | Agreed action / blocker to resolve | Owner | Retained target / deadline (ICT) | Jira / PR / evidence | Status and follow-up date |
| --- | --- | --- | --- | --- | --- |
| S5-SU1-A01 | Complete reconciliation; prepare the frontend PR and real-API integration. | Hưng | SCRUM-92: 05/12; SCRUM-94: 08/12. | SCRUM-92/94; member update above. | In progress at meeting; confirmed on 04/12. |
| S5-SU1-A02 | Complete backend 060, resolve contract details and verify submit → moderation. | Duy | SCRUM-93: 07/12 (planned submit milestone 04/12); SCRUM-96: 08/12. | SCRUM-93/96; member update above. | Work reported ongoing; Jira still To Do at meeting. |
| S5-SU1-A03 | Complete the 080 contract before connecting dependent parts; continue outstanding contract agreement, 080 and 010/011 gaps; update C4. | Hiển | SCRUM-100: 06/12; SCRUM-99: 08/12; SCRUM-110: 11/12. | SCRUM-99/100/110; D04 confirms the 080 contract follow-up. Status `PENDING` agreed under D06; remaining handoff details TBC. | In progress per member update; confirmed on 04/12. |
| S5-SU1-A04 | Continue 090, split recipe detail/import, prepare Compose/data. | Dự | SCRUM-97: 07/12; SCRUM-98: 08/12; SCRUM-101: 10/12 (earlier milestones retained). | SCRUM-97/98/101; §1.2 and PA5 plan. | In progress per member update; confirmed on 04/12. |
| S5-SU1-A05 | Address #123 review; finish Test Plan and Cooking Mode cases for review. | Chung | SCRUM-95: 07/12; SCRUM-102: 02/12 (already past); SCRUM-106: cases 05/12, review 06/12, execution 11/12. | SCRUM-95/102/106; dates are estimates subject to team agreement, with no specific replacement date confirmed for SCRUM-102. | Test Plan/cases still in progress at meeting; no completion claimed. |
| S5-SU1-A06 | Seek TA confirmation on scoring, official deadline and demo schedule. | Hưng and Duy | No separate follow-up deadline confirmed. | Planning follow-up in §2.1; reaffirmed by Hưng. | Awaiting answers as of the meeting. |

#### Verification and Provenance
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

- Meeting logistics, attendance, note-taking roles and partial Contract Freeze were confirmed by Hưng on 04/12. Existing owners/target dates, the estimate-and-team-agreement scheduling policy and TA follow-up were also confirmed. Hưng reports work continuing according to plan; no specific blocker was supplied. The AI-log item was a reminder, not a full audit. The 060/080/090 agreements and status `PENDING` in D03–D06 were subsequently confirmed by Hưng as 03/12 meeting decisions. Detailed handoffs remain pending confirmation; the full Contract Freeze gate is not recorded as passed.
- Verify implementation claims against repository/Jira evidence available at the actual meeting time. Record later changes with their own dates; do not backfill them as meeting statements.
- Codex drafted these English minutes from SCRUM-114 and the PA5 assignment on 04/12/2026. It did not observe the meeting. Logistics and attendance are attributed to Hưng’s confirmation; source reconstruction does not certify spoken statements, test results or reviewer approval. See [Hưng's AI log](../../../ai_log/ai_log_hung.md).

### 2.3. Meeting 3 — Standup 02 (`SCRUM-114`)
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting/source-check assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

**11 December 2026, 19:15–21:30 ICT (UTC+7), Google Meet.** The team held Standup 02 first, followed by the Sprint Review and then the Retrospective (§2.4). The time range covers the entire session. The planned Standup on 8 December at 22:00 and Review at 20:00 on 11 December were scheduling estimates. No separate start or end times were recorded for the three parts.

| Logistics | Confirmed record |
| --- | --- |
| Attendance | Hưng, Duy, Hiển, Dự and Chung; all five present throughout, no late arrivals or early departures. |
| Facilitation | Collective discussion; no fixed facilitator. |
| Notes | Each member took notes for their own part; Hưng consolidates the minutes. |
| Actual progress / next steps | Reconstructed from timestamped GitHub/Jira evidence and then explicitly confirmed by Hưng for all five members. Source delivery and meeting statements remain distinct. |
| Shared blockers | Pending PR reviews and merge conflicts slowed integration. Some features were still being connected, limiting joint testing. Hưng confirmed these at team level without attributing individual blockers. |
| Demo and testing | The team discussed progress during the session. Hưng ran the Docker Compose demo and supplementary checks after the meeting. |

#### Confirmed Member Updates and Next Work
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting/source-check assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Member | Completed / progress reported | Next work confirmed by Hưng |
| --- | --- | --- |
| Hưng | Wizard implementation and its retest, T021/T030 and reconciliation had merged; case 04 of UC-031-01 had new evidence. Before 19:15, #146/#165/#170 and #171–#173 were open. #174 was created at 19:38 **during** the meeting; it was not already open at the start. | Address review feedback, close remaining scoped criteria and verify the integrated build. Cases 02/14 need the authorized live-provider setup before live execution. |
| Duy | Backend 060 (#129) and Admin UI integration (#132) had merged. Jira SCRUM-93/96 still showed To Do; merged code does not mean those issue DoDs were closed. | Review the frontend 060 follow-ups, clarify the T030 checkpoint policy with the team/PO, support integrated acceptance and reconcile Jira status with evidence. |
| Hiển | Bookmarks 080 (#134), 010/011 changes (#135/#136) and account-deletion data handling (#163) had merged; architecture/C4/schema #162 remained open. | Align architecture/schema with main, complete #162 review and confirm SCRUM-124 reconciliation. |
| Dự | Recipe Detail/import #119 had merged; nutrition 090 #143 and the 070 test-case PR #144 remained open. | Address 090 feedback, complete Compose/RC and integration evidence, synchronize 030/031 mirrors, re-review #146 and review #170. |
| Chung | Test Plan #158 had merged; the follow-up corrections in #170 awaited Dự. Cooking Mode cases #159 and backend-070 reconciliation #160 still had Request changes. | Address feedback/conflicts in #159/#160, consolidate test/Bug Bash results from evidence and review management PR #165. |

#### Confirmed Decisions and Scheduling
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting/source-check assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Decision ID | What Hưng confirms was agreed/reported | Limits of the record |
| --- | --- | --- |
| S5-SU2-D01 | The team agreed to Code Freeze. Members could finish planned PA5 features, fix defects and layout issues, test, update documentation and AI logs, review PRs, resolve conflicts, merge and package the release. | No new features outside the agreed scope. The team set no specific effective hour. |
| S5-SU2-D02 | Keep existing owners and estimated Jira/PA5 targets; changes require group agreement. No new deadlines were agreed in this meeting. | Estimates are not converted to new meeting commitments. No assignee, Due Date or start date is changed by these minutes. |
| S5-SU2-D03 | Members updated progress and reminded one another to complete AI logs and testing; full acceptance was not declared. | No complete five-member AI-log audit, aggregate core-case Pass/Fail total, completed 090 verification or final RC acceptance is established. |
| S5-SU2-D04 | Prioritize defects affecting the main demo flows. Log them in Jira as **Bug** and assign fixes to the owner of the affected feature. | Retest fixes and record outcomes before acceptance. |

#### Confirmed Follow-up Actions
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting/source-check assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

The table records work outstanding at the meeting. Owners retained the existing estimates. The group agreed to discuss any schedule changes together.

| Action ID | Existing work to continue | Owner | References / handoff | Status |
| --- | --- | --- | --- | --- |
| S5-SU2-A01 | Address editor/test review feedback, close remaining acceptance criteria and organize integrated verification. | Hưng | SCRUM-94/103/92; #146, #165, #170–#174, respecting #174's 19:38 creation time. | Open; linked PRs are not automatically approved/merged. |
| S5-SU2-A02 | Review frontend follow-ups, clarify T030 storage policy and support integration/status reconciliation. | Duy | SCRUM-93/96; #171–#174; earlier #168 code approval did not settle the policy wording. | Open. |
| S5-SU2-A03 | Update architecture/schema and complete reconciliation confirmation. | Hiển | SCRUM-110/124; #162. | Open. |
| S5-SU2-A04 | Address nutrition review, prepare RC/integration evidence, align 030/031 mirrors and review assigned evidence. | Dự | SCRUM-97/98/101/126; #143/#144/#146/#170. | Open. |
| S5-SU2-A05 | Correct test/reconciliation PRs, consolidate measured results and review management documentation. | Chung | SCRUM-106/108/128; #159/#160/#165. | Open. |

#### Post-meeting verification and evidence
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting/source-check assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

- The [supplementary verification guide](scrum-114-demo-follow-up-guide.md) was initially a preparation-only document. Hưng subsequently performed the guided manual run and supplied results; see the [11/12 demo result report](scrum-114-demo-results-2026-12-11.md) and [current ledger](evidence/scrum-114-demo-2026-12-11/manual-results.json). The helper setup started at **21:56:02 ICT**, after the meeting. Exact manual start/end were not separately supplied. The guide’s blank template remains reusable; it is not itself execution evidence.
- Reported outcomes cover Author registration/verification, draft persistence/offline sync, submit/approve/publication, guest search/detail, bookmark/collection save and unsave, planner import scaling (4 servings → 400 g Rau cải / 1 g Muối), checklist persistence and Cooking Mode with 10-second audible timer/completion. Hưng also confirms a 4-star review persisted after F5 in another session. Codex’s later public readback returned 0 reviews; both sources and the unconfirmed Cook setup/session identity are retained separately in the result report. Do not present this as an independently reproduced all-green API/RC run or as evidence of a demo during the meeting.
- A later [independent browser audit](../../../test/scrum-94-ui-audit-2026-12-11.md) was operated by Codex on a separate isolated stack, with real API flows and screenshots before/after local header/Admin layout fixes. Desktop and mobile runs reproduced a **shopping checkbox state loss after reload**. This is additional evidence; the earlier reported manual Pass remains a historical statement, and full RC acceptance remains open. The fixes were local at the time of the audit. [PR #175](https://github.com/ThanhDu14/WikiCook/pull/175) subsequently merged them and the shopping checklist repair into `main` at `d23df10`.
- The later [shopping tick repair and retest](../../../test/shopping-checked-persistence-2026-12-11.md) verifies acknowledged online check/uncheck survives F5 and a new session; negative save failures roll back and are reported. Original Fail records remain unchanged. This is a separate Codex-operated post-meeting test, not full offline-sync acceptance or evidence of a demo during Standup 02.
- Hưng confirmed the decisions and sequence on 13 December. Duy is the assigned reviewer for the revised Standup 02 minutes. Review of the code in #175 does not establish approval of these minutes.

### 2.4. Meeting 4 — Sprint 5 Review and Retrospective (`SCRUM-115`)
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

**Session record.** The five members continued directly from Standup 02 on 11 December. Hưng, Duy, Hiển, Dự and Chung attended the entire Google Meet session (19:15–21:30 ICT). There was no fixed facilitator. Each member took notes and Hưng consolidated the record. The meeting numbers identify agenda items within the same call. Hưng supplied the account of the discussion and decisions. Codex drafted the English minutes from those confirmations.

#### Sprint Review — progress and outstanding work
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Each member reported completed and outstanding work. The team checked Jira tasks and GitHub merges, pending reviews and conflicts against the PA5 brief. **The team judged that it had met most Sprint 5 goals and left the sprint open in Jira.** The core flows were ready for demo preparation. Nutrition and allergens (090) were still in development, and integration and verification continued into the handover period. The team did not grant final acceptance.

| PA5 area | Agreement at the review | Work still required |
| --- | --- | --- |
| A — Testing | Each member would finish their assigned cases. Chung would consolidate evidence and coordinate Bug Bash. | Run integrated tests, record Jira Bugs and retest fixes. Verify live AI behavior and accuracy. The team did not sign off the full test set or a final pass count. |
| B — Final product demo | Keep the three flows in the [demo script](scrum-111-demo-script.md) — Contribution & Moderation, Meal Preparation, and Cooking & Feedback. All five members would present. | Refine the script, rehearse end to end and prepare alternatives for network or AI failures. The session did not include a live demo. |
| C — Reflection and AI use | Each member would complete their AI log and distinguish personal work and verification from AI assistance. Hiển would consolidate individual contributions and lessons for SCRUM-112. | Cross-check the logs against commits and documentation. Use both retrospectives below as input to the reflective report. |
| D — Documentation and submission | Hưng would finalize the Project Plan and Sprint Report, Hiển the architecture and diagrams, Chung the QA audit, and Dự the PDFs and submission package. | Check the complete documentation, source and supporting evidence together before sign-off. |

**Acceptance criteria agreed for handover.** The core features must run on Docker Compose and all three demo flows must work end to end. Required PRs must pass review and CI and be merged into `main`. The team must complete testing, resolve critical defects and document remaining limitations. Documentation, Spec Kit, AI logs and source must agree. The team must also verify that `PA5-Group05.zip` can be installed and run in a clean environment.

Questions for the TA remained open. The team would continue following up on the outstanding points. The review established no new official submission date, demo schedule or grading clarification.

#### Sprint 5 Retrospective — Glad, Sad, Mad
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Theme | Team observations |
| --- | --- |
| Glad | Members took ownership of their work and helped each other. Peer reviews caught defects before merge. Several features came together in end-to-end flows, the interface improved, and the team expanded test coverage and retained more evidence. AI helped with implementation, testing and documentation. |
| Sad | Reviews took longer than expected and shared documents frequently conflicted. System testing started late, some tasks ran past estimates and Jira updates lagged behind actual progress. Reconciling Spec Kit with code took time, and some features still needed verification in a real environment. |
| Mad | Repeated conflicts in AI logs and shared files consumed time. Frontend and backend dependencies and the review backlog slowed integration. Documentation, testing and packaging work accumulated near handover, while provider access and quota constrained live AI tests. |

#### Project Retrospective — PA1 through PA5
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Theme | Team observations |
| --- | --- |
| Glad | The team turned the original WikiCook idea into a runnable product. Scrum and Jira helped organize the work, Spec Kit connected specifications to implementation, and peer review and CI supported integration. The team used AI in the product and in development, improved documentation through successive reviews and built technical, teamwork and project management skills. |
| Sad | The team would have benefited from more accurate estimates, earlier agreement on architecture and API contracts, and earlier frontend/backend integration. Jira, AI logs and Spec Kit needed more consistent updates from the start. Automated and integration tests came too late. |
| Mad | The scope stretched the available time and people. Coordinating schedules and dependencies across features was difficult. The team had to balance course documentation with product delivery, verify AI output and code quality, and keep specifications, code and documentation consistent. |

**For the next project**, define the minimum viable product and prioritize its core features. Agree on architecture, API contracts and coding conventions early. Start CI, tests and peer review in the first sprint and demonstrate an integrated build after every sprint. Update Jira and documentation alongside code, standardize how the team uses, verifies and records AI assistance, and reserve time for integration, fixes and acceptance.

#### Agreed actions and ownership
*Performed by: Lê Quốc Hưng (LqHung06), with Codex drafting assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

For the remaining PA5 work, the team agreed to set a daily review window, arrange backup reviewers, keep PRs small and synchronize branches with `main` regularly. Members would integrate and test changes throughout the remaining work and update Jira as progress changed. No specific review hour or backup roster was recorded.

| Owner | Follow-up responsibility |
| --- | --- |
| Hưng | Track overall progress, Jira and management documents, including the Sprint Report and Project Plan (SCRUM-114/115). |
| Duy | Coordinate technical integration, API dependencies and the final demo script (SCRUM-96/111). |
| Hiển | Keep architecture and diagrams current and consolidate team contributions and reflections (SCRUM-110/112). |
| Dự | Prepare the deployment environment, release build, PDF export and package (SCRUM-101/117). |
| Chung | Coordinate testing, Bug Bash, evidence collection and the final QA audit (SCRUM-108/116). |
| All members | Own assigned tasks, fix and retest defects in their features, and keep Jira and AI logs current. |

**Timing and closing decision.** Apply the immediate actions during the rest of PA5 and complete product-impacting work before packaging. Keep the existing Jira estimates unless the group agrees to changes. Carry the longer-term process improvements into future projects. The sprint remained open when the call ended at 21:30 ICT. The team prioritized completing functionality, verification and documentation before submission.

### Historical Standup 02 Preparation — 05–08/12/2026 (formerly §2.3)
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

> **Archived preparation.** The blank fields and planned dates below reflect the information available on 8 December. See §§2.3–2.4 for the actual session.

Planned for **08/12/2026, 22:00 ICT**. Prepared on 05/12 and refreshed on 08/12 against `main @ c213853` and current GitHub evidence; Jira read-back remains dated 07/12. **The meeting has not been recorded as held.** Everything below is an agenda, checklist or blank record. Recheck live sources at the meeting; the preparation snapshot is not its outcome. Standup 01 remains in §2.2; SCRUM-114 requires this actual record and Duy’s review before completion.

#### Standup 02 Logistics and Member Updates — To Fill After the Meeting
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Actual field | Record |
| --- | --- |
| Date / start–end time / timezone | TBC |
| Platform / location | TBC |
| Attendees / absences / partial attendance | TBC; do not copy Standup 01 attendance |
| Facilitator / note taker / consolidation | TBC |
| Source and confirmation date | TBC |
| Build/tag/SHA actually demonstrated | TBC |

| Member | Completed since Standup 01 | Next work / target | Blockers, requested help and owner |
| --- | --- | --- | --- |
| Hưng | TBC | TBC | TBC |
| Duy | TBC | TBC | TBC |
| Hiển | TBC | TBC | TBC |
| Dự | TBC | TBC | TBC |
| Chung | TBC | TBC | TBC |

#### Proposed Readiness Agenda — Preparation Snapshot 08/12
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Topic / question to ask | Owner to report | Evidence to bring / current preparation context |
| --- | --- | --- |
| Are contribution → moderation → search/detail flows working on one clean Compose SHA? | Duy, Chung, Dự, Hưng | Backend #129, frontend #128 and Admin #123 are merged. Main 209e376 passed the existing 060 real-API Chromium journey (1/1; evidence [#147](https://github.com/ThanhDu14/WikiCook/pull/147), approved by Duy and merged 08/12). SCRUM-103 also exercised real publication APIs with a local stub; visual detail/import and #132 findings remain open. No full clean/upgrade RC sign-off. |
| Are bookmarks 080 and nutrition/allergen 090 connected to the real detail page? | Hiển, Dự | #134 remains open; #143 has revised US5–US7 code but still needs changes (recalculation before commit and an asynchronous allergen test). Neither 080 nor 090 is on main. Detail/import remains #119. Bring reviewed contracts and measured results. |
| Does import 040 work with planner data, and does Cooksnap survive app restart? | Dự, Chung | #119 remains open; real import and media persistence need integrated evidence. |
| Are ≥50 core manual cases reviewed and ready/executed, with 090 verification? | Chung and all testers | #127/#130 cases and #145 are merged. SCRUM-103 early evidence: 11 Pass / 3 Blocked ([#146](https://github.com/ThanhDu14/WikiCook/pull/146), review Dự). Bring per-suite reviewed/executed counts; live/date/RC gates remain (see below). |
| Are every failed case and retest linked to a real Jira Bug? | Chung, feature owners | Bring Bug keys, severity, reproduction, fix PR and affected regression cases. Review remaining smoke-script findings in #132; #135 Q22 exit/self-test correction is merged. |
| What remains for 010/011 and Spec Kit mirrors? | Hiển and all reconciliation owners | [#135](https://github.com/ThanhDu14/WikiCook/pull/135) and [#136](https://github.com/ThanhDu14/WikiCook/pull/136) approved/merged 08/12 (0affa9e / c213853). Q22 stub, mirror and tracked-upload findings resolved; post-merge backend/frontend CI passed. Remaining: owner-specific reconciliation DoD, collection-dependent deletion and final RC checks. #131 is merged; confirm child status with its owner. |
| Are five AI logs current? | Duy and all five | Standup 01 only reminded members; actually inspect logs this time and record specific missing sessions/owners. |
| Can the team declare Code Freeze at 23:59 on 08/12? | Hưng, Duy, Hiển, Chung | Name remaining scope/bugs, proposed exceptions, owners and dates; no automatic freeze declaration. |
| Are rc.1, Bug Bash, rehearsal, PDF/ZIP and TA dates ready? | Dự, Chung, Duy, Hưng | Plan rc.1/Bug Bash 09/12 and rehearsals 10/12, 12/12; #126 merged 06/12. Final exports/ZIP still belong to SCRUM-117. Confirm official course dates and sprint closeout/extension. |

SCRUM-103 evidence remains from main 209e376: cases 02/14 await the authorized real provider configuration Hưng will supply; 04 requires its date/clock precondition. These early results do not establish live or final RC acceptance. Recheck all suite totals at the meeting.

#### Demo and Test Evidence Checklist — Meeting-Time Results Pending
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

- [ ] Record exact source/tag, image IDs, migration state, clean/upgrade setup and AI mode used.
- [ ] Demonstrate the three PA5 flows with role-separated synthetic accounts and state each fallback explicitly.
- [ ] Collect at least one actual result per required handoff; attach evidence and Bug keys for failures.
- [ ] Review five UC case suites plus 090; separate case count, reviewed count and execution count.
- [ ] Inspect five AI logs and canonical/src/specs parity, with owner-specific follow-ups.
- [ ] Record Code Freeze decision/exceptions and rc.1/Bug Bash readiness from the discussion.
- [ ] Confirm the real next actions, deadlines, TA answers and whether the Jira sprint needs extension.

Preparation-only Jira follow-up on 07/12: SCRUM-91 and Hưng’s reconciliation child SCRUM-127 are now Done after assigned approval/merge and scoped DoD checks. Parent SCRUM-92 is In Progress until other owners complete their children. SCRUM-94/103 remain In Review for the new evidence PRs, with remaining execution/RC gates explicit. No other owner’s task, deadline or start date was changed. This is not an 08/12 meeting decision.

#### Standup 02 Decisions and Actions — Blank Record
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Decision ID | Decision actually agreed | Evidence / participants confirming | Date recorded |
| --- | --- | --- | --- |
| TBC | TBC | TBC | TBC |

| Action ID | Action or blocker | Owner | Agreed target (ICT) | Jira / PR / test evidence | Status |
| --- | --- | --- | --- | --- | --- |
| TBC | TBC | TBC | TBC | TBC | TBC |

Replace the blank rows only with actual meeting information. A checkbox here means evidence was collected, not that a feature passed. No attendance, approval, QA result or future meeting outcome is inferred from this preparation.

## 3. Work Done Outside Jira and Spec Kit Reconciliation (SCRUM-92)
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

### 3.1. Audit Baseline and Recording Rules
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

This source audit was performed on 03/12/2026 against `main @ da8ed04`, GitHub PR metadata and the git history. This branch includes the planning report from pending PR #124. Jira access was restored on 03/12/2026. All 115 existing project issues were read across both result pages before creating any issue. Six retrospective tasks and five assigned subtasks were then created and read back. The 01/12 Jira snapshot in §1.2 is historical.

Dates below use ICT. Source dates, PR merges, specification status and runtime acceptance represent different evidence. The live duplicate check confirmed that SCRUM-55/56 already cover the original BE/FE Shopping List US1/US2 scope. Create only the uncovered scope, preserve the real dates, use label `retroactive`, keep the start date empty and record that the work predates the issue. Completed historical scope can be recorded as Done after the duplicate/scope check. Reconciliation subtasks remain open until their owner and reviewer verify the artifacts. The six new retrospective tasks are in Sprint 38; the five subtasks are tracked under its SCRUM-92 parent. All 11 have an empty start date. Retrospective tasks have the recording date 03/12/2026 as their due date and were moved to Done on that date; actual implementation dates remain in their descriptions. The five subtasks are due 05/12/2026.

### 3.2. Work Done Outside Jira — Evidence and Coverage Check
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Feature / scope | Main contributor | Git evidence and date | Merged PR evidence | Jira coverage to confirm |
| --- | --- | --- | --- | --- |
| 020 search and frontend | Nguyễn Đức Duy | Backend commits `a254c24`–`ba8c03c` on 09/11. UI delivered 10–12/11, shared UX update 18/11. | #77 plan, #78/#81 backend, #82 UI, #102 UX | [SCRUM-118](https://wikicook.atlassian.net/browse/SCRUM-118) records merged Search/Home delivery. Later shared UX is SCRUM-123. |
| 030 meal planner | Nguyễn Thành Dự | 030 calendar/date implementation `39a17f2` on 30/10; entities `96b2ec8` and endpoints `8ce7dc2` on 02/11, by Nguyễn Thành Dự. PR #64 merged 06/11. The later dietary-profile integration dependency `25b7985` on 17/11 belongs to **Mai Văn Hiển's 011 / SCRUM-75**, not Dự's 030 delivery. | #64 | [SCRUM-119](https://wikicook.atlassian.net/browse/SCRUM-119) records the merged implementation. Existing SCRUM-52 covers UC documentation. |
| 031 planner and shared AI | Nguyễn Thành Dự | AI foundation `8d3fc6e` on 27/10. Shared diet rules/eligible-query implementation `d8dfb5e` and planner code `4576909` on 30/10; main US1–US5 delivery in #79 on 10/11. | #45, #62, #65, #79 | [SCRUM-120](https://wikicook.atlassian.net/browse/SCRUM-120) records merged planner/shared AI delivery. Existing SCRUM-52/89 cover UC and DevOps scopes. |
| 040 BE US1/US2 | Lê Quốc Hưng | Implementation `610e8a9` on 29/10; blocker corrections 31/10–01/11. | #52, #59 | Confirmed existing SCRUM-55 covers this slice. Retain PR #52/#59 evidence. |
| 040 FE US1/US2 | Nguyễn Đức Duy | Frontend 31/10–03/11; #63 merged 03/11. | #63 | Confirmed existing SCRUM-56 covers this original slice. Retain PR #63 evidence. |
| 040 later checklist/UX | Lê Quốc Hưng; Nguyễn Đức Duy | `5f60047` adds local checkbox/progress on 04/11; `13591d8` updates UX on 18/11. | #102 contains shared UX | [SCRUM-122](https://wikicook.atlassian.net/browse/SCRUM-122) records Hưng’s local toggle; [SCRUM-123](https://wikicook.atlassian.net/browse/SCRUM-123) records Duy’s shared UX. Backend US3–US5 and meal-plan import remain incomplete. |
| 050 independent frontend | Lê Quốc Hưng; Nguyễn Đức Duy for later UX | PR #86 includes work from 10–11/11 and merged 12/11. `5ad940f` adds UX changes on 18/11. | #86 approved by Duy; #102 UX | [SCRUM-121](https://wikicook.atlassian.net/browse/SCRUM-121) records the independent implementation; SCRUM-123 records shared UX. Live/device gates remain open. |

PR links use the WikiCook repository, for example [#86](https://github.com/ThanhDu14/WikiCook/pull/86) and [#59](https://github.com/ThanhDu14/WikiCook/pull/59). Commit dates were checked against git, and merge dates against GitHub. The assignment's broad 18/11 ranges include later shared UX work.

### 3.3. Spec Kit Inventory and Owner Handoff
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Counts below describe task lines with IDs, accepting both `[x]` and `[X]`. Mirror differences are file-content comparisons, with no file timestamp assumptions. The baseline predates the separate SCRUM-94 branch. “No tasks.md” means the file is absent.

| Feature | Checked / open at baseline | Missing mirror files | Different mirror files | Owner and next action |
| --- | --- | --- | --- | --- |
| `010` | 140 / 62 | 7 | 2 | Hiển — reconcile auth and mirror |
| `011` | 78 / 68 | 7 | 2 | Hiển — reconcile profile and mirror |
| `020` | 0 / 44 | 7 | 0 | Duy — reconcile search and mirror |
| `030` | 115 / 5 | 0 | 8 | Dự — reconcile planner and mirror |
| `031` | 85 / 37 | 0 | 8 | Dự — reconcile AI and mirror |
| `040` | 34 / 47 | 7 | 1 | Hưng BE / Duy FE — see current audit |
| `050` | 54 / 0 | 7 | 1 | Hưng — independent feature and remaining gates |
| `060` | 0 / 42 | 7 | 0 | Duy / Hưng — SCRUM-93/94 branches |
| `070` | 74 / 6 | 0 | 1 | Chung BE / Duy FE — reconcile and mirror |
| `080` | No tasks.md | 0 | 0 | Hiển — SCRUM-99 |
| `090` | 0 / 82 | 0 | 0 | Dự — SCRUM-97/98 |
| `100` | No tasks.md | 0 | 2 | Chung — PR #123 remains open |

Hưng's changes check T001 for 040 from the Maven dependency declarations, correct the obsolete creation/lookup blocker note, and add evidence for remaining BE work. The 040 count becomes 35 checked / 46 open. Its missing repository/controller IT, meal-plan ingestion, qualitative-unit and sync/aisle/clear tasks remain open. Feature 050 retains 54 checked local tasks with explicit live integration and physical-device gates. Both feature statuses now describe the merged implementation boundaries.

All 040/050 source artifacts are copied to `src/specs/`, including plans, contracts, research and verification notes. The other owners must reconcile their canonical artifacts and synchronize their mirrors after review. No feature is marked fully accepted on an RC in this audit.

### 3.4. Created Jira Reconciliation Subtasks
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

The duplicate check found no existing reconciliation subtasks. The following five were created under [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92), assigned as below and verified with due date 05/12/2026 and an empty start date. Duy coordinates review at parent level. Mai Văn Hiển (`MaiHien3507`) is the assigned reviewer of Duy’s SCRUM-125, as confirmed in its Jira description on 04/12/2026; Hưng coordinates the parent task.

| Jira subtask and scope | Assignee | Required scope and acceptance | Evidence at creation (03/12) |
| --- | --- | --- | --- |
| [SCRUM-124 — 010/011](https://wikicook.atlassian.net/browse/SCRUM-124) | Mai Văn Hiển | Compare auth/profile code, merged PRs and remaining gaps with every task. Update status, evidence and mirror, identify pending SCRUM-100 work. | Inventory available; owner confirmation pending. |
| [SCRUM-125 — 020 and FE 040/070](https://wikicook.atlassian.net/browse/SCRUM-125) | Nguyễn Đức Duy | Reconcile search and the two frontend slices, account for actual file names, preserve incomplete integration tasks, update mirrors and AI log. **Reviewer: Mai Văn Hiển (`MaiHien3507`).** | Inventory and PR references available; owner confirmation pending. |
| [SCRUM-126 — 030/031](https://wikicook.atlassian.net/browse/SCRUM-126) | Nguyễn Thành Dự | Reconcile planner, AI backend and frontend against tests/PRs. Record live-provider, embedding and handoff gaps, update status/mirrors and AI log. | Inventory available; owner confirmation pending. |
| [SCRUM-127 — BE 040 and 050](https://wikicook.atlassian.net/browse/SCRUM-127) | Lê Quốc Hưng | Correct stale BE notes, record partial tasks and local/live boundary, synchronize both artifact trees, attach source/test evidence for Duy review. | In Progress; local artifact updates complete, reviewer approval and merge pending. |
| [SCRUM-128 — BE 070](https://wikicook.atlassian.net/browse/SCRUM-128) | Trần Nguyễn Công Chung | Reconcile review/Cooksnap BE, **#118 (fix) and #120 (docs)**, preserve pending moderation integration, update mirrors and AI log. | Inventory available; owner confirmation pending. |

Each task must include its PRs, artifact paths, checked/open task counts and unresolved criteria. Each owner checks their AI log against the actual implementation sessions and adds late entries with the original dates and an explicit late-recording note where needed. Record peer approval and the implementing PR before closing each subtask. Four subtasks start in To Do; Hưng’s SCRUM-127 is In Progress.

### 3.5. Verification and Completion Gates
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

- Source review checks the 040 controller routes, service transactions, lookup migrations V401–V403, F1–F4 regression tests, and the 050 recipe reader and completion callback.
- The unchanged cooking-mode source was verified in the SCRUM-94 worktree (its feature tree matches main): 23 Vitest files / 230 tests passed on 03/12/2026. This is a feature regression run. Physical-device and RC acceptance remain pending.
- Mirror equality for 040/050, task counts, report links and Markdown formatting are checked for this change.
- Live Jira duplicate searches and all 11 issue creations are complete. Read-back confirmed assignees, task types, parent, Sprint 38, due dates and empty start dates. See the [audit comment on SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92?focusedCommentId=10043).
- Remaining owners' artifact reconciliation, Duy's review and eventual RC confirmation remain open. SCRUM-92 is in progress.

### 3.6. Dated Reconciliation Follow-up — 09/12/2026
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

This section supplements §3.1–3.5 using **main @ `6146583`**, the current Jira records and selected GitHub merge/review metadata. The earlier source counts, owners and workflow states remain historical; they are not rewritten as 09/12 results. See the [complete evidence and handoff report](scrum-92-reconciliation-2026-12-09.md) and its three JSON snapshots.

| Evidence area | 09/12 observation | Remaining gate |
| --- | --- | --- |
| Feature mirrors | 12 features, 106 files in each tree; none missing or mirror-only. 16 substantive differences remain in 030/031 (8 each). Shared constitution + 5 templates match. | Dự reconciles canonical content and mirrors under SCRUM-126; Duy reviews. |
| Jira children | SCRUM-124/125/126/128 remain To Do; SCRUM-127 remains Done. Parent SCRUM-92 is In Progress. Existing due dates remain 05/12. | Owner evidence and assigned review, not automatic closure after a merge. |
| Previously accepted scope | #125 is merged with Duy approval; Hưng's 040/050 reconciliation completion stays recorded. #150 subsequently put Cooking Mode on the API reader. | Later 050→070/device/RC checks remain separate; the 03/12 MockRecipeReader observation stays historical. |
| Changed source/status context | 010/011 still show pre-implementation wording; 030/031/080 are Draft despite merged work. V501/V502 and the embedding listener exist; some task dependency notes lag source. 011 retention T098a/T098b and 060's dated numeric status need owner follow-up. | Refresh dated status and actual criteria without ticking other members' tasks or equating checklist totals with acceptance. |
| Retroactive records / open evidence | SCRUM-118–123 remain Done. #146/#164/#165/#167/#168 are still open at observation; their results/drafts are branch evidence. | Keep existing ticket provenance and pending assigned reviews. #159 has a new revision awaiting a separate review. |

This follow-up did not change Jira, another owner's artifacts/checkboxes, deadlines or meeting facts, and did not execute runtime tests. SCRUM-92 is not declared complete. Duy's review and the four owners' remaining reconciliation are still required.

### 3.7. SCRUM-126 Result — 030/031 Meal Planners and AI (13/12/2026)
*Performed by: Nguyễn Thành Dự (ThanhDu14) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Nguyễn Thành Dự (ThanhDu14)*

Source: **main @ `2249b29`**, the tests on that commit and the merged PRs #45, #62, #64, #65, #79 and #145 (031 US6/US7, 07/12; Jira [SCRUM-119](https://wikicook.atlassian.net/browse/SCRUM-119), [SCRUM-120](https://wikicook.atlassian.net/browse/SCRUM-120)). Each decision is written next to its task in `tasks.md` as "đối soát 13/12/2026, SCRUM-126". Earlier dated notes are kept.

| Feature | Checked / open at baseline (03/12) | Checked / open now | Mirror files different |
| --- | --- | --- | --- |
| `030` | 115 / 5 | 119 / 3 | 0 (was 8) |
| `031` | 85 / 37 | 109 / 13 | 0 (was 8) |

Between 03/12 and today, the counts of `main` itself moved: 030 had 117 / 5 and 031 had 107 / 15 before this review. Ticked in this review, each with evidence:

| Task | Evidence |
| --- | --- |
| 030 T024 | The `/api/**` rule in spec 010's `SecurityConfig`. `SecuredRoutesIT` R13 asserts 401 `UNAUTHENTICATED` on `/api/v1/meal-plans/{week}`. The controller uses `CurrentUserId`, a rename of the planned `CurrentUser.java`. |
| 031 T100 | `tools/openapi-compare/compare.mjs` against `/v3/api-docs` of a Docker Compose build of `main @ 2249b29`: 031 has 5/5 operations and 030 has 9/9, with no difference and no extra route. |
| 030 T109, 031 T104 | Both feature folders copied to `src/specs/` per `src/README.md` §5; `diff -r` is empty. |

Still open, recorded with the reason and owner:
- **Unblocked but not done.** 031 T085a: migrations V501/V502 now exist, but `JdbcTasteProfileQuery` is not a bean, so US7 runs with an empty taste profile.
- **Partial.**
  - T091: unit and reconcile-job tests only.
  - T093: the archived-with-embedding case is untested.
  - T095: the listener covers 3 of 4 events; `RecipesImportedEvent` does not exist, and `EmbeddingReconcileJob` covers imports.
  - T101: quickstart partial.
  - 030 T104: no real screen reader yet.
- **Not run.**
  - 030 T107 quickstart Q1–Q19 on the RC.
  - 030 T108 and 031 T102 traceability.
  - 031 T097 live evaluation (needs a key).
  - 031 T098 security check.
  - 031 T099 k6 script.
- **Waiting on another PR.** 031 T103: `full-schema.md` still names `V302__ai.sql`; PR #162 (SCRUM-110) rewrites that section.
- **Not started.** 031 T105–T107, the dish-role rework (FR-007a).

Spec status lines now read "Implemented on main", followed by the open items. Only the contract comparison ran against a live build. Every other decision comes from reading source and tests, and is not an RC acceptance result.

### 3.8. Dated Reconciliation Follow-up — 14/12/2026 (`SCRUM-92`)
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance and Codex for the post-merge update | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

Baseline: **`main @ 4d97787`** (after PR #160 merged). Automated comparison across all 12 feature directories in `specs/` and `src/specs/` confirms **12/12 mirrors have 0 file differences** on `main` (resolving all 16 differences in `030`/`031` noted in §3.6). Earlier snapshots (§3.1–§3.7) are preserved unchanged. No other member's Jira subtask was transitioned in this update.

| Subtask / Owner / Reviewer | Merged evidence on `main @ 4d97787` | Spec & task counts on `main` | Readiness classification & concrete remaining action |
| --- | --- | --- | --- |
| [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124) — Hiển (`010`/`011`); reviewer Duy | #135, #136, #137, #138, #139, #163 merged; 0 mirror diffs | `010`: 163/213; `011`: 123/157 | **Spec and code diverge.** `specs/010-user-authentication-roles/spec.md` and `specs/011-user-profile-dietary/spec.md` still carry outdated pre-implementation `Status: In Review (2026-11-09/11; needs approval before implementation)`. Hiển refreshes both `Status` lines (and mirrors), tracks the open retention work described below and obtains Duy review before closing `SCRUM-124`. |
| [SCRUM-125](https://wikicook.atlassian.net/browse/SCRUM-125) — Duy (`020`, FE `040`/`070`); reviewer Hiển | [#131](https://github.com/ThanhDu14/WikiCook/pull/131) merged with Hiển’s approval (Duy AI log §28); 0 mirror diffs across `020`/`040`/`070` | `020`: 39/44; `040`: 44/81; `070`: 76/80 | **Likely ready pending Jira/reviewer confirmation:** verify whether Hiển's #131 approval covers the full `SCRUM-125` DoD (including `020` open items and FE `040`/`070` attribution) before transitioning Jira from To Do to Done. |
| [SCRUM-126](https://wikicook.atlassian.net/browse/SCRUM-126) — Dự (`030`/`031`); reviewer Duy | #145 and #179 merged; 0 mirror diffs (was 16); §3.7 recorded | `030`: 117/120; `031`: 109/122 | **In Review.** Hưng approved #179. [Duy’s post-merge check](https://github.com/ThanhDu14/WikiCook/pull/179#issuecomment-7670548808) confirmed mirror parity, §3.7 and AI log entries 35–45. Dự and Duy can now confirm closure in Jira. |
| [SCRUM-127](https://wikicook.atlassian.net/browse/SCRUM-127) — Hưng (BE `040`, `050`); reviewer Duy | #125 merged with Duy approval | `040`: 44/81; `050`: 54/54 | **Done** (verified; do not reopen). |
| [SCRUM-128](https://wikicook.atlassian.net/browse/SCRUM-128) — Chung (BE `070`); reviewer Duy | [#160](https://github.com/ThanhDu14/WikiCook/pull/160) merged on 14/12 at 14:15 ICT (`4d97787`) with Duy’s approval. Chung’s AI log retains #159 as Mục 21 and records SCRUM-128 as Mục 22. | `070`: 76/80 checked (was 74/80). T070 and T071 checked. | **To Do in Jira.** Duy to review the retention gap below. T066–T069 remain open for the load benchmark, EXIF inspection, mobile gestures and self-review UI check on RC. |

**14 December Jira and source check (Codex-assisted).** The query `parent = SCRUM-92` returned five subtasks. SCRUM-124, SCRUM-125 and SCRUM-128 were To Do, SCRUM-126 was In Review and only SCRUM-127 was Done. For 030, the 117/120 count excludes the two struck-through rows T060 and T068. Including those rows gives 119/122 as in §3.7.

[PR #163](https://github.com/ThanhDu14/WikiCook/pull/163) changed the 011 specification and mirror. On `4ff7481`, [AccountDeletionService](https://github.com/ThanhDu14/WikiCook/blob/4ff7481/src/backend/wikicook-app/src/main/java/com/wikicook/profile/service/AccountDeletionService.java#L106) still calls `cooksnaps.deleteAll`. [JdbcCooksnapCleanup](https://github.com/ThanhDu14/WikiCook/blob/4ff7481/src/backend/wikicook-app/src/main/java/com/wikicook/profile/port/JdbcCooksnapCleanup.java#L24-L26) deletes rows and schedules file deletion. The [confirmation copy](https://github.com/ThanhDu14/WikiCook/blob/4ff7481/src/frontend/src/features/profile/strings.vi.ts#L167-L176) still lists photos under deleted items.

**Local deletion test (14/12, Codex, `4ff7481`).** MockMvc, PostgreSQL 16 Testcontainers and local storage used synthetic accounts and files. After `POST /api/v1/me/deletion` returned 204, the review was anonymous but the Cooksnap row disappeared. The original and thumbnail went from HTTP 200 to 404. The other account’s photo remained. Bypassing only `CooksnapCleanupPort.deleteAll` in a test retained the row with `user_id=NULL` and both GETs returned 200. #160 changed documentation only. The control run demonstrates a possible fix and does not establish RC acceptance.

**Follow-up.** Hiển owns 011 T098a/T098b under [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124?focusedCommentId=10080). Chung should verify 070 Edge Case 5 and FR-019 with Hiển, including the public review response and deleted-author label. Duy should review the [070 task notes](../../../../specs/070-review-cooksnap/tasks.md) and the distinction between T041 coverage and retention before closing SCRUM-128.

Parent **`SCRUM-92`** remains **In Progress** until all five subtasks (`SCRUM-124`–`128`) satisfy their DoD and Duy accepts the parent handoff.

### 3.9. Reconciliation after the Cooksnap fix
*Performed by: Lê Quốc Hưng (LqHung06) with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending for this report update | Edited by: Lê Quốc Hưng (LqHung06) with Codex*

**15 December 2026, main `1207a0d`.** This update supersedes the open retention finding in §3.8. All 12 canonical feature directories match their submission mirrors. Counts below refer to the checkboxes on main. Jira review and RC acceptance are tracked separately.

| Subtask and owner | Merged evidence | Checked / open | Review and remaining work |
| --- | --- | --- | --- |
| [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124) — Hiển | [#186](https://github.com/ThanhDu14/WikiCook/pull/186) (`138b45c`) classified 84 open items and checked 17. [#187](https://github.com/ThanhDu14/WikiCook/pull/187) (`1207a0d`) completed 011 T098a/b. See the [reconciliation report](scrum-124-reconciliation-2026-12-15.md) and [Hiển’s log](../../../ai_log/ai_log_hien.md), entries 60–61. | [010](../../../../specs/010-user-authentication-roles/tasks.md) 172 / 41. [011](../../../../specs/011-user-profile-dietary/tasks.md) 133 / 24, up from 131 / 26 after #186. | Hưng approved [#186](https://github.com/ThanhDu14/WikiCook/pull/186#pullrequestreview-6345069605) and [#187](https://github.com/ThanhDu14/WikiCook/pull/187#pullrequestreview-6345057133). Duy is the assigned Jira reviewer. His confirmation remains pending. The reconciliation report lists outstanding work including mail delivery and data retention. |
| [SCRUM-128](https://wikicook.atlassian.net/browse/SCRUM-128) — Chung | [#160](https://github.com/ThanhDu14/WikiCook/pull/160) (`4d97787`) reconciled backend 070, including storage and moderation. [Chung’s log](../../../ai_log/ai_log_chung.md) retains #159 as entry 21 and #160 as entry 22. | [070](../../../../specs/070-review-cooksnap/tasks.md) 76 / 4. T070 and T071 were checked. | [Duy approved the reconciliation](https://github.com/ThanhDu14/WikiCook/pull/160#pullrequestreview-6313250615). The log conflict was resolved before merge. T066–T069 remain open for load, EXIF, mobile interaction and self-review checks on RC. |

**Retest of the [14 December finding](https://wikicook.atlassian.net/browse/SCRUM-124?focusedCommentId=10080).** The [local review of #187](https://github.com/ThanhDu14/WikiCook/pull/187#pullrequestreview-6345057133) on `b57f683` used PostgreSQL Testcontainers, local media and synthetic accounts. Deletion returned 204. The review and Cooksnap retained null author IDs, the public API showed “Người dùng đã xóa” without an avatar, and the rating aggregates stayed unchanged. The original and thumbnail returned 200. A hidden photo stayed out of the list and both URLs returned 404. The confirmation screen now lists photos as retained.

Codex ran 28 unit tests, 43 integration checks including two temporary probes, and 198 frontend tests. After the documentation merge, [backend CI](https://github.com/ThanhDu14/WikiCook/actions/runs/49472380788) and [frontend CI](https://github.com/ThanhDu14/WikiCook/actions/runs/49472380779) passed on `552c0c6`. Compose Q22, S3 and RC verification remain outstanding. The parent SCRUM-92 still requires all five child issues and Duy’s review.

### 3.10. Search, shopping and reviews reconciliation
*Performed by: Lê Quốc Hưng (LqHung06) with Codex | Reviewed by: Nguyễn Đức Duy (SCRUM-92, pending for this revision) | Edited by: Lê Quốc Hưng (LqHung06) with Codex*

**15 December 2026.** Jira shows **3 of 5** [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92) subtasks Done. SCRUM-126, SCRUM-127 and SCRUM-128 are Done. SCRUM-124 is In Review and SCRUM-125 is To Do. This supersedes the workflow snapshot in §3.8.

**[SCRUM-125](https://wikicook.atlassian.net/browse/SCRUM-125) — Duy.** [Hiển approved the original reconciliation](https://github.com/ThanhDu14/WikiCook/pull/131#pullrequestreview-6202018628) in [#131](https://github.com/ThanhDu14/WikiCook/pull/131). See [Duy’s AI log](../../../ai_log/ai_log_duy.md), entry 28. The following adjustments compare `main @ 1207a0d` with this PR. The earlier approval covers #131 only.

| Scope | Main checked / open | This PR checked / open | Evidence and remaining work |
| --- | --- | --- | --- |
| [020 search](../../../../specs/020-recipe-search-filter/tasks.md) | 39 / 5 | 38 / 6 | T001 reopened. The seven packages exist without the required package-info files. Duy to complete them or record an agreed change. T002 and T040–T041, T043–T044 remain open. |
| [040 shopping](../../../../specs/040-shopping-list/tasks.md) | 44 / 37 | 45 / 36 | T048 checked. [#119](https://github.com/ThanhDu14/WikiCook/pull/119) mounted the serving selector and import action in [Recipe Detail](https://github.com/ThanhDu14/WikiCook/blob/1207a0d/src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.tsx#L209-L217). The import test uses a mocked endpoint. T051 remains open. |
| [070 reviews](../../../../specs/070-review-cooksnap/tasks.md) | 76 / 4 | 76 / 4 | [ReviewSection](https://github.com/ThanhDu14/WikiCook/blob/1207a0d/src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.tsx#L280-L285) is mounted on the actual route. T066–T069 still need the performance and manual checks described in §3.9. |

Codex ran Vitest on an isolated checkout of `1207a0d` using Node 22.23.4. All **306 tests in 37 files** passed (83 search, 110 shopping-list, 85 reviews and 28 recipe-detail). The three submission mirrors match their canonical directories. This was targeted frontend verification. No RC run was performed.

**[SCRUM-126](https://wikicook.atlassian.net/browse/SCRUM-126) — Dự, Done.** [#179](https://github.com/ThanhDu14/WikiCook/pull/179) merged at `d5f3210`. [Duy confirmed](https://github.com/ThanhDu14/WikiCook/pull/179#issuecomment-7670548808) both mirrors, §3.7 and [Dự’s AI log](../../../ai_log/ai_log_thanhdu.md) entries 35–45. The 030 checklist has 119 checked and 3 open including two retired checked rows (117 / 3 excluding them). The 031 checklist has 109 checked and 13 open. [#162](https://github.com/ThanhDu14/WikiCook/pull/162) subsequently documented V302 and V303. T103 still awaits a checklist update. The reconciliation is complete. Live AI evaluation, privacy checks and RC acceptance remain separate.

**16 December 2026.** [Hiển confirmed the SCRUM-125 reconciliation at `d428f66`](https://github.com/ThanhDu14/WikiCook/pull/184#issuecomment-7766690035) after comparing the three mirrors and independently running all 306 targeted tests. [SCRUM-125](https://wikicook.atlassian.net/browse/SCRUM-125) moved to Done. His confirmation covers only this subtask. The open checklist items above, RC acceptance and review of the full PR remain separate.

**Four of five SCRUM-92 subtasks are Done** (125–128). [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124?focusedCommentId=10081) remains In Review pending Duy’s confirmation of the 010/011 reconciliation. The parent remains In Progress pending that decision and acceptance of the handoff.

### 3.11. Reconciliation on 18 December 2026
*Performed by: Codex at the request of Lê Quốc Hưng (LqHung06) | Reviewed by: Trần Nguyễn Công Chung (pending for this draft) | Edited by: Codex*

Chung merged [#184](https://github.com/ThanhDu14/WikiCook/pull/184) at 18:41 ICT after approval by [Chung](https://github.com/ThanhDu14/WikiCook/pull/184#pullrequestreview-6408825796) and [Duy](https://github.com/ThanhDu14/WikiCook/pull/184#pullrequestreview-6408909480). Jira recorded [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92) as Done at 18:59 ICT. All six retrospective issues ([SCRUM-118](https://wikicook.atlassian.net/browse/SCRUM-118) through [SCRUM-123](https://wikicook.atlassian.net/browse/SCRUM-123)) and all five reconciliation subtasks ([SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124) through [SCRUM-128](https://wikicook.atlassian.net/browse/SCRUM-128)) are Done. At [0975879](https://github.com/ThanhDu14/WikiCook/commit/09758790f28fe2f2ca7580bcb8c7fe1938f54fee), `specs/` and `src/specs/` have the same Git tree, `76fab3229665eb26395ee8f83bbac1192a068b3d`, covering 12 directories. This closes the reconciliation work. The remaining feature tests stay with their assigned owners.

**Jira snapshot.** The 27 original tasks are counted once below. Retrospective records, subtasks and Bugs are excluded. [Open the live Jira filter](https://wikicook.atlassian.net/issues/?jql=project%20%3D%20SCRUM%20AND%20key%20in%20%28SCRUM-91%2C%20SCRUM-92%2C%20SCRUM-93%2C%20SCRUM-94%2C%20SCRUM-95%2C%20SCRUM-96%2C%20SCRUM-97%2C%20SCRUM-98%2C%20SCRUM-99%2C%20SCRUM-100%2C%20SCRUM-101%2C%20SCRUM-102%2C%20SCRUM-103%2C%20SCRUM-104%2C%20SCRUM-105%2C%20SCRUM-106%2C%20SCRUM-107%2C%20SCRUM-108%2C%20SCRUM-109%2C%20SCRUM-110%2C%20SCRUM-111%2C%20SCRUM-112%2C%20SCRUM-113%2C%20SCRUM-114%2C%20SCRUM-115%2C%20SCRUM-116%2C%20SCRUM-117%29%20ORDER%20BY%20key). The 14 December screenshots in §1.3 retain their original capture dates.

| Status | Count | SCRUM issue numbers |
| --- | ---: | --- |
| Done | 7 | 91, 92, 99, 100, 105, 110, 114 |
| In Review | 7 | 93, 94, 95, 96, 98, 102, 112 |
| In Progress | 12 | 97, 101, 103, 104, 106, 107, 108, 109, 111, 113, 115, 117 |
| To Do | 1 | 116 |

**Owner handoff.** The same 27 Jira issues are grouped by assignee below. Issue numbers describe assigned work, not individual effort or sign-off.

| Owner | Done | In Review | In Progress | To Do |
| --- | --- | --- | --- | --- |
| Hưng | 91, 92, 114 | 94 | 103, 115 | — |
| Duy | — | 93, 96 | 104, 109, 111, 113 | — |
| Dự | — | 98 | 97, 101, 107, 117 | — |
| Chung | — | 95, 102 | 106, 108 | 116 |
| Hiển | 99, 100, 105, 110 | 112 | — | — |

**Changes since 16 December.** [#192](https://github.com/ThanhDu14/WikiCook/pull/192) updated the demo script, [#189](https://github.com/ThanhDu14/WikiCook/pull/189) updated search, [#190](https://github.com/ThanhDu14/WikiCook/pull/190) addressed review validation, [#191](https://github.com/ThanhDu14/WikiCook/pull/191) fixed allergen highlighting and [#195](https://github.com/ThanhDu14/WikiCook/pull/195) added deployment infrastructure. These merges preceded [#184](https://github.com/ThanhDu14/WikiCook/pull/184). After that review, [#194](https://github.com/ThanhDu14/WikiCook/pull/194) merged the use-case updates into [main at 0211428](https://github.com/ThanhDu14/WikiCook/commit/021142876b5a60c560bfdd348a96f193257b9e25). Deployment and RC verification still need evidence from [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101).

| Open work | Evidence at the snapshot | Next action |
| --- | --- | --- |
| [#196](https://github.com/ThanhDu14/WikiCook/pull/196) · [SCRUM-140](https://wikicook.atlassian.net/browse/SCRUM-140) and [SCRUM-141](https://wikicook.atlassian.net/browse/SCRUM-141) | Both CI workflows passed. The initial demo exposed unsuitable vegetarian suggestions and incorrect imported serving labels. Branch retests passed with mock AI. | Review the fixes and repeat on the chosen candidate. |
| [#197](https://github.com/ThanhDu14/WikiCook/pull/197) · [SCRUM-94](https://wikicook.atlassian.net/browse/SCRUM-94) and [SCRUM-103](https://wikicook.atlassian.net/browse/SCRUM-103) | Frontend CI passed. The editor journey initially timed out. The corrected test waited for sync and the rerun passed 4/4. The planner run used mock mode. | Obtain review and run the [RC checklist](../../../test/scrum-94-103-rc-checklist.md). |
| [#198](https://github.com/ThanhDu14/WikiCook/pull/198) · [SCRUM-108](https://wikicook.atlassian.net/browse/SCRUM-108) | Hưng’s 16 December contribution reports 9/9 smoke passes and separate [SCRUM-138](https://wikicook.atlassian.net/browse/SCRUM-138) and [SCRUM-139](https://wikicook.atlassian.net/browse/SCRUM-139) findings. | Chung reviews and consolidates the full test report. |
| [#182](https://github.com/ThanhDu14/WikiCook/pull/182) and [#193](https://github.com/ThanhDu14/WikiCook/pull/193) | Duy requested changes on the reflective report. Chung is the requested reviewer for AI usage. | Refresh the AI totals against the release revision. |
| [#199](https://github.com/ThanhDu14/WikiCook/pull/199) | Management drafts and the RC checklist await review. The demo script overlaps with #196. | Reconcile §3.4 and both revision entries after #196 lands. |
| [#200](https://github.com/ThanhDu14/WikiCook/pull/200) | [Backend CI](https://github.com/ThanhDu14/WikiCook/actions/runs/50317082139/job/155209856043) returned 200 instead of 410 for a replaced verification link. | Hiển investigates and reruns verification before integration. |
| [#201](https://github.com/ThanhDu14/WikiCook/pull/201) | The PDF export change awaits Duy and Dự. | Rebuild the package from the accepted tag. |

**Update on 19 December 2026.** [#196](https://github.com/ThanhDu14/WikiCook/pull/196), [#197](https://github.com/ThanhDu14/WikiCook/pull/197), [#198](https://github.com/ThanhDu14/WikiCook/pull/198), [#201](https://github.com/ThanhDu14/WikiCook/pull/201), [#202](https://github.com/ThanhDu14/WikiCook/pull/202) and [#203](https://github.com/ThanhDu14/WikiCook/pull/203) are now merged into `main`, and [#193](https://github.com/ThanhDu14/WikiCook/pull/193) has also merged. [#182](https://github.com/ThanhDu14/WikiCook/pull/182) is still waiting for Dự's §5.5. The statuses recorded above on 18 December stay unchanged. RC verification still needs the published tag.

At the later 18 December check, Jira showed 13 Bugs. SCRUM-129 through SCRUM-139 were To Do, including Chung’s SCRUM-138 and SCRUM-139. Hưng’s SCRUM-140 and SCRUM-141 were In Review. Keep the original observations and record retests separately. The [management audit](scrum-115-management-audit.md#management-review-on-18-december-2026) tracks the remaining work for [SCRUM-115](https://wikicook.atlassian.net/browse/SCRUM-115).

### 3.12. Integration and retests on 20 December 2026
*Performed and edited by Codex at Lê Quốc Hưng’s request. Review by Trần Nguyễn Công Chung is pending.*

Both [backend CI](https://github.com/ThanhDu14/WikiCook/actions/runs/50602687748) and [frontend CI](https://github.com/ThanhDu14/WikiCook/actions/runs/50602687741) passed on [`fce8a54`](https://github.com/ThanhDu14/WikiCook/commit/fce8a54c2bce8a6ab182ed1c46e71324d7a18d1b). The remote still listed only `v0.8.0-beta.1`. The following changes are on main.

| Area | Merged PRs and commits |
| --- | --- |
| Registration and demo fixes | [#200](https://github.com/ThanhDu14/WikiCook/pull/200) (`0a5dbd5`), [#196](https://github.com/ThanhDu14/WikiCook/pull/196) (`9e90683`), [#203](https://github.com/ThanhDu14/WikiCook/pull/203) (`eec319f`) |
| Admin report counts and narrow tables | [#205](https://github.com/ThanhDu14/WikiCook/pull/205) (`fce8a54`) |
| Editor, planner and Bug Bash evidence | [#197](https://github.com/ThanhDu14/WikiCook/pull/197) (`210e9a3`), [#202](https://github.com/ThanhDu14/WikiCook/pull/202) (`6034796`), [#198](https://github.com/ThanhDu14/WikiCook/pull/198) (`01bd375`) |
| Management, AI usage and reflection | [#199](https://github.com/ThanhDu14/WikiCook/pull/199) (`a0c6072`), [#193](https://github.com/ThanhDu14/WikiCook/pull/193) (`ae9a856`), [#182](https://github.com/ThanhDu14/WikiCook/pull/182) (`bfda59a`) |
| PDF export | [#201](https://github.com/ThanhDu14/WikiCook/pull/201) (`765ef50`) |

[#204](https://github.com/ThanhDu14/WikiCook/pull/204) merged at `effe12bf` after the test run. This documentation update records seven full passes, four partial passes and one blocked search case on `4fc9622`. All require RC verification. The merged [reflection](../../reflective-report.md) still labels §5.5 as awaiting Dự’s own lesson and confirmation.

Codex ran the following checks with isolated Docker Compose projects, synthetic accounts and mock AI. The 369 Vitest passes comprise 156 Recipe Editor, 88 AI Planner and 125 Meal Planner tests. These counts are separate from manual test IDs and browser runs.

- **[SCRUM-94](https://wikicook.atlassian.net/browse/SCRUM-94?focusedCommentId=10157) · Done.** The [frontend run](https://wikicook.atlassian.net/browse/SCRUM-94?focusedCommentId=10152) covers the editor. RC regression and Duy’s backend T042 remain separate. Chromium passed 5 workflow and 3 recovery checks on each installation, fresh and upgraded from PA4 V501 to V508. Two further checks used a simulated API. The 360 px viewport was emulated. All 12 [quickstart](../../../../specs/060-recipe-editor/quickstart.md) API steps passed on the fresh stack after correcting missing arrays in the test request and reusing the fixture with the existing source URL. T042 still needs Duy’s RC results and backend coverage.
- **[SCRUM-95](https://wikicook.atlassian.net/browse/SCRUM-95?focusedCommentId=10155) and [SCRUM-96](https://wikicook.atlassian.net/browse/SCRUM-96?focusedCommentId=10156) · Done.** The same 42 moderation checks passed on each installation. Flyway applied V503 on both. On upgrade, the tenth report hid a review and dismissal restored its four-star rating without changing the recipe version. Chromium opened the queue, resubmission, reports and recipe detail from search. A separate Vitest run passed 176 tests across admin, detail, reviews and nutrition.
- **[SCRUM-103](https://wikicook.atlassian.net/browse/SCRUM-103?focusedCommentId=10153) · In Progress.** The [UC-031-01 execution log](../../../test/test-cases.md#442-pre-rc-execution-on-20-december-2026) records 12 Pass, 0 Fail and 2 Blocked. Cases 01 and 03–13 passed. Case 04 used a fixed test clock. A test-only mock simulated provider responses. In case 07 Nginx returned HTTP 200 after 60.137 seconds. The fallback remained visible after the late response and the allowance stayed unchanged. Cases 02 and 14 require live provider evidence. No external AI calls were made.

Dự owns the release decision under [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101). Repeat affected checks on the published tag and record them separately in the [RC checklist](../../../test/scrum-94-103-rc-checklist.md).

## 4. Contract Freeze Record (Gate 1) — `SCRUM-110`
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06) owns this report; section added for `SCRUM-110`*

### 4.1. What This Record Is and Is Not
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: —*

Meeting 1 (§2.1) planned a Contract Freeze for **02/12 22:00 ICT**, led by Hiển, covering the editor, collections, nutrition, recipe detail and import contracts and the publication handoff. The repository holds **no minutes, attendance or sign-off of that gate**: §2.2 records only the 03/12 agreements D03 to D06 and states that "the full Contract Freeze gate is not recorded as passed". This section therefore does **not** record a gate result. It records what can be shown from the repository at `main @ 4fc9622` (09/12/2026): the state of each contract, whether the agreed packages and attach positions exist, and the publication handoff. Everything that needs a human statement is marked `TBC` and listed in §4.6 for Hưng and Dự to confirm or fill in.

### 4.2. Contract Inventory
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: —*

Times are the commit times (ICT, +07:00). "After the gate" means later than 02/12/2026 22:00.

| Spec | Contract file | Version | Operations | Last change on `main` | After the gate? | Implementation on `main` |
| --- | --- | --- | --- | --- | --- | --- |
| 060 Recipe editor | `specs/060-recipe-editor/contracts/openapi.yaml` | 1.0.0 | 11 (10 paths) | `c5b146d`, 04/12/2026 08:33, "run the 060 endpoints behind the spec 010 security" | Yes | Yes (PR #129). The 11 controller mappings of `com.wikicook.recipe.controller` match the 11 operations one to one. |
| 080 Bookmarks and collections | None on `main`. Draft on branch `feature/SCRUM-99-bookmark-collection` (13 `operationId`s, commit `f70f404`, 05/12/2026) | `TBC` | `TBC` | — | — | No (PR #134 open). No `collection` package. |
| 090 Nutrition and allergens | `specs/090-nutrition-analysis/contracts/openapi.yaml` | 0.1.0 | 7 (7 paths) | `da96106`, 22/10/2026 | No | No (PR #143 open). No `nutrition` package; the table `recipe_nutrition` exists (`V303`). |
| 100 Admin and moderation | `specs/100-admin-moderation/contracts/openapi.yaml` | 1.0.0 | 36 paths | `2a133fc`, 08/12/2026 19:06, "clarify atomic rollback semantics for bulk moderation" | Yes | Yes (PR #123, fixes in PR #157). Package `com.wikicook.admin`. |
| Recipe detail (060) and shopping import (040) | The detail endpoint `GET /recipes/{id}` is in the 060 contract. Shopping import is in `specs/040-shopping-list/contracts/openapi.yaml` (1.0.0, 12 paths, last change 28/10/2026) | 1.0.0 | — | — | No | Endpoint: yes (`RecipeDetailController`). The detail **page**, shopping import and S3 media are in draft PR #119 and are **not on `main`**. |

Mirror check (`src/specs` against `specs`, as `src/README.md` requires): the contract files of 040, 060, 070, 090 and 100 are identical in both places. The 030 and 031 contracts differ (`openapi.yaml` and `integration.md`); they are outside this gate and are reported to their owners. `specs/080-bookmark-collection` has no `contracts/` folder on `main` in either place.

### 4.3. Packages and Attach Positions
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: —*

| Item to confirm (Planning §2.1) | Evidence on `main @ 4fc9622` | Result |
| --- | --- | --- |
| Backend package `recipe` | `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/` (65 files, 7 controllers, lifecycle, validator, media) | Confirmed |
| Backend package `admin` | `.../com/wikicook/admin/` (69 files) | Confirmed |
| Backend package `collection` | Absent; PR #134 open | `TBC` until merged |
| Backend package `nutrition` | Absent; PR #143 open | `TBC` until merged |
| Frontend attach: recipe editor | `src/frontend/src/features/recipe-editor/`, routes `/me/recipes`, `/recipes/new`, `/recipes/:id/edit` | Confirmed |
| Frontend attach: admin | `features/admin/`, routes `/admin/*` | Confirmed |
| Frontend attach: nutrition | Slot `features/admin/lib/adminSlotRegistry.ts` and the empty page `/admin/nutrition`; the meal planner reads `DayNutritionPort`, which is an empty stand-in | Slot exists; real attach `TBC` (PR #143) |
| Frontend attach: collections | No `features/collection`; the meal planner reads `CollectionRecipePort`, an empty stand-in | `TBC` (PR #134) |
| Frontend attach: recipe detail page | `/recipes/:id` still opens the reviews page; cooking mode already reads `GET /api/v1/recipes/{id}` | `TBC` (PR #119) |

### 4.4. Publication Handoff (the PR #123 Contract)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: —*

Checked in the code, not only in the plan:

1. A member submits a recipe with `POST /api/v1/recipes/{id}/submit`; the status becomes `PENDING` (`RecipeLifecycleService.submit`). The technical value is **`PENDING`** as decided in D06; `PENDING_REVIEW` appears nowhere in the Java, SQL or TypeScript sources.
2. A moderator approves with `POST /api/v1/admin/moderation/recipes/{id}/approve`. `RecipeModerationService.approveRecipe` sets `PUBLISHED`, writes `recipe_status_history` and `audit_logs`, calls `RecipeSearchIndexFacade.reindex` (which runs `f_recipe_search_vector`, `V204`) in the same transaction, then publishes `RecipePublishedEvent` (`RecipeRevisionApprovedEvent` for an approved revision).
3. After commit, `aiplanner.embedding.RecipeEmbeddingEventListener` creates or refreshes the recipe embedding, asynchronously; an archived recipe loses its embedding (`RecipeArchivedEvent`). `recipe` itself publishes no event.
4. Search and detail read the published recipe (`GET /api/v1/recipes/search`, `GET /api/v1/recipes/{id}`).

Not verifiable on `main`: decision D05 (process nutrition after the publication transaction commits and never fail the publication) has no code to check, because spec 090 is not merged. It stays an agreed principle until PR #143 is reviewed against it.

### 4.5. Decisions With Evidence
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: —*

Already recorded in §2.2 (03/12/2026 meeting, confirmed by Hưng on 04/12/2026) and consistent with the code: D03 (060 drafts for active signed-in accounts; submit needs a verified e-mail: `@VerifiedEmailRequired` on submit), D04 (080 scope: save and manage private collections), D05 (090 non-blocking), D06 (`PENDING` as the technical status, in `V202` `CHECK` and `RecipeStatus`). Action S5-SU1-A03 (Hiển: complete the 080 contract before connecting dependent parts, update C4) is closed for C4 by `architecture.md` v1.0 (`SCRUM-110`) and still open for 080.

### 4.6. Open Items (`TBC`)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: —*

| # | Item | Needed from |
| --- | --- | --- |
| 1 | Whether the 02/12 22:00 Gate 1 took place: date, time, attendees, result. No evidence in the repository. | Hưng, Hiển |
| 2 | Reviewer approval of the OpenAPI files of 060, 080 and 090. Only the 03/12 agreements D03 to D06 are recorded. | Hưng, Dự, Duy |
| 3 | Whether the post-gate changes of the 060 contract (04/12) and the 100 contract (08/12) were agreed. Both are described by their commits as clarifications; no approval is recorded. | Duy, Chung |
| 4 | The 080 contract: it exists only on a branch (PR #134). Version, operations and package name `collection` to be confirmed at merge. | Hiển |
| 5 | The 090 contract is still version 0.1.0 and unchanged since 22/10/2026; PR #143 may carry a newer one that this record did not review. | Dự |
| 6 | The recipe detail page and shopping import (PR #119, draft): contract owner and merge plan. | Dự |

### 4.7. Post-Merge Contract & Attach Status Note — 14/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Antigravity assistance | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) & Mai Văn Hiển (MaiHien3507) | Edited by: Lê Quốc Hưng (LqHung06)*

Sections 4.1–4.6 above preserve Hiển's 09/12 audit against `main @ 4fc9622`. On **`main @ 4ff7481`** (14/12/2026):
- **Merged onto `main`:** `080` Bookmarks & Collections (PR #134), `090` Nutrition & Allergens (PR #143, including `com.wikicook.nutrition`, `V506` scraper import outbox and frontend display blocks), `060` public Recipe Detail page + `040` Shopping Import + unified media storage (PR #119), `050` Cooking Mode API reader (PR #150), and `031`/`090` default Gemini model `gemini-3.5-flash-lite` (PR #181).
- **Mirrors:** all 12 feature directories in `specs/` and `src/specs/` are byte-identical on `main @ 4ff7481` (including `030`, `031`, `080` and `090`).
- **Still historical / open:** historical Gate 1 questions (items #1–#3 in §4.6 regarding whether a separate 02/12 22:00 Gate 1 call occurred or formal OpenAPI sign-off minutes exist) are not retroactively fabricated; they remain recorded as documented above.
