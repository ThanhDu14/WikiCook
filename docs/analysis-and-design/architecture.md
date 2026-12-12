# SOFTWARE ARCHITECTURE DOCUMENT: WIKICOOK

## DOCUMENT METADATA & RESPONSIBILITY MATRIX

| Section | Title | Performed by (Author) | Reviewed by | Edited by | Task |
| :---: | :--- | :---: | :---: | :---: | :---: |
| **Section 1** | System Overview | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Thành Dự (ThanhDu14)** | **Lê Quốc Hưng (LqHung06)** | PA1 baseline; two wording fixes in Part B (`SCRUM-80`) |
| **Section 2** | C4 Level 1 — System Context (Part B) | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | `SCRUM-80`; final update `SCRUM-110` |
| **Section 3** | Technology Stack (Part B) | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Mai Văn Hiển (MaiHien3507)** | `SCRUM-80`; final update `SCRUM-110` |
| **Sections 4-5** | C4 Level 2 Container (Section 4) and Backend Level 3 Component (Section 5) (Part C) | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Thành Dự (ThanhDu14)** | **Mai Văn Hiển (MaiHien3507)** | `SCRUM-81`; final update `SCRUM-110` |
| **Section 6** | C4 Level 3 — Frontend Components and Code-to-Diagram Parity (Part C) | **Nguyễn Thành Dự (ThanhDu14)** | **Mai Văn Hiển (MaiHien3507)** | **Nguyễn Thành Dự (ThanhDu14)**; **Mai Văn Hiển (MaiHien3507)** (final update) | `SCRUM-82`; final update `SCRUM-110` |
| **Section 7** | Deployment Architecture (Part D) | **Nguyễn Thành Dự (ThanhDu14)** | **Mai Văn Hiển (MaiHien3507), Lê Quốc Hưng (LqHung06)** | **Nguyễn Thành Dự (ThanhDu14)**; **Mai Văn Hiển (MaiHien3507)** (final update) | `SCRUM-83`; final update `SCRUM-110` |

---

## 1. System Overview
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Lê Quốc Hưng (LqHung06)*

### 1.1. Architectural Style & Design Philosophy

WikiCook follows a modern, decoupled **Layered Client-Server Architecture** designed to balance development velocity, testability, and operational simplicity:

1. **Strict Layered Separation:**
   - Client tier: Single Page Application (SPA) delivering rich interactive experiences.
   - API tier: Stateless RESTful API layer managing requests and validation.
   - Business service tier: Encapsulates domain logic, recipe algorithms, and AI orchestration.
   - Persistence tier: Relational data mapping and semantic vector retrieval.
2. **Security & Boundary Isolation:**
   - Controllers never interact directly with database repositories; all flows pass through explicit domain services.
   - Data transfer between tiers uses immutable Data Transfer Objects (DTOs); JPA entities are never exposed across the network boundary.
   - External LLM API keys are strictly confined to the backend server environment.
3. **Spec-Driven & Test-First Compatibility:**
   - Architecture strictly adheres to the principles ratified in `constitution.md` (Java 21, Spring Boot 3.x, PostgreSQL 16).

---

## 2. C4 Level 1 — System Context
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Edited by: Mai Văn Hiển (MaiHien3507)*

### 2.1. Scope and Verification Basis

The System Context diagram shows WikiCook as a single box, the people who use it, and the external systems it depends on. Internal structure is deliberately left out; it belongs to the Container and Component levels (Part C, see Section 4).

Every statement in this section and in Section 3 was first checked against `origin/main` commit `4538a7a` on 2026-11-16 (`SCRUM-80`) and was re-checked for the final version (`SCRUM-110`) against `origin/main` commit `4fc9622` on 2026-12-09 (the merge of PR #157), using the Maven poms, `application.yml`, both `docker-compose.yml` files, the Dockerfiles, `nginx.conf`, `package.json`, the Flyway migrations and the Java and TypeScript sources. Two status values are used:

- **Current** — present in code or configuration on `main` and used by the running system.
- **Planned** — described in an approved spec or plan but not on `main` yet (on `4fc9622`: bookmarks and collections (`080`, PR #134, open), nutrition analysis (`090`, PR #143, open), the recipe detail page, shopping-list import and S3 media of PR #119 (open, draft), the account-status e-mail dispatcher, and the `intent=reauth` Google re-authentication variant). A Planned item must not be read as delivered.

### 2.2. Diagram

Mermaid's native `C4Context` syntax can only recolour a relationship, not draw it dashed, so a colour-only difference would be lost in print and for colour-blind readers. The diagram therefore uses a `flowchart` that follows C4 conventions (person, software system, external system, labelled relationship with protocol). **Solid lines and borders mean Current; dashed lines and borders mean Planned.**

```mermaid
flowchart TB
    GUEST(["<b>Guest</b><br/>[Person]<br/>Browses recipes, reviews and<br/>public profiles without an account"])
    MEMBER(["<b>Member</b><br/>[Person]<br/>Signed-in home cook who also<br/>writes and submits recipes"])
    CONTRIB(["<b>Contributor</b><br/>[Person] PLANNED<br/>Member with a<br/>verified-contributor badge"])
    MOD(["<b>Moderator</b><br/>[Person]<br/>Reviews recipes and reports,<br/>suspends accounts"])
    ADMIN(["<b>Administrator</b><br/>[Person]<br/>Manages accounts, roles, taxonomies,<br/>featured recipes and the audit log"])

    WC["<b>WikiCook</b><br/>[Software System]<br/>Auth, profile, recipe editor and search,<br/>weekly & AI meal planner, shopping list,<br/>cooking mode, reviews & Cooksnaps,<br/>admin and moderation"]

    GEMINI["<b>Google Gemini API</b><br/>[External System]<br/>LLM and text-embedding provider"]
    SRC["<b>angingon.com</b><br/>[External System]<br/>Source of seed recipes<br/>and cover images"]
    GOOGLE["<b>Google Sign-In</b><br/>[External System]<br/>OAuth 2.0 / OpenID Connect<br/>(sign-in current; Google reauth planned)"]
    MAIL["<b>Email delivery service</b><br/>[External System]<br/>SMTP (Mailpit sink in development)"]
    VIDEO["<b>YouTube / TikTok</b><br/>[External System] PLANNED<br/>Hosts recipe videos"]

    GUEST -->|"Searches recipes, reads reviews<br/>and public profiles [HTTP/HTTPS]"| WC
    MEMBER -->|"Manages profile, writes recipes, plans meals,<br/>shops, cooks, writes reviews & Cooksnaps [HTTP/HTTPS]"| WC
    CONTRIB -.->|"Badge only<br/>(Planned) [HTTP/HTTPS]"| WC
    MOD -->|"Moderates recipes and reports,<br/>suspends accounts [HTTP/HTTPS]"| WC
    ADMIN -->|"Administers accounts, roles,<br/>taxonomies, featured recipes [HTTP/HTTPS]"| WC

    WC -->|"Requests meal-plan drafts and embeddings<br/>[HTTPS, REST JSON, API key]"| GEMINI
    WC -->|"Seed recipes scraped by an offline script;<br/>browsers load cover images<br/>[HTTPS GET]"| SRC
    WC -->|"Signs users in with Google<br/>[OIDC Authorization Code + PKCE]"| GOOGLE
    WC -->|"Sends verification, password-reset and<br/>re-authentication link emails [SMTP]"| MAIL
    WC -.->|"Links to recipe videos<br/>(Planned) [HTTPS]"| VIDEO

    subgraph LEGEND["Legend"]
        direction LR
        L1["Current"] --> L2["Current"]
        L3["Planned"] -.-> L4["Planned"]
    end

    classDef person fill:#1f4e79,stroke:#0b2545,color:#ffffff
    classDef personPlanned fill:#5b7fa6,stroke:#0b2545,color:#ffffff,stroke-dasharray:6 4
    classDef system fill:#0b5cad,stroke:#073b73,color:#ffffff
    classDef ext fill:#8a8a8a,stroke:#4d4d4d,color:#ffffff
    classDef extPlanned fill:#d9d9d9,stroke:#4d4d4d,color:#000000,stroke-dasharray:6 4
    classDef legend fill:#ffffff,stroke:#4d4d4d,color:#000000

    class GUEST,MEMBER,MOD,ADMIN person
    class CONTRIB personPlanned
    class WC system
    class GEMINI,SRC,GOOGLE,MAIL ext
    class VIDEO extPlanned
    class L1,L2,L3,L4 legend
```

### 2.3. People (Actors)

The actors follow the Use-Case Model (`docs/requirements/use-case-model.md`, Section 2). The `users.role` column accepts `MEMBER`, `CONTRIBUTOR`, `MODERATOR` and `ADMINISTRATOR` (`V101__users_auth.sql`); Guest is an unauthenticated visitor and has no row.

| Actor | Role in the system | Interaction (direction, protocol) | Status |
| :--- | :--- | :--- | :---: |
| **Guest** | Visitor without an account. Searches and reads published recipes, reads reviews and Cooksnap photos, and views public profiles. | Browser → WikiCook over HTTP (HTTPS requires an external TLS proxy); the SPA calls the REST API under `/api/v1` and sends no identity. | Current |
| **Member** | Signed-in home cook. Owns a public profile and dietary profile (`011`), meal planner (`030`), AI-generated plan drafts (`031`), shopping lists (`040`), cooking mode (`050`), and recipe reviews & Cooksnaps (`070`). | Same as Guest, with an identity on each request. Registration, sign-in, sign-out, password reset, Google sign-in, and token refresh are served by `com.wikicook.auth` under `/api/v1/auth` (15-minute JWT bearer token + HttpOnly refresh cookie). Profile, avatar, dietary preferences, password change and account deletion are served by `com.wikicook.profile` under `/api/v1/me/*`, `/api/v1/profiles/*` and `/api/v1/account-closure`; recipe drafts, submission and media by `com.wikicook.recipe` (every signed-in Member may save drafts, only a verified e-mail may submit); reviews/Cooksnaps by `com.wikicook.review`. The legacy dev stub (`com.wikicook.devstub`) is disabled by default and backs off when real beans are present. | Current |
| **Contributor** | Member with a "Verified Contributor" badge who submits recipes. | Browser → WikiCook. The role exists in the role hierarchy (`SecurityConfig`: Administrator > Moderator > Contributor > Member). The recipe editor (spec 060) is on `main` but is open to every signed-in Member (`RecipeAuthor` only needs a session), so the role still has no extra capability and no badge is shown. | Planned |
| **Moderator** | Suspends accounts today; will also review submitted recipes and process reports. | Browser → WikiCook. `POST /api/v1/admin/users/{id}/suspension` needs at least the Moderator role (`AccountActionPolicy`). The moderation queue, report triage and ingredient proposals (spec 100, PR #123) are served by `com.wikicook.admin` under `/api/v1/admin/*` and the SPA routes `/admin/*`. | Current |
| **Administrator** | Everything a Moderator can do, plus roles, bans, reinstatement and the audit trail. | Browser → WikiCook under `/api/v1/admin/users` and `/api/v1/admin/audit-logs` (read-only). The first Administrator is created at startup from `WIKICOOK_BOOTSTRAP_ADMIN_*` (`AdminBootstrapRunner`). Taxonomies, featured recipes and the KPI dashboard (spec 100) are served by `com.wikicook.admin`. Nutrition management (spec 090, PR #143) is not on `main`; `/admin/nutrition` is an empty slot (`AdminNutritionSlotPage`). | Current (accounts, moderation, taxonomies, featured recipes); nutrition management Planned |

### 2.4. External Systems

| External system | Role | Direction and protocol | Status |
| :--- | :--- | :--- | :---: |
| **Google Gemini API** (`generativelanguage.googleapis.com/v1beta`) | One provider for both AI needs. The LLM (`gemini-3.5-flash` by default) arranges the weekly meal-plan draft from a shortlist of candidate recipes; the embedding model (`gemini-embedding-001`, 768 dimensions) vectorises recipes and queries for pgvector retrieval. | WikiCook backend → Gemini, outbound HTTPS, JSON over REST (`POST …:generateContent`, `…:embedContent`, `…:batchEmbedContents`), API key in the `x-goog-api-key` header. The key lives only in the backend environment (`WIKICOOK_AI_API_KEY`). `wikicook.ai.mode` selects `live`, `mock` or `offline`; the default is `mock`, so the provider is called only when the mode is `live` and a key is set. If the call fails, the planner falls back to a draft built without AI. Nutrition estimation (spec 090) will reuse the same provider but is not on `main` (PR #143 is open); the quota has a `NUTRITION` share that no code calls. | Current |
| **angingon.com** | Public recipe site used as the source of the seed catalogue. The team has permission to scrape it, and WikiCook must show `source_url` as attribution. | Two flows, both outbound HTTPS GET. (1) The offline script `tools/angingon-scraper` fetches pages, and its JSONL output is loaded into PostgreSQL with `import.sh`/`import.sql`; this runs on a developer machine, not inside the deployed application. (2) Recipe covers are stored as `recipe_media.external_url`, so the user's browser loads each image directly from the source site. | Current |
| **Google Sign-In** (OAuth 2.0 / OpenID Connect) | Identity provider for "Sign in with Google" (spec 010, US5). | Browser and backend ↔ Google using the Authorization Code flow with PKCE (`WIKICOOK_GOOGLE_CLIENT_ID`, `WIKICOOK_GOOGLE_CLIENT_SECRET`). Implemented on `main` (PR #97) for sign-in and account linking (verified against a fake Google OIDC server in tests). The re-authentication variant `intent=reauth` is **not built** on `4fc9622`: `GoogleAuthorizationRequestResolver` answers "not mine" for it and `GoogleStartController` sends the user back as a cancelled re-authentication (task T149b waits for proof that Google returns `auth_time`). A Google-only account re-authenticates through an e-mailed link instead (Section 5.4, `ReauthEmailLinkController`). | Current (sign-in); `intent=reauth` Planned |
| **Email delivery service** (SMTP) | Sends account verification, password-reset and re-authentication link emails (spec 010). Account-status emails (lock, suspension, ban) are queued in `email_outbox` (`V104`) but no dispatcher or template exists on `main`, so none is sent; they and a production mail provider remain Planned. | WikiCook backend → SMTP server, outbound, through Spring `JavaMailSender` (`LinkMailer`). In Docker Compose `MAIL_HOST` is `mailpit`, a Mailpit container that captures every message (web UI on port 8025). No production provider has been chosen, so no real email leaves a development machine. An unreachable SMTP server does not fail the health check. | Current (verification, password-reset and re-authentication links, development sink only) |
| **YouTube / TikTok** | Host the optional cooking video of a recipe. | The recipe stores a link and platform (`recipes.video_url`, `video_platform` in `V202__recipes.sql`). The recipe wizard accepts and validates the link (`VideoLinkParser`, `features/recipe-editor/model.ts`), but no frontend code on `main` embeds a video player, so the browser loads nothing from the provider. | Planned (preview); the link is stored today |

### 2.5. Current vs Planned Summary

| Element | Type | Today on `main` | Planned (spec) |
| :--- | :--- | :--- | :--- |
| Guest | Person | Search, recipe browsing, reading reviews/Cooksnaps, and viewing public profiles without identity. | — |
| Member | Person | Registration, sign-in (JWT, refresh cookie, password reset, Google sign-in), public & dietary profile (`011`), password change, set-password and account deletion (`011` US3–US4), recipe wizard, drafts and submission (`060`), reviews & Cooksnaps (`070`), meal planner (`030`), AI planner (`031`), shopping list (`040`), cooking mode on the 060 API (`050`). | Bookmarks (`080`, PR #134), recipe detail page and shopping-list import (PR #119). |
| Contributor | Person | Role value and place in the role hierarchy only. | Verified-contributor badge. |
| Moderator | Person | Account suspension, recipe and revision moderation, report triage, ingredient proposals (`100`). | — |
| Administrator | Person | Roles, bans, reinstatement, audit log, bootstrap Administrator, taxonomies, featured recipes, KPI dashboard (`100`). | Nutrition management (spec 090, PR #143). |
| WikiCook | Software system | SPA, REST API (`auth`, `profile`, `recipe`, `admin`, `review`, `mealplan`, `aiplanner`, `search`, `shoppinglist`), PostgreSQL 16 + `pgvector`, and local `media` volume run through Docker Compose. | Bookmarks (`080`), nutrition analysis (`090`), recipe detail page and S3 media (PR #119). |
| Google Gemini API | External system | LLM and embedding clients in `wikicook-ai`, with `live`/`mock`/`offline` modes; recipe embeddings follow `RecipePublishedEvent`. | AI nutrition estimates (spec 090). |
| angingon.com | External system | Offline scraper and import script; cover images loaded by URL. | — |
| Google Sign-In | External system | Authorization Code + PKCE sign-in flow implemented on `main` (PR #97; tested with fake OIDC server). | Google re-authentication (`intent=reauth`, T149b). |
| Email delivery service | External system | Verification, password-reset and re-authentication link emails through SMTP; Mailpit sink in Docker Compose. | Account-status emails (outbox dispatcher) and a production provider. |
| YouTube / TikTok | External system | Link and platform stored and validated by the recipe wizard. | Video preview. |

### 2.6. Deliberately Not Shown

- **Redis, OpenAI / GPT-4, and a separate embedding service.** PA1 drew them; none exists (Section 3.3).
- **Browser platform APIs** (Screen Wake Lock, Web Speech). The cooking-mode code uses them, but they are capabilities of the user's browser, a container of WikiCook rather than a separate system. They belong in the Frontend component diagram, not here.
- **Image storage for uploads** (specs 060 and 070). The plans use a local volume inside the deployment, so it is a container concern, not an external system.
- **Developer tooling** such as GitHub Actions and Spec Kit. They are not part of the running product.

---

## 3. Technology Stack
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Edited by: Mai Văn Hiển (MaiHien3507)*

Versions come from the configuration files named in the Evidence column. "Managed by Boot" means the version is set by the `spring-boot-starter-parent` 3.5.16 bill of materials rather than written in a pom. Paths are relative to the repository root.

### 3.1. Verified Technologies

| Layer | Technology | Version | Role in WikiCook | Status | Evidence |
| :--- | :--- | :--- | :--- | :---: | :--- |
| Frontend | **React** | 18.3.1 | Single-page application that renders every screen. | Current | `src/frontend/package.json`, `package-lock.json` |
| Frontend | **TypeScript** | 5.9.3 | Type-checked source (`tsc -b` runs before the build). | Current | `src/frontend/package.json` |
| Frontend | **Vite** | 6.4.5 | Dev server (proxies `/api` and `/actuator` to the backend) and production bundler. | Current | `src/frontend/vite.config.ts` |
| Frontend | **React Router** | 6.30.6 | Client-side routes: search, recipe wizard and My Recipes, meal planner, shopping list, cooking mode, sign-in and registration, profile, security and account-deletion pages, recipe reviews, and the `/admin` area. | Current | `src/frontend/src/app/routes.tsx` |
| Frontend | **Tailwind CSS** (with PostCSS) | 3.4.19 | Utility-first styling bound to CSS design tokens (`src/styles/tokens.css`) for responsive layouts and cooking themes. | Current | `src/frontend/tailwind.config.ts`, `postcss.config.js` |
| Frontend | **Browser storage and platform APIs** | Browser-provided | `localStorage` and `sessionStorage` keep cooking-session recovery and AI planner drafts; `idb` (IndexedDB) keeps the recipe wizard's draft recovery; the access token stays in memory only (legacy dev identity headers were removed in PR #105). Wake Lock and Web Speech serve cooking mode. | Current | `src/frontend/src/shared/api/session.ts`, `features/cooking-mode/adapters/`, `features/ai-planner/hooks/useAiDraft.ts`, `features/recipe-editor/recovery.ts` |
| Frontend | **nginx** | 1.27-alpine | Serves the built SPA and reverse-proxies `/api/` and `/actuator/` to the backend, so the browser stays same-origin. Sets `Content-Security-Policy` and `Referrer-Policy: no-referrer` on every response (PR #137). | Current | `src/frontend/Dockerfile`, `src/frontend/nginx.conf`, `src/frontend/nginx-security-headers.conf` |
| Backend | **Java** | 21 (LTS) | Language runtime; virtual threads are enabled for blocking AI calls. | Current | `src/backend/pom.xml` (`java.version`), `application.yml` (`spring.threads.virtual.enabled`) |
| Backend | **Spring Boot** (Web, Data JPA, Validation, Actuator) | 3.5.16 | REST API under `/api/v1`, dependency injection, request validation, and `/actuator/health` used by Docker health checks. | Current | `src/backend/pom.xml`, `wikicook-app/pom.xml` |
| Backend | **Hibernate ORM** (via Spring Data JPA) | 6.6.53, managed by Boot | Maps entities to tables; `ddl-auto: validate`, so the schema is owned by Flyway. | Current | `application.yml`, `wikicook-app/pom.xml` |
| Backend | **springdoc-openapi** | 2.8.13 | Generates OpenAPI documentation and the Swagger UI. | Current | `src/backend/pom.xml` |
| Backend | **Maven multi-module build** | Maven 3.9 (build image) | Modules `wikicook-db` (migrations), `wikicook-ai` (LLM, embedding and quota library) and `wikicook-app` (Spring Boot application). | Current | `src/backend/pom.xml`, `src/backend/Dockerfile` |
| Backend | **Spring Security, OAuth2 Resource Server (Nimbus JOSE JWT) and BCrypt** | Spring Security 6.5.11, Nimbus JOSE 9.37.4, managed by Boot | Requires authentication on every `/api/**` route except the public ones, validates the 15-minute JWT, hashes passwords with BCrypt (cost 12, SHA-256 pre-hash) and enforces the role hierarchy. | Current | `wikicook-app/pom.xml`, `auth/security/SecurityConfig.java`, `PrehashedBCryptPasswordEncoder.java`, `application.yml` (`wikicook.auth`) |
| Backend | **Spring Mail** (Jakarta Mail) | 2.0.5, managed by Boot | Sends account verification, password-reset and re-authentication link emails after the transaction commits. | Current | `wikicook-app/pom.xml`, `auth/mail/LinkMailer.java`, `application.yml` (`spring.mail`) |
| Backend | **Spring OAuth2 Client** (Google sign-in) | Managed by Boot | Implements Google Authorization Code + PKCE sign-in on `main` (PR #97). The authorization request is kept in a signed HttpOnly cookie `wc_oauth` (HMAC-SHA256) instead of an HTTP session. `intent=reauth` is not built. | Current (sign-in); reauth Planned | `wikicook-app/pom.xml`, `auth/security/CookieOAuth2AuthorizationRequestRepository.java`, `GoogleAuthorizationRequestResolver.java` |
| Backend | **Development stub** | — | Legacy stand-in from before specs 010 and 011 (`X-Dev-User-Id` header, fixed dietary profile). Disabled by default; both stubs back off now that real authentication (`010`) and dietary profile (`011`) are on `main`. | Current (dev only, disabled) | `application.yml` (`wikicook.dev-stubs`), `com.wikicook.devstub` |
| Backend | **Local-volume media storage, WebP/EXIF image processing, Caffeine rate limiter** | TwelveMonkeys ImageIO `3.15.3` (`imageio-webp`, `imageio-metadata`, `imageio-jpeg`), `org.sejda.imageio:webp-imageio`, Caffeine (managed by Boot) | Stores user avatars (`011`), recipe cover and step images (`060`) and EXIF-stripped WebP Cooksnap photos (`070`) on the Docker `media` volume (`/var/lib/wikicook/media`), with Caffeine in-memory rate limiting for reviews. | Current | `src/backend/pom.xml`, `wikicook-app/pom.xml`, `src/backend/docker-compose.yml` (`media`), `com.wikicook.review`, `com.wikicook.recipe.storage`, `com.wikicook.common.media` |
| Data | **PostgreSQL** | 16 | System of record for recipes, meal plans, shopping lists, users, profiles, reviews, Cooksnaps, and AI usage; JSONB and full-text search (`tsvector`) are used. | Current | `src/backend/docker-compose.yml` (`pgvector/pgvector:pg16`), `V204__recipe_search_vector.sql` |
| Data | **pg_trgm and unaccent** extensions | Bundled with the image | Accent-insensitive Vietnamese search. | Current | `V001__extensions.sql`, `V204__recipe_search_vector.sql` |
| Data | **pgvector** (extension and Java client) | Java client 0.1.6; extension version not pinned (image tag `pg16`) | Stores 768-dimension recipe embeddings (`VECTOR(768)`, HNSW cosine index) for similarity retrieval in the AI planner. | Current | `V001__extensions.sql`, `V302__ai_requests_embeddings.sql`, `src/backend/pom.xml` |
| Data | **Flyway** | 11.7.2, managed by Boot | Versioned migrations `V001`–`V503` (24 versioned files, there is no `V502`, plus the repeatable `R__seed_recipe_taxonomy.sql`), applied at application start. `out-of-order` is enabled because auth, profile and recipe migrations were added below `V403`. A `flyway/flyway:11` container offers the same migration on demand. | Current | `wikicook-app/pom.xml`, `application.yml` (`spring.flyway`), `wikicook-db/src/main/resources/db/migration/`, `src/backend/docker-compose.yml` |
| Data | **PostgreSQL JDBC driver** | 42.7.11, managed by Boot | Database connectivity and the base class of `PGvector`. | Current | `wikicook-app/pom.xml` |
| AI | **Google Gemini API, LLM** | Model `gemini-3.5-flash` (configurable) | Produces the structured weekly meal-plan draft. Called with the JDK HTTP client through Spring `RestClient`; no vendor SDK. | Current | `application.yml` (`wikicook.ai.llm`), `wikicook-ai/.../GeminiHttp.java`, `GeminiLlmClient.java` |
| AI | **Google Gemini API, embeddings** | Model `gemini-embedding-001`, 768 dimensions | Embeds recipes (nightly reconcile job) and search queries for retrieval. | Current | `application.yml` (`wikicook.ai.embedding`), `GeminiEmbeddingClient.java` |
| AI | **Mock and offline AI clients, daily quota** | — | `mock` (default) answers without a key for CI and demos; `offline` forces failures to test fallbacks; `ai_requests` enforces per-user and daily limits in PostgreSQL. | Current | `AiClientConfig.java`, `V302__ai_requests_embeddings.sql` |
| Data tooling | **Python scraper** (requests, beautifulsoup4, lxml) | Python 3; libraries `>=2.31`, `>=4.12`, `>=5.0` | Offline collection of seed recipes from angingon.com and import into PostgreSQL. | Current | `tools/angingon-scraper/requirements.txt`, `import.sh` |
| Delivery | **Docker Compose** | Compose v2 (`include:` needs 2.20 or later) | Runs `db`, `app`, `web` and the on-demand `migrate` service from one command at the repository root. | Current | `docker-compose.yml`, `src/backend/docker-compose.yml` |
| Delivery | **Container images** | `pgvector/pgvector:pg16`, `eclipse-temurin:21-jre-alpine`, `maven:3.9-eclipse-temurin-21`, `node:22-alpine`, `nginx:1.27-alpine`, `flyway/flyway:11` | Database, backend runtime, build stages, static web server and migration tool. | Current | `src/backend/Dockerfile`, `src/frontend/Dockerfile`, both compose files |
| Delivery | **GitHub Actions** | `checkout@v5`, `setup-java@v5`, `setup-node@v5` | CI: `mvn -B verify` on Java 21; `npm ci`, lint, test and build on Node 22. | Current | `.github/workflows/backend.yml`, `frontend.yml` |
| Quality | **JUnit 5, Mockito, Testcontainers, WireMock, JaCoCo** | WireMock 3.13.2, JaCoCo 0.8.16, others managed by Boot | Backend unit and integration tests on a real PostgreSQL container; fake Gemini endpoint; a 70 % line and branch coverage gate. | Current | `src/backend/pom.xml`, `wikicook-app/pom.xml`, `wikicook-ai/pom.xml` |
| Quality | **Vitest, React Testing Library, MSW, Playwright, ESLint** | Vitest 3.2.7, RTL 16.3.3, MSW 2.15.0, Playwright 1.64.1, ESLint 9.39.5 | Frontend component, mocked-API and end-to-end tests, and linting. | Current | `src/frontend/package.json`, `playwright.config.ts` |
| Delivery | **Mailpit** (dev SMTP sink) | Image `axllent/mailpit` (tag not pinned) | Captures verification, password-reset and re-authentication emails during development (SMTP on 1025, web UI on 8025). | Current | `src/backend/docker-compose.yml` |

### 3.2. Reading Notes

- **Part E groups (`010`, `011`, `070`) are on `main`.** PRs #89, #95, #96, #97 (`SCRUM-74`, `SCRUM-75`) brought Spring Security, JWT, BCrypt, admin user actions, verification & password-reset emails, Google sign-in, and the profile & dietary-profile backend; PR #93 (`SCRUM-77`), PR #98 (`SCRUM-78`), and PR #118 (`SCRUM-89`) brought Reviews & Cooksnaps with `media` volume persistence. Since then `SCRUM-100` (PRs #135–#139) added password change, account deletion and closure (`011` US3–US4), e-mail re-authentication, suspension expiry and the nginx CSP; PRs #123, #129, #128 and #150 brought admin & moderation (`100`), the recipe backend and wizard (`060`) and cooking mode on the 060 API. Only the Google `intent=reauth` variant (`010`) remains Planned; bookmarks (`080`, PR #134), nutrition (`090`, PR #143) and PR #119 are open and not drawn as delivered.
- **Docker Compose now requires secrets.** `WIKICOOK_JWT_SECRET` and `WIKICOOK_EMAIL_HASH_KEY` have no default; Compose refuses to start the `app` service without them (`src/backend/.env.example`).
- **The AI feature is implemented but defaults to `mock`.** Live calls need `WIKICOOK_AI_MODE=live` and `WIKICOOK_AI_API_KEY`. A live run against Gemini on 2026-10-30 is recorded in `src/backend/wikicook-ai/README.md`.
- **Rate limiting uses PostgreSQL and Caffeine**, not Redis: AI limits (`ai_requests`) and sign-in throttling (`V102`–`V104`) count in PostgreSQL, while review rate limiting uses Caffeine in-memory counters (`070`).

### 3.3. PA1 Claims Not Confirmed in the Project

| PA1 statement | Finding | Evidence |
| :--- | :--- | :--- |
| **Redis 7.x** for rate limiting, lockout and token blacklisting | **Not used.** No dependency, no compose service and no configuration. Specs 010 (R5) and 031 (R11) decided against it and count in PostgreSQL. | `wikicook-app/pom.xml`, both compose files, `specs/010-user-authentication-roles/research.md` R5 |
| **GPT-4** as an alternative LLM | **Not used.** No OpenAI dependency, URL or key. Spec 031 chose Gemini and rejected OpenAI. | `specs/031-ai-weekly-meal-planner/research.md`, `wikicook-ai/pom.xml` |
| **Gemini Pro** | **Replaced.** The configured model is `gemini-3.5-flash`. | `application.yml` |
| **Separate "Text Embedding Model"** service | **Not a separate system.** Embeddings come from the same Gemini API (`gemini-embedding-001`). | `application.yml`, `GeminiEmbeddingClient.java` |
| **SPA / PWA** | **PWA not used.** There is no service worker or web manifest, and no PWA plugin in `package.json`. | `src/frontend/package.json`, `vite.config.ts` |
| **Spring Security 6.x, JWT, BCrypt** | **Confirmed** since PR #89 (Spring Security 6.5.11). PA1 did not mention the OAuth2 Resource Server that validates the JWT. | `wikicook-app/pom.xml`, `auth/security/SecurityConfig.java` |
| **Docker Compose runs Backend, Frontend, PostgreSQL and Redis** | **No Redis.** The services are `db`, `app`, `web`, `mailpit`, and `migrate`. | `docker-compose.yml`, `src/backend/docker-compose.yml` |
| **pgvector 0.7+** | **Version not pinned.** The extension version follows the image `pgvector/pgvector:pg16`; only the Java client (0.1.6) is pinned. | `src/backend/docker-compose.yml`, `src/backend/pom.xml` |
| **Flyway "Latest"** | **Pinned by Boot** to 11.7.2. | `wikicook-app/pom.xml` |
| **`idb` (IndexedDB wrapper)** in the frontend skeleton | **Used since the recipe wizard (060).** `features/recipe-editor/recovery.ts` imports it for draft recovery; cooking-session recovery still uses `localStorage`. | `src/frontend/package.json`, `features/recipe-editor/recovery.ts`, `features/cooking-mode/adapters/sessionPersistence.ts` |

---

## 4. C4 Level 2 — Container
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Mai Văn Hiển (MaiHien3507)*

### 4.1. Scope and Verification Basis

Level 2 opens the WikiCook box of Section 2 and shows the separately running containers, what each one is built from, the ports and volumes it uses, and how the containers talk to each other and to the external systems. Level 3 for the backend follows in Section 5 and for the frontend in Section 6.

Every statement in Sections 4 and 5 was first checked against `origin/main` at commit `b259a6a` (2026-11-19, the merge of PR #105) and was re-checked for the final version (`SCRUM-110`) against `origin/main` at commit `4fc9622` (2026-12-09, the merge of PR #157), using both `docker-compose.yml` files, both Dockerfiles, `src/frontend/nginx.conf`, `nginx-security-headers.conf`, the three backend poms, `application.yml`, the Flyway migrations and the Java sources. Status values:

- **Current** — built, wired and used by the running system.
- **Stand-in** — present so that a consumer works, but it is not the real implementation of the feature behind it (a no-op, an in-memory data set, or direct SQL against tables that belong to another spec).
- **Dev only** — runs only on a development machine or only with a development flag.

A container or component appears below only if it exists in configuration or source. A feature whose spec exists but whose code is not on `main` (bookmarks 080 in PR #134, nutrition 090 in PR #143, the recipe detail page and shopping import of PR #119, cooking mode on the backend) has no box.

### 4.2. Diagram

Like Section 2, the diagram is a `flowchart` that follows C4 conventions. **Solid lines are always configured; dashed lines exist only under a condition written on the line** (a mode, a key, a profile). Arrows point in the direction of the call.

```mermaid
flowchart TB
    USER(["<b>Users</b><br/>[Person]<br/>Guest, Member, Moderator, Administrator<br/>use a web browser"])

    subgraph STACK["WikiCook (Docker Compose project: wikicook)"]
        direction TB
        WEB["<b>web</b><br/>[Container: nginx 1.27 + React SPA files]<br/>Serves the SPA, proxies /api/ and /actuator/,<br/>adds CSP and Referrer-Policy headers<br/>host port 3000 to container port 80"]
        APP["<b>app</b><br/>[Container: Java 21, Spring Boot 3.5.16]<br/>REST API /api/v1, security, business rules,<br/>AI orchestration, Flyway on start<br/>host port 8080"]
        DB[("<b>db</b><br/>[Container: PostgreSQL 16 + pgvector]<br/>System of record and recipe embeddings<br/>host port 5432, volume pgdata")]
        MEDIA[/"<b>media</b><br/>[Docker volume]<br/>/var/lib/wikicook/media<br/>avatars, recipe images, Cooksnap photos"/]
        MAILPIT["<b>mailpit</b><br/>[Container: axllent/mailpit] DEV ONLY<br/>SMTP sink on 1025, web UI on 8025"]
        MIGRATE["<b>migrate</b><br/>[Container: flyway/flyway 11] ON DEMAND<br/>profile tools, one-off job"]
    end

    GEMINI["<b>Google Gemini API</b><br/>[External System]<br/>LLM and embeddings"]
    GOOGLE["<b>Google Sign-In</b><br/>[External System]<br/>OpenID Connect"]

    USER -->|"Uses the SPA<br/>[HTTP]"| WEB
    WEB -->|"Forwards /api/ and /actuator/<br/>[HTTP, proxy_pass http://app:8080]"| APP
    APP -->|"Reads and writes<br/>[JDBC over TCP, 5432]"| DB
    APP -->|"Writes and reads avatar, recipe image<br/>and Cooksnap files<br/>[file system]"| MEDIA
    APP -->|"Sends verification, reset and<br/>re-authentication emails<br/>[SMTP, 1025]"| MAILPIT
    MIGRATE -->|"Applies V001 to V503<br/>[JDBC over TCP, 5432]"| DB
    APP -.->|"Meal-plan drafts and embeddings<br/>only when WIKICOOK_AI_MODE=live<br/>[HTTPS, REST JSON, API key]"| GEMINI
    APP -.->|"Exchanges the authorization code<br/>only when a client id is set<br/>[HTTPS, OpenID Connect, PKCE]"| GOOGLE
    USER -.->|"Redirected to sign in<br/>[HTTPS]"| GOOGLE

    subgraph LEGEND["Legend"]
        direction LR
        L1["Always"] --> L2["Always"]
        L3["Conditional"] -.-> L4["Conditional"]
    end

    classDef person fill:#1f4e79,stroke:#0b2545,color:#ffffff
    classDef container fill:#0b5cad,stroke:#073b73,color:#ffffff
    classDef store fill:#0b5cad,stroke:#073b73,color:#ffffff
    classDef devonly fill:#5b7fa6,stroke:#0b2545,color:#ffffff,stroke-dasharray:6 4
    classDef ext fill:#8a8a8a,stroke:#4d4d4d,color:#ffffff
    classDef legend fill:#ffffff,stroke:#4d4d4d,color:#000000

    class USER person
    class WEB,APP container
    class DB,MEDIA store
    class MAILPIT,MIGRATE devonly
    class GEMINI,GOOGLE ext
    class L1,L2,L3,L4 legend
```

Dashed borders on `mailpit` and `migrate` mark development tooling, not part of a production deployment.

### 4.3. Containers

| Container | Technology | Responsibility | Ports and volumes | Evidence |
| :--- | :--- | :--- | :--- | :--- |
| **web** | `nginx:1.27-alpine` with the Vite build output (`npm run build`, Node 22 build stage) | Serves the React SPA and its hashed assets, falls back to `index.html` for client-side routes, and forwards `/api/` and `/actuator/` to `app`, so the browser only talks to one origin. Allows a 6 MB body on `/api/` for avatar and photo upload. Sends `Content-Security-Policy` (`default-src 'self'`, `img-src 'self' https: data: blob:`, `frame-ancestors 'none'`, `object-src 'none'`) and `Referrer-Policy: no-referrer` on every response, repeated inside each location that sets its own `add_header`. | Host `${WEB_PORT:-3000}` to container 80. No volume. Starts after `app` is healthy. | `docker-compose.yml`, `src/frontend/Dockerfile`, `src/frontend/nginx.conf`, `src/frontend/nginx-security-headers.conf` |
| **app** | `eclipse-temurin:21-jre-alpine`, one Spring Boot fat jar (`wikicook-app`, which contains `wikicook-ai` and `wikicook-db`), layered, run as user `wikicook` | The whole backend: REST API under `/api/v1`, authentication and roles, profile, recipe editor, admin and moderation, meal planner, AI planner, recipe search, shopping list, reviews and Cooksnaps. Applies the Flyway migrations at startup. Section 5 opens this container. | Host `${APP_PORT:-8080}` to container 8080 (also published directly, not only through `web`). Volume `media` on `/var/lib/wikicook/media`. Health check `GET /actuator/health`. Starts after `db` is healthy. | `src/backend/docker-compose.yml`, `src/backend/Dockerfile`, `wikicook-app/pom.xml` |
| **db** | `pgvector/pgvector:pg16` | PostgreSQL 16 with the `pgvector`, `pg_trgm` and `unaccent` extensions. Holds every table, the full-text search vector and the 768-dimension recipe embeddings. | Host `${POSTGRES_PORT:-5432}` to container 5432. Volume `pgdata` on `/var/lib/postgresql/data`. Health check `pg_isready`. | `src/backend/docker-compose.yml`, `V001__extensions.sql`, `V302__ai_requests_embeddings.sql` |
| **mailpit** | `axllent/mailpit` (tag not pinned) | Captures the emails sent by `app`. `MAIL_HOST` is fixed to `mailpit` in the compose file. No production mail provider is configured. `app` does not wait for it, so a missing SMTP server does not stop the application. | Host 1025 (SMTP) and 8025 (web UI). No volume. | `src/backend/docker-compose.yml`, `application.yml` (`spring.mail`, `management.health.mail`) |
| **migrate** | `flyway/flyway:11`, compose profile `tools` | Runs the SQL files of `wikicook-db` against `db` once and exits, without starting `app`. Uses the same Flyway history table as `app` and enables `out-of-order`. Not started by `docker compose up`. | Mounts `wikicook-db/src/main/resources/db/migration` read-only. No published port. | `src/backend/docker-compose.yml` |

`media` and `pgdata` are named Docker volumes, not containers.

### 4.4. Relationships

| From | To | What flows | Protocol | Evidence |
| :--- | :--- | :--- | :--- | :--- |
| Browser | web | Page, scripts and styles of the SPA. The browser keeps the access token in memory and the refresh token in an HttpOnly cookie. | HTTP on port 3000. TLS is not configured anywhere in the repository (nginx listens on 80 only), so HTTPS would need a proxy in front of `web`. | `nginx.conf`, `docker-compose.yml` |
| web | app | Every `/api/` and `/actuator/` request, with `Host`, `X-Real-IP`, `X-Forwarded-For` and `X-Forwarded-Proto`. `app` trusts them (`server.forward-headers-strategy: native`) for the sign-in throttle and the audit IP address. | HTTP, `proxy_pass http://app:8080` | `nginx.conf`, `application.yml` |
| app | db | JPA and JDBC queries, `pgvector` similarity search, Flyway DDL. | JDBC over TCP to `db:5432`; `DB_URL`, `DB_USER`, `DB_PASSWORD` | `docker-compose.yml`, `application.yml` |
| app | media volume | Avatar files written by `LocalDiskMediaStorage`; recipe cover and step images written by `recipe.storage.LocalMediaStorage` (served by `MediaController` at `/api/v1/media/{storageKey}`); Cooksnap photos and thumbnails written by `LocalStorageServiceImpl` under `cooksnaps/`. | Local file system | `docker-compose.yml` (`WIKICOOK_MEDIA_DIR`, `WIKICOOK_REVIEW_STORAGE_ROOTPATH`), `ProfileDefaultsConfig.java`, `application.yml` (`wikicook.media.dir`), `ReviewStorageProperties.java` |
| app | mailpit | Account verification, password-reset and re-authentication link emails, sent through Spring `JavaMailSender` after the transaction commits. | SMTP to `mailpit:1025`, no authentication | `LinkMailer.java`, `docker-compose.yml` |
| app | Google Gemini API | Meal-plan draft requests and recipe or query embeddings. | HTTPS, REST JSON, API key in `x-goog-api-key`. Base URL `https://generativelanguage.googleapis.com/v1beta`. Only in mode `live`; the compose default is `mock`. | `AiProperties.java`, `AiClientConfig.java`, `GeminiHttp.java` |
| app and browser | Google Sign-In | Authorization Code with PKCE; the browser is redirected to Google and `app` exchanges the code. Google's endpoints come from Spring's `CommonOAuth2Provider.GOOGLE`. The registration exists only when `WIKICOOK_GOOGLE_CLIENT_ID` is set. | HTTPS, OpenID Connect | `GoogleOAuthConfig.java`, `application.yml` (`wikicook.auth.google`) |
| migrate | db | The same Flyway migrations, applied on demand. | JDBC over TCP to `db:5432` | `docker-compose.yml` |

Two flows of Section 2 are not drawn because they involve no container of WikiCook: the browser loading recipe cover images straight from the source site by URL, and the offline script `tools/angingon-scraper` run on a developer machine.

### 4.5. Technology Stack Mapped to Containers

| Section 3 rows | Runs in | Note |
| :--- | :--- | :--- |
| React, TypeScript, Vite, React Router, Tailwind CSS, browser storage (including IndexedDB through `idb`) and platform APIs | Built into **web**; executed in the user's browser | Vite and TypeScript exist only at build time. Browser storage and Wake Lock or Web Speech belong to the SPA, not to a container. |
| nginx (reverse proxy and security headers) | **web** | |
| Java 21, Spring Boot, Hibernate, springdoc-openapi, Spring Security with JWT and BCrypt, Spring Mail, Spring OAuth2 Client, Caffeine, image processing | **app** | Section 5 places each one in a component. |
| Maven multi-module build | Build stage of the **app** image | Not present at run time. |
| Development stub | **app**, disabled by default | `WIKICOOK_DEV_STUBS_ENABLED` is `false` in the compose file. |
| PostgreSQL, `pg_trgm`, `unaccent`, `pgvector` | **db** | The Java client of `pgvector` runs inside **app**. |
| Flyway | **app** (at startup) and **migrate** (on demand) | |
| PostgreSQL JDBC driver | **app** | |
| Gemini LLM and embedding clients, mock and offline clients, daily quota | **app** (library `wikicook-ai`) | The quota is counted in table `ai_requests` in **db**. |
| Python scraper | None (developer machine) | Not part of the running stack. |
| Docker Compose, container images | The stack itself | `docker-compose.yml` includes `src/backend/docker-compose.yml`. |
| GitHub Actions, JUnit, Mockito, Testcontainers, WireMock, JaCoCo, Vitest, Playwright, ESLint | None (CI and developer machines) | |
| Mailpit | **mailpit** | Development only. |

### 4.6. Differences From Earlier Statements and Other Findings

Sections 2 and 3 were first verified on 2026-11-16 at commit `4538a7a` (`SCRUM-80`); Sections 4 and 5 on 2026-11-19 at `b259a6a` (`SCRUM-81`). The first table below lists what the 2026-11-16 check found different from the earlier text; the second lists what changed between `b259a6a` and the final baseline `4fc9622`. Sections 2 to 7 now describe `4fc9622`.

| Earlier statement | Finding at `b259a6a` | Evidence |
| :--- | :--- | :--- |
| Google sign-in is **Planned**; "the backend flow does not exist". | The flow exists: `GET /api/v1/auth/oauth2/google` start endpoint, Spring OAuth2 login with a code and PKCE, `GoogleSignInService`. The Google registration is created only when a client id is configured. | `GoogleStartController.java`, `GoogleOAuthConfig.java`, `GoogleSignInService.java` |
| The profile and dietary-profile backend (spec 011) is **Planned** and consumers read a stub. | `com.wikicook.profile` is on `main`. `MealPlanDietaryAdapter` is the real `DietaryProfilePort`; the dietary stub is gone from `devstub`. | `profile/port/MealPlanDietaryAdapter.java`, `devstub/package-info.java` |
| Reviews and Cooksnaps are **Planned**; Caffeine, WebP and EXIF handling are "not in any pom". | `com.wikicook.review` is on `main`; Caffeine and the WebP and JPEG image libraries are in `wikicook-app/pom.xml`. | `review/`, `wikicook-app/pom.xml` |
| Password-reset email is **Planned**. | `PasswordResetController` and `PasswordResetService` exist, with `reset-password` mail templates. | `auth/controller/PasswordResetController.java`, `resources/mail/` |
| Browser to WikiCook uses **HTTPS**. | The stack serves plain HTTP on port 80 (published as 3000). No certificate or TLS setting exists in the repository. | `nginx.conf`, `docker-compose.yml` |
| Flyway has "18 files". | At `b259a6a`, `wikicook-db` held 20 migrations, `V001` to `V501` (see the second table for the final count). | `wikicook-db/src/main/resources/db/migration/` |

| Statement at `b259a6a` | Finding at `4fc9622` | Evidence |
| :--- | :--- | :--- |
| Spec 060 has no consumer; `recipe` is only the JPA entity `Recipe`. | `com.wikicook.recipe` is a full feature: 7 controllers (editor options, ingredient suggestions, drafts, submit and withdraw, cover upload, `GET /api/v1/recipes/{id}`, My Recipes, media), lifecycle, validator and media services, and its own `LocalMediaStorage` (PR #129). | `recipe/controller/`, `recipe/service/`, `recipe/storage/` |
| Spec 100 admin was added to the L3 diagram only. | `com.wikicook.admin` and `features/admin` are on `main` (PR #123, with fixes in PR #157); admin publishes `RecipePublishedEvent` and reindexes through `search.api.RecipeSearchIndexFacade`. | `admin/service/RecipeModerationService.java`, `search/api/RecipeSearchIndexFacade.java` |
| Password change, account deletion and closure (`011` US3–US4) are Planned. | `PasswordController`, `AccountDeletionController` and `AccountClosureController` exist (PR #136), with `PasswordChangeService`, `AccountDeletionService`, the cleanup ports and the frontend pages `profile/security`, `profile/delete`, `account-closure` and `goodbye`. | `profile/controller/`, `profile/service/`, `features/profile/pages/` |
| Re-authentication of a Google-only account is Planned. | The **e-mail link** variant exists (PR #139): `ReauthEmailLinkController` (`POST /api/v1/auth/reauth/email-link` and `/confirm`), `ReauthEmailLinkService`, `V105`, page `/reauth/confirm`. The **Google** variant (`intent=reauth`) is still not built. | `auth/controller/ReauthEmailLinkController.java`, `auth/security/GoogleAuthorizationRequestResolver.java` |
| `SuspensionExpiryJob` exists. | It now runs on a schedule (`@Scheduled` every 5 minutes, Asia/Ho_Chi_Minh), and an ended suspension is also closed at sign-in and at the bearer check (PR #138). | `auth/job/SuspensionExpiryJob.java` |
| `profile.port.ProfileAuditPort` is a no-op stand-in. | `ProfileDefaultsConfig` now builds `AuditWriterAdapter`, which writes to `audit_logs` through `auth.api.AuditWriter`. | `profile/config/ProfileDefaultsConfig.java`, `profile/port/AuditWriterAdapter.java` |
| Cooking mode reads recipes from an in-bundle seed (FD5). | `recipeReader.ts` calls `GET /api/v1/recipes/{id}` (PR #150). The seed file `realRecipesSeed.ts` no longer exists. | `features/cooking-mode/adapters/recipeReader.ts` |
| `DELETE /api/v1/ai-planner/generations/{requestId}` has no controller mapping. | The mapping exists (`AiPlannerController`, SCRUM-126 US6). | `aiplanner/controller/AiPlannerController.java` |
| `idb` is never imported. | `features/recipe-editor/recovery.ts` imports it. | `features/recipe-editor/recovery.ts` |
| `wikicook-db` holds 21 migrations `V001`–`V503`. | 24 versioned files (`V001`, `V010`, `V101`–`V105`, `V201`–`V205`, `V210`, `V211`, `V301`–`V305`, `V401`–`V403`, `V501`, `V503`; no `V502`) and the repeatable `R__seed_recipe_taxonomy.sql`. | `wikicook-db/src/main/resources/db/migration/` |
| nginx sends no security headers. | CSP and `Referrer-Policy: no-referrer` are sent (PR #137). Compose files are unchanged since `96d0a8b` (2026-11-23). | `src/frontend/nginx-security-headers.conf` |
| Account-status emails are Planned. | `AccountAdminService`, `SignInThrottle` and `SuspensionExpiryJob` write rows to `email_outbox` (`V104`), but no class reads the table to send them and no mail template for those messages exists in `resources/mail/`. | `auth/service/AccountAdminService.java`, `resources/mail/` |

Other findings that matter for the architecture:

- **Cooksnap photos share the `media` volume.** `wikicook.review.storage.root-path` defaults to `uploads/cooksnaps/`, relative to the working directory. The `app` image runs as user `wikicook` and `/app` belongs to `root`, so that default cannot be created inside the container. The compose file therefore sets `WIKICOOK_REVIEW_STORAGE_ROOTPATH=/var/lib/wikicook/media/cooksnaps` (PR #118) (`SCRUM-89`, checked on 24/11/2026: upload returns 201 and the photo is still served after the container is recreated). On a developer machine without that variable the default creates the directory `uploads/` under the folder the application starts in.
- **Three upload paths exist.** Avatars use `common.media.MediaStorage`; recipe images use `recipe.storage.MediaStorage`; Cooksnaps use their own `review.service.StorageService`. All three write below the `media` volume.
- **`app` is also published on host port 8080**, so the API can be reached without `web`.

---

## 5. C4 Level 3 — Backend Components
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Mai Văn Hiển (MaiHien3507)*

### 5.1. Scope

This level opens the container **app**. It is one Spring Boot process with one application context. Its code comes from three Maven modules of `src/backend`:

| Maven module | Content | Depends on |
| :--- | :--- | :--- |
| `wikicook-app` | The Spring Boot application, `com.wikicook.WikiCookApplication`, and one package per feature. It scans everything under `com.wikicook`, including `com.wikicook.ai`. | `wikicook-db`, `wikicook-ai` |
| `wikicook-ai` | A plain library, package `com.wikicook.ai`: LLM and embedding clients, `live`/`mock`/`offline` modes, per-user and daily quota. It has no import from `wikicook-app`. | `wikicook-db` only in tests |
| `wikicook-db` | No Java. Only the Flyway SQL files (24 versioned files `V001` to `V503`, no `V502`, and the repeatable `R__seed_recipe_taxonomy.sql`); `app` runs them at startup. | — |

A **component** here is a feature package of `com.wikicook`, which maps one to one to a feature spec (`010` auth, `011` profile, `020` search, `030` meal plan, `031` AI planner, `040` shopping list, `060` recipe, `070` reviews, `100` admin & moderation), plus the two shared packages `common` and `devstub`. The classes are listed in Section 5.4; none was named in advance. Specs `080` (bookmarks, PR #134) and `090` (nutrition, PR #143) have no package on `main`, so they have no component; their ports are the stand-ins of Section 5.6.

Three auto-configurations register fall-back beans for ports whose real feature has not been built or has not been wired (`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`): `mealplan.port.DefaultPortsConfig`, `search.port.SearchPortsConfig` and `profile.config.ProfileDefaultsConfig`. A fourth entry, `devstub.DevStubConfig`, is on only when `wikicook.dev-stubs.enabled=true`. Each uses `@ConditionalOnMissingBean`, so a real bean replaces the fall-back without any change to the fall-back.

### 5.2. Diagram

An arrow `A --> B` means "a class of A imports a class of B". For a port, the arrow points from the package that implements it to the package that owns it, because that is where the import is (for example `profile` implements the meal planner's `DietaryProfilePort`). A **solid arrow** goes through the other feature's `api` or `port` package, through a shared contract in `common`, or through a published event. A **dotted arrow** reaches into another feature's `domain`, `controller`, `service` or `validation` package: it works, but it breaks the rule of Section 5.3 and each one is listed as a known deviation in Section 5.5.

```mermaid
flowchart LR
    BROWSER(["<b>web</b><br/>[Container]<br/>forwards /api/v1"])

    subgraph APP["app [Container: Spring Boot, one JVM]"]
        direction LR

        subgraph FEATURES["Feature components (module wikicook-app)"]
            direction TB
            AUTH["<b>auth</b><br/>[com.wikicook.auth]<br/>Accounts, sessions, JWT, Google sign-in,<br/>password and e-mail re-authentication,<br/>roles, suspension, audit, mail"]
            PROFILE["<b>profile</b><br/>[com.wikicook.profile]<br/>Public and private profile, avatar,<br/>dietary profile, password change,<br/>account deletion and closure"]
            RECIPE["<b>recipe</b><br/>[com.wikicook.recipe]<br/>Recipe wizard drafts, submit, withdraw,<br/>recipe images, recipe detail, My Recipes"]
            MEALPLAN["<b>mealplan</b><br/>[com.wikicook.mealplan]<br/>Weekly meal planner, recipe picker,<br/>shopping hand-off"]
            AIPLANNER["<b>aiplanner</b><br/>[com.wikicook.aiplanner]<br/>AI draft generation, candidates,<br/>backup plan, embedding job"]
            SEARCH["<b>search</b><br/>[com.wikicook.search]<br/>Recipe search and filters"]
            SHOPPING["<b>shoppinglist</b><br/>[com.wikicook.shoppinglist]<br/>Shopping lists, aggregation,<br/>unit conversion"]
            REVIEW["<b>review</b><br/>[com.wikicook.review]<br/>Reviews, helpful votes, reports,<br/>Cooksnap photos, auto-quarantine"]
            ADMIN["<b>admin</b><br/>[com.wikicook.admin]<br/>Moderation queue, reports, ingredient<br/>proposals, taxonomy, featured, KPI metrics"]
        end

        subgraph SHARED["Shared packages (module wikicook-app)"]
            direction TB
            COMMON["<b>common</b><br/>[com.wikicook.common]<br/>CurrentUser contract, roles, diet rules,<br/>media storage, lifecycle events, global errors"]
            DEVSTUB["<b>devstub</b><br/>[com.wikicook.devstub]<br/>DEV ONLY, off by default"]
        end

        AI["<b>ai</b><br/>[com.wikicook.ai, module wikicook-ai]<br/>LLM and embedding clients, quota"]
        MIGR["<b>db/migration</b><br/>[module wikicook-db]<br/>Flyway SQL V001 to V503"]
    end

    PG[("<b>db</b><br/>[Container]<br/>PostgreSQL + pgvector")]
    GEMINI["<b>Google Gemini API</b><br/>[External System]"]
    GOOGLE["<b>Google Sign-In</b><br/>[External System]"]
    SMTP["<b>mailpit</b><br/>[Container, dev only]"]

    BROWSER -->|"REST /api/v1"| FEATURES

    AUTH -->|"CurrentAccount, Role,<br/>AccountStatus, AvatarUrls"| COMMON
    AUTH -->|"AuthSearchViewer implements<br/>SearchViewerPort"| SEARCH
    PROFILE -->|"MealPlanDietaryAdapter implements<br/>DietaryProfilePort, PlannerProfile"| MEALPLAN
    PROFILE -->|"ShoppingDietaryAdapter implements<br/>DietaryProfilePort"| SHOPPING
    PROFILE -->|"AccountGuard, ReauthService, PasswordService,<br/>SessionControl, BlockedEmails, ClosureTokens,<br/>AuditWriter, listens to AccountResetEvent"| AUTH
    PROFILE -->|"CurrentUser, MediaStorage,<br/>AvatarUrls, roles"| COMMON
    RECIPE -->|"CurrentUser, VerifiedEmailRequired"| COMMON
    RECIPE -->|"SearchViewerPort"| SEARCH
    AIPLANNER -->|"MealPlanWriteFacade, DietaryProfilePort,<br/>PlannerProfile"| MEALPLAN
    AIPLANNER -->|"LlmClient, EmbeddingClient,<br/>AiQuotaService"| AI
    AIPLANNER -->|"CurrentUser, DietRestrictions,<br/>DietRuleSql, listens to recipe lifecycle events"| COMMON
    SEARCH -->|"DietaryProfilePort, PlannerProfile"| MEALPLAN
    SEARCH -->|"DietRestrictions, DietRuleSql"| COMMON
    MEALPLAN -->|"CurrentUser, DietRestrictions,<br/>DietRuleSql"| COMMON
    SHOPPING -->|"CurrentUser"| COMMON
    REVIEW -->|"CurrentUser"| COMMON
    REVIEW -->|"AuditWriter"| AUTH
    ADMIN -->|"AccountAdminFacade, AuditWriter,<br/>listens to AccountBannedEvent"| AUTH
    ADMIN -->|"CommunityModerationFacade"| REVIEW
    ADMIN -->|"RecipeSearchIndexFacade"| SEARCH
    ADMIN -->|"CurrentAccount, Role, AccountStatus,<br/>publishes recipe lifecycle events"| COMMON
    DEVSTUB -->|"CurrentUser"| COMMON

    COMMON -.->|"DietType"| MEALPLAN
    AIPLANNER -.->|"Meal, SlotKey, DietType, ItemSource,<br/>MondayDate, WeekCalendar"| MEALPLAN
    PROFILE -.->|"DietType"| MEALPLAN
    PROFILE -.->|"MaxCodePoints, AuthException"| AUTH
    PROFILE -.->|"StorageService"| REVIEW
    SEARCH -.->|"DietType"| MEALPLAN

    AUTH -->|"JPA, JDBC"| PG
    PROFILE -->|"JPA, JDBC"| PG
    RECIPE -->|"JPA, JDBC"| PG
    MEALPLAN -->|"JPA, JDBC"| PG
    AIPLANNER -->|"JDBC, pgvector"| PG
    SEARCH -->|"JDBC"| PG
    SHOPPING -->|"JPA"| PG
    REVIEW -->|"JPA"| PG
    ADMIN -->|"JPA, JDBC"| PG
    AI -->|"ai_requests, embeddings<br/>JDBC"| PG
    MIGR -->|"Flyway at startup"| PG
    AI -.->|"HTTPS, only in mode live"| GEMINI
    AUTH -.->|"HTTPS, only with a client id"| GOOGLE
    AUTH -->|"SMTP"| SMTP

    classDef feature fill:#0b5cad,stroke:#073b73,color:#ffffff
    classDef shared fill:#1f4e79,stroke:#0b2545,color:#ffffff
    classDef lib fill:#0b5cad,stroke:#073b73,color:#ffffff
    classDef partial fill:#d9d9d9,stroke:#4d4d4d,color:#000000,stroke-dasharray:6 4
    classDef ext fill:#8a8a8a,stroke:#4d4d4d,color:#ffffff
    classDef container fill:#5b7fa6,stroke:#0b2545,color:#ffffff

    class AUTH,PROFILE,RECIPE,MEALPLAN,AIPLANNER,SEARCH,SHOPPING,REVIEW,ADMIN feature
    class COMMON shared
    class AI,MIGR lib
    class DEVSTUB partial
    class GEMINI,GOOGLE ext
    class BROWSER,PG,SMTP container
```

The dashed border marks `devstub` (development only). `admin` does not import `recipe`: it moderates recipes with its own SQL on the recipe tables (`admin/repository/AdminRecipeModerationRepository`) and reaches the search index through `search.api.RecipeSearchIndexFacade`. Because `shoppinglist` imports no other feature, it has no outgoing arrow except to `common` and the database. The database edges are drawn per component to show which components own tables; all of them reach `db` through the same datasource of `app`.

### 5.3. Dependency Rules

The code follows one layout in every feature package. These are the rules the diagram is read against, and Section 5.5 reports where the code does not follow them.

1. **Inside a feature:** `controller` calls `service`; `service` calls `repository` and `port`; `domain` and `dto` are passive. Optional packages are `api` (what other features may call), `config`, `validation`, `security`, `mail`, `job`, `listener`, `storage` and `embedding`.
2. **Between features:** a feature uses another one only through that feature's `api` or `port` package, through a shared contract in `common`, or through a Spring event. It does not import another feature's `service`, `repository`, `controller` or `domain`.
3. **Adapters live with the implementer.** A real implementation of a port is a `@Component` in the implementing package, so the dependency points from the implementer to the owner of the port.
4. **`common` depends on no feature.**
5. **`wikicook-ai` depends on no application package.**

Checked by scanning the imports of every `.java` file under `wikicook-app/src/main` and `wikicook-ai/src/main` on `4fc9622`:

| Rule | Result |
| :--- | :--- |
| 1: a controller imports a repository | No occurrence. |
| 1: `domain` or `dto` imports a service or repository; a repository imports a service | Occurs. Three `auth.dto` classes import `auth.service.EmailNormalizer` and `recipe.repository.LookupQueryRepository` imports `recipe.service.RecipeLookups`. D7 and D8 in Section 5.5. |
| 2: a feature imports another feature's non-`api`, non-`port` package | Occurs. Listed in Section 5.5 (D2 to D6). |
| 4: `common` imports a feature | Occurs, once per class. D1 in Section 5.5. |
| 5: `wikicook-ai` imports `com.wikicook` outside `com.wikicook.ai` | No occurrence. |

### 5.4. Components

REST prefixes come from `@RequestMapping` and the mapping annotations on the controllers. "Key classes" are real class names found in the package.

| Component | Module | Responsibility | REST prefix | Key classes | Status |
| :--- | :---: | :--- | :--- | :--- | :---: |
| **auth** | app | Registration with email verification, sign-in with throttling and a BCrypt bulkhead, 15-minute JWT access tokens and a refresh cookie, Google sign-in (Authorization Code + PKCE, request kept in the signed cookie `wc_oauth`), password reset, **re-authentication** of a sensitive action (`user_sessions.reauthenticated_at`) by password or by an e-mailed link for Google-only accounts, wrong-password counter for signed-in users (`password_check_failures`), roles and suspension or ban (`AccountBannedEvent`), scheduled closing of ended suspensions, closure tokens for banned accounts, audit trail, bootstrap Administrator. Owns the Spring Security filter chain for the whole API. Exposes `AccountGuard`, `SessionControl`, `PasswordService` and `ReauthService` to other features. | `/api/v1/auth`, `/api/v1/auth/oauth2`, `/api/v1/auth/password`, `/api/v1/auth/verification`, `/api/v1/auth/reauth/email-link`, `/api/v1/admin/users`, `/api/v1/admin/audit-logs` | `security/SecurityConfig`, `security/PublicRoutes`, `security/CookieOAuth2AuthorizationRequestRepository`, `security/GoogleAuthorizationRequestResolver`, `controller/AuthController`, `GoogleStartController`, `PasswordResetController`, `ReauthEmailLinkController`, `AccountAdminController`, `AuditLogController`, `service/SignInService`, `RegistrationService`, `GoogleSignInService`, `ReauthServiceImpl`, `ReauthEmailLinkService`, `PasswordServiceImpl`, `PasswordCheckLimiter`, `AccountGuardImpl`, `SessionControlImpl`, `AccountAdminService`, `AuditService`, `mail/LinkMailer`, `job/SuspensionExpiryJob`, `config/AdminBootstrapRunner`, `api/AccountGuard`, `api/SessionControl`, `api/PasswordService`, `api/ReauthService`, `api/AccountBannedEvent` | Current. Google `intent=reauth` is not built (Section 5.6). |
| **profile** | app | Own profile and public profile page, avatar upload (WebP, size limited), dietary profile with allergens and diet type, dietary notices, ingredient suggestions, write limiter, **change and set password**, **account deletion** with cleanup of authored recipes and Cooksnaps, and **account closure** for a banned user. Supplies the real dietary profile to the meal planner, search and the shopping list. | `/api/v1/me`, `/api/v1/me/password`, `/api/v1/me/deletion`, `/api/v1/account-closure`, `/api/v1/profiles`, `/api/v1/ingredients`, `/api/v1/media/avatars` | `controller/MyProfileController`, `DietaryProfileController`, `PublicProfileController`, `AvatarMediaController`, `PasswordController`, `AccountDeletionController`, `AccountClosureController`, `service/MyProfileService`, `DietaryProfileService`, `PublicProfileService`, `PasswordChangeService`, `AccountDeletionService`, `AvatarImageProcessor`, `AccountResetCleaner`, `port/MealPlanDietaryAdapter`, `AuditWriterAdapter`, `AuthoredRecipeCleanupPort`, `CooksnapCleanupPort` | Current, with stand-in ports (Section 5.6) |
| **recipe** | app | Recipe wizard on the server: create a draft (idempotent through `client_draft_id`), save and read the draft, validate, **submit** a draft or a revised recipe for review (`DRAFT` or `REVISION_REQUESTED` to `PENDING`, verified e-mail required, rate limited), withdraw, cover and step image upload with magic-byte sniffing, editor options and ingredient suggestions, the author's list (My Recipes) and the read-only recipe detail. Approval, rejection and publication are done by `admin`, not here. | `/api/v1/recipes` (`/editor/options`, `/{id}`, `/{id}/draft`, `/{id}/submit`, `/{id}/withdraw`, `/{id}/cover`), `/api/v1/me/recipes`, `/api/v1/ingredients/suggest`, `/api/v1/media/{storageKey}` | `controller/RecipeDraftController`, `RecipeDetailController`, `RecipeCoverController`, `MyRecipesController`, `EditorOptionsController`, `IngredientSuggestController`, `MediaController`, `service/RecipeLifecycleService`, `RecipeDraftService`, `RecipeValidator`, `RecipeDetailService`, `MediaService`, `CoverImageService`, `ProposedIngredientService`, `storage/LocalMediaStorage` | Current |
| **mealplan** | app | Weekly plan with three meals per day and up to four dishes per meal, recipe picker with dietary filtering, move, replace and servings changes with conflict results, and the hand-off of a week to the shopping list. Exposes a write facade for the AI planner. | `/api/v1/meal-plans/{weekStart}`, `/api/v1/meal-plans/picker/recipes` | `controller/MealPlanController`, `PickerController`, `service/MealPlanService`, `MealPlanWriteService`, `PickerService`, `ItemMoveService`, `ShoppingHandoffService`, `api/MealPlanWriteFacade` | Current, with stand-in ports (Section 5.6) |
| **aiplanner** | app | Builds a candidate shortlist (pgvector retrieval plus diversification), asks the LLM for a draft, validates it, falls back to a backup plan without AI, cancels a running generation, and confirms a draft into the meal plan. Re-embeds recipes at startup (off by default), every night at 03:00 (Asia/Ho_Chi_Minh), and on post-commit recipe lifecycle events (`RecipePublishedEvent`, `RecipeRevisionApprovedEvent`, `RecipeArchivedEvent`). | `/api/v1/ai-planner` | `controller/AiPlannerController`, `service/GenerationService`, `CandidateService`, `DraftValidator`, `BackupPlanner`, `ConfirmService`, `embedding/EmbeddingReconcileJob`, `embedding/RecipeEmbeddingEventListener`, resource `prompts/meal-plan.v1.txt` | Current |
| **search** | app | Recipe search with keyword, taxonomy, time and difficulty filters, featured recipes, dietary conflict notices for a signed-in viewer, and in-transaction `search_vector` reindexing facade. | `/api/v1/recipes` (`/search`, `/search/options`, `/featured`) | `controller/RecipeSearchController`, `service/RecipeSearchService`, `SearchCriteriaParser`, `repository/RecipeSearchQueryRepository`, `port/SearchViewerPort`, `api/RecipeSearchIndexFacade` | Current |
| **shoppinglist** | app | Shopping lists (returned grouped by aisle; the client regroups them by dish), import of a recipe, custom items, unit conversion and ingredient aggregation. | `/api/v1/shopping-lists` | `controller/ShoppingListController`, `service/ShoppingListService`, `IngredientAggregationService`, `UnitConversionService`, `port/RecipeDetailPort` | Current, but recipe import reads a stand-in (Section 5.6) |
| **review** | app | Reviews with ratings and helpful votes, 4-target reports (`RECIPE`, `REVIEW`, `COOKSNAP`, `USER`) with rate limiting and auto-quarantine audit trail, Cooksnap photo upload with image processing, thumbnails and media serving, plus community moderation facade for `admin`. | `/api/v1` (recipe/user reports, reviews), `/api/v1/media/cooksnaps` | `controller/ReviewController`, `ReviewReportController`, `CooksnapMediaController`, `service/ReviewService`, `ReviewReportService`, `CommunityModerationService`, `CooksnapMediaService`, `ImageProcessorService`, `RateLimitingService`, `LocalStorageServiceImpl`, `api/CommunityModerationFacade` | Current |
| **admin** | app | Recipe and revision moderation queue with OCC, bulk actions and self-moderation guard; **approval publishes the recipe**: status `PUBLISHED`, `search_vector` reindexed in the same transaction, then `RecipePublishedEvent` or `RecipeRevisionApprovedEvent`; content report resolution (`HIDE`, `UNHIDE`, `DELETE`, `WARN`, `DISMISS`); proposed ingredient triage with merge and dietary notices; masked user search, moderation dossier and actor lookup; master taxonomy CRUD (`categories`, `cuisines`, `tags`, `ingredients`) with soft deactivation; featured recipes curation (`1..10`); KPI dashboard (`viewCount`); and permanent-ban recipe cascade listener. | `/api/v1/admin/moderation`, `/api/v1/admin/reports`, `/api/v1/admin/ingredient-proposals`, `/api/v1/admin/users`, `/api/v1/admin/taxonomies`, `/api/v1/admin/featured-recipes`, `/api/v1/admin/dashboard` | `controller/AdminModerationController`, `AdminReportController`, `AdminIngredientProposalController`, `AdminUserController`, `AdminTaxonomyController`, `AdminFeaturedRecipeController`, `AdminDashboardController`, `service/RecipeModerationService`, `ReportModerationService`, `IngredientProposalService`, `AdminUserQueryService`, `AdminTaxonomyService`, `FeaturedRecipeCurationService`, `AdminDashboardService`, `listener/AdminAccountBanListener`, `domain/ModerationAction` | Current |
| **common** | app | Contracts and helpers shared by the features: `CurrentUser` and `CurrentAccount`, `Role`, `AccountStatus`, role annotations (`AdministratorOnly`, `ModeratorOnly`, `VerifiedEmailRequired`), diet rules as Java and SQL (`DietRestrictions`, `DietRuleSql`), `MediaStorage` and `AvatarUrls`, recipe lifecycle events (`common.event`), `GlobalExceptionHandler`, `ClockConfig`. | — | `security/CurrentUser`, `diet/DietRestrictions`, `event/RecipePublishedEvent`, `media/MediaStorage`, `GlobalExceptionHandler` | Current |
| **devstub** | app | A fixed signed-in user and a user provisioner for development without login. Active only with `wikicook.dev-stubs.enabled=true`; the bean steps aside when a real `CurrentUser` exists. | — | `DevStubConfig`, `StubCurrentUser`, `DevUserProvisioner` | Dev only |
| **ai** | ai | Provider-neutral `LlmClient` and `EmbeddingClient`, Gemini, mock and offline implementations chosen by `wikicook.ai.mode`, a shared HTTP helper, and an `ai_requests` based quota (daily total cap, meal planner and nutrition shares). | — | `config/AiClientConfig`, `llm/GeminiLlmClient`, `embedding/GeminiEmbeddingClient`, `gemini/GeminiHttp`, `quota/AiQuotaService`, `AiRequestRepository` | Current. The quota has a `NUTRITION` share, but no code calls it (spec 090 is not on `main`). |
| **db/migration** | db | Versioned schema for users and auth, audit and suspensions, re-authentication links, ingredients, recipes and revisions, search vector, client draft id, dietary profiles, meal plans, AI requests and embeddings, nutrition table, shopping lists, community tables and admin moderation schema (`moderation_actions`, `ingredients.is_active`, `recipes.view_count`). Full table list in `database/full-schema.md`. | — | `V001__extensions.sql` to `V503__admin.sql` (24 versioned files) and `R__seed_recipe_taxonomy.sql` | Current |

### 5.5. Known Deviations

The code reaches across feature boundaries in the following places. They work and are covered by the test suite, but they are the places to change first if a feature is split or replaced.

| # | Where | What is imported | Rule broken |
| :-: | :--- | :--- | :---: |
| D1 | `common.diet.DietRestrictions`, `common.diet.DietRuleSql` | `mealplan.domain.DietType`. Because `mealplan`, `search` and `aiplanner` import `common.diet` in return, `common` and `mealplan` depend on each other (a package cycle). | 4 |
| D2 | `aiplanner` (controller, service, repository, domain and dto classes) | `mealplan.domain.Meal`, `SlotKey`, `DietType`, `ItemSource`; `mealplan.controller.MondayDate`; `mealplan.service.WeekCalendar`. The write path itself correctly goes through `mealplan.api.MealPlanWriteFacade`. | 2 |
| D3 | `profile` (`UserProfile`, `DietaryLinkRepository`, `DietaryProfileService` and three DTOs) | `mealplan.domain.DietType` | 2 |
| D4 | `profile.dto.ProfileUpdateRequest`, `profile.dto.ChangePasswordRequest`, `profile.controller.ProfileExceptionHandler`, `profile.service.AccountDeletionService` | `auth.validation.MaxCodePoints`; `auth.service.AuthException` | 2 |
| D5 | `search` (`SearchCriteria`, `SearchCriteriaParser`, `RecipeSearchQueryRepository`, `RecipeSearchService`, two DTOs) | `mealplan.domain.DietType` | 2 |
| D6 | `profile.config.ProfileDefaultsConfig`, `profile.port.JdbcCooksnapCleanup` | `review.service.StorageService`, to delete the Cooksnap files of a deleted account. | 2 |
| D7 | `auth.dto.RegisterRequest`, `ForgotPasswordRequest`, `ResendVerificationRequest` | `auth.service.EmailNormalizer` (inside the feature: a DTO reaches a service). | 1 |
| D8 | `recipe.repository.LookupQueryRepository` | `recipe.service.RecipeLookups` (inside the feature: a repository reaches a service). | 1 |

`DietType` is the one type behind D1, D3 and D5: it is a domain type of the meal planner that the whole dietary concept uses. Moving it to `common` would remove those three deviations and the `common` and `mealplan` dependency cycle in one change; this document records the situation and does not change code. D6 disappears when `review` supplies its own `CooksnapCleanupPort` bean (Section 5.6).

### 5.6. Ports and Adapters

This table lists every port that crosses a feature boundary and what is behind it today. A port with a real adapter is **Current**; the others are **Stand-in** or not connected. A stand-in is a working default, not a missing feature: for the ports below that name `060`, the recipe package is on `main` but has not taken the port over.

| Port (owner) | Behind it today | Used by | Status |
| :--- | :--- | :--- | :---: |
| `common.security.CurrentUser` / `CurrentAccount` | `auth.security.SecurityContextCurrentAccount`. `devstub.StubCurrentUser` only with `wikicook.dev-stubs.enabled=true`. | Controllers of every feature (including `recipe.controller.RecipeAuthor`) | Current |
| `mealplan.port.DietaryProfilePort`, `PlannerProfile` | `profile.port.MealPlanDietaryAdapter` | `mealplan`, `aiplanner`, `search` | Current |
| `search.port.SearchViewerPort` | `auth.security.AuthSearchViewer`. Fall-backs: `DevHeaderSearchViewer` (dev stubs on) and a guest viewer. | `search`, `recipe.controller.RecipeDetailController` | Current |
| `mealplan.api.MealPlanWriteFacade` | `mealplan.service.MealPlanWriteService` | `aiplanner.service.ConfirmService` | Current |
| `mealplan.port.RecipeSummaryPort` | `JdbcRecipeSummaryAdapter` from `DefaultPortsConfig`, which reads the recipe tables directly. `recipe` does not provide an adapter. | `mealplan` | Stand-in |
| `mealplan.port.CollectionRecipePort` | A lambda returning an empty set (`DefaultPortsConfig.noCollections`). Bookmarks (080, PR #134) are not on `main`. | `mealplan` | Stand-in |
| `mealplan.port.DayNutritionPort` | A lambda returning an empty map (`DefaultPortsConfig.noNutrition`). Nutrition (090, PR #143) is not on `main`. | `mealplan` | Stand-in |
| `shoppinglist.port.RecipeDetailPort` | `SeedRecipeDetailAdapter`: a small in-memory set of recipes written in the class, registered only when no other bean exists. Importing a recipe into a shopping list therefore does not read the recipes in `db`. The real source is PR #119 (open). | `shoppinglist.service.ShoppingListService` | Stand-in |
| `shoppinglist.port.DietaryProfilePort` | `profile.port.ShoppingDietaryAdapter` exists. No class of `shoppinglist` uses the port. | None | Implemented, unused |
| `shoppinglist.port.MealPlanHandoffPort` | Declared. No implementer and no user. The meal planner's own `MealPlanShoppingFacade` (implemented by `ShoppingHandoffService`) serves `GET` of the hand-off from `MealPlanController` and is not connected to the shopping list. | None | Not connected |
| `search.api.RecipeSearchIndexFacade` | Implemented as `@Service` in `search.api` (`UPDATE recipes SET search_vector = f_recipe_search_vector(id)`). | `admin` (`RecipeModerationService`, `IngredientProposalService`, `AdminTaxonomyService`) | Current |
| `review.api.CommunityModerationFacade` | `review.service.CommunityModerationService` (locks recipe row and recalculates ratings without bumping `recipes.version`). | `admin.service.ReportModerationService` | Current |
| `common.event.RecipePublishedEvent`, `RecipeRevisionApprovedEvent`, `RecipeArchivedEvent` | Published by `admin` (`RecipeModerationService`, `ReportModerationService`, `AdminAccountBanListener`) after the database change; consumed after commit by `aiplanner.embedding.RecipeEmbeddingEventListener`, which creates or removes the recipe embedding. `recipe` publishes no event itself: a recipe becomes `PUBLISHED` only through admin approval. | `aiplanner` | Current |
| `profile.port.ProfileAuditPort` | `profile.port.AuditWriterAdapter` (built in `ProfileDefaultsConfig`), which writes one `audit_logs` row through `auth.api.AuditWriter`. | `profile.service.MyProfileService`, `DietaryProfileService`, `PasswordChangeService`, `AccountDeletionService` | Current |
| `profile.port.AuthoredRecipeCleanupPort` | `JdbcAuthoredRecipeCleanup`: deletes the unpublished recipes of a deleted account straight in SQL. `recipe` provides no bean. | `profile.service.AccountDeletionService` | Stand-in |
| `profile.port.CooksnapCleanupPort` | `JdbcCooksnapCleanup`: deletes the Cooksnap rows and files of a deleted account (D6). `review` provides no bean. | `profile.service.AccountDeletionService` | Stand-in |
| `profile.port.IngredientCatalogPort`, `CuisineCatalogPort`, `PublicRecipesPort` | `JdbcIngredientCatalog`, `JdbcCuisineCatalog`, `JdbcPublicRecipes`: direct SQL on tables of other specs (060, 100). | `profile` | Stand-in |
| `common.media.MediaStorage` | `LocalDiskMediaStorage`, created by `ProfileDefaultsConfig` at `WIKICOOK_MEDIA_DIR`. `recipe.storage.MediaStorage` is a separate interface with `LocalMediaStorage` at `wikicook.media.dir`. | `profile` (avatars); `recipe` (recipe images) | Current |
| `auth.api` (`AccountAdminFacade`, `AuditWriter`, `AccountBannedEvent`, `AccountResetEvent`, `BlockedEmails`, `ClosureTokens`, `AccountGuard`, `SessionControl`, `PasswordService`, `ReauthService`) | Implemented in `auth.service` (`AccountGuardImpl`, `SessionControlImpl`, `PasswordServiceImpl`, `ReauthServiceImpl`); `AccountBannedEvent` published on permanent ban. | `review` (`AuditWriter`), `admin` (`AccountAdminFacade`, `AuditWriter`, `AccountBannedEvent`), `profile` (`AccountGuard`, `SessionControl`, `PasswordService`, `ReauthService`, `BlockedEmails`, `ClosureTokens`, `AuditWriter`, `AccountResetEvent`) | Current |
| Google re-authentication (`intent=reauth`) | **Not built.** `auth.security.GoogleAuthorizationRequestResolver` answers "not mine" for it and `GoogleStartController` returns the user as a cancelled re-authentication, so it can never fall back to a plain sign-in. There is no `GoogleReauthService` class. | — | Planned (T149b) |

### 5.7. Key Flows

**Re-authentication of a Google-only account by e-mail link (`SCRUM-100`, PR #139, current).** A signed-in user without a password opens a sensitive page (`/profile/delete`); the SPA asks for a fresh proof, and a Google-only account gets an e-mailed link instead of a password field. The stamp belongs to the session that asked, so the link can be opened in another browser.

```mermaid
sequenceDiagram
    autonumber
    actor U as Member (Google-only account)
    participant SPA as web (React SPA)
    participant RC as ReauthEmailLinkController
    participant RS as ReauthEmailLinkService
    participant DB as db
    participant ML as LinkMailer (Mailpit)
    participant AG as AccountDeletionService

    U->>SPA: Opens /profile/delete
    SPA->>RC: POST /api/v1/auth/reauth/email-link
    RC->>RS: send link for this session
    RS->>DB: insert one_time_tokens (REAUTH_EMAIL, session_id), email_send_requests (REAUTH_EMAIL)
    RS-->>ML: e-mail with link to /reauth/confirm
    U->>SPA: Opens the link (same or another browser)
    SPA->>RC: POST /api/v1/auth/reauth/email-link/confirm
    RC->>RS: confirm token
    RS->>DB: update user_sessions.reauthenticated_at of the token session
    U->>SPA: Confirms deletion
    SPA->>AG: POST /api/v1/me/deletion
    AG->>DB: ReauthService checks a recent reauthenticated_at, then deletes the account
```

The Google variant (`GET /api/v1/auth/oauth2/google?intent=reauth`, then Google, then the callback stamping `reauthenticated_at` without creating a session) is the design of spec 010 R7 and is **not on `main`** (Section 5.6). Nothing in the code path above calls Google.

**Recipe from draft to search result (`060`, `100`, `020`; current for every step except the detail page).**

```mermaid
sequenceDiagram
    autonumber
    actor A as Member (author)
    actor M as Moderator
    participant RC as recipe controllers
    participant AM as admin RecipeModerationService
    participant SX as search RecipeSearchIndexFacade
    participant EV as aiplanner RecipeEmbeddingEventListener
    participant DB as db

    A->>RC: POST /api/v1/recipes (client draft id), PUT /{id}/draft, POST /{id}/cover
    RC->>DB: recipes status DRAFT, recipe_ingredients, recipe_steps, recipe_media
    A->>RC: POST /api/v1/recipes/{id}/submit (verified e-mail)
    RC->>DB: status PENDING, recipe_status_history
    M->>AM: POST /api/v1/admin/moderation/recipes/{id}/approve
    AM->>DB: status PUBLISHED, recipe_status_history, audit_logs
    AM->>SX: reindex(recipeId) in the same transaction
    SX->>DB: UPDATE recipes SET search_vector = f_recipe_search_vector(id)
    AM-->>EV: RecipePublishedEvent (after commit)
    EV->>DB: upsert recipe_embeddings
    A->>RC: GET /api/v1/recipes/search (search) and GET /api/v1/recipes/{id} (detail)
```

The detail endpoint `GET /api/v1/recipes/{id}` is on `main` (`RecipeDetailController`) and is used by cooking mode. The recipe detail **page** of the SPA (PR #119) is not on `main`: `/recipes/:id` still opens the reviews page.

### 5.8. Results to Coordinate With Section 6

The frontend diagram uses the same REST prefixes as the table in Section 5.4 and the container names `web` and `app` of Section 4. Where a frontend feature depends on a stand-in or not-connected port of Section 5.6 (recipe import into a shopping list, collections, nutrition), the data it shows is not backed by the full backend feature; Section 6.6 lists those screens.

---

## 6. C4 Level 3 — Frontend Components
*Performed by: Nguyễn Thành Dự (ThanhDu14) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Nguyễn Thành Dự (ThanhDu14); Mai Văn Hiển (MaiHien3507) (final update)*

### 6.1. Scope

This level opens the container **web** of Section 4. At run time `web` is nginx serving static files; the components below are the parts of the React 18 single-page application that those files contain and that run in the user's browser. The code is `src/frontend/src/`, built by Vite (`npm run build`) into the `web` image.

A **component** here is a folder of `src/frontend/src/features/`, which maps one to one to a feature spec (`010` auth, `011` profile, `020` search, `030` meal planner, `031` AI planner, `040` shopping list, `050` cooking mode, `060` recipe editor, `070` reviews, `100` admin & moderation), plus the app shell `src/app/` and the two shared folders `shared/api` and `shared/ui`. Inside a feature the usual sub-folders are `pages`, `components`, `hooks`, `api` (or `services`) and `lib`; `cooking-mode` adds `domain`, `adapters`, `runtime` and `i18n`; `recipe-editor` keeps its files flat.

Every statement in this section was first checked against `origin/main` at commit `ce7c7a3` (2026-11-20) and was re-checked for the final version (`SCRUM-110`) against `4fc9622` (2026-12-09), using `routes.tsx`, `App.tsx`, `main.tsx`, `package.json`, `vite.config.ts` and an import scan of every non-test `.ts` and `.tsx` file under `src/frontend/src`. Test files (`*.test.*`, `__tests__/`, `test/`), `src/test/` and the MSW handlers under `src/mocks/` are not components. Status values are those of Section 4.1, plus **Partial** (the component works but part of what it shows is not backed by the real backend feature).

### 6.2. Diagram

The conventions of Sections 4.2 and 5.2 apply: **solid lines are always configured; dashed lines exist only under a condition**, written on the line. Arrows point in the direction of the call or import. REST prefixes are those of Section 5.4; all calls are relative to `/api/v1` on the same origin and reach `app` through the nginx proxy of `web`.

```mermaid
flowchart TB
    USER(["<b>Users</b><br/>[Person]<br/>web browser"])

    subgraph WEB["web — React SPA running in the browser (src/frontend/src)"]
        direction TB
        SHELL["<b>App shell and router</b><br/>[Component: app/]<br/>main.tsx, App.tsx, routes.tsx,<br/>AppLayout, NotFoundPage, HealthBadge"]

        subgraph FEATURES["Feature components (src/features)"]
            direction TB
            AUTH["<b>auth</b> (010)<br/>AuthProvider, guards, sign-in pages,<br/>ReauthConfirmPage, authApi"]
            PROFILE["<b>profile</b> (011)<br/>account, edit profile, dietary profile,<br/>SecurityPage, DeleteAccountPage,<br/>AccountClosurePage, GoodbyePage"]
            RECIPEED["<b>recipe-editor</b> (060)<br/>RecipeWizardPage, MyRecipesPage,<br/>useRecipeDraft, recovery"]
            SEARCH["<b>search</b> (020)<br/>HomePage, SearchResultsPage,<br/>searchApi"]
            MEAL["<b>meal-planner</b> (030)<br/>MealPlannerPage, WeekGrid, RecipePicker,<br/>mealPlanApi, aiPlannerEntry"]
            AIP["<b>ai-planner</b> (031)<br/>register.ts, DraftLayer, useAiDraft,<br/>aiPlannerApi"]
            SHOP["<b>shopping-list</b> (040)<br/>ShoppingListPage, ShoppingHistoryPage,<br/>shoppingListApi"]
            REV["<b>reviews</b> (070)<br/>RecipeReviewsPage, ReviewSection,<br/>reviewApi"]
            ADMIN["<b>admin</b> (100)<br/>AdminLayout, moderation, reports,<br/>proposals, users, taxonomies,<br/>featured, dashboard, audit-logs,<br/>adminSlotRegistry"]
            COOK["<b>cooking-mode</b> (050)<br/>CookingPage, CookingRuntimeProvider,<br/>timer and session domain, recipeReader"]
        end

        API["<b>shared/api</b><br/>[Component]<br/>client.ts: API_BASE /api/v1, bearer token,<br/>one refresh on 401; session.ts; safeRedirect.ts"]
        UI["<b>shared/ui</b><br/>[Component]<br/>Banner, Icon, TextField, PasswordField,<br/>RecipeCard"]
        STORE[("<b>Browser storage and APIs</b><br/>localStorage, sessionStorage, IndexedDB,<br/>BroadcastChannel, Wake Lock,<br/>Web Speech, Notification")]
    end

    APP["<b>app</b><br/>[Container: Spring Boot, Section 5]<br/>REST API /api/v1"]

    USER -->|"Opens pages<br/>[HTTP, port 3000]"| SHELL
    SHELL -->|"Routes to pages, wraps AuthProvider"| AUTH
    SHELL -->|"/profile, /profile/edit, /profile/dietary,<br/>/profile/security, /profile/delete,<br/>/account-closure, /goodbye, /profiles/:id"| PROFILE
    SHELL -->|"/me/recipes, /recipes/new,<br/>/recipes/:id/edit"| RECIPEED
    SHELL -->|"/ and /search"| SEARCH
    SHELL -->|"/meal-planner"| MEAL
    SHELL -->|"/shopping-list, /shopping-list/history"| SHOP
    SHELL -->|"/recipes/:id"| REV
    SHELL -->|"/admin/* (Moderator &<br/>Administrator guards)"| ADMIN
    SHELL -->|"/cooking/:recipeId,<br/>CookingRuntimeProvider"| COOK
    SHELL -->|"main.tsx imports register.ts"| AIP

    AIP -->|"Registers button and draft hook<br/>in meal-planner/lib/aiPlannerEntry"| MEAL
    PROFILE -->|"useAuth, AccountAvatar, AuthShell,<br/>UnsavedChangesDialog, authApi"| AUTH
    RECIPEED -->|"useAuth, guards,<br/>UnsavedChangesDialog"| AUTH
    REV -->|"authContext"| AUTH
    ADMIN -->|"useAuth, hasRole,<br/>SessionExpiredDialog"| AUTH

    AUTH --> API
    PROFILE --> API
    RECIPEED --> API
    SEARCH --> API
    MEAL --> API
    AIP --> API
    SHOP --> API
    REV --> API
    ADMIN --> API
    COOK --> API
    SEARCH --> UI
    AUTH --> UI
    PROFILE --> UI
    ADMIN --> UI

    API -->|"/api/v1/auth, /auth/password,<br/>/auth/verification, /auth/reauth/email-link,<br/>/me, /me/password, /me/deletion, /account-closure,<br/>/profiles, /ingredients, /recipes, /me/recipes,<br/>/meal-plans, /ai-planner, /shopping-lists,<br/>/reviews, /cooksnaps, /media/*, /admin/*<br/>[HTTPS or HTTP, REST JSON, multipart]"| APP
    AUTH -.->|"Full-page redirect to /api/v1/auth/oauth2/google<br/>only when a Google client id is set"| APP

    AUTH --> STORE
    AIP --> STORE
    RECIPEED --> STORE
    COOK --> STORE

    subgraph LEGEND["Legend"]
        direction LR
        L1["Always"] --> L2["Always"]
        L3["Conditional"] -.-> L4["Conditional"]
    end

    classDef person fill:#1f4e79,stroke:#0b2545,color:#ffffff
    classDef component fill:#1a73c7,stroke:#073b73,color:#ffffff
    classDef shared fill:#3d8ad6,stroke:#073b73,color:#ffffff
    classDef container fill:#0b5cad,stroke:#073b73,color:#ffffff
    classDef store fill:#8a8a8a,stroke:#4d4d4d,color:#ffffff
    classDef legend fill:#ffffff,stroke:#4d4d4d,color:#000000

    class USER person
    class SHELL,AUTH,PROFILE,RECIPEED,SEARCH,MEAL,AIP,SHOP,REV,ADMIN,COOK component
    class API,UI shared
    class APP container
    class STORE store
    class L1,L2,L3,L4 legend
```

Imports of `shared/ui` by `meal-planner`, `shopping-list` and `reviews` are not drawn: those features use their own `Icon` and `Overlay` copies (Section 6.5). The in-bundle recipe seed of the earlier version is gone: `cooking-mode` now reads recipes from `app` (Section 6.5).

### 6.3. Dependency Rules

1. **One way to the backend:** every call to `app` goes through `shared/api/client.ts` (`api.*`, `fetchJson`, `API_BASE`), which adds the bearer token, the `X-WikiCook-Client: web` header on `/auth/*`, and one refresh (`POST /api/v1/auth/refresh`) after a 401.
2. **Between features:** a feature uses another one only through an explicit extension point (such as `meal-planner/lib/aiPlannerEntry.ts` and `admin/lib/adminSlotRegistry.ts` for Spec `090`) or through the auth context (`useAuth`, `hasRole`, `SessionExpiredDialog`); it does not import another feature's `components`, `hooks`, `lib`, `strings` or `types`.
3. **`shared` depends on no feature**, and a feature does not import the app shell.
4. **Only `app/` and `main.tsx` wire features together** (routes, providers, the AI planner registration).
5. **Production code does not import test code.**

Checked by scanning the imports of every non-test `.ts` and `.tsx` file under `src/frontend/src` on `4fc9622`:

| Rule | Result |
| :--- | :--- |
| 1: `fetch`, `XMLHttpRequest` or `axios` outside `shared/api/client.ts` | No occurrence. `GoogleButton` changes `window.location` to `/api/v1/auth/oauth2/google`; that is a page navigation, not an API call. |
| 2: a feature imports another feature's internals | Occurs. FD2, FD3, FD7 and FD8 in Section 6.5. |
| 3: `shared` imports a feature; a feature imports `app/` | Occurs, once each. FD1 and FD4. |
| 4: a feature registers itself outside `app/` and `main.tsx` | No occurrence. `ai-planner/register.ts` is imported only by `main.tsx`. |
| 5: a non-test file imports from `__tests__/`, `test/` or `mocks/` | No occurrence. (The earlier FD5 no longer applies.) |

### 6.4. Components

"Routes" come from `src/app/routes.tsx`; "Backend prefix" is matched to the `@RequestMapping` prefixes of Section 5.4.

| Component | Folder | Responsibility | Routes | Backend prefix (Section 5.4 component) | Key files | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **App shell and router** | `src/app/`, `src/main.tsx` | Mounts the app, the router with React Router v7 future flags, `AuthProvider` and `CookingRuntimeProvider`; the shared layout with navigation, account menu, email-verification banner and session-expired dialog; the not-found page; a health badge. Imports `ai-planner/register` before render. | All routes; `*` → `NotFoundPage` | `/actuator/health` (HealthBadge, through `web`) | `App.tsx`, `routes.tsx`, `AppLayout.tsx`, `NotFoundPage.tsx`, `HealthBadge.tsx`, `CookingRuntimeProvider.tsx` (re-export), `main.tsx` | Current |
| **auth** | `features/auth/` | Sign-in, registration, Google sign-in redirect, email verification, password reset, **e-mail re-authentication confirmation**, account status, access denied; route guards (`RequireAuth`, `RedirectIfAuthenticated`); the session context, synchronised between tabs with `BroadcastChannel`. | `/login`, `/register`, `/forgot-password`, `/reset-password`, `/auth/callback`, `/check-email`, `/verify-email`, `/reauth/confirm`, `/account-status`, `/access-denied` | `/api/v1/auth`, `/api/v1/auth/password`, `/api/v1/auth/verification`, `/api/v1/auth/reauth/email-link`, `/api/v1/auth/oauth2` (auth) | `AuthProvider.tsx`, `guards.tsx`, `api/authApi.ts`, `pages/LoginPage.tsx`, `pages/RegisterPage.tsx`, `pages/ReauthConfirmPage.tsx`, `components/GoogleButton.tsx`, `components/SessionExpiredDialog.tsx` | Current |
| **profile** | `features/profile/` | My account, profile editing with avatar upload (multipart), dietary profile with allergens, diet type, excluded ingredients and cuisines, dietary notices, public profile page, **security page** (change or set a password, e-mail re-authentication step), **account deletion** flow, **account closure** for a banned user (closure token from a link, no session) and the goodbye page. | `/profile`, `/profile/edit`, `/profile/dietary`, `/profile/security`, `/profile/delete`, `/account-closure`, `/goodbye`, `/profiles/:id` | `/api/v1/me`, `/api/v1/me/password`, `/api/v1/me/deletion`, `/api/v1/account-closure`, `/api/v1/profiles`, `/api/v1/ingredients`, `/api/v1/media/avatars` (profile), `/api/v1/auth/reauthenticate`, `/api/v1/auth/reauth/email-link` (auth) | `api/profileApi.ts`, `api/dietaryApi.ts`, `api/accountApi.ts`, `pages/MyAccountPage.tsx`, `pages/EditProfilePage.tsx`, `pages/DietaryProfilePage.tsx`, `pages/PublicProfilePage.tsx`, `pages/SecurityPage.tsx`, `pages/DeleteAccountPage.tsx`, `pages/AccountClosurePage.tsx`, `pages/GoodbyePage.tsx`, `components/EmailReauthStep.tsx` | Current |
| **recipe-editor** | `features/recipe-editor/` | Multi-step recipe wizard (the server keeps `last_wizard_step` 1 to 6), draft save with version conflict handling, cover image upload, submit and withdraw, local draft recovery in IndexedDB (`idb`) that is cleared on sign-out or account switch (`useDraftPrivacy`), and the author's list "My Recipes" by status. | `/me/recipes`, `/recipes/new`, `/recipes/:id/edit` (member) | `/api/v1/recipes` (`/editor/options`, `/{id}/draft`, `/{id}/submit`, `/{id}/withdraw`, `/{id}/cover`), `/api/v1/me/recipes`, `/api/v1/ingredients/suggest` (recipe) | `api.ts`, `model.ts`, `recovery.ts`, `useRecipeDraft.ts`, `useDraftPrivacy.ts`, `RecipeWizardPage.tsx`, `MyRecipesPage.tsx`, `WizardFields.tsx`, `WizardDialog.tsx`, `RecipeReview.tsx` | Current |
| **search** | `features/search/` | Home page with featured recipes, search results with keyword, filters, sort and pagination, dietary notice for a signed-in viewer. | `/`, `/search` | `/api/v1/recipes` (`/search`, `/search/options`, `/featured`) (search) | `api/searchApi.ts`, `hooks/useRecipeSearch.ts`, `pages/HomePage.tsx`, `pages/SearchResultsPage.tsx`, `lib/searchState.ts` | Current |
| **meal-planner** | `features/meal-planner/` | Weekly plan (week grid on desktop, day view on mobile), recipe picker, move, replace, servings, clear day, offline notice, "create shopping list" button. Owns the extension point through which `ai-planner` adds its button and draft layer. | `/meal-planner` (member) | `/api/v1/meal-plans/{weekStart}`, `/api/v1/meal-plans/picker/recipes` (mealplan) | `api/mealPlanApi.ts`, `hooks/useWeekPlan.ts`, `pages/MealPlannerPage.tsx`, `components/WeekGrid.tsx`, `components/RecipePicker.tsx`, `lib/aiPlannerEntry.ts` | Partial (Section 6.6) |
| **ai-planner** | `features/ai-planner/` | "Tạo bằng AI" dialog, generation progress with abort and server-side cancel, the unsaved draft shown over the calendar, leave-draft guard, confirm into the plan, per-slot suggestions and swaps, limit and not-enough-recipes messages. Has no route of its own; it plugs into `meal-planner`. Keeps the draft in `sessionStorage` / `localStorage`. | None (inside `/meal-planner`) | `/api/v1/ai-planner` (`/weeks/{weekStart}/options`, `/generations`, `/generations/{requestId}`, `/suggestions`, `/confirm`) (aiplanner) | `register.ts`, `api/aiPlannerApi.ts`, `hooks/useAiDraft.ts`, `hooks/useLeaveGuard.ts`, `components/AiGenerateDialog.tsx`, `components/DraftLayer.tsx` | Current |
| **shopping-list** | `features/shopping-list/` | Active list grouped by dish (spec 040 Q14, `services/byDish.ts`), custom items, check-off, item provenance, archive and restore, history. | `/shopping-list`, `/shopping-list/history` (member, `offlineFirst` handle); `/shopping-list/import` redirects to `/shopping-list` | `/api/v1/shopping-lists` (shoppinglist) | `services/shoppingListApi.ts`, `hooks/useShoppingList.ts`, `ShoppingListPage.tsx`, `ShoppingHistoryPage.tsx`, `components/ChecklistScreen.tsx` | Partial (Section 6.6) |
| **reviews** | `features/reviews/` | Reviews and ratings of a recipe, rating breakdown, Cooksnap upload (multipart, 5 MB per file) and lightbox, helpful votes, reports. | `/recipes/:id` | `/api/v1/recipes/{recipeId}/reviews`, `/api/v1/reviews`, `/api/v1/cooksnaps`, `/api/v1/media/cooksnaps` (review) | `RecipeReviewsPage.tsx`, `ReviewSection.tsx`, `services/reviewApi.ts`, `hooks/useReviews.ts`, `components/ReviewForm.tsx`, `components/CooksnapUploader.tsx` | Partial (Section 6.6) |
| **admin** | `features/admin/` | Admin layout with live queue badges, role-guarded routes, recipe/revision moderation & diff (`AD02`–`AD04`), report triage (`AD05`–`AD06`), proposed ingredient triage (`AD11`), masked user search & governance (`AD07`), 4-tab taxonomies (`AD08`), featured pinning (`AD09`), KPI dashboard (`AD01`), read-only audit log viewer (`AD10`), and Spec `090` nutrition admin slot (`adminSlotRegistry.ts`, empty until PR #143). | `/admin`, `/admin/moderation`, `/admin/moderation/:id`, `/admin/reports`, `/admin/reports/:id`, `/admin/ingredient-proposals`, `/admin/users`, `/admin/taxonomy`, `/admin/featured`, `/admin/nutrition`, `/admin/audit-logs` | `/api/v1/admin/*` (`moderation`, `reports`, `ingredient-proposals`, `users`, `taxonomies`, `featured-recipes`, `dashboard`, `audit-logs`) (admin, auth) | `api/adminApi.ts`, `components/AdminLayout.tsx`, `components/RejectOrRevisionDialog.tsx`, `lib/adminSlotRegistry.ts`, `pages/AdminDashboardPage.tsx`, `ModerationQueuePage.tsx`, `ModerationDetailPage.tsx`, `ReportsQueuePage.tsx`, `ReportDetailPage.tsx`, `IngredientProposalsPage.tsx`, `AdminUsersPage.tsx`, `AdminTaxonomyPage.tsx`, `AdminFeaturedPage.tsx`, `AdminAuditLogsPage.tsx`, `AdminNutritionSlotPage.tsx`, `strings.vi.ts`, `types.ts` | Current |
| **cooking-mode** | `features/cooking-mode/` | Step-by-step cooking screen outside the app layout: steps, ingredient drawer, timers that keep running in the background, voice commands and read-aloud, screen wake lock, resume of an interrupted session. Loads the recipe from the 060 detail endpoint and maps it to a session snapshot. | `/cooking/:recipeId` | `/api/v1/recipes/{id}` (recipe) | `pages/CookingPage.tsx`, `runtime/CookingRuntimeProvider.tsx`, `domain/sessionReducer.ts`, `domain/timerEngine.ts`, `adapters/recipeReader.ts`, `adapters/recipeSnapshotMapper.ts`, `adapters/speechAdapter.ts`, `adapters/sessionPersistence.ts` | Current |
| **shared/api** | `shared/api/` | The single HTTP client: base `/api/v1`, JSON and multipart helpers, RFC 7807 errors as `ApiError`, bearer header, one shared refresh after 401, auth events; the access token is kept in memory only (`session.ts` removes keys of earlier builds from `localStorage`); safe redirect targets. | — | All of the above, plus `POST /api/v1/auth/refresh` | `client.ts`, `session.ts`, `safeRedirect.ts` | Current |
| **shared/ui** | `shared/ui/` | Reusable primitives: banner, icon, text and password fields, field ids, recipe card. | — | — | `Banner.tsx`, `Icon.tsx`, `TextField.tsx`, `PasswordField.tsx`, `RecipeCard.tsx`, `useFieldIds.ts` | Current |

### 6.5. Known Deviations

| # | Where | What is imported or done | Rule broken |
| :-: | :--- | :--- | :---: |
| FD1 | `shared/ui/RecipeCard.tsx` | `features/search/types` and `features/search/strings.vi`. The shared card depends on the search feature. | 3 |
| FD2 | `ai-planner` (`AiGenerateButton`, `AiGenerateDialog`, `DraftBar`, `DraftLayer`, `GenerationProgress`, `LeaveDraftDialog`, `LimitReachedMessage`, `NotEnoughRecipesMessage`, `useAiDraft`, `types.ts`) | `meal-planner/components/Icon`, `Overlay`, `RecipePicker`; `meal-planner/strings.vi`; `meal-planner/types`. The registration itself correctly goes through `meal-planner/lib/aiPlannerEntry`. | 2 |
| FD3 | `profile` (`AccountLayout`, `AvatarPicker`, `MyAccountPage`, `EditProfilePage`, `DietaryProfilePage`, `PublicProfilePage`, and the security, deletion and closure pages) | `auth/components/AccountAvatar`, `AuthShell`, `UnsavedChangesDialog`; `auth/hooks/useSignOut`, `useUnsavedChangesBlocker`; `auth/lib/initials`, `auth/lib/problem`; `auth/api/authApi`. Use of `useAuth` is the allowed auth context. | 2 |
| FD4 | `reviews/RecipeReviewsPage.tsx` | `app/NotFoundPage`: a feature imports the app shell. (`ReviewSection` importing `auth/authContext` is the allowed auth context.) | 3 |
| FD6 | `meal-planner`, `shopping-list`, `reviews` | Each has its own `components/Icon.tsx` (and `meal-planner` and `shopping-list` an `Overlay.tsx`) next to `shared/ui/Icon.tsx`. Not a broken rule, but duplication to remove when a feature is touched. | — |
| FD7 | `recipe-editor` (`RecipeWizardPage`, `useRecipeDraft`) | `auth/components/UnsavedChangesDialog`, `auth/hooks/useUnsavedChangesBlocker`, `auth/guards`. Use of `useAuth` and `authContext` is the allowed auth context. | 2 |
| FD8 | `admin` | `auth/lib/roles` and `auth/types` (type and role helper, besides the allowed `useAuth` and `SessionExpiredDialog`). | 2 |

The earlier deviation FD5 (cooking mode reading recipes from a bundled seed and a test fixture) was removed: `recipeReader.ts` now calls `GET /api/v1/recipes/{id}` and the seed file no longer exists. Its number is not reused.

Other findings:

- `shopping-list/components/PreImportBottomSheet.tsx` and `RecipeIngredientsPanel.tsx` are imported by no page. `useShoppingList.importRecipe` exists, but no screen on `main` offers recipe import (the screens belong to PR #119).
- `RecipeReviewsPage` still takes the recipe title from the router state of the card that linked to it. `GET /api/v1/recipes/{id}` exists on the backend, but the page does not call it; the recipe detail page is part of PR #119.
- `src/mocks/handlers/recipe.ts` and `recipe-fixtures.ts` are MSW handlers used only by tests; no production file imports `src/mocks/`.
- The `offlineFirst` route handle of the shopping list only keeps the session-expired dialog away; the list itself is not stored in the browser.

### 6.6. Frontend Dependencies on Backend Stand-ins

Following Section 5.8, these are the screens whose data is not backed by the full backend feature:

| Frontend component and screen | Backend port (Section 5.6) | What the user sees |
| :--- | :--- | :--- |
| `meal-planner`, `DayNutritionBadge` in `WeekGrid` | `mealplan.port.DayNutritionPort` — empty map (090 not on `main`) | No nutrition figure for any day. |
| `meal-planner`, `RecipePicker` and the bookmark filter | `mealplan.port.CollectionRecipePort` — empty set (080 not on `main`) | No recipe is ever marked as saved. |
| `meal-planner`, dish names and photos in slots and picker | `mealplan.port.RecipeSummaryPort` — direct SQL on recipe tables | Real data from `db`, but not through the `recipe` component. |
| `meal-planner`, "Đi chợ" / shopping hand-off; `/shopping-list/import` | `mealplan.MealPlanShoppingFacade` is served, `shoppinglist.port.MealPlanHandoffPort` is not connected | The route redirects to `/shopping-list`; a week is not imported into the list. |
| `shopping-list`, recipe import (`importRecipe`) | `shoppinglist.port.RecipeDetailPort` — `SeedRecipeDetailAdapter`, in-memory recipes | Not reachable from any screen today (Section 6.5); when it is, imports would use the seed, not `db`. |
| `profile`, ingredient and cuisine pickers | `profile.port.IngredientCatalogPort`, `CuisineCatalogPort` — direct SQL | Real data from `db`. |
| `profile`, `DeleteAccountPage` | `profile.port.AuthoredRecipeCleanupPort`, `CooksnapCleanupPort` — direct SQL | Deletion works; recipes and Cooksnaps are removed by SQL in `profile`, not by `recipe` and `review`. |
| `reviews`, recipe title on `/recipes/:id` | `GET /api/v1/recipes/{id}` exists, but the page does not call it (no detail page until PR #119) | The title comes from the router state of the card that linked to the page. |
| `admin`, `/admin/nutrition` | None — 090 is not on `main` | An empty slot page. |

### 6.7. Code-to-Diagram Parity Verification

Every component drawn in Sections 5.2 and 6.2 is listed with the path it was checked against. "Exists" was verified by a script that tests each path on `4fc9622`; backend key classes of Section 5.4 were checked one by one by the same script. The diagram of Section 5.2 has 13 component boxes, the diagram of Section 6.2 has 14, and the tables below have 13 and 14 rows (the FE → BE contract row is a check, not a component).

| Level | Component | Path in `src/` | Exists | Note |
| :---: | :--- | :--- | :---: | :--- |
| FE | App shell and router | `frontend/src/app/`, `frontend/src/main.tsx` | Yes | 7 non-test files in `app/`. |
| FE | auth | `frontend/src/features/auth/` | Yes | |
| FE | profile | `frontend/src/features/profile/` | Yes | Includes `pages/SecurityPage.tsx`, `DeleteAccountPage.tsx`, `AccountClosurePage.tsx`, `GoodbyePage.tsx`. |
| FE | recipe-editor | `frontend/src/features/recipe-editor/` | Yes | New since the first version of this table. |
| FE | search | `frontend/src/features/search/` | Yes | |
| FE | meal-planner | `frontend/src/features/meal-planner/` | Yes | |
| FE | ai-planner | `frontend/src/features/ai-planner/` | Yes | No route; registered by `main.tsx`. |
| FE | shopping-list | `frontend/src/features/shopping-list/` | Yes | |
| FE | reviews | `frontend/src/features/reviews/` | Yes | |
| FE | admin | `frontend/src/features/admin/` | Yes | 18 non-test files (`AD01`–`AD11` + `adminSlotRegistry.ts`). |
| FE | cooking-mode | `frontend/src/features/cooking-mode/` | Yes | `adapters/recipeReader.ts` calls the 060 API. |
| FE | shared/api | `frontend/src/shared/api/client.ts`, `session.ts`, `safeRedirect.ts` | Yes | |
| FE | shared/ui | `frontend/src/shared/ui/` | Yes | 6 non-test files. |
| FE | Browser storage and APIs | `shared/api/session.ts`, `auth/AuthProvider.tsx`, `ai-planner/hooks/useAiDraft.ts`, `recipe-editor/recovery.ts`, `cooking-mode/adapters/*` | Yes | IndexedDB through `idb` in `recipe-editor/recovery.ts`. |
| BE | auth | `backend/wikicook-app/src/main/java/com/wikicook/auth/` | Yes | 124 Java files. |
| BE | profile | `backend/wikicook-app/src/main/java/com/wikicook/profile/` | Yes | 69 Java files. |
| BE | recipe | `backend/wikicook-app/src/main/java/com/wikicook/recipe/` | Yes | 65 Java files; was a single entity at `ce7c7a3`. |
| BE | mealplan | `backend/wikicook-app/src/main/java/com/wikicook/mealplan/` | Yes | |
| BE | aiplanner | `backend/wikicook-app/src/main/java/com/wikicook/aiplanner/` | Yes | |
| BE | search | `backend/wikicook-app/src/main/java/com/wikicook/search/` | Yes | `api/RecipeSearchIndexFacade` is a `@Service` consumed by `admin`. |
| BE | shoppinglist | `backend/wikicook-app/src/main/java/com/wikicook/shoppinglist/` | Yes | |
| BE | review | `backend/wikicook-app/src/main/java/com/wikicook/review/` | Yes | Includes `api/CommunityModerationFacade`. |
| BE | admin | `backend/wikicook-app/src/main/java/com/wikicook/admin/` | Yes | 69 Java files across controller, service, repository, domain, dto, exception, listener. |
| BE | common | `backend/wikicook-app/src/main/java/com/wikicook/common/` | Yes | `GlobalExceptionHandler` is at `common/GlobalExceptionHandler.java`. |
| BE | devstub | `backend/wikicook-app/src/main/java/com/wikicook/devstub/` | Yes | |
| BE | ai | `backend/wikicook-ai/src/main/java/com/wikicook/ai/` | Yes | 27 Java files; `AiRequestRepository` is in `ai/quota/`. |
| BE | db/migration | `backend/wikicook-db/src/main/resources/db/migration/` | Yes | 24 versioned files (`V001__extensions.sql` to `V503__admin.sql`) plus `R__seed_recipe_taxonomy.sql`. |
| FE → BE | REST prefixes used by the SPA | `shared/api/client.ts` callers vs `@RequestMapping` / `@*Mapping` of the controllers | Yes | Every path called by a screen has a backend mapping, including `DELETE /api/v1/ai-planner/generations/{requestId}`. |

---

## 7. Deployment Architecture (Part D)
*Performed by: Nguyễn Thành Dự (ThanhDu14) | Reviewed by: Lê Quốc Hưng (LqHung06) | Edited by: Nguyễn Thành Dự (ThanhDu14)*

### 7.1. Scope and Verification Basis

Section 4 shows **what** runs (containers and their relationships). This section shows **where** it runs: the physical and virtual nodes, the containers placed on each node, the network, ports, volumes and health checks, and the startup order. WikiCook has one deployment configuration in the repository: a single Docker host running the Compose project `wikicook`. No cloud, Kubernetes or production TLS configuration exists, so none is drawn.

First checked against `origin/main` at commit `ce7c7a3`, and re-checked for the final version (`SCRUM-110`) against `4fc9622` using `docker-compose.yml`, `src/backend/docker-compose.yml`, `src/backend/Dockerfile`, `src/frontend/Dockerfile`, `src/frontend/nginx.conf`, `src/frontend/nginx-security-headers.conf`, `src/backend/.env.example` and `application.yml`. Since `ce7c7a3` neither compose file changed (last change `96d0a8b`, 2026-11-23, already described below); the only deployment change is the CSP and `Referrer-Policy` header include of PR #137 in `web`.

### 7.2. Deployment Diagram

The root `docker-compose.yml` defines `web` and includes `src/backend/docker-compose.yml`, which defines `db`, `app`, `mailpit` and `migrate`. No network is declared, so all services join the project's default bridge network `wikicook_default` and reach each other by service name. Compose names the containers `wikicook-<service>-1`. Solid lines are always configured; dashed lines exist only under the condition written on the line; dotted arrows marked `depends_on` give the startup order.

```mermaid
flowchart LR
    subgraph CLIENT["Node: Client Device (desktop or mobile)"]
        BROWSER["<b>Web browser</b><br/>[Execution environment]<br/>React SPA loaded from web<br/>access token in memory,<br/>refresh token in HttpOnly cookie"]
    end

    subgraph HOST["Node: Docker Host (Linux, Docker Engine + Compose v2)"]
        subgraph NET["Bridge network: wikicook_default"]
            WEB["<b>wikicook-web-1</b><br/>service web<br/>nginx:1.27-alpine + SPA files<br/>CSP + Referrer-Policy headers<br/>host 3000 to 80"]
            APP["<b>wikicook-app-1</b><br/>service app<br/>eclipse-temurin:21-jre-alpine<br/>Spring Boot, user wikicook (1001)<br/>host 8080 to 8080"]
            DB[("<b>wikicook-db-1</b><br/>service db<br/>pgvector/pgvector:pg16<br/>host 5432 to 5432")]
            MAIL["<b>wikicook-mailpit-1</b><br/>service mailpit - DEV ONLY<br/>axllent/mailpit<br/>host 1025 SMTP, 8025 UI"]
            MIG["<b>migrate</b> - profile tools<br/>flyway/flyway:11<br/>one-off, exits after run"]
        end
        PGDATA[("volume pgdata<br/>/var/lib/postgresql/data")]
        MEDIA[("volume media<br/>/var/lib/wikicook/media")]
        SQLDIR[/"bind mount, read-only<br/>wikicook-db/.../db/migration"/]
    end

    subgraph CLOUD["Node: External Cloud (Google)"]
        GEMINI["<b>Gemini API</b><br/>generativelanguage.googleapis.com<br/>LLM and embeddings"]
        GSIGN["<b>Google Sign-In</b><br/>OpenID Connect"]
    end

    BROWSER -->|"HTTP, port 3000<br/>pages and /api/*"| WEB
    WEB -->|"HTTP proxy_pass app:8080<br/>/api/ and /actuator/"| APP
    APP -->|"JDBC over TCP, db:5432"| DB
    APP -->|"SMTP, mailpit:1025"| MAIL
    MIG -->|"JDBC over TCP, db:5432"| DB
    APP -.->|"HTTPS/TLS 443, API key<br/>only when WIKICOOK_AI_MODE=live"| GEMINI
    APP -.->|"HTTPS/TLS 443, code exchange<br/>only when a client id is set"| GSIGN
    BROWSER -.->|"HTTPS redirect to sign in"| GSIGN
    DB --- PGDATA
    APP --- MEDIA
    MIG --- SQLDIR

    DB -.->|"depends_on: healthy"| APP
    APP -.->|"depends_on: healthy"| WEB
    DB -.->|"depends_on: healthy"| MIG

    classDef node fill:#0b5cad,stroke:#073b73,color:#ffffff
    classDef devonly fill:#5b7fa6,stroke:#0b2545,color:#ffffff,stroke-dasharray:6 4
    classDef store fill:#8a8a8a,stroke:#4d4d4d,color:#ffffff
    classDef ext fill:#6d6d6d,stroke:#4d4d4d,color:#ffffff
    class BROWSER,WEB,APP node
    class DB,PGDATA,MEDIA,SQLDIR store
    class MAIL,MIG devonly
    class GEMINI,GSIGN ext
```

### 7.3. Node and Container Specification

| Node | Container (service) | Image / runtime | Port mapping (host:container) | Volume | Health check | Responsibility |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- |
| **Client Device** | — | Desktop or mobile browser | — | Browser storage (Section 6.4) | — | Runs the SPA; talks only to `web` on one origin. |
| **Docker Host** | `wikicook-web-1` (`web`) | `src/frontend/Dockerfile`: `node:22-alpine` build stage, then `nginx:1.27-alpine` | `${WEB_PORT:-3000}:80` | — | `wget http://127.0.0.1/`, every 10 s, timeout 3 s, 5 retries | Serves the SPA (fallback to `index.html`, 1-year cache on `/assets/`), proxies `/api/` (body up to 6 MB) and `/actuator/` to `app:8080`, and adds the headers of `nginx-security-headers.conf` (CSP, `Referrer-Policy: no-referrer`) to every response. `restart: unless-stopped`. |
| **Docker Host** | `wikicook-app-1` (`app`) | `src/backend/Dockerfile`: `maven:3.9-eclipse-temurin-21` build, then `eclipse-temurin:21-jre-alpine` with a layered Spring Boot jar, non-root user `wikicook` (uid 1001), `-XX:MaxRAMPercentage=75` | `${APP_PORT:-8080}:8080` | `media` → `/var/lib/wikicook/media` (avatars, recipe images, `cooksnaps/`) | `wget http://127.0.0.1:8080/actuator/health`, every 10 s, timeout 3 s, start period 40 s, 10 retries (in compose and in the image) | The whole backend (Section 5); runs Flyway at startup. `restart: unless-stopped`. |
| **Docker Host** | `wikicook-db-1` (`db`) | `pgvector/pgvector:pg16` | `${POSTGRES_PORT:-5432}:5432` | `pgdata` → `/var/lib/postgresql/data` | `pg_isready -U $POSTGRES_USER -d $POSTGRES_DB`, every 5 s, timeout 3 s, 10 retries | PostgreSQL 16 with `pgvector`, `pg_trgm`, `unaccent`; timezone `Asia/Ho_Chi_Minh`. `restart: unless-stopped`. |
| **Docker Host** | `wikicook-mailpit-1` (`mailpit`) | `axllent/mailpit` (tag not pinned) | `1025:1025`, `8025:8025` | — | — | Development SMTP sink for verification and reset emails. `app` does not wait for it. |
| **Docker Host** | `migrate` (profile `tools`) | `flyway/flyway:11` | — | Read-only bind mount of `wikicook-db/src/main/resources/db/migration` → `/flyway/sql` | — (waits for `db` healthy; `FLYWAY_CONNECT_RETRIES=10`) | Applies the migrations without the app (`out-of-order` on). Started only with `docker compose run --rm migrate`. |
| **External Cloud** | — | Google Gemini API, base URL `https://generativelanguage.googleapis.com/v1beta`; models `gemini-3.5-flash` and `gemini-embedding-001` | 443 | — | — | Meal-plan drafts and embeddings, only in AI mode `live` (compose default `mock`). |
| **External Cloud** | — | Google OpenID Connect endpoints | 443 | — | — | Google sign-in, only when `WIKICOOK_GOOGLE_CLIENT_ID` is set. Redirect URI `${WIKICOOK_PUBLIC_BASE_URL}/api/v1/auth/oauth2/callback/google`. |

### 7.4. Communication Protocols

| From → To | Protocol | Port | Notes |
| :--- | :--- | :---: | :--- |
| Browser → `web` | HTTP | 3000 → 80 | Public entry point. TLS is not configured in the repository; HTTPS needs a TLS-terminating proxy in front of the host, and then `WIKICOOK_AUTH_COOKIE_SECURE=true`. |
| `web` → `app` | HTTP (nginx reverse proxy) | 8080 | Internal network, by service name. Forwards `Host`, `X-Real-IP`, `X-Forwarded-For`, `X-Forwarded-Proto`. |
| `app` → `db` | JDBC (PostgreSQL wire protocol) over TCP | 5432 | Internal. `DB_URL=jdbc:postgresql://db:5432/${POSTGRES_DB}`, user and password from `.env`. |
| `migrate` → `db` | JDBC over TCP | 5432 | Internal, on demand. |
| `app` → `mailpit` | SMTP, no authentication | 1025 | Internal; `MAIL_HOST` fixed to `mailpit` in compose. |
| `app` → Gemini API | HTTPS / TLS, REST JSON | 443 | Outbound only, header `x-goog-api-key`; the key stays on the backend. 60 s timeout; daily cap `WIKICOOK_AI_DAILY_CAP_TOTAL`. |
| `app` and browser → Google Sign-In | HTTPS / TLS, OpenID Connect with PKCE | 443 | Browser is redirected; `app` exchanges the code. |
| Developer → `app`, `db`, `mailpit` | HTTP, JDBC, HTTP | 8080, 5432, 8025 | Published for local development; a production host would not publish them. |

### 7.5. Startup Order, Persistence and Configuration

- **Startup order:** `db` → (`pg_isready` healthy) → `app` runs Flyway and starts → (`/actuator/health` healthy) → `web`. `mailpit` starts independently. `migrate` is not part of `docker compose up`.
- **Persistence:** `pgdata` holds the database and `media` the avatar files, recipe images and Cooksnap photos (`cooksnaps/`, Section 4.6); both survive `docker compose down` and are removed only by `down -v`. `web`, `app` and `mailpit` are otherwise stateless.
- **Configuration and secrets:** backend values come from the git-ignored `src/backend/.env` (template `src/backend/.env.example`). Required: `WIKICOOK_JWT_SECRET`, `WIKICOOK_EMAIL_HASH_KEY` (compose refuses to start without them). Others: `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_PORT`, `APP_PORT`, `WIKICOOK_AI_MODE`, `WIKICOOK_AI_API_KEY`, `WIKICOOK_AI_DAILY_CAP_TOTAL`, `WIKICOOK_AI_EMBEDDING_RECONCILE_ON_STARTUP`, `WIKICOOK_AI_EMBEDDING_RECONCILE_LIMIT`, `WIKICOOK_PUBLIC_BASE_URL`, `WIKICOOK_AUTH_COOKIE_SECURE`, `WIKICOOK_AUTH_SIGN_IN_IP_LIMIT`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `WIKICOOK_MAIL_FROM`, `WIKICOOK_APPEAL_CONTACT`, `WIKICOOK_GOOGLE_CLIENT_ID`, `WIKICOOK_GOOGLE_CLIENT_SECRET`, `WIKICOOK_BOOTSTRAP_ADMIN_EMAIL`, `WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD`, `WIKICOOK_DEV_STUBS_ENABLED`, `WIKICOOK_DEV_STUBS_USER_ID`. `WEB_PORT` is read from the shell or a root `.env`. No secret is stored in an image or in `application.yml`.
- **Running the stack:**

```bash
cp src/backend/.env.example src/backend/.env   # set POSTGRES_PASSWORD, WIKICOOK_JWT_SECRET, WIKICOOK_EMAIL_HASH_KEY
docker compose up -d --build                    # db, app (http://localhost:8080), mailpit (http://localhost:8025), web (http://localhost:3000)
docker compose ps                               # db, app and web report "healthy"
docker compose run --rm migrate                 # optional: apply migrations without the app
```

---

## Revision History
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Mai Văn Hiển (MaiHien3507)*

| Version | Date | Task | Baseline commit | Change |
| :---: | :---: | :---: | :---: | :--- |
| 0.1 | 2026-09-28 | PA1 | `44dd258` | Section 1 baseline (initial commit). |
| 0.2 | 2026-11-16 | `SCRUM-80` | `4538a7a` | Sections 2 and 3: C4 Level 1 and verified technology stack. |
| 0.3 | 2026-11-19 | `SCRUM-81` | `b259a6a` | Sections 4 and 5: C4 Level 2 and backend Level 3. |
| 0.4 | 2026-11-20 | `SCRUM-82`, `SCRUM-83` | `ce7c7a3` | Section 6: frontend Level 3 and code-to-diagram parity; Section 7: deployment. |
| 0.5 | 2026-11-29 | `SCRUM-100` | `8a6746d` | `admin` component added to the Level 3 diagrams and parity tables. |
| 1.0 (final) | 2026-12-09 | `SCRUM-110` | `4fc9622` | Final update to the merged code. Sections 2 and 3 re-checked (Current vs Planned, nginx security headers, `idb`, Flyway count). Section 4: media volume, mail, `V503`, new difference table. Section 5: `recipe` as a full component, `auth` re-authentication and `profile` password, deletion and closure components, ports table (audit, cleanup ports, events), deviations D6 to D8, key flows. Section 6: `recipe-editor`, the new `profile` and `auth` pages and routes, cooking mode on the 060 API (FD5 removed), FD7 and FD8, parity table. Section 7: nginx headers and recipe images on the `media` volume; compose unchanged. Not drawn as delivered (open pull requests): `080` bookmarks (PR #134), `090` nutrition (PR #143), recipe detail page, shopping import and S3 media (PR #119); Google `intent=reauth` is not built. |

`docs/analysis-and-design/architecture-diagram.html` and `architecture-diagram.drawio` are the PA1 diagrams (last changed 2026-10-27, commit `9200fd2`); they were not changed by this update and do not show the components of Sections 4 to 6.
