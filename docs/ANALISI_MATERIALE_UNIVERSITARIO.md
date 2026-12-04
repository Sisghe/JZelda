# Analisi del materiale universitario

Fonte principale: `E:/jobae/old/tutto/università/secondo anno/Metodologie di Programmazione/JAVA Uni.pdf`. Dimensione: 41732735 byte. Pagine fisiche: 1002. SHA-256: `beb554f09a6b4b0f6d312937f1b2958ffcdcbf26a6b3d1beb4e51e0381254900`.

È stato estratto il testo di tutte le pagine, incluse quelle introduttive, esercizi e pagine non tecniche. Le ricerche di argomenti sono state confrontate con il contenuto delle slide pertinenti; le pagine selezionate per citazioni e diagrammi sono state anche renderizzate. L’indice pagina per pagina in fondo rende controllabile il perimetro della lettura. Non si confondono numeri stampati nelle slide e posizione nel PDF aggregato.

## Argomenti con riscontro

| Argomento | Pagina fisica e sezione | Collegamento al progetto |
|---|---|---|
| Classi, oggetti, attributi, metodi, costruttori | p. 202: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 6: Sommario • Classi e oggetti • Campi e metodi • Costrutto | Entity, Profile e tutte le classi dati |
| Incapsulamento e visibilità | p. 232: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 7: Sommario 2 • Incapsulamento • Modalità di accesso a camp | campi privati, getter, metodi controllati |
| Condizioni e cicli | p. 289: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 10: Sommario • Strutture di controllo:  if  else  Il pro | collisioni, parser e gameplay |
| Array | p. 351: Metodologie di Programmazione Lezione 11: Gli array | matrici delle caselle e griglia del dungeon |
| Static, costanti, enum | p. 381: Metodologie di Programmazione Lezione 12: Static, consistenza ed enumerazioni | GameConfig, Direction, stati visivi |
| Ereditarietà, classi astratte, override | p. 411: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 13: Sommario • Introduzione all'ereditarietà • Classi e met | Entity, Enemy, Item |
| Composizione contro ereditarietà | p. 440: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Is-a contro has-a 5 • E’ molto importante distinguere tra relazioni | servizi e strategie composte |
| Polimorfismo, instanceof e cast | p. 450: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 15: Sommario • Polimorfismo • Esempi e casistiche • La paro | EnemyBehavior, GameState, proiettili speciali |
| Interfacce e callback | p. 516: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 19: Sommario • Che cos'è un'interfaccia? • Dichiarazione •  | ModelObserver, InputCommand, repository |
| Classi annidate statiche | p. 540: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 20: Sommario • Classi annidate • Classi interne • Classi an | RunSave e i suoi DTO immutabili |
| Eccezioni | p. 554: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 21: Sommario • Le eccezioni • Vantaggi e svantaggi • Cattur | RunSaveException, errori contestuali del parser |
| Collezioni e insiemi | p. 604: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 22: Sommario • Strutture dati in Java: le collection • Gera | nemici, osservatori, visite e porte |
| Mappe e ordinamento | p. 624: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 23: Sommario • Mappe  HashMap  TreeMap  LinkedHashMap •  | stati, cache, inventario e classifica |
| File e I/O | p. 653: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 24: Sommario • Input e output in Java • Serializzazione e d | profili, classifica, mappe e WAV |
| Lettura di testo con Reader | p. 667: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Leggere un file di testo con FileReader+BufferedReader • Usando la  | principio della lettura bufferizzata; il progetto usa anche NIO |
| Scrittura di testo con Writer | p. 671: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Scrivere un file di testo con FileWriter+BufferedWriter • Usando la | principio della scrittura; API NIO aggiuntive nel progetto |
| Serializzazione Java | p. 681: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Serial Version UID • E’ bene specificare sempre un campo static, fi | concetto trattato; i salvataggi del gioco sono invece testuali |
| Ricorsione | p. 684: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 25: Sommario • La ricorsione • I record di attivazione • Es | trattata ma non richiesta dagli algoritmi applicativi attuali |
| Uguaglianza, equals, hashCode | p. 720: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Uguaglianza in Java • Abbiamo già parlato della differenza tra equa | String come chiavi delle Map e confronto nickname |
| Generics | p. 725: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 27: Sommario • Introduzione ai tipi generici • Classi gener | List&lt;Enemy&gt;, Map&lt;String,Integer&gt;, contratti tipizzati |
| Strategy | p. 778: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Strategy Pattern: The Big Picture 14 | Enemy e due EnemyBehavior |
| Observer | p. 793: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Publisher + Subscriber = Observer Pattern 10 TempoAggiornato regist | AbstractObservableModel e GameView |
| Simple Factory | p. 805: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Il Simple Factory Pattern 22 Pizza impasta(); cuoci(); taglia(); in | EntityFactory, ItemFactory e costruzione delle stanze |
| Factory Method | p. 808: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Il Factory Pattern 25 Creatore metodoFactory(); operazione(); Prodo | trattato; non implementato con gerarchia Creator nel gioco |
| Singleton | p. 815: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Il Singleton Pattern: forzare un unico punto di accesso 4 Unica ist | ResourceManager e AudioManager |
| Decorator | p. 825: Corso di Metodologie di Programmazione - Prof. Roberto Navigli I Decorator nelle API I/O di Java 14 | uso di BufferedInputStream su FileInputStream; nessuna gerarchia applicativa aggiunta |
| Command/Callback | p. 827: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Command/Callback pattern • A volte è necessario effettuare richiest | InputCommand e controller |
| Interfacce funzionali e lambda | p. 835: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 32: Sommario • Metodi di default • Interfacce funzionali •  | osservatori, filtri, listener audio |
| Metodi default | p. 838: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Metodi di default per le interfacce • E’ possibile aggiungere metod | GameState.update per schermate statiche |
| Riferimenti a metodi | p. 849: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Riferimenti a metodi esistenti • E’ possibile passare riferimenti a | Comparator, factory e Stream |
| Eventi e piccolo esempio Swing | p. 865: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Ascolto degli eventi da Java 7 a Java 8 JButton button = new JButto | JFrame/JButton/ActionListener presenti nella slide; pannello e game loop da approfondire |
| Reflection | p. 900: Corso di Metodologie di Programmazione - Prof. Roberto Navigli Lezione 33: Sommario • Reflection • Rilascio del codice • Asserzion | conoscenza del corso; nessuna costruzione o invocazione riflessiva del gioco |
| Optional | p. 929: java.util.Optional come contenitore di riferimenti • java.util.Optional è un contenitore di un riferimento che potrebbe essere o n | ricerca facoltativa di stanza, profilo e salvataggio |
| Stream, operazioni intermedie e terminali | p. 933: Stream: operazioni intermedie e terminali • Le operazioni possono essere intermedie o terminali – Intermedie: restituiscono un alt | classifica e selezione dei pickup |

## API e architetture da studiare in aggiunta

Non è stata individuata una trattazione esplicita di MVC, State, Repository/DAO, Facade o Abstract Factory. La parola repository in una slide di ricerca non descrive il pattern. Il nome State presente in altri contesti non è prova di una lezione sul pattern.

Swing è parzialmente presente con l’esempio di p. 865: non si estende questa evidenza a JPanel, Timer, paintComponent, InputMap/ActionMap, JLayeredPane, CardLayout o EDT. AWT compare con eventi e BorderLayout; Graphics2D, BufferedImage, ImageIO, trasformazioni e rendering non hanno una spiegazione esplicita individuata.

Non è stata trovata trattazione di javax.sound.sampled. File e flussi sono nel corso, mentre Files/Path, Properties, gestione del mixer, LocalDateTime, regex e try-with-resources richiedono lettura aggiuntiva. Il principio di chiudere risorse ed eccezioni va distinto dalle API specifiche. Il progetto non usa framework, reflection invocativa, parallelStream o una propria architettura multithread.

Non è disponibile una consegna ufficiale distinta che specifichi i pattern obbligatori. Il vecchio report riferisce un chiarimento “otto stanze più shop”, senza fornire il testo originale: lo si conserva come informazione storica, non come prova di conformità formale.

## Indice di tutte le pagine

Sono riportate le prime parole significative, per localizzare le sezioni senza riprodurre la dispensa. Una pagina senza testo estraibile è indicata esplicitamente e non diventa prova negativa di un concetto.

| Pagina fisica | Inizio del contenuto estratto |
|---|---|
| 1 | Roberto Navigli Metodologie di Programmazione: Design pattern |
| 2 | This is all about opening your mind! 29/05/2020Metodologie di Programmazione Roberto Navigli 2 |
| 3 | Iniziamo con un caso concreto: un Simulatore di Anatre • Hai appena sviluppato un fantastico simulatore di anatre:  |
| 4 | Ma ora vogliamo aggiungere il volo! • Il cliente decide che il simulatore deve permettere alle anatre di volare • S |
| 5 | Ma qualcosa può andare male! • Anche le anatre di plastica volano! • Nell’aggiungere il metodo vola non abbiamo pen |
| 6 | Come risolvere il problema? • Idea 1: Sovrascriviamo il metodo vola nell’AnatraDiPlastica! • Ma se aggiungiamo un a |
| 7 | E se usassimo le interfacce? • Idea 2: implementiamo un’interfaccia per ogni comportamento dell’anatra – L’ereditar |
| 8 | Codificare i comportamenti mediante interfacce • Una buona scelta: permette a ciascuna sottoclasse di implementare  |
| 9 | Abbiamo bisogno di un Design Pattern! Principio di design: identifica gli aspetti della tua applicazione che varian |
| 10 | Modellare i comportamenti di una classe • Progettiamo un’interfaccia funzionale per ogni comportamento • Per ogni p |
| 11 | Integrare i comportamenti nella classe • La classe Anatra ora delega i suoi comportamenti di volo e starnazzo, inve |
| 12 | Metodi “personalizzabili” • Grazie all’incapsulamento separato dei comportamenti, abbiamo in realtà dei metodi “per |
| 13 | Client Strategy Pattern: The Big Picture 29/05/2020Metodologie di Programmazione Roberto Navigli 13 AnatraTuffatric |
| 14 | Strategy pattern in Java 8! • Come realizzare lo strategy pattern in Java 8? • Le varie implementazioni di un metod |
| 15 | Che principio abbiamo utilizzato? Principio di design: preferisci la composizione all’ereditarietà • Invece di ered |
| 16 | Congratulations on your first Design Pattern: the Strategy Pattern! 29/05/2020Metodologie di Programmazione Roberto |
| 17 | Alcuni esempi di uso del pattern Strategy • Ordinamento (vogliamo ordinare i numeri, ma non sappiamo a priori quale |
| 18 | Esercizio: String2Integer • Modificare il seguente codice della classe String2Integer in modo da rendere dinamico i |
| 19 | 29/05/2020Metodologie di Programmazione Roberto Navigli 20 Soluzione: String2Integer |
| 20 | Esercizio: Array comparabile in modo flessibile 29/05/2020Metodologie di Programmazione Roberto Navigli 21 • Si pro |
| 21 | FilteredFile • Reingegnerizzare la seguente classe in modo da poter aggiungere con un metodo addFilter una sequenza |
| 22 | Cos’è un Design Pattern • E’ un modo di PENSARE il codice e la struttura a oggetti • I pattern sono il “succo” dei  |
| 23 | Un secondo caso concreto: monitoraggio del tempo • Supponiamo di dover costruire una stazione di monitoraggio del t |
| 24 | Schema dell’applicazione di monitoraggio del tempo 29/05/2020Metodologie di Programmazione Roberto Navigli 25 stazi |
| 25 | Come realizzare la classe TempoAggiornato? 29/05/2020Metodologie di Programmazione Roberto Navigli 26 TempoAggiorna |
| 26 | Una prima implementazione di TempoAggiornato 29/05/2020Metodologie di Programmazione Roberto Navigli 27 ottiene le  |
| 27 | Come possiamo rendere questo meccanismo flessibile in modo da non dover “cablare” l’elenco dei dispositivi che vogl |
| 28 | Possiamo utilizzare l’Observer Pattern Come l’abbonamento a un settimanale: 1. Panini stampa Topolino 2. Ti abboni  |
| 29 | Subject + Observer = Observer Pattern 29/05/2020Metodologie di Programmazione Roberto Navigli 30 TempoAggiornato te |
| 30 | Subject (o Observable) + Observer = Observer Pattern 29/05/2020Metodologie di Programmazione Roberto Navigli 31 Tem |
| 31 | Sporchiamoci le mani: le interfacce 29/05/2020Metodologie di Programmazione Roberto Navigli 32 |
| 32 | Sporchiamoci le mani: le implementazioni (1) 29/05/2020Metodologie di Programmazione Roberto Navigli 33 |
| 33 | Sporchiamoci le mani: le implementazioni (2) 29/05/2020Metodologie di Programmazione Roberto Navigli 34 |
| 34 | Utilizzo principale del pattern Observer • GUI e gestione degli eventi • Un oggetto si "registra" per ricevere ogni |
| 35 | 29/05/2020Metodologie di Programmazione Roberto Navigli 37 |
| 36 | 29/05/2020Metodologie di Programmazione Roberto Navigli 38 |
| 37 | Un’applicazione JavaFX deve estendere Application • E sovrascriverne il metodo void start(Stage stage) • Uno stage  |
| 38 | Pannelli disponibili • Pane – posizionamento assoluto • FlowPane – utilizza un flusso di nodi • HBox – organizza i  |
| 39 | Panes in JavaFX 29/05/2020Metodologie di Programmazione Roberto Navigli 41 |
| 40 | Assegnare uno stile ai controlli • E’ possibile assegnare uno stile mediante CSS scene.getStylesheets().add(styleFi |
| 41 | Animazioni e grafici 29/05/2020Metodologie di Programmazione Roberto Navigli 43 |
| 42 | Che principio abbiamo utilizzato? Principio di design: progetta in modo da accoppiare gli oggetti che interagiscono |
| 43 | Esempio con Swing 29/05/2020Metodologie di Programmazione Roberto Navigli 45 |
| 44 | Esercizio: Borsa (1) 29/05/2020Metodologie di Programmazione Roberto Navigli 46 • Si considerino le seguenti cinque |
| 45 | Esercizio: Borsa (2) 29/05/2020Metodologie di Programmazione Roberto Navigli 47 • Si mostrino le criticità e si ris |
| 46 | Reactive stream • Un paradigma di programmazione che gestisce il recupero di dati da sorgenti multiple, (quasi) in  |
| 47 | Sono coinvolti 4 attori: Producer, Subscriber, Subscription e Processor 29/05/2020Metodologie di Programmazione Rob |
| 48 | Se un’entità è sia un Producer che un Subscriber, è un Processor • Un intermediario nello stream di dati • Permette |
| 49 | Flow e le 4 interfacce in Java 9 • Quattro interfacce definite all’interno della classe java.util.concurrent.Flow • |
| 50 | Flow e le 4 interfacce in Java 9 • Flow.Subscriber&lt;T&gt; ha 4 metodi: • Flow.Processor&lt;T,R&gt; estende Subscriber&lt;T&gt; e Pr |
| 51 | Creare oggetti • Finora siamo stati abituati a creare oggetti mediante la parola chiave new Anatra anatra = new Ana |
| 52 | Ricorda: separa ciò che cambia da ciò che rimane uguale 29/05/2020Metodologie di Programmazione Roberto Navigli 54  |
| 53 | La classe Pizzeria 29/05/2020Metodologie di Programmazione Roberto Navigli 55 Ma se voglio aggiungere un’altra pizz |
| 54 | Dobbiamo incapsulare la creazione degli oggetti • Mediante un nuovo oggetto che chiamiamo Factory • Factory si occu |
| 55 | Il Simple Factory Pattern 29/05/2020Metodologie di Programmazione Roberto Navigli 57 Pizza impasta(); cuoci(); tagl |
| 56 | Esempi di Factory in Java • Charset.forName • NumberFormat.getInstance • Class.forName • List.of, Set.of, Map.of, S |
| 57 | E se avviassimo un “franchising” della nostra Pizzeria? • Le diverse pizzerie si troveranno in posti diversi • Ognu |
| 58 | Un framework generale per la Pizzeria 29/05/2020Metodologie di Programmazione Roberto Navigli 60 Pizzeria ordinaPiz |
| 59 | Il Factory Pattern 29/05/2020Metodologie di Programmazione Roberto Navigli 61 Creatore metodoFactory(); operazione( |
| 60 | Riferimento a costruttori esistenti • E’ possibile passare riferimenti a metodi esistenti • Utilizzando la sintassi |
| 61 | Che principio abbiamo utilizzato? Principio di design: Nel costruire oggetti, lascia alle sottoclassi la possibilit |
| 62 | Esercizio: Scrittori di libri (1) 29/05/2020Metodologie di Programmazione Roberto Navigli 64 • Si considerino le se |
| 63 | Esercizio: Scrittori di libri (2) 29/05/2020Metodologie di Programmazione Roberto Navigli 65 • Si mostrino le criti |
| 64 | Builder pattern • E' un altro pattern per la creazione di oggetti • Utile quando si hanno molti parametri, alcuni o |
| 65 | Builder: passi 1. Crea una nuova classe, tipicamente chiamata ClasseBuilder se Classe è la classe di cui si voglion |
| 66 | Vantaggi e svantaggi Vantaggi: • Permette di rendere più flessibile la costruzione di oggetti con molti parametri • |
| 67 | Creare libri con il pattern Builder 29/05/2020Metodologie di Programmazione Roberto Navigli 69 • Utilizzare il patt |
| 68 | Esercizio con il pattern Builder 29/05/2020Metodologie di Programmazione Roberto Navigli 70 • Utilizzare il pattern |
| 69 | Esercizio con il pattern Builder: StringBuilder2 • Utilizzare il pattern Builder per creare una versione "lazy" del |
| 70 | Possono esistere classi con un’unica istanza? • Certamente! Ad esempio: Paperino • Tuttavia nulla mi impedisce di c |
| 71 | Il Singleton Pattern: forzare un unico punto di accesso 29/05/2020Metodologie di Programmazione Roberto Navigli 73  |
| 72 | Paperino vs. Paperinik • Ricordate l’esercizio Disney vs. Marvel? • Bisognava fare in modo che i personaggi avesser |
| 73 | • Con il pattern Singleton! 29/05/2020Metodologie di Programmazione Roberto Navigli 75 Paperino vs. Paperinik Ho un |
| 74 | Un altro esempio: una rete semantica • E’ un grafo che codifica la conoscenza del mondo reale • Mediante: – concett |
| 75 | Che principio abbiamo utilizzato? Principio di design: Fai in modo che la classe modelli la realtà e non permetta c |
| 76 | Valutazione del corso 29/05/2020Metodologie di Programmazione Roberto Navigli 78 |
| 77 | Dal blog del corso 29/05/2020Metodologie di Programmazione Roberto Navigli 79 |
| 78 | Come associare diverse implementazioni a un’astrazione • Supponiamo di modellare un oggetto Automobile mediante due |
| 79 | Come associare diverse implementazioni a un’astrazione • Abbiamo due tipi concreti di automobili • Supponiamo di vo |
| 80 | Il Decorator Pattern • E’ possibile aggiungere nuove responsabilità a un oggetto senza che esso lo sappia • Il Deco |
| 81 | Il Decorator Pattern: The Big Picture 29/05/2020Metodologie di Programmazione Roberto Navigli 83 Componente operazi |
| 82 | Il Decorator Pattern per rappresentare graficamente le automobili 29/05/2020Metodologie di Programmazione Roberto N |
| 83 | Il Decorator Pattern per rappresentare graficamente le automobili 29/05/2020Metodologie di Programmazione Roberto N |
| 84 | I Decorator nelle API I/O di Java 29/05/2020Metodologie di Programmazione Roberto Navigli 86 |
| 85 | Che principio abbiamo utilizzato? Principio di design: Le classi dovrebbero essere aperte all’estensione ma chiuse  |
| 86 | Command/Callback pattern • A volte è necessario effettuare richieste a oggetti senza sapere nulla relativamente all |
| 87 | Come fare? • Si crea un’interfaccia che espone il metodo generale: @FunctionalInterface public interface Callback { |
| 88 | Un esempio: associare delle operazioni a un menù 29/05/2020Metodologie di Programmazione Roberto Navigli 90 |
| 89 | Un esempio: associare delle operazioni a un menù 29/05/2020Metodologie di Programmazione Roberto Navigli 91 |
| 90 | Esercizio: applicare il pattern Command in modo da incapsulare il comportamento dell'azione associata e renderlo pa |
| 91 | Quali pattern abbiamo visto? • Behavioral pattern (relativi al comportamento): – Strategy Pattern • Per rendere fle |
| 92 | Quali pattern abbiamo visto? • Creational pattern (relativi alla creazione di oggetti): – SimpleFactory e Factory • |
| 93 | Per approfondire… 29/05/2020Metodologie di Programmazione Roberto Navigli 95 |
| 94 | Tips & Tricks • Cosa sapere per l'esonero: – Collection – Classi e metodi generici – Comparator e i suoi metodi e d |
| 95 | CONGRATULAZIONI: SIAMO (QUASI) ALLA FINE! 29/05/2020Metodologie di Programmazione Roberto Navigli 98 |
| 96 | Valutazione del corso 29/05/2020Metodologie di Programmazione Roberto Navigli 99 |
| 97 | La mia storia e un consiglio per la vita, l’universo e tutto quanto… • Ho provato a buttare giù alcuni obiettivi ch |
| 98 | 29/05/2020NLP: Work at the Sapienza University of Rome Pagina 101 |
| 99 | Butterflies and Hurricanes Change everything you are and everything you were ... Your hard times are ahead ... Best |
| 100 | 29/05/2020Metodologie di Programmazione Roberto Navigli 103 |
| 101 | Two ERC projects! 29/05/2020Recent achievements in multilingual NLP Roberto Navigli 105 MultiJEDI: ERC Starting Gra |
| 102 | Two ERC projects! 29/05/2020Recent achievements in multilingual NLP Roberto Navigli 106 MultiJEDI: ERC Starting Gra |
| 103 | Projects we are involved in 29/05/2020NLP: Work at the Sapienza University of Rome Pagina 107 • MOUSSE (1.5Meuros): |
| 104 | 29/05/2020NLP: Work at the Sapienza University of Rome Pagina 108 Language Understanding cum Knowledge Yield |
| 105 | BabelNet is our biggest success • Well-known worldwide • Continuously updated • Most cited 2012 paper in Artificial |
| 106 | BabelNet is our biggest success • Well-known worldwide • Continuously updated • Most cited 2012 paper in Artificial |
| 107 | 29/05/2020NLP: Work at the Sapienza University of Rome Pagina 111 |
| 108 | Success of my research group • Past students are now at: – Microsoft Bing London (Andrea Moro) – University of Camb |
| 109 | 29/05/2020Metodologie di Programmazione Roberto Navigli 114 |
| 110 | I (We?) Have a Dream: Strong Artificial Intelligence (AI)! • A grand goal: creating autonomous intelligent AIs – Po |
| 111 | An Intermediate (Grand) Goal: Weak AI • Intermediate (but hard): creating software that behaves in an intelligent w |
| 112 | ...which is already pretty difficult: • Stephen Colbert talking to SIRI: Pagina 117 29/05/2020Overcoming the Langua |
| 113 | A Key Goal of AI – Multilingual Machine Reading • Why? Machines could potentially "read" the entire Web • Answer al |
| 114 | Nessun testo estraibile; pagina grafica o vuota. |
| 115 | From MultiJEDI to MOUSSE: a Quantum Leap! MultiJEDI (2011-16) Large multilingual repository of concepts: BabelNet D |
| 116 | • N2 Machine Translation – Universal semantics as the long-sought-for interlingua • Way beyond current machine tran |
| 117 | 29/05/2020Metodologie di Programmazione Roberto Navigli 122 |
| 118 | Babelscape: Multilinguality at your fingertips • Una startup Sapienza ipertecnologica • Un ambiente ideale per svil |
| 119 | Babelscape • A Sapienza startup company born based on the success of the ERC project • We are currently working wit |
| 120 | Convididere i successi all’Open Baladin! 29/05/2020Metodologie di Programmazione Roberto Navigli 126 |
| 121 | 29/05/2020Metodologie di Programmazione Roberto Navigli 127 |
| 122 | Percorso di eccellenza o collaborazione con il gruppo • Se vuoi iniziare a lavorare su queste tematiche • Se hai de |
| 123 | 29/05/2020Metodologie di Programmazione Roberto Navigli 129 |
| 124 | Kurt Vonnegut • Giornalista: "Da dove vengono le sue idee rivoluzionarie?" • Vonnegut: "Dalle scuole pubbliche di I |
| 125 | • "Quanti di voi hanno avuto un insegnante, in qualunque grado di istruzione, che vi ha resi più entusiasti di esse |
| 126 | La metafora del viaggio • Quando inizi a studiare • Quando acceleri • Quando sei a regime (AKA: una macina!) • Ti g |
| 127 | 29/05/2020Metodologie di Programmazione Roberto Navigli 141 |
| 128 | 29/05/2020Metodologie di Programmazione Roberto Navigli 142 |
| 129 | 29/05/2020Machine Translation Roberto Navigli Pagina 143 |
| 130 | E ora non rimane che: 1. (Finire di) studiare 2. Superare l’esame con successo! 29/05/2020Metodologie di Programmaz |
| 131 | GRAZIE! 29/05/2020Metodologie di Programmazione Roberto Navigli 145 |
| 132 | Metodologie di Programmazione •Lezione 1: Introduzione |
| 133 | Obiettivi del corso 2 • Fornire i concetti fondamentali della programmazione orientata agli oggetti • Fornire strum |
| 134 | Da dove venite… • Un tipo di programmazione imperativa in cui il programma è costituito da una o più procedure (fun |
| 135 | Dove stiamo andando • La programmazione orientata agli oggetti fornisce nuovi strumenti per rappresentare elementi  |
| 136 | Tutto è un oggetto 5 • Un oggetto è un po’ come un piccolo computer  Ha uno stato  Puoi “farci delle cose” (= ha  |
| 137 | Un programma è una collezione di oggetti 6 • Per effettuare una richiesta a un oggetto, si invia un messaggio a que |
| 138 | La “memoria” degli oggetti e l’information hiding 7 • Un nuovo tipo di oggetto può essere creato utilizzando oggett |
| 139 | Ogni oggetto ha un suo tipo: la classe 8 • Ogni oggetto è istanza di una classe • La classe è identificata dai mess |
| 140 | Ereditarietà 9 • Vogliamo evitare di ricreare nuove classi di oggetti quando esse hanno funzionalità simili Cerchio |
| 141 | Polimorfismo 10 • E’ possibile utilizzare una classe base, senza dover conoscere necessariamente la classe specific |
| 142 | Parliamo di Java • Un linguaggio di programmazione potente, orientato agli oggetti  Creato da James Gosling e altr |
| 143 | Caratteristiche di Java (1) • Indipendenza dalla piattaforma:  Portabile: “WORA” (write once, run anywhere)  Al c |
| 144 | Caratteristiche di Java (2) • Multithreaded:  E’ possibile scrivere programmi che gestiscono attività eseguite in  |
| 145 | Caratteristiche di Java (3) • Distribuito:  Progettato per ambienti distribuiti come Internet • Dinamico  Si adat |
| 146 | Statistiche • Dal sito http://www.java.com/en/about/ 15 |
| 147 | Metodologie di Programmazione •Lezione 2: Hello World! |
| 148 | Lezione 2: Sommario • Un primo programma Java: Hello World! • Confronto con altri linguaggi di programmazione • Met |
| 149 | Hello World! • Un primo esempio di programma scritto in Java • Il classico Hello World! 3 |
| 150 | Anatomia di Hello World! 4 Corpo del metodo Metodo main Istruzioni • Il programma (meglio: la classe) Java risiede  |
| 151 | Sequenza 5 • Le istruzioni sono raggruppate in un corpo, racchiuso da parentesi graffe • Ogni istruzione termina co |
| 152 | Il primo programma in Java in 3 passi 6 • Crea un programma • Compilalo • Eseguilo editor compilatore JVMHelloWorld |
| 153 | Hello World! In Python 7 • Ricordate? • Programma eseguito mediante interprete Chiamata a funzione print |
| 154 | Hello World! in C 8 • Ricordate? • Compila, linka ed esegui Funzione main |
| 155 | Ricevere un input ed emettere un output 9 • Compila: javac BotSempliceSemplice.java • Esegui: java BotSempliceSempl |
| 156 | Il vostro programma dal punto di vista dell’utente 10 • Abbiamo implementato un programma che prende una stringa in |
| 157 | • Javac prende in input una classe .java (una stringa di testo) e ne restituisce la versione “compilata” .class (un |
| 158 | Coding Horror: Anarchia vs. Regole di Stile 12 • Posso scrivere HelloWorld.java in questo modo? • Potenzialmente Sì |
| 159 | Due stili altrettanto validi • Stile simmetrico • Stile Kernighan & Ritchie (K&R) 13 |
| 160 | printf 14 • Potete usare System.out.printf() per formattare l’output formato descrizione %b stampa il valore boolea |
| 161 | Esercizi • Scrivere una classe Java chiamata PrimoProgramma che stampi a video la stringa “Primo Programma”, andand |
| 162 | Metodologie di Programmazione •Lezione 3: Tipi di dato fondamentali |
| 163 | Lezione 3: Sommario • Tipi di dato • Tipi di dato di base o primitivi • Intervalli e dimensioni in memoria • Variab |
| 164 | Che cos’è un tipo di dato • Un tipo di dato è un insieme di valori e di operazioni definite su tali valori:  Inter |
| 165 | Tipi di dati di base (o primitivi) 4 • I tipi di dati di base sono built-in, ovvero sono predefiniti nel linguaggio |
| 166 | Principali tipi di dato di base 5 Tipo Insieme di valori Operatori comuni Esempi di valori int interi + - * / % 42  |
| 167 | Intervallo dei valori e dimensioni 6 Tipo Intervallo Dimensione double parte intera: ±10308, parte frazionaria: cir |
| 168 | Variabili, dichiarazioni e assegnazioni 7 • Una variabile è un nome usato per riferirsi a un valore di un tipo di d |
| 169 | Differenze rispetto al linguaggio Python 8 • In Java dobbiamo sempre specificare il tipo della variabile • Questo t |
| 170 | Variabili e identificatori (1) 9 • Il nome assegnato a una variabile è detto identificatore, ovvero una sequenza di |
| 171 | Variabili e identificatori (2) 10 k MyInteger myInteger contatoreIntero unaVariabile PosizioneX mia_variabile POSIZ |
| 172 | Letterali 11 • Un letterale è una rappresentazione a livello di codice sorgente del valore di un tipo di dati • 42  |
| 173 | Assegnazioni e inizializzazione 12 • Alcuni esempi: • Al momento della dichiarazione, il valore iniziale della vari |
| 174 | Assegnazioni e inizializzazione 13 • Alcuni esempi: • Al momento della dichiarazione, il valore iniziale della vari |
| 175 | Espressioni 14 • Un’espressione è un letterale, una variabile o una sequenza di operazioni su letterali e/o variabi |
| 176 | Assegnare un’espressione a una variabile 15 1) Calcola il valore dell’espressione destra (5*2+15) 2) Assegna il val |
| 177 | Precedenza degli operatori aritmetici 16 Operatori Operazioni Precedenza *, /, % Moltiplicazione, divisione, resto  |
| 178 | Quanto fa 5-2-3/2.0+2*2-5%2/2.0? 17 0 xxx 0.5 xx 2.75 x 3.5 xx 4 xxxx 4.5 x 5 xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx |
| 179 | Quanto fa 5-2-3/2.0+2*2-5%2/2.0? 18 • Prima si effettuano i prodotti, le divisioni e i moduli da sinistra verso des |
| 180 | Esercizi 1. Scrivere l’istruzione Java che definisce una variabile intera k con valore 42 2. Scrivere l’istruzione  |
| 181 | Metodologie di Programmazione •Lezione 4: Conversioni di tipo |
| 182 | Lezione 4: Sommario • Conversioni di tipo • Caratteri e stringhe • Booleani • Operatori di confronto • Consapevolez |
| 183 | Da stringhe a tipi primitivi 3 • Supponiamo di voler utilizzare l’input di un programma per effettuare dei calcoli  |
| 184 | Da stringhe a tipi primitivi 4 • Supponiamo di voler utilizzare l’input di un programma per effettuare dei calcoli  |
| 185 | Da dati primitivi a stringhe 5 • Java definisce l’operatore + sul tipo di dato “built-in” String • Quando usiamo +  |
| 186 | Come si fa in Python? 6 • Da stringa s a intero k: k = int(s) • Da intero k a stringa s: s = str(k) • Da stringa s  |
| 187 | Caratteri e stringhe 7 • Un char è un carattere alfanumerico o un simbolo • Ci sono 216 possibili valori di caratte |
| 188 | Booleani 8 • Il tipo booleano ha solo due valori possibili: true (vero) e false (falso) • Gli operatori disponibili |
| 189 | Esempi di variabili booleane 9 • boolean piove = true; • boolean giocoAPallone = !piove; • boolean fuoriForma = tru |
| 190 | Operatori di confronto 10 • Tutti definiti su ciascun tipo numerico primitivo • Producono un valore booleano  Ugua |
| 191 | Operatori di confronto 11 operatore significato true false == uguale 42 == 42 42 == 43 != diverso 42 != 43 42 != 42 |
| 192 | Esempi di espressioni 12 Output: Questa riga va eliminata! |
| 193 | Errori tipici 13 |
| 194 | Esempio: anno bisestile 14 • Compila: javac AnnoBisestile.java • Esegui: java AnnoBisestile 2012 • Output: L’anno 2 |
| 195 | Consapevolezza del tipo di dato 15 • Regola aurea: sii sempre consapevole del tipo di dati che il tuo programma sta |
| 196 | Conversioni di tipo 16 • Conversione esplicita:  Utilizzando un metodo che prende in ingresso un argomento di un t |
| 197 | Conversioni di tipo: esempi 17 03/03/15 espressione tipo valore (int)2.71828 int 2 Math.round(2.71828) long 3 (int) |
| 198 | Esempio: un generatore di numeri 18 Commento su singola linea Escluso 1 |
| 199 | Esercizi (1) 19 1. Scrivere una classe Moltiplica che, dati in input 2 numeri interi, ne restituisca a video il pro |
| 200 | Esercizi (2) 4. Scrivere una classe Variabili che, all’interno del metodo main, dichiari una variabile intera i, un |
| 201 | Metodologie di Programmazione Lezione 6: Concetti fondamentali della programmazione orientata agli oggetti |
| 202 | Lezione 6: Sommario • Classi e oggetti • Campi e metodi • Costruttori • Variabili locali e campi 2 |
| 203 | Classi e oggetti • Possono:  Modellare gli oggetti del mondo reale  Rappresentare oggetti grafici  Rappresentare |
| 204 | Classi e oggetti • Una classe è un pezzo del codice sorgente di un programma che descrive un particolare tipo di og |
| 205 | Classe vs. oggetto 5 • Classe: automobile • Attributi:  String modello;  Color colore;  int numPasseggeri;  dou |
| 206 | Classe vs. oggetto 6 • Classe:  Definita mediante parte del codice sorgente del programma  Scritta dal programmat |
| 207 | Classe vs. oggetto 7 • Classe:  Specifica la struttura (ovvero numero e tipi) degli attributi dei suoi oggetti  S |
| 208 | Corso di Metodologie di Programmazione - Prof. Roberto Navigli03/03/15Metodologie di Programmazione Roberto Navigli |
| 209 | Classi e file sorgenti 9 • Ogni classe è memorizzata in un file separato • Il nome del file DEVE essere lo stesso d |
| 210 | Librerie 10 • I programmi Java normalmente non sono scritti da zero • Esistono migliaia di classi di libreria per o |
| 211 | Esercizio: un contatore 11 • Vogliamo realizzare una classe che rappresenta un contatore • Il contatore permette di |
| 212 | Come strutturare il codice di una classe? 12 classe campi metodi metodo 1 istruzione 1 istruzione 2 … istruzione n  |
| 213 | Counter.java 13 Dichiarazione di un campo Tipicamente i campi sono privati Costruttore degli oggetti della classe I |
| 214 | Campi 14 • Un campo (detto anche variabile di istanza) costituisce la memoria privata di un oggetto • Ogni campo ha |
| 215 | Dichiarare un campo 15 • La dichiarazione di un campo avviene come segue: Tipicamente ad accesso privato Se specifi |
| 216 | Esempi di campo 16 |
| 217 | • Un metodo è tipicamente pubblico, ovvero visibile a tutti • Il nome di un metodo per convenzione inizia con una l |
| 218 | Definizione di un metodo 18 • La definizione di un metodo avviene come segue: • Esempi: Tipicamente ad accesso pubb |
| 219 | Metodi e valori restituiti 19 • Un metodo può restituire un valore al chiamante • La parola chiave void nell’intest |
| 220 | Costruttori • Metodi (funzioni) per la creazione degli oggetti di una classe • Possiedono sempre lo stesso nome del |
| 221 | Costruttori: l’esempio del contatore 21 Stesso nome della classe Input del costruttore Inizializzazione dei campi |
| 222 | Costruttori: creazione dell’oggetto 22 • Un oggetto viene creato con l’operatore new: Il numero, l’ordine e i tipi  |
| 223 | Costruttori: creazione dell’oggetto 23 • Un oggetto viene creato con l’operatore new: Counter value = Counter value |
| 224 | Ancora sui costruttori 24 • Non è obbligatorio specificare un costruttore • Se non ne viene specificato uno, Java c |
| 225 | Implementazione del metodo reset() 25 • Versione 1: semplicemente azzera il contatore • Versione 2: reimposta il co |
| 226 | Chiamate di metodi 26 • Vengono chiamati su un particolare oggetto |
| 227 | Chiamate di metodi 27 • Il numero e i tipi dei parametri (argomenti) passati a un metodo deve coincidere con i para |
| 228 | Variabili locali vs. campi 28 • I campi sono variabili dell’oggetto  Sono visibili almeno dall’interno dell’oggett |
| 229 | Esercizio: la classe Rettangolo 29 • Progettare una classe Rettangolo i cui oggetti rappresentano un rettangolo e s |
| 230 | Esercizio: la classe ContoCorrente • Si progetti la classe ContoCorrente che rappresenta il conto corrente di un cl |
| 231 | Metodologie di Programmazione Lezione 7: Incapsulamento e inizializzazione di default |
| 232 | Lezione 7: Sommario 2 • Incapsulamento • Modalità di accesso a campi e metodi • Inizializzazione implicita dei camp |
| 233 | Incapsulamento • Ma perché utilizziamo le parole chiave public e private? • Per nascondere le informazioni (“inform |
| 234 | Perché incapsulare? 4 • Si semplifica e modularizza il lavoro di sviluppo assumendo un certo funzionamento a “scato |
| 235 | Come interagiscono le classi tra loro? 5 • Una classe interagisce con le altre principalmente (=quasi solo) attrave |
| 236 | Accesso a campi e metodi (inclusi i costruttori) 6 • I campi e i metodi possono essere pubblici, privati (o protett |
| 237 | Un esempio: realizzare un semplice menù 7 • Dovete realizzare la classe Menu, in grado di visualizzare un menù come |
| 238 | Fase 1: identifica i metodi richiesti 8 • Aggiungere una nuova opzione • Visualizzare il menù |
| 239 | Fase 2: specifica l’interfaccia pubblica 9 • Aggiungere una nuova opzione: • Visualizzare il menù: • Costruire l’og |
| 240 | Fase 3: scrivere la documentazione per l’interfaccia pubblica 10 |
| 241 | Fase 4: identifica i campi 11 • In ogni momento, qual è lo stato di un oggetto di tipo Menu? |
| 242 | Fase 5: implementa i metodi 12 |
| 243 | Fase 6: collauda la classe 13 • Scriviamo un’altra classe per “testare” (collaudare) la nostra: |
| 244 | Inizializzazione implicita per i campi di classe 14 • Al momento della creazione dell’oggetto i campi di una classe |
| 245 | Esempio di inizializzazione implicita 15 non inizializzato esplicitamente idem… Crea un nuovo oggetto in memoria co |
| 246 | Esercizio: registratore di cassa 16 • Progettare una classe che costituisca un modello di registratore di cassa • L |
| 247 | Metodologie di Programmazione Lezione 8: La classe String |
| 248 | Lezione 8: Sommario 2 • La classe java.lang.String • Metodi per:  manipolare le stringhe  ottenere informazioni d |
| 249 | La classe java.lang.String • Una classe fondamentale, perché è relativa a un tipo di dato i cui letterali sono part |
| 250 | Ottenere la lunghezza di una stringa • La classe String è dotata del metodo length • Ad esempio: String s = “ciao”; |
| 251 | Stringa tutta in maiuscolo o tutta in minuscolo • Con i metodi toLowerCase() e toUpperCase() si ottiene un’altra st |
| 252 | Ottenere singoli caratteri • E’ possibile ottenere il k-esimo carattere di una stringa con il metodo charAt • Impor |
| 253 | Ottenere una sottostringa • E’ possibile ottenere una sottostringa di una stringa con il metodo substr(startIndex,  |
| 254 | Concatenare stringhe • La concatenazione tra due stringhe può essere effettuata con l’operatore “speciale” + oppure |
| 255 | Cercare in una stringa • Si può cercare la (prima) posizione di un carattere c con indexOf(c)  restituisce -1 se i |
| 256 | Sostituire caratteri e sottostringhe • Con il metodo replace è possibile sostituire tutte le occorrenze di un carat |
| 257 | Confrontare stringhe • Le stringhe, come peraltro tutti gli altri oggetti, vanno SEMPRE confrontate con il metodo e |
| 258 | Spezzare le stringhe • Il metodo split prende in input un’espressione regolare s (senza entrare in dettagli, è suff |
| 259 | Riprendiamo l’esercizio Menù 13 |
| 260 | Quindi se volessi aggiungere un metodo Menu.getOption()? • Aggiungere un metodo getOption alla classe Menu che, dat |
| 261 | • Progettare una classe Stringa42, costruita a partire da 3 stringhe in input, che concateni le stringhe inframezza |
| 262 | 16 La Stringa “magica”: soluzione |
| 263 | Esercizio: punti e segmenti• Progettare una classe Punto per la rappresentazione di un punto nello spazio tridimens |
| 264 | Metodologie di Programmazione Lezione 9: Riferimenti a oggetti, heap & stack |
| 265 | Lezione 9: Sommario •Riferimenti e oggetti •Anatomia della memoria: stack & heap •Campi statici •Metodi statici •An |
| 266 | Tipi di dato in Java: valori primitivi vs. oggetti 3 •E’ importante tenere a mente la differenza tra: §Valoridi tip |
| 267 | Riferimenti e oggetti 4 •I riferimentisono ciò che è rimasto in Javadei puntatori (di linguaggi di più basso livell |
| 268 | Variabili di tipi primitivi e variabili “riferimento” 5 •Le variabilicontengono: §valori di tipi di dati primitivi  |
| 269 | Oggetti: i tre passi della dichiarazione, creazione e assegnazione 6 •Dichiarazione: §Menu menu= new Menu(); •Creaz |
| 270 | Anatomia della memoria: stack e heap 7 •Esistono due tipi di memoria: lo heape lo stack •Sullo stackvanno le variab |
| 271 | 8 Anatomia della memoria: stack e heap •Esistono due tipi di memoria: lo heape lo stack •Sullo stackvanno le variab |
| 272 | 9 Anatomia della memoria: stack e heap •Esistono due tipi di memoria: lo heape lo stack •Sullo stackvanno le variab |
| 273 | 10 Anatomia della memoria: stack e heap •Esistono due tipi di memoria: lo heape lo stack •Sullo stackvanno le varia |
| 274 | Campi di classe: la parola chiave static 11 •I campi di una classe possono essere dichiarati static •Un campo stati |
| 275 | Esempio 12 |
| 276 | Anatomia della memoria (con campi statici) 13 heap stack 0xFA54BE02 0xFA54BE06 0xFA54BE0A . . . . . . undef undef m |
| 277 | Anatomia della memoria (con campi statici) 14 heap stack 0xFA54BE02 0xFA54BE06 0xFA54BE0A . . . . . . undef undef m |
| 278 | Anatomia della memoria (con campi statici) 15 heap stack 0xFA54BE02 0xFA54BE06 0xFA54BE0A . . . . . . undef undef m |
| 279 | Esercizio: punti e segmenti 16 •Progettare una classe Puntoper la rappresentazione di un punto nello spazio tridime |
| 280 | Metodi statici 17 •I metodi staticisono metodi di classe •NON hanno accessoai campi di istanza •Ma hanno accessoai  |
| 281 | Lettura dell’input da console 18 •Si effettua con la classe java.util.Scanner •Costruita passando al costruttore lo |
| 282 | Ancora sui package 19 •Le classi vengono inserite (categorizzate) in collezioni dette package •Ogni package racchiu |
| 283 | Package standard 20 •Le API(Application Programming Interface) di Java sono organizzate in numerosi package java la |
| 284 | La dichiarazione import 21 •Per evitare di specificare il package di una classe ogni volta che viene usata, è suffi |
| 285 | La dichiarazione import 22 •Per evitare di specificare il package di una classe ogni volta che viene usata, è suffi |
| 286 | Creazione di nuovi package 23 •I packagesono rappresentati fisicamente da cartelle(String.classsi trova sotto java/ |
| 287 | Esempio: la classe Triangolo 24 Triangolo.javasi deve trovare nella cartella it/navigli/geometry Commento Javadoc p |
| 288 | Metodologie di Programmazione Lezione 10: Strutture di controllo e costrutti iterativi |
| 289 | Lezione 10: Sommario • Strutture di controllo:  if  else  Il problema dell’else sospeso  Operatore di selezione |
| 290 | Strutture di controllo • Finora abbiamo controllato il flusso di esecuzione del programma solo mediante la sequenza |
| 291 | Prendere decisioni • Come prendere decisioni in Java? • Mediante le strutture di controllo condizionali  Alcune is |
| 292 | L’istruzione if • Per realizzare una decisione si usa l’istruzione if • La sintassi è: oppure: • Esempi: 5 Eseguite |
| 293 | Codificare l’alternativa: l’istruzione else • Per specificare l’alternativa da eseguire nel caso in cui il valore d |
| 294 | Enunciati if ed else con diagrammi di flusso • Per capire il flusso del programma controllato mediante le istruzion |
| 295 | Alcuni esempi di utilizzo di if ed else 8 valore assoluto ordina x e y massimo di x e y controlla l’errore di divis |
| 296 | L’else “sospeso” • E’ importante essere consapevoli che l’else si riferisce SEMPRE all’istruzione if immediatamente |
| 297 | Forzare il riferimento dell’else all’istruzione if richiesta • Utilizzando le parantesi graffe per specificare il c |
| 298 | Tirare un moneta (non truccata) in due righe! • Esempio di esecuzione: • java TiraMoneta  Testa • java TiraMoneta  |
| 299 | Operatore di selezione (o operatore condizionale) • In Java (come in C) esiste un operatore di selezione (operatore |
| 300 | Esercizio: estrazione del carattere centrale • Progettare un metodo che estragga il carattere centrale da una strin |
| 301 | • Fase 3: progettare il codice (o lo pseudocodice) per le istruzioni da eseguire quando la condizione è soddisfatta |
| 302 | • Progetta il flusso di controllo: • Una prima versione: 15 s.length() % 2 == 1 ? int posizione = s.length()/2; ret |
| 303 | • Fase 5: elimina le ripetizioni 16 Esercizio: estrazione del carattere centrale |
| 304 | Alternative multiple • In molte situazioni è necessario prendere più di una decisione di tipo if/else • E’ richiest |
| 305 | Esempio: descrizione del terremoto • Progettare una classe che restituisca una descrizione del terremoto dato il va |
| 306 | Alternative multiple: l’istruzione switch • Per confrontare il valore di un’espressione intera o convertibile a int |
| 307 | Esercizio: Saluto casualeProgettare un metodo che emetta sullo standard output un saluto scelto casualmente tra “ci |
| 308 | Istruzioni iterative • Molti calcoli sono inerentemente ripetitivi • La ripetizione (iterazione) è implementata in  |
| 309 | L’istruzione while • La sintassi dell’istruzione while è simile a quella dell’if: • La differenza è che le istruzio |
| 310 | Esempio: calcolare le potenze di 2 fino a 2 N • Esecuzione: java PotenzeDi2 4 0 1 1 2 2 4 3 8 4 16 23 Nota che l’in |
| 311 | Esercizio: la più grande potenza di 2 &lt;= N • Scrivere le istruzioni per calcolare la più grande potenza di 2 che si |
| 312 | Il costrutto do … while • Si comporta esattamente come il while ma la condizione di uscita viene verificata alla fi |
| 313 | L’istruzione for • E’ un costrutto alternativo al while che fornisce più flessibilità nella realizzazione di cicli  |
| 314 | Equivalenza dell’istruzione for con il while è equivalente a: 27 Ma è più elegante! |
| 315 | Alcuni esempi di utilizzo dell’istruzione for 28 calcola 1+2+…+N calcola l’armonica HN = 1+1/2+…+1/N stampa una tab |
| 316 | Altri esempi di utilizzo dell’istruzione for 29 stampa 3 righe, ciascuna con 4 asterischi stampa uno schema a scacc |
| 317 | Esercizio: for annidati • Scrivere un metodo che, dato un intero N, stampi una matrice NxN il cui elemento (i, j) v |
| 318 | Esercizio: conta parola • Scrivere un metodo che, presi in ingresso un testo sotto forma di stringa e una parola w, |
| 319 | Esercizio: stringa verticale • Scrivere un metodo che legge una stringa da console e la stampa in verticale un cara |
| 320 | • Scrivere un metodo che riceve tre stringhe e le stampa in verticale una accanto all’altra • Ad esempio: date “cia |
| 321 | • Scrivere un metodo che riceve una stringa e stampa a video il conteggio delle vocali in essa contenute • Ad esemp |
| 322 | • Scrivere un metodo che, dato un intero positivo n in ingresso, stampi i divisori propri di n (ovvero i divisori &lt; |
| 323 | • Scrivere un metodo che, dati in ingresso due interi a e b e un terzo intero N, stampi a e b e gli N numeri della  |
| 324 | Esercizio: conversione dei numeri • Progettare una classe per la conversione di base dei numeri interi • Ogni ogget |
| 325 | Esercizio: frase palindroma • Una stringa è palindroma se rimane uguale quando viene letta da sinistra verso destra |
| 326 | • Progettare una classe Cornice che rappresenti una cornice NxN, con eventuale stringa contenuta al suo interno • L |
| 327 | • Una terna pitagorica è una tripla di numeri interi a, b, c tali che 1 &lt;= a &lt;= b &lt;= c e a2+b2 = c2 • Ovvero a e b  |
| 328 | Esercizio: da cifre a lettere e viceversa • Scrivere un metodo che prenda in ingresso una stringa contenente cifre  |
| 329 | • Scrivere un metodo che, dato un intero positivo dispari N, stampi un triangolo isoscele la cui base è costituita  |
| 330 | • Progettare una classe RettangoloDiCaratteri che rappresenta un rettangolo riempito con caratteri * • Un oggetto d |
| 331 | • Aggiungere alla classe RettangoloDiCaratteri i seguenti metodi: • setCarattere(): Permette di specificare il cara |
| 332 | Uscire da un ciclo • Indipendentemente dal tipo di ciclo (while, do… while, for), può essere necessario uscire dal  |
| 333 | Saltare all’iterazione successiva • Può essere utile anche saltare all’iterazione successiva 46 Salta questa iteraz |
| 334 | Coding horror: troppi casi, troppi “corpi” { … } 47 |
| 335 | Coding horror: stampare invece di restituire 48 |
| 336 | Da evitare: campi non privati 49 |
| 337 | Coding horror: metodi statici provano a modificare campi d’istanza 50 |
| 338 | Coding horror: x = x + y (usa l’operatore +=) 51 |
| 339 | Da evitare: spreco di righe di codice… 52 |
| 340 | Coding horror: creare oggetti senza “dignità” • Non può esistere un punto senza coordinate, né un segmento con punt |
| 341 | Coding horror: varibili locali inutili 54 |
| 342 | Coding horror: parentesi inutili • L’operatore di confronto ha precedenza inferiore agli operatori aritmetici: • if |
| 343 | Coding horror: si può fare in una riga! 56 |
| 344 | Coding horror: usa double invece di float 57 |
| 345 | Coding horror: campi pubblici!!! 58 |
| 346 | Coding horror: il costruttore non salva i parametri 59 |
| 347 | Coding horror: inizializza due volte i campi 60 Prima volta (inutile) Seconda volta (corretto) |
| 348 | Coding horror: variabili di appoggio come campi! 61 |
| 349 | Coding horror: variabili locali a un corpo 62 Inaccessibili all’esterno dell’if Inaccessibili all’esterno dell’if I |
| 350 | Da evitare: chiamate identiche e multiple a un metodo costoso 63 E la ripete di nuovo per ogni iterazione! Ripete l |
| 351 | Metodologie di Programmazione Lezione 11: Gli array |
| 352 | Lezione 11: Sommario • Gli array • Dichiarazione • Inizializzazione • Accesso agli elementi • Array a due dimension |
| 353 | Array • Un array rappresenta un gruppo di variabili (chiamate elementi) tutte dello stesso tipo • Gli array sono og |
| 354 | Un esempio di array • Dichiarazione: • Creazione senza valori: 4 a[0] a[1] a[2] a[3] a[4] a[5] a[6] a[7] a[8] a[9]  |
| 355 | Un esempio di array • Dichiarazione: • Creazione con valori: 5 5 -2 3 0 1 -6 75 32 122 4 a[0] a[1] a[2] a[3] a[4] a |
| 356 | Dichiarazioni valide di array 6 Un array di 10 interi. Tutti inizializzati a 0. Un array di 3 riferimenti a stringa |
| 357 | Inizializzazione di un array 7 • E’ possibile inizializzare un array con la sintassi estesa new in qualsiasi moment |
| 358 | Errori tipici con gli array! • Al contrario del linguaggio C, in Java non è possibile specificare la dimensione acc |
| 359 | Accedere agli elementi di un array • Si accede a un elemento dell’array specificando il nome dell’array seguito dal |
| 360 | Esercizio: stampa di un array • Scrivere un metodo che, dato un array di stringhe, ne stampi i valori in sequenza • |
| 361 | Esercizio: somma dei valori di un array • Scrivere un metodo che, dato un array di interi, restituisca la somma dei |
| 362 | Esercizio: media dei valori di un array • Utilizzando il metodo scritto per l’esercizio precedente, scrivere un met |
| 363 | Altri esercizi semplici con gli array • Scrivere un metodo che, dato un array di stringhe e una stringa in input, r |
| 364 | • Scrivere un metodo che riceve una stringa e stampa a video il conteggio delle vocali in essa contenute • Utilizza |
| 365 | Esercizio: array con fattoriale • Scrivere un metodo che, dato un intero n in ingresso, restituisca un array di dim |
| 366 | Esercizio: stampa di istogrammi • Progettare una classe Istogramma che rappresenta la distribuzione di dati (es. vo |
| 367 | Esercizio: mescolare e distribuire un mazzo di carte da gioco • Progettare una classe Carta che rappresenti una sin |
| 368 | Modificare le dimensioni di un array • Un array ha dimensioni prefissate che NON possono essere modificate • Tuttav |
| 369 | Esercizio: implementare un filtro • Progettare una classe Filtro costruita con un array di interi • La classe imple |
| 370 | Esercizio: reimplementare Arrays.copyOf() e Arrays.toString() • Implementare un metodo statico copyOf che, analogam |
| 371 | Esercizio: sequenza di cifre estensibile • Progettare una classe SequenzaDiCifre che espone un metodo che, data in  |
| 372 | Soluzione 1: SequenzaDiCifre 22 |
| 373 | Soluzione 2: SequenzaDiCifre 23 |
| 374 | Esercizio: implementare una lista mediante array • Che cos’è una lista? E’ una sequenza di oggetti • Implementare u |
| 375 | Metodi con un numero di parametri variabile • Si possono dichiarare metodi con un numero variabile di parametri (a  |
| 376 | Array a 2 dimensioni • Possiamo specificare un array a 2 dimensioni (o matrice) semplicemente specificando due copp |
| 377 | Inizializzazione di un array a 2 dimensioni • Inizializzazione con sintassi estesa • Ad es. una matrice 3x3: int[][ |
| 378 | Un array bidimensionale è in realtà un array di array • E’ possibile avere righe di lunghezza diversa! • Ad esempio |
| 379 | Esercizio: la tavola pitagorica • Scrivere una classe che rappresenti la tavola pitagorica NxN (dove l’intero N è u |
| 380 | Esercizio: il gioco del tris • Progettare una classe ScacchieraTris che implementi la scacchiera del gioco del tris |
| 381 | Metodologie di Programmazione Lezione 12: Static, consistenza ed enumerazioni |
| 382 | Lezione 12: Sommario • Metodi e campi statici • Enumerazioni 2 |
| 383 | Ancora sui metodi • Il miglior modo per sviluppare e mantenere un programma grande è di costruirlo da pezzi piccoli |
| 384 | Vantaggi dei metodi • I metodi permettono di modularizzare un programma separandone i compiti in unità autocontenut |
| 385 | Metodi statici • Definizione: specificando static nell’intestazione del metodo • Accesso:  Dall’interno della clas |
| 386 | Esempi di accesso a metodi statici 6 Da un metodo non statico: OK Da un riferimento a oggetto: sconsigliato Da qual |
| 387 | Perché il metodo main() è dichiarato static? • La Java Virtual Machine invoca il metodo main della classe specifica |
| 388 | Perché non accedere direttamente ai campi? • Perché implementiamo l’incapsulamento • Ma anche perché garantiamo la  |
| 389 | Esempio: l’orologio 9 Verifica se l’ora è consistente prima di modificare il campo Idem sui minuti |
| 390 | Metodi get() e set() • Tipicamente l’accesso a (alcuni) campi è garantito dai metodi getX() e setX()  X è tipicame |
| 391 | 11 Esempio: orologio con implementazione “criptica” • L’utente di questa classe non è a conoscenza dell’implementaz |
| 392 | • Ancora peggio! 12 Esempio: orologio con implementazione “criptica” |
| 393 | Campi statici • Definizione: specificando static nell’intestazione del campo … • Accesso (analogamente ai metodi st |
| 394 | Alcuni campi statici molto noti • Math.PI (3.141592…) • Math.E (2.71828…) • Dichiarati nella classe Math con modifi |
| 395 | Importazione statica di campi 15 • import static permette di importare campi statici come se fossero definiti nella |
| 396 | Enumerazioni • Spesso è utile definire dei tipi (detti enumerazioni) i cui valori possono essere scelti tra un insi |
| 397 | Esempio: Seme e valore di una carta 17 |
| 398 | Dichiarazione di una enumerazione • Come tutte le classi, la dichiarazione di una enumerazione può contenere altre  |
| 399 | Come implementeresti una classe Mese? 19 |
| 400 | E, invece, con le enumerazioni? 20 |
| 401 | I metodi statici values() e valueOf() • Per ogni enumerazione, il compilatore genera il metodo statico values() che |
| 402 | Enumerazioni e switch • Le enumerazioni possono essere utilizzate all’interno di un costrutto switch 22 |
| 403 | Esercizio: MazzoDiCarte 23 • Reimplementate le classi Carta e MazzoDiCarte utilizzando le enumerazioni invece degli |
| 404 | Esercizio: Campo Minato • Progettare la classe CampoMinato che realizzi il gioco del campo minato (http://it.wikipe |
| 405 | Esercizio: Gioco del Quindici • Progettare la classe GiocoDelQuindici che realizzi il gioco del quindici (http://it |
| 406 | Classi wrapper (“involucro”) • Permettono di convertire i valori di un tipo primitivo in un oggetto • Forniscono me |
| 407 | Confrontare oggetti interi • Confrontavamo i valori interi primitivi mediante gli operatori di confronto ==, !=, &lt;, |
| 408 | Alcuni membri statici delle classi wrapper • Integer.MIN_VALUE, Integer.MAX_VALUE • Double.MIN_VALUE, Double.MAX_VA |
| 409 | Autoboxing e auto-unboxing • L’autoboxing converte automaticamente un tipo primitivo al suo tipo wrapper associato  |
| 410 | Metodologie di Programmazione Lezione 13: Ereditarietà (parte 1) |
| 411 | Lezione 13: Sommario • Introduzione all'ereditarietà • Classi e metodi astratti • Le parole chiave this e super nei |
| 412 | Parliamo di ereditarietà • Un concetto cardine della programmazione orientata agli oggetti • Una forma di riuso del |
| 413 | Molti tipi di “forma” • Si può progettare una classe Forma che rappresenta una forma generica e poi specializzarla  |
| 414 | Le forme Triangolo e Cerchio estendono la classe Forma 5 Estende la classe Forma |
| 415 | Ereditarietà: che cosa si eredita? • Una sottoclasse estende la superclasse • La sottoclasse eredita i membri della |
| 416 | Esempio: il dottore, il medico di base e il chirurgo 7 lavoraInOspedale curaPaziente(); faVisiteADomicilio curaPazi |
| 417 | Esempio: Paperino & company PersonaggioFumetti parla(); faPasticci(); dormi(); mangia(); faPasticci(); Paperino luc |
| 418 | Classi astratte • Una classe astratta (definita mediante la parola chiave abstract) non può essere istanziata • Qui |
| 419 | Metodi astratti • Anche i metodi possono essere definiti astratti  Esclusivamente all’interno di una classe dichia |
| 420 | Un esempio: Impossible Mission • Abbiamo tanti “oggetti” (in senso lato)  Piattaforme  Computer  Oggetti in cui  |
| 421 | Modellare Impossible Mission: la classe “astratta” Entità • Abbiamo bisogno di una classe molto generale (quindi as |
| 422 | Modellare Impossible Mission: gli oggetti • Modelliamo gli oggetti immobili in astratto: • che possono contenere un |
| 423 | Parole chiave this e super • La parola chiave this usata come nome di metodo obbligatoriamente nella prima riga del |
| 424 | Costruzione incrementale dell’oggetto • Ogni classe sa come “costruire” e inizializzare lo stato dell’oggetto • E’  |
| 425 | Un esempio di dinamica delle chiamate a costruttori • Definiamo tre classi Z -&gt; Y -&gt; X: • La sequenza delle chiamat |
| 426 | Costruttori della superclasse (X) e della sottoclasse (Y) 17 Costruttori di default in X e Y Costruttore di default |
| 427 | Costruttori della superclasse (X) e della sottoclasse (Y) 18 Costruttore con un parametro per X e di default per Y  |
| 428 | Costruttori della superclasse (X) e della sottoclasse (Y) 19 Costruttori con più parametri per X e con zero paramet |
| 429 | Modellare Impossible Mission: un oggetto e il computer • Modelliamo un possibile oggetto immobile: • e il computer: |
| 430 | Modellare Impossible Mission: entità mobili • Modelliamo un generico personaggio: 21 Enumerazione delle direzioni C |
| 431 | Modellare Impossible Mission: il giocatore • Modelliamo il giocatore (ovvero la spia): 22 |
| 432 | Modellare Impossible Mission: nemico e robot • Modelliamo un generico nemico: • E i robot: 23 Metodo astratto! Nell |
| 433 | Modellare Impossible Mission: la bomba • Modelliamo la bomba: 24 Overriding del metodo Overloading del metodo Esemp |
| 434 | Differenza tra overriding e overloading • L’overriding consiste nel ridefinire (reimplementare) un metodo con la st |
| 435 | Mantenere il contratto! • Nell’overriding gli argomenti devono essere gli stessi • I tipi di ritorno devono essere  |
| 436 | Metodologie di Programmazione Lezione 14: Ereditarietà (parte 2) |
| 437 | Lezione 14: Sommario • Modificatori di visibilità • Ereditarietà vs. composizione • Esempi ed esercizi 2 |
| 438 | In dettaglio sulla visibilità (1) • Quattro possibilità per campi e metodi:  Private: visibile solo all’interno de |
| 439 | private &lt;membro&gt;; protected &lt;membro&gt;; &lt;membro&gt;; public &lt;membro&gt;; In dettaglio sulla visibilità (2) 4 private &lt;membr |
| 440 | Is-a contro has-a 5 • E’ molto importante distinguere tra relazioni di tipo è-un (is-a) e relazioni di tipo ha-un ( |
| 441 | BarraDiEnergia & BarraConPercentuale • Creare una classe BarraDiEnergia costruita con un intero k che ne determina  |
| 442 | Esercizio: ListaDiInteri e ListaOrdinataDiInteri 7 • Implementare una classe ListaDiInteri mediante un array (con i |
| 443 | Esercizio: Animali 8 • Progettare la classe Animale che rappresenti un generico animale • La classe possiede i meto |
| 444 | Esercizio: Conto bancario 9 • Progettare la classe ContoBancario che rappresenti un conto con informazioni relative |
| 445 | Esercizio: Distributore di bevande 10 • Progettare una classe Prodotto con un prezzo e tre tipi diversi di prodotto |
| 446 | Esercizio: Espressioni matematiche 11 • Progettare una serie di classi che modellino le espressioni matematiche sec |
| 447 | • Progettare il Gioco dell’Oca modellando:  Il Giocatore, che mantiene l’informazione sulla posizione nel tabellon |
| 448 | Esercizio: Tetris 13 • Progettare il gioco del Tetris modellando la classe Pezzo con le seguenti operazioni:  Left |
| 449 | Metodologie di Programmazione Lezione 15: Polimorfismo |
| 450 | Lezione 15: Sommario • Polimorfismo • Esempi e casistiche • La parola chiave super per metodi e campi • Operatore i |
| 451 | Polimorfismo • Insieme all’ereditarietà, un altro concetto cardine della programmazione orientata agli oggetti • Po |
| 452 | Binding statico vs. dinamico • Il binding statico consiste nell’associare un metodo al tipo della classe di una var |
| 453 | Chiamare metodi della superclasse • E’ sufficiente utilizzare la parola chiave super: 5 Chiamiamo il metodo della s |
| 454 | StringaHackerata e StringaHackerataConStriscia • Eseguendo il metodo main: • Si ottiene: • E se scrivo…? 6 Stesso r |
| 455 | Esempio: Modellare gli impiegati (1) • La classe Impiegato modella il nome e il codice dell’impiegato • Permette di |
| 456 | • Modelliamo ora la classe ImpiegatoStipendiato • Ha un suo stipendio mensile • Sovrascrive toString() riutilizzand |
| 457 | • Modelliamo infine la classe ImpiegatoACottimo • E’ connotato dalla paga per prodotto e dal numero di prodotti lav |
| 458 | • Testiamo le classi: • Ottenendo questo output: 10 Esempio: Modellare gli impiegati (4) |
| 459 | L’operatore instanceof • L’operatore, applicato a un oggetto e a un nome di classe, restituisce true se l’oggetto è |
| 460 | Conversione di tipo fra sottoclasse e superclasse • Posso sempre convertire senza cast esplicito un sottotipo a un  |
| 461 | Un esempio completo con instanceof e downcasting • Implementiamo un metodo equals di confronto tra un oggetto di ti |
| 462 | Che succede all’interfaccia con la conversione di tipo? • Con l’upcasting, si “restringe” temporaneamente l’interfa |
| 463 | Che succede all’interfaccia con la conversione di tipo? • Con l’upcasting, si “restringe” temporaneamente l’interfa |
| 464 | Che succede all’interfaccia con la conversione di tipo? • Con l’upcasting, si “restringe” temporaneamente l’interfa |
| 465 | Metodologie di Programmazione Lezione 16: La classe Object; la classe ArrayList |
| 466 | Lezione 16: Sommario • La classe Object • La classe ArrayList 2 |
| 467 | La superclasse universale Object • Tutte le classi in Java ereditano direttamente o indirettamente dalla classe jav |
| 468 | La superclasse Object in uno slogan • La classe Object è una sorta di “massimo comun denominatore” di tutte le clas |
| 469 | I metodi principali della classe Object http://docs.oracle.com/javase/7/docs/api/java/lang/Object.html 5 Metodo Des |
| 470 | Sovrascrivere il metodo toString • toString è uno dei metodi che ogni classe eredita direttamente o indirettamente  |
| 471 | Sovrascrivere il metodo equals • Il metodo equals viene invocato per confrontare il contenuto di due oggetti • Per  |
| 472 | Sovrascrivere il metodo clone • L’operatore di assegnazione = non effettua una copia dell’oggetto, ma solo del rife |
| 473 | Enumerazioni e Object • Una enumerazione ha tante istanze quante sono le costanti enumerative al suo interno • Non  |
| 474 | Ancora sulle enumerazioni • Non possono essere create nuove istanze • MA possono essere costruite le istanze “costa |
| 475 | Esempio: i pianeti “enumerati” 11 |
| 476 | Le liste in Java • Gli array sono strutture di base per la memorizzazione di sequenza  Tuttavia, sono di dimension |
| 477 | La classe java.util.ArrayList • Implementa un vettore o una lista ad accesso casuale • Utilizza un array per implem |
| 478 | Alcuni metodi di java.util.ArrayList • Aggiungere elementi in coda alla lista (o in posizione k): • Eliminare eleme |
| 479 | Errori comuni: lunghezza di array, liste e stringhe • Fate MOLTA attenzione alle differenze: 15 Tipo Come ottenere  |
| 480 | Metodologie di Programmazione Lezione 17: Esercizi su ereditarietà e polimorfismo |
| 481 | Lezione 17: Sommario • Esercizi su ereditarietà e polimorfismo 2 |
| 482 | Esercizio: la LibreriaComponibile 3 • Progettare una libreria componibile, costituita da una serie di scaffali • Og |
| 483 | • Progettare una classe RiproduttoreMusicale che rappresenti un generico riproduttore • La classe deve realizzare i |
| 484 | • Realizzare quindi i seguenti riproduttori  Giradischi  Mangianastri  Lettore CD  Lettore Mp3 • Realizzare ino |
| 485 | • Ciascun supporto può contenere il numero massimo di brani specificati tra parentesi nella precedente diapositiva  |
| 486 | Esercizio: Il labirinto 7 • Progettare una classe Labirinto che rappresenti un labirinto • La classe ha un unico pu |
| 487 | Labirinto: Soluzione (1) 8 |
| 488 | Labirinto: Soluzione (2) 9 |
| 489 | Labirinto: Soluzione (3) 10 |
| 490 | Labirinto: Soluzione (4) 11 |
| 491 | Labirinto: Soluzione (5) 12 |
| 492 | Esercizio: Esseri viventi (1) 13 • Progettare una classe EssereVivente dotata di età, sesso (M, F) e nome, con i se |
| 493 | • Implementare i seguenti tipi di esseri viventi:  EssereUmano: rappresenta un essere umano: si riproduce in un nu |
| 494 | EssereVivente: Soluzione (1) 15 |
| 495 | EssereVivente: Soluzione (2) 16 |
| 496 | EssereVivente: Soluzione (3) 17 |
| 497 | EssereVivente: Soluzione (4) 18 |
| 498 | EssereVivente: Soluzione (4) 19 19 |
| 499 | EssereVivente: Soluzione (5) 20 |
| 500 | Coniglio: Soluzione 21 |
| 501 | Gatto: Soluzione 22 |
| 502 | Pesce: Soluzione 23 |
| 503 | PescePagliaccio: Soluzione 24 |
| 504 | Fenice: Soluzione 25 |
| 505 | Metodologie di Programmazione Lezione 18: introduzione a interfacce ed eccezioni |
| 506 | Lezione 18: Sommario • La parola chiave final per classi e metodi • Introduzione a interfacce ed eccezioni • Eserci |
| 507 | Metodi e classi final • Ricordate? con la parola chiave abstract obblighiamo i programmatori a implementare certi m |
| 508 | Metodi final: un esempio (1) • Supponete di creare un conto corrente “sicuro” • Accessibile solo tramite la giusta  |
| 509 | Metodi final: un esempio (2) • Possiamo evitare questo problema specificando il metodo final 5 Nessuno può sovrascr |
| 510 | Classi final: alcuni esempi • Alcune classi della libreria Java standard sono immutabili:  La classe String  Tutt |
| 511 | Un “assaggino” di Interfacce (1) • Quali sono le operazioni essenziali che svolge un oggetto? • Per esprimere tali  |
| 512 | Un “assaggino” di Interfacce (2) • Una volta definita l’interfaccia le classi che intendono implementare quell’inte |
| 513 | Un “assaggino” di Eccezioni (1) • Un’eccezione è una classe le cui istanze vengono utilizzate per segnalare una con |
| 514 | • Potete definire anche le vostre eccezioni personalizzate e “lanciarle” dall’interno dei metodi di una classe con  |
| 515 | Metodologie di Programmazione Lezione 19: Le interfacce |
| 516 | Lezione 19: Sommario • Che cos'è un'interfaccia? • Dichiarazione • Implementazione • Il contratto • Differenze con  |
| 517 | Le interfacce in Java • Le interfacce sono uno strumento che Java mette a disposizione per consentire a più classi  |
| 518 | Le interfacce in Java • Esse specificano soltanto il comportamento che un certo oggetto deve presentare all’esterno |
| 519 | Le interfacce in uno slogan Le interfacce sono classi astratte al 100% 5 |
| 520 | Dichiarazione di un’interfaccia (1) • Un’interfaccia è una classe che può contenere soltanto  Costanti  Metodi as |
| 521 | Dichiarazione di un’interfaccia (2) 7 Parola chiave interface: indica la definizione di una nuova interfaccia Dichi |
| 522 | Implementare un’interfaccia (1) 8 • Per realizzare un’interfaccia è necessario che una classe la implementi, tramit |
| 523 | Implementare un’interfaccia (2) Anche la classe MemoriaUsb implementa l’interfaccia SupportoRiscrivibile, definendo |
| 524 | Implementare un’interfaccia (3) Perfino un quaderno può essere visto come un supporto che è possibile leggere e scr |
| 525 | Un esempio: l’interfaccia Iterabile (1) • Ci sono molte classi di natura diversa che rappresentano sequenze di elem |
| 526 | Un esempio: l’interfaccia Iterabile (2) • Ciascuna classe implementerà i metodi a suo modo: 12 |
| 527 | Un esempio: l’interfaccia Iterabile (3) • Infine, testiamo le due classi: 13 Assegniamo un oggetto di una classe ch |
| 528 | Implementare un’interfaccia: il contratto (1) • Implementare un’interfaccia equivale a firmare un contratto con il  |
| 529 | Implementare un’interfaccia: il contratto (2) • 3 possibilità per una classe che implementa un’interfaccia:  forni |
| 530 | Interfacce vs. classi astratte • Una domanda nasce spontanea: Se implementando un’interfaccia devo dichiarare tutti |
| 531 | Il problema del diamante • Con l’ereditarietà multipla si possono creare situazioni poco chiare di duplicazione di  |
| 532 | Ereditarietà multipla (1) • In Java non è consentito estendere più di una classe alla volta: ovvero extends può ess |
| 533 | Ereditarietà multipla (2) 19 La classe Forma implementa 3 interfacce e definisce tutti i metodi da esse dichiarati |
| 534 | Relazione tra interfacce e classi che le implementano • Nel momento in cui una classe C decide di implementare un’i |
| 535 | Interfacce notevoli 21 Interfaccia Descrizione Comparable Impone un ordinamento naturale degli oggetti tramite il m |
| 536 | Esercizio: Successioni 22 • Progettare tre classi che realizzano diversi tipi di successioni  La successione { i2  |
| 537 | Esercizio: Animali 23 • Progettare una gerarchia di classi dei seguenti animali, ciascuno con determinate caratteri |
| 538 | Passare funzioni in input mediante le interfacce • Le interfacce permettono il passaggio in input di funzioni con u |
| 539 | Metodologie di Programmazione Lezione 20: Le classi interne |
| 540 | Lezione 20: Sommario • Classi annidate • Classi interne • Classi annidate statiche • Esercizi 2 |
| 541 | Classi top-level • Le classi usate finora vengono dette top-level, cioè esse si trovano più in alto di tutte le alt |
| 542 | Classi annidate (nested class) • Java consente di scrivere classi all’interno di altre classi • Le classi presenti  |
| 543 | Classi interne (inner class) • Prima di poter creare un oggetto della classe interna è necessario istanziare la cla |
| 544 | Classi interne (inner class) • Se dalla classe interna viene usato soltanto this si fa riferimento ai campi e ai me |
| 545 | Classi interne (inner class) 7 La classe Tasto è una inner-class (quindi non statica) Tasto ha accesso al campo (pr |
| 546 | Esercizio: Liste linkate di interi con classi interne 8 • Implementare le liste linkate di interi in modo da nascon |
| 547 | Classi annidate statiche (static nested class) • Se invece la classe interna è statica allora essa non richiede l’e |
| 548 | Classi annidate statiche (static nested class) 10 Errore in fase di compilazione: la classe static Tasto non ha acc |
| 549 | Classi annidate: perché sono utili? 11 • Raggruppamento logico delle classi – Se una classe è utile solo ad un’altr |
| 550 | Esercizio: Disney vs. Marvel (1) 12 • Modellare uno scontro su campo tra personaggi Disney e personaggi Marvel • Sq |
| 551 | Esercizio: Disney vs. Marvel (2) 13 • I personaggi con una doppia vita devono esporre un’interfaccia DoppiaVita con |
| 552 | Esercizio: Disney vs. Marvel (3) 14 • Hint per versione semplificata: Senza utilizzare classi interne, ma solo inte |
| 553 | Metodologie di Programmazione Lezione 21: Le eccezioni |
| 554 | Lezione 21: Sommario • Le eccezioni • Vantaggi e svantaggi • Catturare le eccezioni • La politica catch or declare  |
| 555 | 3 |
| 556 | Le eccezioni in breve • Le eccezioni rappresentano un meccanismo utile a notificare e gestire gli errori • Un’eccez |
| 557 | Lettura di un array in C • Ricordate come si scorre un array in C? • In questo caso viene acceduta la sesta cella d |
| 558 | Lettura di un array in Java • In Java il codice è molto simile: • Ma in questo caso la JVM solleva la seguente ecce |
| 559 | Convertire da stringa a intero • Mediante il metodo statico Integer.parseInt • Ma se la stringa in input non conten |
| 560 | Dividere per zero • E se dividiamo per 0? • L’operatore / emette un’eccezione: • L’esecuzione viene interrotta e ve |
| 561 | Eccezioni notevoli 9 Eccezione Descrizione IndexOutOfBoundsException Accesso ad una posizione non valida di un arra |
| 562 | Perché non restituire un “valore d’errore”? • Perché bisognerebbe restituire un valore “speciale” per ogni tipo d’e |
| 563 | Le eccezioni: i vantaggi • In linguaggi come il C, la logica del programma e la logica di gestione degli errori son |
| 564 | Le eccezioni: gli svantaggi • L’onere di gestire i vari tipi di errore si sposta sulla JVM che si incarica di capir |
| 565 | Che cosa si può gestire con le eccezioni • Errori sincroni, che si verificano a seguito dell’esecuzione di un’istru |
| 566 | Che cosa NON si può gestire con le eccezioni • Eventi asincroni  completamenti nel trasferimento I/O  ricezione m |
| 567 | Catturiamo le eccezioni: il blocco try-catch • Il blocco try-catch consente di catturare le eccezioni 15 |
| 568 | Il blocco try • Nel blocco try si inseriscono tutte le istruzioni dalle quali vengono sollevate le eccezioni che vo |
| 569 | Il blocco catch (1) • All’interno del blocco catch è necessario indicare il tipo di eccezione da catturare e specif |
| 570 | Il blocco catch (2) • E’ infine possibile specificare molteplici blocchi catch, in risposta a differenti eccezioni  |
| 571 | Il blocco catch: l’ordine conta! • E’ molto importante considerare l’ordine con cui si scrivono i diversi blocchi c |
| 572 | Il blocco catch: l’ordine conta! 20 • NumberFormatExcetption estende IllegalArgumentException • La prima istruzione |
| 573 | Flusso in presenza o assenza di eccezioni • Se durante l’esecuzione non vengono sollevate eccezioni:  Ciascuna ist |
| 574 | La politica catch-or-declare (1) • Una volta sollevata un’eccezione, possiamo: 22 – Ignorare l’eccezione e propagar |
| 575 | La politica catch-or-declare (2) • Se il requisito catch-or-declare non viene soddisfatto il compilatore emette un  |
| 576 | Ignorare le eccezioni (1) • Se intendiamo ignorare l’eccezione siamo costretti a dichiarare esplicitamente il suo s |
| 577 | Ignorare le eccezioni (2) • Se tutti i metodi all’interno dell’albero delle chiamate dell’esecuzione corrente decid |
| 578 | Ignorare le eccezioni (3) • Il metodo più in basso nello stack di attivazione lancia un’eccezione (throw point) • T |
| 579 | I metodi printStackTrace() e getMessage() • Quando un’eccezione non viene mai catturata, l’effetto è il seguente: • |
| 580 | I metodi printStackTrace() e getMessage() • L’output generato a schermo da un’eccezione non catturata è prodotto da |
| 581 | Creare eccezioni personalizzate • E’ possibile definire delle eccezioni personalizzate • In questo modo i messaggi  |
| 582 | Come si crea un’eccezione? • Vediamo la efinizione dell’eccezione personalizzata NonToccareLaMiaRobaException: 30 T |
| 583 | La parola chiave throw • Tramite la parola chiave throw è possibile sollevare (o lanciare) una nuova eccezione 31 |
| 584 | L’importanza di creare eccezioni personalizzate (1) 32 • Consideriamo la classe Scaffale, implementata tramite arra |
| 585 | L’importanza di creare eccezioni personalizzate (2) 03/03/15Metodologie di Programmazione Roberto Navigli 33 • Che  |
| 586 | Il blocco finally (1) 34 blocco finally • E’ uno speciale blocco posto dopo tutti i blocchi try-catch • Eseguito a  |
| 587 | Il blocco finally (2) 35 • Tipicamente all’interno del blocco finally vengono eseguite operazioni di clean-up (es.  |
| 588 | La classe Throwable • La classe che implementa il concetto di eccezioni è Throwable che estende direttamente la cla |
| 589 | La gerarchia di eccezioni in Java • Come dirette sottoclassi di Throwable troviamo la classe Error e la classe Exce |
| 590 | Le classi Exception e Error • Exception:  eccezioni interne alla JVM (classe RuntimeException): legate ad errori n |
| 591 | Eccezioni checked e unchecked (1) • Eccezioni di tipo checked:  È sempre necessario attenersi al paradigma catch-  |
| 592 | Eccezioni checked e unchecked (2) • Eccezioni di tipo unchecked:  Non si è obbligati a dichiarare le eccezioni sol |
| 593 | Eccezioni checked e unchecked (3) 41 Throwable Error Exception RunTimeException ………… Uncheck ed Checked (catch-or-d |
| 594 | Rilanciare le eccezioni (rethrowing) • E’ possibile inoltre rilanciare eccezioni dall’interno di un blocco catch: 4 |
| 595 | Esercizio: Sequenza a gradini • Definiamo una sequenza "a gradini" come una successione in cui ciascun elemento dis |
| 596 | Esercizio: Floppy disk 2.5’’ (1) • Implementare un floppy disk da 2.5 pollici • Il floppy disk è un supporto magnet |
| 597 | Esercizio: Floppy disk 2.5’’ (2) • Implementare inoltre i seguenti metodi:  posizionaTestina(): posiziona la testi |
| 598 | Esercizio: Dizionario e Mappa • Scrivere un’interfaccia Dizionario dotata dei metodi:  Elemento search(Chiave k):  |
| 599 | Esercizio: Catena di volontari (1) • Nel 1825 a causa del Miramichi Fire in Canada morirono 160 persone • La squadr |
| 600 | Esercizio: Catena di volontari (2) • I volontari hanno a disposizione un unico secchio d’acqua che è possibile riem |
| 601 | Esercizio: Catena di volontari (3) • Quando l’incendio si estingue il volontario Fuoco si accorge dell’evento Fuoco |
| 602 | Esercizio: Catena di volontari (4) • Costruire una catena di volontari avente in testa la volontaria Acquafredda, i |
| 603 | Metodologie di Programmazione Lezione 22: Le collezioni (parte 1) |
| 604 | Lezione 22: Sommario • Strutture dati in Java: le collection • Gerarchia delle Collection • Iterator • ArrayList e  |
| 605 | • A memorizzare e organizzare i dati in memoria così da utilizzarli in modo efficiente A cosa serve una struttura d |
| 606 | Caratteristiche di una struttura dati 4 • E’ necessario mantenere un ordine? • Gli oggetti nella struttura possono  |
| 607 | Le Collection • Le collezioni in Java sono rese disponibili mediante il framework delle collezioni (Java Collection |
| 608 | Gerarchia delle interfacce di tipo Collection 6 Collection&lt;E&gt; Set&lt;E&gt; List&lt;E&gt; Queue&lt;E&gt; SortedSet&lt;E&gt; Iterable&lt;E&gt; Iter |
| 609 | 1. Mediante gli Iterator: 2. Mediante il costrutto “for each”: 3. Mediante indici (solo su liste): Iterazione su un |
| 610 | L’interfaccia java.util.Iterator&lt;E&gt; • E’ un’interfaccia fondamentale che permette di iterare su collezioni • Espone |
| 611 | Esercizio: il mio array iterabile • Scrivere una classe che implementa un array di interi iterabile • Utilizzare l’ |
| 612 | Esempio: Il Jukebox 10 |
| 613 | Collezioni fondamentali • Saranno molto utili nel tempo:  ArrayList  LinkedList  Estendono entrambe AbstractList |
| 614 | Le liste: ArrayList e LinkedList • Basate su List, una sottointerfaccia di Collection e di Iterable • Le classi lis |
| 615 | 13 Metodi di ArrayList |
| 616 | Alcuni metodi aggiuntivi di LinkedList 14 Metodo Descrizione void addFirst(E e) Aggiunge l’elemento in testa alla l |
| 617 | Iterare sulle liste in entrambe le direzioni • listIterator() restituisce un iteratore bidirezionale (interfaccia L |
| 618 | ListIterator 16 |
| 619 | Insiemi: HashSet e TreeSet • Basati su Set, una sottointerfaccia di Collection e di Iterable • Gli insiemi sono Col |
| 620 | • Salviamo nomi e cognomi in due insiemi: • Stampandoli, ottieniamo: HashSet: Un esempio 18 |
| 621 | TreeSet: Un esempio • Salviamo nomi e cognomi in due insiemi: • Stampandoli, ottieniamo: 19 Ordinati secondo l’ordi |
| 622 | Come funziona un HashSet? • Si fonda sul concetto di tabella hash 20 Questo numero è una funzione dell’hashCode() d |
| 623 | Metodologie di Programmazione Lezione 23: Le collezioni (parte 2) |
| 624 | Lezione 23: Sommario • Mappe  HashMap  TreeMap  LinkedHashMap • Chiavi e valori • Algoritmi su collezioni e arra |
| 625 | Mappe 3 • Una mappa mette in corrispondenza chiavi e valori • Non può contenere chiavi duplicate • java.util.Map è  |
| 626 | L’interfaccia java.util.Map 03/03/15 4 |
| 627 | Mappe 5 • Una mappa mette in corrispondenza chiavi e valori • Non può contenere chiavi duplicate • java.util.Map è  |
| 628 | HashMap: Un esempio • Registriamo le frequenze di occorrenza delle parole in un testo: 6 |
| 629 | TreeMap: Un esempio • Se vogliamo mantenere un ordinamento sulle chiavi (ovvero sulle parole) di cui calcoliamo la  |
| 630 | • Se vogliamo mantenere un ordinamento di iterazione (ovvero sulle parole) di cui calcoliamo la frequenza: LinkedHa |
| 631 | Confronto tra HashMap, TreeMap e LinkedHashMap • Dato il seguente file: a a e b c d e e b • Se iteriamo su ciascuna |
| 632 | Chiavi e valori di una mappa • E’ possibile ottenere l’insieme delle chiavi di una mappa mediante il metodo keySet  |
| 633 | Un esempio di creazione di una TreeMap • Il seguente codice crea una TreeMap e ne stampa l’insieme delle chiavi, la |
| 634 | Algoritmi sulle collezioni: la classe Collections • Fornisce metodi statici per la manipolazione delle collezioni:  |
| 635 | Algoritmi sugli array: la classe Arrays • Fornisce metodi statici per la manipolazione degli array: 13 Metodo Descr |
| 636 | Ordinamento “naturale” • Come garantire un ordinamento sui tipi utilizzati nelle strutture dati che si fondano su u |
| 637 | L’interfaccia Comparable: un esempio • Come garantire l’ordinamento di una classe NomeCognome? 15 |
| 638 | Ordinamento con l’interfaccia Comparator&lt;T&gt; • E se la classe non fornisce “di suo” l’ordinamento mediante l’interfa |
| 639 | Pila e coda • Due strutture dati fondamentali utili in un gran numero di attività • Coda (FIFO: First In, First Out |
| 640 | Coda • Esempi di coda:  Coda degli eventi relativi a mouse e tastiera  Coda di stampa • Esistono implementazioni  |
| 641 | Pila • Esempi di pila:  La pila di esecuzione (run-time stack) contenente i record di attivazione delle chiamate a |
| 642 | Esercizio: parentesi annidate • Scrivere un metodo che, data una stringa in input, verifichi se le parentesi della  |
| 643 | Esercizio: parentesi annidate • Scrivere un metodo che, data una stringa in input, verifichi se le parentesi della  |
| 644 | Esercizio: parentesi annidate • Scrivere un metodo che, data una stringa in input, verifichi se le parentesi della  |
| 645 | Esercizio: inversione degli elementi • Scrivere un metodo che, data una coda in input, ne inverta gli elementi • Sc |
| 646 | Esercizio: inversione degli elementi • Scrivere un metodo che, data una coda in input, ne inverta gli elementi • Sc |
| 647 | Esercizio: calcolatrice in notazione polacca inversa 25 • Scrivere un metodo che, data una lista in input con opera |
| 648 | Esercizio: calcolatrice in notazione polacca inversa 26 • Scrivere un metodo che, data una lista in input con opera |
| 649 | Gli alberi • Una struttura dati ricorsiva in cui ogni nodo possiede un padre tranne la radice • Gli alberi più comu |
| 650 | Rappresentare gli alberi in Java • Utilizziamo una classe interna per rappresentare il nodo di un albero binario: 2 |
| 651 | Ricerca all’interno di un albero binario • Come ricercare un’informazione all’interno di un albero binario? 29 |
| 652 | Metodologie di Programmazione Lezione 24: Input e output |
| 653 | Lezione 24: Sommario • Input e output in Java • Serializzazione e deserializzazione di oggetti 2 |
| 654 | Input & Output 3 Input da disco Output su disco Output su console Input da tastiera |
| 655 | Output su console • Usando la classe System.out (oggetto dello standard output) • E’ un campo statico, pubblico, fi |
| 656 | java.io.PrintStream 5 |
| 657 | Input da tastiera • Usando la classe java.util.Scanner costruita con la standard input stream: • System.in è un cam |
| 658 | java.io.InputStream 7 |
| 659 | La classe java.util.Scanner (1) • Usando la classe java.util.Scanner costruita con la standard input stream: 8 |
| 660 | La classe java.util.Scanner (2) • Alcuni metodi della classe: 9 |
| 661 | La classe java.util.Scanner (3) • Alcuni metodi della classe: 10 |
| 662 | I file • Un file è una collezione di dati salvata su supporto di memorizzazione di massa • Un file di dati non è pa |
| 663 | I file di testo • Un file di testo contiene linee di testo (ad esempio, in ASCII) • Ogni linea termina con un carat |
| 664 | I file binari • Un file binario può contenere qualsiasi informazione sotto forma di concatenazione di byte • Solo i |
| 665 | Sugli stream • Uno stream è un’astrazione derivata da dispositivi di input o output sequenziale • Uno stream di inp |
| 666 | Tre gerarchie di classi in Java • Per leggere caratteri (tipicamente da file di testo)  Reader/Writer • Per legger |
| 667 | Leggere un file di testo con FileReader+BufferedReader • Usando la classe java.io.FileReader combinata con Buffered |
| 668 | Leggere un file di testo con Scanner • Usando la classe java.util.Scanner: 17 Costruisce l’oggetto File Itera sulle |
| 669 | La classe File 18 |
| 670 | La classe File 19 |
| 671 | Scrivere un file di testo con FileWriter+BufferedWriter • Usando la classe java.io.FileWriter combinata con Buffere |
| 672 | Scrivere un file di testo con PrintWriter • Si può utilizzare la classe PrintWriter e i metodi corrispondenti: 21 C |
| 673 | • Si progetti una classe i cui oggetti sono costruiti a partire da un determinato file di testo f • La classe espon |
| 674 | Scrivere un file di testo formattato • E’ possibile utilizzare la classe java.util.Formatter • “An interpreter for  |
| 675 | Leggere un file di testo formattato • Essendo il testo nel file formattato usando dei separatori, lo Scanner è in g |
| 676 | Serializzare un oggetto 25 Quick Response (QR) code Universal Product Code Stream di bit… |
| 677 | Serializzare un oggetto in Java 26 Costruisce uno stream output di file Costruisce uno stream output di oggetti Scr |
| 678 | Domanda: che succede se un campo è un riferimento? 27 Riferimento a un (altro) oggetto |
| 679 | Risposta: dipende se l’oggetto in questione è serializzabile oppure no! • Nell’esempio, otteniamo: • Perché la clas |
| 680 | Tutto o niente! • Quando si serializza un oggetto, tutti gli oggetti a cui esso si riferisce (variabili d’istanza)  |
| 681 | Serial Version UID • E’ bene specificare sempre un campo static, final long chiamato serialVersionUID • Usato in fa |
| 682 | Leggere un oggetto serializzato: Deserializzazione 31 |
| 683 | Metodologie di Programmazione Lezione 25: Ricorsione |
| 684 | Lezione 25: Sommario • La ricorsione • I record di attivazione • Esempi ed esercizi • Strutture dati ricorsive 2 |
| 685 | Ricorsione vs. Iterazione 3 |
| 686 | Pensare ricorsivamente • Dato un problema, bisogna identificare:  I casi base: problemi di dimensione minima e imm |
| 687 | Esempio: Fattoriale di un numero intero • Come si calcola il fattoriale n! di un intero n? • Definizione iterativa: |
| 688 | L’idea della ricorsione (1) • Sequenza di chiamate ricorsive: 6 5! 5 * 4! 4 * 3! 3 * 2! 2 * 1! 1 * 0! 1 |
| 689 | • Valori restituiti da ciascuna chiamata: L’idea della ricorsione (2) 7 5! 5 * 4! 4 * 3! 3 * 2! 2 * 1! 1 * 0! 1 1 2 |
| 690 | Come funziona la ricorsione? (1) • Ogni volta che viene effettuata una chiamata a un metodo viene creato un nuovo a |
| 691 | Come funziona la ricorsione? (2) • Che succede quando chiamiamo fattorialeRicorsivo(5)? 9 int k = f.fatt(5) 5 * fat |
| 692 | Come funziona la ricorsione? (3) • Che succede quando chiamiamo fattorialeRicorsivo(5)? 10 int k = f.fatt(5) 5 * fa |
| 693 | Non prevedere un caso base • Che succede se chiamo fattorialeRicorsivo(-1)? • Si ha una ricorsione (potenzialmente) |
| 694 | Non prevedere un caso base • Che succede se chiamo fattorialeRicorsivo(-1)? 12 StackOverflowError, un java.lang.Err |
| 695 | Fattoriale ricorsivo *FATTO BENE* 13 Un’eccezione con un costruttore! |
| 696 | Esercizio: Riconoscere una stringa palindroma ricorsivamente • Scrivere un metodo ricorsivo che determini se una st |
| 697 | Esercizio: Concatenazione ricorsiva di stringhe • Si realizzi un metodo ricorsivo che, dato in input un array di st |
| 698 | Esercizio: Ricerca binaria ricorsiva • Scrivere un metodo ricorsivo per la ricerca binaria di un elemento all’inter |
| 699 | Strutture dati ricorsive (1) • Ad esempio, una lista “linkata” (ricordate?): 17 |
| 700 | Strutture dati ricorsive (2) • Ad esempio, un labirinto: 18 |
| 701 | Esercizio: Visualizzare il contenuto di una cartella • Si realizzi una classe Cartella, costruita con il percorso d |
| 702 | Visualizzare il contenuto di una cartella: soluzione 20 |
| 703 | Esercizio: Cercare file in una cartella • Si realizzi una classe Cartella, costruita con il percorso di una cartell |
| 704 | Esercizio: Somma ricorsiva di numeri • Supponiamo di non possedere l’operatore di somma ma solo l’incremento (++) e |
| 705 | La successione di Fibonacci • Come è definita la successione di Fibonacci?  fib(0) = 0  fib(1) = 1  fib(x) = fib |
| 706 | Schema delle invocazioni del metodo ricorsivo fib 24 fib(5) fib(4) fib(3) fib(2) fib(1) fib(0)fib(2) fib(1) fib(0)  |
| 707 | • Scrivere una classe costruita con una stringa e dotata di un metodo generaPermutazioni che restituisce l’elenco c |
| 708 | Permutazioni di una stringa: soluzione 26 |
| 709 | 27 Esercizio: Teseo, il Minotauro e il Labirinto di Creta • Si realizzi una classe Labirinto dotata di un solo ingr |
| 710 | Variante: Versione con Labirinto a matrice • Si realizzi una classe LabirintoMatrice in cui il labirinto è rapprese |
| 711 | Metodologie di Programmazione Lezione 26: L’uguaglianza in Java |
| 712 | Lezione 26: Sommario • Mutua ricorsione • Ricorsione di coda • Uguaglianza in Java:  compareTo  equals  hashCode |
| 713 | Mutua ricorsione • A volte può verificarsi il caso in cui il metodo a richiami b e b, a sua volta, richiami a • Que |
| 714 | • Scrivere una classe che, data una lista di interi, controlli ricorsivamente se ciascun numero in posizione pari s |
| 715 | • Scrivere una classe SommaSottrai che, costruita con una lista di interi, espone un metodo ricorsivo sommaSottrai  |
| 716 | Ricorsione di coda • Un tipo particolare di ricorsione in cui l’elenco delle chiamate ricorsive può essere rapprese |
| 717 | • Si progetti un’interfaccia Valutabile che espone un metodo valuta() il quale calcola il valore dell’oggetto e res |
| 718 | La Torre di Hanoi • In un tempio dell’estremo oriente alcuni monaci devono spostare una pila di dischi d’oro da un  |
| 719 | La Torre di Hanoi: suggerimenti • Tenete bene a mente che per risolvere un problema ricorsivamente è necessario: 1) |
| 720 | Uguaglianza in Java • Abbiamo già parlato della differenza tra equals e ==  L’operatore == confronta il riferiment |
| 721 | hashCode e equals • Analogamente, l’implementazione di hashCode mappa l’indirizzo in memoria dell’oggetto a un inte |
| 722 | Esempio: MyInteger • Problema: new MyInteger(5).equals(new MyInteger(5)) è false! • Si risolve sovrascrivendo equal |
| 723 | Esercizio: hashCode e equals con le collection • Implementare una classe PunteggioGiocatore i cui oggetti memorizza |
| 724 | Metodologie di Programmazione Lezione 27: I tipi generici (parte 1) |
| 725 | Lezione 27: Sommario • Introduzione ai tipi generici • Classi generiche • Generici e collezioni • Metodi generici • |
| 726 | Che cosa accomuna queste due classi? 3 Stesso codice, ma tipi dei campi diversi! Ci vorrebbe qualcosa di generico… |
| 727 | Che cos’è un tipo generico? • I tipi generici, in Java, sono un modello di programmazione che permette di definire, |
| 728 | 03/03/15Metodologie di Programmazione Roberto Navigli 5 |
| 729 | Avete già utilizzato ampiamente i generici! • In tutte le collezioni Java! • Creare istanze di classi con generici: |
| 730 | Definire una classe generica • Per definire un tipo generico della classe, si utilizza la sintassi a parentesi ango |
| 731 | • Semplicemente si istanzia la classe specificando il tipo desiderato: • …e chi più ne ha più ne metta! Utilizzare  |
| 732 | • Specifichiamo i tipi generici separati da virgola: • Per convenzione i tipi generici sono chiamati con le lettere |
| 733 | Estendere le classi generiche • Ovviamente è possibile estendere le classi generiche per creare classi più specific |
| 734 | Esercizio: Lista Linkata generica 11 • Progettare una classe generica ListaLinkata |
| 735 | Esercizio: la classe Pila 12 • Progettare una classe generica Pila implementata mediante lista di elementi (provate |
| 736 | Esercizio: la classe Pila 13 |
| 737 | Generici e collezioni (1) • Alcuni esempi prototipici: public interface List&lt;E&gt; { void add(E x); Iterator&lt;E&gt; iterat |
| 738 | • L’utilizzo principe dei tipi generici è nelle collezioni • Ad esempio, vediamo come è definita ArrayList: • Quand |
| 739 | • Per definire un metodo generico con proprio tipo generico è necessario anteporre il tipo generico tra parentesi a |
| 740 | Esercizio: Inverti lista e massimo 17 • Implementare i seguenti due metodi generici statici:  inverti, che data in |
| 741 | Trova le differenze 18 Indica che T può essere di tipo Frutto OPPURE un suo sottotipo Accetta un ArrayList&lt;Arancia&gt; |
| 742 | Per rendere “sicura” la collection a tempo di compilazione (1) • Se fosse permesso fare l’upcasting tra tipi generi |
| 743 | Per rendere “sicura” la collection a tempo di compilazione (2) • E’ possibile permettere il passaggio di sottotipi  |
| 744 | Differenze tra array e collection • L’upcasting è invece possibile *a tempo di compilazione* con gli array: • A tem |
| 745 | Metodologie di Programmazione Lezione 28: I tipi generici (parte 2) |
| 746 | Lezione 28: Sommario • Jolly come tipi generici • Cancellazione del tipo • Parola chiave super nei generici • Overl |
| 747 | Jolly come tipi generici • Nel caso in cui non sia necessario utilizzare il tipo generico T nel corpo della classe  |
| 748 | Esercizio: Successioni numeriche 4 • Scrivere una classe SuccessioniNumeriche, i cui oggetti sono inizialmente vuot |
| 749 | Esempio: metodo generico di somma (1) 5 • Implementare un metodo generico somma che calcoli la somma di tutti i num |
| 750 | Esempio: metodo generico di somma (1) 6 • Implementare un metodo generico somma che calcoli la somma di tutti i num |
| 751 | Esempio: metodo generico di somma (2) 7 • Implementare un metodo generico somma che calcoli la somma di tutti i num |
| 752 | Come funziona dietro le quinte? • Mediante la cancellazione del tipo (type erasure) • Quando il compilatore traduce |
| 753 | Cancellazione del tipo: la classe Coppia 9 |
| 754 | Cancellazione del tipo: il metodo massimo 10 |
| 755 | Esercizio: cancellazione del tipo nella classe Pila 11 • Mostrare come viene cancellato il tipo dal compilatore nel |
| 756 | Le parole chiave extends e super nei generici • Si può imporre un vincolo sul tipo generico T mediante la parola ch |
| 757 | • Implementare un metodo statico per l’ordinamento di liste utilizzando il metodo statico per l’ordinamento degli a |
| 758 | A volte “super” nei generici è necessario… 14 • Ma perché non posso scrivere semplicemente &lt;T extends Comparable&lt;T&gt; |
| 759 | Overloading dei metodi generici • Un metodo generico può essere sovraccaricato, come ogni altro metodo • Anche da u |
| 760 | Esempio di overloading dei metodi generici 16 |
| 761 | I tipi raw • I tipi generici sono stati introdotti con Java 5 • Per retrocompatibilità, è possibile istanziare una  |
| 762 | Esercizio: MultiInsieme 18 • Definire una classe generica per gestire multiinsiemi, ovvero un insieme che può conte |
| 763 | Esercizio: MultiMappa (1) 19 • Definire una classe generica per gestire multimappe. Una multimappa mantiene associa |
| 764 | Esercizio: MultiMappa (2) 20 • Un metodo contains che, presa in input una chiave e un valore, restituisce true se l |
| 765 | Metodologie di Programmazione Lezione 29: Design pattern (parte 1) |
| 766 | Lezione 29: Sommario • Che cos'è un design pattern • Strategy pattern 2 |
| 767 | This is all about opening your mindopening your mind! 3 |
| 768 | Iniziamo con un caso concreto: un Simulatore di Anatre • Hai appena sviluppato un fantastico simulatore di anatre:  |
| 769 | Ma ora vogliamo aggiungere il volo! • Il cliente decide che il simulatore deve permettere alle anatre di volare • S |
| 770 | Ma qualcosa può andare male! • Anche le anatre di plastica volano! • Nell’aggiungere il metodo vola non abbiamo pen |
| 771 | Come risolvere il problema? • Idea 1: Sovrascriviamo il metodo vola nell’AnatraDiPlastica! • Ma se aggiungiamo un a |
| 772 | E se usassimo le interfacce? • Idea 2: implementiamo un’interfaccia per ogni comportamento dell’anatra • L’ereditar |
| 773 | Codificare i comportamenti mediante interfacce • Una buona scelta: permette a ciascuna sottoclasse di implementare  |
| 774 | Abbiamo bisogno di un Design Pattern! Principio di design: identifica gli aspetti della tua applicazione che varian |
| 775 | Modellare i comportamenti di una classe • Progettiamo un’interfaccia per ogni comportamento • Per ogni possibile ti |
| 776 | Integrare i comportamenti nella classe • La classe Anatra ora delega i suoi comportamenti di volo e starnazzo, inve |
| 777 | Metodi “personalizzabili” • Grazie all’incapsulamento separato dei comportamenti, abbiamo in realtà dei metodi “per |
| 778 | Strategy Pattern: The Big Picture 14 |
| 779 | Che principio abbiamo utilizzato? Principio di design: preferisci la composizione all’ereditarietà • Invece di ered |
| 780 | Your first Design Pattern: the Strategy Pattern! 16 Il mio primo Design Pattern |
| 781 | Esercizio: Camminare 17 |
| 782 | Esercizio: Array comparabile in modo flessibile 18 • Si progetti una classe generica che modella un array di elemen |
| 783 | Cos’è un Design Pattern • E’ un modo di PENSARE il codice e la struttura a oggetti • I pattern sono il “succo” dei  |
| 784 | Metodologie di Programmazione Lezione 30: Design pattern (parte 2) |
| 785 | Lezione 30: Sommario • Observer pattern • Factory pattern 2 |
| 786 | Un secondo caso concreto: monitoraggio del tempo • Supponiamo di dover costruire una stazione di monitoraggio del t |
| 787 | Schema dell’applicazione di monitoraggio del tempo 4 stazione del tempo dispositivo con display Tempo Aggiornato vi |
| 788 | Come realizzare la classe TempoAggiornato? 5 TempoAggiornato getTemperatura(); getUmidità(); getPressione(); misura |
| 789 | Una prima implementazione di TempoAggiornato 6 ottiene le misurazioni più recenti aggiorna i tre display Stiamo cod |
| 790 | • Come possiamo rendere questo meccanismo flessibile in modo da non dover “cablare” l’elenco dei dispositivi che vo |
| 791 | Possiamo utilizzare l’Observer Pattern Come l’abbonamento a un settimanale: 1. Panini comics stampa Topolino 2. Ti  |
| 792 | Publisher + Subscriber = Observer Pattern 9 TempoAggiornato temperatura umidita pressione getTemperatura(); getUmid |
| 793 | Publisher + Subscriber = Observer Pattern 10 TempoAggiornato registraObserver() { … } rimuoviObserver() { … } notif |
| 794 | Sporchiamoci le mani: le interfacce 11 |
| 795 | Sporchiamoci le mani: le implementazioni (1) 12 |
| 796 | Sporchiamoci le mani: le implementazioni (2) 13 |
| 797 | In realtà sono già implementati in Java! • Mediante la classe java.util.Observable: • e l’interfaccia java.util.Obs |
| 798 | Che principio abbiamo utilizzato? Principio di design: progetta in modo da accoppiare gli oggetti che interagiscono |
| 799 | Esercizio: Borsa (1) 16 • Si considerino le seguenti cinque classi: |
| 800 | Esercizio: Borsa (2) 17 • Si mostrino le criticità e si ristrutturi il codice utilizzando il pattern Observer |
| 801 | Creare oggetti • Finora siamo stati abituati a creare oggetti mediante la parola chiave new Anatra anatra = new Ana |
| 802 | Ricorda: separa ciò che cambia da ciò che rimane uguale 19 Principio di design: identifica gli aspetti della tua ap |
| 803 | La classe Pizzeria 20 Ma se voglio aggiungere un’altra pizza? Devo aggiornare il codice! MALE, MOLTO MALE! |
| 804 | Dobbiamo incapsulare la creazione degli oggetti • Mediante un nuovo oggetto che chiamiamo Factory • Factory si occu |
| 805 | Il Simple Factory Pattern 22 Pizza impasta(); cuoci(); taglia(); inscatola(); Pizzeria ordinaPizza(); SimplePizzaFa |
| 806 | E se avviassimo un “franchising” della nostra Pizzeria? • Le diverse pizzerie si troveranno in posti diversi • Ognu |
| 807 | Un framework generale per la Pizzeria 24 Pizzeria ordinaPizza(); creaPizza(); PizzeriaOstia PizzeriaTrastevere Pizz |
| 808 | Il Factory Pattern 25 Creatore metodoFactory(); operazione(); Prodotto ProdottoConcretoCreatoreConcreto metodoFacto |
| 809 | Che principio abbiamo utilizzato? Principio di design: Nel costruire oggetti, lasciando alle sottoclassi il compito |
| 810 | Esercizio: Scrittori di libri (1) 27 • Si considerino le seguenti classi: |
| 811 | Esercizio: Scrittori di libri (2) 28 • Si mostrino le criticità e si ristrutturi il codice utilizzando il pattern F |
| 812 | Metodologie di Programmazione Lezione 31: Design pattern (parte 3) |
| 813 | Lezione 31: Sommario • Singleton pattern • Decorator pattern • Command/Callback pattern 2 |
| 814 | Possono esistere classi con un’unica istanza? • Certamente! Ad esempio: Paperino • Tuttavia nulla mi impedisce di c |
| 815 | Il Singleton Pattern: forzare un unico punto di accesso 4 Unica istanza della classe (campo statico!) Punto di acce |
| 816 | Paperino vs. Paperinik • Ricordate l’esercizio Disney vs. Marvel? • Bisognava fare in modo che i personaggi avesser |
| 817 | • Con il pattern Singleton! 6 Paperino vs. Paperinik Ho un’unica istanza: di Paperinik (che è anche Paperino) Paper |
| 818 | Che principio abbiamo utilizzato? Principio di design: Fai in modo che la classe modelli la realtà e non permetta c |
| 819 | Come associare diverse implementazioni a un’astrazione • Supponiamo di modellare un oggetto Automobile mediante due |
| 820 | Come associare diverse implementazioni a un’astrazione• Abbiamo due tipi concreti di automobili • Supponiamo di vol |
| 821 | Il Decorator Pattern • E’ possibile aggiungere nuove responsabilità a un oggetto senza che esso lo sappia • Il Deco |
| 822 | Il Decorator Pattern: The Big Picture 11 Componente operazione() ComponenteConcreta1 operazione() ComponenteConcret |
| 823 | Il Decorator Pattern per rappresentare graficamente le automobili 12 Componente da decorare Decoratore costruito co |
| 824 | Il Decorator Pattern per rappresentare graficamente le automobili 13 Incapsula la rappresentazione 2D dell’automobi |
| 825 | I Decorator nelle API I/O di Java 14 |
| 826 | Che principio abbiamo utilizzato? Principio di design: Le classi dovrebbero essere aperte all’estensione ma chiuse  |
| 827 | Command/Callback pattern • A volte è necessario effettuare richieste a oggetti senza sapere nulla relativamente all |
| 828 | Come fare? • Si crea un’interfaccia che espone il metodo generale: public interface Callback { public void execute( |
| 829 | Un esempio: associare delle operazioni a un menù 18 |
| 830 | Un esempio: associare delle operazioni a un menù 19 |
| 831 | Quali pattern abbiamo visto? • Behavioral pattern (relativi al comportamento):  Strategy Pattern  Per rendere fle |
| 832 | Quali pattern abbiamo visto? • Creational pattern (relativi alla creazione di oggetti):  SimpleFactory e Factory  |
| 833 | Per approfondire… 22 |
| 834 | Metodologie di Programmazione Lezione 32: Espressioni lambda |
| 835 | Lezione 32: Sommario • Metodi di default • Interfacce funzionali • Espressioni lambda 2 |
| 836 | Programmazione funzionale in Java • Java era finora un linguaggio incentrato sugli oggetti (orientato agli oggetti) |
| 837 | Che cos’è la programmazione funzionale 4 • Un paradigma di programmazione che tratta la computazione come la valuta |
| 838 | Metodi di default per le interfacce • E’ possibile aggiungere metodi di default alle interfacce • Utilizzando la pa |
| 839 | Esempio (Java 7): una classe anonima che implementa l’interfaccia Formula formula = new Formula() { @Override publi |
| 840 | Interfacce funzionali • E’ disponibile una nuova annotazione @FunctionalInterface • L’annotazione garantisce che l’ |
| 841 | Espressioni lambda 8 • In Java 8 è possibile specificare funzioni utilizzando una notazione molto compatta, le espr |
| 842 | Sintassi delle espressioni lambda • Un’espressione lambda è definita come segue: (tipo1 nome_param1, …, tipon nome_ |
| 843 | Espressioni lambda equivalenti • (int a, int b) -&gt; { return a+b; } • (a, b) -&gt; { return a+b; } • (a, b) -&gt; return a |
| 844 | • (int a, int b) -&gt; a+b • a -&gt; a*a • () -&gt; System.out.println( Hello, world! );ʺ ʺ • s -&gt; System.out.println(s); •  |
| 845 | Consideriamo nuovamente il nostro esempio public interface Formula { double calculate(int a); default double sqrt(i |
| 846 | Esempio di implementazione di Formula prima e dopo Java 8 In Java 7: Formula formula = new Formula() { @Override pu |
| 847 | Esempio: conversione da un tipo F a un tipo T @FunctionalInterface public interface Converter&lt;F, T&gt; { T convert(F f |
| 848 | Single Abstract Method (SAM) type • Le interfacce funzionali sono di tipo SAM • A ogni metodo che accetta un’interf |
| 849 | Riferimenti a metodi esistenti • E’ possibile passare riferimenti a metodi esistenti • Utilizzando la sintassi:  C |
| 850 | Ricordate lo Strategy pattern? 17 |
| 851 | Strategy pattern in Java 8! • Le varie implementazioni di un metodo possono essere fornite direttamente in input co |
| 852 | Riferirsi a metodi d’istanza con il nome della classe vs. usando un riferimento a un oggetto • Che differenza c’è t |
| 853 | Esempio di riferimento a metodi d’istanza mediante classe • Considerate Arrays.sort(T[] a, Comparator&lt;? super T&gt; c) |
| 854 | public interface StringProcessor { String process(String s); } StringProcessor f = String::toLowerCase; System.out. |
| 855 | Riferimento a costruttori esistenti • E’ possibile passare riferimenti a costruttori esistenti • Utilizzando la sin |
| 856 | Esempio (1) public class Person { private String firstName; private String lastName; public Person(String firstName |
| 857 | 24 Esempio (2) @FunctionalInterface public interface PersonFactory&lt;P extends Person&gt; { P create(String firstName, S |
| 858 | Visibilità dalle espressioni lambda • Accesso alla variabili esterne da un’espressione lambda molto simile a quello |
| 859 | Visibilità dalle espressioni lambda • Accesso alla variabili esterne da un’espressione lambda molto simile a quello |
| 860 | Visibilità dalle espressioni lambda • Accesso alla variabili esterne da un’espressione lambda molto simile a quello |
| 861 | Ordinamento inverso: da Java 7 a Java 8 In Java 7: List&lt;String&gt; names = Arrays.asList("peter", "anna", "mike", "xen |
| 862 | Ordinamento per lunghezza: da Java 7 a Java 8 29 In Java 7: List&lt;String&gt; names = Arrays.asList("peter", "anna", "mi |
| 863 | Esercizio: array con ordinamento dinamico in Java 8 • Svolgere nuovamente l’esercizio sull’array con ordinamento di |
| 864 | Lancio di un thread da Java 7 a Java 8 In Java 7: new Thread(new Runnable() { @Override public void run() { System. |
| 865 | Ascolto degli eventi da Java 7 a Java 8 JButton button = new JButton("Test Button"); // In Java 7: button.addAction |
| 866 | Metodi di default nell’interfaccia Comparator Comparator&lt;Person&gt; comparator = (p1, p2) -&gt; p1.firstName.compareTo(p2 |
| 867 | Interfacce funzionali built-in (java.util.function.*) • Predicate&lt;T&gt;: funzione a valori booleani a un solo argoment |
| 868 | • Predicate&lt;T&gt;: funzione a valori booleani a un solo argomento generico T 35 Interfacce funzionali built-in (java.u |
| 869 | • Predicate&lt;T&gt;: funzione a valori booleani a un solo argomento generico T Predicate&lt;String&gt; predicate = s -&gt; s.leng |
| 870 | • Predicate&lt;T&gt;: funzione booleana a un solo argomento generico T • Function&lt;T,R&gt;: funzione a un argomento di tipo T |
| 871 | • Predicate&lt;T&gt;: funzione booleana a un solo argomento generico T • Function&lt;T,R&gt;: funzione a un argomento di tipo T |
| 872 | • Predicate&lt;T&gt;: funzione booleana a un solo argomento generico T • Function&lt;T,R&gt;: funzione a un argomento di tipo T |
| 873 | class Person { private String firstName; private String lastName; public Person() {} public Person(String firstName |
| 874 | • Predicate&lt;T&gt;: funzione booleana a un solo argomento generico T • Function&lt;T,R&gt;: funzione a un argomento di tipo T |
| 875 | • Predicate&lt;T&gt;: funzione booleana a un solo argomento generico T • Function&lt;T,R&gt;: funzione a un argomento di tipo T |
| 876 | For each su java.util.Collection • Le collection sono ora dotate di un metodo forEach che prende in input un’interf |
| 877 | Stanco delle NullPointerException? • java.util.Optional è un contenitore di un riferimento che potrebbe essere o no |
| 878 | Un nuovo meccanismo per le sequenze di elementi: gli Stream • Una nuova interfaccia java.util.stream.Stream • Rappr |
| 879 | Metodi di Stream: filter, forEach • filter è un metodo di Stream che accetta un predicato (Predicate) per filtrare  |
| 880 | Esempio di Stream (con filter e forEach) • Filtra gli elementi di una lista per iniziale e stampa ciascun elemento  |
| 881 | Altro esempio di Stream (con filter e forEach) • Filtra gli elementi di una lista per iniziale e lunghezza della st |
| 882 | Metodi di Stream: sorted • sorted è un’operazione intermedia sugli stream che restituisce una vista ordinata dello  |
| 883 | Metodi di Stream: map • map è un’operazione intermedia sugli stream che converte ciascun elemento in un altro ogget |
| 884 | Stream.map: esempio • Si vuole scrivere un metodo che aggiunga l’IVA a ciascun prezzo: List&lt;Integer&gt; ivaEsclusa = A |
| 885 | Metodi di stream: collect • collect è un’operazione terminale che permette di raccogliere gli elementi dello stream |
| 886 | Esempio: creare una stringa che concateni stringhe in una lista, maiuscole e separate da , List&lt;String&gt; l = Arrays. |
| 887 | Esempio: creare una sottolista di valori distinti List&lt;Integer&gt; l = Arrays.asList(3, 4, 5, 3, 4, 1); List&lt;Integer&gt;  |
| 888 | Metodi di Stream: reduce • reduce è un’operazione terminale che effettua una riduzione sugli elementi dello stream  |
| 889 | Esempio: calcolo della somma dei valori iva inclusa List&lt;Integer&gt; ivaEsclusa = Arrays.asList(10, 20, 30); // In Jav |
| 890 | Metodi di Stream: count • count è un’operazione terminale che restituisce il numero long di elementi nello stream • |
| 891 | Stream paralleli • Le operazioni su stream sequenziali sono effettuate in un singolo thread • Le operazioni su stre |
| 892 | Perché creare uno stream parallelo? • Esempio: int max = 1000000; List&lt;String&gt; values = new ArrayList&lt;&gt;(max); for ( |
| 893 | Perché creare uno stream parallelo? • Con l’ordinamento sequenziale: long t0 = System.nanoTime(); long count = valu |
| 894 | Perché creare uno stream parallelo? • Con l’ordinamento parallelo: long t0 = System.nanoTime(); long count = values |
| 895 | Le mappe in Java 8 • Le mappe non supportano gli stream • Ma forniscono numerose operazioni aggiuntive in Java 8 Ma |
| 896 | Le mappe in Java 8 • Se l’elemento 3 è presente, modifica il valore associatogli utilizzando la BiFunction in input |
| 897 | Le mappe in Java 8 map.remove(3, "val3"); map.get(3); // val33 map.remove(3, "val33"); map.get(3); // null map.getO |
| 898 | Differenze tra classi anonime ed espressioni lambda • La parola chiave this:  Classi anonime: si riferisce all’ogg |
| 899 | Metodologie di Programmazione Lezione 33: La reflection |
| 900 | Lezione 33: Sommario • Reflection • Rilascio del codice • Asserzioni 2 |
| 901 | Reflection in Java • La reflection è un meccanismo usato per esaminare o modificare il comportamento a tempo di ese |
| 902 | java.lang.Class • Per ogni tipo di oggetto non primitivo, la JVM istanzia una istanza immutabile della classe java. |
| 903 | • Mediante il metodo getClass() della classe Object • La classe di una stringa: • La classe di un intero: • La clas |
| 904 | • Per i tipi per cui non esiste un’istanza di tipo (i tipi primitivi), non è possibile richiamare alcun metodo • Es |
| 905 | • E’ possibile istanziare un oggetto di tipo Class fornendo direttamente il nome esteso (ovvero inclusi i package)  |
| 906 | Scoprire i membri di una classe Metodo di Class Lista dei membri? Membri ereditati? Membri privati? getDeclaredFiel |
| 907 | Scoprire i costruttori di una classe Metodo di Class Lista dei membri? Membri privati? getDeclaredConstructor No Sì |
| 908 | Esempio di uso della Reflection: creare intelligenze artificiali!• Immaginate di realizzare una gerarchia di intell |
| 909 | Esempio di uso della Reflection: creare intelligenze artificiali!• Creiamo due classi per altrettante intelligenze  |
| 910 | Come creare un’intelligenza artificiale a tempo di esecuzione… 12 Emette un ClassCastException se il cast non è pos |
| 911 | E un’Intelligenza Artificiale Evoluta… Cos’è in grado di fare? 13 |
| 912 | Costruire un’intelligenza artificiale e richiamarne un determinato metodo • Si ottiene la specifica di un metodo (d |
| 913 | Reflection e AI: Ottenere l’elenco dei metodi e invocarne uno arbitrario 15 Ottiene l’array dei metodi della classe |
| 914 | Reflection e AI: Ottenere l’elenco dei metodi e invocarne uno arbitrario 16 Ottiene l’array dei metodi della classe |
| 915 | Reflection e AI: Output • Output del codice precedente: 17 |
| 916 | Esercizio: GestoreClasse 18 • Implementare una classe GestoreClasse i cui oggetti sono costruiti a partire dal nome |
| 917 | Esercizio: MiniInterprete 19 • Implementare una classe generica MiniInterprete i cui oggetti sono costruiti a parti |
| 918 | It’s time to let go: Rilascio del codice • Avete scritto il codice, testato il codice, rifinito il codice • E’ ora  |
| 919 | Separa il codice sorgente dai file compilati • Non mischiare MAI il codice sorgente (.java) con il codice compilato |
| 920 | Trasforma il tuo progetto in un file JAR • JAR sta per Java ARchive • E’ sostanzialmente un file compresso in forma |
| 921 | Rendere eseguibile un file JAR • E’ necessario assicurarsi che tutti i file .class siano nella directory appropriat |
| 922 | Eclipse makes it easy! 24 1 2 3 |
| 923 | Eseguire un file JAR • In molti ambienti grafici è sufficiente un (doppio) click sul file .jar • Da console è suffi |
| 924 | 26 Asserzioni • Le asserzioni “asseriscono” qualcosa, così come fareste con System.out.println • A tempo di esecuzi |
| 925 | Come utilizzare le asserzioni • Sono affermazioni che DEVONO ESSERE VERE ogni volta che vengono incontrate durante  |
| 926 | Come utilizzare le asserzioni • Sono affermazioni che DEVONO ESSERE VERE ogni volta che vengono incontrate durante  |
| 927 | Esempio: assicurarsi che si depositi una corretta quantità di denaro • Abilitando le asserzioni (es. –enableasserti |
| 928 | Roberto Navigli Metodologie di Programmazione: Gli stream |
| 929 | java.util.Optional come contenitore di riferimenti • java.util.Optional è un contenitore di un riferimento che potr |
| 930 | Creare e verificare un java.util.Optional • Un Optional senza riferimento (contenitore vuoto): Optional.empty() • U |
| 931 | Ottenere il valore di un java.util.Optional • Mediante orElse Optional&lt;String&gt; op = Optional.of("eccomi") op.orElse |
| 932 | Un nuovo meccanismo per le sequenze di elementi: gli Stream • Una nuova interfaccia java.util.stream.Stream • Rappr |
| 933 | Stream: operazioni intermedie e terminali • Le operazioni possono essere intermedie o terminali – Intermedie: resti |
| 934 | Metodi principali dell'interfaccia java.util.stream.Stream&lt;T&gt; 22/05/2020Metodologie di Programmazione Roberto Navig |
| 935 | Stream: operazioni intermedie e terminali (2) • Una volta che uno stream è stato consumato (operazione terminale),  |
| 936 | Stream, IntStream, DoubleStream, LongStream • Poiché Stream opera su oggetti, esistono analoghe versioni ottimizzat |
| 937 | Come ottenere uno stream? • Direttamente dai dati: con il metodo statico generico Stream.of(elenco di dati di un ce |
| 938 | Stream vs. collection • Lo stream permette di utilizzare uno stile dichiarativo – Iterazione interna sui dati • La  |
| 939 | Metodi di java.util.stream.Stream: min e max • I metodi min e max restituiscono rispettivamente il minimo e il mass |
| 940 | Metodi di java.util.stream.Stream: filter (intermedio), forEach (terminale) • filter è un metodo di Stream che acce |
| 941 | Esempi di Stream (con filter e forEach) • Filtra gli elementi di una lista per iniziale e stampa ciascun elemento r |
| 942 | Altro esempio di Stream (con filter e forEach) • Filtra gli elementi di una lista per iniziale e lunghezza della st |
| 943 | Metodi di java.util.stream.Stream: count (terminale) • count è un’operazione terminale che restituisce il numero lo |
| 944 | Metodi di java.util.stream.Stream: sorted (intermedia) • sorted è un’operazione intermedia sugli stream che restitu |
| 945 | Metodi di java.util.stream.Stream: map (intermedia) • map è un’operazione intermedia sugli stream che restituisce u |
| 946 | java.util.stream.Stream.map: esempio • Si vuole scrivere un metodo che aggiunga l’IVA a ciascun prezzo: List&lt;Intege |
| 947 | Metodi di java.util.stream.Stream: collect (terminale) • collect è un’operazione terminale che permette di raccogli |
| 948 | Esempio: creare una stringa che concatena stringhe in un elenco, rese maiuscole e separate da virgola List&lt;String&gt;  |
| 949 | Esempio: trasformare una lista di stringhe in una lista delle lunghezze delle stesse List&lt;String&gt; words = Arrays.as |
| 950 | java.util.stream.Collectors • "Ricette" per ridurre gli elementi di uno stream e raccoglierli in qualche modo • Per |
| 951 | • counting() – restituisce il numero di elementi nello stream (risultato di tipo long) List&lt;Integer&gt; l = Arrays.asL |
| 952 | • joining(), joining(separatore), joining(separatore, prefisso, suffisso) – concatena gli elementi stringa dello st |
| 953 | Collectors.toMap: riduzione a una mappa • toMap prende in input fino a 4 argomenti: – la funzione per mappare l'ogg |
| 954 | java.util.stream.Collectors: raggruppamento di elementi • groupingBy(lambda che mappa gli elementi di tipo T in buc |
| 955 | Collectors.mapping In raccolte multilivello, per esempio usando groupingBy, è utile mappare il valore del raggruppa |
| 956 | Creare il proprio Collector • Con il metodo statico Collector.of che prende in input 4 argomenti: un supplier per c |
| 957 | java.util.stream.Collectors: partizionamento di elementi • partitioniningBy(predicato): raggruppa in una Map&lt;Boolea |
| 958 | Esempio di stream su una classe Transaction 22/05/2020Metodologie di Programmazione Roberto Navigli 31 |
| 959 | • Restituisce un nuovo stream senza ripetizione di elementi (gli elementi sono tutti distinti tra loro): List&lt;Integ |
| 960 | Metodi di java.util.stream.Stream: reduce (terminale) • reduce è un’operazione terminale che effettua una riduzione |
| 961 | Esecuzione della somma con reduce 22/05/2020Metodologie di Programmazione Roberto Navigli 34 reduce(0, (a,b)-&gt;a+b)  |
| 962 | • Esiste anche una versione di reduce con un solo parametro (senza elemento identità), che restituisce un Optional&lt; |
| 963 | Metodi di java.util.stream.Stream: reduce (terminale) • Ad esempio, riduciamo uno stream di String a una stringa co |
| 964 | Metodi di java.util.stream.Stream: reduce (terminale) • Ad esempio, calcoliamo il prodotto tra interi in una lista: |
| 965 | Esempio: calcolo della somma dei valori iva inclusa List&lt;Integer&gt; ivaEsclusa = Arrays.asList(10, 20, 30); // In Jav |
| 966 | Esercizio • Calcolare la somma del doppio dei valori pari di una lista • Soluzione con filter, map e reduce: • Solu |
| 967 | Metodi di java.util.stream.Stream: limit (intermedia) • Limita lo stream a k elementi (k long passato in input) • E |
| 968 | Metodi di java.util.stream.Stream: skip (intermedia) • Salta k elementi (k long passato in input) • Esempio: List&lt;S |
| 969 | Metodi di java.util.stream.Stream: takeWhile/dropWhile (intermedie) • takeWhile prende elementi finché si verifica  |
| 970 | Metodi di java.util.stream.Stream: anyMatch/allMatch/noneMatch (terminali) • Gli stream espongono diverse operazion |
| 971 | Metodi di java.util.stream.Stream: findFirst e findAny (terminali) • Gli stream espongono due operazioni terminali  |
| 972 | Esercizio: restituisci il doppio del primo valore in una lista di interi che sia pari e &gt; 41 • Java 7: • Qual è il  |
| 973 | Metodi di stream: mapToInt e IntStream.summaryStatistics • E’ possibile convertire uno Stream in un IntStream • Int |
| 974 | Metodi di stream: flatMap • flatMap permette di "unire" gli stream in un unico stream // restituisce uno Stream&lt;Str |
| 975 | Ancora un esempio con flatMapToInt • Supponiamo di avere una lista di stringhe • l.stream().map(String::chars) mapp |
| 976 | Esempio: stampare i token (distinti) da file Files.lines(Paths.get("stuff.txt")) .map(line -&gt; line.split("\\s+")) / |
| 977 | Esempio di stream di lettere senza ripetizioni 22/05/2020Metodologie di Programmazione Roberto Navigli 50 |
| 978 | java.util.stream.IntStream, DoubleStream e LongStream • Si ottengono da uno Stream con i metodi mapToInt, mapToLong |
| 979 | Un esempio con uno IntStream ottenuto da stream di array di interi Arrays.stream(new int[] {1, 2, 3}) // restituisc |
| 980 | Passaggio da Stream a IntStream, LongStream, DoubleStream e viceversa • Mediante i metodi Stream.mapToInt\|Double\|Lo |
| 981 | Ottenere uno stream infinito • L'interfaccia Stream espone un metodo iterate che, partendo dal primo argomento, res |
| 982 | Implementare l’iterazione mediante stream • Da Java 9, l'interfaccia Stream espone un secondo metodo iterate che, p |
| 983 | L'ordine delle operazioni conta (1) Stream.of("d2", "a2", "b1", "b3", "c") .map(s -&gt; { System.out.println("map: " + |
| 984 | L'ordine delle operazioni conta (2) Stream.of("d2", "a2", "b1", "b3", "c") .filter(s -&gt; { System.out.println("filte |
| 985 | L'ordine delle operazioni conta (3): sorted è stateful! • Aggiungiamo un ordinamento dei valori nello stream: Strea |
| 986 | L'ordine delle operazioni conta (4): sorted è stateful! • Modifichiamo l'ordine delle operazioni e ottimizziamo: St |
| 987 | L'ordine di esecuzione delle operazioni è ottimizzato Stream.of("domus", "aurea", "bologna", "burro", "charro") .ma |
| 988 | List&lt;Integer&gt; numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8); List&lt;Integer&gt; twoEvenSquares = numbers.stream() .fil |
| 989 | Fare copie di stream • Abbiamo detto che gli stream non sono riutilizzabili • Tuttavia è possibile creare un builde |
| 990 | Stream paralleli • Le operazioni su stream sequenziali sono effettuate in un singolo thread • Le operazioni su stre |
| 991 | Perché creare uno stream parallelo? Esempio: int max = 1000000; List&lt;String&gt; values = new ArrayList&lt;&gt;(max); for (in |
| 992 | Perché creare uno stream parallelo? Con l’ordinamento sequenziale: long t0 = System.nanoTime(); long count = values |
| 993 | Perché creare uno stream parallelo? Con l’ordinamento parallelo: long t0 = System.nanoTime(); long count = values.p |
| 994 | • Quando le operazioni sono bloccanti: List&lt;String&gt; ls = IntStream.range(0, 100000).mapToObj(Integer::toString).col |
| 995 | Quando usare uno stream parallelo? • Quando il problema è parallelizzabile • Quando posso permettermi di usare più  |
| 996 | Le mappe in Java 8 e 9 • Le mappe non supportano gli stream • Ma forniscono numerose operazioni aggiuntive in Java  |
| 997 | Le mappe in Java 8 • Se l’elemento 3 è presente, modifica il valore associatogli utilizzando la BiFunction in input |
| 998 | Le mappe in Java 8 map.remove(3, "val3"); map.get(3); // val33 map.remove(3, "val33"); // removes the pair map.get( |
| 999 | Nuova API per data e ora • Package java.time • ZoneId: rappresenta un fuso orario • LocalTime: rappresenta un’ora l |
| 1000 | Esempio: gestire la data • LocalDate today = LocalDate.now(); • Alcuni metodi: 22/05/2020Metodologie di Programmazi |
| 1001 | Esercizio • Sia data la seguente classe: 22/05/2020Metodologie di Programmazione Roberto Navigli 74 |
| 1002 | Utilizzare gli stream per ottenere i seguenti dati (svolgere ciascun punto sia con riferimenti a metodi che lambda) |
