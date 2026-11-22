package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDTO;

@Component
public class EquipementMapper {
    
    public EquipementDTO toDTO(Equipement equipement) {
        if (equipement == null) {
            return null;
        }
        
        EquipementDTO dto = new EquipementDTO();
        dto.setIdEquipement(equipement.getIdEquipement());
        dto.setLibelle(equipement.getLibelle());
        dto.setDescription(equipement.getDescription());
        dto.setPrixParJour(equipement.getPrixParJour());
        dto.setQuantiteDisponible(equipement.getQuantiteDisponible());
        
        return dto;
    }
    
    public Equipement toEntity(EquipementDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(dto.getIdEquipement());
        equipement.setLibelle(dto.getLibelle());
        equipement.setDescription(dto.getDescription());
        equipement.setPrixParJour(dto.getPrixParJour());
        equipement.setQuantiteDisponible(dto.getQuantiteDisponible());
        
        return equipement;
    }
}
