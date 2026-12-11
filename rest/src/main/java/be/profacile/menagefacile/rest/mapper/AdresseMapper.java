package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Adresse;
import be.profacile.menagefacile.rest.dto.request.EditionAdresseRequest;
import be.profacile.menagefacile.rest.dto.response.AdresseResponse;

import org.springframework.stereotype.Component;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class AdresseMapper {

    public Adresse toEntity(EditionAdresseRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        // À la création, ne pas transformer une absence en false ; le PATCH utilise
        // toModifications.
        if (request.animaux() == null)
            throw new IllegalArgumentException("Champ animaux requis à la création");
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

    public AdresseResponse toResponse(Adresse entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new AdresseResponse(
                entity.getId(),
                entity.getRue(),
                entity.getCodePostal(),
                entity.getVille(),
                entity.getTypeLogement(),
                entity.getSurfaceM2(),
                entity.getNbPieces(),
                entity.getAnimaux());
    }
}
