package be.profacile.menagefacile.domain.service.command;

import be.profacile.menagefacile.domain.model.Frequence;
import java.time.LocalDate;
import java.time.LocalTime;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record CreationReservation(Long serviceId, Long adresseId, LocalDate dateDebut, LocalTime creneau, Integer dureeHeures, Frequence frequence, Boolean memeAide, String remarques) {
}
