# Markdown PDF export

*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Install Node.js 22 or newer, then run from the repository root.

```sh
npm ci --prefix tools/pdf
npx --prefix tools/pdf playwright install chromium
node tools/pdf/export.cjs
```

The default inputs are Architecture and Use-Case Specification. Pass repository-relative Markdown paths as arguments to export selected documents. Set `CHROMIUM_EXECUTABLE_PATH` to reuse an installed Chromium executable.

The exporter uses local images and renders Mermaid with the locked local package. Missing images and Mermaid errors fail the run. It waits for image and font loading before printing.

Output is written to `output/pdf/`, with a PDF, rendered HTML and a manifest containing the source commit, source SHA-256 hashes, diagram/image/table counts and horizontal overflow findings. Keep the source document directory available when opening the generated HTML because its image links use an absolute local base.

Body pages use A4 portrait. Tables with six or more columns use A4 landscape with repeated headers. Headings immediately before these tables travel with them. Mermaid diagrams use individual A3 landscape sheets. Diagrams requiring a scale below 0.5 move to A2 landscape to keep dense C4 labels readable. Figures and table rows avoid splitting, subject to the browser's page-size limits. Inspect rendered PDF pages before release, especially a row taller than one sheet.

Generated PDFs and temporary inspection files are ignored by git. Package final PDFs from the accepted RC under SCRUM-117. This dry run verifies export behavior on its recorded baseline.

## Layout inspection

```sh
python3 -m venv tmp/pdfs/venv
tmp/pdfs/venv/bin/pip install -r tools/pdf/requirements.txt
tmp/pdfs/venv/bin/python tools/pdf/check_layout.py
```

Run after export completes. The checker rasterizes every page, creates numbered contact sheets under `tmp/pdfs/inspection/` and writes `output/pdf/inspection.json` with page sizes, near-empty candidates and extracted text outside page bounds. Inspect contact sheets and enlarge dense diagrams, table continuations and page boundaries; a zero count alone does not prove visual quality.

## Portable PDF links

Run `node --test tools/pdf/links.test.cjs` before exporting. The PDF links to files, directories and sections on GitHub at the source commit recorded in the manifest. Publish that commit before distributing the PDFs. Readers need repository access. External web and email links retain their destinations. Local images are embedded during export. A missing local link target or a path outside the checkout stops the export. Check fragment names separately.

The exporter keeps a short introduction ending in a colon with its following list and drops trailing separators from wide sections to avoid nearly empty pages. Inspect the rendered pages after content changes.
