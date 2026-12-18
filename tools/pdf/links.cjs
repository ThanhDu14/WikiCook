const fs = require('node:fs');
const path = require('node:path');
const { fileURLToPath, pathToFileURL } = require('node:url');

// PDFs leave the checkout. Pin local references (including same-page anchors)
// to the exact revision rendered by the package worktree.
function portableLink(href, source, root, commit) {
  if (href.startsWith('//')) return 'https:' + href;
  const url = new URL(href, pathToFileURL(source));
  if (url.protocol !== 'file:') return href;
  const target = fileURLToPath(url);
  const relative = path.relative(root, target);
  if (relative === '..' || relative.startsWith('..' + path.sep) || path.isAbsolute(relative)) {
    throw new Error('Link outside repository in ' + source + ': ' + href);
  }
  const kind = fs.statSync(target).isDirectory() ? 'tree' : 'blob';
  const encoded = relative.split(path.sep).map(encodeURIComponent).join('/');
  return 'https://github.com/ThanhDu14/WikiCook/' + kind + '/' + commit + '/' + encoded + url.search + url.hash;
}

module.exports = { portableLink };
