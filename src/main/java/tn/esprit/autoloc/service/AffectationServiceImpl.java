package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.*;
import tn.esprit.autoloc.web.mapper.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AffectationServiceImpl implements IAffectationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;
    
    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        log.info("Affectation de la réservation {} au client {} {}", idReservation, nom, prenom);
        
        // Récupérer la réservation
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new IllegalArgumentException("Réservation introuvable avec l'ID: " + idReservation));
        
        // Rechercher le client par nom et prénom
        Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("Client introuvable avec le nom '%s' et le prénom '%s'", nom, prenom)));
        
        // Affecter le client à la réservation
        reservation.setClient(client);
        Reservation reservationSauvegardee = reservationRepository.save(reservation);
        
        log.info("Réservation {} affectée au client {} {} (ID: {})", 
                idReservation, nom, prenom, client.getIdClient());
        
        return convertToReservationResponseDTO(reservationSauvegardee);
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        log.info("Affectation de l'équipement {} au véhicule {}", idEquipement, idVehicule);
        
        // Récupérer le véhicule
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new IllegalArgumentException("Véhicule introuvable avec l'ID: " + idVehicule));
        
        // Récupérer l'équipement
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new IllegalArgumentException("Équipement introuvable avec l'ID: " + idEquipement));
        
        // Initialiser la liste des équipements si nécessaire
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        
        // Vérifier si l'équipement n'est pas déjà affecté
        if (vehicule.getEquipements().contains(equipement)) {
            log.warn("L'équipement '{}' est déjà affecté au véhicule {}", equipement.getLibelle(), idVehicule);
        } else {
            // Ajouter l'équipement au véhicule
            vehicule.getEquipements().add(equipement);
        }
        
        Vehicule vehiculeSauvegarde = vehiculeRepository.save(vehicule);
        
        log.info("Équipement '{}' affecté au véhicule {} ({})", 
                equipement.getLibelle(), vehicule.getMarque(), vehicule.getImmatriculation());
        
        return vehiculeMapper.toDTO(vehiculeSauvegarde);
    }

    @Override
    public VehiculeDTO affecterMaintenanceAVehicule(String description, String immatriculation) {
        log.info("Affectation d'une maintenance au véhicule {}", immatriculation);
        
        // Récupérer le véhicule par immatriculation
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Véhicule introuvable avec l'immatriculation: " + immatriculation));
        
        // Créer la maintenance
        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setDateFin(LocalDate.now().plusDays(7)); // Durée par défaut de 7 jours
        maintenance.setVehicule(vehicule);
        
        // Changer le statut du véhicule en maintenance
        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        
        // Sauvegarder
        maintenanceRepository.save(maintenance);
        Vehicule vehiculeSauvegarde = vehiculeRepository.save(vehicule);
        
        log.info("Maintenance créée et affectée au véhicule {} - Statut: MAINTENANCE", immatriculation);
        
        return vehiculeMapper.toDTO(vehiculeSauvegarde);
    }

    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        log.info("Affectation d'un contrat à la réservation du {} au {}", dateDebut, dateFin);
        
        // Rechercher la réservation correspondante
        Reservation reservation = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin)
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("Réservation introuvable pour la période du %s au %s", dateDebut, dateFin)));
        
        // Vérifier qu'il n'y a pas déjà un contrat
        if (reservation.getContrat() != null) {
            throw new IllegalArgumentException(
                    "Un contrat existe déjà pour cette réservation (ID: " + reservation.getContrat().getIdContrat() + ")");
        }
        
        // Calculer le montant total basé sur le tarif journalier du véhicule
        long nombreJours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        BigDecimal montantTotal = reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(nombreJours));
        
        // Créer le contrat
        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(reservation);
        contrat.setPaiements(new ArrayList<>());
        
        // Sauvegarder le contrat
        Contrat contratSauvegarde = contratRepository.save(contrat);
        
        // Mettre à jour le statut de la réservation
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservationRepository.save(reservation);
        
        log.info("Contrat {} créé et affecté à la réservation {} avec un montant total de {}", 
                contratSauvegarde.getIdContrat(), reservation.getIdReservation(), montantTotal);
        
        return contratMapper.toDTO(contratSauvegarde);
    }

    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        log.info("Création d'une réservation avec contrat associé pour le client {}", requestDTO.getClientId());
        
        // Validation des dates
        if (requestDTO.getDateFin().isBefore(requestDTO.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
        
        // Récupérer le client
        Client client = clientRepository.findById(requestDTO.getClientId())
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable avec l'ID: " + requestDTO.getClientId()));
        
        // Récupérer le véhicule
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getVehiculeId())
                .orElseThrow(() -> new IllegalArgumentException("Véhicule introuvable avec l'ID: " + requestDTO.getVehiculeId()));
        
        // Vérifier la disponibilité du véhicule
        if (vehicule.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new IllegalArgumentException(
                    "Le véhicule " + vehicule.getImmatriculation() + " n'est pas disponible (Statut: " + vehicule.getStatut() + ")");
        }
        
        // Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        
        // Sauvegarder la réservation
        Reservation reservationSauvegardee = reservationRepository.save(reservation);
        
        // Créer le contrat associé
        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignature());
        contrat.setMontantTotal(requestDTO.getMontantTotal());
        contrat.setValide(requestDTO.getValide());
        contrat.setReservation(reservationSauvegardee);
        contrat.setPaiements(new ArrayList<>());
        
        // Sauvegarder le contrat
        Contrat contratSauvegarde = contratRepository.save(contrat);
        
        // Mettre à jour le statut du véhicule
        vehicule.setStatut(StatutVehicule.LOUE);
        vehiculeRepository.save(vehicule);
        
        log.info("Réservation {} et contrat {} créés avec succès pour le client {} {} - Véhicule: {}", 
                reservationSauvegardee.getIdReservation(), 
                contratSauvegarde.getIdContrat(),
                client.getNom(), 
                client.getPrenom(),
                vehicule.getImmatriculation());
        
        // Recharger la réservation avec le contrat
        reservationSauvegardee = reservationRepository.findById(reservationSauvegardee.getIdReservation())
                .orElseThrow();
        
        return convertToReservationResponseDTO(reservationSauvegardee);
    }
    
    /**
     * Méthode utilitaire pour convertir une Reservation en ReservationResponseDTO
     */
    private ReservationResponseDTO convertToReservationResponseDTO(Reservation reservation) {
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setIdReservation(reservation.getIdReservation());
        dto.setDateDebut(reservation.getDateDebut());
        dto.setDateFin(reservation.getDateFin());
        dto.setStatut(reservation.getStatut());
        
        // Calculer le montant total basé sur le tarif journalier
        if (reservation.getVehicule() != null) {
            long nombreJours = ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin());
            BigDecimal montantTotal = reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(nombreJours));
            dto.setMontantTotal(montantTotal);
        }
        
        // Informations du client
        if (reservation.getClient() != null) {
            Client client = reservation.getClient();
            dto.setClientId(client.getIdClient());
            dto.setClientNom(client.getNom());
            dto.setClientPrenom(client.getPrenom());
            dto.setClientEmail(client.getEmail());
        }
        
        // Informations du véhicule
        if (reservation.getVehicule() != null) {
            Vehicule vehicule = reservation.getVehicule();
            dto.setVehiculeId(vehicule.getIdVehicule());
            dto.setVehiculeMarque(vehicule.getMarque());
            dto.setVehiculeModele(vehicule.getModele());
            dto.setVehiculeImmatriculation(vehicule.getImmatriculation());
        }
        
        // Informations du contrat
        if (reservation.getContrat() != null) {
            Contrat contrat = reservation.getContrat();
            dto.setContratId(contrat.getIdContrat());
            dto.setContratDateSignature(contrat.getDateSignature());
            dto.setContratValide(contrat.getValide());
        }
        
        return dto;
    }
}
