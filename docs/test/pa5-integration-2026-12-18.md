# WikiCook PA5 integration checks — 18 December 2026
*Performed by: Codex at Lê Quốc Hưng’s request | Reviewed by: pending | Edited by: Codex*

**Pre-RC only.** [Recorded results](evidence/pa5-integration-2026-12-18/results.json) cover [main](https://github.com/ThanhDu14/WikiCook/commit/0975879) combined with [#196](https://github.com/ThanhDu14/WikiCook/commit/30bc5dd) and [#197](https://github.com/ThanhDu14/WikiCook/commit/7e3c315). Git merged the trees in that order without conflicts. The integrated tree was `3ab712b5a3a0f5ef7208212cc76efbd82bb6abea`. The run did not change main or count as a timed team rehearsal.

## Environment and migration
*Performed by: Codex | Reviewed by: pending | Edited by: Codex*

The backend and web images were built from the integration tree. Four Compose projects used distinct PostgreSQL and media volumes. Only the web proxy and Mailpit UI published loopback ports. The application connected to an internal Docker network with AI mode `mock`, an empty key and dev identity stubs disabled. All tests used synthetic accounts.

| Project | Baseline and activity | Result |
| --- | --- | --- |
| int18fresh | Empty pgvector database. Supply a synthetic category after checking migration. | 31 successful Flyway rows through V508. Registration, verification and editor tests passed. |
| int18upgrade | Run the 20 migrations from the submitted PA4 archive through V501 with Flyway 11. Add a verified synthetic owner, draft and active shopping list, then start the integrated app. | 31 successful rows through V508. The join on owner, draft and list had identical IDs, titles and list state. The original account received HTTP 200 and a token on login. This checks a sample upgrade, not all PA4 data. |
| int18demo | Read-only dump from the previous isolated demo stack plus a read-only copy of its media. | The first restore could not connect during PostgreSQL startup. The retry into the empty database restored 6,396 recipes and eight users. The source still had those counts after the run. |
| int18small | Clean schema, verified synthetic Member and [small fixture](fixtures/scrum-103-catalog.sql). | Two eligible breakfasts and an existing manual Monday lunch. |

## Demo and editor
*Performed by: Codex | Reviewed by: pending | Edited by: Codex*

- **Publish and discover.** An author uploaded a cover, submitted a draft and saw Pending. A separate Moderator saw decoded images in the queue and detail and published the recipe. The author saw Published. A guest searched from Home and opened the new recipe at 1440 and 360 px. The cooking segment used the previously published two-step recipe on the demo copy.
- **Profile and shopping.** Confirmed the allergy warning and an existing one-item collection. For the vegetarian profile, the 28–30 December AUTO breakfasts used oats, dragon fruit and potato. Pigeon, fish and oyster stayed OTHER and were excluded. The draft was discarded. An unrestricted control confirmed three AUTO breakfasts (HTTP 200), opened the import preview and retained three database items. On a separate manual plan for three, the restored six-serving label and new imports at 4.5 and six survived reload. Carrot/rice amounts were 225/337.5 g and 300/450 g. The original three servings were unchanged.
- **Cook and moderate.** The first script waited for a separate Start button. The preset duration started the timer directly. Pause, resume and +1 minute worked. A new cook submitted a four-star review with a Cooksnap and a guest loaded the photo. The first reporting attempt waited for the owner menu. Another member used the direct Report button instead (HTTP 201). The Moderator hid the review (HTTP 200). The queue emptied, status became HIDDEN and the guest view and database showed zero reviews and zero rating. The [demo script](../management/reports/sprint-05/scrum-111-demo-script.md) records the corrected steps.

**SCRUM-94.** The stack suite passed 4/4, including the six wizard screens and My Recipes in a simulated 360 px viewport. Invalid input, withdrawal, revision, resubmission, rejection, read-only original and copying to a different draft were exercised. Recovery passed 3/3 including both conflict choices and revoked-session sign-in. With a separately seeded STEP media row pointing at the synthetic cover, the reader decoded the image, opened the viewer, closed with Escape and reloaded at both widths. The wizard has no step-photo upload field in `RecipeDraftInput.StepInput`. No upload or physical-device pass is claimed.

## Planner and remaining work
*Performed by: Codex | Reviewed by: pending | Edited by: Codex*

**SCRUM-103.** The 11 selected backend test classes passed 77/77 offline, including the mocked timeout, error, retry, candidate filtering, draft validation and quota paths. The timeout was simulated in service tests. No live provider call was made.

The browser helper used built-in mock mode and the small catalog. Cases 01 and 03 verified defaults, occupied lunch, selection bounds and no invalid generation. Case 05 returned 422 NOT_ENOUGH_RECIPES without an LLM attempt or allowance change. Adjusting the selection restored the controls and two distinct breakfasts succeeded. The case 12 variant used two AUTO breakfasts. Reloading before confirmation left only the manual lunch. After saving, all three items persisted with the manual lunch still at four servings.

Retain the earlier 12/14 ledger. Cases 02 and 14 remain blocked. Repeat on the agreed tag using the [RC checklist](scrum-94-103-rc-checklist.md), including the backend T042 results, actual reviewer decisions and the release data paths. No new application defect was confirmed in this run.
