package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDTO {
    
    private Long idVehicule;
    
    @NotBlank(message = "L'immatriculation est obligatoire")
    @Size(min = 7, max = 15, message = "L'immatriculation doit contenir entre 7 et 15 caractères")
    private String immatriculation;
    
    @NotBlank(message = "La marque est obligatoire")
    @Size(min = 2, max = 50, message = "La marque doit contenir entre 2 et 50 caractères")
    private String marque;
    
    @NotBlank(message = "Le modèle est obligatoire")
    @Size(max = 50, message = "Le modèle ne peut pas dépasser 50 caractères")
    private String modele;
    
    @NotNull(message = "L'année de fabrication est obligatoire")
    @Min(value = 1990, message = "L'année de fabrication doit être supérieure ou égale à 1990")
    @Max(value = 2030, message = "L'année de fabrication doit être inférieure ou égale à 2030")
    private Integer anneeFabrication;
    
    @NotNull(message = "Le kilométrage est obligatoire")
    @Min(value = 0, message = "Le kilométrage ne peut pas être négatif")
    private Integer kilometrage;
    
    @NotNull(message = "Le prix par jour est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix par jour doit être supérieur à 0")
    @Digits(integer = 8, fraction = 2, message = "Le prix par jour doit avoir au maximum 8 chiffres entiers et 2 décimales")
    private BigDecimal prixParJour;
    
    @NotNull(message = "La catégorie est obligatoire")
    private CategorieVehicule categorie;
    
    @NotNull(message = "Le statut est obligatoire")
    private StatutVehicule statut;
    
    // Référence à l'agence (ID seulement pour éviter la récursion)
    private Long agenceId;
    private String agenceNom;
}
