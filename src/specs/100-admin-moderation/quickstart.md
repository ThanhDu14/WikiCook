# Quickstart: Admin Dashboard & Content Moderation – 100

**Feature**: [spec.md](spec.md) | **Plan**: [plan.md](plan.md) | **Data Model**: [data-model.md](data-model.md) | **Contracts**: [integration.md](contracts/integration.md), [openapi.yaml](contracts/openapi.yaml) | **Tasks**: [tasks.md](tasks.md)

This guide provides runnable commands to migrate the database (`V503__admin.sql`), run automated TDD suites (Testcontainers PostgreSQL 16 + JaCoCo + Vitest), and validate the end-to-end administrative workflows (`AD01`–`AD11`) via `curl`.

---

## 1. Prerequisites

- **JDK 21 LTS** (`java -version`) & **Maven 3.9+** (`mvn -v`)
- **Node.js 22 LTS** (`node -v`, `npm -v`)
- **Docker Engine & Docker Compose v2** (`docker compose version`)

---

## 2. Apply Flyway Migration `V503__admin.sql` & Verify Schema Constraints

```bash
cd src/backend
cp -n .env.example .env
docker compose up -d db
docker compose run --rm migrate
```

Verify the new `moderation_actions` table, schema additions (`ingredients.is_active`, `recipes.view_count`, `chk_recipes_featured_position`), and append-only `audit_logs` trigger from [data-model.md](data-model.md):

```bash
docker compose exec db psql -U wikicook -d wikicook -c "\d moderation_actions"
docker compose exec db psql -U wikicook -d wikicook -c "\d ingredients"
docker compose exec db psql -U wikicook -d wikicook -c "DELETE FROM audit_logs WHERE id = 1;"
```

**Expected Outcome**:
- `moderation_actions` exists with `chk_moderation_actions_single_target`.
- `ingredients` includes `is_active boolean not null default true`.
- `DELETE FROM audit_logs` fails with `ERROR: audit_logs is append-only and cannot be updated or deleted`.

---

## 3. Run Automated Quality Gates

### 3.1. Backend Unit Tests, Testcontainers Integration Tests & JaCoCo Gate ($\ge 70\%$)
```bash
cd src/backend
mvn -B -pl wikicook-app -am verify
```
- Runs all `*Test` unit suites and `*IT` Testcontainers PostgreSQL 16 suites.
- Verifies the JaCoCo `PACKAGE` gate (`LINE >= 0.70`, `BRANCH >= 0.70`) on `com.wikicook.admin.service` (`wikicook-app/target/site/jacoco/com.wikicook.admin.service/index.html`).

### 3.2. Frontend Lint, Vitest Component Suites & Production Build
```bash
cd src/frontend
npm ci
npm run lint
npm test -- --run src/features/admin
npm run build
```

### 3.3. Start Full Local Stack
```bash
# From repository root (ensure WIKICOOK_JWT_SECRET, WIKICOOK_EMAIL_HASH_KEY, WIKICOOK_BOOTSTRAP_ADMIN_* are set in src/backend/.env)
docker compose up -d --build
```
- Web SPA: `http://localhost:3000/admin`
- Backend OpenAPI / Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## 4. End-to-End API Validation Scenarios

Export tokens obtained from `POST /api/v1/auth/login` for an Administrator (`TOKEN_ADMIN`), a Moderator (`TOKEN_MOD`), and a Member (`TOKEN_MEMBER`), with `BASE="http://localhost:8080/api/v1"`. Full request/response schemas are specified in [contracts/openapi.yaml](contracts/openapi.yaml).

### 4.1. Recipe Moderation Queue, OCC Conflict (`409`) & Self-Moderation Guard (`403`) — `US1`
```bash
# 1. Fetch FIFO pending queue (AD02)
curl -s "$BASE/admin/moderation/recipes?page=0&size=20" \
  -H "Authorization: Bearer $TOKEN_MOD"

# 2. Approve pending recipe #105 at version 0 (AD03) -> 200 OK (PUBLISHED + FTS reindex + async AI event)
curl -i -X POST "$BASE/admin/moderation/recipes/105/approve" \
  -H "Authorization: Bearer $TOKEN_MOD" \
  -H "Content-Type: application/json" \
  -d '{"expectedVersion": 0}'

# 3. Replay stale version 0 from a second moderator -> 409 MODERATION_CONFLICT
curl -i -X POST "$BASE/admin/moderation/recipes/105/reject" \
  -H "Authorization: Bearer $TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"expectedVersion": 0, "reasonCategory": "LOW_QUALITY", "notes": "Ảnh mờ"}'
```

### 4.2. Report Queue, Auto-Quarantine Restoration (`UC-070-08`) & Staff Shield (`403`) — `US2`
```bash
# 1. Member reports a published recipe -> 201 Created
curl -i -X POST "$BASE/recipes/105/reports" \
  -H "Authorization: Bearer $TOKEN_MEMBER" \
  -H "Content-Type: application/json" \
  -d '{"reason": "SPAM", "details": "Nội dung quảng cáo trá hình"}'

# 2. Moderator lists open reports prioritized by autoQuarantined (AD05)
curl -s "$BASE/admin/reports?targetType=REVIEW&page=0&size=20" \
  -H "Authorization: Bearer $TOKEN_MOD"

# 3. Dismiss false-alarm report on an auto-quarantined review -> 200 OK (restores VISIBLE & recalculates rating_avg without bumping recipes.version)
curl -i -X POST "$BASE/admin/reports/311/resolve" \
  -H "Authorization: Bearer $TOKEN_MOD" \
  -H "Content-Type: application/json" \
  -d '{"action": "DISMISS", "reason": "Đánh giá hợp lệ"}'
```

### 4.3. Proposed Ingredient Merge & `dietary_notices` (`AD11`)
```bash
# Moderator merges proposed ingredient #45 ("ngò om") into approved ingredient #12 ("Ngò om (rau om)") -> 200 OK
curl -i -X POST "$BASE/admin/ingredient-proposals/45/merge" \
  -H "Authorization: Bearer $TOKEN_MOD" \
  -H "Content-Type: application/json" \
  -d '{"targetIngredientId": 12}'
```

### 4.4. User Dossier, Moderator RBAC Boundary & Permanent Ban Cascade — `US3`
```bash
# 1. Moderator searches users (masked emails n***@gmail.com) and inspects dossier (AD07) -> 200 OK
curl -s "$BASE/admin/users?query=ng" -H "Authorization: Bearer $TOKEN_MOD"
curl -s "$BASE/admin/users/88/dossier" -H "Authorization: Bearer $TOKEN_MOD"

# 2. Moderator attempts permanent ban (Module 010 endpoint) -> 403 ACCESS_DENIED
curl -i -X POST "$BASE/admin/users/88/ban" \
  -H "Authorization: Bearer $TOKEN_MOD" \
  -H "Content-Type: application/json" \
  -d '{"reason": "Vi phạm nghiêm trọng"}'

# 3. Administrator permanently bans user #88 -> 200 OK (AccountBannedEvent archives user's PUBLISHED recipes & rejects PENDING recipes)
curl -i -X POST "$BASE/admin/users/88/ban" \
  -H "Authorization: Bearer $TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"reason": "Spam hệ thống nghiêm trọng"}'
```

### 4.5. Master Taxonomy Deactivation Guard (`422`) & Featured Reorder (`1..10`) — `US4` & `US5`
```bash
# 1. Attempt hard-deleting an in-use category -> 422 TAXONOMY_IN_USE; deactivate instead -> 200 OK
curl -i -X DELETE "$BASE/admin/taxonomies/categories/1" -H "Authorization: Bearer $TOKEN_ADMIN"
curl -i -X PATCH "$BASE/admin/taxonomies/categories/1/status" \
  -H "Authorization: Bearer $TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"active": false}'

# 2. Pin & atomically reorder featured recipes on homepage without bumping recipes.version (AD09) -> 200 OK
curl -i -X POST "$BASE/admin/featured-recipes" \
  -H "Authorization: Bearer $TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"recipeId": 105, "position": 1}'

curl -i -X PUT "$BASE/admin/featured-recipes/order" \
  -H "Authorization: Bearer $TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{"orderedRecipeIds": [105, 6, 7]}'
```

### 4.6. Dashboard Metrics (`AD01`) & Filtered Audit Trail (`AD10`) — `US6`
```bash
# 1. Dashboard KPIs & Popular Recipes with viewCount (Moderator or Administrator) -> 200 OK
curl -s "$BASE/admin/dashboard" -H "Authorization: Bearer $TOKEN_MOD"

# 2. Filtered read-only audit trail (0% PII on AuditLogDto) & separate actor name lookup (Administrator only)
curl -s "$BASE/admin/audit-logs?action=RECIPE_APPROVED&targetType=RECIPE&page=0&size=20" \
  -H "Authorization: Bearer $TOKEN_ADMIN"
curl -s "$BASE/admin/users/actors?ids=1,12,88" \
  -H "Authorization: Bearer $TOKEN_ADMIN"
```
