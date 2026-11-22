package tn.esprit.autoloc.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationDTO;

@Component
@RequiredArgsConstructor
public class ReservationMapper {
    
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    
    public ReservationDTO toDTO(Reservation reservation) {
        if (reservation == null) {
            return null;
        }
        
        ReservationDTO dto = new ReservationDTO();
        dto.setIdReservation(reservation.getIdReservation());
        dto.setDateDebut(reservation.getDateDebut());
        dto.setDateFin(reservation.getDateFin());
        dto.setStatut(reservation.getStatut());
        dto.setMontantTotal(reservation.getMontantTotal());
        
        if (reservation.getClient() != null) {
            dto.setClientId(reservation.getClient().getIdClient());
            dto.setClientNom(reservation.getClient().getNom() + " " + reservation.getClient().getPrenom());
        }
        
        if (reservation.getVehicule() != null) {
            dto.setVehiculeId(reservation.getVehicule().getIdVehicule());
            dto.setVehiculeInfo(reservation.getVehicule().getMarque() + " " + reservation.getVehicule().getModele());
        }
        
        if (reservation.getContrat() != null) {
            dto.setContratId(reservation.getContrat().getIdContrat());
        }
        
        return dto;
    }
    
    public Reservation toEntity(ReservationDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Reservation reservation = new Reservation();
        reservation.setIdReservation(dto.getIdReservation());
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setStatut(dto.getStatut());
        reservation.setMontantTotal(dto.getMontantTotal());
        
        if (dto.getClientId() != null) {
            Client client = clientRepository.findById(dto.getClientId())
                    .orElseThrow(() -> new IllegalArgumentException("Client introuvable avec l'ID: " + dto.getClientId()));
            reservation.setClient(client);
        }
        
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new IllegalArgumentException("Véhicule introuvable avec l'ID: " + dto.getVehiculeId()));
            reservation.setVehicule(vehicule);
        }
        
        return reservation;
    }
    
    public void updateEntityFromDTO(ReservationDTO dto, Reservation reservation) {
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setStatut(dto.getStatut());
        reservation.setMontantTotal(dto.getMontantTotal());
        
        if (dto.getClientId() != null) {
            Client client = clientRepository.findById(dto.getClientId())
                    .orElseThrow(() -> new IllegalArgumentException("Client introuvable avec l'ID: " + dto.getClientId()));
            reservation.setClient(client);
        }
        
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new IllegalArgumentException("Véhicule introuvable avec l'ID: " + dto.getVehiculeId()));
            reservation.setVehicule(vehicule);
        }
    }
}
