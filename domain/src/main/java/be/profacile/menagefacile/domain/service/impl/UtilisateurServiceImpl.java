package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.AccesInterditException;
import be.profacile.menagefacile.domain.model.Utilisateur;
import be.profacile.menagefacile.domain.repository.UtilisateurRepository;
import be.profacile.menagefacile.domain.service.UtilisateurService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    // UML : Acteur inscrit / identité héritée.
    @Override
    public Utilisateur consulterCompteConnecte(String emailAuthentifie) {
        return utilisateurs
                .findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Compte inscrit requis"));
    }
}
