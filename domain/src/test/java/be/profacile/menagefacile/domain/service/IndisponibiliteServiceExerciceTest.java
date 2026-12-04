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
class IndisponibiliteServiceExerciceTest {
    private final IndisponibiliteRepository indisponibilites = mock(IndisponibiliteRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final IndisponibiliteService service = new IndisponibiliteServiceImpl(indisponibilites, aides, prestations);

    @Test
    void datesInverseesRefusees() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        var d=new Indisponibilite();
        d.setDateDebut(LocalDate.now().plusDays(3));
        d.setDateFin(LocalDate.now());
        assertThrows(IllegalArgumentException.class,()->service.declarer(d,EMAIL));
        sansEcriture(indisponibilites);
    }
}
