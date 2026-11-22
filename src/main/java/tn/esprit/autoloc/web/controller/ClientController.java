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
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.web.mapper.ClientMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Clients", description = "Gestion des clients")
public class ClientController {

    private final IClientService clientService;
    private final ClientMapper clientMapper;

    @PostMapping
    @Operation(summary = "Créer un client")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Client créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<ClientDTO> creerClient(@Valid @RequestBody ClientDTO clientDTO) {
        log.info("POST /api/clients - Création d'un client");
        Client client = clientMapper.toEntity(clientDTO);
        Client clientCree = clientService.creerClient(client);
        return new ResponseEntity<>(clientMapper.toDTO(clientCree), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un client")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client trouvé"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    public ResponseEntity<ClientDTO> obtenirClient(@Parameter(description = "Identifiant du client") @PathVariable Long id) {
        log.info("GET /api/clients/{}", id);
        return clientService.obtenirClientParId(id)
                .map(client -> new ResponseEntity<>(clientMapper.toDTO(client), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping
    @Operation(summary = "Lister tous les clients")
    @ApiResponse(responseCode = "200", description = "Liste des clients retournée avec succès")
    public ResponseEntity<List<ClientDTO>> obtenirTousLesClients() {
        log.info("GET /api/clients");
        List<ClientDTO> clients = clientService.obtenirTousLesClients().stream()
                .map(clientMapper::toDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(clients, HttpStatus.OK);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ClientDTO> obtenirClientParEmail(@PathVariable String email) {
        log.info("GET /api/clients/email/{}", email);
        return clientService.obtenirClientParEmail(email)
                .map(client -> new ResponseEntity<>(clientMapper.toDTO(client), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/permis/{numPermis}")
    public ResponseEntity<ClientDTO> obtenirClientParNumPermis(@PathVariable String numPermis) {
        log.info("GET /api/clients/permis/{}", numPermis);
        return clientService.obtenirClientParNumPermis(numPermis)
                .map(client -> new ResponseEntity<>(clientMapper.toDTO(client), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un client")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Client introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<ClientDTO> modifierClient(
            @Parameter(description = "Identifiant du client") @PathVariable Long id, 
            @Valid @RequestBody ClientDTO clientDTO) {
        log.info("PUT /api/clients/{}", id);
        clientDTO.setIdClient(id);
        Client client = clientMapper.toEntity(clientDTO);
        Client clientModifie = clientService.modifierClient(client);
        return new ResponseEntity<>(clientMapper.toDTO(clientModifie), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un client")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Client supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")
    })
    public ResponseEntity<Void> supprimerClient(@Parameter(description = "Identifiant du client") @PathVariable Long id) {
        log.info("DELETE /api/clients/{}", id);
        clientService.supprimerClient(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> compterClients() {
        log.info("GET /api/clients/count");
        long count = clientService.compterClients();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
