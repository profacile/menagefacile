package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.domain.repository.AdministrateurRepository;
import be.profacile.menagefacile.domain.repository.ServiceRepository;
import be.profacile.menagefacile.domain.service.ServiceService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ServiceServiceImpl implements ServiceService {
    private final ServiceRepository services;
    private final AdministrateurRepository administrateurs;

    public ServiceServiceImpl(
            ServiceRepository services, AdministrateurRepository administrateurs) {
        this.services = services;
        this.administrateurs = administrateurs;
    }

    // UML : UC consulter services et tarifs.
    @Override
    public List<Service> rechercher() {
        return services.findAll();
    }

    // UML : UC administrer le catalogue / contrôle ADMIN.
    @Override
    @Transactional
    public Service creer(Service donnees, String emailAuthentifie) {
        var admin =
                administrateurs
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Administrateur requis"));
        exiger(donnees != null, "Service requis");
        String libelle = texte(donnees.getLibelle(), 100);
        prix(donnees.getTarifIndicatif());
        exiger(donnees.getDureeMinHeures() > 0, "Durée minimale positive requise");
        etat(services.findByLibelleIgnoreCase(libelle).isEmpty(), "Service déjà existant");
        Service s = new Service();
        s.setLibelle(libelle);
        s.setTarifIndicatif(donnees.getTarifIndicatif());
        s.setDureeMinHeures(donnees.getDureeMinHeures());
        return services.saveAndFlush(s);
    }
}
