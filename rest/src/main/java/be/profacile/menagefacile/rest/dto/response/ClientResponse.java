package be.profacile.menagefacile.rest.dto.response;



/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record ClientResponse(
        Long id,
        String nom,
        String prenom
) {}
