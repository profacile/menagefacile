package be.profacile.menagefacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.rest.controller.AdresseController;
import be.profacile.menagefacile.rest.controller.AideDomicileController;
import be.profacile.menagefacile.rest.controller.AlertePlanningController;
import be.profacile.menagefacile.rest.controller.AuthentificationController;
import be.profacile.menagefacile.rest.controller.ClientController;
import be.profacile.menagefacile.rest.controller.CompteController;
import be.profacile.menagefacile.rest.controller.ConsignesController;
import be.profacile.menagefacile.rest.controller.DisponibiliteController;
import be.profacile.menagefacile.rest.controller.IndisponibiliteController;
import be.profacile.menagefacile.rest.controller.PlanningController;
import be.profacile.menagefacile.rest.controller.PrestationController;
import be.profacile.menagefacile.rest.controller.ReservationController;
import be.profacile.menagefacile.rest.controller.ServiceController;
import be.profacile.menagefacile.rest.controller.ValidationAideController;
import be.profacile.menagefacile.rest.controller.ZoneInterventionController;
import be.profacile.menagefacile.rest.dto.response.AdresseResponse;
import be.profacile.menagefacile.rest.dto.response.AideDomicileResponse;
import be.profacile.menagefacile.rest.dto.response.AlertePlanningResponse;
import be.profacile.menagefacile.rest.dto.response.ClientResponse;
import be.profacile.menagefacile.rest.dto.response.DisponibiliteResponse;
import be.profacile.menagefacile.rest.dto.response.IndisponibiliteResponse;
import be.profacile.menagefacile.rest.dto.response.PrestationResponse;
import be.profacile.menagefacile.rest.dto.response.ReservationResponse;
import be.profacile.menagefacile.rest.dto.response.ServiceResponse;
import be.profacile.menagefacile.rest.dto.response.UtilisateurResponse;
import be.profacile.menagefacile.rest.dto.response.ZoneInterventionResponse;

import jakarta.persistence.Entity;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

class ArchitectureRestTest {
    @Test
    void transportSansAccesDirectALaBase() throws Exception {
        for (Class<?> classe :
                new Class<?>[] {
                    ServiceController.class,
                    CompteController.class,
                    ClientController.class,
                    AdresseController.class,
                    ReservationController.class,
                    AideDomicileController.class,
                    PlanningController.class,
                    ZoneInterventionController.class,
                    DisponibiliteController.class,
                    IndisponibiliteController.class,
                    ValidationAideController.class,
                    AlertePlanningController.class,
                    PrestationController.class,
                    ConsignesController.class,
                    AuthentificationController.class,
                    ConsignesMapper.class,
                    AuthentificationMapper.class,
                    AlertePlanningMapper.class,
                    AdresseMapper.class,
                    AideDomicileMapper.class,
                    ClientMapper.class,
                    DisponibiliteMapper.class,
                    IndisponibiliteMapper.class,
                    PrestationMapper.class,
                    ReservationMapper.class,
                    ServiceMapper.class,
                    UtilisateurMapper.class,
                    ZoneInterventionMapper.class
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
                    AlertePlanningResponse.class,
                    AdresseResponse.class,
                    AideDomicileResponse.class,
                    ClientResponse.class,
                    DisponibiliteResponse.class,
                    IndisponibiliteResponse.class,
                    PrestationResponse.class,
                    ReservationResponse.class,
                    ServiceResponse.class,
                    UtilisateurResponse.class,
                    ZoneInterventionResponse.class
                }) {
            assertTrue(dto.isRecord());
            for (var composant : dto.getRecordComponents()) {
                String nom = composant.getName().toLowerCase();
                for (String interdit :
                        new String[] {"motdepasse", "password", "cheminchiffre", "consignesacces"})
                    assertFalse(nom.contains(interdit), dto.getSimpleName() + "." + nom);
                assertFalse(composant.getType().isAnnotationPresent(Entity.class));
                assertFalse(
                        composant
                                .getGenericType()
                                .getTypeName()
                                .matches(".*<(?:.*domain.model.*)>.*"));
            }
        }
    }
}
