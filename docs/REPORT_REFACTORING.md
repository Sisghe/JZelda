# Report del refactoring didattico

Revisione del 30 novembre 2026. Il confronto usa il working tree trovato all'inizio,
non l'ultimo commit Git: molte modifiche e cancellazioni erano già presenti.
La copia recuperabile completa è `../JZelda-backup-20261130-100208.zip`, creata prima
di modificare i sorgenti applicativi. Nessun reset, checkout distruttivo o commit
delle modifiche preesistenti è stato eseguito.

## Risultato concreto

Il progetto compila per Java 11, avvia `JZelda.main()` e supera 228 controlli di
regressione. Gli stessi controlli sono stati eseguiti anche sul bytecode iniziale.
Le nove schermate deterministiche confrontate sono identiche, comprese le immagini
PNG generate. Tutti i 181 file originariamente presenti in resources sono invariati
secondo SHA-256, inclusi asset, mappe, profili e salvataggi dell'utente.

La semplificazione è circoscritta alle responsabilità e alle duplicazioni individuate:
non è una riscrittura del motore. Restano distinte entità, item, stanze, persistenza,
stati e comandi perché rappresentano responsabilità concrete o pattern didattici.

## Materiale universitario

All'inizio erano disponibili 34 dispense in lezioni, per 1002 pagine complessive.
L'utente ha poi fornito `JAVA Uni.pdf`, anch'esso di 1002 pagine: è stato letto
integralmente e usato come riferimento principale. I numeri nei documenti finali
sono pagine fisiche dell'aggregato, non numeri stampati delle slide.
Fonte e hash: [analisi/fonte-corso.json](analisi/fonte-corso.json).
La ricognizione contiene un indice di tutte le pagine e distingue esempi isolati
da trattazione sistematica delle API.

Non è stata fornita una consegna ufficiale separata: l'obbligatorietà dei singoli
pattern e l'equivalenza formale fra otto livelli e otto stanze non sono certificabili.
Il precedente documento locale riferisce un chiarimento del docente su otto stanze
più shop, ma non contiene la fonte originale. Sono conservati i pattern utili e
riconoscibili; nessun pattern viene dichiarato presente solo in base al nome di una classe.

## Struttura prima e dopo

Prima: package predefinito, app, audio, controller, controller.commands, entities,
entities.behaviors, items, levels, model, patterns, persistence, resources, shop,
states e view. `patterns` raccoglieva oggetti senza una responsabilità funzionale comune.
`Level` conservava anche un'immagine BufferedImage e la factory di dominio la caricava.

Dopo:

```text
src/
  JZelda.java
  jzelda/
    app/                   composizione e avvio
    audio/                 campioni Java Sound
    controller/            input e Timer
      commands/            richieste del giocatore
    entities/              giocatore, nemici, proiettili
      behaviors/           strategie dei due nemici
    items/                 sei effetti e loro creazione
    levels/                mappe, topologia, porte, collisioni
    model/                 sessione, eventi Observer e servizi condivisi
    persistence/           profili, risultati, snapshot e repository
    resources/             caricamento e cache
    shop/                  offerte e acquisti
    states/                modalità e schermate
    view/                  finestra e disegno
resources/                 risorse originali e dati del giocatore
test/                      due programmi Java, senza framework
tools/                     build, confezionamento e generatori documentali
docs/                      guida, mappatura, percorso, report, UML e inventari
javadoc/                   documentazione HTML rigenerata
.project, .classpath,
.settings/                 progetto Eclipse e impostazioni Java 11 / UTF-8
```

Il package states è funzionale: contiene le modalità del gioco. commands conserva
il contratto di input e behaviors separa algoritmi concreti: nessuno viene creato
solo per etichettare un pattern. Non vengono introdotti framework o livelli di servizi ulteriori.

## Classi e interfacce

| Elemento iniziale | Intervento | Motivazione |
|---|---|---|
| patterns/ObservableModel | Eliminata | Duplicava i tre metodi della sola classe astratta del soggetto. Observer resta implementato. |
| patterns/AbstractObservableModel | Spostata in model | Responsabilità di notifica del modello, con contratto osservatore conservato. |
| patterns/ModelObserver | Spostata in model | È l'interfaccia callback della vista; rimane funzionale e necessaria. |
| patterns/ModelEvent | Spostata in model | Evento immutabile del modello; sorgente tipizzata sulla classe astratta. |
| patterns/GameFacade | Rinominata model/GameServices | Espone dipendenze già costruite; il nome non deve suggerire operazioni Facade inesistenti. |
| GameModel.getFacade e campo facade | Rinominati getServices e services | Coerenza con la responsabilità effettiva del contenitore. |
| Tutte le altre classi applicative | Conservate | Nessuna responsabilità è stata accorpata senza beneficio concreto. |
| GameRegressionTest, StartupSmokeTest | Aggiunti sotto test | Verifiche eseguibili mancanti nel working tree iniziale. |

Nessuna nuova classe applicativa è stata aggiunta; nessuna gerarchia di entità, item,
stati o strategie è stata appiattita. Le interfacce mantenute sono ModelObserver,
InputCommand, EnemyBehavior, GameState, ProfileRepository, LeaderboardRepository,
RunSaveRepository. I repository permettono test su percorsi temporanei e distinguono
archivio e dominio; non sono interfacce prive di utilizzo concreto.

## Metodi e dati semplificati

- Eliminati i tre metodi duplicati dell'interfaccia ObservableModel insieme all'interfaccia.
- Eliminato Level.getBackgroundImage e il campo BufferedImage. Il costruttore Level non
  riceve immagini. GamePanel.resolveRoomBackground carica variante e ripiego dalla cache.
- Eliminato LevelManager.setCurrentLevel, alias di setCurrentRoom. Il chiamante usa il
  nome corrispondente alla stanza realmente attivata.
- Eliminato GameModel.confirmSelection, metodo privo di effetti. ConfirmCommand resta
  riconoscibile: gli stati interpretano la conferma e il suo execute documenta l'assenza
  di un'azione universale. Non si inventa un effetto per rendere non vuoto il metodo.
- Rimossi sei update vuoti dagli stati statici: AvatarSelectState, DoorPromptState,
  LeaderboardState, PausedState, ProfileSelectState e RunSelectState. GameState.update
  fornisce un default vuoto, trattato esplicitamente nel corso a p. 838.
- PlayingState.handleCommand distingue solo pausa/ritorno da esecuzione degli altri
  comandi: i rami che eseguivano la stessa identica operazione sono stati unificati.
- Player.getInteractionBounds e getAttackBounds delegano il rettangolo direzionale
  a forwardBounds, con portata diversa. L'algoritmo geometrico è scritto una sola volta.
- Tolto il reset ripetuto di DungeonProgress da startNewGame: reloadCampaign lo esegue già.
- Tolta la costante inutilizzata ENTITY_DROP_OFFSET e il cast ridondante nel calcolo
  dell'altezza di disegno dell'attacco. Rimossi import resi inutili dalle modifiche.
- Semplificati i Singleton di ResourceManager e AudioManager: INSTANCE static final,
  costruttore privato, getInstance che restituisce l'istanza. Non serve il lazy check null.
- Le cache di immagini inseriscono direttamente l'immagine dopo il controllo iniziale,
  evitando una seconda scelta putIfAbsent su HashMap usata dall'EDT.
- AudioManager usa HashMap e play sincronizzato al posto di ConcurrentHashMap. Il listener
  non modifica la mappa. playClip chiude la Clip a STOP oppure nel finally se l'avvio
  fallisce; IllegalArgumentException da una linea non disponibile è gestita come errore audio.

Sono stati aggiunti due metodi privati con una responsabilità concreta: Player.forwardBounds
e AudioManager.playClip. Il saldo è di dieci metodi dichiarati in meno.

## Esempi prima e dopo

### Rettangolo davanti al giocatore

Prima, interazione e attacco ripetevano la selezione direzionale e la costruzione dei
rettangoli con portate differenti. Dopo:

```java
public Rectangle2D.Double getInteractionBounds() {
    return forwardBounds(8);
}
public Rectangle2D.Double getAttackBounds() {
    int reach = swordEquipped ? SWORD_ATTACK_REACH : UNARMED_ATTACK_REACH;
    return forwardBounds(reach);
}
```

La regola geometrica resta identica; chi legge capisce subito cosa cambia fra i due casi.

### Modalità con il mondo fermo

Prima, sei classi ripetevano:

```java
public void update(GameModel model, long deltaMs) {
    // Il menu attende un comando.
}
```

Dopo, il contratto esprime una volta sola il comportamento comune:

```java
default void update(GameModel model, long deltaMs) {
    // Le schermate statiche attendono soltanto i comandi.
}
```

PlayingState e DoorOpeningState continuano a ridefinire update; restano anche gli
aggiornamenti originali delle schermate con animazione del titolo.

### Immagine della stanza

Prima LevelFactory caricava lo sfondo e lo passava a Level insieme a nemici e caselle.
Dopo la stanza conserva solo dati di dominio; il pannello risolve la rappresentazione:

```java
private Image resolveRoomBackground() {
    String roomId = model.getLevelManager().getCurrentRoomId();
    Image variant = resources.loadRoomSprite(model.getCurrentRoomSpriteName());
    return variant != null ? variant : resources.loadLevelBackground(roomId);
}
```

La vista mantiene il ripiego allo sfondo base. La prova sui nove PNG deterministici
non rileva differenze nel disegno.

## Pattern

Observer, Strategy, Simple Factory, Singleton e Command hanno riscontri diretti nel PDF
e sono conservati. MVC resta la separazione architetturale; State e Repository restano
soluzioni concrete utili, classificate come approfondimenti aggiuntivi. Decorator è
usato tramite gli stream bufferizzati del JDK, senza una nuova gerarchia applicativa.
Le factory del gioco non vengono chiamate Factory Method o Abstract Factory.
GameServices non è conteggiato come Facade: ne è conservato l'uso di contenitore di
dipendenze, correggendo il nome e la precedente classificazione.
Dettagli, partecipanti e domande orali: [DESIGN_PATTERN.md](DESIGN_PATTERN.md).

## Decisione su Swing, AWT e Graphics2D

| Soluzione | Impatto nel gioco esistente |
|---|---|
| JFrame + JPanel con disegno Java 2D | Un solo sistema di coordinate, scala uniforme, ordine di disegno esplicito, sprite ruotati e overlay. |
| JLabel/ImageIcon e pannelli sovrapposti per ogni elemento | Richiederebbe creazione, aggiornamento, ordine e rimozione di molti componenti; zoom e rotazioni degli attacchi/proiettili avrebbero comunque bisogno di trasformazioni o asset aggiuntivi. |

Si mantiene Graphics2D. La sostituzione non avrebbe reso più semplice il codice complessivo
preservando estetica e animazioni. Le operazioni sono limitate a disegno immagini/testi,
trasformazioni effettivamente usate, font, colori e antialiasing/interpolazione pixel art.
Le miniature vengono memorizzate in cache. InputMap/ActionMap e CardLayout sono alternative
valide per applicazioni a componenti, ma introdurli qui non elimina il disegno del mondo
e cambierebbe inutilmente il percorso input già verificato.

Swing è la libreria dei componenti, AWT fornisce eventi e strumenti grafici, Java 2D
fornisce il contesto Graphics2D. La geometria Rectangle2D nel Model non è una dipendenza
da un componente dell'interfaccia.

## Metriche riproducibili

Il conteggio riguarda solo src; i due programmi di test sono separati. Classi include
enum e tipi annidati, interfacce è una colonna distinta. Sono contati solo metodi e
costruttori esplicitamente dichiarati, non metodi ereditati o generati dal compilatore.

| Metrica | Prima | Dopo | Differenza |
|---|---:|---:|---:|
| Package, incluso predefinito | 16 | 15 | -1 |
| File Java applicativi | 88 | 87 | -1 |
| Classi ed enum | 88 | 88 | 0 |
| Interfacce | 8 | 7 | -1 |
| Metodi dichiarati, esclusi costruttori | 699 | 689 | -10 |
| Costruttori dichiarati | 65 | 65 | 0 |
| Righe fisiche | 8690 | 10981 | +2291 |
| Righe con token Java, senza commenti/vuote | 7084 | 7022 | -62 |
| Dipendenze applicative esterne | 0 | 0 | 0 |
| Programmi di test presenti | 0 | 2 | +2 |

L'aumento delle righe fisiche deriva dalla Javadoc italiana con tag param/return/throws.
La riduzione del codice eseguibile è contenuta: non sono stati rimossi algoritmi o
funzionalità per abbassare le metriche. Gli strumenti Python/Graphviz sono dipendenze
di sviluppo dei documenti, non del programma Java.

## Funzionalità preservate e prove eseguite

| Verifica | Esito effettivo |
|---|---|
| Compilazione di tutti i sorgenti e test | Superata con JDK 21.0.7, --release 11 e UTF-8. |
| JZelda.main | Invocato da StartupSmokeTest: finestra Swing realmente visibile, poi chiusa. |
| Regressione | 228 controlli sulla versione iniziale e su quella finale. |
| Menu/profili/avatar | Transizioni e creazione su repository temporanei verificate. |
| Otto stanze + shop | Nove mappe caricate dal parser e validate con 18 uscite reciproche. |
| Nemici/item/rupie | Otto nemici di due tipi, sei item, sedici rupie; effetti e raccolta testati. |
| Combattimento | Danno disarmato, cooldown, scudo, perdita vite, continua e sconfitta definitiva verificati. |
| Porte e passaggi | Conferma, consumo chiave, animazione di apertura, stato condiviso e salute conservata verificati. |
| Shop | Prezzi e offerte ripristinabili, saldo insufficiente, pagamento e divieto di riacquisto verificati. |
| Pausa | Cronometro fermo e ripresa della sessione verificati. |
| Nuovi salvataggi | Snapshot completo, round-trip su disco, Continua e cancellazione verificati. |
| Errori di salvataggio | File corrotto rifiutato; incompatibilità dei file originali non sostituisce parzialmente la sessione. |
| Vittoria e classifica | Condizione globale, bonus, risultato unico, statistiche, avatar e ordinamento Stream verificati. |
| Audio | Tutti gli otto WAV decodificati tramite AudioSystem; ascolto umano non eseguito. |
| Grafica | Tutti i 150 PNG decodificati; nove schermate renderizzate e confrontate senza differenze. |
| Effetti temporanei | Impatto palla di fuoco, accensione unica e scadenza dell'incendio verificati. |
| MVC | Nessun import diretto Swing o View nei package di dominio; rendering senza mutatori di gameplay. |
| Documentazione | Copertura automatica di 89 file e 767 dichiarazioni; 1273 righe della mappatura includono anche attributi e classi. |
| Javadoc | Generata senza errori per tutti i 95 tipi applicativi, anche annidati. |
| UML | PDF di 116 pagine A3, tutti i tipi finali, tavole per package e schede complete; layout campionato visivamente e copertura dei tipi verificata. |
| Risorse e dati originali | 181 file confrontati con il backup, tutti invariati tramite SHA-256. |
| Configurazione Eclipse | Controllate .project, .classpath, UTF-8 e source/compliance/target 11. Importazione interattiva nell'IDE non eseguita. |
| ZIP esportato | Controllati CRC e percorsi; ricompilati tutti i sorgenti dalla cartella estratta e rieseguiti regressione e avvio reale del main. |

Evidenze machine-readable: [analisi/verifiche.json](analisi/verifiche.json),
[inventario iniziale](analisi/inventario-iniziale.json),
[inventario finale](analisi/inventario-finale.json),
[hash delle risorse](analisi/risorse-preservate.json).
La suite verifica contratti osservabili, non soltanto firme o dettagli dell'implementazione.

## Problemi precedenti, limiti e controlli manuali residui

1. I due salvataggi già presenti (`profilo-6369616f.properties` e
   `profilo-6d6175726f.properties`) vengono letti, ma il loro contenuto non corrisponde
   alle mappe attuali: `Struttura room non coerente: level1_r0_c2`. Il medesimo esito
   è stato riprodotto sulla versione iniziale. Non sono stati convertiti inventando
   equivalenze fra vecchi nemici/pickup e nuovi elementi: i file originali sono preservati.
2. Otto livelli come otto dungeon distinti non sono presenti già all'inizio. Sono
   presenti otto stanze ordinarie e un negozio nello stesso dungeon. È richiesta la
   consegna ufficiale per verificare formalmente l'interpretazione del requisito.
3. Il precedente report citava test non presenti e conteggi obsoleti. È conservato
   come documento storico con un avviso iniziale; non è il riferimento della consegna finale.
4. La velocità degli spostamenti dipende dagli aggiornamenti; il Timer Swing non garantisce
   frequenza costante. Non viene modificato il bilanciamento passando a pixel/secondo.
5. La strategia del Reaper usa deviazioni locali, non pathfinding globale. Le stanze
   inattive non simulano il combattimento. Sono caratteristiche conservate.
6. I diversi archivi non sono una transazione unica; rimangono gli errori contestuali
   e il blocco della registrazione duplicata già previsti dal modello.
7. Il confronto grafico riguarda nove schermate deterministiche: non certifica ogni
   fotogramma degli attacchi, ogni teletrasporto o tutte le sequenze di input possibili.
8. Restano da svolgere sull'hardware dell'esame: partita completa con tastiera,
   ridimensionamento della finestra, verifica continuativa delle due AI, animazioni,
   varianti delle porte, ascolto e volume audio, importazione interattiva in Eclipse.

Non sono state rilevate regressioni nei contratti provati. Non viene dichiarata una
certificazione funzionale esaustiva né un ascolto manuale che non è stato effettuato.

## Riproduzione e consegna

```powershell
./tools/build.ps1 -Test -Javadoc
java -cp bin JZelda
./tools/package.ps1
```

Lo script build compila in una cartella nuova, così vecchie classi rinominate non possono
mascherare errori; solo dopo il successo aggiorna bin. Lo ZIP `dist/JZelda-esame.zip`
include sorgenti, risorse, configurazione Eclipse, test, strumenti, documentazione e
Javadoc. Non include .git, output temporanei, backup o dispense del corso. Include
i dati locali del giocatore e non viene caricato o pubblicato su servizi esterni.

Per il controllo documentale rispetto alla versione iniziale:

```powershell
py -3 tools/verify_project.py --backup '../JZelda-backup-20261130-100208.zip'
```

La rigenerazione della guida richiede prima l'estrazione del PDF principale con
`tools/read_course.py --main-pdf 'percorso/JAVA Uni.pdf'`; il diagramma richiede Graphviz.
I generatori non sono necessari per compilare o avviare il gioco.
