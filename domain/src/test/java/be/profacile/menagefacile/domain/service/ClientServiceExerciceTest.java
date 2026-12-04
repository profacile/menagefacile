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
class ClientServiceExerciceTest {
    private final ClientRepository clients = mock(ClientRepository.class);
    private final ClientService service = new ClientServiceImpl(clients);

    @Test
    void profilClientDepuisSession() {
        var c=client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        assertSame(c,service.consulterMonProfil(EMAIL));
    }

    @Test
    void compteNonClientRefuse() {
        assertThrows(AccesInterditException.class,()->service.consulterMonProfil(EMAIL));
    }
}
