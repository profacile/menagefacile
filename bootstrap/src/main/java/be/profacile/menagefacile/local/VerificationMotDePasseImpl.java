package be.profacile.menagefacile.local;

import be.profacile.menagefacile.domain.security.VerificationMotDePasse;

import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@Profile("local")
public class VerificationMotDePasseImpl implements VerificationMotDePasse {
    private final PasswordEncoder encoder;
    private final String hashFictif;

    public VerificationMotDePasseImpl(PasswordEncoder encoder) {
        this.encoder = encoder;
        this.hashFictif = encoder.encode(UUID.randomUUID().toString());
    }

    @Override
    public boolean verifier(String saisie, String hash) {
        if (saisie == null || saisie.getBytes(StandardCharsets.UTF_8).length > 72) return false;
        boolean correspond = encoder.matches(saisie, hash == null ? hashFictif : hash);
        return hash != null && correspond;
    }
}
