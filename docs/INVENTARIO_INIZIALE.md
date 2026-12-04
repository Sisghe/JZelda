# Inventario prima del refactoring

Rilevazione del 30 novembre 2026 sul working tree, non sul vecchio HEAD Git.
Backup completo, comprese modifiche locali e `.git`: `../JZelda-backup-20261130-100208.zip` (95.550.627 byte).
Non sono stati ripristinati file che risultavano già cancellati dall'utente.

## Stato misurato

88 file Java, 16 package (incluso il package predefinito), 88 classi/enum,
8 interfacce, 699 metodi esplicitamente dichiarati, 65 costruttori, 8.690 righe fisiche.
L'inventario integrale di attributi, firme, corpi, chiamate e dipendenze è in
[analisi/inventario-iniziale.json](analisi/inventario-iniziale.json).
Compilazione `javac --release 11 -encoding UTF-8 -Xlint:all` riuscita: sette warning
(escape di this, serializzazione di pannelli e un cast ridondante), nessun errore.
Nessuna libreria applicativa esterna. Nessuna cartella `test/` presente inizialmente,
nonostante il report precedente descrivesse nove test.

## Contratti da preservare

| Funzionalità | Evidenza iniziale | Verifica ripetibile |
|---|---|---|
| Avvio | `JZelda.main` -> EDT -> `GameLauncher` | `StartupSmokeTest`: finestra mostrata e chiusa |
| Menu | Nuova partita, Continua, Classifica, Esci | `menusAndObserver`, rendering MENU |
| Profili | Nickname, tre avatar, partite, vittorie, sconfitte, record | Menu, round-trip su file temporanei |
| Dungeon | Nove stanze: otto ordinarie e shop; griglia 3x4 | `dungeon`: parser e validatore reali |
| Stanze e porte | 18 uscite, nove collegamenti; quattro porte condivise bloccate | Topologia e sincronizzazione dei due lati |
| Nemici | Cinque Reaper e tre Maghi | Tipi e conteggi reali delle mappe |
| Movimento | Quattro direzioni, collisioni rettangolari; niente diagonali | Movimento e limiti stanza |
| Attacchi | Disarmato/spada, cooldown, danni, parata frontale | `itemsAndShop`, `combatAndContinue`; ampliare verifica manuale |
| AI | Inseguimento/pattuglia Reaper; distanza, tiro, teletrasporto Mago | Codice strategie; prova manuale prolungata da eseguire |
| Pickup | 16 rupie; 10 item (due cure, quattro chiavi, scudo, vita, velocità, spada) | Lettura mappe ed effetti dei sei tipi |
| Shop | Tre offerte distinte casuali, prezzi 1-3, acquisto camminando sull'item | Saldo insufficiente, acquisto e riacquisto |
| Progressione | Porte, visite e nemici persistono fra stanze; vittoria su tutti i nemici | `dungeon`, `victoryAndLeaderboard` |
| Vite | Tre iniziali; continua con vite residue, game over definitivo | Tre morti e risultato unico |
| Pausa | Riprendi, salvataggio manuale, classifica, menu | Cronometro fermo e ripresa |
| Salvataggi | Una partita per profilo, massimo dieci; formato properties UTF-8 | Snapshot, round-trip, file corrotto, cancellazione |
| Classifica | Avatar del risultato, filtri e ordinamento Stream | Persistenza e primo risultato |
| Grafica | Swing, pixel art, HUD, minimappa, porte e overlay | Nove schermate renderizzate in PNG a 640x544 |
| Audio | Otto WAV, Java Sound, volume e limite ripetizioni | Decodifica campioni; ascolto manuale da completare |
| Effetti | Palle di fuoco, incendio 6 s, testo temporaneo, animazioni | Impatto, accensione unica, durata fiamme |
| Input | WASD/frecce, Spazio, E, Invio, Esc/P, M, N | Routing controller e comandi; tastiera manuale da completare |
| Observer | Vista notificata a tick, comando e transizione | Registrazione senza duplicati e rimozione |

Prima delle modifiche applicative: **218 controlli superati**, più avvio reale della finestra.
Le acquisizioni di riferimento sono in `build/captures/baseline/`.
I test usano repository temporanei e non sovrascrivono profili e partite dell'utente.
Il rendering automatico non equivale a una partita completa né a un ascolto audio.

## Requisiti non verificabili con il materiale disponibile

`JAVA Uni.pdf` e la consegna ufficiale non sono presenti. Sono disponibili 34 PDF di lezioni,
letti integralmente tramite estrazione delle 1.002 pagine. I riferimenti didattici saranno
alle pagine fisiche di questi file, evitando di attribuirli a un PDF aggregato sconosciuto.
L'interpretazione otto stanze = otto livelli è riportata nel precedente report come
chiarimento del docente, ma qui non è verificabile su una consegna originale.
Non è presente una campagna di otto dungeon separati: è una caratteristica precedente,
non una funzionalità eliminata dal refactoring.

Aggiornamento durante il lavoro: l'utente ha successivamente fornito il percorso del
PDF principale `JAVA Uni.pdf`. È stato letto integralmente e i documenti finali citano
le sue pagine fisiche. La fonte e il suo hash sono in `analisi/fonte-corso.json`.
La suite estesa è stata rieseguita anche sul bytecode iniziale: 228 controlli superati.
I due salvataggi già presenti risultano incompatibili con le mappe anche prima delle modifiche.

## Decisioni preventive

- Conservare State, Command, Strategy, Observer, Simple Factory, Singleton e Repository.
- Non dichiarare Factory Method o Abstract Factory: le factory concrete selezionano tipi.
- `GameFacade` espone soltanto servizi: rinominarla come contenitore di servizi senza
  rivendicare una Facade comportamentale che il codice non implementa.
- Accorpare il package generico `patterns` nel Model; eliminare l'interfaccia Observable
  che duplica i tre metodi della sola classe astratta, mantenendo Observer riconoscibile.
- Portare gli sfondi da `Level` alla View: il modello conserva dati e identificativi,
  non immagini; mantenere la geometria AWT per le collisioni, che non è una GUI.
- Conservare il pannello Graphics2D: JLabel/JLayeredPane richiederebbero molti componenti
  e sincronizzazione aggiuntiva per zoom, rotazioni, minimappa e sovrapposizioni.
- Ridurre duplicazioni locali e metodi vuoti senza cambiare mappe, asset, regole o estetica.
