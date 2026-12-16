# Find My Word — version Android

Application native (activité unique, tout est dessiné au `Canvas`), **sans Gradle et sans
AndroidX**. L'APK se construit avec les seuls outils du SDK : `aapt2`, `javac`, `d8`, `zipalign`,
`apksigner`.

| Partie en cours | Fin de partie | Interface française |
| --- | --- | --- |
| ![jeu](../docs/apercu-android-jeu.png) | ![fin](../docs/apercu-android-fin.png) | ![fr](../docs/apercu-android-fr.png) |

## Construire l'APK

Prérequis : un **JDK 8+** et un **SDK Android** avec `build-tools;35.0.0` et `platforms;android-34`.

```powershell
cd android
powershell -ExecutionPolicy Bypass -File .\build-apk.ps1
```

Le script lit `ANDROID_SDK_ROOT` / `ANDROID_HOME` et `JAVA_HOME` ; à défaut il utilise
`C:\AndroidSdk` et `C:\Program Files\Java\jdk-21\bin`. Il produit `dist\FindMyWord-Android.apk`
(signé) et crée la clé `findmyword.jks` si elle n'existe pas.

Installation sur un téléphone branché :

```bash
adb install -r dist/FindMyWord-Android.apk
```

## Organisation

```
AndroidManifest.xml        activité unique, portrait, minSdk 24 / targetSdk 34
res/                       icône (5 densités) et nom de l'application
assets/answers_<lang>.txt  1200 mots de 5 lettres par langue (fréquence d'usage)
assets/fonts/Roboto-*.ttf police embarquée (le rendu ne dépend plus du constructeur)
src/fr/lengyuan/findmyword/
├── Partie.java            règles pures : 6 essais, 5 lettres, évaluation type Wordle
├── Banque.java            chargement des mots d'une langue depuis les assets
├── Langue.java            textes d'interface + disposition du clavier (QWERTY/AZERTY/QWERTZ)
├── Stats.java             statistiques par langue (SharedPreferences)
├── VueJeu.java            dessin, animations, zones tactiles, sélecteur de langue à galet
└── MainActivity.java      couleurs système, clavier physique, clavier logiciel masqué
outils/IconeGen.java       génération de l'icône (Java2D)
gen_mots.py                régénération des listes de mots depuis les fréquences OpenSubtitles
build-apk.ps1              compilation + signature
```

## Cinq langues

`Langue` est une énumération : chaque entrée porte son code d'assets, ses textes, son clavier et
son nom. Changer de langue recharge la banque de mots, réinitialise la partie et bascule les
statistiques sur celles de la langue choisie (`Stats` préfixe ses clés). L'anglais est la langue
par défaut ; aucune configuration n'est nécessaire.

## Notes de mise au point (pièges rencontrés)

- **`d8` de `build-tools;34.0.0` est cassé** : il lève une `NullPointerException` sur toute classe
  `enum`. Utiliser `build-tools;35.0.0`.
- Le dossier de sortie de `d8` doit exister avant l'appel, sinon `Invalid output`.
- `classes.dex` doit être ajouté à l'APK produit par `aapt2 link` **avant** `zipalign` puis
  `apksigner`.
- Le jeu n'a pas de champ de saisie : si le clavier système s'invite, son voile translucide
  recouvre l'écran. `windowSoftInputMode="stateAlwaysHidden|adjustNothing"` (manifeste) plus un
  `hideSoftInputFromWindow` au démarrage règlent le problème.
