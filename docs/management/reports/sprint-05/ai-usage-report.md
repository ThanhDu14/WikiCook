# SCRUM-113 — Final AI Usage Report (PA1–PA5)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Date:** 25/12/2026 (UTC+7). **Baseline:** `main @ 89d5e8ed87632ebf0aadb7ae7b3ff99a6d4159f2` (merge of PR #210, 25/12/2026 14:06). **Status:** final recount for review.

> **Snapshot of `main @ 89d5e8e`.** The earlier RC candidate `1479de9ad22178352414a6d5e377dadf9e9e3901` (25/12/2026 13:49) holds 319 of the 322 entries. The other three are Hiển Mục 70–72, merged by PR #210 right after it. No open PR adds an AI log entry at the cutoff (Appendix B).

> **27 December update for Hưng.** [§8.2.1](#821-hưng-follow-up-on-27-december-2026) reconciles all 63 missing hours with local Codex requests. Hưng’s log now has **150 entries**, including **112 in PA5**. The five logs total **337 entries**, including **167 in PA5**. Appendix B lists the 15 additions since the original 322-entry snapshot. The tables for that snapshot retain their original values.

## Document Responsibility and Revision History
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Date | Version | Scope | Issue |
|---|---|---|---|
| 08/12/2026 | 0.1 | First compilation from the five AI logs on `main @ d580fbb`, with pending entries on open PRs listed separately. Companion compliance check: [ai-log-check.md](ai-log-check.md). | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |
| 16/12/2026 | 0.2 | Final recount on `main @ 9153e21` (184 → 264 entries). Hưng's log renumbered to Mục 1–100 by PR #155, so his rows are re-listed. Added §6.2 (what the AI executed vs what the member checked), §8 (five-member log check with per-member gaps and the status of every v0.1 finding) and the open-PR note above. Appendix A regenerated; Appendix B now lists the entries on PRs #182, #184, #189, #190 and #191. | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |
| 19/12/2026 | 0.2.1 | Codex, at Lê Quốc Hưng’s request, clarified the counting cutoff and how to recount pending entries at release. All historical totals remain unchanged. | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |
| 25/12/2026 | 0.3 | Final recount on `main @ 89d5e8e` (264 → 322 entries; 58 new, none removed). The 264 entries of v0.2 were reproduced on `9153e21` with the same definitions. Added §3.2 (entries per sprint) and Appendix C (sample AI usage notes with evidence). Refreshed §4, §6.2 and the five-member check in §8. Rechecked the SHA and Jira-key findings that v0.2 had skipped. Appendix B is now empty. | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |
| 25/12/2026 | 0.3 addendum | Codex for Lê Quốc Hưng reconciled access times and models, added the missing PR #185 entry and recorded changes since the snapshot. Pending review. | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |
| 27/12/2026 | 0.3 addendum 2 | Codex for Lê Quốc Hưng matched missing hours to saved requests, added AI-146–150 and updated §8.2.1 and Appendix B. Pending review. | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |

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

The original audit read the five logs at `89d5e8ed`. The 25 December supplement included changes through `f9ed936c` and Hưng’s AI-142–143. The 27 December update counts the five logs at `4c3af8c0` plus Hưng’s AI-146–150 in this document revision. Gaps are reported as findings for each owner to fix (§8). The original totals exclude entries on open PR branches. Appendix B separates merged additions from the five entries in this revision.

## 2. Counting method
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

1. **Entry:** one `## Mục N` heading outside fenced code blocks equals one logged AI use. Since PR #155, every entry in all five logs has a `Mục` number (Hưng's former unnumbered `PA5 session` headings are now Mục 45–73). Non-entry headings (Hưng's sections A–D, Dự's "Ghi chú đối chiếu AI log") are not counted.
2. **Model family:** taken from the entry's tool field only (`Công cụ AI…`, Hưng's field `1. Công cụ…`), not from the body, so a model that is only discussed is not counted.
   - *Claude*: Claude, Opus, Sonnet or Haiku (including Claude Code running inside Google Antigravity).
   - *Gemini*: Gemini, Flash, Argon, Hydrogen, Neon, `agy`, or Google Antigravity used as the assistant.
   - *OpenAI*: Codex, GPT or OpenCode.
   - *Antigravity (model not stated)*: the tool field names Google Antigravity but no model (Chung Mục 17–20, Hưng Mục 100 and 103).
   - An entry naming two families is counted under both. Dự Mục 21 mentions `gemini-embedding-001` only as the API the application calls, so it is not counted as Gemini.
3. **SDLC phase:** earlier phases are kept for every entry whose title is unchanged. The 58 entries new in v0.3 were assigned by hand from their title and content, with the same categories. Entries new in v0.2 got a phase from the same keyword rules as v0.1 (docs/management → review fix-ups → testing/QA/peer review → design → implementation → requirements → docs). 22 new titles were reassigned by hand where a keyword misled the rule (for example "đồng bộ" in Hưng Mục 93 is code, not docs). Appendix A lists every entry with its phase. Phase counts are approximate by nature; entry counts are exact.
4. **PA5 period:** entries whose first access date is on or after 30/11/2026 (the scheduled planning date). The [Sprint 5 meeting record](sprint-05-report.md) gives 01/12/2026 as the actual meeting date. This report retains the scheduled date as its counting cutoff. Late entries keep their original session date, so Dự's late Mục 35–39 (24–26/11) count as PA4.
5. **Required fields:** checked against the seven items of `AI Usage Guidelines.pdf` §5 as quoted in the log headers. "Present" means the entry has a field or section for it; §8 notes where the field exists but says the information is not available.

## 3. Entries per member and phase (on `main @ 89d5e8e`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | Requirements | Design | Implementation | Testing, QA & peer review | Docs & project management | **Total** | PA5 period | Date range | v0.2 total | Pending (open PRs) |
|---|---:|---:|---:|---:|---:|---:|---:|---|---:|---:|
| Hưng | 6 | 6 | 35 | 28 | 65 | **140** | 102 | 15/10 – 24/12 | 100 | 0 |
| Hiển | 20 | 4 | 17 | 13 | 18 | **72** | 23 | 12/10 – 25/12 | 60 | 0 |
| Dự | 9 | 6 | 17 | 4 | 9 | **45** | 6 | 02/10 – 13/12 | 45 | 0 |
| Duy | 11 | 4 | 14 | 2 | 7 | **38** | 12 | 08/10 – 22/12 | 36 | 0 |
| Chung | 7 | 0 | 9 | 6 | 5 | **27** | 9 | 19/10 – 20/12 | 23 | 0 |
| **Team** | **53** | **20** | **92** | **53** | **104** | **322** | **152** | 02/10 – 25/12 | 264 | **0** |

What changed since v0.2 and what the distribution shows:

- **+58 entries on `main`.** Hưng +40 (Mục 101–140), Hiển +12 (Mục 59 and 62–72), Chung +4 (Mục 24–27), Duy +2 (Mục 37–38), Dự +0 (latest entry 13/12). The 15 entries that were pending in v0.2 are all merged and are part of the 58.
- **PA5 holds almost half of the entries.** 152 of 322 entries fall in the PA5 period, and Hưng wrote 102 of those (two thirds, as in v0.2).
- **Docs/management and implementation lead.** Docs & management (104) is driven by Hưng's PM role: sprint reports, standups, reconciliation, and many short sync sessions between PRs. Implementation (92) grew with the bug fixes before the RC (SCRUM-135–141, 105, 106, 148).
- **Testing keeps growing (36 → 53).** The new entries are bug bash runs, pre-RC checks, retests of UC-020-01 and PR reviews.

### 3.1. PA5 tasks covered by each member's log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | PA5 Jira tasks owned (Sprint 05 report §1, §3.4) | With an entry on `main` | No entry on `main` | PA5 PRs cited in the entries |
|---|---|---|---|---|
| Hưng | SCRUM-91, 92, 94, 103, 114, 115, 127 | all 7 (also bugs 140, 141, 148) | — | #124–#130, #132, #133, #135, #136, #140–#142, #146–#148, #164, #168, #177, #181, #182, #184, #186, #187, #189, #192–#206, #210, #211 |
| Duy | SCRUM-93, 96, 104, 109, 111, 113, 125 | all 7 | — | #124, #125, #129–#132, #139, #148–#152, #154, #176, #179, #182, #184, #192–#194, #207 |
| Hiển | SCRUM-99, 100, 105, 110, 112, 124 | all 6 (also 108) | — | #131, #134–#136, #161–#163, #182, #184, #186, #187, #191, #210, #213, #214 |
| Dự | SCRUM-97, 98, 101, 107, 117, 126 | all 6 | — | #119, #127, #143–#145 |
| Chung | SCRUM-95, 102, 106, 108, 116, 128 | 95, 102, 106, 128 (also bugs 129, 130, 135–139) | **108, 116** (116 is still To Do in Jira) | #118, #119, #123, #150, #158–#160, #198 |

A task without an entry is not proof of a missing log: the owner may not have used AI for it, or the task may not be finished. The owner should state which (§8).

### 3.2. Entries per sprint
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Each entry is placed by its first access date. The sprint reports leave gaps between sprints, so an entry dated in a gap counts for the next sprint.

| Member | Sprint 1 / PA1 (to 09/10) | Sprint 2 / PA2 (10/10 – 22/10) | Sprint 3 / PA3 (23/10 – 08/11) | Sprint 4 / PA4 (09/11 – 29/11) | Sprint 5 / PA5 (from 30/11) | **Total** |
|---|---:|---:|---:|---:|---:|---:|
| Hưng | 0 | 10 | 14 | 14 | 102 | **140** |
| Hiển | 0 | 10 | 20 | 19 | 23 | **72** |
| Dự | 4 | 9 | 7 | 19 | 6 | **45** |
| Duy | 5 | 4 | 7 | 10 | 12 | **38** |
| Chung | 0 | 8 | 4 | 6 | 9 | **27** |
| **Team** | **9** | **41** | **52** | **68** | **152** | **322** |

## 4. Tools and models
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 4.1. Entries per model family
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | Claude | Gemini / Antigravity | OpenAI | Antigravity, model not stated | Model or model version not named |
|---|---:|---:|---:|---:|---:|
| Hưng | 11 | 28 | 102 | 2 | 68 |
| Hiển | 72 | 0 | 0 | 0 | 0 |
| Dự | 45 | 0 | 0 | 0 | 0 |
| Duy | 37 | 5 | 0 | 0 | 0 |
| Chung | 2 | 21 | 0 | 4 | 11 |
| **Team** | **167** | **54** | **102** | **6** | **79** |

Rows can add up to more than the member's entry count, because an entry naming two families is counted under both (Duy 18, 19, 22, 25; Hưng 25, 39, 77). "Model or version not named": Hưng 19–23 and 25 (Gemini/GPT without a version), Hưng 79–140 (Codex or Antigravity, model "chưa được Hưng xác nhận" or "chưa xác nhận"); Chung 17–20 (no model) and 21–27 ("Gemini" without a version).

### 4.2. Tools as recorded in each log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | Tools, versions and platforms recorded |
|---|---|
| Hưng | Google Antigravity with Gemini 3.8 Flash (Mục 1–13, 15–18, 24 and 27) and Gemini of unspecified version (Mục 19–23). OpenCode with GPT-6.1-sol (Mục 14) and OpenCode/Antigravity (Mục 25). Claude Code CLI on Linux with Claude Sonnet 5.5, Opus 5.5 and Haiku 5.5 (Mục 26, 28–37). Google Antigravity CLI with Gemini 4 (Mục 38). OpenAI Codex desktop on Linux with Codex 6.1 Sol (High), confirmed by Hưng on 08/12, for Mục 39–78; Mục 77 also used Antigravity with Gemini 4 Hydrogen. At the original cutoff, the model was unconfirmed for Codex on Linux (Mục 79–99, 101, 102 and 104–140) and Google Antigravity CLI (Mục 100 and 103). See [§8.2.1](#821-hưng-follow-up-on-27-december-2026) for the confirmed models. Supporting tools: Git/GitHub CLI, Atlassian MCP, Docker, Playwright/Chromium, Vitest. |
| Hiển | Claude via claude.ai with Opus 5.5 (Mục 1). Claude Code inside Google Antigravity with Opus 5.5 or Sonnet 5.5 (Mục 2–10). Claude Code 2.1.296 VS Code extension on Windows 11, mostly Sonnet 5.5 with some Opus 5.5 turns (Mục 11–58, 60, 61). Claude Code in VS Code or Antigravity IDE with Sonnet 5.5 (Mục 59, 62–69) and Opus 5.6 (Mục 70–72); Mục 62–72 give no Claude Code version. |
| Dự | Claude Code 2.1.287–2.1.346 with Claude Opus 5.5 in an Ubuntu Linux terminal for every entry. Also Atlassian MCP, `gh`, the Claude in Chrome extension (Mục 31–33, 41) and AWS CLI (Mục 31). |
| Duy | Claude Code 2.1.294–2.1.351 with Claude Opus 5.5 in VS Code or Antigravity IDE (Mục 37–38) on Windows 11, with Claude Code subagents (Claude Sonnet in Mục 28, general-purpose in Mục 29–35, seven parallel agents in Mục 37). Google Antigravity with Gemini Flash (Mục 18–19), Gemini 4 Argon (Mục 22), Gemini 4 Hydrogen via `agy` 1.5.11 (Mục 25) and Gemini 4 Neon (Mục 36). |
| Chung | Google Antigravity throughout: Gemini 3.8 Flash / Flash High (Mục 1–12), Claude Opus 4.6 Thinking for the 070/100 specs (Mục 3, 5), Gemini 2.5 Pro/Flash (Mục 13–16), no model named (Mục 17–20), "Gemini" without a version (Mục 21–27). Supporting tools: Docker Maven, Testcontainers, IntelliJ IDEA, PowerShell, Vitest/ESLint/Vite. |

## 5. Purposes by SDLC phase
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Phase | What AI was used for (examples from the logs) |
|---|---|
| Requirements | First-draft feature specs with `/speckit-specify` and `/speckit-clarify` (Duy 1–5, Hưng 3–6, Hiển 3–7, Dự 2–7, Chung 3–6). Vision sections (Duy 6–9, Hiển 9), the constitution (Dự 1), use-case specifications (Duy 11, Hưng 18, Hiển 11–22, Dự 19, Chung 9). PA5: final Vision, Proposal and Use-Case Model/Specification (Duy 31, SCRUM-109). |
| Design | Spec Kit plan/tasks/analyze (Hưng 11–16, Dự 10–12, Hiển 31). Database schema (Duy 3, Dự 9). Use-case and user-flow Mermaid diagrams (Duy 9–10). C4 and deployment diagrams (Hiển 36, 48, Dự 28–29). PA5: final architecture, C4, deployment and schema (Hiển 58, SCRUM-110). |
| Implementation | Test-first backend and frontend slices: 040 (Hưng 19), 010/011 (Hiển 35, 41, 46), 030/031 (Dự 14–26), 020/060 (Duy 18–22, 27), 070/100 (Chung 13, 18). PA5: 060 wizard and Recipe Detail (Hưng 40–41, 82, 85, 90–98, SCRUM-94), 080 (Hiển 51), 010/011 gaps (Hiển 50, 61), 090 (Dự 34, 45), Cooking Mode on the 060 API (Duy 34), security and validation fixes (Chung 19, 23–27), search and dietary-filter fixes (Hưng 140, Hiển 72), Cooking Mode fixes (Hưng 138–139). Review fix-ups, merges and conflict resolution. |
| Testing, QA & peer review | Manual test cases and execution: UC-031-01 (Hưng 39, 73, 80, 88), UC-010-01 (Duy 27, 30), UC-050-01 (Chung 21), UC-070-01 (Dự 40). PA5 test plan and smoke checklist (Chung 20, Hưng 89). Admin smoke (Duy 29). CI debugging (Chung 14, Hiển 44, Dự 18). PR review drafts (Hiển 28–29, 32, 37, 47, 52; Hưng 74, 76, 99, 126). Bug bash and pre-RC checks (Hưng 107, 111, 118, 133, 135). UC-020-01 execution and RC retest (Hiển 64, 70, 71). |
| Docs & project management | Project Plan (Hiển 8, 24–25; Hưng 1–2, 81). Sprint reports and standups (Hưng 7–10, 17, 24–25, 27–38, 45–72, 94). Spec Kit reconciliation (Hưng 45–46, 86; Duy 28, 35; Hiển 60; Dự 45; Chung 22). Demo script (Duy 32), Reflective Report (Hiển 59, 68), PO scope check for the RC (Duy 38), AI usage report (Duy 33, 37), PA4/PA5 packaging (Dự 36, 39, 45). AI-log normalisation (Hưng 77–78). |

## 6. Verification practices recorded in the logs
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 6.1. Recurring practices
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

All five logs keep AI output apart from what the student decided. Their own labels are "Nội dung do AI tạo" / "Tóm tắt phản hồi của AI" for the AI part and "Phần sinh viên tự quyết định và chỉnh sửa", "Phần đã sử dụng / chỉnh sửa / bỏ", "Sự can thiệp chuyên môn & Kiểm chứng" or Hưng's field 6 for the student part. The practices that recur:

- **Running the real build and test suites before accepting code:** `mvn verify` with JaCoCo, Vitest/ESLint/`vite build`, Playwright/Chromium, Docker Compose smoke runs (Duy 27, 34; Hiển 50, 61; Dự 45; Chung 23; Hưng 90–96).
- **Checking AI claims against sources:** specs and tasks against merged code (Spec Kit reconciliation SCRUM-92/124–128), use cases against prototype screens (Hiển 17, 20–22), test names against files (Duy 28), annotation names against source (Chung 22).
- **Recording AI mistakes explicitly:** Hiển 20 and 22 ("sửa lỗi của AI"), Hưng 29 (standup minutes written before the meeting), Duy 19 (wrong header in AI code), Duy 37 (wrong module owners in an AI draft, corrected before posting), Hiển 62 (unit tests passed after a frontend-only fix, but the bug remained in a real browser), Hưng 123 (first proxy fix returned 404).
- **Human approval gates:** agents stopped for approval between phases (Hiển 50, Chung 23 "dừng duyệt sau từng commit"), drafts reread before posting (Duy 27, 33), no posting to GitHub or Jira by the agent without approval.
- **Mirror and link checks:** `diff -r` / `git diff --no-index` between `specs/` and `src/specs/` (Duy 28, 36; Hiển 55, 60; Chung 22).

### 6.2. What the AI executed vs what the member checked
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The Guidelines ask for the student's own verification. A test result in an entry can come from the member or from the agent running the command. The table separates the two, as the logs state it.

| Member | AI performed (as recorded) | Member's own check (as recorded) |
|---|---|---|
| Hưng (field 6 of every entry) | In **108 of 140** entries the log records no edit or check by Hưng himself: the AI produced the content and, where there were checks, ran them; Hưng gave the request and the approvals. This includes 85 of the 102 PA5 entries (for example Mục 50–68, 79–93, 95–102, 104–129, 131–140, where Codex or Antigravity ran every test). | **3** entries record that Hưng re-ran checks himself: Mục 42 and 43 (Vitest, lint, build, Playwright for PR #128/#132) and Mục 76 (`admin_moderation_smoke.py` for PR #132, no log kept). **29** entries record that he read, compared or edited without running anything: Mục 7–16, 25, 27–29, 31 (meeting facts, Jira, spec comparison) and PA5 Mục 39–41, 44–49, 69, 77, 94, 103, 130 (reading test cases, visual check of the wizard, giving real meeting facts, confirming the §5.1 reflection text). |
| Duy (PA5 Mục 27–38) | Stated as AI-run: Mục 28 ("Claude tự kiểm lại"), 30 (24 test cases run by a Playwright script, "không phải người bấm tay"), 31 and 33 (subagent cross-checks), 37 (seven agents ran the smoke, builds and recounts). | Stated as Duy's own: Mục 27 (read every subagent review draft before posting) and 33 (approved the draft), 37 (opened the PRs, read the smoke results, checked module owners) and 38 (reread the PO table, opened the search and Cooking Mode code). Mục 29 and 32 rely on Hưng's review/confirmation. Mục 34–36 list results without saying who ran them. |
| Hiển (PA5 Mục 50–72) | Stated as AI-run: commands in transcript `477f7d31` (Mục 50), "AI nói rõ chưa chạy test" (Mục 56), push and PR by the AI (Mục 60, 61), review of PR #213 posted and merged by the AI after Hiển agreed (Mục 71). | Mục 50: Hiển ran the real-Google checks by hand (Q30–Q34, Q43). Mục 51, 57–62 and 67–72 say "**Hiển cần đọc lại**" (Hiển still has to reread), so his own check is declared as pending. Mục 52–55 and 63–66 list `gh`/script results without an actor. |
| Dự (PA5 Mục 40–45) | Late entries rebuilt from the Claude Code session history: results "theo lịch sử phiên" (Mục 40, 41), CI state after an AI push (Mục 42), "chỉ kiểm tra là code biên dịch được; AI đã nói rõ" (Mục 44). | Mục 43 and 45 list local test results without an actor. Dự's own decisions are recorded (sending messages to the team himself, not letting the AI fill kcal values in Mục 45), not his own test runs. |
| Chung (PA5 Mục 19–27) | Antigravity wrote code, tests and documents. | All nine entries have a "Quyết định của sinh viên" table. Mục 23 records that Chung ran the target suites himself in PowerShell and IntelliJ IDEA (4/4, then 40/40), after banning the AI from running Maven in its sandbox (also Mục 18). Mục 24–27 record that Chung ran the unit tests (29/29, 17/17, 44/44, then 14/14 backend and 16/16 frontend). |

Take-away: Hưng's log is the only one that states, entry by entry, who ran each check. Chung's newer entries (Mục 23–27) do the same. The other logs separate AI output from student decisions, but their "Cách kiểm chứng" sections often list command results without saying whether the member or the agent ran them. Read literally, most PA5 test evidence in the logs was produced by the AI and accepted by the member.

## 7. Risks, limitations and lessons
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Risks found in the logs**

- **Self-verification is thin for PA5 test evidence.** Most PA5 test results were produced by the agent (§6.2). Hưng states this openly; in the other logs the actor is often not stated. A reviewer could read an AI-run result as the member's own check.
- **Missing chat-history references.** Guideline item 7 asks for a screenshot or chat-history reference. Hưng's field 7 gives no screenshot or chat for any of the 140 entries, and no entry gives a conversation title or ID in that field. Duy asked in the PR #155 discussion for a *reference* (tool + session title/ID + date, "available on request") instead of an attachment; this is still open. Chung's 27 entries and 44 of Hiển's 72 also have no session reference.
- **Hours and models.** 162 entries have no confirmed access hour (Hưng 134, see §8; Chung 15; Hiển 12; Duy 1). 79 entries do not name the model or its version (§4.1).
- **Merged work without a log entry.** Some merged PRs have no matching entry (§8.2). This does not show that AI was used; the owner should state which case applies.
- **Late entries.** Dự's Mục 35–44 (24/11–11/12) were written on 13/12 from the session history, and some say no test result was recorded (Mục 35, 37, 44). Hiển's Mục 63–66 (08–13/12) were written on 16/12 from transcripts. They are honest, but they show the session was not logged when it happened.

**Limitations of this report**

- It counts what was logged. It cannot detect AI use that was never logged.
- Phase assignment is keyword based with manual corrections; mixed sessions count under one phase only.
- The AI-vs-member split in §6.2 reads the wording of each log. It cannot confirm that a member really ran or read something.
- Counts reflect `main @ 89d5e8e` on 25/12/2026. Later entries will change them.

**Lessons**

1. **Log the session when it happens.** Hiển 38, 49, 57 and Dự 35–44 were written afterwards and had to rebuild hours and prompts.
2. **State who ran each check.** Hưng's field 6 ("Codex ran it; Hưng read it; not re-run by Hưng") is the clearest model and costs one sentence per entry.
3. **Gate agents with human checkpoints.** Analysis → stop for approval → implementation (Hiển 50, Chung 23, Duy 27) leaves clear human decisions in the log.
4. **Keep the AI away from claims about people.** Meeting facts, approvals and test results stayed unconfirmed until a member provided them (Hưng 47, 94; Duy 32, 36).

## 8. Five-member AI log check (status at `main @ 89d5e8e`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

This section refreshes the v0.1 check in [ai-log-check.md](ai-log-check.md). The criteria (C1–C11) are unchanged. Findings are for each owner to fix in their own log; this report changes no log.

### 8.1. Required fields per member
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Counts are entries that have the field or section. "Prompt / AI output / Decision / Verification" are the four content fields; the last three columns are the metadata fields that most often fail.

| Member | Entries (numbering, index) | Prompt | AI output | Student decision | Verification | Model named | Access hour | Chat/session reference |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Hưng | 140 (Mục 1–140, no gaps; index A and B have 140 rows) | 140 | 140 | 140 | 140 | 72 | 6 confirmed | 0 in field 7 |
| Duy | 38 (Mục 1–38; index 38 rows) | 38 | 38 | 38 | 38 | 38 | 37 | 37 |
| Hiển | 72 (Mục 1–72, no gaps; index 72 rows) | 72 | 72 | 66 | 72 | 72 | 60 | 28 |
| Dự | 45 (Mục 1–45; index stops at 33) | 45 | 45 | 45 | 45 | 45 | 45 | 45 |
| Chung | 27 (Mục 1–27; index 27 rows) | 24 | 19 separate | 19 separate | 24 | 16 | 12 | 0 |

### 8.2. Gaps per member (findings, not fixes)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Hưng at the original cutoff `89d5e8ed`** ([updated assessment below](#821-hưng-follow-up-on-27-december-2026))
- **Field 7 (chat history):** at the cutoff, every entry said no screenshot or chat history is attached and uses the log itself as the declaration. No entry gave a conversation reference in field 7. Nine entries (Mục 11–13, 15–18, 24, 25) do contain an Antigravity session ID, but only in the preserved original record, not in field 7. Several fields say the conversation still exists ("còn hội thoại, chưa xuất", e.g. Mục 39–43). The request in PR #155 for a conversation reference or explicit availability status was open at that time. See §8.2.1 for the subsequent matches.
- **Hours:** at the cutoff, field 2 had a confirmed hour only in Mục 39, 40, 45, 77 (Antigravity part), 100 and 103. The original records for 1–13 and 15–38 included times that still needed confirmation. The remaining 97 entries lacked a confirmed access hour, including 14. The times in 80, 88 and 94 refer to test data or a meeting.
- **Model:** Mục 79–99, 101, 102, 104–140 (Codex) and 100, 103 (Antigravity) lacked a confirmed model and app version at the cutoff. Mục 19–23 and 25 had no model version.
- **Self-verification:** 108 of 140 entries record no own check by Hưng (§6.2). This is declared honestly, but it is the largest AI-only share in the team.
- **Prompts:** Mục 1–38 keep the original prompt or summary and say it has not been checked against a chat export.
- **PR #185:** the log entry deferred during #183 and #184 was absent at the cutoff. [AI-142](../../../ai_log/ai_log_hung.md#ai-142) now documents the fix, its tests and the review.

**Duy** (`ai_log_duy.md`)
- Mục 26: no session start hour and no session ID.
- Mục 21–28: Claude Code version not given (Mục 1–20 and 29–35 give `2.1.x`).
- PA5 Mục 34–36: verification lists results without saying who ran them (§6.2).
- The v0.2 refresh session is now logged (Mục 37). The v0.3 refresh session (25/12) is not logged; Duy decides on that entry.

**Hiển at the original cutoff** (`ai_log_hien.md`)
- **Numbering and index:** fixed. Mục 1–72 have no gap or duplicate, the index has 72 rows and the header points to Mục 58 for SCRUM-110.
- **Student decision:** Mục 52–57 have prompt, AI response and verification, but no "Phần đã sử dụng / chỉnh sửa / bỏ" section.
- **Own review pending:** Mục 50, 51, 57–62 and 67–72 say "Hiển cần đọc lại" (Mục 67 says it for 63–66); the log does not yet record that he did.
- **Chat reference:** no transcript or session ID in Mục 1–23, 28–38, 52–57 and 69–72 (44 entries).
- **Hours:** none in Mục 9, 10, 51, 57, 58, 60, 66 and 69–72; Mục 62 gives only the part of the day.
- **PA5 coverage:** all six owned tasks have entries. PR #200 (bugs SCRUM-131–134, merged 19/12) lacked an entry at the cutoff. [PR #220](https://github.com/ThanhDu14/WikiCook/pull/220) added it as Mục 73. In Mục 74 the AI checked the earlier records. All 15 boxes for Hiển’s own review remain blank. The v0.1 evidence path `docs/assets/jira/ai_prompts/` (Mục 1) still does not exist.

**Dự** (`ai_log_thanhdu.md`)
- **Index:** the index table stops at Mục 33; Mục 34–45 have no row.
- **Late entries:** Mục 35–44 were added on 13/12 from the session history and are marked "ghi muộn". Mục 35 and 37 record no test result; Mục 44 records that no test was run; Mục 42 and 43 end with CI still running.
- **PA5 coverage:** the latest entry is 13/12. No entry covers PRs #181, #189, #195 and #207, which Dự opened from 13/12 to 21/12. State "no AI used" or add entries.
- **Verification actor:** Mục 43 and 45 do not say who ran the tests (§6.2).
- All other fields are present in all 45 entries.

**Chung** (`ai_log_chung.md`)
- **Chat reference:** none of the 27 entries gives a session ID or chat-history reference.
- **Model:** Mục 17–20 name no model; Mục 21–27 say only "Gemini" with no version.
- **Hours:** Mục 1–9 and 21–26 give dates only.
- **Prompt and separation:** Mục 2, 4 and 6 have no prompt text; Mục 1–8 merge AI output and the student's part in one section (or have neither), so the two cannot be told apart.
- **PA5 coverage:** no entry for SCRUM-108 (bug bash and test summary) or SCRUM-116 (final QA audit, still To Do). Mục 21 covers the design of the UC-050-01 cases, but no entry covers their execution (PR #211, 24/12). State "no AI used" or add entries when done.
- Mục 24–26, pending in v0.2, are merged.

<a id="821-hưng-follow-up-on-25-december-2026"></a>

#### 8.2.1. Hưng follow-up on 27 December 2026
*Performed and edited by: Codex for Lê Quốc Hưng | Reviewed by: pending*

Both indexes in [Hưng’s log](../../../ai_log/ai_log_hung.md) cover **AI-001–150**. All 150 entries now include a time. Some earlier times are approximate. The count measures entries with a time, including multiple tasks from one request. It does not measure distinct sessions or hours worked.

| Check | `89d5e8ed` | 25 Dec supplement | Main `4c3af8c0` | 27 Dec revision |
| --- | ---: | ---: | ---: | ---: |
| Entries | 140 | 143 | 145 | **150** |
| PA5 entries | 102 | 105 | 107 | **112** |
| Recorded or owner-confirmed time | 6 | 80 | 82 | **150** |
| Access hour unknown | 134 | 63 | 63 | **0** |
| At least one model version named | 72 | 138 | 140 | **145** |
| No model version named | 68 | 5 | 5 | **5** |

- **Recovered times.** Codex matched all 63 date-only entries (41–44, 46–76, 78–99, 101 and 104–108) to requests in local session `01a23085`. Both indexes and field 2 use the request time in UTC+7. Field 7 identifies the source. [AI-077](../../../ai_log/ai_log_hung.md#ai-077) already had an Antigravity time and now also records the Codex request at 18:03:56. This does not increase the count by another entry.
- **Shared requests.** Four requests covered 24 tasks. Section A of the log lists the groups. Five tasks span 5–6 December and retain both dates, with the request sent at 23:47:46 on 5 December. No times were inferred from Git activity, meeting schedules or test fixtures.
- **Other time evidence.** On 25 December, Hưng confirmed the original times for 1–13 and 15–38. [AI-014](../../../ai_log/ai_log_hung.md#ai-014) uses the OpenCode request at 00:00 ICT on 25 October. Estimates in 39, 40 and 45 remain marked as such. Entries 136 and 137 share a request. Entries 144–150 cite local session `01a28edb`. No transcripts are attached.
- **Verification.** AI-146–150 distinguish Hưng’s instructions from checks, reviews and merges performed by Codex. The two automated D1–D10 runs in [AI-146](../../../ai_log/ai_log_hung.md#ai-146) do not establish formal acceptance.
- **Codex.** Hưng confirmed GPT 6.2 Sol for 27 entries from 9–16 December (79–99, 101 and 104–108). GPT-6.3 Astra applies only to Codex sessions from 17 December (102, 109–141 and 143–150). Application versions remain separate from model versions.
- **OpenCode and Antigravity.** Hưng also confirmed GPT 6.2 Sol for the OpenCode part of [AI-025](../../../ai_log/ai_log_hung.md#ai-025). That entry counts once under “at least one model version named”. The Antigravity part still lacks a Gemini version, as do AI-019–023. The Antigravity CLI record from 14 December identifies Gemini 4 Neon for 100, 103 and 142, with a switch from High to XHigh at 13:32. Entries 100 and 103 now count under Gemini.
- **Deferred work.** The 14 December [email countdown repair](https://github.com/ThanhDu14/WikiCook/pull/185) used Antigravity. Hưng selected the repair and requested parallel work. The agent performed the tests. Hiển approved and merged it on 15 December. Its new entry is [AI-142](../../../ai_log/ai_log_hung.md#ai-142) because AI-102 already covers SCRUM-97.

### 8.3. Status of the v0.1 findings
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| v0.1 finding | Status at `89d5e8e` |
|---|---|
| D1 Duy index stops at 26 | Fixed (index has 38 rows). |
| D2 Duy PA5 entries missing | Fixed (Mục 29–38: SCRUM-96, 101, 104, 109, 111, 113, 125). |
| D3 Duy Claude Code version (Mục 27, 28) | Open, and also Mục 21–26. |
| D4 Duy Mục 26 no hour | Open. |
| H1 Hưng duplicate Mục 39 | Fixed by PR #155 (now 1–140, no duplicate). |
| H2 Hưng unnumbered sessions, index | Fixed (all numbered, index 140 rows). |
| H3 Hưng Codex model | Fixed for Mục 39–78 (Codex 6.1 Sol High); open for 79–140. |
| H4 Hưng hours | Open (6 confirmed). |
| H5 Hưng prompts | Partly fixed (Mục 79–140 quote the prompt); Mục 1–38 unchecked against chat. |
| H6 Hưng chat references | Open; see the PR #155 request above. |
| H7 Hưng incomplete PA5 sessions | Fixed (every entry has the seven fields). |
| H8 Hưng SCRUM-91 | Fixed (logged). |
| I1 Hiển Mục 51–57 only on #134 | Fixed (#134 merged). |
| I2 Hiển PA5 coverage | Fixed for the owned tasks (105, 110, 112, 124 logged). |
| I3 Hiển `ai_prompts/` path | Open. |
| I4 Hiển hours | Open, now Mục 9, 10, 51, 57, 58, 60, 62, 66, 69–72. |
| I5 Hiển transcript IDs | Open (44 entries). |
| T1 Dự PA5 coverage | Fixed up to 13/12 (Mục 35–45); no entry after that date. |
| T2 Dự index | Open and larger (no rows 34–45). |
| C-1 Chung PA5 coverage | Partly fixed (Mục 19–27); 108, 116 open. |
| C-2 Chung hours | Open (Mục 1–9, 21–26). |
| C-3 Chung prompts | Open (Mục 2, 4, 6). |
| C-4 Chung chat references | Open (all entries). |
| C-5 Chung model | Open and larger (Mục 17–27). |
| I6, T3, T4 (SHAs) | Open. The SHAs listed in [ai-log-check.md](ai-log-check.md) still do not resolve on `origin` or any PR ref. T4 needs only a pointer. |
| T5 Dự Jira keys | Open (31 of 45 entries have no Jira key: Mục 1, 3–12, 14–18, 21–27, 31–33, 38, 41–44). |
| C-6 Chung SHA and evidence file | Open (`26bbaea` does not resolve). |
| C-7 Chung Jira keys | Open (Mục 1, 3–6, 17, 18). |

## 9. Policy compliance statement
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

As of `main @ 89d5e8e` (25/12/2026):

- All five members keep a personal AI log in `docs/ai_log/` and declare AI use there: 322 entries, 152 of them in PA5. Every entry names the tool and purpose and describes the AI's contribution; every member has PA5 entries.
- **The team is partially compliant** with the seven fields of `AI Usage Guidelines.pdf` §5. Dự's log has every field in every entry. Duy's misses one hour and one session reference. Hiển's misses session references in 44 entries, hours in 12 and the decision section in 6. Hưng's and Chung's logs have systematic gaps in hours, model/version and chat-history references (§8.2).
- Self-verification is declared, but in many PA5 entries the checks were run by the AI and only read by the member (§6.2).
- Compliance cannot be stated as full until the open items in §8 are fixed. No entry is pending on an open PR at the cutoff.
- This report was compiled with AI assistance: Claude Code (Claude Opus 5.5 for v0.1 and v0.2, Claude Opus 5.6 for v0.3) parsed the logs, ran the counting scripts and drafted the text. The figures were checked against the log files and git metadata. The v0.3 session is not yet in `ai_log_duy.md`; Duy decides on that entry.

## Appendix A. Entry classification (on `main @ 89d5e8e`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Dates are the first access date in the heading or the access-time field. Titles are cut to 95 characters. Tool family comes from the tool field (§2).

| Member | Entry | Date | Tool family | Phase |
|---|---|---|---|---|
| Duy | Mục 1: Viết spec 020 (tìm kiếm và lọc công thức) bằng `/speckit-specify` | 2026-10-08 | Claude | Requirements |
| Duy | Mục 2: Viết spec 060 (wizard tạo công thức và "Công thức của tôi") bằng `/speckit-specify` | 2026-10-08 | Claude | Requirements |
| Duy | Mục 3: Soạn bản nháp schema nhóm bảng `recipes` / `ingredients` | 2026-10-08 | Claude | Design |
| Duy | Mục 4: Làm rõ spec 020 bằng `/speckit-clarify` | 2026-10-08 | Claude | Requirements |
| Duy | Mục 5: Làm rõ spec 060 bằng `/speckit-clarify` | 2026-10-08 | Claude | Requirements |
| Duy | Mục 6: Soạn Vision Document Mục 1 (Introduction) và Mục 2 (Positioning) | 2026-10-17 | Claude | Requirements |
| Duy | Mục 7: Soạn Vision Document Mục 3 (Stakeholder & User Descriptions) và Mục 4 (Product Overview) | 2026-10-17 | Claude | Requirements |
| Duy | Mục 8: Viết 10 tính năng cốt lõi ở Vision Document Mục 5 | 2026-10-17 | Claude | Requirements |
| Duy | Mục 9: Thiết kế 2 sơ đồ Mermaid luồng người dùng ở Vision Document Mục 6 | 2026-10-17 | Claude | Design |
| Duy | Mục 10: Vẽ Use-Case Model Mermaid bao phủ 10 feature | 2026-10-29 | Claude | Design |
| Duy | Mục 11: Viết đặc tả use case cho feature 020 và 060 | 2026-10-29 | Claude | Requirements |
| Duy | Mục 12: Sửa Vision Document lần 2 và đồng bộ Use-Case Model v0.2 | 2026-10-29 | Claude | Requirements |
| Duy | Mục 13: Chạy thử, đối chiếu frontend Shopping List với màn hình thiết kế và mở PR (SCRUM-56) | 2026-11-02 | Claude | Implementation |
| Duy | Mục 14: Implement phần còn lại của SCRUM-56 (T048) và kiểm chứng US1/US2 (T035, T051) | 2026-11-02 | Claude | Implementation |
| Duy | Mục 15: Xử lý review PR #63 của MaiHien3507 (SCRUM-56) | 2026-11-03 | Claude | Implementation |
| Duy | Mục 16: Chốt Vision lần 2, viết Changes.md Section B và ghi trạng thái feedback TA (SCRUM-60, S | 2026-11-06 | Claude | Docs & project management |
| Duy | Mục 17: Lập plan và task tuần 7 cho 020 và 060, chia việc giữa Claude Code và Gemini | 2026-11-09 | Claude | Design |
| Duy | Mục 18: Gemini làm frontend tìm kiếm 020 (US1–US4) trên mock MSW | 2026-11-09 | Claude, Gemini | Implementation |
| Duy | Mục 19: Gemini làm frontend 060 (wizard đăng công thức, trang chi tiết) trên mock MSW | 2026-11-09 | Claude, Gemini | Implementation |
| Duy | Mục 20: Backend tìm kiếm 020 và ACT-01 (header API dùng chung) | 2026-11-09 | Claude | Implementation |
| Duy | Mục 21: Claude Code làm backend 060 (wizard đăng công thức, "Công thức của tôi") chạy một mình  | 2026-11-09 | Claude | Implementation |
| Duy | Mục 22: Gemini Argon làm trang chủ SR-01 (020), đưa backend 020 lên main (PR #81), nạp dữ liệu  | 2026-11-10 | Claude, Gemini | Implementation |
| Duy | Mục 23: Hoàn thiện frontend Reviews & Cooksnap 070, chạy thử với API thật, mở PR #98 (SCRUM-78) | 2026-11-18 | Claude | Implementation |
| Duy | Mục 24: Hoàn tất Use-Case Model / Specification v2.0, ghi trạng thái feedback PA3 và self-audit | 2026-11-18 | Claude | Requirements |
| Duy | Mục 25: Gemini 4 Hydrogen cải thiện UX toàn bộ frontend theo 20 nguyên tắc, Claude Code kiểm ch | 2026-11-18 | Claude, Gemini | Implementation |
| Duy | Mục 26: Sửa lỗi ảnh Cooksnap bị lệch xuống dưới trong lightbox (070) | 2026-11-20 | Claude | Implementation |
| Duy | Mục 27: Gộp main vào backend 060 và tích hợp với bảo mật 010, review PR #124/#125/#128, viết te | 2026-12-04 | Claude | Implementation |
| Duy | Mục 28: Đối chiếu Spec Kit của 020 và frontend 040/070 với code đã merge (SCRUM-125, PR #131) | 2026-12-04 | Claude | Docs & project management |
| Duy | Mục 29: Sửa script smoke theo review PR #132, chạy lại trên main và tạo Jira Bug cho I-01 (SCRU | 2026-12-08 | Claude | Testing, QA & peer review |
| Duy | Mục 30: Chạy 24 test case UC-010-01 trên main và tạo 5 Jira Bug (SCRUM-104, PR #152) | 2026-12-08 | Claude | Testing, QA & peer review |
| Duy | Mục 31: Chốt Vision, Proposal, Use-Case Model và Specification theo sản phẩm cuối (SCRUM-109, P | 2026-12-08 | Claude | Requirements |
| Duy | Mục 32: Viết kịch bản demo cuối, chia người trình bày và kế hoạch 3 buổi tập (SCRUM-111, PR #14 | 2026-12-08 | Claude | Docs & project management |
| Duy | Mục 33: Báo cáo sử dụng AI cuối kỳ và kiểm AI log của 5 thành viên (SCRUM-113, PR #149) | 2026-12-08 | Claude | Docs & project management |
| Duy | Mục 34: Cooking Mode lấy công thức từ API 060 thay cho dữ liệu viết cứng (PR #150) | 2026-12-08 | Claude | Implementation |
| Duy | Mục 35: Đồng bộ Spec Kit 060 với code trên main (PR #154) và sửa đơn vị nguyên liệu trong Cooki | 2026-12-08 | Claude | Implementation |
| Duy | Mục 36: Rà soát và hoàn tất tài liệu PA5 cuối kỳ của Duy (`SCRUM-111`, `SCRUM-112`, `SCRUM-113` | 2026-12-13 | Gemini | Docs & project management |
| Duy | Mục 37: Điều phối việc PA5 tối 16/12 bằng 7 agent song song: review PR #182/#184, xác nhận SCRU | 2026-12-16 | Claude | Docs & project management |
| Duy | Mục 38: Xác nhận phạm vi PO cho `v1.0.0-rc.1`: đối chiếu F-01–F-10 với D1–D10 và lập kế hoạch h | 2026-12-22 | Claude | Docs & project management |
| Hưng | Mục 1 — Khởi tạo khung Project Plan và Sprint 02 Report | 2026-10-15 | Gemini | Docs & project management |
| Hưng | Mục 2 — Hợp nhất baseline tài liệu Project Plan v1.0 | 2026-10-16 | Gemini | Docs & project management |
| Hưng | Mục 3 — Viết spec 050 (Hands-free Cooking Mode & Concurrent Timers) bằng `/speckit-specify` | 2026-10-16 | Gemini | Requirements |
| Hưng | Mục 4 — Làm rõ yêu cầu kỹ thuật và hành vi biên bằng `/speckit-clarify` cho Spec 050 | 2026-10-16 | Gemini | Requirements |
| Hưng | Mục 5 — Viết spec 040 (Automated Smart Shopping List & Ingredient Aggregation) bằng `/speckit-s | 2026-10-16 | Gemini | Requirements |
| Hưng | Mục 6 — Làm rõ yêu cầu kỹ thuật và hành vi biên bằng `/speckit-clarify` cho Spec 040 | 2026-10-16 | Gemini | Requirements |
| Hưng | Mục 7 — Biên soạn biên bản Weekly Scrum Standup 01 và Kiểm toán tiến độ Jira (`SCRUM-39`) | 2026-10-18 | Gemini | Docs & project management |
| Hưng | Mục 8 — Đồng bộ giả định kỹ thuật AI Fallback theo Spec 031 & Cập nhật Mid-Sprint Audit v1.2 (` | 2026-10-19 | Gemini | Requirements |
| Hưng | Mục 9 — Soạn thảo hoàn tất biên bản Weekly Scrum Standup 02, đóng task SCRUM-39 và nâng cấp tiế | 2026-10-20 | Gemini | Docs & project management |
| Hưng | Mục 10 — Soạn thảo hoàn tất biên bản Sprint 02 Review & Retrospective, nhúng minh chứng Jira 18 | 2026-10-21 | Gemini | Docs & project management |
| Hưng | Mục 11 — Lập Kế hoạch Thực thi Kỹ thuật (Technical Implementation Plan) cho module 040 bằng `/s | 2026-10-24 | Gemini | Design |
| Hưng | Mục 12 — Phân rã danh mục công việc kỹ thuật (Implementation Tasks) cho module 040 bằng `/speck | 2026-10-24 | Gemini | Design |
| Hưng | Mục 13 — Đối chiếu chéo chất lượng artifact bằng `speckit-analyze` và chuẩn hóa các điểm Low/Me | 2026-10-24 | Gemini | Design |
| Hưng | Mục 14 — Nghiên cứu và lập thiết kế đề xuất feature 050 Cooking Mode | 2026-10-25 | OpenAI | Design |
| Hưng | Mục 15 — Phân rã danh mục công việc kỹ thuật bản nháp (Implementation Tasks) cho module 050 bằn | 2026-10-28 | Gemini | Design |
| Hưng | Mục 16 — Đối chiếu chéo chất lượng artifact bằng `speckit-analyze` và giải quyết các điểm High/ | 2026-10-28 | Gemini | Design |
| Hưng | Mục 17 — Khởi tạo Báo cáo Sprint 03 (`sprint-03-report.md` v1.0), thiết lập Master Backlog 22 t | 2026-10-28 | Gemini | Docs & project management |
| Hưng | Mục 18 — Soạn thảo chi tiết Use-Case Specification cho 10 use cases thuộc Feature 040 và 050 (` | 2026-10-28 | Gemini | Requirements |
| Hưng | Mục 19 — Hiện thực Backend Module 040 (US1 + US2) theo quy trình Test-First TDD (SCRUM-55) | 2026-10-29 | Gemini | Implementation |
| Hưng | Mục 20 — Xử lý các lỗi Blocker F1–F5 và F9 theo bản Review PR #52 của Hiển (Round 1) | 2026-10-31 | Gemini | Implementation |
| Hưng | Mục 21 — Hoàn thiện Fix-up Round 2 theo phản hồi v2 của Hiển (SCRUM-57) | 2026-11-01 | Gemini | Implementation |
| Hưng | Mục 22 — Chứng minh cơ chế wiring bean F9 và bổ sung cảnh báo khi Seed Adapter kích hoạt (SCRUM | 2026-11-01 | Gemini | Implementation |
| Hưng | Mục 23 — Xử lý các điểm review round 3 (COMMENTED) cho PR #59 | 2026-11-01 | Gemini | Implementation |
| Hưng | Mục 24 — Hoàn tất tài liệu Changes.md (SCRUM-61) và Báo cáo Sprint 03 với minh chứng Jira 22/22 | 2026-11-06 | Gemini | Docs & project management |
| Hưng | Mục 25 — Tạo Sprint 04 Report scaffold và ghi nhận Sprint Planning (`SCRUM-68`) | 2026-11-10 | Gemini, OpenAI | Docs & project management |
| Hưng | Mục 26 — Hiện thực Frontend Part E Nhóm 1 — Auth (`010`) và Hồ sơ & Hồ sơ ăn uống (`011`) (`SCR | 2026-11-15 | Claude | Implementation |
| Hưng | Mục 27 — Ghi nhận biên bản Weekly Scrum Standups 01 & 02 cho Sprint 04 (`SCRUM-87`) | 2026-11-16 | Gemini | Docs & project management |
| Hưng | Mục 28 — Soạn `Changes.md` cho PA4 và cập nhật ghi chú Google trong Use-Case Specification (`SC | 2026-11-18 | Claude | Docs & project management |
| Hưng | Mục 29 — Sửa biên bản Standup 02 viết trước khi họp thành khung chưa điền kết quả (`SCRUM-87`) | 2026-11-18 | Claude | Docs & project management |
| Hưng | Mục 30 — Kiểm tra giao diện SCRUM-76 với backend thật và khắc phục các điểm lệch so với Spec Ki | 2026-11-16 | Claude | Implementation |
| Hưng | Mục 31 — Soạn bản nháp Sprint Review và Retrospective từ tiến độ hiện tại của nhóm (`SCRUM-88`) | 2026-11-19 | Claude | Docs & project management |
| Hưng | Mục 32 — Kiểm tra tiến độ PA4 trên GitHub, cập nhật trạng thái Sprint 04 và gộp change list của | 2026-11-19 | Claude | Docs & project management |
| Hưng | Mục 33 — Review PR #108, #109 và cập nhật `Changes.md`, Sprint 04 report theo trạng thái GitHub | 2026-11-20 | Claude | Docs & project management |
| Hưng | Mục 34 — Ghi biên bản Weekly Scrum Standup 02 và cập nhật tiến độ Sprint 04 sau buổi họp (`SCRU | 2026-11-20 | Claude | Docs & project management |
| Hưng | Mục 35 — Kiểm tra lại các PR đang mở và cập nhật tiến độ Sprint 04 ngày 21/11 (`SCRUM-88`, revi | 2026-11-21 | Claude | Docs & project management |
| Hưng | Mục 36 — Rà soát mâu thuẫn trong tài liệu của PM và sửa biên bản Standup 01 (`SCRUM-87`, `SCRUM | 2026-11-21 | Claude | Docs & project management |
| Hưng | Mục 37 — Đăng review bằng GitHub CLI, chạy `mvn verify` cho PR #108, hoàn tất review `SCRUM-71` | 2026-11-21 | Claude | Docs & project management |
| Hưng | Mục 38 — Theo dõi tiến độ cuối Sprint 4, review PR #117, rà soát mâu thuẫn PA4 và chốt bản nộp  | 2026-11-23 | Gemini | Docs & project management |
| Hưng | Mục 39 — Soạn thảo & rà soát bộ test case thủ công UC-031-01 và đối chiếu test Spec Kit (SCRUM- | 2026-12-01 | Gemini, OpenAI | Testing, QA & peer review |
| Hưng | Mục 40 — Rà soát wizard công thức và bộ test mock PA5 (SCRUM-94) | 2026-12-01 | OpenAI | Implementation |
| Hưng | Mục 41 — Hoàn thiện phần wizard độc lập và mở PR test 031 (`SCRUM-94`, `SCRUM-103`) | 2026-12-03 | OpenAI | Implementation |
| Hưng | Mục 42 — Review SCRUM-96 / PR #132 và sửa requested changes của PR #128 | 2026-12-04 | OpenAI | Implementation |
| Hưng | Mục 43 — Đăng review PR #132 và bàn giao bản sửa PR #128 | 2026-12-04 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 44 — Dry run xuất PDF và kiểm tra bố cục (`SCRUM-117`) | 2026-12-03 | OpenAI | Docs & project management |
| Hưng | Mục 45 — PA5 session — SCRUM-92 repository reconciliation (2026-12-03) | 2026-12-03 | OpenAI | Docs & project management |
| Hưng | Mục 46 — PA5 session — SCRUM-92 review corrections (2026-12-04) | 2026-12-04 | OpenAI | Docs & project management |
| Hưng | Mục 47 — PA5 session — SCRUM-114 Standup 01 template (2026-12-04) | 2026-12-04 | OpenAI | Docs & project management |
| Hưng | Mục 48 — PA5 session — SCRUM-112 individual contribution draft (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI | Docs & project management |
| Hưng | Mục 49 — PA5 session — SCRUM-114 Standup 02 preparation (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI | Docs & project management |
| Hưng | Mục 50 — PA5 session — SCRUM-103 merge conflict resolution (2026-12-05) | 2026-12-05 | OpenAI | Implementation |
| Hưng | Mục 51 — PA5 session — SCRUM-103 fixture and execution preparation (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 52 — PA5 session — SCRUM-94 merge conflict resolution (2026-12-05) | 2026-12-05 | OpenAI | Implementation |
| Hưng | Mục 53 — PA5 session — SCRUM-94 main-only API smoke (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 54 — PA5 session — SCRUM-117 merge conflict resolution (2026-12-05) | 2026-12-05 | OpenAI | Implementation |
| Hưng | Mục 55 — PA5 session — SCRUM-94 integrate current main (2026-12-06) | 2026-12-06 | OpenAI | Implementation |
| Hưng | Mục 56 — PA5 session — SCRUM-103 merge conflict resolution (2026-12-07) | 2026-12-07 | OpenAI | Implementation |
| Hưng | Mục 57 — PA5 session — SCRUM-112 synchronize with main (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 58 — PA5 session — SCRUM-112 current evidence refresh (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 59 — PA5 same-session handoff — scrum-112-hung (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 60 — PA5 session — SCRUM-112 PR review corrections (2026-12-08) | 2026-12-08 | OpenAI | Docs & project management |
| Hưng | Mục 61 — PA5 session — SCRUM-114 synchronize with main (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 62 — PA5 session — SCRUM-114 current evidence refresh (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 63 — PA5 same-session handoff — scrum-114 (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 64 — PA5 session — SCRUM-114 PR review corrections (2026-12-08) | 2026-12-08 | OpenAI | Docs & project management |
| Hưng | Mục 65 — PA5 session — SCRUM-94 acceptance on merged main (2026-12-07) | 2026-12-07 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 66 — PA5 session — SCRUM-112 sync after PR #147 (2026-12-08) | 2026-12-08 | OpenAI | Docs & project management |
| Hưng | Mục 67 — PA5 session — SCRUM-114 sync after PR #147 (2026-12-08) | 2026-12-08 | OpenAI | Docs & project management |
| Hưng | Mục 68 — PA5 session — SCRUM-112 sync after PR #141 (2026-12-08) | 2026-12-08 | OpenAI | Docs & project management |
| Hưng | Mục 69 — PA5 session — SCRUM-115 management preparation (2026-12-05 to 2026-12-06) | 2026-12-05 | OpenAI | Docs & project management |
| Hưng | Mục 70 — PA5 session — SCRUM-115 synchronize with main (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 71 — PA5 session — SCRUM-115 current evidence refresh (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 72 — PA5 same-session handoff — scrum-115 (2026-12-07) | 2026-12-07 | OpenAI | Docs & project management |
| Hưng | Mục 73 — PA5 session — SCRUM-103 early main execution (2026-12-07) | 2026-12-07 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 74 — Bổ sung muộn — review và merge PR #135/#136 (08/12/2026) | 2026-12-08 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 75 — Bổ sung muộn — sửa và merge PR #141/#142/#147 (08/12/2026) | 2026-12-08 | OpenAI | Implementation |
| Hưng | Mục 76 — Bổ sung muộn — review lại #132 rồi review #148 (08/12/2026) | 2026-12-08 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 77 — Chuẩn hóa AI log theo guideline (08/12/2026) | 2026-12-08 | Gemini, OpenAI | Docs & project management |
| Hưng | Mục 78 — Rà soát xác nhận AI log và review PR #148/#150 (08/12/2026) | 2026-12-08 | OpenAI | Docs & project management |
| Hưng | Mục 79 — Retest SCRUM-94 trên main 4fc9622 và ghi các cổng DoD còn thiếu | 2026-12-09 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 80 — SCRUM-103 ca 04 bằng mock và clock kiểm soát (09/12/2026) | 2026-12-09 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 81 — SCRUM-115: cập nhật hiện trạng Project Plan và management audit (09/12/2026) | 2026-12-09 | OpenAI | Docs & project management |
| Hưng | Mục 82 — SCRUM-94/T021: thao tác bản nháp và kiểm thử round-trip (09/12/2026) | 2026-12-09 | OpenAI | Implementation |
| Hưng | Mục 83 — SCRUM-112: đóng góp cá nhân và xác nhận trước bàn giao (09/12/2026) | 2026-12-09 | OpenAI | Docs & project management |
| Hưng | Mục 84 — Đồng bộ bốn PR của Hưng sau các merge lên main (09/12/2026) | 2026-12-09 | OpenAI | Implementation |
| Hưng | Mục 85 — SCRUM-94/T030: khôi phục nháp và kiểm thử hết phiên (09/12/2026) | 2026-12-09 | OpenAI | Implementation |
| Hưng | Mục 86 — SCRUM-92: rà soát reconciliation và bảng bằng chứng (09/12/2026) | 2026-12-09 | OpenAI | Docs & project management |
| Hưng | Mục 87 — Đồng bộ #146/#165/#167 và sửa góp ý SCRUM-112 (10/12/2026) | 2026-12-10 | OpenAI | Implementation |
| Hưng | Mục 88 — SCRUM-103: sửa helper và báo cáo theo review #146 (11/12/2026) | 2026-12-11 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 89 — SCRUM-102: sửa năm điểm Test Plan sau review #158 (11/12/2026) | 2026-12-11 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 90 — SCRUM-94/T027: dùng chung bước Xem lại với Recipe Detail (11/12/2026) | 2026-12-11 | OpenAI | Implementation |
| Hưng | Mục 91 — SCRUM-94/T003: mock Recipe Detail và quyền truy cập (11/12/2026) | 2026-12-11 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 92 — SCRUM-94/T041: Recipe Detail ở 360 px và bằng bàn phím (11/12/2026) | 2026-12-11 | OpenAI | Implementation |
| Hưng | Mục 93 — SCRUM-94/T004: đồng bộ types với DTO và xử lý nháp null (11/12/2026) | 2026-12-11 | OpenAI | Implementation |
| Hưng | Mục 94 — SCRUM-114: Standup 02 thực tế và hướng dẫn kiểm chứng bổ sung (11/12/2026) | 2026-12-11 | OpenAI | Docs & project management |
| Hưng | Mục 95 — SCRUM-94/SCRUM-114: tự chạy demo Web, đánh giá ảnh và sửa bố cục (11/12/2026) | 2026-12-11 | OpenAI | Implementation |
| Hưng | Mục 96 — 040: sửa tick nguyên liệu đi chợ mất sau F5, kiểm thử Web và cập nhật báo cáo (11/12/2 | 2026-12-11 | OpenAI | Implementation |
| Hưng | Mục 97 — SCRUM-94: đóng gói bản sửa giao diện và tick đi chợ để bàn giao review (11/12/2026) | 2026-12-11 | OpenAI | Implementation |
| Hưng | Mục 98 — SCRUM-94/T005 — Chuẩn hóa tiếng Việt trong trình soạn và trang chi tiết công thức (13/ | 2026-12-13 | OpenAI | Implementation |
| Hưng | Mục 99 — SCRUM-94/T030 — Chốt phương án lưu nháp, kiểm tra điều kiện RC và rà PR (13/12/2026) | 2026-12-13 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 100 — SCRUM-94/T030 — Hậu kiểm PR #181, đồng bộ `main @ 4ff7481`, kiểm thử lại và mở PR T03 | 2026-12-14 | Antigravity (model not stated) | Testing, QA & peer review |
| Hưng | Mục 101 — PR #189: phân trang 21 công thức và cân bố cục lưới (16/12/2026) | 2026-12-16 | OpenAI | Implementation |
| Hưng | Mục 102 — SCRUM-97 — Khôi phục dị ứng, trạng thái dinh dưỡng và bộ lọc tìm kiếm (17/12/2026) | 2026-12-17 | OpenAI | Implementation |
| Hưng | Mục 103 — SCRUM-115 / SCRUM-92 — Cập nhật tài liệu quản lý cuối PA5 và đối soát Spec Kit trên ` | 2026-12-14 | Antigravity (model not stated) | Docs & project management |
| Hưng | Mục 104 — SCRUM-115 / SCRUM-92 — Ảnh Jira và đối soát sau PR #160 (14/12/2026) | 2026-12-14 | OpenAI | Docs & project management |
| Hưng | Mục 105 — SCRUM-92 / SCRUM-115 — Kiểm tra lại Cooksnap và cập nhật §3.9–3.10 (15/12/2026) | 2026-12-15 | OpenAI | Docs & project management |
| Hưng | Mục 106 — SCRUM-115 / SCRUM-92 — Xác nhận SCRUM-125 và đồng bộ #184 (16/12/2026) | 2026-12-16 | OpenAI | Docs & project management |
| Hưng | Mục 107 — SCRUM-108 — Bug Bash chéo 080 và 100 (16/12/2026) | 2026-12-16 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 108 — SCRUM-108 — Tạo hai Bug và cập nhật báo cáo kiểm thử (16/12/2026) | 2026-12-16 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 109 — SCRUM-108 — Kiểm tra minh chứng và rà soát PR #184, #192, #189 (17/12/2026) | 2026-12-17 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 110 — PR #195 — Rà soát và sửa triển khai AWS (17/12/2026) | 2026-12-17 | OpenAI | Implementation |
| Hưng | Mục 111 — SCRUM-111 — Kiểm tra ba luồng demo trước RC (18/12/2026) | 2026-12-18 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 112 — SCRUM-140 và SCRUM-141 — Lọc món và khẩu phần nhập (18/12/2026) | 2026-12-18 | OpenAI | Implementation |
| Hưng | Mục 113 — SCRUM-94/103/108/141 — Kiểm tra trước RC và đồng bộ Spec Kit (18/12/2026) | 2026-12-18 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 114 — SCRUM-115/94/103 — Cập nhật tài liệu quản lý và chuẩn bị nghiệm thu RC (18/12/2026) | 2026-12-18 | OpenAI | Docs & project management |
| Hưng | Mục 115 — SCRUM-94/103/111/115 — Kiểm thử tích hợp trước RC và rà soát PDF (18/12/2026) | 2026-12-18 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 116 — SCRUM-113/117/140/141 — Tích hợp #194, cập nhật Bug, xuất PDF và rà nhật ký nhóm (18/ | 2026-12-18 | OpenAI | Docs & project management |
| Hưng | Mục 117 — SCRUM-113/117/140/141/115 — Đồng bộ AI-116, yêu cầu review và kiểm tra điều kiện tích | 2026-12-18 | OpenAI | Docs & project management |
| Hưng | Mục 118 — SCRUM-94/103/115 — Kiểm thử bổ sung, tự động hóa kiểm tra RC và đối chiếu quản lý (18 | 2026-12-18 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 119 — SCRUM-94/103/115/113 — Mở PR nghiệm thu thử, đồng bộ nhánh và cập nhật Jira (19/12/20 | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 120 — SCRUM-94/103/113/115 — Đồng bộ AI-119 và kiểm tra điều kiện tích hợp (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 121 — SCRUM-113/115 — Đồng bộ AI-120 và rà soát PR, công việc trước RC (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 122 — SCRUM-94/103/112/115/117 — Tổng duyệt sáu PR, kiểm thử mock và kiểm tra gói PA5 (19/1 | 2026-12-19 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 123 — SCRUM-103/115 — Sửa timeout tạo thực đơn và điều phối chốt RC (19/12/2026) | 2026-12-19 | OpenAI | Implementation |
| Hưng | Mục 124 — SCRUM-103/113 — Mở PR timeout, cập nhật Bug Bash và đối chiếu phạm vi sprint (19/12/2 | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 125 — SCRUM-115/113 — Gán 13 bug vào sprint PA5 và cập nhật Sprint Report (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 126 — SCRUM-131–134 — Rà soát cập nhật, duyệt và merge #200 (19/12/2026) | 2026-12-19 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 127 — SCRUM-113/115 — Đồng bộ AI-125, AI-126 và rà soát PR sau #200 (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 128 — SCRUM-113/112 — Rà soát, chỉnh sửa #193 và #182 (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 129 — SCRUM-112/113 — Đồng bộ AI-127, AI-128 và đối chiếu phần phản tư cá nhân (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 130 — SCRUM-112/113 — Xác nhận §5.1 và đồng bộ AI-129 (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 131 — SCRUM-115 — Đồng bộ kịch bản demo và rà soát các PR trước RC (19/12/2026) | 2026-12-19 | OpenAI | Docs & project management |
| Hưng | Mục 132 — SCRUM-108/115 — Duyệt PR Admin và kiểm thử lại chín bug (20/12/2026) | 2026-12-20 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 133 — SCRUM-94/103 — Kiểm tra cài mới, nâng cấp và các ca AI mock (20/12/2026) | 2026-12-20 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 134 — SCRUM-115/113 — Đối chiếu tiến độ PA5 và bổ sung nhật ký (20/12/2026) | 2026-12-20 | OpenAI | Docs & project management |
| Hưng | Mục 135 — SCRUM-94/95/96/98/102 — Đối chiếu nghiệm thu trước RC (20/12/2026) | 2026-12-20 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 136 — SCRUM-105 — Review và merge tài liệu bàn giao UC-020 (20/12/2026) | 2026-12-20 | OpenAI | Testing, QA & peer review |
| Hưng | Mục 137 — SCRUM-115/103 — Đồng bộ tình trạng sprint và Execution Log (20/12/2026) | 2026-12-20 | OpenAI | Docs & project management |
| Hưng | Mục 138 — SCRUM-106 — Sửa G-050-02 đến G-050-07 và kiểm thử hồi quy (22/12/2026) | 2026-12-22 | OpenAI | Implementation |
| Hưng | Mục 139 — SCRUM-148 — Sửa độ tương phản của hộp thoại tiếp tục nấu (23/12/2026) | 2026-12-23 | OpenAI | Implementation |
| Hưng | Mục 140 — SCRUM-105 — Sửa bốn lỗi tìm kiếm B1–B4 (24/12/2026) | 2026-12-24 | OpenAI | Implementation |
| Hiển | Mục 1: Dùng Claude (claude.ai) hỗ trợ đọc đề, cài đặt và soạn nháp prompt | 2026-10-12 | Claude | Docs & project management |
| Hiển | Mục 2: Rà soát các spec hiện có trước khi viết spec 011 và 080 | 2026-10-18 | Claude | Requirements |
| Hiển | Mục 3: Viết spec 080 (bookmark và bộ sưu tập) bằng `/speckit-specify` | 2026-10-18 | Claude | Requirements |
| Hiển | Mục 4: Viết spec 011 (hồ sơ cá nhân và dietary profile) bằng `/speckit-specify` | 2026-10-18 | Claude | Requirements |
| Hiển | Mục 5: Làm rõ spec 011 bằng `/speckit-clarify` | 2026-10-18 | Claude | Requirements |
| Hiển | Mục 6: Làm rõ spec 080 bằng `/speckit-clarify` | 2026-10-18 | Claude | Requirements |
| Hiển | Mục 7: Làm rõ spec 010 bằng `/speckit-clarify` | 2026-10-18 | Claude | Requirements |
| Hiển | Mục 8: Tạo Project Plan tổng thể theo mô hình Scrum | 2026-10-14 | Claude | Docs & project management |
| Hiển | Mục 9: Viết Mục 7 (Non-Functional Requirements) của Vision Document | 2026-10-19 | Claude | Requirements |
| Hiển | Mục 10: Sửa Mục 4.4 của Project Plan cho khớp spec 031 và Vision §7 | 2026-10-19 | Claude | Docs & project management |
| Hiển | Mục 11: Task SCRUM-50 – Bước 1: đọc tài liệu nguồn và tạo nhánh cho Use-Case Specification 010, | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 12: Task SCRUM-50 – Bước 2: viết Use-Case Specification cho spec 010 (UC-010-01 đến UC-010- | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 13: Task SCRUM-50 – Bước 2: viết Use-Case Specification cho spec 011 (UC-011-01 đến UC-011- | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 14: Task SCRUM-50 – Bước 2: viết Use-Case Specification cho spec 080 (UC-080-01 đến UC-080- | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 15: Task SCRUM-50 – Bước 4: map màn hình prototype và lập danh sách Asset Gaps (SCRUM-58) | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 16: Task SCRUM-50 – Bước 5: kiểm tra trước khi báo xong | 2026-10-30 | Claude | Docs & project management |
| Hiển | Mục 17: Task SCRUM-50 – đối chiếu lại use case với spec gốc và prototype, sửa 3 chỗ lệch | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 18: Task SCRUM-50 – ghi các quyết định về Open Questions và sửa thứ tự kiểm tra đăng nhập | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 19: Task SCRUM-50 – chọn cách A cho OQ-010-02, giữ OQ-011-05 ở trạng thái mở | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 20: Task SCRUM-50 – sửa lỗi của AI về màn hình đăng nhập `AU01` và các bản web `W-` | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 21: Task SCRUM-50 – AI tự kiểm tra prototype và alternative flow theo yêu cầu của Hiển | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 22: Task SCRUM-50 – sửa lỗi của AI: Decision đặt sai chỗ, `AF 2.3` và `UC-011-03` chưa nêu  | 2026-10-30 | Claude | Requirements |
| Hiển | Mục 23: Task SCRUM-50 – nhận xét AI log, hướng dẫn chuyển nhánh, chuẩn bị push và mô tả PR | 2026-10-30 | Claude | Docs & project management |
| Hiển | Mục 24: Task SCRUM-59 – sửa Project Plan lần 2 (bản nháp phần A) và lập Changes.md section A | 2026-11-04 | Claude | Docs & project management |
| Hiển | Mục 25: Task SCRUM-67 – chốt Project Plan lần 2 (`v2.0`) và viết lại Changes.md section A | 2026-11-06 | Claude | Docs & project management |
| Hiển | Mục 26: Task SCRUM-72 – phân tích, sửa và gắn mã Jira cho tài liệu Spec Kit 010, 011 | 2026-11-07 | Claude | Requirements |
| Hiển | Mục 27: Task SCRUM-72 – xử lý review PR #84 và xung đột với `main` | 2026-11-12 | Claude | Implementation |
| Hiển | Mục 28: Review PR #52 (SCRUM-55, spec 040 Shopping List): chạy build, tái hiện lỗi, soạn commen | 2026-10-31 | Claude | Testing, QA & peer review |
| Hiển | Mục 29: Review PR #59, #61, #63 và phản hồi review của Hưng (SCRUM-54, 55, 56, 57) | 2026-11-01 | Claude | Testing, QA & peer review |
| Hiển | Mục 30: Thử nối 030 với 040 và giải xung đột merge `main` (không có code mới) | 2026-11-06 | Claude | Implementation |
| Hiển | Mục 31: Task SCRUM-72 – tạo plan, research, data model, contracts, quickstart và tasks cho 010  | 2026-11-06 | Claude | Design |
| Hiển | Mục 32: Review PR #83 (spec 070 và 100, research) và soạn comment | 2026-11-11 | Claude | Testing, QA & peer review |
| Hiển | Mục 33: Task SCRUM-74 (chuẩn bị) – kiểm tra tiến độ, cập nhật `main`, tạo nhánh, merge và soạn  | 2026-11-11 | Claude | Docs & project management |
| Hiển | Mục 34: Task SCRUM-72 – `/speckit-analyze` lần 4 sau review PR #84 và sửa F1 – F9 | 2026-11-12 | Claude | Testing, QA & peer review |
| Hiển | Mục 35: Task SCRUM-74 – triển khai backend 010 (Phase 1 – 5), kiểm tra hoàn thành và soạn mô tả | 2026-11-12 | Claude | Implementation |
| Hiển | Mục 36: Task SCRUM-80 – kiểm tra SCRUM-80, 81, soạn prompt và viết Part B (Tech Stack và C4 Lev | 2026-11-15 | Claude | Design |
| Hiển | Mục 37: Review PR #90 (SCRUM-76 giao diện đăng nhập/hồ sơ và SCRUM-87 biên bản standup) | 2026-11-16 | Claude | Testing, QA & peer review |
| Hiển | Mục 38: Rà soát AI log và bổ sung các mục còn thiếu (Mục 28 – 38) | 2026-11-16 | Claude | Docs & project management |
| Hiển | Mục 39: Task SCRUM-80 – chọn cách commit, cập nhật trạng thái auth sau PR #89, push và mở PR #9 | 2026-11-16 | Claude | Docs & project management |
| Hiển | Mục 40: Task SCRUM-75 – kiểm tra tiến độ và soạn prompt triển khai backend 011 | 2026-11-16 | Claude | Docs & project management |
| Hiển | Mục 41: Task SCRUM-75 – triển khai backend 011 (Phase 1 – 4, Phase 7, T112), kiểm tra hoàn thàn | 2026-11-16 | Claude | Implementation |
| Hiển | Mục 42: Task SCRUM-75 – đối chiếu danh sách thiếu của Hưng, soạn prompt hai giai đoạn và thêm e | 2026-11-17 | Claude | Implementation |
| Hiển | Mục 43: Task SCRUM-74/75 – quên mật khẩu (PR #96), hợp nhất `main` vào nhánh SCRUM-75, sửa xung | 2026-11-17 | Claude | Implementation |
| Hiển | Mục 44: Task SCRUM-75 – sửa test lỗi trên CI của PR #95 | 2026-11-17 | Claude | Testing, QA & peer review |
| Hiển | Mục 45: Task SCRUM-76/74/75 – kiểm tra bốn việc còn thiếu sau tích hợp F-01 và soạn prompt hoàn | 2026-11-17 | Claude | Implementation |
| Hiển | Mục 46: Task SCRUM-74/75/76 – `avatarUrl`, trang hồ sơ công khai, đăng nhập Google, `closureTok | 2026-11-18 | Claude | Implementation |
| Hiển | Mục 47: Review PR #104 và #105 (SCRUM-76, hồ sơ PM của PA4) | 2026-11-19 | Claude | Testing, QA & peer review |
| Hiển | Mục 48: Task SCRUM-81 – kiểm tra, soạn prompt, viết C4 Level 2 và Backend Level 3 (Part C), pus | 2026-11-19 | Claude | Design |
| Hiển | Mục 49: Viết các mục AI log còn thiếu (Mục 39 – 49) | 2026-11-19 | Claude | Docs & project management |
| Hiển | Mục 50: Task SCRUM-100 – đóng known gap Sprint 04 (mục 4.5) cho 010 và 011 | 2026-12-02 | Claude | Implementation |
| Hiển | Mục 51: Task SCRUM-99 – Spec Kit, backend, frontend và smoke Compose cho `080` Bookmarks & Cust | 2026-12-05 | Claude | Implementation |
| Hiển | Mục 52: Review PR #131 và đăng review | 2026-12-05 | Claude | Testing, QA & peer review |
| Hiển | Mục 53: Soạn prompt hoàn thiện SCRUM-99 | 2026-12-05 | Claude | Docs & project management |
| Hiển | Mục 54: SCRUM-100 – chạy Q22 đầy đủ, push nhánh và mở PR | 2026-12-05 | Claude | Testing, QA & peer review |
| Hiển | Mục 55: Sửa PR #135 và #136 theo review của Hưng | 2026-12-06 | Claude | Implementation |
| Hiển | Mục 56: Giải quyết conflict PR #134 (SCRUM-99) và push | 2026-12-06 | Claude | Implementation |
| Hiển | Mục 57: Viết AI log cho các việc ngày 05 – 06/12 | 2026-12-06 | Claude | Docs & project management |
| Hiển | Mục 58: Task SCRUM-110 – chốt architecture, C4, deployment và schema theo code cuối | 2026-12-09 | Claude | Design |
| Hiển | Mục 59: Task SCRUM-112 – soạn prompt, thu đóng góp cá nhân và viết Reflective Report PA5 | 2026-12-12 | Claude | Docs & project management |
| Hiển | Mục 60: Task SCRUM-124 – đối chiếu Spec Kit 010 và 011 với code đã merge | 2026-12-15 | Claude | Docs & project management |
| Hiển | Mục 61: Task SCRUM-124 – giữ lại Cooksnap khi xóa tài khoản (011 T098a, T098b) | 2026-12-15 | Claude | Implementation |
| Hiển | Mục 62: Task SCRUM-108 – mất đánh dấu dị ứng cá nhân sau khi tải lại trang (090, FR-018) | 2026-12-16 | Claude | Implementation |
| Hiển | Mục 63: SCRUM-100 – sửa finding còn lại của review PR #135 và #136 | 2026-12-08 | Claude | Implementation |
| Hiển | Mục 64: Task SCRUM-105 – chạy test Search UC-020-01 và soạn ca verify 090 | 2026-12-09 | Claude | Testing, QA & peer review |
| Hiển | Mục 65: Issue 8 của PR #151 – giữ Cooksnap và ẩn danh tác giả trong spec 011 | 2026-12-09 | Claude | Requirements |
| Hiển | Mục 66: Giải quyết conflict PR #162 (SCRUM-110) | 2026-12-09 | Claude | Implementation |
| Hiển | Mục 67: Giải conflict PR #182, bổ sung AI log và xác nhận SCRUM-125 trên PR #184 | 2026-12-16 | Claude | Docs & project management |
| Hiển | Mục 68: Task SCRUM-112 – sửa Reflective Report theo review của Duy và giải conflict PR #182 | 2026-12-17 | Claude | Docs & project management |
| Hiển | Mục 69: Task SCRUM-105 – cập nhật bản bàn giao bằng chứng UC-020 theo `main` mới | 2026-12-19 | Claude | Testing, QA & peer review |
| Hiển | Mục 70: Chuẩn bị tổng duyệt 23–24/12 – chạy lại UC-020 trên RC, máy dự phòng và phần trình bày  | 2026-12-23 | Claude | Testing, QA & peer review |
| Hiển | Mục 71: Review PR #213 và chạy lại B1–B4 trên `main` để nhóm chốt RC | 2026-12-25 | Claude | Testing, QA & peer review |
| Hiển | Mục 72: Sửa lỗi B5 – trang chủ hiện món gây dị ứng sau khi tải lại | 2026-12-25 | Claude | Implementation |
| Dự | Mục 1: Viết constitution của dự án bằng `/speckit-constitution` | 2026-10-02 | Claude | Requirements |
| Dự | Mục 2: Viết spec đăng nhập và phân quyền bằng `/speckit-specify` | 2026-10-02 | Claude | Requirements |
| Dự | Mục 3: Viết spec 030 (meal planner thủ công) bằng `/speckit-specify` + `/speckit-clarify` | 2026-10-08 | Claude | Requirements |
| Dự | Mục 4: Viết spec 031 (AI Weekly Meal Planner) bằng `/speckit-specify` | 2026-10-08 | Claude | Requirements |
| Dự | Mục 5: Viết spec 090 (phân tích dinh dưỡng) bằng `/speckit-specify` | 2026-10-18 | Claude | Requirements |
| Dự | Mục 6: Làm rõ spec 090 bằng `/speckit-clarify` | 2026-10-18 | Claude | Requirements |
| Dự | Mục 7: Làm rõ spec 031 bằng `/speckit-clarify` theo hướng RAG | 2026-10-18 | Claude | Requirements |
| Dự | Mục 8: Rà mâu thuẫn giữa 030, 031, 090 và các tài liệu liên quan | 2026-10-18 | Claude | Docs & project management |
| Dự | Mục 9: Thiết kế CSDL toàn dự án dựa trên dữ liệu cào | 2026-10-18 | Claude | Design |
| Dự | Mục 10: Lập plan, tasks và analyze cho spec 030 | 2026-10-18 | Claude | Design |
| Dự | Mục 11: Lập plan, tasks và analyze cho spec 031 | 2026-10-18 | Claude | Design |
| Dự | Mục 12: Lập plan, tasks và analyze cho spec 090 | 2026-10-18 | Claude | Design |
| Dự | Mục 13: Kiểm tra ma trận quản lý rủi ro (Mục 3.2 project plan) | 2026-10-21 | Claude | Docs & project management |
| Dự | Mục 14: Implement spec 030 (Meal Planner) – Setup, Foundational, US1–US3 | 2026-11-02 | Claude | Implementation |
| Dự | Mục 15: Đổi spec 030 sang nhiều món mỗi bữa | 2026-11-02 | Claude | Requirements |
| Dự | Mục 16: Implement phần còn lại của spec 030 – backend (US4–US7, Phase 10, Phase 11) | 2026-11-02 | Claude | Implementation |
| Dự | Mục 17: Implement phần frontend còn lại của spec 030 và thêm test Playwright | 2026-11-02 | Claude | Implementation |
| Dự | Mục 18: Sửa test làm CI của PR #64 bị đỏ | 2026-11-03 | Claude | Testing, QA & peer review |
| Dự | Mục 19: Viết Use-Case Specification cho 030, 031, 090 (`SCRUM-52`) | 2026-11-03 | Claude | Requirements |
| Dự | Mục 20: Đóng gói PA3 và sửa các chỗ mâu thuẫn trước khi nộp (`SCRUM-65`) | 2026-11-07 | Claude | Docs & project management |
| Dự | Mục 21: Đổi tiêu đề bài viết thành tên món, nạp 6.390 công thức và tạo embedding | 2026-11-09 | Claude | Implementation |
| Dự | Mục 22: Implement giao diện "Tạo bằng AI" của spec 031 (US1) | 2026-11-09 | Claude | Implementation |
| Dự | Mục 23: Implement US2 của spec 031 (sửa và lưu bản nháp) | 2026-11-09 | Claude | Implementation |
| Dự | Mục 24: Implement US3–US5 của spec 031, tăng độ đa dạng của bản nháp và làm app shell | 2026-11-09 | Claude | Implementation |
| Dự | Mục 25: Implement US6 của spec 031 (bản nháp dự phòng và hủy lượt tạo) | 2026-11-10 | Claude | Implementation |
| Dự | Mục 26: Implement US7 của spec 031 (xếp hạng món thay thế và "Gợi ý cho bạn") | 2026-11-10 | Claude | Implementation |
| Dự | Mục 27: Viết kế hoạch kiểm thử và 4 test case cho chức năng lập thực đơn tuần | 2026-11-13 | Claude | Testing, QA & peer review |
| Dự | Mục 28: Viết Phần D – Deployment Diagram (`SCRUM-83`) | 2026-11-20 | Claude | Design |
| Dự | Mục 29: Viết C4 Level 3 – Frontend Components và bảng Code-to-Diagram Parity (`SCRUM-82`) | 2026-11-20 | Claude | Design |
| Dự | Mục 30: Mở lại PR cho `SCRUM-83` và bổ sung AI log Sprint 4 | 2026-11-21 | Claude | Docs & project management |
| Dự | Mục 31: Chuyển lưu ảnh sang S3 + CloudFront | 2026-11-24 | Claude | Implementation |
| Dự | Mục 32: Test app trên Chrome, implement 040 US2 và US5, thiết kế lại trang Đi chợ | 2026-11-24 | Claude | Implementation |
| Dự | Mục 33: Thiết kế lại trang chủ, implement trang chi tiết công thức (060) | 2026-11-24 | Claude | Implementation |
| Dự | Mục 34: Implement 090 Nutrition & Allergen phần P1 (US1–US4) và mở PR (`SCRUM-97`, `SCRUM-98`) | 2026-11-25 | Claude | Implementation |
| Dự | Mục 35: PR #119 lệch PA4, sửa compose cho ảnh Cooksnap (`SCRUM-89`) – ghi muộn | 2026-11-24 | Claude | Implementation |
| Dự | Mục 36: Hoàn tất `SCRUM-89` và đóng gói PA4 dưới 20 MB – ghi muộn | 2026-11-25 | Claude | Docs & project management |
| Dự | Mục 37: Bổ sung AI log Sprint 4 và gỡ conflict của 031 – ghi muộn | 2026-11-25 | Claude | Docs & project management |
| Dự | Mục 38: Tách AI log khỏi PR #119 – ghi muộn | 2026-11-25 | Claude | Docs & project management |
| Dự | Mục 39: Báo cáo PA4 bằng tiếng Anh và đóng gói lại (`SCRUM-90`) – ghi muộn | 2026-11-26 | Claude | Docs & project management |
| Dự | Mục 40: Báo conflict cho nhóm, 031 US6/US7, test case UC-070-01, review PR #127 – ghi muộn | 2026-12-05 | Claude | Testing, QA & peer review |
| Dự | Mục 41: Gỡ conflict, merge 6 PR của nhóm, test hành trình người dùng trên Chrome – ghi muộn | 2026-12-09 | Claude | Testing, QA & peer review |
| Dự | Mục 42: Sửa 4 lỗi HIGH trong review PR #119 – ghi muộn | 2026-12-09 | Claude | Implementation |
| Dự | Mục 43: Xử lý change request của PR #119 – ghi muộn | 2026-12-09 | Claude | Implementation |
| Dự | Mục 44: Gỡ conflict PR #143 và PR #144 trên GitHub – ghi muộn | 2026-12-11 | Claude | Implementation |
| Dự | Mục 45: Hoàn thiện 090, thử đóng gói PA5, dựng bản RC và đối soát 030/031 (`SCRUM-97/98`, `SCRU | 2026-12-13 | Claude | Docs & project management |
| Chung | Mục 1: Khởi tạo & Tìm hiểu cấu trúc repository WikiCook | 2026-10-19 | Gemini | Docs & project management |
| Chung | Mục 2: Phân tích phân công thành viên E & Thiết lập quy tắc soạn thảo | 2026-10-19 | Gemini | Docs & project management |
| Chung | Mục 3: Viết spec 070 (Community Reviews, Cooksnaps & Interactive Ratings) bằng `/speckit-specif | 2026-10-19 | Claude | Requirements |
| Chung | Mục 4: Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 070 bằng `/speckit-clarify` | 2026-10-19 | Gemini | Requirements |
| Chung | Mục 5: Viết spec 100 (Admin Dashboard & Content Moderation) bằng `/speckit-specify` | 2026-10-19 | Claude | Requirements |
| Chung | Mục 6: Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 100 bằng `/speckit-clarify` | 2026-10-19 | Gemini | Requirements |
| Chung | Mục 7: Tổng hợp & Kiểm toán lịch sử sử dụng AI toàn nhóm trong Sprint 2 (`SCRUM-41`) | 2026-10-21 | Gemini | Testing, QA & peer review |
| Chung | Mục 8: Tiến hành kiểm thử chất lượng (QA Audit) hệ thống tài liệu Markdown (`SCRUM-42`) | 2026-10-21 | Gemini | Testing, QA & peer review |
| Chung | Mục 9: Soạn thảo Use-Case Specifications cho Feature 070 và Feature 100 (`SCRUM-54`) | 2026-10-31 | Gemini | Requirements |
| Chung | Mục 10: Trích xuất & Nhúng Prototype Screenshots cho 10 Feature Use Cases (SCRUM-58) | 2026-11-01 | Gemini | Requirements |
| Chung | Mục 11: QA Cross-Audit Toàn bộ Deliverable PA3 (90 Điểm) & Soạn thảo Section 6 (SCRUM-62) | 2026-11-03 | Gemini | Testing, QA & peer review |
| Chung | Mục 12: Thanh tra 5 File Nhật ký AI Toàn Nhóm & Chốt Báo cáo Tuân thủ Section 4 (SCRUM-63) | 2026-11-05 | Gemini | Docs & project management |
| Chung | Mục 13: Thiết lập rào chắn kiến trúc, chỉ đạo TDD và hiện thực mã nguồn Backend Feature 070 (`S | 2026-11-16 | Gemini | Implementation |
| Chung | Mục 14: Chỉ huy gỡ lỗi CI Integration Test, xử lý xung đột Spring Security filter chain và thẩm | 2026-11-16 | Gemini | Implementation |
| Chung | Mục 15: Thẩm định kiểm thử toàn hệ thống (mvn verify), chuẩn hóa JaCoCo, hoàn tất báo cáo và sả | 2026-11-20 | Gemini | Testing, QA & peer review |
| Chung | Mục 16: Kiểm toán đối chiếu Use-Case Spec v2.1/v2.1.1 (`SCRUM-71`), chuẩn hóa quan hệ UC-100-02 | 2026-11-20 | Gemini | Docs & project management |
| Chung | Mục 17: Thiết lập hồ sơ Spec Kit cho Feature `100-admin-moderation` và bảo toàn bất biến `010 N | 2026-11-28 | Antigravity (model not stated) | Requirements |
| Chung | Mục 18: Hiện thực TDD Full-stack Feature `100-admin-moderation`, gỡ lỗi Docker/CI/ESLint React  | 2026-11-29 | Antigravity (model not stated) | Implementation |
| Chung | Mục 19: Khắc phục lỗi URL ảnh quản trị (`SCRUM-129` / I-01) và xử lý phản hồi review kỹ thuật P | 2026-12-08 | Antigravity (model not stated) | Implementation |
| Chung | Mục 20: Nâng cấp PA5 Master Test Plan, chuẩn hóa mẫu Test Case/Bug và xây dựng Cross-Feature Sm | 2026-12-08 | Antigravity (model not stated) | Testing, QA & peer review |
| Chung | Mục 21: Thiết kế PA5 Manual Test Cases `UC-050-01`, rà soát 24 file test Vitest Feature `050-co | 2026-12-08 | Gemini | Testing, QA & peer review |
| Chung | Mục 22: Đối soát Spec Kit Backend `070-review-cooksnap` và đồng bộ mirror `src/specs/` (`SCRUM- | 2026-12-08 | Gemini | Docs & project management |
| Chung | Mục 23: Sửa lỗi thiếu `@VerifiedEmailRequired` trên các endpoint Review & Report theo quy trình | 2026-12-15 | Gemini | Implementation |
| Chung | Mục 24: Sửa lỗi không trim `comment` và `substitutionTip` trước kiểm tra độ dài & lưu DB (`SCRU | 2026-12-16 | Gemini | Implementation |
| Chung | Mục 25: Ngăn giả mạo `X-Forwarded-For` vượt giới hạn tốc độ đánh giá (`SCRUM-136` / `G-070-01-0 | 2026-12-16 | Gemini | Implementation |
| Chung | Mục 26: Chuẩn hóa phản hồi RFC 7807 `validation-error` kèm `invalidParams` trong `ReviewExcepti | 2026-12-16 | Gemini | Implementation |
| Chung | Mục 27: Sửa lỗi badge `openReports` theo quyền (`SCRUM-138`) và bảng quản trị responsive trên m | 2026-12-19 | Gemini | Implementation |

## Appendix B. Pending entries on open PR branches (not counted above)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

None at the `89d5e8ed` cutoff on 25/12/2026. PRs #215 and #216 were open at that time and changed no file in `docs/ai_log/`. The 15 entries listed here in v0.2 (PRs #182, #184, #189, #190 and #191) are all on `main`; the two numbering collisions were resolved before merging.

**After the snapshot, 25 December (Codex for Lê Quốc Hưng).** [Main at f9ed936c](https://github.com/ThanhDu14/WikiCook/tree/f9ed936c7d8432be5c350d7b4ce7acf8ed57d3de/docs/ai_log) contains 325 entries. [PR #221](https://github.com/ThanhDu14/WikiCook/pull/221) added AI-141 and [PR #220](https://github.com/ThanhDu14/WikiCook/pull/220) added Hiển’s Mục 73 and 74. AI-142 and AI-143 brought the 25 December supplement to **327 entries**, including **157 in PA5**. At that point Hưng had 143 entries (105 in PA5) and Hiển had 74 (25 in PA5).

**27 December reconciliation (Codex for Lê Quốc Hưng).** [Main at 4c3af8c0](https://github.com/ThanhDu14/WikiCook/tree/4c3af8c02af0024c90375aa840f70efdaea76e05/docs/ai_log) contains **332 entries** (162 in PA5). [PR #229](https://github.com/ThanhDu14/WikiCook/pull/229) added Hưng’s AI-144–145 and [PR #235](https://github.com/ThanhDu14/WikiCook/pull/235) added Hiển’s 75–77. The last five rows below are Hưng’s additions in this revision. All 15 additions fall in PA5.

| Scope including this revision | Requirements | Design | Implementation | Testing, QA & peer review | Docs & project management | Total | PA5 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Hưng | 6 | 6 | 40 | 31 | 67 | **150** | **112** |
| Team | 53 | 20 | 98 | 58 | 108 | **337** | **167** |

| Entry added since `89d5e8ed` | Work date | Tool family | Phase |
| --- | --- | --- | --- |
| [Hiển 73 · Registration and verification, #200](../../../ai_log/ai_log_hien.md) | 2026-12-18 to 2026-12-19 | Claude | Implementation |
| [Hiển 74 · Search review and log checks](../../../ai_log/ai_log_hien.md) | 2026-12-25 | Claude | Testing, QA & peer review |
| [Hưng AI-141 · RC regression, release evidence and reviews](../../../ai_log/ai_log_hung.md#ai-141) | 2026-12-25 | OpenAI | Testing, QA & peer review |
| [Hưng AI-142 · Verification email countdown, #185](../../../ai_log/ai_log_hung.md#ai-142) | 2026-12-14 | Gemini | Implementation |
| [Hưng AI-143 · AI log reconciliation](../../../ai_log/ai_log_hung.md#ai-143) | 2026-12-25 | OpenAI | Docs & project management |
| [Hưng AI-144 · JavaScript and CSS compression, #229](../../../ai_log/ai_log_hung.md#ai-144) | 2026-12-25 | OpenAI | Implementation |
| [Hưng AI-145 · Featured image loading, #229](../../../ai_log/ai_log_hung.md#ai-145) | 2026-12-25 | OpenAI | Implementation |
| [Hiển 75 · Automated D1–D10 runs](../../../ai_log/ai_log_hien.md) | 2026-12-25 | Claude | Testing, QA & peer review |
| [Hiển 76 · Reflective Report §5.5](../../../ai_log/ai_log_hien.md) | 2026-12-26 | Claude | Docs & project management |
| [Hiển 77 · AI log follow-up](../../../ai_log/ai_log_hien.md) | 2026-12-27 | Claude | Docs & project management |
| [Hưng AI-146 · D9, regression and LCP baseline](../../../ai_log/ai_log_hung.md#ai-146) | 2026-12-25 | OpenAI | Testing, QA & peer review |
| [Hưng AI-147 · Recipe source and quota checks, #231](../../../ai_log/ai_log_hung.md#ai-147) | 2026-12-27 | OpenAI | Implementation |
| [Hưng AI-148 · Review of #230 and #232–235](../../../ai_log/ai_log_hung.md#ai-148) | 2026-12-27 | OpenAI | Testing, QA & peer review |
| [Hưng AI-149 · Batch size and request pacing, #233](../../../ai_log/ai_log_hung.md#ai-149) | 2026-12-27 | OpenAI | Implementation |
| [Hưng AI-150 · Log and report reconciliation](../../../ai_log/ai_log_hung.md#ai-150) | 2026-12-27 | OpenAI | Docs & project management |

## Appendix C. Sample AI usage notes with evidence
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Two recent notes per member, summarised from the logs. The full prompt and verification are in the entry named in the first column.

| Entry | Tool and access date | Purpose | AI contribution | Student contribution (as recorded) | Evidence |
|---|---|---|---|---|---|
| Hưng, Mục 103 | Google Antigravity CLI, model unconfirmed, 14/12/2026 | Update the PA5 management documents | Checked mirrors, CI and PRs; drafted the updates | Set the scope and confirmed the 11/12 meeting facts | [#184](https://github.com/ThanhDu14/WikiCook/pull/184) |
| Hưng, Mục 123 | Codex, model unconfirmed, 19/12/2026 | Fix the AI planner timeout | Set the 90-second timeout, corrected its first attempt (404) and reran the mock case | Limited the scope to the timeout and to mock AI; no own rerun recorded | [#203](https://github.com/ThanhDu14/WikiCook/pull/203) |
| Hiển, Mục 62 | Claude Code, Sonnet 5.5, 16/12/2026 | Keep allergen marks after a reload | Wrote failing tests, fixed frontend and backend, checked in Chromium | Chose a separate branch; rereading still pending | [#191](https://github.com/ThanhDu14/WikiCook/pull/191) |
| Hiển, Mục 72 | Claude Code, Opus 5.6, 25/12/2026 | Fix the home page dietary filter (B5) | Extracted `SessionGate`, added two tests, captured evidence | Requested the fix and the PR; rereading still pending | [#214](https://github.com/ThanhDu14/WikiCook/pull/214) |
| Dự, Mục 34 | Claude Code, Opus 5.5, 25/11/2026 onwards | Build the P1 part of 090 Nutrition | Test-first implementation of US1–US4 | Split P1 from US5–US7 and kept the spec as Draft | [#143](https://github.com/ThanhDu14/WikiCook/pull/143) |
| Dự, Mục 45 | Claude Code 2.1.346, Opus 5.5, 13/12/2026 | Finish 090, trial PA5 packaging, reconcile 030/031 | Code, packaging script, reconciliation record | Did not let the AI fill in kcal reference values | [#143](https://github.com/ThanhDu14/WikiCook/pull/143), [#144](https://github.com/ThanhDu14/WikiCook/pull/144) |
| Duy, Mục 37 | Claude Code 2.1.341, Opus 5.5, 16/12/2026 | Run the PO tasks with seven agents | Reviews, pre-RC smoke, document updates | Decided seven PO questions, corrected module owners, kept the personal reflection out of the AI's scope | [#192](https://github.com/ThanhDu14/WikiCook/pull/192), [#193](https://github.com/ThanhDu14/WikiCook/pull/193), [#194](https://github.com/ThanhDu14/WikiCook/pull/194) |
| Duy, Mục 38 | Claude Code 2.1.351, Opus 5.5, 22/12/2026 | Check the PO scope for the RC | Compared F-01–F-10 with D1–D10 and drafted the rehearsal plan | Did not sign off; set the rehearsal dates | [#207](https://github.com/ThanhDu14/WikiCook/pull/207) |
| Chung, Mục 25 | Google Antigravity (Gemini), 16/12/2026 | Stop the review rate-limit bypass | Root cause, regression tests, fix | Approved the design first and ran the 17 unit tests | [#190](https://github.com/ThanhDu14/WikiCook/pull/190) |
| Chung, Mục 27 | Google Antigravity (Gemini), 19–20/12/2026 | Fix the admin report badge and narrow tables | Backend, CSS and test changes | Required a failing test commit first and ran the backend and frontend tests | [#205](https://github.com/ThanhDu14/WikiCook/pull/205) |
