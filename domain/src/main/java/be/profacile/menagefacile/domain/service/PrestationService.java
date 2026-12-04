package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Prestation;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface PrestationService {

    /** Séquence de consultation : affectation et jour J exigés avant déchiffrement. */
    String consulterConsignesAcces(Long id, String emailAuthentifie);

    /** UC suivi client / séquence client → réservations → prestations. */
    List<Prestation> rechercherMesPrestations(String emailAuthentifie);

    /** États DEMANDEE/PLANIFIEE → ANNULEE / garde moins de 48h. */
    Prestation annuler(Long id, String emailAuthentifie);

    /** UC évaluer / garde prestation REALISEE. */
    Prestation evaluer(Long id, Integer note, String commentaire, String emailAuthentifie);

    /** UC administrateur / activité rechercher une aide éligible. */
    Prestation affecter(Long id, Long aideId, String emailAuthentifie);

    /** États DEMANDEE → PLANIFIEE / acteur aide affectée. */
    Prestation accepter(Long id, String emailAuthentifie);

    /** Activité refus → proposition à une autre aide. */
    Prestation refuser(Long id, String emailAuthentifie);

    /** Séquence de pointage / états PLANIFIEE → EN_COURS. */
    Prestation pointerDebut(Long id, String emailAuthentifie);

    /** Séquence de pointage / états EN_COURS → REALISEE. */
    Prestation pointerFin(Long id, String emailAuthentifie);
}
