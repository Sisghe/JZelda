# JZelda — Documento storico precedente alla revisione del 30 novembre 2026

Questo testo è conservato come materiale preesistente. Alcuni conteggi, nomi di classi
e verifiche descritti sotto non corrispondono più al repository. Per lo stato attuale
consultare [REPORT_REFACTORING.md](REPORT_REFACTORING.md), [GUIDA_STUDIO_JZELDA.md](GUIDA_STUDIO_JZELDA.md)
e [MAPPATURA_CODICE_CORSO.md](MAPPATURA_CODICE_CORSO.md).

Riferimento: codice, configurazioni e risorse del workspace al 15 ottobre 2026.

Questo documento descrive il funzionamento attuale del progetto. È il riferimento unico per regole di gioco, architettura, persistenza, risorse, studio del codice e verifiche. Le informazioni numeriche derivano dai sorgenti e dalle mappe, non dalle immagini delle stanze.

## 1. Obiettivo e requisiti

JZelda è un gioco action 2D in Java Swing. Il giocatore esplora un dungeon, raccoglie oggetti e monete, apre porte e combatte due tipi di nemico. La vittoria richiede la sconfitta di tutti i nemici del dungeon.

Il chiarimento del docente interpreta il requisito degli otto livelli come otto stanze giocabili ordinarie, alle quali si aggiunge una stanza negozio. Il progetto contiene quindi nove stanze appartenenti al solo dungeon level1. Non esiste una progressione verso level2 o level3.

| Requisito | Realizzazione |
|---|---|
| Profilo utente | Nickname, avatar, partite concluse, vittorie, sconfitte e miglior punteggio. |
| Otto stanze e un negozio aggiuntivo | Otto stanze ordinarie e shop fisico in level1_r1_c0. |
| Due nemici differenti | Reaper ravvicinato e Mago a distanza, con grafica e strategie distinte. |
| Punteggio, vite e valuta | Punti per combattimento, raccolte, acquisti e vittoria; tre vite iniziali; monete/rupie. |
| Almeno tre item | Sei tipi: cura, chiave, scudo, frammento vitale, velocità e spada. |
| Game Over, continua e classifica | Ripresa dopo morte con vite residue, caricamento manuale e risultati persistenti con avatar. |
| MVC e Observer | Modello separato da Swing, controller per input e timer, vista osservatrice. |
| Altri pattern | State, Command, Strategy, Simple Factory, Singleton, Repository e Facade. |
| GUI | Java Swing e Java2D. |
| Stream | Filtri, ricerche, ordinamenti e aggregazioni su dati reali del gioco. |
| Audio, animazioni ed effetti | WAV con Java Sound, sprite animati, teletrasporto, fiamme, porte e messaggi temporanei. |

La documentazione tecnica non sostituisce gli elaborati formali richiesti: diagramma delle classi in PDF, progetto Eclipse in ZIP con cartella Javadoc HTML e relazione individuale in PDF. La relazione deve includere matricola, corso, nome/cognome, composizione del gruppo, decisioni relative ai requisiti, pattern, Stream e note progettuali. Questi elaborati non sono generati da questo documento.

## 2. Avvio, menu e comandi

### 2.1 Avvio dell'applicazione

[JZelda.java](../src/JZelda.java) contiene il main nel package predefinito. Tramite SwingUtilities.invokeLater avvia GameLauncher sull'Event Dispatch Thread, il thread che gestisce eventi e disegno Swing.

GameLauncher costruisce servizi, repository, ProfileManager, Leaderboard, GameFacade, GameModel, GameView e GameController; registra la vista come osservatore del modello, collega la tastiera e avvia il Timer Swing.

La directory di lavoro deve essere la root del progetto: i percorsi delle risorse sono relativi a resources/. Il gioco carica e valida il dungeon durante la costruzione del modello, prima della partita.

### 2.2 Menu iniziale e nuova partita

Il menu iniziale contiene, nell'ordine:

1. Nuova partita.
2. Continua.
3. Classifica.
4. Esci.

Nuova partita apre la selezione del profilo. N permette di creare un nickname; il nome predefinito è Link. I nickname vengono ripuliti dagli spazi esterni, limitati a 16 caratteri e confrontati senza distinzione fra maiuscole e minuscole. Se un nickname esiste, viene selezionato il profilo corrispondente.

Dopo la selezione del profilo viene scelto l'avatar: Link, Mercante oppure Mago. La conferma avvia direttamente la nuova partita. L'avatar è una scelta estetica: non modifica statistiche, capacità, equipaggiamento o sprite del personaggio controllato.

Ogni nuova partita ripristina statistiche iniziali, porte, visite, nemici, raccolte, cronometro e offerte del negozio. Il salvataggio su disco dello stesso profilo viene sostituito soltanto quando viene richiesto un salvataggio manuale; iniziare una nuova partita non lo sovrascrive automaticamente.

### 2.3 Continua e pausa: tre operazioni distinte

| Operazione | Effetto |
|---|---|
| Continua nel menu iniziale | Apre l'elenco dei salvataggi leggibili dei profili, poi carica la partita scelta. |
| Riprendi nella pausa, oppure Esc/P | Chiude la pausa e riprende la sessione in memoria senza leggere o scrivere un salvataggio. |
| Invio dopo una morte con vite residue | Ripristina salute e posizione nella stanza corrente, conservando i progressi della sessione. |

L'elenco Continua è l'unica schermata che elenca le partite salvate. Ogni riga mostra avatar incorniciato, nickname, stanza e punteggio. Sono visibili quattro righe per volta; l'elenco scorre con la selezione. Se non ci sono salvataggi leggibili, l'elenco è vuoto e Invio non avvia una partita. Esc torna al menu, dal quale è disponibile Nuova partita.

Caricare una partita non apre la selezione avatar. L'avatar del salvataggio rimane quello della partita, anche se lo stesso profilo viene usato per iniziare un'altra partita con un avatar diverso.

La pausa contiene Riprendi, Salva partita, Classifica e Torna al menu. Dalla schermata Classifica, Invio/Esc torna al menu iniziale, anche quando la classifica viene aperta dalla pausa.

### 2.4 Tastiera

| Tasto | Azione |
|---|---|
| Frecce o WASD | Movimento nelle quattro direzioni in PLAYING. Non è previsto movimento diagonale. |
| Freccia su/giù o W/S | Selezione delle voci nei menu. |
| Spazio | Attacco disarmato oppure con spada. |
| E | Interazione con una porta bloccata davanti al giocatore. Non compra gli item. |
| Invio | Conferma menu, avatar, salvataggio scelto, apertura porta o ripresa dopo morte. |
| Esc | Pausa durante il gioco; ritorno/annullamento secondo la schermata. |
| P | Pausa/ripresa. |
| M | Alterna minimappa compatta e completa durante PLAYING. |
| N | Creazione del nickname, soltanto nella selezione profilo. |
| C | Nessuna azione. |

Gli acquisti avvengono passando sull'oggetto. Non sono assegnati comandi numerici per il negozio.

## 3. Geometria, dungeon e contenuto delle mappe

### 3.1 Dimensioni logiche

Le costanti si trovano in [GameConfig.java](../src/jzelda/model/GameConfig.java).

| Grandezza | Valore |
|---|---:|
| Casella | 32 × 32 pixel logici |
| Mappa di una stanza | 16 colonne × 11 righe |
| Stanza | 512 × 352 pixel logici |
| Area di gioco sotto l'HUD | 640 × 448 |
| HUD | 96 pixel di altezza |
| Pannello completo | 640 × 544 |
| Margine stanza nell'area di gioco | x = 64, y = 48 |
| Bordo superiore stanza nel pannello | y = 144, inclusa l'altezza dell'HUD |
| Timer Swing | Intervallo richiesto di 16 ms |

Le coordinate del mondo escludono l'HUD; GamePanel aggiunge 96 alla coordinata y per il disegno. Le conversioni tile/mondo passano da GameConfig. Non bisogna confondere dimensione del PNG, dimensione disegnata e rettangolo di collisione.

Quando la finestra cambia dimensione, GamePanel applica un solo fattore di scala a entrambi gli assi e centra il pannello logico. Le eventuali bande esterne hanno il colore di sfondo; le coordinate del modello non cambiano.

### 3.2 Matrice del dungeon

La configurazione è [dungeon.properties](../resources/maps/level1/dungeon.properties). Le coordinate sono indicizzate da zero.

| Riga | C0 | C1 | C2 | C3 |
|---|---|---|---|---|
| R0 | Assente | Assente | level1_r0_c2 | level1_r0_c3 |
| R1 | level1_r1_c0 — negozio | level1_r1_c1 | level1_r1_c2 | level1_r1_c3 |
| R2 | Assente | level1_r2_c1 | level1_r2_c2 — iniziale | level1_r2_c3 |

La stanza iniziale è determinata da grid.startRow = 2 e grid.startCol = 2, non da un identificativo fissato nella vista. In ogni mappa P indica la posizione iniziale interna; se ci sono più P il parser conserva l'ultimo incontrato durante la scansione riga/colonna.

La griglia descrive la collocazione, non garantisce un collegamento. I passaggi sono definiti dalle exit ROOM delle properties. Per esempio level1_r0_c2 e level1_r1_c2 sono vicine nella matrice ma non hanno una porta fra loro.

### 3.3 Collegamenti reali

Ogni coppia della tabella è bidirezionale.

| Stanze collegate | Accesso |
|---|---|
| level1_r0_c2 ↔ level1_r0_c3 | Porta bloccata, richiede apertura con chiave. |
| level1_r0_c3 ↔ level1_r1_c3 | Aperto. |
| level1_r1_c0 ↔ level1_r1_c1 | Porta bloccata, richiede apertura con chiave. |
| level1_r1_c1 ↔ level1_r1_c2 | Aperto. |
| level1_r1_c1 ↔ level1_r2_c1 | Porta bloccata, richiede apertura con chiave. |
| level1_r1_c2 ↔ level1_r1_c3 | Aperto. |
| level1_r1_c2 ↔ level1_r2_c2 | Porta bloccata, richiede apertura con chiave. |
| level1_r2_c1 ↔ level1_r2_c2 | Aperto. |
| level1_r2_c2 ↔ level1_r2_c3 | Aperto. |

Sono presenti nove collegamenti logici, quattro dei quali bloccati inizialmente. Le properties correnti non richiedono di sconfiggere i nemici prima di attraversare le porte.

### 3.4 Contenuto effettivo delle stanze

| Stanza | Reaper | Maghi | Monete | Altri contenuti |
|---|---:|---:|---:|---|
| level1_r0_c2 | 0 | 1 | 3 | Porta verso R0C3. |
| level1_r0_c3 | 0 | 0 | 2 | Collegamenti a R0C2 e R1C3. |
| level1_r1_c0 | 0 | 0 | 2 | NPC, due fuochi permanenti e tre offerte. |
| level1_r1_c1 | 0 | 0 | 3 | Collegamenti verso negozio, R1C2 e R2C1. |
| level1_r1_c2 | 0 | 1 | 3 | Collegamenti verso R1C1, R1C3 e R2C2. |
| level1_r1_c3 | 0 | 0 | 3 | Percorso con ostacoli, collegamenti a R0C3 e R1C2. |
| level1_r2_c1 | 0 | 0 | 3 | Collegamenti verso R1C1 e R2C2. |
| level1_r2_c2 | 1 | 1 | 2 | Cura, scudo, frammento vitale, stivali, spada e cinque chiavi. |
| level1_r2_c3 | 0 | 0 | 3 | Collegamento verso R2C2. |
| Totale | 1 | 3 | 24 | Dieci pickup di tipo Item, oltre alle monete e alle offerte. |

Nemici, monete e pickup sono collocati nei file .map: la loro posizione non viene estratta casualmente all'avvio. La casualità riguarda invece offerte/prezzi dello shop e decisioni del Mago.

### 3.5 Linguaggio delle mappe e properties

| Simbolo | Significato |
|---|---|
| # | Muro, blocca il movimento. |
| . | Pavimento. |
| X | Porta/uscita aperta. |
| D | Porta inizialmente bloccata. |
| P | Posizione iniziale del giocatore. |
| A | ReaperEnemy, rappresentato dal Reaper. |
| M | MageEnemy. |
| R | Moneta, valore 1. |
| H / K / S / L / B / T | Cura / chiave / scudo / frammento vitale / velocità / spada. |
| N | NPC del negozio, casella bloccante. |
| F | Fuoco permanente scenico, casella bloccante. |
| C | Slot del prezzo dello shop; l'offerta si trova una casella sopra. |

Il parser tratta i caratteri non riconosciuti come pavimento: un simbolo errato non è necessariamente segnalato come errore.

Le proprietà hanno forma exit.<riga>.<colonna>.<campo>. I campi sono id, direction, type, target, targetExit, requiresKey, requiresEnemies, doorStateId e visualId. L'unico tipo attivo è ROOM. Senza target esplicito, LevelManager risolve la stanza adiacente nella direzione indicata; senza targetExit esplicito cerca l'uscita di direzione opposta.

I marker contigui X/D costituiscono una sola porta logica; la configurazione può essere associata a uno dei marker del gruppo. Il rettangolo della porta comprende l'unione delle caselle del gruppo.

DungeonValidator controlla griglia 3 × 4, nove stanze, tre celle assenti, start valido, mappe 16 × 11, configurazione delle porte, destinazioni e reciprocità. Una configurazione strutturale mancante o incoerente interrompe il caricamento con un'eccezione contestuale.

## 4. Giocatore: statistiche e combattimento

### 4.1 Valori iniziali

Fonti: [Player.java](../src/jzelda/entities/Player.java), GameConfig e GameModel.startNewGame.

| Statistica | Valore iniziale |
|---|---|
| Salute attuale / massima | 6 / 6 punti |
| Vite | 3 |
| Monete/rupie | 0 |
| Punteggio | 0 |
| Tempo di partita | 0 ms |
| Direzione | DOWN |
| Inventario | Vuoto |
| Spada | Non equipaggiata |
| Parate dello scudo | 0 |
| Potenziamento velocità | Non attivo |
| Invulnerabilità | Non attiva |
| Velocità | 4 pixel logici per aggiornamento di movimento |
| Danno disarmato | 1 punto |
| Portata disarmata | 18 pixel oltre la hitbox, nella direzione del personaggio |
| Attesa nominale fra attacchi | 280 ms |
| Dimensioni dell'entità | 24 × 24 |
| Hitbox di movimento | 16 × 4, con margini sinistro/destro di 4 e superiore di 20 |

Le velocità di movimento sono incrementi per aggiornamento, non pixel al secondo: il delta temporale governa timer e animazioni, ma non moltiplica gli spostamenti. Il risultato dipende quindi dalla frequenza effettiva del loop.

### 4.2 Attacco

Spazio richiede GameModel.attack. Il colpo viene accettato solo in una sessione attiva con giocatore vivo, cooldown esaurito e animazione precedente terminata.

L'attacco interseca l'area direzionale con i bounds dei nemici vivi e bersagliabili. Può colpire più nemici nella stessa area. Il danno viene applicato all'avvio del colpo, non al fotogramma grafico d'impatto.

| Arma | Danno | Portata | Animazione |
|---|---:|---:|---|
| Disarmato | 1 | 18 pixel | 300 ms, due frame grafici. |
| Spada | 2 | 30 pixel | 260 ms, cinque frame da 52 ms. |

Poiché l'animazione blocca nuovi attacchi, disarmato non può ripetere un colpo prima di 300 ms, anche se il cooldown nominale è 280 ms. La spada rimane equipaggiata per tutta la partita.

### 4.3 Danno e scudo

Un colpo valido sottrae la quantità indicata alla salute e concede 900 ms di invulnerabilità. Durante l'invulnerabilità gli altri danni vengono ignorati.

Lo scudo può parare un colpo solo quando la direzione della sua provenienza coincide con quella verso cui guarda il giocatore. La parata annulla il danno, consuma una delle tre parate e concede 900 ms di invulnerabilità. Non è una riduzione permanente del danno.

Le fiamme sul pavimento applicano danno senza direzione di provenienza e non vengono parate. L'indicazione nell'inventario non è la quantità residua di parate: la disponibilità effettiva è shieldBlocksRemaining.

### 4.4 Morte e ripresa

A salute zero viene consumata una vita:

- Con vite residue compare SCONFITTO. Invio riprende nella stanza corrente con salute piena e 2000 ms di invulnerabilità.
- Senza vite viene conclusa la partita come sconfitta e compare GAME OVER. Esc torna al menu.

La ripresa conserva nemici sconfitti/danneggiati, pickup raccolti, inventario, equipaggiamento, monete, acquisti, porte, visite, tempo e score. Proiettili e fiamme temporanee della stanza vengono rimossi. Il respawn usa la posizione iniziale della stanza; se bloccata o occupata, cerca una casella libera.

Non esiste una riserva aggiuntiva di “continua” distinta dalle vite. Il frammento vitale non aggiunge vite.

Il cambio stanza modifica soltanto la posizione del giocatore presso la porta di destinazione: conserva la salute attuale e non azzera l'invulnerabilità residua. Attraversare una porta non cura il giocatore. La cura completa avviene nella ripresa dopo morte; gli item curativi applicano invece gli effetti descritti nella sezione 6.

## 5. Nemici, proiettili e fuoco

Soltanto la stanza corrente aggiorna i propri nemici, proiettili e fiamme. Le altre stanze mantengono lo stato in memoria ma non simulano continuamente il combattimento.

### 5.1 Reaper

Fonti: ReaperEnemy, Enemy e ReaperBehavior.

| Proprietà | Valore |
|---|---|
| Simbolo | A |
| Salute | 2 |
| Dimensioni e bounds ordinari | 24 × 24 |
| Direzione iniziale | DOWN |
| Velocità | 1,7 pixel per aggiornamento |
| Pattuglia | Orizzontale, circa ±3 caselle (96 pixel) dal punto iniziale |
| Rilevamento | Differenza orizzontale ≤256 e verticale ≤224 pixel |
| Ricerca ravvicinata | Una casella, 32 pixel davanti al corpo |
| Danno del colpo | 1 |
| Area del colpo | 32 × 32 davanti al nemico |
| Animazione attacco | 7 frame da 80 ms: 560 ms |
| Controllo d'impatto | Dal frame 3; al massimo una verifica per attacco |
| Attesa successiva all'animazione | 1000 ms |
| Camminata | Alternanza di due frame ogni 220 ms |

Nel raggio di rilevamento sceglie prima l'asse con distanza maggiore dal giocatore e poi quello alternativo. Se entrambi sono bloccati, prova una deviazione laterale per 700 ms; i tentativi ruotano fra le direzioni. Lontano dal giocatore pattuglia. In prossimità si orienta verso il bersaglio e resta fermo mentre attacca o aspetta il cooldown.

Non usa pathfinding globale: le deviazioni locali non garantiscono un percorso ottimo né la risoluzione di qualsiasi labirinto.

Con salute piena richiede due colpi disarmati oppure un colpo di spada.

### 5.2 Mago

Fonti: MageEnemy e MageRangedBehavior.

| Proprietà | Valore |
|---|---|
| Simbolo | M |
| Salute | 4 |
| Dimensioni e bounds ordinari | 24 × 24 |
| Danno da contatto previsto dalla strategia | 1 |
| Velocità | 0,65 pixel per aggiornamento |
| Distanza preferita | Fra 3 e 7 caselle: 96–224 pixel |
| Decisione di movimento | Ogni 650–1399 ms |
| Intervallo nominale di tiro | 2000 ms |
| Animazione del tiro | 510 ms, quattro frame |
| Rilascio della palla di fuoco | A 270 ms dall'inizio dell'attacco |
| Intervallo nominale di teletrasporto | 4000 ms |
| Scomparsa / ricomparsa | 300 ms ciascuna, tre frame da 100 ms |
| Distanza minima della destinazione dal giocatore | 64 pixel |

Se troppo vicino si allontana; se troppo lontano si avvicina; alla distanza preferita si muove lateralmente. Gli ostacoli inducono un cambio di direzione.

Il teletrasporto cerca fino a 48 destinazioni casuali interne alla stanza, sul lato opposto rispetto alla posizione attuale del Mago e al centro della stanza. Non è necessariamente il punto geometricamente speculare. Evita muri, vicinanza eccessiva al giocatore e caselle occupate da altri nemici.

Durante scomparsa e ricomparsa non è bersagliabile e non blocca il movimento. Tiro e teletrasporto non interrompono un'animazione speciale già attiva; se scadono insieme, il tiro ha precedenza. Gli intervalli sono quindi soglie temporali, non una promessa di azione esattamente ogni due/quattro secondi indipendentemente dallo stato.

Con salute piena richiede quattro colpi disarmati oppure due colpi di spada.

### 5.3 Palla di fuoco

La posizione bersaglio del giocatore viene acquisita una sola volta, al rilascio del proiettile: la palla non insegue i movimenti successivi e non percorre indefinitamente un'intera riga o colonna.

| Proprietà | Valore |
|---|---|
| Hitbox | 10 × 10 |
| Velocità | Modulo 2,6 pixel per aggiornamento, traiettoria verso il punto acquisito |
| Danno diretto | 1 |
| Tempo massimo nominale di volo | 3000 ms |
| Animazione di volo | Quattro frame, 80 ms ciascuno |
| Animazione d'impatto | Quattro frame, 65 ms ciascuno: 260 ms |

L'impatto si attiva raggiungendo il bersaglio, urtando un muro o colpendo il giocatore. Genera una richiesta di incendio consumata una sola volta. La casella si accende solo se interna alla stanza e non bloccata. Alla scadenza del tempo massimo il codice colloca il proiettile sul bersaglio e avvia l'impatto.

### 5.4 Fiamme temporanee e fuochi scenici

FireHazard dura 6000 ms, occupa una hitbox di 32 × 32 e infligge 1 danno all'intersezione, rispettando l'invulnerabilità del giocatore. Riaccendere una casella già in fiamme ripristina durata e animazione.

| Tempo dall'accensione | Frame |
|---|---|
| Da 0 a meno di 2 secondi | fire_0 e fire_1 |
| Da 2 a meno di 4 secondi | fire_2 e fire_3 |
| Da 4 a meno di 6 secondi | fire_4 e fire_5 |

Il frame cambia ogni 500 ms, cioè due cambi al secondo. Il disegno della fiamma misura 64 × 64: l'area visiva supera l'area dannosa.

I due fuochi permanenti del negozio sono oggetti scenici F, non FireHazard. Non scadono, bloccano la casella e alternano fire_0/fire_1 ogni 220 ms; non applicano il danno delle fiamme magiche.

## 6. Item, inventario e negozio

### 6.1 Effetti dei sei item

I valori sono definiti nelle classi di [items/](../src/jzelda/items/).

| Simbolo / id | Oggetto | Effetto effettivo | Punti assegnati dall'item |
|---|---|---|---:|
| H / healing | Cuore curativo | Cura 2 punti senza superare la salute massima. Può essere consumato anche a salute piena. | 0 |
| K / key | Chiave antica | Aggiunge una chiave all'inventario. Una chiave apre un collegamento bloccato. | 25 |
| S / shield | Scudo di legno | Equipaggia tre parate se non ne restano; se è già attivo non somma né ripristina le parate residue. Aggiunge una voce all'inventario. | 0 |
| L / life_up | Frammento vitale | Aumenta la salute massima di 2 e cura 2 punti. L'effetto è cumulabile; non aggiunge vite. | 100 |
| B / speed | Stivali leggeri | Velocità da 4 a 6 per 10000 ms. La durata residua viene portata almeno a 10000 ms, non sommata. Aggiunge una voce all'inventario. | 0 |
| T / sword | Spada | Equipaggia la spada per tutta la partita: danno da 1 a 2 e portata da 18 a 30. Se già equipaggiata non assegna nuovamente il bonus. | 150 al primo equipaggiamento |

Un pickup Item raccolto dalla mappa assegna inoltre 50 punti, indipendentemente dall'effetto. Per esempio una prima spada raccolta vale 200 punti complessivi, una chiave 75 e un frammento vitale 150.

L'inventario è una Map di identificativi e quantità. Chiavi, scudo, stivali e spada hanno voci di inventario; cura e frammento vitale applicano direttamente l'effetto. Il valore di inventario dello scudo o degli stivali non sostituisce rispettivamente parate residue e timer residuo.

### 6.2 Valuta e raccolta

Monete e rupie indicano la stessa valuta del modello. Ogni R delle mappe vale 1 moneta e assegna 10 punti quando viene raccolta. Sconfiggere un nemico assegna direttamente 1 moneta; non genera un pickup R sul pavimento.

Le monete hanno hitbox 16 × 16, gli ItemDrop 24 × 24. La raccolta è automatica per intersezione con la hitbox del giocatore e l'oggetto scompare. Tornare nella stanza non ripristina i pickup raccolti.

### 6.3 Negozio fisico

RoomShop si trova in level1_r1_c0. L'NPC è in alto al centro, con due fuochi ai lati; sotto sono presenti tre offerte.

All'inizio di ogni partita vengono estratti tre tipi diversi fra i sei item e, per ognuno, un prezzo intero casuale da 1 a 3. Offerte e prezzi restano invariati durante la partita e vengono conservati nel salvataggio.

Il prezzo è disegnato con item_coin seguito da x1, x2 o x3. Lo slot C indica la posizione del prezzo; la casella acquistabile è quella immediatamente sopra. Passando sull'oggetto:

- Con fondi sufficienti vengono sottratte le monete, applicato l'effetto, nascosta l'offerta e assegnati punti pari a due volte il prezzo, oltre ai punti propri dell'item.
- Con fondi insufficienti non cambiano saldo, offerta ed equipaggiamento; vengono riprodotti menu.wav e il messaggio “Monete non sufficienti” per 2000 ms.
- Il contatto persistente non ripete continuamente il tentativo: occorre uscire e rientrare nell'area.

Un'offerta acquistata non è riacquistabile. Il negozio non assegna i 50 punti dei pickup di mappa.

## 7. Porte, esplorazione e vittoria

### 7.1 Apertura e transizione

Una porta D blocca il movimento finché chiusa. Guardandola da vicino e premendo E:

1. Senza chiave compare il messaggio della porta chiusa.
2. Con una chiave si apre DOOR_PROMPT, che chiede conferma.
3. Confermare l'apertura consuma una chiave e avvia DOOR_OPENING.
4. Dopo 420 ms vengono aggiornati doorStateId condiviso, due lati della porta e sprite delle stanze.
5. La porta rimane aperta e può essere attraversata anche al ritorno senza consumare altre chiavi.

Un'uscita aperta si attiva per intersezione. Il flusso è LevelExit → checkExit → transitionThroughExit → risoluzione destinazione → LevelManager.setCurrentLevel/setCurrentRoom → aggiornamento DungeonLayout → posizionamento presso la porta opposta.

Un blocco di transizione impedisce il rimbalzo immediato fra le due stanze finché il giocatore non lascia l'area delle uscite. Il cambio stanza non assegna punti di completamento né determina la vittoria.

Le stanze rimangono nella roomCache di LevelManager: getLevelById recupera l'istanza persistente, non ricrea nemici e oggetti a ogni accesso.

### 7.2 Vittoria globale

La vittoria scatta solo quando esiste almeno un nemico configurato e non ne rimane vivo nessuno nell'intero dungeon, comprese le stanze non visitate. Vengono marcate completate tutte le stanze, assegnati premio finale e bonus tempo e registrato il risultato.

Non è necessario raccogliere tutto, comprare tutte le offerte o visitare tutte e nove le stanze per soddisfare la condizione di vittoria. Il requisito delle nove stanze riguarda il contenuto giocabile del progetto; la condizione finale riguarda i nemici.

### 7.3 Punteggio e cronometro

| Evento | Punti |
|---|---:|
| Nemico sconfitto | 100, più 1 moneta direttamente al saldo |
| Moneta R raccolta | 10 per moneta |
| Item raccolto nella mappa | 50, più eventuale bonus proprio dell'item |
| Acquisto | Prezzo × 2, più eventuale bonus proprio dell'item |
| Vittoria | 500, più bonus tempo |

Il cronometro è incrementale. Avanza in PLAYING, DOOR_PROMPT e DOOR_OPENING; è fermo in menu, pausa, sconfitta e vittoria. Il negozio è una stanza giocata in PLAYING, quindi il tempo vi avanza. Anche aprire la minimappa completa mantiene PLAYING e non ferma il tempo o i nemici.

La formula è:

~~~text
secondi = ceil(tempoTrascorsoMs / 1000)
bonusTempo = max(0, 3000 - secondi × 5)
premioVittoria = 500 + bonusTempo
~~~

Il bonus si azzera a 600 secondi, cioè dieci minuti. A 60 secondi vale 2700; a 120 secondi vale 2400. Viene assegnato soltanto alla vittoria, non dopo la singola stanza o a una sconfitta.

## 8. Profili, avatar e classifica

Un profilo contiene nickname, avatar, partite concluse, vittorie, sconfitte e miglior score. I contatori e il miglior punteggio di un nuovo profilo sono zero.

Il nickname predefinito è Link. La vista associa gli identificativi link, merchant e mage ai rispettivi sprite originali; ogni altro identificativo ha la rappresentazione di Link.

L'avatar scelto per la partita viene conservato in GameModel.runAvatar e nello snapshot RunSave. Non si ricava dalla selezione attuale del profilo quando si conclude una partita caricata.

La classifica visualizza i primi dieci risultati, ordinati per punteggio decrescente e, a parità, per data crescente. Mostra posizione, avatar in un riquadro, nickname, score, stanze visitate (St.) ed esito WIN/LOST.

Ogni ScoreEntry conserva il proprio avatar: modificare la scelta estetica in un'altra partita non cambia i risultati registrati. Un avatar mancante o vuoto nella voce persistente viene interpretato come Link, indipendentemente dall'avatar attuale del profilo.

Statistiche e classifica sono aggiornate alla vittoria o al Game Over definitivo, non quando si avvia, salva, carica o perde una vita intermedia. runFinished impedisce la duplicazione del risultato nella stessa sessione.

## 9. Persistenza e salvataggi

### 9.1 File e formati

| Dato | Posizione | Formato |
|---|---|---|
| Profili | resources/profiles/profiles.csv | Testo UTF-8, una riga per profilo, separatore verticale. |
| Classifica | resources/profiles/leaderboard.csv | Testo UTF-8, una riga per risultato, separatore verticale. |
| Partita | resources/saves/profilo-<nickname codificato>.properties | Properties UTF-8. |

~~~text
Profilo: nickname|avatar|partiteConcluse|vinte|perse|migliorScore
Risultato: nickname|score|stanzeVisitate|vittoria|dataISO|avatar
~~~

Il nome dei file di salvataggio usa i byte UTF-8 esadecimali del nickname normalizzato in minuscolo con Locale.ROOT. Link corrisponde a profilo-6c696e6b.properties. Questa codifica evita separatori di percorso e collisioni dovute alla semplice rimozione di caratteri.

Le letture di profili/classifica isolano e segnalano le righe non valide senza eliminare quelle corrette. La scrittura fallita produce un errore, non un messaggio di successo.

### 9.2 Regole del salvataggio manuale

Salva partita è abilitato dalla pausa con partita non conclusa e giocatore vivo. Non esiste salvataggio automatico alla pausa o al cambio stanza.

È disponibile un salvataggio per profilo, con un limite globale di dieci file .properties. Un profilo con un file esistente può sovrascriverlo anche a limite raggiunto. L'undicesimo salvataggio di un diverso profilo è rifiutato senza cancellare gli altri.

FileRunSaveRepository scrive un file temporaneo e poi sostituisce quello di destinazione. Non crea copie di backup. Questa precauzione evita di troncare subito il file esistente, ma non è una transazione fra tutti gli archivi del gioco né una garanzia contro qualsiasi guasto del filesystem.

### 9.3 Dati dello snapshot

RunSave contiene:

- Identità del profilo, avatar della partita, stanza corrente, score, tempo e stato della minimappa.
- Posizione, salute attuale/massima, vite, monete, direzione, inventario e spada del giocatore.
- Parate residue, velocità potenziata residua, invulnerabilità, cooldown e orologio dell'animazione del giocatore.
- Per ogni stanza: completamento, tipo/posizione/salute/direzione dei nemici e flag di raccolta di item e monete.
- Identificativi delle porte aperte e insieme delle stanze visitate.
- Tipi, prezzi e stato di acquisto delle tre offerte.

Gli sprite runtime delle stanze sono derivati dalle porte aperte; non costituiscono uno stato logico indipendente da salvare. Le stanze rivelate sono derivate da visite e collegamenti.

Proiettili, fiamme temporanee, animazioni di attacco e decisioni transitorie dell'AI non sono salvati. Dopo una scrittura manuale riuscita, proiettili e fiamme vengono rimossi anche dalla sessione in memoria. Il ripristino ricrea lo stato stabile della partita, non ogni dettaglio del fotogramma.

### 9.4 Caricamento e conclusione

Continua legge i salvataggi associati ai profili conosciuti dal ProfileManager. File non associati a un profilo non compaiono nell'elenco; quelli non leggibili vengono esclusi e segnalati con un messaggio.

Il caricamento valida un nuovo LevelManager, stanze, porte, nemici, giocatore e offerte prima di sostituire la sessione. Una modifica alle mappe che renda incompatibile lo snapshot può impedire il ripristino. La partita caricata entra sempre in PLAYING.

Se profile.avatar non è presente nello snapshot, si usa l'avatar del profilo. Per la classifica, invece, l'assenza dell'avatar significa sempre Link.

Alla conclusione definitiva viene eliminato il salvataggio del profilo, poi vengono registrati profilo e classifica. Se la cancellazione fallisce, il risultato non viene registrato. Errori nella successiva scrittura di profilo/classifica sono segnalati, ma i file separati non formano una transazione: un errore può lasciare archivi aggiornati in modo parziale.

## 10. Minimap, HUD, rendering e risorse

### 10.1 Fonte dei dati della minimappa

La pipeline è:

~~~text
LevelManager / DungeonLayout / DungeonProgress
    → roomId + posizione + visite + stato porte/sprite
    → GameModel e GamePanel
    → ResourceManager: originale e thumbnail in cache
    → minimappa composta dinamicamente
~~~

Non viene usata un'immagine statica dell'intero dungeon. currentRoomId è quello utilizzato dal gioco; non esiste una seconda posizione logica del giocatore nella minimappa.

visitedRooms è un Set in DungeonProgress. La stanza iniziale viene inserita immediatamente e ogni transizione riuscita aggiunge la destinazione senza togliere le visite precedenti.

revealedRooms è l'unione di visitedRooms e dei vicini ottenuti dalle exit ROOM di ogni stanza visitata. Le porte bloccate rivelano comunque la stanza collegata: la scoperta usa la topologia, non la verifica del possesso della chiave.

| Stato della stanza | Disegno |
|---|---|
| Visitata | Thumbnail dello sprite runtime della stanza. |
| Corrente | Thumbnail più bordo e triangolo sovrapposto. |
| Rivelata ma non visitata | Fondo neutro, bordo e punto interrogativo; non viene richiesta la sua thumbnail. |
| Sconosciuta o cella assente | Nulla. |

I collegamenti grafici provengono dalle vere exit ROOM, non dalla semplice adiacenza geometrica.

### 10.2 Dimensioni e posizione

La minimappa compatta mostra la stanza corrente e i vicini ROOM locali; le celle sono 28 × 19 con spaziatura 3 e padding 6. Il bordo inferiore destro coincide con quello della stanza, non con l'angolo esterno della finestra.

M alterna la vista completa, centrata sulla stanza. La completa usa l'ingombro della griglia, un massimo di 448 × 288 e celle non superiori a 128 × 88. Con la griglia attuale, le celle calcolate sono 103 × 70 e il pannello misura 447 × 240 pixel logici.

Il posizionamento deriva da RoomPosition: origine + differenza di colonna/riga × passo della cella. Non ci sono coordinate pixel specifiche per ogni stanza. Il triangolo è disegnato con Graphics2D e lampeggia alternando visibilità ogni 500 ms mediante l'orologio del modello, senza Thread.sleep.

### 10.3 Cache e sprite runtime

ResourceManager centralizza caricamento di PNG, mappe e properties. Usa HashMap per sprite originali, sfondi e miniature; un HashSet ricorda le varianti mancanti.

La chiave delle thumbnail comprende il nome completo dello sprite e le dimensioni richieste: per esempio level1_r1_c1_open_down_left@28x19. Una porta aperta cambia il nome richiesto e seleziona una thumbnail diversa senza rigenerare le altre.

La scala è min(larghezzaMassima / larghezzaOriginale, altezzaMassima / altezzaOriginale). Le immagini mantengono le proporzioni, con arrotondamento ai pixel e interpolazione nearest-neighbor.

La vista ottiene il nome runtime tramite GameModel.getRoomSpriteName, che legge DungeonProgress.roomSpriteStates. Il nome è la rappresentazione delle aperture registrate, non la fonte della topologia.

Uno sfondo base mancante genera un errore. Una variante runtime opzionale mancante ripiega sulla base; un overlay porta opzionale mancante è trasparente. Un generico sprite mancante viene segnalato e ha una sostituzione trasparente; per il player sono disponibili tentativi direzionali di ripiego.

### 10.4 Organizzazione degli asset

| Cartella sotto resources/images/ | Contenuto | PNG |
|---|---|---:|
| player/ | Movimento, scudo e attacchi del giocatore | 42 |
| enemies/reaper/ e enemies/mage/ | Nemici e animazioni del Mago/proiettili | 75 |
| items/ | Sei oggetti e moneta | 7 |
| effects/ | fire_0 … fire_5 | 6 |
| characters/ | NPC_shop | 1 |
| rooms/level1/ | Sfondi base e varianti porte | 16 |
| ui/ | x1, x2, x3 | 3 |
| Totale | Asset runtime | 150 |

Le chiavi player_down_0, item_coin, fire_0, NPC_shop e x1/x2/x3 vengono risolte centralmente alle cartelle corrette. Gli asset di Reaper e Mago sono richiesti con il relativo percorso logico.

### 10.5 Dimensioni grafiche e animazioni

| Elemento | Sorgente o scala | Disegno attuale |
|---|---|---|
| Sfondo stanza | PNG 256 × 176 | 512 × 352 |
| Player ordinario | Per esempio player_down_0: 71 × 70 | Corpo di riferimento 24 × 24 |
| Player con scudo | Per esempio player_down_shield_0: 71 × 69 | Scala/pivot gestiti dalla vista |
| Nemici | Riferimento corpo 70 pixel | Scala 28/70; canvas estesi scalati con lo stesso fattore |
| Mago idle | PNG 70 × 70 | Corpo di riferimento 28 × 28 |
| Item e offerte | PNG originali | 24 × 24 |
| Moneta nel mondo | item_coin: 1254 × 1254 | 48 × 48; hitbox 16 × 16 |
| Fiamma temporanea | fire_0: 1254 × 1254 | 64 × 64; hitbox 32 × 32 |
| NPC / fuoco scenico | Asset originali | 48 × 48 / 32 × 32 |
| Prezzo shop | Coin e moltiplicatore separati | Coin 14 × 14 e xN 20 × 10, sovrapposti per 3 pixel |
| Avatar salvataggio / classifica | Sprite originale proporzionato | Riquadro 44 × 44 / 24 × 24 |

La dimensione disegnata non modifica il PNG né amplia automaticamente la collisione.

Il player alterna due frame di camminata ogni 180 ms quando cambia posizione. Fermandosi mantiene l'ultimo frame. Con scudo attivo la vista usa i frame shield in basso/destra/sinistra; guardando in alto usa la rappresentazione ordinaria prevista dagli asset. Attacchi e animazioni estese sono ancorati tramite pivot per limitare gli spostamenti apparenti del corpo.

L'HUD mostra profilo, stato, stanza, punteggio, monete, tempo e vite/salute. I messaggi vengono limitati allo spazio disponibile. La schermata finale mostra tempo, bonus e score nel proprio pannello.

### 10.6 Audio

AudioManager usa AudioInputStream, Clip e FloatControl standard Java Sound. Il volume comune è 0,80 applicato all'intervallo del controllo MASTER_GAIN; non equivale a una misura fisica del volume percepito.

I campioni sono attack.wav, gameover.wav, hit.wav, levelcomplete.wav, menu.wav, purchase.wav, rupee.wav e victory.wav. La stessa richiesta audio entro 50 ms viene filtrata; i Clip vengono chiusi al termine. Non esiste una cache dei file audio decodificati.

File o periferiche non disponibili vengono segnalati senza interrompere il gioco.

## 11. Architettura e responsabilità

### 11.1 MVC e dipendenze

| Parte | Classi | Responsabilità |
|---|---|---|
| Model | GameModel e oggetti di dominio | Regole, salute, score, tempo, stato della partita, combattimento, navigazione e casi d'uso. |
| View | GameView, GamePanel, RetroPalette | Finestra, rendering, messaggi e richiesta nickname. |
| Controller | GameController e comandi | Tastiera, movimento continuo e Timer Swing. |
| Infrastruttura | ResourceManager, AudioManager, repository | Immagini/configurazioni, audio e file persistenti. |

Il modello non dipende da GamePanel. La vista legge il modello e riceve eventi tramite Observer. Il controller coordina vista e modello senza spostare le regole di gioco nel disegno.

GameModel e GamePanel sono coordinatori ampi: il primo concentra i casi d'uso, il secondo il rendering. Factory, validator, progressi, strategie e repository isolano blocchi di responsabilità riconoscibili.

### 11.2 Indice dei sorgenti applicativi

I nomi della tabella corrispondono a file .java nei package indicati sotto src/jzelda/. JZelda è invece direttamente in src/.

| Package / area | Classi e ruoli |
|---|---|
| Entry point e app | JZelda: main; GameLauncher: costruzione e collegamento dei componenti. |
| audio | AudioManager: campioni WAV e risorse native. |
| controller | GameController: eventi e loop. |
| controller.commands | InputCommand: contratto; MoveCommand, AttackCommand, InteractCommand, ConfirmCommand, BackCommand, NavigateMenuCommand, PauseCommand e ToggleMinimapCommand: azioni inoltrate allo stato. |
| model | GameModel: coordinamento; GameConfig: costanti/geometria; VisualEffect: feedback temporaneo nel mondo. |
| entities | Entity: base spaziale/salute; Direction: direzioni e opposte; Player: capacità del giocatore; Enemy: comportamento e attacco comuni; ReaperEnemy e MageEnemy: configurazione/specializzazioni; Projectile e FireballProjectile: proiettili; EntityFactory: creazione nemici. |
| entities.behaviors | EnemyBehavior: contratto; ReaperBehavior e MageRangedBehavior: strategie concrete. |
| items | Item: contratto degli effetti; ItemFactory: creazione; HealingItem, KeyItem, ShieldItem, LifeUpItem, SpeedBoostItem e SwordItem: sei effetti. |
| levels — dati | Level: aggregate della stanza; TileType: collisioni; LevelExit: porta; ExitType: ROOM; DoorVisualState: CLOSED/OPENING/OPEN; RoomPosition: coordinate; ItemDrop, RupeePickup, RoomObject e FireHazard: contenuti della stanza. |
| levels — coordinamento | LevelFactory: costruzione; ExitPropertiesParser: parsing condiviso; DungeonValidator: controlli strutturali; DungeonLayout: topologia/cursore; DungeonProgress: porte/visite/sprite; RoomSpriteResolver: composizione dei suffissi; LevelManager: istanze delle stanze e navigazione. |
| patterns | ObservableModel, ModelObserver, ModelEvent e AbstractObservableModel: notifiche; GameFacade: accesso ai servizi infrastrutturali. |
| persistence | Profile e ProfileManager; ProfileRepository e FileProfileRepository; ScoreEntry e Leaderboard; LeaderboardRepository e FileLeaderboardRepository; RunSave, RunSaveRepository, FileRunSaveRepository e RunSaveException. |
| shop | RoomShop: generazione e acquisti; RoomShopOffer: oggetto, prezzo e stato acquistato. |
| states | GameState: contratto; MenuState, ProfileSelectState, AvatarSelectState, RunSelectState, PlayingState, PausedState, GameOverState, LeaderboardState, VictoryState, DoorPromptState e DoorOpeningState: schermate/fasi. |
| view | GameView: JFrame e Observer; GamePanel: JPanel renderer; RetroPalette: colori. |

Sono presenti 88 sorgenti applicativi. Il nome Level indica una stanza; LevelManager gestisce il singolo dungeon e non una campagna di livelli numerati. I nomi dei metodi esistenti non implicano funzionalità multi-dungeon.

### 11.3 Design pattern: partecipanti e motivazione

| Pattern | Partecipanti | Problema risolto |
|---|---|---|
| Observer | ObservableModel, AbstractObservableModel, ModelObserver, ModelEvent, GameModel e GameView | Aggiornare la vista senza legare il modello a Swing. |
| State | GameModel, GameState e stati concreti | Consentire update/comandi diversi in menu, gioco, pausa, porte e finali. |
| Command | InputCommand, comandi concreti, GameController e GameModel | Separare tasto fisico e azione di dominio. |
| Strategy | Enemy, EnemyBehavior, ReaperBehavior e MageRangedBehavior | Variare l'algoritmo del nemico per composizione. |
| Simple Factory | EntityFactory, ItemFactory; LevelFactory come assemblatore | Tradurre identificativi e caratteri in oggetti concreti. |
| Singleton | ResourceManager e AudioManager | Centralizzare accesso alle risorse e servizio audio. |
| Repository/DAO | Interfacce repository e implementazioni su file | Separare I/O e logica, consentendo archivi temporanei nei test. |
| Facade | GameFacade | Fornire al modello un accesso comune a risorse, audio, profili, classifica e salvataggi. |

Le factory a switch non implementano il Factory Method GoF: manca una gerarchia di creator che ne ridefinisce il metodo. Gli item non sono Decorator: applicano effetti al modello senza avvolgere componenti con la stessa interfaccia. Non si attribuiscono pattern a strutture che non ne rispettano le collaborazioni.

### 11.4 Flussi da seguire nel codice

| Caso d'uso | Flusso |
|---|---|
| Tick | Swing Timer → GameController.actionPerformed → movimento richiesto → GameModel.update → GameState.update → notifiche → repaint. |
| Movimento | Tasto mantenuto → MoveCommand → PlayingState → movePlayer → collisioni orizzontali/verticali → posizione. |
| Attacco | Spazio → AttackCommand → GameModel.attack → area/danno → nemici → reward → controllo vittoria globale. |
| Nemico | updateGameplay → Enemy.update → EnemyBehavior.update → movimento/attacco/proiettile. |
| Pickup | Intersezione con activeItemDrops/activeRupees → flag collected → effetto/saldo/score → audio. |
| Acquisto | Intersezione con slot → RoomShop.purchase → spendRupees → Item.apply → offerta acquistata. |
| Porta | E → InteractCommand → prompt → conferma → animazione → progressi condivisi; attraversamento → cambio stanza. |
| Salvataggio | Pausa → Salva partita → RunSave → FileRunSaveRepository. |
| Caricamento | Menu → Continua → selezione snapshot/profilo → validazione → sostituzione sessione → PLAYING. |
| Risultato | Tutti i nemici sconfitti oppure zero vite → finishRun → invalidazione save → profilo/classifica → schermata finale. |
| Observer | notifyObservers → ModelEvent → GameView.onModelChanged → repaint di GamePanel. |

AbstractObservableModel notifica su una copia della lista degli osservatori: eventuali rimozioni durante una notifica non alterano l'iterazione in corso.

## 12. Concetti Java e collegamento didattico

Questa sezione raccoglie l'orientamento top-down e la mappa concettuale del corso. I PDF in lezioni/ sono materiale di studio; non sono dipendenze del runtime. I riferimenti indicano gli argomenti pertinenti, non sostituiscono la spiegazione del codice.

| Argomento / lezioni | Applicazione concreta |
|---|---|
| Introduzione, main e compilazione — 1–2 | JZelda, bytecode, package e avvio Swing. |
| Tipi fondamentali e conversioni — 3–4 | int per statistiche, double per coordinate, long per timer; parsing dei dati persistenti. |
| Classi, costruttori e metodi — 5–6 | Costruzione di Player, Level, Profile e oggetti del dominio. |
| Incapsulamento — 7 | Campi privati, operazioni controllate, cure limitate e consumo verificato delle risorse. |
| Stringhe e riferimenti — 8–9 | Identificativi normalizzati, parsing delle proprietà e istanze persistenti nella roomCache. |
| Controllo e array — 10–11 | Switch dei parser, cicli di update, matrici dei tile e del dungeon. |
| Costanti ed enum — 12 | GameConfig, Direction, TileType e stati visuali. |
| Ereditarietà e polimorfismo — 13–17 | Entity → Player/Enemy/Projectile; Item.apply, GameState e strategie invocate tramite contratto. |
| Interfacce — 18–19 | EnemyBehavior, InputCommand, Observer e repository. |
| Classi annidate — 20 | LevelFactory.ExitMarker e DTO PlayerData/EnemyData/RoomData/OfferData in RunSave. |
| Eccezioni — 21 | Configurazioni non valide, RunSaveException, IOException tradotte o segnalate dai servizi. |
| Collezioni — 22–23 | List ordinate, Set di visite/porte e Map per cache/inventario/stati. |
| Input/output — 24 | NIO, Properties, UTF-8 e try-with-resources; non serializzazione del grafo Swing. |
| Ricorsione e uguaglianza — 25–26 | Non servono algoritmi ricorsivi; le chiavi String/enum hanno uguaglianza coerente. RoomPosition non è usata come chiave che richieda equals/hashCode propri. |
| Generici — 27–28 | List<Enemy>, Set<String>, Map<String,Level>, Optional<RoomPosition>. |
| Pattern — 29–31 e design_pattern.pdf | Strategy, Observer, Simple Factory, Singleton e Command. |
| Lambda — 32 | Method reference, callback di Swing/audio e operazioni Stream. |
| Reflection e rilascio — 33 | Creazione esplicita tramite factory; reflection non necessaria nel runtime. |
| stream.pdf | Query dichiarative, Optional, filtri, ordinamenti e aggregazioni. |

MVC, State, Facade e Repository sono scelte architetturali da spiegare attraverso responsabilità, interfacce e composizione; la loro presenza non implica che tutti siano trattati nello stesso modo nelle slide dei pattern.

### 12.1 Collezioni e invarianti

- List conserva l'ordine di nemici, offerte, risultati e voci menu.
- Set garantisce unicità di stanze visitate e porte aperte.
- Map associa id a stanze, stati, quantità e immagini.
- Optional esprime una ricerca che può non trovare stanza, profilo o salvataggio.
- I contenitori restituiti da molte API sono copie non modificabili; altre API restituiscono viste non modificabili del contenitore. Nessuna delle due rende automaticamente immutabili gli oggetti contenuti.
- RunSave copia i contenitori dello snapshot; le entità runtime restano mutabili attraverso le operazioni del modello.
- Entity mantiene coerenti salute e stato vivo; Player limita le cure e verifica quantità/saldo prima del consumo.

### 12.2 Stream effettivamente usati

| Sede | Operazioni | Significato |
|---|---|---|
| Level.activeEnemies / activeItemDrops / activeRupees | stream, filter | Selezionare elementi ancora attivi. |
| GameModel.collectPickups e attack | filter, collect, anyMatch | Individuare raccolte e bersagli prima di applicare effetti. |
| Level.findExitById | filter, findFirst | Cercare un'uscita per id, restituendo Optional. |
| ProfileManager.findByNickname | filter, findFirst | Cercare un profilo senza risultato fittizio. |
| ProfileManager.calculateTotalGames | map, reduce | Sommare le partite concluse. |
| Leaderboard.topScores | filter, sorted, thenComparing, limit, collect | Ordinare e limitare i risultati. |
| GameModel.refreshSavedGames | map, collect | Costruire le opzioni dell'elenco Continua dai salvataggi letti. |
| FileRunSaveRepository | Files.list, filter, count | Controllare il limite dei file di salvataggio. |

Raccogliere prima gli elementi selezionati consente di separare una query dalla fase che modifica il gioco. Gli aggiornamenti con effetti collaterali complessi restano cicli espliciti. Non si usano Stream paralleli sullo stato condiviso di Swing.

### 12.3 Ordine di studio e domande guida

Ordine consigliato:

1. JZelda → GameLauncher: come nasce l'applicazione.
2. GameController → InputCommand → PlayingState: come entra un comando.
3. GameModel → Player/Enemy/Level: come si modifica il dominio.
4. LevelFactory → ExitPropertiesParser → DungeonValidator: come i file diventano oggetti validi.
5. DungeonLayout → DungeonProgress → LevelManager: dove vivono topologia e progressi.
6. EnemyBehavior e le due strategie: cosa cambia fra i nemici.
7. ItemFactory → Item.apply → RoomShop: raccolte ed economia.
8. Repository → RunSave/Profile/ScoreEntry: cosa sopravvive alla chiusura.
9. ObservableModel → GameView → GamePanel → ResourceManager: come lo stato diventa immagine.
10. Test: come si controllano i contratti senza avviare una partita manuale.

Domande essenziali per l'esposizione:

- Perché State e Strategy sono distinti? State sceglie il comportamento della modalità di gioco; Strategy sceglie l'algoritmo delegato dal nemico.
- Perché la porta non conclude la partita? Le exit sono ROOM e la vittoria dipende dal conteggio globale dei nemici.
- Perché DungeonProgress non appartiene a una singola stanza? Visite e collegamenti devono sopravvivere al cambio room e avere identità condivisa.
- Perché lo sprite non è lo stato logico? Porte e visite determinano la rappresentazione, non il contrario.
- Perché il salvataggio non è il modello serializzato? Contiene dati selezionati, senza componenti Swing, Clip o immagini.
- Perché l'avatar è nel risultato? Ogni risultato deve rappresentare la partita conclusa, non una scelta estetica modificabile in seguito.
- Perché servono i repository? La stessa logica può usare file reali o percorsi temporanei nei test senza conoscere l'I/O concreto.

## 13. Struttura del progetto e compilazione

| Percorso | Contenuto |
|---|---|
| src/ | 88 sorgenti Java applicativi. |
| test/ | Nove programmi di verifica con main, senza framework esterni. |
| resources/maps/ | Nove mappe, nove properties delle stanze e configurazione del dungeon. |
| resources/images/ | 150 PNG runtime organizzati per ruolo. |
| resources/audio/ | Otto campioni WAV. |
| resources/profiles/ e resources/saves/ | Dati persistenti del giocatore. |
| docs/REPORT_REFACTORING_DIDATTICO.md | Documentazione tecnica unica. |
| lezioni/ | Materiale didattico PDF, non usato dal programma. |
| .project, .classpath e .settings/ | Configurazione Eclipse. |
| .vscode/ | Configurazione locale di esecuzione e script di build. |
| bin/ | Output applicativo ricostruibile. |
| out/ | Eventuale output temporaneo di test, non necessario al runtime. |

I commenti e le descrizioni Javadoc sono in italiano; nomi di classi, metodi, variabili e package rimangono inglesi. Gli import java.util.* sono usati dove utili; gli import AWT sono espliciti per evitare conflitti con java.util.List.

Non sono richieste librerie applicative esterne. La compilazione usa UTF-8 e target Java 11; l'ambiente di verifica dispone di JDK 21.0.7. Il flag --release 11 verifica le API e il bytecode compatibili, ma non equivale a un'esecuzione su una JVM 11 separata.

Esempio PowerShell dalla root:

~~~powershell
$sources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName)
javac -encoding UTF-8 --release 11 -d bin $sources
java -cp bin JZelda
~~~

Lo script .vscode/clean-rebuild.ps1 esegue una compilazione pulita e copia le risorse in bin/resources. I loader applicativi usano comunque resources/ relativo alla directory di lavoro.

## 14. Verifiche e limiti

### 14.1 Test disponibili

| Test | Copertura |
|---|---|
| CourseRevisionSmokeTest | Invarianti player/progressi, Observer, parsing profili e fallimenti di scrittura. |
| DungeonArchitectureSmokeTest | Topologia, parser uscite, configurazione iniziale e progressi. |
| RunSaveRepositorySmokeTest | Round-trip, sovrascrittura, cancellazione, limite globale, nickname sicuri e file/errori I/O. |
| GameSaveIntegrationSmokeTest | Giocatore, nemici, equipaggiamento, raccolte, porte, acquisti e risultato non duplicato. |
| DidacticRefactoringSmokeTest | Avatar, vite, respawn, vittoria, score, transizioni, negozio, strategie, fuoco, asset e cache. |
| ExistingSavesCompatibilitySmokeTest | Lettura dei salvataggi presenti e ripristino su copie temporanee, senza sovrascrivere i file del giocatore. |
| ContinueMenuSmokeTest | Menu, elenco vuoto, caricamento diretto, avatar immutato nello snapshot e scorrimento di dieci salvataggi. |
| LeaderboardAvatarSmokeTest | Avatar dei risultati, valore predefinito Link, persistenza e uso dell'avatar della partita caricata. |
| StartupWindowSmokeTest | Avvio di JZelda.main, finestra Swing e chiusura del processo di prova. Richiede ambiente grafico. |

La verifica automatica della presente documentazione comprende compilazione applicativa e di test con --release 11 ed esecuzione degli otto test senza finestra. Il test StartupWindowSmokeTest richiede una sessione grafica e non viene conteggiato come test headless.

Esito della verifica del 15 ottobre 2026: compilazione riuscita e tutti gli otto test headless superati. ExistingSavesCompatibilitySmokeTest ha verificato i due file di salvataggio presenti al momento della prova. StartupWindowSmokeTest non è stato eseguito in questa verifica.

Le anteprime di Continua e Classifica sono ottenibili dai rispettivi test con la proprietà jzelda.test.capture=true e permettono il controllo visivo del layout. Non sono risorse del gioco.

Per compilare ed eseguire un test:

~~~powershell
$allSources = @(Get-ChildItem src,test -Recurse -Filter '*.java' | ForEach-Object FullName)
javac -encoding UTF-8 --release 11 -d out/test-classes $allSources
java '-Djava.awt.headless=true' -cp out/test-classes jzelda.model.LeaderboardAvatarSmokeTest
~~~

Il messaggio relativo a un profilo numericamente non valido è previsto nel test che inserisce intenzionalmente una riga corrotta.

### 14.2 Limiti operativi e controlli manuali

- La configurazione applicativa supporta il solo dungeon level1, con griglia 3 × 4 e nove stanze. Non è un motore multi-dungeon generico.
- La velocità dipende dal numero di aggiornamenti; una frequenza ridotta del loop può alterare la fluidità.
- L'AI locale del Reaper non garantisce la soluzione di labirinti arbitrari.
- Le stanze inattive non fanno avanzare la simulazione dei propri nemici e delle fiamme.
- La minimappa completa non mette in pausa la partita.
- Le varianti grafiche di porte non presenti usano la base; l'apertura logica resta valida anche senza una variante PNG specifica.
- Il salvataggio conserva lo stato stabile, non ogni effetto transitorio, e i diversi archivi non sono transazionali.
- La selezione profili usa il menu generale: con molti profili il layout non dispone dello scorrimento dedicato dell'elenco Continua.
- Gli smoke test non sostituiscono una partita completa con tastiera, il controllo di tutte le animazioni, il ridimensionamento della finestra e l'ascolto sull'hardware di destinazione.

Questi limiti descrivono il comportamento e il perimetro effettivi del progetto, senza attribuire al codice garanzie non implementate.
