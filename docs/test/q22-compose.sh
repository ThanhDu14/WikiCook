#!/usr/bin/env bash
# Quickstart 011 Q22 on the Docker Compose stack (run from the repo root; stack up from clean data).
# Exit code: 0 only when every assertion passed; 1 when any assertion failed; 2 when a prerequisite or a
# setup step failed (the run is then not a valid result). Self-test: docs/test/q22-compose-selftest.sh.
set -euo pipefail
die() { echo "SETUP ERROR: $*" >&2; exit 2; }
for c in docker curl python; do command -v "$c" >/dev/null 2>&1 || die "missing prerequisite: $c"; done
docker compose exec -T db true >/dev/null 2>&1 || die "Docker Compose stack is not up (db service unreachable)"
B=http://localhost:3000/api/v1
PASS=0; FAIL=0
Q() { docker compose exec -T db psql -U wikicook -d wikicook -At -c "$1"; }
ok() { if [ "$2" = "$3" ]; then echo "PASS $1"; PASS=$((PASS+1)); else echo "FAIL $1 (got '$2', want '$3')"; FAIL=$((FAIL+1)); fi; }
code() { curl -s -o /dev/null -w '%{http_code}' "$@" || echo 000; }
J='Content-Type: application/json'; C='X-WikiCook-Client: web'
PW='Current-pass-1'
reg() { curl -s -o /dev/null -w '%{http_code}' -X POST $B/auth/register -H "$J" -H "$C" -d "{\"displayName\":\"$2\",\"email\":\"$1\",\"password\":\"$PW\",\"confirmPassword\":\"$PW\"}"; }
login() { curl -s -X POST $B/auth/login -H "$J" -H "$C" -d "{\"email\":\"$1\",\"password\":\"$PW\",\"rememberMe\":false}" | python -c "import sys,json;print(json.load(sys.stdin)['accessToken'])"; }

U=q22-target@test.wikicook.local; V=q22-other@test.wikicook.local
[ "$(reg $U "Nguoi Xoa")" = 201 ] || die "cannot register $U"
[ "$(reg $V "Nguoi Khac")" = 201 ] || die "cannot register $V"
Q "UPDATE users SET email_verified_at = now() WHERE email IN ('$U','$V')" >/dev/null
UID_=$(Q "SELECT id FROM users WHERE email='$U'"); VID=$(Q "SELECT id FROM users WHERE email='$V'")
[ -n "$UID_" ] && [ -n "$VID" ] || die "users were not created"
TA=$(login $U); TB=$(login $U); TV=$(login $V)
[ -n "$TA" ] && [ -n "$TB" ] && [ -n "$TV" ] || die "sign in failed"

Q "INSERT INTO cuisines (id,name,slug) OVERRIDING SYSTEM VALUE SELECT 9001,'Q22 cuisine','q22-cuisine' WHERE NOT EXISTS (SELECT 1 FROM cuisines)" >/dev/null
Q "INSERT INTO categories (id,name,slug) OVERRIDING SYSTEM VALUE SELECT 9001,'Q22 category','q22-category' WHERE NOT EXISTS (SELECT 1 FROM categories)" >/dev/null
CU=$(Q "SELECT id FROM cuisines LIMIT 1"); CA=$(Q "SELECT id FROM categories LIMIT 1")
rec() { # status author title
  Q "INSERT INTO recipes (author_id,title,description,cuisine_id,category_id,difficulty,prep_time_minutes,cook_time_minutes,servings,status,published_at,submitted_at,rating_avg,review_count) VALUES ($2,'$3','Q22 seed',$CU,$CA,'EASY',5,10,2,'$1',CASE WHEN '$1' IN ('PUBLISHED','ARCHIVED') THEN now() END,CASE WHEN '$1'='PENDING' THEN now() END,0,0) RETURNING id" | head -1
}
R_PUB=$(rec PUBLISHED $UID_ 'Q22 published'); R_ARC=$(rec ARCHIVED $UID_ 'Q22 archived'); R_DRAFT=$(rec DRAFT $UID_ 'Q22 draft'); R_PEND=$(rec PENDING $UID_ 'Q22 pending')
R_V=$(rec PUBLISHED $VID 'Q22 recipe of other')
[ -n "$R_PUB" ] && [ -n "$R_ARC" ] && [ -n "$R_DRAFT" ] && [ -n "$R_PEND" ] && [ -n "$R_V" ] || die "recipes were not seeded"
Q "INSERT INTO recipe_revisions (recipe_id,status,content) VALUES ($R_PUB,'DRAFT','{}'::jsonb)" >/dev/null

# reviews on the other person's recipe: one by U (4 stars) with a cooksnap, one by V; the average is fixed at 5.00 / 2 and must not move
Q "UPDATE recipes SET rating_avg=5.00, review_count=2 WHERE id=$R_V" >/dev/null
RV_U=$(Q "INSERT INTO reviews (recipe_id,user_id,rating,comment) VALUES ($R_V,$UID_,4,'q22 review') RETURNING id" | head -1)
RV_V=$(Q "INSERT INTO reviews (recipe_id,user_id,rating,comment) VALUES ($R_V,$VID,5,'q22 other review') RETURNING id" | head -1)
docker compose exec -T app sh -c 'mkdir -p /var/lib/wikicook/media/cooksnaps /var/lib/wikicook/media/avatars; printf "\211PNG\r\n\032\n" > /var/lib/wikicook/media/cooksnaps/q22_user.png; printf "\211PNG\r\n\032\n" > /var/lib/wikicook/media/cooksnaps/q22_other.png; printf "\377\330\377\340q22" > /var/lib/wikicook/media/avatars/q22-avatar.jpg'
Q "INSERT INTO cooksnaps (recipe_id,review_id,user_id,storage_key,content_type,size_bytes) VALUES ($R_V,$RV_U,$UID_,'q22_user.png','image/png',8)" >/dev/null
Q "INSERT INTO cooksnaps (recipe_id,review_id,user_id,storage_key,content_type,size_bytes) VALUES ($R_V,$RV_V,$VID,'q22_other.png','image/png',8)" >/dev/null
Q "UPDATE users SET avatar_storage_key='avatars/q22-avatar.jpg', diet_type='VEGETARIAN' WHERE id=$UID_" >/dev/null
Q "INSERT INTO user_allergens (user_id,allergen_id) VALUES ($UID_,1),($UID_,2)" >/dev/null
Q "INSERT INTO meal_plans (user_id,week_start) VALUES ($UID_, date '2026-12-07')" >/dev/null
Q "INSERT INTO shopping_lists (user_id,status) VALUES ($UID_,'ACTIVE')" >/dev/null

echo "--- before"
ok "other cooksnap served" "$(code $B/media/cooksnaps/q22_other.png)" 200
ok "avatar row set" "$(Q "SELECT avatar_storage_key IS NOT NULL FROM users WHERE id=$UID_")" t

echo "--- delete (password re-authentication, then DELETE)"
ok "reauthenticate" "$(code -X POST $B/auth/reauthenticate -H "Authorization: Bearer $TA" -H "$J" -H "$C" -d "{\"password\":\"$PW\"}")" 204
ok "POST /me/deletion" "$(code -X POST $B/me/deletion -H "Authorization: Bearer $TA" -H "$J" -d '{"confirmation":"DELETE"}')" 204

echo "--- after"
ok "user gone" "$(Q "SELECT count(*) FROM users WHERE id=$UID_")" 0
ok "second session is 401" "$(code $B/auth/me -H "Authorization: Bearer $TB")" 401
ok "sign in fails" "$(code -X POST $B/auth/login -H "$J" -H "$C" -d "{\"email\":\"$U\",\"password\":\"$PW\",\"rememberMe\":false}")" 401
ok "PUBLISHED stays, author NULL" "$(Q "SELECT status||':'||coalesce(author_id::text,'null') FROM recipes WHERE id=$R_PUB")" "PUBLISHED:null"
ok "ARCHIVED stays, author NULL" "$(Q "SELECT status||':'||coalesce(author_id::text,'null') FROM recipes WHERE id=$R_ARC")" "ARCHIVED:null"
ok "DRAFT gone" "$(Q "SELECT count(*) FROM recipes WHERE id=$R_DRAFT")" 0
ok "PENDING gone" "$(Q "SELECT count(*) FROM recipes WHERE id=$R_PEND")" 0
ok "open revision of the kept recipe gone" "$(Q "SELECT count(*) FROM recipe_revisions WHERE recipe_id=$R_PUB")" 0
ok "review stays anonymous, 4 stars" "$(Q "SELECT coalesce(user_id::text,'null')||':'||rating FROM reviews WHERE id=$RV_U")" "null:4"
ok "rating_avg and review_count unchanged" "$(Q "SELECT rating_avg||'/'||review_count FROM recipes WHERE id=$R_V")" "5.00/2"
ok "cooksnap row of the user gone" "$(Q "SELECT count(*) FROM cooksnaps WHERE storage_key='q22_user.png'")" 0
ok "cooksnap file of the user gone" "$(docker compose exec -T app sh -c 'test -e /var/lib/wikicook/media/cooksnaps/q22_user.png && echo there || echo gone' | tr -d '\r')" gone
ok "avatar file gone" "$(docker compose exec -T app sh -c 'test -e /var/lib/wikicook/media/avatars/q22-avatar.jpg && echo there || echo gone' | tr -d '\r')" gone
ok "other cooksnap row stays" "$(Q "SELECT count(*) FROM cooksnaps WHERE storage_key='q22_other.png'")" 1
ok "other cooksnap still served" "$(code $B/media/cooksnaps/q22_other.png)" 200
ok "allergens gone" "$(Q "SELECT count(*) FROM user_allergens WHERE user_id=$UID_")" 0
ok "meal plan gone" "$(Q "SELECT count(*) FROM meal_plans WHERE user_id=$UID_")" 0
ok "shopping list gone" "$(Q "SELECT count(*) FROM shopping_lists WHERE user_id=$UID_")" 0
ok "audit ACCOUNT_DELETED once, no email or name in details" "$(Q "SELECT count(*)||':'||bool_and(coalesce(details::text,'') !~ '(@|Nguoi)') FROM audit_logs WHERE action='ACCOUNT_DELETED' AND target_id=$UID_")" "1:true"
ok "no email hash kept (not banned)" "$(Q "SELECT count(*) FROM blocked_emails")" 0
ok "same email registers again" "$(reg $U "Nguoi Moi")" 201
echo "PASS=$PASS FAIL=$FAIL"
[ "$FAIL" -eq 0 ] || exit 1
