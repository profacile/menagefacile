package be.profacile.menagefacile.rest.dto.request;

import be.profacile.menagefacile.domain.model.Frequence;
import java.time.LocalDate;
import java.time.LocalTime;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationReservationRequest(Long serviceId, Long adresseId, LocalDate dateDebut, LocalTime creneau, Integer dureeHeures, Frequence frequence, Boolean memeAide, String remarques) {
}
