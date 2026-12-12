# TEST PLAN: WIKICOOK (PA5)

- **Course:** CS300 / CSC13002 — Introduction to Software Engineering
- **Project:** WikiCook (Group 05)
- **Assignment:** PA5-2026 — Final Testing, Demo & Release Readiness (`SCRUM-102`)
- **Version:** 2.0 (PA5 Master Test Plan)
- **Last Updated:** 08/12/2026

## DOCUMENT METADATA & RESPONSIBILITY MATRIX
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Section | Title | Performed by (Author) | Reviewed by | Edited by |
| :---: | :--- | :---: | :---: | :---: |
| **Metadata** | Document Metadata & Revision History | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |
| **Section 1** | Objectives & Scope | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |
| **Section 2** | Features to be Tested | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |
| **Section 3** | Environment & Tools | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |
| **Section 4** | Schedule & Responsibilities | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |
| **Section 5** | Entry & Exit Criteria | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |
| **Section 6** | Standard Templates & PA2 Reuse | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |
| **Section 7** | Cross-Feature Smoke Checklist | **Trần Nguyễn Công Chung (itzchugnn)** | **Nguyễn Thành Dự (ThanhDu14), pending** | **Trần Nguyễn Công Chung (itzchugnn)** |

## Revision History
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Date | Version | Summary of Changes | Author / Issue |
| :---: | :---: | :--- | :--- |
| 08/10/2026 | 1.0 | Initial PA2 Test Plan defining Test-First strategy, scope, test environments, and Unit/Integration/Component/E2E testing pyramid. | Trần Nguyễn Công Chung (`itzchugnn`), Reviewed by Mai Văn Hiển (`MaiHien3507`), Edited by Lê Quốc Hưng (`LqHung06`) |
| 08/12/2026 | 2.0 | Upgraded to the PA5 Master Test Plan covering all five required sections plus Section 6 (standard `TC-<UC>-<NN>` and `BUG-<NNN>` templates and PA2 Auth `TC-001`–`TC-011` reuse mapping) and Section 7 (executable Bug Bash cross-feature smoke checklist for `011`, `030`, `040`, `060`, `080`, `090`, `100` and cross-module handoffs). | Trần Nguyễn Công Chung (`itzchugnn`) — [SCRUM-102](https://wikicook.atlassian.net/browse/SCRUM-102) |

---

## 1. Objectives & Scope
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

### 1.1. Testing Objectives
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

This Test Plan governs final verification of **WikiCook** for **PA5-2026** (Part A testing deliverables, Part B live product demo readiness, and Part D final package consistency). Its concrete objectives are to:

1. **Validate All 10 Functional Groups (`010`–`100`):** Confirm that every planned functional group from `010` Authentication through `100` Admin Moderation works end-to-end on the integrated Docker Compose release candidate (`v1.0.0-rc.N`).
2. **Deliver Independent Cross-Tested Functional Coverage (Part A):** Execute at least **5 core use cases × >= 10 manual functional test cases (`>= 50` core cases)** authored and executed by a team member who did not implement the target feature, reviewed by the feature builder, and documented with dated Pass/Fail actual results in `docs/test/test-cases.md` and `docs/test/test-report.md`.
3. **Verify AI Safety, Constraints & Graceful Degradation:** Mandatory functional verification of both AI-powered capabilities — **AI Weekly Meal Planner (`031` / `UC-031-01`)** and **AI Nutrition & Allergen Analysis (`090`)** — checking dietary/allergen constraint adherence, output validation, daily/hourly quota caps, timeout/provider-failure fallbacks, non-blocking recipe publication, and secret/PII isolation.
4. **Verify Cross-Module Integration & Demo Handoffs:** Exercise the full lifecycle handoffs across modules (draft/submit → moderation/publish → search/detail; dietary profile → nutrition/allergens & collections → AI meal plan → shopping list import; Cooking Mode → review/Cooksnap → report → moderation & rating recomputation) plus media persistence across container restarts.
5. **Audit & Refine Spec Kit Generated Tests:** Ensure all previously generated PA3/PA4 automated tests are read, understood, corrected where expectations were stale, extended for missed edge cases, and summarized in a per-feature **"reviewed / refined / added"** audit table in `docs/test/test-report.md`.
6. **Enforce Transparent Defect Traceability:** Link every failed manual or smoke check to a real Jira **`Bug`** ticket (`SCRUM-…`) with complete reproduction steps, retaining fixed bugs in the final report for full auditability.

### 1.2. Testing Scope (In-Scope & Out-of-Scope)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

**In-Scope for PA5:**

- **All 10 Functional Groups (`010/011`, `020`, `030/031`, `040`, `050`, `060`, `070`, `080`, `090`, `100`):** Verified through a combination of automated CI suites, 5 core manual test suites, integrated `090` verification, and the cross-feature smoke checklist.
- **5 Core Manual Functional Suites (`>= 50` cases total in `docs/test/test-cases.md`):**
  - `UC-031-01` Generate AI Weekly Meal Plan (`>= 10` cases, mandatory AI testing — `SCRUM-103`)
  - `UC-010-01` Register Account & Verify Email (`>= 10` cases — `SCRUM-104`)
  - `UC-020-01` Search Recipes by Keyword (`>= 10` cases plus separate vegetarian-filter regression — `SCRUM-105`)
  - `UC-050-01` Launch Full-Screen Cooking Mode (`>= 10` cases — `SCRUM-106`)
  - `UC-070-01` Rate & Review Recipe (`>= 10` cases — `SCRUM-107`)
- **Integrated AI Nutrition Verification (`090`, outside the 50-case core count):** Nutrition per serving, valid vs. implausible LLM output validation, timeout/quota fallback, UI states (loading, available, unavailable), profile-based allergen warnings separated from AI-estimated diet labels (`SCRUM-105`).
- **Cross-Feature Smoke Checklist (`SCRUM-102` / `SCRUM-108`, outside the 50-case core count):** 3–5 targeted smoke checks for each additional functional group (`011`, `030`, `040`, `060`, `080`, `090`, `100`) and critical cross-module handoffs so `docs/test/test-report.md` provides verified runtime evidence for **10/10 functional groups**.
- **Security, RBAC & Data Integrity Checks:** Role boundaries (`Guest`, `Member`, `Contributor`, `Moderator`, `Administrator`), self-moderation prevention (`403 SELF_MODERATION_FORBIDDEN`), Staff report shielding (`403 STAFF_REPORT_RESTRICTED`), Optimistic Concurrency Control (`409 MODERATION_CONFLICT`), append-only `audit_logs` (`0%` PII on `/api/v1/admin/audit-logs`), Flyway clean & out-of-order migrations (`V001`–`V503`), nginx `Content-Security-Policy` headers, and local media volume persistence across container restarts.

**Out-of-Scope for PA5:**

- Distributed high-volume load/stress testing (`> 10,000` concurrent virtual users).
- Physical multi-device hardware lab testing (mobile verification is performed via Chromium/Edge responsive emulation at `360×800` viewport).
- Cloud object storage / CDN cutover (S3/CloudFront): PA5 testing and live demo use the Docker Compose local `media` volume per team integration decision.

### 1.3. Automated vs. Manual Testing Boundary
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

In accordance with **Principle II (Test-First — NON-NEGOTIABLE)** of the WikiCook Constitution (`.specify/memory/constitution.md`), automated suites provide continuous regression protection while manual suites validate end-to-end human usability, live AI behavior, and integrated RC workflows.

```mermaid
flowchart TD
    MAN["Manual Functional, AI Verification & Bug Bash<br/>5 Core UCs (>= 50 cases), 090 Verification, Cross-Feature Smoke on RC"]
    E2E["Automated Browser E2E & Stack Security<br/>Playwright (Desktop 1440x1000 & Phone 360x800, Compose CSP)"]
    INT["Backend Integration & Migration Tests<br/>@SpringBootTest + Testcontainers (PostgreSQL 16 + pgvector) + Flyway"]
    UNIT["Unit & Component Tests<br/>JUnit 5 / Mockito (JaCoCo >= 70% line & branch) & Vitest + RTL"]

    UNIT --> INT
    INT --> E2E
    E2E --> MAN
```

| Testing Layer | Primary Responsibility | Tooling / Gate | What Manual Testing Covers Instead |
| :--- | :--- | :--- | :--- |
| **Backend Unit Tests** | Isolated domain rules, validation, state transitions, fallback logic, exception mapping | JUnit 5, Mockito, AssertJ, JaCoCo (`>= 70%` line & branch) | Cross-service user workflows and real UI error feedback |
| **Backend Integration Tests (`*IT`)** | REST controllers, Spring Security RBAC, SQL/JPA queries, OCC concurrency, Flyway migrations | `@SpringBootTest`, `@AutoConfigureMockMvc`, Testcontainers (`pgvector/pgvector:pg16`), WireMock | Multi-step browser journeys across `web` + `app` + `db` + `mailpit` |
| **Frontend Component Tests** | React rendering, form validation, accessibility attributes, MSW-mocked API states | Vitest (`vitest run`), React Testing Library, jsdom, MSW | Live nginx proxy routing, real backend payloads, and visual layout quality |
| **Browser E2E & Stack Checks** | Scripted browser journeys (meal planner, auth/profile, recipe editor) and Compose nginx CSP headers | Playwright (`npm run e2e`, `E2E_BASE_URL=http://localhost:3000`) | Exploratory Bug Bash, live Gemini provider output review, Mailpit email link handoffs, container restart media persistence, and hardware API fallbacks (Wake Lock / Web Speech) |

---

## 2. Features to be Tested
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

### 2.1. Functional Group Coverage & Ownership Matrix
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

Every functional group (`010`–`100`) is mapped below to its target use cases, cross-testing owner, reviewer (distinct from the tester), Jira tracking key, and test levels.

| Group | Feature Area | Target Use Cases / Verification Focus | Primary Tester | Reviewer(s) | Jira Task | Test Levels |
| :---: | :--- | :--- | :--- | :--- | :---: | :--- |
| **`010`** | User Authentication & RBAC | **`UC-010-01`** Register Account & Verify Email (`>= 10` manual cases: valid signup, duplicate/blocked email, password rules, 24h token expiry, resend & 3 emails/15 min rate limit, login, Google OAuth); plus `SCRUM-100` Google `intent=reauth` & nginx CSP | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) | Mai Văn Hiển (`MaiHien3507`) | `SCRUM-104`, `SCRUM-100` | Unit, Integration (`*IT`), Vitest, Playwright (`csp`, `stack-account`), **Manual Core Suite** |
| **`011`** | User Profile & Dietary Preferences | `UC-011-01`–`UC-011-04`: dietary profile (allergens, excluded ingredients, diet type, servings/time defaults), password change/set, GDPR account closure, avatar upload/serving | Trần Nguyễn Công Chung (`itzchugnn`) / Bug Bash team | Nguyễn Thành Dự (`ThanhDu14`) / Mai Văn Hiển (`MaiHien3507`) | `SCRUM-100`, `SCRUM-102`, `SCRUM-108` | Unit, Integration (`*IT`), Vitest, Playwright, **Smoke Checklist** |
| **`020`** | Recipe Search & Discovery | **`UC-020-01`** Search Recipes by Keyword (`>= 10` manual cases: Vietnamese accented/unaccented keyword, empty state, ordering, pagination, newly published recipe discovery, recipe detail navigation) + separate vegetarian-filter regression | Mai Văn Hiển (`MaiHien3507`) | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) | `SCRUM-105` | Unit, Integration (`*IT`), Vitest, **Manual Core Suite** |
| **`030`** | Manual Weekly Meal Planner | `UC-030-01`–`UC-030-04`: weekly calendar CRUD, manual dish add/edit/remove, serving adjustments, coexistence with AI-generated drafts, desktop & `360px` phone layout | Trần Nguyễn Công Chung (`itzchugnn`) / Bug Bash team | Nguyễn Thành Dự (`ThanhDu14`) | `SCRUM-102`, `SCRUM-108` | Unit, Integration (`*IT`), Vitest, Playwright (`meal-planner`), **Smoke Checklist** |
| **`031`** | AI Weekly Meal Planner (**Mandatory AI**) | **`UC-031-01`** Generate AI Weekly Meal Plan (`>= 10` manual cases: allergy/exclusion/diet/time enforcement, insufficient recipes `422`, provider error/timeout `60s` fallback `AUTO`, malformed AI output recovery, daily platform cap vs. 5/hr user cap, draft confirm/discard, newly published candidate eligibility, live provider & key/PII privacy check) | Lê Quốc Hưng (`LqHung06`) | Nguyễn Thành Dự (`ThanhDu14`) | `SCRUM-103` | Unit, Integration (`*IT`), `wikicook-ai` tests, Vitest, **Manual Core Suite (Mock + Live AI)** |
| **`040`** | Smart Shopping List | `UC-040-01`–`UC-040-03`: meal-plan ingredient import, recipe-detail ingredient import, unit/quantity aggregation, item check-off & persistence | Trần Nguyễn Công Chung (`itzchugnn`) / Bug Bash team | Lê Quốc Hưng (`LqHung06`) / Nguyễn Thành Dự (`ThanhDu14`) | `SCRUM-101`, `SCRUM-102`, `SCRUM-108` | Unit, Integration (`*IT`), Vitest, **Smoke Checklist** |
| **`050`** | Interactive Full-Screen Cooking Mode | **`UC-050-01`** Launch Full-Screen Cooking Mode (`>= 10` manual cases: full-screen launch from recipe detail, step navigation via tap/keyboard/voice, parallel step timers, 60s alarm auto-stop, exit/resume session, Wake Lock & unsupported-browser fallbacks) | Trần Nguyễn Công Chung (`itzchugnn`) | Lê Quốc Hưng (`LqHung06`) | `SCRUM-106` | Vitest (component & timer/alarm logic), **Manual Core Suite** |
| **`060`** | Recipe Contribution & Editor | `UC-060-01`–`UC-060-04`: multi-step wizard, idempotent draft autosave & recovery (active signed-in user), cover upload (`/api/v1/media/{storageKey}`), verified-email submission guard → `PENDING` status (per Standup 01 `S5-SU1-D06`), withdraw/resubmit, My Recipes status view | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) / Trần Nguyễn Công Chung (`itzchugnn`) | Lê Quốc Hưng (`LqHung06`) / Mai Văn Hiển (`MaiHien3507`) | `SCRUM-93`, `SCRUM-94`, `SCRUM-96`, `SCRUM-102`, `SCRUM-108` | Unit, Integration (`*IT`), Vitest, Playwright (`recipe-editor*`), **Smoke Checklist** |
| **`070`** | Community Reviews & Cooksnaps | **`UC-070-01`** Rate & Review Recipe (`>= 10` manual cases: valid review, missing rating, comment length `10`–`2000`, tip `<= 500`, self-review block, duplicate review block, unverified email block, atomic `rating_avg`/`review_count` update without version bump, Cooksnap upload & persistence after `app` container restart) | Nguyễn Thành Dự (`ThanhDu14`) | Trần Nguyễn Công Chung (`itzchugnn`) | `SCRUM-107`, `SCRUM-101` | Unit, Integration (`*IT`), Vitest, **Manual Core Suite** |
| **`080`** | Bookmarks & Custom Collections | `UC-080-01`–`UC-080-04`: one-tap save/unsave on recipe cards and detail page, add to multiple private collections, create/rename/delete custom collections, Saved Recipes view | Trần Nguyễn Công Chung (`itzchugnn`) / Bug Bash team | Mai Văn Hiển (`MaiHien3507`) | `SCRUM-99`, `SCRUM-102`, `SCRUM-108` | Unit, Integration (`*IT`), Vitest, **Smoke Checklist** |
| **`090`** | AI Nutrition & Allergen Analysis (**Mandatory AI**) | `UC-090-01`–`UC-090-04`: async post-commit nutrition calculation per serving, valid vs. implausible LLM output validation, timeout/quota fallback without blocking recipe publication, UI states (loading / available / unavailable), profile-based allergen warnings separated from AI-estimated diet labels | Mai Văn Hiển (`MaiHien3507`) + Bug Bash smoke | Nguyễn Thành Dự (`ThanhDu14`) | `SCRUM-105`, `SCRUM-97`, `SCRUM-98`, `SCRUM-108` | Unit, Integration (`*IT`), Vitest, **Manual AI Verification + Smoke Checklist** |
| **`100`** | Admin Dashboard & Content Moderation | `UC-100-01`–`UC-100-06`: RBAC (`Moderator` vs. `Administrator`), FIFO moderation queue (`AD02`), recipe inspection & cover/step image loading (`AD03`, `SCRUM-129`), approve/reject/request-revision/bulk all-or-nothing, `f_recipe_search_vector` reindexing & `RecipePublishedEvent`, 4-target report triage (`AD05`/`AD06`) + `UC-070-08` rating recomputation, self-moderation & Staff shields, user governance (`AD07`), taxonomy/proposals (`AD08`/`AD11`), featured curation (`AD09`), immutable 0%-PII audit logs (`AD10`) | Nguyễn Đức Duy (`DucDuyNguyen15-IT`) (`SCRUM-96`) & Bug Bash team | Lê Quốc Hưng (`LqHung06`) / Mai Văn Hiển (`MaiHien3507`) | `SCRUM-95`, `SCRUM-96`, `SCRUM-102`, `SCRUM-108`, `SCRUM-129` | Unit, Integration (`*IT`), Vitest, API/UI Smoke (`SCRUM-96`), **Smoke Checklist** |

### 2.2. Cross-Feature Integration & Demo Workflow Smoke Coverage
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

In addition to individual feature checks, the smoke checklist explicitly validates the three independent end-to-end demo workflows and key persistence handoffs on clean Compose data:

| Workflow / Handoff ID | End-to-End Path | Modules Exercised | Observable Pass Evidence |
| :---: | :--- | :---: | :--- |
| **WF-01 (Contribution & Publication)** | Active author saves/recovers draft → uploads cover → verified author submits (`PENDING`) → Moderator inspects cover (`200 image/png`) & approves (`PUBLISHED`) → keyword search finds recipe → public detail opens | `060` → `100` → `020` | Recipe transitions `DRAFT` → `PENDING` → `PUBLISHED`; `search_vector` updated; cover loads at `/api/v1/media/{storageKey}`; public `GET /api/v1/recipes/{id}` returns `200`. |
| **WF-02 (Meal Preparation & AI)** | Member reviews dietary profile → opens recipe detail with nutrition/allergen panel → saves to custom collection → generates & saves AI weekly meal plan → imports meal plan into shopping list | `011` → `090` → `080` → `031` → `040` | Allergens match `011` profile separately from AI diet labels; saved collection persists; AI draft respects profile constraints (or degrades to `AUTO` backup); imported ingredients aggregate in `040`. |
| **WF-03 (Cooking, Review & Moderation)** | Member launches Cooking Mode with timer → submits star rating + Cooksnap photo → restart `app` container & confirm Cooksnap survives → separate user reports review → Moderator hides/restores review → recipe `rating_avg`/`review_count` recomputes without bumping `recipes.version` | `050` → `070` → `100` | Timer & step controls operate cleanly; Cooksnap persists on `media` volume across restart; report resolution updates visible rating summary atomically (`UC-070-08`). |

### 2.3. Standard Test Case & Bug Report Conventions
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

All five testers use the unified manual test case (`TC-<UC>-<NN>`), execution log, and defect (`BUG-<NNN>` linked to live Jira `Bug` key `SCRUM-…`) templates defined in **Section 6**, ensuring consistent structure across `docs/test/test-cases.md` and `docs/test/test-report.md`. See **Section 6.3** for the exact reuse mapping of PA2 Auth cases (`TC-001`–`TC-011`) into PA5 Section 5 (`UC-010-01`), and **Section 7** for the runnable Bug Bash smoke checklist.

---

## 3. Environment & Tools
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

### 3.1. Target Runtime Stack (Docker Compose & Release Candidates)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

All integrated manual testing, Bug Bash execution, and final RC sign-off run against the full stack started from the repository root `docker-compose.yml` (which includes `src/backend/docker-compose.yml`) checked out at an agreed release-candidate tag **`v1.0.0-rc.N`** (or an explicitly recorded commit SHA during early pre-RC execution):

```bash
# Start full stack (db + app + web + mailpit) from repository root
docker compose up -d --build
```

| Service | Image / Build Source | Host Port → Container Port | Health / Endpoint | Persistent Volume / Role |
| :--- | :--- | :---: | :--- | :--- |
| **`web`** | Built from `src/frontend` (`wikicook-web:local`, nginx) | `${WEB_PORT:-3000}:80` | `http://localhost:3000` | Serves production React SPA, reverse-proxies `/api/*`, sets security/CSP headers |
| **`app`** | Built from `src/backend` (`wikicook-app:local`, Spring Boot 3.5 / Java 21) | `${APP_PORT:-8080}:8080` | `http://localhost:8080/actuator/health` | REST API + runs Flyway migrations on startup; mounts volume `media` at `/var/lib/wikicook/media` (Cooksnaps at `/var/lib/wikicook/media/cooksnaps`) |
| **`db`** | `pgvector/pgvector:pg16` (`TZ=Asia/Ho_Chi_Minh`) | `${POSTGRES_PORT:-5432}:5432` | `pg_isready` | PostgreSQL 16 + `pgvector`; mounts volume `pgdata` at `/var/lib/postgresql/data` |
| **`mailpit`** | `axllent/mailpit` | `1025:1025` (SMTP)<br>`8025:8025` (Web UI) | `http://localhost:8025` | Local SMTP sink capturing verification, reset, and moderation notification emails (`WIKICOOK_MAIL_FROM=no-reply@wikicook.local`) |
| **`migrate`** *(optional, profile `tools`)* | `flyway/flyway:11` (`FLYWAY_OUT_OF_ORDER="true"`) | — | `docker compose run --rm migrate` | Standalone Flyway runner using `src/backend/wikicook-db/src/main/resources/db/migration` |

**Mandatory Local Configuration (`src/backend/.env`, git-ignored, modeled on `src/backend/.env.example`):**

- `WIKICOOK_JWT_SECRET` (≥ 32 bytes) and `WIKICOOK_EMAIL_HASH_KEY` (HMAC key) must be set; Compose fails fast if either is missing.
- `WIKICOOK_DEV_STUBS_ENABLED` defaults to `false` and **must remain `false`** for all RC acceptance, security, and manual testing runs.
- `WIKICOOK_PUBLIC_BASE_URL` defaults to `http://localhost:3000` and `WIKICOOK_AUTH_COOKIE_SECURE` defaults to `false` on local HTTP.

### 3.2. Browsers, Viewports & Test Accounts
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

- **Browsers & Viewports:**
  - **Desktop:** Chromium / Google Chrome or Microsoft Edge at desktop viewport (`1440×1000` in Playwright `desktop` project; standard `1366×900` laptop viewport also verified for admin and wizard pages).
  - **Mobile Responsive:** `360×800` viewport (`Pixel 5` profile in Playwright `phone` project) for responsive navigation, Meal Planner, Shopping List, and Cooking Mode checks.
  - **Locale & Timezone:** `vi-VN`, `Asia/Ho_Chi_Minh`.
- **Role-Separated Test Accounts (Zero Hardcoded Production Credentials):**
  - **Bootstrap Administrator:** Created automatically at application startup when `WIKICOOK_BOOTSTRAP_ADMIN_EMAIL` and `WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD` are configured in local `src/backend/.env` and no administrator exists yet.
  - **Moderator, Contributor/Author, Verified Member, Unverified Member & Reporter:** Provisioned as synthetic test accounts per test suite via `POST /api/v1/auth/register` and verified via **Mailpit** (`http://localhost:8025`). Moderator privileges are granted by the Administrator via `PATCH /api/v1/admin/users/{id}/role`. Each demo workflow and manual suite uses distinct accounts so sessions and rate-limit windows do not interfere.
  - **Google OAuth (optional):** When `WIKICOOK_GOOGLE_CLIENT_ID` and `WIKICOOK_GOOGLE_CLIENT_SECRET` are empty, Google Sign-In safely redirects back to `/login` with a notice without affecting email sign-in; live OAuth/re-auth checks use a team-authorized test OAuth client per `docs/test/google-real-client-guide.md`.

### 3.3. AI Execution Modes (`WIKICOOK_AI_MODE`)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

Every AI test execution (`031` and `090`) must explicitly record the active `WIKICOOK_AI_MODE` value defined in `src/backend/.env.example`, `src/backend/docker-compose.yml`, and `AiClientConfig`:

| `WIKICOOK_AI_MODE` | Behavior | Target Test Scenarios |
| :---: | :--- | :--- |
| **`mock`** *(Compose default)* | Deterministic mock LLM & embedding clients; requires no external API key and consumes no real provider quota. | Reproducible functional, boundary, validation, `422` shortage, quota-counter, and confirmation persistence checks in `UC-031-01` and `090`. |
| **`offline`** | Disables external provider calls completely so every planner generation triggers the `AUTO` backup draft path (`SC-002a`). | Deterministic verification of provider-unavailable fallback, UI degradation notices, and non-blocking publication without touching live quota. |
| **`live`** | Calls the real Gemini API using a server-side `WIKICOOK_AI_API_KEY` (stored only in git-ignored `.env`; startup fails fast if missing). Subject to `WIKICOOK_AI_DAILY_CAP_TOTAL` (default `100`, split 70/30 between meal planner and nutrition, reset at `00:00` Vietnam time). | Mandatory real-provider checks: `UC-031-01` live plan generation constraint validation (`TC-UC-031-01-02`) and key/PII privacy check (`TC-UC-031-01-14`), plus `090` live nutrition estimation verification (`SCRUM-105`). If provider quota or network is unavailable, mark live cases `Blocked` and evaluate resilience via `offline`/stub fallback cases. |

*Note:* Controlled fault injection (WireMock / test stubs / local fault proxy) is used alongside `mock` and `offline` modes to deterministically test malformed JSON outputs, disallowed recipe IDs, and timeouts exceeding the 60-second generation budget.

### 3.4. Testing & Quality Assurance Toolchain
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Category | Tools & Commands in Repository | Purpose / Quality Gate |
| :--- | :--- | :--- |
| **Backend Unit & Integration** | Java 21, Maven (`mvn -B -f src/backend/pom.xml verify`), JUnit 5, Mockito, AssertJ, Spring Boot Test, WireMock, **Testcontainers (`pgvector/pgvector:pg16`)**, Flyway 11 | Runs Surefire (`*Test`) and Failsafe (`*IT`) against real PostgreSQL 16 (H2 in-memory substitution is strictly prohibited by Constitution). |
| **Backend Coverage Gate** | JaCoCo (`jacoco-maven-plugin`) | Enforces **`>= 70%` line and branch coverage** on the module bundle and enforced backend `service` packages during `mvn verify`. |
| **Frontend Unit & Build** | Node.js `>= 22`, Vitest (`npm test` → `vitest run`), React Testing Library, jsdom, MSW, ESLint (`npm run lint`), TypeScript + Vite (`npm run build` → `tsc -b && vite build`) | Verifies UI component behavior, validation, accessibility, `0` lint errors, and clean production bundling. |
| **Browser E2E & Stack Security** | Playwright (`src/frontend/playwright.config.ts`): `npm run e2e` (Vite port `5175` with faked APIs) and `E2E_BASE_URL=http://localhost:3000 npx playwright test csp` (Compose nginx stack) | Automates multi-viewport (`desktop` `1440×1000`, `phone` `360×800`) UI journeys and verifies live nginx `Content-Security-Policy` headers (`e2e/csp.spec.ts`, `e2e/stack-account.spec.ts`). |
| **Defect & Traceability** | Jira `SCRUM` project (`Bug` issue type enabled `01/12/2026`), GitHub PRs, `docs/test/test-cases.md`, `docs/test/test-report.md` | Tracks all failed cases to real `SCRUM-…` Bug keys, fix PRs, and retest evidence. |

---

## 4. Schedule & Responsibilities
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

### 4.1. Sprint 5 Testing Milestones & Control Gates
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

Dates below reflect the team's internal Sprint 5 schedule recorded in `docs/management/reports/sprint-05/sprint-05-report.md` (Jira Sprint 5 active from `01/12/2026 14:43 ICT` with scheduled Jira end `11/12/2026 15:11 ICT`, and internal closeout through `13/12/2026`). Official Moodle submission and live demo dates remain separate until confirmed by the TA.

| Date (ICT) | Milestone / Gate | Testing & QA Activities | Owner(s) |
| :--- | :--- | :--- | :--- |
| **30/11 – 02/12/2026** | Sprint 5 Planning (held `01/12, 18:01–19:23`) & Test Plan Kickoff | Confirmed 10-group scope, 5 core cross-tested UCs + `090`, `TC-<UC>-<NN>` / `BUG-<NNN>` rules; enabled Jira `Bug` issue type (`01/12`); drafted PA5 Test Plan (`SCRUM-102`). | Lê Quốc Hưng, Trần Nguyễn Công Chung |
| **02/12/2026, 22:00** | **Gate 1 — Contract Freeze** | Reviewed OpenAPI contracts for `060`, `080`, `090`, recipe detail, shopping import, and `100` publication events so manual test expectations match final endpoints. | Mai Văn Hiển (`SCRUM-110`), all builders |
| **03 – 04/12/2026** | Standup 01 (held `03/12, 19:30–21:00`) & Early Smoke | Agreed canonical `PENDING` recipe status (`S5-SU1-D06`), `060` draft/submit rules, and non-blocking `090` processing; ran early `draft → submit → approve → search → detail` smoke (`SCRUM-96`) and started early manual test execution on suitable builds. | Nguyễn Đức Duy, Trần Nguyễn Công Chung, all testers |
| **05/12/2026** | Core Test Case Design Target | Completed initial authoring of `>= 50` core manual cases (`SCRUM-103`–`SCRUM-107`) and Spec Kit generated-test source review tables; PDF export dry run. | All 5 members |
| **06/12/2026** | **Gate 2 — Integration Day** | Feature builders review all drafted core test cases; run all three demo workflows on clean Compose seed data and record open integration defects. | Nguyễn Thành Dự, all builders & testers |
| **08/12/2026, 22:00 / 23:59** | Standup 02 & **Gate 3 — Code Freeze (`23:59`)** | Check demo readiness, `>= 50` case progress, `090` verification, and open defects. After `23:59`, only fixes linked to real Jira `Bug` tickets are merged. | Lê Quốc Hưng, Trần Nguyễn Công Chung, whole team |
| **09 – 10/12/2026** | RC Tagging (`v1.0.0-rc.1`), **Bug Bash (`09/12, 20:00–22:00`)** & Rehearsal 1 (`10/12`) | Nguyễn Thành Dự tags `v1.0.0-rc.1` (`09/12`, `SCRUM-101`). All 5 members execute the cross-feature smoke checklist on `rc.1` (testing features they did not build) and log defects as Jira `Bug` issues (`SCRUM-108`). Fix Critical/High bugs and tag `v1.0.0-rc.2` as needed. | Nguyễn Thành Dự, Trần Nguyễn Công Chung, whole team |
| **11/12/2026** | **Gate 4 — Internal Ready Gate** & Review/Retro (`20:00`) | Confirm all 5 core suites, `090` verification, and smoke results on the final RC; retest failed cases and affected regressions; finalize `docs/test/test-cases.md` and `docs/test/test-report.md` (`SCRUM-108`); dry-run ZIP/PDF packaging. | Trần Nguyễn Công Chung, all testers, Lê Quốc Hưng |
| **12 – 13/12/2026** | Final QA Audit, Rehearsal 2 (`12/12`) & Package Freeze | Execute Final QA Audit (`SCRUM-116`) on the exact `PA5-Group05.zip` archive and clean-data RC demo; finalize packaging (`SCRUM-117`). Rehearsal 3 runs the evening before the official course demo. | Trần Nguyễn Công Chung, Nguyễn Thành Dự, Nguyễn Đức Duy |

### 4.2. Team Testing & QA Responsibilities
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Team Member | Testing & QA Ownership in PA5 | Assigned Reviewer(s) | Jira Key(s) |
| :--- | :--- | :--- | :---: |
| **Trần Nguyễn Công Chung** (`itzchugnn`) — *QA Lead* | Author PA5 Master Test Plan & Smoke Checklist; author & execute `UC-050-01` (`>= 10` cases); lead Bug Bash (`09/12`), triage defects, and consolidate `docs/test/test-report.md` (Execution Log, Bug Report, per-feature Test Summary, Spec Kit review table); review `UC-070-01` cases; execute Final QA Audit on `PA5-Group05.zip`. | Nguyễn Thành Dự (`102`), Lê Quốc Hưng (`106`, `116`), Nguyễn Đức Duy (`108`) | `SCRUM-102`, `SCRUM-106`, `SCRUM-108`, `SCRUM-116` |
| **Lê Quốc Hưng** (`LqHung06`) — *PM & Scrum Master* | Author & execute `UC-031-01` AI Weekly Meal Plan (`>= 10` cases, mock + live AI) and review `031` Spec Kit tests; review `UC-050-01` cases and `SCRUM-116` QA audit; track Jira sprint health and Bug Bash follow-ups. | Nguyễn Thành Dự (`103`) | `SCRUM-103` |
| **Nguyễn Đức Duy** (`DucDuyNguyen15-IT`) — *Product Owner* | Author & execute `UC-010-01` Register Account & Verify Email (`>= 10` cases) and review `010` Spec Kit tests; validate integrated Admin UI & `060` contribution flow (`SCRUM-96`); review `UC-020-01` cases and consolidated `test-report.md` (`SCRUM-108`). | Mai Văn Hiển (`104`), Lê Quốc Hưng (`96`) | `SCRUM-104`, `SCRUM-96` |
| **Mai Văn Hiển** (`MaiHien3507`) — *Tech Lead & Architect* | Author & execute `UC-020-01` Search Recipes (`>= 10` cases + vegetarian-filter regression) and verify integrated `090` AI Nutrition & Allergens; review `020`/`090` Spec Kit tests; review `UC-010-01` cases (`SCRUM-104`) and `SCRUM-101` Compose/RC setup. | Nguyễn Đức Duy (`020`), Nguyễn Thành Dự (`090`) | `SCRUM-105` |
| **Nguyễn Thành Dự** (`ThanhDu14`) — *DevOps & Release Lead* | Author & execute `UC-070-01` Rate & Review Recipe (`>= 10` cases) and review `070` Spec Kit tests; maintain clean Compose seed fixtures, Cooksnap restart regression, and `v1.0.0-rc.N` tags (`SCRUM-101`); review `SCRUM-102` Test Plan, `UC-031-01` cases (`SCRUM-103`), and `090` verification (`SCRUM-105`). | Trần Nguyễn Công Chung (`107`), Mai Văn Hiển (`101`) | `SCRUM-107`, `SCRUM-101` |

---

## 5. Entry & Exit Criteria
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

### 5.1. Entry Criteria (Early Execution & RC Confirmation)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

WikiCook uses a **two-stage execution model** so defects are caught early without blocking testing until the final RC tag, while requiring formal RC confirmation before sign-off:

1. **Stage 1 — Early Execution (Pre-RC, on feature or `main` builds):** Permitted for any use case as soon as:
   - The target feature build and required seed/fixture data are runnable on Docker Compose or an approved local environment.
   - The manual test cases (`TC-<UC>-<NN>`) have been written with clear preconditions, steps, and expected results and reviewed by the feature builder.
   - Automated unit/integration/Vitest checks for the feature pass in CI.
   - The tester records the exact commit SHA, execution date, environment, and `WIKICOOK_AI_MODE`, explicitly marking the run as **pre-RC early evidence**.
2. **Stage 2 — RC Confirmation & Bug Bash (`v1.0.0-rc.N`):** Required before final Part A/B sign-off:
   - **Code Freeze (`Gate 3`)** is in effect; only bug-fix PRs linked to Jira `Bug` tickets are merged onto the release line.
   - A tagged Release Candidate (`v1.0.0-rc.1`, or subsequent `v1.0.0-rc.N` after fixes) is deployed from root `docker-compose.yml` with `db`, `app`, `web`, and `mailpit` all healthy and `WIKICOOK_DEV_STUBS_ENABLED=false`.
   - Flyway migrations apply cleanly on a fresh database (and upgrade cleanly from the prior PA4 baseline where applicable).
   - Clean seed fixtures and role-separated synthetic accounts are loaded and documented for reproducible reset.
   - `WIKICOOK_AI_MODE` is configured per test target (`mock`/`offline` for deterministic cases; team-authorized `live` key with available quota for designated live AI checks).

### 5.2. Defect Severity, Jira Linkage & Retest Policy
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Severity | Definition | Release Impact |
| :---: | :--- | :--- |
| **Critical** | Application crash, startup/migration failure, data loss/corruption, broken authentication/RBAC bypass, leaked API key/PII, or allergen safety violation in AI output. | **Release Blocker** — must be fixed, retested, and verified on a new RC tag before exit. |
| **High** | Core functional requirement or demo workflow fails with no acceptable workaround (e.g., broken recipe media URLs returning `401`, inability to publish/search/review, failed AI fallback). | **Release Blocker** — must be fixed, retested, and verified on a new RC tag before exit. |
| **Medium** | Non-blocking functional defect or cross-browser edge issue with a documented workaround that does not break core demo flows or safety invariants. | Must be logged as a Jira `Bug`; fix if time permits before Ready Gate, otherwise document openly as a known issue. |
| **Low** | Minor visual/copy alignment, spacing polish, or non-critical usability suggestion. | Logged for tracking; may be deferred with documentation. |

**Mandatory Defect & Retest Rules:**

- **100% Fail-to-Bug Linkage:** Every test case with a `Fail` result MUST reference at least one real Jira **`Bug`** issue key (`SCRUM-…`) in `docs/test/test-report.md` (alongside internal `BUG-<NNN>`), complete with reproduction steps, expected vs. actual result, severity, status, and fix PR.
- **No Erasing Fixed Defects:** Bugs discovered during early runs or Bug Bash and later fixed MUST remain in the Bug Report with status `Fixed` / `Verified` and both the initial `Fail` and retest `Pass` runs recorded.
- **Targeted Retest & Regression:** Whenever a bug fix lands on `v1.0.0-rc.2+`, the tester re-executes every originally failed test case plus any impacted handoff/regression flows and logs the new RC tag, date, and actual result.

### 5.3. Exit Criteria (PA5 Sign-Off Gate)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

Testing for PA5 (`SCRUM-102`–`SCRUM-108`) is complete and ready for Final QA Audit (`SCRUM-116`) and submission packaging (`SCRUM-117`) only when **all** of the following criteria are met:

1. **Full Execution Confirmed on Final RC:** All **5 core manual suites** (`>= 10` cases each, `>= 50` total), **integrated `090` AI nutrition verification**, and the **cross-feature smoke checklist** covering **10/10 functional groups** have confirmed results recorded against the final submitted RC tag (`v1.0.0-rc.N`), with date, tag/SHA, AI mode, Pass/Fail/Blocked status, and actual result for every case.
2. **Zero Open Critical or High Defects:** **0 Critical** and **0 High** Jira `Bug` issues remain open against the final RC tag. Any open Medium/Low defects are documented with severity, owner, and impact in `docs/test/test-report.md`.
3. **Complete Bug Traceability:** Every `Fail` entry (including historical failures later resolved) is linked to a real Jira `Bug` key (`SCRUM-…`) with full reproduction details and retest evidence.
4. **Spec Kit Generated Tests Audited:** The per-feature **"reviewed / refined / added"** audit matrix for PA3/PA4 generated tests is complete in `docs/test/test-report.md`.
5. **Automated CI Quality Gates Green:** On the final RC commit, backend `mvn -B -f src/backend/pom.xml verify` passes with **0 failures/errors** and JaCoCo coverage checks (`>= 70%` line & branch) satisfied; frontend `npm run lint` (`0` errors), `npm test` (Vitest), `npm run build` (`tsc -b && vite build`), and applicable Playwright suites pass.
6. **Demo & Package Readiness Verified:** All three independent PA5 demo workflows pass end-to-end from clean seed data on the RC Compose stack, and the Final QA Audit (`SCRUM-116`) verifies English consistency, 3-tier attribution headers, Mermaid rendering, and clean `PA5-Group05.zip` contents.

---

## 6. Standard Templates & PA2 Reuse
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

### 6.1. Standard Manual Test Case & Execution Log Templates (`TC-<UC>-<NN>`)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

Every PA5 core manual suite in `docs/test/test-cases.md` (matching the live structure of Sections 4 and 5) follows the exact two-table layout below.

**Manual Test Case Design Table (`TC-<UC>-<NN>`):**

| Test ID | Preconditions and inputs | Steps | Expected result | Traceability |
| --- | --- | --- | --- | --- |
| `TC-<UC>-<NN>` | Signed-in role/account fixture, seed state, viewport/client, AI mode (if applicable), and exact input payload | Numbered or sequential observable actions performed in the browser or API client | Concrete HTTP status/error code, visible UI text/state, persisted DB/volume outcome, and negative side-effect checks | UC Basic/Alternative Flow, US/FR/NFR IDs |

**Execution Log Table (one row per run per build; append a new row on retest without deleting the original Fail row):**

| Test case ID | Execution date | Build tag / SHA | Test environment / fixture | Tester / AI mode | Status | Actual result | Redacted evidence | Jira Bug key | Retest of |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `TC-<UC>-<NN>` | `DD/MM/YYYY` | `v1.0.0-rc.N` or `<short-sha>` | Browser + viewport (or API client) and fixture alias | Tester name; `mock` / `offline` / `live` (or `N/A`) | `Pass` / `Fail` / `Blocked` / `Not Run` | Observed status code, UI message, and state | Redacted Mailpit ID, response code, or screenshot ref (never raw tokens, passwords, or API keys) | `SCRUM-…` (mandatory if `Fail`) | Original failed run date/SHA (if retest) |

### 6.2. Standard Bug Report Template (`BUG-<NNN>`)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

Every failed manual test case, `090` verification failure, or Bug Bash smoke failure is recorded in `docs/test/test-report.md` using the schema below and linked to a live Jira **`Bug`** issue (`SCRUM-…`):

| Bug ID | Jira Key | Linked Test Case(s) | Feature / Group | Severity | Summary | Reproduction Steps | Expected vs. Actual Result | Build Tag / SHA | Status | Fix PR |
| :---: | :---: | :--- | :---: | :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| `BUG-001` | `SCRUM-…` | `TC-…` or `SMK-…` | `010`–`100` | `Critical` / `High` / `Medium` / `Low` | Short defect summary | 1. Setup/account<br>2. Action<br>3. Trigger | **Expected:** …<br>**Actual:** … | `v1.0.0-rc.1` / `<sha>` | `Open` / `Fixed` / `Verified` / `Deferred` | `#PR` (or `—`) |

*Recording rule:* Fixed bugs remain in the Bug Report with status updated to `Fixed` or `Verified` after retest on the updated RC tag; never delete resolved defects from the historical record.

### 6.3. PA2 Auth Test Cases (`TC-001`–`TC-011`) Reuse Mapping to PA5 Section 5 (`UC-010-01`)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

Section 2 of `docs/test/test-cases.md` contains the original 11 PA2 authentication and RBAC baseline cases (`TC-001`–`TC-011`). The table below traces how each PA2 case is reused, expanded, or delegated in PA5 without duplicating effort or losing coverage.

| PA2 ID | PA2 Title | PA5 Disposition | Mapped PA5 Case(s) / Coverage | Technical Alignment Notes |
| :---: | :--- | :---: | :--- | :--- |
| **`TC-001`** | Valid Email/Password Registration | **Reused & Expanded** | `TC-UC-010-01-01`, `05`–`10`, `23`, `24` | Expanded to verify `201` response (`verificationEmailSent=true`), 24h expiry, Mailpit `/verify-email#token=` link, no session cookie before verification, BCrypt/SHA-256 storage, and `360px` keyboard accessibility. |
| **`TC-002`** | Duplicate Email Registration Prevention | **Reused & Expanded** | `TC-UC-010-01-03`, `04`, `12` | Retains `409 EMAIL_TAKEN` on trimmed/lowercased email and adds parallel double-submit and UI sign-in/reset link verification (`G-010-03`). |
| **`TC-003`** | Account Activation Flow (Email Verification) | **Reused & Expanded** | `TC-UC-010-01-02`, `13`, `17`, `18`, `19` | Covers `POST /api/v1/auth/verification/confirm`, fragment cleanup, resend replacement, expired (`410 TOKEN_EXPIRED`) and tampered (`410 TOKEN_INVALID`) links, and `403 EMAIL_NOT_VERIFIED` posting guard (`G-010-01`, `G-010-04`, `G-010-06`). |
| **`TC-004`** | Standard Authentication (Sign-In) | **Post-Step & Automated CI** | `TC-UC-010-01-02`, `06`; `SignInIT`, `auth-profile.spec.ts` | Sign-in belongs to `UC-010-02`; exercised as the post-verification login check in `UC-010-01` and automated CI suites. |
| **`TC-005`** | Invalid Credentials & Privacy | **Post-Step & Automated CI** | `TC-UC-010-01-06`; `SignInIT` | Generic credential-error check without account enumeration is retained in automated CI (`UC-010-02`) and password-space check (`TC-UC-010-01-06`). |
| **`TC-006`** | "Remember Me" Lifespan Validation | **Automated CI (`UC-010-02`)** | `SessionIT`, `RefreshTokenIT` | Outside `UC-010-01` registration scope; retained under automated backend session integration tests. |
| **`TC-007`** | Brute-Force Account Lockout | **Automated CI (`UC-010-02`)** | `SignInLockoutIT` | Outside `UC-010-01` registration scope; retained under automated lockout integration tests. |
| **`TC-008`** | Password Reset via Single-Use Token | **Automated CI (`UC-010-03`)** | `PasswordResetIT`; cross-checked in `TC-UC-010-01-04` | Full reset flow is verified by automated CI; duplicate-email reset link is checked in `TC-UC-010-01-04`. |
| **`TC-009`** | Google OAuth Sign-In & Linking | **Partially Reused** | `TC-UC-010-01-21` (`UC-010-04`); `reauth-email.spec.ts` | Google registration entry point and graceful unavailable fallback tested in `TC-UC-010-01-21`; live OAuth/re-auth covered under `SCRUM-100` (`google-real-client-guide.md`). |
| **`TC-010`** | Role-Based Privilege Enforcement (RBAC) | **Smoke & Automated CI** | `SMK-100-01`; `PermissionMatrixIT`, `Admin*IT` | Role matrix across Guest/Member/Contributor/Moderator/Administrator and last-admin protection verified in automated CI and Admin smoke `SMK-100-01`. |
| **`TC-011`** | Outbound Email Rate Limiting (3 / 15 min) | **Reused & Expanded** | `TC-UC-010-01-14`, `15`, `16`; `EmailRequestLimiterIT` | Covers `429 EMAIL_RATE_LIMITED` + `Retry-After` on 4th request in 15 min, registration-when-exhausted (`201` with `verificationEmailSent=false`), and neutral `202` for unknown emails. *(Note: implemented via database-backed `EmailRequestLimiter`, superseding the PA2 draft note mentioning Redis.)* |

---

## 7. Cross-Feature Smoke Checklist (Bug Bash — 09/12/2026)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

This smoke checklist complements the 50+ core manual test cases (`UC-031-01`, `UC-010-01`, `UC-020-01`, `UC-050-01`, `UC-070-01`) and `090` verification (`SCRUM-105`). During the **09/12/2026 Bug Bash (20:00–22:00 ICT)** on **`v1.0.0-rc.1`** (and subsequent RC retests), testers run checks on features they did **not** build, recording Pass/Fail and opening a Jira `Bug` (`SCRUM-…`) for every failure.

### 7.1. Feature `011` — User Profile & Dietary Preferences
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Spec / US | Route / Endpoint | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- | :--- |
| **`SMK-011-01`** | `011` US1, US5 | `/profile/dietary` | Sign in as a verified Member; select an allergen, add an excluded ingredient from catalogue suggestions, set diet type, default servings, and max time; save and reload. | Changes persist after reload; non-catalogue free text cannot be added as an excluded ingredient; saved defaults appear when opening AI planner options. |
| **`SMK-011-02`** | `011` US2 | `/profile/edit`, `/profiles/:id` | Update display name and bio, upload a valid avatar image (`POST /api/v1/me/profile`), then open `/profiles/:id` in a guest (signed-out) window. | Updated profile fields and avatar (`/api/v1/media/avatars/*`) render with HTTP `200` for guests without leaking email or private dietary rules. |
| **`SMK-011-03`** | `011` US3 (`SCRUM-100`) | `/profile/security` | Complete re-authentication and change password for an email-password account (or set first password on a Google-only account); sign out and sign in with the new password. | Old password is rejected (`401`), new password succeeds (`200`), and re-auth gate blocks unverified changes. |
| **`SMK-011-04`** | `011` US4 (`SCRUM-100`) | `/profile/delete`, `/goodbye` | Using a disposable synthetic Member account, complete account deletion with re-authentication confirmation. | User lands on `/goodbye`, previous session receives `401` on protected endpoints, and deleted account cannot sign in again. |

### 7.2. Feature `030` — Weekly Meal Planner (Manual)
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Spec / US | Route / Endpoint | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- | :--- |
| **`SMK-030-01`** | `030` US1 | `/meal-planner` | Open `/meal-planner` as a Member, add a published recipe to an empty weekday meal slot, change servings, and reload the page. | Dish remains assigned to the chosen date/meal with the saved servings after full page reload. |
| **`SMK-030-02`** | `030` US2 | `/recipes/:id` → `/meal-planner` | Open a published recipe detail page, trigger "Add to meal plan", choose a target day and meal, then open `/meal-planner`. | Recipe appears in the selected slot without overwriting other existing meals in the week. |
| **`SMK-030-03`** | `030` US3, US4 | `/meal-planner` | Move or replace an existing planned dish, delete another dish, and switch to the following empty week. | Slot mutations persist cleanly and week navigation updates dates without losing prior week data. |
| **`SMK-030-04`** | `030` US7 | `/meal-planner` (`360×800`) | Inspect `/meal-planner` at `360×800` phone viewport; add and remove a dish. | All controls are reachable, no horizontal overflow occurs, and calendar navigation remains usable on narrow screens. |

### 7.3. Feature `040` — Smart Shopping List
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Spec / US | Route / Endpoint | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- | :--- |
| **`SMK-040-01`** | `040` US1, US3 | `/shopping-list` | Add a custom shopping item, toggle purchased checkboxes across aisle groups, and reload `/shopping-list`. | Custom item and checked states persist cleanly across reloads under appropriate aisle groupings. |
| **`SMK-040-02`** | `040` US2 (`SCRUM-101`) | `/meal-planner` → `/shopping-list` | From a populated weekly meal plan containing two recipes sharing an ingredient, import the week into Shopping List. | Shared ingredients deduplicate and aggregate quantities accurately instead of duplicating raw lines. |
| **`SMK-040-03`** | `040` US2 (`SCRUM-101`) | `/recipes/:id` → `/shopping-list` | Open a newly published recipe on `/recipes/:id` and add its ingredients to Shopping List. | Real catalogue ingredients from the `060` recipe appear in `/shopping-list` (confirming real recipe import adapter, not mock seed data). |
| **`SMK-040-04`** | `040` US4 | `/shopping-list`, `/shopping-list/history` | Switch browser DevTools to Offline, toggle two checklist items, restore Online, and navigate to `/shopping-list/history` and back. | Offline toggles work immediately without crashing or showing a session-expired blocking modal; state remains intact after reconnect. |

### 7.4. Feature `060` — Recipe Contribution & Editor
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Spec / US | Route / Endpoint | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- | :--- |
| **`SMK-060-01`** | `060` US1, US2 | `/recipes/new`, `/recipes/:id/edit` | As an active signed-in user, fill general info, pick ingredients (testing Vietnamese unaccented suggestion), add steps, upload a valid PNG/JPEG cover (`POST /api/v1/recipes/{id}/cover`), then reload the browser. | Draft autosaves and restores all fields and cover preview (`/api/v1/media/{storageKey}`) after reload without creating duplicate drafts. |
| **`SMK-060-02`** | `060` US1 (`S5-SU1-D03`) | `/recipes/new` | As an active **unverified** Member, save a complete draft and attempt to click Submit for Review. | Draft save succeeds (`200`/`201`), while submission is rejected by the server with `403 EMAIL_NOT_VERIFIED` and recipe stays `DRAFT`. |
| **`SMK-060-03`** | `060` US1, US4 (`S5-SU1-D06`) | `/recipes/new`, `/me/recipes`, `/recipes/:id` | As a verified author, submit a complete recipe; check `/me/recipes`, then request `GET /api/v1/recipes/{id}` as a guest. | Recipe transitions to `PENDING`, appears in `/me/recipes` under Pending, and returns `404` to unauthenticated guests while still `PENDING`. |
| **`SMK-060-04`** | `060` US3 | `/me/recipes`, `/recipes/:id/edit` | After a Moderator requests revision (`REVISION_REQUESTED`) or rejects (`REJECTED`) a submission with a note, open `/me/recipes`, edit the recipe, and resubmit. | Moderator feedback message is visible on `/me/recipes`; edited recipe resubmits cleanly to `PENDING` and reappears in the moderation queue (`resubmitted = true`). |

### 7.5. Feature `080` — Bookmarks & Custom Collections
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Spec / US | Route / Endpoint | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- | :--- |
| **`SMK-080-01`** | `080` US1 | `/search`, `/recipes/:id` | As a signed-in Member, tap the Save/Bookmark button on a recipe card or `/recipes/:id`, reload, then unsave. | Saved state persists in the default Favorites collection across reloads and toggles off cleanly on unsave. |
| **`SMK-080-02`** | `080` US2, US3 | `/recipes/:id` (collection dialog) | Create a new private collection (e.g., `Weekend Meals`) and assign one published recipe to both Favorites and the new collection. | Recipe appears in both collections with accurate item counts; duplicate collection names are validated cleanly. |
| **`SMK-080-03`** | `080` US3, US4 | Saved / Collections view | Rename the custom collection, verify the updated title, then delete the custom collection. | Renaming persists; deleting removes only the custom collection without deleting the underlying recipes or breaking Favorites. |
| **`SMK-080-04`** | `080` US5 | Saved / Collections view | After an Administrator/Moderator archives a saved recipe (`ARCHIVED`), open the collection containing it. | Collection renders cleanly with an unavailable indicator/handling rather than throwing a `404`/`500` page crash. |

### 7.6. Feature `090` — AI Nutrition & Allergen Analysis
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Spec / US | Route / Endpoint | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- | :--- |
| **`SMK-090-01`** | `090` US1 | `/recipes/:id` | Open a published recipe with completed nutrition estimation on `/recipes/:id`. | Per-serving kcal, protein, carbohydrate, and fat render along with the AI badge and explicit reference-only disclaimer. |
| **`SMK-090-02`** | `090` US2 (`S5-SU1-D05`) | `/admin/moderation/:id` → `/recipes/:id` | With `WIKICOOK_AI_MODE=offline` (or exhausted nutrition quota), approve a pending recipe and open its detail page. | Recipe still publishes (`PUBLISHED`, HTTP `200`); nutrition panel displays a clean unavailable/pending state without breaking the detail page. |
| **`SMK-090-03`** | `090` US4 | `/profile/dietary` → `/recipes/:id` | Sign in as a Member whose `011` profile declares an allergen present in a published recipe, then open `/recipes/:id`. | Catalogue-based allergen warning highlights the matched allergen **separately** from AI-estimated dietary labels. |
| **`SMK-090-04`** | `090` US3, US7 | `/admin/nutrition` | Inspect `/admin/nutrition` as an Administrator vs. a Moderator; verify implausible AI payload handling via automated/stubbed check. | Administrator accesses `/admin/nutrition` (recalculate/hide controls if mounted); Moderator receives `/access-denied`; implausible values are never displayed to members. |

### 7.7. Feature `100` — Admin Dashboard & Content Moderation
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Spec / US | Route / Endpoint | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- | :--- |
| **`SMK-100-01`** | `100` US1–US6 | `/admin/*` | Attempt `/admin` as Member/Contributor; attempt `/admin/moderation` and `/admin/taxonomy` as Moderator; open all 9 sidebar items as Administrator. | Member/Contributor redirected to `/access-denied` (`403`); Moderator sees moderation/reports/proposals/users only (`403` on Admin-only routes); Administrator accesses all routes. |
| **`SMK-100-02`** | `100` US1 (`SCRUM-129`) | `/admin/moderation`, `/admin/moderation/:id` | Inspect a `060`-submitted recipe with uploaded cover on `AD02` and `AD03`; check own-submission lock and stale-version conflict (`expectedVersion`). | Cover image URL uses `/api/v1/media/{storageKey}` and loads with HTTP `200` (`image/png`/`image/jpeg`); own recipe checkbox/actions are blocked (`403 SELF_MODERATION_FORBIDDEN`); stale approve returns `409 MODERATION_CONFLICT`. |
| **`SMK-100-03`** | `100` US2 (`SCRUM-95`) | `/admin/reports`, `/admin/reports/:id` | Check a recipe report and a Staff-targeted report as Moderator and as Administrator, plus Administrator resolving a report on own content. | Recipe cover loads (`200`); Cooksnap loads via `/api/v1/media/cooksnaps/*`; Moderator is blocked from Staff reports (`403 STAFF_REPORT_RESTRICTED`); Administrator self-resolution returns `403 SELF_MODERATION_FORBIDDEN`. |
| **`SMK-100-04`** | `100` US4, US5 | `/admin/ingredient-proposals`, `/admin/taxonomy`, `/admin/featured` | Resolve a proposed ingredient (`AD11`), try deleting a referenced taxonomy item (`AD08`), and pin/reorder featured recipes (`AD09`). | Approved/merged proposal updates catalogue; deleting referenced taxonomy returns `422 TAXONOMY_IN_USE`; pinned recipes appear in order on `GET /api/v1/recipes/featured`. |
| **`SMK-100-05`** | `100` US6 (`010 NFR-009`) | `/admin`, `/admin/audit-logs` | Open `AD01` dashboard KPIs and `AD10` audit logs after moderation/featured actions; inspect `GET /api/v1/admin/audit-logs` JSON payload. | KPI counts and audit entries reflect recent actions; `audit-logs` payload contains zero PII (emails/display names) and exposes no edit/delete controls. |

### 7.8. End-to-End Cross-Module Handoff Smoke
*Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Trần Nguyễn Công Chung (itzchugnn)*

| Smoke ID | Cross-Module Chain | Steps to Execute | Expected Pass Criteria |
| :---: | :---: | :--- | :--- |
| **`SMK-INT-01`** | `060` → `100` → `020` → detail | Verified author creates draft with cover on `/recipes/new` and submits (`PENDING`) → Moderator inspects cover and approves on `/admin/moderation/:id` → Guest searches recipe title on `/search` and opens `/recipes/:id`. | Submission appears in `AD02`/`AD03` with valid cover (`200`); approval updates `search_vector` (`f_recipe_search_vector`) and publishes; guest finds recipe via keyword search and opens complete detail page. |
| **`SMK-INT-02`** | `011` → `090` → `080` → `031` → `040` | Member configures allergy/diet on `/profile/dietary` → checks allergen warning & nutrition on `/recipes/:id` → saves recipe to a collection → generates & saves AI weekly plan on `/meal-planner` → imports week to `/shopping-list`. | Allergens match `011` profile; collection saves cleanly; AI plan enforces dietary/allergy constraints (or `AUTO` backup when offline); imported ingredients aggregate in `/shopping-list`. |
| **`SMK-INT-03`** | `050` → `070` → `100` | Member launches `/cooking/:recipeId` and runs a step timer → submits rating + Cooksnap on `/recipes/:id` → run `docker compose restart app` and reload `/recipes/:id` → second member reports the review → Moderator resolves with `HIDE_CONTENT` on `/admin/reports/:id` (and optionally verifies `DISMISS` restores an auto-quarantined review reported by ≥ 3 distinct members). | Timer works cleanly; Cooksnap photo persists on `media` volume after `app` restart (`200`); `HIDE_CONTENT` excludes the review from `rating_avg`/`review_count` (and `DISMISS` on an auto-quarantined review restores it to `VISIBLE`) without incrementing `recipes.version` (`UC-070-08`). |

