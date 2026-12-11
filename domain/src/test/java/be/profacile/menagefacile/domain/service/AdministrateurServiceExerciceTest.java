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
class AdministrateurServiceExerciceTest {
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final AdministrateurService service =
            new AdministrateurServiceImpl(
                    administrateurs,
                    aides,
                    mock(
                            be.profacile.menagefacile.domain.repository.AlertePlanningRepository
                                    .class));

    @Test
    void validationCompteEnAttente() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        var a = aide();
        a.setStatutCompte(StatutCompte.EN_ATTENTE);
        when(aides.findById(10L)).thenReturn(Optional.of(a));
        org.mockito.Mockito.lenient()
                .when(aides.findForModification(10L))
                .thenReturn(Optional.of(a));
        echo(aides);
        assertEquals(StatutCompte.VALIDEE, service.validerAide(10L, EMAIL).getStatutCompte());
        avecEcriture(aides);
    }

    @Test
    void validationNonAdminRefusee() {
        assertThrows(AccesInterditException.class, () -> service.validerAide(10L, EMAIL));
        sansEcriture(aides);
    }
}
