package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDTO;

@Component
public class AgenceMapper {
    
    public AgenceDTO toDTO(Agence agence) {
        if (agence == null) {
            return null;
        }
        
        AgenceDTO dto = new AgenceDTO();
        dto.setIdAgence(agence.getIdAgence());
        dto.setNom(agence.getNom());
        dto.setAdresse(agence.getAdresse());
        dto.setTelephone(agence.getTelephone());
        dto.setEmail(agence.getEmail());
        
        // Informations additionnelles
        if (agence.getVehicules() != null) {
            dto.setNombreVehicules(agence.getVehicules().size());
        }
        if (agence.getEmployes() != null) {
            dto.setNombreEmployes(agence.getEmployes().size());
        }
        
        return dto;
    }
    
    public Agence toEntity(AgenceDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Agence agence = new Agence();
        agence.setIdAgence(dto.getIdAgence());
        agence.setNom(dto.getNom());
        agence.setAdresse(dto.getAdresse());
        agence.setTelephone(dto.getTelephone());
        agence.setEmail(dto.getEmail());
        
        return agence;
    }
    
    public void updateEntityFromDTO(AgenceDTO dto, Agence agence) {
        agence.setNom(dto.getNom());
        agence.setAdresse(dto.getAdresse());
        agence.setTelephone(dto.getTelephone());
        agence.setEmail(dto.getEmail());
    }
}
