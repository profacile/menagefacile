package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Indisponibilite;
import be.profacile.menagefacile.rest.dto.request.CreationIndisponibiliteRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationIndisponibiliteMapper {

    public Indisponibilite toEntity(CreationIndisponibiliteRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Indisponibilite entity = new Indisponibilite();
        entity.setDateDebut(request.dateDebut());
        entity.setDateFin(request.dateFin());
        entity.setMotif(request.motif());
        return entity;
    }
}
