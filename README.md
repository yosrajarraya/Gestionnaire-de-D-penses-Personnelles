# Gestionnaire de dépenses personnelles

Application web full stack (projet *Conception Agile des Solutions d'Entreprise*) : suivi des revenus et dépenses, catégories, tableau de bord avec graphiques et export de rapports (PDF, Excel, CSV).

- **Backend** : Java 21, Spring Boot 3.3, Spring Web, Spring Data JPA, Spring Validation, MySQL
- **Frontend** : HTML5, CSS3, JavaScript vanilla, Bootstrap 5, Bootstrap Icons, Chart.js
- **Tests** : JUnit 5, Mockito, Spring Boot Test (H2 en mémoire)

## Prérequis (Windows)

1. **JDK 21** (`java -version` doit afficher 21)
2. **Maven 3.9+** (`mvn -version`) — ou utiliser Maven intégré à IntelliJ IDEA
3. **MySQL 8** démarré (service MySQL, XAMPP ou WampServer)
4. Un navigateur récent + une connexion Internet (Bootstrap et Chart.js sont chargés depuis un CDN)

## 1. Base de données

Deux options, au choix :

- **Automatique (recommandé)** : ne rien faire. Au premier lancement, la base `gestion_depenses` et ses tables sont créées par Hibernate.
- **Manuelle** : exécuter `database/schema.sql` dans MySQL Workbench ou en ligne de commande :
  ```
  mysql -u root -p < database/schema.sql
  ```

## 2. Configurer la connexion MySQL

Les identifiants ne sont pas écrits dans le code : ils sont lus dans des variables d'environnement
(valeurs par défaut : utilisateur `root`, mot de passe vide, base locale).

PowerShell (dans la fenêtre où vous lancerez le backend) :
```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "votre_mot_de_passe"
# Optionnel, si MySQL n'est pas sur localhost:3306 :
# $env:DB_URL = "jdbc:mysql://localhost:3306/gestion_depenses?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
```
Dans IntelliJ : *Run > Edit Configurations > Environment variables* : `DB_USER=root;DB_PASSWORD=votre_mot_de_passe`.

## 3. Lancer le backend

```powershell
cd backend
mvn spring-boot:run
```
L'API est disponible sur `http://localhost:8080/api`. (Ou lancer la classe `GestionDepensesApplication` depuis IntelliJ / VS Code.)

## 4. Lancer le frontend

Le frontend est un site statique. Il doit être servi par un petit serveur (et non ouvert en double-clic) :

- **VS Code** : installer l'extension *Live Server*, clic droit sur `frontend/index.html` > *Open with Live Server*.
- **Ou avec Python** : `cd frontend` puis `python -m http.server 5500`, puis ouvrir `http://localhost:5500`.

Si le backend n'est pas sur le port 8080, modifier `API_URL` dans `frontend/js/config.js`.

## 5. Utiliser l'application

1. Ouvrir la page de connexion, cliquer sur **Créer un compte**.
2. Cinq catégories de départ sont créées automatiquement (modifiables).
3. Ajouter des revenus et des dépenses, consulter le dashboard, générer un rapport.

## 6. Lancer les tests

```powershell
cd backend
mvn test
```
Les tests d'intégration utilisent H2 en mémoire : MySQL n'est pas nécessaire pour les exécuter.

## Structure du projet

```
Gestionnaire-Depenses/
├── backend/          API Spring Boot (controller, service, repository, entity, dto, mapper, pattern, config, exception)
├── frontend/         pages HTML, css/, js/ (un fichier par fonctionnalité), assets/
├── database/         schema.sql
├── documentation/    architecture, design patterns, SOLID, guide d'utilisation (Postman)
├── tests/            index des tests (le code est dans backend/src/test)
└── README.md
```

## Documentation

- `documentation/architecture.md` : architecture en couches et modèle de données
- `documentation/design-patterns.md` : les 7 patterns, avec les classes et exemples
- `documentation/principes-solid.md` : SOLID illustré par le code
- `documentation/guide-utilisation.md` : tester chaque fonctionnalité avec Postman

## Limites connues (à connaître avant la présentation)

- Les jetons de connexion sont gardés **en mémoire** : redémarrer le backend déconnecte tout le monde. C'est un choix de simplicité pédagogique (pas de JWT, pas de Spring Security complet).
- Le frontend utilise le `localStorage` du navigateur pour mémoriser le jeton.
- Les interfaces `*Repository` du diagramme UML sont implémentées par **Spring Data JPA** (implémentation générée automatiquement) et non par des classes `PostgreSQL...` écrites à la main : le projet utilise MySQL.
