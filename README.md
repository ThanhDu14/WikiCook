# WikiCook

## Overview
This repository contains the software engineering project for **CS300 - CSC13002 - Introduction to Software Engineering**.

## PA3 Demo Video

Narrated demo of the Part E functional group — Feature 040 Smart Shopping List (US1 + US2), built with Spec Kit:
**<https://www.youtube.com/watch?v=2CUFItaD1SE>**

## PA4 Demo Video

Narrated demo of the two Part E functional groups — Feature 010/011 (User Authentication & Dietary Profile) and Feature 070 (Social Cooksnaps & Reviews), built with Spec Kit (`SCRUM-79`):
**[WikiCook - Part E System Verification & End-to-End Demo - Group 05](https://www.youtube.com/watch?v=PS3sbgVm_jI)**

## Running WikiCook (PA5)

Requires Docker with Compose v2. Every command runs from the repository root. Details for each part: [`src/README.md` §4](src/README.md).

### 1. Configure once

```bash
cp src/backend/.env.example src/backend/.env
```

Edit `src/backend/.env` and set at least:

| Variable | Value |
|---|---|
| `POSTGRES_PASSWORD` | any password for the local database |
| `WIKICOOK_JWT_SECRET`, `WIKICOOK_EMAIL_HASH_KEY` | `openssl rand -base64 48` (one value each) |
| `WIKICOOK_BOOTSTRAP_ADMIN_EMAIL`, `WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD` | the first administrator, created at start-up when no administrator exists |
| `WIKICOOK_AI_MODE` | `mock` (default, no key and deterministic AI) or `live` with `WIKICOOK_AI_API_KEY` |

Compose sends e-mail to Mailpit by default, which delivers nothing outside. To send real e-mail, set the SMTP variables as described in `src/backend/.env.example`. Never commit `.env`: it is git-ignored.

### 2. Start

```bash
docker compose up -d --build   # db, migrate, app, mailpit, web
docker compose ps              # wait until db, app and web are "healthy"
```

| What | URL |
|---|---|
| Web app | http://localhost:3000 |
| API and Swagger UI | http://localhost:8080/swagger-ui.html |
| Mailpit (e-mails) | http://localhost:8025 |

### 3. Demo accounts

The database starts without users. The demo uses these accounts (see the [demo script](docs/management/reports/sprint-05/scrum-111-demo-script.md) §2). Use synthetic addresses only, for example `author@review.local`.

| Account | How to create it |
|---|---|
| Administrator | Created from `WIKICOOK_BOOTSTRAP_ADMIN_EMAIL` / `WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD` at the first start |
| Moderator | Register a member, then promote it in `/admin/users` as the administrator |
| Members (`author`, `planner`, `cook`) | `/register`, then open the verification link in Mailpit |

### 4. Sample recipes

Fixture recipes for the demo:
- the test catalogue [`docs/test/fixtures/scrum-103-catalog.sql`](docs/test/fixtures/scrum-103-catalog.sql), as described in the demo script;
- the scraped catalogue, loaded with [`tools/angingon-scraper/import.sh`](tools/angingon-scraper/README.md) from a `recipes.jsonl` file the team keeps outside git.

### 5. Reset the data

```bash
docker compose down -v         # stops everything and drops the database and media volumes
docker compose up -d --build   # fresh database: Flyway migrations run again, the bootstrap admin is recreated
```

## Packaging the submission

`tools/release/package-pa5.sh <git-ref> <out-dir>` builds `PA5-Group05.zip` from one commit:
- the tracked files only;
- a PDF next to every document in `docs/`, `README.md`, `Changes.md`, `src/README.md` and `src/constitution.md` (exported with [`tools/pdf`](tools/pdf/README.md));
- `docs/management/git-log.txt`;
- `PACKAGE-INFO.md`, which records the commit.

## Project Structure

```text
.
├── docs/
│   ├── management/         # Planning documents, team contract, weekly sprint reports
│   ├── requirements/       # Project proposal, survey, vision document
│   ├── analysis-and-design/# System architecture and UI/UX design assets
│   ├── test/               # Test plan and test cases
│   ├── ai_log/             # AI usage log of each member
│   └── assets/             # Screenshots and Jira images
└── src/                    # Source code of the application
```

The [AI usage report](docs/management/reports/sprint-05/ai-usage-report.md) summarises the five AI logs in `docs/ai_log/`.
