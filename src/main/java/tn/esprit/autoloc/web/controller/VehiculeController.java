package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Véhicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @PostMapping
    @Operation(summary = "Créer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<VehiculeDTO> creerVehicule(@Valid @RequestBody VehiculeDTO vehiculeDTO) {
        log.info("POST /api/vehicules - Création d'un véhicule");
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        Vehicule vehiculeCree = vehiculeService.creerVehicule(vehicule);
        return new ResponseEntity<>(vehiculeMapper.toDTO(vehiculeCree), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    public ResponseEntity<VehiculeDTO> obtenirVehicule(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        log.info("GET /api/vehicules/{}", id);
        return vehiculeService.obtenirVehiculeParId(id)
                .map(vehicule -> new ResponseEntity<>(vehiculeMapper.toDTO(vehicule), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping
    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules retournée avec succès")
    public ResponseEntity<List<VehiculeDTO>> obtenirTousLesVehicules() {
        log.info("GET /api/vehicules");
        List<VehiculeDTO> vehicules = vehiculeService.obtenirTousLesVehicules().stream()
                .map(vehiculeMapper::toDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(vehicules, HttpStatus.OK);
    }

    @GetMapping("/immatriculation/{immatriculation}")
    public ResponseEntity<VehiculeDTO> obtenirVehiculeParImmatriculation(@PathVariable String immatriculation) {
        log.info("GET /api/vehicules/immatriculation/{}", immatriculation);
        return vehiculeService.obtenirVehiculeParImmatriculation(immatriculation)
                .map(vehicule -> new ResponseEntity<>(vehiculeMapper.toDTO(vehicule), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<VehiculeDTO>> obtenirVehiculesParStatut(@PathVariable StatutVehicule statut) {
        log.info("GET /api/vehicules/statut/{}", statut);
        List<VehiculeDTO> vehicules = vehiculeService.obtenirVehiculesParStatut(statut).stream()
                .map(vehiculeMapper::toDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(vehicules, HttpStatus.OK);
    }

    @GetMapping("/categorie/{categorie}")
    public ResponseEntity<List<VehiculeDTO>> obtenirVehiculesParCategorie(@PathVariable CategorieVehicule categorie) {
        log.info("GET /api/vehicules/categorie/{}", categorie);
        List<VehiculeDTO> vehicules = vehiculeService.obtenirVehiculesParCategorie(categorie).stream()
                .map(vehiculeMapper::toDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(vehicules, HttpStatus.OK);
    }

    @GetMapping("/marque/{marque}")
    public ResponseEntity<List<VehiculeDTO>> obtenirVehiculesParMarque(@PathVariable String marque) {
        log.info("GET /api/vehicules/marque/{}", marque);
        List<VehiculeDTO> vehicules = vehiculeService.obtenirVehiculesParMarque(marque).stream()
                .map(vehiculeMapper::toDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(vehicules, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<VehiculeDTO> modifierVehicule(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id, 
            @Valid @RequestBody VehiculeDTO vehiculeDTO) {
        log.info("PUT /api/vehicules/{}", id);
        vehiculeDTO.setIdVehicule(id);
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        Vehicule vehiculeModifie = vehiculeService.modifierVehicule(vehicule);
        return new ResponseEntity<>(vehiculeMapper.toDTO(vehiculeModifie), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    public ResponseEntity<Void> supprimerVehicule(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        log.info("DELETE /api/vehicules/{}", id);
        vehiculeService.supprimerVehicule(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> compterVehicules() {
        log.info("GET /api/vehicules/count");
        long count = vehiculeService.compterVehicules();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
