#!/usr/bin/env bash
# Build PA5-Group05.zip from one git ref (SCRUM-117).
# Usage: tools/release/package-pa5.sh <git-ref> <out-dir>
#
# The zip holds the tracked files of <git-ref> (so no node_modules, target, dist, output, .venv or .env), a PDF next to
# each PA1–PA5 document (README, Changes, src/README, src/constitution and docs/, except AI logs, evidence and fixtures,
# which stay Markdown only) and docs/management/git-log.txt. PDFs come from the team exporter tools/pdf/export.cjs
# (Mermaid, images and wide tables checked; any error fails the document), run in a worktree of <git-ref> so its
# manifest records that commit. Needs Node 22+, google-chrome or CHROMIUM_EXECUTABLE_PATH, Ghostscript, poppler-utils
# and python3 with Pillow.
set -uo pipefail

repo="$(git rev-parse --show-toplevel)"
ref="$1"; out="$(mkdir -p "$2" && cd "$2" && pwd)"
tool="$(cd "$(dirname "$0")" && pwd)"
sha="$(git -C "$repo" rev-parse --short "$ref")"
pkg="$out/PA5-Group05"; wt="$out/worktree"
export CHROMIUM_EXECUTABLE_PATH="${CHROMIUM_EXECUTABLE_PATH:-$(command -v google-chrome || command -v chromium)}"

rm -rf "$pkg" "$out/PA5-Group05.zip" "$out/report.txt"
git -C "$repo" worktree remove --force "$wt" 2>/dev/null; rm -rf "$wt"
git -C "$repo" worktree add -q --detach "$wt" "$ref" || exit 1
npm ci --prefix "$wt/tools/pdf" --no-audit --no-fund --loglevel=error || exit 1

mkdir -p "$pkg"
git -C "$repo" archive "$ref" | tar -x -C "$pkg"
# Screenshots are shrunk in the worktree (before they are embedded in the PDFs) and in the package.
python3 -I "$tool/shrink-images.py" "$wt/docs"
python3 -I "$tool/shrink-images.py" "$pkg"
# The course's own assignment briefs are not group work.
rm -f "$pkg"/docs/management/PA[0-9]-2026.pdf

mapfile -t docs < <(cd "$pkg" && { printf '%s\n' README.md Changes.md src/README.md src/constitution.md;
  find docs -name '*.md' -not -path 'docs/ai_log/*' -not -path '*/evidence/*' -not -path '*/fixtures/*' \
    -not -path 'docs/superpowers/*'; } | while read -r f; do [[ -f "$f" ]] && echo "$f"; done | sort -u)

fail=0
for d in "${docs[@]}"; do
  rm -rf "$wt/output/pdf"
  if ! log=$(cd "$wt" && node tools/pdf/export.cjs "$d" 2>&1); then
    echo "PDF FAIL $d: $(tail -c 400 <<<"$log" | tr '\n' ' ')" | tee -a "$out/report.txt"; fail=1; continue
  fi
  name="$(basename "$d" .md)"; pdf="$pkg/${d%.md}.pdf"
  mv "$wt/output/pdf/$name.pdf" "$pdf"
  # Chrome PDFs are large: re-write the big ones with Ghostscript, images as 100 dpi JPEG.
  if (( $(stat -c %s "$pdf") > 1500000 )); then
    gs -q -dNOPAUSE -dBATCH -dSAFER -sDEVICE=pdfwrite -dPDFSETTINGS=/ebook -dColorImageResolution=100 \
      -dGrayImageResolution=100 -sOutputFile="$out/gs.pdf" "$pdf" && mv "$out/gs.pdf" "$pdf"
  fi
  printf '%-75s %4s pages %6s KB\n' "$d" "$(pdfinfo "$pdf" | awk '/^Pages/{print $2}')" \
    "$(( $(stat -c %s "$pdf") / 1024 ))" | tee -a "$out/report.txt"
done

git -C "$repo" log --graph --decorate=short --date=format:'%Y-%m-%d %H:%M' \
  --format='%h  %ad  %<(24,trunc)%an %s%d' "$ref" > "$pkg/docs/management/git-log.txt"
cat > "$pkg/PACKAGE-INFO.md" <<INFO
# PA5-Group05 package

- Source: \`$ref\` at commit \`$(git -C "$repo" rev-parse "$ref")\`
- Built: $(date '+%Y-%m-%d %H:%M %z') with \`tools/release/package-pa5.sh\`
- PDFs: next to each Markdown document listed in \`tools/release/package-pa5.sh\`; AI logs, evidence and fixtures are Markdown only.
- Git log: \`docs/management/git-log.txt\`
INFO

(cd "$out" && zip -qr -9 -X PA5-Group05.zip PA5-Group05)
git -C "$repo" worktree remove --force "$wt"
echo "commit $sha, documents ${#docs[@]}, PDFs $(find "$pkg" -name '*.pdf' | wc -l), zip $(du -h "$out/PA5-Group05.zip" | cut -f1), files $(unzip -Z1 "$out/PA5-Group05.zip" | wc -l)" | tee -a "$out/report.txt"
if unzip -Z1 "$out/PA5-Group05.zip" | grep -E '(^|/)(node_modules|target|dist|output|\.venv)/|(^|/)\.env$'; then
  echo "FORBIDDEN PATHS IN ZIP" | tee -a "$out/report.txt"; fail=1
fi
exit $fail
