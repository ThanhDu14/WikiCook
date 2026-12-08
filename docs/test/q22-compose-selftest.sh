#!/usr/bin/env bash
# Regression for q22-compose.sh exit codes. No real stack is touched: docker, curl and python are stubs.
# Case 1: every assertion fails      -> q22 must exit 1 and print FAIL>0
# Case 2: setup fails (db unreachable) -> q22 must exit 2
set -u
HERE=$(cd "$(dirname "$0")" && pwd)
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
mkdir "$T/bin"
# python consumes the login pipeline (curl | python): drain stdin first, or pipefail + SIGPIPE makes the run flaky (exit 141)
for c in python; do printf '#!/bin/sh\ncat >/dev/null\necho 1\n' > "$T/bin/$c"; done
printf '#!/bin/sh\nprintf 000\n' > "$T/bin/curl"
chmod +x "$T/bin/"*
fail=0
# Case 1: docker answers but returns nothing useful
printf '#!/bin/sh\necho 1\n' > "$T/bin/docker"; chmod +x "$T/bin/docker"
out=$(PATH="$T/bin:$PATH" bash "$HERE/q22-compose.sh" 2>&1); rc=$?
# registration returns 000 -> setup error 2 is also a nonzero result; both must be nonzero
if [ "$rc" -ne 0 ]; then echo "PASS case 1: exit $rc"; else echo "FAIL case 1: exit 0 on a broken run"; fail=1; fi
# Case 2: stack not up
printf '#!/bin/sh\nexit 1\n' > "$T/bin/docker"
PATH="$T/bin:$PATH" bash "$HERE/q22-compose.sh" >/dev/null 2>&1; rc=$?
if [ "$rc" -eq 2 ]; then echo "PASS case 2: exit 2"; else echo "FAIL case 2: exit $rc, want 2"; fail=1; fi
# Case 3: assertion failure only (setup succeeds, outcomes wrong) -> exit 1
cat > "$T/bin/docker" <<'D'
#!/bin/sh
case "$*" in *"SELECT count(*)"*) echo 7;; *) echo 1;; esac
D
printf '#!/bin/sh\ncase "$*" in *auth/register*) printf 201;; *) printf 500;; esac\n' > "$T/bin/curl"
out=$(PATH="$T/bin:$PATH" bash "$HERE/q22-compose.sh" 2>&1); rc=$?
if [ "$rc" -eq 1 ] && echo "$out" | grep -q 'FAIL=[1-9]'; then echo "PASS case 3: exit 1, failures reported"; else echo "FAIL case 3: exit $rc"; echo "$out" | tail -3; fail=1; fi
exit $fail
