package be.profacile.menagefacile.domain.service.command;

import be.profacile.menagefacile.domain.model.JourSemaine;
import java.time.LocalTime;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record PlageDisponibilite(JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
}
