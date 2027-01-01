# PA5 Reflective Report — WikiCook, Group 05
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance, with Codex edits for v0.7*

**Jira:** [SCRUM-112](https://wikicook.atlassian.net/browse/SCRUM-112). **Source baseline:** `main @ cd83104`, read on 13/12/2026.

## Revision History
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

| Date | Version | Author | Change |
| --- | --- | --- | --- |
| 13/12/2026 | 0.1-draft | Mai Văn Hiển, with Claude Code | First compilation of team, Spec Kit, AI, SDLC and individual reflections. Contributions from Chung and Dự are not yet confirmed. |
| 16/12/2026 | 0.2-draft | Mai Văn Hiển, with Claude Code | Replaced §5.4 with the paragraph Chung confirmed on [#182](https://github.com/ThanhDu14/WikiCook/pull/182#issuecomment-7741019418). Updated the status of PR #162 in §5.3. Dự's paragraph is not yet confirmed. |
| 17/12/2026 | 0.3-draft | Mai Văn Hiển, with Claude Code | After Duy's review of [#182](https://github.com/ThanhDu14/WikiCook/pull/182): attributed PR #170 to Hưng in §5.4 and noted in §4 that #139 was a stacked pull request. Duy's shorter §5.2 and Dự's confirmation of §5.5 are still pending. |
| 18/12/2026 | 0.4-draft | Mai Văn Hiển, with Claude Code | Replaced §5.2 with the shorter paragraph, including the lesson learned, that Duy supplied on [#182](https://github.com/ThanhDu14/WikiCook/pull/182). Dự's confirmation of §5.5 is still pending. |
| 19/12/2026 | 0.5-draft | Mai Văn Hiển, with Claude Code | Checked each point of Duy's Changes Requested review of [#182](https://github.com/ThanhDu14/WikiCook/pull/182) (16/12/2026) against the report. The attribution of #170 (§5.4), the stacked pull request #139 (§4), the note on proposed owners (§4) and Duy's shorter §5.2 are in place. Still open: Dự's confirmation of §5.5, and the "pending" reviewer lines until Duy reviews again. |
| 19/12/2026 | 0.6-draft | Mai Văn Hiển, with Claude Code | Redrafted §5.1, §5.3, §5.4 and §5.5 from repository evidence (pull requests, reviews and AI logs; AI log counts on `main @ 9153e21`, 16/12/2026, as in [#193](https://github.com/ThanhDu14/WikiCook/pull/193)). The target was 120 to 180 words per redrafted paragraph, including a lesson. Hưng, Chung and Dự must confirm their paragraphs again, and Dự's lesson is left as a placeholder. §5.2 is unchanged. |
| 19/12/2026 | 0.7-draft | Codex at Lê Quốc Hưng’s request | Checked the meeting record and the AI count, restored [Chung’s contribution](https://github.com/ThanhDu14/WikiCook/pull/182#issuecomment-7741019418) with the attribution correction for #170, and separated the proposed integration check from Dự’s personal reflection. |
| 19/12/2026 | 0.8-draft | Lê Quốc Hưng, with Codex assistance | Hưng confirmed §5.1 and updated the count to 81 pull requests reviewed. The AI log count remains at 100 entries as of 16 December (`9153e21`). |
| 19/12/2026 | 0.9-draft | Nguyễn Đức Duy | Duy approved the report on [#182](https://github.com/ThanhDu14/WikiCook/pull/182). All points of the 16/12 review are resolved except §5.5, which is merged as a labelled draft. Dự still has to confirm it and add his own lesson in a follow-up PR. |
| 26/12/2026 | 0.10-draft | Mai Văn Hiển, with Claude Code | Added to §5.5 the lesson from [#143](https://github.com/ThanhDu14/WikiCook/pull/143) that Dự chose from the options drafted for this section, and removed the draft label and the editorial suggestion. Dự's review of the full §5.5 text is still pending. |
| 31/12/2026 | 0.11-draft | Mai Văn Hiển, with Claude Code | After Duy's review of [#230](https://github.com/ThanhDu14/WikiCook/pull/230) (27/12/2026): restored the draft label on §5.5 and corrected its *Performed by* line, because Duy found no confirmation from Dự on #182, #230 or SCRUM-112. The label stays until Dự confirms or rewrites the paragraph. |

## Scope and Sources
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

This report covers PA1–PA5. All five members attended the [11 December session](reports/sprint-05/sprint-05-report.md) from 19:15 to 21:30 ICT. The session included Standup 02, the Sprint Review and the Retrospective. The team recorded one time range for the whole call. The report also draws on members’ remarks, pull requests, Spec Kit artifacts and AI logs. The compiler did not cross-check Jira statuses.

As a measure of review activity, pull requests #124–#181 number 58: 55 were merged and 3 were still open on 13 December, and 17 received at least one "Changes requested" review.

## 1. Team Experience
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance, with Codex edits for v0.7*

### 1.1. What Went Well
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

- **Members owned their features and helped each other.** Work from all five members came together in the three demo flows of the [demo script](reports/sprint-05/scrum-111-demo-script.md): contribution and moderation, meal preparation, and cooking and feedback.
- **Peer review found real problems before merge.** The PA4 test report ([#108](https://github.com/ThanhDu14/WikiCook/pull/108), SCRUM-79) received three change requests from two reviewers before both approved it. On nutrition analysis ([#143](https://github.com/ThanhDu14/WikiCook/pull/143)), review found that background work could start before the database commit and that an allergen test was asynchronous; both were addressed before merge.
- **Integration testing found what unit work had missed.** The Compose run in [#132](https://github.com/ThanhDu14/WikiCook/pull/132) showed that uploaded recipe images returned `401` on the admin screens. It was logged as SCRUM-129 and fixed in [#157](https://github.com/ThanhDu14/WikiCook/pull/157).

### 1.2. What Was Difficult
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

- **Stacked pull requests lost work once.** [#112](https://github.com/ThanhDu14/WikiCook/pull/112) (deployment diagram, SCRUM-83) was merged into the branch of #111 seconds after #111 had been merged, so GitHub showed "merged" while the section was missing from `main`. [#115](https://github.com/ThanhDu14/WikiCook/pull/115) brought the commit back.
- **Reviews and revisions took longer than expected.** [#124](https://github.com/ThanhDu14/WikiCook/pull/124) got its first review about three days after it was opened and [#134](https://github.com/ThanhDu14/WikiCook/pull/134) about four days after. On 13/12, [#160](https://github.com/ThanhDu14/WikiCook/pull/160) (opened 08/12) was approved but not yet merged, and [#165](https://github.com/ThanhDu14/WikiCook/pull/165) (opened 09/12) still had changes requested.
- **Shared documents conflicted repeatedly,** especially AI logs and sprint reports.
- **Integration came late.** [#119](https://github.com/ThanhDu14/WikiCook/pull/119), which held the recipe detail page and meal-plan import, stayed open from 24/11 to 09/12. Feature work such as [#134](https://github.com/ThanhDu14/WikiCook/pull/134) and [#143](https://github.com/ThanhDu14/WikiCook/pull/143) merged after the 08/12 Code Freeze.
- **Jira lagged behind the code, and some code came before its ticket.** Six retroactive issues (SCRUM-118 to SCRUM-123) had to be created on 03/12 to record earlier work ([Sprint 05 report, §3](reports/sprint-05/sprint-05-report.md)).

## 2. Spec Kit Experience
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

### 2.1. Benefits Compared with Our Usual Way of Working
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

- **Questions were answered before code was written.** The clarification sessions of [spec 010](../../specs/010-user-authentication-roles/spec.md) (18/10 and 06/11) settled rules that cross features, such as when a suspension takes effect and what happens to data of an unverified account. One answer required spec 100 to change.
- **The order of work was traceable.** For 010, the specification came first, then plan, data model, contracts and tasks ([#84](https://github.com/ThanhDu14/WikiCook/pull/84), merged 12/11), then the backend ([#89](https://github.com/ThanhDu14/WikiCook/pull/89), merged 16/11).
- **Specifications gave testers a reference.** The PA5 test suites reviewed existing tests against the specs and marked each expectation as reviewed, refined or added ([test cases](../test/test-cases.md), for example §5.4 and §8.4).

### 2.2. Limitations
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

- **`tasks.md` does not follow the code by itself.** Reconciling 060 raised its completed tasks from 10 to 31 of 42 without any code change ([#154](https://github.com/ThanhDu14/WikiCook/pull/154)).
- **Task and status text could be wrong.** While reconciling 020, four test names listed in tasks did not exist ([#131](https://github.com/ThanhDu14/WikiCook/pull/131); [Duy's AI log](../ai_log/ai_log_duy.md)). The 010 review also found a task marked done although the link it names was missing ([test cases](../test/test-cases.md), §5.4).
- **Generated tests still needed human review.** Permission tests for 010 covered only probe routes, while the real review endpoints were not protected by the same annotation. A rate-limit test treated a new IP as a new client, which a forged header could exploit ([test cases](../test/test-cases.md), §8.4).
- **Keeping documents aligned cost time.** The `src/specs/` mirror had to be resynchronised; 030 and 031 each had eight differing files before [#179](https://github.com/ThanhDu14/WikiCook/pull/179).

## 3. AI Tools Usage
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance, with Codex edits for v0.7*

The team used AI both inside the product (meal planning and nutrition estimates) and as a development tool: Claude Code, Codex and Google Antigravity for specifications, code, tests, documents and reviews. The [AI usage report](reports/sprint-05/ai-usage-report.md) counted 184 entries on 8 December. Its [16 December snapshot](https://github.com/ThanhDu14/WikiCook/pull/193) covers 264 entries across the five members, including 94 for PA5.

### 3.1. Where It Was Effective
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

- It sped up implementation, testing and documentation.
- It helped to cross-check large bodies of text against the repository, for example the task reconciliation in [#131](https://github.com/ThanhDu14/WikiCook/pull/131), [#154](https://github.com/ThanhDu14/WikiCook/pull/154) and [#179](https://github.com/ThanhDu14/WikiCook/pull/179).
- Splitting work into phases, with a human check between them, kept decisions with the members (see the [AI usage report](reports/sprint-05/ai-usage-report.md), §7).

### 3.2. Where It Failed, and How We Caught It
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

| What the AI produced | How it was caught | Evidence |
| --- | --- | --- |
| It stated that the login screen `AU01` was missing from the prototype's screens, although the file existed. | The AI found the error when Hiển asked for detailed verification steps and it reread `index.html`. | [Hiển's AI log](../ai_log/ai_log_hien.md), Mục 20 |
| Standup 02 minutes with attendance and finished work, written before the meeting took place. | A later review session requested by Hưng compared the sections with the meeting date and `main`; they were turned back into an unfilled template. | [Hưng's AI log](../ai_log/ai_log_hung.md), Mục 29 (SCRUM-87) |
| Image checks in manual test cases used `HEAD` requests, which the server rejects with `401`. | Peer review by Hưng; the commands were changed to `GET`. | [#159](https://github.com/ThanhDu14/WikiCook/pull/159), [Chung's AI log](../ai_log/ai_log_chung.md), Mục 21 |

The common lesson is that AI output is a draft until it is checked against a source: code, a run, a reviewer or the person who was present. The checks were not equally deep. Some members ran tests themselves, while others relied on test results run by the AI tool plus peer review and CI. Live AI behaviour was also limited by provider access and quota.

## 4. SDLC Feedback
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

At the retrospective the team agreed to set a daily review window, arrange backup reviewers, keep pull requests small and synchronise with `main` regularly. No hour or backup roster was recorded. The owners and timings below are the compiler's proposals and are not yet agreed by the team.

| Criticism | Proposal | Who and when |
| --- | --- | --- |
| Some pull requests waited three to four days for a first review ([#124](https://github.com/ThanhDu14/WikiCook/pull/124), [#134](https://github.com/ThanhDu14/WikiCook/pull/134)), although our own rule allows 24 hours. | Fix one daily review window and name a backup reviewer for each author; reassign after 24 hours. | PM, at sprint planning |
| Not every merge had an approval: [#139](https://github.com/ThanhDu14/WikiCook/pull/139), a stacked pull request into another feature branch rather than `main`, was merged with none recorded. | Require one approval and green CI through branch protection. | Repository owner, in the first sprint |
| Stacked pull requests can report "merged" without reaching `main`. | Retarget to `main` before merging the second pull request, then check the commit is on `main`. | Author and reviewer, at each merge |
| Integration and system testing started late. | Agree API contracts early and demonstrate an integrated Compose build at the end of every sprint. | Tech Lead and QA Lead, every sprint |
| Shared documents conflicted. | Give each section one owner and merge shared reports in small, frequent pull requests. | Document owner, throughout the sprint |
| Jira lagged and some code preceded its ticket. | Start no branch without a Jira key; update the status when the pull request is opened and merged. | Every member; PM checks at standups |
| Spec Kit files drifted from the code. | Tick `tasks.md` and sync the mirror in the same pull request as the code; let CI fail on mirror differences. | Feature author; DevOps adds the check |

## 5. Individual Contributions
*Performed by: Mai Văn Hiển (MaiHien3507), with Claude Code drafting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Claude Code assistance*

### 5.1. Lê Quốc Hưng
*Performed by: Lê Quốc Hưng (LqHung06), from his Vietnamese text translated by Claude Code; redrafted by Claude Code from repository evidence, confirmed by Hưng on 19/12/2026 | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507), with Codex edits for v0.7 and v0.8*

As Project Manager and Scrum Master, I consolidated the team’s notes from the 11 December session (SCRUM-114 and SCRUM-115). PR #176 recorded Standup 02 and the retrospective, and PR #184 updated the Project Plan and Sprint Report. On the product side I built the recipe wizard, draft recovery and My Recipes (SCRUM-94, PR #128, merged 06/12 after Duy's change request of 04/12), and I reviewed 81 pull requests by other members (GitHub search, 19/12/2026). I used Codex and Google Antigravity CLI; my AI log has 100 entries (counted on main @ 9153e21, 16/12/2026, as in #193). The mistake I remember most is the shopping-list tick bug fixed in PR #175, merged 12/12: my own web demo run showed checked ingredients surviving a reload, yet Codex reproduced the loss in another session. I asked Codex to fix it and retest it in the browser, and I did not rerun the check myself. Next time I will test persistence after a reload and across sign-in sessions before I call a feature done.

### 5.2. Nguyễn Đức Duy
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

As Product Owner and Requirements Lead in Sprint 5, I kept the Vision, Proposal and use-case documents in line with the delivered system (SCRUM-109, PR #151, #194) and reconciled the Spec Kit artifacts for 020, 040/070 and 060 (PR #131, #154, #156). I also built the 060 recipe submission backend (PR #129), connected Cooking Mode to the live recipe API (PR #150), checked the Admin moderation integration on Docker Compose (PR #132), and ran 24 manual test cases for UC-010-01 (PR #130, #152: 18 Pass, 5 Fail, 1 Blocked, Bugs SCRUM-130 to SCRUM-134). Claude Code and Google Antigravity helped with drafting, scaffolding and cross-checks, as recorded in `ai_log_duy.md`, while I made the scope decisions and verified the results against the repository and the Compose stack. My main difficulty was that documents went out of date while they were in review: PR #194 described #189 to #191 as open after they had merged, and the registration tests found five failures only in the last week. Next time I will check documents against the latest `main` just before asking for review, and run each feature's acceptance tests as soon as it merges instead of at the end of the sprint.

### 5.3. Mai Văn Hiển
*Performed by: Mai Văn Hiển (MaiHien3507), redrafted by Claude Code from Hiển's answers, his AI log and repository evidence | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Mai Văn Hiển (MaiHien3507)*

I owned the architecture and security-hardening track. On architecture I finalised the C4 diagrams, deployment view and database schema (SCRUM-80, SCRUM-81 and SCRUM-110; PR #106 and PR #162, merged 19/11 and 13/12). For SCRUM-100 I delivered password change, account closure, a Content-Security-Policy and scheduled end of suspensions (PR #136 to #139). I also reconciled the 010/011 Spec Kit (SCRUM-124, PR #186 and #187), fixed the allergen highlight lost after a reload (SCRUM-108, PR #191) and compiled this report (SCRUM-112). Claude Code did most of the writing and coding (60 AI log entries, counted on main @ 9153e21, 16/12/2026, as in #193); I read its diffs and compared them with the specifications. It still erred: in SCRUM-110 it counted 9 controllers where 7 have mappings, and in PR #191 the frontend tests passed while the real browser still failed, until a second cause, a missing `Vary: Authorization` header, turned up. Next time I will run more tests myself and read the code before relying on AI.

### 5.4. Trần Nguyễn Công Chung
*Performed by: Trần Nguyễn Công Chung (itzchugnn), using his [confirmed wording](https://github.com/ThanhDu14/WikiCook/pull/182#issuecomment-7741019418) with the #170 correction | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), approved 19/12/2026 | Edited by: Codex at Lê Quốc Hưng’s request*

As QA Lead and feature developer, I delivered the Reviews and Cooksnap backend (070, PR #93, #108) and the Admin and Moderation module (100, PR #123), fixed the admin media URL bug (SCRUM-129, PR #157), upgraded the PA5 Test Plan (SCRUM-102, PR #158), authored 15 manual test cases for Cooking Mode (SCRUM-106, PR #159), and reconciled the 070 backend Spec Kit and mirror (SCRUM-128, PR #160). I used Google Antigravity to assist with Spec Kit authoring, code/test scaffolding, and documentation drafts, while I verified outputs directly against the source code, Vitest/Maven test suites, Docker Compose, and GitHub Actions CI. My biggest difficulty was handling repeated review rounds and merge conflicts on shared files—PR #159 went through three change-request rounds over executable SQL fixtures and HTTP media probes, and parallel branches repeatedly conflicted in `ai_log_chung.md`. I resolved these issues by checking the actual database schema, Spring Security route rules, and frontend test suite before updating fixtures, switching probes from `HEAD` to `GET`, and synchronizing branches against `main` before merging. Next time, I would verify every test command, fixture, and shared-document baseline against a live local Compose stack before opening a pull request, and keep documentation PRs smaller to reduce review cycles and log conflicts.

### 5.5. Nguyễn Thành Dự
*Performed by: drafted by Mai Văn Hiển (MaiHien3507) with Claude Code from repository evidence; the lesson is a drafted option that Nguyễn Thành Dự (ThanhDu14) has not yet confirmed | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Mai Văn Hiển (MaiHien3507), with Codex edits for v0.7*

> **Draft awaiting Dự’s confirmation of the contribution facts and the lesson.**

I handled integration and release. I delivered the nutrition and allergen analysis (SCRUM-97, PR #143, merged 13/12), the offline, cancel and dish-swap parts of the AI Meal Planner (031, PR #145), the recipe detail page and shopping-list import (PR #119, merged 09/12), the UC-070-01 test cases (SCRUM-107, PR #144) and the PA5 packaging script (SCRUM-117, PR #178). I used Claude Code (45 AI log entries, counted on main @ 9153e21, 16/12/2026, as in #193), working from Spec Kit and splitting each task into separate runs. Review was the hard part. Hưng requested changes on PR #143 three times (06/12, 07/12 and 13/12). His first review found that the nutrition listener subscribed to a different event class from the one Admin approval publishes, so approvals never queued an estimate, and a later one found work queued inside an uncommitted transaction. PR #119 stayed open from 24/11 to 09/12. The lesson I take from PR #143 is that passing tests prove little when they publish their own version of an event instead of going through the real flow. Next time I will write one test through the actual Admin approval path first, covering both commit and rollback, before I ask for review.
