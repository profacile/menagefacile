package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.rest.dto.response.PrestationResponse;
import org.springframework.stereotype.Component;

@Component
public class PrestationMapper {
    public PrestationResponse toResponse(Prestation entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new PrestationResponse(
                entity.getId(),
                entity.getDate(),
                entity.getHeureDebutPrevue(),
                entity.getDureeHeures(),
                entity.getStatut(),
                entity.getHeureDebutReelle(),
                entity.getHeureFinReelle(),
                entity.getAnnulationTardive(),
                entity.getNoteEvaluation(),
                entity.getCommentaireEvaluation(),
                entity.getReservation() == null ? null : entity.getReservation().getId(),
                entity.getAide() == null ? null : entity.getAide().getId());
    }
}
