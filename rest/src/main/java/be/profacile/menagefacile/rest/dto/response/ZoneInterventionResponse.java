package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.*;

import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record ZoneInterventionResponse(Long id, String codePostal) {}
