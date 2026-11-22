# 📋 Atelier DTO et Validation - Documentation Complète

## 🎯 Objectifs

1. ✅ Transformer les réponses des endpoints en utilisant des DTOs
2. ✅ Optimiser les échanges de données
3. ✅ Ajouter la validation des données avec Bean Validation
4. ✅ Créer une gestion centralisée des erreurs

---

## 📦 1. DTOs Créés

### Qu'est-ce qu'un DTO ?

**DTO (Data Transfer Object)** : Objet utilisé pour transférer des données entre les couches de l'application, spécialement entre le backend et le frontend.

### Avantages des DTOs

✅ **Découplage** : Sépare le modèle de données (entités JPA) de l'API  
✅ **Sécurité** : Ne pas exposer directement les entités avec tous leurs champs  
✅ **Optimisation** : Contrôle précis des données envoyées/reçues  
✅ **Évolution** : Modifier l'API sans changer la base de données  
✅ **Validation** : Ajouter des règles de validation spécifiques

### Liste des DTOs

| DTO | Localisation | Entité Correspondante |
|-----|--------------|----------------------|
| `ClientDTO` | `web.dto.ClientDTO` | `Client` |
| `VehiculeDTO` | `web.dto.VehiculeDTO` | `Vehicule` |
| `AgenceDTO` | `web.dto.AgenceDTO` | `Agence` |
| `ReservationDTO` | `web.dto.ReservationDTO` | `Reservation` |
| `ContratDTO` | `web.dto.ContratDTO` | `Contrat` |
| `PaiementDTO` | `web.dto.PaiementDTO` | `Paiement` |

---

## 🔄 2. Mappers Créés

### Qu'est-ce qu'un Mapper ?

**Mapper** : Classe responsable de la conversion entre Entités et DTOs.

### Méthodes des Mappers

```java
public class XxxMapper {
    // Entité → DTO (pour les réponses API)
    public XxxDTO toDTO(Xxx entity);
    
    // DTO → Entité (pour les requêtes API)
    public Xxx toEntity(XxxDTO dto);
    
    // Mise à jour d'une entité existante à partir d'un DTO
    public void updateEntityFromDTO(XxxDTO dto, Xxx entity);
}
```

### Liste des Mappers

| Mapper | Localisation | Particularités |
|--------|--------------|----------------|
| `ClientMapper` | `web.mapper.ClientMapper` | Simple mapping 1:1 |
| `VehiculeMapper` | `web.mapper.VehiculeMapper` | Charge l'Agence par ID |
| `AgenceMapper` | `web.mapper.AgenceMapper` | Calcule nombre véhicules/employés |
| `ReservationMapper` | `web.mapper.ReservationMapper` | Charge Client et Véhicule |
| `ContratMapper` | `web.mapper.ContratMapper` | Gère la liste de Paiements (composition) |
| `PaiementMapper` | `web.mapper.PaiementMapper` | Simple mapping |

---

## ✅ 3. Validation des Données

### Annotations de Validation Utilisées

| Annotation | Signification | Exemple |
|-----------|---------------|---------|
| `@NotNull` | Le champ ne peut pas être null | `@NotNull(message = "Le nom est obligatoire")` |
| `@NotBlank` | Le champ ne peut pas être vide (String) | `@NotBlank(message = "L'email est obligatoire")` |
| `@Size` | Taille min/max d'une chaîne | `@Size(min = 3, max = 100)` |
| `@Email` | Format email valide | `@Email(message = "Email invalide")` |
| `@Pattern` | Expression régulière | `@Pattern(regexp = "^[0-9]{8,15}$")` |
| `@Min` / `@Max` | Valeur numérique min/max | `@Min(value = 0)` |
| `@DecimalMin` / `@DecimalMax` | Pour BigDecimal | `@DecimalMin(value = "0.0", inclusive = false)` |
| `@Past` | Date dans le passé | `@Past(message = "La date doit être dans le passé")` |
| `@PastOrPresent` | Date dans le passé ou aujourd'hui | `@PastOrPresent` |
| `@Future` / `@FutureOrPresent` | Date future | `@Future` |
| `@Digits` | Nombre de chiffres | `@Digits(integer = 8, fraction = 2)` |

### Exemple : ClientDTO

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {
    
    private Long idClient;
    
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String nom;
    
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    private String email;
    
    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^[0-9]{8,15}$", message = "Le téléphone doit contenir entre 8 et 15 chiffres")
    private String telephone;
    
    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;
}
```

### Activation de la Validation

Dans les contrôleurs, ajouter `@Valid` :

```java
@PostMapping
public ResponseEntity<ClientDTO> creerClient(@Valid @RequestBody ClientDTO clientDTO) {
    // La validation est automatiquement effectuée
    // Si invalide, MethodArgumentNotValidException est levée
}
```

---

## 🛡️ 4. Gestion Centralisée des Erreurs

### GlobalExceptionHandler

Classe annotée `@RestControllerAdvice` qui intercepte toutes les exceptions.

### Exceptions Gérées

#### 1️⃣ **Erreurs de Validation** (Code 400)

**Exception** : `MethodArgumentNotValidException`

**Cas** : Données invalides envoyées par le client (@Valid échoue)

**Réponse JSON** :
```json
{
  "statut": 400,
  "erreur": "Erreur de validation",
  "message": "Les données fournies sont invalides",
  "details": {
    "nom": "Le nom doit contenir entre 2 et 50 caractères",
    "email": "L'email doit être valide"
  },
  "horodatage": "2026-10-25T18:30:45",
  "path": "/api/clients"
}
```

#### 2️⃣ **Arguments Invalides** (Code 400)

**Exception** : `IllegalArgumentException`

**Cas** : Logique métier invalide (ex: immatriculation déjà existante)

**Réponse JSON** :
```json
{
  "statut": 400,
  "erreur": "Données invalides",
  "message": "Un véhicule avec cette immatriculation existe déjà",
  "horodatage": "2026-10-25T18:30:45",
  "path": "/api/vehicules"
}
```

#### 3️⃣ **Ressource Introuvable** (Code 404)

**Exception** : `RuntimeException` contenant "introuvable"

**Cas** : GET, PUT, DELETE sur un ID qui n'existe pas

**Réponse JSON** :
```json
{
  "statut": 404,
  "erreur": "Ressource introuvable",
  "message": "Client introuvable avec l'ID: 999",
  "horodatage": "2026-10-25T18:30:45",
  "path": "/api/clients/999"
}
```

#### 4️⃣ **Erreur Serveur** (Code 500)

**Exception** : Toutes les autres exceptions

**Cas** : Erreur inattendue (bug, base de données inaccessible, etc.)

**Réponse JSON** :
```json
{
  "statut": 500,
  "erreur": "Erreur serveur interne",
  "message": "Une erreur inattendue s'est produite",
  "details": "Cannot connect to database",
  "horodatage": "2026-10-25T18:30:45",
  "path": "/api/clients"
}
```

---

## 🔄 5. Flux de Données

### Requête POST (Création)

```
┌──────────┐        ┌──────────────┐        ┌────────┐        ┌────────┐
│ Frontend │───JSON─▶│ Contrôleur   │───DTO─▶│ Mapper │───────▶│ Entity │
│          │         │ (@Valid)     │        │        │        │        │
└──────────┘         └──────────────┘        └────────┘        └────────┘
                            │                                      │
                            │ Validation échoue ?                  │
                            ▼                                      │
                    ┌──────────────────┐                          │
                    │ GlobalException  │                          │
                    │ Handler          │                          │
                    └──────────────────┘                          │
                                                                   ▼
                                                          ┌────────────┐
                                                          │  Service   │
                                                          │            │
                                                          └────────────┘
                                                                   │
                                                                   ▼
                                                          ┌────────────┐
                                                          │ Repository │
                                                          │            │
                                                          └────────────┘
                                                                   │
                                                                   ▼
                                                          ┌────────────┐
                                                          │  Database  │
                                                          └────────────┘
```

### Réponse GET (Lecture)

```
┌──────────┐        ┌────────────┐        ┌────────┐        ┌──────────┐
│ Database │───────▶│ Entity     │───────▶│ Mapper │───────▶│ DTO JSON │
│          │        │            │        │        │        │          │
└──────────┘        └────────────┘        └────────┘        └──────────┘
                                                                   │
                                                                   ▼
                                                          ┌────────────┐
                                                          │ Frontend   │
                                                          └────────────┘
```

---

## 📊 6. Exemples de Requêtes Postman

### Créer un Client (POST /api/clients)

**Requête valide** :
```json
{
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont@example.com",
  "telephone": "21612345678",
  "adresse": "123 Rue de la Paix, Tunis",
  "dateNaissance": "1990-05-15",
  "numPermis": "TN123456",
  "dateObtentionPermis": "2010-03-20"
}
```

**Réponse (201 Created)** :
```json
{
  "idClient": 1,
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont@example.com",
  "telephone": "21612345678",
  "adresse": "123 Rue de la Paix, Tunis",
  "dateNaissance": "1990-05-15",
  "numPermis": "TN123456",
  "dateObtentionPermis": "2010-03-20"
}
```

---

**Requête invalide** (email manquant) :
```json
{
  "nom": "Dupont",
  "prenom": "Jean",
  "telephone": "21612345678"
}
```

**Réponse (400 Bad Request)** :
```json
{
  "statut": 400,
  "erreur": "Erreur de validation",
  "message": "Les données fournies sont invalides",
  "details": {
    "email": "L'email est obligatoire",
    "adresse": "L'adresse est obligatoire",
    "dateNaissance": "La date de naissance est obligatoire",
    "numPermis": "Le numéro de permis est obligatoire",
    "dateObtentionPermis": "La date d'obtention du permis est obligatoire"
  },
  "horodatage": "2026-10-25T18:45:30.123",
  "path": "/api/clients"
}
```

---

### Créer un Véhicule (POST /api/vehicules)

**Requête valide** :
```json
{
  "immatriculation": "123TU456",
  "marque": "Renault",
  "modele": "Clio",
  "anneeFabrication": 2022,
  "kilometrage": 15000,
  "prixParJour": 35.50,
  "categorie": "CITADINE",
  "statut": "DISPONIBLE",
  "agenceId": 1
}
```

**Réponse (201 Created)** :
```json
{
  "idVehicule": 1,
  "immatriculation": "123TU456",
  "marque": "Renault",
  "modele": "Clio",
  "anneeFabrication": 2022,
  "kilometrage": 15000,
  "prixParJour": 35.50,
  "categorie": "CITADINE",
  "statut": "DISPONIBLE",
  "agenceId": 1,
  "agenceNom": "Agence Centre-ville"
}
```

---

**Requête invalide** (prix négatif, année invalide) :
```json
{
  "immatriculation": "123",
  "marque": "R",
  "modele": "Clio",
  "anneeFabrication": 1980,
  "kilometrage": -500,
  "prixParJour": -10.00,
  "categorie": "CITADINE",
  "statut": "DISPONIBLE"
}
```

**Réponse (400 Bad Request)** :
```json
{
  "statut": 400,
  "erreur": "Erreur de validation",
  "message": "Les données fournies sont invalides",
  "details": {
    "immatriculation": "L'immatriculation doit contenir entre 7 et 15 caractères",
    "marque": "La marque doit contenir entre 2 et 50 caractères",
    "anneeFabrication": "L'année de fabrication doit être supérieure ou égale à 1990",
    "kilometrage": "Le kilométrage ne peut pas être négatif",
    "prixParJour": "Le prix par jour doit être supérieur à 0"
  },
  "horodatage": "2026-10-25T18:50:12.456",
  "path": "/api/vehicules"
}
```

---

### Créer une Agence (POST /api/agences)

**Requête valide** :
```json
{
  "nom": "Agence Centre-ville",
  "adresse": "5 Avenue Habib Bourguiba, Tunis",
  "telephone": "21671234567",
  "email": "centre@autoloc.tn"
}
```

**Réponse (201 Created)** :
```json
{
  "idAgence": 1,
  "nom": "Agence Centre-ville",
  "adresse": "5 Avenue Habib Bourguiba, Tunis",
  "telephone": "21671234567",
  "email": "centre@autoloc.tn",
  "nombreVehicules": 0,
  "nombreEmployes": 0
}
```

---

## 🧪 7. Tests à Effectuer

### Test 1 : Validation Email

**Endpoint** : POST /api/clients

**Données** :
```json
{
  "nom": "Test",
  "prenom": "User",
  "email": "invalidemail",
  "telephone": "21612345678",
  "adresse": "Test",
  "dateNaissance": "1990-01-01",
  "numPermis": "TEST123",
  "dateObtentionPermis": "2010-01-01"
}
```

**Résultat attendu** : 400 Bad Request avec message "L'email doit être valide"

---

### Test 2 : Validation Téléphone

**Endpoint** : POST /api/clients

**Données** :
```json
{
  "nom": "Test",
  "prenom": "User",
  "email": "test@example.com",
  "telephone": "123",
  "adresse": "Test",
  "dateNaissance": "1990-01-01",
  "numPermis": "TEST123",
  "dateObtentionPermis": "2010-01-01"
}
```

**Résultat attendu** : 400 Bad Request avec message "Le téléphone doit contenir entre 8 et 15 chiffres"

---

### Test 3 : Validation Date Future

**Endpoint** : POST /api/clients

**Données** :
```json
{
  "nom": "Test",
  "prenom": "User",
  "email": "test@example.com",
  "telephone": "21612345678",
  "adresse": "Test",
  "dateNaissance": "2030-01-01",
  "numPermis": "TEST123",
  "dateObtentionPermis": "2010-01-01"
}
```

**Résultat attendu** : 400 Bad Request avec message "La date de naissance doit être dans le passé"

---

### Test 4 : Validation Prix Négatif

**Endpoint** : POST /api/vehicules

**Données** :
```json
{
  "immatriculation": "123TU456",
  "marque": "Renault",
  "modele": "Clio",
  "anneeFabrication": 2022,
  "kilometrage": 15000,
  "prixParJour": -10.00,
  "categorie": "CITADINE",
  "statut": "DISPONIBLE",
  "agenceId": 1
}
```

**Résultat attendu** : 400 Bad Request avec message "Le prix par jour doit être supérieur à 0"

---

### Test 5 : Ressource Introuvable

**Endpoint** : GET /api/clients/9999

**Résultat attendu** : 404 Not Found avec message "Client introuvable avec l'ID: 9999"

---

## 📸 8. Captures d'Écran à Faire

### Dans Postman

1. ✅ **POST /api/clients** avec données valides (201 Created)
2. ✅ **POST /api/clients** avec données invalides (400 Bad Request + détails erreurs)
3. ✅ **GET /api/clients** - Liste de clients (retourne DTOs)
4. ✅ **GET /api/clients/{id}** avec ID valide (200 OK)
5. ✅ **GET /api/clients/{id}** avec ID invalide (404 Not Found)
6. ✅ **POST /api/vehicules** avec données valides (201 Created)
7. ✅ **POST /api/vehicules** avec données invalides (400 Bad Request)
8. ✅ **POST /api/agences** avec données valides (201 Created)
9. ✅ **PUT /api/clients/{id}** avec données valides (200 OK)
10. ✅ **PUT /api/clients/{id}** avec données invalides (400 Bad Request)

### Dans Swagger UI

1. ✅ Écran principal montrant les endpoints avec DTOs
2. ✅ Schéma d'un DTO (ex: ClientDTO) avec validations
3. ✅ Test d'un POST avec "Try it out"
4. ✅ Réponse d'erreur de validation affichée

---

## 📝 9. Récapitulatif des Modifications

### Fichiers Créés

```
src/main/java/tn/esprit/autoloc/
├── web/
│   ├── dto/
│   │   ├── AgenceDTO.java ✨
│   │   ├── ClientDTO.java ✨
│   │   ├── VehiculeDTO.java ✨
│   │   ├── ReservationDTO.java ✨
│   │   ├── ContratDTO.java ✨
│   │   └── PaiementDTO.java ✨
│   │
│   └── mapper/
│       ├── AgenceMapper.java ✨
│       ├── ClientMapper.java ✨
│       ├── VehiculeMapper.java ✨
│       ├── ReservationMapper.java ✨
│       ├── ContratMapper.java ✨
│       └── PaiementMapper.java ✨
```

### Fichiers Modifiés

```
src/main/java/tn/esprit/autoloc/web/controller/
├── GlobalExceptionHandler.java ♻️ (amélioré)
├── ClientController.java ♻️ (utilise DTOs + @Valid)
├── VehiculeController.java ♻️ (utilise DTOs + @Valid)
└── AgenceController.java ♻️ (utilise DTOs + @Valid)
```

---

## ✅ 10. Checklist Finale

- [ ] Tous les DTOs sont créés avec annotations de validation
- [ ] Tous les Mappers sont créés et fonctionnels
- [ ] GlobalExceptionHandler gère toutes les erreurs
- [ ] Les contrôleurs utilisent @Valid sur les @RequestBody
- [ ] Les contrôleurs retournent des DTOs au lieu d'entités
- [ ] Testés avec Postman : cas valides (201/200)
- [ ] Testés avec Postman : erreurs de validation (400)
- [ ] Testés avec Postman : ressources introuvables (404)
- [ ] Captures d'écran effectuées
- [ ] Documentation rédigée

---

## 🎓 Conclusion

L'implémentation des DTOs et de la validation permet :

✅ **Sécurité** : Contrôle strict des données entrantes  
✅ **Maintenabilité** : Code plus propre et découplé  
✅ **Expérience utilisateur** : Messages d'erreur clairs  
✅ **Robustesse** : Gestion centralisée des exceptions  
✅ **Évolutivité** : Facilite les changements futurs  

**Date** : Octobre 2026  
**Projet** : AutoLoc - Système de gestion de location de véhicules
