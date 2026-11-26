# Backend - Gestionnaire de dépenses

API REST Spring Boot. Voir le `README.md` à la racine du projet pour l'installation complète.

```powershell
mvn spring-boot:run   # lancer l'API sur http://localhost:8080
mvn test              # lancer les tests
```

## Packages (`com.gestiondepenses`)

| Package | Rôle |
|---|---|
| `controller` | Reçoit les requêtes HTTP, appelle un service, renvoie la réponse (aucune logique métier) |
| `service` | Logique métier (une responsabilité par service) |
| `repository` | Accès à la base (interfaces Spring Data JPA) |
| `entity` | Entités JPA : Utilisateur, Categorie, OperationFinanciere (Revenu, Depense), Rapport |
| `dto` | Objets échangés avec le frontend (jamais d'entité ni de mot de passe exposés) |
| `mapper` | Conversion entité -> DTO |
| `pattern` | Design Patterns : strategy, factory, builder, adapter, valueobject |
| `config` | Intercepteur d'authentification, CORS, stockage des jetons |
| `exception` | Exceptions métier et gestion centralisée des erreurs (`GlobalExceptionHandler`) |

## Variables d'environnement

`DB_URL`, `DB_USER`, `DB_PASSWORD` (voir `application.properties`).
