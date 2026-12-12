package be.profacile.menagefacile.local;

import be.profacile.menagefacile.bootstrap.security.ChiffrementAccesAes;
import be.profacile.menagefacile.domain.security.ChiffrementAcces;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.security.SecureRandom;
import java.util.Base64;

@Configuration
@Profile("local")
public class ChiffrementLocalConfiguration {
    /** Clé distincte de celle des JWT, liée à la seule base H2 éphémère locale. */
    @Bean
    @Primary
    ChiffrementAcces chiffrementLocal() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return new ChiffrementAccesAes(Base64.getEncoder().encodeToString(key));
    }
}
