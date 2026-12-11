package be.profacile.menagefacile.rest.mapper;


import be.profacile.menagefacile.domain.model.Disponibilite;
import be.profacile.menagefacile.rest.dto.request.PlageDisponibiliteRequest;
import be.profacile.menagefacile.rest.dto.response.DisponibiliteResponse;
import java.util.List;
import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class DisponibiliteMapper {

    public Disponibilite toEntity(PlageDisponibiliteRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Disponibilite entity = new Disponibilite();
        entity.setJour(request.jour());
        entity.setHeureDebut(request.heureDebut());
        entity.setHeureFin(request.heureFin());
        return entity;
    }

    public List<Disponibilite> toEntities(List<PlageDisponibiliteRequest> requests) {
        if (requests == null) throw new IllegalArgumentException("Plages requises");
        return requests.stream().map(this::toEntity).toList();
    }

    public DisponibiliteResponse toResponse(Disponibilite entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new DisponibiliteResponse(
                entity.getId(), entity.getJour(), entity.getHeureDebut(), entity.getHeureFin());
    }
}
