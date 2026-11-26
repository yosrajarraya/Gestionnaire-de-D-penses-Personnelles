# Architecture

## Vue d'ensemble

```
Navigateur (HTML / CSS / JS vanilla)
        │  requêtes HTTP JSON  (Authorization: Bearer <jeton>)
        ▼
 Controller  ──►  Service  ──►  Repository  ──►  MySQL
   (HTTP)       (logique)      (accès données)
        │            │
        │            └──► pattern (Strategy, Factory, Builder, Adapter, Value Objects)
        └──► DTO / Mapper (échanges avec le frontend)
```

Chaque couche ne parle qu'à la couche juste en dessous. Les controllers ne contiennent **aucune** logique métier.

## Responsabilité des couches

- **Controller** : lit la requête, valide les DTO (`@Valid`), appelle le service, renvoie le code HTTP.
- **Service** : applique les règles métier, ouvre les transactions (`@Transactional`).
- **Repository** : requêtes vers la base. Toutes les requêtes sont filtrées par `idUtilisateur`.
- **Entity** : modèle métier persistant.
- **DTO / Mapper** : on n'expose jamais les entités (donc jamais `motDePasseHash`).
- **Exception** : `GlobalExceptionHandler` transforme chaque exception en réponse JSON propre (400, 401, 404, 409, 500).

## Authentification (volontairement simple)

1. `POST /api/auth/connexion` vérifie le mot de passe (BCrypt via l'Adapter) puis crée un **jeton aléatoire** gardé dans `JetonStore` (en mémoire).
2. Le frontend envoie ce jeton dans l'en-tête `Authorization: Bearer ...`.
3. `AuthInterceptor` lit le jeton avant chaque requête `/api/**` (sauf inscription et connexion) et place l'id de l'utilisateur dans la requête.
4. Les controllers récupèrent cet id avec `@RequestAttribute("idUtilisateur")` et le passent aux services.

**Protection des données** : l'id de l'utilisateur ne vient jamais du client, il vient du jeton. Chaque requête SQL filtre dessus : un utilisateur qui demande la ressource d'un autre reçoit un `404`.

## Modèle de données (conforme au diagramme UML)

| Classe | Table | Remarques |
|---|---|---|
| `Utilisateur` | `utilisateur` | email unique, mot de passe haché |
| `Categorie` | `categorie` | appartient à un utilisateur |
| `OperationFinanciere` (abstraite) | `operation_financiere` | héritage `SINGLE_TABLE`, colonne `type_operation` |
| `Revenu` | (même table) | attribut `source` |
| `Depense` | (même table) | `id_categorie` : une dépense a une seule catégorie |
| `Rapport` | `rapport` | contient les Value Objects `Periode` et `ResumeFinancier` |

Relations : un utilisateur possède plusieurs opérations, catégories et rapports ; une dépense appartient à une seule catégorie ; un rapport possède une période et un résumé (Value Objects `@Embedded`).

## Écarts assumés par rapport au diagramme UML

| UML | Réalisation | Raison |
|---|---|---|
| `PostgreSQL...Repository` | Interfaces Spring Data JPA | Le projet utilise MySQL ; Spring génère l'implémentation |
| `sauvegarder / rechercherParId...` | `save / findById...` | Noms standard de Spring Data |
| `connecter(...) : boolean` | retourne un jeton (`AuthResponse`) | Le frontend a besoin d'un jeton pour les requêtes suivantes |
| `exporter(rapport) : Fichier` | `FichierExporte` (nom, type, contenu) | `Fichier` n'existe pas en Java ; un record porte le contenu |
| `Rapport.getResume()` | présent | Le résumé est stocké dans le rapport |
| Classes `Service...` | ajout de `ServiceUtilisateur` | Profil et mot de passe (SRP) : absent du diagramme mais exigé par le sujet |
