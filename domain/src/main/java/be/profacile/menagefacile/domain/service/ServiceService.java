package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Service;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ServiceService {

    /** UC consulter services et tarifs. */
    List<Service> rechercher();

    /** UC administrer le catalogue / contrôle ADMIN. */
    Service creer(Service donnees, String emailAuthentifie);
}
