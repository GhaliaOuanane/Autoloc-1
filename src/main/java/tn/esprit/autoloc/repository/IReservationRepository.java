package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    
    Optional<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);
    
    // ========== REQUÊTES KEYWORD ==========
    
    /**
     * Liste des réservations d'un client donné pour un véhicule donné 
     * dont la date fin réservation entre deux dates, ordonné par date fin décroissant
     */
    List<Reservation> findByClientAndVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Client client, 
            Vehicule vehicule, 
            LocalDate dateFinDebut, 
            LocalDate dateFinFin
    );
    
    // ========== REQUÊTES JPQL ==========
    
    /**
     * Top 5 des clients par nombre de réservations
     * @return Liste de tableaux [Client, nombreReservations]
     */
    @Query("SELECT r.client, COUNT(r) as nbReservations " +
           "FROM Reservation r " +
           "GROUP BY r.client " +
           "ORDER BY nbReservations DESC")
    List<Object[]> findTop5ClientsByNombreReservations();
}
