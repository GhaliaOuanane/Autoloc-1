package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContratDTO {
    
    private Long idContrat;
    
    @NotNull(message = "La date de signature est obligatoire")
    @PastOrPresent(message = "La date de signature ne peut pas être dans le futur")
    private LocalDate dateSignature;
    
    @NotNull(message = "Le montant total est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant total doit être supérieur à 0")
    private BigDecimal montantTotal;
    
    @NotNull(message = "Le statut de validité est obligatoire")
    private Boolean valide;
    
    // Référence à la réservation
    @NotNull(message = "La réservation est obligatoire")
    private Long reservationId;
    
    // Liste des paiements (composition)
    private List<PaiementDTO> paiements = new ArrayList<>();
}
