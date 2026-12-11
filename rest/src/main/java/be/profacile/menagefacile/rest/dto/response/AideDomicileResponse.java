package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.StatutCompte;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record AideDomicileResponse(
        Long id,
        String nom,
        String prenom,
        StatutCompte statutCompte
) {}
