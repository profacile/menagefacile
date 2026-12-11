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
class AdresseServiceExerciceTest {
    private final AdresseRepository adresses = mock(AdresseRepository.class);
    private final ClientRepository clients = mock(ClientRepository.class);
    private final AdresseService service =
            new AdresseServiceImpl(
                    adresses,
                    clients,
                    mock(be.profacile.menagefacile.domain.security.ChiffrementAcces.class));

    @Test
    void clientNeModifiePasLogementAutrui() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a = adresse();
        a.setClient(id(new Client(), 99));
        when(adresses.findById(1L)).thenReturn(Optional.of(a));
        org.mockito.Mockito.lenient()
                .when(adresses.findForModification(1L))
                .thenReturn(Optional.of(a));
        org.mockito.Mockito.lenient()
                .when(adresses.findForModification(1L))
                .thenReturn(Optional.of(a));
        assertThrows(
                AccesInterditException.class,
                () -> service.modifier(1L, new Adresse(), null, null, null, EMAIL));
        sansEcriture(adresses);
    }

    @Test
    void patchAbsentConservePrimitivesEtCoordonnees() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a = adresse();
        a.setClient(c);
        a.setAnimaux(true);
        when(adresses.findById(1L)).thenReturn(Optional.of(a));
        org.mockito.Mockito.lenient()
                .when(adresses.findForModification(1L))
                .thenReturn(Optional.of(a));
        org.mockito.Mockito.lenient()
                .when(adresses.findForModification(1L))
                .thenReturn(Optional.of(a));
        echo(adresses);
        var r = service.modifier(1L, new Adresse(), null, null, null, EMAIL);
        assertEquals(50, r.getSurfaceM2());
        assertEquals(2, r.getNbPieces());
        assertTrue(r.getAnimaux());
        assertEquals("Rue fictive", r.getRue());
    }

    @Test
    void listeAdressesFiltreLeClientConnecte() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a = adresse();
        a.setClient(c);
        when(adresses.findByClientId(10L)).thenReturn(List.of(a));
        assertEquals(List.of(a), service.rechercherMesAdresses(EMAIL));
    }

    @Test
    void creationAdresseRattacheLeClientAuthentifie() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        echo(adresses);
        var d = adresse();
        d.setClient(id(new Client(), 99));
        d.setConsignesAcces(null);
        assertSame(c, service.creer(d, EMAIL).getClient());
        avecEcriture(adresses);
    }
}
