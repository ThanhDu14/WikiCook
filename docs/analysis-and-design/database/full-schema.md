# WikiCook Database Schema (PostgreSQL 16)

*Performed by: Mai Văn Hiển (MaiHien3507) (final update, `SCRUM-110`) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14) (original draft of 2026-10-18) | Status: **final reference, baseline `origin/main` `4fc9622` (2026-12-09)***

This file describes the database exactly as the Flyway migrations of `src/backend/wikicook-db/src/main/resources/db/migration/` create it (24 versioned files `V001` to `V503` and one repeatable file). It replaces the abbreviated design draft of 2026-10-18, which described the planned schema of all twelve specs. **The SQL is the source of truth:** the column, constraint, index, foreign-key and enumeration tables below were produced by a script that parses the migration files, so they follow the SQL and not an earlier plan. Tables that a spec plans but no migration creates are kept apart in Section 9 and are never drawn as existing.

> **Legend:** **PK** primary key · **FK** foreign key · **UK** unique · "(added V211)" marks a column or index that a later migration added to the table of an earlier one. The older design note for the recipe tables, [draft-recipes-ingredients.md](draft-recipes-ingredients.md), is a superseded draft; where it differs from this file, this file is right.

---

## 1. Conventions
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

| Topic | Rule in the migrations |
| :--- | :--- |
| Primary key | `BIGINT GENERATED ALWAYS AS IDENTITY`. Link tables use a composite primary key; `recipe_embeddings`, `recipe_nutrition` use the recipe id as primary key (one row per recipe); `blocked_emails` uses the e-mail hash. |
| Enumerations | `VARCHAR` with a `CHECK (... IN (...))` constraint, mapped to Java enums with `@Enumerated(EnumType.STRING)`. All values are listed in Section 7. |
| Time | `created_at` and `updated_at` are `TIMESTAMPTZ NOT NULL DEFAULT now()` where present. `updated_at` is set by the application; there is no trigger (V501 says so on purpose). |
| Names | `snake_case`, plural table names, `uq_` prefix for unique indexes, `idx_` for the others, `chk_` for named check constraints. |
| Deletion | A published recipe is never deleted; it becomes `ARCHIVED`. Lookup rows (`cuisines`, `categories`, `tags`, `units`) and ingredients are deactivated with `is_active` where the column exists. Personal data is deleted with the account (`ON DELETE CASCADE`). Every foreign key states its `ON DELETE` action; none uses the default (Section 6). |
| Polymorphic targets | Not stored as `target_type` plus `target_id` when integrity matters: `reports` and `moderation_actions` use one nullable foreign key per target with `CHECK (num_nonnulls(...) = 1)`. The only exception is `audit_logs`, which has no foreign keys so that the trail outlives its subjects. |
| Small facts | One-to-one facts are columns, not tables: the dietary profile is `users.diet_type`, `household_size` and `max_cook_time_minutes`; the Google identity is `users.google_sub`; the featured position is `recipes.featured_position`; meal suitability is `recipes.for_breakfast`, `for_lunch`, `for_dinner`, `is_snack`. |
| Extensions | `unaccent`, `pg_trgm`, `vector` (pgvector), created by `V001`. |
| Migration numbering | `V0xx` shared base, `V1xx` accounts, `V2xx` ingredients, recipes and profile, `V3xx` planner, AI and nutrition, `V4xx` shopping, `V5xx` community and admin. `V102` to `V105`, `V205`, `V211` are lower than the highest version that already ran on shared databases, so Spring runs Flyway with `out-of-order` enabled (`application.yml`, `spring.flyway`) and the `migrate` container sets `FLYWAY_OUT_OF_ORDER`. `V502` (`080` collections) was merged with PR #134 after the baseline of this file (see Section 9). |

---

## 2. Module-to-Table Map
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

The migrations up to `V503` at the baseline `4fc9622` create **44 tables**; `V502__collections.sql` (merged later with PR #134) adds two more, `collections` and `collection_recipes`, described in Section 9 and not yet in the table list or diagrams below. The "Migration" column is the file that creates the table; later changes are shown in Section 4.

| Group | Specs | Tables (creating migration) |
| :--- | :--- | :--- |
| Shared lookups | — | `allergens` (V010), `aisle_categories` (V010), `units` (V010), `cuisines` (V010), `categories` (V010), `tags` (V010) |
| Accounts, sessions and security | 010 | `users` (V101), `user_sessions` (V101), `one_time_tokens` (V101), `login_attempts` (V101), `password_check_failures` (V103), `blocked_emails` (V103), `email_send_requests` (V104), `email_outbox` (V104), `audit_logs` (V102), `user_suspensions` (V102) |
| Dietary profile | 011 | `user_allergens` (V210), `user_excluded_ingredients` (V210), `user_preferred_cuisines` (V210), `dietary_notices` (V211), `profile_write_requests` (V211) |
| Ingredients | 060, 011, 040 | `ingredients` (V201), `ingredient_allergens` (V201) |
| Recipes | 060, 020 | `recipes` (V202), `recipe_ingredients` (V202), `recipe_steps` (V202), `recipe_media` (V202), `recipe_tags` (V202), `recipe_revisions` (V203), `recipe_status_history` (V203) |
| Meal planner | 030 | `meal_plans` (V301), `meal_plan_items` (V301) |
| AI planner and nutrition | 031, 090 | `recipe_embeddings` (V302), `ai_requests` (V302), `recipe_nutrition` (V303) |
| Shopping list | 040 | `shopping_lists` (V401), `shopping_list_items` (V401), `shopping_list_item_sources` (V401), `user_aisle_preferences` (V401) |
| Reviews, Cooksnaps and reports | 070, 100 | `reviews` (V501), `cooksnaps` (V501), `review_helpful_votes` (V501), `reports` (V501) |
| Moderation | 100 | `moderation_actions` (V503) |
| Cooking mode | 050 | No table. Cooking sessions live in the browser (`localStorage`). |
| Bookmarks and collections | 080 | `V502`: `collections`, `collection_recipes` (merged after the baseline; Section 9). |

Spec `090` (nutrition) has its table (`recipe_nutrition`, `V303`) but its code is not on `main`; see Section 4.7.

---

## 3. Entity-Relationship Diagrams
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

Every line is a foreign key of the SQL (Section 6 lists them with their `ON DELETE` action). The label is the foreign-key column. `||--o{` means the child row must have a parent, `|o--o{` that the foreign key may be NULL, `||--o|` that the foreign key is itself unique (at most one child). Attributes are left out: they are in Section 4.

### 3.1. Overview

```mermaid
erDiagram
    users ||--o{ user_sessions : "user_id"
    users ||--o{ one_time_tokens : "user_id"
    user_sessions |o--o{ one_time_tokens : "session_id"
    users |o--o{ login_attempts : "user_id"
    users ||--o{ user_suspensions : "user_id"
    users |o--o{ user_suspensions : "created_by"
    users |o--o{ user_suspensions : "lifted_by"
    users ||--o{ password_check_failures : "user_id"
    users ||--o{ email_outbox : "user_id"
    users |o--o{ ingredients : "proposed_by"
    aisle_categories |o--o{ ingredients : "aisle_category_id"
    ingredients ||--o{ ingredient_allergens : "ingredient_id"
    allergens ||--o{ ingredient_allergens : "allergen_id"
    users |o--o{ recipes : "author_id"
    cuisines |o--o{ recipes : "cuisine_id"
    categories |o--o{ recipes : "category_id"
    recipes ||--o{ recipe_ingredients : "recipe_id"
    ingredients ||--o{ recipe_ingredients : "ingredient_id"
    units ||--o{ recipe_ingredients : "unit_id"
    recipes ||--o{ recipe_steps : "recipe_id"
    recipes ||--o{ recipe_media : "recipe_id"
    recipe_steps |o--o{ recipe_media : "step_id"
    users |o--o{ recipe_media : "uploaded_by"
    recipes ||--o{ recipe_tags : "recipe_id"
    tags ||--o{ recipe_tags : "tag_id"
    recipes ||--o{ recipe_revisions : "recipe_id"
    recipes ||--o{ recipe_status_history : "recipe_id"
    recipe_revisions |o--o{ recipe_status_history : "revision_id"
    users |o--o{ recipe_status_history : "actor_id"
    users ||--o{ user_allergens : "user_id"
    allergens ||--o{ user_allergens : "allergen_id"
    users ||--o{ user_excluded_ingredients : "user_id"
    ingredients ||--o{ user_excluded_ingredients : "ingredient_id"
    users ||--o{ user_preferred_cuisines : "user_id"
    cuisines ||--o{ user_preferred_cuisines : "cuisine_id"
    users ||--o{ dietary_notices : "user_id"
    users ||--o{ profile_write_requests : "user_id"
    users ||--o{ meal_plans : "user_id"
    meal_plans ||--o{ meal_plan_items : "meal_plan_id"
    recipes |o--o{ meal_plan_items : "recipe_id"
    recipes ||--o| recipe_embeddings : "recipe_id"
    users |o--o{ ai_requests : "user_id"
    recipes |o--o{ ai_requests : "recipe_id"
    users |o--o{ ai_requests : "actor_id"
    recipes ||--o| recipe_nutrition : "recipe_id"
    users |o--o{ recipe_nutrition : "hidden_by"
    users ||--o{ shopping_lists : "user_id"
    shopping_lists ||--o{ shopping_list_items : "list_id"
    ingredients |o--o{ shopping_list_items : "ingredient_id"
    units |o--o{ shopping_list_items : "unit_id"
    aisle_categories ||--o{ shopping_list_items : "aisle_category_id"
    shopping_list_items ||--o{ shopping_list_item_sources : "item_id"
    recipes |o--o{ shopping_list_item_sources : "recipe_id"
    meal_plan_items |o--o{ shopping_list_item_sources : "meal_plan_item_id"
    units |o--o{ shopping_list_item_sources : "unit_id"
    users ||--o{ user_aisle_preferences : "user_id"
    ingredients ||--o{ user_aisle_preferences : "ingredient_id"
    aisle_categories ||--o{ user_aisle_preferences : "aisle_category_id"
    recipes ||--o{ reviews : "recipe_id"
    users |o--o{ reviews : "user_id"
    recipes ||--o{ cooksnaps : "recipe_id"
    reviews ||--o{ cooksnaps : "review_id"
    users |o--o{ cooksnaps : "user_id"
    reviews ||--o{ review_helpful_votes : "review_id"
    users |o--o{ review_helpful_votes : "user_id"
    users |o--o{ reports : "reporter_id"
    recipes |o--o{ reports : "recipe_id"
    reviews |o--o{ reports : "review_id"
    cooksnaps |o--o{ reports : "cooksnap_id"
    users |o--o{ reports : "reported_user_id"
    users |o--o{ reports : "handled_by"
    users |o--o{ moderation_actions : "actor_id"
    reports |o--o{ moderation_actions : "report_id"
    reviews |o--o{ moderation_actions : "review_id"
    cooksnaps |o--o{ moderation_actions : "cooksnap_id"
    users |o--o{ moderation_actions : "target_user_id"
```

### 3.2. Accounts, security and dietary profile

```mermaid
erDiagram
    users ||--o{ user_sessions : "user_id"
    users ||--o{ one_time_tokens : "user_id"
    user_sessions |o--o{ one_time_tokens : "session_id"
    users |o--o{ login_attempts : "user_id"
    users ||--o{ password_check_failures : "user_id"
    users ||--o{ email_outbox : "user_id"
    users ||--o{ user_suspensions : "user_id"
    users |o--o{ user_suspensions : "created_by"
    users |o--o{ user_suspensions : "lifted_by"
    users ||--o{ user_allergens : "user_id"
    allergens ||--o{ user_allergens : "allergen_id"
    users ||--o{ user_excluded_ingredients : "user_id"
    ingredients ||--o{ user_excluded_ingredients : "ingredient_id"
    users ||--o{ user_preferred_cuisines : "user_id"
    cuisines ||--o{ user_preferred_cuisines : "cuisine_id"
    users ||--o{ dietary_notices : "user_id"
    users ||--o{ profile_write_requests : "user_id"
    users |o--o{ ingredients : "proposed_by"
```

Not drawn because they have no foreign key: `blocked_emails`, `email_send_requests` (both keyed by an e-mail hash) and `audit_logs` (deliberately without foreign keys).

### 3.3. Recipes and ingredients

```mermaid
erDiagram
    users |o--o{ recipes : "author_id"
    cuisines |o--o{ recipes : "cuisine_id"
    categories |o--o{ recipes : "category_id"
    recipes ||--o{ recipe_ingredients : "recipe_id"
    ingredients ||--o{ recipe_ingredients : "ingredient_id"
    units ||--o{ recipe_ingredients : "unit_id"
    recipes ||--o{ recipe_steps : "recipe_id"
    recipes ||--o{ recipe_media : "recipe_id"
    recipe_steps |o--o{ recipe_media : "step_id"
    users |o--o{ recipe_media : "uploaded_by"
    recipes ||--o{ recipe_tags : "recipe_id"
    tags ||--o{ recipe_tags : "tag_id"
    recipes ||--o{ recipe_revisions : "recipe_id"
    recipes ||--o{ recipe_status_history : "recipe_id"
    recipe_revisions |o--o{ recipe_status_history : "revision_id"
    users |o--o{ recipe_status_history : "actor_id"
    users |o--o{ ingredients : "proposed_by"
    aisle_categories |o--o{ ingredients : "aisle_category_id"
    ingredients ||--o{ ingredient_allergens : "ingredient_id"
    allergens ||--o{ ingredient_allergens : "allergen_id"
```

### 3.4. Meal planner, AI and nutrition

```mermaid
erDiagram
    users ||--o{ meal_plans : "user_id"
    meal_plans ||--o{ meal_plan_items : "meal_plan_id"
    recipes |o--o{ meal_plan_items : "recipe_id"
    recipes ||--o| recipe_embeddings : "recipe_id"
    users |o--o{ ai_requests : "user_id"
    recipes |o--o{ ai_requests : "recipe_id"
    users |o--o{ ai_requests : "actor_id"
    recipes ||--o| recipe_nutrition : "recipe_id"
    users |o--o{ recipe_nutrition : "hidden_by"
    users |o--o{ recipes : "author_id"
```

### 3.5. Shopping list

```mermaid
erDiagram
    users ||--o{ shopping_lists : "user_id"
    shopping_lists ||--o{ shopping_list_items : "list_id"
    ingredients |o--o{ shopping_list_items : "ingredient_id"
    units |o--o{ shopping_list_items : "unit_id"
    aisle_categories ||--o{ shopping_list_items : "aisle_category_id"
    shopping_list_items ||--o{ shopping_list_item_sources : "item_id"
    recipes |o--o{ shopping_list_item_sources : "recipe_id"
    meal_plan_items |o--o{ shopping_list_item_sources : "meal_plan_item_id"
    units |o--o{ shopping_list_item_sources : "unit_id"
    users ||--o{ user_aisle_preferences : "user_id"
    ingredients ||--o{ user_aisle_preferences : "ingredient_id"
    aisle_categories ||--o{ user_aisle_preferences : "aisle_category_id"
    users |o--o{ ingredients : "proposed_by"
    aisle_categories |o--o{ ingredients : "aisle_category_id"
    recipes |o--o{ meal_plan_items : "recipe_id"
    users |o--o{ recipes : "author_id"
```

### 3.6. Community and moderation

```mermaid
erDiagram
    recipes ||--o{ reviews : "recipe_id"
    users |o--o{ reviews : "user_id"
    recipes ||--o{ cooksnaps : "recipe_id"
    reviews ||--o{ cooksnaps : "review_id"
    users |o--o{ cooksnaps : "user_id"
    reviews ||--o{ review_helpful_votes : "review_id"
    users |o--o{ review_helpful_votes : "user_id"
    users |o--o{ reports : "reporter_id"
    recipes |o--o{ reports : "recipe_id"
    reviews |o--o{ reports : "review_id"
    cooksnaps |o--o{ reports : "cooksnap_id"
    users |o--o{ reports : "reported_user_id"
    users |o--o{ reports : "handled_by"
    users |o--o{ moderation_actions : "actor_id"
    reports |o--o{ moderation_actions : "report_id"
    reviews |o--o{ moderation_actions : "review_id"
    cooksnaps |o--o{ moderation_actions : "cooksnap_id"
    users |o--o{ moderation_actions : "target_user_id"
    users |o--o{ recipes : "author_id"
```

---

## 4. Table Specifications
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

Types, nullability, defaults and constraints are those of the SQL. "Null: NO" also covers primary-key columns. An index marked with a version was added after the table was created.

### 4.1. Shared lookups

#### `allergens`

*Migration: V010.* Fixed list of ten allergens a person can avoid (spec 011 FR-009). Seeded by V211.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `code` | `VARCHAR(20)` | NO |  | UNIQUE |
| `name_vi` | `VARCHAR(50)` | NO |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

#### `aisle_categories`

*Migration: V010.* Supermarket aisles used to group shopping-list items (spec 040). Seeded by V402.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `code` | `VARCHAR(20)` | NO |  | UNIQUE; CHECK (code IN ('PRODUCE', 'MEAT_SEAFOOD', 'DAIRY_EGGS', 'PANTRY_SPICES', 'FROZEN', 'GENERAL')) |
| `name_vi` | `VARCHAR(50)` | NO |  |  |
| `icon_name` | `VARCHAR(50)` | yes |  |  |
| `position` | `SMALLINT` | NO | 0 |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

#### `units`

*Migration: V010.* Measurement units of recipe and shopping-list quantities. `unit_type` decides which units can be added together. Seeded by V402 (7 rows); the importer adds the rest.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `code` | `VARCHAR(20)` | NO |  | UNIQUE |
| `name_vi` | `VARCHAR(30)` | NO |  |  |
| `unit_type` | `VARCHAR(10)` | NO |  | CHECK (unit_type IN ('MASS', 'VOLUME', 'COUNT', 'NONE')) |
| `requires_quantity` | `BOOLEAN` | NO | true |  |
| `is_active` | `BOOLEAN` | NO | true |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

#### `cuisines`

*Migration: V010.* Cuisine of a recipe (Vietnamese, Japanese, ...). Deactivated with `is_active`, never deleted. Seeded by `R__seed_recipe_taxonomy.sql`.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `name` | `VARCHAR(60)` | NO |  |  |
| `slug` | `VARCHAR(60)` | NO |  | UNIQUE |
| `is_active` | `BOOLEAN` | NO | true |  |
| `position` | `SMALLINT` | NO | 0 |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

#### `categories`

*Migration: V010.* Dish category of a recipe (Soup, Stir-fry, ...). Not seeded by a migration: the importer creates them from `categories.csv`.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `name` | `VARCHAR(60)` | NO |  |  |
| `slug` | `VARCHAR(60)` | NO |  | UNIQUE |
| `is_active` | `BOOLEAN` | NO | true |  |
| `position` | `SMALLINT` | NO | 0 |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

#### `tags`

*Migration: V010.* Tags, cooking equipment and cooking methods share this table; `kind` tells them apart. Seeded by `R__seed_recipe_taxonomy.sql`.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `kind` | `VARCHAR(10)` | NO |  | CHECK (kind IN ('TAG', 'EQUIPMENT', 'METHOD')) |
| `name` | `VARCHAR(60)` | NO |  |  |
| `slug` | `VARCHAR(60)` | NO |  |  |
| `is_active` | `BOOLEAN` | NO | true |  |
| `position` | `SMALLINT` | NO | 0 |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `UNIQUE (kind, slug)`

### 4.2. Accounts, sessions and security

#### `users`

*Migration: V101 (changed by V103, V211).* Account, credentials, role, state, public profile and dietary preferences (one row per person; the dietary profile is columns here, not a table). `password_hash` is NULL for a Google-only account; the system account has neither password nor Google id.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `email` | `VARCHAR(254)` | NO |  | UNIQUE |
| `password_hash` | `VARCHAR(100)` | yes |  |  |
| `google_sub` | `VARCHAR(255)` | yes |  | UNIQUE |
| `display_name` | `VARCHAR(50)` | NO |  |  |
| `avatar_storage_key` | `VARCHAR(255)` | yes |  |  |
| `role` | `VARCHAR(15)` | NO | 'MEMBER' | CHECK (role IN ('MEMBER', 'CONTRIBUTOR', 'MODERATOR', 'ADMINISTRATOR')) |
| `status` | `VARCHAR(10)` | NO | 'ACTIVE' | CHECK (status IN ('ACTIVE', 'SUSPENDED', 'BANNED')) |
| `email_verified_at` | `TIMESTAMPTZ` | yes |  |  |
| `locked_until` | `TIMESTAMPTZ` | yes |  |  |
| `last_sign_in_at` | `TIMESTAMPTZ` | yes |  |  |
| `diet_type` | `VARCHAR(15)` | NO | 'NONE' | CHECK (diet_type IN ('NONE', 'VEGETARIAN', 'VEGAN', 'PESCATARIAN')) |
| `household_size` | `SMALLINT` | yes |  | CHECK (household_size BETWEEN 1 AND 20) |
| `max_cook_time_minutes` | `SMALLINT` | yes |  | CHECK (max_cook_time_minutes BETWEEN 10 AND 240) |
| `is_system` | `BOOLEAN` | NO | false |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |
| `pending_role_notice_from` (added V103) | `VARCHAR(15)` | yes |  | CHECK (pending_role_notice_from IN ('MEMBER', 'CONTRIBUTOR', 'MODERATOR', 'ADMINISTRATOR')) |
| `bio` (added V211) | `VARCHAR(300)` | yes |  |  |
| `profile_version` (added V211) | `INTEGER` | NO | 0 |  |
| `dietary_version` (added V211) | `INTEGER` | NO | 0 |  |

Table constraints:

- `chk_users_email_normalized`: `CHECK (email = lower(trim(email)))`
- `chk_users_system_no_credentials`: `CHECK (NOT is_system OR (password_hash IS NULL AND google_sub IS NULL))`

Indexes:

- `idx_users_unverified_created` on `created_at` WHERE `email_verified_at IS NULL` (V103).

#### `user_sessions`

*Migration: V101 (changed by V103).* Refresh-token sessions. Holds the hash of the current and previous token for rotation, and `reauthenticated_at`, the time the session last proved its owner again (by password, or by an e-mailed link).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `token_hash` | `CHAR(64)` | NO |  | UNIQUE |
| `remember_me` | `BOOLEAN` | NO |  |  |
| `last_activity_at` | `TIMESTAMPTZ` | NO |  |  |
| `expires_at` | `TIMESTAMPTZ` | NO |  |  |
| `revoked_at` | `TIMESTAMPTZ` | yes |  |  |
| `user_agent` | `VARCHAR(255)` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |
| `previous_token_hash` (added V103) | `CHAR(64)` | yes |  |  |
| `rotated_at` (added V103) | `TIMESTAMPTZ` | yes |  |  |
| `reauthenticated_at` (added V103) | `TIMESTAMPTZ` | yes |  |  |

Indexes:

- `idx_user_sessions_active` on `user_id` WHERE `revoked_at IS NULL`.
- `idx_user_sessions_previous_token` on `previous_token_hash` WHERE `previous_token_hash IS NOT NULL` (V103).
- `idx_user_sessions_expires` on `expires_at` (V103).

#### `one_time_tokens`

*Migration: V101 (changed by V103, V105).* Single-use links: e-mail verification, password reset, account closure of a banned user, and e-mail re-authentication. `session_id` ties a re-authentication link to the session that asked for it.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `purpose` | `VARCHAR(20)` | NO |  | CHECK (purpose IN ('EMAIL_VERIFICATION', 'PASSWORD_RESET', 'ACCOUNT_CLOSURE', 'REAUTH_EMAIL')) |
| `token_hash` | `CHAR(64)` | NO |  | UNIQUE |
| `expires_at` | `TIMESTAMPTZ` | NO |  |  |
| `used_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `session_id` (added V105) | `BIGINT` | yes |  | FK to `user_sessions` ON DELETE CASCADE |

Indexes:

- `idx_one_time_tokens_user` on `user_id, purpose, created_at DESC`.

#### `login_attempts`

*Migration: V101 (changed by V103).* Sign-in attempts that feed the lockout counter. Keeps only the hash of the e-mail, also for unknown e-mails. Rows older than 90 days are purged.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | yes |  | FK to `users` ON DELETE CASCADE |
| `success` | `BOOLEAN` | NO |  |  |
| `ip_address` | `INET` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `email_hash` (added V103) | `CHAR(64)` | NO |  |  |

Indexes:

- `idx_login_attempts_user` on `user_id, created_at DESC`.
- `idx_login_attempts_email` on `email_hash, created_at DESC` (V103).
- `idx_login_attempts_ip` on `ip_address, created_at DESC` (V103).

#### `password_check_failures`

*Migration: V103.* Wrong passwords typed by an already signed-in user (change password, delete account), counted apart from sign-in attempts.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_password_check_failures_user` on `user_id, created_at DESC`.

#### `blocked_emails`

*Migration: V103.* HMAC-SHA256 hashes of e-mails that may not register again (banned account closed by its owner). The e-mail itself is never stored.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `email_hash` | `CHAR(64)` | NO |  | PK |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

#### `email_send_requests`

*Migration: V104 (changed by V105).* Counts e-mails sent per address hash and purpose for the rate limit (3 per address per 15 minutes), also for addresses with no account, so a 429 does not reveal whether one exists.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `email_hash` | `CHAR(64)` | NO |  |  |
| `purpose` | `VARCHAR(20)` | NO |  | CHECK (purpose IN ('EMAIL_VERIFICATION', 'PASSWORD_RESET', 'REAUTH_EMAIL')) |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_email_send_requests_lookup` on `email_hash, purpose, created_at DESC`.

#### `email_outbox`

*Migration: V104.* Queue of notification e-mails without a link (lock, suspension, ban). Rows are written by the application; no dispatcher reads them on `main` (Section 11).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `template` | `VARCHAR(30)` | NO |  | CHECK (template IN ('ACCOUNT_LOCKED', 'ACCOUNT_SUSPENDED', 'ACCOUNT_BANNED', 'SUSPENSION_ENDED', 'BAN_LIFTED')) |
| `payload` | `JSONB` | NO |  |  |
| `attempts` | `SMALLINT` | NO | 0 |  |
| `next_attempt_at` | `TIMESTAMPTZ` | NO |  |  |
| `sent_at` | `TIMESTAMPTZ` | yes |  |  |
| `failed_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_email_outbox_due` on `next_attempt_at` WHERE `sent_at IS NULL AND failed_at IS NULL`.

#### `audit_logs`

*Migration: V102 (changed by V503).* Append-only audit trail. No foreign keys, so rows survive the deletion of the actor or the target; a trigger rejects every UPDATE and DELETE. `details` never holds an e-mail or a display name.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `actor_id` | `BIGINT` | yes |  |  |
| `action` | `VARCHAR(50)` | NO |  |  |
| `target_type` | `VARCHAR(30)` | yes |  |  |
| `target_id` | `BIGINT` | yes |  |  |
| `details` | `JSONB` | yes |  |  |
| `ip_address` | `INET` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_audit_logs_created` on `created_at DESC`.
- `idx_audit_logs_target` on `target_type, target_id`.
- `idx_audit_logs_actor` on `actor_id, created_at DESC` WHERE `actor_id IS NOT NULL` (V503). Created only if the table exists (guard in V503).
- `idx_audit_logs_action` on `action, created_at DESC` (V503). Created only if the table exists (guard in V503).

#### `user_suspensions`

*Migration: V102 (changed by V503).* Suspensions and bans of an account. At most one sanction runs per account (partial unique index).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `kind` | `VARCHAR(10)` | NO |  | CHECK (kind IN ('SUSPENSION', 'BAN')) |
| `reason` | `VARCHAR(500)` | NO |  |  |
| `starts_at` | `TIMESTAMPTZ` | NO |  |  |
| `ends_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_by` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `lifted_at` | `TIMESTAMPTZ` | yes |  |  |
| `lifted_by` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `lift_reason` | `VARCHAR(20)` | yes |  | CHECK (lift_reason IN ('EXPIRED', 'LIFTED', 'REPLACED_BY_BAN')) |

Table constraints:

- `chk_user_suspensions_ends_at`: `CHECK ((kind = 'BAN') = (ends_at IS NULL))`
- `chk_user_suspensions_lift`: `CHECK ((lifted_at IS NULL) = (lift_reason IS NULL))`

Indexes:

- UNIQUE `uq_user_suspensions_running` on `user_id` WHERE `lifted_at IS NULL`.
- `idx_user_suspensions_expiry` on `ends_at` WHERE `lifted_at IS NULL AND kind = 'SUSPENSION'`.
- `idx_user_suspensions_user_history` on `user_id, starts_at DESC` (V503). Created only if the table exists (guard in V503).

### 4.3. Dietary profile

#### `user_allergens`

*Migration: V210.* Allergens a person avoids (link table).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `user_id` | `BIGINT` | NO |  | PK (part); FK to `users` ON DELETE CASCADE |
| `allergen_id` | `BIGINT` | NO |  | PK (part); FK to `allergens` ON DELETE RESTRICT |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- Primary key: `(user_id, allergen_id)`

#### `user_excluded_ingredients`

*Migration: V210.* Ingredients a person never wants (link table).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `user_id` | `BIGINT` | NO |  | PK (part); FK to `users` ON DELETE CASCADE |
| `ingredient_id` | `BIGINT` | NO |  | PK (part); FK to `ingredients` ON DELETE RESTRICT |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- Primary key: `(user_id, ingredient_id)`

#### `user_preferred_cuisines`

*Migration: V210.* Cuisines a person prefers; used by the AI planner (spec 031 FR-002).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `user_id` | `BIGINT` | NO |  | PK (part); FK to `users` ON DELETE CASCADE |
| `cuisine_id` | `BIGINT` | NO |  | PK (part); FK to `cuisines` ON DELETE RESTRICT |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- Primary key: `(user_id, cuisine_id)`

#### `dietary_notices`

*Migration: V211.* Message shown to the owner at the next visit when an ingredient or allergen in the dietary profile was merged or removed. Stores the name because the catalogue row may be gone.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `kind` | `VARCHAR(20)` | NO |  | CHECK (kind IN ('INGREDIENT_MERGED', 'INGREDIENT_REMOVED', 'ALLERGEN_REMOVED')) |
| `subject_name` | `VARCHAR(100)` | NO |  |  |
| `replacement_name` | `VARCHAR(100)` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_dietary_notices_user` on `user_id, created_at DESC`.

#### `profile_write_requests`

*Migration: V211.* Counts profile saves and avatar uploads per user for the limit of 20 writes per hour per kind. The limiter deletes the rows of the person it counts once they are an hour old.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `kind` | `VARCHAR(15)` | NO |  | CHECK (kind IN ('PROFILE_SAVE', 'AVATAR_UPLOAD')) |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_profile_write_requests_user` on `user_id, kind, created_at DESC`.

### 4.4. Ingredients

#### `ingredients`

*Migration: V201 (changed by V503).* Shared ingredient catalogue. `kind` drives the vegetarian and vegan rules; `status` is the proposal workflow; `is_active` is the soft-deactivation flag of the admin taxonomy.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `name` | `VARCHAR(100)` | NO |  |  |
| `name_normalized` | `VARCHAR(100)` | NO |  |  |
| `kind` | `VARCHAR(10)` | NO |  | CHECK (kind IN ('MEAT', 'SEAFOOD', 'EGG', 'DAIRY', 'HONEY', 'PLANT', 'OTHER')) |
| `status` | `VARCHAR(10)` | NO | 'APPROVED' | CHECK (status IN ('APPROVED', 'PROPOSED', 'REJECTED')) |
| `proposed_by` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `aisle_category_id` | `BIGINT` | yes |  | FK to `aisle_categories` ON DELETE SET NULL |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |
| `is_active` (added V503) | `BOOLEAN` | NO | true |  |

Table constraints:

- `chk_ingredients_name_normalized`: `CHECK (name_normalized = f_unaccent(lower(trim(name))))`

Indexes:

- UNIQUE `uq_ingredients_approved_name` on `name_normalized` WHERE `status = 'APPROVED'`.
- `idx_ingredients_name_trgm` on `gin: name_normalized gin_trgm_ops`.
- `idx_ingredients_proposed` on `created_at ASC` WHERE `status = 'PROPOSED'` (V503).

#### `ingredient_allergens`

*Migration: V201.* Which allergens an ingredient contains: the single source for allergen filtering and warnings.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `ingredient_id` | `BIGINT` | NO |  | PK (part); FK to `ingredients` ON DELETE CASCADE |
| `allergen_id` | `BIGINT` | NO |  | PK (part); FK to `allergens` ON DELETE RESTRICT |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- Primary key: `(ingredient_id, allergen_id)`

Indexes:

- `idx_ingredient_allergens_allergen` on `allergen_id`.

### 4.5. Recipes

#### `recipes`

*Migration: V202 (changed by V205, V503).* A recipe in any state (`DRAFT` to `ARCHIVED`). Holds the published content, the search document, rating counters and the featured position. A check constraint requires a complete recipe once it leaves `DRAFT`.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `author_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `title` | `VARCHAR(100)` | yes |  |  |
| `description` | `VARCHAR(500)` | yes |  |  |
| `cuisine_id` | `BIGINT` | yes |  | FK to `cuisines` ON DELETE RESTRICT |
| `category_id` | `BIGINT` | yes |  | FK to `categories` ON DELETE RESTRICT |
| `difficulty` | `VARCHAR(10)` | yes |  | CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')) |
| `prep_time_minutes` | `SMALLINT` | yes |  | CHECK (prep_time_minutes BETWEEN 0 AND 1440) |
| `cook_time_minutes` | `SMALLINT` | yes |  | CHECK (cook_time_minutes BETWEEN 0 AND 1440) |
| `total_time_minutes` | `SMALLINT` | NO | generated: COALESCE(prep_time_minutes, 0) + COALESCE(cook_time_minutes, 0) |  |
| `servings` | `SMALLINT` | yes |  | CHECK (servings BETWEEN 1 AND 50) |
| `for_breakfast` | `BOOLEAN` | NO | false |  |
| `for_lunch` | `BOOLEAN` | NO | true |  |
| `for_dinner` | `BOOLEAN` | NO | true |  |
| `is_snack` | `BOOLEAN` | NO | false |  |
| `video_url` | `VARCHAR(500)` | yes |  |  |
| `video_platform` | `VARCHAR(10)` | yes |  | CHECK (video_platform IN ('YOUTUBE', 'TIKTOK')) |
| `status` | `VARCHAR(20)` | NO | 'DRAFT' | CHECK (status IN ('DRAFT', 'PENDING', 'PUBLISHED', 'REJECTED', 'REVISION_REQUESTED', 'ARCHIVED')) |
| `last_wizard_step` | `SMALLINT` | NO | 1 | CHECK (last_wizard_step BETWEEN 1 AND 6) |
| `rating_avg` | `NUMERIC(3, 2)` | NO | 0 |  |
| `review_count` | `INTEGER` | NO | 0 |  |
| `featured_position` | `SMALLINT` | yes |  |  |
| `search_vector` | `TSVECTOR` | yes |  |  |
| `source_name` | `VARCHAR(50)` | yes |  |  |
| `source_url` | `VARCHAR(500)` | yes |  |  |
| `imported_at` | `TIMESTAMPTZ` | yes |  |  |
| `version` | `INTEGER` | NO | 0 |  |
| `submitted_at` | `TIMESTAMPTZ` | yes |  |  |
| `published_at` | `TIMESTAMPTZ` | yes |  |  |
| `archived_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |
| `client_draft_id` (added V205) | `UUID` | yes |  |  |
| `view_count` (added V503) | `INTEGER` | NO | 0 | CHECK (view_count >= 0) |

Table constraints:

- `chk_recipes_video`: `CHECK ((video_url IS NULL) = (video_platform IS NULL))`
- `chk_recipes_snack`: `CHECK (NOT is_snack OR NOT (for_breakfast OR for_lunch OR for_dinner))`
- `chk_recipes_complete`: `CHECK ( status = 'DRAFT' OR ( title IS NOT NULL AND char_length(title) >= 5 AND cuisine_id IS NOT NULL AND category_id IS NOT NULL AND difficulty IS NOT NULL AND servings IS NOT NULL AND cook_time_minutes IS NOT NULL AND total_time_minutes > 0 ) )`
- `chk_recipes_published_at`: `CHECK (status NOT IN ('PUBLISHED', 'ARCHIVED') OR published_at IS NOT NULL)`
- `chk_recipes_featured_position`: `CHECK (featured_position IS NULL OR (featured_position BETWEEN 1 AND 10))` (V503)

Indexes:

- UNIQUE `uq_recipes_source_url` on `source_url` WHERE `source_url IS NOT NULL`.
- UNIQUE `uq_recipes_featured` on `featured_position` WHERE `featured_position IS NOT NULL`.
- `idx_recipes_published` on `published_at DESC, id DESC` WHERE `status = 'PUBLISHED'`.
- `idx_recipes_search` on `gin: search_vector` WHERE `status = 'PUBLISHED'`.
- `idx_recipes_author_status` on `author_id, status, updated_at DESC`.
- `idx_recipes_filter` on `cuisine_id, category_id, difficulty, total_time_minutes` WHERE `status = 'PUBLISHED'`.
- `idx_recipes_rating` on `rating_avg DESC, review_count DESC` WHERE `status = 'PUBLISHED'`.
- `idx_recipes_pending` on `submitted_at` WHERE `status = 'PENDING'`.
- `idx_recipes_meals` on `for_breakfast, for_lunch, for_dinner` WHERE `status = 'PUBLISHED' AND NOT is_snack`.
- UNIQUE `uq_recipes_client_draft` on `author_id, client_draft_id` WHERE `client_draft_id IS NOT NULL` (V205).

#### `recipe_ingredients`

*Migration: V202.* Ingredient lines of a recipe, in order, optionally grouped by `group_name`.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `recipe_id` | `BIGINT` | NO |  | FK to `recipes` ON DELETE CASCADE |
| `group_name` | `VARCHAR(60)` | yes |  |  |
| `ingredient_id` | `BIGINT` | NO |  | FK to `ingredients` ON DELETE RESTRICT |
| `quantity` | `NUMERIC(10, 3)` | yes |  | CHECK (quantity > 0) |
| `unit_id` | `BIGINT` | NO |  | FK to `units` ON DELETE RESTRICT |
| `amount_text` | `VARCHAR(50)` | yes |  |  |
| `note` | `VARCHAR(100)` | yes |  |  |
| `is_optional` | `BOOLEAN` | NO | false |  |
| `position` | `SMALLINT` | NO |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `UNIQUE (recipe_id, position)`

Indexes:

- `idx_recipe_ingredients_ingredient` on `ingredient_id, recipe_id`.

#### `recipe_steps`

*Migration: V202.* Steps of a recipe, in order, with an optional timer for cooking mode.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `recipe_id` | `BIGINT` | NO |  | FK to `recipes` ON DELETE CASCADE |
| `position` | `SMALLINT` | NO |  |  |
| `title` | `VARCHAR(100)` | yes |  |  |
| `content` | `VARCHAR(3000)` | yes |  |  |
| `timer_seconds` | `INTEGER` | yes |  | CHECK (timer_seconds BETWEEN 10 AND 86400) |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `UNIQUE (recipe_id, position)`

#### `recipe_media`

*Migration: V202.* Cover image and step images. Either an uploaded file (`storage_key`) or an external URL (`external_url`), never both.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `recipe_id` | `BIGINT` | NO |  | FK to `recipes` ON DELETE CASCADE |
| `step_id` | `BIGINT` | yes |  | FK to `recipe_steps` ON DELETE CASCADE |
| `role` | `VARCHAR(10)` | NO |  | CHECK (role IN ('COVER', 'STEP')) |
| `position` | `SMALLINT` | NO | 0 |  |
| `storage_key` | `VARCHAR(255)` | yes |  |  |
| `external_url` | `VARCHAR(500)` | yes |  |  |
| `content_type` | `VARCHAR(50)` | yes |  |  |
| `size_bytes` | `INTEGER` | yes |  | CHECK (size_bytes > 0) |
| `uploaded_by` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `chk_recipe_media_source`: `CHECK (num_nonnulls(storage_key, external_url) = 1)`
- `chk_recipe_media_upload`: `CHECK (storage_key IS NULL OR (content_type IS NOT NULL AND size_bytes IS NOT NULL))`
- `chk_recipe_media_step`: `CHECK ((role = 'STEP') = (step_id IS NOT NULL))`

Indexes:

- UNIQUE `uq_recipe_media_cover` on `recipe_id` WHERE `role = 'COVER'`.
- UNIQUE `uq_recipe_media_step_position` on `step_id, position` WHERE `role = 'STEP'`.

#### `recipe_tags`

*Migration: V202.* Tags, equipment and methods of a recipe (link table).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `recipe_id` | `BIGINT` | NO |  | PK (part); FK to `recipes` ON DELETE CASCADE |
| `tag_id` | `BIGINT` | NO |  | PK (part); FK to `tags` ON DELETE RESTRICT |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- Primary key: `(recipe_id, tag_id)`

Indexes:

- `idx_recipe_tags_tag` on `tag_id`.

#### `recipe_revisions`

*Migration: V203.* Edit of a published recipe waiting for moderation, stored as a JSON document. At most one open revision per recipe.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `recipe_id` | `BIGINT` | NO |  | FK to `recipes` ON DELETE CASCADE |
| `status` | `VARCHAR(20)` | NO |  | CHECK (status IN ('DRAFT', 'PENDING', 'REVISION_REQUESTED', 'REJECTED', 'APPROVED')) |
| `content` | `JSONB` | NO |  |  |
| `version` | `INTEGER` | NO | 0 |  |
| `submitted_at` | `TIMESTAMPTZ` | yes |  |  |
| `decided_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- UNIQUE `uq_recipe_revisions_open` on `recipe_id` WHERE `status IN ('DRAFT', 'PENDING', 'REVISION_REQUESTED')`.

#### `recipe_status_history`

*Migration: V203.* Moderation and lifecycle trail of a recipe or of one of its revisions. A rejection or a revision request must carry a message.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `recipe_id` | `BIGINT` | NO |  | FK to `recipes` ON DELETE CASCADE |
| `revision_id` | `BIGINT` | yes |  | FK to `recipe_revisions` ON DELETE CASCADE |
| `from_status` | `VARCHAR(20)` | yes |  |  |
| `to_status` | `VARCHAR(20)` | NO |  |  |
| `actor_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `message` | `VARCHAR(1000)` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `chk_recipe_status_history_message`: `CHECK (to_status NOT IN ('REJECTED', 'REVISION_REQUESTED') OR message IS NOT NULL)`

Indexes:

- `idx_recipe_status_history_recipe` on `recipe_id, created_at DESC`.

### 4.6. Meal planner

#### `meal_plans`

*Migration: V301.* One row per user and week (Monday).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `week_start` | `DATE` | NO |  | CHECK (EXTRACT(ISODOW FROM week_start) = 1) |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `UNIQUE (user_id, week_start)`

#### `meal_plan_items`

*Migration: V301 (changed by V304).* Dishes of a meal, up to four per (day, meal), ordered by `position`. Keeps a snapshot of the recipe name for when the recipe is later removed.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `meal_plan_id` | `BIGINT` | NO |  | FK to `meal_plans` ON DELETE CASCADE |
| `day_of_week` | `SMALLINT` | NO |  | CHECK (day_of_week BETWEEN 1 AND 7) |
| `meal` | `VARCHAR(10)` | NO |  | CHECK (meal IN ('BREAKFAST', 'LUNCH', 'DINNER')) |
| `recipe_id` | `BIGINT` | yes |  | FK to `recipes` ON DELETE SET NULL |
| `recipe_name_snapshot` | `VARCHAR(100)` | NO |  |  |
| `servings` | `SMALLINT` | NO |  | CHECK (servings BETWEEN 1 AND 20) |
| `source` | `VARCHAR(10)` | NO |  | CHECK (source IN ('MANUAL', 'AI', 'AUTO')) |
| `version` | `INTEGER` | NO | 0 |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |
| `position` (added V304) | `SMALLINT` | NO | 0 | CHECK (position BETWEEN 0 AND 3) |

Table constraints:

- `meal_plan_items_meal_position_key`: `UNIQUE (meal_plan_id, day_of_week, meal, position) DEFERRABLE INITIALLY DEFERRED` (V304)

Indexes:

- `idx_meal_plan_items_recipe` on `recipe_id`.

### 4.7. AI planner and nutrition

`recipe_nutrition` (`V303`) is ahead of the code: on `main` only `common.diet.DietRuleSql` reads it and nothing writes it, because the nutrition feature (spec 090, PR #143) is not merged. `ai_requests` already allows the `NUTRITION` feature value for the same reason.

#### `recipe_embeddings`

*Migration: V302.* One 768-dimension embedding per published recipe, for similarity retrieval in the AI planner. `content_hash` tells whether the text changed.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `recipe_id` | `BIGINT` | NO |  | PK; FK to `recipes` ON DELETE CASCADE |
| `embedding` | `VECTOR(768)` | NO |  |  |
| `model` | `VARCHAR(50)` | NO |  |  |
| `content_hash` | `CHAR(64)` | NO |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_recipe_embeddings_hnsw` on `hnsw: embedding vector_cosine_ops`.

#### `ai_requests`

*Migration: V302 (changed by V305).* Log of every AI call of the meal planner and of nutrition; the daily and hourly quotas are COUNT queries on this table.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `feature` | `VARCHAR(15)` | NO |  | CHECK (feature IN ('MEAL_PLANNER', 'NUTRITION')) |
| `user_id` | `BIGINT` | yes |  | FK to `users` ON DELETE CASCADE |
| `recipe_id` | `BIGINT` | yes |  | FK to `recipes` ON DELETE CASCADE |
| `actor_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `trigger` | `VARCHAR(15)` | NO |  | CHECK (trigger IN ('USER', 'APPROVAL', 'REVISION', 'IMPORT', 'ADMIN_RECALC')) |
| `outcome` | `VARCHAR(15)` | NO |  | CHECK (outcome IN ('AI_DRAFT', 'AUTO_DRAFT', 'NOT_ENOUGH', 'SUCCESS', 'FAILED', 'REJECTED', 'TIMEOUT', 'CANCELLED', 'QUOTA_CAP')) |
| `called_llm` | `BOOLEAN` | NO |  |  |
| `counted` | `BOOLEAN` | NO |  |  |
| `week_start` | `DATE` | yes |  |  |
| `requested_slots` | `SMALLINT` | yes |  |  |
| `removed_picks` | `SMALLINT` | yes |  |  |
| `constraints` | `JSONB` | yes |  |  |
| `reason` | `VARCHAR(100)` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `request_id` (added V305) | `UUID` | yes |  |  |

Table constraints:

- `chk_ai_requests_counted`: `CHECK (counted = (feature = 'MEAL_PLANNER' AND outcome = 'AI_DRAFT'))`
- `chk_ai_requests_meal_planner`: `CHECK (feature <> 'MEAL_PLANNER' OR (user_id IS NOT NULL AND week_start IS NOT NULL))`
- `chk_ai_requests_nutrition`: `CHECK (feature <> 'NUTRITION' OR recipe_id IS NOT NULL)`

Indexes:

- `idx_ai_requests_user_counted` on `user_id, created_at DESC` WHERE `counted`.
- `idx_ai_requests_feature_llm` on `feature, created_at` WHERE `called_llm`.
- `idx_ai_requests_recipe` on `recipe_id, created_at DESC`.
- `idx_ai_requests_user_request` on `user_id, request_id` WHERE `request_id IS NOT NULL` (V305).

#### `recipe_nutrition`

*Migration: V303.* AI nutrition estimate of a recipe. No row means never estimated. Table created by V303; the code that fills it (spec 090, PR #143) is not on `main`.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `recipe_id` | `BIGINT` | NO |  | PK; FK to `recipes` ON DELETE CASCADE |
| `status` | `VARCHAR(12)` | NO |  | CHECK (status IN ('CALCULATING', 'AVAILABLE', 'FAILED')) |
| `kcal` | `SMALLINT` | yes |  | CHECK (kcal BETWEEN 0 AND 3000) |
| `protein_g` | `SMALLINT` | yes |  | CHECK (protein_g BETWEEN 0 AND 300) |
| `carbs_g` | `SMALLINT` | yes |  | CHECK (carbs_g BETWEEN 0 AND 300) |
| `fat_g` | `SMALLINT` | yes |  | CHECK (fat_g BETWEEN 0 AND 300) |
| `diet_labels` | `VARCHAR(15)[]` | NO | '{}' | CHECK (diet_labels <@ ARRAY ['GLUTEN_FREE','DAIRY_FREE','NUT_FREE','LOW_SODIUM','VEGETARIAN','VEGAN']::VARCHAR[]) |
| `low_confidence` | `BOOLEAN` | NO | false |  |
| `excluded_ingredients` | `JSONB` | yes |  |  |
| `input_fingerprint` | `CHAR(64)` | NO |  |  |
| `last_error` | `VARCHAR(30)` | yes |  |  |
| `is_hidden` | `BOOLEAN` | NO | false |  |
| `hidden_reason` | `VARCHAR(300)` | yes |  |  |
| `hidden_by` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `computed_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `chk_recipe_nutrition_hidden`: `CHECK (NOT is_hidden OR hidden_reason IS NOT NULL)`
- `chk_recipe_nutrition_available`: `CHECK ( status <> 'AVAILABLE' OR (kcal IS NOT NULL AND protein_g IS NOT NULL AND carbs_g IS NOT NULL AND fat_g IS NOT NULL) )`

Indexes:

- `idx_recipe_nutrition_kcal` on `kcal` WHERE `status = 'AVAILABLE' AND NOT is_hidden`.
- `idx_recipe_nutrition_status` on `status`.

### 4.8. Shopping list

#### `shopping_lists`

*Migration: V401.* A shopping list. A user has at most one `ACTIVE` list; finished lists are `ARCHIVED`.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `user_id` | `BIGINT` | NO |  | FK to `users` ON DELETE CASCADE |
| `title` | `VARCHAR(100)` | NO | 'Danh sách mua sắm' |  |
| `status` | `VARCHAR(10)` | NO |  | CHECK (status IN ('ACTIVE', 'ARCHIVED')) |
| `archived_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- UNIQUE `uq_shopping_lists_active_user` on `user_id` WHERE `status = 'ACTIVE'`.
- `idx_shopping_lists_user_status` on `user_id, status`.

#### `shopping_list_items`

*Migration: V401.* An item of a list, either an ingredient or a custom name. `client_uuid` lets the client retry a write safely; `version` is for optimistic locking.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `list_id` | `BIGINT` | NO |  | FK to `shopping_lists` ON DELETE CASCADE |
| `client_uuid` | `UUID` | NO |  | UNIQUE |
| `ingredient_id` | `BIGINT` | yes |  | FK to `ingredients` ON DELETE RESTRICT |
| `custom_name` | `VARCHAR(100)` | yes |  |  |
| `quantity` | `NUMERIC(10,3)` | yes |  |  |
| `unit_id` | `BIGINT` | yes |  | FK to `units` ON DELETE RESTRICT |
| `aisle_category_id` | `BIGINT` | NO |  | FK to `aisle_categories` ON DELETE RESTRICT |
| `is_checked` | `BOOLEAN` | NO | false |  |
| `is_cleared` | `BOOLEAN` | NO | false |  |
| `is_manually_edited` | `BOOLEAN` | NO | false |  |
| `cleared_at` | `TIMESTAMPTZ` | yes |  |  |
| `version` | `INTEGER` | NO | 0 |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `chk_shopping_list_items_name_or_ing`: `CHECK (ingredient_id IS NOT NULL OR (custom_name IS NOT NULL AND length(trim(custom_name)) > 0))`

Indexes:

- `idx_shopping_list_items_list_id` on `list_id`.
- `idx_shopping_list_items_ingredient` on `list_id, ingredient_id` WHERE `is_cleared = false`.

#### `shopping_list_item_sources`

*Migration: V401.* Which recipes and meal-plan items an item came from, with the quantity each contributed (provenance).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `item_id` | `BIGINT` | NO |  | FK to `shopping_list_items` ON DELETE CASCADE |
| `recipe_id` | `BIGINT` | yes |  | FK to `recipes` ON DELETE SET NULL |
| `meal_plan_item_id` | `BIGINT` | yes |  | FK to `meal_plan_items` ON DELETE SET NULL |
| `recipe_title_snapshot` | `VARCHAR(100)` | NO |  |  |
| `contributed_quantity` | `NUMERIC(10,3)` | yes |  |  |
| `unit_id` | `BIGINT` | yes |  | FK to `units` ON DELETE RESTRICT |
| `scaled_servings` | `NUMERIC` | NO | 1 | Servings at import, including fractional overrides (V508). |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Indexes:

- `idx_shopping_list_item_sources_item` on `item_id`.

#### `user_aisle_preferences`

*Migration: V401.* The aisle a person prefers for an ingredient (overrides the ingredient default).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `user_id` | `BIGINT` | NO |  | PK (part); FK to `users` ON DELETE CASCADE |
| `ingredient_id` | `BIGINT` | NO |  | PK (part); FK to `ingredients` ON DELETE CASCADE |
| `aisle_category_id` | `BIGINT` | NO |  | FK to `aisle_categories` ON DELETE RESTRICT |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- Primary key: `(user_id, ingredient_id)`

### 4.9. Reviews, Cooksnaps and reports

#### `reviews`

*Migration: V501.* Star rating and comment of one user on one recipe. An owner deletion is a hard delete; a moderation hide keeps the row (and keeps blocking a second review).

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `recipe_id` | `BIGINT` | NO |  | FK to `recipes` ON DELETE CASCADE |
| `user_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `rating` | `SMALLINT` | NO |  | CHECK (rating BETWEEN 1 AND 5) |
| `comment` | `VARCHAR(2000)` | yes |  |  |
| `substitution_tip` | `VARCHAR(500)` | yes |  |  |
| `status` | `VARCHAR(10)` | NO | 'VISIBLE' | CHECK (status IN ('VISIBLE', 'HIDDEN')) |
| `helpful_count` | `INTEGER` | NO | 0 | CHECK (helpful_count >= 0) |
| `created_at` | `TIMESTAMPTZ` | NO | NOW() |  |
| `updated_at` | `TIMESTAMPTZ` | NO | NOW() |  |

Indexes:

- UNIQUE `uq_reviews_recipe_user` on `recipe_id, user_id` WHERE `user_id IS NOT NULL`.
- `idx_reviews_recipe_lookup` on `recipe_id, created_at DESC` WHERE `status = 'VISIBLE'`.
- `idx_reviews_recipe_rating` on `recipe_id, rating DESC, created_at DESC` WHERE `status = 'VISIBLE'`.
- `idx_reviews_recipe_helpful` on `recipe_id, helpful_count DESC, created_at DESC` WHERE `status = 'VISIBLE'`.
- `idx_reviews_user_lookup` on `user_id, created_at DESC` WHERE `user_id IS NOT NULL`.

#### `cooksnaps`

*Migration: V501.* Photos a cook uploads with a review.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `recipe_id` | `BIGINT` | NO |  | FK to `recipes` ON DELETE CASCADE |
| `review_id` | `BIGINT` | NO |  | FK to `reviews` ON DELETE CASCADE |
| `user_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `storage_key` | `VARCHAR(255)` | NO |  | UNIQUE |
| `content_type` | `VARCHAR(50)` | NO |  | CHECK (content_type IN ('image/jpeg', 'image/png', 'image/webp')) |
| `size_bytes` | `INTEGER` | NO |  | CHECK (size_bytes > 0 AND size_bytes <= 5242880) |
| `caption` | `VARCHAR(300)` | yes |  |  |
| `status` | `VARCHAR(10)` | NO | 'VISIBLE' | CHECK (status IN ('VISIBLE', 'HIDDEN')) |
| `created_at` | `TIMESTAMPTZ` | NO | NOW() |  |

Indexes:

- `idx_cooksnaps_review` on `review_id` WHERE `status = 'VISIBLE'`.
- `idx_cooksnaps_recipe` on `recipe_id, created_at DESC` WHERE `status = 'VISIBLE'`.
- `idx_cooksnaps_user` on `user_id` WHERE `user_id IS NOT NULL`.

#### `review_helpful_votes`

*Migration: V501.* One helpful vote per user and review. The vote survives the deletion of its user (anonymous) so that `reviews.helpful_count` equals the number of rows.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `review_id` | `BIGINT` | NO |  | FK to `reviews` ON DELETE CASCADE |
| `user_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `created_at` | `TIMESTAMPTZ` | NO | NOW() |  |

Table constraints:

- `uq_review_helpful_votes`: `UNIQUE (review_id, user_id)`

Indexes:

- `idx_review_helpful_votes_user` on `user_id, review_id` WHERE `user_id IS NOT NULL`.

#### `reports`

*Migration: V501 (changed by V503).* Shared report queue of reviews, Cooksnaps, recipes and users. Exactly one target column is set.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `reporter_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `recipe_id` | `BIGINT` | yes |  | FK to `recipes` ON DELETE CASCADE |
| `review_id` | `BIGINT` | yes |  | FK to `reviews` ON DELETE CASCADE |
| `cooksnap_id` | `BIGINT` | yes |  | FK to `cooksnaps` ON DELETE CASCADE |
| `reported_user_id` | `BIGINT` | yes |  | FK to `users` ON DELETE CASCADE |
| `reason` | `VARCHAR(15)` | NO |  | CHECK (reason IN ('SPAM', 'OFFENSIVE', 'COPYRIGHT', 'UNSAFE', 'OTHER')) |
| `details` | `VARCHAR(1000)` | yes |  |  |
| `status` | `VARCHAR(10)` | NO | 'OPEN' | CHECK (status IN ('OPEN', 'RESOLVED', 'DISMISSED')) |
| `handled_by` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `handled_at` | `TIMESTAMPTZ` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | NOW() |  |

Table constraints:

- `chk_reports_single_target`: `CHECK (num_nonnulls(recipe_id, review_id, cooksnap_id, reported_user_id) = 1)`

Indexes:

- UNIQUE `uq_reports_review_reporter` on `review_id, reporter_id` WHERE `review_id IS NOT NULL AND reporter_id IS NOT NULL`.
- UNIQUE `uq_reports_cooksnap_reporter` on `cooksnap_id, reporter_id` WHERE `cooksnap_id IS NOT NULL AND reporter_id IS NOT NULL`.
- `idx_reports_status_created` on `status, created_at`.
- UNIQUE `uq_reports_recipe_reporter` on `recipe_id, reporter_id` WHERE `recipe_id IS NOT NULL AND reporter_id IS NOT NULL` (V503).
- UNIQUE `uq_reports_user_reporter` on `reported_user_id, reporter_id` WHERE `reported_user_id IS NOT NULL AND reporter_id IS NOT NULL` (V503).
- `idx_reports_open_recipe` on `recipe_id, created_at ASC` WHERE `status = 'OPEN' AND recipe_id IS NOT NULL` (V503).
- `idx_reports_open_review` on `review_id, created_at ASC` WHERE `status = 'OPEN' AND review_id IS NOT NULL` (V503).
- `idx_reports_open_cooksnap` on `cooksnap_id, created_at ASC` WHERE `status = 'OPEN' AND cooksnap_id IS NOT NULL` (V503).
- `idx_reports_open_user` on `reported_user_id, created_at ASC` WHERE `status = 'OPEN' AND reported_user_id IS NOT NULL` (V503).

### 4.10. Moderation

#### `moderation_actions`

*Migration: V503.* Disciplinary actions on reviews, Cooksnaps and users, optionally linked to the report that caused them.

| Column | Type | Null | Default | Key / constraint |
| :--- | :--- | :---: | :--- | :--- |
| `id` | `BIGINT` | NO |  | PK |
| `actor_id` | `BIGINT` | yes |  | FK to `users` ON DELETE SET NULL |
| `report_id` | `BIGINT` | yes |  | FK to `reports` ON DELETE SET NULL |
| `review_id` | `BIGINT` | yes |  | FK to `reviews` ON DELETE CASCADE |
| `cooksnap_id` | `BIGINT` | yes |  | FK to `cooksnaps` ON DELETE CASCADE |
| `target_user_id` | `BIGINT` | yes |  | FK to `users` ON DELETE CASCADE |
| `action` | `VARCHAR(10)` | NO |  | CHECK (action IN ('HIDE', 'UNHIDE', 'DELETE', 'WARN')) |
| `reason` | `VARCHAR(500)` | yes |  |  |
| `created_at` | `TIMESTAMPTZ` | NO | now() |  |

Table constraints:

- `chk_moderation_actions_single_target`: `CHECK (num_nonnulls(review_id, cooksnap_id, target_user_id) = 1)`

Indexes:

- `idx_moderation_actions_target_user` on `target_user_id, created_at DESC` WHERE `target_user_id IS NOT NULL`.
- `idx_moderation_actions_review` on `review_id, created_at DESC` WHERE `review_id IS NOT NULL`.
- `idx_moderation_actions_cooksnap` on `cooksnap_id, created_at DESC` WHERE `cooksnap_id IS NOT NULL`.
- `idx_moderation_actions_report` on `report_id` WHERE `report_id IS NOT NULL`.

---

## 5. Database Objects Other Than Tables
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

| Object | Migration | Purpose |
| :--- | :---: | :--- |
| Extensions `unaccent`, `pg_trgm`, `vector` | V001 | Accent-insensitive search, trigram index on ingredient names, 768-dimension embeddings. |
| Function `f_unaccent(text)` | V001 | `IMMUTABLE` wrapper around `unaccent` with a fixed dictionary, so it can be used in indexes, generated columns and the check constraint `chk_ingredients_name_normalized`. |
| Function `audit_logs_reject_change()` and trigger `trg_audit_logs_append_only` | V102 | Raises an exception on every UPDATE or DELETE of `audit_logs`. |
| Function `f_recipe_search_vector(bigint)` | V204 | Builds the weighted search document of a recipe: title (weight A), ingredient names and `TAG`/`METHOD` tag names (B), description (C), with the `simple` configuration over `f_unaccent(lower(...))`. **There is no trigger:** whoever moves a recipe to `PUBLISHED`, or replaces its published content, runs `UPDATE recipes SET search_vector = f_recipe_search_vector(id) WHERE id = :id` in the same transaction (`search.api.RecipeSearchIndexFacade`, called by `admin`). V204 also fills the vector of every recipe already `PUBLISHED`. |

Seed data written by migrations:

| Migration | Table | Rows |
| :---: | :--- | :--- |
| V211 | `allergens` | 10: `GLUTEN`, `PEANUT`, `TREE_NUT`, `MILK`, `EGG`, `FISH`, `CRUSTACEAN`, `MOLLUSC`, `SOY`, `SESAME` (`ON CONFLICT DO NOTHING`). |
| V402 | `aisle_categories` | 6 rows with explicit ids 1 to 6 (`OVERRIDING SYSTEM VALUE`). |
| V402 | `units` | 7 rows with explicit ids 1 to 7: `g`, `kg`, `ml`, `l`, `qua`, `cu`, `cay`. |
| V403 | — | Moves the identity sequences of `aisle_categories` and `units` past the explicit ids. |
| `R__seed_recipe_taxonomy.sql` (repeatable) | `cuisines`, `tags` | 6 cuisines; 20 tags (9 `METHOD`, 7 `EQUIPMENT`, 4 `TAG`). Rows that already exist are left alone, so an admin may rename or deactivate them. `categories` are not seeded here. |

---

## 6. Foreign Keys and Delete Behaviour
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

The migrations declare **76 foreign keys**: CASCADE 43, RESTRICT 14, SET NULL 19. The table is complete.

| Child table | Column | Parent | On delete | Since |
| :--- | :--- | :--- | :---: | :---: |
| `ai_requests` | `actor_id` | `users` | SET NULL | V302 |
| `ai_requests` | `recipe_id` | `recipes` | CASCADE | V302 |
| `ai_requests` | `user_id` | `users` | CASCADE | V302 |
| `cooksnaps` | `recipe_id` | `recipes` | CASCADE | V501 |
| `cooksnaps` | `review_id` | `reviews` | CASCADE | V501 |
| `cooksnaps` | `user_id` | `users` | SET NULL | V501 |
| `dietary_notices` | `user_id` | `users` | CASCADE | V211 |
| `email_outbox` | `user_id` | `users` | CASCADE | V104 |
| `ingredient_allergens` | `allergen_id` | `allergens` | RESTRICT | V201 |
| `ingredient_allergens` | `ingredient_id` | `ingredients` | CASCADE | V201 |
| `ingredients` | `aisle_category_id` | `aisle_categories` | SET NULL | V201 |
| `ingredients` | `proposed_by` | `users` | SET NULL | V201 |
| `login_attempts` | `user_id` | `users` | CASCADE | V101 |
| `meal_plan_items` | `meal_plan_id` | `meal_plans` | CASCADE | V301 |
| `meal_plan_items` | `recipe_id` | `recipes` | SET NULL | V301 |
| `meal_plans` | `user_id` | `users` | CASCADE | V301 |
| `moderation_actions` | `actor_id` | `users` | SET NULL | V503 |
| `moderation_actions` | `cooksnap_id` | `cooksnaps` | CASCADE | V503 |
| `moderation_actions` | `report_id` | `reports` | SET NULL | V503 |
| `moderation_actions` | `review_id` | `reviews` | CASCADE | V503 |
| `moderation_actions` | `target_user_id` | `users` | CASCADE | V503 |
| `one_time_tokens` | `session_id` | `user_sessions` | CASCADE | V105 |
| `one_time_tokens` | `user_id` | `users` | CASCADE | V101 |
| `password_check_failures` | `user_id` | `users` | CASCADE | V103 |
| `profile_write_requests` | `user_id` | `users` | CASCADE | V211 |
| `recipe_embeddings` | `recipe_id` | `recipes` | CASCADE | V302 |
| `recipe_ingredients` | `ingredient_id` | `ingredients` | RESTRICT | V202 |
| `recipe_ingredients` | `recipe_id` | `recipes` | CASCADE | V202 |
| `recipe_ingredients` | `unit_id` | `units` | RESTRICT | V202 |
| `recipe_media` | `recipe_id` | `recipes` | CASCADE | V202 |
| `recipe_media` | `step_id` | `recipe_steps` | CASCADE | V202 |
| `recipe_media` | `uploaded_by` | `users` | SET NULL | V202 |
| `recipe_nutrition` | `hidden_by` | `users` | SET NULL | V303 |
| `recipe_nutrition` | `recipe_id` | `recipes` | CASCADE | V303 |
| `recipe_revisions` | `recipe_id` | `recipes` | CASCADE | V203 |
| `recipe_status_history` | `actor_id` | `users` | SET NULL | V203 |
| `recipe_status_history` | `recipe_id` | `recipes` | CASCADE | V203 |
| `recipe_status_history` | `revision_id` | `recipe_revisions` | CASCADE | V203 |
| `recipe_steps` | `recipe_id` | `recipes` | CASCADE | V202 |
| `recipe_tags` | `recipe_id` | `recipes` | CASCADE | V202 |
| `recipe_tags` | `tag_id` | `tags` | RESTRICT | V202 |
| `recipes` | `author_id` | `users` | SET NULL | V202 |
| `recipes` | `category_id` | `categories` | RESTRICT | V202 |
| `recipes` | `cuisine_id` | `cuisines` | RESTRICT | V202 |
| `reports` | `cooksnap_id` | `cooksnaps` | CASCADE | V501 |
| `reports` | `handled_by` | `users` | SET NULL | V501 |
| `reports` | `recipe_id` | `recipes` | CASCADE | V501 |
| `reports` | `reported_user_id` | `users` | CASCADE | V501 |
| `reports` | `reporter_id` | `users` | SET NULL | V501 |
| `reports` | `review_id` | `reviews` | CASCADE | V501 |
| `review_helpful_votes` | `review_id` | `reviews` | CASCADE | V501 |
| `review_helpful_votes` | `user_id` | `users` | SET NULL | V501 |
| `reviews` | `recipe_id` | `recipes` | CASCADE | V501 |
| `reviews` | `user_id` | `users` | SET NULL | V501 |
| `shopping_list_item_sources` | `item_id` | `shopping_list_items` | CASCADE | V401 |
| `shopping_list_item_sources` | `meal_plan_item_id` | `meal_plan_items` | SET NULL | V401 |
| `shopping_list_item_sources` | `recipe_id` | `recipes` | SET NULL | V401 |
| `shopping_list_item_sources` | `unit_id` | `units` | RESTRICT | V401 |
| `shopping_list_items` | `aisle_category_id` | `aisle_categories` | RESTRICT | V401 |
| `shopping_list_items` | `ingredient_id` | `ingredients` | RESTRICT | V401 |
| `shopping_list_items` | `list_id` | `shopping_lists` | CASCADE | V401 |
| `shopping_list_items` | `unit_id` | `units` | RESTRICT | V401 |
| `shopping_lists` | `user_id` | `users` | CASCADE | V401 |
| `user_aisle_preferences` | `aisle_category_id` | `aisle_categories` | RESTRICT | V401 |
| `user_aisle_preferences` | `ingredient_id` | `ingredients` | CASCADE | V401 |
| `user_aisle_preferences` | `user_id` | `users` | CASCADE | V401 |
| `user_allergens` | `allergen_id` | `allergens` | RESTRICT | V210 |
| `user_allergens` | `user_id` | `users` | CASCADE | V210 |
| `user_excluded_ingredients` | `ingredient_id` | `ingredients` | RESTRICT | V210 |
| `user_excluded_ingredients` | `user_id` | `users` | CASCADE | V210 |
| `user_preferred_cuisines` | `cuisine_id` | `cuisines` | RESTRICT | V210 |
| `user_preferred_cuisines` | `user_id` | `users` | CASCADE | V210 |
| `user_sessions` | `user_id` | `users` | CASCADE | V101 |
| `user_suspensions` | `created_by` | `users` | SET NULL | V102 |
| `user_suspensions` | `lifted_by` | `users` | SET NULL | V102 |
| `user_suspensions` | `user_id` | `users` | CASCADE | V102 |

Reading guide:

- **Deleting an account** (`users`): personal data goes with it (sessions, tokens, attempts, dietary lists and notices, meal plans, shopping lists, AI requests of the user, suspensions, e-mail outbox). Community content and history stay with the author set to NULL: `recipes.author_id`, `reviews.user_id`, `cooksnaps.user_id`, `review_helpful_votes.user_id`, `reports.reporter_id`, `reports.handled_by`, `recipe_status_history.actor_id`, `recipe_media.uploaded_by`, `ingredients.proposed_by`, `recipe_nutrition.hidden_by`, `ai_requests.actor_id`, `moderation_actions.actor_id`, `user_suspensions.created_by` and `lifted_by`. `audit_logs` has no foreign key at all.
- **Deleting a recipe** only happens for `DRAFT` or `REJECTED` recipes (a published recipe is archived). It cascades to its ingredients, steps, media, tags, revisions, status history, embedding, nutrition, `ai_requests` of the recipe, reviews, Cooksnaps and reports; `meal_plan_items.recipe_id` and `shopping_list_item_sources.recipe_id` become NULL because those tables keep a name snapshot.
- **Lookups** (`cuisines`, `categories`, `units`, `allergens`, `aisle_categories`) and **ingredients** referenced by data use `RESTRICT`, except `user_aisle_preferences.ingredient_id` (`CASCADE`), `ingredient_allergens.ingredient_id` (`CASCADE`) and `ingredients.aisle_category_id` (`SET NULL`).

---

## 7. Enumerations
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

All 35 constrained value lists of the schema, as the current `CHECK` constraints state them (after the changes of `V103`, `V105`, `V211`).

| Table | Column | Allowed values |
| :--- | :--- | :--- |
| `aisle_categories` | `code` | `PRODUCE`, `MEAT_SEAFOOD`, `DAIRY_EGGS`, `PANTRY_SPICES`, `FROZEN`, `GENERAL` |
| `units` | `unit_type` | `MASS`, `VOLUME`, `COUNT`, `NONE` |
| `tags` | `kind` | `TAG`, `EQUIPMENT`, `METHOD` |
| `users` | `role` | `MEMBER`, `CONTRIBUTOR`, `MODERATOR`, `ADMINISTRATOR` |
| `users` | `status` | `ACTIVE`, `SUSPENDED`, `BANNED` |
| `users` | `diet_type` | `NONE`, `VEGETARIAN`, `VEGAN`, `PESCATARIAN` |
| `users` | `pending_role_notice_from` | `MEMBER`, `CONTRIBUTOR`, `MODERATOR`, `ADMINISTRATOR` |
| `one_time_tokens` | `purpose` | `EMAIL_VERIFICATION`, `PASSWORD_RESET`, `ACCOUNT_CLOSURE`, `REAUTH_EMAIL` |
| `user_suspensions` | `kind` | `SUSPENSION`, `BAN` |
| `user_suspensions` | `lift_reason` | `EXPIRED`, `LIFTED`, `REPLACED_BY_BAN` |
| `email_send_requests` | `purpose` | `EMAIL_VERIFICATION`, `PASSWORD_RESET`, `REAUTH_EMAIL` |
| `email_outbox` | `template` | `ACCOUNT_LOCKED`, `ACCOUNT_SUSPENDED`, `ACCOUNT_BANNED`, `SUSPENSION_ENDED`, `BAN_LIFTED` |
| `ingredients` | `kind` | `MEAT`, `SEAFOOD`, `EGG`, `DAIRY`, `HONEY`, `PLANT`, `OTHER` |
| `ingredients` | `status` | `APPROVED`, `PROPOSED`, `REJECTED` |
| `recipes` | `difficulty` | `EASY`, `MEDIUM`, `HARD` |
| `recipes` | `video_platform` | `YOUTUBE`, `TIKTOK` |
| `recipes` | `status` | `DRAFT`, `PENDING`, `PUBLISHED`, `REJECTED`, `REVISION_REQUESTED`, `ARCHIVED` |
| `recipe_media` | `role` | `COVER`, `STEP` |
| `recipe_revisions` | `status` | `DRAFT`, `PENDING`, `REVISION_REQUESTED`, `REJECTED`, `APPROVED` |
| `dietary_notices` | `kind` | `INGREDIENT_MERGED`, `INGREDIENT_REMOVED`, `ALLERGEN_REMOVED` |
| `profile_write_requests` | `kind` | `PROFILE_SAVE`, `AVATAR_UPLOAD` |
| `meal_plan_items` | `meal` | `BREAKFAST`, `LUNCH`, `DINNER` |
| `meal_plan_items` | `source` | `MANUAL`, `AI`, `AUTO` |
| `ai_requests` | `feature` | `MEAL_PLANNER`, `NUTRITION` |
| `ai_requests` | `trigger` | `USER`, `APPROVAL`, `REVISION`, `IMPORT`, `ADMIN_RECALC` |
| `ai_requests` | `outcome` | `AI_DRAFT`, `AUTO_DRAFT`, `NOT_ENOUGH`, `SUCCESS`, `FAILED`, `REJECTED`, `TIMEOUT`, `CANCELLED`, `QUOTA_CAP` |
| `recipe_nutrition` | `status` | `CALCULATING`, `AVAILABLE`, `FAILED` |
| `shopping_lists` | `status` | `ACTIVE`, `ARCHIVED` |
| `reviews` | `status` | `VISIBLE`, `HIDDEN` |
| `cooksnaps` | `content_type` | `image/jpeg`, `image/png`, `image/webp` |
| `cooksnaps` | `status` | `VISIBLE`, `HIDDEN` |
| `reports` | `reason` | `SPAM`, `OFFENSIVE`, `COPYRIGHT`, `UNSAFE`, `OTHER` |
| `reports` | `status` | `OPEN`, `RESOLVED`, `DISMISSED` |
| `moderation_actions` | `action` | `HIDE`, `UNHIDE`, `DELETE`, `WARN` |
| `recipe_nutrition` | `diet_labels` (array) | each element of `GLUTEN_FREE`, `DAIRY_FREE`, `NUT_FREE`, `LOW_SODIUM`, `VEGETARIAN`, `VEGAN` |

---

## 8. Migration Order
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

Shared lookups come first because several groups reference them; the numbering inside a group follows the dependency order (for example `V210` needs `ingredients` from `V201`).

| File | Creates or changes |
| :--- | :--- |
| `V001__extensions.sql` | extensions `unaccent`, `pg_trgm`, `vector`; function `f_unaccent` |
| `V010__shared_lookups.sql` | creates `allergens`; creates `aisle_categories`; creates `units`; creates `cuisines`; creates `categories`; creates `tags` |
| `V101__users_auth.sql` | creates `users`; creates `user_sessions`; creates `one_time_tokens`; creates `login_attempts` |
| `V102__audit_and_suspensions.sql` | creates `audit_logs`; creates `user_suspensions`; function and trigger that make `audit_logs` append-only |
| `V103__auth_schema_updates.sql` | creates `blocked_emails`; creates `password_check_failures`; adds `users.pending_role_notice_from`, `user_sessions.previous_token_hash`, `rotated_at`, `reauthenticated_at`; replaces `login_attempts.email_normalized` by `email_hash`; adds purpose `ACCOUNT_CLOSURE` to `one_time_tokens` |
| `V104__auth_mail.sql` | creates `email_send_requests`; creates `email_outbox` |
| `V105__reauth_email_link.sql` | adds `one_time_tokens.session_id`; adds purpose `REAUTH_EMAIL` to `one_time_tokens` and `email_send_requests` |
| `V201__ingredients.sql` | creates `ingredients`; creates `ingredient_allergens` |
| `V202__recipes.sql` | creates `recipes`; creates `recipe_ingredients`; creates `recipe_steps`; creates `recipe_media`; creates `recipe_tags` |
| `V203__recipe_revisions_history.sql` | creates `recipe_revisions`; creates `recipe_status_history` |
| `V204__recipe_search_vector.sql` | function `f_recipe_search_vector`; fills `recipes.search_vector` of published recipes |
| `V205__recipe_client_draft_id.sql` | adds `recipes.client_draft_id` and its unique index |
| `V210__dietary_profiles.sql` | creates `user_allergens`; creates `user_excluded_ingredients`; creates `user_preferred_cuisines` |
| `V211__profile_schema_updates.sql` | creates `dietary_notices`; creates `profile_write_requests`; adds `users.bio`, `profile_version`, `dietary_version`; tightens the range of `max_cook_time_minutes` to 10–240; seeds `allergens` |
| `V301__meal_plans.sql` | creates `meal_plans`; creates `meal_plan_items` |
| `V302__ai_requests_embeddings.sql` | creates `recipe_embeddings`; creates `ai_requests` |
| `V303__recipe_nutrition.sql` | creates `recipe_nutrition` |
| `V304__meal_plan_items_multi.sql` | adds `meal_plan_items.position` and replaces the unique key by a deferrable one that includes it |
| `V305__ai_requests_request_id.sql` | adds `ai_requests.request_id` and an index |
| `V401__shopping_lists.sql` | creates `shopping_lists`; creates `shopping_list_items`; creates `shopping_list_item_sources`; creates `user_aisle_preferences` |
| `V402__shopping_list_seed_lookups.sql` | seeds `aisle_categories` and `units` |
| `V403__fix_seed_lookup_sequences.sql` | repairs the identity sequences after the explicit ids of V402 |
| `V501__community.sql` | creates `reviews`; creates `cooksnaps`; creates `review_helpful_votes`; creates `reports` |
| `V503__admin.sql` | creates `moderation_actions`; adds `ingredients.is_active`, `recipes.view_count`, the featured-position range check, duplicate-report guards and open-report indexes on `reports`, and forensic indexes on `audit_logs` and `user_suspensions` |
| `R__seed_recipe_taxonomy.sql` | seeds `cuisines` and `tags` (repeatable, idempotent) |

The `migrate` container (`docker compose run --rm migrate`) applies the same files with `FLYWAY_OUT_OF_ORDER=true`; `app` applies them at startup.

---

## 9. Added After the Baseline: `080` Collections (`V502`)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

Spec `080` (bookmarks and custom collections) was merged with PR #134 after the baseline `4fc9622` of this file. `V502__collections.sql` creates two tables, so `main` now has **46 tables**. They are not in the 44-table list of Section 2 and appear in no diagram of this file. The meal planner reaches the feature through the port `CollectionRecipePort` (`architecture.md`, Section 5.6).

| Table | Columns and constraints (from `V502__collections.sql`) | Notes |
| :--- | :--- | :--- |
| `collections` | `id` PK identity; `user_id` FK to `users` ON DELETE CASCADE; `name VARCHAR(50)` with `CHECK (char_length(btrim(name)) BETWEEN 1 AND 50)`; `is_default BOOLEAN` default `false`; `created_at`, `updated_at TIMESTAMPTZ`. `UNIQUE (user_id, name)`; unique index on `(user_id, lower(btrim(name)))`; unique index on `(user_id) WHERE is_default`; index `(user_id, updated_at DESC)`. | The default list ("Đã lưu") holds every saved recipe; the limits 1,000 / 50 / 500 are enforced by `com.wikicook.collection`, not by the database. |
| `collection_recipes` | PK `(collection_id, recipe_id)`; `collection_id` FK to `collections` ON DELETE CASCADE; `recipe_id` FK to `recipes` ON DELETE CASCADE; `recipe_name VARCHAR(100)` (title when saved); `added_at TIMESTAMPTZ`. Indexes on `(recipe_id)` and `(collection_id, added_at DESC, recipe_id DESC)`. | An `ARCHIVED` or removed recipe stays in the collection and is shown with its saved title as unavailable. |

--- | :--- | :--- |
| `collections` | `id` PK; `user_id` FK to `users` ON DELETE CASCADE; `name VARCHAR(60)`; `is_default BOOLEAN` (the default collection is the bookmark list); `UNIQUE (user_id, name)`; `UNIQUE (user_id) WHERE is_default`. | From the draft of 2026-10-18. Final DDL comes with the 080 migration. |
| `collection_recipes` | PK `(collection_id, recipe_id)`; `collection_id` FK to `collections` ON DELETE CASCADE; `recipe_id` FK to `recipes` ON DELETE CASCADE; `added_at TIMESTAMPTZ`. An `ARCHIVED` recipe stays in the collection and is shown as unavailable. | `TBC` when PR #134 is merged: column names and the migration number. |

---

## 10. Scraped Data Import
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

`tools/angingon-scraper/import.sh` loads `data/recipes.jsonl` through `tools/angingon-scraper/import.sql` in one transaction. It is re-runnable: a recipe whose `source_url` exists is skipped. What the script really does, as read from the SQL:

| Step | Result in the schema |
| :--- | :--- |
| Mapping files | `mappings/units.csv` (raw unit to `units.code`) and `mappings/categories.csv` (category to `categories`, meal flags, `skip`). A missing unit or category aborts the import. **There is no `mappings/ingredients.csv`.** |
| Lookups | Inserts the six aisles, 26 units (`ON CONFLICT (code) DO NOTHING`), the cuisine "Việt Nam" and the categories of `categories.csv`. |
| Author | Creates the system account `system@wikicook.local` (`is_system = true`, role `ADMINISTRATOR`) as `recipes.author_id`. |
| Ingredients | One `APPROVED` row per normalized name with **`kind = 'OTHER'`** and no `ingredient_allergens`. The script itself warns that diet and allergen filters must not trust these rows until an ingredient mapping exists. |
| Recipes | `recipes` as `PUBLISHED` with `last_wizard_step = 6`, `source_name`, `source_url`, `imported_at`, `published_at = now()`; a recipe whose servings are outside 1–50 is imported as `DRAFT`. Difficulty `Dễ`, `Trung bình`, `Khó` becomes `EASY`, `MEDIUM`, `HARD`. |
| Parts | `recipe_ingredients` (unit by `units.csv`, otherwise `to_taste`), `recipe_steps`, `recipe_media` (`COVER` and `STEP` with `external_url`). |

The import does not write `search_vector`, `recipe_embeddings` or `recipe_nutrition`; the search vector of imported recipes comes from `V204` (existing rows) or from `RecipeSearchIndexFacade`, and embeddings from the nightly reconcile job of `aiplanner`.

---

## 11. Findings: Schema Versus Earlier Documents and Code
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

Recorded for the review of `SCRUM-110`; none was changed (this task edits documents only).

| # | Finding | Evidence |
| :-: | :--- | :--- |
| 1 | The design draft counted 39 tables and several that do not exist on `main` (`collections`, `collection_recipes`) and missed seven that do: `blocked_emails`, `password_check_failures`, `email_send_requests`, `email_outbox`, `dietary_notices`, `profile_write_requests`, `review_helpful_votes`. The baseline of this file lists 44; `V502` later added the two tables, now in Section 9. | Sections 2 and 9 |
| 2 | The draft placed `reports`, `moderation_actions`, `user_suspensions` and `audit_logs` in `V503`. Really: `audit_logs` and `user_suspensions` are in `V102`, `reports` in `V501`, and only `moderation_actions` (plus columns and indexes) in `V503`. It also named `V302__ai.sql` and `V502__collections.sql`; the real files are `V302__ai_requests_embeddings.sql`, `V303__recipe_nutrition.sql` and no `V502` exists. | Section 8 |
| 3 | `email_outbox` is written (`AccountAdminService`, `SignInThrottle`, `SuspensionExpiryJob`) but no class reads it to send a mail, and `resources/mail/` has no template for its five templates. Queued rows stay unsent. | `auth/service/AccountAdminService.java`, `auth/job/SuspensionExpiryJob.java` |
| 4 | Imported ingredients have `kind = 'OTHER'` and no allergen rows, so the vegetarian, vegan and allergen filters (`common.diet.DietRuleSql`) cannot exclude them correctly for scraped recipes until a mapping is loaded. | `tools/angingon-scraper/import.sql` |
| 5 | The same unit exists twice under different codes when both sources run: `V402` inserts `qua` (name "quả") and the importer inserts `trai` (name "quả"). | `V402__shopping_list_seed_lookups.sql`, `import.sql` |
| 6 | The comment of `V010` refers to a file `R__seed_lookups.sql` that does not exist. Allergens are seeded in `V211`, aisles and units in `V402`, cuisines and tags in `R__seed_recipe_taxonomy.sql`, categories only by the importer. | `V010__shared_lookups.sql` |
| 7 | `recipe_nutrition` exists without a writer on `main` (spec 090 is open as PR #143). | Section 4.7 |
| 8 | Three indexes of `V503` (`idx_audit_logs_actor`, `idx_audit_logs_action`, `idx_user_suspensions_user_history`) are created inside a `DO` block guarded by `to_regclass`, so they exist only when the tables exist. On a normal database they are present. | `V503__admin.sql` |

---

## Revision History
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14) | Edited by: Nguyễn Thành Dự (ThanhDu14), original draft of 2026-10-18*

| Version | Date | Task | Baseline | Change |
| :---: | :---: | :---: | :---: | :--- |
| 0.1 | 2026-10-18 | draft | `da96106` (added to the repository 2026-10-22) | Abbreviated design of the schema of all twelve specs (in Vietnamese). |
| 1.0 (final) | 2026-12-09 | `SCRUM-110` | `4fc9622` | Rewritten in English from the migrations `V001` to `V503`: 44 tables with columns, constraints, indexes, foreign keys and enumerations; ERD per area; objects other than tables; seed data; migration order; the `080` tables added by `V502` after the baseline (Section 9); import behaviour; findings. |

