package tn.esprit.autoloc.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.PaiementDTO;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ContratMapper {
    
    private final IReservationRepository reservationRepository;
    private final PaiementMapper paiementMapper;
    
    public ContratDTO toDTO(Contrat contrat) {
        if (contrat == null) {
            return null;
        }
        
        ContratDTO dto = new ContratDTO();
        dto.setIdContrat(contrat.getIdContrat());
        dto.setDateSignature(contrat.getDateSignature());
        dto.setMontantTotal(contrat.getMontantTotal());
        dto.setValide(contrat.getValide());
        
        if (contrat.getReservation() != null) {
            dto.setReservationId(contrat.getReservation().getIdReservation());
        }
        
        if (contrat.getPaiements() != null) {
            dto.setPaiements(contrat.getPaiements().stream()
                    .map(paiementMapper::toDTO)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    public Contrat toEntity(ContratDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Contrat contrat = new Contrat();
        contrat.setIdContrat(dto.getIdContrat());
        contrat.setDateSignature(dto.getDateSignature());
        contrat.setMontantTotal(dto.getMontantTotal());
        contrat.setValide(dto.getValide());
        
        if (dto.getReservationId() != null) {
            Reservation reservation = reservationRepository.findById(dto.getReservationId())
                    .orElseThrow(() -> new IllegalArgumentException("Réservation introuvable avec l'ID: " + dto.getReservationId()));
            contrat.setReservation(reservation);
        }
        
        // Gérer les paiements (composition)
        if (dto.getPaiements() != null && !dto.getPaiements().isEmpty()) {
            contrat.setPaiements(new ArrayList<>());
            for (PaiementDTO paiementDTO : dto.getPaiements()) {
                Paiement paiement = paiementMapper.toEntity(paiementDTO);
                paiement.setContrat(contrat);
                contrat.getPaiements().add(paiement);
            }
        }
        
        return contrat;
    }
    
    public void updateEntityFromDTO(ContratDTO dto, Contrat contrat) {
        contrat.setDateSignature(dto.getDateSignature());
        contrat.setMontantTotal(dto.getMontantTotal());
        contrat.setValide(dto.getValide());
    }
}
