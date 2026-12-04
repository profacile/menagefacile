package be.profacile.menagefacile.domain.service.command;

import java.time.LocalDate;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record CreationIndisponibilite(LocalDate dateDebut, LocalDate dateFin, String motif) {
}
