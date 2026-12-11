package be.profacile.menagefacile.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationIndisponibiliteRequest(
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @Size(max = 150) String motif
) {}
