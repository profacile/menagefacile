package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.ZoneIntervention;
import be.profacile.menagefacile.rest.dto.response.ZoneInterventionResponse;
import org.springframework.stereotype.Component;

@Component
public class ZoneInterventionMapper {
    public ZoneInterventionResponse toResponse(ZoneIntervention entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new ZoneInterventionResponse(entity.getId(), entity.getCodePostal());
    }
}
