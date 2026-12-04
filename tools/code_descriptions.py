"""Spiegazioni didattiche dei passaggi non banali, usate da guida e Javadoc."""
import re

DETAILS = {}


def describe(cls, **methods):
    DETAILS.update({cls + '.' + name: text for name, text in methods.items()})


describe('GameController',
    actionPerformed='A ogni evento del Timer misura il tempo trascorso, invia il movimento tenuto premuto e aggiorna il modello. Se il modello richiede la chiusura, ferma il Timer e chiude la finestra.',
    issueMovementCommand='Legge i tasti mantenuti premuti soltanto in PLAYING. Sceglie una direzione con priorità sinistra, destra, su, giù e invia un MoveCommand: non combina movimenti diagonali.',
    keyPressed='Registra il tasto premuto. Evita ripetizioni automatiche della minimappa; N nella selezione profili apre la richiesta del nickname. Per gli altri tasti costruisce e inoltra il comando allo stato attivo.',
    commandForKey='Traduce il codice AWT del tasto in un oggetto Command. Su/giù navigano i menu fuori da PLAYING; Spazio attacca, E interagisce, Invio conferma, P ed Esc gestiscono pausa e ritorno.',
    keyReleased='Rimuove il tasto dall’insieme dei tasti attivi: al tick successivo il movimento relativo non viene più richiesto.',
    keyTyped='Non esegue operazioni: il controller usa gli eventi di pressione e rilascio, non la digitazione di caratteri.')
describe('AbstractObservableModel',
    addObserver='Registra un osservatore non nullo soltanto se non è già presente: la stessa vista riceve una sola notifica per evento.',
    removeObserver='Rimuove l’osservatore dall’elenco; le notifiche successive non lo chiameranno più.',
    notifyObservers='Costruisce un ModelEvent e chiama onModelChanged su una copia dell’elenco. Un osservatore può quindi rimuoversi durante la notifica senza interrompere l’iterazione.')
describe('GameModel',
    registerStates='Associa gli undici nomi di schermata alle rispettive istanze GameState. La mappa permette di cambiare modalità senza costruire lo stato a ogni tick.',
    isRunTimerActive='Fa avanzare il cronometro soltanto durante gioco, conferma porta e apertura porta; lo ferma in pausa, nei menu e dopo la conclusione.',
    toggleMinimap='Inverte la visibilità della minimappa completa e notifica l’evento MINIMAP; non mette in pausa la partita.',
    canContinueGameplayUpdate='Controlla che la partita non sia conclusa, il giocatore esista e sia vivo e lo stato sia PLAYING. Interrompe lo stesso aggiornamento se una fase precedente provoca la morte.',
    updateProjectiles='Aggiorna ogni proiettile. Le palle di fuoco ripristinano la posizione precedente in caso di muro, avviano l’impatto al contatto e possono accendere una casella una sola volta. Gli altri proiettili vengono disattivati dopo muro o danno. Infine rimuove quelli inattivi.',
    igniteFireballTile='Converte il centro della palla di fuoco in riga e colonna. Accende la casella soltanto se è interna alla mappa e non bloccata.',
    updateFireHazards='Fa scorrere la durata delle fiamme, applica danno quando intersecano la hitbox del giocatore e rimuove gli incendi scaduti. L’invulnerabilità è verificata da damagePlayer.',
    collectPickups='Seleziona con Stream le rupie e gli oggetti non ancora raccolti che intersecano il giocatore. Segna ciascun pickup come raccolto prima di assegnarne valuta o effetto, poi aggiunge punteggio e messaggi temporanei.',
    checkExit='Se un passaggio è appena avvenuto, aspetta che il giocatore esca dall’area di tutte le porte per evitare rimbalzi. Altrimenti cerca la prima uscita aperta, intersecata e utilizzabile e avvia il cambio stanza.',
    isExitOpen='Considera aperta un’uscita inizialmente libera oppure una porta il cui identificativo condiviso risulta aperto nei progressi del dungeon.',
    isPlayerOverAnyExit='Cerca un’intersezione fra la hitbox del giocatore e almeno un’uscita della stanza. Serve a rilasciare il blocco contro passaggi ripetuti.',
    canUseExit='Verifica gli eventuali vincoli di nemici sconfitti e chiave disponibile. In caso di rifiuto aggiorna il messaggio, senza effettuare il passaggio.',
    transitionThroughExit='Verifica e risolve stanza e uscita di destinazione, sincronizza i due lati della porta, attiva la stanza e colloca il giocatore presso l’uscita opposta. Mantiene salute e progressi e blocca il ritorno immediato.',
    resolveTargetRoomId='Usa la destinazione esplicita della porta se presente; altrimenti cerca la stanza adiacente nella griglia. Se la topologia non consente il passaggio, restituisce null e spiega il motivo nel messaggio.',
    resolveTargetExit='Cerca l’uscita di destinazione per identificativo esplicito oppure per direzione opposta. Rifiuta configurazioni ambigue o mancanti, così il giocatore non viene collocato su una porta arbitraria.',
    applyRoomTransitionIfAny='Per una destinazione implicita verifica che la stanza risolta sia davvero adiacente nella direzione della porta. Le destinazioni esplicite sono già state validate in fase di caricamento.',
    placePlayerFromTargetExit='Calcola una posizione interna presso la porta di arrivo: centra il corpo sul varco e lo colloca appena oltre il bordo in base alla direzione. Cambia soltanto le coordinate del giocatore.',
    moveEntityWithCollision='Propone lo spostamento sui due assi, controllando confini, caselle e corpi che bloccano il movimento. Applica soltanto le coordinate consentite e restituisce se l’entità si è effettivamente spostata.',
    calculateTimeBonus='Arrotonda il tempo di partita al secondo superiore e sottrae cinque punti per secondo da 3000, senza scendere sotto zero. Il risultato viene assegnato una sola volta alla vittoria.',
    directionFromProjectileToPlayer='Ricava la direzione prevalente della velocità del proiettile e ne prende l’opposta: è il lato da cui arriva il colpo, necessario alla parata frontale.',
    handlePlayerDeath='Riproduce il suono di sconfitta, consuma una vita e registra la sconfitta definitiva solo se non restano vite. In entrambi i casi attiva GAME_OVER.',
    continueSelectedSavedGame='Seleziona il profilo associato alla riga di Continua e tenta il caricamento. Se il caricamento fallisce, ripristina il profilo precedentemente selezionato.',
    createRunSave='Copia lo stato stabile di giocatore, nove stanze, nemici, pickup, porte, visite e offerte in un RunSave. Ordina gli identificativi delle stanze per rendere stabile la scrittura. Non include componenti grafici né effetti transitori.',
    restoreRunAfterValidation='Ricostruisce un dungeon, un giocatore e un negozio separati dalla sessione corrente. Valida stanze, porte, direzioni, inventario e posizione; soltanto dopo tutti i controlli sostituisce i campi del modello e torna a PLAYING.',
    restoreRoom='Confronta numero e tipo degli elementi con la mappa corrente, ripristina nemici e pickup raccolti e il completamento. Rifiuta dati incompatibili e azzera proiettili e fiamme temporanee.',
    clearPendingDoor='Azzera gli identificativi della porta in attesa di conferma. Evita che una conferma successiva agisca su una richiesta precedente.',
    placePlayerAtLevelStart='Ripristina salute e posizione iniziale nella stanza corrente. Se la posizione è occupata cerca una casella interna sicura, poi aggiorna la direzione. Serve alla ripresa dopo la morte.',
    getDoorOpeningFrame='Divide i 420 millisecondi di apertura in tre fotogrammi e limita il risultato a 0, 1 o 2 per selezionare lo sprite corretto.')
describe('MageRangedBehavior',
    update='Avanza i contatori e gestisce prima le animazioni speciali già avviate. In stato normale dà precedenza al tiro scaduto, poi al teletrasporto, poi al movimento. Il contatto fisico può danneggiare il giocatore.',
    chooseMovementDirection='Sceglie allontanamento sotto la distanza minima, avvicinamento oltre la massima e una direzione laterale casuale nella fascia preferita.',
    moveMage='Tenta uno spostamento con collisioni nella direzione scelta. Aggiorna animazione e orientamento se riesce; se trova un ostacolo sceglie un asse perpendicolare e anticipa la decisione successiva.',
    perpendicularDirection='Restituisce casualmente una delle due direzioni sull’asse perpendicolare a quello bloccato, per tentare di aggirare l’ostacolo.',
    releaseFireball='Calcola il punto di partenza davanti al mago e acquisisce la posizione attuale del giocatore come destinazione fissa. Crea una FireballProjectile e la aggiunge alla stanza: il tiro non insegue il bersaglio.',
    chooseOppositeTeleportTarget='Prova al massimo 48 caselle interne casuali sul lato opposto della stanza. Scarta muri, destinazioni troppo vicine al giocatore e nemici bloccanti; conserva le coordinate della prima destinazione valida.',
    cardinalDirection='Sceglie l’asse con distanza assoluta maggiore e restituisce la direzione cardinale verso il bersaglio; a parità preferisce l’asse verticale.')
describe('ReaperBehavior',
    update='Memorizza il punto di pattuglia al primo aggiornamento. Durante l’attacco controlla una sola volta il fotogramma di impatto; altrimenti cerca il giocatore vicino, pattuglia fuori portata o insegue provando prima l’asse più distante e poi deviazioni locali.',
    roam='Pattuglia orizzontalmente entro tre caselle dal punto iniziale. Inverte direzione al limite della zona o quando incontra un ostacolo.',
    move='Delega lo spostamento al controllo collisioni del modello e, soltanto se riesce, aggiorna direzione e indicatore di movimento del nemico.',
    nextDirection='Ruota i tentativi in senso orario: su, destra, giù, sinistra. Serve a non insistere sempre contro lo stesso ostacolo.',
    meleeDirection='Costruisce quattro rettangoli di portata attorno al corpo del nemico e restituisce il lato che interseca la hitbox del giocatore; restituisce NONE se non è vicino.')
describe('Enemy',
    startAttack='Avvia un attacco solo se non è già in corso e il cooldown è terminato; azzera il tempo dell’animazione e il flag del controllo danno.',
    getAttackFrame='Converte il tempo dell’attacco in uno dei sette fotogrammi, limitandolo all’ultimo. Fuori dall’attacco restituisce zero.')
describe('MageEnemy',
    advanceVisualClock='Somma il tempo non negativo al contatore della fase visiva corrente.',
    beginRangedAttack='Orienta il mago, ferma il movimento e attiva ATTACK azzerando il contatore e il flag di rilascio della palla di fuoco.',
    shouldReleaseFireball='Restituisce true nella fase ATTACK dopo 270 millisecondi, solo finché la palla di fuoco non è stata già rilasciata.',
    markFireballReleased='Segna il tiro come effettuato: i tick successivi della stessa animazione non generano altre palle di fuoco.',
    beginTeleportOut='Ferma il movimento e avvia la fase di scomparsa con contatore azzerato.',
    beginTeleportIn='Avvia la fase di ricomparsa con contatore azzerato dopo lo spostamento del mago.',
    finishSpecialAnimation='Riporta il mago alla fase NORMAL e azzera contatore e flag del tiro.',
    isTargetable='Permette di colpire soltanto un mago vivo che non stia scomparendo o ricomparendo.',
    blocksMovement='Usa la stessa condizione di bersagliabilità: durante il teletrasporto il mago non costituisce un ostacolo.')
describe('FireballProjectile',
    update='Durante il volo conserva la posizione precedente, avanza verso il punto acquisito e avvia l’impatto all’arrivo o dopo tre secondi. Durante l’impatto conta i quattro fotogrammi e disattiva il proiettile al termine.',
    startImpact='Attiva una sola volta l’esplosione, azzera il relativo contatore e prepara una richiesta di incendio da consumare nel modello.',
    getTravelFrame='Alterna quattro fotogrammi di volo usando intervalli da 80 millisecondi.',
    getImpactFrame='Converte il tempo di impatto in quattro fotogrammi da 65 millisecondi, senza superare il fotogramma 3.',
    velocityX='Normalizza la distanza verso il bersaglio e restituisce la componente orizzontale della velocità di modulo 2,6. Il denominatore non scende sotto uno.',
    velocityY='Normalizza la distanza verso il bersaglio e restituisce la componente verticale della velocità di modulo 2,6. Il denominatore non scende sotto uno.')
describe('FireHazard',
    update='Sottrae il tempo non negativo alla durata residua e lo aggiunge al contatore di animazione.',
    refresh='Rinnova l’incendio a sei secondi e fa ripartire l’animazione dalla prima fase.',
    getFrame='Divide l’incendio in tre fasi da due secondi e alterna due fotogrammi per fase ogni 500 millisecondi.',
    getBounds='Costruisce il rettangolo di una casella 32x32 nella posizione dell’incendio, per verificare il danno da contatto.',
    getX='Converte la colonna dell’incendio nella coordinata orizzontale del mondo.',
    getY='Converte la riga dell’incendio nella coordinata verticale del mondo.')
describe('LevelManager',
    getLevelById='Normalizza l’identificativo, recupera la stanza già caricata e le applica i progressi condivisi delle porte. Non ricrea nemici o pickup.',
    getCurrentLevel='Restituisce la stanza associata all’identificativo corrente, aggiornandone le aperture condivise.',
    findRoomPosition='Cerca le coordinate della stanza nella topologia; restituisce un Optional vuoto quando il dungeon non è disponibile o la stanza non esiste.',
    getDeclaredRooms='Restituisce gli identificativi dichiarati dalla griglia oppure un insieme vuoto se non è stato caricato un dungeon.',
    getRoomNeighbors='Ricava i vicini dalle vere uscite ROOM: usa il target esplicito oppure l’adiacenza geometrica. Non considera automaticamente collegate due celle confinanti.',
    resolveAdjacentRoom='Chiede alla topologia la stanza adiacente alla posizione corrente nella direzione richiesta, senza spostare il giocatore.',
    setCurrentRoom='Normalizza l’identificativo e, se la topologia accetta lo spostamento, aggiorna la stanza corrente e la segna come visitata.',
    loadDungeonLayout='Legge dungeon.properties, verifica griglia 3x4, coordinate e unicità delle stanze e costruisce DungeonLayout con la posizione iniziale. Gli errori interrompono il caricamento con un messaggio contestuale.',
    parseRequiredInt='Richiede una proprietà non vuota e la converte in intero, indicando la chiave mancante o errata.',
    parseInt='Converte una stringa in intero e traduce l’errore numerico in un errore di configurazione contestuale.',
    validateRoomFileExists='Verifica la leggibilità del file di mappa tramite ResourceManager durante la costruzione della topologia.',
    applyDungeonProgress='Applica alla stanza non nulla le aperture registrate nell’unico DungeonProgress condiviso, poi restituisce la stessa istanza.')
describe('DungeonLayout',
    deltaRow='Ricava lo spostamento verticale di griglia dalla direzione, usando zero quando la direzione non è disponibile.',
    deltaColumn='Ricava lo spostamento orizzontale di griglia dalla direzione, usando zero quando la direzione non è disponibile.')
describe('DungeonValidator',
    validate='Controlla forma della griglia, nove stanze e tre celle vuote, dimensioni delle mappe e configurazioni delle uscite. Conclude verificando la reciprocità dei collegamenti.',
    validateGrid='Richiede una griglia 3x4 e una cella iniziale contenente una stanza.',
    validateRoomTopologyAndExits='Confronta le porte logiche della mappa con le properties, legge i campi richiesti e valida direzione, blocco e destinazione di ogni uscita.',
    validateMapDimensions='Richiede esattamente undici righe di sedici caratteri, segnalando la stanza e la riga errate.',
    validateLockedDoor='Per un marker D richiede chiave, identificativo condiviso e identificativo visivo: una porta bloccata deve poter essere riconosciuta su entrambi i lati.',
    validateRoomTarget='Controlla che un target esplicito appartenga alla griglia oppure che esista una stanza adiacente nella direzione implicita. targetExit richiede anche un target esplicito.',
    validateReciprocalRoomExits='Costruisce le stanze configurate e, per ogni uscita, cerca un’uscita di ritorno nella destinazione con direzione opposta e stato porta coerente.',
    findReciprocalExit='Cerca nella destinazione un’uscita ROOM di direzione opposta che torni alla stanza sorgente. Se non la trova interrompe la validazione.',
    validateReciprocalDoorState='Verifica che i due lati siano entrambi liberi o entrambi bloccati e, per le porte bloccate, condividano lo stesso doorStateId.',
    resolveTargetRoomId='Risolve il target esplicito dell’uscita oppure la stanza adiacente alla sorgente indicata; non cambia la stanza attiva.',
    collectExitCoordinates='Scorre le righe della mappa e raccoglie le coordinate dei simboli X e D.',
    countLogicalExitGroups='Conta i gruppi di marker contigui: più caselle consecutive possono rappresentare una sola porta.',
    clusterAdjacentLocations='Costruisce gruppi connessi di coordinate adiacenti. Ogni volta che aggiunge una coordinata ricomincia la ricerca per includere le nuove adiacenze.',
    isAdjacentToAny='Verifica se la coordinata candidata è adiacente ad almeno una coordinata del gruppo.',
    adjacentCoordinates='Legge due coppie riga.colonna e controlla distanza uno sullo stesso asse.',
    markerAt='Legge il carattere della mappa corrispondente alla coordinata riga.colonna.',
    findConfiguredKeyForLocation='Trova il gruppo della coordinata e restituisce un marker dello stesso gruppo che abbia properties: la configurazione può comparire su un solo tassello della porta.')
describe('ExitPropertiesParser',
    groupByLocation='Raggruppa le chiavi exit.riga.colonna.campo per posizione. Controlla il formato e converte riga e colonna in interi prima di memorizzare il valore ripulito.',
    required='Legge un campo obbligatorio della porta e segnala chiave e stanza se manca.',
    valueOrDefault='Restituisce il valore ripulito del campo oppure il valore predefinito se manca o contiene soltanto spazi.',
    parseDirection='Converte il testo in Direction senza dipendere da maiuscole e minuscole e segnala gli identificativi sconosciuti.',
    parseExitType='Converte il testo nel tipo di uscita supportato e segnala valori non riconosciuti.',
    parseCoordinate='Converte una coordinata in intero aggiungendo all’errore la chiave di configurazione e il nome della coordinata.',
    locationKey='Costruisce la chiave riga.colonna usata per raggruppare i campi di una porta.')
describe('LevelFactory',
    validate='Verifica che la mappa della stanza abbia undici righe di sedici caratteri prima di leggere i simboli.',
    buildConfiguredExits='Raggruppa i marker X e D contigui, associa le properties a ogni porta e costruisce LevelExit. Valida i campi obbligatori e calcola il rettangolo complessivo del varco.',
    findConfiguredKeyForGroup='Cerca nel gruppo il marker su cui sono state dichiarate le properties della porta.',
    clusterAdjacentExitMarkers='Raggruppa i marker contigui in porte logiche, espandendo ogni gruppo fino a esaurire le adiacenze.',
    isAdjacentToAny='Controlla se il marker candidato confina con almeno un marker già nel gruppo.',
    sameExitLine='Verifica che due marker abbiano la stessa riga e colonne consecutive oppure la stessa colonna e righe consecutive.',
    unionBounds='Calcola i minimi e massimi delle coordinate di tutti i marker e costruisce il rettangolo che li comprende.',
    isBlank='Restituisce true per una stringa nulla o contenente soltanto spazi.',
    defaultVisualId='Associa alla direzione della porta l’identificativo grafico north, south, west o east; restituisce null per NONE.')
describe('RoomSpriteResolver',
    extractOpenDirections='Legge le direzioni presenti nel suffisso _open_ del nome dello sprite e le raccoglie in un EnumSet, ignorando token non riconosciuti e ripetizioni.',
    parseDirection='Traduce i token up, right, down e left del nome immagine nelle direzioni del gioco; ignora i token sconosciuti.')
describe('DungeonProgress',
    openDoor='Registra l’identificativo non vuoto della porta nell’insieme condiviso delle aperture; ripetere l’operazione non consuma altre chiavi.')
describe('FileRunSaveRepository',
    loadActive='Legge il file properties del profilo, decodifica e controlla l’identità del proprietario. Restituisce Optional vuoto se il file manca; un file presente ma non valido produce RunSaveException.',
    save='Conta i salvataggi per rispettare il limite di dieci, scrive un file temporaneo completo e poi sostituisce quello del profilo. La sovrascrittura non usa un posto aggiuntivo; il finally tenta di rimuovere il temporaneo.',
    delete='Elimina il salvataggio del profilo se presente, segnalando un errore di I/O con RunSaveException.',
    savePath='Converte in esadecimale i byte UTF-8 del nickname normalizzato. Il nome del file non contiene quindi separatori di percorso forniti dal giocatore.',
    encode='Converte lo snapshot in chiavi properties per profilo, giocatore, porte, visite, stanze e offerte. Gli indici e i conteggi permettono la lettura successiva delle collezioni.',
    writePlayer='Scrive coordinate, statistiche, direzione, equipaggiamento, timer e inventario del giocatore nelle properties.',
    writeStrings='Scrive il numero di elementi dell’insieme e ogni stringa sotto una chiave indicizzata.',
    writeBooleans='Scrive il numero di indicatori e i relativi valori true/false con prefisso e indice.',
    decode='Ricostruisce lo snapshot dalle properties. Rifiuta partite concluse e stanze duplicate; riconosce il vecchio nome PatrolEnemy come ReaperEnemy e gestisce l’avatar assente dei salvataggi precedenti.',
    readPlayer='Legge inventario e statistiche, rifiutando quantità non positive e chiavi duplicate, poi costruisce un PlayerData validato.',
    readStrings='Ricostruisce un insieme da conteggio e chiavi indicizzate; rifiuta duplicati e campi mancanti.',
    readBooleans='Ricostruisce la lista dei flag di raccolta a partire dal conteggio e dai valori indicizzati.',
    required='Legge una proprietà e richiede che il testo sia presente e non vuoto.',
    requireText='Rifiuta un campo assente o vuoto e restituisce il testo ripulito, includendo il nome del campo nell’errore.',
    count='Legge un conteggio intero e lo limita all’intervallo 0-10000, per non costruire collezioni di dimensione arbitraria da un file errato.',
    integer='Legge un intero obbligatorio e trasforma un formato numerico errato in RunSaveException.',
    longValue='Legge un long obbligatorio, usato per i tempi che non devono essere limitati alla capacità di un int.',
    decimal='Legge un double obbligatorio e rifiuta anche NaN e infinito, che renderebbero inutilizzabili le collisioni.',
    bool='Accetta soltanto true e false, senza distinzione di maiuscole: un valore errato non diventa silenziosamente false.')
for cls, noun in [('FileProfileRepository', 'profili'), ('FileLeaderboardRepository', 'risultati')]:
    describe(cls, **{
        'loadProfiles' if noun == 'profili' else 'loadEntries': f'Legge le righe UTF-8 dei {noun}. Salta righe vuote e segnala quelle non valide, mantenendo i dati leggibili. Se il file non esiste o non è leggibile restituisce una lista vuota.',
        'saveProfiles' if noun == 'profili' else 'saveEntries': f'Crea la cartella del file e scrive una riga per ciascuno dei {noun}. Segnala un fallimento di scrittura con IllegalStateException senza nasconderlo al chiamante.'})
describe('Profile',
    parseNonNegativeInt='Converte una statistica in intero e rifiuta numeri negativi o testo non numerico, indicando il campo coinvolto.',
    normalizeAvatar='Usa foglia come identificativo storico predefinito per un avatar nullo o vuoto; altrimenti rimuove gli spazi esterni.',
    escape='Sostituisce il separatore verticale e gli a capo per mantenere ciascun profilo su una sola riga del file.',
    unescape='Ripristina il separatore verticale codificato come %7C durante la lettura della riga.')
describe('ScoreEntry',
    parseInt='Converte il campo numerico della riga classifica e aggiunge il nome del campo all’eventuale errore.',
    escape='Codifica il separatore verticale e rimuove gli a capo per conservare il formato a righe della classifica.',
    unescape='Ripristina il separatore verticale %7C contenuto nel nickname o nell’avatar.')
describe('ProfileManager',
    sanitizeNickname='Rimuove gli spazi esterni, usa Link per un nome nullo o vuoto e limita il nickname a sedici caratteri.')
describe('RunSave',
    requireText='Richiede un identificativo non nullo e non vuoto e restituisce il testo senza spazi esterni.')
describe('ResourceManager',
    getInstance='Restituisce l’unica istanza creata dalla classe, condividendo le cache fra tutti i componenti.',
    getSprite='Cerca l’immagine per chiave logica nella cache; al primo accesso carica il PNG oppure il ripiego direzionale.',
    loadLevelBackground='Carica lo sfondo base della stanza e segnala esplicitamente un errore se manca.',
    loadLevelPropertiesForRoom='Normalizza l’identificativo della stanza e legge il relativo file properties nella cartella delle mappe.',
    loadDungeonProperties='Legge la configurazione della griglia dell’unico dungeon level1.',
    loadProperties='Apre un Reader UTF-8 con try-with-resources e carica le coppie chiave/valore in Properties. Traduce l’errore I/O in un errore contestuale di caricamento.',
    normalizeRoomId='Rimuove gli spazi e normalizza in minuscolo l’identificativo. Richiede il formato level1_rN_cN per impedire percorsi arbitrari e nomi incoerenti.',
    resolveRoomSpritePath='Accetta soltanto nomi stanza e varianti delle porte conformi al formato previsto, poi costruisce il percorso del PNG.',
    loadSpriteOrFallback='Tenta il PNG richiesto, poi un ripiego del giocatore. Se manca anche il ripiego segnala il percorso e restituisce un’immagine trasparente di un pixel.',
    loadPlayerDirectionalFallback='Per uno sprite del giocatore mancante prova prima animazione e direzione richieste, poi fotogrammi base e direzioni alternative. Mantiene il gioco disegnabile anche con una variante opzionale assente.',
    isNumericFrame='Riconosce una singola cifra da 0 a 9 come indice di fotogramma.',
    isMovementFrame='Riconosce i due indici 0 e 1 usati dall’animazione di movimento.',
    directionOrderFor='Costruisce l’ordine dei tentativi direzionali dando priorità alla direzione richiesta e poi alle pose di ripiego.',
    loadImageOrNull='Legge un’immagine solo se il percorso è un file regolare; restituisce null per risorsa assente o errore di lettura, segnalando l’errore I/O.')
describe('AudioManager',
    getInstance='Restituisce l’unico gestore audio creato all’inizializzazione della classe.',
    playClip='Acquisisce una Clip, carica il campione e applica il volume. Il listener STOP chiude la linea al termine; il finally la chiude anche se caricamento o avvio falliscono.')
describe('GameView',
    onModelChanged='Richiede repaint al pannello quando riceve un evento Observer. Swing pianifica il disegno sull’EDT; la vista non esegue regole del gioco.')
describe('GameRegressionTest',
    main='Crea archivi temporanei ed esegue gli scenari di regressione; un’asserzione fallita interrompe il processo. Stampa il numero dei controlli effettivamente completati.',
    newModel='Costruisce una sessione con risorse reali e repository in una nuova sottocartella temporanea, evitando scritture sui dati del giocatore.',
    check='Conta un controllo e lancia AssertionError se la condizione non è vera: i test non dipendono dall’opzione JVM -ea.',
    menusAndObserver='Verifica menu, notifiche senza duplicati, creazione del profilo, scelta avatar, minimappa e arresto del cronometro in pausa.',
    dungeon='Verifica conteggi delle mappe, tipologie dei nemici, movimento, limiti della stanza e apertura condivisa delle porte.',
    itemsAndShop='Verifica gli effetti dei sei item, parata frontale e acquisto con saldo insufficiente, pagamento riuscito e rifiuto di un secondo acquisto.',
    combatAndContinue='Simula tre morti, ripresa con vite residue e registrazione unica della sconfitta; controlla impatto e accensione unica della palla di fuoco e scadenza delle fiamme.',
    attacksPickupsAndDoors='Verifica danno disarmato e cooldown, raccolta unica della rupia, consumo chiave con apertura animata e passaggio di stanza senza cura implicita.',
    saves='Esegue il round-trip di una partita e di un profilo su file temporanei, verifica il menu Continua, il rifiuto di un file corrotto e la cancellazione del salvataggio.',
    existingSavesCompatibility='Legge i salvataggi originali senza modificarli e tenta il ripristino su copie in repository temporanei. Stampa se sono compatibili con le mappe e controlla che un rifiuto non sostituisca parzialmente la sessione.',
    victoryAndLeaderboard='Sconfigge i nemici di tutte le stanze e controlla vittoria, bonus, statistiche, ordinamento Stream e avatar dei risultati.',
    resourcesAndRendering='Decodifica tutti i PNG e WAV e disegna nove schermate in immagini riproducibili. Verifica il caricamento dei dati multimediali; non sostituisce l’ascolto o una partita completa.')
describe('StartupSmokeTest',
    main='Invoca il vero JZelda.main, attende una barriera sull’EDT, controlla che esista una finestra visibile e la chiude. Termina il processo di test per non lasciare attivo il Timer.')

DRAW_NAMES = {
    'drawBackground': 'il fondo uniforme del pannello', 'drawHud': 'nickname, stato, stanza, punteggio, salute, vite e inventario nell’HUD',
    'drawHearts': 'i simboli della salute usando forme semplici', 'drawLevel': 'lo sfondo della stanza e gli overlay delle porte',
    'drawDoorOverlays': 'le varianti grafiche delle porte secondo stato logico e fotogramma di apertura',
    'drawEntities': 'gli oggetti scenici, i pickup, i nemici, i proiettili e il giocatore nell’ordine di sovrapposizione',
    'drawRoomObjects': 'mercante, fuochi scenici e offerte con i rispettivi prezzi',
    'drawSprite': 'un’immagine centrata e scalata nella posizione richiesta', 'drawRupee': 'la rupia con dimensione grafica distinta dalla hitbox',
    'drawProjectile': 'il proiettile, delegando alla rappresentazione speciale per la palla di fuoco',
    'drawMageFireball': 'la palla di fuoco ruotata verso la traiettoria oppure il fotogramma di impatto',
    'drawFireHazard': 'la fiamma usando il fotogramma calcolato dal modello',
    'drawEnemy': 'il nemico secondo tipo, orientamento, movimento e attacco',
    'drawMageEnemy': 'il mago nella fase normale, di attacco o di teletrasporto',
    'drawPlayer': 'il giocatore scegliendo posa, attacco, scudo e lampeggio di invulnerabilità',
    'drawPlayerSprite': 'lo sprite del giocatore tenendo allineato il corpo anche nei canvas di attacco più grandi',
    'drawUnarmedAttackSprite': 'l’attacco disarmato compensando il punto di ancoraggio del corpo',
    'drawEffects': 'i testi temporanei, facendoli salire in proporzione alla durata trascorsa',
    'drawBottomMessage': 'il messaggio temporaneo in basso, soltanto durante PLAYING',
    'drawOverlays': 'il menu o la minimappa appropriati allo stato del modello',
    'drawVictorySummary': 'tempo, bonus e punteggio finale della vittoria',
    'drawCenteredString': 'una stringa centrata orizzontalmente misurandone la larghezza con FontMetrics',
    'drawDim': 'un rettangolo semitrasparente che attenua il mondo dietro un menu',
    'drawMenu': 'titolo, sottotitolo e opzioni, evidenziando la selezione corrente',
    'drawBox': 'il riquadro di sfondo e il bordo del menu',
    'drawProfileStats': 'le statistiche del profilo selezionato e il totale delle partite',
    'drawLeaderboard': 'i primi dieci risultati con avatar, punteggio e vittoria o sconfitta',
    'drawCenteredTitle': 'un titolo e un sottotitolo nel riquadro centrale',
    'drawMinimapConnections': 'i collegamenti fra stanze rivelate, usando un insieme per non disegnare due volte la stessa coppia',
    'drawVisitedMinimapRoom': 'la miniatura della stanza visitata, con ripiego allo sfondo base o al simbolo di risorsa mancante',
    'drawRevealedMinimapRoom': 'una stanza rivelata ma non visitata con il simbolo interrogativo',
    'drawCenteredMinimapSymbol': 'un simbolo centrato nella cella, ripristinando il font precedente dopo il disegno',
    'drawCurrentRoomTriangle': 'il triangolo della stanza corrente con bordo scuro e riempimento dorato',
}
for name, subject in DRAW_NAMES.items():
    DETAILS['GamePanel.' + name] = 'Disegna ' + subject + '. Legge il modello senza modificare le regole o lo stato della partita.'
describe('GamePanel',
    paintComponent='Swing richiama questo metodo quando il pannello va ridisegnato. Crea una copia di Graphics2D, riempie lo sfondo, calcola una scala uniforme e centra le coordinate logiche; disegna HUD, mondo e overlay, poi rilascia la copia con dispose.',
    estimateAttackBodyPivotX='Stima l’ancoraggio orizzontale del corpo nel canvas dell’attacco, tenendo conto della direzione, per evitare salti visivi fra i fotogrammi.',
    computeUniformAttackDrawSize='Calcola le dimensioni di disegno dello sprite di attacco mantenendo proporzioni e scala del corpo.',
    isSwordAttackSprite='Riconosce dal nome dello sprite se si tratta dell’animazione di attacco con spada.',
    isUnarmedAttackSprite='Riconosce dal nome dello sprite se si tratta dell’animazione di attacco disarmato.',
    playerSpriteKey='Costruisce la chiave dell’immagine del giocatore dando precedenza all’attacco, poi allo scudo e infine al movimento.',
    unarmedAttackFrame='Sceglie il primo o il secondo fotogramma disarmato a seconda che sia trascorsa metà della durata di attacco.',
    movementFrameFor='Confronta le coordinate del giocatore con quelle dell’ultimo disegno. Aggiorna il fotogramma solo se si è mosso, mantenendo l’ultima posa quando resta fermo. Modifica soltanto una cache visiva.',
    directionKey='Converte una direzione logica nella parola usata dai nomi degli sprite; usa down come posa di ripiego.',
    swordAttackFrame='Divide il tempo trascorso nell’attacco in intervalli da 52 millisecondi e limita il fotogramma al quinto disponibile.',
    toScreenX='Converte una coordinata orizzontale del mondo in pixel logici del pannello tramite troncamento a intero.',
    toScreenY='Aggiunge l’altezza dell’HUD alla coordinata verticale del mondo per ottenere il punto di disegno.',
    formatElapsedTime='Converte i millisecondi non negativi in minuti e secondi, usando due cifre per i secondi.',
    formatInventory='Trasforma le voci dell’inventario in testo leggibile per l’HUD, senza consumare oggetti.',
    avatarSprite='Associa l’identificativo dell’avatar alla chiave della corrispondente immagine; usa Link come ripiego.')

PARAMS = {
    'model': 'modello su cui opera il componente', 'event': 'evento ricevuto dal sistema di notifica',
    'command': 'comando da interpretare nello stato corrente', 'deltaMs': 'tempo trascorso in millisecondi',
    'durationMs': 'durata in millisecondi', 'x': 'coordinata orizzontale in pixel del mondo',
    'y': 'coordinata verticale in pixel del mondo', 'dx': 'spostamento orizzontale', 'dy': 'spostamento verticale',
    'g': 'contesto Java 2D usato per disegnare', 'graphics': 'contesto grafico ricevuto da Swing',
    'roomId': 'identificativo della stanza', 'profileId': 'nickname che identifica il profilo',
    'nickname': 'nome del profilo', 'avatar': 'identificativo dell’immagine del profilo',
    'file': 'percorso del file persistente', 'directory': 'cartella dei salvataggi',
    'services': 'servizi condivisi già costruiti dal punto di avvio', 'repository': 'archivio delegato alla lettura e scrittura',
    'resources': 'gestore delle mappe, configurazioni e immagini', 'audio': 'gestore dei campioni audio',
    'profileManager': 'gestore dei profili e della selezione corrente', 'leaderboard': 'classifica persistente',
    'runSaveRepository': 'archivio delle partite attive', 'amount': 'quantità da applicare',
    'direction': 'direzione cardinale dell’operazione', 'sourceDirection': 'lato da cui arriva il danno; null per danno senza direzione',
    'enemy': 'nemico da aggiornare o controllare', 'player': 'giocatore coinvolto nel calcolo',
    'save': 'snapshot stabile della partita', 'level': 'stanza su cui eseguire il controllo',
    'code': 'simbolo della mappa o codice del tasto, secondo il chiamante', 'key': 'chiave logica del dato richiesto',
    'text': 'testo da conservare o rappresentare', 'message': 'messaggio associato all’operazione',
    'health': 'salute attuale', 'score': 'punteggio non negativo', 'limit': 'numero massimo di risultati',
    'row': 'indice della riga, a partire da zero', 'column': 'indice della colonna, a partire da zero',
    'col': 'indice della colonna, a partire da zero', 'tileRow': 'riga della casella', 'tileColumn': 'colonna della casella',
    'width': 'larghezza in pixel', 'height': 'altezza in pixel', 'type': 'tipo logico richiesto',
    'reason': 'messaggio che descrive la causa del danno', 'index': 'posizione dell’elemento nell’elenco',
    'slotIndex': 'indice dell’offerta da acquistare', 'delta': 'numero di posizioni di cui spostare la selezione',
    'reach': 'lunghezza della fascia davanti alla hitbox', 'args': 'argomenti della riga di comando; non usati dal gioco',
    'audioIn': 'stream del campione audio già aperto', 'clip': 'linea Java Sound da configurare',
    'filename': 'nome o percorso della risorsa da leggere', 'observer': 'destinatario degli eventi del modello',
    'behavior': 'strategia delegata all’intelligenza artificiale', 'spriteKey': 'chiave logica dello sprite, senza immagine nel modello',
    'bounds': 'rettangolo nelle coordinate del mondo', 'rectangle': 'rettangolo da controllare per collisioni',
    'rows': 'numero di righe della matrice', 'cols': 'numero di colonne della matrice',
    'properties': 'coppie chiave/valore lette dal file', 'p': 'properties in cui leggere o scrivere i dati',
    'prefix': 'prefisso delle chiavi del gruppo di dati', 'value': 'valore da convertire o verificare',
    'values': 'valori del gruppo di dati', 'field': 'nome del campo usato nei messaggi di errore',
    'fieldName': 'nome del campo usato nei messaggi di errore', 'context': 'stanza o chiave da citare nell’errore',
}

PARAMS.update({
    'checks': 'numero di asserzioni eseguite dal programma di regressione',
    'condition': 'condizione che il test richiede vera',
    'alive': 'indicatore di attività dell’entità', 'animation': 'suffisso che identifica animazione e fotogramma',
    'attackCooldownMs': 'attesa residua prima del prossimo attacco, in millisecondi',
    'baseRoomId': 'identificativo della stanza senza suffisso delle porte',
    'baselineY': 'coordinata verticale della linea di base del testo', 'blocked': 'indicatore di ostacolo o direzione bloccata',
    'bodyTopY': 'coordinata superiore del corpo disegnato', 'candidate': 'elemento candidato da confrontare con il gruppo',
    'candidateX': 'coordinata orizzontale proposta', 'candidateY': 'coordinata verticale proposta',
    'cause': 'eccezione originale che ha causato il fallimento', 'cellHeight': 'altezza della cella della minimappa',
    'cellWidth': 'larghezza della cella della minimappa', 'centerX': 'coordinata orizzontale del centro',
    'centerY': 'coordinata verticale del centro', 'centers': 'centri delle celle della minimappa per identificativo stanza',
    'collectedItems': 'flag di raccolta degli item nell’ordine della mappa',
    'collectedRupees': 'flag di raccolta delle rupie nell’ordine della mappa', 'columns': 'numero di colonne della matrice',
    'completed': 'indicatore di completamento della stanza', 'contactDamage': 'danno inflitto dal contatto',
    'currentDirection': 'lato della porta nella stanza corrente', 'currentRoomId': 'identificativo della stanza attiva',
    'currentSpriteName': 'nome dello sprite con le porte già aperte', 'damage': 'punti salute sottratti dal colpo',
    'dateTime': 'data e ora del risultato', 'defaultValue': 'valore usato quando il dato manca',
    'deltaX': 'distanza orizzontale dal bersaglio', 'deltaY': 'distanza verticale dal bersaglio',
    'destinationDirection': 'lato della porta nella stanza di destinazione', 'destinationRoomId': 'identificativo della stanza di destinazione',
    'distance': 'distanza euclidea dal bersaglio', 'doorStateId': 'identificativo logico condiviso dai due lati della porta',
    'dungeonId': 'identificativo del dungeon', 'effectName': 'nome del campione WAV nella cartella audio',
    'elapsedMs': 'tempo già trascorso in millisecondi', 'enemies': 'nemici della stanza nell’ordine della mappa',
    'entity': 'entità su cui verificare movimento e collisioni', 'entries': 'risultati della classifica da conservare',
    'exit': 'uscita della stanza da esaminare', 'exitId': 'identificativo locale dell’uscita', 'exits': 'uscite configurate della stanza',
    'feetY': 'coordinata verticale di ancoraggio ai piedi dello sprite', 'fireball': 'palla di fuoco che ha prodotto l’impatto',
    'frameClockMs': 'tempo dell’animazione ordinaria in millisecondi', 'fullscreen': 'scelta del riquadro del menu nel layout',
    'group': 'marker o coordinate appartenenti alla stessa porta', 'grouped': 'campi delle uscite raggruppati per coordinate',
    'groupedProperties': 'proprietà delle porte raggruppate per coordinate', 'h': 'altezza del riquadro',
    'hazard': 'incendio temporaneo da rappresentare', 'id': 'identificativo logico dell’oggetto',
    'initiallyLocked': 'true se la mappa definisce la porta inizialmente chiusa',
    'inventory': 'quantità degli oggetti posseduti, indicizzate per identificativo',
    'invulnerableMs': 'durata residua dell’immunità ai danni', 'item': 'oggetto raccoglibile o acquistabile',
    'itemDrops': 'oggetti collocati nella stanza', 'itemId': 'identificativo del tipo di item',
    'itemIds': 'identificativi degli item delle offerte da ripristinare', 'label': 'nome del dato usato nei messaggi di errore',
    'layout': 'griglia e posizione iniziale del dungeon', 'left': 'primo elemento del confronto',
    'right': 'secondo elemento del confronto', 'levelFactory': 'factory che costruisce le stanze dalle mappe',
    'levelManager': 'gestore delle stanze e dei progressi condivisi', 'levelReached': 'numero di stanze visitate nella partita',
    'lines': 'righe del file di mappa', 'listener': 'destinatario degli eventi della tastiera',
    'lives': 'vite residue', 'location': 'coordinata riga.colonna del marker',
    'locations': 'coordinate dei marker da raggruppare', 'mage': 'mago la cui strategia viene eseguita',
    'mapColumn': 'colonna del marker nella mappa', 'mapRow': 'riga del marker nella mappa',
    'mapExits': 'marker X e D letti dalla mappa', 'markers': 'marker che compongono il varco',
    'matrix': 'matrice degli identificativi delle stanze', 'maxHealth': 'salute massima raggiunta',
    'maxHeight': 'altezza massima consentita alla miniatura', 'maxWidth': 'larghezza massima consentita alla miniatura',
    'minimapVisible': 'true per minimappa completa, false per quella compatta', 'moving': 'indicatore di movimento per l’animazione',
    'name': 'nome leggibile dell’elemento', 'newlyOpenedDirection': 'lato della porta appena aperta',
    'normalized': 'testo già ripulito e convertito in minuscolo', 'openDirections': 'lati aperti da includere nel nome immagine',
    'openedDoorIds': 'identificativi delle porte aperte', 'openedDoors': 'identificativi delle porte aperte da ripristinare',
    'openingFrame': 'fotogramma 0, 1 o 2 dell’apertura', 'options': 'voci del menu corrente',
    'path': 'percorso della risorsa', 'playX': 'coordinata orizzontale del mondo', 'playY': 'coordinata verticale del mondo',
    'playerBounds': 'hitbox del giocatore nelle coordinate del mondo', 'playerCenterX': 'centro orizzontale del giocatore',
    'price': 'prezzo dell’offerta in rupie', 'prices': 'prezzi delle offerte da ripristinare',
    'profile': 'profilo cui associare la partita', 'profiles': 'elenco dei profili da conservare',
    'progress': 'progressi condivisi delle porte del dungeon', 'projectile': 'proiettile da creare o esaminare',
    'property': 'nome del campo della porta', 'propertyName': 'nome della proprietà richiesta',
    'purchased': 'flag di acquisto o lista dei flag nell’ordine delle offerte', 'raw': 'testo da convertire',
    'rawValue': 'valore testuale della proprietà', 'reciprocalExit': 'uscita di ritorno nella stanza di destinazione',
    'requiresEnemiesDefeated': 'true se il passaggio richiede l’eliminazione dei nemici',
    'requiresKey': 'true se l’uscita richiede una chiave', 'revealedRooms': 'stanze visitate o rivelate da un collegamento',
    'room': 'stanza da aggiornare o ripristinare', 'roomIds': 'matrice o insieme degli identificativi delle stanze',
    'roomObjects': 'oggetti scenici del negozio letti dalla mappa', 'roomShopOffers': 'offerte persistenti del negozio',
    'rooms': 'snapshot delle stanze indicizzati per identificativo', 'root': 'cartella principale delle risorse',
    'rupees': 'saldo del giocatore o elenco dei pickup di rupie, secondo il tipo dichiarato',
    'savedRoom': 'snapshot della stanza da validare e applicare', 'shieldBlocksRemaining': 'parate dello scudo ancora disponibili',
    'size': 'dimensione dello sprite da disegnare', 'source': 'entità o immagine sorgente del calcolo',
    'sourceColumn': 'colonna della stanza sorgente', 'sourceRow': 'riga della stanza sorgente',
    'sourceExit': 'uscita attraverso cui si parte', 'sourceKey': 'chiave originale da citare nell’errore',
    'sourceLevel': 'stanza da cui si parte', 'sourceRoomId': 'identificativo della stanza di partenza',
    'speedBoostMs': 'durata residua del potenziamento di velocità', 'sprite': 'immagine da disegnare',
    'spriteName': 'nome logico dello sprite di stanza', 'startCol': 'colonna della stanza iniziale',
    'startColumn': 'colonna della stanza iniziale', 'startRow': 'riga della stanza iniziale',
    'startX': 'coordinata orizzontale di ingresso nella stanza', 'startY': 'coordinata verticale di ingresso nella stanza',
    'state': 'fase logica o visiva corrente', 'subtitle': 'sottotitolo della schermata',
    'suffixIndex': 'posizione del suffisso _open_ nel nome immagine', 'swordEquipped': 'indicatore della spada equipaggiata',
    'symbol': 'simbolo da centrare nella cella', 'target': 'identificativo della stanza di destinazione',
    'targetExit': 'uscita della stanza di arrivo', 'targetExitId': 'identificativo dell’uscita di arrivo',
    'targetLevel': 'stanza di destinazione già caricata', 'targetLevelId': 'identificativo esplicito della stanza di destinazione',
    'targetRoomId': 'identificativo della stanza di arrivo risolto', 'targetX': 'coordinata orizzontale del bersaglio acquisito',
    'targetY': 'coordinata verticale del bersaglio acquisito', 'tiles': 'matrice delle caselle della stanza',
    'title': 'titolo della schermata', 'token': 'parola del suffisso immagine da convertire in direzione',
    'victory': 'true per vittoria, false per sconfitta', 'view': 'finestra Swing da coordinare',
    'visitedRooms': 'identificativi delle stanze visitate', 'visualId': 'identificativo grafico della porta',
    'w': 'larghezza del riquadro', 'won': 'true se il profilo ha vinto la partita',
    'worldX': 'coordinata orizzontale del mondo', 'worldY': 'coordinata verticale del mondo',
})
for restored_name, original in {
    'AttackCooldownMs': 'attackCooldownMs', 'Completed': 'completed', 'CurrentRoomId': 'currentRoomId',
    'Direction': 'direction', 'Doors': 'openedDoors', 'FrameClockMs': 'frameClockMs', 'Inventory': 'inventory',
    'InvulnerableMs': 'invulnerableMs', 'Lives': 'lives', 'MaxHealth': 'maxHealth', 'Purchased': 'purchased',
    'Rupees': 'rupees', 'ShieldBlocks': 'shieldBlocksRemaining', 'SpeedBoostMs': 'speedBoostMs',
    'SwordEquipped': 'swordEquipped', 'Visited': 'visitedRooms',
}.items():
    PARAMS['restored' + restored_name] = PARAMS[original] + ', da ripristinare dal salvataggio'

PARAMS.update({
    'activeShopContact': 'identificativo dell’offerta attualmente toccata, per non ripetere il tentativo a ogni tick',
    'animationClockMs': 'tempo trascorso nell’animazione in millisecondi',
    'attackAnimationDurationMs': 'durata complessiva dell’attacco corrente del giocatore',
    'attackClockMs': 'tempo trascorso dall’inizio dell’attacco del nemico',
    'attackDamageApplied': 'flag che impedisce un secondo controllo danno nello stesso attacco',
    'attackDirection': 'orientamento fissato all’avvio del colpo del giocatore',
    'attackFlashMs': 'tempo residuo della rappresentazione visiva dell’attacco', 'attacking': 'attacco del nemico in corso',
    'bestScore': 'miglior punteggio delle partite concluse dal profilo', 'bottomMessage': 'messaggio temporaneo in basso',
    'bottomMessageMs': 'durata residua del messaggio in basso', 'collected': 'flag che esclude un pickup già raccolto',
    'currentColumn': 'colonna della stanza corrente nella griglia', 'currentDungeonLayout': 'topologia del dungeon caricato',
    'currentProfile': 'profilo selezionato dal giocatore', 'currentRow': 'riga della stanza corrente nella griglia',
    'currentState': 'oggetto State che riceve aggiornamenti e comandi', 'detourDirection': 'direzione del tentativo locale per aggirare un ostacolo',
    'detourMs': 'durata residua del tentativo di deviazione del Reaper', 'doorOpeningElapsedMs': 'tempo trascorso nell’apertura della porta',
    'dungeonProgress': 'porte aperte, visite e varianti di stanza condivise dalla partita', 'effects': 'testi visivi temporanei prodotti dal modello',
    'entityFactory': 'factory che traduce i simboli nemico della mappa', 'exitRequested': 'richiesta di chiusura che il controller deve eseguire',
    'exitTransitionLocked': 'blocco del passaggio ripetuto finché il giocatore non lascia il varco',
    'finalTimeBonus': 'bonus di velocità assegnato alla vittoria', 'fireHazards': 'incendi temporanei presenti nella stanza',
    'fireballReleased': 'flag che impedisce più tiri nella stessa animazione del mago',
    'gamesLost': 'partite concluse con sconfitta', 'gamesPlayed': 'numero delle partite concluse', 'gamesWon': 'partite concluse con vittoria',
    'ignitionPending': 'richiesta di incendio non ancora consumata dal modello', 'impactClockMs': 'tempo trascorso nell’esplosione',
    'impacting': 'flag della fase di impatto della palla di fuoco', 'initialized': 'flag del primo aggiornamento già eseguito',
    'itemFactory': 'factory dei sei tipi di item', 'lastAttackBounds': 'rettangolo conservato per rappresentare l’ultimo colpo',
    'lastMovementFrame': 'ultima posa di movimento mantenuta nella cache della vista',
    'lastPlayed': 'istante dell’ultima riproduzione per nome file, usato per limitare ripetizioni ravvicinate',
    'lastPlayerX': 'ultima coordinata orizzontale vista durante il disegno', 'lastPlayerY': 'ultima coordinata verticale vista durante il disegno',
    'lastTick': 'istante dell’ultimo evento del Timer', 'lifeMs': 'tempo residuo di attività del proiettile',
    'menuIndex': 'indice della voce selezionata nel menu', 'menuOptions': 'testi delle opzioni della schermata corrente',
    'minimapThumbnailCache': 'miniature indicizzate per nome sprite e dimensioni massime',
    'missingRoomSprites': 'nomi delle varianti mancanti per non ritentare la lettura a ogni disegno',
    'movementDecisionMs': 'attesa residua prima della prossima scelta di movimento del mago',
    'movementDirection': 'direzione scelta dalla strategia del mago', 'observers': 'osservatori registrati per gli eventi del modello',
    'offers': 'tre offerte del negozio conservate per la partita', 'openingDoorExitId': 'uscita della porta la cui apertura è in corso',
    'openingDoorRoomId': 'stanza della porta la cui apertura è in corso', 'panel': 'pannello Swing che disegna il gioco',
    'pendingDoorExitId': 'uscita in attesa della conferma di utilizzo chiave', 'pendingDoorRoomId': 'stanza della porta in attesa di conferma',
    'pendingDoorStateId': 'identificativo condiviso della porta in attesa di conferma', 'pixelFont': 'font monospaziato dei testi ordinari',
    'pressedKeys': 'codici dei tasti attualmente mantenuti premuti', 'previousX': 'coordinata orizzontale precedente al movimento del proiettile',
    'previousY': 'coordinata verticale precedente al movimento del proiettile', 'projectiles': 'proiettili appartenenti alla stanza',
    'random': 'generatore delle scelte casuali di offerte o strategia', 'remainingMs': 'durata residua dell’effetto o incendio',
    'roamDirection': 'verso della pattuglia orizzontale del Reaper', 'roomBackgroundCache': 'sfondi e varianti già decodificati',
    'roomCache': 'istanze delle nove stanze mantenute fra i passaggi', 'roomPositions': 'coordinate delle stanze per identificativo',
    'roomShop': 'stato delle offerte e degli acquisti della partita', 'roomSpriteStates': 'nomi logici delle varianti delle porte per stanza',
    'runAvatar': 'avatar fissato per la partita, indipendente da modifiche future del profilo',
    'runElapsedMs': 'tempo attivo accumulato della partita', 'runFinished': 'flag che impedisce la seconda registrazione del risultato',
    'savedGames': 'snapshot leggibili mostrati nel menu Continua', 'serialVersionUID': 'identificativo di versione richiesto dalle classi Swing serializzabili; il gioco non serializza la finestra',
    'shotClockMs': 'tempo accumulato verso il prossimo tiro del mago', 'spawnX': 'centro orizzontale iniziale della pattuglia',
    'spriteCache': 'immagini degli sprite indicizzate per chiave logica', 'states': 'oggetti GameState indicizzati per nome della modalità',
    'teleportClockMs': 'tempo accumulato verso il prossimo teletrasporto', 'teleportTargetX': 'coordinata orizzontale scelta per il teletrasporto',
    'teleportTargetY': 'coordinata verticale scelta per il teletrasporto', 'timer': 'Timer Swing che genera gli aggiornamenti sull’EDT',
    'titleClockMs': 'contatore della rappresentazione dei titoli e del lampeggio minimappa', 'titleFont': 'font dei titoli delle schermate',
    'totalMs': 'durata iniziale complessiva dell’effetto', 'travelLifeMs': 'durata residua massima del volo della palla di fuoco',
    'visualClockMs': 'tempo trascorso nella fase speciale del mago', 'visualState': 'fase NORMAL, ATTACK, TELEPORT_OUT o TELEPORT_IN del mago',
})

CONSTANTS = {
    'INSTANCE': 'unica istanza condivisa della classe (Singleton)', 'VOLUME': 'fattore comune del guadagno audio, pari a 0,80 nell’intervallo del controllo disponibile',
    'MAX_SAVES': 'numero massimo di partite presenti, pari a dieci', 'MAX_COLLECTION_SIZE': 'limite di 10000 elementi per una collezione decodificata da file',
    'ATTACK_FRAME_COUNT': 'numero di fotogrammi dell’attacco ravvicinato', 'ATTACK_FRAME_DURATION_MS': 'durata di ciascun fotogramma di attacco in millisecondi',
    'ATTACK_COOLDOWN_MS': 'attesa dopo l’attacco del nemico', 'ATTACK_IMPACT_FRAME': 'primo fotogramma in cui verificare il danno',
    'ATTACK_DURATION_MS': 'durata totale della fase di attacco del mago', 'BASE_SPEED': 'velocità normale del giocatore per aggiornamento',
    'CANONICAL_ORDER': 'ordine stabile su, destra, giù, sinistra per comporre i nomi delle varianti di stanza',
    'CHASE_RANGE_X': 'distanza massima orizzontale a cui il Reaper insegue', 'CHASE_RANGE_Y': 'distanza massima verticale a cui il Reaper insegue',
    'DEFAULT_NICKNAME': 'nickname Link utilizzato se il nome è assente', 'DOOR_OPENING_DURATION_MS': '420 millisecondi dell’animazione di apertura',
    'DURATION_MS': 'sei secondi di durata dell’incendio', 'ENTITY_OFFSET': 'centratura del corpo da 24 pixel nella casella da 32',
    'EXIT_PREFIX': 'prefisso exit. delle properties delle porte', 'GRID_PREFIX': 'prefisso cell. delle properties della griglia',
    'FORMATTER': 'formato ISO locale di data e ora delle voci di classifica', 'FRAME_DURATION_MS': 'tempo di alternanza dei fotogrammi della fiamma',
    'IMPACT_FRAME_COUNT': 'quattro fotogrammi dell’impatto della palla di fuoco', 'IMPACT_FRAME_DURATION_MS': '65 millisecondi per fotogramma di impatto',
    'ITEM_DROP_OFFSET': 'margine del pickup all’interno della casella', 'ITEM_IDS': 'identificativi dei sei item fra cui scegliere le offerte',
    'MAX_DISTANCE': 'distanza oltre cui il mago si avvicina al giocatore', 'MIN_DISTANCE': 'distanza sotto cui il mago si allontana',
    'MAX_TIME_BONUS': '3000 punti iniziali del bonus tempo', 'TIME_BONUS_LOSS_PER_SECOND': 'cinque punti sottratti al bonus per secondo trascorso',
    'MOVEMENT_EPSILON': 'soglia minima per riconoscere movimento nella cache visiva', 'OFFER_COUNT': 'tre offerte per partita',
    'PLAYER_FALLBACK_PATTERN': 'espressione regolare che riconosce direzione e animazione di uno sprite giocatore',
    'ROOM_SPRITE_NAME_PATTERN': 'formato ammesso dei nomi stanza e relativi suffissi delle porte',
    'REQUIRED_GRID_ROWS': 'tre righe richieste alla griglia', 'REQUIRED_GRID_COLUMNS': 'quattro colonne richieste alla griglia',
    'REQUIRED_ROOM_COUNT': 'nove stanze richieste, compreso il negozio', 'REQUIRED_EMPTY_CELL_COUNT': 'tre celle assenti nella griglia 3x4',
    'ROAM_RANGE': 'raggio orizzontale della pattuglia rispetto al punto iniziale', 'SHOT_INTERVAL_MS': 'soglia nominale di due secondi fra i tiri del mago',
    'SPEED': 'incremento per aggiornamento del Reaper', 'WALK_SPEED': 'incremento per aggiornamento del mago',
    'SWORD_ATTACK_DAMAGE': 'danno di due punti con la spada', 'SWORD_ATTACK_REACH': 'portata aggiuntiva della spada in pixel',
    'SWORD_ATTACK_FRAME_COUNT': 'cinque fotogrammi grafici dell’attacco con spada', 'SWORD_ATTACK_FRAME_DURATION_MS': '52 millisecondi per fotogramma della spada',
    'TELEPORT_INTERVAL_MS': 'soglia nominale di quattro secondi per il teletrasporto',
    'TELEPORT_PHASE_DURATION_MS': '300 millisecondi per scomparsa o ricomparsa',
    'TRAVEL_FRAME_DURATION_MS': '80 millisecondi per fotogramma di volo', 'TRAVEL_LIFETIME_MS': 'tre secondi di durata massima del volo',
    'UNARMED_ATTACK_DAMAGE': 'danno di un punto senza spada', 'UNARMED_ATTACK_REACH': 'portata aggiuntiva del colpo disarmato',
    'UNARMED_ATTACK_VISUAL_DURATION_MS': '300 millisecondi dell’animazione disarmata',
}


def field_meaning(field):
    doc = clean_doc(field['doc'])
    if doc:
        return doc
    name = field['name']
    if field.get('enum_constant'):
        return 'Valore ammesso dall’enumerazione: ' + {
            'UP': 'verso l’alto', 'DOWN': 'verso il basso', 'LEFT': 'verso sinistra', 'RIGHT': 'verso destra', 'NONE': 'nessun movimento',
            'NORMAL': 'fase ordinaria del mago', 'ATTACK': 'attacco del mago', 'TELEPORT_OUT': 'scomparsa prima dello spostamento',
            'TELEPORT_IN': 'ricomparsa dopo lo spostamento', 'CLOSED': 'porta chiusa', 'OPENING': 'porta in apertura', 'OPEN': 'porta aperta',
            'ROOM': 'passaggio verso un’altra stanza', 'SHOP_NPC': 'personaggio del negozio', 'ETERNAL_FIRE': 'fuoco scenico permanente',
            'SHOP_PRICE_SLOT': 'casella del prezzo sotto l’item acquistabile', 'PURCHASED': 'acquisto completato',
            'INSUFFICIENT_FUNDS': 'saldo insufficiente', 'ALREADY_PURCHASED': 'offerta già acquistata', 'INVALID_SLOT': 'indice di offerta non valido',
            'FLOOR': 'pavimento attraversabile', 'WALL': 'ostacolo', 'DOOR_LOCKED': 'porta bloccata', 'EXIT': 'uscita attraversabile',
        }.get(name, name) + '.'
    if name in PARAMS:
        return PARAMS[name]
    if name in CONSTANTS:
        return CONSTANTS[name]
    if name.isupper():
        if name in ['BLUE', 'GOLD', 'GREEN', 'RED', 'TEXT', 'INK', 'SHADOW', 'FLOOR', 'WALL', 'HUD']:
            return 'colore della palette usato per ' + {'BLUE': 'accenti blu', 'GOLD': 'selezioni dorate', 'GREEN': 'accenti verdi', 'RED': 'danni e salute', 'TEXT': 'testo ordinario', 'INK': 'sfondo scuro', 'SHADOW': 'ombre', 'FLOOR': 'pavimento', 'WALL': 'pareti', 'HUD': 'fondo dell’HUD'}[name]
        if name.startswith('COLLISION_'):
            return 'margine in pixel della hitbox sul lato ' + {'LEFT': 'sinistro', 'RIGHT': 'destro', 'TOP': 'superiore', 'BOTTOM': 'inferiore'}[name.split('_')[1]]
        replacements = {'MINIMAP': 'minimappa', 'COMPACT': 'compatta', 'MAP': 'mappa', 'CELL': 'cella', 'WIDTH': 'larghezza', 'HEIGHT': 'altezza',
                        'GAP': 'spazio fra celle', 'PADDING': 'margine interno', 'MAX': 'massima', 'SOURCE': 'immagine sorgente', 'BLINK': 'lampeggio',
                        'INTERVAL': 'intervallo', 'MS': 'millisecondi', 'PLAYER': 'giocatore', 'ATTACK': 'attacco', 'BODY': 'corpo', 'CANVAS': 'canvas immagine',
                        'RENDER': 'disegno', 'DRAW': 'disegno', 'SIZE': 'dimensione', 'BASE': 'base', 'SCALE': 'scala', 'ENEMY': 'nemico', 'WORLD': 'mondo',
                        'COIN': 'rupia', 'FIRE': 'fiamma', 'FRAME': 'fotogramma', 'DURATION': 'durata', 'HAZARD': 'incendio', 'SHOP': 'negozio', 'ITEM': 'oggetto',
                        'NPC': 'personaggio', 'MULTIPLIER': 'moltiplicatore', 'SPRITE': 'sprite', 'OVERLAP': 'sovrapposizione', 'PRICE': 'prezzo'}
        return 'Parametro grafico costante: ' + ', '.join(replacements.get(t, t.lower()) for t in name.split('_')) + '.'
    raise ValueError('Significato attributo mancante: ' + name)


def words(name):
    return re.sub(r'([a-z0-9])([A-Z])', r'\1 \2', name).replace('_', ' ').lower()


def param(name):
    return PARAMS.get(name, 'valore di ' + words(name) + '; il tipo e il chiamante ne precisano l’uso')


def clean_doc(doc):
    doc = re.sub(r'^/\*\*|\*/$', '', doc.strip())
    doc = re.sub(r'^\s*\* ?', '', doc, flags=re.M).strip()
    doc = doc.replace('{@inheritDoc}', '').strip()
    if doc.startswith('@return'):
        return 'Restituisce ' + doc[len('@return'):].strip().rstrip('.') + '.'
    return re.split(r'\n?\s*@(?:param|return|throws|see|since)\b', doc)[0].strip()


def summary(cls, m):
    key = cls.split('.')[-1] + '.' + m['name']
    if key in DETAILS:
        return DETAILS[key]
    doc = clean_doc(m['doc'])
    if m['name'].startswith(('get', 'is', 'has')) and 'valore di ' in doc:
        label = m['name'][3:] if m['name'].startswith(('get', 'has')) else m['name'][2:]
        doc = 'Restituisce ' + param(label[:1].lower() + label[1:]) + '. Non modifica lo stato.'
    if doc:
        return doc
    name = m['name']
    if m['constructor']:
        if cls.endswith('Exception'):
            return 'Costruisce l’eccezione con il messaggio e l’eventuale causa originale, per segnalare al modello un salvataggio non riuscito.'
        if not m['params']:
            return 'Costruttore privato che impedisce istanze esterne.' if 'private' in m['modifiers'] else 'Prepara l’istanza con i valori iniziali definiti nei campi.'
        return 'Costruisce ' + cls + ' con i dati ricevuti e inizializza i campi' + (' dopo aver verificato la validità degli argomenti.' if m['guards'] else '.')
    if name == 'getName':
        return 'Restituisce l’identificativo del ' + ('comando' if cls.endswith('Command') else 'comportamento' if cls.endswith('Behavior') else 'componente') + ', usato per riconoscerlo e descriverlo.'
    if name.startswith(('get', 'is', 'has')):
        label = name[3:] if name.startswith(('get', 'has')) else name[2:]
        return 'Restituisce ' + param(label[:1].lower() + label[1:]) + '. Non modifica lo stato.'
    if name.startswith('set'):
        return 'Aggiorna ' + words(name[3:]) + ' con il valore ricevuto, rispettando i controlli presenti nel metodo.'
    if name == 'toString':
        return 'Costruisce una rappresentazione testuale dei dati per poterli leggere durante il controllo del programma.'
    if cls.endswith('State'):
        if name == 'enter':
            return 'Prepara opzioni e messaggio della schermata ' + cls + ' quando GameModel.changeState la rende attiva.'
        if name == 'handleCommand':
            return 'Interpreta i tipi di comando accettati da ' + cls + ' e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.'
        if name == 'update':
            return 'Aggiorna la modalità attiva delegando al modello; nelle schermate statiche il default non esegue operazioni.'
    if cls.endswith('Command') and name == 'execute':
        return 'Lo stato attivo interpreta direttamente la conferma; questa operazione non modifica il modello.' if cls == 'ConfirmCommand' else 'Delega al modello l’azione del comando ' + cls + ', usando gli eventuali dati conservati nel costruttore.'
    if name == 'apply':
        return 'Applica al giocatore l’effetto di ' + cls + ' e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.'
    if name in ('loadActive', 'save', 'delete'):
        return {'loadActive': 'Definisce la lettura facoltativa della partita attiva del profilo.', 'save': 'Definisce la scrittura dello snapshot della partita.', 'delete': 'Definisce la rimozione della partita attiva del profilo.'}[name]
    if name == 'markPurchased':
        return 'Segna l’offerta come acquistata per impedire un secondo pagamento della stessa offerta.'
    if name == 'restorePurchased':
        return 'Ripristina il flag di acquisto dallo snapshot senza riapplicare l’effetto dell’item.'
    if name == 'visitRoom':
        return 'Normalizza l’identificativo della stanza e lo aggiunge all’insieme delle stanze visitate.'
    if name == 'refresh':
        return 'Ripristina i contatori iniziali della durata e dell’animazione.'
    raise ValueError('Descrizione mancante: ' + key)
