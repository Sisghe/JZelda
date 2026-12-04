"""Inventario sintattico riproducibile. Dipendenza di sviluppo: javalang."""
import hashlib
import json
import re
from pathlib import Path

import javalang as j

ROOT = Path(__file__).resolve().parents[1]


def typename(t):
    if t is None:
        return 'void'
    value = t.name
    if getattr(t, 'arguments', None):
        value += '<' + ', '.join(typename(a.type) if a.type else '?' for a in t.arguments) + '>'
    if getattr(t, 'sub_type', None):
        value += '.' + typename(t.sub_type)
    return value + '[]' * len(getattr(t, 'dimensions', None) or [])


def declaration_source(text, node):
    lines = text.splitlines(keepends=True)
    start = sum(map(len, lines[:node.position.line - 1])) + node.position.column - 1
    tokens = list(j.tokenizer.tokenize(text[start:]))
    depth = 0
    opened = False
    for token in tokens:
        if token.value == '{':
            depth += 1
            opened = True
        elif token.value == '}':
            depth -= 1
            if opened and depth == 0:
                break
        elif token.value == ';' and not opened:
            break
    else:
        return text[start:]
    offset = sum(map(len, text[start:].splitlines(keepends=True)[:token.position.line - 1]))
    return text[start:start + offset + token.position.column - 1 + len(token.value)]


def inventory(folders=('src',)):
    result = []
    paths = sorted(path for folder in folders for path in (ROOT / folder).rglob('*.java'))
    for path in paths:
        text = path.read_text(encoding='utf-8-sig')
        tree = j.parse.parse(text)
        classes = []
        for ancestors, node in tree:
            if not isinstance(node, (j.tree.ClassDeclaration, j.tree.InterfaceDeclaration, j.tree.EnumDeclaration)):
                continue
            enclosing = [a.name for a in ancestors if isinstance(a, (j.tree.ClassDeclaration, j.tree.InterfaceDeclaration, j.tree.EnumDeclaration))]
            name = '.'.join(enclosing + [node.name])
            fields, methods = [], []
            if isinstance(node, j.tree.EnumDeclaration):
                for constant in node.body.constants:
                    fields.append(dict(name=constant.name, type=node.name, modifiers=['public', 'static', 'final'],
                                       line=constant.position.line if constant.position else node.position.line,
                                       doc=constant.documentation or '', enum_constant=True))
            body = node.body.declarations if isinstance(node, j.tree.EnumDeclaration) else node.body
            for member in body:
                if isinstance(member, j.tree.FieldDeclaration):
                    for d in member.declarators:
                        fields.append(dict(name=d.name, type=typename(member.type), modifiers=sorted(member.modifiers),
                                           line=member.position.line, doc=member.documentation or ''))
                if isinstance(member, (j.tree.MethodDeclaration, j.tree.ConstructorDeclaration)):
                    source = declaration_source(text, member)
                    calls = sorted(set((n.qualifier + '.' if n.qualifier else '') + n.member for _, n in member.filter(j.tree.MethodInvocation)))
                    writes = sorted(set(re.findall(r'(?:this\.)?\b([a-zA-Z_]\w*)\s*(?:\+=|-=|=(?!=)|\+\+|--)', source)))
                    thrown = sorted(set(n.type.name for _, n in member.filter(j.tree.ClassCreator) if n.type.name.endswith(('Exception', 'Error'))))
                    params = [dict(name=p.name, type=typename(p.type) + ('...' if p.varargs else '')) for p in member.parameters]
                    effective = set(member.modifiers)
                    if isinstance(node, j.tree.InterfaceDeclaration) and 'private' not in effective:
                        effective.add('public')
                        if not effective.intersection({'default', 'static'}):
                            effective.add('abstract')
                    if isinstance(node, j.tree.EnumDeclaration) and isinstance(member, j.tree.ConstructorDeclaration):
                        effective.add('private')
                    methods.append(dict(name=member.name, constructor=isinstance(member, j.tree.ConstructorDeclaration),
                                        params=params, returns=typename(getattr(member, 'return_type', None)),
                                        modifiers=sorted(member.modifiers), effective_modifiers=sorted(effective), line=member.position.line,
                                        doc=member.documentation or '', source=source, calls=calls, writes=writes,
                                        throws=member.throws or [], guards=thrown))
            extends = getattr(node, 'extends', None)
            if extends and not isinstance(extends, list):
                extends = [extends]
            classes.append(dict(name=name, simple=node.name, kind=type(node).__name__, modifiers=sorted(node.modifiers), doc=node.documentation or '',
                                line=node.position.line, fields=fields, methods=methods,
                                extends=[typename(t) for t in (extends or [])],
                                implements=[typename(t) for t in (getattr(node, 'implements', None) or [])]))
        result.append(dict(path=path.relative_to(ROOT).as_posix(), package=tree.package.name if tree.package else '(predefinito)',
                           imports=[i.path for i in tree.imports], classes=classes, lines=len(text.splitlines()),
                           sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    return result


def metrics(data):
    classes = [c for f in data for c in f['classes']]
    return dict(packages=len({f['package'] for f in data}), files=len(data),
                classes=sum(c['kind'] != 'InterfaceDeclaration' for c in classes),
                interfaces=sum(c['kind'] == 'InterfaceDeclaration' for c in classes),
                methods=sum(not m['constructor'] for c in classes for m in c['methods']),
                constructors=sum(m['constructor'] for c in classes for m in c['methods']),
                lines=sum(f['lines'] for f in data), external_dependencies=0)


if __name__ == '__main__':
    import sys
    data = inventory()
    output = ROOT / (sys.argv[1] if len(sys.argv) > 1 else 'build/final-inventory.json')
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(dict(metrics=metrics(data), files=data), ensure_ascii=False, indent=2), encoding='utf-8')
    print(json.dumps(metrics(data)))
