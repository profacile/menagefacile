package be.profacile.menagefacile.domain.dto.request;

import be.profacile.menagefacile.domain.model.JourSemaine;
import java.time.LocalTime;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record PlageDisponibiliteRequest(JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
}
