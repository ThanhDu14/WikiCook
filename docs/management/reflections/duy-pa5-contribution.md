# PA5 Individual Contribution Draft — Nguyễn Đức Duy
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Date:** 13/12/2026 (UTC+7). **Source baseline:** `main @ d5f3210`. **Jira:** [SCRUM-112](https://wikicook.atlassian.net/browse/SCRUM-112). **Compiler:** Mai Văn Hiển (`MaiHien3507`); **Assigned reviewer for SCRUM-112:** Nguyễn Đức Duy (`DucDuyNguyen15-IT`).

This document provides Duy's evidence-backed PA5 individual contribution paragraph and supporting PR/review ledger for inclusion in the team reflective report (`SCRUM-112`).

## Individual Contribution Paragraph (Ready for SCRUM-112)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

As Product Owner and Requirements Lead in Sprint 5 (PA5), I finalized the Vision, Proposal, Use-Case Model and Use-Case Specification to match the delivered system in PR #151 (`SCRUM-109`), and reconciled the Spec Kit artifacts and mirrors for features `020`, `040/070` frontend and `060` in PRs #131, #154 and #156 (`SCRUM-125`, `SCRUM-92`).
On the implementation and integration side, I delivered the `060` Recipe Wizard, draft lifecycle and submission backend in PR #129 (`SCRUM-93`), validated the Admin moderation and `060` integration on Docker Compose in PR #132 (`SCRUM-96`, logging Bug `SCRUM-129`), and connected Cooking Mode (`050`) to the live `060` recipe API in PR #150 so newly approved recipes can be cooked end to end.
For testing and compliance, I authored and executed 24 manual test cases for `UC-010-01` (Register Account & Verify Email) in PRs #130 and #152 (`SCRUM-104`, 18 Pass / 5 Fail / 1 Blocked, logging Bugs `SCRUM-130`–`SCRUM-134`), compiled the team's final AI Usage Report and five-member AI log compliance check in PR #149 (`SCRUM-113`), and updated my own AI log through Mục 36.
I also prepared and refreshed the 15-minute final demo script and rehearsal plan in PR #148 (`SCRUM-111`) and reviewed 20 team PRs across frontend `060`, Spec Kit reconciliation (`SCRUM-126`, `SCRUM-128`), and Sprint 5 management/ceremony records (`SCRUM-91`, `SCRUM-92`, `SCRUM-112`, `SCRUM-114`).
AI tools (Claude Code and Google Antigravity) assisted with drafting, code/test scaffolding and cross-checks as recorded in `docs/ai_log/ai_log_duy.md`, while I owned scope decisions, verification against the repository and live Compose stack, defect triage and peer-review sign-offs; remaining work is completing the timed team demo rehearsals and syncing final Jira ticket statuses before submission.

## Evidence and Claim Boundaries — 13/12/2026
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Responsibility / Jira | Merged PR / Evidence | Status and Boundary |
| --- | --- | --- |
| `SCRUM-93` — Backend `060` Recipe Wizard, Drafts & Submit | Merged [#129](https://github.com/ThanhDu14/WikiCook/pull/129) (05/12); Spec Kit 060 sync [#154](https://github.com/ThanhDu14/WikiCook/pull/154) (08/12), [#156](https://github.com/ThanhDu14/WikiCook/pull/156) (09/12) | Implemented and merged on `main`; JaCoCo rule verified in #156. Jira board status still needs final closeout check. |
| `SCRUM-96` — Validate Admin UI & Connect `060` Contribution | Merged [#132](https://github.com/ThanhDu14/WikiCook/pull/132) (08/12); [`scrum-96-admin-integration.md`](../../test/scrum-96-admin-integration.md) | Smoke script run on Compose against `main`; defect I-01 logged as Jira `SCRUM-129` (subsequently fixed in #157). |
| `050` Cooking Mode API integration | Merged [#150](https://github.com/ThanhDu14/WikiCook/pull/150) (08/12) | Replaced bundled frontend recipe seed with `ApiRecipeReader` (`GET /api/v1/recipes/{id}`) and added "Bắt đầu nấu" entry on `/recipes/:id`; unit tests and Hưng's review fixes merged. |
| `SCRUM-125` — Spec Kit reconciliation (`020`, FE `040/070`) | Merged [#131](https://github.com/ThanhDu14/WikiCook/pull/131) (05/12) | Tasks reconciled against `main @ da8ed04` with mirrors synced; open items retained with explicit reasons. |
| `SCRUM-104` — `UC-010-01` Test Cases & Execution | Merged [#130](https://github.com/ThanhDu14/WikiCook/pull/130) (05/12), [#152](https://github.com/ThanhDu14/WikiCook/pull/152) (08/12) | 24 manual cases executed: 18 Pass, 5 Fail, 1 Blocked; Jira Bugs `SCRUM-130`–`SCRUM-134` logged. |
| `SCRUM-109` — Finalize Vision, Proposal, Use-Case Model & Specification | Merged [#151](https://github.com/ThanhDu14/WikiCook/pull/151) (09/12) | Aligned requirements documents to final product scope. |
| `SCRUM-111` — Final Demo Script & Rehearsal Plan | Merged [#148](https://github.com/ThanhDu14/WikiCook/pull/148) (08/12); refreshed 13/12 to `main @ d5f3210` in [`scrum-111-demo-script.md`](../reports/sprint-05/scrum-111-demo-script.md) | Script updated for all 10 merged feature groups; the three timed team rehearsals remain to be run and logged. |
| `SCRUM-113` — Final AI Usage Report & 5-Member AI Log Check | Merged [#149](https://github.com/ThanhDu14/WikiCook/pull/149) (09/12), [#153](https://github.com/ThanhDu14/WikiCook/pull/153) (09/12); [`ai-usage-report.md`](../reports/sprint-05/ai-usage-report.md), [`ai-log-check.md`](../reports/sprint-05/ai-log-check.md) | Report and 11-criterion audit across all 5 logs merged; Duy's own log updated through Mục 36. |
| Peer reviews (`SCRUM-91`, `92`, `94`, `112`, `113`, `114`, `126`, `128`) | Reviewed [#124](https://github.com/ThanhDu14/WikiCook/pull/124), [#125](https://github.com/ThanhDu14/WikiCook/pull/125), [#128](https://github.com/ThanhDu14/WikiCook/pull/128), [#133](https://github.com/ThanhDu14/WikiCook/pull/133), [#141](https://github.com/ThanhDu14/WikiCook/pull/141), [#142](https://github.com/ThanhDu14/WikiCook/pull/142), [#147](https://github.com/ThanhDu14/WikiCook/pull/147), [#155](https://github.com/ThanhDu14/WikiCook/pull/155), [#160](https://github.com/ThanhDu14/WikiCook/pull/160), [#164](https://github.com/ThanhDu14/WikiCook/pull/164), [#167](https://github.com/ThanhDu14/WikiCook/pull/167), [#168](https://github.com/ThanhDu14/WikiCook/pull/168), [#169](https://github.com/ThanhDu14/WikiCook/pull/169), [#171](https://github.com/ThanhDu14/WikiCook/pull/171)–[#175](https://github.com/ThanhDu14/WikiCook/pull/175); post-merge review comments on [#176](https://github.com/ThanhDu14/WikiCook/pull/176) (§2.3) and [#179](https://github.com/ThanhDu14/WikiCook/pull/179) (030/031 mirrors) on 13/12 | Verified code/doc claims against repository state, mirror diffs, and evidence boundaries. |

## Key Reflections & Lessons Learned
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

- **End-to-end integration exposes hidden gaps early:** Writing the demo script (`SCRUM-111`) caught that Cooking Mode (`050`) was still reading hardcoded seed recipes instead of the live `060` API, which led to fixing it in PR #150 before code freeze.
- **Keep Spec Kit, Jira and AI logs in sync with PRs:** Deferring Spec Kit reconciliation and AI log updates to the end of Sprint 5 created extra audit work (`SCRUM-92`, `SCRUM-113`); updating them in the same PR as each feature is much cheaper.
- **Explicit evidence boundaries prevent false confidence:** Separating unit/mock passes from real-API Docker Compose runs and full team rehearsals kept the team's review discussions factual and actionable.

## Handoff Checklist for SCRUM-112
- [x] Evidence-backed individual contribution paragraph drafted against `main @ d5f3210`.
- [ ] Hiển (`MaiHien3507`) incorporates this contribution into the consolidated PA5 Reflective Report (`SCRUM-112`).
- [ ] Duy reviews the consolidated `SCRUM-112` report once all five members' inputs are assembled.
