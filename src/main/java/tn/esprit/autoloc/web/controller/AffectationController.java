package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IAffectationService;
import tn.esprit.autoloc.web.dto.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Affectations", description = "API de gestion des affectations et relations entre entités")
public class AffectationController {

    private final IAffectationService affectationService;

    @PostMapping("/reservation/{idReservation}/client")
    @Operation(
            summary = "Affecter une réservation à un client",
            description = "Associe une réservation existante à un client identifié par son nom et prénom"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Réservation affectée avec succès au client"),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur interne")
    })
    public ResponseEntity<ReservationResponseDTO> affecterReservationAClient(
            @Parameter(description = "ID de la réservation", required = true)
            @PathVariable Long idReservation,
            @Parameter(description = "Nom du client", required = true)
            @RequestParam String nom,
            @Parameter(description = "Prénom du client", required = true)
            @RequestParam String prenom
    ) {
        log.info("REST - Affectation de la réservation {} au client {} {}", idReservation, nom, prenom);
        ReservationResponseDTO result = affectationService.affecterReservationAClient(idReservation, nom, prenom);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/vehicule/{idVehicule}/equipement/{idEquipement}")
    @Operation(
            summary = "Affecter un équipement à un véhicule",
            description = "Associe un équipement à un véhicule pour enrichir ses fonctionnalités"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Équipement affecté avec succès au véhicule"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur interne")
    })
    public ResponseEntity<VehiculeDTO> affecterVehiculeAEquipement(
            @Parameter(description = "ID du véhicule", required = true)
            @PathVariable Long idVehicule,
            @Parameter(description = "ID de l'équipement", required = true)
            @PathVariable Long idEquipement
    ) {
        log.info("REST - Affectation de l'équipement {} au véhicule {}", idEquipement, idVehicule);
        VehiculeDTO result = affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/vehicule/maintenance")
    @Operation(
            summary = "Affecter une maintenance à un véhicule",
            description = "Crée une maintenance et l'affecte à un véhicule identifié par son immatriculation. Le statut du véhicule passe en MAINTENANCE"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Maintenance affectée avec succès au véhicule"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur interne")
    })
    public ResponseEntity<VehiculeDTO> affecterMaintenanceAVehicule(
            @Parameter(description = "Description de la maintenance", required = true)
            @RequestParam String description,
            @Parameter(description = "Immatriculation du véhicule", required = true)
            @RequestParam String immatriculation
    ) {
        log.info("REST - Affectation d'une maintenance au véhicule {}", immatriculation);
        VehiculeDTO result = affectationService.affecterMaintenanceAVehicule(description, immatriculation);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/contrat/reservation")
    @Operation(
            summary = "Affecter un contrat à une réservation",
            description = "Crée un contrat et l'affecte à une réservation existante identifiée par ses dates de début et fin"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contrat créé et affecté avec succès à la réservation"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable pour la période spécifiée"),
            @ApiResponse(responseCode = "400", description = "Un contrat existe déjà pour cette réservation"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur interne")
    })
    public ResponseEntity<ContratDTO> affecterContratAReservation(
            @Parameter(description = "Date de signature du contrat (format: yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @Parameter(description = "Date de début de la réservation (format: yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la réservation (format: yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin
    ) {
        log.info("REST - Affectation d'un contrat à la réservation du {} au {}", dateDebut, dateFin);
        ContratDTO result = affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/reservation-contrat")
    @Operation(
            summary = "Créer une réservation et son contrat associé",
            description = "Crée simultanément une réservation et son contrat associé en une seule transaction. Le véhicule passe en statut LOUE"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou véhicule non disponible"),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur interne")
    })
    public ResponseEntity<ReservationResponseDTO> creerReservationEtContratAssocie(
            @Parameter(description = "Données de la réservation et du contrat", required = true)
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO
    ) {
        log.info("REST - Création d'une réservation avec contrat associé pour le client {}", requestDTO.getClientId());
        ReservationResponseDTO result = affectationService.creerReservationEtContratAssocie(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
}
