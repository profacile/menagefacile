package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.ZoneIntervention;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ZoneInterventionService {

    /** UC périmètre de l’aide / association couvrir. */
    List<ZoneIntervention> rechercherMesZones(String emailAuthentifie);

    /** UC définir sa zone / clé étrangère vers aide. */
    ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie);
}
