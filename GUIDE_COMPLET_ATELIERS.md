# 📚 Guide Complet des Ateliers AutoLoc - Pour Débutants

## 🎯 Vue d'ensemble du projet

**AutoLoc** est une application de gestion de location de véhicules construite avec Spring Boot. Ce guide vous explique pas à pas ce qui a été fait dans chaque atelier.

---

## 📖 Table des matières

1. [Atelier 1 - Création des Entités JPA](#atelier-1)
2. [Atelier 2 - Associations JPA](#atelier-2)
3. [Atelier 3 - Repositories et Services](#atelier-3)
4. [Atelier 4 - Contrôleurs REST](#atelier-4)
5. [Atelier 5 - Documentation Swagger](#atelier-5)
6. [Comment Démarrer l'Application](#démarrage)
7. [Comment Tester l'API](#tester)
8. [Glossaire des Termes](#glossaire)

---

<a name="atelier-1"></a>
## 🏗️ Atelier 1 : Création des Entités JPA

### 🤔 Qu'est-ce qu'une entité ?

Une **entité** est une classe Java qui représente une table dans votre base de données. Chaque instance de la classe = une ligne dans la table.

### 📋 Ce qui a été fait

**9 entités créées** dans le package `tn.esprit.autoloc.domain` :

#### 1️⃣ **Vehicule** (Véhicule)
```
Représente un véhicule dans le système de location
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Vehicule.java
```

**Attributs :**
- `idVehicule` : Identifiant unique (clé primaire)
- `immatriculation` : Numéro de plaque
- `marque` : Marque du véhicule (ex: Renault)
- `modele` : Modèle (ex: Clio)
- `anneeFabrication` : Année de fabrication
- `kilometrage` : Kilométrage actuel
- `prixParJour` : Prix de location par jour
- `categorie` : Type de véhicule (CITADINE, BERLINE, etc.)
- `statut` : État du véhicule (DISPONIBLE, LOUE, EN_MAINTENANCE)

#### 2️⃣ **Client**
```
Représente un client qui loue des véhicules
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Client.java
```

**Attributs :**
- `idClient` : Identifiant unique
- `nom` : Nom du client
- `prenom` : Prénom
- `email` : Adresse email
- `telephone` : Numéro de téléphone
- `adresse` : Adresse postale
- `dateNaissance` : Date de naissance
- `numPermis` : Numéro du permis de conduire
- `dateObtentionPermis` : Date d'obtention du permis

#### 3️⃣ **Agence**
```
Représente une agence de location
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Agence.java
```

**Attributs :**
- `idAgence` : Identifiant unique
- `nom` : Nom de l'agence
- `adresse` : Adresse de l'agence
- `telephone` : Téléphone
- `email` : Email de contact

#### 4️⃣ **Employe** (Employé)
```
Représente un employé travaillant dans une agence
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Employe.java
```

**Attributs :**
- `idEmploye` : Identifiant unique
- `nom` : Nom de l'employé
- `prenom` : Prénom
- `email` : Email
- `telephone` : Téléphone
- `role` : Rôle (GERANT, AGENT_LOCATION, TECHNICIEN_MAINTENANCE)
- `dateEmbauche` : Date d'embauche

#### 5️⃣ **Reservation** (Réservation)
```
Représente une réservation de véhicule par un client
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Reservation.java
```

**Attributs :**
- `idReservation` : Identifiant unique
- `dateDebut` : Date de début de location
- `dateFin` : Date de fin de location
- `statut` : État (EN_ATTENTE, CONFIRMEE, ANNULEE, EN_COURS, TERMINEE)
- `montantTotal` : Montant total

#### 6️⃣ **Contrat**
```
Représente un contrat de location (après confirmation de réservation)
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Contrat.java
```

**Attributs :**
- `idContrat` : Identifiant unique
- `dateSignature` : Date de signature du contrat
- `montantTotal` : Montant total
- `valide` : Contrat valide ou non

#### 7️⃣ **Paiement**
```
Représente un paiement effectué pour un contrat
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Paiement.java
```

**Attributs :**
- `idPaiement` : Identifiant unique
- `montant` : Montant du paiement
- `datePaiement` : Date du paiement
- `modePaiement` : Mode (CARTE, ESPECES, VIREMENT, CHEQUE)

#### 8️⃣ **Equipement** (Équipement)
```
Représente un équipement disponible (GPS, siège bébé, etc.)
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Equipement.java
```

**Attributs :**
- `idEquipement` : Identifiant unique
- `libelle` : Nom de l'équipement
- `description` : Description
- `prixParJour` : Prix de location par jour
- `quantiteDisponible` : Quantité en stock

#### 9️⃣ **Maintenance**
```
Représente une opération de maintenance sur un véhicule
📍 Localisation : src/main/java/tn/esprit/autoloc/domain/Maintenance.java
```

**Attributs :**
- `idMaintenance` : Identifiant unique
- `dateDebut` : Date de début
- `dateFin` : Date de fin
- `description` : Description de la maintenance
- `cout` : Coût de la maintenance

### 🔧 Annotations importantes utilisées

| Annotation | Signification | Exemple |
|-----------|---------------|---------|
| `@Entity` | Déclare que la classe est une entité JPA | `@Entity` |
| `@Table` | Définit le nom de la table en base | `@Table(name = "vehicule")` |
| `@Id` | Marque l'attribut comme clé primaire | `@Id` |
| `@GeneratedValue` | Auto-génère la valeur de l'ID | `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `@Column` | Configure une colonne de la table | `@Column(nullable = false, length = 20)` |
| `@Enumerated` | Indique qu'un attribut est une énumération | `@Enumerated(EnumType.STRING)` |
| `@Temporal` | Pour les types Date/Time | `@Temporal(TemporalType.DATE)` |

### 📁 Énumérations créées

**5 énumérations** pour typer les valeurs :

1. **CategorieVehicule** : CITADINE, BERLINE, SUV, UTILITAIRE, LUXE
2. **StatutVehicule** : DISPONIBLE, LOUE, EN_MAINTENANCE, HORS_SERVICE
3. **StatutReservation** : EN_ATTENTE, CONFIRMEE, ANNULEE, EN_COURS, TERMINEE
4. **RoleEmploye** : GERANT, AGENT_LOCATION, TECHNICIEN_MAINTENANCE
5. **ModePaiement** : CARTE, ESPECES, VIREMENT, CHEQUE

### ✅ Résultat

À la fin de l'Atelier 1 :
- ✅ 9 entités créées
- ✅ 5 énumérations définies
- ✅ Configuration de la base de données MySQL dans `application.properties`
- ✅ L'application peut démarrer et créer les tables automatiquement

---

<a name="atelier-2"></a>
## 🔗 Atelier 2 : Associations JPA

### 🤔 Qu'est-ce qu'une association ?

Une **association** définit comment les entités sont reliées entre elles (comme les relations entre tables en SQL).

### 📋 Types d'associations

#### 1️⃣ **@OneToOne** (Un à Un)
Une entité est liée à une seule autre entité.

**Exemple : Reservation ↔ Contrat**
```java
// Dans Reservation
@OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL)
private Contrat contrat;

// Dans Contrat
@OneToOne
@JoinColumn(name = "reservation_id", nullable = false, unique = true)
private Reservation reservation;
```
**Signification** : Une réservation a un seul contrat, un contrat est lié à une seule réservation.

#### 2️⃣ **@OneToMany** (Un à Plusieurs)
Une entité peut avoir plusieurs instances d'une autre entité.

**Exemple : Contrat ↔ Paiements**
```java
// Dans Contrat
@OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Paiement> paiements = new ArrayList<>();

// Dans Paiement
@ManyToOne
@JoinColumn(name = "contrat_id", nullable = false)
private Contrat contrat;
```
**Signification** : Un contrat peut avoir plusieurs paiements, un paiement appartient à un seul contrat.

#### 3️⃣ **@ManyToOne** (Plusieurs à Un)
Plusieurs instances peuvent être liées à une même entité.

**Exemple : Vehicule → Agence**
```java
// Dans Vehicule
@ManyToOne
@JoinColumn(name = "agence_id", nullable = false)
private Agence agence;

// Dans Agence
@OneToMany(mappedBy = "agence")
private List<Vehicule> vehicules;
```
**Signification** : Plusieurs véhicules appartiennent à une même agence.

#### 4️⃣ **@ManyToMany** (Plusieurs à Plusieurs)
Plusieurs instances peuvent être liées à plusieurs autres instances.

**Exemple : Reservation ↔ Equipements**
```java
// Dans Reservation
@ManyToMany
@JoinTable(
    name = "reservation_equipement",
    joinColumns = @JoinColumn(name = "reservation_id"),
    inverseJoinColumns = @JoinColumn(name = "equipement_id")
)
private List<Equipement> equipements = new ArrayList<>();

// Dans Equipement
@ManyToMany(mappedBy = "equipements")
private List<Reservation> reservations;
```
**Signification** : Une réservation peut inclure plusieurs équipements, un équipement peut être dans plusieurs réservations (table intermédiaire créée).

### 📊 Schéma des associations du projet

```
Client ──1──▶ n── Reservation ──1──▶ 1── Contrat ──1──▶ n── Paiement
   │                 │
   │                 └──▶ n ───── n ◀── Equipement
   │                 │
   └─────────────────┴──▶ n ◀── 1 ─── Vehicule
                                          │
                                          └──▶ n ◀── 1 ─── Agence
                                          │                   │
                                          │                   └──▶ n ◀── Employe
                                          └──▶ n ◀── 1 ─── Maintenance
```

### 🔧 Annotations importantes

| Annotation | Signification |
|-----------|---------------|
| `@OneToOne` | Relation 1:1 |
| `@OneToMany` | Relation 1:N |
| `@ManyToOne` | Relation N:1 |
| `@ManyToMany` | Relation N:N |
| `@JoinColumn` | Spécifie la colonne de jointure |
| `@JoinTable` | Définit une table intermédiaire (ManyToMany) |
| `mappedBy` | Indique le côté inverse de la relation |
| `cascade` | Définit les opérations en cascade |
| `orphanRemoval` | Supprime les enfants orphelins |

### 🔄 Cascade et FetchType

**CascadeType** :
- `ALL` : Toutes les opérations sont propagées
- `PERSIST` : La création est propagée
- `REMOVE` : La suppression est propagée
- `MERGE` : La mise à jour est propagée

**FetchType** :
- `LAZY` : Chargement différé (par défaut pour @OneToMany, @ManyToMany)
- `EAGER` : Chargement immédiat (par défaut pour @ManyToOne, @OneToOne)

### ✅ Résultat

À la fin de l'Atelier 2 :
- ✅ Toutes les associations définies
- ✅ Tables correctement créées en base de données
- ✅ Relations fonctionnelles avec clés étrangères

---

<a name="atelier-3"></a>
## 🗄️ Atelier 3 : Repositories et Services

### 🤔 Qu'est-ce qu'un Repository ?

Un **Repository** est une interface qui permet d'accéder aux données de la base de données sans écrire de SQL.

### 📋 Repositories créés

**9 interfaces Repository** dans `tn.esprit.autoloc.repository` :

```java
// Exemple : IVehiculeRepository
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    
    // Méthodes personnalisées
    Optional<Vehicule> findByImmatriculation(String immatriculation);
    List<Vehicule> findByStatut(StatutVehicule statut);
    List<Vehicule> findByCategorie(CategorieVehicule categorie);
    List<Vehicule> findByMarque(String marque);
    boolean existsByImmatriculation(String immatriculation);
}
```

**Méthodes automatiques fournies par JpaRepository** :
- `save(entite)` : Créer ou modifier
- `findById(id)` : Trouver par ID
- `findAll()` : Lister tous
- `deleteById(id)` : Supprimer par ID
- `count()` : Compter
- `existsById(id)` : Vérifier l'existence

### 🤔 Qu'est-ce qu'un Service ?

Un **Service** contient la logique métier de l'application. Il utilise les repositories pour accéder aux données.

### 📋 Architecture Service

Pour chaque entité, 2 fichiers :

#### 1️⃣ **Interface** (contrat)
```java
// IVehiculeService.java
public interface IVehiculeService {
    Vehicule creerVehicule(Vehicule vehicule);
    Vehicule modifierVehicule(Vehicule vehicule);
    void supprimerVehicule(Long idVehicule);
    Optional<Vehicule> obtenirVehiculeParId(Long idVehicule);
    List<Vehicule> obtenirTousLesVehicules();
    // ... méthodes métier
}
```

#### 2️⃣ **Implémentation** (code)
```java
// VehiculeServiceImpl.java
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {
    
    private final IVehiculeRepository vehiculeRepository;
    
    @Override
    public Vehicule creerVehicule(Vehicule vehicule) {
        log.info("Création d'un nouveau véhicule");
        
        // Validation métier
        if (vehiculeRepository.existsByImmatriculation(vehicule.getImmatriculation())) {
            throw new IllegalArgumentException("Cette immatriculation existe déjà");
        }
        
        return vehiculeRepository.save(vehicule);
    }
    
    // ... autres méthodes
}
```

### 🔧 Annotations importantes

| Annotation | Signification |
|-----------|---------------|
| `@Service` | Marque la classe comme service Spring |
| `@RequiredArgsConstructor` | Génère un constructeur (Lombok) |
| `@Slf4j` | Génère un logger automatiquement (Lombok) |
| `@Transactional` | Gère les transactions de base de données |
| `@Transactional(readOnly = true)` | Optimisation pour les lectures |

### 📊 Architecture en couches

```
┌─────────────────────────────────┐
│     Contrôleur (Controller)     │ ← Reçoit les requêtes HTTP
├─────────────────────────────────┤
│       Service (Service)         │ ← Logique métier
├─────────────────────────────────┤
│    Repository (Repository)      │ ← Accès aux données
├─────────────────────────────────┤
│     Base de données (MySQL)     │ ← Stockage
└─────────────────────────────────┘
```

### ✅ Services créés

1. **VehiculeServiceImpl** : Gestion des véhicules
2. **ClientServiceImpl** : Gestion des clients
3. **AgenceServiceImpl** : Gestion des agences
4. **EmployeServiceImpl** : Gestion des employés
5. **EquipementServiceImpl** : Gestion des équipements
6. **ReservationServiceImpl** : Gestion des réservations
7. **ContratServiceImpl** : Gestion des contrats
8. **PaiementServiceImpl** : Gestion des paiements
9. **MaintenanceServiceImpl** : Gestion des maintenances

### ✅ Résultat

À la fin de l'Atelier 3 :
- ✅ 9 repositories créés avec méthodes personnalisées
- ✅ 9 interfaces de services définies
- ✅ 9 implémentations de services avec logique métier
- ✅ Validations métier en place
- ✅ Logs configurés

---

<a name="atelier-4"></a>
## 🌐 Atelier 4 : Contrôleurs REST

### 🤔 Qu'est-ce qu'un contrôleur REST ?

Un **contrôleur REST** expose les fonctionnalités de l'application via une API HTTP. Il reçoit les requêtes et renvoie des réponses en JSON.

### 📋 Structure d'un contrôleur

```java
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class VehiculeController {
    
    private final IVehiculeService vehiculeService;
    
    // Méthodes CRUD
}
```

### 🔧 Les 5 opérations CRUD

#### 1️⃣ **CREATE** - Créer (POST)
```java
@PostMapping
public ResponseEntity<Vehicule> creerVehicule(@RequestBody Vehicule vehicule) {
    log.info("POST /api/vehicules - Création d'un véhicule");
    Vehicule vehiculeCree = vehiculeService.creerVehicule(vehicule);
    return new ResponseEntity<>(vehiculeCree, HttpStatus.CREATED); // 201
}
```

**Comment ça marche ?**
- **Méthode HTTP** : POST
- **URL** : `http://localhost:8080/api/vehicules`
- **Corps (Body)** : JSON du véhicule à créer
- **Réponse** : Le véhicule créé avec son ID (code 201)

#### 2️⃣ **READ** - Lire (GET)

**Lire un seul véhicule :**
```java
@GetMapping("/{id}")
public ResponseEntity<Vehicule> obtenirVehicule(@PathVariable Long id) {
    log.info("GET /api/vehicules/{}", id);
    return vehiculeService.obtenirVehiculeParId(id)
            .map(v -> new ResponseEntity<>(v, HttpStatus.OK)) // 200
            .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND)); // 404
}
```

**Lire tous les véhicules :**
```java
@GetMapping
public ResponseEntity<List<Vehicule>> obtenirTousLesVehicules() {
    log.info("GET /api/vehicules");
    List<Vehicule> vehicules = vehiculeService.obtenirTousLesVehicules();
    return new ResponseEntity<>(vehicules, HttpStatus.OK); // 200
}
```

#### 3️⃣ **UPDATE** - Modifier (PUT)
```java
@PutMapping("/{id}")
public ResponseEntity<Vehicule> modifierVehicule(
        @PathVariable Long id, 
        @RequestBody Vehicule vehicule) {
    log.info("PUT /api/vehicules/{}", id);
    vehicule.setIdVehicule(id);
    Vehicule vehiculeModifie = vehiculeService.modifierVehicule(vehicule);
    return new ResponseEntity<>(vehiculeModifie, HttpStatus.OK); // 200
}
```

#### 4️⃣ **DELETE** - Supprimer (DELETE)
```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> supprimerVehicule(@PathVariable Long id) {
    log.info("DELETE /api/vehicules/{}", id);
    vehiculeService.supprimerVehicule(id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204
}
```

### 📊 Codes de statut HTTP

| Code | Signification | Quand l'utiliser |
|------|---------------|------------------|
| 200 OK | Succès | GET, PUT réussi |
| 201 Created | Créé | POST réussi |
| 204 No Content | Pas de contenu | DELETE réussi |
| 400 Bad Request | Mauvaise requête | Données invalides |
| 404 Not Found | Non trouvé | Ressource inexistante |
| 500 Internal Server Error | Erreur serveur | Erreur technique |

### 🔧 Annotations importantes

| Annotation | Signification | Exemple |
|-----------|---------------|---------|
| `@RestController` | Marque comme contrôleur REST | Sur la classe |
| `@RequestMapping` | Chemin de base | `@RequestMapping("/vehicules")` |
| `@GetMapping` | Endpoint GET | `@GetMapping("/{id}")` |
| `@PostMapping` | Endpoint POST | `@PostMapping` |
| `@PutMapping` | Endpoint PUT | `@PutMapping("/{id}")` |
| `@DeleteMapping` | Endpoint DELETE | `@DeleteMapping("/{id}")` |
| `@PathVariable` | Variable dans l'URL | `/{id}` |
| `@RequestBody` | Corps de la requête JSON | Pour POST et PUT |
| `@CrossOrigin` | Autoriser CORS | Pour appels depuis frontend |

### 📋 Les 9 contrôleurs créés

1. **VehiculeController** → `/api/vehicules`
2. **ClientController** → `/api/clients`
3. **AgenceController** → `/api/agences`
4. **EmployeController** → `/api/employes`
5. **EquipementController** → `/api/equipements`
6. **ReservationController** → `/api/reservations`
7. **ContratController** → `/api/contrats`
8. **PaiementController** → `/api/paiements` (lecture seule : GET uniquement)
9. **MaintenanceController** → `/api/maintenances`

### 💡 Exemple concret : Cycle de vie d'une requête

**Requête** : `GET http://localhost:8080/api/vehicules/1`

```
1. Le navigateur envoie la requête HTTP
   ↓
2. Spring reçoit la requête (DispatcherServlet)
   ↓
3. Spring trouve le contrôleur VehiculeController
   ↓
4. La méthode obtenirVehicule(1) est appelée
   ↓
5. Le contrôleur appelle vehiculeService.obtenirVehiculeParId(1)
   ↓
6. Le service appelle vehiculeRepository.findById(1)
   ↓
7. Le repository interroge la base de données MySQL
   ↓
8. Le véhicule est retourné au service
   ↓
9. Le service retourne au contrôleur
   ↓
10. Le contrôleur convertit en JSON et renvoie la réponse HTTP
   ↓
11. Le navigateur reçoit le JSON
```

### ✅ Résultat

À la fin de l'Atelier 4 :
- ✅ 9 contrôleurs REST créés
- ✅ API complète avec CRUD pour toutes les entités
- ✅ Gestion des erreurs (404, 400)
- ✅ Codes HTTP appropriés
- ✅ API testable avec Postman

---

<a name="atelier-5"></a>
## 📖 Atelier 5 : Documentation Swagger

### 🤔 Qu'est-ce que Swagger ?

**Swagger** (SpringDoc OpenAPI) génère automatiquement une documentation interactive de votre API. Vous pouvez voir et tester tous vos endpoints depuis un navigateur.

### 📋 Étapes réalisées

#### 1️⃣ **Ajout de la dépendance SpringDoc**

Ajout dans `pom.xml` :
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

#### 2️⃣ **Configuration du context-path**

Dans `application.properties` :
```properties
server.servlet.context-path=/api
```

**Effet** : Toutes les URLs commencent maintenant par `/api`

#### 3️⃣ **Création d'OpenApiConfig**

```java
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI autolocOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AutoLoc API")
                        .description("API REST de gestion de location de véhicules")
                        .version("1.0.0"));
    }
}
```

**Rôle** : Configure les informations générales de l'API

#### 4️⃣ **Annotations Jackson pour éviter les boucles**

**Problème** : Contrat contient des Paiements, chaque Paiement contient un Contrat → boucle infinie !

**Solution** :
```java
// Dans Contrat.java
@JsonManagedReference("contrat-paiements")
private List<Paiement> paiements = new ArrayList<>();

// Dans Paiement.java
@JsonBackReference("contrat-paiements")
private Contrat contrat;
```

**Résultat** : Le JSON du contrat inclut les paiements, mais les paiements n'incluent pas le contrat (évite la boucle).

#### 5️⃣ **Enrichissement avec annotations Swagger**

**Sur la classe :**
```java
@Tag(name = "Véhicules", description = "Gestion des véhicules")
public class VehiculeController {
```

**Sur les méthodes :**
```java
@Operation(summary = "Consulter un véhicule")
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
})
@GetMapping("/{id}")
public ResponseEntity<Vehicule> obtenirVehicule(
        @Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
    // ...
}
```

#### 6️⃣ **GlobalExceptionHandler**

Gère automatiquement les erreurs et renvoie des réponses JSON propres :

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("statut", 400);
        error.put("message", ex.getMessage());
        error.put("horodatage", LocalDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}
```

### 🌐 Accéder à Swagger UI

Une fois l'application démarrée :

**URL** : `http://localhost:8080/api/swagger-ui.html`

**Ce que vous verrez :**
- 📋 Liste de tous les endpoints groupés par entité
- 📝 Description de chaque endpoint
- 🔧 Possibilité de tester directement depuis le navigateur
- 📖 Schémas des données (JSON)

### 🔧 Annotations Swagger importantes

| Annotation | Où | Signification |
|-----------|-----|---------------|
| `@Tag` | Classe | Groupe les endpoints |
| `@Operation` | Méthode | Décrit un endpoint |
| `@ApiResponse` | Méthode | Documente un code de réponse |
| `@ApiResponses` | Méthode | Liste de réponses possibles |
| `@Parameter` | Paramètre | Décrit un paramètre |

### 💡 Exemple d'utilisation de Swagger UI

**Tester GET /api/vehicules/1 :**

1. Ouvrir `http://localhost:8080/api/swagger-ui.html`
2. Cliquer sur "Véhicules"
3. Cliquer sur "GET /api/vehicules/{id}"
4. Cliquer sur "Try it out"
5. Entrer "1" dans le champ id
6. Cliquer sur "Execute"
7. Voir la réponse JSON avec le code 200 ou 404

### ✅ Résultat

À la fin de l'Atelier 5 :
- ✅ Documentation Swagger accessible
- ✅ Tous les endpoints documentés
- ✅ Tests possibles depuis le navigateur
- ✅ Annotations Jackson pour éviter les boucles
- ✅ Gestion globale des erreurs
- ✅ Fichier `docs/api-notes.md` avec toutes les explications

---

<a name="démarrage"></a>
## 🚀 Comment Démarrer l'Application

### Prérequis

1. **Java 17** installé
2. **MySQL** installé et démarré
3. **Maven** installé (ou utiliser Maven Wrapper)
4. **IDE** : IntelliJ IDEA, Eclipse, ou VS Code

### Étapes

#### 1️⃣ **Créer la base de données**

Ouvrir MySQL et exécuter :
```sql
CREATE DATABASE autoloc_db;
```

#### 2️⃣ **Configurer la connexion**

Vérifier `src/main/resources/application.properties` :
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/autoloc_db
spring.datasource.username=root
spring.datasource.password=
```

**⚠️ Modifier le mot de passe** si nécessaire !

#### 3️⃣ **Démarrer l'application**

**Option A : Depuis l'IDE**
- Ouvrir `AutolocApiApplication.java`
- Cliquer sur le bouton "Run" ▶️

**Option B : Depuis le terminal**
```bash
mvn spring-boot:run
```

**Option C : Via le wrapper Maven (sans Maven installé)**
```bash
./mvnw spring-boot:run    # Linux/Mac
mvnw.cmd spring-boot:run  # Windows
```

#### 4️⃣ **Vérifier le démarrage**

Dans la console, vous devriez voir :
```
Started AutolocApiApplication in X seconds
```

### 🌐 URLs à connaître

| URL | Description |
|-----|-------------|
| `http://localhost:8080/api/swagger-ui.html` | Documentation Swagger |
| `http://localhost:8080/api/v3/api-docs` | Spécification OpenAPI (JSON) |
| `http://localhost:8080/api/vehicules` | Exemple d'endpoint |

---

<a name="tester"></a>
## 🧪 Comment Tester l'API

### Option 1 : Avec Swagger UI (Recommandé pour débuter)

1. Démarrer l'application
2. Ouvrir `http://localhost:8080/api/swagger-ui.html`
3. Choisir un endpoint (ex: "Véhicules" → GET /api/vehicules)
4. Cliquer sur "Try it out"
5. Cliquer sur "Execute"
6. Voir la réponse

### Option 2 : Avec Postman

#### Installation de Postman
1. Télécharger : https://www.postman.com/downloads/
2. Installer et ouvrir

#### Créer une collection
1. Cliquer sur "Collections" → "+"
2. Nommer "AutoLoc"
3. Créer un dossier "Véhicules"

#### Tester GET (Lire)
1. Nouvelle requête : GET
2. URL : `http://localhost:8080/api/vehicules`
3. Cliquer "Send"
4. Voir la réponse JSON (tableau vide au début)

#### Tester POST (Créer)
1. Nouvelle requête : POST
2. URL : `http://localhost:8080/api/vehicules`
3. Onglet "Body" → "raw" → "JSON"
4. Entrer :
```json
{
  "immatriculation": "123ABC456",
  "marque": "Renault",
  "modele": "Clio",
  "anneeFabrication": 2022,
  "kilometrage": 15000,
  "prixParJour": 35.00,
  "categorie": "CITADINE",
  "statut": "DISPONIBLE"
}
```
5. Cliquer "Send"
6. Vérifier le code 201 et l'ID généré

#### Tester GET par ID
1. Nouvelle requête : GET
2. URL : `http://localhost:8080/api/vehicules/1` (utiliser l'ID reçu)
3. Cliquer "Send"
4. Voir le véhicule créé

#### Tester PUT (Modifier)
1. Nouvelle requête : PUT
2. URL : `http://localhost:8080/api/vehicules/1`
3. Body JSON (modifier un champ) :
```json
{
  "immatriculation": "123ABC456",
  "marque": "Renault",
  "modele": "Clio",
  "anneeFabrication": 2022,
  "kilometrage": 20000,
  "prixParJour": 40.00,
  "categorie": "CITADINE",
  "statut": "DISPONIBLE"
}
```
4. Cliquer "Send"
5. Vérifier le code 200

#### Tester DELETE (Supprimer)
1. Nouvelle requête : DELETE
2. URL : `http://localhost:8080/api/vehicules/1`
3. Cliquer "Send"
4. Vérifier le code 204

### Option 3 : Avec cURL (Terminal)

**Lister tous les véhicules :**
```bash
curl http://localhost:8080/api/vehicules
```

**Créer un véhicule :**
```bash
curl -X POST http://localhost:8080/api/vehicules \
  -H "Content-Type: application/json" \
  -d '{
    "immatriculation": "123ABC456",
    "marque": "Renault",
    "modele": "Clio",
    "anneeFabrication": 2022,
    "kilometrage": 15000,
    "prixParJour": 35.00,
    "categorie": "CITADINE",
    "statut": "DISPONIBLE"
  }'
```

---

<a name="glossaire"></a>
## 📚 Glossaire des Termes

### A

**API (Application Programming Interface)**
Interface permettant à deux applications de communiquer. Dans notre cas, une API REST pour échanger des données en JSON.

**Annotation**
Marqueur dans le code Java commençant par `@` qui donne des instructions à Spring (ex: `@Entity`, `@Service`).

### B

**Base de données**
Système de stockage structuré des données. Nous utilisons MySQL.

### C

**CRUD**
Create (Créer), Read (Lire), Update (Modifier), Delete (Supprimer). Les 4 opérations de base sur les données.

**Cascade**
Propagation automatique d'opérations d'une entité parent vers ses enfants (ex: supprimer un contrat supprime ses paiements).

**Contrôleur (Controller)**
Classe qui reçoit les requêtes HTTP et renvoie des réponses.

### E

**Entité (Entity)**
Classe Java représentant une table de base de données.

**Endpoint**
Point d'accès de l'API (ex: GET /api/vehicules).

### H

**HTTP**
Protocole de communication web. Méthodes principales : GET, POST, PUT, DELETE.

### J

**JPA (Java Persistence API)**
Standard Java pour gérer la persistance des données en base.

**JSON (JavaScript Object Notation)**
Format d'échange de données léger et lisible (ex: `{"nom": "Dupont"}`).

### L

**Lombok**
Bibliothèque qui génère automatiquement du code (getters, setters, constructeurs) via annotations.

### M

**Maven**
Outil de gestion de projet et de dépendances Java.

**MVC (Model-View-Controller)**
Architecture séparant données (Model), affichage (View), et logique (Controller).

### R

**Repository**
Interface d'accès aux données, permet de faire des requêtes sans écrire de SQL.

**REST (REpresentational State Transfer)**
Architecture pour créer des APIs web avec HTTP et JSON.

### S

**Service**
Classe contenant la logique métier de l'application.

**Spring Boot**
Framework Java facilitant la création d'applications web.

**Swagger**
Outil de documentation d'API. Génère une interface web interactive.

### T

**Transactional**
Garantit que les opérations de base de données sont atomiques (tout ou rien).

---

## 🎓 Conseils pour Débuter

### 1. Comprendre l'Architecture

```
┌──────────────────────────────────────────┐
│         COUCHE WEB (Controller)          │
│   - Reçoit les requêtes HTTP             │
│   - Renvoie du JSON                      │
└──────────────────┬───────────────────────┘
                   │
┌──────────────────▼───────────────────────┐
│       COUCHE MÉTIER (Service)            │
│   - Logique métier                       │
│   - Validations                          │
└──────────────────┬───────────────────────┘
                   │
┌──────────────────▼───────────────────────┐
│     COUCHE DONNÉES (Repository)          │
│   - Accès à la base de données           │
│   - Requêtes                             │
└──────────────────┬───────────────────────┘
                   │
┌──────────────────▼───────────────────────┐
│          BASE DE DONNÉES (MySQL)         │
│   - Stockage permanent                   │
└──────────────────────────────────────────┘
```

### 2. Tester Progressivement

1. ✅ Démarrer l'application
2. ✅ Vérifier Swagger UI
3. ✅ Tester GET (lire) sur une entité simple
4. ✅ Tester POST (créer)
5. ✅ Tester PUT (modifier)
6. ✅ Tester DELETE (supprimer)
7. ✅ Répéter pour les autres entités

### 3. Lire les Logs

Les logs dans la console vous aident à comprendre ce qui se passe :

```
INFO  : Requête reçue
DEBUG : Requête SQL exécutée
ERROR : Problème rencontré
```

### 4. Utiliser les Ressources

- 📖 Documentation Spring : https://spring.io/guides
- 📖 Documentation SpringDoc : https://springdoc.org/
- 💬 Stack Overflow pour les questions
- 📹 Tutoriels YouTube

### 5. Erreurs Courantes

| Erreur | Cause | Solution |
|--------|-------|----------|
| Port 8080 déjà utilisé | Une autre app utilise le port | Arrêter l'autre app ou changer le port |
| Cannot connect to database | MySQL non démarré | Démarrer MySQL |
| 404 Not Found | URL incorrecte | Vérifier l'URL avec Swagger |
| 400 Bad Request | JSON invalide | Vérifier le format JSON |
| 500 Internal Server Error | Bug dans le code | Lire les logs |

---

## 📞 Support

Si vous avez des questions :
1. Vérifier les logs de l'application
2. Consulter la documentation Swagger
3. Lire le fichier `docs/api-notes.md`
4. Demander de l'aide à votre enseignant

---

## ✅ Checklist Finale

- [ ] J'ai compris ce qu'est une entité JPA
- [ ] Je sais ce qu'est une association (@OneToMany, @ManyToOne)
- [ ] Je comprends le rôle d'un Repository
- [ ] Je comprends le rôle d'un Service
- [ ] Je comprends le rôle d'un Contrôleur
- [ ] Je sais démarrer l'application
- [ ] Je sais accéder à Swagger UI
- [ ] Je sais tester un endpoint GET
- [ ] Je sais tester un endpoint POST
- [ ] Je comprends les codes HTTP (200, 201, 404, etc.)

---

## 🎉 Félicitations !

Vous avez maintenant une application Spring Boot complète avec :
- ✅ 9 entités JPA
- ✅ Toutes les associations configurées
- ✅ 9 repositories
- ✅ 9 services avec logique métier
- ✅ 9 contrôleurs REST
- ✅ Documentation Swagger interactive
- ✅ API testable et documentée

**Prochaines étapes possibles :**
- Ajouter la sécurité (Spring Security)
- Créer des DTO (Data Transfer Objects)
- Ajouter des tests unitaires
- Créer un frontend (React, Angular, Vue.js)
- Déployer l'application

---

**📅 Date de création :** Octobre 2026  
**📝 Projet :** AutoLoc - Système de gestion de location de véhicules  
**🎓 Niveau :** Débutant à Intermédiaire
