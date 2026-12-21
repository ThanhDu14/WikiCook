# Changelog

All notable changes to WikiCook are recorded here, following [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/). The release rules are in [Project Plan §4.4.1](docs/management/project-plan.md#441-versioning-git-tagging--release-notes-conventions). Release Owner: Nguyễn Thành Dự (`ThanhDu14`).

## [1.0.0-rc.1] — 21/12/2026

**Build:** `Build v1.0 RC`, commit [`a94c8c1`](https://github.com/ThanhDu14/WikiCook/commit/a94c8c16b855bbebb2e6136984a4e8bf6dbb9404). Since the pre-RC run on `fce8a54` only `docs/` changed, so the application code is the code tested on 20/12. Release record: [SCRUM-101 RC 1](docs/test/scrum-101-rc1-2026-12-21.md).

### Added
- **F-05** Hands-free Cooking Mode reads recipes from the 060 API (#150).
- **F-06** Recipe Editor: wizard, autosaved drafts with recovery, submit/withdraw, My Recipes, revision and rejection flow (SCRUM-93, SCRUM-94; #128, #129, #166, #168, #171–#177, #183).
- **F-07** Cooksnap photos stored on the media volume (#118); Cooksnaps kept and anonymised when an account is deleted (#163, #187).
- **F-08** Bookmarks and custom collections (SCRUM-99; #134).
- **F-09** Nutrition and allergen estimate, read API and UI blocks (SCRUM-97; #143, #189, #191).
- **F-10** Admin moderation, reports and taxonomy (#123, #132, #157).
- **F-01** Change/set password, delete and close account (SCRUM-100; #136).
- **F-03** AI planner offline and cancel, suggestions and swaps (SCRUM-126; #145).
- Shopping list by dish, meal-plan import, homepage redesign and Recipe Detail page (#119).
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
- SCRUM-140–141 unclassified dishes filtered, shopping import servings kept (#196).
- Ended suspensions closed on schedule, at sign-in and at the bearer check (#138).
- Shopping checklist state persisted (#175).

### Database (Flyway)
`V001`–`V508`. New since `v0.8.0-beta.1` (which ended at `V501`): `V502`–`V508`. The rehearsal migrated a PA4 database from V501 to V508 without errors.

### Tests
- CI on `fce8a54` (same code): backend `mvn verify` (with the JaCoCo ≥ 70% gates) and frontend lint, Vitest and build passed.
- RC rehearsal on `a94c8c1` (21/12, `rc-check.py --rehearsal`, mock AI): **fresh install Pass**, **PA4 upgrade Pass**.
- Pre-RC on `fce8a54` (20/12): Vitest 369 passed (editor 156, AI planner 88, meal planner 125) plus 176 (admin, detail, reviews, nutrition); moderation smoke 42/42 on each stack; UC-031-01 12 Pass / 0 Fail / 2 Blocked.
- Jira: 13/13 bugs Done (SCRUM-129–141). No open S1/S2 defect is known.

### Known issues
- **Not measured:** k6 load test (100 users), Lighthouse LCP and backend coverage across all service packages in one report. The `v1.0 RC` gate in Project Plan §4.4.2 asks for them.
- TC-UC-031-01-02 and -14 stay **Blocked** until a live AI run is authorized (S3, test gap, not a defect).
- The full checklist in [scrum-94-103-rc-checklist.md](docs/test/scrum-94-103-rc-checklist.md) and the two D1–D10 demo dry runs must still be run on this tag.
- No physical-device test; the 360 px checks use Chromium emulation.

### Rollback
`v0.8.0-beta.1`. Going back from V508 to V501 needs a database restore; Flyway does not undo migrations.

## [0.8.0-beta.1] — 24/11/2026

`Build v0.8 Beta` for PA4 (migrations up to `V501`). Release notes: [Sprint 04 report](docs/management/reports/sprint-04/sprint-04-report.md).

[1.0.0-rc.1]: https://github.com/ThanhDu14/WikiCook/compare/v0.8.0-beta.1...v1.0.0-rc.1
[0.8.0-beta.1]: https://github.com/ThanhDu14/WikiCook/releases/tag/v0.8.0-beta.1
