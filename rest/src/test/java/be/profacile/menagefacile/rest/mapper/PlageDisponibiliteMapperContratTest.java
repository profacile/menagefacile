package be.profacile.menagefacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.rest.dto.request.*;

import org.junit.jupiter.api.Test;

class DisponibiliteMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request =
                new PlageDisponibiliteRequest(
                        be.profacile.menagefacile.domain.model.JourSemaine.values()[0],
                        java.time.LocalTime.of(9, 0),
                        java.time.LocalTime.of(17, 0));
        var entity = new DisponibiliteMapper().toEntity(request);
        assertEquals(request.heureDebut(), entity.getHeureDebut());
        assertEquals(request.heureFin(), entity.getHeureFin());
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.jour(), entity.getJour());
        assertNull(entity.getAide(), "aide est fixé ou chargé par le service");
    }
}
