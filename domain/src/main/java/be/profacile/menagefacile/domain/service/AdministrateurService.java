package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.AlertePlanning;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface AdministrateurService {

    /** États compte EN_ATTENTE → VALIDEE / décision ADMIN. */
    AideDomicile validerAide(Long aideId, String emailAuthentifie);

    List<AlertePlanning> rechercherAlertes(String emailAuthentifie);
}
