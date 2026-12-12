"""Disposable SCRUM-103 stack helper. No real provider configuration is read.
Run from the repo root with S103_DISPOSABLE=YES. Never targets the shared WikiCook project.
"""
import json, os, secrets, subprocess, sys, time, urllib.request, urllib.parse, re
from pathlib import Path
ROOT=Path.cwd()
PRIVATE=Path('/tmp/wikicook-s103-run')
PROJECT='wikicook-s103-07'
IMAGE='wikicook-s103-main:209e376'
def compose(*args):
    return subprocess.run(['docker','compose','-p',PROJECT,'-f',str(PRIVATE/'compose.json'),*args],check=True)
def prepare():
    if (PRIVATE/'compose.json').exists(): return
    PRIVATE.mkdir(mode=0o700,exist_ok=True)
    password=secrets.token_urlsafe(24)
    env={'DB_URL':'jdbc:postgresql://db:5432/wikicook','DB_USER':'wikicook','DB_PASSWORD':password,
         'WIKICOOK_AI_MODE':'live','WIKICOOK_AI_API_KEY':'local-stub-placeholder-only',
         'WIKICOOK_AI_BASE_URL':'http://stub:9000/v1beta','WIKICOOK_AI_EMBEDDING_RECONCILE_ON_STARTUP':'false',
         'WIKICOOK_DEV_STUBS_ENABLED':'false','WIKICOOK_JWT_SECRET':secrets.token_urlsafe(48),
         'WIKICOOK_EMAIL_HASH_KEY':secrets.token_urlsafe(48),'WIKICOOK_PUBLIC_BASE_URL':'http://localhost:15175',
         'WIKICOOK_AUTH_COOKIE_SECURE':'false','MAIL_HOST':'mailpit','MAIL_PORT':'1025',
         'WIKICOOK_MAIL_FROM':'no-reply@wikicook.local','WIKICOOK_MEDIA_DIR':'/var/lib/wikicook/media',
         'WIKICOOK_REVIEW_STORAGE_ROOTPATH':'/var/lib/wikicook/media/cooksnaps','TZ':'Asia/Ho_Chi_Minh'}
    config={'services':{
        'db':{'image':'pgvector/pgvector:pg16','environment':{'POSTGRES_DB':'wikicook','POSTGRES_USER':'wikicook','POSTGRES_PASSWORD':password},'volumes':['pgdata:/var/lib/postgresql/data'],'healthcheck':{'test':['CMD-SHELL','pg_isready -U wikicook'],'interval':'3s','timeout':'3s','retries':20}},
        'mailpit':{'image':'axllent/mailpit','ports':['127.0.0.1:18025:8025']},
        'stub':{'image':'python:3.12-alpine','command':['python','/stub.py'],'volumes':[str(ROOT/'tools/testing/scrum103-provider-stub.py')+':/stub.py:ro'],'ports':['127.0.0.1:19090:9000']},
        'app':{'image':IMAGE,'environment':env,'ports':['127.0.0.1:18080:8080'],'volumes':['media:/var/lib/wikicook/media'],'depends_on':{'db':{'condition':'service_healthy'},'stub':{'condition':'service_started'},'mailpit':{'condition':'service_started'}}}},'volumes':{'pgdata':{},'media':{}}}
    p=PRIVATE/'compose.json';p.write_text(json.dumps(config));p.chmod(0o600)
def setup(variant):
    def call(path,body):
        req=urllib.request.Request('http://127.0.0.1:18080/api/v1'+path,data=json.dumps(body).encode(),headers={'Content-Type':'application/json','X-WikiCook-Client':'web'})
        with urllib.request.urlopen(req) as response:return json.load(response) if response.status!=204 else None
    email='s103-'+secrets.token_hex(4)+'@pa5-fixture.invalid'; password='LocalOnly!S1032026'
    call('/auth/register',{'displayName':'PA5 Synthetic Member','email':email,'password':password,'confirmPassword':password})
    for _ in range(30):
        msgs=json.load(urllib.request.urlopen('http://127.0.0.1:18025/api/v1/search?query=to:'+email))
        if msgs.get('messages'):break
        time.sleep(1)
    else:raise RuntimeError('Verification message not received')
    msg=json.load(urllib.request.urlopen('http://127.0.0.1:18025/api/v1/message/'+msgs['messages'][0]['ID']))
    token=urllib.parse.unquote(re.search(r'token=([A-Za-z0-9_.%-]+)',msg['Text'])[1])
    call('/auth/verification/confirm',{'token':token})
    login=call('/auth/login',{'email':email,'password':password,'rememberMe':False})
    cmd=['docker','compose','-p',PROJECT,'-f',str(PRIVATE/'compose.json'),'exec','-T','db','psql','-U','wikicook','-d','wikicook']
    uid=int(subprocess.check_output(cmd+['-At','-c',f"SELECT id FROM users WHERE email='{email}'"],text=True).strip())
    p=PRIVATE/'account.json';p.write_text(json.dumps({'email':email,'password':password,'token':login['accessToken'],'uid':uid}));p.chmod(0o600)
    result=subprocess.run(cmd+['-v','ON_ERROR_STOP=1','-v','confirm_disposable=YES','-v',f'fixture_user_id={uid}','-v',f'variant={variant}','-v','apply=true'],input=(ROOT/'docs/test/fixtures/scrum-103-catalog.sql').read_text(),text=True,capture_output=True,check=True)
    (PRIVATE/'fixture-manifest.txt').write_text(result.stdout)
    print('Applied synthetic',variant,'fixture; credentials remain in private run directory.')
if __name__=='__main__':
    if os.environ.get('S103_DISPOSABLE')!='YES':raise SystemExit('Requires S103_DISPOSABLE=YES for the isolated synthetic stack')
    if len(sys.argv)<2 or sys.argv[1] not in ('up','setup','down'):raise SystemExit('Usage: scrum103-stack.py up | setup base|small | down')
    action=sys.argv[1]
    if action=='down':compose('down','-v')
    elif action=='setup':
        variant=sys.argv[2] if len(sys.argv)>2 else 'base'
        if variant not in ('base','small'):raise SystemExit('Variant must be base or small')
        setup(variant)
    else:
        subprocess.run(['git','diff','--quiet','209e376','--','src/backend','src/frontend'],check=True)
        prepare();compose('up','-d')
        for _ in range(90):
            try:
                if urllib.request.urlopen('http://127.0.0.1:18080/actuator/health',timeout=2).status==200:break
            except Exception:time.sleep(1)
        else:raise SystemExit('Isolated backend did not become healthy')
        print('Isolated stack ready; no external AI provider is configured.')
