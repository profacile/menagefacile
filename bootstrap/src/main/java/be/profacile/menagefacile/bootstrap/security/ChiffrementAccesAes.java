package be.profacile.menagefacile.bootstrap.security;

import be.profacile.menagefacile.domain.security.ChiffrementAcces;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** AES-GCM : clé externe, nonce différent pour chaque écriture, intégrité vérifiée à la lecture. */
@Component
public class ChiffrementAccesAes implements ChiffrementAcces {
    private final String cleBase64;
    private final SecureRandom aleatoire = new SecureRandom();

    public ChiffrementAccesAes(@Value("${menagefacile.acces.cle-base64:}") String cleBase64) {
        this.cleBase64 = cleBase64;
    }

    private SecretKeySpec cle() {
        try {
            byte[] bytes = Base64.getDecoder().decode(cleBase64);
            if (bytes.length != 32) throw new IllegalArgumentException();
            return new SecretKeySpec(bytes, "AES");
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Configurer MENAGEFACILE_ACCES_CLE_BASE64 avec une clé AES de 32 octets encodée"
                            + " en Base64");
        }
    }

    public String chiffrer(String clair) {
        if (clair == null) return null;
        var key = cle();
        try {
            byte[] nonce = new byte[12];
            aleatoire.nextBytes(nonce);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, nonce));
            byte[] chiffre = cipher.doFinal(clair.getBytes(StandardCharsets.UTF_8));
            byte[] resultat = Arrays.copyOf(nonce, nonce.length + chiffre.length);
            System.arraycopy(chiffre, 0, resultat, nonce.length, chiffre.length);
            return "v1:" + Base64.getEncoder().encodeToString(resultat);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Chiffrement impossible", ex);
        }
    }

    public String dechiffrer(String valeur) {
        if (valeur == null) return null;
        var key = cle();
        try {
            if (!valeur.startsWith("v1:")) throw new IllegalArgumentException("Version inconnue");
            byte[] contenu = Base64.getDecoder().decode(valeur.substring(3));
            if (contenu.length < 28) throw new IllegalArgumentException("Valeur incomplète");
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    key,
                    new GCMParameterSpec(128, Arrays.copyOf(contenu, 12)));
            return new String(
                    cipher.doFinal(contenu, 12, contenu.length - 12), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("Consignes illisibles ou altérées", ex);
        }
    }
}
