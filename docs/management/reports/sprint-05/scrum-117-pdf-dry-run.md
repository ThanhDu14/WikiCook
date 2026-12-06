# SCRUM-117 — Markdown-to-PDF Dry Run

*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Mai Văn Hiển (MaiHien3507) — pending review | Edited by: Lê Quốc Hưng (LqHung06)*

**Date:** 03/12/2026 (UTC+7). **Status:** dry-run export completed; independent review and final RC export pending.

## Scope and baseline

[SCRUM-117](https://wikicook.atlassian.net/browse/SCRUM-117) assigns Hưng the pre-05/12 checklist/dry run and Nguyễn Thành Dự the final export and packaging. This run checks the two requested documents at `main` commit `da8ed04a018bd4a0c6170af392dcde3fb059db38`, on branch `docs/SCRUM-117-pdf-dry-run`. Neither source Markdown document was modified. This result does not close the release task or certify the final PA5 ZIP.

| Input | Pages | Mermaid | Tables (landscape) | Image references loaded | PDF size |
|---|---:|---:|---:|---:|---:|
| `docs/analysis-and-design/architecture.md` | 48 | 5/5 rendered | 22 (5) | 0 | 550,993 bytes |
| `docs/requirements/use-case-specification.md` | 397 | 0 | 24 (12) | 181/181 | 32,595,503 bytes |

## Export and inspection

Use [`tools/pdf/README.md`](../../../../tools/pdf/README.md) for installation, export and inspection commands. The locked Node packages are Markdown-it 14.1.0, Mermaid 11.12.2 and Playwright 1.61.0. This machine used Chromium 156, DejaVu Sans, PyMuPDF 1.26.6 and Pillow 13.0.0. `npm ci --dry-run --ignore-scripts --no-audit --no-fund` accepted the lockfile; installation and visual review on another machine remain part of release acceptance.

Generated PDFs, HTML, `dry-run-manifest.json` and `inspection.json` are under `output/pdf/` (ignored by git). Rasterized pages and numbered contact sheets are under `tmp/pdfs/inspection/` (also ignored). The manifest records source commit, SHA-256 and loaded object counts. The checker records every page's size, text bounds and near-empty candidates; contact sheets support visual inspection.

### Mermaid

- All five source blocks render without parser/runtime errors. Vector diagrams preserve selectable labels and zoom quality.
- Each diagram occupies one landscape sheet with a repeated section title. Standard diagrams use A3; backend/frontend C4 component diagrams use A2 (pages 23 and 33) to avoid excessive reduction.
- Initial dense-diagram scaling fragmented each A2 diagram over two sheets. Reduced the SVG height budget to reserve room for titles and figure margins; both now fit on one sheet.
- Dense labels remain small at full-page view: zoom is needed for detailed reading. These mixed paper sizes are an export layout choice for this dry run; Dự and Hiển should retain or revise them before final packaging if a uniform paper size is required.

### Wide tables and page breaks

- Tables with at least six columns use A4 landscape; other body pages use A4 portrait. Table headers repeat on continuation pages, cells wrap and rows avoid splitting where they fit on one sheet.
- Keep immediately preceding headings/attribution with wide tables, and attach short trailing notes/separators. This removes orphaned headings and a separator-only page observed in the initial use-case export.
- Images are loaded before printing, constrained to the printable width/height and kept with captions. All 181 image references load successfully; they refer to 180 unique assets.
- Browser checks report zero horizontal overflow in tables, cells and code blocks. PDF text-bounds checks and rendered-page inspection are recorded in the generated inspection report. See the final verification below.

## Final verification and remaining layout observations

- Rasterized all 445 pages (48 + 397) and inspected all 16 numbered contact sheets. Enlarged all five diagram pages and representative wide-table/continuation pages, including Architecture 26 and Use-Case Specification 68 and 389.
- Both PDFs have zero near-empty candidates under the checker rule (fewer than 60 extracted characters and no image), zero extracted text spans outside page bounds and zero browser horizontal-overflow findings. No missing-image placeholders or unintended blank/separator-only pages were observed in the final pass.
- Headers repeat across wide-table continuations; the six-/seven-column traceability examples fit their landscape sheets. Some short continuation pages and whitespace before large figures remain intentional consequences of keeping rows/figures together.
- **Review observation:** some C4 edge labels are crowded near crossing connectors (notably the central external-service connectors on Architecture page 17). A larger sheet preserves the diagram but does not remove every collision inside Mermaid's layout. Hiển should review these labels and, if needed, revise diagram spacing or split the diagram before final export. This dry run is not an unconditional visual sign-off.

## Release handoff checklist

- [x] Export both requested documents and validate Mermaid/image loading.
- [x] Inspect rendered pages, dense diagrams, wide-table continuations and page boundaries.
- [x] Provide a reproducible export script, locked dependencies and layout checker.
- [ ] Hiển reviews export layout and mixed A4/A3/A2 paper sizes.
- [ ] Dự repeats installation/export on another machine and the accepted release candidate; regenerate counts/page numbers after content changes.
- [ ] Dự runs full packaging rehearsal on 11/12 and supplies the package to Chung for QA.
- [ ] Dự exports all PA1–PA5 documents, Git log and final ZIP on 12–13/12; record the final tag/SHA and QA acceptance separately.

## Source fingerprints

```text
architecture.md
  dd06b9102c015db91552699cdf27c2be27231e0d046dfb19128e2c946659594f
use-case-specification.md
  fe4a25442a51a98e98afde514e6ebb89b00614a8e33aeafc33bf928b28e80b34
```


## Main integration recheck — 05/12/2026
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Merged `main @ bfd930f` into this PR branch and retained both the PDF-output ignores and main’s integration-test upload ignore. Re-exported both documents with `CHROMIUM_EXECUTABLE_PATH=/snap/bin/chromium`; the source fingerprints above are unchanged. Architecture remains 48 pages (5 Mermaid, 22 tables), and Use-Case Specification remains 397 pages (181 images, 24 tables). Both exports report no horizontal overflow. The layout checker re-rasterized all 445 pages and reports no near-empty candidates or extracted text outside page bounds. Spot-inspected refreshed Architecture pages 1–30 and Use-Case pages 61–90 on contact sheets; the earlier C4 crowding observation remains, and this recheck is not final RC visual sign-off. The original 03/12 results above remain historical.
