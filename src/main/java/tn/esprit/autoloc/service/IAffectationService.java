package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.*;

import java.time.LocalDate;

/**
 * Service d'affectation gérant les relations entre entités
 */
public interface IAffectationService {
    
    /**
     * Affecter une réservation à un client par son nom et prénom
     */
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);
    
    /**
     * Affecter un véhicule à un équipement
     */
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
    
    /**
     * Affecter une maintenance à un véhicule par son immatriculation
     */
    VehiculeDTO affecterMaintenanceAVehicule(String description, String immatriculation);
    
    /**
     * Affecter un contrat à une réservation
     */
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
    
    /**
     * Créer une réservation et son contrat associé en une seule opération
     */
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
