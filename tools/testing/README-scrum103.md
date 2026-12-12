# SCRUM-103 isolated execution

These helpers execute the reviewed UC-031-01 cases against real main frontend/API/PostgreSQL with a **local Gemini-shaped stub**. The `live` transport setting selects the HTTP adapter; its URL points to `stub:9000` and its key is a dummy. No real Gemini request, live AI accuracy, production-nginx security result or final RC acceptance is implied.

Use source whose backend/frontend match `209e376`, Docker, Node/frontend dependencies, Python 3 and Chromium. Run from the repository root. Ports 15175, 18080, 18025 and 19090 must be free. Only the `wikicook-s103-07` project and its disposable volumes are touched. Helpers do not read the shared `.env`. Private credentials/configuration are generated under `/tmp/wikicook-s103-run`; never commit or share that directory. Do not reuse these scripts against shared/demo data.

```sh
docker build -t wikicook-s103-main:209e376 src/backend
S103_DISPOSABLE=YES python tools/testing/scrum103-stack.py up
S103_DISPOSABLE=YES python tools/testing/scrum103-stack.py setup base
# Separate terminal, with dependencies installed in src/frontend:
cd src/frontend
VITE_API_PROXY_TARGET=http://127.0.0.1:18080 npx vite --host 127.0.0.1 --port 15175 --strictPort
# Back at the repository root; execute the base cases in the script's controlled order:
S103_DISPOSABLE=YES S103_CASES=01,03,06,08,09,07,12,13,11 S103_RUN_LABEL=my-base-run node tools/testing/scrum103-browser.cjs
```

For the small-catalogue cases, save the base manifest first, destroy **only** this disposable project, then recreate it and apply the small fixture:

```sh
S103_DISPOSABLE=YES python tools/testing/scrum103-stack.py down
S103_DISPOSABLE=YES python tools/testing/scrum103-stack.py up
S103_DISPOSABLE=YES python tools/testing/scrum103-stack.py setup small
S103_DISPOSABLE=YES S103_CASES=10,05 S103_RUN_LABEL=my-small-run node tools/testing/scrum103-browser.cjs
S103_DISPOSABLE=YES python tools/testing/scrum103-stack.py down
```

`S103_CASES` filters cases but preserves script order. The base sequence must begin with an empty fixture week. Case 12 persists dishes; subsequent cases use remaining empty slots. Case 11 deliberately fills the five-count rolling window through real local-stub generations, then uses the browser to add a manual dish. Case 10 temporarily inserts explicitly marked synthetic quota rows and removes them afterward. Case 13 uses role-separated synthetic accounts, configures the fixture recipe's breakfast flags in SQL before publishing, then uses the actual submit/approve endpoints and observes publication embedding/candidate eligibility. Its deterministic embeddings are stub data, never live-provider accuracy evidence. Case 07 intentionally waits for the unchanged 60-second timeout and observes the late-response window.

Results and screenshots are written to `docs/test/evidence/scrum-103-2026-12-07/`; choose a unique run label and preserve earlier runs. The helper records failed assertions for review; inspect whether they demonstrate an application failure or an invalid harness/precondition before filing a Bug. Do not silently replace a failed valid application run. The 07/12 ledger retains invalid harness attempts separately. Cases 02/14 need approved live provider configuration; case 04 needs its date/clock precondition and is not executed by these helpers. Each real application Fail requires a Jira Bug and retest evidence.

After retaining redacted evidence, remove the private run directory and stop the dedicated Vite process. Do not remove other containers, volumes or credentials. For real provider execution use a separately approved configuration; these helpers intentionally stay on the local stub.
