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
class ClientServiceExerciceTest {
    private final ClientRepository clients = mock(ClientRepository.class);
    private final ClientService service = new ClientServiceImpl(clients);

    @Test
    void profilClientDepuisSession() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        assertSame(c, service.consulterMonProfil(EMAIL));
    }

    @Test
    void compteNonClientRefuse() {
        assertThrows(AccesInterditException.class, () -> service.consulterMonProfil(EMAIL));
    }
}
