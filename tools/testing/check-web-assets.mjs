// node tools/testing/check-web-assets.mjs http://127.0.0.1:<published web port>
// Exercise the production nginx image. Use raw HTTP so clients cannot silently decode the payload.
import assert from 'node:assert/strict';
import { get } from 'node:http';
import { brotliDecompressSync, gunzipSync } from 'node:zlib';

const base = new URL(process.argv[2]);
assert.equal(base.protocol, 'http:');
assert.ok(['127.0.0.1', 'localhost', '[::1]'].includes(base.hostname), 'Use a local test stack');

function request(path, accept = 'identity') {
  return new Promise((resolve, reject) => {
    get(new URL(path, base), { headers: { 'Accept-Encoding': accept } }, (res) => {
      const chunks = [];
      res.on('data', (bytes) => chunks.push(bytes));
      res.on('error', reject);
      res.on('end', () => resolve({ status: res.statusCode, headers: res.headers, body: Buffer.concat(chunks) }));
    }).on('error', reject).setTimeout(10000, function () { this.destroy(new Error('HTTP timeout')); });
  });
}

const assets = new Set();
for (const [path, name] of Object.entries({
  '/': 'HomePage',
  '/search?q=test': 'SearchResultsPage',
  '/meal-planner': 'PlannerRoute',
  '/shopping-list': 'ShoppingListPage',
  '/saved': 'CollectionsPage',
  '/recipes/42': null,
  '/login': null,
})) {
  const { status, body, headers } = await request(path);
  assert.equal(status, 200, path);
  assert.match(headers['cache-control'], /no-cache/);
  const html = body.toString();
  assert.match(html, /id="root"/);
  assert.equal(html.includes('/api/v1/recipes/featured'), path === '/');
  if (name) assert.ok(html.includes('/assets/' + name + '-'), path);
  for (const [, url] of html.matchAll(/(?:href|src)="(\/assets\/[^"]+\.(?:css|js))"/g)) assets.add(url);
}
assert.ok([...assets].some((a) => a.endsWith('.css')));
assert.ok([...assets].some((a) => a.endsWith('.js')));
for (const path of assets) {
  const original = await request(path);
  const sizes = {};
  for (const [accept, encoding] of [
    ['identity', undefined], ['gzip', 'gzip'], ['gzip, deflate, br', 'br'],
    ['br;q=0, gzip', 'gzip'], ['gzip;q=0, br;q=0', undefined], ['br;q=1.0', 'br'],
  ]) {
    const { status, headers, body } = await request(path, accept);
    assert.equal(status, 200, path);
    assert.equal(headers['content-encoding'], encoding, path + ' ' + accept);
    assert.match(headers['content-type'], path.endsWith('.js') ? /javascript/ : /text\/css/);
    assert.match(headers.vary, /Accept-Encoding/i);
    assert.match(headers['cache-control'], /immutable/);
    assert.match(headers['content-security-policy'], /default-src 'self'/);
    assert.equal(headers['referrer-policy'], 'no-referrer');
    const decoded = encoding === 'br' ? brotliDecompressSync(body) : encoding ? gunzipSync(body) : body;
    assert.ok(original.body.length > 0 && original.body.equals(decoded), path);
    sizes[encoding ?? 'identity'] = body.length;
  }
  console.log(JSON.stringify({ path, ...sizes }));
}
for (const accept of ['br', 'gzip', 'identity']) {
  assert.equal((await request('/assets/nonexistent.js', accept)).status, 404);
}
