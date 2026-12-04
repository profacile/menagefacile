package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.Adresse;
import be.profacile.menagefacile.rest.dto.request.EditionAdresseRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class EditionAdresseMapper {

    public Adresse toEntity(EditionAdresseRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        // À la création, ne pas transformer une absence en false ; le PATCH utilise toModifications.
        if (request.animaux() == null) throw new IllegalArgumentException("Champ animaux requis à la création");
        Adresse entity = new Adresse();
        entity.setRue(request.rue());
        entity.setCodePostal(request.codePostal());
        entity.setVille(request.ville());
        entity.setTypeLogement(request.typeLogement());
        if (request.surfaceM2() != null) entity.setSurfaceM2(request.surfaceM2());
        if (request.nbPieces() != null) entity.setNbPieces(request.nbPieces());
        if (request.animaux() != null) entity.setAnimaux(request.animaux());
        entity.setConsignesAcces(request.consignesAcces());
        return entity;
    }

    /** PATCH : les primitives facultatives sont transmises séparément au service. */
    public Adresse toModifications(EditionAdresseRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Adresse entity = new Adresse();
        entity.setRue(request.rue());
        entity.setCodePostal(request.codePostal());
        entity.setVille(request.ville());
        entity.setTypeLogement(request.typeLogement());
        entity.setConsignesAcces(request.consignesAcces());
        return entity;
    }
}
