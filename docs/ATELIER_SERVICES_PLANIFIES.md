# Atelier Services Planifiés (Scheduled Tasks) - Guide Complet

## 📋 Table des matières
1. [Vue d'ensemble](#vue-densemble)
2. [Configuration du scheduling](#configuration-du-scheduling)
3. [Service 1 : ContratSchedulerService](#service-1--contratschedulerservice)
4. [Service 2 : VehiculeSchedulerService](#service-2--vehiculeschedulerservice)
5. [Expressions Cron expliquées](#expressions-cron-expliquées)
6. [Tests et validation](#tests-et-validation)
7. [Logs et monitoring](#logs-et-monitoring)

---

## 🎯 Vue d'ensemble

Les **services planifiés** (Scheduled Tasks) permettent d'exécuter automatiquement des tâches à intervalles réguliers ou à des moments précis. Dans notre système Autoloc, nous avons créé deux services planifiés :

### Service 1 : ContratSchedulerService
- **Fréquence :** Tous les jours de la semaine (Lundi-Vendredi) à 7h du matin
- **Objectif :** Identifier les contrats arrivant à échéance dans les 48 heures
- **Action :** Générer des logs d'alerte pour les contrats à échéance

### Service 2 : VehiculeSchedulerService
- **Fréquence :** Chaque jour à 1h du matin
- **Objectif :** Gérer automatiquement les fins de location
- **Actions :**
  - Fermer les réservations terminées (StatutReservation.TERMINEE)
  - Remettre les véhicules en statut DISPONIBLE

---

## ⚙️ Configuration du scheduling

### Activation du scheduling dans l'application

Dans `AutolocApiApplication.java`, l'annotation `@EnableScheduling` active le support des tâches planifiées :

```java
@SpringBootApplication
@EnableScheduling  // ← Active le scheduling
public class AutolocApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(AutolocApiApplication.class, args);
    }
}
```

### Points importants
- ✅ `@EnableScheduling` doit être présent dans la classe principale
- ✅ Les services planifiés doivent être annotés avec `@Service`
- ✅ Les méthodes planifiées utilisent `@Scheduled`
- ✅ Spring Boot gère automatiquement l'exécution des tâches

---

## 📅 Service 1 : ContratSchedulerService

### Objectif
Identifier les contrats qui arrivent à échéance dans les 48 heures afin d'alerter le système et préparer les actions nécessaires (rappels clients, préparation des véhicules, etc.).

### Code complet

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsAEcheance() {
        log.info("=== DÉBUT : Identification des contrats arrivant à échéance ===");
        
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dans48Heures = aujourdhui.plusDays(2);
        
        List<Contrat> tousLesContrats = contratRepository.findAll();
        int nombreContratsEcheance = 0;
        
        for (Contrat contrat : tousLesContrats) {
            if (contrat.getValide() && contrat.getReservation() != null) {
                Reservation reservation = contrat.getReservation();
                LocalDate dateFin = reservation.getDateFin();
                
                // Vérifier si la date de fin est dans les 48 heures
                if (dateFin != null && 
                    (dateFin.isEqual(aujourdhui) || 
                     dateFin.isEqual(dans48Heures) || 
                     (dateFin.isAfter(aujourdhui) && dateFin.isBefore(dans48Heures.plusDays(1))))) {
                    
                    nombreContratsEcheance++;
                    
                    log.warn("⚠️ CONTRAT À ÉCHÉANCE - ID: {}, Date fin: {}, Client: {} {}",
                            contrat.getIdContrat(),
                            dateFin,
                            reservation.getClient().getNom(),
                            reservation.getClient().getPrenom()
                    );
                }
            }
        }
        
        log.info("✅ {} contrat(s) identifié(s) arrivant à échéance", nombreContratsEcheance);
        log.info("=== FIN : Identification des contrats arrivant à échéance ===");
    }
}
```

### Fonctionnement détaillé

1. **Récupération des données**
   - Récupère tous les contrats valides de la base de données
   - Calcule la date dans 48 heures

2. **Vérification de chaque contrat**
   ```java
   if (dateFin.isEqual(aujourdhui) || 
       dateFin.isEqual(dans48Heures) || 
       (dateFin.isAfter(aujourdhui) && dateFin.isBefore(dans48Heures.plusDays(1))))
   ```
   Cette condition vérifie si la date de fin est :
   - Égale à aujourd'hui (location se termine aujourd'hui)
   - Égale à dans 48 heures
   - Entre aujourd'hui et dans 48 heures

3. **Génération des alertes**
   - Log d'avertissement (`log.warn`) pour chaque contrat à échéance
   - Affiche les informations du client et du véhicule

### Expression Cron : `0 0 7 * * MON-FRI`

| Position | Valeur | Signification |
|----------|--------|---------------|
| 1 | 0 | Seconde = 0 |
| 2 | 0 | Minute = 0 |
| 3 | 7 | Heure = 7h du matin |
| 4 | * | Tous les jours du mois |
| 5 | * | Tous les mois |
| 6 | MON-FRI | Lundi à Vendredi uniquement |

**Résultat :** S'exécute du lundi au vendredi à 7h00:00 du matin

---

## 🚗 Service 2 : VehiculeSchedulerService

### Objectif
Gérer automatiquement la fin des locations en :
- Fermant les réservations terminées
- Libérant les véhicules pour de nouvelles locations

### Code complet

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehiculesFinLocation() {
        log.info("=== DÉBUT : Libération des véhicules en fin de location ===");
        
        LocalDate aujourdhui = LocalDate.now();
        List<Reservation> toutesReservations = reservationRepository.findAll();
        
        int nombreVehiculesLiberes = 0;
        int nombreReservationsTerminees = 0;
        
        for (Reservation reservation : toutesReservations) {
            // Vérifier si la réservation est CONFIRMEE et que la date de fin est passée
            if (reservation.getStatut() == StatutReservation.CONFIRMEE && 
                reservation.getDateFin() != null && 
                reservation.getDateFin().isBefore(aujourdhui)) {
                
                // 1. Changer le statut de la réservation en TERMINEE
                reservation.setStatut(StatutReservation.TERMINEE);
                reservationRepository.save(reservation);
                nombreReservationsTerminees++;
                
                // 2. Remettre le véhicule en statut DISPONIBLE
                Vehicule vehicule = reservation.getVehicule();
                if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                    vehicule.setStatut(StatutVehicule.DISPONIBLE);
                    vehiculeRepository.save(vehicule);
                    nombreVehiculesLiberes++;
                    
                    log.info("🚗 Véhicule libéré - Immatriculation: {}, Marque: {} {}",
                            vehicule.getImmatriculation(),
                            vehicule.getMarque(),
                            vehicule.getModele()
                    );
                }
            }
        }
        
        log.info("✅ {} réservation(s) terminée(s), {} véhicule(s) libéré(s)", 
                nombreReservationsTerminees, nombreVehiculesLiberes);
        log.info("=== FIN : Libération des véhicules en fin de location ===");
    }
}
```

### Fonctionnement détaillé

1. **Identification des réservations terminées**
   ```java
   if (reservation.getStatut() == StatutReservation.CONFIRMEE && 
       reservation.getDateFin().isBefore(aujourdhui))
   ```
   - Vérifie que la réservation est CONFIRMEE (en cours)
   - Vérifie que la date de fin est passée

2. **Fermeture de la réservation**
   ```java
   reservation.setStatut(StatutReservation.TERMINEE);
   reservationRepository.save(reservation);
   ```

3. **Libération du véhicule**
   ```java
   vehicule.setStatut(StatutVehicule.DISPONIBLE);
   vehiculeRepository.save(vehicule);
   ```

4. **Génération de statistiques**
   - Compte le nombre de réservations terminées
   - Compte le nombre de véhicules libérés
   - Affiche un résumé dans les logs

### Expression Cron : `0 0 1 * * *`

| Position | Valeur | Signification |
|----------|--------|---------------|
| 1 | 0 | Seconde = 0 |
| 2 | 0 | Minute = 0 |
| 3 | 1 | Heure = 1h du matin |
| 4 | * | Tous les jours du mois |
| 5 | * | Tous les mois |
| 6 | * | Tous les jours de la semaine |

**Résultat :** S'exécute chaque jour à 1h00:00 du matin

---

## 📐 Expressions Cron expliquées

### Format général
```
┌───────────── seconde (0-59)
│ ┌───────────── minute (0-59)
│ │ ┌───────────── heure (0-23)
│ │ │ ┌───────────── jour du mois (1-31)
│ │ │ │ ┌───────────── mois (1-12 ou JAN-DEC)
│ │ │ │ │ ┌───────────── jour de la semaine (0-7 ou MON-SUN, 0 et 7 = dimanche)
│ │ │ │ │ │
* * * * * *
```

### Caractères spéciaux

| Caractère | Signification | Exemple |
|-----------|---------------|---------|
| * | Tous les valeurs | `* * * * * *` = Chaque seconde |
| , | Liste de valeurs | `0 0 8,12,18 * * *` = 8h, 12h et 18h |
| - | Plage de valeurs | `0 0 9-17 * * *` = De 9h à 17h |
| / | Incréments | `0 */15 * * * *` = Toutes les 15 minutes |
| ? | Pas de valeur spécifique | Utilisé pour jour du mois ou jour de la semaine |
| L | Dernier | `0 0 0 L * *` = Dernier jour du mois |
| W | Jour ouvrable | `0 0 0 15W * *` = Jour ouvrable le plus proche du 15 |

### Exemples pratiques

| Expression | Description |
|------------|-------------|
| `0 0 0 * * *` | Chaque jour à minuit |
| `0 0 12 * * *` | Chaque jour à midi |
| `0 0 8 * * MON-FRI` | Lundi à vendredi à 8h |
| `0 0/30 * * * *` | Toutes les 30 minutes |
| `0 0 9-17 * * MON-FRI` | Heures de bureau (9h-17h, lun-ven) |
| `0 0 0 1 * *` | Premier jour de chaque mois à minuit |
| `0 0 0 * * SUN` | Chaque dimanche à minuit |

---

## 🧪 Tests et validation

### Test 1 : Vérifier que le scheduling est actif

**Vérification au démarrage de l'application :**
```
INFO  - Started AutolocApiApplication in X seconds
INFO  - Scheduled task enabled
```

### Test 2 : Tester manuellement les services

Pour tester sans attendre l'heure programmée, décommenter les méthodes de test dans les services :

#### ContratSchedulerService
```java
@Scheduled(fixedRate = 60000)  // Toutes les 60 secondes
public void testIdentifierContratsAEcheance() {
    log.info("TEST : Exécution du test d'identification des contrats");
    identifierContratsAEcheance();
}
```

#### VehiculeSchedulerService
```java
@Scheduled(fixedRate = 30000)  // Toutes les 30 secondes
public void testLibererVehiculesFinLocation() {
    log.info("TEST : Exécution du test de libération des véhicules");
    libererVehiculesFinLocation();
}
```

**⚠️ Important :** Supprimer ou commenter ces méthodes de test en production !

### Test 3 : Créer des données de test

#### Pour ContratSchedulerService (contrats à échéance)

1. Créer une réservation avec date de fin dans 2 jours :
   ```json
   POST /api/affectations/reservation-contrat
   {
     "dateDebut": "2024-11-28",
     "dateFin": "2024-12-01",  // Dans 2 jours
     "clientId": 1,
     "vehiculeId": 1,
     "dateSignature": "2024-11-27",
     "montantTotal": 150.00,
     "valide": true
   }
   ```

2. Redémarrer l'application ou attendre 7h du matin un jour de semaine

3. Vérifier les logs :
   ```
   ⚠️ CONTRAT À ÉCHÉANCE - ID: 1, Date fin: 2024-12-01, Client: Dupont Jean
   ✅ 1 contrat(s) identifié(s) arrivant à échéance
   ```

#### Pour VehiculeSchedulerService (libération véhicules)

1. Créer une réservation avec date de fin passée :
   ```json
   POST /api/affectations/reservation-contrat
   {
     "dateDebut": "2024-11-20",
     "dateFin": "2024-11-28",  // Date passée
     "clientId": 1,
     "vehiculeId": 2,
     "dateSignature": "2024-11-19",
     "montantTotal": 400.00,
     "valide": true
   }
   ```

2. Redémarrer l'application ou attendre 1h du matin

3. Vérifier les logs :
   ```
   ✅ Réservation terminée - ID: 1, Date fin: 2024-11-28
   🚗 Véhicule libéré - Immatriculation: 456TUN7890, Statut: DISPONIBLE
   ✅ 1 réservation(s) terminée(s), 1 véhicule(s) libéré(s)
   ```

4. Vérifier le statut du véhicule :
   ```http
   GET /api/vehicules/2
   ```
   Le statut doit être `DISPONIBLE`

---

## 📊 Logs et monitoring

### Format des logs

Les services planifiés génèrent des logs structurés pour faciliter le monitoring :

#### ContratSchedulerService
```
2024-11-29 07:00:00 INFO  - === DÉBUT : Identification des contrats arrivant à échéance ===
2024-11-29 07:00:00 WARN  - ⚠️ CONTRAT À ÉCHÉANCE - ID: 5, Date fin: 2024-12-01, Client: Martin Sophie
2024-11-29 07:00:00 WARN  - ⚠️ CONTRAT À ÉCHÉANCE - ID: 8, Date fin: 2024-11-30, Client: Dubois Pierre
2024-11-29 07:00:00 INFO  - ✅ 2 contrat(s) identifié(s) arrivant à échéance dans les 48 heures
2024-11-29 07:00:00 INFO  - === FIN : Identification des contrats arrivant à échéance ===
```

#### VehiculeSchedulerService
```
2024-11-29 01:00:00 INFO  - === DÉBUT : Libération des véhicules en fin de location ===
2024-11-29 01:00:00 INFO  - ✅ Réservation terminée - ID: 12, Date fin: 2024-11-28, Client: Durand Marie
2024-11-29 01:00:00 INFO  - 🚗 Véhicule libéré - ID: 3, Immatriculation: 789TUN1234, Marque: Citroën C3
2024-11-29 01:00:00 INFO  - ✅ Résumé : 1 réservation(s) terminée(s), 1 véhicule(s) libéré(s)
2024-11-29 01:00:00 INFO  - === FIN : Libération des véhicules en fin de location ===
```

### Niveaux de log

| Niveau | Utilisation |
|--------|-------------|
| INFO | Début/fin de tâche, statistiques |
| WARN | Contrats à échéance (alertes) |
| ERROR | Erreurs d'exécution |
| DEBUG | Détails techniques (désactivé par défaut) |

### Configuration des logs (application.properties)

```properties
# Niveau de log pour les services planifiés
logging.level.tn.esprit.autoloc.service=INFO

# Logs détaillés pour debug
# logging.level.tn.esprit.autoloc.service=DEBUG
```

---

## 🎓 Points clés à retenir

1. **@EnableScheduling**
   - Active le support des tâches planifiées
   - Doit être sur la classe principale `@SpringBootApplication`

2. **@Scheduled**
   - Marque une méthode comme tâche planifiée
   - Supporte `cron`, `fixedRate`, `fixedDelay`

3. **@Transactional**
   - Utilisé pour garantir la cohérence des données
   - `readOnly = true` pour les lectures seules

4. **Expressions Cron**
   - Format : `seconde minute heure jour mois jour-semaine`
   - Utiliser `MON-FRI` pour les jours de semaine
   - Utiliser `*` pour "tous"

5. **Logs structurés**
   - Facilite le monitoring et le debug
   - Utiliser `@Slf4j` pour le logging

6. **Tests**
   - Créer des méthodes de test avec `fixedRate`
   - Les supprimer en production

---

## 📝 Checklist de livraison

- [x] @EnableScheduling ajouté dans AutolocApiApplication
- [x] ContratSchedulerService créé avec @Scheduled(cron = "0 0 7 * * MON-FRI")
- [x] VehiculeSchedulerService créé avec @Scheduled(cron = "0 0 1 * * *")
- [x] Logs structurés avec @Slf4j
- [x] @Transactional sur les méthodes qui modifient les données
- [x] Documentation complète (ATELIER_SERVICES_PLANIFIES.md)
- [ ] Tests avec données réelles
- [ ] Captures d'écran des logs
- [ ] Commit et push sur GitHub

---

**Auteur:** Projet Autoloc - Spring Boot  
**Date:** 2024  
**Version:** 1.0
