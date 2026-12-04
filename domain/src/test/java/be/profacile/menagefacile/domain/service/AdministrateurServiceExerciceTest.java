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
class AdministrateurServiceExerciceTest {
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final AdministrateurService service = new AdministrateurServiceImpl(administrateurs, aides);

    @Test
    void validationCompteEnAttente() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        var a=aide();
        a.setStatutCompte(StatutCompte.EN_ATTENTE);
        when(aides.findById(10L)).thenReturn(Optional.of(a));
        echo(aides);
        assertEquals(StatutCompte.VALIDEE,service.validerAide(10L,EMAIL).getStatutCompte());
        avecEcriture(aides);
    }

    @Test
    void validationNonAdminRefusee() {
        assertThrows(AccesInterditException.class,()->service.validerAide(10L,EMAIL));
        sansEcriture(aides);
    }
}
