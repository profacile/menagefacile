package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.AlertePlanning;
import be.profacile.menagefacile.rest.dto.response.AlertePlanningResponse;

import org.springframework.stereotype.Component;

@Component
public class AlertePlanningMapper {
    public AlertePlanningResponse toResponse(AlertePlanning entity) {
        if (entity == null) throw new IllegalArgumentException("Alerte requise");
        return new AlertePlanningResponse(
                entity.getId(),
                entity.getPrestation().getId(),
                entity.getAideId(),
                entity.getType(),
                entity.getDateCreation(),
                entity.getTraitee());
    }
}
