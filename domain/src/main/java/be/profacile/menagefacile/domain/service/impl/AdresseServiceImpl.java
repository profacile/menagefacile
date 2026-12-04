package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Adresse;
import be.profacile.menagefacile.domain.model.Service;
import java.util.List;
import be.profacile.menagefacile.domain.dto.request.EditionAdresseRequest;
import be.profacile.menagefacile.domain.service.AdresseService;
import be.profacile.menagefacile.domain.repository.AdresseRepository;
import be.profacile.menagefacile.domain.repository.ClientRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AdresseServiceImpl implements AdresseService {
    private final AdresseRepository adresses;
    private final ClientRepository clients;

    public AdresseServiceImpl(AdresseRepository adresses, ClientRepository clients) {
        this.adresses = adresses;
        this.clients = clients;
    }

    // UML : UC décrire son logement / liste privée du client.
    @Override
    public List<Adresse> rechercherMesAdresses(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre le client connecté ; appeler adresses.findByClientId avec son id.
        // TODO 3. Retourner seulement ses logements ; le mapper de liste exclut consignesAcces et les journaux ne doivent pas les contenir.
        throw new UnsupportedOperationException("AdresseService.rechercherMesAdresses à implémenter");
    }

    // UML : UC décrire logement / activité de validation et stockage.
    @Override
    @Transactional
    public Adresse creer(EditionAdresseRequest request, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre le client connecté ; valider tous les champs requis, rue (150), ville (80), code postal de 4 chiffres.
        // TODO 3. Exiger typeLogement, surfaceM2 > 0, nbPieces > 0, animaux renseigné ; ne pas utiliser de client fourni dans le JSON.
        // TODO 4. Si consignes renseignées, utiliser le port de chiffrement du socle avant stockage ; ne pas remplacer le chiffrement par Base64 ni conserver du texte clair.
        // TODO 5. Créer l’adresse reliée à ce client et sauvegarder ; tant que le chiffrement manque, ne pas annoncer ce parcours comme prêt.
        throw new UnsupportedOperationException("AdresseService.creer à implémenter");
    }

    // UML : UC corriger logement / alternative logement d’autrui.
    @Override
    @Transactional
    public Adresse modifier(Long id, EditionAdresseRequest request, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre client puis charger adresse ; comparer adresse.client.id avec le compte connecté.
        // TODO 3. Valider les champs fournis comme à la création ; null conserve la valeur actuelle (PATCH).
        // TODO 4. Chiffrer toute nouvelle consigne avant affectation ; ne jamais journaliser la valeur.
        // TODO 5. Sauvegarder sans effacer l’adresse ni ses réservations ; historique/archivage à définir avant une suppression.
        throw new UnsupportedOperationException("AdresseService.modifier à implémenter");
    }
}
