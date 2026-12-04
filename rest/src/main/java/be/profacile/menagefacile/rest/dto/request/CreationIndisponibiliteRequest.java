package be.profacile.menagefacile.rest.dto.request;

import java.time.LocalDate;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationIndisponibiliteRequest(LocalDate dateDebut, LocalDate dateFin, String motif) {
}
