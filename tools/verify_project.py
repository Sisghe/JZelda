"""Controlla copertura documentale, tipi UML, risorse e corrispondenza degli inventari."""
import argparse
import hashlib
import json
import re
import zipfile
from pathlib import Path
import pymupdf
import javalang
from analyze_project import ROOT, inventory, metrics


def active_lines(text):
    return len({t.position.line for t in javalang.tokenizer.tokenize(text)})


def verify(backup):
    app = inventory()
    tests = inventory(('test',))
    guide = (ROOT / 'docs/GUIDA_STUDIO_JZELDA.md').read_text(encoding='utf-8')
    mapping = (ROOT / 'docs/MAPPATURA_CODICE_CORSO.md').read_text(encoding='utf-8')
    frozen = json.loads((ROOT / 'docs/analisi/inventario-finale.json').read_text(encoding='utf-8'))
    assert metrics(app) == frozen['metrics'], 'Metriche non aggiornate'
    assert [(f['path'], f['sha256']) for f in app] == [(f['path'], f['sha256']) for f in frozen['files']], 'Sorgenti cambiati dopo la generazione'
    declarations = sum(len(c['methods']) for f in app + tests for c in f['classes'])
    assert len(re.findall(r'<a id="m\d+">', guide)) == declarations
    anchors = set(re.findall(r'<a id="([^"]+)">', guide))
    assert all(a in anchors for a in re.findall(r'GUIDA_STUDIO_JZELDA.md#([^\)]+)', mapping))
    assert all(f['path'] in guide and f['path'] in mapping for f in app + tests)
    javadoc_missing = []
    uml = pymupdf.open(ROOT / 'docs/DIAGRAMMA_CLASSI.pdf')
    uml_text = '\n'.join(page.get_text() for page in uml)
    for f in app:
        for c in f['classes']:
            package_path = '' if f['package'] == '(predefinito)' else f['package'].replace('.', '/') + '/'
            html = ROOT / 'javadoc' / (package_path + c['name'] + '.html')
            if not html.exists():
                javadoc_missing.append(str(html))
            fullname = (f['package'] + '.' if f['package'] != '(predefinito)' else '') + c['name']
            assert fullname in uml_text, 'Tipo assente dal PDF: ' + fullname
    assert not javadoc_missing, javadoc_missing
    mvc_violations = []
    for f in app:
        if any('/' + part + '/' in f['path'] for part in ['model', 'entities', 'levels', 'items', 'shop', 'persistence', 'states']):
            if any(x.startswith(('javax.swing', 'jzelda.view')) for x in f['imports']):
                mvc_violations.append(f['path'])
    assert not mvc_violations, mvc_violations
    visual_comparison = {}
    for baseline in sorted((ROOT / 'build/captures/baseline').glob('*.png')):
        final = ROOT / 'build/captures/final' / baseline.name
        # PNG deterministici generati nello stesso ambiente e con gli stessi dati.
        visual_comparison[baseline.name] = baseline.read_bytes() == final.read_bytes()
    assert len(visual_comparison) == 9 and all(visual_comparison.values()), visual_comparison
    before_lines = after_lines = 0
    preserved = []
    with zipfile.ZipFile(backup) as archive:
        for entry in archive.infolist():
            name = entry.filename.replace('\\', '/')
            if name.startswith('src/') and name.endswith('.java'):
                before_lines += active_lines(archive.read(entry).decode('utf-8-sig'))
            if not name.startswith('resources/') or entry.is_dir():
                continue
            current = ROOT / name
            assert current.is_file(), 'Risorsa eliminata: ' + name
            original_hash = hashlib.sha256(archive.read(entry)).hexdigest()
            assert hashlib.sha256(current.read_bytes()).hexdigest() == original_hash, 'Risorsa alterata: ' + name
            preserved.append(dict(path=name, sha256=original_hash))
    after_lines = sum(active_lines((ROOT / f['path']).read_text(encoding='utf-8')) for f in app)
    results = dict(application=metrics(app), test_files=len(tests), documented_declarations=declarations,
                   documentation_coverage='completa per dichiarazioni esplicite',
                   javadoc_types=sum(len(f['classes']) for f in app), uml_pages=len(uml),
                   mvc_direct_gui_imports=mvc_violations, visual_comparison=visual_comparison,
                   original_resource_files_preserved=len(preserved), source_lines_without_comments_before=before_lines,
                   source_lines_without_comments_after=after_lines,
                   note='Conteggi, hash, copertura e PNG verificati automaticamente. Non certifica una partita manuale completa o ascolto audio.')
    (ROOT / 'docs/analisi/verifiche.json').write_text(json.dumps(results, indent=2, ensure_ascii=False), encoding='utf-8')
    (ROOT / 'docs/analisi/risorse-preservate.json').write_text(json.dumps(preserved, indent=2, ensure_ascii=False), encoding='utf-8')
    print(json.dumps(results, indent=2, ensure_ascii=False))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--backup', type=Path, required=True, help='ZIP creato prima del refactoring')
    verify(parser.parse_args().backup)
