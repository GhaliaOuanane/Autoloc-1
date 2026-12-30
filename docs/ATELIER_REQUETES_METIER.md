# Atelier Requêtes Métier - Guide Complet

## 📋 Table des matières
1. [Vue d'ensemble](#vue-densemble)
2. [Requêtes Keyword (Spring Data JPA)](#requêtes-keyword)
3. [Requêtes JPQL](#requêtes-jpql)
4. [Tests Postman](#tests-postman)
5. [Exemples de résultats](#exemples-de-résultats)

---

## 🎯 Vue d'ensemble

Cet atelier implémente **7 requêtes métier** personnalisées :
- **3 requêtes Keyword** (nommage de méthodes Spring Data JPA)
- **4 requêtes JPQL** (Java Persistence Query Language avec @Query)

Toutes les requêtes sont exposées via des endpoints REST et testables avec Postman/Swagger.

---

## 🔑 Requêtes Keyword (Spring Data JPA)

Les requêtes Keyword utilisent le système de nommage de Spring Data JPA pour générer automatiquement les requêtes SQL.

### Requête 1 : Contrats d'un client

**Besoin métier :** Récupérer la liste des contrats d'un client par nom et prénom

**Repository :** `IContratRepository`
```java
List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);
```

**Endpoint REST :**
```
GET /api/requetes/contrats/client?nom=Dupont&prenom=Jean
```

**Explication du nommage :**
- `findBy` : Commence toute requête de recherche
- `Reservation` : Navigue vers l'entité Reservation (depuis Contrat)
- `Client` : Navigue vers l'entité Client (depuis Reservation)
- `Nom` : Filtre sur le champ nom
- `And` : Opérateur logique ET
- `Prenom` : Filtre sur le champ prenom

**SQL généré (approximatif) :**
```sql
SELECT c.* FROM contrat c
JOIN reservation r ON c.reservation_id = r.id_reservation
JOIN client cl ON r.client_id = cl.id_client
WHERE cl.nom = ? AND cl.prenom = ?
```

---

### Requête 2 : Réservations d'un client pour un véhicule

**Besoin métier :** Liste des réservations d'un client pour un véhicule donné dont la date de fin est entre deux dates, ordonnée par date de fin décroissante

**Repository :** `IReservationRepository`
```java
List<Reservation> findByClientAndVehiculeAndDateFinBetweenOrderByDateFinDesc(
    Client client, 
    Vehicule vehicule, 
    LocalDate dateFinDebut, 
    LocalDate dateFinFin
);
```

**Endpoint REST :**
```
GET /api/requetes/reservations/client-vehicule?clientId=1&vehiculeId=2&dateFinDebut=2024-01-01&dateFinFin=2024-12-31
```

**Explication du nommage :**
- `findBy` : Recherche
- `Client` : Filtre sur le client
- `And` : ET logique
- `Vehicule` : Filtre sur le véhicule
- `And` : ET logique
- `DateFinBetween` : Date de fin entre deux valeurs
- `OrderBy` : Tri
- `DateFinDesc` : Par date de fin décroissante

---

### Requête 3 : Agences avec contrat supérieur à un montant

**Besoin métier :** Liste des agences qui ont au moins un contrat dont le montant total est supérieur à un montant donné

**Repository :** `IAgenceRepository`
```java
@Query("SELECT DISTINCT v.agence FROM Vehicule v " +
       "JOIN v.reservations r " +
       "JOIN r.contrat c " +
       "WHERE c.montantTotal > :montant")
List<Agence> findAgencesAvecContratSuperieurA(@Param("montant") BigDecimal montant);
```

**Note :** Cette requête utilise @Query car elle nécessite DISTINCT et une navigation complexe.

**Endpoint REST :**
```
GET /api/requetes/agences/contrat-superieur?montant=500.00
```

---

## 📝 Requêtes JPQL

Les requêtes JPQL permettent des requêtes plus complexes avec une syntaxe proche de SQL mais orientée objet.

### Requête 4 : Véhicules disponibles

**Besoin métier :** Véhicules disponibles pour une ville, catégorie et période données, en excluant ceux ayant une réservation chevauchante

**Repository :** `IVehiculeRepository`
```java
@Query("SELECT v FROM Vehicule v " +
       "WHERE v.agence.ville = :ville " +
       "AND v.categorie = :categorie " +
       "AND v.statut = 'DISPONIBLE' " +
       "AND v.idVehicule NOT IN (" +
       "    SELECT r.vehicule.idVehicule FROM Reservation r " +
       "    WHERE (r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut)" +
       ")")
List<Vehicule> findVehiculesDisponiblesParVilleCategorieEtPeriode(
    @Param("ville") String ville,
    @Param("categorie") CategorieVehicule categorie,
    @Param("dateDebut") LocalDate dateDebut,
    @Param("dateFin") LocalDate dateFin
);
```

**Endpoint REST :**
```
GET /api/requetes/vehicules/disponibles?ville=Tunis&categorie=ECONOMIQUE&dateDebut=2024-12-01&dateFin=2024-12-10
```

**Logique de chevauchement :**
Deux périodes se chevauchent si :
- La date de début de la réservation ≤ date de fin recherchée
- ET la date de fin de la réservation ≥ date de début recherchée

---

### Requête 5 : Chiffre d'affaires par agence

**Besoin métier :** Calculer le chiffre d'affaires (somme des montants de contrats) par agence

**Repository :** `IContratRepository`
```java
@Query("SELECT v.agence.idAgence, v.agence.nom, SUM(c.montantTotal) " +
       "FROM Contrat c " +
       "JOIN c.reservation r " +
       "JOIN r.vehicule v " +
       "WHERE c.valide = true " +
       "GROUP BY v.agence.idAgence, v.agence.nom")
List<Object[]> calculerChiffreAffairesParAgence();
```

**Endpoint REST :**
```
GET /api/requetes/chiffre-affaires
```

**Résultat :** Liste de `ChiffreAffairesDTO`
```json
[
  {
    "agenceId": 1,
    "agenceNom": "Agence Tunis Centre",
    "chiffreAffaires": 15000.00
  }
]
```

---

### Requête 6 : Contrats arrivant à échéance

**Besoin métier :** Contrats arrivant à échéance sous N heures

**Repository :** `IContratRepository`
```java
@Query("SELECT c FROM Contrat c WHERE c.reservation.dateFin <= :dateTime AND c.valide = true")
List<Contrat> findContratsEcheanceSousNHeures(@Param("dateTime") LocalDateTime dateTime);
```

**Endpoint REST :**
```
GET /api/requetes/contrats/echeance?heures=48
```

**Logique :** 
- Calcule dateTime = maintenant + N heures
- Récupère les contrats dont la date de fin de réservation ≤ dateTime

---

### Requête 7 : Top 5 des clients

**Besoin métier :** Top 5 des clients par nombre de réservations

**Repository :** `IReservationRepository`
```java
@Query("SELECT r.client, COUNT(r) as nbReservations " +
       "FROM Reservation r " +
       "GROUP BY r.client " +
       "ORDER BY nbReservations DESC")
List<Object[]> findTop5ClientsByNombreReservations();
```

**Endpoint REST :**
```
GET /api/requetes/clients/top5
```

**Résultat :** Liste de `ClientStatistiqueDTO`
```json
[
  {
    "clientId": 1,
    "nom": "Dupont",
    "prenom": "Jean",
    "email": "jean.dupont@email.com",
    "nombreReservations": 15
  }
]
```

---

## 🧪 Tests Postman

### Prérequis
1. Démarrer l'application Spring Boot
2. Avoir créé des données de test (clients, véhicules, réservations, contrats)
3. Ouvrir Postman ou Swagger UI

### Test 1 : Contrats d'un client (KEYWORD)

**Requête :**
```
GET http://localhost:8080/api/requetes/contrats/client?nom=Dupont&prenom=Jean
```

**Résultat attendu :**
```json
[
  {
    "idContrat": 1,
    "dateSignature": "2024-11-25",
    "montantTotal": 450.00,
    "valide": true,
    "reservation": {
      "idReservation": 1,
      "dateDebut": "2024-12-01",
      "dateFin": "2024-12-10"
    }
  }
]
```

📸 **CAPTURE OBLIGATOIRE**

---

### Test 2 : Réservations client-véhicule (KEYWORD)

**Requête :**
```
GET http://localhost:8080/api/requetes/reservations/client-vehicule?clientId=1&vehiculeId=2&dateFinDebut=2024-01-01&dateFinFin=2024-12-31
```

**Résultat attendu :** Liste des réservations triées par date de fin décroissante

📸 **CAPTURE OBLIGATOIRE**

---

### Test 3 : Agences avec contrat > montant (KEYWORD)

**Requête :**
```
GET http://localhost:8080/api/requetes/agences/contrat-superieur?montant=500.00
```

**Résultat attendu :** Liste des agences ayant au moins un contrat > 500€

📸 **CAPTURE OBLIGATOIRE**

---

### Test 4 : Véhicules disponibles (JPQL)

**Requête :**
```
GET http://localhost:8080/api/requetes/vehicules/disponibles?ville=Tunis&categorie=ECONOMIQUE&dateDebut=2025-01-15&dateFin=2025-01-25
```

**Résultat attendu :** Liste des véhicules disponibles sans réservation chevauchante

📸 **CAPTURE OBLIGATOIRE**

---

### Test 5 : Chiffre d'affaires par agence (JPQL)

**Requête :**
```
GET http://localhost:8080/api/requetes/chiffre-affaires
```

**Résultat attendu :**
```json
[
  {
    "agenceId": 1,
    "agenceNom": "Agence Tunis Centre",
    "chiffreAffaires": 15000.00
  },
  {
    "agenceId": 2,
    "agenceNom": "Agence Sfax",
    "chiffreAffaires": 8500.00
  }
]
```

📸 **CAPTURE OBLIGATOIRE**

---

### Test 6 : Contrats à échéance (JPQL)

**Requête :**
```
GET http://localhost:8080/api/requetes/contrats/echeance?heures=48
```

**Résultat attendu :** Liste des contrats arrivant à échéance dans les 48 heures

📸 **CAPTURE OBLIGATOIRE**

---

### Test 7 : Top 5 clients (JPQL)

**Requête :**
```
GET http://localhost:8080/api/requetes/clients/top5
```

**Résultat attendu :**
```json
[
  {
    "clientId": 1,
    "nom": "Dupont",
    "prenom": "Jean",
    "email": "jean.dupont@email.com",
    "nombreReservations": 15
  },
  {
    "clientId": 3,
    "nom": "Martin",
    "prenom": "Sophie",
    "email": "sophie.martin@email.com",
    "nombreReservations": 12
  }
]
```

📸 **CAPTURE OBLIGATOIRE**

---

## 📊 Comparaison Keyword vs JPQL

| Critère | Keyword | JPQL |
|---------|---------|------|
| **Complexité** | Simple, navigation directe | Complexe, jointures multiples |
| **Syntaxe** | Nommage de méthode | Annotation @Query |
| **Lisibilité** | Moins lisible (noms longs) | Plus lisible (SQL-like) |
| **Performance** | Optimisé automatiquement | Contrôle total |
| **Cas d'usage** | Requêtes simples | Agrégations, sous-requêtes |

---

## 📸 Checklist des livrables

### Code source
- [x] 7 méthodes dans les repositories
- [x] Interface IRequeteService
- [x] Implémentation RequeteServiceImpl
- [x] Contrôleur RequeteController
- [x] 2 DTOs (ClientStatistiqueDTO, ChiffreAffairesDTO)

### Documentation
- [x] ATELIER_REQUETES_METIER.md (ce fichier)
- [x] Annotations Swagger sur tous les endpoints

### Tests et captures
- [ ] 7 captures d'écran Postman (une par requête)
- [ ] Test avec données réelles
- [ ] Vérification des résultats

---

**Auteur:** Projet Autoloc - Spring Boot  
**Date:** 2024  
**Version:** 1.0
