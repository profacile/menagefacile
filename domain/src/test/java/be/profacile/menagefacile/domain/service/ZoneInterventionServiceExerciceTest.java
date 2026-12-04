package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import be.profacile.menagefacile.domain.repository.*;
import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.service.impl.*;
import static be.profacile.menagefacile.domain.support.ExerciceFixtures.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

/** Contrat exécutable : lancer avec -Pexercices-services. Rouge tant que les TODO manquent. */
@Tag("exercice-services")
class ZoneInterventionServiceExerciceTest {
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final ZoneInterventionService service = new ZoneInterventionServiceImpl(zones, aides);

    @Test
    void codePostalInvalideRefuse() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        assertThrows(IllegalArgumentException.class,()->service.ajouterMaZone("1",EMAIL));
        sansEcriture(zones);
    }

    @Test
    void listeZonesCompteInconnuRefusee() {
        assertThrows(AccesInterditException.class,()->service.rechercherMesZones(EMAIL));
        verifyNoInteractions(zones);
    }
}
