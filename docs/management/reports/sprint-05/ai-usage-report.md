# SCRUM-113 — Final AI Usage Report (PA1–PA5)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Date:** 16/12/2026 (UTC+7). **Baseline:** `main @ 9153e21ac7fb323988981a3227ba8ae690c7e20c` (merge of PR #183, 16/12/2026 16:56). **Status:** historical count for review. Recount at the release commit before packaging.

> **Snapshot of `main @ 9153e21`.** At the cutoff, five open PRs (#182, #184, #189, #190 and #191) contained 15 additional entries. Appendix B lists them separately. For the release, recount the merged logs by member and reclassify the tools in §4. The pending column in §3 counts entries, and one entry can name several tool families.

## Document Responsibility and Revision History
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Date | Version | Scope | Issue |
|---|---|---|---|
| 08/12/2026 | 0.1 | First compilation from the five AI logs on `main @ d580fbb`, with pending entries on open PRs listed separately. Companion compliance check: [ai-log-check.md](ai-log-check.md). | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |
| 16/12/2026 | 0.2 | Final recount on `main @ 9153e21` (184 → 264 entries). Hưng's log renumbered to Mục 1–100 by PR #155, so his rows are re-listed. Added §6.2 (what the AI executed vs what the member checked), §8 (five-member log check with per-member gaps and the status of every v0.1 finding) and the open-PR note above. Appendix A regenerated; Appendix B now lists the entries on PRs #182, #184, #189, #190 and #191. | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |
| 19/12/2026 | 0.2.1 | Codex, at Lê Quốc Hưng’s request, clarified the counting cutoff and how to recount pending entries at release. All historical totals remain unchanged. | [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) |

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

The logs were read only; none was modified. Gaps are reported as findings for each owner to fix (§8). Entries that exist only on open PR branches are *pending* (Appendix B) and are not in the totals.

## 2. Counting method
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

1. **Entry:** one `## Mục N` heading outside fenced code blocks equals one logged AI use. Since PR #155, every entry in all five logs has a `Mục` number (Hưng's former unnumbered `PA5 session` headings are now Mục 45–73). Non-entry headings (Hưng's sections A–D, Dự's "Ghi chú đối chiếu AI log") are not counted.
2. **Model family:** taken from the entry's tool field only (`Công cụ AI…`, Hưng's field `1. Công cụ…`), not from the body, so a model that is only discussed is not counted.
   - *Claude*: Claude, Opus, Sonnet or Haiku (including Claude Code running inside Google Antigravity).
   - *Gemini*: Gemini, Flash, Argon, Hydrogen, Neon, `agy`, or Google Antigravity used as the assistant.
   - *OpenAI*: Codex, GPT or OpenCode.
   - *Antigravity (model not stated)*: the tool field names Google Antigravity but no model (Chung Mục 17–20, Hưng Mục 100).
   - An entry naming two families is counted under both. Dự Mục 21 mentions `gemini-embedding-001` only as the API the application calls, so it is not counted as Gemini.
3. **SDLC phase:** v0.1 phases are kept for every entry whose title is unchanged. New entries get a phase from the same keyword rules as v0.1 (docs/management → review fix-ups → testing/QA/peer review → design → implementation → requirements → docs). 22 new titles were reassigned by hand where a keyword misled the rule (for example "đồng bộ" in Hưng Mục 93 is code, not docs). Appendix A lists every entry with its phase. Phase counts are approximate by nature; entry counts are exact.
4. **PA5 period:** entries whose first access date is on or after 30/11/2026 (the scheduled planning date). The [Sprint 5 meeting record](sprint-05-report.md) gives 01/12/2026 as the actual meeting date. This report retains the scheduled date as its counting cutoff. Late entries keep their original session date, so Dự's late Mục 35–39 (24–26/11) count as PA4.
5. **Required fields:** checked against the seven items of `AI Usage Guidelines.pdf` §5 as quoted in the log headers. "Present" means the entry has a field or section for it; §8 notes where the field exists but says the information is not available.

## 3. Entries per member and phase (on `main @ 9153e21`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | Requirements | Design | Implementation | Testing, QA & peer review | Docs & project management | **Total** | PA5 period | Date range | v0.1 total | Pending (open PRs) |
|---|---:|---:|---:|---:|---:|---:|---:|---|---:|---:|
| Hưng | 6 | 6 | 27 | 15 | 46 | **100** | 62 | 15/10 – 14/12 | 55 | 5 |
| Hiển | 19 | 4 | 13 | 9 | 15 | **60** | 11 | 12/10 – 15/12 | 50 | 7 |
| Dự | 9 | 6 | 17 | 4 | 9 | **45** | 6 | 02/10 – 13/12 | 33 | 0 |
| Duy | 11 | 4 | 14 | 2 | 5 | **36** | 10 | 08/10 – 13/12 | 28 | 0 |
| Chung | 7 | 0 | 5 | 6 | 5 | **23** | 5 | 19/10 – 16/12 | 18 | 3 |
| **Team** | **52** | **20** | **76** | **36** | **80** | **264** | **94** | 02/10 – 16/12 | 184 | **15** |

What changed since v0.1 and what the distribution shows:

- **+80 entries on `main`.** Hưng +45 (the 17 pending entries of v0.1 merged, plus Mục 74–100), Dự +12 (Mục 34 and ten late entries Mục 35–44, then Mục 45), Hiển +10 (Mục 51–58, 60, 61), Duy +8 (Mục 29–36), Chung +5 (Mục 19–23).
- **PA5 coverage is no longer one-sided.** v0.1 had 20 PA5 entries, 17 of them Hưng's. Every member now has PA5 entries on `main` (94 in total), although Hưng's 62 are still two thirds of them.
- **Implementation and docs/management lead.** Implementation (76) grew with the PA5 slices (060 wizard, 080, 090, 010/011 gaps). Docs & management (80) is driven by Hưng's PM role: sprint reports, standups, reconciliation, and many short sync/handoff sessions on the SCRUM-112/114/115 branches.
- **Testing doubled (18 → 36).** PA5 added test plans, manual test-case suites and executions (SCRUM-102–107), plus PR reviews.

### 3.1. PA5 tasks covered by each member's log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | PA5 Jira tasks owned (Sprint 05 report §1, §3.4) | With an entry on `main` | No entry on `main` | PA5 PRs cited in the entries |
|---|---|---|---|---|
| Hưng | SCRUM-91, 92, 94, 103, 114, 115, 127 | all 7 | — | #124–#130, #132, #133, #135, #136, #140–#142, #146–#148, #164, #168, #177, #181 |
| Duy | SCRUM-93, 96, 104, 109, 111, 113, 125 | all 7 | — | #124, #125, #129–#132, #139, #148–#152, #154, #176, #179 |
| Hiển | SCRUM-99, 100, 105, 110, 112, 124 | 99, 100, 110, 124 | **105, 112** (pending on #182) | #131, #134–#136, #184, #186, #187 |
| Dự | SCRUM-97, 98, 101, 107, 117, 126 | all 6 | — | #119, #127, #143–#145 |
| Chung | SCRUM-95, 102, 106, 108, 116, 128 | 95, 102, 106, 128 (also 129, 130) | **108, 116** | #118, #119, #123, #150, #158–#160 |

A task without an entry is not proof of a missing log: the owner may not have used AI for it, or the task may not be finished. The owner should state which (§8).

## 4. Tools and models
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 4.1. Entries per model family
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | Claude | Gemini / Antigravity | OpenAI | Antigravity, model not stated | Model or model version not named |
|---|---:|---:|---:|---:|---:|
| Hưng | 11 | 28 | 63 | 1 | 28 |
| Hiển | 60 | 0 | 0 | 0 | 0 |
| Dự | 45 | 0 | 0 | 0 | 0 |
| Duy | 35 | 5 | 0 | 0 | 0 |
| Chung | 2 | 17 | 0 | 4 | 7 |
| **Team** | **153** | **50** | **63** | **5** | **35** |

Rows can add up to more than the member's entry count, because an entry naming two families is counted under both (Duy 18, 19, 22, 25; Hưng 25, 39, 77). "Model or version not named": Hưng 19–23 and 25 (Gemini/GPT without a version), Hưng 79–100 (Codex or Antigravity, model "chưa được Hưng xác nhận"); Chung 17–20 (no model) and 21–23 ("Gemini" without a version).

### 4.2. Tools as recorded in each log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Member | Tools, versions and platforms recorded |
|---|---|
| Hưng | Google Antigravity with Gemini 3.8 Flash for specs 040/050, Spec Kit plan/tasks/analyze, sprint reports and backend 040 (Mục 1–24, 27). OpenCode with GPT-6.1-sol (Mục 14) and OpenCode/Antigravity (Mục 25). Claude Code CLI on Linux with Claude Sonnet 5.5, Opus 5.5 and Haiku 5.5 (Mục 26, 28–37). Google Antigravity CLI with Gemini 4 (Mục 38). OpenAI Codex desktop on Linux with Codex 6.1 Sol (High), confirmed by Hưng on 08/12, for Mục 39–78; Mục 77 also used Antigravity with Gemini 4 Hydrogen. Codex desktop with model unconfirmed for Mục 79–99 (09–13/12). Google Antigravity CLI, model unconfirmed, for Mục 100 (14/12). Supporting tools: Git/GitHub CLI, Atlassian MCP, Docker, Playwright/Chromium, Vitest. |
| Hiển | Claude via claude.ai with Opus 5.5 (Mục 1). Claude Code inside Google Antigravity with Opus 5.5 or Sonnet 5.5 (Mục 2–10). Claude Code 2.1.296 VS Code extension on Windows 11, mostly Sonnet 5.5 with some Opus 5.5 turns (Mục 11–61). |
| Dự | Claude Code 2.1.287–2.1.346 with Claude Opus 5.5 in an Ubuntu Linux terminal for every entry. Also Atlassian MCP, `gh`, the Claude in Chrome extension (Mục 31–33, 41) and AWS CLI (Mục 31). |
| Duy | Claude Code 2.1.294–2.1.337 with Claude Opus 5.5 in VS Code on Windows 11, with Claude Code subagents (Claude Sonnet in Mục 28, general-purpose in Mục 29–35). Google Antigravity with Gemini Flash (Mục 18–19), Gemini 4 Argon (Mục 22), Gemini 4 Hydrogen via `agy` 1.5.11 (Mục 25) and Gemini 4 Neon (Mục 36). |
| Chung | Google Antigravity throughout: Gemini 3.8 Flash / Flash High (Mục 1–12), Claude Opus 4.6 Thinking for the 070/100 specs (Mục 3, 5), Gemini 2.5 Pro/Flash (Mục 13–16), no model named (Mục 17–20), "Gemini" without a version (Mục 21–23). Supporting tools: Docker Maven, Testcontainers, IntelliJ IDEA, PowerShell, Vitest/ESLint/Vite. |

## 5. Purposes by SDLC phase
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| Phase | What AI was used for (examples from the logs) |
|---|---|
| Requirements | First-draft feature specs with `/speckit-specify` and `/speckit-clarify` (Duy 1–5, Hưng 3–6, Hiển 3–7, Dự 2–7, Chung 3–6). Vision sections (Duy 6–9, Hiển 9), the constitution (Dự 1), use-case specifications (Duy 11, Hưng 18, Hiển 11–22, Dự 19, Chung 9). PA5: final Vision, Proposal and Use-Case Model/Specification (Duy 31, SCRUM-109). |
| Design | Spec Kit plan/tasks/analyze (Hưng 11–16, Dự 10–12, Hiển 31). Database schema (Duy 3, Dự 9). Use-case and user-flow Mermaid diagrams (Duy 9–10). C4 and deployment diagrams (Hiển 36, 48, Dự 28–29). PA5: final architecture, C4, deployment and schema (Hiển 58, SCRUM-110). |
| Implementation | Test-first backend and frontend slices: 040 (Hưng 19), 010/011 (Hiển 35, 41, 46), 030/031 (Dự 14–26), 020/060 (Duy 18–22, 27), 070/100 (Chung 13, 18). PA5: 060 wizard and Recipe Detail (Hưng 40–41, 82, 85, 90–98, SCRUM-94), 080 (Hiển 51), 010/011 gaps (Hiển 50, 61), 090 (Dự 34, 45), Cooking Mode on the 060 API (Duy 34), security fixes (Chung 19, 23). Review fix-ups, merges and conflict resolution. |
| Testing, QA & peer review | Manual test cases and execution: UC-031-01 (Hưng 39, 73, 80, 88), UC-010-01 (Duy 27, 30), UC-050-01 (Chung 21), UC-070-01 (Dự 40). PA5 test plan and smoke checklist (Chung 20, Hưng 89). Admin smoke (Duy 29). CI debugging (Chung 14, Hiển 44, Dự 18). PR review drafts (Hiển 28–29, 32, 37, 47, 52; Hưng 74, 76, 99). |
| Docs & project management | Project Plan (Hiển 8, 24–25; Hưng 1–2, 81). Sprint reports and standups (Hưng 7–10, 17, 24–25, 27–38, 45–72, 94). Spec Kit reconciliation (Hưng 45–46, 86; Duy 28, 35; Hiển 60; Dự 45; Chung 22). Demo script (Duy 32), AI usage report (Duy 33), PA4/PA5 packaging (Dự 36, 39, 45). AI-log normalisation (Hưng 77–78). |

## 6. Verification practices recorded in the logs
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

### 6.1. Recurring practices
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

All five logs keep AI output apart from what the student decided. Their own labels are "Nội dung do AI tạo" / "Tóm tắt phản hồi của AI" for the AI part and "Phần sinh viên tự quyết định và chỉnh sửa", "Phần đã sử dụng / chỉnh sửa / bỏ", "Sự can thiệp chuyên môn & Kiểm chứng" or Hưng's field 6 for the student part. The practices that recur:

- **Running the real build and test suites before accepting code:** `mvn verify` with JaCoCo, Vitest/ESLint/`vite build`, Playwright/Chromium, Docker Compose smoke runs (Duy 27, 34; Hiển 50, 61; Dự 45; Chung 23; Hưng 90–96).
- **Checking AI claims against sources:** specs and tasks against merged code (Spec Kit reconciliation SCRUM-92/124–128), use cases against prototype screens (Hiển 17, 20–22), test names against files (Duy 28), annotation names against source (Chung 22).
- **Recording AI mistakes explicitly:** Hiển 20 and 22 ("sửa lỗi của AI"), Hưng 29 (standup minutes written before the meeting), Duy 19 (wrong header in AI code).
- **Human approval gates:** agents stopped for approval between phases (Hiển 50, Chung 23 "dừng duyệt sau từng commit"), drafts reread before posting (Duy 27, 33), no posting to GitHub or Jira by the agent without approval.
- **Mirror and link checks:** `diff -r` / `git diff --no-index` between `specs/` and `src/specs/` (Duy 28, 36; Hiển 55, 60; Chung 22).

### 6.2. What the AI executed vs what the member checked
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

The Guidelines ask for the student's own verification. A test result in an entry can come from the member or from the agent running the command. The table separates the two, as the logs state it.

| Member | AI performed (as recorded) | Member's own check (as recorded) |
|---|---|---|
| Hưng (field 6 of every entry, confirmed by Hưng 08–14/12) | In **70 of 100** entries the log records no edit or check by Hưng himself: the AI produced the content and, where there were checks, ran them; Hưng gave the request, read the output and approved. This includes 47 of the 62 PA5 entries (for example Mục 50–68, 79–93, 95–100, where Codex or Antigravity ran every test). | **3** entries record that Hưng re-ran checks himself: Mục 42 and 43 (Vitest, lint, build, Playwright for PR #128/#132) and Mục 76 (`admin_moderation_smoke.py` for PR #132, no log kept). **27** entries record that he read, compared or edited without running anything: Mục 7–16, 25, 27–29, 31 (meeting facts, Jira, spec comparison) and PA5 Mục 39–41, 44–49, 69, 77, 94 (reading test cases, visual check of the wizard, giving real standup facts). |
| Duy (PA5 Mục 27–36) | Stated as AI-run: Mục 28 ("Claude tự kiểm lại"), 30 (24 test cases run by a Playwright script, "không phải người bấm tay"), 31 and 33 (subagent cross-checks). | Stated as Duy's own: Mục 27 (read every subagent review draft before posting) and 33 (approved the draft). Mục 29 and 32 rely on Hưng's review/confirmation. Mục 34–36 list results without saying who ran them. |
| Hiển (PA5 Mục 50–58, 60, 61) | Stated as AI-run: commands in transcript `477f7d31` (Mục 50), "AI nói rõ chưa chạy test" (Mục 56), push and PR by the AI (Mục 60, 61). | Mục 50: Hiển ran the real-Google checks by hand (Q30–Q34, Q43). Mục 51, 57, 58, 60, 61 say "**Hiển cần đọc lại**" (Hiển still has to reread), so his own check is declared as pending. Mục 52–55 list `gh`/script results without an actor. |
| Dự (PA5 Mục 40–45) | Late entries rebuilt from the Claude Code session history: results "theo lịch sử phiên" (Mục 40, 41), CI state after an AI push (Mục 42), "chỉ kiểm tra là code biên dịch được; AI đã nói rõ" (Mục 44). | Mục 43 and 45 list local test results without an actor. Dự's own decisions are recorded (sending messages to the team himself, not letting the AI fill kcal values in Mục 45), not his own test runs. |
| Chung (PA5 Mục 19–23) | Antigravity wrote code, tests and documents. | All five entries have a "Quyết định của sinh viên" table. Mục 23 records that Chung ran the target suites himself in PowerShell and IntelliJ IDEA (4/4, then 40/40), after banning the AI from running Maven in its sandbox (also Mục 18). |

Take-away: Hưng's log is the only one that states, entry by entry, who ran each check. The other four separate AI output from student decisions, but their "Cách kiểm chứng" sections often list command results without saying whether the member or the agent ran them. Read literally, most PA5 test evidence in the logs was produced by the AI and accepted by the member after reading it.

## 7. Risks, limitations and lessons
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Risks found in the logs**

- **Self-verification is thin for PA5 test evidence.** Most PA5 test results were produced by the agent (§6.2). Hưng states this openly; in the other logs the actor is often not stated. A reviewer could read an AI-run result as the member's own check.
- **Missing chat-history references.** Guideline item 7 asks for a screenshot or chat-history reference. Hưng's field 7 says no screenshot or chat is attached for all 100 entries, and no entry gives a conversation title or ID in that field. Duy asked in the PR #155 discussion for a *reference* (tool + session title/ID + date, "available on request") instead of an attachment; this is still open. Chung's 23 entries and 40 of Hiển's 60 also have no session reference.
- **Hours and models.** 114 entries have no confirmed access hour (Hưng 95, see §8; Chung 12; Hiển 6; Duy 1). 35 entries do not name the model or its version (§4.1).
- **Numbering collisions on open PRs.** #182 and #191 both add Hiển's Mục 62; #184 and #189 both add Hưng's Mục 101. Whichever merges second must renumber.
- **Late entries.** Dự's Mục 35–44 (24/11–11/12) were written on 13/12 from the session history, and some say no test result was recorded (Mục 35, 37, 44). They are honest, but they show the session was not logged when it happened.

**Limitations of this report**

- It counts what was logged. It cannot detect AI use that was never logged.
- Phase assignment is keyword based with manual corrections; mixed sessions count under one phase only.
- The AI-vs-member split in §6.2 reads the wording of each log. It cannot confirm that a member really ran or read something.
- Counts reflect `main @ 9153e21` on 16/12/2026. The 15 pending entries (Appendix B) and any later entries will change them.

**Lessons**

1. **Log the session when it happens.** Hiển 38, 49, 57 and Dự 35–44 were written afterwards and had to rebuild hours and prompts.
2. **State who ran each check.** Hưng's field 6 ("Codex ran it; Hưng read it; not re-run by Hưng") is the clearest model and costs one sentence per entry.
3. **Gate agents with human checkpoints.** Analysis → stop for approval → implementation (Hiển 50, Chung 23, Duy 27) leaves clear human decisions in the log.
4. **Keep the AI away from claims about people.** Meeting facts, approvals and test results stayed unconfirmed until a member provided them (Hưng 47, 94; Duy 32, 36).

## 8. Five-member AI log check (status at `main @ 9153e21`)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

This section refreshes the v0.1 check in [ai-log-check.md](ai-log-check.md). The criteria (C1–C11) are unchanged. Findings are for each owner to fix in their own log; this report changes no log.

### 8.1. Required fields per member
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Counts are entries that have the field or section. "Prompt / AI output / Decision / Verification" are the four content fields; the last three columns are the metadata fields that most often fail.

| Member | Entries (numbering, index) | Prompt | AI output | Student decision | Verification | Model named | Access hour | Chat/session reference |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Hưng | 100 (Mục 1–100, no gaps; index A and B have 100 rows) | 100 | 100 | 100 | 100 | 72 | 5 confirmed | 0 in field 7 |
| Duy | 36 (Mục 1–36; index 36 rows) | 36 | 36 | 36 | 36 | 36 | 35 | 35 |
| Hiển | 60 (Mục 1–61, **59 missing**; index stops at 58) | 60 | 60 | 54 | 60 | 60 | 54 | 20 |
| Dự | 45 (Mục 1–45; index stops at 33) | 45 | 45 | 45 | 45 | 45 | 45 | 45 |
| Chung | 23 (Mục 1–23; index 23 rows) | 20 | 15 separate | 15 separate | 20 | 16 | 11 | 0 |

### 8.2. Gaps per member (findings, not fixes)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Hưng** (`ai_log_hung.md`)
- **Field 7 (chat history):** every entry says no screenshot or chat history is attached and uses the log itself as the declaration. No entry gives a conversation reference in field 7. Nine entries (Mục 11–13, 15–18, 24, 25) do contain an Antigravity session ID, but only in the preserved original record, not in field 7. Several fields say the conversation still exists ("còn hội thoại, chưa xuất", e.g. Mục 39–43). The request from the PR #155 discussion (add a reference such as tool + session title/ID + date, "available on request", or state "not available") is still open.
- **Hours:** field 2 has a confirmed hour only in Mục 39, 40, 45, 77 (Antigravity part) and 100. Mục 1–38 keep the historical hours in the original record but field 2 marks them unconfirmed; 54 entries have no hour at all.
- **Model:** Mục 79–99 (Codex) and 100 (Antigravity) say the model and app version are not confirmed; Mục 19–23 and 25 give no model version.
- **Self-verification:** 70 of 100 entries record no own check by Hưng (§6.2). This is declared honestly, but it is the largest AI-only share in the team.
- **Prompts:** Mục 1–38 keep the original prompt or summary and say it has not been checked against a chat export.
- Pending: Mục 101–104 on #184 and another Mục 101 on #189 (number collision).

**Duy** (`ai_log_duy.md`)
- Mục 26: no session start hour and no session ID.
- Mục 21–28: Claude Code version not given (Mục 1–20 and 29–35 give `2.1.x`).
- PA5 Mục 34–36: verification lists results without saying who ran them (§6.2).
- This refresh session (16/12, SCRUM-113 v0.2) is not yet logged; it will be added after Duy approves the entry.

**Hiển** (`ai_log_hien.md`)
- **Numbering and index:** Mục 59 is missing on `main` (it exists on #182); the index table stops at 58 (no rows for 60, 61); the header still says SCRUM-110 is "Mục 51" while the entry is Mục 58. #182 and #191 both add a Mục 62.
- **Student decision:** Mục 52–57 have prompt, AI response and verification, but no "Phần đã sử dụng / chỉnh sửa / bỏ" section.
- **Own review pending:** Mục 50, 51, 57, 58, 60, 61 say "Hiển cần đọc lại"; the log does not yet record that he did.
- **Chat reference:** no transcript or session ID in Mục 1–23, 28–38 and 52–57 (40 entries).
- **Hours:** none in Mục 9, 10, 51, 57, 58, 60.
- **PA5 coverage:** no entry on `main` for SCRUM-105 or SCRUM-112 (both pending on #182). The v0.1 evidence path `docs/assets/jira/ai_prompts/` (Mục 1) still does not exist.

**Dự** (`ai_log_thanhdu.md`)
- **Index:** the index table stops at Mục 33; Mục 34–45 have no row.
- **Late entries:** Mục 35–44 were added on 13/12 from the session history and are marked "ghi muộn". Mục 35 and 37 record no test result; Mục 44 records that no test was run; Mục 42 and 43 end with CI still running.
- **Verification actor:** Mục 43 and 45 do not say who ran the tests (§6.2).
- All other fields are present in all 45 entries.

**Chung** (`ai_log_chung.md`)
- **Chat reference:** none of the 23 entries gives a session ID or chat-history reference.
- **Model:** Mục 17–20 name no model; Mục 21–23 say only "Gemini" with no version.
- **Hours:** Mục 1–9 and 21–23 give dates only.
- **Prompt and separation:** Mục 2, 4 and 6 have no prompt text; Mục 1–8 merge AI output and the student's part in one section (or have neither), so the two cannot be told apart.
- **PA5 coverage:** no entry for SCRUM-108 (bug bash and test summary) or SCRUM-116 (final QA audit). State "no AI used" or add entries when done.
- Pending: Mục 24–26 on #190 (SCRUM-135–137).

### 8.3. Status of the v0.1 findings
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| v0.1 finding | Status at `9153e21` |
|---|---|
| D1 Duy index stops at 26 | Fixed (index has 36 rows). |
| D2 Duy PA5 entries missing | Fixed (Mục 29–36: SCRUM-96, 104, 109, 111, 113, 125). |
| D3 Duy Claude Code version (Mục 27, 28) | Open, and also Mục 21–26. |
| D4 Duy Mục 26 no hour | Open. |
| H1 Hưng duplicate Mục 39 | Fixed by PR #155 (renumbered 1–100). |
| H2 Hưng unnumbered sessions, index | Fixed (all numbered, index 100 rows). |
| H3 Hưng Codex model | Fixed for Mục 39–78 (Codex 6.1 Sol High); open for 79–100. |
| H4 Hưng hours | Open (5 confirmed). |
| H5 Hưng prompts | Partly fixed (Mục 79–100 quote the prompt); Mục 1–38 unchecked against chat. |
| H6 Hưng chat references | Open; see the PR #155 request above. |
| H7 Hưng incomplete PA5 sessions | Fixed (every entry has the seven fields). |
| H8 Hưng SCRUM-91 | Fixed (logged). |
| I1 Hiển Mục 51–57 only on #134 | Fixed (#134 merged). |
| I2 Hiển PA5 coverage | Partly fixed (110, 124 logged); 105, 112 pending on #182. |
| I3 Hiển `ai_prompts/` path | Open. |
| I4 Hiển hours | Open, now Mục 9, 10, 51, 57, 58, 60. |
| I5 Hiển transcript IDs | Open (40 entries). |
| T1 Dự PA5 coverage | Fixed (Mục 35–45). |
| T2 Dự index | Open and larger (no rows 34–45). |
| C-1 Chung PA5 coverage | Partly fixed (Mục 19–23); 108, 116 open. |
| C-2 Chung hours | Open (Mục 1–9, 21–23). |
| C-3 Chung prompts | Open (Mục 2, 4, 6). |
| C-4 Chung chat references | Open (all entries). |
| C-5 Chung model | Open and larger (Mục 17–23). |
| I6, T3–T5, C-6, C-7 (SHAs, Jira keys) | Not rechecked in v0.2. |

## 9. Policy compliance statement
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

As of `main @ 9153e21` (16/12/2026):

- All five members keep a personal AI log in `docs/ai_log/` and declare AI use there: 264 entries, 94 of them in PA5. Every entry names the tool and purpose and describes the AI's contribution; every member has PA5 entries.
- **The team is partially compliant** with the seven fields of `AI Usage Guidelines.pdf` §5. Dự's log has every field in every entry. Duy's misses one hour and one session reference. Hiển's misses session references in 40 entries and the decision section in 6. Hưng's and Chung's logs have systematic gaps in hours, model/version and chat-history references (§8.2).
- Self-verification is declared, but in many PA5 entries the checks were run by the AI and only read by the member (§6.2).
- Compliance cannot be stated as full until the open items in §8 are fixed. The 15 pending entries on #182, #184, #189, #190 and #191 are not counted; if they merge before the package freeze ([SCRUM-116](https://wikicook.atlassian.net/browse/SCRUM-116), [SCRUM-117](https://wikicook.atlassian.net/browse/SCRUM-117)), the totals become 279 entries (Hưng 105, Hiển 67, Chung 26).
- This report was compiled with AI assistance: Claude Code (Claude Opus 5.5) parsed the logs, ran the counting scripts and drafted the text. The figures were checked against the log files and git metadata. The session will be recorded in `ai_log_duy.md` after Duy approves the entry.

## Appendix A. Entry classification (on `main @ 9153e21`)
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
| Hiển | Mục 60: Task SCRUM-124 – đối chiếu Spec Kit 010 và 011 với code đã merge | 2026-12-15 | Claude | Docs & project management |
| Hiển | Mục 61: Task SCRUM-124 – giữ lại Cooksnap khi xóa tài khoản (011 T098a, T098b) | 2026-12-15 | Claude | Implementation |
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

## Appendix B. Pending entries on open PR branches (not counted above)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Trần Nguyễn Công Chung (itzchugnn, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Read with `git diff origin/main...pull/<n>/head -- docs/ai_log` on 16/12/2026. Numbers are as written on each branch; two pairs collide (marked ⚠).

| Member | PR | Entry |
|---|---|---|
| Hưng | #184 (SCRUM-115/92) | Mục 101 ⚠ — Cập nhật tài liệu quản lý cuối PA5 và đối soát Spec Kit trên `main @ 4ff7481` |
| Hưng | #184 | Mục 102 — Ảnh Jira và đối soát sau PR #160 (14/12/2026) |
| Hưng | #184 | Mục 103 — Kiểm tra lại Cooksnap và cập nhật §3.9–3.10 (15/12/2026) |
| Hưng | #184 | Mục 104 — Xác nhận SCRUM-125 và đồng bộ #184 (16/12/2026) |
| Hưng | #189 (Dự's PR, SCRUM-97) | Mục 101 ⚠ — PR #189: phân trang 21 công thức và cân bố cục lưới (16/12/2026) |
| Hiển | #182 (SCRUM-112) | Mục 59 — Task SCRUM-112: soạn prompt, thu đóng góp cá nhân và viết Reflective Report PA5 |
| Hiển | #182 | Mục 62 ⚠ — SCRUM-100: sửa finding còn lại của review PR #135 và #136 |
| Hiển | #182 | Mục 63 — Task SCRUM-105: chạy test Search UC-020-01 và soạn ca verify 090 |
| Hiển | #182 | Mục 64 — Issue 8 của PR #151: giữ Cooksnap và ẩn danh tác giả trong spec 011 |
| Hiển | #182 | Mục 65 — Giải quyết conflict PR #162 (SCRUM-110) |
| Hiển | #182 | Mục 66 — Giải conflict PR #182, bổ sung AI log và xác nhận SCRUM-125 trên PR #184 |
| Hiển | #191 (SCRUM-108) | Mục 62 ⚠ — Task SCRUM-108: mất đánh dấu dị ứng cá nhân sau khi tải lại trang (090, FR-018) |
| Chung | #190 (SCRUM-135–137) | Mục 24 — Sửa lỗi không trim `comment` và `substitutionTip` trước kiểm tra độ dài (`SCRUM-135`) |
| Chung | #190 | Mục 25 — Ngăn giả mạo `X-Forwarded-For` vượt giới hạn tốc độ đánh giá (`SCRUM-136`) |
| Chung | #190 | Mục 26 — Chuẩn hóa phản hồi RFC 7807 `validation-error` kèm `invalidParams` (`SCRUM-137`) |
