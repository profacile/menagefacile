package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EditionAdresseMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new EditionAdresseRequest("Exemple", "1000", "Exemple", be.profacile.menagefacile.domain.model.TypeLogement.values()[0], 2, 2, true, "Exemple");
        var entity = new EditionAdresseMapper().toEntity(request);
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.rue(), entity.getRue());
        assertNull(entity.getClient(), "client est fixé ou chargé par le service");
    }

    @Test
    void patchVideNeFabriquePasDeValeursDeRemplacement() {
        var r = new EditionAdresseRequest(null, null, null, null, null, null, null, null);
        var e = new EditionAdresseMapper().toModifications(r);
        assertNull(e.getRue());
        assertNull(e.getCodePostal());
        assertNull(e.getVille());
    }
}
