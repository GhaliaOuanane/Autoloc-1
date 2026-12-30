package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.web.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.ClientStatistiqueDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Interface du service gérant les requêtes métiers personnalisées
 */
public interface IRequeteService {
    
    // ========== REQUÊTES KEYWORD ==========
    
    /**
     * Récupérer la liste des contrats d'un client par nom et prénom
     */
    List<Contrat> getContratsParClient(String nom, String prenom);
    
    /**
     * Liste des réservations d'un client pour un véhicule donné
     * dont la date fin est entre deux dates, ordonné par date fin décroissant
     */
    List<Reservation> getReservationsClientVehiculeParPeriode(
            Long clientId, 
            Long vehiculeId, 
            LocalDate dateFinDebut, 
            LocalDate dateFinFin
    );
    
    /**
     * Liste des agences ayant un contrat supérieur à un montant donné
     */
    List<Agence> getAgencesAvecContratSuperieurA(BigDecimal montant);
    
    // ========== REQUÊTES JPQL ==========
    
    /**
     * Les véhicules disponibles pour une ville, catégorie et période données
     */
    List<Vehicule> getVehiculesDisponibles(
            String ville, 
            CategorieVehicule categorie, 
            LocalDate dateDebut, 
            LocalDate dateFin
    );
    
    /**
     * Le chiffre d'affaires par agence
     */
    List<ChiffreAffairesDTO> getChiffreAffairesParAgence();
    
    /**
     * Les contrats arrivant à échéance sous N heures
     */
    List<Contrat> getContratsEcheanceSousNHeures(int nombreHeures);
    
    /**
     * Top 5 des clients par nombre de réservations
     */
    List<ClientStatistiqueDTO> getTop5ClientsParReservations();
}
