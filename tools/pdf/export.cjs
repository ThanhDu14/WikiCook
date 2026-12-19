/* Export repository Markdown with local images and Mermaid diagrams.
 * Install with npm ci --prefix tools/pdf, then node tools/pdf/export.cjs.
 * Set CHROMIUM_EXECUTABLE_PATH to use an existing Chromium installation.
 */
const fs = require('node:fs/promises');
const path = require('node:path');
const crypto = require('node:crypto');
const { execFileSync } = require('node:child_process');
const { pathToFileURL } = require('node:url');
const MarkdownIt = require('markdown-it');
const { portableLink } = require('./links.cjs');
const { chromium } = require('playwright');

const root = path.resolve(__dirname, '../..');
const output = path.join(root, 'output/pdf');
const inputs = process.argv.slice(2);
const documents = inputs.length ? inputs : [
  'docs/analysis-and-design/architecture.md',
  'docs/requirements/use-case-specification.md',
];
const css = `
@page { size: A4; margin: 17mm 14mm 18mm; }
@page wide { size: A4 landscape; margin: 15mm; }
@page diagramLarge { size: 594mm 420mm; margin: 16mm; }
@page diagram { size: A3 landscape; margin: 16mm; }
* { box-sizing: border-box; }
body { font-family: "DejaVu Sans", sans-serif; font-size: 9pt; line-height: 1.42; color: #172630; margin: 0; }
h1 { font-size: 20pt; color: #183f58; line-height: 1.2; }
h2 { font-size: 15pt; border-bottom: 1px solid #9aafbb; padding-bottom: 5pt; margin-top: 20pt; }
h3 { font-size: 12pt; margin-top: 15pt; }
h4,h5,h6 { font-size: 10pt; }
h1,h2,h3,h4,h5,h6 { break-after: avoid; }
p { orphans: 3; widows: 3; }
a { color: #164b72; text-decoration: none; overflow-wrap: anywhere; }
code { font-family: "DejaVu Sans Mono", monospace; font-size: 8pt; overflow-wrap: anywhere; white-space: normal; }
pre { white-space: pre-wrap; overflow-wrap: anywhere; background: #f1f4f6; padding: 8pt; }
pre code { white-space: pre-wrap; }
table { width: 100%; border-collapse: collapse; table-layout: fixed; margin: 10pt 0; font-size: 7.5pt; }
th,td { border: .5pt solid #a8b5bd; vertical-align: top; padding: 5pt; overflow-wrap: anywhere; }
.wide-section { page: wide; break-before: page; break-after: page; }
.wide-table { font-size: 8.5pt; }
thead { display: table-header-group; }
tr { break-inside: avoid; }
th { background: #e5edf2; text-align: left; }
td p { margin: 0 0 4pt; }
ul,ol { padding-left: 18pt; }
li { margin: 3pt 0; }
blockquote { border-left: 3pt solid #a8bdc9; padding-left: 10pt; margin-left: 0; color: #394d5a; }
figure { margin: 10pt 0; break-inside: avoid; text-align: center; }
figure img { display: block; max-width: 100%; max-height: 205mm; width: auto; height: auto; margin: 0 auto; object-fit: contain; }
figcaption { font-size: 8pt; color: #415360; margin-top: 5pt; }
.diagram { page: diagram; break-before: page; break-after: page; }
.diagram-large { page: diagramLarge; }
.diagram svg { display: block; max-width: 100%; width: auto; height: auto; margin: auto; }
.diagram-title { font-size: 16pt; text-align: left; margin-bottom: 12pt; }
hr { border: 0; border-top: .5pt solid #b0bec6; margin: 12pt 0; }
`;

(async () => {
  await fs.mkdir(output, { recursive: true });
  const browser = await chromium.launch({
    ...(process.env.CHROMIUM_EXECUTABLE_PATH && { executablePath: process.env.CHROMIUM_EXECUTABLE_PATH }),
  });
  const manifest = {
    sourceCommit: execFileSync('git', ['rev-parse', 'HEAD'], { cwd: root, encoding: 'utf8' }).trim(),
    documents: [],
  };
  try {
    for (const relative of documents) {
      const source = path.resolve(root, relative);
      const markdown = await fs.readFile(source, 'utf8');
      const diagrams = [];
      const md = new MarkdownIt({ html: true, linkify: true });
      const originalFence = md.renderer.rules.fence;
      md.renderer.rules.fence = (tokens, index, options, env, self) => {
        const token = tokens[index];
        if (token.info.trim() !== 'mermaid') return originalFence(tokens, index, options, env, self);
        diagrams.push(token.content);
        return '<figure class="diagram" data-diagram="' + (diagrams.length - 1) + '"></figure>';
      };
      const headingIds = new Map();
      md.renderer.rules.heading_open = (tokens, index, options, env, self) => {
        const text = tokens[index + 1].content;
        const slug = text.toLowerCase().replace(/[^\p{L}\p{N}_\- ]/gu, '').replace(/ /g, '-');
        const count = headingIds.get(slug) || 0;
        headingIds.set(slug, count + 1);
        tokens[index].attrSet('id', count ? slug + '-' + count : slug);
        return self.renderToken(tokens, index, options);
      };
      const html = md.render(markdown);
      const page = await browser.newPage({ viewport: { width: 1000, height: 1200 } });
      const errors = [];
      page.on('pageerror', error => errors.push(error.message));
      await page.goto(pathToFileURL(source).href);
      await page.setContent('<!doctype html><html lang="en"><head><meta charset="utf-8"><base href="' +
        pathToFileURL(path.dirname(source) + path.sep).href + '"><style>' + css + '</style></head><body>' + html + '</body></html>');
      // Handle both Markdown links and raw HTML. Keep image sources local for embedding.
      const anchors = page.locator('a[href]');
      const hrefs = await anchors.evaluateAll(nodes => nodes.map(a => a.getAttribute('href')));
      const links = hrefs.map(href => portableLink(href, source, root, manifest.sourceCommit));
      await anchors.evaluateAll((nodes, urls) => nodes.forEach((a, i) => a.setAttribute('href', urls[i])), links);
      if (diagrams.length) {
        await page.addScriptTag({ path: path.join(__dirname, 'node_modules/mermaid/dist/mermaid.min.js') });
        await page.evaluate(async sources => {
          mermaid.initialize({ startOnLoad: false, securityLevel: 'strict', theme: 'default',
            flowchart: { htmlLabels: true, useMaxWidth: false }, fontFamily: 'DejaVu Sans' });
          for (let i = 0; i < sources.length; i++) {
            const figure = document.querySelector('[data-diagram="' + i + '"]');
            let previous = figure.previousElementSibling;
            while (previous && !/^H[1-6]$/.test(previous.tagName)) previous = previous.previousElementSibling;
            const title = previous?.textContent || 'Architecture diagram';
            const rendered = await mermaid.render('diagram-' + i, sources[i]);
            const heading = document.createElement('div');
            heading.className = 'diagram-title';
            heading.textContent = title;
            figure.append(heading);
            figure.insertAdjacentHTML('beforeend', rendered.svg);
            const svg = figure.querySelector('svg');
            const box = svg.viewBox.baseVal;
            let scale = Math.min(1466 / box.width, 900 / box.height);
            if (scale < 0.5) {
              figure.classList.add('diagram-large');
              scale = Math.min(2050 / box.width, 1300 / box.height);
            }
            svg.style.width = box.width * scale + 'px';
            svg.style.height = box.height * scale + 'px';
          }
          // Move an adjacent heading onto the diagram page after all titles
          // have been resolved, including those shared by consecutive figures.
          for (const figure of document.querySelectorAll('figure[data-diagram]')) {
            const heading = figure.previousElementSibling;
            if (!heading?.matches('h1,h2,h3,h4,h5,h6')) continue;
            heading.classList.add('diagram-title');
            figure.querySelector('.diagram-title').replaceWith(heading);
          }
        }, diagrams);
      }
      const imageCount = await page.evaluate(async () => {
        for (const table of document.querySelectorAll('table')) {
          if (table.querySelector('tr')?.children.length < 6) continue;
          table.classList.add('wide-table');
          const section = document.createElement('section');
          section.className = 'wide-section';
          const before = [];
          let element = table.previousElementSibling;
          while (element && (/^H[1-6]$/.test(element.tagName) || element.tagName === 'HR' ||
            (element.tagName === 'P' && element.textContent.trim().startsWith('Performed by:')))) {
            before.unshift(element);
            element = element.previousElementSibling;
          }
          table.before(section);
          section.append(...before, table);
          let after = section.nextElementSibling;
          while (after && (after.tagName === 'HR' ||
            (after.tagName === 'P' && after.textContent.length < 700))) {
            const next = after.nextElementSibling;
            section.append(after);
            after = next;
          }
        }
        for (const section of document.querySelectorAll('section.wide-section')) {
          // A trailing separator or an introduction to the next list can orphan a page.
          const end = section.lastElementChild;
          if (end?.tagName === 'P' && end.textContent.trim().endsWith(':') &&
              ['UL', 'OL'].includes(section.nextElementSibling?.tagName)) section.after(end);
          if (end?.tagName === 'HR') end.remove();
        }
        const images = [...document.querySelectorAll('img')];
        await Promise.all(images.map(image => image.complete ? Promise.resolve() : new Promise(resolve => {
          image.onload = resolve;
          image.onerror = resolve;
        })));
        const broken = images.filter(image => !image.naturalWidth).map(image => image.getAttribute('src'));
        if (broken.length) throw new Error('Missing images: ' + broken.join(', '));
        for (const image of images) {
          const figure = document.createElement('figure');
          const caption = document.createElement('figcaption');
          caption.textContent = image.alt;
          image.replaceWith(figure);
          figure.append(image, caption);
        }
        await document.fonts.ready;
        return images.length;
      });
      if (errors.length) throw new Error(errors.join('\n'));
      const filename = path.basename(source, '.md');
      await fs.writeFile(path.join(output, filename + '.html'), await page.content());
      await page.emulateMedia({ media: 'print' });
      const layout = await page.evaluate(() => {
        const overflow = [...document.querySelectorAll('table,pre,td,th')].filter(element =>
          element.scrollWidth > element.clientWidth + 2).map(element => element.textContent.slice(0, 100));
        return { overflow, tables: document.querySelectorAll('table').length, wideTables: document.querySelectorAll('.wide-table').length };
      });
      if (layout.overflow.length) throw new Error('Horizontal overflow: ' + JSON.stringify(layout.overflow));
      const pdf = path.join(output, filename + '.pdf');
      const pdfBytes = await page.pdf({ preferCSSPageSize: true, printBackground: true,
        displayHeaderFooter: true, headerTemplate: '<span></span>',
        footerTemplate: '<div style="font:8px sans-serif;width:100%;padding:0 14mm;color:#536575;display:flex;justify-content:space-between"><span>WikiCook · ' +
          filename + '</span><span class="pageNumber"></span></div>' });
      await fs.writeFile(pdf + '.tmp', pdfBytes);
      await fs.rename(pdf + '.tmp', pdf);
      manifest.documents.push({ source: relative, sha256: crypto.createHash('sha256').update(markdown).digest('hex'),
        pdf: path.relative(root, pdf), mermaid: diagrams.length, images: imageCount, ...layout });
      console.log(JSON.stringify(manifest.documents.at(-1)));
      await page.close();
    }
    await fs.writeFile(path.join(output, 'dry-run-manifest.json'), JSON.stringify(manifest, null, 2) + '\n');
  } finally {
    await browser.close();
  }
})().catch(error => { console.error(error); process.exitCode = 1; });
