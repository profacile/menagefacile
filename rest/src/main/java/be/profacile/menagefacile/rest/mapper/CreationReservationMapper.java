package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Reservation;
import be.profacile.menagefacile.rest.dto.request.CreationReservationRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationReservationMapper {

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
}
