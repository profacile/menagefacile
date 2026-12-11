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
class UtilisateurServiceExerciceTest {
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final UtilisateurService service = new UtilisateurServiceImpl(utilisateurs);

    @Test
    void compteAbsentRefuse() {
        assertThrows(AccesInterditException.class, () -> service.consulterCompteConnecte(EMAIL));
    }
}
