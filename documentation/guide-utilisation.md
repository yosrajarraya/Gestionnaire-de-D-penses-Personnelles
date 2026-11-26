# Guide de test avec Postman

URL de base : `http://localhost:8080/api`. Le backend doit être démarré.
Pour chaque requête avec corps : onglet **Body > raw > JSON**.

## Astuce : variables Postman
Créez une variable de collection `token` et `baseUrl`. Dans l'onglet **Tests** de la requête de connexion, ajoutez :
```javascript
pm.collectionVariables.set("token", pm.response.json().token);
```
Puis, pour les requêtes protégées : onglet **Authorization > Bearer Token > `{{token}}`**.

## 1. Authentification

**Créer un compte** : `POST /auth/inscription`
```json
{ "nom": "Sara", "email": "sara@mail.com", "motDePasse": "secret123" }
```
Attendu : `201`, profil sans mot de passe. Cinq catégories de départ sont créées.
Essais d'erreur : même email -> `409` ; mot de passe trop court ou email invalide -> `400` avec le détail par champ.

**Se connecter** : `POST /auth/connexion`
```json
{ "email": "sara@mail.com", "motDePasse": "secret123" }
```
Attendu : `200` avec `token`. Mauvais mot de passe -> `401`.

**Se déconnecter** : `POST /auth/deconnexion` (Bearer token). Attendu `204` ; le jeton ne marche plus ensuite (`401`).

## 2. Profil
- `GET /profil` : `200`.
- `PUT /profil` : `{ "nom": "Sara B.", "email": "sara@mail.com" }` -> `200`.
- `PUT /profil/mot-de-passe` : `{ "ancienMotDePasse": "secret123", "nouveauMotDePasse": "nouveau456" }` -> `204`. Ancien mot de passe faux -> `400`.

## 3. Catégories
- `GET /categories` : liste.
- `POST /categories` : `{ "nom": "Sport", "description": "Salle", "couleur": "#ff5733" }` -> `201`. Couleur invalide (ex. `rouge`) -> `400`. Nom déjà pris -> `409`.
- `PUT /categories/{id}` : mêmes champs -> `200`.
- `DELETE /categories/{id}` -> `204` ; si des dépenses l'utilisent -> `409`.

## 4. Revenus
- `POST /revenus` : `{ "montant": 1500.00, "dateOperation": "2026-11-01", "description": "Salaire novembre", "source": "Employeur" }` -> `201`.
- `GET /revenus` : liste (les plus récents d'abord).
- `PUT /revenus/{id}` : mêmes champs -> `200`.
- `DELETE /revenus/{id}` -> `204`. Montant `<= 0` -> `400`.

## 5. Dépenses
Utilisez un `idCategorie` obtenu avec `GET /categories`.
- `POST /depenses` : `{ "montant": 45.50, "dateOperation": "2026-11-03", "description": "Courses", "idCategorie": 1 }` -> `201`.
- `GET /depenses`, `PUT /depenses/{id}`, `DELETE /depenses/{id}` comme pour les revenus.
- Catégorie d'un autre utilisateur ou inexistante -> `404`.

## 6. Tableau de bord
`GET /dashboard?mois=2026-11` (sans paramètre : mois en cours). Attendu : `resume` (totalRevenus, totalDepenses, solde, tauxEpargne), `depensesParCategorie`, `evolution` (6 mois).

## 7. Rapports
1. `POST /rapports` : `{ "dateDebut": "2026-11-01", "dateFin": "2026-11-30", "format": "PDF" }` -> `201` avec `idRapport` et `resume`. Dates inversées -> `400`.
2. `GET /rapports/{idRapport}/export` -> télécharge le fichier au format choisi. Dans Postman, utilisez **Send and Download**.
3. Autres formats pour le même rapport : `GET /rapports/{id}/export?format=EXCEL` ou `?format=CSV`.
4. `GET /rapports` : historique.

## 8. Vérifier l'isolation des données
Créez un 2e compte, connectez-vous, puis essayez `DELETE /revenus/{id}` avec l'id d'un revenu du 1er compte : réponse `404`. `GET /revenus` ne renvoie que ses propres revenus.

## 9. Vérifier la sécurité
Appelez `GET /revenus` sans en-tête `Authorization` : réponse `401`.
