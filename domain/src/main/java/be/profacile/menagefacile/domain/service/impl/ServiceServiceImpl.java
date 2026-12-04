package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Service;
import java.util.List;
import be.profacile.menagefacile.domain.service.ServiceService;
import be.profacile.menagefacile.domain.repository.ServiceRepository;
import be.profacile.menagefacile.domain.repository.AdministrateurRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ServiceServiceImpl implements ServiceService {
    private final ServiceRepository services;
    private final AdministrateurRepository administrateurs;

    public ServiceServiceImpl(ServiceRepository services, AdministrateurRepository administrateurs) {
        this.services = services;
        this.administrateurs = administrateurs;
    }

    // Contrat de référence : ServiceServiceExerciceTest (-Pexercices-services).
    // UML : UC consulter services et tarifs.
    @Override
    public List<Service> rechercher() {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Lire le catalogue via services.findAll ; retourner une liste vide si nécessaire.
        // TODO 3. Mapper libellé, tarif indicatif et durée minimale ; aucune facturation automatique.
        throw new UnsupportedOperationException("ServiceService.rechercher à implémenter");
    }

    // Contrat de référence : ServiceServiceExerciceTest (-Pexercices-services).
    // UML : UC administrer le catalogue / contrôle ADMIN.
    @Override
    @Transactional
    public Service creer(Service donnees, String emailAuthentifie) {
        // TODO : donnees vient du mapper REST ; vérifier ses champs métier. Les relations sont chargées via les identifiants séparés, jamais acceptées aveuglément.
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Vérifier administrateurs.findByEmail(emailAuthentifie) ; valider donnees non nulle.
        // TODO 3. Exiger libelle non blanc (100), tarifIndicatif non négatif et dureeMinHeures strictement positive.
        // TODO 4. Contrôler le libellé avec findByLibelleIgnoreCase puis conserver la contrainte SQL contre les doublons concurrents.
        // TODO 5. Créer et sauvegarder l’entité Service ; ne pas la confondre avec l’annotation Spring.
        throw new UnsupportedOperationException("ServiceService.creer à implémenter");
    }
}
