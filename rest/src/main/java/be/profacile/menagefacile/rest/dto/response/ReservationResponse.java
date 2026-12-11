package be.profacile.menagefacile.rest.dto.response;

import be.profacile.menagefacile.domain.model.Frequence;
import java.time.LocalDate;
import java.time.LocalTime;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record ReservationResponse(
        Long id,
        Frequence frequence,
        LocalDate dateDebut,
        LocalTime creneau,
        int dureeHeures,
        boolean memeAide,
        String remarques,
        Long serviceId,
        Long adresseId
) {}
