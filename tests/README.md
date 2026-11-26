# Tests

Maven exige que les tests Java se trouvent dans `backend/src/test/java` : c'est là qu'ils sont.
Ce dossier `tests/` sert de point d'entrée pour les retrouver.

| Fichier | Type | Ce qui est testé |
|---|---|---|
| `service/ServiceAuthentificationTest` | Unitaire (Mockito) | Inscription, email déjà utilisé, connexion, mauvais mot de passe, déconnexion |
| `service/ServiceOperationTest` | Unitaire (Mockito) | Ajout revenu / dépense, modification, suppression, catégorie d'un autre utilisateur |
| `service/ServiceCategorieTest` | Unitaire (Mockito) | Création, nom en double, suppression refusée si la catégorie est utilisée |
| `service/ServiceAnalyseFinanciereTest` | Unitaire (JUnit) | Calcul du solde, taux d'épargne, totaux d'une période |
| `pattern/ExportateursTest` | Unitaire (JUnit) | Factory, exports CSV / PDF / Excel, Builder, Value Object Periode |
| `pattern/AdaptateurHachageMotDePasseTest` | Unitaire (JUnit) | Hachage BCrypt via l'Adapter |
| `integration/ApplicationIntegrationTest` | Intégration (Spring Boot Test + H2) | Parcours complet de l'API, protection des données entre utilisateurs, dashboard, rapports |

## Lancer les tests

```bash
cd backend
mvn test
```

Les tests d'intégration utilisent une base H2 en mémoire : **MySQL n'a pas besoin d'être démarré** pour les lancer.
