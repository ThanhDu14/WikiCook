# Usage: python3 -I shrink-images.py <dir>
# Shrinks PNG/JPEG files over 30 KB in place, keeping their names so Markdown links still work:
# at most 880 x 1300 px; PNGs reduced to a 64-colour palette, JPEGs re-saved at quality 75.
import sys
from pathlib import Path
from PIL import Image

MAX_W, MAX_H, MIN_BYTES = 880, 1300, 30_000
before = after = 0
for p in Path(sys.argv[1]).rglob('*'):
    ext = p.suffix.lower()
    if ext not in ('.png', '.jpg', '.jpeg') or p.stat().st_size < MIN_BYTES:
        continue
    size = p.stat().st_size
    im = Image.open(p)
    im.load()
    scale = min(1, MAX_W / im.width, MAX_H / im.height)
    if scale < 1:
        im = im.resize((round(im.width * scale), round(im.height * scale)), Image.LANCZOS)
    tmp = p.with_name(p.name + '.tmp')
    if ext == '.png':
        im = im.convert('RGBA') if 'A' in im.getbands() else im.convert('RGB')
        im.quantize(64, method=Image.Quantize.FASTOCTREE if im.mode == 'RGBA' else Image.Quantize.MEDIANCUT) \
          .save(tmp, 'PNG', optimize=True)
    else:
        im.convert('RGB').save(tmp, 'JPEG', quality=75, optimize=True)
    if tmp.stat().st_size < size:
        tmp.replace(p)
    else:
        tmp.unlink()
    before += size
    after += p.stat().st_size
print(f'images: {before / 1e6:.1f} MB -> {after / 1e6:.1f} MB')
