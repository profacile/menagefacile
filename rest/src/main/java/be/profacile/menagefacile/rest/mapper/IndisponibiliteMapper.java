package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Indisponibilite;
import be.profacile.menagefacile.rest.dto.request.CreationIndisponibiliteRequest;
import be.profacile.menagefacile.rest.dto.response.IndisponibiliteResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class IndisponibiliteMapper {

    public Indisponibilite toEntity(CreationIndisponibiliteRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Indisponibilite entity = new Indisponibilite();
        entity.setDateDebut(request.dateDebut());
        entity.setDateFin(request.dateFin());
        entity.setMotif(request.motif());
        return entity;
    }

    public IndisponibiliteResponse toResponse(Indisponibilite entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new IndisponibiliteResponse(
                entity.getId(), entity.getDateDebut(), entity.getDateFin(), entity.getMotif());
    }
}
