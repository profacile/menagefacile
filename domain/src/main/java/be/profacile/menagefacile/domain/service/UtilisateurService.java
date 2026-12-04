package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Utilisateur;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface UtilisateurService {

    /** Acteur inscrit / identité héritée. */
    Utilisateur consulterCompteConnecte(String emailAuthentifie);
}
