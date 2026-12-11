package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Reservation;
import be.profacile.menagefacile.rest.dto.request.CreationReservationRequest;
import be.profacile.menagefacile.rest.dto.response.ReservationResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class ReservationMapper {

    public Reservation toEntity(CreationReservationRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Reservation entity = new Reservation();
        entity.setDateDebut(request.dateDebut());
        entity.setCreneau(request.creneau());
        if (request.dureeHeures() != null) entity.setDureeHeures(request.dureeHeures());
        entity.setFrequence(request.frequence());
        if (request.memeAide() != null) entity.setMemeAide(request.memeAide());
        entity.setRemarques(request.remarques());
        return entity;
    }

    public ReservationResponse toResponse(Reservation entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new ReservationResponse(
                entity.getId(),
                entity.getFrequence(),
                entity.getDateDebut(),
                entity.getCreneau(),
                entity.getDureeHeures(),
                entity.getMemeAide(),
                entity.getRemarques(),
                entity.getService() == null ? null : entity.getService().getId(),
                entity.getAdresse() == null ? null : entity.getAdresse().getId());
    }
}
