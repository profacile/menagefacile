package be.profacile.menagefacile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.repository.*;
import be.profacile.menagefacile.domain.security.ChiffrementAcces;
import be.profacile.menagefacile.domain.service.InitialisationLocaleService;
import be.profacile.menagefacile.local.JwtLocalConfiguration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.*;
import java.util.*;

/** Aucun @Transactional de test : vraies requêtes, logins, commits et sérialisation hors OSIV. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Import(MenageFacileApiTest.TempsTest.class)
class MenageFacileApiTest {
    private static final String PASSWORD = UUID.randomUUID().toString();

    static class HorlogeTest extends Clock {
        Instant maintenant = Instant.parse("2026-12-14T08:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneId.of("Europe/Brussels");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(maintenant, zone);
        }

        @Override
        public Instant instant() {
            return maintenant;
        }

        void avancer(Duration duree) {
            maintenant = maintenant.plus(duree);
        }
    }

    @TestConfiguration
    static class TempsTest {
        @Bean
        @Primary
        HorlogeTest temps() {
            return new HorlogeTest();
        }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry r) {
        r.add("menagefacile.demo.password", () -> PASSWORD);
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:menage-api;DB_CLOSE_DELAY=-1");
    }

    @Autowired MockMvc mvc;
    @Autowired HorlogeTest temps;
    @Autowired InitialisationLocaleService initialisation;
    @Autowired PasswordEncoder passwords;
    @Autowired JwtEncoder encoder;
    @Autowired JwtDecoder decoder;
    @Autowired ChiffrementAcces chiffrement;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired AideDomicileRepository aides;
    @Autowired AdministrateurRepository admins;
    @Autowired ClientRepository clients;
    @Autowired AdresseRepository adresses;
    @Autowired ReservationRepository reservations;
    @Autowired PrestationRepository prestations;
    @Autowired AlertePlanningRepository alertes;
    @Autowired ServiceRepository catalogue;
    @Autowired DisponibiliteRepository plages;
    @Autowired IndisponibiliteRepository absences;
    @Autowired PlatformTransactionManager transactions;
    final ObjectMapper json = new ObjectMapper();
    String admin, client, aide;
    long aideId, serviceId, adresseId;
    LocalDate jour;

    @BeforeEach
    void donnees() throws Exception {
        alertes.deleteAll();
        prestations.deleteAll();
        reservations.deleteAll();
        adresses.deleteAll();
        aides.deleteAll();
        clients.deleteAll();
        admins.deleteAll();
        catalogue.deleteAll();
        temps.maintenant = Instant.parse("2026-12-14T08:00:00Z");
        jour = LocalDate.now(temps);
        initialisation.initialiser(passwords.encode(PASSWORD));
        admin = login("admin@example.invalid");
        client = login("client@example.invalid");
        aide = login("aide@example.invalid");
        aideId = utilisateurs.findByEmail("aide@example.invalid").orElseThrow().getId();
        serviceId = catalogue.findAll().getFirst().getId();
        adresseId = execute(post("/api/adresses"), adresseJson(), client, 201).get("id").asLong();
    }

    JsonNode execute(
            MockHttpServletRequestBuilder request, String payload, String token, int attendu)
            throws Exception {
        if (payload != null) request.contentType(MediaType.APPLICATION_JSON).content(payload);
        if (token != null) request.header("Authorization", token);
        var r = mvc.perform(request).andExpect(status().is(attendu)).andReturn().getResponse();
        return r.getContentAsString().isBlank()
                ? json.readTree("null")
                : json.readTree(r.getContentAsString());
    }

    String login(String email) throws Exception {
        return "Bearer "
                + execute(
                                post("/api/auth/login"),
                                "{\"email\":\"" + email + "\",\"motDePasse\":\"" + PASSWORD + "\"}",
                                null,
                                200)
                        .get("accessToken")
                        .asString();
    }

    String adresseJson() {
        return """
        {"rue":"Rue fictive 1","codePostal":"1000","ville":"Bruxelles","typeLogement":"APPARTEMENT",
        "surfaceM2":50,"nbPieces":3,"animaux":true,"consignesAcces":"Instruction strictement fictive"}
        """;
    }

    String reservationJson(LocalDate date, String heure, String frequence) {
        return """
        {"serviceId":%d,"adresseId":%d,"dateDebut":"%s","creneau":"%s","dureeHeures":2,"frequence":"%s","memeAide":true}
        """
                .formatted(serviceId, adresseId, date, heure, frequence);
    }

    long reserver(LocalDate date, String heure) throws Exception {
        long reservationId =
                execute(
                                post("/api/reservations"),
                                reservationJson(date, heure, "UNE_FOIS"),
                                client,
                                201)
                        .get("id")
                        .asLong();
        var passages = execute(get("/api/mes-prestations"), null, client, 200);
        for (JsonNode p : passages)
            if (p.get("reservationId").asLong() == reservationId) return p.get("id").asLong();
        throw new AssertionError("Passage absent");
    }

    void affecter(long id) throws Exception {
        execute(
                post("/api/prestations/" + id + "/affectation"),
                "{\"aideId\":" + aideId + "}",
                admin,
                200);
    }

    void planifier(long id) throws Exception {
        affecter(id);
        execute(post("/api/prestations/" + id + "/acceptation"), null, aide, 200);
    }

    @Test
    void loginTroisRolesEtAucunHashEnReponse() throws Exception {
        for (var entry :
                Map.of(admin, "ADMINISTRATEUR", client, "CLIENT", aide, "AIDE_DOMICILE")
                        .entrySet()) {
            var r = execute(get("/api/mon-compte"), null, entry.getKey(), 200);
            assertEquals(entry.getValue(), r.get("role").asString());
            assertFalse(r.has("motDePasse"));
            var jwt = decoder.decode(entry.getKey().substring(7));
            assertEquals(
                    900, jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
        }
        assertTrue(
                utilisateurs.findAll().stream().allMatch(u -> u.getMotDePasse().startsWith("$2")));
        initialisation.initialiser(passwords.encode(PASSWORD));
        assertEquals(3, utilisateurs.count());
        execute(get("/api/mon-profil"), null, client, 200);
        execute(get("/api/mon-profil"), null, aide, 403);
    }

    @Test
    void cataloguePublicEtRechercheAidesPrivee() throws Exception {
        execute(get("/api/services"), null, null, 200);
        execute(
                post("/api/services"),
                "{\"libelle\":\"Service test\",\"tarifIndicatif\":30,\"dureeMinHeures\":2}",
                client,
                403);
        execute(
                post("/api/services"),
                "{\"libelle\":\"Service test\",\"tarifIndicatif\":30,\"dureeMinHeures\":2}",
                admin,
                201);
        execute(
                get("/api/aides").param("serviceId", "" + serviceId).param("codePostal", "1000"),
                null,
                null,
                401);
        var r =
                execute(
                        get("/api/aides")
                                .param("serviceId", "" + serviceId)
                                .param("codePostal", "1000"),
                        null,
                        client,
                        200);
        assertEquals(aideId, r.get(0).get("id").asLong());
        assertFalse(r.get(0).has("email"));
        execute(get("/api/aides"), null, client, 400);
        execute(
                get("/api/aides").param("serviceId", "" + serviceId).param("codePostal", "abc"),
                null,
                client,
                400);
    }

    @Test
    void adresseChiffreePatchConservePrimitivesEtAucuneFuite() throws Exception {
        var stocke = adresses.findById(adresseId).orElseThrow().getConsignesAcces();
        assertTrue(stocke.startsWith("v1:"));
        assertFalse(stocke.contains("Instruction"));
        assertEquals("Instruction strictement fictive", chiffrement.dechiffrer(stocke));
        var r =
                execute(
                        patch("/api/adresses/" + adresseId),
                        "{\"ville\":\"Autre ville\"}",
                        client,
                        200);
        assertEquals(50, r.get("surfaceM2").asInt());
        assertTrue(r.get("animaux").asBoolean());
        assertFalse(r.has("consignesAcces"));
        assertEquals(stocke, adresses.findById(adresseId).orElseThrow().getConsignesAcces());
        assertFalse(
                execute(get("/api/adresses"), null, client, 200).toString().contains("consignes"));
        execute(patch("/api/adresses/" + adresseId), "{\"surfaceM2\":0}", client, 400);
        execute(patch("/api/adresses/" + adresseId), "{\"clientId\":999}", client, 400);
        execute(post("/api/adresses"), adresseJson(), aide, 403);
    }

    @Test
    void parcoursCompletReservationPointageEvaluation() throws Exception {
        long id = reserver(jour, "10:00");
        affecter(id);
        execute(post("/api/prestations/" + id + "/acceptation"), null, client, 403);
        execute(post("/api/prestations/" + id + "/acceptation"), null, aide, 200);
        mvc.perform(get("/api/prestations/" + id + "/consignes").header("Authorization", aide))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.consignes").value("Instruction strictement fictive"));
        temps.avancer(Duration.ofHours(1));
        execute(post("/api/prestations/" + id + "/debut"), null, aide, 200);
        temps.avancer(Duration.ofHours(2));
        assertEquals(
                "REALISEE",
                execute(post("/api/prestations/" + id + "/fin"), null, aide, 200)
                        .get("statut")
                        .asString());
        execute(
                post("/api/prestations/" + id + "/evaluation"),
                "{\"note\":5,\"commentaire\":\"Fictif\"}",
                client,
                200);
        assertEquals(5, prestations.findById(id).orElseThrow().getNoteEvaluation());
        execute(post("/api/prestations/" + id + "/evaluation"), "{\"note\":4}", client, 409);
        execute(post("/api/prestations/" + id + "/annulation"), null, client, 409);
        execute(get("/api/prestations/" + id + "/consignes"), null, aide, 403);
    }

    @Test
    void consignesInterditesAvantAffectationAvantJourJEtAuxAutresRoles() throws Exception {
        long id = reserver(jour.plusDays(1), "10:00");
        execute(get("/api/prestations/" + id + "/consignes"), null, aide, 403);
        planifier(id);
        for (String acteur : List.of(client, admin, aide))
            execute(get("/api/prestations/" + id + "/consignes"), null, acteur, 403);
        execute(get("/api/prestations/" + id + "/consignes"), null, null, 401);
        execute(post("/api/prestations/" + id + "/debut"), null, aide, 409);
        var liste =
                execute(
                        get("/api/mon-planning")
                                .param("debut", jour.toString())
                                .param("fin", jour.plusDays(2).toString()),
                        null,
                        aide,
                        200);
        assertFalse(liste.toString().contains("Instruction"));
        assertFalse(liste.toString().contains("consignes"));
        assertFalse(
                execute(get("/api/mes-prestations"), null, client, 200)
                        .toString()
                        .contains("consignes"));
        temps.avancer(Duration.ofDays(1));
        execute(get("/api/prestations/" + id + "/consignes"), null, aide, 200);
    }

    @Test
    void autreClientEtAutreAideNeVoientNiNeModifientLeDossier() throws Exception {
        long id = reserver(jour, "10:00");
        planifier(id);
        Client c = new Client();
        c.setEmail("autre-client@example.invalid");
        c.setMotDePasse(passwords.encode(PASSWORD));
        c.setRole(RoleUtilisateur.CLIENT);
        c.setNom("Autre");
        c.setPrenom("Client");
        clients.saveAndFlush(c);
        AideDomicile a = new AideDomicile();
        a.setEmail("autre-aide@example.invalid");
        a.setMotDePasse(passwords.encode(PASSWORD));
        a.setRole(RoleUtilisateur.AIDE_DOMICILE);
        a.setNom("Autre");
        a.setPrenom("Aide");
        a.setStatutCompte(StatutCompte.VALIDEE);
        aides.saveAndFlush(a);
        String autreClient = login(c.getEmail()), autreAide = login(a.getEmail());
        assertTrue(execute(get("/api/adresses"), null, autreClient, 200).isEmpty());
        assertTrue(execute(get("/api/reservations"), null, autreClient, 200).isEmpty());
        assertTrue(execute(get("/api/mes-prestations"), null, autreClient, 200).isEmpty());
        execute(patch("/api/adresses/" + adresseId), "{\"ville\":\"Interdite\"}", autreClient, 403);
        execute(
                post("/api/reservations"),
                reservationJson(jour.plusDays(1), "10:00", "UNE_FOIS"),
                autreClient,
                403);
        execute(post("/api/prestations/" + id + "/annulation"), null, autreClient, 403);
        execute(post("/api/prestations/" + id + "/debut"), null, autreAide, 403);
        execute(get("/api/prestations/" + id + "/consignes"), null, autreAide, 403);
    }

    @Test
    void recurrenceGenereTroisMoisSansAideAutomatique() throws Exception {
        execute(
                post("/api/reservations"),
                reservationJson(jour, "10:00", "BIMENSUELLE"),
                client,
                201);
        var r = execute(get("/api/mes-prestations"), null, client, 200);
        int i = 0;
        for (JsonNode p : r) {
            assertEquals(jour.plusWeeks(2L * i++).toString(), p.get("date").asString());
            assertTrue(LocalDate.parse(p.get("date").asString()).isBefore(jour.plusMonths(3)));
            assertEquals("DEMANDEE", p.get("statut").asString());
            assertTrue(p.get("aideId").isNull());
        }
        assertTrue(i >= 6);
        assertTrue(
                execute(get("/api/reservations"), null, client, 200)
                        .get(0)
                        .get("memeAide")
                        .asBoolean());
    }

    @Test
    void chevauchementRefuseEtCreneauxAdjacentsPermis() throws Exception {
        long p = reserver(jour, "10:00");
        planifier(p);
        long q = reserver(jour, "11:00");
        execute(
                post("/api/prestations/" + q + "/affectation"),
                "{\"aideId\":" + aideId + "}",
                admin,
                409);
        assertNull(prestations.findById(q).orElseThrow().getAide());
        long adjacent = reserver(jour, "12:00");
        planifier(adjacent);
    }

    @Test
    void refusConserveDemandeEtCreeAlerte() throws Exception {
        long id = reserver(jour, "10:00");
        affecter(id);
        execute(post("/api/prestations/" + id + "/refus"), null, aide, 200);
        assertNull(prestations.findById(id).orElseThrow().getAide());
        assertEquals(StatutPrestation.DEMANDEE, prestations.findById(id).orElseThrow().getStatut());
        assertEquals(
                "REFUS_DEMANDE",
                execute(get("/api/alertes-planning"), null, admin, 200)
                        .get(0)
                        .get("type")
                        .asString());
        execute(get("/api/alertes-planning"), null, aide, 403);
    }

    @Test
    void absenceCreeAlerteSansEffacerPlanning() throws Exception {
        long id = reserver(jour.plusDays(1), "10:00");
        planifier(id);
        execute(
                post("/api/mes-indisponibilites"),
                "{\"dateDebut\":\""
                        + jour.plusDays(1)
                        + "\",\"dateFin\":\""
                        + jour.plusDays(1)
                        + "\",\"motif\":\"Fictif\"}",
                aide,
                201);
        assertEquals(
                "ABSENCE_AIDE",
                execute(get("/api/alertes-planning"), null, admin, 200)
                        .get(0)
                        .get("type")
                        .asString());
        assertEquals(
                StatutPrestation.PLANIFIEE, prestations.findById(id).orElseThrow().getStatut());
        execute(
                post("/api/mes-indisponibilites"),
                "{\"dateDebut\":\"2026-12-20\",\"dateFin\":\"2026-12-19\"}",
                aide,
                400);
    }

    @Test
    void disponibilitesInvalideesSansPerdreLesPlagesEtZonesPrivees() throws Exception {
        assertEquals(1, execute(get("/api/mes-zones"), null, aide, 200).size());
        execute(post("/api/mes-zones"), "{\"codePostal\":\"2000\"}", aide, 201);
        execute(get("/api/mes-zones"), null, client, 403);
        for (String body :
                List.of(
                        "{}",
                        "{\"plages\":[null]}",
                        "{\"plages\":[{}]}",
                        "{\"plages\":[{\"jour\":\"LUNDI\",\"heureDebut\":\"18:00\",\"heureFin\":\"09:00\"}]}"))
            execute(put("/api/mes-disponibilites"), body, aide, 400);
        assertEquals(7, plages.findByAideId(aideId).size());
        long id = reserver(jour, "10:00");
        planifier(id);
        execute(put("/api/mes-disponibilites"), "{\"plages\":[]}", aide, 409);
        assertEquals(7, plages.findByAideId(aideId).size());
    }

    @Test
    void validationAideReserveeAdministrateur() throws Exception {
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            var a = aides.findById(aideId).orElseThrow();
                            a.setStatutCompte(StatutCompte.EN_ATTENTE);
                            aides.saveAndFlush(a);
                        });
        execute(post("/api/aides/" + aideId + "/validation"), null, client, 403);
        execute(post("/api/aides/" + aideId + "/validation"), null, admin, 200);
        execute(post("/api/aides/" + aideId + "/validation"), null, admin, 409);
    }

    @Test
    void annulationTardiveEtEvaluationAvantRealisationRefusee() throws Exception {
        long id = reserver(jour.plusDays(1), "10:00");
        execute(post("/api/prestations/" + id + "/evaluation"), "{\"note\":4}", client, 409);
        execute(post("/api/prestations/" + id + "/evaluation"), "{\"note\":6}", client, 400);
        assertTrue(
                execute(post("/api/prestations/" + id + "/annulation"), null, client, 200)
                        .get("annulationTardive")
                        .asBoolean());
        execute(post("/api/prestations/" + id + "/annulation"), null, client, 409);
        assertEquals(1, reservations.count());
    }

    @Test
    void validationsEtRessourcesAbsentesSansEffetDeBord() throws Exception {
        execute(post("/api/reservations"), "{}", client, 400);
        execute(
                post("/api/reservations"),
                reservationJson(jour, "10:00", "UNE_FOIS")
                        .replace("\"dureeHeures\":2", "\"dureeHeures\":1"),
                client,
                400);
        execute(
                post("/api/reservations"),
                reservationJson(jour, "10:00", "UNE_FOIS")
                        .replace("\"serviceId\":" + serviceId, "\"serviceId\":999999999"),
                client,
                404);
        assertEquals(0, reservations.count());
        execute(
                post("/api/prestations/999999999/affectation"),
                "{\"aideId\":" + aideId + "}",
                admin,
                404);
        execute(post("/api/prestations/-1/debut"), null, aide, 400);
        execute(
                get("/api/mon-planning")
                        .param("debut", "pas-une-date")
                        .param("fin", jour.toString()),
                null,
                aide,
                400);
    }

    @Test
    void securiteJwtEtRoutesPrivees() throws Exception {
        for (String route :
                List.of(
                        "/api/mon-compte",
                        "/api/mon-profil",
                        "/api/adresses",
                        "/api/reservations",
                        "/api/mes-prestations",
                        "/api/mon-planning",
                        "/api/mes-zones",
                        "/api/alertes-planning")) execute(get(route), null, null, 401);
        execute(
                post("/api/auth/login"),
                "{\"email\":\"client@example.invalid\",\"motDePasse\":\"incorrect\"}",
                null,
                401);
        execute(
                post("/api/auth/login"),
                "{\"email\":\"absent@example.invalid\",\"motDePasse\":\"incorrect\"}",
                null,
                401);
        execute(post("/api/auth/login"), "{}", null, 400);
        execute(get("/api/mon-compte"), null, "Bearer invalide", 401);
        var claims =
                JwtClaimsSet.builder()
                        .issuer(JwtLocalConfiguration.ISSUER)
                        .audience(List.of("mauvaise-audience"))
                        .subject("admin@example.invalid")
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(120))
                        .build();
        String token =
                encoder.encode(
                                JwtEncoderParameters.from(
                                        JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                        .getTokenValue();
        execute(get("/api/mon-compte"), null, "Bearer " + token, 401);
        execute(get("/api/inconnue"), null, admin, 404);
    }
}
