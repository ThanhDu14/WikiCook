// Keep original filenames and MIME types in a second tree for clients that accept Brotli.
// nginx's gzip_static module serves .gz siblings from the unmodified dist tree.
import { mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import { brotliCompressSync, gzipSync } from 'node:zlib';

mkdirSync('brotli/assets', { recursive: true });
for (const name of readdirSync('dist/assets')) {
  if (!/\.(js|css)$/.test(name)) continue;
  const bytes = readFileSync('dist/assets/' + name);
  writeFileSync('brotli/assets/' + name, brotliCompressSync(bytes));
  writeFileSync('dist/assets/' + name + '.gz', gzipSync(bytes, { level: 9 }));
}
