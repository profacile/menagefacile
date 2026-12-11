package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.AccesInterditException;
import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.AlertePlanning;
import be.profacile.menagefacile.domain.model.StatutCompte;
import be.profacile.menagefacile.domain.repository.AdministrateurRepository;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.AlertePlanningRepository;
import be.profacile.menagefacile.domain.service.AdministrateurService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class AdministrateurServiceImpl implements AdministrateurService {
    private final AdministrateurRepository administrateurs;
    private final AideDomicileRepository aides;

    private final AlertePlanningRepository alertes;

    public AdministrateurServiceImpl(
            AdministrateurRepository administrateurs,
            AideDomicileRepository aides,
            AlertePlanningRepository alertes) {
        this.alertes = alertes;
        this.administrateurs = administrateurs;
        this.aides = aides;
    }

    // UML : États compte EN_ATTENTE → VALIDEE / décision ADMIN.
    @Override
    @Transactional
    public AideDomicile validerAide(Long aideId, String emailAuthentifie) {
        var admin =
                administrateurs
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Administrateur requis"));
        var aide = reference(aides.findForModification(idValide(aideId)));
        etat(aide.getStatutCompte() == StatutCompte.EN_ATTENTE, "Compte hors de l’état en attente");
        texte(aide.getNom(), 80);
        texte(aide.getPrenom(), 80);
        emailValide(aide.getEmail());
        aide.setStatutCompte(StatutCompte.VALIDEE);
        return aides.saveAndFlush(aide);
    }

    @Override
    public List<AlertePlanning> rechercherAlertes(String emailAuthentifie) {
        administrateurs
                .findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Administrateur requis"));
        return alertes.findByTraiteeFalseOrderByDateCreationAsc();
    }
}
