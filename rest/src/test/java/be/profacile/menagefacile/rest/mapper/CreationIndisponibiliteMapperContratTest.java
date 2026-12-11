package be.profacile.menagefacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class IndisponibiliteMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new CreationIndisponibiliteRequest(
                        java.time.LocalDate.now().plusDays(3),
                        java.time.LocalDate.now().plusDays(3),
                        "Exemple");
        var entity = new IndisponibiliteMapper().toEntity(request);
        assertEquals(request.dateFin(), entity.getDateFin());
        assertEquals(request.motif(), entity.getMotif());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.dateDebut(), entity.getDateDebut());
        assertNull(entity.getAide(), "aide est fixé ou chargé par le service");
    }
}
