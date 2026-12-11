package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.ZoneIntervention;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.ZoneInterventionRepository;
import be.profacile.menagefacile.domain.service.ZoneInterventionService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ZoneInterventionServiceImpl implements ZoneInterventionService {
    private final ZoneInterventionRepository zones;
    private final AideDomicileRepository aides;

    public ZoneInterventionServiceImpl(
            ZoneInterventionRepository zones, AideDomicileRepository aides) {
        this.zones = zones;
        this.aides = aides;
    }

    // UML : UC périmètre de l’aide / association couvrir.
    @Override
    public List<ZoneIntervention> rechercherMesZones(String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        return zones.findByAideId(aide.getId());
    }

    // UML : UC définir sa zone / clé étrangère vers aide.
    @Override
    @Transactional
    public ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        exiger(codePostal != null && codePostal.matches("[0-9]{4}"), "Code postal invalide");
        reference(aides.findForModification(aide.getId()));
        etat(!zones.existsByAideIdAndCodePostal(aide.getId(), codePostal), "Zone déjà déclarée");
        ZoneIntervention zone = new ZoneIntervention();
        zone.setCodePostal(codePostal);
        zone.setAide(aide);
        aide.getZonesIntervention().add(zone);
        return zones.saveAndFlush(zone);
    }
}
