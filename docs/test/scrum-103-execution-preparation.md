# SCRUM-103 Execution Preparation — historical 05/12 baseline
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Historical preparation snapshot; superseded for current readiness by the dated follow-up below. Date: 05/12/2026. Cases are in [section 4](test-cases.md#4-pa5-manual-cases-uc-031-01--generate-ai-weekly-meal-plan-scrum-103) on PR #127, still awaiting Dự. This preparation does not execute the 14 cases, mark them Pass, or claim RC acceptance.

## Environment and Controlled Data
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Use a separate Compose project/volumes with PostgreSQL/pgvector, app, Mailpit and the chosen frontend SHA. Record backend/frontend/tag, migration inventory, browser, ICT date/week, provider/model and mode. No live key or real PII goes into fixtures/evidence. Register and verify a synthetic MEMBER via API/UI and Mailpit, using an address under `@pa5-fixture.invalid`; retain its user ID privately as the fixture alias. Test-only `@review.local` users are also accepted for local preparation checks.

[Fixture SQL](fixtures/scrum-103-catalog.sql) requires an explicit disposable acknowledgement and a verified active synthetic Member. It refuses an existing published catalogue or occupied fixture week, never deletes unrelated recipes, and rolls back by default. To prepare persistent data after review, explicitly set apply=true. Do not run a Java test helper's `clear()` against shared data; it deletes the entire recipe/embedding catalogue.

```sh
# Run psql against ONLY the isolated database. Replace placeholders with local values.
psql "$SCRUM103_DB_URL" -v confirm_disposable=YES -v fixture_user_id=123 \
  -v variant=base -f docs/test/fixtures/scrum-103-catalog.sql
# On a fresh disposable volume, apply=true commits the same fixture after review:
# psql "$SCRUM103_DB_URL" -v confirm_disposable=YES -v fixture_user_id=123 \
#   -v variant=base -v apply=true -f docs/test/fixtures/scrum-103-catalog.sql
```

The base catalogue has 13 recipes: three safe breakfasts, three safe lunch/dinner dishes, and seven negatives (peanut, excluded cilantro, meat, time, unpublished, archived, snack). The profile is vegetarian, peanut-allergic, excludes cilantro, prefers the fixture cuisine, serves four and permits 45 minutes. The next future ICT week contains one manual Monday lunch. Use Mon–Wed breakfast with a 30-minute/three-serving override for the live constraint case. The small variant archives the third safe breakfast, leaving exactly two; use a separate fresh volume or the default rollback check, not an in-place mutation of evidence from another run.

## Case Prerequisites and Evidence
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Cases | Preparation / mode | Before marking a result |
| --- | --- | --- |
| 01–04, 09, 11–12 | Base fixture and suitable future week; controlled UI/API conditions | Dự approves cases; compare actual slots, profile and persisted calendar. Current-week cutoffs require a controlled clock/date setup, not merely the future-week seed. |
| 05 | Small fixture; three selected breakfasts | Exactly two safe eligible breakfasts; verify 422/no LLM/no hourly charge from actual response/logs. |
| 06–08, 10 | Dedicated mock/stub/offline/error configuration and fresh quota state | Startup mock alone does not implement every fault. Use the existing fake-client/clock tests as design evidence and obtain a deliberate fault mechanism for browser/manual runs; otherwise mark Blocked. Do not edit production thresholds. |
| 02 and 14 live | Approved real provider, available quota and representative candidate embeddings | Do not fabricate live embeddings. Prepare them using the selected provider/import/reconcile path and record model/hash; capture sanitized outbound fields to verify no key/PII disclosure. No live provider call was made during preparation. |
| 13 publication | Integrated moderation/publish/embedding on one build | #123 is not on current main. Keep this handoff blocked until the integrated build exists; SQL PUBLISHED rows do not prove publication events. |

Embeddings are deliberately not seeded as fake vectors. Keep AI mode and embedding preparation separate: the recipe catalogue alone does not guarantee successful live retrieval. Before case execution, verify the actual endpoints and startup mode in [031 quickstart](../../specs/031-ai-weekly-meal-planner/quickstart.md); use the repository's Maven command/toolchain rather than assuming a wrapper exists.

## Execution Gate and Handoff
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06)*

- [ ] Dự reviews the case suite and this fixture/expected-candidate manifest (case milestone 05/12, review 06/12).
- [ ] Save the committed fixture manifest and source SHAs, isolate each destructive/fault scenario and note exact AI mode.
- [ ] Execute on a suitable build and repeat on the accepted RC; fill section 4.4 with actual result, date, mode, evidence and Bug key for every Fail.
- [ ] For unavailable provider/quota/instrumentation/integration prerequisites, record Blocked with owner and reason; preserve original runs when retesting.
- [ ] Destroy only the disposable project volumes and remove local secret files after evidence is retained.

SQL/schema sanity checks are preparation evidence only. All manual-case execution rows remain Not Run until review and actual execution.


## Preparation Checks Performed — 05/12/2026
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Validated both fixture variants against PostgreSQL on the isolated main bfd930f migration schema used for the main-only 060 smoke. The base manifest creates 13 recipes and reports three eligible synthetic breakfasts; the small variant reports two. Both checks rolled back, leaving zero PA5-S103 recipe rows. Missing acknowledgement, acknowledgement=NO, and missing fixture_user_id each exit nonzero (psql exit 3). This validates fixture/schema preparation only; no generation endpoint or manual acceptance case was executed. An initial guard used psql's quit argument, which did not reliably produce failure on this client; it was replaced by an explicit SQL exception under ON_ERROR_STOP and the negative checks were rerun successfully.


## Execution follow-up — 07/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), execution evidence pending | Edited by: Lê Quốc Hưng (LqHung06)*

The 05/12 statements above retain their original dates and are not the current blockers. Dự approved the cases in PR #127 on 06/12; it merged on 07/12. Main `209e376` now includes #123 moderation and #145. A separate Compose stack with freshly built matching backend, synthetic Member/Admin and the reviewed catalogue was used for [early execution](scrum-103-execution-2026-12-07.md): **11 Pass, 3 Blocked**. The publication case used real submit/approve endpoints and observed the resulting embedding/candidate path; it is no longer blocked by #123.

The HTTP transport points exclusively to a controlled local provider stub with dummy credentials. Error, 60-second timeout, malformed/mixed output and daily/hourly quota paths were exercised without changing production thresholds. Embeddings in this isolated stub run are deliberately synthetic; the original requirement to prepare representative provider embeddings still applies to live cases.

- [x] Case suite approved by builder before execution.
- [x] Record source/image, separate base/small fixture manifests, browser and actual results in §4.4.
- [x] Preserve invalid harness attempts and their reasons separately from application failures.
- [ ] Run live 02/14: Hưng will provide authorized configuration/quota later; keys must remain outside chat/evidence.
- [ ] Satisfy case 04's after-Monday and elapsed/future-cutoff precondition.
- [ ] Dự reviews execution evidence; execute/retest on the accepted RC; Jira Bugs for every valid application Fail.

See the execution ledger for the observed cleanup outcome. No live AI accuracy, full NFR-002/003 compliance or final RC acceptance is claimed.
