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
import java.time.Clock;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class DisponibiliteServiceExerciceTest {
    private final DisponibiliteRepository disponibilites = mock(DisponibiliteRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final DisponibiliteService service =
            new DisponibiliteServiceImpl(
                    disponibilites, aides, prestations, Clock.systemDefaultZone());

    @Test
    void plageInverseeRefuseeSansSuppression() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        lenient().when(aides.findForModification((aide()).getId())).thenReturn(Optional.of(aide()));
        var d = new Disponibilite();
        d.setJour(JourSemaine.LUNDI);
        d.setHeureDebut(LocalTime.of(17, 0));
        d.setHeureFin(LocalTime.of(9, 0));
        assertThrows(
                IllegalArgumentException.class,
                () -> service.remplacerMesPlages(List.of(d), EMAIL));
        sansEcriture(disponibilites);
    }
}
