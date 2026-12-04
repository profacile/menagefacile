package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.domain.model.Service;
import java.util.List;
import java.time.LocalDate;
import be.profacile.menagefacile.domain.service.AideDomicileService;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.ServiceRepository;
import be.profacile.menagefacile.domain.repository.ZoneInterventionRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AideDomicileServiceImpl implements AideDomicileService {
    private final AideDomicileRepository aides;
    private final ServiceRepository services;
    private final ZoneInterventionRepository zones;
    private final PrestationRepository prestations;

    public AideDomicileServiceImpl(AideDomicileRepository aides, ServiceRepository services, ZoneInterventionRepository zones, PrestationRepository prestations) {
        this.aides = aides;
        this.services = services;
        this.zones = zones;
        this.prestations = prestations;
    }

    // Contrat de référence : AideDomicileServiceExerciceTest (-Pexercices-services).
    // UML : UC rechercher une aide / filtres d’éligibilité.
    @Override
    public List<AideDomicile> rechercher(Long serviceId, String codePostal) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Valider serviceId et code postal (4 chiffres) ; charger service existant.
        // TODO 3. Rechercher uniquement aides VALIDEE qui proposent ce service et couvrent ce code postal ; ajouter/tester la requête filtrée.
        // TODO 4. Retourner des profils publics limités ; cette recherche ne garantit pas un créneau disponible.
        throw new UnsupportedOperationException("AideDomicileService.rechercher à implémenter");
    }

    // Contrat de référence : AideDomicileServiceExerciceTest (-Pexercices-services).
    // UML : UC planning aide / séquence avant jour J.
    @Override
    public List<Prestation> consulterMonPlanning(LocalDate debut, LocalDate fin, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre l’aide connectée et valider intervalle debut <= fin.
        // TODO 3. Rechercher seulement ses prestations sur l’intervalle et ordonner date/heure ; exclure les autres aides.
        // TODO 4. Mapper le planning sans adresse précise ni consignes ; leur lecture dédiée exige affectation ET jour prévu.
        throw new UnsupportedOperationException("AideDomicileService.consulterMonPlanning à implémenter");
    }
}
