package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Adresse;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface AdresseService {

    /** UC décrire son logement / liste privée du client. */
    List<Adresse> rechercherMesAdresses(String emailAuthentifie);

    /** UC décrire logement / activité de validation et stockage. */
    Adresse creer(Adresse donnees, String emailAuthentifie);

    /** UC corriger logement / alternative logement d’autrui. */
    Adresse modifier(Long id, Adresse donnees, Integer surfaceM2, Integer nbPieces, Boolean animaux, String emailAuthentifie);
}
