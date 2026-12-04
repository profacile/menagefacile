package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.rest.dto.request.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreationReservationMapperContratTest {

    @Test
    void leMappingConserveLaSaisieSansCreerIdentiteNiDroits() {
        var request = new CreationReservationRequest(10L, 10L, java.time.LocalDate.now().plusDays(3), java.time.LocalTime.of(9,0), 2, be.profacile.menagefacile.domain.model.Frequence.values()[0], true, "Exemple");
        var entity = new CreationReservationMapper().toEntity(request);
        assertNull(entity.getId(), "L’identifiant appartient à la persistance, pas au JSON");
        assertEquals(request.dateDebut(), entity.getDateDebut());
        assertNull(entity.getClient(), "client est fixé ou chargé par le service");
    }
}
