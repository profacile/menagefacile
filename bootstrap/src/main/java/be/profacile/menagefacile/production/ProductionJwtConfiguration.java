package be.profacile.menagefacile.production;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;

/**
 * Fournisseur externe : signature RSA, issuer/audience et email vérifié. Les rôles restent en DB.
 */
@Configuration
@Profile("prod")
public class ProductionJwtConfiguration {
    public static OAuth2TokenValidator<Jwt> claims(String issuer, String audience) {
        OAuth2TokenValidator<Jwt> identity =
                jwt -> {
                    Object email = jwt.getClaims().get("email");
                    return jwt.getExpiresAt() != null
                                    && jwt.getSubject() != null
                                    && !jwt.getSubject().isBlank()
                                    && jwt.getAudience().contains(audience)
                                    && Boolean.TRUE.equals(jwt.getClaims().get("email_verified"))
                                    && email instanceof String value
                                    && value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                            ? OAuth2TokenValidatorResult.success()
                            : OAuth2TokenValidatorResult.failure(
                                    new OAuth2Error(
                                            "invalid_token",
                                            "Identité ou audience invalide",
                                            null));
                };
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer), identity);
    }

    @Bean
    public JwtDecoder productionJwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwks,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuer,
            @Value("${app.jwt.audience}") String audience) {
        var decoder = NimbusJwtDecoder.withJwkSetUri(jwks).build();
        decoder.setJwtValidator(claims(issuer, audience));
        return decoder;
    }
}
