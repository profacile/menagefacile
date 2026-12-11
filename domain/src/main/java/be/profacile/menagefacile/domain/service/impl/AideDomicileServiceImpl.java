package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import be.profacile.menagefacile.domain.repository.ServiceRepository;
import be.profacile.menagefacile.domain.repository.ZoneInterventionRepository;
import be.profacile.menagefacile.domain.service.AideDomicileService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AideDomicileServiceImpl implements AideDomicileService {
    private final AideDomicileRepository aides;
    private final ServiceRepository services;
    private final ZoneInterventionRepository zones;
    private final PrestationRepository prestations;

    public AideDomicileServiceImpl(
            AideDomicileRepository aides,
            ServiceRepository services,
            ZoneInterventionRepository zones,
            PrestationRepository prestations) {
        this.aides = aides;
        this.services = services;
        this.zones = zones;
        this.prestations = prestations;
    }

    // UML : UC rechercher une aide / filtres d’éligibilité.
    @Override
    public List<AideDomicile> rechercher(Long serviceId, String codePostal) {
        exiger(codePostal != null && codePostal.matches("[0-9]{4}"), "Code postal invalide");
        reference(services.findById(idValide(serviceId)));
        return aides.rechercherEligibles(serviceId, codePostal);
    }

    // UML : UC planning aide / séquence avant jour J.
    @Override
    public List<Prestation> consulterMonPlanning(
            LocalDate debut, LocalDate fin, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        exiger(debut != null && fin != null && !debut.isAfter(fin), "Intervalle invalide");
        return prestations.findByAideIdAndDateBetweenOrderByDateAscHeureDebutPrevueAsc(
                aide.getId(), debut, fin);
    }
}
