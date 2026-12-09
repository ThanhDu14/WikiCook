# Quickstart: 080 Bookmarks & Collections

**Requires**: Docker Desktop running, repo root, branch `feature/SCRUM-99-bookmark-collection`.

## 1. Run everything from the root Compose (clean seed)

```powershell
docker compose down -v          # clean volumes = clean seed
docker compose up -d --build    # postgres + app (Flyway runs V001…V502/V503) + frontend
docker compose ps               # wait until the app is healthy
```

Open the web address printed by Compose, sign in with a seeded member (see `docs/` seed notes / the dev account used in the 010 quickstart).

## 2. Manual smoke (maps to the 080 rows of Chung's smoke checklist)

| # | Steps | Expected |
|---|---|---|
| S1 | Sign in → open a recipe → tap the save icon | icon filled at once, toast "Đã lưu công thức" |
| S2 | Open "Bộ sưu tập của tôi" (menu → Đã lưu) | "Đã lưu" lists the recipe |
| S3 | Tap "Thêm vào bộ sưu tập" → "Tạo bộ sưu tập mới" "Món chay" → confirm | recipe in "Món chay" and in "Đã lưu" |
| S4 | Rename "Món chay" → "Món chay cuối tuần"; create the same name again | rename OK; duplicate refused "Bạn đã có bộ sưu tập tên này" |
| S5 | `docker compose restart app` → reload the page | everything above still there (SC-004) |
| S6 | Delete the collection | recipe still in "Đã lưu" |
| S7 | Sign out → tap a save icon | sent to sign-in, returned, recipe saved |

## 3. API check (replace `$T` with a member access token)

```powershell
$h = @{ Authorization = "Bearer $T" }
Invoke-RestMethod -Headers $h -Method Put    http://localhost:8080/api/v1/saved-recipes/1
Invoke-RestMethod -Headers $h               http://localhost:8080/api/v1/collections
Invoke-RestMethod -Headers $h -Method Delete http://localhost:8080/api/v1/saved-recipes/1   # snapshot for undo
```

Another user's collection id must answer `404 COLLECTION_NOT_FOUND`, the same as an unknown id.

## 4. Automated

```powershell
# backend (PowerShell, from the junction; Docker must be on)
Set-Location D:\wk\src\backend
mvn -B -ntp -pl wikicook-app -am verify '-Dtest=com.wikicook.collection.**.*Test' '-Dit.test=com.wikicook.collection.**.*IT' '-Dsurefire.failIfNoSpecifiedTests=false' '-Dfailsafe.failIfNoSpecifiedTests=false' '-DfailIfNoTests=false' '-Djacoco.skip=true'
# frontend (real path, not the junction)
Set-Location "D:\HK1_Năm 3\Nhập môn CNPM\Đồ án\WikiCook\src\frontend"
npx vitest run src/features/collections
```

Media is local (`MediaStorage` volume); no S3/CloudFront is involved. Recipe covers come from `recipe_media`.
