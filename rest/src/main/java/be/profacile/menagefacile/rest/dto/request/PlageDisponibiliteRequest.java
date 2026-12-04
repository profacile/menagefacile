package be.profacile.menagefacile.rest.dto.request;

import be.profacile.menagefacile.domain.model.JourSemaine;
import java.time.LocalTime;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record PlageDisponibiliteRequest(JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
}
