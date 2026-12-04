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
class DisponibiliteServiceExerciceTest {
    private final DisponibiliteRepository disponibilites = mock(DisponibiliteRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final DisponibiliteService service = new DisponibiliteServiceImpl(disponibilites, aides, prestations);

    @Test
    void plageInverseeRefuseeSansSuppression() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        var d=new Disponibilite();
        d.setJour(JourSemaine.LUNDI);
        d.setHeureDebut(LocalTime.of(17,0));
        d.setHeureFin(LocalTime.of(9,0));
        assertThrows(IllegalArgumentException.class,()->service.remplacerMesPlages(List.of(d),EMAIL));
        sansEcriture(disponibilites);
    }
}
