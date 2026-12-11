package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.*;

import java.math.BigDecimal;
import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record ServiceResponse(
        Long id, String libelle, BigDecimal tarifIndicatif, int dureeMinHeures) {}
