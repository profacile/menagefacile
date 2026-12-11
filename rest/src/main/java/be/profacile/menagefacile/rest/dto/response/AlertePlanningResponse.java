package be.profacile.menagefacile.rest.dto.response;

/** Alerte administrative : aucun motif personnel ni consigne d’accès. */
public record AlertePlanningResponse(
        Long id,
        Long prestationId,
        Long aideId,
        String type,
        java.time.LocalDateTime dateCreation,
        boolean traitee) {}
