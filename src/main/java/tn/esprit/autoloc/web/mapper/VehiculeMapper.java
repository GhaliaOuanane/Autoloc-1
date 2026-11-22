package tn.esprit.autoloc.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Component
@RequiredArgsConstructor
public class VehiculeMapper {
    
    private final IAgenceRepository agenceRepository;
    
    public VehiculeDTO toDTO(Vehicule vehicule) {
        if (vehicule == null) {
            return null;
        }
        
        VehiculeDTO dto = new VehiculeDTO();
        dto.setIdVehicule(vehicule.getIdVehicule());
        dto.setImmatriculation(vehicule.getImmatriculation());
        dto.setMarque(vehicule.getMarque());
        dto.setModele(vehicule.getModele());
        dto.setAnneeFabrication(vehicule.getAnneeFabrication());
        dto.setKilometrage(vehicule.getKilometrage());
        dto.setPrixParJour(vehicule.getPrixParJour());
        dto.setCategorie(vehicule.getCategorie());
        dto.setStatut(vehicule.getStatut());
        
        if (vehicule.getAgence() != null) {
            dto.setAgenceId(vehicule.getAgence().getIdAgence());
            dto.setAgenceNom(vehicule.getAgence().getNom());
        }
        
        return dto;
    }
    
    public Vehicule toEntity(VehiculeDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(dto.getIdVehicule());
        vehicule.setImmatriculation(dto.getImmatriculation());
        vehicule.setMarque(dto.getMarque());
        vehicule.setModele(dto.getModele());
        vehicule.setAnneeFabrication(dto.getAnneeFabrication());
        vehicule.setKilometrage(dto.getKilometrage());
        vehicule.setPrixParJour(dto.getPrixParJour());
        vehicule.setCategorie(dto.getCategorie());
        vehicule.setStatut(dto.getStatut());
        
        // Charger l'agence si l'ID est fourni
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new IllegalArgumentException("Agence introuvable avec l'ID: " + dto.getAgenceId()));
            vehicule.setAgence(agence);
        }
        
        return vehicule;
    }
    
    public void updateEntityFromDTO(VehiculeDTO dto, Vehicule vehicule) {
        vehicule.setImmatriculation(dto.getImmatriculation());
        vehicule.setMarque(dto.getMarque());
        vehicule.setModele(dto.getModele());
        vehicule.setAnneeFabrication(dto.getAnneeFabrication());
        vehicule.setKilometrage(dto.getKilometrage());
        vehicule.setPrixParJour(dto.getPrixParJour());
        vehicule.setCategorie(dto.getCategorie());
        vehicule.setStatut(dto.getStatut());
        
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new IllegalArgumentException("Agence introuvable avec l'ID: " + dto.getAgenceId()));
            vehicule.setAgence(agence);
        }
    }
}
