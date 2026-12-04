package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Indisponibilite;
import be.profacile.menagefacile.domain.dto.request.CreationIndisponibiliteRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface IndisponibiliteService {

    /** UC déclarer indisponibilité / activité organiser remplacement. */
    Indisponibilite declarer(CreationIndisponibiliteRequest request, String emailAuthentifie);
}
