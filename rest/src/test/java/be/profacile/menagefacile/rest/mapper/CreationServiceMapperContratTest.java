package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreationServiceMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationServiceRequest("Exemple", new java.math.BigDecimal("25.00"), 2);
        var entity = new CreationServiceMapper().toEntity(request);
        assertEquals(request.tarifIndicatif(), entity.getTarifIndicatif());
        assertEquals(request.dureeMinHeures(), entity.getDureeMinHeures());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.libelle(), entity.getLibelle());
    }
}
