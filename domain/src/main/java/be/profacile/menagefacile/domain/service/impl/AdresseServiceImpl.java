package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Adresse;
import be.profacile.menagefacile.domain.repository.AdresseRepository;
import be.profacile.menagefacile.domain.repository.ClientRepository;
import be.profacile.menagefacile.domain.service.AdresseService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.List;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AdresseServiceImpl implements AdresseService {
    private final AdresseRepository adresses;
    private final ClientRepository clients;

    private final be.profacile.menagefacile.domain.security.ChiffrementAcces protection;

    public AdresseServiceImpl(
            AdresseRepository adresses,
            ClientRepository clients,
            be.profacile.menagefacile.domain.security.ChiffrementAcces protection) {
        this.protection = protection;
        this.adresses = adresses;
        this.clients = clients;
    }

    // UML : UC décrire son logement / liste privée du client.
    @Override
    public List<Adresse> rechercherMesAdresses(String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        return adresses.findByClientId(client.getId());
    }

    // UML : UC décrire logement / activité de validation et stockage.
    @Override
    @Transactional
    public Adresse creer(Adresse donnees, String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        exiger(donnees != null, "Adresse requise");
        Adresse a = new Adresse();
        a.setRue(texte(donnees.getRue(), 150));
        a.setVille(texte(donnees.getVille(), 80));
        exiger(
                donnees.getCodePostal() != null && donnees.getCodePostal().matches("[0-9]{4}"),
                "Code postal invalide");
        exiger(
                donnees.getTypeLogement() != null
                        && donnees.getSurfaceM2() > 0
                        && donnees.getNbPieces() > 0,
                "Logement incomplet");
        a.setCodePostal(donnees.getCodePostal());
        a.setTypeLogement(donnees.getTypeLogement());
        a.setSurfaceM2(donnees.getSurfaceM2());
        a.setNbPieces(donnees.getNbPieces());
        a.setAnimaux(donnees.getAnimaux());
        a.setConsignesAcces(
                donnees.getConsignesAcces() == null
                        ? null
                        : protection.chiffrer(donnees.getConsignesAcces()));
        a.setClient(client);
        return adresses.saveAndFlush(a);
    }

    // UML : UC corriger logement / alternative logement d’autrui.
    @Override
    @Transactional
    // PATCH : surfaceM2, nbPieces et animaux null restent inchangés ; ne pas lire les primitives
    // par défaut de donnees.
    public Adresse modifier(
            Long id,
            Adresse donnees,
            Integer surfaceM2,
            Integer nbPieces,
            Boolean animaux,
            String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        exiger(donnees != null, "Modifications requises");
        Adresse a = reference(adresses.findForModification(idValide(id)));
        if (!Objects.equals(a.getClient().getId(), client.getId()))
            throw new AccesInterditException("Adresse d’un autre client");
        String rue = donnees.getRue() == null ? null : texte(donnees.getRue(), 150);
        String ville = donnees.getVille() == null ? null : texte(donnees.getVille(), 80);
        if (donnees.getCodePostal() != null)
            exiger(donnees.getCodePostal().matches("[0-9]{4}"), "Code postal invalide");
        if (surfaceM2 != null) exiger(surfaceM2 > 0, "Surface positive requise");
        if (nbPieces != null) exiger(nbPieces > 0, "Nombre de pièces positif requis");
        String consignes =
                donnees.getConsignesAcces() == null
                        ? null
                        : protection.chiffrer(donnees.getConsignesAcces());
        if (rue != null) a.setRue(rue);
        if (ville != null) a.setVille(ville);
        if (donnees.getCodePostal() != null) a.setCodePostal(donnees.getCodePostal());
        if (donnees.getTypeLogement() != null) a.setTypeLogement(donnees.getTypeLogement());
        if (surfaceM2 != null) a.setSurfaceM2(surfaceM2);
        if (nbPieces != null) a.setNbPieces(nbPieces);
        if (animaux != null) a.setAnimaux(animaux);
        if (consignes != null) a.setConsignesAcces(consignes);
        return adresses.saveAndFlush(a);
    }
}
