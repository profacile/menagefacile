package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.rest.dto.request.CreationServiceRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationServiceMapper {

    public Service toEntity(CreationServiceRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Service entity = new Service();
        entity.setLibelle(request.libelle());
        entity.setTarifIndicatif(request.tarifIndicatif());
        if (request.dureeMinHeures() != null) entity.setDureeMinHeures(request.dureeMinHeures());
        return entity;
    }
}
