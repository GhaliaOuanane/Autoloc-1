package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.service.IRequeteService;
import tn.esprit.autoloc.web.dto.ChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.ClientStatistiqueDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/requetes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Requêtes Métier", description = "API des requêtes métier personnalisées (Keyword & JPQL)")
public class RequeteController {

    private final IRequeteService requeteService;

    // ========== REQUÊTES KEYWORD ==========

    @GetMapping("/contrats/client")
    @Operation(
            summary = "[KEYWORD] Contrats d'un client",
            description = "Récupère la liste des contrats d'un client en utilisant son nom et prénom"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    public ResponseEntity<List<Contrat>> getContratsParClient(
            @Parameter(description = "Nom du client", required = true)
            @RequestParam String nom,
            @Parameter(description = "Prénom du client", required = true)
            @RequestParam String prenom
    ) {
        log.info("REST - Recherche des contrats pour {} {}", nom, prenom);
        List<Contrat> contrats = requeteService.getContratsParClient(nom, prenom);
        return ResponseEntity.ok(contrats);
    }

    @GetMapping("/reservations/client-vehicule")
    @Operation(
            summary = "[KEYWORD] Réservations d'un client pour un véhicule",
            description = "Liste des réservations d'un client pour un véhicule donné dont la date de fin est entre deux dates, " +
                    "ordonnée par date de fin décroissante"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des réservations récupérée"),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable")
    })
    public ResponseEntity<List<Reservation>> getReservationsClientVehicule(
            @Parameter(description = "ID du client", required = true)
            @RequestParam Long clientId,
            @Parameter(description = "ID du véhicule", required = true)
            @RequestParam Long vehiculeId,
            @Parameter(description = "Date de fin début (format: yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFinDebut,
            @Parameter(description = "Date de fin fin (format: yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFinFin
    ) {
        log.info("REST - Recherche réservations client {} véhicule {} période {} - {}", 
                clientId, vehiculeId, dateFinDebut, dateFinFin);
        List<Reservation> reservations = requeteService.getReservationsClientVehiculeParPeriode(
                clientId, vehiculeId, dateFinDebut, dateFinFin);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/agences/contrat-superieur")
    @Operation(
            summary = "[KEYWORD] Agences avec contrat > montant",
            description = "Liste des agences qui ont au moins un contrat dont le montant total est supérieur au montant spécifié"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des agences récupérée")
    })
    public ResponseEntity<List<Agence>> getAgencesAvecContratSuperieur(
            @Parameter(description = "Montant minimum", required = true, example = "500.00")
            @RequestParam BigDecimal montant
    ) {
        log.info("REST - Recherche agences avec contrat > {}", montant);
        List<Agence> agences = requeteService.getAgencesAvecContratSuperieurA(montant);
        return ResponseEntity.ok(agences);
    }

    // ========== REQUÊTES JPQL ==========

    @GetMapping("/vehicules/disponibles")
    @Operation(
            summary = "[JPQL] Véhicules disponibles",
            description = "Véhicules disponibles pour une ville, catégorie et période données, " +
                    "en excluant ceux ayant une réservation chevauchante"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles")
    })
    public ResponseEntity<List<Vehicule>> getVehiculesDisponibles(
            @Parameter(description = "Ville de l'agence", required = true, example = "Tunis")
            @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule", required = true, example = "ECONOMIQUE")
            @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Date de début (format: yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin (format: yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin
    ) {
        log.info("REST - Recherche véhicules disponibles {} {} du {} au {}", 
                ville, categorie, dateDebut, dateFin);
        List<Vehicule> vehicules = requeteService.getVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
        return ResponseEntity.ok(vehicules);
    }

    @GetMapping("/chiffre-affaires")
    @Operation(
            summary = "[JPQL] Chiffre d'affaires par agence",
            description = "Calcule le chiffre d'affaires (somme des montants de contrats) par agence"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chiffre d'affaires calculé pour chaque agence")
    })
    public ResponseEntity<List<ChiffreAffairesDTO>> getChiffreAffairesParAgence() {
        log.info("REST - Calcul du chiffre d'affaires par agence");
        List<ChiffreAffairesDTO> chiffreAffaires = requeteService.getChiffreAffairesParAgence();
        return ResponseEntity.ok(chiffreAffaires);
    }

    @GetMapping("/contrats/echeance")
    @Operation(
            summary = "[JPQL] Contrats arrivant à échéance",
            description = "Récupère les contrats arrivant à échéance sous N heures"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des contrats à échéance")
    })
    public ResponseEntity<List<Contrat>> getContratsEcheance(
            @Parameter(description = "Nombre d'heures", required = true, example = "48")
            @RequestParam int heures
    ) {
        log.info("REST - Recherche contrats à échéance sous {} heures", heures);
        List<Contrat> contrats = requeteService.getContratsEcheanceSousNHeures(heures);
        return ResponseEntity.ok(contrats);
    }

    @GetMapping("/clients/top5")
    @Operation(
            summary = "[JPQL] Top 5 des clients",
            description = "Retourne le top 5 des clients par nombre de réservations (du plus au moins)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Top 5 des clients récupéré")
    })
    public ResponseEntity<List<ClientStatistiqueDTO>> getTop5ClientsParReservations() {
        log.info("REST - Recherche du top 5 des clients");
        List<ClientStatistiqueDTO> top5 = requeteService.getTop5ClientsParReservations();
        return ResponseEntity.ok(top5);
    }
}
