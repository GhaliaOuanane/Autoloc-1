package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.ClientStatistiqueDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RequeteServiceImpl implements IRequeteService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;

    @Override
    public List<Contrat> getContratsParClient(String nom, String prenom) {
        log.info("Recherche des contrats pour le client {} {}", nom, prenom);
        List<Contrat> contrats = contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom);
        log.info("Trouvé {} contrat(s) pour le client {} {}", contrats.size(), nom, prenom);
        return contrats;
    }

    @Override
    public List<Reservation> getReservationsClientVehiculeParPeriode(
            Long clientId, 
            Long vehiculeId, 
            LocalDate dateFinDebut, 
            LocalDate dateFinFin) {
        
        log.info("Recherche des réservations pour client {} et véhicule {} entre {} et {}", 
                clientId, vehiculeId, dateFinDebut, dateFinFin);
        
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable avec l'ID: " + clientId));
        
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new IllegalArgumentException("Véhicule introuvable avec l'ID: " + vehiculeId));
        
        List<Reservation> reservations = reservationRepository
                .findByClientAndVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        client, vehicule, dateFinDebut, dateFinFin);
        
        log.info("Trouvé {} réservation(s)", reservations.size());
        return reservations;
    }

    @Override
    public List<Agence> getAgencesAvecContratSuperieurA(BigDecimal montant) {
        log.info("Recherche des agences avec contrat supérieur à {}", montant);
        List<Agence> agences = agenceRepository.findAgencesAvecContratSuperieurA(montant);
        log.info("Trouvé {} agence(s)", agences.size());
        return agences;
    }

    @Override
    public List<Vehicule> getVehiculesDisponibles(
            String ville, 
            CategorieVehicule categorie, 
            LocalDate dateDebut, 
            LocalDate dateFin) {
        
        log.info("Recherche des véhicules disponibles à {} catégorie {} du {} au {}", 
                ville, categorie, dateDebut, dateFin);
        
        List<Vehicule> vehicules = vehiculeRepository
                .findVehiculesDisponiblesParVilleCategorieEtPeriode(ville, categorie, dateDebut, dateFin);
        
        log.info("Trouvé {} véhicule(s) disponible(s)", vehicules.size());
        return vehicules;
    }

    @Override
    public List<ChiffreAffairesDTO> getChiffreAffairesParAgence() {
        log.info("Calcul du chiffre d'affaires par agence");
        
        List<Object[]> resultats = contratRepository.calculerChiffreAffairesParAgence();
        
        List<ChiffreAffairesDTO> chiffreAffaires = resultats.stream()
                .map(row -> new ChiffreAffairesDTO(
                        (Long) row[0],           // idAgence
                        (String) row[1],         // nomAgence
                        (BigDecimal) row[2]      // chiffreAffaires
                ))
                .collect(Collectors.toList());
        
        log.info("Calculé le chiffre d'affaires pour {} agence(s)", chiffreAffaires.size());
        return chiffreAffaires;
    }

    @Override
    public List<Contrat> getContratsEcheanceSousNHeures(int nombreHeures) {
        log.info("Recherche des contrats arrivant à échéance sous {} heures", nombreHeures);
        
        LocalDateTime dateTimeLimite = LocalDateTime.now().plusHours(nombreHeures);
        List<Contrat> contrats = contratRepository.findContratsEcheanceSousNHeures(dateTimeLimite);
        
        log.info("Trouvé {} contrat(s) arrivant à échéance", contrats.size());
        return contrats;
    }

    @Override
    public List<ClientStatistiqueDTO> getTop5ClientsParReservations() {
        log.info("Recherche du top 5 des clients par nombre de réservations");
        
        List<Object[]> resultats = reservationRepository.findTop5ClientsByNombreReservations();
        
        List<ClientStatistiqueDTO> top5 = resultats.stream()
                .limit(5)
                .map(row -> {
                    Client client = (Client) row[0];
                    Long nombreReservations = (Long) row[1];
                    return new ClientStatistiqueDTO(
                            client.getIdClient(),
                            client.getNom(),
                            client.getPrenom(),
                            client.getEmail(),
                            nombreReservations
                    );
                })
                .collect(Collectors.toList());
        
        log.info("Top 5 calculé avec {} client(s)", top5.size());
        return top5;
    }
}
