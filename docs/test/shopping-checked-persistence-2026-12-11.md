# Shopping-list checked-state persistence repair — 11/12/2026

*Responsible: Lê Quốc Hưng (LqHung06) | Implementation and tool-operated verification: Codex, at Hưng's request | Reviewer: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending*

**Result: the reproduced online tick/bỏ tick → F5 defect is fixed and verified locally.** The existing header/Admin fixes remain on `fix/SCRUM-94-demo-ui-audit`; this follow-up adds the checked-state repair on that same uncommitted branch. No PR, commit/push, Jira transition or RC acceptance is implied.

## Cause and change

The original screen only stored `localChecked` in React memory, and there was no backend item-state PATCH handler. After reload, the GET still returned `isChecked=false`. The [previous audit's Fail records](evidence/scrum-94-ui-audit-2026-12-11/after-table-mobile/results.json) and screenshots remain unchanged.

- Added the checked-state subset of the existing item contract: `PATCH /api/v1/shopping-lists/active/items/{clientUuid}` and `/items/{clientUuid}`, body `{ "isChecked": true | false }`, response `ShoppingListItemDto`. Missing/null values return 400; the current user comes from authentication. Foreign, missing, archived or cleared items return 404. Explicit assignment means retries do not invert a value.
- `ShoppingListService` saves and flushes the existing `is_checked` column in a transaction. No schema migration or new storage system was introduced.
- The frontend uses the server-backed list as its state, updates tick/progress optimistically, shows “Đang lưu trạng thái đã mua…”, and temporarily disables every checkbox representing the same pending item. A failed request restores that item's prior value and shows “Chưa lưu được trạng thái đã mua”. Successful/failed writes to one item do not replace another item's newer state. Import/archive confirmation is held while checked-state saves are pending.
- The fix covers persistence **after server acknowledgement**. It does not claim that reloading during an in-flight request, offline edits or offline reloads have durable queue semantics. Full US4 offline storage/batch sync, merge conflict resolution, quantity/aisle/clear edits remain separate work. The other fields in the design's broader PATCH schema are not implemented by this increment.

## Test execution

[Run/source/image identity](evidence/shopping-checked-2026-12-11/run-identity.json), [source patch](evidence/shopping-checked-2026-12-11/source.patch), [validation logs](evidence/shopping-checked-2026-12-11/validation/).

| Layer | Result | Scope |
| --- | --- | --- |
| Before implementation | Red | Four frontend persistence/error/pending regressions failed against the original memory-only code. Backend service regression compilation failed because the required write method did not exist. Raw red logs retained. |
| Frontend Vitest | **14 files / 110 tests passed** | Entire shopping-list feature, including five new persistence, shared-control, rollback and concurrent-item regressions. Existing copy/print/import tests also pass. |
| Backend Java 21 | **3 classes / 33 tests passed**, 0 failures/errors | Controller 18, service 11 and new checked-state service 4. Valid paths, explicit true/false/retry, validation, authentication, owner checks, missing/archived/cleared rejection. Java 21.0.12.1 results are recorded separately from the earlier successful local Java 25 run. |
| Lint / build | Pass | ESLint 0 errors, 4 existing fast-refresh warnings; TypeScript/Vite production build and Docker frontend/backend builds passed. Existing large-chunk advisory remains. |
| Integrated mobile browser journey | **All 12 recorded checks Pass** | Real registration/Mailpit verification, wizard/offline draft save, moderation, guest search/detail, bookmark/collection, 4-serving import (400 g / 1 g), **acknowledged tick + reload**, Cooking Mode and real 4-star review POST. [JSON](evidence/shopping-checked-2026-12-11/journey-mobile/results.json). Headless audio not measured. |
| Focused browser regression | **7 checks Pass**, no page errors | Desktop and 360 px; see the case table below and [JSON](evidence/shopping-checked-2026-12-11/focused/results.json). |
| Database readback | Pass | Read-only SQL independently confirms `is_checked=true` for the tested UUID in its archived list after all negative checks. [JSON](evidence/shopping-checked-2026-12-11/database-readback.json). |

The isolated project is `wikicook-ui-audit-5aa561` on web/API/Mailpit loopback ports 13914/18914/18924, with synthetic accounts and separate DB/media volumes. Production nginx, real Spring/Java 21 and PostgreSQL were used; the AI provider stayed `mock`. The user's SU2 stack was not changed. This new fixture's list was intentionally archived at the end of the focused lifecycle regression, preserving its contents in history.

## Focused Web cases and screenshots

| Case | Observation / evidence |
| --- | --- |
| Check and uncheck survive F5 on desktop | Awaited each actual PATCH 200 and asserted the returned boolean; fresh GET/readback and checkbox agree. [Checked after reload](evidence/shopping-checked-2026-12-11/focused/02-checked-reloaded-desktop.png). |
| A separate login reads the saved flag at 360 px | New browser context signed in to the same synthetic account; GET and UI show 1/2 purchased. [Image](evidence/shopping-checked-2026-12-11/focused/03-checked-new-session-mobile.png). No inherited in-memory state or saved browser storage was supplied. |
| Mobile uncheck persists across both sessions | Mobile PATCH false → F5 remains unchecked; the first session's subsequent GET also reads false. [Image](evidence/shopping-checked-2026-12-11/focused/04-unchecked-reloaded-mobile.png). |
| Save fails, then retry succeeds | One PATCH was deliberately fault-injected with HTTP 500; UI rolled back and displayed the failure. The handler was removed; a real retry saved and survived reload. [Injected error](evidence/shopping-checked-2026-12-11/focused/05-controlled-error-rollback.png), [retry](evidence/shopping-checked-2026-12-11/focused/06-retry-persisted.png). This is a controlled negative test, not evidence of an actual server outage. |
| Network unavailable | Actual browser context went offline. Failed uncheck was rolled back and reported; online retry saved/read back successfully. [Image](evidence/shopping-checked-2026-12-11/focused/07-offline-not-silently-saved.png). No offline queue was added or claimed. |
| Access/validation failures | Separate Cook account PATCH to Author's UUID → 404; guest → 401; owner with null boolean → 400. Subsequent owner read still true. These are direct API security checks from the browser contexts, not UI attempts to expose another owner's controls. |
| Archive lifecycle | Archived the synthetic list, rejected a subsequent PATCH to its former active item with 404, and read the archived list with its flag still true. SQL confirms the final row. |

The 28 viewport captures from the integrated mobile run plus seven focused screenshots are retained with JSON results and hashes. Screenshots were inspected for the checkbox, progress, error and reload states; their documents did not overflow horizontally at the captured widths. No physical-device/cross-browser or full-feature visual acceptance is inferred.

## Preservation, replay and remaining work

- Earlier audit result JSONs and all 98 retained screenshot hashes are unchanged; they continue to show the historical Fail. Hưng's guided manual run and its ledger also remain separate. The later Pass is recorded here, rather than changing the earlier execution result.
- `src/frontend/e2e-stack/demo-ui-audit.mjs` now waits for the actual checkbox PATCH acknowledgement and asserts persistence. Its new output was directed to this follow-up evidence folder. `shopping-checked-persistence.mjs` then consumes that fresh fixture and runs the focused cases. The HTTP 500 injection is restricted to one negative-test path; the positive paths and readbacks use the real API.
- The first extra Java 21 test-container attempt was stopped to correct its Maven cache path; the subsequent Java 21 execution passed. It is not counted as a product failure or a successful test run. The initial Java 25 pass and final Java 21 result are distinguished in the logs.
- Review of the local patch is pending. Full offline queue/sync, multi-device conflict policies, clear/undo, real-device checks, live 031 / 090 and the remaining RC/meeting confirmations are not closed by this bug fix. SCRUM-114 remains a draft record; this post-meeting browser run does not establish that a demo took place during Standup 02.
- No commit/push, new PR, Jira change or reviewer message was performed.

Publication note: Hưng subsequently authorized commit/push and a PR to main with Duy as reviewer. “Uncommitted/no PR” statements above describe the execution snapshot before that handoff; current delivery status belongs to Git/PR history. No new runtime test or peer acceptance is implied by publication.
