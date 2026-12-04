"""Legge tutte le pagine delle dispense locali e conserva riferimenti verificabili."""
import json
import argparse
import hashlib
from pathlib import Path
from pypdf import PdfReader

ROOT = Path(__file__).resolve().parents[1]
output = ROOT / 'build/course'
output.mkdir(parents=True, exist_ok=True)
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--main-pdf', type=Path, help='Percorso del PDF principale JAVA Uni.pdf')
args = parser.parse_args()
catalog = []
for path in sorted((ROOT / 'lezioni').glob('*.pdf')):
    reader = PdfReader(path)
    pages = []
    for i, page in enumerate(reader.pages, 1):
        text = page.extract_text() or ''
        pages.append(dict(page=i, text=text))
    (output / (path.stem + '.txt')).write_text('\n\n'.join(f'PAGINA {p["page"]}\n{p["text"]}' for p in pages), encoding='utf-8')
    catalog.append(dict(file=path.relative_to(ROOT).as_posix(), pages=pages))
(output / 'catalog.json').write_text(json.dumps(catalog, ensure_ascii=False, indent=2), encoding='utf-8')
print(f'Letti {len(catalog)} PDF, {sum(len(p["pages"]) for p in catalog)} pagine.')
if args.main_pdf:
    source = args.main_pdf.resolve()
    reader = PdfReader(source)
    pages = [dict(page=i + 1, text=p.extract_text() or '') for i, p in enumerate(reader.pages)]
    (output / 'JAVA_Uni.json').write_text(json.dumps(pages, ensure_ascii=False, indent=2), encoding='utf-8')
    metadata = dict(path=source.as_posix(), bytes=source.stat().st_size, pages=len(pages), sha256=hashlib.sha256(source.read_bytes()).hexdigest())
    destination = ROOT / 'docs/analisi/fonte-corso.json'
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(json.dumps(metadata, ensure_ascii=False, indent=2), encoding='utf-8')
    print(f'Letto integralmente il PDF principale: {len(pages)} pagine.')
else:
    print('Per rigenerare la mappatura principale indicare --main-pdf con il percorso di JAVA Uni.pdf.')
