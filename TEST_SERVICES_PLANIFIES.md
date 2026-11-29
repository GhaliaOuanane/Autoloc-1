# 🧪 Test des Services Planifiés - Guide Rapide

## 🎯 Objectif
Tester les deux services planifiés créés :
1. **ContratSchedulerService** - Identifie les contrats à échéance (7h du matin, lun-ven)
2. **VehiculeSchedulerService** - Libère les véhicules en fin de location (1h du matin, tous les jours)

---

## 🚀 Méthode 1 : Test avec fixedRate (Recommandé pour les tests)

### Étape 1 : Activer les tests automatiques

Modifiez les fichiers suivants pour activer les tests toutes les X secondes :

#### Dans ContratSchedulerService.java
Décommenter cette méthode (ligne ~90) :
```java
@Scheduled(fixedRate = 60000)  // Test toutes les 60 secondes
public void testIdentifierContratsAEcheance() {
    log.info("TEST : Exécution du test d'identification des contrats");
    identifierContratsAEcheance();
}
```

#### Dans VehiculeSchedulerService.java
Décommenter cette méthode (ligne ~90) :
```java
@Scheduled(fixedRate = 30000)  // Test toutes les 30 secondes
public void testLibererVehiculesFinLocation() {
    log.info("TEST : Exécution du test de libération des véhicules");
    libererVehiculesFinLocation();
}
```

### Étape 2 : Créer des données de test avec Postman

#### Test 1 : Contrat à échéance (dans 2 jours)
```http
POST http://localhost:8080/api/affectations/reservation-contrat
Content-Type: application/json

{
  "dateDebut": "2024-11-29",
  "dateFin": "2024-12-01",
  "clientId": 1,
  "vehiculeId": 1,
  "dateSignature": "2024-11-28",
  "montantTotal": 150.00,
  "valide": true
}
```

#### Test 2 : Réservation terminée (date passée)
```http
POST http://localhost:8080/api/affectations/reservation-contrat
Content-Type: application/json

{
  "dateDebut": "2024-11-20",
  "dateFin": "2024-11-28",
  "clientId": 1,
  "vehiculeId": 2,
  "dateSignature": "2024-11-19",
  "montantTotal": 400.00,
  "valide": true
}
```

### Étape 3 : Démarrer l'application
1. Lancer `AutolocApiApplication.java` depuis IntelliJ
2. Attendre le démarrage complet

### Étape 4 : Observer les logs

**Dans la console IntelliJ, vous devriez voir :**

Toutes les 60 secondes (ContratSchedulerService) :
```
TEST : Exécution du test d'identification des contrats
=== DÉBUT : Identification des contrats arrivant à échéance ===
⚠️ CONTRAT À ÉCHÉANCE - ID: 1, Date fin: 2024-12-01, Client: Dupont Jean
✅ 1 contrat(s) identifié(s) arrivant à échéance dans les 48 heures
=== FIN : Identification des contrats arrivant à échéance ===
```

Toutes les 30 secondes (VehiculeSchedulerService) :
```
TEST : Exécution du test de libération des véhicules
=== DÉBUT : Libération des véhicules en fin de location ===
✅ Réservation terminée - ID: 2, Date fin: 2024-11-28, Client: Dupont Jean
🚗 Véhicule libéré - ID: 2, Immatriculation: 456TUN7890, Marque: Peugeot 308
✅ Résumé : 1 réservation(s) terminée(s), 1 véhicule(s) libéré(s)
=== FIN : Libération des véhicules en fin de location ===
```

### Étape 5 : Vérifier les résultats

#### Vérifier le statut du véhicule libéré
```http
GET http://localhost:8080/api/vehicules/2
```
**Résultat attendu :** `"statut": "DISPONIBLE"`

#### Vérifier le statut de la réservation terminée
```http
GET http://localhost:8080/api/reservations/2
```
**Résultat attendu :** `"statut": "TERMINEE"`

### Étape 6 : Désactiver les tests
⚠️ **IMPORTANT :** Une fois les tests terminés, recommenter les méthodes de test pour éviter qu'elles s'exécutent en production !

---

## 📸 Captures d'écran obligatoires

### Capture 1 : Logs ContratSchedulerService
Montrant :
- Message "TEST : Exécution du test"
- Contrat(s) identifié(s) à échéance
- Informations du client et dates

### Capture 2 : Logs VehiculeSchedulerService
Montrant :
- Réservation(s) terminée(s)
- Véhicule(s) libéré(s)
- Changement de statut DISPONIBLE

### Capture 3 : Vérification Postman/Swagger
- GET /api/vehicules/{id} montrant statut DISPONIBLE
- GET /api/reservations/{id} montrant statut TERMINEE

---

## 🕐 Méthode 2 : Test avec les heures réelles (Production)

### Configuration des expressions Cron

Les services s'exécuteront automatiquement aux heures programmées :

#### ContratSchedulerService
- **Horaire :** 7h00 du matin
- **Jours :** Lundi à Vendredi
- **Expression :** `0 0 7 * * MON-FRI`

#### VehiculeSchedulerService
- **Horaire :** 1h00 du matin
- **Jours :** Tous les jours
- **Expression :** `0 0 1 * * *`

### Pour tester en production
1. Créer des données avec des dates appropriées
2. Laisser l'application tourner
3. Vérifier les logs le lendemain matin

---

## 🧪 Scénarios de test complets

### Scénario 1 : Plusieurs contrats à échéance

Créer 3 réservations avec dates différentes :
```
Réservation 1 : Fin aujourd'hui (doit être détectée)
Réservation 2 : Fin demain (doit être détectée)
Réservation 3 : Fin dans 2 jours (doit être détectée)
Réservation 4 : Fin dans 5 jours (NE doit PAS être détectée)
```

**Résultat attendu :** 3 contrats identifiés à échéance

### Scénario 2 : Plusieurs véhicules à libérer

Créer 3 réservations terminées :
```
Réservation A : Terminée hier (véhicule ID 1)
Réservation B : Terminée il y a 3 jours (véhicule ID 2)
Réservation C : Terminée il y a une semaine (véhicule ID 3)
```

**Résultat attendu :** 3 véhicules libérés, 3 réservations terminées

### Scénario 3 : Réservation en cours (ne doit pas être libérée)

Créer une réservation avec date de fin dans le futur :
```json
{
  "dateDebut": "2024-11-29",
  "dateFin": "2024-12-15",
  "clientId": 1,
  "vehiculeId": 4,
  "dateSignature": "2024-11-28",
  "montantTotal": 800.00,
  "valide": true
}
```

**Résultat attendu :** Véhicule reste en statut LOUE, réservation reste CONFIRMEE

---

## ⚠️ Résolution de problèmes

### Problème : Les services ne s'exécutent pas
✅ **Solutions :**
1. Vérifier que `@EnableScheduling` est présent dans `AutolocApiApplication`
2. Vérifier que les services ont `@Service`
3. Vérifier que les méthodes ont `@Scheduled`
4. Redémarrer l'application

### Problème : Aucun contrat détecté
✅ **Solutions :**
1. Vérifier qu'il existe des réservations avec date de fin dans les 48h
2. Vérifier que les contrats sont valides (`valide = true`)
3. Vérifier la date système (`LocalDate.now()`)

### Problème : Les véhicules ne sont pas libérés
✅ **Solutions :**
1. Vérifier que la réservation a le statut CONFIRMEE
2. Vérifier que la date de fin est passée
3. Vérifier que le véhicule a le statut LOUE
4. Vérifier les logs pour voir les erreurs

### Problème : Les logs n'apparaissent pas
✅ **Solutions :**
1. Vérifier la configuration des logs dans `application.properties`
2. Ajouter si nécessaire :
   ```properties
   logging.level.tn.esprit.autoloc.service=INFO
   ```
3. Redémarrer l'application

---

## 📋 Checklist de test

### Avant de tester
- [ ] @EnableScheduling est activé
- [ ] Méthodes de test décommentées (pour tests rapides)
- [ ] Application démarrée
- [ ] Données de test créées

### Pendant les tests
- [ ] Observer les logs dans la console
- [ ] Vérifier l'exécution toutes les X secondes
- [ ] Prendre des captures d'écran

### Après les tests
- [ ] Vérifier les statuts des véhicules (DISPONIBLE)
- [ ] Vérifier les statuts des réservations (TERMINEE)
- [ ] Vérifier que les contrats à échéance sont identifiés
- [ ] Recommenter les méthodes de test

### Livraison
- [ ] 3 captures d'écran minimum
- [ ] Documentation complète
- [ ] Code sans méthodes de test actives
- [ ] Commit et push sur GitHub

---

## 🎓 Résumé des annotations

| Annotation | Utilisation |
|------------|-------------|
| `@EnableScheduling` | Active le scheduling dans l'application |
| `@Scheduled(cron = "...")` | Définit une tâche avec expression cron |
| `@Scheduled(fixedRate = X)` | Exécute toutes les X millisecondes |
| `@Scheduled(fixedDelay = X)` | Attend X ms après la fin d'exécution |
| `@Transactional` | Garantit la cohérence des transactions |
| `@Slf4j` | Active le logging avec Lombok |

---

**Bon courage pour les tests ! 💪**

**N'oubliez pas de prendre les captures d'écran des logs ! 📸**
