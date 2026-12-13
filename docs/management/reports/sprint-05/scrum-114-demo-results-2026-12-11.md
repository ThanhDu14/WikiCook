# SCRUM-114 — Supplementary Manual Demo Results (11/12/2026)
*Performed by: Lê Quốc Hưng (LqHung06), manual operation with step-by-step Codex guidance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex reporting/source-check assistance*

**Status:** results reported by Hưng, with scoped metadata/screenshot/API corroboration; assigned review pending. This run is separate from Standup 02 (**11/12, 19:15–21:30 ICT**). It does not establish that a demo/test ran during the meeting or that the team observed this run. No Jira completion, release acceptance, commit/push or PR is implied.

## 1. Run Identity and Evidence Basis
*Performed by: Lê Quốc Hưng (LqHung06), with Codex reporting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Field | Recorded value / limit |
| --- | --- |
| Date / timezone | 11/12/2026, ICT (UTC+7). |
| Operator / observer | Hưng reports the manual actions/results in this chat; Codex supplied guidance and recorded them. No additional observer confirmed. This was guided manual testing, not an automated browser run by Codex. |
| Source | `2497a01d0739e9940b9733c7273e7e913a637184`, read from the helper's [source-sha.txt](evidence/scrum-114-demo-2026-12-11/source-sha.txt); demo checkout was clean when read back. No RC tag supplied. |
| Setup start | [start-time.txt](evidence/scrum-114-demo-2026-12-11/start-time.txt): **21:56:02 +07:00**. This is the script's pre-build timestamp, not the exact first manual case start. It is after the recorded meeting end. |
| Manual start / end | Not separately supplied; no `end-time.txt` existed when read. Do not use screenshot clocks or the reporting time as an invented full-run duration. |
| Stack | Isolated `wikicook-su2-d3826f42`: production nginx/Vite frontend, real Spring API, separate PostgreSQL/media volumes and Mailpit. Loopback web/API/Mailpit ports 13094/18084/18094. [Metadata](evidence/scrum-114-demo-2026-12-11/run-metadata.json), [startup services](evidence/scrum-114-demo-2026-12-11/services.txt), [image identities](evidence/scrum-114-demo-2026-12-11/images.txt). Metadata's preparationStatus is the setup-stage snapshot. |
| AI | `mock`; no live provider, credential/quota use, 031 live correctness/privacy acceptance or 090 execution claimed. |
| Browser | Desktop Chrome from user screenshots; exact version and viewport were not supplied. No physical-device or cross-browser result inferred. |
| Recipe | #1, **Canh rau kiểm chứng SU2**, Author `su2-author@review.local`; original recipe 2 servings, preparation 5 + cooking 15 minutes; Rau cải 200 g and Muối 1/2 g; final step timer 10 seconds. Admin `su2-admin@review.local` is separate. All named accounts are synthetic. |

Source, times and image names were read from existing local run files. They were not regenerated to make a test pass. Credentials, cookies, verification-token screenshots and full environment dumps are excluded.

## 2. Manual Outcomes Reported by Hưng
*Performed by: Lê Quốc Hưng (LqHung06), manual operator with Codex guidance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

**Outcome labels:** `Pass` below means Hưng confirmed the stated manual outcome; it is not a claim that Codex independently replayed the case. Nine rows have reported passing outcomes in the stated scope; SM02 remains partial for the separately unconfirmed Cook setup. No application Fail has been confirmed. SM10's review sub-check also has an unresolved difference from the later API observation in §3.

| ID | Result in recorded scope | Actual result / basis |
| --- | --- | --- |
| SU2-SM01 | Pass — startup scope | Hưng completed the helper and opened web/Mailpit. Stored startup capture shows app/DB healthy and identifies the real images/source. No separate manual visit to the health endpoint was reported. |
| SU2-SM02 | Partial — Author flow passed | Author registration, delivery of the correct verification email, verification and sign-in explicitly confirmed; [Author profile](evidence/scrum-114-demo-2026-12-11/author-profile.png) shows the expected synthetic Member. Cook registration/verification/identity were not separately enumerated in the replies; do not fabricate that setup evidence. |
| SU2-SM03 | Pass | Active category **Canh kiểm chứng SU2** created. General fields and cover survived F5; two ingredients and two cooking steps saved. Final 10-second timer survived F5. Screenshots also show the actual optional selections: method Luộc, tag Món nhanh, equipment Nồi chiên không dầu. These differ from the optional suggested pot but are valid fixture choices. |
| SU2-SM04 | Pass | Offline edits remained; after reconnect save succeeded and the new text remained after F5. The actual persisted description ends **“, thử offline”**; it need not equal the longer suggested sentence in the guide. No separate conflict/recovery-choice branch was reported. |
| SU2-SM05 | Pass | Hưng confirmed the submit dialog, successful submission, Chờ duyệt/PENDING and read-only behavior. The later PUBLISHED state does not overwrite this reported intermediate result. |
| SU2-SM06 | Pass | Hưng confirmed Admin could see the cover, approve/publish, and Author then saw Published. [Published read-only screen](evidence/scrum-114-demo-2026-12-11/published-readonly-timer10.png) and the later public API corroborate publication, final description and timer. |
| SU2-SM07 | Pass | Hưng confirmed an unauthenticated guest found the recipe through search and opened public detail with complete image/content. No guest-session screenshot or independent search replay added. |
| SU2-SM08 | Pass | Bookmark and **Món demo SU2** collection saved and survived F5. Unsave removed the recipe from both after F5; public detail remained accessible. Exact confirmation-dialog wording/count was not separately confirmed. |
| SU2-SM09 | Pass | Planner entry had **4 servings**. Week import produced **Rau cải 400 g / Muối 1 g**, consistent with doubling the 2-serving recipe. Data and the checklist tick remained after F5. Exact selected date/meal were not restated in the final reply; the guide proposed Monday 14/12 lunch, but this report does not substitute that proposal for an observed value. |
| SU2-SM10 | Pass — user-confirmed scope; API difference retained | Hưng confirmed navigation through both cooking steps, 10-second expiration with sound, and subsequently the completion screen for 2 steps. He confirmed a **4-star review persisted after F5 in another session**. Codex has not observed that session or its reviewer/comment; the separate public API observation currently has 0 reviews (see §3). |
| SU2-EXT090 | Not run | No 090 nutrition/allergen test result supplied. The tested main does not include open #143; neither this row nor mock mode is live 090 acceptance. |

## 3. Corrections and the Separate API Observation
*Performed by: Lê Quốc Hưng (LqHung06), manual confirmations; Codex, read-only API comparison/reporting | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

- **Timer fixture correction:** the first review screenshot displayed **600 seconds (10 minutes)**. The UI has separate minute/second fields; Hưng changed the fixture to 0 minutes / 10 seconds and confirmed persistence after F5. The [earlier screenshot](evidence/scrum-114-demo-2026-12-11/timer600-before-input-correction.png) is retained. Both durations are valid; no application Bug was established by this input adjustment.
- **Public readback:** while preparing this report, Codex issued read-only GETs to the tested stack. [public-readback-01.json](evidence/scrum-114-demo-2026-12-11/public-readback-01.json) records `/api/v1/recipes/1` as PUBLISHED, 2 servings, 20 minutes and step timers `[null, 10]`; however, recipe reviewCount is 0 and `/api/v1/recipes/1/reviews?page=0&size=10` returns totalElements 0, no items, averageRating 0. This observation is not a retrospective UI replay.
- **Hưng's additional confirmation:** Hưng stated that the 4-star review is in another session which Codex has not seen and reconfirmed its existence. This report accepts it as **Hưng's reported outcome**, while retaining the differing API observation. The session’s exact URL/reviewer/comment were not supplied, so the two observations have not been matched. No root cause, deletion, failed submit, identity or application defect is asserted. If cross-source acceptance is needed, record that session's exact recipe URL/reviewer/comment and relevant environment before reconciling it.
- **Completion clarification:** Hưng separately confirmed clicking **Hoàn thành nấu ăn** and seeing completion of 2 steps. This updates the previously unconfirmed sub-check without erasing the earlier provisional assessment.

The [initial provisional results](evidence/scrum-114-demo-2026-12-11/manual-results-before-additional-confirmation.json) retain 8 Pass / 2 Partial before the extra confirmation. The [current ledger](evidence/scrum-114-demo-2026-12-11/manual-results.json) records the updated labels and source limits. These are successive assessments of one guided manual run, not two independent runs or additional executed-case totals.

## 4. Acceptance Boundary and Next Recording Steps
*Performed by: Lê Quốc Hưng (LqHung06), with Codex reporting assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

This supplements SCRUM-114's documentation. It is not a team-observed rehearsal count, full ≥50-case execution, complete UC-031/050 test report, device/upgrade test, measured performance benchmark, release tag or final RC sign-off. The completion screen and manually reopening Recipe Detail to review do not prove an automatic 050→070 handoff.

Duy's review remains pending. Keep individual meeting blockers, exact freeze effective hour and historical detailed policy as unconfirmed in the minutes. Preserve the distinction between this post-meeting run and unknown meeting-time demo activity. If recoverable, later add the exact manual start/end, browser version/viewport and the specific review-session evidence without inventing them. No application Bug is opened solely from an unresolved difference between reports.

Codex copied only whitelisted non-secret setup metadata and three user-supplied application screenshots. No container, image build, browser write, role change or additional functional test was performed by Codex to manufacture these outcomes. The demo stack is not stopped or cleaned up by this reporting change; cleanup has not been confirmed. No Jira transition, commit/push, PR or external team message was made.

## Later Independent Browser Audit — Separate Run

On Hưng's subsequent request, Codex replayed the workflow itself on a separate synthetic-data stack, captured desktop/tablet/mobile screens and verified bounded header/Admin layout repairs. See [audit report](../../../test/scrum-94-ui-audit-2026-12-11.md). Both fresh-account runs reproduced shopping tick loss after reload, while actual review POST/public persistence passed on their own recipe IDs. These results do not replace the earlier SU2-SM09 statement, resolve the identity of the user's earlier review session, or imply a demo occurred during the meeting. The manual ledger above is retained unchanged.

### Later checked-state repair

The separately reproduced shopping checkbox reload defect was subsequently repaired and retested on the isolated audit build. [New report](../../../test/shopping-checked-persistence-2026-12-11.md) records server-backed online check/uncheck persistence, a fresh login, failure rollback and SQL readback. Earlier manual statements and audit Fail executions are retained; no result is backdated into the meeting or turned into full offline-sync/RC acceptance.
