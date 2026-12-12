package be.profacile.menagefacile.local;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** Clé aléatoire en mémoire renouvelée à chaque démarrage local. */
@Configuration
@Profile("local")
public class JwtLocalConfiguration {
    public static final String ISSUER = "https://menagefacile.example.invalid/local";
    public static final String AUDIENCE = "menagefacile-local";

    @Bean
    SecretKey cleLocale() throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance("HmacSHA256");
        generator.init(256);
        return generator.generateKey();
    }

    @Bean
    JwtEncoder encodeurLocal(SecretKey cleLocale) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(cleLocale));
    }

    @Bean
    JwtDecoder decodeurLocal(SecretKey cleLocale) {
        var decoder =
                NimbusJwtDecoder.withSecretKey(cleLocale).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> claims =
                jwt ->
                        jwt.getExpiresAt() != null
                                        && jwt.getSubject() != null
                                        && !jwt.getSubject().isBlank()
                                        && jwt.getAudience().contains(AUDIENCE)
                                ? OAuth2TokenValidatorResult.success()
                                : OAuth2TokenValidatorResult.failure(
                                        new OAuth2Error("invalid_token", "Claims invalides", null));
        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(ISSUER), claims));
        return decoder;
    }
}
