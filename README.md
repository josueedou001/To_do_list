# Todo App

Todo App est une application Android native de gestion de tâches. Elle permet d’ajouter des tâches, de leur attribuer une description, une date d’échéance et un statut, puis de les modifier, de les terminer ou de les supprimer. Les données sont conservées localement sur l’appareil avec SQLite.

Son interface utilise un thème bleu pétrole et menthe, avec un tableau de bord de progression et des cartes de tâches lisibles.

## Démarrage rapide avec Android Studio

1. Ouvrez Android Studio et choisissez **File > Open**.
2. Sélectionnez le dossier racine `TodoApp`, celui qui contient `settings.gradle` et le dossier `app`.
3. Attendez la fin de la synchronisation Gradle.
4. Dans **Device Manager**, démarrez l’appareil virtuel `TodoApp_Phone`. Sur un autre ordinateur, créez un téléphone virtuel avec une image système Android 15 (API 35).
5. Sélectionnez la configuration **app**, choisissez l’émulateur dans la liste des appareils, puis cliquez sur **Run ▶**.

Si Android Studio indique qu’aucun SDK n’est configuré, ouvrez **Tools > SDK Manager** et installez Android SDK Platform 35 et Android SDK Build-Tools 35.0.0.

## Prérequis

- Android Studio et son JDK intégré (JBR).
- Android SDK Platform 35 et Build-Tools 35.0.0.
- Android Emulator et Android SDK Platform-Tools pour utiliser un émulateur.
- Une connexion Internet peut être nécessaire lors de la première synchronisation Gradle.

Le projet utilise Gradle Wrapper 8.12 et Android Gradle Plugin 8.7.3. Il prend en charge Android 6.0 (API 23) et versions ultérieures.

## Compiler l’application

Depuis PowerShell, dans le dossier racine du projet :

```powershell
.\gradlew.bat assembleDebug
```

L’APK de débogage est généré ici :

```text
app\build\outputs\apk\debug\app-debug.apk
```

Dans Android Studio, vous pouvez aussi utiliser **Build > Build Bundle(s) / APK(s) > Build APK(s)**. Pour distribuer l’application au public, il faudra générer une version de production signée.

## Fonctionnalités

- **Tableau de bord** : affiche la date, le nombre de tâches à faire et terminées, ainsi que la progression.
- **Filtres** : affiche toutes les tâches, celles « À faire », « En cours » ou « Terminée ».
- **Ajout rapide** : crée une tâche à partir d’un titre. Son statut initial est « À faire ».
- **Création et modification** : titre obligatoire, description facultative, date choisie avec le calendrier Android et statut sélectionnable.
- **Détail d’une tâche** : affiche ses informations et propose les actions de modification et de suppression.
- **Suivi** : cocher une tâche la marque « Terminée » ; la décocher la remet « À faire ».
- **Suppression** : une confirmation s’affiche avant l’effacement.
- **Tri** : les tâches non terminées apparaissent avant les tâches terminées. Les tâches datées sont classées par échéance ; celles sans date viennent après.

## Organisation du projet

```text
TodoApp/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/fr/todoapp/app/MainActivity.java
├── .gitignore
├── gradle/wrapper/
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle
└── README.md
```

### Rôle des fichiers principaux

- **`app/src/main/java/fr/todoapp/app/MainActivity.java`** : construit les écrans en Java, gère les interactions et lit ou modifie les tâches dans SQLite. Les méthodes `showList()`, `detail(id)` et `editor(id)` construisent respectivement la liste, la page de détail et le formulaire.
- **`app/src/main/AndroidManifest.xml`** : déclare l’application, son thème et `MainActivity` comme écran de lancement.
- **`app/build.gradle`** : définit l’identifiant `fr.todoapp.app`, les versions Android ciblées et les paramètres du module.
- **`build.gradle`** : déclare la version du plugin Android Gradle.
- **`settings.gradle`** : nomme le projet `TodoApp`, configure les dépôts et inclut le module `app`.
- **`gradle/wrapper/`**, **`gradlew`** et **`gradlew.bat`** : permettent d’utiliser la version de Gradle prévue pour le projet.
- **`gradle.properties`** : contient les options générales de Gradle.
- **`.gitignore`** : empêche l’ajout des caches Gradle, des fichiers locaux Android Studio et des sorties de compilation au dépôt Git.
- **`README.md`** : ce guide de prise en main.

Il n’y a pas de fichier de mise en page XML : les éléments visuels (`LinearLayout`, `TextView`, boutons, champs de saisie, etc.) sont créés directement dans `MainActivity.java`. Le manifeste est le principal fichier XML de l’application.

## Stockage des tâches

La classe interne `Store` de `MainActivity.java` crée la base SQLite locale `tasks.db` et la table `tasks` :

| Colonne | Rôle |
| --- | --- |
| `id` | Identifiant unique auto-incrémenté |
| `title` | Titre obligatoire |
| `description` | Description facultative |
| `due` | Date d’échéance au format `jj/MM/aaaa`, ou vide |
| `status` | `À faire`, `En cours` ou `Terminée` |

Trois tâches d’exemple sont ajoutées lors de la toute première création de la base. Les données restent dans le stockage privé de l’application sur l’appareil ; il n’y a ni compte utilisateur, ni serveur, ni synchronisation cloud.

## Réglages Android

- Identifiant : `fr.todoapp.app`.
- `minSdk` : 23.
- `compileSdk` et `targetSdk` : 35.
- Version : `1.0` (`versionCode` 1).
- Dépendances d’exécution : composants Android natifs et SQLite.

## Dépannage

### Android Studio indique « Unable to continue until an Android SDK is specified »

Dans **Tools > SDK Manager**, vérifiez l’emplacement du SDK et installez Platform 35 et Build-Tools 35.0.0. Ouvrez le dossier racine qui contient `settings.gradle`, puis relancez la synchronisation Gradle.

### Aucun appareil n’apparaît

Dans **Tools > Device Manager**, démarrez `TodoApp_Phone`. Si l’émulateur n’existe pas sur l’ordinateur, créez un appareil virtuel Android avec une image système API 35. L’émulateur et le SDK sont installés localement ; ils ne sont pas inclus dans le dépôt du projet.

### À propos de `local.properties`

Android Studio crée ce fichier pour mémoriser l’emplacement du SDK sur l’ordinateur courant. Ce chemin est propre à chaque machine : laissez Android Studio le configurer et ne reprenez pas le chemin d’un autre ordinateur dans ce fichier.
