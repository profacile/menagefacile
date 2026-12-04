package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Utilisateur;
import be.profacile.menagefacile.domain.model.Client;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ClientService {

    /** UC profil client / spécialisation Utilisateur. */
    Client consulterMonProfil(String emailAuthentifie);
}
