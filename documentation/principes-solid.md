# Principes SOLID dans le projet

## S : Single Responsibility (une seule responsabilité)
Chaque service a un seul rôle :
- `ServiceAuthentification` : inscription / connexion / déconnexion
- `ServiceUtilisateur` : profil et mot de passe
- `ServiceCategorie` : catégories
- `ServiceOperation` : revenus et dépenses
- `ServiceAnalyseFinanciere` : tous les calculs (totaux, solde, dashboard)
- `ServiceGenerationRapport` : création et export des rapports

## O : Open/Closed (ouvert à l'extension, fermé à la modification)
Pour ajouter un format d'export, on **ajoute** une classe `@Component` qui implémente `ExportateurRapport`.
`ExportateurFactory` la découvre seule (Spring lui injecte la liste complète) : aucune classe existante n'est modifiée.

## L : Liskov Substitution
`Revenu` et `Depense` remplacent `OperationFinanciere` partout. Exemple dans `ServiceAnalyseFinanciere.calculerResume(List<OperationFinanciere>)` :
le code utilise uniquement `impactSurSolde()` (positif pour un revenu, négatif pour une dépense) sans jamais tester le type.
Les exportateurs utilisent de la même façon `libelleType()` et `detail()`.

## I : Interface Segregation
Interfaces petites et ciblées :
- `ExportateurRapport` : `formatGere()`, `exporter(...)`
- `HacheurMotDePasse` : `encoder(...)`, `verifier(...)`
- Repositories séparés par entité, avec seulement les méthodes utiles.

## D : Dependency Inversion
Les services dépendent d'abstractions : interfaces `*Repository`, `HacheurMotDePasse`, `ExportateurRapport` (via `ExportateurFactory`).
Spring injecte les implémentations par le constructeur :
```java
public ServiceAuthentification(UtilisateurRepository utilisateurRepository,
                               HacheurMotDePasse hacheurMotDePasse, ...) 
```
Cela permet aussi de tester les services avec des mocks Mockito, sans base de données.
