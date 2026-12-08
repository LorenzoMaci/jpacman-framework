> **Nota su questo fork.** Questo repository è un fork di [SERG-Delft/jpacman-framework](https://github.com/SERG-Delft/jpacman-framework), modificato da Lorenzo Maci per la tesi di laurea triennale in Informatica *"Estensione del tool di Mutation Testing PITest con operatori per lo scambio di classi e di istanze"* (Università degli Studi di Catania, A.A. 2025–2026). Il codice originale resta sotto licenza Apache 2.0 (vedi `Apache-2.0-LICENSE.txt`).

## Modifiche per la tesi

JPacman è il caso di studio su cui è stato valutato il plugin [pitest-oo-operators](https://github.com/LorenzoMaci/pitest-oo-operators). Rispetto all'originale, questo fork contiene:

- **Suite di test arricchita** (ramo `master`): 13 nuovi file di test (12 classi di test e una classe di supporto), con 99 test mirati ai mutanti sopravvissuti alla suite originale.
- **Configurazione di PITest** 1.15.0 nel `pom.xml`, con il plugin pitest-oo-operators come dipendenza e due profili Maven:
  - `oo`: solo gli operatori orientati agli oggetti (`OO_CLASS_SWAP`, `OO_SIBLING_DISPATCH`);
  - `oo-all`: gli operatori standard di PITest più quelli orientati agli oggetti.
- **Ramo `fase-c-suite-iniziale`**: la suite di test originale con la stessa configurazione, usata per il confronto tra le due suite.

Le modifiche al `pom.xml` sono segnalate dai commenti `TESI`.

### Come rieseguire gli esperimenti

1. Compilare e installare il plugin (non è su Maven Central):
   ```
   git clone https://github.com/LorenzoMaci/pitest-oo-operators.git
   cd pitest-oo-operators
   mvn clean install
   ```
2. Da questa cartella, eseguire PITest:
   ```
   mvn test-compile pitest:mutationCoverage            # operatori standard
   mvn test-compile pitest:mutationCoverage -Poo        # solo operatori OO
   mvn test-compile pitest:mutationCoverage -Poo-all    # standard + OO
   ```
3. Il report HTML si trova in `target/pit-reports/index.html`.

Per la suite originale, eseguire gli stessi comandi dopo `git checkout fase-c-suite-iniziale`.

---

![build status](https://travis-ci.org/SERG-Delft/jpacman-framework.svg?branch=master)

JPacman-Framework
=================

About
-----

Pacman-like game used for teaching software testing.
It exposes students to the use of git, maven, JUnit, and mockito.

Parts of the code are well tested, whereas others are left untested intentionally. As a student in software testing, you can extend the test suite, or use the framework to build extensions in a test-driven way. As a teacher, you can use the framework to create your own testing exercises.

As a starting point for working on your own solution, a [template solution](https://github.com/SERG-Delft/jpacman-template) is available.

We have developed and are using this code at a software testing course at Delft University of Technology, The Netherlands. Teachers interested in seeing the exercises I use there are invited to contact me.

Other universities who have used this material include Antwerp, Mons, Eindhoven, and UBC (Vancouver).
At TU Delft, we use it in combination with gitlab as continuous integration and feedback server.

If you have any suggestions on how to improve this framework, please do not hesitate to contact us, open issue, or provide a pull request. Since testing is deliberately left as an exercise, pull requests that "solve" exercises or offer full coverage are less likely to be merged.

Main contributors:

*	Arie van Deursen (versions 1.0-5.x, 2003-2013, updates to versions 6.x and further, 2014-...)
*	Jeroen Roosen (major rewrite, version 6.0, 2014)


Getting Started
---------------

1. Git clone the project
2. If you use Eclipse:
	1. Import
	2. Right Click -> Configure -> Convert to Maven Project
3. To see JPacman in action: run `nl.tudelft.jpacman.Launcher`.  From the
command line, run
```java -classpath target/jpacman-framework-<VERSION>.jar nl.tudelft.jpacman.Launcher```
4. To run the test suite in maven: `mvn test`
5. To run the test suite in Eclipse: right click -> run as -> JUnit Test.
	 
