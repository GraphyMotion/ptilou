# Ptilou 🦉

Application Android éducative et gratuite pour les enfants de **CE1** (7-8 ans), calée sur les repères Eduscol du cycle 2. Elle fonctionne hors-ligne, et aucune donnée de l’enfant ne quitte la tablette (sauf si le parent choisit une voix « par Internet » : les phrases lues passent alors par Google). Seule la vérification de mise à jour (espace parent) interroge les Releases GitHub de ce dépôt.

## Modules

- **Calcul** : additions et soustractions (en ligne ou **posées en colonnes**), tables ×2 à ×5 et ×10, division-partage, opérations posées jusqu'à 999 en Difficile, numération jusqu'à 1000 (comparer, suites, avant/après, décomposer), **la monnaie** (compter, rendre, payer), **doubles et moitiés**, **additions à trou**, petits problèmes. 3 niveaux, avec plus de pièces aux niveaux difficiles.
- **Lecture** : compter les syllabes (avec lecture du mot à voix haute), reconnaître l'orthographe d'un mot, comprendre une phrase.
- **Écriture** : vraies dictées (le mot est lu par la synthèse vocale, jamais affiché, avec une phrase d'exemple pour les homophones), clavier AZERTY intégré avec accents et sans suggestions, mots fréquents et mots-outils.
- **Découverte du monde** : jours et mois, saisons, corps et sens, animaux et vivant, lire l'heure (heures, demies, quarts).
- **Télé** : toute l’appli se pilote à la télécommande (flèches, OK, Retour) sur Android TV.

## Motivation et cadre

- Pièces, badges, série de jours, jauge de session, arbre qui fleurit à chaque compétence maîtrisée, garde-robe de la mascotte (16 accessoires).
- Deuxième chance en cas d'erreur, et réponse révélée sans point au deuxième échec.
- Mini-jeux avec étoiles et records (Bulles à calcul, Mémory des calculs, Mémory des images) débloqués par paliers de 10 points venant d'**au moins 2 thèmes**, pour éviter que l'enfant ne fasse que ce qu'il maîtrise déjà.
- **Espace parent** (protégé par une question de calcul) : compétences fragiles ou évitées, temps d'écran quotidien (30 min par défaut, extensible), choix de la voix, **mise à jour de l'appli** en un appui.

## Publier une mise à jour

1. Incrémenter `versionCode` et `versionName` dans `app/build.gradle.kts`.
2. `./gradlew assembleRelease`
3. `gh release create v<versionName> app/build/outputs/apk/release/app-release.apk`. Le tag doit être `v` suivi du `versionName`, et la release doit contenir un `.apk`.

## Compiler

Ouvrir le dossier dans Android Studio, ou :

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Le build release attend un keystore décrit dans `local.properties` (`PTILOU_KEYSTORE_FILE`, `PTILOU_KEYSTORE_PASSWORD`, `PTILOU_KEY_ALIAS`, `PTILOU_KEY_PASSWORD`). Ce fichier n'est jamais versionné.

Stack : Kotlin, Jetpack Compose, Hilt, Room, DataStore, TextToSpeech natif.

## Licences

- **Code** : [MIT](LICENSE).
- **Polices** : [Andika](https://software.sil.org/andika/) (SIL) et [Grandstander](https://github.com/Etcetera-Type-Co/Grandstander), sous licence SIL OFL 1.1 (textes dans `licences/`).
- **Listes de mots** des fichiers `GenerateurExerciceLecture.kt` et `GenerateurExerciceEcriture.kt` : en partie dérivées de [Lexique 3.83](http://www.lexique.org) (New, Pallier et al.), sous licence [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Ces listes dérivées restent sous CC BY-SA 4.0.
