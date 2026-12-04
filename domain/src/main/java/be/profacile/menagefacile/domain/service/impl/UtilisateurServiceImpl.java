package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.domain.model.Utilisateur;
import be.profacile.menagefacile.domain.service.UtilisateurService;
import be.profacile.menagefacile.domain.repository.UtilisateurRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    // Contrat de référence : UtilisateurServiceExerciceTest (-Pexercices-services).
    // UML : Acteur inscrit / identité héritée.
    @Override
    public Utilisateur consulterCompteConnecte(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Charger utilisateur par email du principal ; ne pas accepter email ou rôle libres depuis un DTO.
        // TODO 3. Refuser compte absent et retourner au mapper interne sans hash.
        // TODO 4. Ne pas instancier Utilisateur abstrait ni introduire un login en clair ; le socle JWT reste séparé.
        throw new UnsupportedOperationException("UtilisateurService.consulterCompteConnecte à implémenter");
    }
}
