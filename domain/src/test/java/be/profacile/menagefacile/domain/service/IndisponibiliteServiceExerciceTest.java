package be.profacile.menagefacile.domain.service;

import static be.profacile.menagefacile.domain.support.ExerciceFixtures.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.repository.*;
import be.profacile.menagefacile.domain.service.impl.*;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class IndisponibiliteServiceExerciceTest {
    private final IndisponibiliteRepository indisponibilites =
            mock(IndisponibiliteRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final IndisponibiliteService service =
            new IndisponibiliteServiceImpl(
                    indisponibilites,
                    aides,
                    prestations,
                    mock(
                            be.profacile.menagefacile.domain.repository.AlertePlanningRepository
                                    .class));

    @Test
    void datesInverseesRefusees() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        lenient().when(aides.findForModification((aide()).getId())).thenReturn(Optional.of(aide()));
        var d = new Indisponibilite();
        d.setDateDebut(LocalDate.now().plusDays(3));
        d.setDateFin(LocalDate.now());
        assertThrows(IllegalArgumentException.class, () -> service.declarer(d, EMAIL));
        sansEcriture(indisponibilites);
    }
}
