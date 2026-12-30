package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChiffreAffairesDTO {
    private Long agenceId;
    private String agenceNom;
    private BigDecimal chiffreAffaires;
}
