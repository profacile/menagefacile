package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Utilisateur;
import be.profacile.menagefacile.rest.dto.response.UtilisateurResponse;
import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {
    public UtilisateurResponse toResponse(Utilisateur entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new UtilisateurResponse(
                entity.getId(), entity.getEmail(), entity.getTelephone(), entity.getRole());
    }
}
