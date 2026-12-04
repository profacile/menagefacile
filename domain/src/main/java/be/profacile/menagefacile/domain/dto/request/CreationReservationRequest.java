package be.profacile.menagefacile.domain.dto.request;

import be.profacile.menagefacile.domain.model.Frequence;
import java.time.LocalDate;
import java.time.LocalTime;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationReservationRequest(Long serviceId, Long adresseId, LocalDate dateDebut, LocalTime creneau, Integer dureeHeures, Frequence frequence, Boolean memeAide, String remarques) {
}
