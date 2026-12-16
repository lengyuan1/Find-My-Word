# Find My Word

Un jeu de devinette de mots (type Wordle) écrit en **Java pur**, avec une interface graphique
Swing et une version console. Aucune bibliothèque externe : le jeu tient dans un seul fichier JAR.

![Aperçu du jeu](docs/apercu-jeu.png)

![Écran de fin de partie](docs/apercu-fin.png)

## Version Android (APK)

Le même jeu en application native pour téléphone : un seul APK de **570 Ko**, sans aucune
dépendance, qui s'installe et se lance sans Java.

| Partie en cours | Fin de partie |
| --- | --- |
| ![Partie en cours sur Android](docs/apercu-android-jeu.png) | ![Fin de partie sur Android](docs/apercu-android-fin.png) |

1. Sur le téléphone, ouvrez la page [**Releases**](https://github.com/lengyuan1/Find-My-Word/releases/latest)
   et téléchargez **`FindMyWord-Android.apk`**.
2. Ouvrez le fichier téléchargé. Android demande d'autoriser l'installation « depuis cette source » :
   acceptez, puis « Installer ». (C'est normal pour une application distribuée hors Play Store.)
3. L'icône **Find My Word** apparaît dans le tiroir d'applications.

**Cinq langues, cinq claviers, un sélecteur qui se déplie.** Sous le titre, une pastille bleue
rappelle la langue en cours — `EN` au départ. On la touche : elle s'étire en un rail de cinq
segments, le galet bleu s'y rétracte et glisse jusqu'à la langue choisie, puis tout se replie
dans la pastille, qui affiche le nouveau code. Le clavier et **tous** les textes suivent, et les
statistiques sont comptées séparément par langue. L'anglais est la langue par défaut.

![Sélecteur de langue déplié](docs/apercu-android-selecteur.png)

Le galet est une seule forme qui se déforme au lieu de sauter d'une case à l'autre : elle s'étire
pendant le trajet, s'aplatit légèrement, puis se pose avec un très léger dépassement. Trois halos
translucides et un reflet donnent le volume, sans flou coûteux ni image.

![Interface française, clavier AZERTY](docs/apercu-android-fr.png)

La carte de fin ne propose plus qu'un bouton **Rejouer** en pleine largeur, le mot secret est
révélé en gris quand la manche est perdue, et les barres de la répartition s'arrêtent au-dessus
du bouton.

![Manche perdue, mot révélé](docs/apercu-android-perdu.png)

Android 7.0 (API 24) et plus récent, écran en portrait. Aucune permission demandée, aucune donnée
envoyée sur le réseau : les statistiques restent dans l'application.

**Prêt pour Google Play.** L'application vise l'API 36 (Android 16), exigée par Play pour toute
nouvelle application depuis le 31 août 2026, et gère l'affichage bord à bord imposé par Android 15 :
la barre d'état et la barre de navigation sont prises en compte par le jeu, jamais recouvertes.
L'archive publiée (`.aab`) se construit sans Gradle, avec `android\build-aab.ps1`
(aapt2 `--proto-format`, javac, d8, bundletool, jarsigner).

| Icône Play | Mise en avant |
| --- | --- |
| ![Icône](docs/play/icon-512.png) | ![Graphique de mise en avant](docs/play/feature-1024x500.png) |

La fiche complète (textes français et anglais, captures 1080 × 2160, sécurité des données,
classification) est dans [`docs/play/`](docs/play). Politique de confidentialité :
[confidentialite.html](https://lengyuan1.github.io/Find-My-Word/confidentialite.html).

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
  - **bleu + ✔ (coin)** : lettre bien placée,
  - **ambre + ▲ (coin)** : lettre présente mais mal placée,
  - **gris** : lettre absente du mot.

  Les deux états faciles à confondre utilisent un bleu et un ambre très différents en teinte
  **et** en luminosité, et chacun porte un symbole : la couleur seule n'est jamais la seule
  information (lisible aussi en cas de daltonisme ou sur un écran délavé).
- Règle maison conservée depuis la première version : **une lettre ne peut pas être proposée
  deux fois dans le même essai** (les mots à lettre double sont donc refusés).
- Les accents et les majuscules/minuscules sont normalisés : `PORTE`, `porte` et `pôrte` sont équivalents.

## Fonctionnalités

- **Clavier virtuel AZERTY** : chaque touche prend la couleur des lettres déjà essayées, donc le
  clavier sert aussi de résumé de la partie. On peut jouer entièrement à la souris, ou au clavier
  physique, indifféremment.
- **Les lettres s'écrivent dans la grille** : pas de champ de saisie à viser, la lettre apparaît
  directement dans la case de la ligne en cours, qui est mise en avant.
- **Révélation animée** : les cases se retournent l'une après l'autre, la couleur arrive au milieu
  du retournement ; le clavier se met à jour en même temps.
- **Messages éphémères** (« il faut 5 lettres », « lettre déjà utilisée », « copié ») au lieu de
  boîtes de dialogue qui interrompent le jeu.
- **Statistiques locales** : parties jouées, pourcentage de victoires, série en cours, répartition
  des victoires selon le nombre d'essais. Enregistrées dans
  `%USERPROFILE%\.find-my-word\stats.properties` (aucune donnée envoyée sur le réseau).
- **Écran de fin de partie** avec le mot révélé, le temps, les essais, les statistiques et trois
  actions : **Rejouer**, **Copier** (résultat en emojis, prêt à partager) et **Fermer**.
- Thème sombre construit sur des surfaces de plus en plus claires plutôt que sur du noir pur,
  texte blanc cassé, contraste vérifié, et un symbole (✔ / ▲) en plus de la couleur pour les deux
  états faciles à confondre.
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
    ├── FindMyWordFrame.java      fenêtre de jeu (grille, clavier, chrono, états)
    ├── Clavier.java              clavier virtuel AZERTY (saisie + couleurs des lettres)
    ├── Tuile.java                une case : états, retournement, secousse
    ├── Statut.java               pastille d'état (indice en gris, alerte en ambre)
    ├── Icone.java                icône de l'application dessinée en code
    ├── DialogFin.java            écran de fin de partie (stats, Rejouer / Copier / Fermer)
    ├── Historique.java           statistiques locales (fichier de propriétés)
    ├── Bouton.java               bouton plat dessiné à la main (rendu identique partout)
    └── Palette.java              jetons de couleur et de contraste du thème sombre
mots_fr_5_lettres_equilibres_1000.json   dictionnaire (987 mots de 5 lettres)
build.sh                                 compilation + fabrication du JAR
FindMyWord.bat                           lanceur Windows
docs/apercu-jeu.png                     capture d'écran (partie en cours)
docs/apercu-fin.png                     capture d'écran (fin de partie)
docs/apercu-android-*.png               captures d'écran de la version Android
android/                                version Android (projet complet, voir android/README.md)
```

## Version Android : compiler l'APK

Le dossier `android/` contient le projet complet, compilé avec les seuls outils du SDK
(**aapt2**, **javac**, **d8**, **apksigner**) — pas de Gradle, pas d'AndroidX :

```powershell
cd android
powershell -ExecutionPolicy Bypass -File .\build-apk.ps1
```

Le script compile, signe et produit `android\dist\FindMyWord-Android.apk`. Il régénère une clé
d'auto-signature (`findmyword.jks`) si elle n'existe pas. Le code est organisé en six classes :
`Partie` (règles pures), `Banque` (mots par langue, lus depuis les assets), `Langue` (textes et
claviers des cinq langues), `Stats` (statistiques par langue), `VueJeu` (tout le dessin et les
zones tactiles au `Canvas`) et `MainActivity`.

## Historique

- **v2.0.3** — préparation de la publication sur Google Play. La cible passe à l'API 36 (Android 16)
  et le jeu gère l'affichage bord à bord : le contenu se décale sous la barre d'état, la barre de
  navigation est respectée, la mise en page reste identique au pixel. Nouvelle archive `.aab`,
  icône 512 px, graphique de mise en avant, cinq captures recadrées au ratio 2:1 exigé par Play,
  fiche bilingue et politique de confidentialité publiée.
- **v2.0.2** — le sélecteur de langue devient un composant : une pastille fermée qui se déplie en
  rail, un galet qui se déforme (étirement, écrasement, halos, reflet) au lieu de sauter, des
  textes en fondu décalé, et un repli automatique dès qu'on rejoue ou qu'on tape une lettre.
  Au passage : la pastille respire une fois au lancement pour montrer qu'elle se touche, et une
  douzaine de détails de dessin sont corrigés (alpha du pinceau qui rendait le galet transparent,
  libellé hors de la pastille, rythme des halos).
- **v2.0.1** — corrections après essais sur téléphone réel. La police est embarquée (certains
  téléphones remplaçaient le E majuscule par une forme illisible), le bouton « Copier » inutile
  disparaît, le sélecteur de langue devient un rail unique avec un galet qui glisse, les barres de
  la répartition s'arrêtent au-dessus du bouton, la carte de fin est modale et ne dépasse jamais
  l'écran, la manche en cours survit à une rotation ou à un arrêt de l'application, et une douzaine
  de cas limites sont verrouillés (mot secret invalide, saisie trop courte, libellés longs,
  dictionnaire illisible, journal de mise au point désactivé en production).
- **v2.0** — version Android : jeu complet en application native pour téléphone (portrait, dessin
  au `Canvas`, aucune dépendance), cinq langues avec leur propre clavier (QWERTY, AZERTY, QWERTZ)
  et statistiques par langue, icône adaptative, APK signé distribué dans les Releases.
  Côté version bureau, rien ne change : les deux versions partagent les mêmes règles, la même
  palette et les mêmes principes d'affichage (couleur + symbole).
- **v1.3** — finitions issues d'une seconde relecture croisée (deux modèles) : voile sombre derrière
  la carte de fin (la dernière ligne de cases ne dépasse plus), petite salve de sauts sur la ligne
  gagnante, pastille d'état à largeur fixe (le regard ne saute plus d'un message à l'autre) avec
  repère ambre sur les alertes, touche du clavier virtuel qui s'allume aussi quand on tape au
  clavier physique, libellés de touches plus grands, révélation plus vive, et barres de répartition
  qui poussent à l'ouverture.
- **v1.2** — passage d'un exercice à un vrai jeu : clavier virtuel AZERTY qui affiche l'état des
  lettres, lettres écrites directement dans la grille (plus de champ de saisie), révélation animée
  case par case, messages d'alerte dans la pastille d'état, chronomètre et compteur d'essais,
  statistiques locales et écran de fin de partie enrichi (répartition des victoires), thème sombre
  refait sur des surfaces hiérarchisées, icône dessinée en code, et corrections issues des
  relectures par d'autres modèles (minuteurs d'animation qui pouvaient perturber une nouvelle
  partie, ressources libérées à la fermeture).
- **v1.1** — lisibilité et fin de partie : les trois états passent en bleu / ambre / gris
  (teinte **et** luminosité différentes) avec un symbole par état, légende ajoutée au-dessus de
  la grille, boutons redessinés (le JButton système devenait blanc et illisible sous Windows),
  nouvel écran de fin de partie (mot révélé, temps, essais, Rejouer / Copier / Fermer),
  saisie possible sans viser le champ, et capture d'écran mise à jour.
- **v1.0** — passage du prototype console à un vrai logiciel : interface graphique Swing,
  JAR exécutable autonome, dictionnaire embarqué, classes `WordSet` / `JsonWordSet` ajoutées
  (sans elles le dépôt ne compilait plus), correctifs de saisie (effacement du champ, accents,
  lettres en double) et arrêt propre en fin d'entrée console.

## Auteur

- Jean-François Zhang — [@lengyuan1](https://github.com/lengyuan1)
