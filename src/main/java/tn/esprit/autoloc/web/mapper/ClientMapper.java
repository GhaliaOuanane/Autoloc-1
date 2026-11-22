package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDTO;

@Component
public class ClientMapper {
    
    public ClientDTO toDTO(Client client) {
        if (client == null) {
            return null;
        }
        
        ClientDTO dto = new ClientDTO();
        dto.setIdClient(client.getIdClient());
        dto.setNom(client.getNom());
        dto.setPrenom(client.getPrenom());
        dto.setEmail(client.getEmail());
        dto.setTelephone(client.getTelephone());
        dto.setAdresse(client.getAdresse());
        dto.setDateNaissance(client.getDateNaissance());
        dto.setNumPermis(client.getNumPermis());
        dto.setDateObtentionPermis(client.getDateObtentionPermis());
        
        return dto;
    }
    
    public Client toEntity(ClientDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Client client = new Client();
        client.setIdClient(dto.getIdClient());
        client.setNom(dto.getNom());
        client.setPrenom(dto.getPrenom());
        client.setEmail(dto.getEmail());
        client.setTelephone(dto.getTelephone());
        client.setAdresse(dto.getAdresse());
        client.setDateNaissance(dto.getDateNaissance());
        client.setNumPermis(dto.getNumPermis());
        client.setDateObtentionPermis(dto.getDateObtentionPermis());
        
        return client;
    }
    
    public void updateEntityFromDTO(ClientDTO dto, Client client) {
        client.setNom(dto.getNom());
        client.setPrenom(dto.getPrenom());
        client.setEmail(dto.getEmail());
        client.setTelephone(dto.getTelephone());
        client.setAdresse(dto.getAdresse());
        client.setDateNaissance(dto.getDateNaissance());
        client.setNumPermis(dto.getNumPermis());
        client.setDateObtentionPermis(dto.getDateObtentionPermis());
    }
}
