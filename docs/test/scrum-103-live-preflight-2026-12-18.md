# SCRUM-103 — Live test preparation, 18 December 2026

*Performed by: Codex at the request of Lê Quốc Hưng | Reviewed by: pending | Edited by: Codex*

**TC-UC-031-01-02 and TC-UC-031-01-14 remain Blocked for live execution.** This is preparation for the [manual cases](test-cases.md), separate from the earlier 12 passes. No live key, provider call or live quota was used.

## Mock preflight

An isolated Compose project on main 775b976 started with a new database and production web assets. A synthetic member verified via Mailpit. The [catalogue fixture](fixtures/scrum-103-catalog.sql) ran first in rollback mode and then with apply enabled. Both checks counted three eligible breakfasts. The committed fixture has 13 recipes, including seven negative controls. Use the actual manifest on each run because rolled-back transactions can advance sequences.

- The week starts 21 December 2026. The sample profile has four servings, 45 minutes, vegetarian diet, peanut allergy and excluded cilantro. A manual Monday lunch is already saved.
- Chromium requested Monday–Wednesday breakfast for three people with a 30-minute cap. AUTO filled three distinct safe recipes (IDs 14–16, 20 minutes each). The draft was discarded. The manual lunch and profile defaults remained unchanged.
- The first mock attempt timed out after generation while waiting for a hidden option to become visible. The repeat checked the selected value. A third run added traffic observation. All three persisted constraints lacked the synthetic email, display name and top-level identity fields checked. The quota owner column is separate. Mock client activity can set called_llm even without a network call.
- No provider indicators were found across 23 files served by nginx and two browser requests and responses sampled during generation. The browser blocked three unrelated CDN image requests. No exact-key comparison was possible. Provider-side bodies remain unobserved.

## Live execution checklist

1. Confirm the authorized build, quota and server-only credential. Use a fresh disposable stack with the same fixture and a new synthetic member. Recompute next week in ICT. Keep the manual lunch. Never include credentials, raw requests, HAR, cookies or verification links in evidence.
2. Before generating, arrange redacted observation of both generation and query-embedding calls. Capture only operation, destination host, field names, counts and identity/key presence flags. Check that the credential appears only in server authentication. Mark missing observations Blocked.
3. For case 02 require mode AI and at least one accepted pick. Cross-check every returned ID with the new manifest, day, meal, servings, dietary restrictions, publication state, duration and uniqueness. Record empty slots and reasons. Reopen the profile and check defaults and lunch. An automatic fallback cannot pass this case.
4. For case 14 inspect served assets, browser destinations, headers, bodies, responses and errors. Have the maintainer compare the actual key locally without emitting it. Check backend payload logs and ai_requests.constraints separately for identity fields and values. Distinguish the internal quota owner. Retain only redacted findings.
5. Add dated results to the ledger. Link a Jira Bug for any confirmed failure. Recheck on the accepted RC and obtain Dự’s review.

| Case | Date, build, environment | Required evidence | Current live status |
| --- | --- | --- | --- |
| 02 | Pending | Mode, manifest, slots, constraints, defaults and manual lunch | Blocked — live provider and quota authorization |
| 14 | Pending | RC or approved equivalent, key-match counts, browser and provider observations, logs and constraints | Blocked — live configuration and authorized observation |
