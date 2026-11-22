# Atelier Services d'Affectation - Guide Complet

## 📋 Table des matières
1. [Vue d'ensemble](#vue-densemble)
2. [Architecture](#architecture)
3. [Les 5 Services d'Affectation](#les-5-services-daffectation)
4. [DTOs et Mappers](#dtos-et-mappers)
5. [Tests avec Postman](#tests-avec-postman)
6. [Scénarios de test](#scénarios-de-test)

---

## 🎯 Vue d'ensemble

Les **services d'affectation** gèrent les relations et associations entre les différentes entités du système Autoloc. Ils permettent de :
- Associer des réservations à des clients
- Affecter des équipements aux véhicules
- Créer des maintenances pour les véhicules
- Générer des contrats pour les réservations
- Créer des réservations avec leurs contrats en une seule opération

### Principe IMPORTANT
✅ **Les services retournent des DTOs** (pas des entités directement)
✅ **Les contrôleurs exposent uniquement les services** (pas de logique métier dans les controllers)
✅ **Validation automatique avec @Valid** sur les DTOs

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    AffectationController                     │
│  (@RestController - Expose les endpoints REST)              │
└──────────────────────┬──────────────────────────────────────┘
                       │ Appelle
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                  IAffectationService                         │
│              (Interface des services)                        │
└──────────────────────┬──────────────────────────────────────┘
                       │ Implémenté par
                       ▼
┌─────────────────────────────────────────────────────────────┐
│               AffectationServiceImpl                         │
│  (@Service - Logique métier + transactions)                 │
│  • Validation des données                                    │
│  • Gestion des relations entre entités                       │
│  • Calcul des montants                                       │
│  • Mise à jour des statuts                                   │
└──────────────────────┬──────────────────────────────────────┘
                       │ Utilise
                       ▼
┌─────────────────────────────────────────────────────────────┐
│            Repositories + Mappers                            │
│  • IReservationRepository, IClientRepository, etc.          │
│  • VehiculeMapper, ContratMapper, etc.                      │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔧 Les 5 Services d'Affectation

### 1️⃣ affecterReservationAClient
**But :** Associer une réservation existante à un client

**Signature :**
```java
ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom)
```

**Fonctionnement :**
1. Recherche la réservation par son ID
2. Recherche le client par nom et prénom
3. Associe le client à la réservation
4. Retourne les informations complètes (réservation + client + véhicule)

**Endpoint REST :**
```
POST /api/affectations/reservation/{idReservation}/client?nom=Dupont&prenom=Jean
```

---

### 2️⃣ affecterVehiculeAEquipement
**But :** Ajouter un équipement à un véhicule (GPS, siège bébé, etc.)

**Signature :**
```java
VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement)
```

**Fonctionnement :**
1. Recherche le véhicule par son ID
2. Recherche l'équipement par son ID
3. Ajoute l'équipement à la liste des équipements du véhicule
4. Retourne les informations du véhicule avec ses équipements

**Endpoint REST :**
```
POST /api/affectations/vehicule/{idVehicule}/equipement/{idEquipement}
```

---

### 3️⃣ affecterMaintenanceAVehicule
**But :** Créer une maintenance et l'affecter à un véhicule

**Signature :**
```java
VehiculeDTO affecterMaintenanceAVehicule(String description, String immatriculation)
```

**Fonctionnement :**
1. Recherche le véhicule par son immatriculation
2. Crée une nouvelle maintenance avec :
   - Description fournie
   - Date de début = aujourd'hui
   - Date de fin = aujourd'hui + 7 jours
3. Change le statut du véhicule en **MAINTENANCE**
4. Retourne les informations du véhicule

**Endpoint REST :**
```
POST /api/affectations/vehicule/maintenance?description=Vidange&immatriculation=123TUN4567
```

---

### 4️⃣ affecterContratAReservation
**But :** Créer un contrat pour une réservation existante

**Signature :**
```java
ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin)
```

**Fonctionnement :**
1. Recherche la réservation par ses dates de début et fin
2. Vérifie qu'il n'existe pas déjà un contrat
3. Calcule le montant total : `tarifJournalier × nombre de jours`
4. Crée le contrat avec :
   - Date de signature fournie
   - Montant calculé
   - Statut valide = true
5. Change le statut de la réservation en **CONFIRMEE**
6. Retourne les informations du contrat

**Endpoint REST :**
```
POST /api/affectations/contrat/reservation?dateSignature=2024-01-15&dateDebut=2024-01-20&dateFin=2024-01-25
```

---

### 5️⃣ creerReservationEtContratAssocie
**But :** Créer une réservation ET son contrat en une seule transaction

**Signature :**
```java
ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO)
```

**Fonctionnement :**
1. Valide les données du DTO (avec @Valid)
2. Vérifie que la date de fin est après la date de début
3. Vérifie que le client existe
4. Vérifie que le véhicule existe et est **DISPONIBLE**
5. Crée la réservation avec statut **CONFIRMEE**
6. Crée le contrat associé
7. Change le statut du véhicule en **LOUE**
8. Retourne les informations complètes

**Endpoint REST :**
```
POST /api/affectations/reservation-contrat
Content-Type: application/json

{
  "dateDebut": "2024-02-01",
  "dateFin": "2024-02-10",
  "clientId": 1,
  "vehiculeId": 2,
  "dateSignature": "2024-01-25",
  "montantTotal": 450.00,
  "valide": true
}
```

---

## 📦 DTOs et Mappers

### DTOs créés pour les affectations

#### 1. ReservationResponseDTO
```java
public class ReservationResponseDTO {
    private Long idReservation;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;
    private BigDecimal montantTotal;
    
    // Informations du client
    private Long clientId;
    private String clientNom;
    private String clientPrenom;
    private String clientEmail;
    
    // Informations du véhicule
    private Long vehiculeId;
    private String vehiculeMarque;
    private String vehiculeModele;
    private String vehiculeImmatriculation;
    
    // Informations du contrat (si existant)
    private Long contratId;
    private LocalDate contratDateSignature;
    private Boolean contratValide;
}
```

#### 2. ReservationWithContratRequestDTO
```java
public class ReservationWithContratRequestDTO {
    @NotNull(message = "La date de début est obligatoire")
    @FutureOrPresent
    private LocalDate dateDebut;
    
    @NotNull(message = "La date de fin est obligatoire")
    @Future
    private LocalDate dateFin;
    
    @NotNull(message = "Le client est obligatoire")
    private Long clientId;
    
    @NotNull(message = "Le véhicule est obligatoire")
    private Long vehiculeId;
    
    @NotNull(message = "La date de signature est obligatoire")
    @PastOrPresent
    private LocalDate dateSignature;
    
    @NotNull(message = "Le montant total est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal montantTotal;
    
    private Boolean valide = true;
}
```

### Mappers utilisés
- **VehiculeMapper** : Entity ↔ VehiculeDTO
- **ContratMapper** : Entity ↔ ContratDTO
- **ReservationMapper** : (non utilisé directement, conversion manuelle)
- **ClientMapper**, **EquipementMapper**, **MaintenanceMapper**

---

## 🧪 Tests avec Postman

### Configuration Postman
1. **Base URL :** `http://localhost:8080/api`
2. **Headers :**
   - `Content-Type: application/json`
   - `Accept: application/json`

### Collection de tests

#### Test 1 : Affecter une réservation à un client
```http
POST http://localhost:8080/api/affectations/reservation/1/client?nom=Dupont&prenom=Jean
```

**Réponse attendue (200 OK) :**
```json
{
  "idReservation": 1,
  "dateDebut": "2024-02-01",
  "dateFin": "2024-02-10",
  "statut": "EN_ATTENTE",
  "montantTotal": 450.00,
  "clientId": 1,
  "clientNom": "Dupont",
  "clientPrenom": "Jean",
  "clientEmail": "jean.dupont@email.com",
  "vehiculeId": 2,
  "vehiculeMarque": "Renault",
  "vehiculeModele": "Clio",
  "vehiculeImmatriculation": "123TUN4567"
}
```

---

#### Test 2 : Affecter un équipement à un véhicule
```http
POST http://localhost:8080/api/affectations/vehicule/2/equipement/1
```

**Réponse attendue (200 OK) :**
```json
{
  "idVehicule": 2,
  "immatriculation": "123TUN4567",
  "marque": "Renault",
  "modele": "Clio",
  "categorie": "ECONOMIQUE",
  "tarifJournalier": 50.00,
  "statut": "DISPONIBLE",
  "agenceId": 1,
  "equipements": [
    {
      "idEquipement": 1,
      "libelle": "GPS"
    }
  ]
}
```

---

#### Test 3 : Affecter une maintenance à un véhicule
```http
POST http://localhost:8080/api/affectations/vehicule/maintenance?description=Vidange et révision complète&immatriculation=123TUN4567
```

**Réponse attendue (200 OK) :**
```json
{
  "idVehicule": 2,
  "immatriculation": "123TUN4567",
  "marque": "Renault",
  "modele": "Clio",
  "categorie": "ECONOMIQUE",
  "tarifJournalier": 50.00,
  "statut": "MAINTENANCE",
  "agenceId": 1
}
```

---

#### Test 4 : Affecter un contrat à une réservation
```http
POST http://localhost:8080/api/affectations/contrat/reservation?dateSignature=2024-01-25&dateDebut=2024-02-01&dateFin=2024-02-10
```

**Réponse attendue (200 OK) :**
```json
{
  "idContrat": 1,
  "dateSignature": "2024-01-25",
  "montantTotal": 450.00,
  "valide": true,
  "reservationId": 1
}
```

---

#### Test 5 : Créer réservation + contrat en une opération
```http
POST http://localhost:8080/api/affectations/reservation-contrat
Content-Type: application/json

{
  "dateDebut": "2024-03-01",
  "dateFin": "2024-03-10",
  "clientId": 1,
  "vehiculeId": 3,
  "dateSignature": "2024-02-20",
  "montantTotal": 540.00,
  "valide": true
}
```

**Réponse attendue (201 CREATED) :**
```json
{
  "idReservation": 2,
  "dateDebut": "2024-03-01",
  "dateFin": "2024-03-10",
  "statut": "CONFIRMEE",
  "montantTotal": 540.00,
  "clientId": 1,
  "clientNom": "Dupont",
  "clientPrenom": "Jean",
  "clientEmail": "jean.dupont@email.com",
  "vehiculeId": 3,
  "vehiculeMarque": "Peugeot",
  "vehiculeModele": "308",
  "vehiculeImmatriculation": "456TUN7890",
  "contratId": 2,
  "contratDateSignature": "2024-02-20",
  "contratValide": true
}
```

---

## 📊 Scénarios de test

### Scénario complet : Location d'un véhicule

1. **Créer un client** (si non existant)
   ```http
   POST /api/clients
   ```

2. **Créer un véhicule** (si non existant)
   ```http
   POST /api/vehicules
   ```

3. **Ajouter un équipement au véhicule**
   ```http
   POST /api/affectations/vehicule/2/equipement/1
   ```

4. **Créer une réservation avec contrat**
   ```http
   POST /api/affectations/reservation-contrat
   ```

5. **Vérifier le statut du véhicule** (doit être LOUE)
   ```http
   GET /api/vehicules/2
   ```

### Scénario : Maintenance d'un véhicule

1. **Affecter une maintenance**
   ```http
   POST /api/affectations/vehicule/maintenance
   ```

2. **Vérifier le statut** (doit être MAINTENANCE)
   ```http
   GET /api/vehicules/2
   ```

---

## ⚠️ Gestion des erreurs

### Erreurs courantes

| Code | Erreur | Solution |
|------|--------|----------|
| 404 | Réservation introuvable | Vérifier l'ID de la réservation |
| 404 | Client introuvable | Vérifier nom et prénom du client |
| 404 | Véhicule introuvable | Vérifier l'ID ou l'immatriculation |
| 400 | Véhicule non disponible | Choisir un véhicule avec statut DISPONIBLE |
| 400 | Contrat déjà existant | La réservation a déjà un contrat |
| 400 | Date de fin avant date de début | Corriger les dates |

---

## 🎓 Points clés à retenir

1. **Séparation des responsabilités**
   - Controller = Exposition REST uniquement
   - Service = Logique métier + validation
   - Repository = Accès aux données

2. **Utilisation des DTOs**
   - Toutes les réponses sont des DTOs
   - Validation avec annotations Bean Validation
   - Conversion Entity ↔ DTO via Mappers

3. **Transactions**
   - `@Transactional` au niveau service
   - Garantit la cohérence des données
   - Rollback automatique en cas d'erreur

4. **Logging**
   - `@Slf4j` pour tracer les opérations
   - Messages clairs et informatifs
   - Aide au débogage

5. **Documentation API**
   - Annotations Swagger (@Operation, @ApiResponse)
   - Documentation accessible via `/swagger-ui.html`
   - Facilite les tests et l'intégration

---

## 📝 Checklist de livraison

- [x] 5 méthodes dans IAffectationService
- [x] Implémentation dans AffectationServiceImpl
- [x] AffectationController avec 5 endpoints
- [x] DTOs créés (ReservationResponseDTO, ReservationWithContratRequestDTO, etc.)
- [x] Mappers créés (VehiculeMapper, ContratMapper, etc.)
- [x] Méthode ajoutée dans IReservationRepository
- [x] Annotations Swagger complètes
- [x] Documentation technique
- [ ] Captures d'écran Postman (à faire après tests)
- [ ] Commit et push sur GitHub

---

**Auteur:** Projet Autoloc - Spring Boot  
**Date:** 2024  
**Version:** 1.0
