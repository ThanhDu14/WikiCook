# SCRUM-101 — Compose run of `main` from zero, smoke and media retest (13/12/2026)

*Performed by: Nguyễn Thành Dự (ThanhDu14) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Thành Dự (ThanhDu14)*

**Build:** `main @ 2249b29` (after #176/#177), in a separate worktree. Docker Compose project `wikicook-rc1`, on ports 13500 (web), 18500 (app) and 18525 (Mailpit). A port override file keeps the developer stacks on 3000/8080 running.

**Configuration:** `src/backend/.env` was copied from `.env.example` and filled in as described in `README.md` "Running WikiCook (PA5)":
- random `POSTGRES_PASSWORD`, `WIKICOOK_JWT_SECRET` and `WIKICOOK_EMAIL_HASH_KEY`;
- bootstrap admin `admin@review.local`, password kept outside git;
- `WIKICOOK_AI_MODE=mock`;
- local media.

**Limits:** this is a run on the developer machine, not on a second machine, and no browser was used. Manual UI acceptance and QA Audit are separate gates.

## Results

| # | Check | Result |
|---|---|---|
| 1 | `docker compose up -d --build` from empty volumes | db, app, mailpit, web all `healthy`; `/actuator/health` `UP`; Flyway ran on start |
| 2 | Bootstrap administrator | User 1 created as `ADMINISTRATOR`, `ACTIVE`; signs in |
| 3 | Web proxy and SPA routes | `GET :13500/api/v1/recipes/1` 200, `GET :13500/recipes/1` 200, Mailpit UI 200 |
| 4 | `tools/smoke/admin_moderation_smoke.py`: 060 submit → 100 moderation, reports, RBAC, featured on the homepage (020), proposed ingredient (I01/I02) | **42 / 42 PASS** on the fresh database; **39 / 39 PASS** after the reset in row 7 (T01/T02/R16 run only on an empty database) |
| 5 | Local media: recipe cover upload → served through web → `docker compose restart app` → read again | 200 before and after; same SHA-256; file in volume `media` (`/var/lib/wikicook/media`) |
| 6 | #118 retest: a member creates a review with a Cooksnap (multipart) → URL in the public review list → `restart app` → read again | 201; `/api/v1/media/cooksnaps/cs_…webp` 200 `image/webp` before and after the restart, same SHA-256, through both app and web; file under `media/cooksnaps/` |
| 7 | README "Reset the data": `docker compose down -v` then `up -d` | Empty database (0 recipes), bootstrap admin recreated, app `UP` |
| 8 | Demo fixture [`scrum-103-catalog.sql`](fixtures/scrum-103-catalog.sql) (`variant=base`, `apply=true`) for `planner` (`@review.local`, registered and verified through Mailpit) | Applied on the empty database: 11 published recipes, 1 allergy, 1 manual meal-plan item. It correctly **refuses** a database that already has recipes, so apply it right after a reset, before any other data |
| 9 | CI on `main` | `frontend` success on `d30e123`; `backend` success on `d23df10`. No backend change after that commit |

## Order for the demo database

1. `docker compose down -v`, then `docker compose up -d --build`.
2. Register `planner` (and the other demo members) with `@review.local` addresses, and verify them in Mailpit.
3. Apply the fixture with `confirm_disposable=YES`, `fixture_user_id=<planner id>`, `apply=true`.
4. Then the moderator, author and cook flows. These create their own recipes.

## Not done here (owners)

- [ ] Tag the release candidate. Repo tags so far: only `v0.8.0-beta.1`, so the planned `rc.1` of 09/12 was never created. Tag after the PA5 PRs (#143, #144, #160, #162, #165; #170 merged on 13/12) are merged, then rebuild the package (SCRUM-117). — Dự, after the team agrees.
- [ ] A run on a second machine that follows only `README.md`. — Chung (QA Audit) or Hiển.
- [ ] Manual UI pass of the three demo flows on the RC. — demo owners (`scrum-111-demo-script.md`).
- [ ] AI and nutrition with `WIKICOOK_AI_MODE=live`. Needs the team key; this run used `mock`.
