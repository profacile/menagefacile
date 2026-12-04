package be.profacile.menagefacile.domain.dto.request;

import java.time.LocalDate;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationIndisponibiliteRequest(LocalDate dateDebut, LocalDate dateFin, String motif) {
}
