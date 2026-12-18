const test = require('node:test');
const assert = require('node:assert/strict');
const path = require('node:path');
const { portableLink } = require('./links.cjs');
const root = path.resolve(__dirname, '../..');
const source = path.join(__dirname, 'README.md');
const link = href => portableLink(href, source, root, 'abc123');
const base = 'https://github.com/ThanhDu14/WikiCook/';
test('pins files, directories and fragments to the build', () => {
  assert.equal(link('#layout-inspection'), base + 'blob/abc123/tools/pdf/README.md#layout-inspection');
  assert.equal(link('../../README.md?plain=1#abc'), base + 'blob/abc123/README.md?plain=1#abc');
  assert.equal(link('../'), base + 'tree/abc123/tools');
});
test('preserves external URLs and rejects broken or escaping paths', () => {
  for (const url of ['mailto:test@example.com', 'https://example.com/a#b']) assert.equal(link(url), url);
  assert.throws(() => link('../../../outside.md'), /outside repository/);
  assert.throws(() => link('./missing-link.md'), /ENOENT/);
});
