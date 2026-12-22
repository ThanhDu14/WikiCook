# Changelog

All notable changes to WikiCook are recorded here, following [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/). The release rules are in [Project Plan §4.4.1](docs/management/project-plan.md#441-versioning-git-tagging--release-notes-conventions). Release Owner: Nguyễn Thành Dự (`ThanhDu14`).

## [1.0.0-rc.1] — 21/12/2026

**Build:** `Build v1.0 RC`. 21/12/2026 is the rehearsal date. The release is pending PO sign-off and a Go decision in [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101). Release record: [SCRUM-101 RC 1](docs/test/scrum-101-rc1-2026-12-21.md).

- **Rehearsed commit:** [`a94c8c1`](https://github.com/ThanhDu14/WikiCook/commit/a94c8c16b855bbebb2e6136984a4e8bf6dbb9404). Since the pre-RC run on `fce8a54` only `docs/` changed, so its application code is the code tested on 20/12. It does not contain this changelog.
- **Tagged commit:** the `main` commit chosen after #207 is merged, so its SHA differs from `a94c8c1`. Read it with `git rev-parse "v1.0.0-rc.1^{commit}"`; the changes since `a94c8c1` are checked before tagging (release record §4).

### Added
- **F-01** Change/set password, delete and close account (SCRUM-100; #136).
- **F-02** Recipe search: calorie filter and kcal on the result cards (SCRUM-97; #143), reworked search screen with 21 recipes per page and filters kept (SCRUM-97; #189), homepage redesign (#119). Test cases: SCRUM-105 (#161, #204).
- **F-03** AI planner offline and cancel, suggestions and swaps (SCRUM-126; #145).
- **F-04** Shopping list grouped by dish, meal-plan import with preview and no duplicate imports (#119); checklist state and imported servings are listed under Fixed (SCRUM-94, SCRUM-141).
- **F-05** Hands-free Cooking Mode reads recipes from the 060 API (#150). Test cases: SCRUM-106.
- **F-06** Recipe Editor: wizard, autosaved drafts with recovery, submit/withdraw, My Recipes, revision and rejection flow (SCRUM-93, SCRUM-94; #128, #129, #166, #168, #171–#177, #183); Recipe Detail page (#119).
- **F-07** Cooksnap photos stored on the media volume (#118); Cooksnaps kept and anonymised when an account is deleted (SCRUM-124; #163, #187). Test cases: SCRUM-107.
- **F-08** Bookmarks and custom collections (SCRUM-99; #134).
- **F-09** Nutrition and allergen estimate, read API and UI blocks (SCRUM-97; #143, #189, #191).
- **F-10** Admin moderation, reports and taxonomy (SCRUM-95, SCRUM-96; #123, #132, #157).
- Content-Security-Policy and Referrer-Policy headers in Nginx (#137).
- Isolated RC check tool `tools/testing/rc-check.py` (#202), PDF export pipeline (#126, #201), packaging script (#178).

### Changed
- Default Gemini model `gemini-3.5-flash-lite`; the LLM failure reason is logged (#181).
- The AI planner returns its fallback before the Nginx timeout (SCRUM-103; #203).

### Fixed
- SCRUM-129 uploaded recipe media URL prefix (#157).
- SCRUM-130 verified email required on review and report endpoints (#188).
- SCRUM-131–134 registration and email verification (#200), resend countdown (#185).
- SCRUM-135–137 comment validation, X-Forwarded-For rate-limit bypass, RFC 7807 validation details (#190).
- SCRUM-138–139 dashboard open reports scoped by role, scrollable admin tables (#205).
- SCRUM-140 (F-02, F-03) unclassified dishes filtered; SCRUM-141 (F-04) shopping import servings kept (#196).
- Ended suspensions closed on schedule, at sign-in and at the bearer check (#138).
- Shopping checklist state persisted (F-04; SCRUM-94; #175).

### Database (Flyway)
`V001`–`V508`. Ten new versioned migrations since `v0.8.0-beta.1` (whose highest version was `V501`): `V105`, `V205`, `V305` and `V502`–`V508`, plus the repeatable `R__seed_recipe_taxonomy`. The rehearsal migrated a PA4 database from V501 to V508 without errors.

### Tests
- CI on `fce8a54` (same code): backend `mvn verify` ([run](https://github.com/ThanhDu14/WikiCook/actions/runs/50602687748)) and frontend lint, Vitest and build ([run](https://github.com/ThanhDu14/WikiCook/actions/runs/50602687741)) passed.
- JaCoCo gates enforced by that `mvn verify` (all ≥ 70%): line and branch for each of the `wikicook-app` and `wikicook-ai` modules as a whole; line and branch for the `recipe`, `search`, `auth`, `profile` and `admin` service packages; line only for `aiplanner`, `mealplan`, `nutrition` and `review`; instruction only for `shoppinglist`. The gates show a minimum, not the measured percentages (see Known issues).
- RC rehearsal on `a94c8c1` (21/12, `rc-check.py --rehearsal`, mock AI): **fresh install Pass**, **PA4 upgrade Pass**.
- Pre-RC on `fce8a54` (20/12): Vitest 369 passed (editor 156, AI planner 88, meal planner 125) plus 176 (admin, detail, reviews, nutrition); moderation smoke 42/42 on each stack; UC-031-01 12 Pass / 0 Fail / 2 Blocked.
- Jira: 13/13 bugs Done (SCRUM-129–141). SCRUM-129, 130 and 135–141 were retested on `fce8a54`; SCRUM-131–134 were not rerun there. No open S1/S2 defect is known.
- Test summary per use case, with the SHA of each run: [Test Owner summary of 22/12 on SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101?focusedCommentId=10158).

### Known issues
The first four items are open `v1.0 RC` gates in Project Plan §4.4.2.

- **Coverage report missing:** no single report gives the line % and branch % of every backend `service` package. `aiplanner`, `mealplan`, `nutrition`, `review` and `shoppinglist` have no branch gate of their own, and `collection` is covered only by the module gate.
- **k6 not run for the RC:** the 100 users × 10 minutes test has no script and no result. The existing `src/backend/perf/meal-planner.k6.js` is a different test (200 users, 2 minutes at peak, for 030 NFR-001) and relies on the dev stub header.
- **Lighthouse LCP not measured.**
- **Offline mode only partly verified:** there is evidence for the meal planner (030), the AI planner (031) and nutrition case N16 (090). Case N29 (browser network off) has not been run, and the rehearsal used mock AI, not offline mode.
- UC-050-01 (F-05): 15/15 cases Not Run.
- TC-UC-031-01-02 and -14 stay **Blocked** until a live AI run is authorized (S3, test gap, not a defect).
- Before tagging, complete two consecutive D1–D10 dry runs on the same candidate SHA and record the results for sign-off. After tagging, run the [RC regression checklist](docs/test/scrum-94-103-rc-checklist.md) on that exact SHA.
- No physical-device test; the 360 px checks use Chromium emulation.

### Rollback
`v0.8.0-beta.1`. Going back from V508 to V501 needs a database restore; Flyway does not undo migrations.

## [0.8.0-beta.1] — 24/11/2026

`Build v0.8 Beta` for PA4 (migrations up to `V501`). Release notes: [Sprint 04 report](docs/management/reports/sprint-04/sprint-04-report.md).

[1.0.0-rc.1]: https://github.com/ThanhDu14/WikiCook/compare/v0.8.0-beta.1...v1.0.0-rc.1
[0.8.0-beta.1]: https://github.com/ThanhDu14/WikiCook/releases/tag/v0.8.0-beta.1
