package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié pour gérer automatiquement les véhicules et réservations
 * Remet les véhicules en statut DISPONIBLE à la fin des locations
 * Ferme les réservations terminées
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /**
     * Tâche planifiée qui s'exécute chaque jour à 1h du matin
     * - Identifie les réservations dont la date de fin est passée
     * - Change le statut de la réservation en TERMINEE
     * - Remet le véhicule en statut DISPONIBLE
     * 
     * Expression Cron : "0 0 1 * * *"
     * - 0 : seconde (0)
     * - 0 : minute (0)
     * - 1 : heure (1h du matin)
     * - * : jour du mois (tous)
     * - * : mois (tous)
     * - * : jour de la semaine (tous)
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehiculesFinLocation() {
        log.info("=== DÉBUT : Libération des véhicules en fin de location ===");
        
        LocalDate aujourdhui = LocalDate.now();
        
        // Récupérer toutes les réservations actives (CONFIRMEE)
        List<Reservation> toutesReservations = reservationRepository.findAll();
        
        int nombreVehiculesLiberes = 0;
        int nombreReservationsTerminees = 0;
        
        for (Reservation reservation : toutesReservations) {
            // Vérifier si la réservation est CONFIRMEE et que la date de fin est passée
            if (reservation.getStatut() == StatutReservation.CONFIRMEE && 
                reservation.getDateFin() != null && 
                reservation.getDateFin().isBefore(aujourdhui)) {
                
                // Changer le statut de la réservation en TERMINEE
                reservation.setStatut(StatutReservation.TERMINEE);
                reservationRepository.save(reservation);
                nombreReservationsTerminees++;
                
                log.info("✅ Réservation terminée - ID: {}, Date fin: {}, Client: {} {}",
                        reservation.getIdReservation(),
                        reservation.getDateFin(),
                        reservation.getClient() != null ? reservation.getClient().getNom() : "N/A",
                        reservation.getClient() != null ? reservation.getClient().getPrenom() : "N/A"
                );
                
                // Remettre le véhicule en statut DISPONIBLE
                Vehicule vehicule = reservation.getVehicule();
                if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                    vehicule.setStatut(StatutVehicule.DISPONIBLE);
                    vehiculeRepository.save(vehicule);
                    nombreVehiculesLiberes++;
                    
                    log.info("🚗 Véhicule libéré - ID: {}, Immatriculation: {}, Marque: {} {}, Statut: DISPONIBLE",
                            vehicule.getIdVehicule(),
                            vehicule.getImmatriculation(),
                            vehicule.getMarque(),
                            vehicule.getModele()
                    );
                }
            }
        }
        
        if (nombreVehiculesLiberes == 0 && nombreReservationsTerminees == 0) {
            log.info("ℹ️ Aucune location terminée aujourd'hui");
        } else {
            log.info("✅ Résumé : {} réservation(s) terminée(s), {} véhicule(s) libéré(s)", 
                    nombreReservationsTerminees, nombreVehiculesLiberes);
        }
        
        log.info("=== FIN : Libération des véhicules en fin de location ===");
    }
    
    /**
     * Méthode pour tester manuellement (s'exécute toutes les 30 secondes)
     * À commenter ou supprimer en production
     */
    // @Scheduled(fixedRate = 30000)
    // public void testLibererVehiculesFinLocation() {
    //     log.info("TEST : Exécution du test de libération des véhicules");
    //     libererVehiculesFinLocation();
    // }
}
