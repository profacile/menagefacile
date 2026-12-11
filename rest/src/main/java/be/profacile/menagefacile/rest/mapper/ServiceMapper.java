package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.rest.dto.request.CreationServiceRequest;
import be.profacile.menagefacile.rest.dto.response.ServiceResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class ServiceMapper {

    public Service toEntity(CreationServiceRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Service entity = new Service();
        entity.setLibelle(request.libelle());
        entity.setTarifIndicatif(request.tarifIndicatif());
        if (request.dureeMinHeures() != null) entity.setDureeMinHeures(request.dureeMinHeures());
        return entity;
    }

    public ServiceResponse toResponse(Service entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new ServiceResponse(
                entity.getId(),
                entity.getLibelle(),
                entity.getTarifIndicatif(),
                entity.getDureeMinHeures());
    }
}
