# SCRUM-103 — PR #146 review corrections and reproduction validation (11/12/2026)
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

## Scope and review history
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

This follow-up addresses the two findings in the [11/12 review](https://github.com/ThanhDu14/WikiCook/pull/146#issuecomment-7607475179)
on PR head `b21acc7ebf95fc5b9b5756961facca32a575b2fe`. Dự approved that head on
11/12 before the additional findings were posted. His re-review of the present
correction remains pending; the earlier approval is retained in GitHub history.

Hưng requested the corrections, preservation, commit/push and Dự's re-review.
Codex edited the files, executed the commands and recorded this evidence. Hưng
has not confirmed an independent rerun. [AI-088](../ai_log/ai_log_hung.md#ai-088)
records the assistance and unknown model/app-version/access-hour fields.

## Corrections
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

1. The Compose-generation example in the [README](../../tools/testing/scrum103-case04/README.md)
   and the [Member preparation helper](../../tools/testing/scrum103-case04/prepare_member.py)
   now use built-in `open(path, 'w', opener=...)`. `pathlib.Path.open` does not
   support `opener`; the former calls raised `TypeError`. Both private files
   still use `os.open(..., 0o600)` at creation.
2. The [09/12 report](scrum-103-case04-2026-12-09.md) is now English with immediate
   section attribution. Its original Vietnamese version remains available at the
   pinned pre-correction Git link. The [07/12 ledger](scrum-103-execution-2026-12-07.md)
   gains attribution and a dated editorial note; all its original execution prose,
   tables and results are unchanged. The harness README also has attribution.

## Fresh validation on 11/12
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

The corrected published workflow ran from fresh dedicated DB/media volumes in
`wikicook-s103-case04-20261209`, using the exact cached application images for
main `4fc9622464831208b423b7f9aecd594978723aa3`. Image IDs match the 09/12 provenance.
A newly compiled external Clock JAR fixed backend time to `2026-12-09T04:00:00Z`;
Playwright fixed browser time to the same instant. PostgreSQL/Mailpit retained
wall time. The provider was built-in `mock`; no real provider/key was configured.
The actual validation date is 11/12, not the fixed business date.

| Published workflow step | Observed result |
| --- | --- |
| Image extraction, Clock compilation and JAR creation | Completed against the declared application image libraries |
| README Compose-generation block | Completed using corrected built-in `open`; resolved file mode `0600` |
| Compose startup on fresh volumes | DB, app, web and Mailpit healthy; expected fixed-clock boot marker present |
| Corrected `prepare_member.py`, invoked unchanged | Real signup, Mailpit verification, login, guarded base SQL fixture and private credential creation completed; credential file mode `0600` |
| Documented frontend dependencies/browser setup | Node 22 `npm ci --no-audit --no-fund` and Playwright Chromium installation completed |
| Committed Playwright case | **1 passed**, 4.6 seconds for the test and 6.1 seconds total; no workaround |
| Cleanup | Dedicated containers/volumes/private runtime removed; shared WikiCook containers unchanged |

The browser checked exactly 14 eligible slots, exclusion of past days and elapsed
Wednesday breakfast, three rejected requests with HTTP 422 and no quota loss,
two Wednesday lunch/dinner draft items, and empty previous-week options/no AI
button. The draft was `AUTO` / `AUTO_NO_AI`, not a live AI output. This is a fresh
validation of the corrected reproduction workflow on the historical application
baseline; it is not an execution on the latest main/RC or all fourteen cases.

## Evidence preservation and artifacts
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

[Preservation checks](evidence/scrum-103-review-fixes-2026-12-11/preservation.json)
confirm all **40 historical artifacts** from 07/12 and 09/12 are byte-identical to
`b21acc7`. `test-cases.md`, including every old execution row, is byte-identical.
The old ledger body is unchanged; the English translation keeps all eight Pass
check rows, original inline technical values, artifact links and failed-harness
dispositions. **11 Pass / 3 Blocked on 209e376** and the separate **09/12 case-04
Pass on 4fc9622** remain distinct historical results. The new run is recorded here,
not substituted into either earlier evidence directory or execution table.

| New artifact | Purpose |
| --- | --- |
| [validation.json](evidence/scrum-103-review-fixes-2026-12-11/validation.json) | Actual validation date, fixed business clock, image IDs, runtime scope, Python version, modes and fresh result |
| [browser-run.log](evidence/scrum-103-review-fixes-2026-12-11/browser-run.log) | Fresh successful Playwright output; private/repository paths redacted |
| [observations.json](evidence/scrum-103-review-fixes-2026-12-11/observations.json) | Fresh real options, rejected requests, submitted selection and draft, without credentials/session headers |
| [Dialog](evidence/scrum-103-review-fixes-2026-12-11/01-current-week-dialog.png), [draft](evidence/scrum-103-review-fixes-2026-12-11/02-wednesday-draft.png), [previous week](evidence/scrum-103-review-fixes-2026-12-11/03-previous-week.png) | Fresh browser screenshots |
| [cleanup.json](evidence/scrum-103-review-fixes-2026-12-11/cleanup.json) | No dedicated containers/volumes/private runtime remain; shared stack retained |
| [SHA256SUMS](evidence/scrum-103-review-fixes-2026-12-11/SHA256SUMS) | Hashes of the eight new artifacts |

An exact-value scan found no generated email/password, DB password, JWT secret or
HMAC key in the new artifacts. Resolved Compose, credentials and verification
mail were not committed. This is evidence hygiene, not live privacy acceptance.

## Remaining acceptance
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), this correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Cases 02/14 still need Hưng's authorized real-provider configuration/quota and
redacted live observations. Dự must review this correction and execution evidence;
the team must perform final RC checks. No old Fail/Blocked result was erased,
no cross-build pass count was added, no student-only execution was invented and
SCRUM-103 is not declared Done. Production application code is unchanged.
