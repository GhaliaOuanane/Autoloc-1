# 🧪 Test des Requêtes Métier - Guide Postman

## 🎯 7 Requêtes à tester

✅ **3 Requêtes KEYWORD**
✅ **4 Requêtes JPQL**

---

## 📋 Préparation des données de test

Avant de tester, créez des données avec Postman :

```
1 agence → 2 véhicules → 1 client → 3 réservations → 3 contrats
```

---

## 🔑 REQUÊTES KEYWORD

### ✅ Test 1 : Contrats d'un client

**URL :**
```
GET http://localhost:8080/api/requetes/contrats/client?nom=Dupont&prenom=Jean
```

**Résultat attendu :** Liste des contrats du client Dupont Jean

📸 **CAPTURE 1**

---

### ✅ Test 2 : Réservations client-véhicule par période

**URL :**
```
GET http://localhost:8080/api/requetes/reservations/client-vehicule?clientId=1&vehiculeId=1&dateFinDebut=2024-01-01&dateFinFin=2024-12-31
```

**Résultat attendu :** Réservations triées par date de fin décroissante

📸 **CAPTURE 2**

---

### ✅ Test 3 : Agences avec contrat > montant

**URL :**
```
GET http://localhost:8080/api/requetes/agences/contrat-superieur?montant=300.00
```

**Résultat attendu :** Agences ayant au moins un contrat > 300€

📸 **CAPTURE 3**

---

## 📝 REQUÊTES JPQL

### ✅ Test 4 : Véhicules disponibles

**URL :**
```
GET http://localhost:8080/api/requetes/vehicules/disponibles?ville=Tunis&categorie=ECONOMIQUE&dateDebut=2025-02-01&dateFin=2025-02-10
```

**Résultat attendu :** Véhicules disponibles sans réservation chevauchante

📸 **CAPTURE 4**

---

### ✅ Test 5 : Chiffre d'affaires par agence

**URL :**
```
GET http://localhost:8080/api/requetes/chiffre-affaires
```

**Résultat attendu :**
```json
[
  {
    "agenceId": 1,
    "agenceNom": "Agence Tunis Centre",
    "chiffreAffaires": 1350.00
  }
]
```

📸 **CAPTURE 5**

---

### ✅ Test 6 : Contrats à échéance sous N heures

**URL :**
```
GET http://localhost:8080/api/requetes/contrats/echeance?heures=48
```

**Résultat attendu :** Contrats arrivant à échéance dans les 48h

📸 **CAPTURE 6**

---

### ✅ Test 7 : Top 5 clients par réservations

**URL :**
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
    "nombreReservations": 3
  }
]
```

📸 **CAPTURE 7**

---

## 📸 Checklist des captures

- [ ] Capture 1 : Contrats d'un client
- [ ] Capture 2 : Réservations client-véhicule
- [ ] Capture 3 : Agences avec contrat > montant
- [ ] Capture 4 : Véhicules disponibles
- [ ] Capture 5 : Chiffre d'affaires par agence
- [ ] Capture 6 : Contrats à échéance
- [ ] Capture 7 : Top 5 clients

---

## 🚀 Accès Swagger UI

Alternativement, testez via Swagger :
```
http://localhost:8080/swagger-ui.html
```

Cherchez la section **"Requêtes Métier"**

---

**Bon test ! 💪**
