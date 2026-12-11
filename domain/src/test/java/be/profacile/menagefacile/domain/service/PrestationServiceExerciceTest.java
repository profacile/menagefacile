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
class PrestationServiceExerciceTest {
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final ReservationRepository reservations = mock(ReservationRepository.class);
    private final ClientRepository clients = mock(ClientRepository.class);
    private final AideDomicileRepository aides = mock(AideDomicileRepository.class);
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final DisponibiliteRepository disponibilites = mock(DisponibiliteRepository.class);
    private final IndisponibiliteRepository indisponibilites =
            mock(IndisponibiliteRepository.class);
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final PrestationService service =
            new PrestationServiceImpl(
                    prestations,
                    reservations,
                    clients,
                    aides,
                    administrateurs,
                    disponibilites,
                    indisponibilites,
                    zones,
                    mock(be.profacile.menagefacile.domain.security.ChiffrementAcces.class),
                    mock(
                            be.profacile.menagefacile.domain.repository.AlertePlanningRepository
                                    .class));

    @Test
    void annulationDouzeHeuresAvantEstTardive() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var p = prestation();
        p.getReservation().setClient(c);
        var futur = LocalDateTime.now().plusHours(12);
        p.setDate(futur.toLocalDate());
        p.setHeureDebutPrevue(futur.toLocalTime());
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        echo(prestations);
        var r = service.annuler(1L, EMAIL);
        assertEquals(StatutPrestation.ANNULEE, r.getStatut());
        assertTrue(r.getAnnulationTardive());
    }

    @Test
    void evaluationAvantRealisationInterdite() {
        var c = client();
        when(clients.findByEmail(EMAIL)).thenReturn(Optional.of(c));
        var p = prestation();
        p.getReservation().setClient(c);
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(ConflitMetierException.class, () -> service.evaluer(1L, 5, "Bien", EMAIL));
        sansEcriture(prestations);
    }

    @Test
    void pointageDebutDuJourPasseEnCours() {
        var a = aide();
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(a));
        lenient().when(aides.findForModification((a).getId())).thenReturn(Optional.of(a));
        var p = prestation();
        p.setAide(a);
        p.setDate(LocalDate.now());
        p.setStatut(StatutPrestation.PLANIFIEE);
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        echo(prestations);
        var r = service.pointerDebut(1L, EMAIL);
        assertEquals(StatutPrestation.EN_COURS, r.getStatut());
        assertNotNull(r.getHeureDebutReelle());
    }

    @Test
    void pointageUneAutreAideInterdit() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        lenient().when(aides.findForModification((aide()).getId())).thenReturn(Optional.of(aide()));
        var p = prestation();
        p.setAide(id(new AideDomicile(), 99));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(AccesInterditException.class, () -> service.pointerDebut(1L, EMAIL));
        sansEcriture(prestations);
    }

    @Test
    void pointageFinEnregistreFinApresDebut() {
        var a = aide();
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(a));
        lenient().when(aides.findForModification((a).getId())).thenReturn(Optional.of(a));
        var p = prestation();
        p.setAide(a);
        p.setDate(LocalDate.now());
        p.setStatut(StatutPrestation.EN_COURS);
        p.setHeureDebutReelle(LocalDateTime.now().minusHours(1));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        echo(prestations);
        var r = service.pointerFin(1L, EMAIL);
        assertEquals(StatutPrestation.REALISEE, r.getStatut());
        assertTrue(r.getHeureFinReelle().isAfter(r.getHeureDebutReelle()));
    }

    @Test
    void suiviPrestationsCompteInconnuRefuse() {
        assertThrows(AccesInterditException.class, () -> service.rechercherMesPrestations(EMAIL));
    }

    @Test
    void affectationReserveeAdministration() {
        assertThrows(AccesInterditException.class, () -> service.affecter(1L, 10L, EMAIL));
        sansEcriture(prestations);
    }

    @Test
    void acceptationReserveeAideAffectee() {
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(aide()));
        lenient().when(aides.findForModification((aide()).getId())).thenReturn(Optional.of(aide()));
        var p = prestation();
        p.setAide(id(new AideDomicile(), 99));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(AccesInterditException.class, () -> service.accepter(1L, EMAIL));
        sansEcriture(prestations);
    }

    @Test
    void refusConserveDemandePourAutreProposition() {
        var a = aide();
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(a));
        lenient().when(aides.findForModification((a).getId())).thenReturn(Optional.of(a));
        var p = prestation();
        p.setAide(a);
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        echo(prestations);
        var r = service.refuser(1L, EMAIL);
        assertEquals(StatutPrestation.DEMANDEE, r.getStatut());
        assertNull(r.getAide());
    }

    @Test
    void consignesPasAccessiblesAvantJourPrevu() {
        var a = aide();
        when(aides.findByEmail(EMAIL)).thenReturn(Optional.of(a));
        lenient().when(aides.findForModification((a).getId())).thenReturn(Optional.of(a));
        var p = prestation();
        p.setAide(a);
        p.setDate(LocalDate.now().plusDays(2));
        p.setStatut(StatutPrestation.PLANIFIEE);
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(
                AccesInterditException.class, () -> service.consulterConsignesAcces(1L, EMAIL));
    }
}
