package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié pour gérer les contrats
 * Identifie les contrats arrivant à échéance sous 48 heures
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Tâche planifiée qui s'exécute tous les jours de la semaine à 7h du matin
     * Identifie les contrats arrivant à échéance sous 48 heures
     * 
     * Expression Cron : "0 0 7 * * MON-FRI"
     * - 0 : seconde (0)
     * - 0 : minute (0)
     * - 7 : heure (7h du matin)
     * - * : jour du mois (tous)
     * - * : mois (tous)
     * - MON-FRI : jours de la semaine (Lundi à Vendredi)
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsAEcheance() {
        log.info("=== DÉBUT : Identification des contrats arrivant à échéance ===");
        
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dans48Heures = aujourdhui.plusDays(2);
        
        // Récupérer tous les contrats valides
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
                    
                    log.warn("⚠️ CONTRAT À ÉCHÉANCE - ID: {}, Date de fin: {}, Client: {} {}, Véhicule: {} {}",
                            contrat.getIdContrat(),
                            dateFin,
                            reservation.getClient() != null ? reservation.getClient().getNom() : "N/A",
                            reservation.getClient() != null ? reservation.getClient().getPrenom() : "N/A",
                            reservation.getVehicule() != null ? reservation.getVehicule().getMarque() : "N/A",
                            reservation.getVehicule() != null ? reservation.getVehicule().getModele() : "N/A"
                    );
                }
            }
        }
        
        if (nombreContratsEcheance == 0) {
            log.info("✅ Aucun contrat n'arrive à échéance dans les 48 heures");
        } else {
            log.info("✅ {} contrat(s) identifié(s) arrivant à échéance dans les 48 heures", nombreContratsEcheance);
        }
        
        log.info("=== FIN : Identification des contrats arrivant à échéance ===");
    }
    
    /**
     * Méthode pour tester manuellement (s'exécute toutes les 60 secondes)
     * À commenter ou supprimer en production
     */
    // @Scheduled(fixedRate = 60000)
    // public void testIdentifierContratsAEcheance() {
    //     log.info("TEST : Exécution du test d'identification des contrats");
    //     identifierContratsAEcheance();
    // }
}
