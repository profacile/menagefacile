package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.AccesInterditException;
import be.profacile.menagefacile.domain.model.Disponibilite;
import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.domain.model.StatutPrestation;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.DisponibiliteRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import be.profacile.menagefacile.domain.service.DisponibiliteService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class DisponibiliteServiceImpl implements DisponibiliteService {
    private final Clock horloge;
    private final DisponibiliteRepository disponibilites;
    private final AideDomicileRepository aides;
    private final PrestationRepository prestations;

    public DisponibiliteServiceImpl(
            DisponibiliteRepository disponibilites,
            AideDomicileRepository aides,
            PrestationRepository prestations,
            Clock horloge) {
        this.disponibilites = disponibilites;
        this.aides = aides;
        this.prestations = prestations;
        this.horloge = horloge;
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
                        LocalDate.now(horloge));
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
