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

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class ServiceServiceExerciceTest {
    private final ServiceRepository services = mock(ServiceRepository.class);
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final ServiceService service = new ServiceServiceImpl(services, administrateurs);

    @Test
    void adminSeulPeutCreerService() {
        assertThrows(
                AccesInterditException.class,
                () -> service.creer(new be.profacile.menagefacile.domain.model.Service(), EMAIL));
        sansEcriture(services);
    }

    @Test
    void dureeNulleRefusee() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        var d = new be.profacile.menagefacile.domain.model.Service();
        d.setLibelle("Ménage");
        d.setTarifIndicatif(BigDecimal.TEN);
        d.setDureeMinHeures(0);
        assertThrows(IllegalArgumentException.class, () -> service.creer(d, EMAIL));
        sansEcriture(services);
    }

    @Test
    void cataloguePublic() {
        var s = serviceMenage();
        when(services.findAll()).thenReturn(List.of(s));
        assertEquals(List.of(s), service.rechercher());
    }
}
