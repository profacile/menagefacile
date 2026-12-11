package be.profacile.menagefacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.bootstrap.security.ChiffrementAccesAes;

import org.junit.jupiter.api.Test;

import java.util.Base64;

class ChiffrementAccesTest {
    ChiffrementAccesAes adapter() {
        byte[] key = new byte[32];
        new java.security.SecureRandom().nextBytes(key);
        return new ChiffrementAccesAes(Base64.getEncoder().encodeToString(key));
    }

    @Test
    void allerRetourEtNoncesDistincts() {
        var c = adapter();
        var a = c.chiffrer("Consigne fictive");
        var b = c.chiffrer("Consigne fictive");
        assertNotEquals(a, b);
        assertFalse(a.contains("Consigne fictive"));
        assertEquals("Consigne fictive", c.dechiffrer(a));
    }

    @Test
    void donneesAltereesRefusees() {
        var c = adapter();
        var a = c.chiffrer("Fictif");
        byte[] bytes = Base64.getDecoder().decode(a.substring(3));
        bytes[bytes.length - 1] ^= 1;
        assertThrows(
                IllegalStateException.class,
                () -> c.dechiffrer("v1:" + Base64.getEncoder().encodeToString(bytes)));
    }

    @Test
    void cleAbsenteEtMauvaiseCleRefusees() {
        assertThrows(
                IllegalStateException.class, () -> new ChiffrementAccesAes("").chiffrer("Fictif"));
        var a = adapter().chiffrer("Fictif");
        assertThrows(IllegalStateException.class, () -> adapter().dechiffrer(a));
    }
}
