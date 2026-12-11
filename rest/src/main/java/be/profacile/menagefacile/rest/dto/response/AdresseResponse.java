package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.TypeLogement;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record AdresseResponse(
        Long id,
        String rue,
        String codePostal,
        String ville,
        TypeLogement typeLogement,
        int surfaceM2,
        int nbPieces,
        boolean animaux
) {}
