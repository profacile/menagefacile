package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Disponibilite;
import be.profacile.menagefacile.rest.dto.request.PlageDisponibiliteRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class PlageDisponibiliteMapper {

    public Disponibilite toEntity(PlageDisponibiliteRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Disponibilite entity = new Disponibilite();
        entity.setJour(request.jour());
        entity.setHeureDebut(request.heureDebut());
        entity.setHeureFin(request.heureFin());
        return entity;
    }

    public java.util.List<Disponibilite> toEntities(java.util.List<PlageDisponibiliteRequest> requests) {
        if (requests == null) throw new IllegalArgumentException("Plages requises");
        return requests.stream().map(this::toEntity).toList();
    }
}
