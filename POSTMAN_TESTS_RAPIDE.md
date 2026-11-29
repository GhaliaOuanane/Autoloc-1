# 🚀 Tests Postman - Guide Rapide

## ⚡ Démarrage Rapide

### 1️⃣ Démarrer l'application
1. Ouvrir **IntelliJ IDEA**
2. Ouvrir le projet `autoloc1`
3. Localiser et exécuter : `src/main/java/tn/esprit/autoloc/AutolocApiApplication.java`
4. Attendre le message : **"Started AutolocApiApplication"**
5. L'API sera disponible sur : `http://localhost:8080/api`

### 2️⃣ Accéder à Swagger (Optionnel)
Ouvrir dans le navigateur : `http://localhost:8080/swagger-ui.html`

---

## 📦 Collection Postman - Données de Base

### Créer une Agence
```http
POST http://localhost:8080/api/agences
Content-Type: application/json

{
  "nom": "Agence Tunis Centre",
  "adresse": "Avenue Habib Bourguiba, Tunis",
  "telephone": "71123456",
  "email": "tunis@autoloc.tn"
}
```
✅ **Résultat attendu :** Status 201, retourne l'ID de l'agence (ex: 1)

---

### Créer un Client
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
✅ **Résultat attendu :** Status 201, retourne l'ID du client (ex: 1)

---

### Créer 2 Véhicules
**Véhicule 1 - Renault Clio**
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

**Véhicule 2 - Peugeot 308**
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
✅ **Résultat attendu :** Status 201 pour chaque véhicule

---

### Créer 2 Équipements
**GPS**
```http
POST http://localhost:8080/api/equipements
Content-Type: application/json

{
  "libelle": "GPS"
}
```

**Siège Bébé**
```http
POST http://localhost:8080/api/equipements
Content-Type: application/json

{
  "libelle": "Siège Bébé"
}
```
✅ **Résultat attendu :** Status 201 pour chaque équipement

---

### Créer une Réservation
```http
POST http://localhost:8080/api/reservations
Content-Type: application/json

{
  "dateDebut": "2024-12-01",
  "dateFin": "2024-12-10",
  "statut": "EN_ATTENTE",
  "clientId": 1,
  "vehiculeId": 1
}
```
✅ **Résultat attendu :** Status 201, retourne l'ID de la réservation

---

## 🎯 LES 5 TESTS D'AFFECTATION

### ✅ TEST 1 : Affecter une réservation à un client
```http
POST http://localhost:8080/api/affectations/reservation/1/client?nom=Dupont&prenom=Jean
```

**Résultat attendu :**
```json
{
  "idReservation": 1,
  "dateDebut": "2024-12-01",
  "dateFin": "2024-12-10",
  "statut": "EN_ATTENTE",
  "montantTotal": 450.00,
  "clientId": 1,
  "clientNom": "Dupont",
  "clientPrenom": "Jean",
  "clientEmail": "jean.dupont@email.com",
  "vehiculeId": 1,
  "vehiculeMarque": "Renault",
  "vehiculeModele": "Clio",
  "vehiculeImmatriculation": "123TUN4567"
}
```
📸 **CAPTURE OBLIGATOIRE**

---

### ✅ TEST 2 : Affecter un équipement à un véhicule
```http
POST http://localhost:8080/api/affectations/vehicule/1/equipement/1
```

**Résultat attendu :** Le véhicule avec l'équipement GPS ajouté
📸 **CAPTURE OBLIGATOIRE**

---

### ✅ TEST 3 : Affecter une maintenance à un véhicule
```http
POST http://localhost:8080/api/affectations/vehicule/maintenance?description=Vidange et révision complète&immatriculation=456TUN7890
```

**Résultat attendu :** Le véhicule avec statut `MAINTENANCE`
📸 **CAPTURE OBLIGATOIRE**

---

### ✅ TEST 4 : Affecter un contrat à une réservation
```http
POST http://localhost:8080/api/affectations/contrat/reservation?dateSignature=2024-11-25&dateDebut=2024-12-01&dateFin=2024-12-10
```

**Résultat attendu :** Un contrat créé avec montant calculé (450€)
📸 **CAPTURE OBLIGATOIRE**

---

### ✅ TEST 5 : Créer réservation + contrat en une opération
```http
POST http://localhost:8080/api/affectations/reservation-contrat
Content-Type: application/json

{
  "dateDebut": "2025-01-15",
  "dateFin": "2025-01-25",
  "clientId": 1,
  "vehiculeId": 1,
  "dateSignature": "2025-01-10",
  "montantTotal": 500.00,
  "valide": true
}
```

**Résultat attendu :** Status 201, réservation + contrat créés, véhicule passe en statut `LOUE`
📸 **CAPTURE OBLIGATOIRE**

---

## 📸 Checklist des Captures

- [ ] Test 1 : Affecter réservation à client
- [ ] Test 2 : Affecter équipement à véhicule
- [ ] Test 3 : Affecter maintenance à véhicule (montrer statut MAINTENANCE)
- [ ] Test 4 : Affecter contrat à réservation (montrer montant calculé)
- [ ] Test 5 : Créer réservation + contrat (montrer Status 201 CREATED)
- [ ] BONUS : Swagger UI avec les endpoints affectations

---

## ⚠️ Résolution de Problèmes

### Erreur : "Connection refused"
➡️ **Solution :** L'application n'est pas démarrée. Lancer `AutolocApiApplication.java`

### Erreur : "404 Not Found"
➡️ **Solution :** Vérifier l'URL (doit commencer par `/api/`)

### Erreur : "Client introuvable"
➡️ **Solution :** Créer le client avant avec `POST /api/clients`

### Erreur : "Véhicule non disponible"
➡️ **Solution :** Le véhicule est en MAINTENANCE ou LOUE. Utiliser un autre véhicule avec statut DISPONIBLE

---

## 🎓 Ordre Recommandé des Tests

1. ✅ Démarrer l'application
2. ✅ Créer les données de base (agence, client, véhicules, équipements, réservation)
3. ✅ Test 2 : Affecter équipement (le plus simple)
4. ✅ Test 1 : Affecter réservation à client
5. ✅ Test 4 : Affecter contrat à réservation
6. ✅ Test 3 : Affecter maintenance
7. ✅ Test 5 : Créer réservation + contrat complet

---

**Bon courage ! 💪 N'oubliez pas de prendre les captures d'écran !**
