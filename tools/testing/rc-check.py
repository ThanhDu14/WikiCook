"""Disposable release smoke tests. No shared Compose config, dataset or provider credentials."""
import argparse
import json
import os
import re
import secrets
import subprocess
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def run(*args, **kw):
    return subprocess.run(args, check=True, text=True, stdout=subprocess.PIPE, **kw).stdout.strip()


def require(condition, message):
    if not condition:
        raise ValueError(message)


def revision(args):
    sha = args.sha
    require(re.fullmatch('[0-9a-f]{40}', sha), 'Supply a full commit SHA')
    require(run('git', 'rev-parse', '--verify', sha + '^{commit}') == sha, 'Missing local commit')
    if args.tag:
        ref = 'refs/tags/' + args.tag
        run('git', 'check-ref-format', ref)
        remote = {line.split()[1]: line.split()[0] for line in
                  run('git', 'ls-remote', '--tags', 'origin', ref, ref + '^{}').splitlines()}
        require(remote.get(ref + '^{}', remote.get(ref)) == sha, 'Published tag/SHA mismatch')
        require(run('git', 'rev-parse', ref + '^{commit}') == sha, 'Local tag/SHA mismatch')
    return sha


def configuration(name, images, migrations, web, mail):
    password = secrets.token_hex(24)
    admin = 'Tmp7!' + secrets.token_hex(16)
    env = dict(DB_USER='wikicook', DB_PASSWORD=password, DB_URL='jdbc:postgresql://db:5432/wikicook',
               WIKICOOK_JWT_SECRET=secrets.token_hex(40), WIKICOOK_EMAIL_HASH_KEY=secrets.token_hex(40),
               WIKICOOK_AI_MODE='mock', WIKICOOK_AI_API_KEY='', WIKICOOK_DEV_STUBS_ENABLED='false',
               WIKICOOK_PUBLIC_BASE_URL=f'http://localhost:{web}', WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD=admin,
               WIKICOOK_BOOTSTRAP_ADMIN_EMAIL='rc-admin@fixture.invalid', MAIL_HOST='mailpit', MAIL_PORT='1025',
               WIKICOOK_MEDIA_DIR='/var/lib/wikicook/media', TZ='Asia/Ho_Chi_Minh',
               JAVA_TOOL_OPTIONS='-XX:ActiveProcessorCount=2 -Xmx420m')

    def health(command):
        return dict(test=['CMD', *command], interval='4s', timeout='3s', retries=45)

    def healthy(service):
        return {service: dict(condition='service_healthy')}

    services = dict(
        db=dict(image='pgvector/pgvector:pg16', volumes=['pgdata:/var/lib/postgresql/data'],
                environment=dict(POSTGRES_USER='wikicook', POSTGRES_DB='wikicook', POSTGRES_PASSWORD=password),
                healthcheck=health(['pg_isready', '-U', 'wikicook'])),
        mailpit=dict(image='axllent/mailpit', networks=['default', 'front'], ports=[f'127.0.0.1:{mail}:8025']),
        app=dict(image=images['app'], environment=env, depends_on=healthy('db'), mem_limit='840m',
                 volumes=['media:/var/lib/wikicook/media'],
                 healthcheck=health(['wget', '-qO', '/dev/null', 'http://127.0.0.1:8080/actuator/health'])),
        web=dict(image=images['web'], depends_on=healthy('app'), networks=['default', 'front'],
                 ports=[f'127.0.0.1:{web}:80'], healthcheck=health(['wget', '-qO', '/dev/null', 'http://127.0.0.1/'])))
    if migrations:
        services['migrate'] = dict(image='flyway/flyway:11', profiles=['tools'], command='migrate',
            volumes=[dict(type='bind', source=str(migrations), target='/flyway/sql', read_only=True)],
            environment=dict(FLYWAY_URL=env['DB_URL'], FLYWAY_USER='wikicook', FLYWAY_PASSWORD=password,
                             FLYWAY_LOCATIONS='filesystem:/flyway/sql', FLYWAY_OUT_OF_ORDER='true'))
    return dict(name=name, networks=dict(default=dict(internal=True), front={}),
                services=services, volumes=dict(pgdata={}, media={}))


def stack(folder, images, migrations, port, report):
    name = 'wcqa' + secrets.token_hex(8)
    config = configuration(name, images, migrations, port, port + 1)
    path = folder / 'compose.json'
    path.write_text(json.dumps(config))
    compose = ['docker', 'compose', '--env-file', '/dev/null', '-p', name, '-f', str(path)]
    db = [*compose, 'exec', '-T', 'db', 'psql', '-XAtq', '-v', 'ON_ERROR_STOP=1', '-U', 'wikicook', '-d', 'wikicook']

    def sql(query):
        return run(*db, input=query)

    def schema():
        return sql("SELECT max(version::int) FROM flyway_schema_history WHERE success AND version IS NOT NULL")

    marker = """SELECT p.id,u.id,p.week_start FROM meal_plans p JOIN users u ON p.user_id=u.id
                WHERE u.email='upgrade@fixture.invalid' ORDER BY p.id"""
    resolved = json.loads(run(*compose, '--profile', 'tools', 'config', '--format', 'json'))
    require(resolved['networks']['default']['internal'], 'Network is not isolated')
    for service, spec in resolved['services'].items():
        for mount in spec.get('volumes', []):
            require(mount['type'] == 'volume' or (service == 'migrate' and mount.get('read_only')), 'Unsafe mount')
        for addr in spec.get('ports', []):
            require(addr['host_ip'] == '127.0.0.1', 'Non-loopback port')
    for volume in resolved['volumes'].values():
        require(volume['name'].startswith(name + '_') and volume['name'] not in
                run('docker', 'volume', 'ls', '-q').splitlines(), 'Volume exists')
    report['project'] = name
    try:
        if migrations:
            run(*compose, 'up', '-d', '--wait', 'db')
            run(*compose, 'run', '--rm', 'migrate')
            report['before'] = schema()
            require(report['before'] == '501', 'Expected PA4 V501')
            sql("""INSERT INTO users(email,display_name) VALUES('upgrade@fixture.invalid','PA4 owner');
                INSERT INTO meal_plans(user_id,week_start) SELECT id,'2026-12-21' FROM users
                WHERE email='upgrade@fixture.invalid';""")
            before = sql(marker)
            require(bool(before), 'Missing synthetic PA4 plan')
        run(*compose, 'up', '-d', '--wait')
        report['after'] = schema()
        require(int(report['after']) >= 508 and sql('SELECT count(*) FROM flyway_schema_history WHERE NOT success') == '0',
                'Check release migrations through V508')
        report['mock'] = json.loads(run('node', 'tools/testing/rc-mock.cjs', str(path)))
        if migrations:
            require(sql(marker) == before, 'Plan owner or week changed')
            report['preserved'] = True
        else:
            sql("INSERT INTO categories(name,slug) VALUES('RC synthetic','rc-synthetic')")
            env = config['services']['app']['environment']
            ui = env['WIKICOOK_PUBLIC_BASE_URL']
            settings = dict(os.environ, S94_DISPOSABLE='YES', RECIPE_EDITOR_MAIN='1', RECIPE_EDITOR_HANDOFF='1',
                RECIPE_EDITOR_LIVE='1', RECIPE_EDITOR_WEB_URL=ui, LIVE_UI_URL=ui, LIVE_API_URL=ui,
                LIVE_MAIL_URL=f'http://localhost:{port+1}', SMOKE_ADMIN_EMAIL=env['WIKICOOK_BOOTSTRAP_ADMIN_EMAIL'],
                SMOKE_ADMIN_PASSWORD=env['WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD'], RECIPE_EDITOR_EVIDENCE_DIR=str(folder))
            run('node', 'node_modules/@playwright/test/cli.js', 'test', '--config', 'playwright.recipe-editor-stack.config.ts',
                'recipe-editor-handoff.spec.ts', 'recipe-editor-live.spec.ts', '--workers=1',
                cwd=ROOT/'src/frontend', env=settings, stderr=subprocess.STDOUT)
            stats = json.loads((folder/'playwright-results.json').read_text())['stats']
            require(stats['expected'] >= 4 and not stats['unexpected'] and not stats['skipped'], 'Editor checks incomplete')
            report['editor'] = stats['expected']
    finally:
        run(*compose, 'down', '-v')


def main():
    os.chdir(ROOT)
    os.umask(0o077)
    parser = argparse.ArgumentParser()
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument('--tag')
    mode.add_argument('--rehearsal', action='store_true')
    parser.add_argument('--sha', required=True)
    parser.add_argument('--pa4', required=True, type=Path)
    parser.add_argument('--port', type=int, default=14674)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    require(1024 <= args.port <= 65534, 'Invalid port')
    args.out.mkdir(parents=True, exist_ok=False)
    results = dict(tag=args.tag, sha=args.sha, ai='mock', live02='Blocked', live14='Blocked',
                   fresh={'status':'Blocked'}, upgrade={'status':'Blocked'})
    try:
        sha = revision(args)
        results['source'] = 'Published tag verified' if args.tag else 'Rehearsal only'
        results['harness'] = run('git', 'rev-parse', 'HEAD')
        results['localChanges'] = bool(run('git', 'status', '--porcelain', '--', 'tools/testing', 'src/frontend/e2e'))
        results['includes196Head'] = subprocess.run(['git','merge-base','--is-ancestor',
            '30bc5ddf8e7de3f1b48e77fba407267e573c7195', sha], stderr=subprocess.DEVNULL).returncode == 0
        migrations = args.pa4.resolve()
        require(any(migrations.glob('V501__*.sql')), 'Provide PA4 migration directory')
        images = results['images'] = {}
        with tempfile.TemporaryDirectory() as tmp:
            folder = Path(tmp)
            with (folder/'src.tar').open('wb') as archive:
                subprocess.run(['git','archive',sha,'src/backend','src/frontend'], stdout=archive, check=True)
            run('tar','-xf',folder/'src.tar','-C',folder)
            for key, src in [('app','backend'),('web','frontend')]:
                iid = folder/key
                run('docker','build','--iidfile',iid,folder/'src'/src)
                images[key] = run('docker','image','inspect','--format','{{.Id}}',iid.read_text().strip())
        for key, path in [('fresh',None),('upgrade',migrations)]:
            try:
                with tempfile.TemporaryDirectory() as tmp:
                    stack(Path(tmp), images, path, args.port, results[key])
                results[key]['status'] = 'Pass'
            except (ValueError, subprocess.CalledProcessError, OSError) as exc:
                results[key].update(status='Fail', error=type(exc).__name__)
                if isinstance(exc, subprocess.CalledProcessError):
                    print((exc.stdout or '')[-1600:])
                else:
                    print(exc)
        return int(any(results[k]['status'] != 'Pass' for k in ('fresh','upgrade')))
    finally:
        (args.out/'result.json').write_text(json.dumps(results, indent=2) + '\n')
        print(json.dumps(results, indent=2))


if __name__ == '__main__':
    raise SystemExit(main())
