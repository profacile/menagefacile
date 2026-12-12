package be.profacile.menagefacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.domain.service.InitialisationLocaleService;
import be.profacile.menagefacile.local.DonneesLocales;

import org.junit.jupiter.api.Test;

class ConfigurationLocaleTest {
    @Test
    void motDePasseLocalObligatoireEtLongueurEnOctets() {
        var config = new DonneesLocales();
        InitialisationLocaleService initialisation =
                hash -> {
                    throw new AssertionError("Ne doit pas initialiser");
                };
        var encoder = config.encodeurMotDePasse();
        for (String valeur : new String[] {"", "court", "x".repeat(73), "é".repeat(37)})
            assertThrows(
                    IllegalArgumentException.class,
                    () -> config.initialiser(initialisation, encoder, valeur));
        assertNotNull(config.initialiser(initialisation, encoder, "x".repeat(12)));
    }
}
