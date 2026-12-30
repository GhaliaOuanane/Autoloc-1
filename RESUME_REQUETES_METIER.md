# ✅ Résumé - Requêtes Métier (Keyword & JPQL)

## 🎯 Ce qui a été réalisé

### 7 Requêtes métier implémentées

#### 🔑 Requêtes KEYWORD (3)

1. **Contrats d'un client par nom et prénom**
   - Repository: `IContratRepository.findByReservationClientNomAndReservationClientPrenom()`
   - Endpoint: `GET /api/requetes/contrats/client?nom=...&prenom=...`

2. **Réservations client-véhicule par période**
   - Repository: `IReservationRepository.findByClientAndVehiculeAndDateFinBetweenOrderByDateFinDesc()`
   - Endpoint: `GET /api/requetes/reservations/client-vehicule?clientId=...&vehiculeId=...&dateFinDebut=...&dateFinFin=...`

3. **Agences avec contrat supérieur à un montant**
   - Repository: `IAgenceRepository.findAgencesAvecContratSuperieurA()`
   - Endpoint: `GET /api/requetes/agences/contrat-superieur?montant=...`

#### 📝 Requêtes JPQL (4)

4. **Véhicules disponibles par ville, catégorie et période**
   - Repository: `IVehiculeRepository.findVehiculesDisponiblesParVilleCategorieEtPeriode()`
   - Endpoint: `GET /api/requetes/vehicules/disponibles?ville=...&categorie=...&dateDebut=...&dateFin=...`
   - Logique: Exclut les véhicules avec réservations chevauchantes

5. **Chiffre d'affaires par agence**
   - Repository: `IContratRepository.calculerChiffreAffairesParAgence()`
   - Endpoint: `GET /api/requetes/chiffre-affaires`
   - Résultat: Somme des montants de contrats par agence

6. **Contrats arrivant à échéance sous N heures**
   - Repository: `IContratRepository.findContratsEcheanceSousNHeures()`
   - Endpoint: `GET /api/requetes/contrats/echeance?heures=...`

7. **Top 5 des clients par nombre de réservations**
   - Repository: `IReservationRepository.findTop5ClientsByNombreReservations()`
   - Endpoint: `GET /api/requetes/clients/top5`
   - Résultat: Classement décroissant des clients

---

## 📁 Fichiers créés/modifiés

### Repositories (mis à jour)
```
src/main/java/tn/esprit/autoloc/repository/
├── IContratRepository.java (+ 3 méthodes)
├── IReservationRepository.java (+ 2 méthodes)
├── IAgenceRepository.java (+ 1 méthode)
└── IVehiculeRepository.java (+ 1 méthode)
```

### Services
```
src/main/java/tn/esprit/autoloc/service/
├── IRequeteService.java (nouveau - interface)
└── RequeteServiceImpl.java (nouveau - implémentation)
```

### Contrôleur
```
src/main/java/tn/esprit/autoloc/web/controller/
└── RequeteController.java (nouveau - 7 endpoints)
```

### DTOs
```
src/main/java/tn/esprit/autoloc/web/dto/
├── ClientStatistiqueDTO.java (nouveau)
└── ChiffreAffairesDTO.java (nouveau)
```

### Documentation
```
docs/
└── ATELIER_REQUETES_METIER.md (nouveau)

TEST_REQUETES_POSTMAN.md (nouveau)
RESUME_REQUETES_METIER.md (ce fichier)
```

---

## 🔍 Comparaison des approches

### Requêtes KEYWORD

**Avantages :**
- ✅ Syntaxe simple (nommage de méthode)
- ✅ Génération automatique du SQL
- ✅ Pas besoin d'écrire de requête
- ✅ Type-safe au niveau méthode

**Inconvénients :**
- ❌ Noms de méthodes peuvent être très longs
- ❌ Limité pour requêtes complexes
- ❌ Pas d'agrégations complexes

**Exemple :**
```java
findByReservationClientNomAndReservationClientPrenom(String nom, String prenom)
```

### Requêtes JPQL

**Avantages :**
- ✅ Requêtes complexes possibles
- ✅ Agrégations (SUM, COUNT, AVG, etc.)
- ✅ Sous-requêtes supportées
- ✅ Syntaxe SQL-like lisible
- ✅ Contrôle total de la requête

**Inconvénients :**
- ❌ Nécessite annotation @Query
- ❌ Risque d'erreurs de syntaxe
- ❌ Moins de vérification à la compilation

**Exemple :**
```java
@Query("SELECT v FROM Vehicule v WHERE v.agence.ville = :ville AND ...")
List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville);
```

---

## 🧪 Tests à réaliser

### 7 endpoints à tester avec Postman

| # | Type | Endpoint | Paramètres |
|---|------|----------|------------|
| 1 | KEYWORD | `/contrats/client` | nom, prenom |
| 2 | KEYWORD | `/reservations/client-vehicule` | clientId, vehiculeId, dates |
| 3 | KEYWORD | `/agences/contrat-superieur` | montant |
| 4 | JPQL | `/vehicules/disponibles` | ville, categorie, dates |
| 5 | JPQL | `/chiffre-affaires` | - |
| 6 | JPQL | `/contrats/echeance` | heures |
| 7 | JPQL | `/clients/top5` | - |

---

## 📊 Statistiques du code

### Lignes de code ajoutées
- Repositories: ~80 lignes
- Services: ~180 lignes
- Contrôleur: ~160 lignes
- DTOs: ~40 lignes
- **Total: ~460 lignes**

### Annotations utilisées
- `@Query`: 5 fois
- `@Param`: 7 fois
- `@Service`, `@RestController`: 2 fois
- `@Operation`, `@ApiResponse`: 7 fois chacune

---

## 🎓 Concepts clés

### 1. Navigation d'entités (Keyword)
```java
// findBy + Reservation + Client + Nom
// Navigue de Contrat → Reservation → Client → nom
findByReservationClientNom(String nom)
```

### 2. Opérateurs de comparaison
- `Between`: Entre deux valeurs
- `GreaterThan`, `LessThan`: Comparaisons
- `Like`: Recherche textuelle partielle
- `In`, `NotIn`: Appartenance à une liste

### 3. Tri et limitation
- `OrderBy...Desc`: Tri décroissant
- `OrderBy...Asc`: Tri croissant
- `.limit(5)` dans le service pour Top N

### 4. JPQL - Agrégations
```java
SELECT SUM(c.montantTotal)  // Somme
SELECT COUNT(r)              // Comptage
SELECT AVG(c.montantTotal)   // Moyenne
GROUP BY v.agence            // Regroupement
```

### 5. JPQL - Sous-requêtes
```java
WHERE v.idVehicule NOT IN (
    SELECT r.vehicule.idVehicule FROM Reservation r
    WHERE ...
)
```

---

## 🚀 Prochaines étapes

### 1. Démarrer l'application
```bash
# Depuis IntelliJ, exécuter AutolocApiApplication.java
```

### 2. Accéder à Swagger
```
http://localhost:8080/swagger-ui.html
```
Chercher la section **"Requêtes Métier"**

### 3. Créer des données de test
- 2 agences
- 3 clients
- 5 véhicules
- 10 réservations
- 10 contrats

### 4. Tester avec Postman
Suivre le guide `TEST_REQUETES_POSTMAN.md`

### 5. Prendre les captures d'écran
- 7 captures obligatoires (une par requête)
- Montrer URL + paramètres + résultat JSON

---

## 📸 Livrables attendus

### Code source
- [x] 7 méthodes dans les repositories
- [x] Interface + Implémentation du service
- [x] Contrôleur avec 7 endpoints
- [x] 2 DTOs pour les résultats agrégés
- [x] Annotations Swagger complètes

### Documentation
- [x] ATELIER_REQUETES_METIER.md (guide complet)
- [x] TEST_REQUETES_POSTMAN.md (guide de test)
- [x] RESUME_REQUETES_METIER.md (ce fichier)

### Tests
- [ ] 7 captures d'écran Postman
- [ ] Données de test créées
- [ ] Tous les endpoints testés

### Git
- [ ] Commit avec message descriptif
- [ ] Push sur GitHub

---

## 🎯 Points clés à retenir

1. **Keyword = Simple & Rapide**
   - Pour requêtes simples avec navigation directe
   - Nommage de méthode génère le SQL

2. **JPQL = Puissant & Flexible**
   - Pour requêtes complexes avec agrégations
   - Syntaxe proche de SQL

3. **@Query toujours nécessaire pour JPQL**
   - Avec @Param pour les paramètres nommés

4. **Object[] pour résultats multiples**
   - Convertir en DTO dans le service
   - Meilleure lisibilité pour l'API

5. **Logs structurés**
   - Facilite le debugging
   - Trace chaque requête exécutée

---

## 🔗 Liens utiles

**GitHub:** https://github.com/GhaliaOuanane/Autoloc-1.git

**Swagger UI:** http://localhost:8080/swagger-ui.html

**Documentation Spring Data JPA:**
- [Query Methods](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#jpa.query-methods)
- [JPQL](https://docs.oracle.com/javaee/7/tutorial/persistence-querylanguage.htm)

---

**🎉 Toutes les requêtes sont implémentées et prêtes à être testées !**

**Prochaine étape : Tests Postman + Captures d'écran**
