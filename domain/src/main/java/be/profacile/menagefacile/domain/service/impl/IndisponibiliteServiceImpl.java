package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.AccesInterditException;
import be.profacile.menagefacile.domain.model.Indisponibilite;
import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.domain.model.StatutPrestation;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.AlertePlanningRepository;
import be.profacile.menagefacile.domain.repository.IndisponibiliteRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import be.profacile.menagefacile.domain.service.IndisponibiliteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class IndisponibiliteServiceImpl implements IndisponibiliteService {
    private final IndisponibiliteRepository indisponibilites;
    private final AideDomicileRepository aides;
    private final PrestationRepository prestations;

    private final AlertePlanningRepository alertes;

    public IndisponibiliteServiceImpl(
            IndisponibiliteRepository indisponibilites,
            AideDomicileRepository aides,
            PrestationRepository prestations,
            AlertePlanningRepository alertes) {
        this.alertes = alertes;
        this.indisponibilites = indisponibilites;
        this.aides = aides;
        this.prestations = prestations;
    }

    // UML : UC déclarer indisponibilité / activité organiser remplacement.
    @Override
    @Transactional
    public Indisponibilite declarer(Indisponibilite donnees, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        exiger(
                donnees != null
                        && donnees.getDateDebut() != null
                        && donnees.getDateFin() != null
                        && !donnees.getDateDebut().isAfter(donnees.getDateFin()),
                "Intervalle d’absence invalide");
        aide = reference(aides.findForModification(aide.getId()));
        Indisponibilite absence = new Indisponibilite();
        absence.setAide(aide);
        absence.setDateDebut(donnees.getDateDebut());
        absence.setDateFin(donnees.getDateFin());
        absence.setMotif(facultatif(donnees.getMotif(), 150));
        var concernees =
                prestations.findByAideIdAndStatutAndDateBetween(
                        aide.getId(),
                        StatutPrestation.PLANIFIEE,
                        absence.getDateDebut(),
                        absence.getDateFin());
        aide.getIndisponibilites().add(absence);
        var resultat = indisponibilites.saveAndFlush(absence);
        for (Prestation passage : concernees)
            alertes.saveAndFlush(ReglesPlanning.alerte(passage, aide.getId(), "ABSENCE_AIDE"));
        return resultat;
    }
}
