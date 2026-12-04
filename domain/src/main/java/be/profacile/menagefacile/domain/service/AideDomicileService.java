package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.Prestation;
import java.util.List;
import java.time.LocalDate;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface AideDomicileService {

    /** UC rechercher une aide / filtres d’éligibilité. */
    List<AideDomicile> rechercher(Long serviceId, String codePostal);

    /** UC planning aide / séquence avant jour J. */
    List<Prestation> consulterMonPlanning(LocalDate debut, LocalDate fin, String emailAuthentifie);
}
