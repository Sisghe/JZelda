"""Diagrammi UML delle classi reali e schede complete in un PDF leggibile."""
import html
import json
import re
import subprocess
from collections import defaultdict
from pathlib import Path
import pymupdf as fitz
from pypdf import PdfReader, PdfWriter
from reportlab.lib import colors
from reportlab.lib.pagesizes import A3, landscape
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import mm
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak, Preformatted
from analyze_project import ROOT, inventory

DATA = inventory()
WORK = ROOT / 'build/uml'
WORK.mkdir(parents=True, exist_ok=True)
DEST = ROOT / 'docs'
WIDTH, HEIGHT = landscape(A3)
styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name='SmallCode', fontName='Courier', fontSize=8, leading=10))
styles.add(ParagraphStyle(name='Subtle', fontSize=9, leading=12, textColor=colors.HexColor('#465365')))
CLASSES = {c['name']: (f, c) for f in DATA for c in f['classes']}
TOP = {c['simple']: c['name'] for f in DATA for c in f['classes'] if '.' not in c['name']}


def resolve_field_type(token, current):
    if token in TOP:
        return TOP[token]
    parent = current.rsplit('.', 1)[0] if '.' in current else current
    return next((name for name in [current + '.' + token, parent + '.' + token] if name in CLASSES), None)


def fullname(f, c):
    return (f['package'] + '.' if f['package'] != '(predefinito)' else '') + c['name']


def footer(canvas, doc):
    canvas.setFont('Helvetica', 9)
    canvas.setFillColor(colors.HexColor('#465365'))
    canvas.drawString(16*mm, 10*mm, 'JZelda | Struttura finale | Java 11 | 30 novembre 2026')


def page_from_graph(name, title, dot, subtitle):
    source = WORK / (name + '.dot')
    source.write_text(dot, encoding='utf-8')
    subprocess.run(['dot', '-Tpdf', str(source), '-o', str(WORK / (name + '-graph.pdf'))], check=True, capture_output=True)
    target = WORK / (name + '.pdf')
    canvas = fitz.open()
    page = canvas.new_page(width=WIDTH, height=HEIGHT)
    page.insert_text((44, 38), title, fontsize=19, color=(.10, .18, .28))
    page.insert_text((44, 58), subtitle, fontsize=10, color=(.28, .34, .41))
    graph = fitz.open(WORK / (name + '-graph.pdf'))
    page.show_pdf_page(fitz.Rect(30, 78, WIDTH-30, HEIGHT-45), graph, 0, keep_proportion=True)
    page.insert_text((44, HEIGHT-22), 'Classi complete nelle schede successive. Freccia vuota: ereditarieta; tratteggio: interfaccia; linea: riferimento in un campo.', fontsize=8)
    canvas.save(target)
    return target


def visibility(member):
    modifiers = member.get('effective_modifiers', member['modifiers'])
    return '+' if 'public' in modifiers else '#' if 'protected' in modifiers else '-' if 'private' in modifiers else '~'


def build():
    writer = PdfWriter()
    titlefile = WORK / 'title.pdf'
    doc = SimpleDocTemplate(str(titlefile), pagesize=landscape(A3), leftMargin=22*mm, rightMargin=22*mm, topMargin=22*mm, bottomMargin=20*mm)
    intro = [Paragraph('JZelda - Diagramma delle classi', styles['Title']), Spacer(1, 10*mm),
             Paragraph('Struttura finale verificata sui sorgenti applicativi', styles['Heading1']),
             Paragraph(f'{len(DATA)} file Java, {len(CLASSES)} tipi dichiarati (incluse classi annidate ed enum). Il package patterns non esiste nella struttura finale; Observer e servizi sono collocati in model.', styles['Normal']), Spacer(1, 6*mm),
             Paragraph('Come leggere il documento', styles['Heading2']),
             Paragraph('La vista iniziale mostra i collegamenti principali di MVC. Le tavole per package rappresentano tutti i tipi dichiarati e le relazioni extends/implements o i riferimenti conservati nei campi. I riquadri esterni grigi identificano tipi realmente usati fuori dal package. Le schede finali espandono tutti gli attributi, costruttori e metodi dichiarati, compresi i privati.', styles['Normal']), Spacer(1, 6*mm),
             Paragraph('Legenda UML', styles['Heading2']),
             Paragraph('+ pubblico; - privato; # protetto; ~ visibile nel package. Triangolo vuoto: ereditarieta. Linea tratteggiata con triangolo: realizzazione di interfaccia. Freccia normale: riferimento mantenuto in un attributo, senza inventare proprieta esclusiva o molteplicita. Tipi in corsivo concettuale abstract/interface/enum sono indicati dallo stereotipo.', styles['Normal']), Spacer(1, 6*mm),
             Paragraph('Perimetro', styles['Heading2']),
             Paragraph('Le tavole dei collegamenti omettono le dipendenze transitorie nei corpi dei metodi, consultabili nell’inventario e nella guida. Non compaiono vecchie classi eliminate o Factory Method/Abstract Factory non implementati. Swing, audio e geometria restano API di libreria; non sono classi applicative aggiunte. I programmi di test sono descritti nella guida e non fanno parte del diagramma applicativo.', styles['Normal'])]
    doc.build(intro, onFirstPage=footer, onLaterPages=footer)
    writer.append(str(titlefile))
    overview = '''digraph G {
      graph [rankdir=LR, bgcolor="transparent", nodesep=.55, ranksep=.8];
      node [shape=box, style="rounded,filled", fillcolor="#edf4fb", color="#50677b", fontname="Arial", fontsize=13];
      edge [fontname="Arial", fontsize=10, color="#50677b"];
      JZelda -> GameLauncher [label="main / EDT"];
      GameLauncher -> GameModel [label="crea"];
      GameLauncher -> GameView [label="crea"];
      GameLauncher -> GameController [label="crea e collega"];
      GameController -> GameModel [label="Command / update"];
      GameView -> GamePanel [label="contiene"];
      GamePanel -> GameModel [label="legge"];
      GameModel -> GameServices [label="servizi"];
      GameModel -> Player [label="giocatore"];
      GameModel -> LevelManager [label="stanze"];
      GameModel -> GameState [label="delega"];
      GameModel -> AbstractObservableModel [arrowhead=empty];
      GameView -> ModelObserver [style=dashed, arrowhead=empty];
      AbstractObservableModel -> ModelObserver [label="notifica"];
      GameState [label="<<interface>>\\nGameState"];
      ModelObserver [label="<<interface>>\\nModelObserver"];
    }'''
    writer.append(str(page_from_graph('overview', 'Collegamenti principali di MVC', overview, 'Le frecce etichettate crea/legge/delega indicano il flusso; le frecce a triangolo le relazioni di tipo.')))
    by_package = defaultdict(list)
    for f in DATA:
        by_package[f['package']].extend((f, c) for c in f['classes'])
    puml = ['@startuml', 'hide empty members', 'skinparam classAttributeIconSize 0']
    for package, entries in sorted(by_package.items()):
        nodes = {c['name'] for f, c in entries}
        graph = ['digraph G {', 'graph [rankdir=TB, bgcolor="transparent", nodesep=.20, ranksep=.50];',
                 'node [shape=box, fontname="Arial", fontsize=11, style=filled, fillcolor="#edf4fb", color="#50677b", margin=".12,.09"];',
                 'edge [fontname="Arial", fontsize=8, color="#50677b"];']
        external = set()
        relations = set()
        for f, c in entries:
            kind = 'interface' if c['kind'] == 'InterfaceDeclaration' else 'enum' if c['kind'] == 'EnumDeclaration' else 'abstract' if 'abstract' in c['modifiers'] else 'class'
            short = c['name']
            graph.append(json.dumps(short) + ' [label=' + json.dumps('<<' + kind + '>>\\n' + short).replace('\\\\n', '\\n') + '];')
            for base in c['extends']:
                relations.add((short, base, 'inherit', ''))
                if base not in nodes:
                    external.add(base)
            for base in c['implements']:
                relations.add((short, base, 'implement', ''))
                if base not in nodes:
                    external.add(base)
            for field in c['fields']:
                for token in re.findall(r'[A-Z]\w*', field['type']):
                    dest = resolve_field_type(token, short)
                    if dest and dest != short:
                        relations.add((short, dest, 'field', field['name']))
                        if dest not in nodes:
                            external.add(dest)
            if '.' in c['name']:
                parent = c['name'].rsplit('.', 1)[0]
                relations.add((short, parent, 'nested', 'annidata'))
            alias = fullname(f, c)
            puml_kind = 'abstract class' if kind == 'abstract' else kind
            puml += [f'{puml_kind} "{alias}" as {alias.replace(".", "_")} {{']
            puml += ['  ' + visibility(x) + ' ' + x['name'] + ' : ' + x['type'] for x in c['fields']]
            for m in c['methods']:
                args = ', '.join(p['name'] + ' : ' + p['type'] for p in m['params'])
                puml.append('  ' + visibility(m) + ' ' + m['name'] + '(' + args + ')' + ('' if m['constructor'] else ' : ' + m['returns']))
            puml += ['}']
        for dest in external:
            graph.append(json.dumps(dest) + ' [fillcolor="#f1f1f1", color="#aaaaaa"];')
        for src, dest, relation, label in sorted(relations):
            attr = 'arrowhead=empty' if relation == 'inherit' else 'arrowhead=empty,style=dashed' if relation == 'implement' else 'style=dotted,arrowhead=none' if relation == 'nested' else 'arrowhead=vee'
            graph.append(json.dumps(src) + ' -> ' + json.dumps(dest) + ' [' + attr + ',label=' + json.dumps(label) + '];')
        graph.append('}')
        name = 'package-' + package.replace('.', '-')
        writer.append(str(page_from_graph(name, 'Package ' + package, '\n'.join(graph), 'Tutti i tipi del package; contesto esterno in grigio. Le operazioni sono espanse nelle schede finali.')))
    # Relazioni globali in PlantUML con identita complete non ambigue.
    for name, (f, c) in CLASSES.items():
        alias = fullname(f, c).replace('.', '_')
        for base in c['extends'] + c['implements']:
            if base in CLASSES:
                bf, bc = CLASSES[base]
                puml.append(fullname(bf, bc).replace('.', '_') + (' <|.. ' if base in c['implements'] else ' <|-- ') + alias)
        for field in c['fields']:
            for token in set(re.findall(r'[A-Z]\w*', field['type'])):
                resolved = resolve_field_type(token, name)
                if resolved and resolved != name:
                    bf, bc = CLASSES[resolved]
                    puml.append(alias + ' --> ' + fullname(bf, bc).replace('.', '_') + ' : ' + field['name'])
    puml.append('@enduml')
    (DEST / 'DIAGRAMMA_CLASSI.puml').write_text('\n'.join(puml) + '\n', encoding='utf-8')
    # Schede complete, una classe alla volta, suddivise automaticamente su piu pagine.
    details = WORK / 'details.pdf'
    doc = SimpleDocTemplate(str(details), pagesize=landscape(A3), leftMargin=18*mm, rightMargin=18*mm, topMargin=16*mm, bottomMargin=18*mm)
    story = []
    for f in DATA:
        for c in f['classes']:
            if story:
                story.append(PageBreak())
            story += [Paragraph(html.escape(fullname(f, c)), styles['Heading1']),
                      Paragraph(html.escape(f['path']), styles['Subtle']), Spacer(1, 4*mm)]
            inheritance = 'Estende: ' + ', '.join(c['extends']) + ' | Implementa: ' + ', '.join(c['implements'])
            story.append(Paragraph(html.escape(inheritance), styles['Normal']))
            story.append(Paragraph('Attributi e costanti', styles['Heading2']))
            for x in c['fields']:
                line = visibility(x) + ' ' + x['name'] + ' : ' + x['type'] + (' {static}' if 'static' in x['modifiers'] else '')
                story.append(Preformatted(line, styles['SmallCode'], maxLineLength=180))
            if not c['fields']:
                story.append(Paragraph('Nessun attributo dichiarato.', styles['Normal']))
            story.append(Paragraph('Costruttori e operazioni dichiarate', styles['Heading2']))
            for m in c['methods']:
                line = visibility(m) + ' ' + m['name'] + '(' + ', '.join(p['name'] + ' : ' + p['type'] for p in m['params']) + ')'
                if not m['constructor']:
                    line += ' : ' + m['returns']
                if 'static' in m['modifiers']:
                    line += ' {static}'
                if 'abstract' in m['effective_modifiers']:
                    line += ' {abstract}'
                story.append(Preformatted(line, styles['SmallCode'], maxLineLength=180, splitChars=', '))
            if not c['methods']:
                story.append(Paragraph('Nessun metodo esplicitamente dichiarato.', styles['Normal']))
    doc.build(story, onFirstPage=footer, onLaterPages=footer)
    writer.append(str(details))
    target = DEST / 'DIAGRAMMA_CLASSI.pdf'
    with target.open('wb') as stream:
        writer.write(stream)
    # Numerazione globale dopo l'unione, senza alterare il contenuto dei diagrammi.
    pdf = fitz.open(target)
    toc = [[1, 'Introduzione e legenda', 1], [1, 'Collegamenti principali MVC', 2]]
    known_types = {fullname(f, c) for f in DATA for c in f['classes']}
    for index, page in enumerate(pdf, 1):
        lines = page.get_text().splitlines()
        if lines and lines[0].startswith('Package '):
            toc.append([1, lines[0], index])
        for line in lines[:3]:
            if line in known_types:
                toc.append([1, line, index])
        page.insert_text((WIDTH-100, HEIGHT-18), f'{index} / {len(pdf)}', fontsize=9)
    pdf.set_toc(toc)
    numbered = WORK / 'numbered.pdf'
    pdf.save(numbered)
    pdf.close()
    target.write_bytes(numbered.read_bytes())
    print(f'UML: {len(CLASSES)} tipi e {len(PdfReader(target).pages)} pagine A3 orizzontali.')


if __name__ == '__main__':
    build()
