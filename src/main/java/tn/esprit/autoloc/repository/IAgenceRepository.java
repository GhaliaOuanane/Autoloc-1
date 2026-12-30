package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    
    // ========== REQUÊTES KEYWORD ==========
    
    /**
     * Liste des agences qui ont un contrat dont le montant total est supérieur à un montant donné
     */
    @Query("SELECT DISTINCT v.agence FROM Vehicule v " +
           "JOIN v.reservations r " +
           "JOIN r.contrat c " +
           "WHERE c.montantTotal > :montant")
    List<Agence> findAgencesAvecContratSuperieurA(@Param("montant") BigDecimal montant);
}
