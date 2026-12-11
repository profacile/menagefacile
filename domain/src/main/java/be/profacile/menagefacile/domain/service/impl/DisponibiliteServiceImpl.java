package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Disponibilite;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.DisponibiliteRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import be.profacile.menagefacile.domain.service.DisponibiliteService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class DisponibiliteServiceImpl implements DisponibiliteService {
    private final DisponibiliteRepository disponibilites;
    private final AideDomicileRepository aides;
    private final PrestationRepository prestations;

    public DisponibiliteServiceImpl(
            DisponibiliteRepository disponibilites,
            AideDomicileRepository aides,
            PrestationRepository prestations) {
        this.disponibilites = disponibilites;
        this.aides = aides;
        this.prestations = prestations;
    }

    // UML : UC gérer ses disponibilités / composition du planning.
    @Override
    @Transactional
    public List<Disponibilite> remplacerMesPlages(
            List<Disponibilite> plages, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        ReglesPlanning.plagesValides(plages);
        aide = reference(aides.findForModification(aide.getId()));
        var engagees =
                prestations.findByAideIdAndStatutInAndDateGreaterThanEqual(
                        aide.getId(),
                        List.of(StatutPrestation.PLANIFIEE, StatutPrestation.EN_COURS),
                        LocalDate.now());
        for (Prestation p : engagees)
            etat(ReglesPlanning.couvre(plages, p), "La modification affecte un passage engagé");
        List<Disponibilite> nouvelles = new ArrayList<>();
        for (Disponibilite saisie : plages) {
            Disponibilite d = new Disponibilite();
            d.setAide(aide);
            d.setJour(saisie.getJour());
            d.setHeureDebut(saisie.getHeureDebut());
            d.setHeureFin(saisie.getHeureFin());
            nouvelles.add(d);
        }
        aide.getDisponibilites().clear();
        aide.getDisponibilites().addAll(nouvelles);
        aides.saveAndFlush(aide);
        return disponibilites.findByAideId(aide.getId());
    }
}
