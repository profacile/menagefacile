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
class ZoneInterventionServiceExerciceTest {
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final ZoneInterventionService service = new ZoneInterventionServiceImpl(zones, aides);

    @Test
    void codePostalInvalideRefuse() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        lenient().when(aides.findForModification((aide()).getId())).thenReturn(Optional.of(aide()));
        assertThrows(IllegalArgumentException.class, () -> service.ajouterMaZone("1", EMAIL));
        sansEcriture(zones);
    }

    @Test
    void listeZonesCompteInconnuRefusee() {
        assertThrows(AccesInterditException.class, () -> service.rechercherMesZones(EMAIL));
        verifyNoInteractions(zones);
    }
}
