package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Adresse;
import java.util.List;
import be.profacile.menagefacile.domain.dto.request.EditionAdresseRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface AdresseService {

    /** UC décrire son logement / liste privée du client. */
    List<Adresse> rechercherMesAdresses(String emailAuthentifie);

    /** UC décrire logement / activité de validation et stockage. */
    Adresse creer(EditionAdresseRequest request, String emailAuthentifie);

    /** UC corriger logement / alternative logement d’autrui. */
    Adresse modifier(Long id, EditionAdresseRequest request, String emailAuthentifie);
}
