package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipementDTO {
    
    private Long idEquipement;
    
    @NotBlank(message = "Le libellé est obligatoire")
    @Size(min = 3, max = 100, message = "Le libellé doit contenir entre 3 et 100 caractères")
    private String libelle;
    
    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;
    
    @NotNull(message = "Le prix par jour est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix par jour doit être supérieur à 0")
    private BigDecimal prixParJour;
    
    @NotNull(message = "La quantité disponible est obligatoire")
    @Min(value = 0, message = "La quantité disponible ne peut pas être négative")
    private Integer quantiteDisponible;
}
