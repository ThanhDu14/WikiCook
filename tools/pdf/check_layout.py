"""Render contact sheets and report PDF page bounds; run from repository root."""
import json
from pathlib import Path
import pymupdf as fitz
from PIL import Image, ImageDraw

out = Path('tmp/pdfs/inspection')
out.mkdir(parents=True, exist_ok=True)
reports = []
for name in ['architecture','use-case-specification']:
    document = fitz.open(f'output/pdf/{name}.pdf')
    pages = []
    for number, page in enumerate(document):
        pix = page.get_pixmap(matrix=fitz.Matrix(0.36,0.36), alpha=False)
        im = Image.frombytes('RGB',[pix.width,pix.height],pix.samples)
        im.save(out/f'{name}-{number+1:03}.png')
        blocks=page.get_text('dict', flags=fitz.TEXTFLAGS_DICT & ~fitz.TEXT_PRESERVE_IMAGES)['blocks']
        spans=[span for block in blocks if block['type']==0 for line in block['lines'] for span in line['spans']]
        outside=[span['text'] for span in spans if span['bbox'][0]<-1 or span['bbox'][2]>page.rect.width+1 or span['bbox'][1]<-1 or span['bbox'][3]>page.rect.height+1]
        text=page.get_text()
        pages.append({'page':number+1,'width':round(page.rect.width),'height':round(page.rect.height),
                      'characters':len(text),'images':len(page.get_images()),'outside':outside,
                      'smallest_font':round(min([s['size'] for s in spans if len(s['text'].strip())>3],default=0),2)})
    for start in range(0,len(pages),30):
        sheet=Image.new('RGB',(1250,1800),'#d5dde1');draw=ImageDraw.Draw(sheet)
        for index,entry in enumerate(pages[start:start+30]):
            im=Image.open(out/f'{name}-{entry["page"]:03}.png');im.thumbnail((238,270))
            x=(index%5)*250+6;y=(index//5)*300+22
            sheet.paste(im,(x,y));draw.text((x,y-17),str(entry['page']),fill='black')
        sheet.save(out/f'{name}-contact-{start//30+1:02}.jpg')
    report={'name':name,'pages':len(pages),'landscape':[p['page'] for p in pages if p['width']>p['height']],
            'blank_candidates':[p['page'] for p in pages if p['characters']<60 and not p['images']],
            'out_of_page':[p for p in pages if p['outside']], 'details':pages}
    reports.append(report)
    print(name,report['pages'],'pages; landscape',report['landscape'],'blank',report['blank_candidates'],'out of page',len(report['out_of_page']))
Path('output/pdf/inspection.json').write_text(json.dumps(reports,indent=2))
