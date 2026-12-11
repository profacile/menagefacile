package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Client;
import be.profacile.menagefacile.rest.dto.response.ClientResponse;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {
    public ClientResponse toResponse(Client entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new ClientResponse(entity.getId(), entity.getNom(), entity.getPrenom());
    }
}
