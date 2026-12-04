package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.domain.model.ZoneIntervention;
import java.util.List;
import be.profacile.menagefacile.domain.service.ZoneInterventionService;
import be.profacile.menagefacile.domain.repository.ZoneInterventionRepository;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ZoneInterventionServiceImpl implements ZoneInterventionService {
    private final ZoneInterventionRepository zones;
    private final AideDomicileRepository aides;

    public ZoneInterventionServiceImpl(ZoneInterventionRepository zones, AideDomicileRepository aides) {
        this.zones = zones;
        this.aides = aides;
    }

    // Contrat de référence : ZoneInterventionServiceExerciceTest (-Pexercices-services).
    // UML : UC périmètre de l’aide / association couvrir.
    @Override
    public List<ZoneIntervention> rechercherMesZones(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre aide connectée et rechercher uniquement ses zones ; ajouter la recherche par aideId au repository si nécessaire.
        // TODO 3. Retourner les codes postaux, sans modifier la zone d’une autre aide.
        throw new UnsupportedOperationException("ZoneInterventionService.rechercherMesZones à implémenter");
    }

    // Contrat de référence : ZoneInterventionServiceExerciceTest (-Pexercices-services).
    // UML : UC définir sa zone / clé étrangère vers aide.
    @Override
    @Transactional
    public ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre aide connectée ; valider exactement 4 chiffres.
        // TODO 3. Vérifier absence de doublon pour cette aide et ce code ; ne pas exiger unicité globale entre aides.
        // TODO 4. Créer la zone reliée à cette aide et sauvegarder ; ne pas supprimer les prestations déjà affectées.
        throw new UnsupportedOperationException("ZoneInterventionService.ajouterMaZone à implémenter");
    }
}
