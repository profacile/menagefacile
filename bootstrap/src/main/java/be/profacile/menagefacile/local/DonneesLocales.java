package be.profacile.menagefacile.local;

import be.profacile.menagefacile.domain.service.InitialisationLocaleService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;

@Configuration
@Profile("local")
public class DonneesLocales {
    @Bean
    public PasswordEncoder encodeurMotDePasse() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ApplicationRunner initialiser(
            InitialisationLocaleService service,
            PasswordEncoder encoder,
            @Value("${menagefacile.demo.password}") String motDePasse) {
        int taille = motDePasse.getBytes(StandardCharsets.UTF_8).length;
        if (taille < 12 || taille > 72)
            throw new IllegalArgumentException(
                    "MENAGEFACILE_DEMO_PASSWORD doit contenir de 12 a 72 octets");
        return args -> service.initialiser(encoder.encode(motDePasse));
    }
}
