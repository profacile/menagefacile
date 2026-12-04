package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Disponibilite;
import java.util.List;
import be.profacile.menagefacile.domain.dto.request.PlageDisponibiliteRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface DisponibiliteService {

    /** UC gérer ses disponibilités / composition du planning. */
    List<Disponibilite> remplacerMesPlages(List<PlageDisponibiliteRequest> plages, String emailAuthentifie);
}
