"""Completa commenti e tag senza riscrivere i corpi dei metodi."""
import html
import re
from pathlib import Path
from analyze_project import ROOT, inventory
from code_descriptions import summary, param, clean_doc


def patch_comments():
    data = inventory()
    missing = []
    for f in data:
        for c in f['classes']:
            for m in c['methods']:
                try:
                    summary(c['name'], m)
                except ValueError as ex:
                    missing.append(str(ex))
    if missing:
        raise ValueError('\n'.join(missing))
    for f in data:
        path = ROOT / f['path']
        source = path.read_text(encoding='utf-8')
        lines = source.splitlines(keepends=True)
        edits = []
        for c in f['classes']:
            for m in c['methods']:
                if 'public' not in m['modifiers'] and 'protected' not in m['modifiers'] and c['kind'] != 'InterfaceDeclaration':
                    continue
                start = sum(map(len, lines[:m['line'] - 1]))
                # Eventuali annotazioni appartengono alla dichiarazione e restano sotto il commento.
                anchor = start
                while anchor > 0:
                    previous = source.rfind('\n', 0, anchor - 1) + 1
                    if source[previous:anchor].lstrip().startswith('@'):
                        anchor = previous
                    else:
                        break
                before = source[:anchor].rstrip()
                if before.endswith('*/'):
                    comment_start = before.rfind('/**')
                    if comment_start >= 0 and before[comment_start:] == m['doc']:
                        anchor = source.rfind('\n', 0, comment_start) + 1
                indent = re.match(r'\s*', lines[m['line'] - 1]).group().replace('\n', '')
                description = summary(c['name'], m)
                # Gli accessor mantengono la descrizione originale ma ricevono tag completi.
                result = [indent + '/**', indent + ' * ' + html.escape(description, quote=False)]
                if m['params']:
                    result.append(indent + ' *')
                for p in m['params']:
                    result.append(indent + ' * @param ' + p['name'] + ' ' + html.escape(param(p['name']), quote=False))
                if not m['constructor'] and m['returns'] != 'void':
                    old_return = re.search(r'@return\s+([^@]*?)(?:\*/|\n\s*\*\s*@|$)', m['doc'], re.S)
                    returns = clean_doc('/** @return ' + old_return[1].strip() + ' */') if old_return else description
                    returns = returns.removeprefix('Restituisce ').rstrip('.')
                    result.append(indent + ' * @return ' + html.escape(returns[:1].lower() + returns[1:], quote=False))
                for exception in sorted(set(m['throws'] + m['guards'])):
                    result.append(indent + ' * @throws ' + exception + ' se i dati non rispettano il contratto o l’operazione delegata non riesce')
                result.append(indent + ' */')
                edits.append((anchor, start, '\n'.join(result) + '\n' + source[sum(map(len, lines[:m['line'] - 1])):start]))
                # L'intervallo termina prima delle annotazioni, non prima del metodo.
                declaration_anchor = start
                while declaration_anchor > 0:
                    prev = source.rfind('\n', 0, declaration_anchor - 1) + 1
                    if source[prev:declaration_anchor].lstrip().startswith('@'):
                        declaration_anchor = prev
                    else:
                        break
                edits[-1] = (anchor, declaration_anchor, '\n'.join(result) + '\n')
        for start, end, replacement in sorted(edits, reverse=True):
            source = source[:start] + replacement + source[end:]
        path.write_text(source, encoding='utf-8')
    print('Javadoc completata per metodi pubblici, protetti e contratti delle interfacce.')


if __name__ == '__main__':
    patch_comments()
