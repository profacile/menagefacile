package be.profacile.menagefacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

class ArchitectureRestTest {
    @Test
    void transportSansAccesDirectALaBase() throws Exception {
        for (Class<?> classe :
                new Class<?>[] {
                    AlertePlanningMapper.class,
                    be.profacile.menagefacile.rest.mapper.AdresseMapper.class,
                    be.profacile.menagefacile.rest.mapper.AideDomicileMapper.class,
                    be.profacile.menagefacile.rest.mapper.ClientMapper.class,
                    be.profacile.menagefacile.rest.mapper.DisponibiliteMapper.class,
                    be.profacile.menagefacile.rest.mapper.IndisponibiliteMapper.class,
                    be.profacile.menagefacile.rest.mapper.PrestationMapper.class,
                    be.profacile.menagefacile.rest.mapper.ReservationMapper.class,
                    be.profacile.menagefacile.rest.mapper.ServiceMapper.class,
                    be.profacile.menagefacile.rest.mapper.UtilisateurMapper.class,
                    be.profacile.menagefacile.rest.mapper.ZoneInterventionMapper.class
                }) {
            try (var source =
                    classe.getResourceAsStream(
                            "/" + classe.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                String code = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertFalse(
                        code.contains("be/profacile/menagefacile/domain/repository/"),
                        classe.getSimpleName());
                assertFalse(
                        code.contains("jakarta/persistence/EntityManager"), classe.getSimpleName());
            }
        }
    }

    @Test
    void reponsesSansEntitesNiSecrets() {
        for (Class<?> dto :
                new Class<?>[] {
                    be.profacile.menagefacile.rest.dto.response.AlertePlanningResponse.class,
                    be.profacile.menagefacile.rest.dto.response.AdresseResponse.class,
                    be.profacile.menagefacile.rest.dto.response.AideDomicileResponse.class,
                    be.profacile.menagefacile.rest.dto.response.ClientResponse.class,
                    be.profacile.menagefacile.rest.dto.response.DisponibiliteResponse.class,
                    be.profacile.menagefacile.rest.dto.response.IndisponibiliteResponse.class,
                    be.profacile.menagefacile.rest.dto.response.PrestationResponse.class,
                    be.profacile.menagefacile.rest.dto.response.ReservationResponse.class,
                    be.profacile.menagefacile.rest.dto.response.ServiceResponse.class,
                    be.profacile.menagefacile.rest.dto.response.UtilisateurResponse.class,
                    be.profacile.menagefacile.rest.dto.response.ZoneInterventionResponse.class
                }) {
            assertTrue(dto.isRecord());
            for (var composant : dto.getRecordComponents()) {
                String nom = composant.getName().toLowerCase();
                for (String interdit :
                        new String[] {"motdepasse", "password", "cheminchiffre", "consignesacces"})
                    assertFalse(nom.contains(interdit), dto.getSimpleName() + "." + nom);
                assertFalse(
                        composant.getType().isAnnotationPresent(jakarta.persistence.Entity.class));
                assertFalse(
                        composant
                                .getGenericType()
                                .getTypeName()
                                .matches(".*<(?:.*domain.model.*)>.*"));
            }
        }
    }
}
