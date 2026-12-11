package be.profacile.menagefacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class ServiceMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationServiceRequest("Exemple", new java.math.BigDecimal("25.00"), 2);
        var entity = new ServiceMapper().toEntity(request);
        assertEquals(request.tarifIndicatif(), entity.getTarifIndicatif());
        assertEquals(request.dureeMinHeures(), entity.getDureeMinHeures());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.libelle(), entity.getLibelle());
    }
}
