package tn.esprit.autoloc.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;

@Component
@RequiredArgsConstructor
public class MaintenanceMapper {
    
    private final IVehiculeRepository vehiculeRepository;
    
    public MaintenanceDTO toDTO(Maintenance maintenance) {
        if (maintenance == null) {
            return null;
        }
        
        MaintenanceDTO dto = new MaintenanceDTO();
        dto.setIdMaintenance(maintenance.getIdMaintenance());
        dto.setDateDebut(maintenance.getDateDebut());
        dto.setDateFin(maintenance.getDateFin());
        dto.setDescription(maintenance.getDescription());
        dto.setCout(maintenance.getCout());
        
        if (maintenance.getVehicule() != null) {
            dto.setVehiculeId(maintenance.getVehicule().getIdVehicule());
            dto.setVehiculeImmatriculation(maintenance.getVehicule().getImmatriculation());
        }
        
        return dto;
    }
    
    public Maintenance toEntity(MaintenanceDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Maintenance maintenance = new Maintenance();
        maintenance.setIdMaintenance(dto.getIdMaintenance());
        maintenance.setDateDebut(dto.getDateDebut());
        maintenance.setDateFin(dto.getDateFin());
        maintenance.setDescription(dto.getDescription());
        maintenance.setCout(dto.getCout());
        
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new IllegalArgumentException("Véhicule introuvable avec l'ID: " + dto.getVehiculeId()));
            maintenance.setVehicule(vehicule);
        }
        
        return maintenance;
    }
}
