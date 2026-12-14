# SCRUM-103 case 04 — disposable real API, mock provider, fixed clock
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), 11/12 correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Execution report: [09/12/2026](../../../docs/test/scrum-103-case04-2026-12-09.md).
The baseline application is main `4fc9622464831208b423b7f9aecd594978723aa3`.
The only runtime addition is an external test-only `@Primary Clock` bean. It is
not compiled into the application or frontend images and does not change the host clock.

Browser `Date` and the injected backend clock are both fixed at
`2026-12-09T04:00:00Z` (11:00 ICT Wednesday). Browser timers still run.
PostgreSQL, container log timestamps and Mailpit retain wall time. Only the application
services that inject `Clock` use the fixed instant. This is a clock-controlled test,
not the unmodified production runtime or a final RC sign-off.

Use a fresh project and volume, the exact baseline application images, JDK 17+
(`javac` / `jar`), Docker Compose, Python 3 and frontend Node 22 dependencies.
The template uses loopback ports 13004 / 18004 / 18024 and private internal DB.
It contains placeholders, not the credentials used for the recorded run.

## Reproduce
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), 11/12 correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Run from the repository root. If the cached images are unavailable, build from a
clean checkout of the baseline SHA; the revision label alone is not proof of contents:

```bash
docker build --label org.opencontainers.image.revision=4fc9622464831208b423b7f9aecd594978723aa3 -t wikicook-s94-retest-app:4fc9622 src/backend
docker build --label org.opencontainers.image.revision=4fc9622464831208b423b7f9aecd594978723aa3 -t wikicook-s94-retest-web:4fc9622 src/frontend
```

Build the external harness against libraries extracted from that application image:

```bash
export S103_CASE04_RUNTIME="$(mktemp -d /tmp/wikicook-s103-case04.XXXXXX)"
chmod 700 "$S103_CASE04_RUNTIME"
case04_extract=$(docker create wikicook-s94-retest-app:4fc9622)
docker cp "$case04_extract:/app/BOOT-INF/lib" "$S103_CASE04_RUNTIME/lib"
docker rm "$case04_extract"
mkdir "$S103_CASE04_RUNTIME/classes"
javac -cp "$S103_CASE04_RUNTIME/lib/*" -d "$S103_CASE04_RUNTIME/classes" tools/testing/scrum103-case04/FixedClockConfig.java
jar --create --file "$S103_CASE04_RUNTIME/clock.jar" -C "$S103_CASE04_RUNTIME/classes" .
```

Generate a private, resolved Compose file without printing secrets:

```bash
python3 - <<'PY'
import json, os, secrets
from pathlib import Path
runtime = Path(os.environ['S103_CASE04_RUNTIME'])
p = Path('tools/testing/scrum103-case04/compose.template.json')
text = p.read_text()
for key in ['S103_DATABASE_PASSWORD', 'S103_JWT_SECRET', 'S103_EMAIL_HASH_KEY']:
    text = text.replace('${' + key + ':?set a disposable test value}', secrets.token_hex(32))
text = text.replace('${S103_CLOCK_JAR:?set absolute path to compiled test-only jar}', str(runtime / 'clock.jar'))
resolved = runtime / 'compose.json'
with open(resolved, 'w', opener=lambda path, flags: os.open(path, flags, 0o600)) as handle:
    json.dump(json.loads(text), handle, indent=2)
PY
docker compose -f "$S103_CASE04_RUNTIME/compose.json" up -d --wait --wait-timeout 180
docker compose -f "$S103_CASE04_RUNTIME/compose.json" logs app | rg 'SCRUM103_CASE04_FIXED_CLOCK='
export S103_CASE04_DISPOSABLE=YES
python3 tools/testing/scrum103-case04/prepare_member.py
```

The registration/verification uses the real API and isolated Mailpit. The helper
applies the unchanged approved base SQL, which refuses existing published recipes.
The fixture's manually occupied Monday lunch belongs to **next week according to
DB wall time**, not the fixed-clock current week. Confirm the current week has
14 eligible empty slots; a non-fresh stack is not a valid run of this case.

```bash
cd src/frontend
npm ci --no-audit --no-fund
npx playwright install chromium
S103_CASE04_CREDENTIALS="$S103_CASE04_RUNTIME/credentials.json" \
E2E_BASE_URL=http://127.0.0.1:13004 \
npx playwright test -c playwright.stack.config.ts ai-planner-case04 --trace off \
  --output="$S103_CASE04_RUNTIME/browser-results"
```

Run with `S103_CASE04_DISPOSABLE=YES` exported. The test is skipped in normal runs.
It uses real options/generation responses; it does not intercept planner HTTP.
The helper was retained from the preparation workflow; the recorded preparation
used equivalent Python `requests` calls, not this subsequently extracted helper.

Assertions cover the 14 eligible slots, hidden past days, rejected past/cutoff/past-week
API attempts without quota loss, two generated Wednesday lunch/dinner items,
and empty previous-week options plus absence of the AI button. Breakfast is a
shared meal chip for all selected days (FR-003); it is not a per-day disabled control.
The test deselects it for the Wednesday-only UI request and separately checks that
an explicit Wednesday-breakfast API request is refused.

The built-in `mock` client returns `{}`. Generation retries the mock then falls
back to `AUTO` / `AUTO_NO_AI`. `called_llm=true` means the local mock interface was
called, not that a provider was contacted. This is sufficient for case 04 temporal
eligibility; it does not validate live quality, AI-mode success or cases 02/14.

## Cleanup
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Thành Dự (ThanhDu14), 11/12 correction pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

After copying only sanitized JSON/logs/PNGs into a **new** evidence directory:

```bash
docker compose -f "$S103_CASE04_RUNTIME/compose.json" down -v --remove-orphans
rm -rf -- "$S103_CASE04_RUNTIME"
```

Do not change the 07/12 evidence or the original execution branch in PR #146.
Do not add cross-build pass counts as a single complete-suite result.
