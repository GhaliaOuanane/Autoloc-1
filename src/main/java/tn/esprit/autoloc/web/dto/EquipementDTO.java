package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipementDTO {
    
    private Long idEquipement;
    
    @NotBlank(message = "Le libellé est obligatoire")
    @Size(min = 3, max = 100, message = "Le libellé doit contenir entre 3 et 100 caractères")
    private String libelle;
}
