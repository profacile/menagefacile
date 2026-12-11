package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.*;

import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record DisponibiliteResponse(
        Long id, JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {}
