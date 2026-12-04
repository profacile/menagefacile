package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Utilisateur;
import be.profacile.menagefacile.domain.model.Client;
import be.profacile.menagefacile.domain.model.Service;
import be.profacile.menagefacile.domain.service.ClientService;
import be.profacile.menagefacile.domain.repository.ClientRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clients;

    public ClientServiceImpl(ClientRepository clients) {
        this.clients = clients;
    }

    // Contrat de référence : ClientServiceExerciceTest (-Pexercices-services).
    // UML : UC profil client / spécialisation Utilisateur.
    @Override
    public Client consulterMonProfil(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre clients.findByEmail(emailAuthentifie) issu du principal ; refuser un autre rôle.
        // TODO 3. Retourner uniquement ce profil ; le DTO exclut hash et liste des consignes d’accès.
        // TODO 4. Ne pas créer de route permettant de consulter un autre client par un id arbitraire.
        throw new UnsupportedOperationException("ClientService.consulterMonProfil à implémenter");
    }
}
