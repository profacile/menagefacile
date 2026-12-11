package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.*;

import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record PrestationResponse(
        Long id,
        LocalDate date,
        LocalTime heureDebutPrevue,
        int dureeHeures,
        StatutPrestation statut,
        LocalDateTime heureDebutReelle,
        LocalDateTime heureFinReelle,
        boolean annulationTardive,
        Integer noteEvaluation,
        String commentaireEvaluation,
        Long reservationId,
        Long aideId) {}
