package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.rest.dto.response.AideDomicileResponse;
import org.springframework.stereotype.Component;

@Component
public class AideDomicileMapper {
    public AideDomicileResponse toResponse(AideDomicile entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new AideDomicileResponse(
                entity.getId(), entity.getNom(), entity.getPrenom(), entity.getStatutCompte());
    }
}
