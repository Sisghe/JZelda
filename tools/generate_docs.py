"""Genera guida e mappatura complete a partire dai sorgenti effettivi e dal PDF letto."""
import hashlib
import json
import re
from collections import defaultdict
from pathlib import Path
from analyze_project import ROOT, inventory, metrics
from code_descriptions import summary, param, clean_doc, words, field_meaning

DOCS = ROOT / 'docs'
APP = inventory()
TESTS = inventory(('test',))
FILES = APP + TESTS
PAGES = json.loads((ROOT / 'build/course/JAVA_Uni.json').read_text(encoding='utf-8'))

CATEGORIES = {
    'A': 'Fondamenti Java verificati nel corso', 'B': 'Pattern e architettura verificati nel corso',
    'C': 'Swing', 'D': 'AWT e Java 2D', 'E': 'API audio Java Sound',
    'F': 'API standard aggiuntive e persistenza', 'G': 'Regole e algoritmi di JZelda',
    'H': 'Tecniche aggiuntive e strumenti di verifica',
}
CORE = {'GameModel', 'Player', 'GameController', 'JZelda', 'GameLauncher', 'GameState',
        'Entity', 'Enemy', 'EnemyBehavior', 'AbstractObservableModel', 'ModelObserver'}
ALL_NAMES = {c['simple']: f['path'] for f in FILES for c in f['classes'] if '.' not in c['name']}
DEPENDENCIES = {}
USERS = defaultdict(set)
for f in FILES:
    text = (ROOT / f['path']).read_text(encoding='utf-8')
    # I nomi sono unici per le classi top-level del progetto. Si ignorano commenti e import.
    text = re.sub(r'/\*.*?\*/|//[^\n]*|^import [^;]+;', '', text, flags=re.S | re.M)
    dependencies = {name for name in ALL_NAMES if name not in [c['simple'] for c in f['classes']]
                    and re.search(r'\b' + name + r'\b', text)}
    DEPENDENCIES[f['path']] = sorted(dependencies)
    for name in dependencies:
        USERS[ALL_NAMES[name]].add(f['path'])


def role(f):
    p = f['package']
    if f['path'].endswith('/GameServices.java'):
        return 'Servizi ausiliari (dipendenze del Model)'
    if f['path'].startswith('test/'):
        return 'Supporto: verifiche automatiche'
    if '.view' in p:
        return 'View'
    if '.controller' in p:
        return 'Controller'
    if any(x in p for x in ['.app', '.audio', '.resources']) or f['path'] == 'src/JZelda.java':
        return 'Servizi ausiliari / avvio'
    return 'Model (dominio, stati o persistenza)'


def patterns(c):
    name = c['simple']
    result = []
    if name in ['AbstractObservableModel', 'ModelObserver', 'ModelEvent', 'GameView', 'GameModel']:
        result.append(('Observer', 793))
    if name in ['Enemy', 'EnemyBehavior', 'ReaperBehavior', 'MageRangedBehavior', 'ReaperEnemy', 'MageEnemy']:
        result.append(('Strategy', 778))
    if name in ['EntityFactory', 'ItemFactory', 'LevelFactory']:
        result.append(('Simple Factory', 805))
    if name in ['AudioManager', 'ResourceManager']:
        result.append(('Singleton', 815))
    if name.endswith('Command') or name == 'GameController':
        result.append(('Command', 827))
    return result


def concepts(f, c, m=None, field=None):
    source = m['source'] if m else (field['type'] if field else (ROOT / f['path']).read_text(encoding='utf-8'))
    name = m['name'] if m else ''
    cats = {'A'}
    topics = [('classi, campi, metodi e costruttori', 202)]
    if field:
        topics.append(('incapsulamento', 232))
    if c['extends']:
        topics.append(('ereditarietà e override', 411))
    if c['implements'] or c['kind'] == 'InterfaceDeclaration':
        topics.append(('interfacce e polimorfismo', 516))
    if any(x in source for x in ['List<', 'Set<', 'Map<', '.stream()', '.forEach(', '.add(', '.put(']):
        topics.extend([('collezioni', 604), ('generics', 725)])
    if 'Map<' in source or '.sorted(' in source:
        topics.append(('mappe e ordinamento', 624))
    if '->' in source:
        topics.append(('lambda', 835))
    if '::' in source:
        topics.append(('riferimenti a metodi', 849))
    if '.stream()' in source or 'Stream<' in source or '.collect(' in source:
        topics.append(('Stream', 933))
    if 'Optional' in source or '.orElse' in source:
        topics.append(('Optional', 929))
    if 'throw ' in source or 'catch (' in source or (m and m['throws']):
        topics.append(('eccezioni', 554))
    if m and 'default' in m['modifiers']:
        topics.append(('metodi default', 838))
    if not m or name in ['getInstance', 'execute', 'getName', 'update', 'handleCommand', 'addObserver',
                         'removeObserver', 'notifyObservers', 'onModelChanged', 'createEnemy', 'createItem', 'createById', 'createLevel'] or m['constructor']:
        pats = patterns(c) if not field or field['name'] in ['INSTANCE', 'observers', 'behavior', 'currentState', 'states'] else []
        if pats:
            cats.add('B')
            topics.extend(pats)
    view = '.view' in f['package']
    if any(x in source for x in ['SwingUtilities', 'new Timer(', 'JOptionPane', 'JFrame', 'JPanel']):
        cats.add('C')
    if view:
        if not m or name in ['GameView', 'GamePanel', 'paintComponent', 'onModelChanged', 'focusGame', 'addGameKeyListener', 'promptForProfileNickname']:
            cats.add('C')
        if c['simple'] != 'GameView' or (m and any(x in source for x in ['BorderLayout', 'KeyListener'])):
            cats.add('D')
    if any(x in source for x in ['Graphics', 'Rectangle2D', 'BufferedImage', 'KeyEvent', 'ActionEvent', 'ImageIO', 'RenderingHints', 'AffineTransform']):
        cats.add('D')
    if f['package'].endswith('.audio') and (not m or any(x in source for x in ['Clip', 'AudioSystem', 'FloatControl', 'playClip', 'play(', 'AudioInputStream'])):
        cats.add('E')
    if f['package'].endswith('.persistence') or any(x in source for x in ['Files.', 'Path', 'Properties', 'System.currentTimeMillis', '.matches(', 'Pattern.', 'ImageIO', 'FileInputStream', 'Reader', 'Writer']):
        cats.add('F')
    if role(f).startswith('Model') or '.commands' in f['package']:
        # Gli oggetti degli eventi e i servizi non contengono regole del videogioco.
        if c['simple'] not in ['AbstractObservableModel', 'ModelEvent', 'ModelObserver', 'GameServices']:
            cats.add('G')
    if f['path'].startswith('test/') or 'synchronized' in source or 'AffineTransform' in source or '.getClass()' in source or 'Pattern.' in source:
        cats.add('H')
    if view and m and any(x in source for x in ['model.', 'player.', 'enemy.', 'mage.', 'fireball.']):
        # Disegno di dati del gioco, non implementazione delle regole.
        pass
    # B indica solo pattern attestati dal PDF: State/MVC/Repository sono spiegati separatamente.
    return sorted(cats), list(dict.fromkeys(topics))


def difficulty(m):
    size = len(m['source'].splitlines())
    return 'Bassa' if size <= 10 else 'Media' if size <= 35 else 'Alta'


def priority(c, m=None):
    if c['simple'] in CORE:
        return '1 - essenziale'
    if c['simple'] in ['GamePanel', 'ResourceManager', 'FileRunSaveRepository', 'DungeonValidator'] and m and m['name'].startswith(('draw', 'loadPlayer', 'cluster', 'validate')):
        return '3 - dettaglio dopo il flusso'
    return '2 - consolidamento'


def ref(topics):
    return '; '.join(f'{name}: p. {page}' for name, page in topics)


def course_status(cats):
    return 'Parzialmente trattato.' if set(cats) - {'A', 'B'} else 'Sì, esplicitamente trattato.'


def cell(text):
    return str(text).replace('|', '\\|').replace('\n', ' ').replace('<', '&lt;').replace('>', '&gt;')


def signature(c, m):
    prefix = ' '.join(m['modifiers'])
    return (prefix + ' ' + ('' if m['constructor'] else m['returns'] + ' ') + m['name'] + '(' +
            ', '.join(p['type'] + ' ' + p['name'] for p in m['params']) + ')').strip()


def exceptions(m):
    explicit = sorted(set(m['throws'] + m['guards']))
    caught = re.findall(r'catch\s*\(([^)]+)\)', m['source'])
    result = 'Dichiarate o costruite: ' + ', '.join(explicit) + '.' if explicit else 'Nessuna eccezione dichiarata o costruita direttamente.'
    if caught:
        result += ' Gestite localmente: ' + '; '.join(caught) + '.'
    if 'new ' in m['source'] or m['calls']:
        result += ' Restano applicabili i contratti delle operazioni delegate.'
    return result


def effects(c, m):
    writes = sorted(set(m['writes']) & {f['name'] for f in c['fields']})
    if m['constructor']:
        return 'Inizializza la nuova istanza; non equivale ad avviare una partita.'
    if c['simple'] == 'GamePanel':
        return 'Modifica il contesto di disegno e, dove previsto, cache della posa; non le regole del Model.'
    result = 'Campi assegnati direttamente: ' + ', '.join('`' + w + '`' for w in writes) + '.' if writes else 'Nessuna assegnazione diretta ai campi dichiarati in questa classe.'
    mutations = [call for call in m['calls'] if call.split('.')[-1].startswith(('set', 'add', 'remove', 'clear', 'put', 'apply', 'update', 'change', 'save', 'write', 'delete', 'start', 'stop', 'damage', 'heal', 'collect', 'open', 'close', 'reset', 'restore', 'notify', 'execute', 'finish', 'move'))]
    if mutations:
        result += ' Delega operazioni con possibili effetti a: ' + ', '.join('`' + x + '`' for x in mutations) + '.'
    if 'Files.' in m['source']:
        result += ' Può leggere o modificare il filesystem secondo le chiamate Files presenti nel corpo.'
    return result


def write_guide():
    out = ['# Guida completa allo studio di JZelda', '',
           'Questa guida descrive i sorgenti finali, inclusi costruttori, metodi privati/protetti, classi annidate e test. '
           'Il percorso relativo è portabile; il percorso assoluto identifica il workspace usato per la verifica. '
           'Le sezioni sono generate dall’inventario sintattico e da spiegazioni italiane mantenute in `tools/code_descriptions.py`. '
           'I corpi sono inclusi per consentire il confronto fra spiegazione e implementazione.', '',
           '## Come costruire una comprensione progressiva', '',
           '1. Parti da `JZelda.main`: il lavoro Swing viene accodato sull’EDT. Il launcher costruisce i servizi e collega MVC.',
           '2. Leggi `GameModel.startNewGame` per capire cosa viene azzerato e cosa appartiene invece al profilo persistente.',
           '3. Segui un singolo input dal controller al comando, allo stato e infine alla modifica del mondo.',
           '4. Segui un tick: simulazione nel Model, notifica Observer, richiesta repaint e lettura del mondo nella View.',
           '5. Studia mappe e salvataggi come conversioni fra testo e oggetti: prima valida, poi usa i dati.', '',
           'Un oggetto non è una sua immagine: Player conserva salute e posizione, la View sceglie e disegna il PNG. '
           'Una stanza non è un livello successivo: nove stanze appartengono allo stesso dungeon. '
           'Una vita non è un punto salute: a salute zero si perde una vita, e solo senza vite si registra la sconfitta.', '',
           '## Collegamenti al corso e categorie', '',
           'Il riferimento principale è `JAVA Uni.pdf`, 1002 pagine fisiche. La lezione stampata “slide 10” '
           'su Observer è a pagina fisica 793: usa sempre quest’ultima per cercarla nel lettore PDF. '
           'La [ricognizione del materiale](ANALISI_MATERIALE_UNIVERSITARIO.md) distingue trattazione, esempio e assenza di evidenza.', '',
           'Categoria A non significa che un algoritmo di collisione sia insegnato nel corso: significa che usa costrutti '
           'Java verificati. Categoria G descrive la regola inventata per il gioco; C/D/E/F descrivono API, anche quando '
           'la loro comprensione richiede A. B è assegnata soltanto ai pattern con riferimento verificato. '
           'MVC, State e Repository sono architettura/pattern aggiuntivi descritti nel documento dedicato.', '',
           *[f'- **{k}**: {v}.' for k, v in CATEGORIES.items()], '',
           '## Dati, tempo e tecnologie da non confondere', '',
           'Swing fornisce JFrame, JPanel, JOptionPane e Timer; AWT fornisce colori, font, layout, eventi e geometria. '
           'Graphics2D è il contesto Java 2D per scala, trasformazioni e compositing. La View disegna in coordinate '
           '640x544, delle quali 96 pixel sono HUD; le collisioni restano nelle coordinate del mondo, senza HUD.', '',
           'Il Timer richiede eventi ogni 16 ms sull’EDT. I contatori usano deltaMs, mentre il movimento resta per tick '
           'come prima della revisione: non promette velocità indipendente dal frame rate. `titleClockMs` conserva '
           'il comportamento originale, incluso l’avanzamento aggiuntivo negli stati con animazione del titolo.', '',
           'Stream è una pipeline lazy su dati, AudioInputStream è una sorgente di campioni: sono concetti distinti. '
           'I repository scrivono testo UTF-8; non viene usato ObjectOutputStream per serializzare il mondo. '
           'RunSave contiene copie non modificabili dei dati stabili, senza Swing, PNG o linee audio.', '',
           '## Indice dei sorgenti', '']
    for i, f in enumerate(FILES, 1):
        out.append(f'{i}. [{f["path"]}](#file-{i}) — {role(f)}.')
    rows = []
    category_index = defaultdict(list)
    method_count = 0
    for index, f in enumerate(FILES, 1):
        out += ['', f'<a id="file-{index}"></a>', f'## {f["path"]}', '',
                f'- Percorso completo: `{(ROOT / f["path"]).as_posix()}`.',
                f'- Package: `{f["package"]}`. Collocazione: **{role(f)}**.',
                '- Dipendenze applicative del file: ' + (', '.join('`' + n + '`' for n in DEPENDENCIES[f['path']]) or 'nessuna') + '.',
                '- File che lo utilizzano: ' + (', '.join('`' + x + '`' for x in sorted(USERS[f['path']])) or 'nessun riferimento diretto; possibile punto di ingresso o callback') + '.',
                '- API importate: ' + (', '.join('`' + x + '`' for x in f['imports'] if not x.startswith('jzelda.')) or 'nessuna importazione esterna al progetto') + '.']
        for c in f['classes']:
            cats, topics = concepts(f, c)
            inherited = ', '.join(c['extends'] + c['implements'])
            responsibility = clean_doc(c['doc']) or ('Enumerazione dei valori ammessi.' if c['kind'] == 'EnumDeclaration' else 'Dati annidati usati esclusivamente dalla classe esterna.')
            out += ['', f'### {c["name"]}', '', responsibility, '',
                    f'Tipo: {c["kind"]}; ' + (f'estende/implementa `{inherited}`. ' if inherited else '') +
                    f'Categorie: {", ".join(cats)}. Difficoltà: {"Alta" if len(c["methods"]) > 30 else "Media" if len(c["methods"]) > 10 else "Bassa"}. Priorità: {priority(c)}.',
                    'Pattern attestati: ' + (', '.join(x[0] for x in patterns(c)) or 'nessuno in questa classe') + '.',
                    'Altri ruoli: ' + ('stato concreto della partita (State aggiuntivo).' if c['simple'].endswith('State') else
                                      'archivio astratto o concreto (Repository aggiuntivo).' if c['simple'].endswith('Repository') else
                                      role(f) + '.'),
                    'Riferimenti: ' + ref(topics) + '.', '',
                    '#### Attributi dichiarati', '', '| Attributo | Tipo | Significato e visibilità |', '|---|---|---|']
            rows.append((f, c, 'classe ' + c['name'], responsibility, cats, topics, 'Media' if len(c['methods']) > 10 else 'Bassa', priority(c), f'file-{index}'))
            for field in c['fields']:
                meaning = field_meaning(field)
                mods = ' '.join(field['modifiers']) or 'package'
                out.append(f'| `{field["name"]}` | `{cell(field["type"])}` | {cell(meaning)} ({mods}) |')
                fcats, ftopics = concepts(f, c, field=field)
                rows.append((f, c, field['name'], meaning, fcats, ftopics, 'Bassa', priority(c), f'file-{index}'))
            if not c['fields']:
                out.append('| — | — | Nessun attributo dichiarato; considerare eventuali campi ereditati. |')
            if not c['methods']:
                out += ['', 'Nessun metodo o costruttore esplicitamente dichiarato. Le enum ricevono dal compilatore `values`/`valueOf`; non sono metodi scritti nel sorgente.']
            for m in c['methods']:
                method_count += 1
                anchor = f'm{method_count:04d}'
                cats, topics = concepts(f, c, m)
                description = summary(c['name'], m)
                out += ['', f'<a id="{anchor}"></a>', f'#### `{m["name"]}` — riga {m["line"]}', '',
                        '```java', signature(c, m), '```', '', '**Scopo e funzionamento.** ' + description, '',
                        '**Quando si usa.** ' + invocation(f, c, m), '', '**Parametri.** ' +
                        ('; '.join('`' + p['name'] + ': ' + p['type'] + '` — ' + param(p['name']) for p in m['params']) or 'Nessuno.')]
                return_expressions = re.findall(r'\breturn\s+([^;]+);', m['source'])
                out += ['', '**Risultato.** ' + ('Nuova istanza; il costruttore non dichiara un tipo restituito.' if m['constructor'] else
                                                 'Nessun valore (`void`).' if m['returns'] == 'void' else
                                                 f'Tipo `{m["returns"]}`. ' + ('Espressioni restituite: ' + '; '.join('`' + e.replace('\n', ' ').strip() + '`' for e in return_expressions) if return_expressions else 'Il contratto è realizzato dalle implementazioni concrete.')),
                        '', '**Effetti.** ' + effects(c, m), '', '**Eccezioni.** ' + exceptions(m), '',
                        f'**Studio.** Categorie {", ".join(cats)}; difficoltà {difficulty(m)}; priorità {priority(c, m)}. '
                        f'{course_status(cats)} Riferimenti: {ref(topics)}.', '',
                        '**Chiamate presenti nel corpo.** ' + (', '.join('`' + x + '`' for x in m['calls']) or 'Nessuna chiamata esplicita a metodi.') + '.', '',
                        '<details>', '<summary>Corpo effettivo da confrontare con la spiegazione</summary>', '', '```java', m['source'], '```', '', '</details>']
                rows.append((f, c, signature(c, m), description, cats, topics, difficulty(m), priority(c, m), anchor))
                for cat in cats:
                    category_index[cat].append((f, c, m, anchor))
    out += ['', '## Copertura e limiti della lettura', '',
            f'Il catalogo comprende {len(APP)} sorgenti applicativi e {len(TESTS)} sorgenti di test; {method_count} '
            'metodi e costruttori dichiarati complessivamente. Le firme derivano dal parser, non da una lista manuale. '
            'Le dipendenze di file includono riferimenti ai nomi dei tipi nel codice; non rappresentano una risoluzione '
            'dinamica di ogni chiamata polimorfica. Le chiamate elencate per metodo sono quelle sintatticamente presenti.', '',
            'I metodi ereditati dal JDK non sono duplicati: studiare soltanto le operazioni richiamate nel corpo. '
            'Un riferimento PDF attesta il concetto, non il comportamento dell’API o la regola del gioco. '
            'Per le prove funzionali e i controlli manuali residui consultare il report.']
    (DOCS / 'GUIDA_STUDIO_JZELDA.md').write_text('\n'.join(out) + '\n', encoding='utf-8')
    mapping = ['# Mappatura analitica codice-corso', '',
               'Riferimento: `JAVA Uni.pdf`, pagine fisiche 1-1002. Ogni riga di metodo rimanda alla spiegazione '
               'e al corpo nella guida. Sono inclusi attributi, classi annidate, costruttori, metodi privati e test. '
               'I metodi ereditati e quelli generati dal compilatore non sono dichiarazioni del sorgente.', '',
               '«Sì, esplicitamente trattato» riguarda i concetti A/B indicati. «Parzialmente trattato» significa '
               'che i fondamenti hanno evidenza, mentre API o algoritmo specifico richiedono studio ulteriore. '
               'Le nozioni senza evidenza esplicita sono elencate separatamente sotto. La presenza di un import '
               'non rende automaticamente trattata tutta l’API.', '',
               '| File | Classe | Metodo o attributo | Funzione | Concetto utilizzato | Categoria | Presente nel corso | Riferimento PDF | Difficoltà | Priorità |',
               '|---|---|---|---|---|---|---|---|---|---|']
    for f, c, member, description, cats, topics, diff, prio, anchor in rows:
        mapping.append('| ' + ' | '.join([cell(f['path']), cell(c['name']),
                       f'[{cell(member)}](GUIDA_STUDIO_JZELDA.md#{anchor})', cell(description),
                       cell(', '.join(x[0] for x in topics)), ', '.join(cats), course_status(cats),
                       cell(ref(topics)), diff, prio]) + ' |')
    for cat, title in CATEGORIES.items():
        mapping += ['', f'## Categoria {cat} — {title}', '',
                    'I collegamenti rimandano alle stesse voci del catalogo; una voce può comparire in più categorie.', '']
        grouped = defaultdict(list)
        for f, c, m, anchor in category_index[cat]:
            grouped[f['path']].append(f'[{c["name"]}.{m["name"]}](GUIDA_STUDIO_JZELDA.md#{anchor})')
        mapping.extend('- `' + path + '`: ' + ', '.join(items) + '.' for path, items in grouped.items())
    mapping += ['', '## Persistenza: indice tematico aggiuntivo', '',
                'Aprire la categoria F e i file `persistence/*`, poi in GameModel `saveGame`, `createRunSave`, '
                '`continueSavedGame`, `restoreRunAfterValidation`, `restoreRoom` e `finishRun`. La categoria F include '
                'anche caricamento risorse e tempo; questa sezione isola lo studio dei dati durevoli.', '',
                '## Evidenze distinte dalle fondamenta Java', '',
                '| Tecnologia o concetto | Presente nel corso | Evidenza o limite |', '|---|---|---|',
                '| Swing completo, JPanel, Timer, repaint, EDT, JOptionPane | Parzialmente trattato. | PDF p. 865 contiene un esempio JFrame/JButton/ActionListener; non è un corso completo Swing. |',
                '| Graphics2D, trasformazioni, BufferedImage, ImageIO | No, API o concetto aggiuntivo. | Non individuata una trattazione nelle 1002 pagine. |',
                '| javax.sound.sampled | No, API o concetto aggiuntivo. | Clip, mixer e listener audio richiedono approfondimento. |',
                '| File e flussi I/O | Sì, esplicitamente trattato. | PDF pp. 652-682; Reader/Writer a pp. 667 e 671. |',
                '| NIO Files/Path, Properties, try-with-resources | Parzialmente trattato. | I/O ed eccezioni sono nel corso; queste API e questa sintassi non risultano spiegate esplicitamente. |',
                '| MVC, State, Repository | No, API o concetto aggiuntivo. | Nessuna trattazione esplicita individuata; i fondamenti OOP sono nel corso. |',
                '| Reflection | Sì, esplicitamente trattato. | PDF pp. 899-927; il gioco usa solo getClass/getSimpleName per identificare tipi nei salvataggi, senza invocazione riflessiva. |',
                '| Collisioni, AI, bilanciamento, animazioni | No, API o concetto aggiuntivo. | Regole G costruite per questo progetto; i costrutti usati appartengono anche ad A. |',
                '| Sincronizzazione di play | Non verificato. | Non individuata spiegazione di synchronized; la presenza occasionale di Thread non prova un corso di concorrenza. |']
    (DOCS / 'MAPPATURA_CODICE_CORSO.md').write_text('\n'.join(mapping) + '\n', encoding='utf-8')
    print(f'Guida e mappatura: {len(FILES)} file, {method_count} metodi/costruttori, {len(rows)} righe analitiche.')


def invocation(f, c, m):
    if m['constructor']:
        return 'Durante la creazione dell’oggetto tramite new o il costruttore delegante; le dipendenze del file indicano i client applicativi.'
    if m['name'].startswith(('get', 'is', 'has', 'count', 'find', 'to', 'format')):
        return 'Quando il chiamante deve interrogare o convertire questi dati; vedere le chiamate nel codice dei file utilizzatori.'
    if c['simple'].endswith('State'):
        return 'GameModel delega a questo stato quando è attivo: enter alla transizione, update al tick, handleCommand all’input.'
    if c['simple'] == 'GamePanel':
        return 'Nel ciclo di disegno avviato da Swing; i metodi privati vengono richiamati dalle altre operazioni di rendering del pannello.'
    if c['simple'].endswith('Behavior'):
        return 'Durante Enemy.update nella stanza corrente; le operazioni private scompongono le decisioni della strategia.'
    if f['path'].startswith('test/'):
        return 'Dal main del programma di verifica; i fallimenti terminano il processo con un errore.'
    if '.persistence' in f['package']:
        return 'Durante gestione dei profili, salvataggio, caricamento o registrazione dei risultati, attraverso il contratto Repository o il gestore.'
    if c['simple'].endswith('Command'):
        return 'Dopo l’input del controller, se lo stato attivo accetta il comando; alcuni stati interpretano direttamente la conferma.'
    return 'Dal flusso descritto nello scopo e dai client del file; i metodi privati sono deleghe interne della stessa responsabilità.'


def write_course():
    metadata = json.loads((DOCS / 'analisi/fonte-corso.json').read_text(encoding='utf-8'))
    source = metadata['path']
    digest = metadata['sha256']
    out = ['# Analisi del materiale universitario', '',
           f'Fonte principale: `{source}`. Dimensione: {metadata["bytes"]} byte. '
           f'Pagine fisiche: {len(PAGES)}. SHA-256: `{digest}`.', '',
           'È stato estratto il testo di tutte le pagine, incluse quelle introduttive, esercizi e pagine non tecniche. '
           'Le ricerche di argomenti sono state confrontate con il contenuto delle slide pertinenti; '
           'le pagine selezionate per citazioni e diagrammi sono state anche renderizzate. '
           'L’indice pagina per pagina in fondo rende controllabile il perimetro della lettura. '
           'Non si confondono numeri stampati nelle slide e posizione nel PDF aggregato.', '',
           '## Argomenti con riscontro', '', '| Argomento | Pagina fisica e sezione | Collegamento al progetto |', '|---|---|---|']
    topics = [
        ('Classi, oggetti, attributi, metodi, costruttori', 202, 'Entity, Profile e tutte le classi dati'),
        ('Incapsulamento e visibilità', 232, 'campi privati, getter, metodi controllati'),
        ('Condizioni e cicli', 289, 'collisioni, parser e gameplay'),
        ('Array', 351, 'matrici delle caselle e griglia del dungeon'),
        ('Static, costanti, enum', 381, 'GameConfig, Direction, stati visivi'),
        ('Ereditarietà, classi astratte, override', 411, 'Entity, Enemy, Item'),
        ('Composizione contro ereditarietà', 440, 'servizi e strategie composte'),
        ('Polimorfismo, instanceof e cast', 450, 'EnemyBehavior, GameState, proiettili speciali'),
        ('Interfacce e callback', 516, 'ModelObserver, InputCommand, repository'),
        ('Classi annidate statiche', 540, 'RunSave e i suoi DTO immutabili'),
        ('Eccezioni', 554, 'RunSaveException, errori contestuali del parser'),
        ('Collezioni e insiemi', 604, 'nemici, osservatori, visite e porte'),
        ('Mappe e ordinamento', 624, 'stati, cache, inventario e classifica'),
        ('File e I/O', 653, 'profili, classifica, mappe e WAV'),
        ('Lettura di testo con Reader', 667, 'principio della lettura bufferizzata; il progetto usa anche NIO'),
        ('Scrittura di testo con Writer', 671, 'principio della scrittura; API NIO aggiuntive nel progetto'),
        ('Serializzazione Java', 681, 'concetto trattato; i salvataggi del gioco sono invece testuali'),
        ('Ricorsione', 684, 'trattata ma non richiesta dagli algoritmi applicativi attuali'),
        ('Uguaglianza, equals, hashCode', 720, 'String come chiavi delle Map e confronto nickname'),
        ('Generics', 725, 'List<Enemy>, Map<String,Integer>, contratti tipizzati'),
        ('Strategy', 778, 'Enemy e due EnemyBehavior'),
        ('Observer', 793, 'AbstractObservableModel e GameView'),
        ('Simple Factory', 805, 'EntityFactory, ItemFactory e costruzione delle stanze'),
        ('Factory Method', 808, 'trattato; non implementato con gerarchia Creator nel gioco'),
        ('Singleton', 815, 'ResourceManager e AudioManager'),
        ('Decorator', 825, 'uso di BufferedInputStream su FileInputStream; nessuna gerarchia applicativa aggiunta'),
        ('Command/Callback', 827, 'InputCommand e controller'),
        ('Interfacce funzionali e lambda', 835, 'osservatori, filtri, listener audio'),
        ('Metodi default', 838, 'GameState.update per schermate statiche'),
        ('Riferimenti a metodi', 849, 'Comparator, factory e Stream'),
        ('Eventi e piccolo esempio Swing', 865, 'JFrame/JButton/ActionListener presenti nella slide; pannello e game loop da approfondire'),
        ('Reflection', 900, 'conoscenza del corso; nessuna costruzione o invocazione riflessiva del gioco'),
        ('Optional', 929, 'ricerca facoltativa di stanza, profilo e salvataggio'),
        ('Stream, operazioni intermedie e terminali', 933, 'classifica e selezione dei pickup'),
    ]
    for topic, page, usage in topics:
        title = ' '.join(PAGES[page - 1]['text'].split())[:130]
        out.append('| ' + cell(topic) + f' | p. {page}: {cell(title)} | ' + cell(usage) + ' |')
    out += ['', '## API e architetture da studiare in aggiunta', '',
            'Non è stata individuata una trattazione esplicita di MVC, State, Repository/DAO, Facade o Abstract Factory. '
            'La parola repository in una slide di ricerca non descrive il pattern. Il nome State presente in altri '
            'contesti non è prova di una lezione sul pattern.', '',
            'Swing è parzialmente presente con l’esempio di p. 865: non si estende questa evidenza a JPanel, Timer, '
            'paintComponent, InputMap/ActionMap, JLayeredPane, CardLayout o EDT. AWT compare con eventi e BorderLayout; '
            'Graphics2D, BufferedImage, ImageIO, trasformazioni e rendering non hanno una spiegazione esplicita individuata.', '',
            'Non è stata trovata trattazione di javax.sound.sampled. File e flussi sono nel corso, mentre Files/Path, '
            'Properties, gestione del mixer, LocalDateTime, regex e try-with-resources richiedono lettura aggiuntiva. '
            'Il principio di chiudere risorse ed eccezioni va distinto dalle API specifiche. '
            'Il progetto non usa framework, reflection invocativa, parallelStream o una propria architettura multithread.', '',
            'Non è disponibile una consegna ufficiale distinta che specifichi i pattern obbligatori. Il vecchio report '
            'riferisce un chiarimento “otto stanze più shop”, senza fornire il testo originale: lo si conserva come '
            'informazione storica, non come prova di conformità formale.', '',
            '## Indice di tutte le pagine', '',
            'Sono riportate le prime parole significative, per localizzare le sezioni senza riprodurre la dispensa. '
            'Una pagina senza testo estraibile è indicata esplicitamente e non diventa prova negativa di un concetto.', '',
            '| Pagina fisica | Inizio del contenuto estratto |', '|---|---|']
    for p in PAGES:
        text = ' '.join(p['text'].split())
        for prefix in ['Corso di Metodologie di Programmazione - Prof. Roberto Navigli ', 'Corso di Metodologie di Programmazione-Prof. Roberto Navigli ']:
            text = text.removeprefix(prefix)
        out.append(f'| {p["page"]} | {cell(text[:115] if text else "Nessun testo estraibile; pagina grafica o vuota.")} |')
    (DOCS / 'ANALISI_MATERIALE_UNIVERSITARIO.md').write_text('\n'.join(out) + '\n', encoding='utf-8')


if __name__ == '__main__':
    write_course()
    write_guide()
    (DOCS / 'analisi/inventario-finale.json').write_text(json.dumps(dict(metrics=metrics(APP), files=APP), ensure_ascii=False, indent=2), encoding='utf-8')
