"""Prepare a synthetic verified Member and approved catalogue in this test stack only."""
import json
import os
from pathlib import Path
import re
import subprocess
import time
from urllib.parse import unquote, urlencode
from urllib.request import Request, urlopen
import uuid

if os.environ.get('S103_CASE04_DISPOSABLE') != 'YES':
    raise SystemExit('Set S103_CASE04_DISPOSABLE=YES for the disposable case04 stack')
runtime = Path(os.environ['S103_CASE04_RUNTIME']).resolve()
compose = runtime / 'compose.json'
config = json.loads(compose.read_text())
if config.get('name') != 'wikicook-s103-case04-20261209':
    raise SystemExit('Unexpected Compose project')
if config['services']['app']['environment'].get('S103_CASE04_INSTANT') != '2026-12-09T04:00:00Z':
    raise SystemExit('Clock does not match case04')
# URLs deliberately cannot be directed to a shared remote system.
api = 'http://127.0.0.1:18004/api/v1'
mail = 'http://127.0.0.1:18024/api/v1'

def call(url, body=None):
    data = json.dumps(body).encode() if body is not None else None
    headers = {'Content-Type': 'application/json', 'X-WikiCook-Client': 'web'}
    with urlopen(Request(url, data=data, headers=headers), timeout=30) as response:
        text = response.read()
        return json.loads(text) if text else None

email = 'case04.' + uuid.uuid4().hex + '@pa5-fixture.invalid'
password = 'Case04!' + uuid.uuid4().hex
call(api + '/auth/register', {'displayName': 'SCRUM-103 Case04', 'email': email,
                            'password': password, 'confirmPassword': password})
for _ in range(40):
    messages = call(mail + '/search?' + urlencode({'query': 'to:' + email})).get('messages', [])
    if messages:
        break
    time.sleep(0.5)
else:
    raise SystemExit('Verification message unavailable')
message = call(mail + '/message/' + messages[0]['ID'])
token = unquote(re.search(r'token=([A-Za-z0-9_.%\-]+)', message['Text'])[1])
call(api + '/auth/verification/confirm', {'token': token})
auth = call(api + '/auth/login', {'email': email, 'password': password})
request = Request(api + '/auth/me', headers={'Authorization': 'Bearer ' + auth['accessToken']})
with urlopen(request, timeout=30) as response:
    account = json.load(response)
user_id = account.get('id') or account.get('userId')
if not isinstance(user_id, int):
    raise SystemExit('Verified Member ID unavailable')
root = Path(__file__).resolve().parents[3]
fixture = root / 'docs/test/fixtures/scrum-103-catalog.sql'
command = ['docker', 'compose', '-f', str(compose), 'exec', '-T', 'db',
           'psql', '-U', 'wikicook', '-d', 'wikicook', '-v', 'ON_ERROR_STOP=1',
           '-v', 'confirm_disposable=YES', '-v', f'fixture_user_id={user_id}',
           '-v', 'variant=base', '-v', 'apply=true']
result = subprocess.run(command, input=fixture.read_text(), text=True, capture_output=True)
(runtime / 'fixture.log').write_text(result.stdout + result.stderr)
if result.returncode:
    raise SystemExit('Fixture refused/failed; inspect private fixture.log')
credentials = runtime / 'credentials.json'
with open(credentials, 'w', opener=lambda path, flags: os.open(path, flags, 0o600)) as handle:
    json.dump({'email': email, 'password': password, 'userId': user_id}, handle)
print('Synthetic verified Member and approved base fixture prepared; credentials stay private.')
