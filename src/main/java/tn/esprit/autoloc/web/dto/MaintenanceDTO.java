package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceDTO {
    
    private Long idMaintenance;
    
    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;
    
    private LocalDate dateFin;
    
    @NotBlank(message = "La description est obligatoire")
    @Size(min = 10, max = 500, message = "La description doit contenir entre 10 et 500 caractères")
    private String description;
    
    @NotNull(message = "Le coût est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le coût doit être supérieur à 0")
    private BigDecimal cout;
    
    // Référence au véhicule
    private Long vehiculeId;
    private String vehiculeImmatriculation;
}
