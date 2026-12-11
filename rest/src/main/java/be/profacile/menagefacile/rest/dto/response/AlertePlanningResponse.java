package be.profacile.menagefacile.rest.dto.response;

import java.time.LocalDateTime;

/** Alerte administrative : aucun motif personnel ni consigne d’accès. */
public record AlertePlanningResponse(
        Long id,
        Long prestationId,
        Long aideId,
        String type,
        LocalDateTime dateCreation,
        boolean traitee
) {}
