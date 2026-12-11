package be.profacile.menagefacile.rest.dto.response;


import java.math.BigDecimal;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record ServiceResponse(
        Long id,
        String libelle,
        BigDecimal tarifIndicatif,
        int dureeMinHeures
) {}
