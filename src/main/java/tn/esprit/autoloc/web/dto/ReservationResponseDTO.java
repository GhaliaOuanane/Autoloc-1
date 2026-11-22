package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {
    
    private Long idReservation;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;
    private BigDecimal montantTotal;
    
    // Informations du client
    private Long clientId;
    private String clientNom;
    private String clientPrenom;
    private String clientEmail;
    
    // Informations du véhicule
    private Long vehiculeId;
    private String vehiculeMarque;
    private String vehiculeModele;
    private String vehiculeImmatriculation;
    
    // Informations du contrat (si existant)
    private Long contratId;
    private LocalDate contratDateSignature;
    private Boolean contratValide;
}
