package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDateTime;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    
    // ========== REQUÊTES KEYWORD ==========
    
    /**
     * Récupérer la liste des contrats d'un client par nom et prénom
     */
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);
    
    // ========== REQUÊTES JPQL ==========
    
    /**
     * Récupérer les contrats arrivant à échéance sous N heures
     * @param dateTime Date et heure limite
     * @return Liste des contrats arrivant à échéance
     */
    @Query("SELECT c FROM Contrat c WHERE c.reservation.dateFin <= :dateTime AND c.valide = true")
    List<Contrat> findContratsEcheanceSousNHeures(@Param("dateTime") LocalDateTime dateTime);
    
    /**
     * Calculer le chiffre d'affaires par agence
     * @return Liste de tableaux [idAgence, nomAgence, chiffreAffaires]
     */
    @Query("SELECT v.agence.idAgence, v.agence.nom, SUM(c.montantTotal) " +
           "FROM Contrat c " +
           "JOIN c.reservation r " +
           "JOIN r.vehicule v " +
           "WHERE c.valide = true " +
           "GROUP BY v.agence.idAgence, v.agence.nom")
    List<Object[]> calculerChiffreAffairesParAgence();
}
