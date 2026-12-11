# Data Model: Recipe Bookmarks & Custom Collections (080)

**Migration**: `src/backend/wikicook-db/src/main/resources/db/migration/V502__collections.sql` | **Reference**: `full-schema.md` §4.2, §6.2

```mermaid
erDiagram
    users ||--o{ collections : "owns (CASCADE)"
    collections ||--o{ collection_recipes : "contains (CASCADE)"
    recipes ||--o{ collection_recipes : "saved as (CASCADE)"
    collections { bigint id PK
        bigint user_id FK
        varchar name "1-50, unique per user ignoring case"
        boolean is_default "Đã lưu: exactly one per user"
        timestamptz created_at
        timestamptz updated_at }
    collection_recipes { bigint collection_id PK,FK
        bigint recipe_id PK,FK
        varchar recipe_name "title when saved (FR-020)"
        timestamptz added_at }
```

## `collections`

| Column | Type | Rule |
|---|---|---|
| `id` | `BIGINT GENERATED ALWAYS AS IDENTITY` PK | |
| `user_id` | `BIGINT NOT NULL` → `users(id) ON DELETE CASCADE` | account deletion removes everything (spec 011) |
| `name` | `VARCHAR(50) NOT NULL` | `CHECK (char_length(btrim(name)) BETWEEN 1 AND 50)` |
| `is_default` | `BOOLEAN NOT NULL DEFAULT false` | the built-in "Đã lưu" |
| `created_at`, `updated_at` | `TIMESTAMPTZ NOT NULL DEFAULT now()` | `updated_at` bumped on rename and on every item change (list order "most recently updated") |

Constraints / indexes
- `uq_collections_user_name UNIQUE (user_id, name)` — as in `full-schema.md`.
- `uq_collections_user_lname UNIQUE (user_id, lower(btrim(name)))` — case-insensitive rule of FR-015; also reserves "Đã lưu" because the default row is in the same index.
- `uq_collections_default UNIQUE (user_id) WHERE is_default` — exactly one default list; makes lazy creation race-safe.
- `idx_collections_user_updated (user_id, updated_at DESC)`.
- `chk_collections_default_name`: **not** added — the service owns the default name (TA-1 may change it).

## `collection_recipes`

| Column | Type | Rule |
|---|---|---|
| `collection_id` | `BIGINT NOT NULL` → `collections(id) ON DELETE CASCADE` | deleting a collection deletes only its items (FR-016) |
| `recipe_id` | `BIGINT NOT NULL` → `recipes(id) ON DELETE CASCADE` | |
| `recipe_name` | `VARCHAR(100) NOT NULL` | copy of `recipes.title` at save time; shown when the recipe is unavailable |
| `added_at` | `TIMESTAMPTZ NOT NULL DEFAULT now()` | sort "Mới thêm" |

- `PRIMARY KEY (collection_id, recipe_id)` — a recipe appears once per list (FR-010).
- `idx_collection_recipes_recipe (recipe_id)` — FK cascade and "which lists hold this recipe".
- `idx_collection_recipes_added (collection_id, added_at DESC, recipe_id DESC)` — page 1 of any list.

## Rules that are **not** in the schema (enforced in `SavedRecipeService`, covered by `InvariantIT`)

| Rule | Where | Test |
|---|---|---|
| item in a collection ⇒ same recipe in the default list (FR-005, NFR-007, SC-008) | add / set / restore write the default row first | `InvariantIT` |
| removing from the default list removes from all the user's collections | same transaction | `UnsaveIT` |
| ≤ 1,000 items in default, ≤ 500 per collection, ≤ 50 non-default collections (FR-011) | counted under the per-user lock (research R3) | `LimitsIT` (1,001st / 51st / 501st) |
| only `PUBLISHED` recipes can be newly saved (FR-009); `restore` is exempt | service | `SaveIT`, `RestoreIT` |
| default list cannot be renamed or deleted | service → `DEFAULT_COLLECTION_IMMUTABLE` | `CollectionCrudIT` |

## Availability (read side)

`available = (recipes.status = 'PUBLISHED')`. Unavailable items are returned with `recipeName` only (no photo, no card fields) and keep their
sort position. Counts include unavailable items; the 4-photo preview uses available ones only (spec US5-8).
