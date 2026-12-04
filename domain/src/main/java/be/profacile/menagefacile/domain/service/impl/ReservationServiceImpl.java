package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Reservation;
import be.profacile.menagefacile.domain.model.Service;
import java.util.List;
import be.profacile.menagefacile.domain.service.ReservationService;
import be.profacile.menagefacile.domain.repository.ReservationRepository;
import be.profacile.menagefacile.domain.repository.ClientRepository;
import be.profacile.menagefacile.domain.repository.AdresseRepository;
import be.profacile.menagefacile.domain.repository.ServiceRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ReservationServiceImpl implements ReservationService {
    private final ReservationRepository reservations;
    private final ClientRepository clients;
    private final AdresseRepository adresses;
    private final ServiceRepository services;
    private final PrestationRepository prestations;

    public ReservationServiceImpl(ReservationRepository reservations, ClientRepository clients, AdresseRepository adresses, ServiceRepository services, PrestationRepository prestations) {
        this.reservations = reservations;
        this.clients = clients;
        this.adresses = adresses;
        this.services = services;
        this.prestations = prestations;
    }

    // Contrat de référence : ReservationServiceExerciceTest (-Pexercices-services).
    // UML : UC1 réserver / activité client → contrôles → génération.
    @Override
    @Transactional
    public Reservation creer(Reservation donnees, Long serviceId, Long adresseId, String emailAuthentifie) {
        // TODO : donnees vient du mapper REST ; vérifier ses champs métier. Les relations sont chargées via les identifiants séparés, jamais acceptées aveuglément.
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre le client ; charger service et adresse ; exiger que l’adresse appartienne à ce client.
        // TODO 3. Valider date/créneau futurs, durée >= 2 heures et >= durée minimale du service ; valider tous les champs requis.
        // TODO 4. Première livraison PFD-91 : accepter UNE_FOIS uniquement ; refuser explicitement les fréquences récurrentes tant que leur extension n’est pas implémentée.
        // TODO 5. Construire réservation avec client, service, adresse et données validées ; propriétaire toujours fixé côté serveur.
        // TODO 6. Créer une prestation DEMANDEE, non affectée, avec date/heure/durée, annulationTardive=false ; lier les deux côtés de la composition.
        // TODO 7. Sauvegarder réservation et prestation atomiquement ; tester rollback si la création enfant échoue.
        // TODO 8. Extension UML après validation du ponctuel : générer sur 3 mois, HEBDOMADAIRE chaque semaine et BIMENSUELLE toutes les 2 semaines ; définir bornes et idempotence avant codage.
        throw new UnsupportedOperationException("ReservationService.creer à implémenter");
    }

    // Contrat de référence : ReservationServiceExerciceTest (-Pexercices-services).
    // UML : UC suivre ses prestations / périmètre client.
    @Override
    public List<Reservation> rechercherMesReservations(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre le client et appeler reservations.findByClientId avec son id.
        // TODO 3. Retourner uniquement ses réservations ; DTO sans graphe complet ni consignes déchiffrées.
        // TODO 4. Ne pas accepter un clientId libre pour accéder au suivi d’un autre client.
        throw new UnsupportedOperationException("ReservationService.rechercherMesReservations à implémenter");
    }
}
