package be.profacile.menagefacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class AdresseMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new EditionAdresseRequest(
                        "Exemple",
                        "1000",
                        "Exemple",
                        be.profacile.menagefacile.domain.model.TypeLogement.values()[0],
                        2,
                        2,
                        true,
                        "Exemple");
        var entity = new AdresseMapper().toEntity(request);
        assertEquals(request.codePostal(), entity.getCodePostal());
        assertEquals(request.ville(), entity.getVille());
        assertEquals(request.typeLogement(), entity.getTypeLogement());
        assertEquals(request.surfaceM2(), entity.getSurfaceM2());
        assertEquals(request.nbPieces(), entity.getNbPieces());
        assertEquals(request.animaux(), entity.getAnimaux());
        assertEquals(request.consignesAcces(), entity.getConsignesAcces());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.rue(), entity.getRue());
        assertNull(entity.getClient(), "client est fixé ou chargé par le service");
    }

    @Test
    void patchVideNeFabriquePasDeValeursDeRemplacement() {
        var r = new EditionAdresseRequest(null, null, null, null, null, null, null, null);
        var e = new AdresseMapper().toModifications(r);
        assertNull(e.getRue());
        assertNull(e.getCodePostal());
        assertNull(e.getVille());
    }

    @Test
    void creationSansChampAnimauxRefusee() {
        var r =
                new EditionAdresseRequest(
                        "Rue fictive",
                        "1000",
                        "Ville",
                        be.profacile.menagefacile.domain.model.TypeLogement.values()[0],
                        50,
                        2,
                        null,
                        null);
        assertThrows(IllegalArgumentException.class, () -> new AdresseMapper().toEntity(r));
    }
}
