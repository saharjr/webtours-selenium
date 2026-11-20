# WebTours – Tests automatisés avec Selenium

## 1. Présentation du projet

Ce projet consiste à tester l'application web **WebTours**, une application de réservation de vols, à l'aide de Selenium WebDriver et JUnit.

L'objectif est de concevoir et d'exécuter des scénarios de tests automatisés afin de vérifier le fonctionnement de l'application dans différentes situations.

Les tests sont organisés en quatre catégories :

- **FT – Functional Testing** : tests fonctionnels.
- **ET – Error Testing** : tests de gestion des erreurs.
- **BT – Boundary Testing** : tests aux limites.
- **PT – Permission Testing** : tests de permissions et de contrôle d'accès.

L'application WebTours est utilisée comme application sous test. Son code source n'est pas modifié dans ce projet.

## 2. Technologies et outils utilisés

| Technologie / Outil | Utilisation |
|---|---|
| Java 17 | Langage de programmation des tests |
| Maven | Gestion du projet et des dépendances |
| Selenium WebDriver 4.52.0 | Automatisation du navigateur |
| JUnit Jupiter 6.1.3 | Exécution et organisation des tests |
| Google Chrome | Navigateur utilisé pour les tests |
| Git | Gestion de versions |

## 3. Structure du projet

```text
webtours-selenium/
│
├── pom.xml
├── README.md
├── .gitignore
│
├── src/
│   └── test/
│       └── java/
│           └── com/ipsas/webtours/tests/
│               ├── WebToursHomeTest.java
│               ├── WebToursLoginFormTest.java
│               ├── WebToursLoginTest.java
│               ├── WebToursFlightSearchTest.java
│               ├── WebToursFlightSelectionTest.java
│               ├── WebToursBookingTest.java
│               ├── WebToursItineraryTest.java
│               ├── WebToursCancellationTest.java
│               ├── WebToursInvalidLoginTest.java
│               ├── WebToursLoginErrorCasesTest.java
│               ├── WebToursBoundaryTests.java
│               ├── WebToursPassengerBoundaryTest.java
│               ├── WebToursPastDepartureDateTest.java
│               ├── WebToursLogoutTest.java
│               └── WebToursUnauthorizedAccessTest.java
│
└── evidence/
    ├── reports/
    └── selenium/
        ├── BT/
        └── PT/
```

## 4. Prérequis

Avant d'exécuter les tests, les éléments suivants doivent être installés et configurés :

- Java 17.
- Maven.
- Google Chrome.
- L'application WebTours.
- Les dépendances Maven du projet.

L'application WebTours doit être démarrée et accessible à l'adresse suivante :

http://127.0.0.1:1080/WebTours/index.htm

Pour démarrer le serveur WebTours, exécuter le fichier `startserver.bat` situé dans le dossier d'installation de l'application.

## 5. Configuration des identifiants

Certains scénarios nécessitent une authentification sur WebTours.

Les identifiants de test sont récupérés à partir de variables d'environnement afin d'éviter de les inscrire directement dans le code source.

Dans PowerShell, définir les variables comme suit :

```powershell
$env:WEBTOURS_USERNAME = Read-Host "Identifiant WebTours"

$securePassword = Read-Host "Mot de passe WebTours" -AsSecureString

$env:WEBTOURS_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
```

Ces variables sont disponibles uniquement dans la session PowerShell en cours.

**Important :** ne jamais publier les identifiants réels dans le dépôt Git ou sur GitHub.

## 6. Exécution des tests

Démarrer d'abord le serveur WebTours.

Depuis le répertoire racine du projet, exécuter la commande suivante :

```powershell
mvn clean test
```

Maven compile le projet et exécute les tests automatisés avec JUnit et Selenium.

Les rapports générés par Maven sont disponibles dans :

```text
target/surefire-reports/
```

Les rapports et captures d'écran conservés comme preuves des tests sont regroupés dans :

```text
evidence/
```

**Attention :** certains scénarios modifient les réservations du compte utilisé pour les tests. Le test de réservation crée une réservation et le test d'annulation supprime une réservation correspondante. Il est recommandé d'utiliser un compte de test dédié.

## 7. Organisation des tests

Les scénarios automatisés couvrent les fonctionnalités principales de WebTours.

| Catégorie | Scénarios couverts |
|---|---|
| FT | Accueil, formulaire de connexion, authentification, recherche de vols, sélection d'un vol, réservation, consultation de l'itinéraire et annulation |
| ET | Connexion avec des identifiants incorrects, utilisateur inconnu et champs vides |
| BT | Longueur maximale des champs, nombre de passagers invalide et date de départ passée |
| PT | Déconnexion et tentative d'accès à des informations privées sans authentification |

## 8. Résultats des tests

D'après les rapports Maven enregistrés le **20 novembre 2026**, les résultats sont les suivants :

| Indicateur | Résultat |
|---|---:|
| Nombre total de tests exécutés | 20 |
| Tests réussis | 16 |
| Tests échoués | 4 |
| Taux de réussite | 80 % |

### Anomalies observées

Les quatre échecs concernent deux situations :

**1. Validation du nombre de passagers**

Trois valeurs invalides ont été acceptées par l'application :

- 0 passager.
- -1 passager.
- Une valeur non numérique.

**2. Validation de la date de départ**

Une date de départ située dans le passé a été acceptée par l'application.

Ces comportements ont été relevés pendant les tests. Leur qualification définitive comme anomalies dépend de la confirmation des critères d'acceptation attendus.

Les trois tests vérifiant les longueurs maximales des champs ont réussi.

## 9. Preuves et rapports de tests

Le dossier `evidence/` contient les éléments permettant de documenter les exécutions :

- Les rapports Maven au format TXT.
- Les rapports Maven au format XML.
- Les captures d'écran des tests aux limites (BT).
- La capture d'écran du test d'accès non autorisé (PT).

Ces éléments facilitent l'analyse des résultats et la traçabilité des scénarios exécutés.

## 10. Gestion de versions

Le projet utilise **Git** pour la gestion de versions.

La branche principale est nommée `main`.

Le fichier `.gitignore` permet d'exclure notamment :

- Les fichiers générés par Maven (`target/`).
- Les fichiers temporaires.
- Les métadonnées des environnements de développement.
- Les fichiers contenant des configurations sensibles.

L'objectif est de conserver dans le dépôt les fichiers nécessaires à la compréhension, à l'exécution et à la maintenance du projet.