package be.profacile.menagefacile.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.domain.service.impl.*;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;

class ArchitectureServiceTest {
    private static final java.util.Map<Class<?>, Class<?>> SERVICES =
            java.util.Map.ofEntries(
                    java.util.Map.entry(
                            AdministrateurService.class, AdministrateurServiceImpl.class),
                    java.util.Map.entry(AdresseService.class, AdresseServiceImpl.class),
                    java.util.Map.entry(AideDomicileService.class, AideDomicileServiceImpl.class),
                    java.util.Map.entry(ClientService.class, ClientServiceImpl.class),
                    java.util.Map.entry(DisponibiliteService.class, DisponibiliteServiceImpl.class),
                    java.util.Map.entry(
                            IndisponibiliteService.class, IndisponibiliteServiceImpl.class),
                    java.util.Map.entry(PrestationService.class, PrestationServiceImpl.class),
                    java.util.Map.entry(ReservationService.class, ReservationServiceImpl.class),
                    java.util.Map.entry(ServiceService.class, ServiceServiceImpl.class),
                    java.util.Map.entry(UtilisateurService.class, UtilisateurServiceImpl.class),
                    java.util.Map.entry(
                            ZoneInterventionService.class, ZoneInterventionServiceImpl.class));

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
