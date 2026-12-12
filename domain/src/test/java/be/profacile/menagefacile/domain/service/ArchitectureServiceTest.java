package be.profacile.menagefacile.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.domain.service.impl.*;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.Map;

class ArchitectureServiceTest {
    private static final Map<Class<?>, Class<?>> SERVICES =
            Map.ofEntries(
                    Map.entry(AuthentificationService.class, AuthentificationServiceImpl.class),
                    Map.entry(
                            InitialisationLocaleService.class,
                            InitialisationLocaleServiceImpl.class),
                    Map.entry(AdministrateurService.class, AdministrateurServiceImpl.class),
                    Map.entry(AdresseService.class, AdresseServiceImpl.class),
                    Map.entry(AideDomicileService.class, AideDomicileServiceImpl.class),
                    Map.entry(ClientService.class, ClientServiceImpl.class),
                    Map.entry(DisponibiliteService.class, DisponibiliteServiceImpl.class),
                    Map.entry(IndisponibiliteService.class, IndisponibiliteServiceImpl.class),
                    Map.entry(PrestationService.class, PrestationServiceImpl.class),
                    Map.entry(ReservationService.class, ReservationServiceImpl.class),
                    Map.entry(ServiceService.class, ServiceServiceImpl.class),
                    Map.entry(UtilisateurService.class, UtilisateurServiceImpl.class),
                    Map.entry(ZoneInterventionService.class, ZoneInterventionServiceImpl.class));

    @Test
    void interfacesEtImplementationsDistinctes() {
        SERVICES.forEach(
                (contrat, impl) -> {
                    assertTrue(contrat.isInterface());
                    assertTrue(contrat.isAssignableFrom(impl));
                    assertEquals(contrat.getSimpleName() + "Impl", impl.getSimpleName());
                    assertEquals(
                            "be.profacile.menagefacile.domain.service.impl", impl.getPackageName());
                });
    }

    @Test
    void servicesIndependantsDuTransportEtDeEntityManager() throws Exception {
        for (Class<?> impl : SERVICES.values()) {
            try (var source =
                    impl.getResourceAsStream("/" + impl.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                String code = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
                for (String interdit :
                        new String[] {
                            "jakarta/persistence/EntityManager",
                            "jakarta/persistence/PersistenceContext",
                            "be/profacile/menagefacile/rest/",
                            "org/springframework/web/",
                            "UnsupportedOperationException"
                        })
                    assertFalse(code.contains(interdit), impl.getSimpleName() + " : " + interdit);
            }
            for (var champ : impl.getDeclaredFields())
                if (champ.getType().getSimpleName().endsWith("Repository")) {
                    assertTrue(Modifier.isPrivate(champ.getModifiers()));
                    assertTrue(Modifier.isFinal(champ.getModifiers()));
                }
        }
    }
}
