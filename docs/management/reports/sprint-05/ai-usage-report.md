# SCRUM-113 — Final AI Usage Report (PA1–PA5)

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Date:** 08/12/2026 (UTC+7). **Baseline:** `main @ d580fbbf442c66a05ddfd8749e5677510a1c0782`. **Status:** draft for review. The numbers will be refreshed once pending log entries merge, before the final package.

## Document Responsibility and Revision History
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Date | Version | Scope | Issue |
|---|---|---|---|
| 08/12/2026 | 0.1 | First compilation from the five AI logs on `main`, with pending entries on open PRs listed separately. Companion compliance check: [ai-log-check.md](ai-log-check.md). | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |

## 1. Scope and sources
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

This report summarises how the five members of Group 05 used AI tools across PA1–PA5. Every number and statement comes from the members' own logs in [`docs/ai_log/`](../../../ai_log/):

| Member | Role | Log |
|---|---|---|
| Lê Quốc Hưng (`LqHung06`) | PM & Scrum Master | [`ai_log_hung.md`](../../../ai_log/ai_log_hung.md) |
| Nguyễn Đức Duy (`DucDuyNguyen15-IT`) | Product Owner & Requirements Lead | [`ai_log_duy.md`](../../../ai_log/ai_log_duy.md) |
| Mai Văn Hiển (`MaiHien3507`) | Tech Lead & Architect | [`ai_log_hien.md`](../../../ai_log/ai_log_hien.md) |
| Trần Nguyễn Công Chung (`itzchugnn`) | QA Lead | [`ai_log_chung.md`](../../../ai_log/ai_log_chung.md) |
| Nguyễn Thành Dự (`ThanhDu14`) | DevOps & Release Lead | [`ai_log_thanhdu.md`](../../../ai_log/ai_log_thanhdu.md) |

The logs were read only; none was modified. Entries that exist only on open PR branches are reported separately as *pending* (PR #134, #140, #141, #142, #143, #146). They are not included in the totals.

## 2. Counting method
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

1. **Entry:** one `## Mục N`, `## PA5 session …` or `## PA5 same-session …` heading outside fenced code blocks equals one logged AI use. Hưng's log has 44 numbered headings (number 39 used twice) and 11 unnumbered PA5 sessions, giving 55 entries.
2. **Model family:** taken from the entry's tool line (`Công cụ …`, `Tool and platform`, `Tools:`).
   - *Claude*: Claude, Opus, Sonnet or Haiku.
   - *Gemini*: Gemini, Flash, Argon, Hydrogen or `agy`.
   - *OpenAI*: Codex or GPT.
   - An entry naming two families is counted under both. One correction was made by hand: Dự Mục 21 mentions `gemini-embedding-001` only as the API the application calls, so it is not counted as Gemini use.
3. **SDLC phase:** each entry gets one primary phase from keywords in its title. Rules are applied in this order:
   1. Docs & project management: AI log, reconciliation, Standup, `Changes.md`, report, Project Plan, PDF, retrospective, minutes, progress.
   2. Implementation (review fix-ups): "Xử lý … review", Fix-up, Blocker, requested changes.
   3. Testing, QA & peer review: test case, test plan, QA, acceptance, smoke, execution, `mvn verify`, "Review PR", audit.
   4. Design: `speckit-plan` / `speckit-tasks` / `analyze`, schema, CSDL, C4, deployment, architecture, data model, Mermaid.
   5. Implementation: implement, backend, frontend, UI, migration, fix, merge, conflict, integration.
   6. Requirements: spec, clarify, constitution, Vision, use case, Open Questions, prototype, NFR.
   7. Anything else goes to Docs & project management.

   Ten titles were reassigned by hand where a keyword misled the rule: Duy 2 and 27; Chung 13, 15 and 18; Dự 17; Hiển 20, 22, 37 and 46. Appendix A lists every entry with its phase, so any assignment can be checked. Phase counts are approximate by nature. Entry counts are exact.
4. **PA5 period:** entries dated on or after 30/11/2026, the date of the planned Sprint 5 Planning slot.

## 3. Entries per member and phase (on `main`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | Requirements | Design | Implementation | Testing, QA & peer review | Docs & project management | **Total** | PA5 period | Pending (open PRs) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Hưng | 6 | 6 | 15 | 5 | 23 | **55** | 17 | 17 |
| Hiển | 19 | 3 | 9 | 7 | 12 | **50** | 1 | 7 |
| Dự | 9 | 6 | 12 | 2 | 4 | **33** | 0 | 1 |
| Duy | 10 | 4 | 12 | 0 | 2 | **28** | 2 | 0 |
| Chung | 7 | 0 | 3 | 4 | 4 | **18** | 0 | 0 |
| **Team** | **51** | **19** | **51** | **18** | **45** | **184** | **20** | **25** |

Pending entries by phase: Hưng 16 docs/management and 1 testing; Hiển 4 docs/management, 2 testing/review and 1 implementation; Dự 1 implementation (Appendix B).

What the distribution shows:

- **Requirements and implementation lead (51 each).** Early sprints used Spec Kit (`/speckit-specify`, `/speckit-clarify`) for every feature spec. Later sprints used agentic coding tools for backend and frontend slices.
- **Hưng's log is mostly management** (23 of 55), which matches the PM role: sprint reports, standup minutes, `Changes.md` and reconciliation.
- **Testing is the smallest phase (18).** Most test work is logged inside implementation entries (TDD, `mvn verify`, Vitest, Playwright) rather than as separate entries.
- **PA5 coverage on `main` is uneven.** Only 20 of the 184 entries fall in the PA5 period, and 17 of those are Hưng's. [ai-log-check.md](ai-log-check.md) §4 lists the gaps for each member.

## 4. Tools and models
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 4.1. Entries per model family

| Member | Claude | Gemini | OpenAI | Model not stated |
|---|---:|---:|---:|---:|
| Hưng | 11 | 26 | 18 | 1 |
| Hiển | 50 | 0 | 0 | 0 |
| Dự | 33 | 0 | 0 | 0 |
| Duy | 28 | 4 | 0 | 0 |
| Chung | 2 | 14 | 0 | 2 |

Rows can add up to more than the member's entry count, because an entry naming two families is counted under both (Duy 18, 19, 22, 25; Hưng 25). Hưng's 17 Codex entries are counted as OpenAI, but they do not name the model or version (ai-log-check H3).

### 4.2. Tools as recorded in each log

| Member | Tools, versions and platforms recorded |
|---|---|
| Hưng | Google Antigravity with Gemini 3.8 Flash, used for specs 040/050, Spec Kit plan/tasks/analyze, sprint reports and backend 040 (Sprint 2–3). OpenCode (Mục 14, 25). Claude Code CLI on Linux with Claude Opus 5.5, Sonnet 5.5 and Haiku 5.5 (Mục 26–37, Sprint 4). Google Antigravity CLI with Gemini 4 (Mục 38). OpenAI Codex desktop on Linux for PA5 test cases, wizard review, PDF dry run, reconciliation and standups. Supporting tools: GitHub CLI, Atlassian MCP, Playwright/Chromium. |
| Hiển | Claude via claude.ai (Mục 1: reading the assignment, Spec Kit setup). Claude Code inside Google Antigravity with Sonnet 5.5 and Claude Opus 5.5 (Mục 2–10: specs 010/011/080, Project Plan, Vision NFR). Claude Code 2.1.296 VS Code extension on Windows 11, mainly with Sonnet 5.5 (Mục 11–50: use cases, Spec Kit 010/011, backend 010/011, C4, PR reviews, SCRUM-100). |
| Dự | Claude Code 2.1.294–2.1.330 with Claude Opus 5.5 in an Ubuntu Linux terminal, for every entry: constitution, specs 010/030/031/090, database design, implementation of 030/031, deployment and C4 diagrams, S3 media. Also used Atlassian MCP and the Claude in Chrome extension. |
| Duy | Claude Code 2.1.294–2.1.318 with Claude Opus 5.5 in VS Code on Windows 11: specs 020/060, Vision, use-case model/specification, 040/070 frontend, backend 020/060. Google Antigravity with Gemini Flash (Mục 18–19), Gemini Argon (Mục 22) and Gemini 4 Hydrogen via `agy` 1.5.11 (Mục 25) for frontend work, each checked afterwards in Claude Code. Claude Code subagents (Claude Sonnet) in Mục 27–28. |
| Chung | Google Antigravity throughout: Gemini 3.8 Flash / Flash High (Mục 1–12), Claude Opus 4.6 Thinking for the 070/100 specs (Mục 3, 5), Gemini 2.5 Pro/Flash (Mục 13–16). Mục 17 and 18 do not name a model. |

## 5. Purposes by SDLC phase
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Phase | What AI was used for (examples from the logs) |
|---|---|
| Requirements | Writing first-draft feature specs with `/speckit-specify` and closing ambiguities with `/speckit-clarify`. Every member did this for their own features (Duy 1–5, Hưng 3–6, Hiển 3–7, Dự 2–7, Chung 3–6). Also: drafting Vision Document sections (Duy 6–9, Hiển 9), the project constitution (Dự 1) and use-case specifications (Duy 11, Hưng 18, Hiển 11–22, Dự 19, Chung 9). |
| Design | Spec Kit plan/tasks/analyze (Hưng 11–16, Dự 10–12, Hiển 31). Database schema (Duy 3, Dự 9). Use-case model and user-flow Mermaid diagrams (Duy 9–10). C4 and deployment diagrams (Hiển 48, Dự 28–29). |
| Implementation | Test-first backend slices: 040 (Hưng 19), 010/011 (Hiển 35, 41), 030/031 (Dự 14–26), 020/060 (Duy 20–21, 27), 070/100 (Chung 13, 18). Frontend slices: 010/011 UI (Hưng 26), 040/070 (Duy 13–14, 23), 020/060 (Duy 18–19, 22), 031 (Dự 22–26), admin UI (Chung 18). Review fix-ups, merges and conflict resolution. |
| Testing, QA & peer review | Manual test cases: UC-031-01 (Hưng 39), UC-010-01 (Duy 27). Test plan for 030 (Dự 27). CI debugging (Chung 14, Hiển 44, Dự 18). Full `mvn verify` / JaCoCo audits (Chung 15). PR review drafts (Hiển 28–29, 32, 37, 47; Hưng 33, 37, 43). |
| Docs & project management | Project Plan (Hiển 8, 24–25; Hưng 1–2). Sprint reports and standup minutes (Hưng 7–10, 17, 24–25, 27–38 and PA5 sessions). `Changes.md`. Spec Kit reconciliation (Hưng SCRUM-92, Duy 28). PDF export dry run (Hưng second Mục 39). Team AI-log audits (Chung 7, 12, 16). |

## 6. Verification practices recorded in the logs
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

All five logs separate AI output from what the student checked or decided. Their own words are "Phần sinh viên tự quyết định và chỉnh sửa", "Cách kiểm chứng" and "Sự can thiệp chuyên môn & Kiểm chứng". The practices that recur:

- **Running the real build and test suites before accepting code.** Examples: `mvn verify` with JaCoCo (Duy 27, Hiển 50, Chung 15/18, Hưng 37), Vitest/ESLint/`vite build` (Hưng 40, Duy 28, Chung 18) and Playwright/Chromium end-to-end runs (Hưng 40–41, Hiển 46/50, Dự 17). Chung records running Maven in Docker outside the AI sandbox so that every PASS/FAIL claim rests on a real log (Mục 18).
- **Checking AI claims against sources.** Specs and contracts were compared with code (Duy 27: `PENDING` status checked against `V202__recipes.sql`). Use cases were compared with the prototype screens (Hiển 17, 20–22). Ticked tasks were compared with files on `main` (Duy 28 found 4 test names the AI had cited that do not exist). Hashes, authors and dates were checked against git/GitHub/Jira (Hưng SCRUM-92 sessions).
- **Recording AI mistakes explicitly.** Hiển 20 and 22 are titled "sửa lỗi của AI" (fixing the AI's errors). Hưng 29 rewrote standup minutes that had been written before the meeting took place. The SCRUM-114 session keeps meeting facts marked unconfirmed until Hưng confirmed them.
- **Human approval before anything is published.** Subagent review drafts were reread before posting under the member's name (Duy 27). Agents were told not to post to GitHub on their own (Duy 27). Hiển 42 and 50 record the AI stopping for approval between phases.
- **Mirror and link checks.** `diff -r` between `specs/` and `src/specs/` (Duy 28, Chung 18), and link and table-structure scripts (Hưng 39 and PA5 sessions).

## 7. Risks, limitations and lessons
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Risks found in the logs**

- **Incomplete PA5 logging (RSK-04).** On `main`, Chung and Dự have no PA5-period entries, and Hiển has one. Several merged PRs have no log entry: #145 (SCRUM-126), and #135–#139 (SCRUM-100), whose entries exist only on open PR #134. See [ai-log-check.md](ai-log-check.md) §4.
- **Inconsistent metadata.**
  - No access hour in 26 entries across four logs: Hưng 14, Chung 9, Hiển 2, Duy 1.
  - No model or version for the Codex sessions or for Chung 17–18.
  - Hưng's log has a duplicate number and unnumbered entries.
  - Most of Hưng's and Chung's entries have no chat-history reference.

  These gaps weaken the evidence the Guidelines ask for.
- **Evidence that cannot be checked.**
  - Some SHAs refer to commits that were never pushed (Dự 21–26, Hiển 30/33/50, Chung 11).
  - Some evidence paths are not in the repository (`docs/assets/jira/ai_prompts/`, `.local/…`).
  - Account screenshots in `docs/assets/jira/ai_accounts/` cover Hưng (Antigravity, Codex), Duy (Claude Code), Hiển (Antigravity) and Chung (Antigravity). There is none for Dự, for Hiển's VS Code Claude Code use, or for Hưng's Claude Code use.
- **Over-trusting AI output.** The logs record cases the members caught: test names that do not exist, wrong screen IDs, minutes written before the meeting, contract mismatches. Each was caught only because a human checked against a source.

**Limitations of this report**

- The report counts what was logged. It cannot detect AI use that was never logged.
- Phase assignment is keyword based with ten manual corrections. Mixed sessions (for example implementation plus test cases) are counted under one phase only.
- Counts reflect `main @ d580fbb` on 08/12/2026. The 25 pending entries will change the numbers when their PRs merge.

**Lessons**

1. **Log the session when it happens.** Hiển 38 and 49 and Dự 30 were written afterwards to fill gaps in the logs. Late entries have to reconstruct hours and prompts; Hiển 50, for example, states that its start hour was not recorded.
2. **Use one template for the whole team.** Duy's, Dự's and Hiển's logs use a similar field table with chat or transcript IDs and pass most criteria. Hưng's PA5 sessions and Chung's early entries use free-form layouts and account for most of the findings in [ai-log-check.md](ai-log-check.md).
3. **Gate agents with human checkpoints.** Several entries split the work into an analysis phase, a stop for approval, then implementation (Hiển 42, 50; Duy 27). These record clear human decisions.
4. **Keep the AI away from claims about people.** Meeting facts, approvals and test results were kept unconfirmed until a member provided them (Hưng SCRUM-114, Duy 27).

## 8. Policy compliance statement
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

As of `main @ d580fbb` (08/12/2026):

- All five members keep a personal AI log in `docs/ai_log/` and declare AI use there. Together the logs contain 184 entries. Each entry names the tool and purpose and describes the AI's contribution. Most also record student verification; the exceptions are listed in [ai-log-check.md](ai-log-check.md).
- **The team is partially compliant** with the §5.B field list of `AI Usage Guidelines.pdf`. Duy, Dự and Hiển meet most fields in most entries. Hưng's and Chung's logs have systematic gaps in hours, model/version, prompts and chat-history references. Chung's and Dự's logs have no PA5 entries on `main`.
- Compliance cannot be stated as full until the fixes in [ai-log-check.md](ai-log-check.md) §5 are made and the pending entries are merged. The report should then be refreshed (v0.2) and confirmed by the reviewer before the PA5 package is frozen ([SCRUM-116](https://wikicook.atlassian.net/browse/SCRUM-116), [SCRUM-117](https://wikicook.atlassian.net/browse/SCRUM-117)).
- This report was compiled with AI assistance: Claude Code with Claude Opus 5.5 parsed the logs, ran the counting scripts and drafted the text. The figures were checked against the log files and git metadata listed in §2. The session will be recorded in `ai_log_duy.md` after Duy approves the entry.

## Appendix A. Entry classification (on `main`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Dates are the first date found in the heading or body. Titles are cut to 95 characters.

| Member | Entry | Date | Tool family | Phase |
|---|---|---|---|---|
| Duy | Mục 1: Viết spec 020 (tìm kiếm và lọc công thức) bằng `/speckit-specify` | 2026-10-08 | Claude models | Requirements |
| Duy | Mục 2: Viết spec 060 (wizard tạo công thức và "Công thức của tôi") bằng `/speckit-specify` | 2026-10-08 | Claude models | Requirements |
| Duy | Mục 3: Soạn bản nháp schema nhóm bảng `recipes` / `ingredients` | 2026-10-08 | Claude models | Design |
| Duy | Mục 4: Làm rõ spec 020 bằng `/speckit-clarify` | 2026-10-08 | Claude models | Requirements |
| Duy | Mục 5: Làm rõ spec 060 bằng `/speckit-clarify` | 2026-10-08 | Claude models | Requirements |
| Duy | Mục 6: Soạn Vision Document Mục 1 (Introduction) và Mục 2 (Positioning) | 2026-10-17 | Claude models | Requirements |
| Duy | Mục 7: Soạn Vision Document Mục 3 (Stakeholder & User Descriptions) và Mục 4 (Product Overview) | 2026-10-17 | Claude models | Requirements |
| Duy | Mục 8: Viết 10 tính năng cốt lõi ở Vision Document Mục 5 | 2026-10-17 | Claude models | Requirements |
| Duy | Mục 9: Thiết kế 2 sơ đồ Mermaid luồng người dùng ở Vision Document Mục 6 | 2026-10-17 | Claude models | Design |
| Duy | Mục 10: Vẽ Use-Case Model Mermaid bao phủ 10 feature | 2026-10-29 | Claude models | Design |
| Duy | Mục 11: Viết đặc tả use case cho feature 020 và 060 | 2026-10-29 | Claude models | Requirements |
| Duy | Mục 12: Sửa Vision Document lần 2 và đồng bộ Use-Case Model v0.2 | 2026-10-29 | Claude models | Requirements |
| Duy | Mục 13: Chạy thử, đối chiếu frontend Shopping List với màn hình thiết kế và mở PR (SCRUM-56) | 2026-11-02 | Claude models | Implementation |
| Duy | Mục 14: Implement phần còn lại của SCRUM-56 (T048) và kiểm chứng US1/US2 (T035, T051) | 2026-11-02 | Claude models | Implementation |
| Duy | Mục 15: Xử lý review PR #63 của MaiHien3507 (SCRUM-56) | 2026-11-03 | Claude models | Implementation |
| Duy | Mục 16: Chốt Vision lần 2, viết Changes.md Section B và ghi trạng thái feedback TA (SCRUM-60, S | 2026-11-06 | Claude models | Docs & project management |
| Duy | Mục 17: Lập plan và task tuần 7 cho 020 và 060, chia việc giữa Claude Code và Gemini | 2026-11-09 | Claude models | Design |
| Duy | Mục 18: Gemini làm frontend tìm kiếm 020 (US1–US4) trên mock MSW | 2026-11-09 | Claude models, Gemini models | Implementation |
| Duy | Mục 19: Gemini làm frontend 060 (wizard đăng công thức, trang chi tiết) trên mock MSW | 2026-11-09 | Claude models, Gemini models | Implementation |
| Duy | Mục 20: Backend tìm kiếm 020 và ACT-01 (header API dùng chung) | 2026-11-09 | Claude models | Implementation |
| Duy | Mục 21: Claude Code làm backend 060 (wizard đăng công thức, "Công thức của tôi") chạy một mình  | 2026-11-09 | Claude models | Implementation |
| Duy | Mục 22: Gemini Argon làm trang chủ SR-01 (020), đưa backend 020 lên main (PR #81), nạp dữ liệu  | 2026-11-10 | Claude models, Gemini models | Implementation |
| Duy | Mục 23: Hoàn thiện frontend Reviews & Cooksnap 070, chạy thử với API thật, mở PR #98 (SCRUM-78) | 2026-11-18 | Claude models | Implementation |
| Duy | Mục 24: Hoàn tất Use-Case Model / Specification v2.0, ghi trạng thái feedback PA3 và self-audit | 2026-11-18 | Claude models | Requirements |
| Duy | Mục 25: Gemini 4 Hydrogen cải thiện UX toàn bộ frontend theo 20 nguyên tắc, Claude Code kiểm ch | 2026-11-18 | Claude models, Gemini models | Implementation |
| Duy | Mục 26: Sửa lỗi ảnh Cooksnap bị lệch xuống dưới trong lightbox (070) | 2026-11-20 | Claude models | Implementation |
| Duy | Mục 27: Gộp main vào backend 060 và tích hợp với bảo mật 010, review PR #124/#125/#128, viết te | 2026-12-04 | Claude models | Implementation |
| Duy | Mục 28: Đối chiếu Spec Kit của 020 và frontend 040/070 với code đã merge (SCRUM-125, PR #131) | 2026-12-04 | Claude models | Docs & project management |
| Hưng | Mục 1: Khởi tạo khung Project Plan và Sprint 02 Report | 2026-10-15 | Gemini models | Docs & project management |
| Hưng | Mục 2: Hợp nhất baseline tài liệu Project Plan v1.0 | 2026-10-16 | Gemini models | Docs & project management |
| Hưng | Mục 3: Viết spec 050 (Hands-free Cooking Mode & Concurrent Timers) bằng `/speckit-specify` | 2026-10-16 | Gemini models | Requirements |
| Hưng | Mục 4: Làm rõ yêu cầu kỹ thuật và hành vi biên bằng `/speckit-clarify` cho Spec 050 | 2026-10-16 | Gemini models | Requirements |
| Hưng | Mục 5: Viết spec 040 (Automated Smart Shopping List & Ingredient Aggregation) bằng `/speckit-sp | 2026-10-16 | Gemini models | Requirements |
| Hưng | Mục 6: Làm rõ yêu cầu kỹ thuật và hành vi biên bằng `/speckit-clarify` cho Spec 040 | 2026-10-16 | Gemini models | Requirements |
| Hưng | Mục 7: Biên soạn biên bản Weekly Scrum Standup 01 và Kiểm toán tiến độ Jira (`SCRUM-39`) | 2026-10-18 | Gemini models | Docs & project management |
| Hưng | Mục 8: Đồng bộ giả định kỹ thuật AI Fallback theo Spec 031 & Cập nhật Mid-Sprint Audit v1.2 (`S | 2026-10-19 | Gemini models | Requirements |
| Hưng | Mục 9: Soạn thảo hoàn tất biên bản Weekly Scrum Standup 02, đóng task SCRUM-39 và nâng cấp tiến | 2026-10-20 | Gemini models | Docs & project management |
| Hưng | Mục 10: Soạn thảo hoàn tất biên bản Sprint 02 Review & Retrospective, nhúng minh chứng Jira 18/ | 2026-10-21 | Gemini models | Docs & project management |
| Hưng | Mục 11: Lập Kế hoạch Thực thi Kỹ thuật (Technical Implementation Plan) cho module 040 bằng `/sp | 2026-10-24 | Gemini models | Design |
| Hưng | Mục 12: Phân rã danh mục công việc kỹ thuật (Implementation Tasks) cho module 040 bằng `/specki | 2026-10-24 | Gemini models | Design |
| Hưng | Mục 13: Đối chiếu chéo chất lượng artifact bằng `speckit-analyze` và chuẩn hóa các điểm Low/Med | 2026-10-24 | Gemini models | Design |
| Hưng | Mục 14 — Nghiên cứu và lập thiết kế đề xuất feature 050 Cooking Mode | 2026-10-25 | (model not stated) | Design |
| Hưng | Mục 15: Phân rã danh mục công việc kỹ thuật bản nháp (Implementation Tasks) cho module 050 bằng | 2026-10-28 | Gemini models | Design |
| Hưng | Mục 16: Đối chiếu chéo chất lượng artifact bằng `speckit-analyze` và giải quyết các điểm High/M | 2026-10-28 | Gemini models | Design |
| Hưng | Mục 17: Khởi tạo Báo cáo Sprint 03 (`sprint-03-report.md` v1.0), thiết lập Master Backlog 22 ta | 2026-10-28 | Gemini models | Docs & project management |
| Hưng | Mục 18: Soạn thảo chi tiết Use-Case Specification cho 10 use cases thuộc Feature 040 và 050 (`S | 2026-10-28 | Gemini models | Requirements |
| Hưng | Mục 19: Hiện thực Backend Module 040 (US1 + US2) theo quy trình Test-First TDD (SCRUM-55) | 2026-10-29 | Gemini models | Implementation |
| Hưng | Mục 20: Xử lý các lỗi Blocker F1–F5 và F9 theo bản Review PR #52 của Hiển (Round 1) | 2026-10-31 | Gemini models | Implementation |
| Hưng | Mục 21: Hoàn thiện Fix-up Round 2 theo phản hồi v2 của Hiển (SCRUM-57) | 2026-11-01 | Gemini models | Implementation |
| Hưng | Mục 22: Chứng minh cơ chế wiring bean F9 và bổ sung cảnh báo khi Seed Adapter kích hoạt (SCRUM- | 2026-11-01 | Gemini models | Implementation |
| Hưng | Mục 23: Xử lý các điểm review round 3 (COMMENTED) cho PR #59 | 2026-11-01 | Gemini models | Implementation |
| Hưng | Mục 24: Hoàn tất tài liệu Changes.md (SCRUM-61) và Báo cáo Sprint 03 với minh chứng Jira 22/22  | 2026-11-06 | Gemini models | Docs & project management |
| Hưng | Mục 25: Tạo Sprint 04 Report scaffold và ghi nhận Sprint Planning (`SCRUM-68`) | 2026-11-10 | Gemini models, OpenAI models | Docs & project management |
| Hưng | Mục 26: Hiện thực Frontend Part E Nhóm 1 — Auth (`010`) và Hồ sơ & Hồ sơ ăn uống (`011`) (`SCRU | 2026-11-15 | Claude models | Implementation |
| Hưng | Mục 27: Ghi nhận biên bản Weekly Scrum Standups 01 & 02 cho Sprint 04 (`SCRUM-87`) | 2026-11-16 | Gemini models | Docs & project management |
| Hưng | Mục 28: Soạn `Changes.md` cho PA4 và cập nhật ghi chú Google trong Use-Case Specification (`SCR | 2026-11-18 | Claude models | Docs & project management |
| Hưng | Mục 29: Sửa biên bản Standup 02 viết trước khi họp thành khung chưa điền kết quả (`SCRUM-87`) | 2026-11-18 | Claude models | Docs & project management |
| Hưng | Mục 30: Kiểm tra giao diện SCRUM-76 với backend thật và khắc phục các điểm lệch so với Spec Kit | 2026-11-16 | Claude models | Implementation |
| Hưng | Mục 31: Soạn bản nháp Sprint Review và Retrospective từ tiến độ hiện tại của nhóm (`SCRUM-88`) | 2026-11-19 | Claude models | Docs & project management |
| Hưng | Mục 32: Kiểm tra tiến độ PA4 trên GitHub, cập nhật trạng thái Sprint 04 và gộp change list của  | 2026-11-19 | Claude models | Docs & project management |
| Hưng | Mục 33: Review PR #108, #109 và cập nhật `Changes.md`, Sprint 04 report theo trạng thái GitHub  | 2026-11-20 | Claude models | Docs & project management |
| Hưng | Mục 34: Ghi biên bản Weekly Scrum Standup 02 và cập nhật tiến độ Sprint 04 sau buổi họp (`SCRUM | 2026-11-20 | Claude models | Docs & project management |
| Hưng | Mục 35: Kiểm tra lại các PR đang mở và cập nhật tiến độ Sprint 04 ngày 21/11 (`SCRUM-88`, revie | 2026-11-21 | Claude models | Docs & project management |
| Hưng | Mục 36: Rà soát mâu thuẫn trong tài liệu của PM và sửa biên bản Standup 01 (`SCRUM-87`, `SCRUM- | 2026-11-21 | Claude models | Docs & project management |
| Hưng | Mục 37: Đăng review bằng GitHub CLI, chạy `mvn verify` cho PR #108, hoàn tất review `SCRUM-71`  | 2026-11-21 | Claude models | Docs & project management |
| Hưng | Mục 38: Theo dõi tiến độ cuối Sprint 4, review PR #117, rà soát mâu thuẫn PA4 và chốt bản nộp c | 2026-11-23 | Gemini models | Docs & project management |
| Hưng | Mục 39: Soạn thảo & rà soát bộ test case thủ công UC-031-01 và đối chiếu test Spec Kit (SCRUM-1 | 2026-12-01 | OpenAI models | Testing, QA & peer review |
| Hưng | Mục 40: Rà soát wizard công thức và bộ test mock PA5 (SCRUM-94) | 2026-12-01 | OpenAI models | Implementation |
| Hưng | Mục 41: Hoàn thiện phần wizard độc lập và mở PR test 031 (`SCRUM-94`, `SCRUM-103`) | 2026-12-03 | OpenAI models | Implementation |
| Hưng | Mục 42: Review SCRUM-96 / PR #132 và sửa requested changes của PR #128 | 2026-12-04 | OpenAI models | Implementation |
| Hưng | Mục 43: Đăng review PR #132 và bàn giao bản sửa PR #128 | 2026-12-04 | OpenAI models | Testing, QA & peer review |
| Hưng | Mục 39: Dry run xuất PDF và kiểm tra bố cục (`SCRUM-117`) | 2026-12-03 | OpenAI models | Docs & project management |
| Hưng | PA5 session — SCRUM-92 repository reconciliation (2026-12-03) | 2026-12-03 | OpenAI models | Docs & project management |
| Hưng | PA5 session — SCRUM-92 review corrections (2026-12-04) | 2026-12-04 | OpenAI models | Docs & project management |
| Hưng | PA5 session — SCRUM-114 Standup 01 template (2026-12-04) | 2026-12-04 | OpenAI models | Docs & project management |
| Hưng | PA5 session — SCRUM-103 merge conflict resolution (2026-12-05) | 2026-12-05 | OpenAI models | Implementation |
| Hưng | PA5 session — SCRUM-103 fixture and execution preparation (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI models | Testing, QA & peer review |
| Hưng | PA5 session — SCRUM-94 merge conflict resolution (2026-12-05) | 2026-12-05 | OpenAI models | Implementation |
| Hưng | PA5 session — SCRUM-94 main-only API smoke (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI models | Testing, QA & peer review |
| Hưng | PA5 session — SCRUM-117 merge conflict resolution (2026-12-05) | 2026-12-05 | OpenAI models | Implementation |
| Hưng | PA5 session — SCRUM-94 integrate current main (2026-12-06) | 2026-12-06 | OpenAI models | Implementation |
| Hưng | PA5 session — SCRUM-103 merge conflict resolution (2026-12-07) | 2026-12-07 | OpenAI models | Implementation |
| Hưng | PA5 session — SCRUM-94 acceptance on merged main (2026-12-07) | 2026-12-07 | OpenAI models | Testing, QA & peer review |
| Hiển | Mục 1: Dùng Claude (claude.ai) hỗ trợ đọc đề, cài đặt và soạn nháp prompt | 2026-10-12 | Claude models | Docs & project management |
| Hiển | Mục 2: Rà soát các spec hiện có trước khi viết spec 011 và 080 | 2026-10-18 | Claude models | Requirements |
| Hiển | Mục 3: Viết spec 080 (bookmark và bộ sưu tập) bằng `/speckit-specify` | 2026-10-18 | Claude models | Requirements |
| Hiển | Mục 4: Viết spec 011 (hồ sơ cá nhân và dietary profile) bằng `/speckit-specify` | 2026-10-18 | Claude models | Requirements |
| Hiển | Mục 5: Làm rõ spec 011 bằng `/speckit-clarify` | 2026-10-18 | Claude models | Requirements |
| Hiển | Mục 6: Làm rõ spec 080 bằng `/speckit-clarify` | 2026-10-18 | Claude models | Requirements |
| Hiển | Mục 7: Làm rõ spec 010 bằng `/speckit-clarify` | 2026-10-18 | Claude models | Requirements |
| Hiển | Mục 8: Tạo Project Plan tổng thể theo mô hình Scrum | 2026-10-14 | Claude models | Docs & project management |
| Hiển | Mục 9: Viết Mục 7 (Non-Functional Requirements) của Vision Document | 2026-10-19 | Claude models | Requirements |
| Hiển | Mục 10: Sửa Mục 4.4 của Project Plan cho khớp spec 031 và Vision §7 | 2026-10-19 | Claude models | Docs & project management |
| Hiển | Mục 11: Task SCRUM-50 – Bước 1: đọc tài liệu nguồn và tạo nhánh cho Use-Case Specification 010, | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 12: Task SCRUM-50 – Bước 2: viết Use-Case Specification cho spec 010 (UC-010-01 đến UC-010- | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 13: Task SCRUM-50 – Bước 2: viết Use-Case Specification cho spec 011 (UC-011-01 đến UC-011- | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 14: Task SCRUM-50 – Bước 2: viết Use-Case Specification cho spec 080 (UC-080-01 đến UC-080- | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 15: Task SCRUM-50 – Bước 4: map màn hình prototype và lập danh sách Asset Gaps (SCRUM-58) | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 16: Task SCRUM-50 – Bước 5: kiểm tra trước khi báo xong | 2026-10-30 | Claude models | Docs & project management |
| Hiển | Mục 17: Task SCRUM-50 – đối chiếu lại use case với spec gốc và prototype, sửa 3 chỗ lệch | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 18: Task SCRUM-50 – ghi các quyết định về Open Questions và sửa thứ tự kiểm tra đăng nhập | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 19: Task SCRUM-50 – chọn cách A cho OQ-010-02, giữ OQ-011-05 ở trạng thái mở | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 20: Task SCRUM-50 – sửa lỗi của AI về màn hình đăng nhập `AU01` và các bản web `W-` | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 21: Task SCRUM-50 – AI tự kiểm tra prototype và alternative flow theo yêu cầu của Hiển | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 22: Task SCRUM-50 – sửa lỗi của AI: Decision đặt sai chỗ, `AF 2.3` và `UC-011-03` chưa nêu  | 2026-10-30 | Claude models | Requirements |
| Hiển | Mục 23: Task SCRUM-50 – nhận xét AI log, hướng dẫn chuyển nhánh, chuẩn bị push và mô tả PR | 2026-10-30 | Claude models | Docs & project management |
| Hiển | Mục 24: Task SCRUM-59 – sửa Project Plan lần 2 (bản nháp phần A) và lập Changes.md section A | 2026-11-04 | Claude models | Docs & project management |
| Hiển | Mục 25: Task SCRUM-67 – chốt Project Plan lần 2 (`v2.0`) và viết lại Changes.md section A | 2026-11-06 | Claude models | Docs & project management |
| Hiển | Mục 26: Task SCRUM-72 – phân tích, sửa và gắn mã Jira cho tài liệu Spec Kit 010, 011 | 2026-11-07 | Claude models | Requirements |
| Hiển | Mục 27: Task SCRUM-72 – xử lý review PR #84 và xung đột với `main` | 2026-11-12 | Claude models | Implementation |
| Hiển | Mục 28: Review PR #52 (SCRUM-55, spec 040 Shopping List): chạy build, tái hiện lỗi, soạn commen | 2026-10-31 | Claude models | Testing, QA & peer review |
| Hiển | Mục 29: Review PR #59, #61, #63 và phản hồi review của Hưng (SCRUM-54, 55, 56, 57) | 2026-11-01 | Claude models | Testing, QA & peer review |
| Hiển | Mục 30: Thử nối 030 với 040 và giải xung đột merge `main` (không có code mới) | 2026-11-06 | Claude models | Implementation |
| Hiển | Mục 31: Task SCRUM-72 – tạo plan, research, data model, contracts, quickstart và tasks cho 010  | 2026-11-06 | Claude models | Design |
| Hiển | Mục 32: Review PR #83 (spec 070 và 100, research) và soạn comment | 2026-11-11 | Claude models | Testing, QA & peer review |
| Hiển | Mục 33: Task SCRUM-74 (chuẩn bị) – kiểm tra tiến độ, cập nhật `main`, tạo nhánh, merge và soạn  | 2026-11-11 | Claude models | Docs & project management |
| Hiển | Mục 34: Task SCRUM-72 – `/speckit-analyze` lần 4 sau review PR #84 và sửa F1 – F9 | 2026-11-12 | Claude models | Testing, QA & peer review |
| Hiển | Mục 35: Task SCRUM-74 – triển khai backend 010 (Phase 1 – 5), kiểm tra hoàn thành và soạn mô tả | 2026-11-12 | Claude models | Implementation |
| Hiển | Mục 36: Task SCRUM-80 – kiểm tra SCRUM-80, 81, soạn prompt và viết Part B (Tech Stack và C4 Lev | 2026-11-15 | Claude models | Design |
| Hiển | Mục 37: Review PR #90 (SCRUM-76 giao diện đăng nhập/hồ sơ và SCRUM-87 biên bản standup) | 2026-11-16 | Claude models | Testing, QA & peer review |
| Hiển | Mục 38: Rà soát AI log và bổ sung các mục còn thiếu (Mục 28 – 38) | 2026-11-16 | Claude models | Docs & project management |
| Hiển | Mục 39: Task SCRUM-80 – chọn cách commit, cập nhật trạng thái auth sau PR #89, push và mở PR #9 | 2026-11-16 | Claude models | Docs & project management |
| Hiển | Mục 40: Task SCRUM-75 – kiểm tra tiến độ và soạn prompt triển khai backend 011 | 2026-11-16 | Claude models | Docs & project management |
| Hiển | Mục 41: Task SCRUM-75 – triển khai backend 011 (Phase 1 – 4, Phase 7, T112), kiểm tra hoàn thàn | 2026-11-16 | Claude models | Implementation |
| Hiển | Mục 42: Task SCRUM-75 – đối chiếu danh sách thiếu của Hưng, soạn prompt hai giai đoạn và thêm e | 2026-11-17 | Claude models | Implementation |
| Hiển | Mục 43: Task SCRUM-74/75 – quên mật khẩu (PR #96), hợp nhất `main` vào nhánh SCRUM-75, sửa xung | 2026-11-17 | Claude models | Implementation |
| Hiển | Mục 44: Task SCRUM-75 – sửa test lỗi trên CI của PR #95 | 2026-11-17 | Claude models | Testing, QA & peer review |
| Hiển | Mục 45: Task SCRUM-76/74/75 – kiểm tra bốn việc còn thiếu sau tích hợp F-01 và soạn prompt hoàn | 2026-11-17 | Claude models | Implementation |
| Hiển | Mục 46: Task SCRUM-74/75/76 – `avatarUrl`, trang hồ sơ công khai, đăng nhập Google, `closureTok | 2026-11-18 | Claude models | Implementation |
| Hiển | Mục 47: Review PR #104 và #105 (SCRUM-76, hồ sơ PM của PA4) | 2026-11-19 | Claude models | Testing, QA & peer review |
| Hiển | Mục 48: Task SCRUM-81 – kiểm tra, soạn prompt, viết C4 Level 2 và Backend Level 3 (Part C), pus | 2026-11-19 | Claude models | Design |
| Hiển | Mục 49: Viết các mục AI log còn thiếu (Mục 39 – 49) | 2026-11-19 | Claude models | Docs & project management |
| Hiển | Mục 50: Task SCRUM-100 – đóng known gap Sprint 04 (mục 4.5) cho 010 và 011 | 2026-12-02 | Claude models | Implementation |
| Dự | Mục 1: Viết constitution của dự án bằng `/speckit-constitution` | 2026-10-02 | Claude models | Requirements |
| Dự | Mục 2: Viết spec đăng nhập và phân quyền bằng `/speckit-specify` | 2026-10-02 | Claude models | Requirements |
| Dự | Mục 3: Viết spec 030 (meal planner thủ công) bằng `/speckit-specify` + `/speckit-clarify` | 2026-10-08 | Claude models | Requirements |
| Dự | Mục 4: Viết spec 031 (AI Weekly Meal Planner) bằng `/speckit-specify` | 2026-10-08 | Claude models | Requirements |
| Dự | Mục 5: Viết spec 090 (phân tích dinh dưỡng) bằng `/speckit-specify` | 2026-10-18 | Claude models | Requirements |
| Dự | Mục 6: Làm rõ spec 090 bằng `/speckit-clarify` | 2026-10-18 | Claude models | Requirements |
| Dự | Mục 7: Làm rõ spec 031 bằng `/speckit-clarify` theo hướng RAG | 2026-10-18 | Claude models | Requirements |
| Dự | Mục 8: Rà mâu thuẫn giữa 030, 031, 090 và các tài liệu liên quan | 2026-10-18 | Claude models | Docs & project management |
| Dự | Mục 9: Thiết kế CSDL toàn dự án dựa trên dữ liệu cào | 2026-10-18 | Claude models | Design |
| Dự | Mục 10: Lập plan, tasks và analyze cho spec 030 | 2026-10-18 | Claude models | Design |
| Dự | Mục 11: Lập plan, tasks và analyze cho spec 031 | 2026-10-18 | Claude models | Design |
| Dự | Mục 12: Lập plan, tasks và analyze cho spec 090 | 2026-10-18 | Claude models | Design |
| Dự | Mục 13: Kiểm tra ma trận quản lý rủi ro (Mục 3.2 project plan) | 2026-10-21 | Claude models | Docs & project management |
| Dự | Mục 14: Implement spec 030 (Meal Planner) – Setup, Foundational, US1–US3 | 2026-11-02 | Claude models | Implementation |
| Dự | Mục 15: Đổi spec 030 sang nhiều món mỗi bữa | 2026-11-02 | Claude models | Requirements |
| Dự | Mục 16: Implement phần còn lại của spec 030 – backend (US4–US7, Phase 10, Phase 11) | 2026-11-02 | Claude models | Implementation |
| Dự | Mục 17: Implement phần frontend còn lại của spec 030 và thêm test Playwright | 2026-11-02 | Claude models | Implementation |
| Dự | Mục 18: Sửa test làm CI của PR #64 bị đỏ | 2026-11-03 | Claude models | Testing, QA & peer review |
| Dự | Mục 19: Viết Use-Case Specification cho 030, 031, 090 (`SCRUM-52`) | 2026-11-03 | Claude models | Requirements |
| Dự | Mục 20: Đóng gói PA3 và sửa các chỗ mâu thuẫn trước khi nộp (`SCRUM-65`) | 2026-11-07 | Claude models | Docs & project management |
| Dự | Mục 21: Đổi tiêu đề bài viết thành tên món, nạp 6.390 công thức và tạo embedding | 2026-11-09 | Claude models | Implementation |
| Dự | Mục 22: Implement giao diện "Tạo bằng AI" của spec 031 (US1) | 2026-11-09 | Claude models | Implementation |
| Dự | Mục 23: Implement US2 của spec 031 (sửa và lưu bản nháp) | 2026-11-09 | Claude models | Implementation |
| Dự | Mục 24: Implement US3–US5 của spec 031, tăng độ đa dạng của bản nháp và làm app shell | 2026-11-09 | Claude models | Implementation |
| Dự | Mục 25: Implement US6 của spec 031 (bản nháp dự phòng và hủy lượt tạo) | 2026-11-10 | Claude models | Implementation |
| Dự | Mục 26: Implement US7 của spec 031 (xếp hạng món thay thế và "Gợi ý cho bạn") | 2026-11-10 | Claude models | Implementation |
| Dự | Mục 27: Viết kế hoạch kiểm thử và 4 test case cho chức năng lập thực đơn tuần | 2026-11-13 | Claude models | Testing, QA & peer review |
| Dự | Mục 28: Viết Phần D – Deployment Diagram (`SCRUM-83`) | 2026-11-20 | Claude models | Design |
| Dự | Mục 29: Viết C4 Level 3 – Frontend Components và bảng Code-to-Diagram Parity (`SCRUM-82`) | 2026-11-20 | Claude models | Design |
| Dự | Mục 30: Mở lại PR cho `SCRUM-83` và bổ sung AI log Sprint 4 | 2026-11-21 | Claude models | Docs & project management |
| Dự | Mục 31: Chuyển lưu ảnh sang S3 + CloudFront | 2026-11-24 | Claude models | Implementation |
| Dự | Mục 32: Test app trên Chrome, implement 040 US2 và US5, thiết kế lại trang Đi chợ | 2026-11-24 | Claude models | Implementation |
| Dự | Mục 33: Thiết kế lại trang chủ, implement trang chi tiết công thức (060) | 2026-11-24 | Claude models | Implementation |
| Chung | Mục 1: Khởi tạo & Tìm hiểu cấu trúc repository WikiCook | 2026-10-19 | Gemini models | Docs & project management |
| Chung | Mục 2: Phân tích phân công thành viên E & Thiết lập quy tắc soạn thảo | 2026-10-19 | Gemini models | Docs & project management |
| Chung | Mục 3: Viết spec 070 (Community Reviews, Cooksnaps & Interactive Ratings) bằng `/speckit-specif | 2026-10-19 | Claude models | Requirements |
| Chung | Mục 4: Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 070 bằng `/speckit-clarify` | 2026-10-19 | Gemini models | Requirements |
| Chung | Mục 5: Viết spec 100 (Admin Dashboard & Content Moderation) bằng `/speckit-specify` | 2026-10-19 | Claude models | Requirements |
| Chung | Mục 6: Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 100 bằng `/speckit-clarify` | 2026-10-19 | Gemini models | Requirements |
| Chung | Mục 7: Tổng hợp & Kiểm toán lịch sử sử dụng AI toàn nhóm trong Sprint 2 (`SCRUM-41`) | 2026-10-21 | Gemini models | Testing, QA & peer review |
| Chung | Mục 8: Tiến hành kiểm thử chất lượng (QA Audit) hệ thống tài liệu Markdown (`SCRUM-42`) | 2026-10-21 | Gemini models | Testing, QA & peer review |
| Chung | Mục 9: Soạn thảo Use-Case Specifications cho Feature 070 và Feature 100 (`SCRUM-54`) | 2026-10-31 | Gemini models | Requirements |
| Chung | Mục 10: Trích xuất & Nhúng Prototype Screenshots cho 10 Feature Use Cases (SCRUM-58) | 2026-11-01 | Gemini models | Requirements |
| Chung | Mục 11: QA Cross-Audit Toàn bộ Deliverable PA3 (90 Điểm) & Soạn thảo Section 6 (SCRUM-62) | 2026-11-03 | Gemini models | Testing, QA & peer review |
| Chung | Mục 12: Thanh tra 5 File Nhật ký AI Toàn Nhóm & Chốt Báo cáo Tuân thủ Section 4 (SCRUM-63) | 2026-11-05 | Gemini models | Docs & project management |
| Chung | Mục 13: Thiết lập rào chắn kiến trúc, chỉ đạo TDD và hiện thực mã nguồn Backend Feature 070 (`S | 2026-11-16 | Gemini models | Implementation |
| Chung | Mục 14: Chỉ huy gỡ lỗi CI Integration Test, xử lý xung đột Spring Security filter chain và thẩm | 2026-11-16 | Gemini models | Implementation |
| Chung | Mục 15: Thẩm định kiểm thử toàn hệ thống (mvn verify), chuẩn hóa JaCoCo, hoàn tất báo cáo và sả | 2026-11-20 | Gemini models | Testing, QA & peer review |
| Chung | Mục 16: Kiểm toán đối chiếu Use-Case Spec v2.1/v2.1.1 (`SCRUM-71`), chuẩn hóa quan hệ UC-100-02 | 2026-11-20 | Gemini models | Docs & project management |
| Chung | Mục 17: Thiết lập hồ sơ Spec Kit cho Feature `100-admin-moderation` và bảo toàn bất biến `010 N | 2026-11-28 | (model not stated) | Requirements |
| Chung | Mục 18: Hiện thực TDD Full-stack Feature `100-admin-moderation`, gỡ lỗi Docker/CI/ESLint React  | 2026-11-29 | (model not stated) | Implementation |

## Appendix B. Pending entries on open PR branches (not counted above)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Read with `git show pr/<n>:docs/ai_log/<file>` on 08/12/2026. The PR ref is shown in brackets. Dự's Mục 34 is dated by its 25/11 coding session; its merge/PR session was on 06/12.

| Member | Entry | Date | Tool family | Phase |
|---|---|---|---|---|
| Hưng (PR #146) | PA5 session — SCRUM-103 early main execution (2026-12-07) | 2026-12-07 | Gemini models, OpenAI models | Testing, QA & peer review |
| Hưng (PR #142) | PA5 session — SCRUM-112 individual contribution draft (2026-12-05 to 2026-12-06) | 2026-12-05 | (model not stated) | Docs & project management |
| Hưng (PR #142) | PA5 session — SCRUM-112 synchronize with main (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #142) | PA5 session — SCRUM-112 current evidence refresh (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #142) | PA5 same-session handoff — scrum-112-hung (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #142) | PA5 session — SCRUM-112 PR review corrections (2026-12-08) | 2026-12-08 | OpenAI models | Docs & project management |
| Hưng (PR #142) | PA5 session — SCRUM-112 sync after PR #147 (2026-12-08) | 2026-12-08 | OpenAI models | Docs & project management |
| Hưng (PR #141) | PA5 session — SCRUM-114 Standup 02 preparation (2026-12-05 to 2026-12-06) | 2026-12-05 | (model not stated) | Docs & project management |
| Hưng (PR #141) | PA5 session — SCRUM-114 synchronize with main (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #141) | PA5 session — SCRUM-114 current evidence refresh (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #141) | PA5 same-session handoff — scrum-114 (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #141) | PA5 session — SCRUM-114 PR review corrections (2026-12-08) | 2026-12-08 | OpenAI models | Docs & project management |
| Hưng (PR #141) | PA5 session — SCRUM-114 sync after PR #147 (2026-12-08) | 2026-12-08 | OpenAI models | Docs & project management |
| Hưng (PR #140) | PA5 session — SCRUM-115 management preparation (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI models | Docs & project management |
| Hưng (PR #140) | PA5 session — SCRUM-115 synchronize with main (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #140) | PA5 session — SCRUM-115 current evidence refresh (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Hưng (PR #140) | PA5 same-session handoff — scrum-115 (2026-12-07) | 2026-12-07 | OpenAI models | Docs & project management |
| Dự (PR #143) | Mục 34: Implement 090 Nutrition & Allergen phần P1 (US1–US4) và mở PR (`SCRUM-97`, `SCRUM-98`) | 2026-11-25 | Claude models | Implementation |
| Hiển (PR #134) | Mục 51: Task SCRUM-99 – Spec Kit, backend, frontend và smoke Compose cho `080` Bookmarks & Cust | 2026-12-05 | Claude models | Testing, QA & peer review |
| Hiển (PR #134) | Mục 52: Review PR #131 và đăng review | 2026-12-05 | Claude models | Testing, QA & peer review |
| Hiển (PR #134) | Mục 53: Soạn prompt hoàn thiện SCRUM-99 | 2026-12-05 | Claude models | Docs & project management |
| Hiển (PR #134) | Mục 54: SCRUM-100 – chạy Q22 đầy đủ, push nhánh và mở PR | 2026-12-05 | Claude models | Docs & project management |
| Hiển (PR #134) | Mục 55: Sửa PR #135 và #136 theo review của Hưng | 2026-12-06 | Claude models | Docs & project management |
| Hiển (PR #134) | Mục 56: Giải quyết conflict PR #134 (SCRUM-99) và push | 2026-12-06 | Claude models | Implementation |
| Hiển (PR #134) | Mục 57: Viết AI log cho các việc ngày 05 – 06/12 | 2026-12-06 | Claude models | Docs & project management |
