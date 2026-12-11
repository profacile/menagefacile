package be.profacile.menagefacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.repository.*;
import be.profacile.menagefacile.domain.service.*;
import be.profacile.menagefacile.rest.mapper.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@SpringBootTest
class ServicesParcoursTest {
    @Autowired ClientRepository clients;
    @Autowired AideDomicileRepository aides;
    @Autowired AdministrateurRepository admins;
    @Autowired ServiceRepository catalogue;
    @Autowired DisponibiliteRepository plages;
    @Autowired ZoneInterventionRepository zones;
    @Autowired PrestationRepository prestations;
    @Autowired AdresseRepository adresses;
    @Autowired AdresseService adresseService;
    @Autowired ReservationService reservations;
    @Autowired PrestationService service;
    @Autowired IndisponibiliteService absences;
    @Autowired AdministrateurService administration;
    @Autowired AdresseMapper adresseMapper;
    @Autowired AlertePlanningMapper alerteMapper;
    @Autowired PlatformTransactionManager transactions;
    String clientEmail, aideEmail, adminEmail;
    Long aideId, serviceId, adresseId;
    LocalDate date;

    @org.springframework.test.context.DynamicPropertySource
    static void secretDeTest(org.springframework.test.context.DynamicPropertyRegistry properties) {
        byte[] key = new byte[32];
        new java.security.SecureRandom().nextBytes(key);
        String valeur = Base64.getEncoder().encodeToString(key);
        properties.add("menagefacile.acces.cle-base64", () -> valeur);
    }

    @BeforeEach
    void donnees() {
        clientEmail = "client-" + UUID.randomUUID() + "@example.invalid";
        aideEmail = "aide-" + UUID.randomUUID() + "@example.invalid";
        adminEmail = "admin-" + UUID.randomUUID() + "@example.invalid";
        date = LocalDate.now().plusDays(3);
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            Client c = new Client();
                            commun(c, clientEmail, RoleUtilisateur.CLIENT);
                            c.setNom("Client");
                            c.setPrenom("Test");
                            clients.saveAndFlush(c);
                            Administrateur admin = new Administrateur();
                            commun(admin, adminEmail, RoleUtilisateur.ADMINISTRATEUR);
                            admins.saveAndFlush(admin);
                            be.profacile.menagefacile.domain.model.Service s =
                                    new be.profacile.menagefacile.domain.model.Service();
                            s.setLibelle("Ménage-" + UUID.randomUUID());
                            s.setDureeMinHeures(2);
                            s.setTarifIndicatif(BigDecimal.TEN);
                            s = catalogue.saveAndFlush(s);
                            serviceId = s.getId();
                            AideDomicile a = new AideDomicile();
                            commun(a, aideEmail, RoleUtilisateur.AIDE_DOMICILE);
                            a.setNom("Aide");
                            a.setPrenom("Test");
                            a.setStatutCompte(StatutCompte.VALIDEE);
                            a.getServices().add(s);
                            a = aides.saveAndFlush(a);
                            aideId = a.getId();
                            ZoneIntervention z = new ZoneIntervention();
                            z.setCodePostal("1000");
                            z.setAide(a);
                            zones.saveAndFlush(z);
                            Disponibilite plage = new Disponibilite();
                            plage.setAide(a);
                            plage.setJour(JourSemaine.values()[date.getDayOfWeek().getValue() - 1]);
                            plage.setHeureDebut(LocalTime.of(9, 0));
                            plage.setHeureFin(LocalTime.of(18, 0));
                            plages.saveAndFlush(plage);
                        });
        Adresse d = new Adresse();
        d.setRue("Rue fictive");
        d.setVille("Bruxelles");
        d.setCodePostal("1000");
        d.setSurfaceM2(50);
        d.setNbPieces(2);
        d.setTypeLogement(TypeLogement.APPARTEMENT);
        d.setConsignesAcces("Instruction strictement fictive");
        adresseId = adresseService.creer(d, clientEmail).getId();
    }

    void commun(Utilisateur u, String email, RoleUtilisateur role) {
        u.setEmail(email);
        u.setRole(role);
        u.setMotDePasse("fictif-test");
    }

    Prestation demander() {
        Reservation r = new Reservation();
        r.setDateDebut(date);
        r.setCreneau(LocalTime.of(10, 0));
        r.setDureeHeures(2);
        r.setFrequence(Frequence.UNE_FOIS);
        return reservations.creer(r, serviceId, adresseId, clientEmail).getPrestations().getFirst();
    }

    Prestation planifier() {
        var p = demander();
        service.affecter(p.getId(), aideId, adminEmail);
        return service.accepter(p.getId(), aideEmail);
    }

    @Test
    void reservationAffectationAcceptationEtAbsenceHistorisee() {
        var p = planifier();
        assertEquals(StatutPrestation.PLANIFIEE, p.getStatut());
        Indisponibilite i = new Indisponibilite();
        i.setDateDebut(date);
        i.setDateFin(date);
        i.setMotif("Motif fictif");
        absences.declarer(i, aideEmail);
        var alertes = administration.rechercherAlertes(adminEmail);
        assertTrue(
                alertes.stream()
                        .map(alerteMapper::toResponse)
                        .anyMatch(a -> a.prestationId().equals(p.getId())));
        assertTrue(
                alertes.stream()
                        .anyMatch(
                                a ->
                                        a.getPrestation().getId().equals(p.getId())
                                                && a.getType().equals("ABSENCE_AIDE")));
        assertEquals(
                StatutPrestation.PLANIFIEE,
                prestations.findById(p.getId()).orElseThrow().getStatut());
    }

    @Test
    void consignesChiffreesEtVisiblesSeulementAuJourAutorise() {
        var p = planifier();
        String chiffre = adresses.findById(adresseId).orElseThrow().getConsignesAcces();
        assertTrue(chiffre.startsWith("v1:"));
        assertNotEquals("Instruction strictement fictive", chiffre);
        assertThrows(
                AccesInterditException.class,
                () -> service.consulterConsignesAcces(p.getId(), aideEmail));
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            var chargee = prestations.findById(p.getId()).orElseThrow();
                            chargee.setDate(LocalDate.now());
                            prestations.saveAndFlush(chargee);
                        });
        assertEquals(
                "Instruction strictement fictive",
                service.consulterConsignesAcces(p.getId(), aideEmail));
        assertThrows(
                AccesInterditException.class,
                () -> service.consulterConsignesAcces(p.getId(), clientEmail));
        assertEquals(
                adresseId,
                adresseMapper
                        .toResponse(adresseService.rechercherMesAdresses(clientEmail).getFirst())
                        .id());
    }

    @Test
    void deuxPassagesQuiSeChevauchentNePeuventPasEtrePlanifies() {
        planifier();
        var deuxieme = demander();
        assertThrows(
                ConflitMetierException.class,
                () -> service.affecter(deuxieme.getId(), aideId, adminEmail));
    }

    @Test
    void refusConserveLaDemandeEtAlerteAdministration() {
        var p = demander();
        service.affecter(p.getId(), aideId, adminEmail);
        service.refuser(p.getId(), aideEmail);
        var relue = prestations.findById(p.getId()).orElseThrow();
        assertEquals(StatutPrestation.DEMANDEE, relue.getStatut());
        assertNull(relue.getAide());
        assertTrue(
                administration.rechercherAlertes(adminEmail).stream()
                        .anyMatch(
                                a ->
                                        a.getPrestation().getId().equals(p.getId())
                                                && a.getType().equals("REFUS_DEMANDE")));
    }

    @Test
    void annulationConserveLaReservationEtLEtatTerminal() {
        var p = planifier();
        service.annuler(p.getId(), clientEmail);
        assertEquals(
                StatutPrestation.ANNULEE,
                prestations.findById(p.getId()).orElseThrow().getStatut());
        assertThrows(ConflitMetierException.class, () -> service.annuler(p.getId(), clientEmail));
    }

    @Test
    void recurrenceBimensuelleGenereTroisMoisSansAffectationImplicite() {
        Reservation r = new Reservation();
        r.setDateDebut(date);
        r.setCreneau(LocalTime.of(10, 0));
        r.setDureeHeures(2);
        r.setFrequence(Frequence.BIMENSUELLE);
        var cree = reservations.creer(r, serviceId, adresseId, clientEmail);
        var occurrences = cree.getPrestations();
        assertTrue(occurrences.size() >= 6);
        assertTrue(occurrences.size() <= 7);
        for (int i = 0; i < occurrences.size(); i++) {
            var p = occurrences.get(i);
            assertEquals(date.plusWeeks(i * 2L), p.getDate());
            assertTrue(p.getDate().isBefore(date.plusMonths(3)));
            assertNull(p.getAide());
            assertEquals(StatutPrestation.DEMANDEE, p.getStatut());
        }
    }

    @Test
    void deuxAffectationsConcurrentesNePlanifientPasLeMemeCreneau() throws Exception {
        var a = demander();
        var b = demander();
        var depart = new java.util.concurrent.CountDownLatch(1);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var premier = pool.submit(() -> planifierConcurremment(a.getId(), depart));
            var second = pool.submit(() -> planifierConcurremment(b.getId(), depart));
            depart.countDown();
            assertEquals(
                    1,
                    premier.get(20, java.util.concurrent.TimeUnit.SECONDS)
                            + second.get(20, java.util.concurrent.TimeUnit.SECONDS));
        }
    }

    int planifierConcurremment(Long id, java.util.concurrent.CountDownLatch depart)
            throws InterruptedException {
        depart.await();
        try {
            service.affecter(id, aideId, adminEmail);
            service.accepter(id, aideEmail);
            return 1;
        } catch (ConflitMetierException attendu) {
            return 0;
        }
    }
}
