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
class AideDomicileServiceExerciceTest {
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final ServiceRepository services = mock(ServiceRepository.class);
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final AideDomicileService service = new AideDomicileServiceImpl(aides, services, zones, prestations);

    @Test
    void planningPersonnelRefuseCompteInconnu() {
        assertThrows(AccesInterditException.class,()->service.consulterMonPlanning(LocalDate.now(),LocalDate.now().plusDays(7),EMAIL));
    }

    @Test
    void rechercheCodePostalInvalideRefusee() {
        assertThrows(IllegalArgumentException.class,()->service.rechercher(1L,"12"));
    }
}
