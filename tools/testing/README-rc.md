# PA5 release checks
*Prepared and tested by Codex at Lê Quốc Hưng’s request. Pending team review.*

Use a trusted local WikiCook clone with Git, tar, Python 3.10+, Docker Compose v2, Node 22 and Chromium for the locked Playwright version. Keep the PA4 migration folder separate from the current database. The only bind mount is that SQL directory, read-only, for the upgrade rehearsal. Ports 14674 and 14675 must be available, or change the first with `--port`.

Run from the repository root. Supply the published tag, Dự’s independent full SHA and the path to the extracted PA4 migration directory. The output folder must be new.

```bash
set -eu
git fetch origin --tags
npm ci --prefix src/frontend
(cd src/frontend && npx playwright install chromium)
python3 tools/testing/test_rc_check.py
python3 tools/testing/rc-check.py --tag "${RC_TAG:?}" --sha "${RC_SHA:?}" \
  --pa4 "${PA4_MIGRATIONS:?}" --out "${NEW_REPORT_DIR:?}"
```

For a local dry run replace `--tag "$RC_TAG"` with `--rehearsal` and use a full local commit SHA. The tool checks the peeled tag on origin and locally before starting Docker in tag mode. It archives the specified commit for image builds. The harness runs from the checkout that invoked it. Check the recorded harness revision, local changes and image IDs. Compare the supplied SHA with CI and the deployment separately. The ancestry flag covers the original #196 head. Squashes or later changes require a code review alongside the behavioral checks.

Each path gets a new random Compose project with private database and media volumes. Only the web proxy and Mailpit publish loopback ports. The backend has only an internal network, an empty provider key and built-in mock clients. A counted attempt or a recorded call to a mock is not evidence of live provider use. The runner removes its own project and volumes in a finally block. Docker image and build caches may remain. Keep console outputs private.

The new `result.json` records Pass, Fail or Blocked per path. Successful exit covers the automated subset only. The upgrade path checks a V501 synthetic owner, plan ID and week after migration. Both paths require V508 or later and successful sign-in, exercise planner controls and check the shopping-list override. Fresh also verifies the editor, moderator, revision, rejection, 360 px layout and private draft access. Compare with the [rehearsal report](../../docs/test/rc-mock-2026-12-18.md) for additional manual or separate tests. Investigate the first failure before retrying in a new directory.

## Planner observations for 02 and 14

The runner never enables live mode. Prepare an empty record with the command below. Use a private folder. An authorized observer can later enter only booleans from [the test cases](../../docs/test/test-cases.md). Keep missing observations null. Never store a key, request payload or user identifier in this record.

```bash
python3 tools/testing/planner-observations.py --template > "${NEW_REPORT_DIR:?}/observations.json"
python3 tools/testing/planner-observations.py "$NEW_REPORT_DIR/observations.json"
```

The offline checker cannot contact a provider. An unconfirmed live run or an incomplete record stays Blocked. A negative observation on a confirmed run yields Fail. Complete positive evidence needs reviewer approval. The checker cannot mark either case Pass.
