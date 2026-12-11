package be.profacile.menagefacile.rest.dto.request;

import be.profacile.menagefacile.domain.model.Frequence;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalTime;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationReservationRequest(
        @NotNull @Positive Long serviceId,
        @NotNull @Positive Long adresseId,
        @NotNull LocalDate dateDebut,
        @NotNull LocalTime creneau,
        @NotNull @Positive Integer dureeHeures,
        @NotNull Frequence frequence,
        @NotNull Boolean memeAide,
        String remarques
) {}
