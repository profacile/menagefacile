package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Disponibilite;
import be.profacile.menagefacile.domain.model.Service;
import java.util.List;
import be.profacile.menagefacile.domain.dto.request.PlageDisponibiliteRequest;
import be.profacile.menagefacile.domain.service.DisponibiliteService;
import be.profacile.menagefacile.domain.repository.DisponibiliteRepository;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class DisponibiliteServiceImpl implements DisponibiliteService {
    private final DisponibiliteRepository disponibilites;
    private final AideDomicileRepository aides;
    private final PrestationRepository prestations;

    public DisponibiliteServiceImpl(DisponibiliteRepository disponibilites, AideDomicileRepository aides, PrestationRepository prestations) {
        this.disponibilites = disponibilites;
        this.aides = aides;
        this.prestations = prestations;
    }

    // UML : UC gérer ses disponibilités / composition du planning.
    @Override
    @Transactional
    public List<Disponibilite> remplacerMesPlages(List<PlageDisponibiliteRequest> plages, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre l’aide connectée ; refuser une liste nulle, liste vide signifie retirer ses disponibilités seulement.
        // TODO 3. Valider chaque jour, heureDebut < heureFin ; refuser plages du même jour qui se chevauchent.
        // TODO 4. Détecter les prestations planifiées affectées avant modification ; signaler le conflit plutôt que les annuler ou réaffecter silencieusement.
        // TODO 5. Mettre à jour uniquement les enfants de cette aide ; maintenir les deux côtés de l’association et utiliser orphanRemoval dans une transaction.
        // TODO 6. Sauvegarder et retourner ses plages ; tester rollback si une plage est invalide.
        throw new UnsupportedOperationException("DisponibiliteService.remplacerMesPlages à implémenter");
    }
}
