# Pattern e architettura effettivi

Le pagine citate sono fisiche di `JAVA Uni.pdf`, verificato integralmente (1002 pagine).
La consegna ufficiale separata non è disponibile: non si attribuisce a un pattern lo
stato di «obbligatorio» senza quella fonte. Sono conservati i pattern strutturali presenti
e utili. Non vengono aggiunti pattern per raggiungere un numero.

## MVC

Definizione: separare stato e regole, rappresentazione, coordinamento dell'input.
Partecipanti: `GameModel` e classi di dominio (Model), `GameView`/`GamePanel` (View),
`GameController` (Controller). `GameLauncher.start` collega gli oggetti.
Nel PDF non è stata individuata una trattazione esplicita di MVC; composizione e
interfacce necessarie a comprenderlo sono trattate, per esempio pp. 440 e 516.

Il problema risolto è impedire che un disegno o un evento grafico decida direttamente
salute, collisioni o punteggio. Quando si preme Spazio, il controller invia un Command;
il Model applica le regole; la View riceve una notifica e legge il risultato.

```java
model.addObserver(view);
view.addGameKeyListener(controller);
```

Lo sfondo è caricato dalla View tramite ResourceManager; `Level` non conserva più una
BufferedImage. Rectangle2D resta nel dominio per le intersezioni, senza componenti Swing.
L'alternativa di concentrare tutto in JPanel rende più difficile verificare regole senza
finestra. Domanda: «Come provi questa separazione?» I test costruiscono il modello e i
repository senza un JFrame e il disegno non chiama mutatori del gameplay.

## Observer

Definizione: il soggetto avvisa gli osservatori registrati quando cambia stato.
PDF p. 793, «Publisher + Subscriber = Observer Pattern» (slide 10 della lezione 30).
Partecipanti: `AbstractObservableModel` mantiene la lista e implementa add/remove/notify;
`GameModel` è il soggetto concreto; `ModelObserver.onModelChanged` è il contratto;
`GameView` è l'osservatore; `ModelEvent` trasporta tipo, messaggio e sorgente.

Il problema è aggiornare la vista senza far conoscere al modello la finestra concreta.
`GameModel.update`, `handleCommand` e `changeState` invocano `notifyObservers`.

```java
for (ModelObserver observer : new ArrayList<>(observers)) {
    observer.onModelChanged(event);
}
```

La copia permette la rimozione durante la notifica. È stata eliminata soltanto
`ObservableModel`, interfaccia che ripeteva gli stessi tre metodi per una sola gerarchia:
il soggetto astratto e il contratto degli osservatori restano riconoscibili.
Alternativa: passare direttamente la vista al modello; peggiorerebbe l'accoppiamento.
Domanda: «Perché non java.util.Observable?» Qui il contratto è piccolo, esplicito e
adatto agli eventi del gioco, senza dipendere da una classe deprecata.

## Strategy

Definizione: incapsulare algoritmi diversi dietro lo stesso contratto e delegarne l'esecuzione.
PDF p. 778, «Strategy Pattern: The Big Picture»; p. 779, preferire composizione a ereditarietà.
`EnemyBehavior.update` è il contratto; `ReaperBehavior` e `MageRangedBehavior` sono gli
algoritmi; `Enemy` conserva la strategia e la chiama nel proprio `update`.
`ReaperEnemy` e `MageEnemy` assegnano il comportamento nel costruttore.

```java
if (isAlive() && behavior != null) {
    behavior.update(this, model, deltaMs);
}
```

Il problema risolto è mantenere separati dati del nemico e decisioni di inseguimento,
attacco e teletrasporto. La vista usa il tipo e lo stato per il disegno, non per l'AI.
L'alternativa di inserire entrambe le AI in Enemy con un grande switch ridurrebbe file
ma mescolerebbe due algoritmi distinti.
Domanda: «Strategy e State sono uguali?» Entrambi delegano tramite interfacce, ma qui
Strategy rappresenta l'algoritmo del nemico; State rappresenta la modalità della partita.

## Simple Factory

Definizione: concentrare la selezione della classe concreta da costruire.
PDF p. 805, «Il Simple Factory Pattern» (slide 22 della lezione 30).
`EntityFactory.createEnemy` converte A/M in Reaper/Mago; `ItemFactory.createItem` e
`createById` creano uno dei sei item; `LevelFactory.createLevel` costruisce una stanza
complessa a partire da mappa e properties. Client principali: LevelFactory e RoomShop.

```java
case 'A':
    return new ReaperEnemy(x, y);
case 'M':
    return new MageEnemy(x, y);
```

La creazione rimane fuori dai cicli che aggiornano il gioco. Un simbolo non supportato
produce IllegalArgumentException nelle factory di nemici e item. L'alternativa di
ripetere new e selezione in parser, shop e caricamento duplicherebbe la conoscenza dei tipi.
Domanda: «È Factory Method?» No: quello illustrato a p. 808 prevede un Creator che
delega a sottoclassi il metodo di costruzione. Qui non esiste questa gerarchia.
Non c'è nemmeno un'Abstract Factory di famiglie di prodotti correlati.

## Singleton

Definizione: rendere disponibile un'unica istanza con costruzione controllata dalla classe.
PDF p. 815, «Il Singleton Pattern: forzare un unico punto di accesso».
`ResourceManager` e `AudioManager` hanno costruttore privato, campo INSTANCE e metodo
statico getInstance. I client ricevono i servizi attraverso il launcher e GameServices.

```java
private static final AudioManager INSTANCE = new AudioManager();
public static AudioManager getInstance() {
    return INSTANCE;
}
```

Il caricamento della classe crea l'istanza: non servono controllo null e getInstance
synchronized. La costruzione non apre dispositivi audio o immagini: queste risorse si
acquisiscono quando richieste. Il vantaggio è condividere cache e controllo dei suoni.
Alternativa valida: costruire un solo gestore nel launcher senza Singleton; qui si
conserva un pattern didattico già presente.
Domanda: «Tutti i metodi diventano thread-safe?» No. Le cache immagini sono usate
sull'EDT; play sincronizza l'accesso alla mappa delle ripetizioni audio. Il callback
audio chiude soltanto la propria Clip. La sincronizzazione è nozione aggiuntiva.

## Command

Definizione: rappresentare una richiesta come oggetto separato da chi la riceve.
PDF p. 827, «Command/Callback pattern».
`InputCommand` dichiara execute/getName; i nove comandi concreti rappresentano movimento,
attacco, interazione, navigazione, conferma, ritorno, pausa e minimappa.
`GameController` costruisce i comandi; `GameModel.handleCommand` li passa allo State.

```java
model.handleCommand(new MoveCommand(direction));
```

MoveCommand conserva Direction; NavigateMenuCommand conserva lo spostamento della
selezione. La richiesta può essere filtrata in base alla schermata senza dare al
controller le regole dei menu. ConfirmCommand è un segnale interpretato direttamente
da handleCommand dello State: execute non ha un'azione universale da applicare.
L'alternativa di switch duplicati nel controller e nel modello confonderebbe input
e regole. Non sono implementati undo/redo né una coda persistente di comandi.
Domanda: «Perché non eliminare le classi di una riga?» Mantengono esplicito il contratto
didattico e la distinzione fra azione e stato che la accetta.

## State

Definizione: delegare aggiornamento e interpretazione dei comandi all'oggetto che
rappresenta la modalità attiva. Non è stata individuata una trattazione esplicita
del pattern State nel PDF; l'uso di interfacce e default method è trattato.
`GameState` è il contratto; undici stati concreti gestiscono MENU, PROFILE, AVATAR,
RUN_SELECT, PLAYING, PAUSED, GAME_OVER, LEADERBOARD, VICTORY, DOOR_PROMPT, DOOR_OPENING.
`GameModel` conserva currentState e `changeState` invoca enter sulla nuova modalità.

```java
currentState = next;
menuIndex = 0;
next.enter(this);
```

Per esempio Esc in PLAYING apre la pausa, mentre Esc in PAUSED riprende la sessione.
Le schermate statiche ereditano un update vuoto dichiarato una sola volta nel contratto
(default method, PDF p. 838). Le modalità con simulazione lo ridefiniscono.
Alternativa: grande switch su ogni evento; qui crescerebbe assieme a tutti i menu.
Domanda: «La View deve cambiare lo State?» No: lo disegna; il Model cambia modalità
in risposta ai comandi e agli eventi del gioco.

## Repository

Definizione: separare l'uso dei dati persistenti dal modo in cui vengono memorizzati.
Non è stato individuato il pattern Repository/DAO nel PDF. La parola repository a
p. 115 riguarda una base di conoscenza, non questo pattern: non è usata come prova.
`ProfileRepository`, `LeaderboardRepository`, `RunSaveRepository` sono i contratti;
le implementazioni `File...Repository` gestiscono percorsi e codifica; ProfileManager,
Leaderboard e GameModel sono i client. Metodi chiave: loadProfiles/saveProfiles,
loadEntries/saveEntries, loadActive/save/delete.

```java
services.runSaves().save(createRunSave());
```

Il Model produce uno snapshot di dati e delega l'I/O. I test possono scegliere percorsi
temporanei conservando le stesse regole. Le interfacce quindi hanno un vantaggio concreto
e sono mantenute. L'alternativa di Files.write direttamente in GameModel accoppierebbe
gameplay, percorso e formato. Non viene introdotta una seconda gerarchia DAO.
Domanda: «Cosa succede con un salvataggio corrotto?» RunSaveException viene gestita e
la sessione corrente non è sostituita prima della validazione completa.

## Tecniche e pattern di libreria

`BufferedInputStream` decora un FileInputStream in AudioManager: è un utilizzo di
Decorator fornito dalla libreria, non una gerarchia Decorator scritta per il gioco.
PDF p. 825: «I Decorator nelle API I/O di Java». `play` sfrutta questa composizione
per fornire uno stream bufferizzato al decoder WAV. L'alternativa senza buffer può
richiedere accessi ripetuti al file. Domanda: «Dove sono i decoratori del progetto?»
Non ci sono classi applicative Decorator; la composizione è nelle classi standard I/O.

GameServices non è documentato come Facade; non sono implementati Abstract Factory,
Factory Method, Builder applicativo o pattern introdotti soltanto per l'esame.
La pipeline Stream non viene conteggiata come una classe Builder del gioco.
