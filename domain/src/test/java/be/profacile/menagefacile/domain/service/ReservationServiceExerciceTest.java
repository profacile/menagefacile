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
import org.mockito.Mockito;

import java.time.*;
import java.time.Clock;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class ReservationServiceExerciceTest {
    private final ReservationRepository reservations = mock(ReservationRepository.class);
    private final ClientRepository clients = mock(ClientRepository.class);
    private final AdresseRepository adresses = mock(AdresseRepository.class);
    private final ServiceRepository services = mock(ServiceRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final ReservationService service =
            new ReservationServiceImpl(
                    reservations,
                    clients,
                    adresses,
                    services,
                    prestations,
                    Clock.systemDefaultZone());

    @Test
    void reservationPonctuelleGenereUnePrestationDemandee() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a = adresse();
        a.setClient(c);
        when(adresses.findById(2L)).thenReturn(Optional.of(a));
        Mockito.lenient().when(adresses.findForModification(2L)).thenReturn(Optional.of(a));
        Mockito.lenient().when(adresses.findForModification(2L)).thenReturn(Optional.of(a));
        var s = serviceMenage();
        when(services.findById(3L)).thenReturn(Optional.of(s));
        echo(reservations);
        var r = service.creer(reservation(), 3L, 2L, EMAIL);
        assertSame(c, r.getClient());
        assertSame(a, r.getAdresse());
        assertEquals(1, r.getPrestations().size());
        assertEquals(StatutPrestation.DEMANDEE, r.getPrestations().getFirst().getStatut());
        assertNull(r.getPrestations().getFirst().getAide());
        avecEcriture(reservations);
    }

    @Test
    void minimumDeuxHeuresObligatoire() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a = adresse();
        a.setClient(c);
        when(adresses.findById(2L)).thenReturn(Optional.of(a));
        Mockito.lenient().when(adresses.findForModification(2L)).thenReturn(Optional.of(a));
        Mockito.lenient().when(adresses.findForModification(2L)).thenReturn(Optional.of(a));
        when(services.findById(3L)).thenReturn(Optional.of(serviceMenage()));
        var d = reservation();
        d.setDureeHeures(1);
        assertThrows(IllegalArgumentException.class, () -> service.creer(d, 3L, 2L, EMAIL));
        sansEcriture(reservations);
        sansEcriture(prestations);
    }

    @Test
    void listeReservationsFiltreLeClientConnecte() {
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(client()));
        var r = reservation();
        when(reservations.findByClientId(10L)).thenReturn(List.of(r));
        assertEquals(List.of(r), service.rechercherMesReservations(EMAIL));
    }
}
