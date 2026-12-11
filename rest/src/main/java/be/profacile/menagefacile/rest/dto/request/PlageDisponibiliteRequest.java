package be.profacile.menagefacile.rest.dto.request;

import be.profacile.menagefacile.domain.model.JourSemaine;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record PlageDisponibiliteRequest(
        @NotNull JourSemaine jour,
        @NotNull LocalTime heureDebut,
        @NotNull LocalTime heureFin
) {}
