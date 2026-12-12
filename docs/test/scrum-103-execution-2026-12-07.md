# SCRUM-103 — early execution, 07/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex browser/API assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), execution evidence pending | Edited by: Lê Quốc Hưng (LqHung06)*

**Editorial note — 11/12/2026:** Section attribution was added to this historical
ledger; all execution prose, tables, dates, results and artifact links below remain
unchanged from the [pre-correction snapshot](https://github.com/ThanhDu14/WikiCook/blob/b21acc7ebf95fc5b9b5756961facca32a575b2fe/docs/test/scrum-103-execution-2026-12-07.md).
Pending statements describe the 07/12 snapshot. Dự approved `b21acc7` on 11/12;
the present attribution/helper/report correction awaits his re-review.

**11 Pass, 3 Blocked, no confirmed application Fail.** These are early executions of the reviewed manual scenarios using Chromium automation and real frontend/API/database. They are not a human-only manual session, live AI accuracy evaluation, production frontend privacy check or final RC sign-off. Dự approved the case suite in [PR #127](https://github.com/ThanhDu14/WikiCook/pull/127) on 06/12 before these runs; it merged on 07/12.

## Build and controlled setup
*Performed by: Lê Quốc Hưng (LqHung06), with Codex browser/API assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

- Backend and frontend application source: main `209e376ba1ca951f9878c3f6ff36f99a9e1bec01`, including #123/#127/#128/#145. No application code was changed for these executions. See [environment manifest](evidence/scrum-103-2026-12-07/environment.json) for the built backend image digest.
- Desktop Chromium, Vietnamese locale, `Asia/Ho_Chi_Minh`, 1440 × 1000; Vite serves the matching frontend. API 18080, Vite 15175, Mailpit 18025 and stub 19090 bind to loopback. Separate Compose project `wikicook-s103-07` has private PostgreSQL/pgvector and media volumes.
- Applied the reviewed [base](evidence/scrum-103-2026-12-07/fixture-base.txt) and [small](evidence/scrum-103-2026-12-07/fixture-small.txt) catalogue variants on different fresh volumes, with verified synthetic Members. The selected future week is 14/12/2026. A third fresh base instance isolates the final mixed-output and publication checks.
- The HTTP adapter is selected by `WIKICOOK_AI_MODE=live`, but its base URL is **only the local stub** `http://stub:9000/v1beta`; the credential is a dummy. All provider text and 768-dimensional vectors are deterministic test data. No external provider calls or quotas were used. This does not establish live retrieval quality or privacy compliance.
- See [repeatable helpers](../../tools/testing/README-scrum103.md). The browser helper and corrected stub were exercised. After retaining the case evidence, the packaged stack helper was also reproduced from fresh volumes: `up` reached healthy, `setup base` registered/verified a synthetic account and applied the guarded SQL, then `down` removed its containers/volumes. This confirms the packaged environment setup, not another execution of the 14 cases.

## Case outcomes
*Performed by: Lê Quốc Hưng (LqHung06), with Codex browser/API assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

The [execution rows](test-cases.md#44-execution-log) carry the required date/build/mode/result/evidence fields. The cases and expected results in §4.2 remain unchanged. Here, “stub AI” means the local provider stub through the real HTTP adapter, never a real AI provider.

| Case suffix | Result and observed behavior | Final evidence |
| --- | --- | --- |
| 01 | Pass. Profile defaults show vegetarian, allergy/exclusion/cuisine, 4 servings and 45 minutes; 20 empty slots exclude the existing Monday lunch. | [attempt 01](evidence/scrum-103-2026-12-07/attempt-01.json), [dialog](evidence/scrum-103-2026-12-07/case-01-dialog.png) |
| 02 | Blocked. Hưng will provide the approved real provider configuration/quota later. A stub result cannot satisfy live AI constraint accuracy. | User confirmation on 07/12; no live run |
| 03 | Pass. No day or no meal disables generation; the servings stepper prevents 0/21, and 9 minutes shows an error/disables submission. Zero generation requests. | [attempt 01](evidence/scrum-103-2026-12-07/attempt-01.json) |
| 04 | Blocked. 07/12 is Monday; the case needs a date after Monday with one elapsed and one future meal cutoff. No controlled-clock build is available. | Date precondition unavailable; rerun on a suitable date or controlled clock |
| 05 | Pass. Small fixture: three slots/two candidates returns 422 NOT_ENOUGH_RECIPES, no LLM call or hourly charge. Nới điều kiện retains selections; reducing to two yields two distinct picks. | [attempt 07](evidence/scrum-103-2026-12-07/attempt-07.json), [422 notice](evidence/scrum-103-2026-12-07/case-05-not-enough.png) |
| 06 | Pass. Stub HTTP 503 yields a safe AUTO/AUTO_NO_AI backup; hourly allowance stays 5. | [attempt 01](evidence/scrum-103-2026-12-07/attempt-01.json) |
| 07 | Pass. Stub waits 65 s; unchanged application timeout yields AUTO at 60.236 s, without a charge. A later observation after the provider response still shows the backup. | [attempt 01](evidence/scrum-103-2026-12-07/attempt-01.json) |
| 08 | Pass. Two malformed provider replies lead to AUTO/AUTO_NO_AI; no invalid pick or hourly charge. | [attempt 01](evidence/scrum-103-2026-12-07/attempt-01.json) |
| 09 | Pass. One valid pick survives; unknown ID 99999999 and a real but peanut-ineligible ID are rejected. Two slots remain Chọn món; original lunch is untouched. | [attempt 08](evidence/scrum-103-2026-12-07/attempt-08.json) |
| 10 | Pass. 70 explicitly marked S103_QUOTA_FIXTURE rows simulate the platform cap, with user capacity still 5. AUTO/AI_DAILY_CAP, zero LLM calls, capacity unchanged. Rows removed afterward. Used two empty slots on the small catalogue to avoid an unrelated shortage. | [attempt 07](evidence/scrum-103-2026-12-07/attempt-07.json) |
| 11 | Pass. Real local-stub requests fill five counted generations. UI shows the exhausted window/reset time. A safe Thursday lunch is added through the picker (POST 201), survives reload and leaves AI capacity at zero. | [attempt 06](evidence/scrum-103-2026-12-07/attempt-06.json), [manual edit](evidence/scrum-103-2026-12-07/case-11-manual.png) |
| 12 | Pass. Reload loses the unconfirmed draft. Generate again and Lưu thực đơn persists 3 AI dishes plus the original manual lunch with its 4 servings. | [attempt 02](evidence/scrum-103-2026-12-07/attempt-02.json), [saved plan](evidence/scrum-103-2026-12-07/case-12-saved.png) |
| 13 | Pass. Member creates/saves/uploads/submits to PENDING; a separate synthetic Admin approves through the real API. Publication embedding occurs. Newly published recipe 14 is the only supplied candidate at 10 minutes and is selected; an otherwise suitable unpublished counterpart is excluded. Breakfast flags are explicit SQL fixture setup before publication. | [attempt 09](evidence/scrum-103-2026-12-07/attempt-09.json) |
| 14 | Blocked. Approved real provider/redacted outbound observation and production frontend/RC assets are unavailable. No live NFR-002/003 privacy conclusion. | User will provide configuration; maintainer observation and RC still required |

## Invalid harness attempts retained
*Performed by: Lê Quốc Hưng (LqHung06), with Codex browser/API assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

An assertion failure is not automatically an application defect. The original outcomes remain in the evidence with `originalHarnessOutcome: Fail`; their invalid setup and subsequent runs are recorded below. No valid application Fail was reclassified as Pass, and no Jira Bug was opened for harness errors.

| Attempt | Cases / cause | Disposition |
| --- | --- | --- |
| [01](evidence/scrum-103-2026-12-07/attempt-01.json) | 09/12: the first stub parser did not consume chunked HTTP request bodies; it generated empty picks. | Invalid run. Corrected parser; 12 passes in 02, 09 passes in 08. Other five cases in 01 remain valid. |
| [02](evidence/scrum-103-2026-12-07/attempt-02.json) | 09 passed with repeated unknown IDs, but did not yet explicitly inject an ineligible catalogue ID. | Earlier partial coverage, superseded by 08 for the full mixed-output check. Case 12 remains the final result. |
| [03](evidence/scrum-103-2026-12-07/attempt-03.json) | 10: selected slots occupied by case 12, so the quota path was not reached. 11: wrong browser search locator. | Invalid runs. 10 rerun on fresh small fixture in 07; 11 corrected in 06. Earlier publication pass strengthened in 09 with an otherwise eligible unpublished counterpart. |
| [04](evidence/scrum-103-2026-12-07/attempt-04.json), [05](evidence/scrum-103-2026-12-07/attempt-05.json) | 11: harness clicked the noninteractive recipe title rather than Chọn. | Invalid runs. Corrected locator, waits for POST 201, verifies persistence in 06. |

## Remaining work and cleanup
*Performed by: Lê Quốc Hưng (LqHung06), with Codex browser/API assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

SCRUM-103 remains open: Dự reviews these execution results; configure the real provider for 02/14 without sending keys in chat; satisfy 04's date/clock condition; repeat the reviewed cases on the accepted RC. Every future valid application Fail needs a Jira Bug and linked retest. There is no evidence here for a blanket Done or live AI sign-off.

Cleanup verified on 07/12 after both the case runs and the fresh packaged-helper reproduction: `docker compose -p wikicook-s103-07 … down -v` removed only the dedicated app/db/Mailpit/stub containers, both disposable volumes and network. Project-label queries returned no containers or volumes. The dedicated Vite process was stopped, temporary dependency symlink/cache removed, and the private run directory deleted. A local exact-match scan found zero generated DB/JWT/HMAC/token matches in the public artifacts; no credential values were printed. Shared/demo services were not modified. This scan is evidence hygiene, not the still-blocked live privacy case 14.
