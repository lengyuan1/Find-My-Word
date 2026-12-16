# Find My Word

Un jeu de devinette de mots (type Wordle) écrit en **Java pur**, avec une interface graphique
Swing et une version console. Aucune bibliothèque externe : le jeu tient dans un seul fichier JAR.

![Aperçu du jeu](docs/preview.png)

## Télécharger et jouer (Windows / macOS / Linux)

1. Téléchargez `find-my-word.jar` (ou l'archive `FindMyWord-Windows.zip`) depuis la page
   [**Releases**](https://github.com/lengyuan1/Find-My-Word/releases/latest).
2. Vérifiez que Java est installé : <https://adoptium.net/> (JDK ou JRE 17 recommandé).
3. **Windows** : double-cliquez sur `FindMyWord.bat` (ou sur le JAR si Java est associé).

   **macOS / Linux** :

   ```bash
   java -jar find-my-word.jar
   ```

La version texte d'origine reste disponible :

```bash
java -jar find-my-word.jar --console
```

## Règles du jeu

- Le jeu choisit un mot secret de **5 lettres** dans un dictionnaire de 987 mots français.
- Vous avez **6 essais**.
- Après chaque essai, les cases se colorent :
  - **vert** : lettre bien placée,
  - **jaune** : lettre présente mais mal placée,
  - **gris** : lettre absente du mot.
- Règle maison conservée depuis la première version : **une lettre ne peut pas être proposée
  deux fois dans le même essai** (les mots à lettre double sont donc refusés).
- Les accents et les majuscules/minuscules sont normalisés : `PORTE`, `porte` et `pôrte` sont équivalents.

## Fonctionnalités

- Interface graphique Swing (grille colorée, chronomètre, bouton « Nouvelle partie »).
- Version console conservée (`--console`).
- Dictionnaire chargé depuis un fichier JSON, embarqué dans le JAR : aucun fichier externe à côté.
- Architecture orientée objet : `modele` (métier), `words` (accès au dictionnaire), `ui` (fenêtre),
  `jeu` (boucle de jeu).
- Aucune dépendance : un `javac` suffit pour compiler, un `java -jar` suffit pour lancer.

## Compiler depuis les sources

Prérequis : **JDK 17 ou supérieur**.

```bash
./build.sh            # Linux / macOS / WSL / Git Bash
```

Le script compile dans `build/classes`, embarque le dictionnaire et produit `dist/find-my-word.jar`.

À la main, sans le script :

```bash
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
cp mots_fr_5_lettres_equilibres_1000.json build/classes/
jar cfe dist/find-my-word.jar jeu.Main -C build/classes .
java -jar dist/find-my-word.jar
```

Sur Windows (cmd) :

```bat
dir /s /b src\*.java > liste-sources.txt
javac -encoding UTF-8 -d build\classes @liste-sources.txt
copy mots_fr_5_lettres_equilibres_1000.json build\classes\
jar cfe dist\find-my-word.jar jeu.Main -C build\classes .
```

## Structure du projet

```
src/
├── jeu/
│   ├── Main.java                 point d'entrée (fenêtre par défaut, --console pour le texte)
│   └── Game.java                 boucle de jeu en console
├── modele/
│   ├── Word.java                 mot + comparaison (vert / jaune / gris)
│   ├── WordRepository.java       classe abstraite (polymorphisme)
│   ├── JsonWordRepository.java   dictionnaire depuis un JSON
│   └── FixedWordRepository.java  dictionnaire fixe (tests)
├── words/
│   ├── WordSet.java              interface d'un ensemble de mots
│   ├── JsonWordSet.java          lecture du JSON sans dépendance externe
│   └── TestWordSet.java          petit test de la couche words
└── ui/
    └── FindMyWordFrame.java      fenêtre Swing
mots_fr_5_lettres_equilibres_1000.json   dictionnaire (987 mots de 5 lettres)
build.sh                                 compilation + fabrication du JAR
FindMyWord.bat                           lanceur Windows
docs/preview.png                         capture d'écran
```

## Historique

- **v1.0** — passage du prototype console à un vrai logiciel : interface graphique Swing,
  JAR exécutable autonome, dictionnaire embarqué, classes `WordSet` / `JsonWordSet` ajoutées
  (sans elles le dépôt ne compilait plus), correctifs de saisie (effacement du champ, accents,
  lettres en double) et arrêt propre en fin d'entrée console.

## Auteur

- Jean-François Zhang — [@lengyuan1](https://github.com/lengyuan1)
