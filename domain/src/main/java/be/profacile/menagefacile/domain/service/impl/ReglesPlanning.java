package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.model.AlertePlanning;
import be.profacile.menagefacile.domain.model.Disponibilite;
import be.profacile.menagefacile.domain.model.JourSemaine;
import be.profacile.menagefacile.domain.model.Prestation;
import java.time.LocalDateTime;
import java.util.List;

final class ReglesPlanning {
    private ReglesPlanning() {}

    static void plagesValides(List<Disponibilite> plages) {
        exiger(plages != null, "Liste de plages requise");
        for (Disponibilite a : plages) {
            exiger(
                    a != null
                            && a.getJour() != null
                            && a.getHeureDebut() != null
                            && a.getHeureFin() != null
                            && a.getHeureDebut().isBefore(a.getHeureFin()),
                    "Plage invalide");
        }
        for (int i = 0; i < plages.size(); i++)
            for (int j = i + 1; j < plages.size(); j++) {
                var a = plages.get(i);
                var b = plages.get(j);
                exiger(
                        a.getJour() != b.getJour()
                                || !a.getHeureDebut().isBefore(b.getHeureFin())
                                || !b.getHeureDebut().isBefore(a.getHeureFin()),
                        "Plages qui se chevauchent");
            }
    }

    static boolean couvre(List<Disponibilite> plages, Prestation p) {
        var debut = p.getDate().atTime(p.getHeureDebutPrevue());
        var fin = debut.plusHours(p.getDureeHeures());
        if (!fin.toLocalDate().equals(p.getDate())) return false;
        var jour = JourSemaine.values()[p.getDate().getDayOfWeek().getValue() - 1];
        return plages.stream()
                .anyMatch(
                        d ->
                                d.getJour() == jour
                                        && !debut.toLocalTime().isBefore(d.getHeureDebut())
                                        && !fin.toLocalTime().isAfter(d.getHeureFin()));
    }

    static AlertePlanning alerte(Prestation p, Long aideId, String type) {
        var a = new AlertePlanning();
        a.setPrestation(p);
        a.setAideId(aideId);
        a.setType(type);
        a.setDateCreation(LocalDateTime.now());
        a.setTraitee(false);
        return a;
    }
}
