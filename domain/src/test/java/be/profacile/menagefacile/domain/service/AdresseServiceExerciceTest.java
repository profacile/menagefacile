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
class AdresseServiceExerciceTest {
    private final AdresseRepository adresses = mock(AdresseRepository.class);
    private final ClientRepository clients = mock(ClientRepository.class);
    private final AdresseService service = new AdresseServiceImpl(adresses, clients);

    @Test
    void clientNeModifiePasLogementAutrui() {
        var c=client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a=adresse();
        a.setClient(id(new Client(),99));
        when(adresses.findById(1L)).thenReturn(Optional.of(a));
        assertThrows(AccesInterditException.class,()->service.modifier(1L,new Adresse(),null,null,null,EMAIL));
        sansEcriture(adresses);
    }

    @Test
    void patchAbsentConservePrimitivesEtCoordonnees() {
        var c=client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a=adresse();
        a.setClient(c);
        a.setAnimaux(true);
        when(adresses.findById(1L)).thenReturn(Optional.of(a));
        echo(adresses);
        var r=service.modifier(1L,new Adresse(),null,null,null,EMAIL);
        assertEquals(50,r.getSurfaceM2());
        assertEquals(2,r.getNbPieces());
        assertTrue(r.getAnimaux());
        assertEquals("Rue fictive",r.getRue());
    }

    @Test
    void listeAdressesFiltreLeClientConnecte() {
        var c=client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var a=adresse();
        a.setClient(c);
        when(adresses.findByClientId(10L)).thenReturn(List.of(a));
        assertEquals(List.of(a),service.rechercherMesAdresses(EMAIL));
    }

    @Test
    void creationAdresseRattacheLeClientAuthentifie() {
        var c=client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        echo(adresses);
        var d=adresse();
        d.setClient(id(new Client(),99));
        d.setConsignesAcces(null);
        assertSame(c,service.creer(d,EMAIL).getClient());
        avecEcriture(adresses);
    }
}
