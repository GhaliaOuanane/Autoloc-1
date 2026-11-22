# 🧪 Guide de Test des Services d'Affectation

## Prérequis

1. **Démarrer l'application**
   - Ouvrir le projet dans IntelliJ IDEA
   - Lancer la classe `AutolocApiApplication`
   - Attendre que le message "Started AutolocApiApplication" apparaisse
   - L'application sera disponible sur `http://localhost:8080`

2. **Accéder à Swagger UI**
   - Ouvrir un navigateur
   - Aller sur `http://localhost:8080/swagger-ui.html`
   - Vous verrez toutes les APIs disponibles, y compris "Affectations"

---

## 📝 Étape 1 : Préparer les données de test

Avant de tester les affectations, il faut créer les données de base.

### 1.1 Créer une Agence
```http
POST http://localhost:8080/api/agences
Content-Type: application/json

{
  "nom": "Agence Tunis Centre",
  "adresse": "Avenue Habib Bourguiba",
  "telephone": "71123456",
  "email": "tunis@autoloc.tn"
}
```
📸 **Capture à faire :** Réponse de création agence (noter l'ID retourné)

---

### 1.2 Créer un Client
```http
POST http://localhost:8080/api/clients
Content-Type: application/json

{
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont@email.com",
  "telephone": "98765432",
  "adresse": "10 Rue de la République, Tunis"
}
```
📸 **Capture à faire :** Réponse de création client (noter l'ID retourné)

---

### 1.3 Créer des Véhicules
**Véhicule 1 :**
```http
POST http://localhost:8080/api/vehicules
Content-Type: application/json

{
  "immatriculation": "123TUN4567",
  "marque": "Renault",
  "modele": "Clio",
  "categorie": "ECONOMIQUE",
  "tarifJournalier": 50.00,
  "statut": "DISPONIBLE",
  "agenceId": 1
}
```

**Véhicule 2 :**
```http
POST http://localhost:8080/api/vehicules
Content-Type: application/json

{
  "immatriculation": "456TUN7890",
  "marque": "Peugeot",
  "modele": "308",
  "categorie": "INTERMEDIAIRE",
  "tarifJournalier": 70.00,
  "statut": "DISPONIBLE",
  "agenceId": 1
}
```
📸 **Capture à faire :** Réponse de création véhicules (noter les IDs retournés)

---

### 1.4 Créer des Équipements
**GPS :**
```http
POST http://localhost:8080/api/equipements
Content-Type: application/json

{
  "libelle": "GPS"
}
```

**Siège Bébé :**
```http
POST http://localhost:8080/api/equipements
Content-Type: application/json

{
  "libelle": "Siège Bébé"
}
```
📸 **Capture à faire :** Réponse de création équipements (noter les IDs retournés)

---

### 1.5 Créer une Réservation (pour les tests 1 et 4)
```http
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "dateDebut": "2024-06-01",
  "dateFin": "2024-06-10",
  "statut": "EN_ATTENTE",
  "clientId": 1,
  "vehiculeId": 1
}
```
📸 **Capture à faire :** Réponse de création réservation (noter l'ID retourné)

---

## 🎯 Étape 2 : Tester les 5 Services d'Affectation

### ✅ Test 1 : Affecter une réservation à un client

**Objectif :** Associer la réservation créée au client "Dupont Jean"

**Requête Postman :**
```http
POST http://localhost:8080/api/affectations/reservation/1/client?nom=Dupont&prenom=Jean
```

**Résultat attendu :**
- Code HTTP : `200 OK`
- Le client doit apparaître dans la réponse avec ses informations complètes
- La réservation contient les infos du véhicule

📸 **CAPTURE OBLIGATOIRE :**
- Requête dans Postman (URL + paramètres)
- Réponse JSON complète

---

### ✅ Test 2 : Affecter un équipement à un véhicule

**Objectif :** Ajouter un GPS au véhicule Renault Clio

**Requête Postman :**
```http
POST http://localhost:8080/api/affectations/vehicule/1/equipement/1
```

**Résultat attendu :**
- Code HTTP : `200 OK`
- Le véhicule contient maintenant l'équipement "GPS" dans sa liste
- Statut du véhicule reste DISPONIBLE

📸 **CAPTURE OBLIGATOIRE :**
- Requête dans Postman (URL avec IDs)
- Réponse JSON montrant la liste des équipements

**Test supplémentaire :** Ajouter un 2ème équipement
```http
POST http://localhost:8080/api/affectations/vehicule/1/equipement/2
```
Le véhicule doit maintenant avoir 2 équipements (GPS + Siège Bébé)

---

### ✅ Test 3 : Affecter une maintenance à un véhicule

**Objectif :** Créer une maintenance pour la Peugeot 308

**Requête Postman :**
```http
POST http://localhost:8080/api/affectations/vehicule/maintenance?description=Vidange et révision complète&immatriculation=456TUN7890
```

**Résultat attendu :**
- Code HTTP : `200 OK`
- Le statut du véhicule passe de `DISPONIBLE` à `MAINTENANCE`
- Une maintenance est créée avec la description fournie

📸 **CAPTURE OBLIGATOIRE :**
- Requête dans Postman (URL + paramètres query)
- Réponse JSON montrant le statut MAINTENANCE

**Vérification :**
```http
GET http://localhost:8080/api/vehicules/2
```
Le véhicule doit avoir le statut MAINTENANCE

---

### ✅ Test 4 : Affecter un contrat à une réservation

**Objectif :** Créer un contrat pour la réservation existante

**Requête Postman :**
```http
POST http://localhost:8080/api/affectations/contrat/reservation?dateSignature=2024-05-25&dateDebut=2024-06-01&dateFin=2024-06-10
```

**Résultat attendu :**
- Code HTTP : `200 OK`
- Un contrat est créé avec :
  - Date de signature : 2024-05-25
  - Montant total calculé : 50 € × 9 jours = 450 €
  - Valide : true
- La réservation passe en statut `CONFIRMEE`

📸 **CAPTURE OBLIGATOIRE :**
- Requête dans Postman (URL + dates)
- Réponse JSON montrant le contrat créé avec montantTotal

**Vérification :**
```http
GET http://localhost:8080/api/reservations/1
```
La réservation doit avoir le statut CONFIRMEE et un contrat associé

---

### ✅ Test 5 : Créer réservation + contrat en une opération

**Objectif :** Créer une nouvelle réservation avec son contrat en une seule requête

**Requête Postman :**
```http
POST http://localhost:8080/api/affectations/reservation-contrat
Content-Type: application/json

{
  "dateDebut": "2024-07-01",
  "dateFin": "2024-07-10",
  "clientId": 1,
  "vehiculeId": 1,
  "dateSignature": "2024-06-20",
  "montantTotal": 450.00,
  "valide": true
}
```

**Résultat attendu :**
- Code HTTP : `201 CREATED`
- Une réservation est créée avec statut `CONFIRMEE`
- Un contrat est créé et associé à la réservation
- Le véhicule passe en statut `LOUE`
- La réponse contient TOUTES les informations :
  - Réservation (dates, statut, montant)
  - Client (nom, prénom, email)
  - Véhicule (marque, modèle, immatriculation)
  - Contrat (ID, date signature, validité)

📸 **CAPTURE OBLIGATOIRE :**
- Requête dans Postman (JSON body complet)
- Réponse JSON complète avec toutes les infos
- Code HTTP 201 CREATED

**Vérifications :**
1. Vérifier la réservation créée :
   ```http
   GET http://localhost:8080/api/reservations/{idRetourné}
   ```

2. Vérifier le véhicule (statut doit être LOUE) :
   ```http
   GET http://localhost:8080/api/vehicules/1
   ```

---

## 🧪 Tests d'erreurs (optionnel mais recommandé)

### Test erreur 1 : Client inexistant
```http
POST http://localhost:8080/api/affectations/reservation/1/client?nom=Inexistant&prenom=Client
```
**Résultat attendu :** 404 Not Found avec message "Client introuvable"

### Test erreur 2 : Véhicule non disponible
Essayer de créer une réservation avec le véhicule ID=2 qui est en MAINTENANCE
```http
POST http://localhost:8080/api/affectations/reservation-contrat
...
"vehiculeId": 2
...
```
**Résultat attendu :** 400 Bad Request avec message "véhicule n'est pas disponible"

### Test erreur 3 : Contrat déjà existant
Essayer de créer un 2ème contrat pour la même réservation
```http
POST http://localhost:8080/api/affectations/contrat/reservation?dateSignature=2024-05-26&dateDebut=2024-06-01&dateFin=2024-06-10
```
**Résultat attendu :** 400 Bad Request avec message "Un contrat existe déjà"

---

## 📸 Récapitulatif des captures à fournir

### Captures OBLIGATOIRES (minimum 5)
1. ✅ Test 1 : Affecter réservation à client
2. ✅ Test 2 : Affecter équipement à véhicule
3. ✅ Test 3 : Affecter maintenance à véhicule
4. ✅ Test 4 : Affecter contrat à réservation
5. ✅ Test 5 : Créer réservation + contrat

### Captures BONUS (pour avoir une meilleure note)
6. ✅ Swagger UI montrant les 5 endpoints d'affectation
7. ✅ Test d'erreur (client inexistant)
8. ✅ Vérification du changement de statut véhicule

---

## 🎯 Conseils pour les captures d'écran

1. **Utilisez Postman** (plus lisible que cURL)
2. **Affichez toujours :**
   - L'URL complète
   - La méthode HTTP (POST, GET, etc.)
   - Le JSON body si applicable
   - Le code de statut HTTP (200, 201, 400, 404)
   - La réponse JSON complète
3. **Zoomez** pour que le texte soit lisible
4. **Nommez vos fichiers** : `test1_affecter_reservation.png`, etc.

---

## 📋 Checklist finale avant le commit

- [ ] Les 5 tests fonctionnent sans erreur
- [ ] J'ai 5 captures d'écran minimum
- [ ] Les captures sont nommées clairement
- [ ] J'ai testé au moins 1 cas d'erreur
- [ ] J'ai vérifié les changements de statut (MAINTENANCE, LOUE, CONFIRMEE)
- [ ] J'ai consulté la documentation Swagger
- [ ] Je comprends le rôle de chaque service

---

## 🚀 Prochaines étapes après les tests

1. **Organiser les captures** dans un dossier `screenshots/`
2. **Commit et push** sur GitHub :
   ```bash
   git add .
   git commit -m "Atelier Affectation: 5 services d'affectation avec DTOs et contrôleur REST"
   git push origin main
   ```
3. **Préparer le livrable** avec :
   - Code source (déjà fait)
   - Captures d'écran
   - Documentation (ATELIER_AFFECTATION.md)

---

**Bon courage ! 💪**
