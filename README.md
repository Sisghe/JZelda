# JZelda

Videogioco Java Swing per lo studio di MVC, oggetti, eventi, pattern e Stream.
Richiede un JDK 11 o successivo; non usa librerie applicative esterne.

Da PowerShell nella cartella principale:

```powershell
./tools/build.ps1 -Test -Javadoc
java -cp bin JZelda
```

In Eclipse: **File -> Import -> Existing Projects into Workspace**, seleziona questa
cartella, configura un JDK 11 o successivo ed esegui `src/JZelda.java` come Java Application.
La directory di lavoro deve essere la root, che contiene `resources/`.

Frecce/WASD: movimento; Spazio: attacco; E: porta; Invio: conferma; Esc/P: pausa;
M: minimappa; N nella selezione profili: nuovo nickname. Si acquista camminando sull'item.

Il gioco contiene un dungeon con otto stanze ordinarie e un negozio. Nuova partita,
Continua da salvataggio e ripresa dopo la morte sono operazioni distinte.
Profili e classifica sono in `resources/profiles/`; partite in `resources/saves/`.

Documentazione:

- [Guida completa al codice](docs/GUIDA_STUDIO_JZELDA.md).
- [Mappatura al corso](docs/MAPPATURA_CODICE_CORSO.md) e [analisi del PDF](docs/ANALISI_MATERIALE_UNIVERSITARIO.md).
- [Percorso di studio](docs/PERCORSO_STUDIO.md) e [pattern](docs/DESIGN_PATTERN.md).
- [Report e verifiche](docs/REPORT_REFACTORING.md), [inventario iniziale](docs/INVENTARIO_INIZIALE.md).
- [Diagramma delle classi PDF](docs/DIAGRAMMA_CLASSI.pdf), [Javadoc HTML](javadoc/index.html).

`./tools/package.ps1` crea lo ZIP importabile in Eclipse dopo compilazione e verifiche.
Gli script Python in tools servono a mantenere documenti e diagrammi; non sono richiesti
per compilare o giocare. Dipendenze di sviluppo elencate in `tools/requirements-dev.txt`.

Per rigenerare guida e diagrammi dopo modifiche al codice:

```powershell
py -3 -m pip install -r tools/requirements-dev.txt
py -3 tools/read_course.py --main-pdf 'percorso/JAVA Uni.pdf'
py -3 tools/generate_docs.py
py -3 tools/generate_uml.py
```

Il diagramma richiede anche Graphviz (`dot` nel PATH). Il PDF del corso resta nel
percorso fornito: lo ZIP non redistribuisce le dispense universitarie.
