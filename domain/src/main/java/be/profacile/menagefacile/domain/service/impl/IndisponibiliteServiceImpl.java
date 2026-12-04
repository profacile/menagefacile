package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Indisponibilite;
import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.domain.service.IndisponibiliteService;
import be.profacile.menagefacile.domain.repository.IndisponibiliteRepository;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class IndisponibiliteServiceImpl implements IndisponibiliteService {
    private final IndisponibiliteRepository indisponibilites;
    private final AideDomicileRepository aides;
    private final PrestationRepository prestations;

    public IndisponibiliteServiceImpl(IndisponibiliteRepository indisponibilites, AideDomicileRepository aides, PrestationRepository prestations) {
        this.indisponibilites = indisponibilites;
        this.aides = aides;
        this.prestations = prestations;
    }

    // Contrat de référence : IndisponibiliteServiceExerciceTest (-Pexercices-services).
    // UML : UC déclarer indisponibilité / activité organiser remplacement.
    @Override
    @Transactional
    public Indisponibilite declarer(Indisponibilite donnees, String emailAuthentifie) {
        // TODO : donnees vient du mapper REST ; vérifier ses champs métier. Les relations sont chargées via les identifiants séparés, jamais acceptées aveuglément.
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre aide connectée ; valider dates non nulles, debut <= fin, motif facultatif (150).
        // TODO 3. Créer l’absence reliée à cette aide ; une absence datée n’équivaut pas à suspendre définitivement son compte.
        // TODO 4. Identifier les prestations PLANIFIEE dans l’intervalle ; prévoir un signalement administratif durable avec le socle, sans réaffectation automatique.
        // TODO 5. Sauvegarder absence et signalement atomiquement une fois le mécanisme défini ; ne pas perdre l’alerte en cas d’échec.
        // TODO 6. Tester absence sans prestation et absence avec prestations à remplacer ; aucun email réel nécessaire.
        throw new UnsupportedOperationException("IndisponibiliteService.declarer à implémenter");
    }
}
