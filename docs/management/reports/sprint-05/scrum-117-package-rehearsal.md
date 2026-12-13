# SCRUM-117 — PA5 package rehearsal

*Performed by: Nguyễn Thành Dự (ThanhDu14) | Reviewed by: Mai Văn Hiển (MaiHien3507), pending | Edited by: Nguyễn Thành Dự (ThanhDu14)*

**Date:** 13/12/2026. **Status:** rehearsal on `origin/main @ d23df10` passed. Final package still pending: it must be built from the RC accepted after the open PRs are merged, then pass QA Audit by Chung.

## Command

```bash
tools/release/package-pa5.sh origin/main <out-dir>
```

The script runs the team exporter `tools/pdf/export.cjs` (Hưng's dry run, [`scrum-117-pdf-dry-run.md`](scrum-117-pdf-dry-run.md)) one document at a time, in a worktree of the ref. Before export it shrinks screenshots: 68.5 MB → 10.8 MB of images. PDFs over 1.5 MB are re-written with Ghostscript. It also writes `docs/management/git-log.txt` and `PACKAGE-INFO.md` with the commit.

The zip holds the tracked files of the ref only. The check for `node_modules`, `target`, `dist`, `output`, `.venv` and `.env` found none. The course briefs `PA*-2026.pdf` are left out.

## Result

| Item | Value |
|---|---|
| Documents exported | 64 / 64 (no Mermaid, missing-image or overflow error) |
| PDF pages, largest | `use-case-specification.pdf` 404 pages, 7.7 MB; `use-case-model.pdf` 45 pages, 1.4 MB |
| PDFs total | 19.5 MB |
| `PA5-Group05.zip` | 33 MB, 3,282 files |

Every PDF sits next to its `.md` file: README, Changes, `src/README.md`, `src/constitution.md`, and `docs/` (requirements, analysis-and-design, management including the sprint and AI usage reports, test). These stay Markdown only, as in PA4:
- AI logs (`docs/ai_log/`, 1.6 MB of text);
- evidence and fixture folders;
- Spec Kit artifacts (`specs/`, `src/specs/`).

Compose run, smoke and media retest of the same `main`: [`docs/test/scrum-101-rc-compose-2026-12-13.md`](../../../test/scrum-101-rc-compose-2026-12-13.md) (SCRUM-101).

## Open items before the final ZIP

- [ ] Merge the open PRs that belong in PA5, including #143 (090 nutrition) and #144 (UC-070-01 tests). Then tag the RC and rebuild from that tag.
- [ ] Decide on size: 33 MB. If the upload limit is 20 MB, as in PA4, drop `docs/test/evidence` (7.5 MB) from the ZIP or lower the image quality of `use-case-specification.pdf`.
- [ ] Hiển reviews the PDF layout (A4/A3/A2 sheets, C4 label crowding noted in the dry run).
- [ ] Chung runs QA Audit on the ZIP; record the final tag/SHA here.
- [ ] Add the PA5 demo video link to `README.md` when it is published.
