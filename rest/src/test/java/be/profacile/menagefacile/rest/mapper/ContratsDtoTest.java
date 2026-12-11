package be.profacile.menagefacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.rest.dto.request.*;

import jakarta.validation.*;

import org.junit.jupiter.api.*;

class ContratsDtoTest {
    static ValidatorFactory factory;
    static Validator validator;

    @BeforeAll
    static void validation() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void fermer() {
        factory.close();
    }

    @Test
    void patchAdresseAccepteLesChampsAbsents() {
        var r = new EditionAdresseRequest(null, null, null, null, null, null, null, null);
        assertTrue(validator.validate(r).isEmpty());
        var a = new AdresseMapper().toModifications(r);
        assertNull(a.getClient());
        assertNull(a.getId());
    }

    @Test
    void evaluationEtZoneInvalidesSontRefusees() {
        assertFalse(validator.validate(new EvaluationPrestationRequest(6, "Fictif")).isEmpty());
        assertFalse(validator.validate(new AjoutZoneRequest("x")).isEmpty());
    }
}
