package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.RoleUtilisateur;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record UtilisateurResponse(
        Long id,
        String email,
        String telephone,
        RoleUtilisateur role
) {}
