# Design Patterns utilisés

## 1. Repository
- **Pourquoi** : séparer l'accès aux données de la logique métier. Les services ne connaissent pas MySQL.
- **Classes** : `UtilisateurRepository`, `CategorieRepository`, `OperationRepository`, `RapportRepository` (package `repository`).
- **Exemple** :
  ```java
  public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
      Optional<Utilisateur> findByEmail(String email);
  }
  ```
  `ServiceAuthentification` appelle `findByEmail(...)` sans savoir comment la base fonctionne.

## 2. Service Layer
- **Pourquoi** : centraliser les opérations métier au même endroit pour que les controllers restent simples.
- **Classes** : `ServiceAuthentification`, `ServiceUtilisateur`, `ServiceCategorie`, `ServiceOperation`, `ServiceAnalyseFinanciere`, `ServiceGenerationRapport`.
- **Exemple** : `RevenuController.ajouter(...)` ne fait qu'une chose : `serviceOperation.ajouterRevenu(...)`.

## 3. Strategy
- **Pourquoi** : trois façons d'exporter un rapport (PDF, Excel, CSV), interchangeables.
- **Classes** : interface `ExportateurRapport` ; `ExportateurPDF`, `ExportateurExcel`, `ExportateurCSV` (package `pattern.strategy`).
- **Exemple** : `ServiceGenerationRapport` appelle `exportateur.exporter(rapport)` sans savoir quel format il manipule.
- **Bénéfice** : ajouter un format JSON = créer une classe `ExportateurJSON` annotée `@Component`. Rien d'autre à modifier.

## 4. Builder
- **Pourquoi** : un rapport demande plusieurs éléments (utilisateur, période, résumé, format). Le builder les ajoute étape par étape et vérifie qu'aucun ne manque.
- **Classe** : `RapportBuilder` (package `pattern.builder`).
- **Exemple** :
  ```java
  Rapport rapport = new RapportBuilder()
          .pourUtilisateur(utilisateur)
          .surPeriode(periode)
          .avecResume(resume)
          .auFormat(FormatExport.PDF)
          .build();   // lève IllegalStateException s'il manque un élément
  ```

## 5. Factory Method
- **Pourquoi** : choisir le bon exportateur selon le format demandé, sans `if/else` dans le service.
- **Classe** : `ExportateurFactory.creer(FormatExport)` (package `pattern.factory`).
- **Fonctionnement** : Spring injecte la liste de tous les `ExportateurRapport` ; la factory les range par format.
  ```java
  ExportateurRapport exportateur = exportateurFactory.creer(FormatExport.EXCEL);
  ```

## 6. Adapter
- **Pourquoi** : intégrer BCrypt (bibliothèque externe, méthodes `encode` / `matches`) à notre propre interface (`encoder` / `verifier`).
- **Classes** : interface `HacheurMotDePasse`, adaptateur `AdaptateurHachageMotDePasse` (package `pattern.adapter`).
- **Bénéfice** : changer d'algorithme de hachage ne modifie que l'adaptateur ; les services ne bougent pas.

## 7. Value Object
- **Pourquoi** : une période ou un résumé n'ont pas d'identité, seulement des valeurs, et ne doivent jamais changer après création.
- **Classes** : `Periode(dateDebut, dateFin)` et `ResumeFinancier(totalRevenus, totalDepenses, solde, tauxEpargne)` : des `record` Java (immuables).
- **Exemple** :
  ```java
  ResumeFinancier resume = ResumeFinancier.de(new BigDecimal("1000"), new BigDecimal("250"));
  // totalRevenus=1000.00, totalDepenses=250.00, solde=750.00, tauxEpargne=75.00
  ```
  `Periode` refuse à la construction une date de fin antérieure au début.

## Patterns volontairement non ajoutés
Pas de Singleton, Observer ou Decorator : ils n'apporteraient rien ici et compliqueraient le code.
