# Percorso di studio JZelda

I numeri di pagina sono quelli fisici di `JAVA Uni.pdf` (1-1002), non quelli stampati
nelle slide. La mappatura distingue la conoscenza Java dal funzionamento specifico del
gioco. Prima leggi una tappa, poi apri i file in Eclipse, infine prova a spiegare il flusso
senza guardare il codice. La [guida analitica](GUIDA_STUDIO_JZELDA.md) completa i dettagli
di ogni metodo, compresi quelli privati.

## 1. Orientarsi e compilare

Apri `.project`, `.classpath`, `src/JZelda.java` e `src/jzelda/app/GameLauncher.java`.
Prerequisiti: classe, oggetto, metodo statico e costruttore (PDF pp. 202-230).
Leggi `main`, poi `start`, seguendo l'ordine di costruzione dei servizi, del modello,
della finestra e del controller. Devi saper compilare con Java 11 e riconoscere che il
package predefinito serve a mantenere l'avvio richiesto `JZelda.main()`.
Domanda: «Chi crea gli oggetti e collega le dipendenze?» Risposta: il launcher.
Approfondimento essenziale; EDT e SwingUtilities richiedono studio aggiuntivo.

## 2. Fondamenti e dati piccoli

Apri `entities/Direction.java`, `levels/TileType.java`, `levels/RoomPosition.java`,
`persistence/Profile.java`. Studia costruttori, getter, `opposite`, `recordResult`.
Prima: tipi e condizioni (pp. 162-200, 288-350), incapsulamento (pp. 231-246),
enum e static (pp. 381-409). Leggi campi -> costruttore -> operazioni -> lettura dei dati.
Devi distinguere istanza e classe, `private` e `public`, modifica e interrogazione.
Domanda: «Perché RoomPosition ha campi final?» Perché rappresenta una coppia immutabile.
Approfondimento completo dei concetti del corso.

## 3. MVC e dipendenze

Apri `model/GameModel.java`, `view/GameView.java`, `controller/GameController.java`.
Leggi `GameModel.update`, `GameController.actionPerformed`, `GameView.onModelChanged`.
Prima: riferimenti, composizione (pp. 264-287, 440) e interfacce (pp. 515-538).
Ricostruisci tastiera -> controller -> Command -> State -> Model -> Observer -> repaint.
Devi spiegare perché la View legge il mondo e il Model non usa JFrame o JPanel.
Domanda: «Rectangle2D nel Model viola MVC?» No: è geometria, non un componente grafico.
MVC non risulta trattato esplicitamente nel PDF: studiarlo come architettura aggiuntiva.

## 4. Stato globale e sessione

Apri `model/GameModel.java`, `model/GameServices.java`, `model/GameConfig.java`.
Leggi costruttore, `registerStates`, `changeState`, `startNewGame`, `updateGameplay`.
Prima: Map, List e riferimenti agli oggetti (pp. 603-651). Segui il reset di partita,
poi un singolo tick: nemici -> proiettili -> fiamme -> vittoria -> pickup -> shop -> uscite.
Devi distinguere stato del profilo, snapshot su disco e sessione attiva in memoria.
Domanda: «GameServices è una Facade?» È un contenitore di servizi iniettati dal launcher;
non viene dichiarato come pattern Facade. Approfondimento completo del flusso.

## 5. Entità e polimorfismo

Apri `entities/Entity.java`, `Player.java`, `Enemy.java`, `ReaperEnemy.java`, `MageEnemy.java`.
Leggi prima i dati comuni, poi override di `heal` e `getCollisionBounds`, infine
`Enemy.update`, `MageEnemy.isTargetable` e `blocksMovement`.
Prima: ereditarietà e polimorfismo (pp. 410-464).
Devi spiegare `Enemy extends Entity`, la differenza fra salute e vite e fra sprite e hitbox.
Domanda: «Perché la hitbox del giocatore è più piccola del PNG?» Il corpo può essere
allineato al pavimento mentre il cappello resta visibile vicino alle pareti.
Approfondimento completo; la scelta della hitbox è logica specifica del gioco.

## 6. Pattern realmente presenti

Apri [DESIGN_PATTERN.md](DESIGN_PATTERN.md), poi le classi partecipanti indicate lì.
Ordine: Observer -> Strategy -> Simple Factory -> Singleton -> Command -> State -> Repository.
Prima: composizione, classi astratte e interfacce. Per ogni pattern cerca contratto,
oggetto che delega e implementazioni concrete, poi segui un evento nel gioco.
Devi motivare il problema risolto, non soltanto riconoscere un nome nel codice.
Domanda: «Perché EntityFactory non è Factory Method?» Non delega la costruzione a una
sottoclasse di un Creator astratto. State e Repository richiedono studio aggiuntivo:
non hanno una trattazione esplicita individuata nel materiale.

## 7. Controller, eventi e comandi

Apri `controller/GameController.java`, `controller/commands/InputCommand.java` e i comandi.
Leggi `keyPressed`, `commandForKey`, `keyReleased`, `issueMovementCommand`, `execute`.
Prima: eventi e callback (PDF p. 865), Command (p. 827), Set (p. 604).
Devi spiegare perché il movimento usa i tasti mantenuti e gli altri comandi eventi singoli;
M evita la ripetizione automatica. Invio è interpretato dallo State e il suo execute è vuoto.
Domanda: «Perché non spostare il personaggio in keyTyped?» Non rappresenta bene i tasti
tenuti premuti né quelli senza carattere. Approfondimento completo; KeyListener è API aggiuntiva.

## 8. Stati e transizioni

Apri `states/GameState.java`, `MenuState.java`, `PlayingState.java`, `PausedState.java`,
poi le altre schermate. Leggi `enter`, `handleCommand`, `update`.
Prima: interfacce, default method (PDF p. 838), polimorfismo.
Segui nuova partita, selezione profilo/avatar, pausa, Continua e fine partita.
Devi distinguere ripresa della pausa, caricamento su disco e continua dopo morte.
Domanda: «Perché update ha un default vuoto?» Le schermate statiche non simulano il mondo.
Approfondimento completo dei collegamenti, senza memorizzare i testi dei menu.

## 9. Swing e ridisegno

Apri `view/GameView.java`, `view/GamePanel.java`, `view/RetroPalette.java`.
Leggi costruttori, `onModelChanged`, `paintComponent`, `drawOverlays`.
Prima: ereditarietà, override, evento; l'esempio JFrame/JButton si trova al PDF p. 865.
Devi spiegare EDT, repaint differito, JPanel, finestra e dialogo nickname.
Domanda: «Perché non chiamare paintComponent direttamente?» È Swing a gestire il ciclo
di disegno; il programma richiede repaint. Approfondimento operativo delle API aggiuntive.

## 10. AWT e Java 2D

Apri `GamePanel.paintComponent`, `drawPlayerSprite`, `drawMageFireball`,
`drawFullMinimap` e `ResourceManager.getMinimapThumbnail`.
Prima: coordinate, proporzioni, immagini raster. Segui create -> translate -> scale ->
draw -> dispose. Devi distinguere Swing (componenti), AWT (eventi, colori, font, geometria)
e Java 2D (Graphics2D, trasformazioni, rendering raster).
Domanda: «Perché mantenere Graphics2D?» Un solo sistema di coordinate preserva zoom,
ordine degli sprite, rotazioni e minimappa con meno sincronizzazione di molti JLabel.
Graphics2D non è trattato esplicitamente nel PDF: comprensione mirata, non dell'intera API.

## 11. Loop, tempo e animazioni

Apri `GameController.actionPerformed`, `GameModel.update`, `Player.updateTimers`,
`Enemy.update`, `MageEnemy`, `FireballProjectile.update`, `FireHazard.getFrame`.
Prima: long, modulo, divisione intera e condizioni.
Segui un tick da 16 ms e verifica come scadono cooldown, invulnerabilità e fiamme.
Devi spiegare che il Timer richiede un intervallo, non garantisce un frame rate fisso;
gli spostamenti restano per aggiornamento come nella versione iniziale.
Domanda: «Perché niente Thread.sleep nel gioco?» Bloccherebbe la gestione eventi e il disegno.
Approfondimento completo delle formule usate, non della programmazione concorrente generale.

## 12. Mappe, porte e collisioni

Apri `levels/LevelFactory.java`, `ExitPropertiesParser.java`, `DungeonValidator.java`,
`DungeonLayout.java`, `LevelManager.java`, `Level.java` e `resources/maps/level1/dungeon.properties`.
Leggi caricamento griglia -> parser simboli -> uscite -> validazione -> cache -> `isBlocked`.
Prima: array bidimensionali, Map, Optional (PDF p. 929), eccezioni.
Devi disegnare la griglia 3x4 e spiegare che l'adiacenza non basta: serve una vera uscita.
Domanda: «Perché una porta ha un doorStateId condiviso?» I due lati devono aprirsi insieme.
Approfondimento completo dei contratti, mirato ai controlli ripetitivi del validatore.

## 13. Combattimento e nemici

Apri `GameModel.attack`, `damagePlayer`, `moveEntityWithCollision`,
`entities/behaviors/ReaperBehavior.java`, `MageRangedBehavior.java`.
Prima: Strategy, geometria e contatori.
Leggi prima il colpo del giocatore, poi la parata, poi un tick del Reaper e del Mago.
Devi distinguere danno immediato all'avvio dell'attacco del giocatore, fotogramma d'impatto
del Reaper e bersaglio acquisito una volta dalla palla di fuoco.
Domanda: «Il Reaper trova sempre un percorso?» No: usa tentativi locali, non pathfinding globale.
Logica G; spiegazione approfondita degli algoritmi effettivi.

## 14. Inventario e negozio

Apri `items/Item.java`, i sei item, `ItemFactory.java`, `shop/RoomShop.java`,
`RoomShopOffer.java` e `GameModel.checkRoomShopPurchase`.
Leggi `apply`, `reset`, `purchase`, `spendRupees`, `consumeInventory`.
Prima: composizione, Random e liste. Devi spiegare prezzi da 1 a 3, offerte distinte,
pagamento unico e contatto con l'item; E serve alle porte, non al negozio.
Domanda: «Il frammento vitale aggiunge una vita?» Aumenta salute massima e cura; non le vite.
Approfondimento completo dei sei effetti e del contratto di acquisto.

## 15. Profili e salvataggi

Apri `persistence/ProfileManager.java`, `Profile.java`, le tre interfacce Repository,
le implementazioni File, `RunSave.java` e `GameModel.restoreRunAfterValidation`.
Prima: I/O (PDF pp. 652-682), eccezioni (pp. 553-602), classi annidate (pp. 539-552).
Ordine: dati -> conversione testo -> scrittura -> lettura -> validazione -> sostituzione.
Devi spiegare perché lo snapshot esclude immagini e Clip e perché si valida prima di
sostituire la sessione. Properties, NIO e try-with-resources sono approfondimenti aggiuntivi.
Domanda: «La scrittura è transazionale su tutti gli archivi?» No: profilo, risultato e
partita sono file distinti; il report descrive i limiti. Approfondimento alto.

## 16. Classifica e Stream

Apri `Leaderboard.topScores`, `ProfileManager.calculateTotalGames`,
`Level.activeEnemies` e `GameModel.collectPickups`.
Prima: lambda (PDF pp. 834-898), riferimenti a metodi (p. 849), Stream (pp. 928-1002).
Leggi filter -> sorted -> limit -> collect e poi map -> reduce.
Devi distinguere operazioni intermedie e terminali e spiegare la valutazione lazy.
Domanda: «Perché non riutilizzare lo stesso Stream dopo count?» È già consumato.
Approfondimento completo: questo collegamento al corso è direttamente verificato.

## 17. Audio e risorse

Apri `audio/AudioManager.java`, `resources/ResourceManager.java`.
Leggi `getInstance`, `play`, `playClip`, `applyVolume`, poi `getSprite` e caricamento mappe.
Prima: Singleton, Map, I/O, lambda e finally. Devi distinguere stream dei dati audio e
Stream delle collezioni. Spiega perché la Clip vive oltre il blocco che legge il file e
viene chiusa dal listener STOP, oppure dal finally in caso di fallimento.
Domanda: «Che succede se non c'è una linea audio disponibile?» Si segnala l'errore e il gioco prosegue.
Java Sound è API aggiuntiva; approfondimento delle sole classi utilizzate.

## 18. Ripetizione e simulazione orale

Apri `test/GameRegressionTest.java`, `test/StartupSmokeTest.java` e
[REPORT_REFACTORING.md](REPORT_REFACTORING.md).
Prima: tutte le tappe precedenti. Esegui `tools/build.ps1 -Test -Javadoc` dalla root.
Racconta in cinque minuti avvio, un comando, un tick, un danno, un acquisto e un salvataggio.
Poi rispondi senza leggere: perché MVC, perché Observer, perché Strategy, differenza
Simple Factory/Factory Method, stato immutabile dello snapshot, fallimenti di I/O e limite
delle prove automatiche. Individua una modifica possibile e le classi coinvolte.
Approfondimento richiesto: saper ragionare sul codice, non ricordare tutte le coordinate.

Per una prova pratica completa: crea un profilo temporaneo, scegli avatar, attraversa
le otto stanze e il negozio, raccogli rupie/item, apri le quattro porte, compra, salva,
riavvia, continua, perdi tutte le vite e infine completa una partita vincente. Verifica
tastiera, ridimensionamento, ogni animazione e ascolto audio sull'hardware dell'esame.
