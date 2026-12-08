"""SCRUM-96 smoke: 060 submit -> 100 moderation, reports and RBAC against a running Compose stack.

Run from any folder after `docker compose up -d db mailpit app` in src/backend with the bootstrap Administrator set:
    SMOKE_ADMIN_EMAIL=... SMOKE_ADMIN_PASSWORD=... python -X utf8 tools/smoke/admin_moderation_smoke.py [out.json]
SMOKE_BASE / SMOKE_MAIL override the app and Mailpit origins. Exit code is 1 when any required case is not PASS.
`python tools/smoke/admin_moderation_smoke.py --self-test` runs the offline regression checks of this script.
It registers three fresh users per run (verified through Mailpit) and leaves its recipes in the database.
"""
import json, os, re, struct, sys, threading, time, traceback, uuid, zlib, urllib.parse, urllib.request, urllib.error

ORIGIN = os.environ.get("SMOKE_BASE", "http://localhost:8080")
BASE = ORIGIN + "/api/v1"
MAIL = os.environ.get("SMOKE_MAIL", "http://localhost:8025") + "/api/v1"
PW = "Smoke@123456"
RUN = uuid.uuid4().hex[:6]
results = []
# T01, T02 and R16 run only on an empty database, so they are not required.
EXPECTED = (["R01", "R02"] + [f"R{i:02d}" for i in range(3, 16)] + [f"F{i:02d}" for i in range(1, 19)]
            + ["P01", "P02", "P03", "P04", "I01", "I02"])


def req(method, path, token=None, body=None, raw=None, ctype=None):
    url = path if path.startswith("http") else BASE + path
    data, headers = None, {}
    if body is not None:
        data, headers["Content-Type"] = json.dumps(body).encode(), "application/json"
    if raw is not None:
        data, headers["Content-Type"] = raw, ctype
    if token:
        headers["Authorization"] = "Bearer " + token
    r = urllib.request.Request(url, data=data, method=method, headers=headers)
    try:
        with urllib.request.urlopen(r) as resp:
            data = resp.read()
            ct = resp.headers.get_content_type()
            if not data:
                return resp.status, None
            if "json" in ct:
                return resp.status, json.loads(data.decode())
            # media (cover URLs) stays bytes; only text is decoded
            return resp.status, data.decode() if ct.startswith("text/") else data
    except urllib.error.HTTPError as e:
        txt = e.read().decode(errors="replace")
        try:
            return e.code, json.loads(txt)
        except ValueError:
            return e.code, txt


def check(cid, name, got, want, note=""):
    ok = got == want if not callable(want) else want(got)
    results.append((cid, name, "PASS" if ok else "FAIL", f"{got}" + (f" | {note}" if note else "")))
    print(("PASS" if ok else "FAIL"), cid, name, got, note)
    return ok


def is_image(body):
    sigs = (b"\x89PNG\r\n\x1a\n", b"\xff\xd8\xff", b"GIF8")
    return isinstance(body, bytes) and (body.startswith(sigs) or (body[:4] == b"RIFF" and body[8:12] == b"WEBP"))


def png():
    raw = b"".join(b"\x00" + b"\xff\x80\x00" * 64 for _ in range(64))
    chunk = lambda t, d: struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 64, 64, 8, 2, 0, 0, 0)) + \
        chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")


def login(email, pw=PW):
    s, b = req("POST", "/auth/login", body={"email": email, "password": pw})
    assert s == 200, (email, s, b)
    return b["accessToken"]


def register_verified(name):
    email = f"{name}.{RUN}@smoke.local"
    s, b = req("POST", "/auth/register", body={"displayName": f"{name} {RUN}", "email": email,
                                               "password": PW, "confirmPassword": PW})
    assert s in (200, 201, 202), (s, b)
    for _ in range(20):
        _, msgs = req("GET", f"{MAIL}/search?query=to:{email}")
        if msgs and msgs.get("messages"):
            break
        time.sleep(0.5)
    _, m = req("GET", f"{MAIL}/message/{msgs['messages'][0]['ID']}")
    token = re.search(r"token=([A-Za-z0-9_\-.%]+)", m["Text"]).group(1)
    s, b = req("POST", "/auth/verification/confirm", body={"token": urllib.parse.unquote(token)})
    assert s == 200, (s, b)
    s, me = req("GET", "/auth/me", login(email))
    return email, me["id"]


def new_recipe(token, title, opts):
    s, d = req("POST", "/recipes", token, {"clientDraftId": str(uuid.uuid4())})
    assert s in (200, 201), (s, d)
    rid = d["id"]
    boundary = "----s96" + RUN
    body = (f"--{boundary}\r\nContent-Disposition: form-data; name=\"file\"; filename=\"c.png\"\r\n"
            f"Content-Type: image/png\r\n\r\n").encode() + png() + f"\r\n--{boundary}--\r\n".encode()
    s, c = req("POST", f"/recipes/{rid}/cover", token, raw=body, ctype=f"multipart/form-data; boundary={boundary}")
    assert s in (200, 201), ("cover", s, c)
    s, d = req("GET", f"/recipes/{rid}/draft", token)
    pick = lambda k: opts[k][0]["id"]
    draft = {"version": d["version"], "lastWizardStep": 6,
             "general": {"title": title, "description": "Món thử nghiệm cho smoke SCRUM-96, đủ dài để qua kiểm tra.",
                         "cuisineId": pick("cuisines"), "categoryId": pick("categories"), "methodIds": [pick("methods")],
                         "tagIds": [], "difficulty": "EASY", "prepTimeMinutes": 10, "cookTimeMinutes": 20,
                         "servings": 2},
             "ingredients": [{"groupName": None, "ingredientId": opts["ingredients"][0]["id"] if opts.get("ingredients") else None,
                              "proposedName": None if opts.get("ingredients") else f"rau smoke {RUN}",
                              "quantityText": "200", "unitId": pick("units"), "note": None, "optional": False}],
             "equipmentIds": [],
             "steps": [{"content": "Sơ chế nguyên liệu thật sạch rồi để ráo.", "timerSeconds": None},
                       {"content": "Nấu chín trên lửa vừa trong hai mươi phút.", "timerSeconds": 1200}],
             "video": None}
    s, d = req("PUT", f"/recipes/{rid}/draft", token, draft)
    assert s == 200, ("put", s, d)
    blocking = [i for i in d.get("issues", []) if i["code"] != "DUPLICATE_INGREDIENT"]
    s, sub = req("POST", f"/recipes/{rid}/submit", token, {"version": d["version"]})
    assert s == 200, ("submit", s, sub, blocking)
    return rid


def main():
    s, _ = req("GET", "/admin/moderation/recipes")
    check("R01", "Anonymous -> moderation queue", s, 401)

    admin = login(os.environ["SMOKE_ADMIN_EMAIL"], os.environ["SMOKE_ADMIN_PASSWORD"])
    mod_email, mod_id = register_verified("mod")
    author_email, author_id = register_verified("author")
    rep_email, rep_id = register_verified("reporter")
    s, b = req("PATCH", f"/admin/users/{mod_id}/role", admin, {"role": "MODERATOR"})
    check("R02", "Admin promotes Moderator (010)", s, 200, str(b)[:120] if s != 200 else "")
    mod, author, rep = login(mod_email), login(author_email), login(rep_email)

    s, _ = req("GET", "/admin/moderation/recipes", author)
    check("R03", "Member -> moderation queue", s, 403)
    for cid, path in [("R04", "/admin/reports"), ("R05", "/admin/dashboard"), ("R06", "/admin/users"),
                      ("R07", "/admin/ingredient-proposals"), ("R08", "/admin/taxonomies/categories")]:
        s, _ = req("GET", path, author)
        check(cid, f"Member -> {path}", s, 403)

    _, opts = req("GET", "/recipes/editor/options", author)
    if not opts["categories"]:
        s, b = req("POST", "/admin/taxonomies/categories", admin, {"name": f"Món canh {RUN}", "position": 1, "active": True})
        check("T01", "Admin creates category (AD08) on clean DB", s, lambda x: x in (200, 201), str(b)[:120])
        s, _ = req("POST", "/admin/taxonomies/categories", mod, {"name": f"Mod cat {RUN}", "position": 2, "active": True})
        check("R16", "Moderator -> create category", s, 403)
        _, opts = req("GET", "/recipes/editor/options", author)
        check("T02", "060 editor options show new category", len(opts["categories"]) > 0, True)
    r1 = new_recipe(author, f"Canh smoke duyệt {RUN}", opts)
    r2 = new_recipe(author, f"Canh smoke từ chối {RUN}", opts)
    r3 = new_recipe(author, f"Canh smoke yêu cầu sửa {RUN}", opts)
    s, mine = req("GET", "/me/recipes", author)
    st = {i["id"]: i["status"] for i in (mine.get("items") or [])} if s == 200 else {}
    check("F01", "060 submit x3 -> PENDING", [st.get(r) for r in (r1, r2, r3)], ["PENDING"] * 3, f"ids {r1},{r2},{r3}")

    s, q = req("GET", "/admin/moderation/recipes?page=0&size=50", mod)
    ids = [i.get("id") or i.get("recipeId") for i in (q.get("items") or q.get("content") or [])] if s == 200 else []
    check("F02", "Moderator queue lists 060 submissions", all(r in ids for r in (r1, r2, r3)), True, f"status {s}")

    s, det = req("GET", f"/admin/moderation/recipes/{r1}", mod)
    det = det if s == 200 else {}
    got = (s, det.get("id"), len(det.get("steps") or []), len(det.get("ingredients") or []), bool(det.get("coverImageUrl")))
    check("F03", "Moderator opens 060 submission detail (status, id, steps, ingredients, cover)", got, (200, r1, 2, 1, True))
    ver = det.get("version", 0)
    cu = det.get("coverImageUrl")
    if cu:
        cs, cb = req("GET", cu if cu.startswith("http") else ORIGIN + cu)
        check("F04", "Cover URL from detail loads an image", (cs, is_image(cb)), (200, True), f"{cu} {len(cb) if isinstance(cb, bytes) else str(cb)[:80]}")
    else:
        check("F04", "Cover URL from detail loads an image", "no coverImageUrl in AD03 detail", "image")

    s, d = req("GET", f"/recipes/{r1}")
    check("F05", "Public detail of PENDING recipe hidden", s, 404)

    s, b = req("POST", f"/admin/moderation/recipes/{r1}/approve", mod, {"expectedVersion": ver})
    check("F06", "Moderator approves -> 200", s, 200, str(b)[:150])
    s, b = req("POST", f"/admin/moderation/recipes/{r1}/approve", admin, {"expectedVersion": ver})
    check("F07", "Stale approve -> 409", s, 409, str(b)[:120])
    s, d = req("GET", f"/recipes/{r1}")
    check("F08", "Public detail after approve", s, 200, d.get("status", "") if isinstance(d, dict) else "")
    s, sr = req("GET", "/recipes/search?q=" + urllib.parse.quote(f"smoke duyệt {RUN}"))
    hits = [i.get("id") for i in (sr.get("items") or sr.get("content") or [])] if s == 200 else []
    check("F09", "Search finds approved recipe (020)", r1 in hits, True, f"status {s}, hits {hits[:5]}")
    s, mine = req("GET", "/me/recipes", author)
    st = {i["id"]: i["status"] for i in (mine.get("items") or mine.get("content") or [])} if s == 200 else {}
    check("F10", "My Recipes shows PUBLISHED", st.get(r1), "PUBLISHED")

    s, det2 = req("GET", f"/admin/moderation/recipes/{r2}", mod)
    s, b = req("POST", f"/admin/moderation/recipes/{r2}/reject", mod,
               {"expectedVersion": det2.get("version", 0), "reasonCategory": "LOW_QUALITY", "notes": "Ảnh chưa rõ món"})
    check("F11", "Moderator rejects -> 200", s, 200, str(b)[:150])
    s, mine = req("GET", "/me/recipes", author)
    items = {i["id"]: i for i in (mine.get("items") or mine.get("content") or [])}
    card = items.get(r2) or {}
    check("F12", "My Recipes shows REJECTED + reason", (card.get("status"), "Ảnh chưa rõ món" in (card.get("lastMessage") or "")),
          ("REJECTED", True), json.dumps(card.get("lastMessage"), ensure_ascii=False))

    s, det3 = req("GET", f"/admin/moderation/recipes/{r3}", mod)
    s, b = req("POST", f"/admin/moderation/recipes/{r3}/request-revision", mod,
               {"expectedVersion": det3.get("version", 0), "message": "Vui lòng bổ sung bước sơ chế chi tiết hơn."})
    check("F13", "Moderator requests revision -> 200", s, 200, str(b)[:150])
    s, d = req("GET", f"/recipes/{r3}/draft", author)
    check("F14", "Author draft is REVISION_REQUESTED", d.get("status") if s == 200 else s, "REVISION_REQUESTED")
    s, sub = req("POST", f"/recipes/{r3}/submit", author, {"version": d.get("version")})
    check("F15", "Author resubmits (060 FR-023) -> 200", s, 200, str(sub)[:120])
    s, q = req("GET", "/admin/moderation/recipes?page=0&size=50", mod)
    ids = [i.get("id") or i.get("recipeId") for i in (q.get("items") or q.get("content") or [])]
    check("F16", "Resubmitted recipe back in queue", r3 in ids, True)

    # self-moderation: moderator authors and tries to approve own recipe
    r4 = new_recipe(mod, f"Món của moderator {RUN}", opts)
    s, det4 = req("GET", f"/admin/moderation/recipes/{r4}", mod)
    s, b = req("POST", f"/admin/moderation/recipes/{r4}/approve", mod, {"expectedVersion": det4.get("version", 0)})
    check("R09", "Moderator approves own recipe -> 403", s, 403, str(b)[:120])

    # reports
    s, b = req("POST", f"/recipes/{r1}/reports", rep, {"reason": "SPAM", "details": "Thử báo cáo smoke"})
    check("P01", "Member reports published recipe -> 201", s, 201, str(b)[:120])
    s, rq = req("GET", "/admin/reports?page=0&size=20", mod)
    rows = rq.get("items") or rq.get("content") or [] if s == 200 else []
    mine_r = [r for r in rows if str(r.get("targetId")) == str(r1)]
    check("P02", "Moderator sees the report in queue", bool(mine_r), True, f"status {s}, rows {len(rows)}")
    if mine_r:
        rid = mine_r[0].get("id") or mine_r[0].get("reportId")
        s, rd = req("GET", f"/admin/reports/{rid}", mod)
        check("P03", "Moderator opens report dossier", s, 200)
        s, b = req("POST", f"/admin/reports/{rid}/resolve", mod, {"action": "DISMISS", "reason": "Không vi phạm"})
        s2, rd = req("GET", f"/admin/reports/{rid}", mod)
        check("P04", "Moderator dismisses report -> 200, re-read DISMISSED", (s, rd.get("status") if s2 == 200 else s2),
              (200, "DISMISSED"), str(b)[:120])

    # proposed ingredient from the 060 wizard -> AD11 queue
    s, pq = req("GET", "/admin/ingredient-proposals?page=0&size=50", mod)
    prow = [p for p in (pq.get("items") or pq.get("content") or []) if RUN in json.dumps(p, ensure_ascii=False)] if s == 200 else []
    check("I01", "060 proposed ingredient appears in AD11 queue", bool(prow), True, f"status {s} {str(pq)[:150]}")
    if prow:
        pid = prow[0].get("id") or prow[0].get("proposalId")
        s, b = req("POST", f"/admin/ingredient-proposals/{pid}/approve", mod, {"kind": "PLANT"})
        check("I02", "Moderator approves proposed ingredient", s, 200, str(b)[:150])

    # RBAC boundaries Moderator vs Administrator
    s, _ = req("GET", "/admin/dashboard", mod)
    check("R10", "Moderator -> dashboard", s, 200)
    s, _ = req("POST", f"/admin/users/{author_id}/ban", mod, {"reason": "Thử quyền ban"})
    check("R11", "Moderator -> permanent ban", s, 403)
    s, _ = req("GET", "/admin/taxonomies/categories", mod)
    check("R12", "Moderator -> taxonomy (Administrator only)", s, 403)
    s, _ = req("GET", "/admin/featured-recipes", mod)
    check("R13", "Moderator -> featured (Administrator only)", s, 403)
    s, _ = req("GET", "/admin/audit-logs", mod)
    check("R14", "Moderator -> audit logs", s, 403)
    s, _ = req("GET", "/admin/audit-logs", admin)
    check("R15", "Admin -> audit logs", s, 200)
    _, pinned = req("GET", "/admin/featured-recipes", admin)
    s, b = req("POST", "/admin/featured-recipes", admin, {"recipeId": r1, "position": len(pinned) + 1})
    check("F17", "Admin pins approved recipe as featured", s, lambda x: x in (200, 201), str(b)[:120])
    s, fe = req("GET", "/recipes/featured")
    check("F18", "Homepage featured shows pinned recipe (020)", r1 in [i.get("id") for i in (fe if isinstance(fe, list) else fe.get("items", []))], True, str(fe)[:150])



def finish(out):
    """Record every required case that never ran as BLOCKED, write the JSON, return the exit code."""
    seen = {r[0] for r in results}
    for cid in EXPECTED:
        if cid not in seen:
            results.append((cid, "", "BLOCKED", "not run: prerequisite missing or earlier error"))
    with open(out, "w", encoding="utf-8") as f:
        json.dump({"run": RUN, "results": results}, f, ensure_ascii=False, indent=1)
    passed = sum(r[2] == "PASS" for r in results)
    print(passed, "/", len(results), "PASS")
    return 0 if passed == len(results) else 1


def run(out, body=main):
    try:
        body()
    except Exception as e:  # keep the partial results
        traceback.print_exc()
        results.append(("ERROR", type(e).__name__, "FAIL", str(e)[:200]))
    return finish(out)


def self_test():
    import http.server, tempfile
    global results
    img = png()

    class H(http.server.BaseHTTPRequestHandler):
        def do_GET(self):
            body, ct = (img, "image/png") if self.path == "/c.png" else (b'{"a":1}', "application/json")
            self.send_response(200)
            self.send_header("Content-Type", ct)
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def log_message(self, *a):
            pass

    srv = http.server.HTTPServer(("127.0.0.1", 0), H)
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    host = f"http://127.0.0.1:{srv.server_port}"
    s, b = req("GET", host + "/c.png")
    assert (s, b, is_image(b)) == (200, img, True), "a 200 PNG must come back as bytes"
    assert req("GET", host + "/j") == (200, {"a": 1})
    assert not is_image("text") and not is_image(b"")
    srv.shutdown()

    tmp = os.path.join(tempfile.mkdtemp(), "r.json")
    results = []
    assert run(tmp, lambda: [check(c, c, 1, 1) for c in EXPECTED]) == 0
    results = []
    assert run(tmp, lambda: [check(c, c, 1, 2 if c == "F07" else 1) for c in EXPECTED]) == 1, "one FAIL must exit 1"
    results = []
    gone = {"F04", "P03", "P04", "I02"}  # no cover, no report row, no proposal
    assert run(tmp, lambda: [check(c, c, 1, 1) for c in EXPECTED if c not in gone]) == 1
    assert {r[0] for r in results if r[2] == "BLOCKED"} == gone
    results = []
    assert run(tmp, lambda: (check("R01", "x", 1, 1), 1 / 0)) == 1
    saved = json.load(open(tmp, encoding="utf-8"))["results"]
    assert saved[0][:3] == ["R01", "x", "PASS"] and any(r[0] == "ERROR" for r in saved), "partial JSON must be kept"
    print("self-test OK")


if __name__ == "__main__":
    if sys.argv[1:] == ["--self-test"]:
        self_test()
    else:
        sys.exit(run(sys.argv[1] if len(sys.argv) > 1 else "smoke96.json"))
