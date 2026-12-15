package be.profacile.menagefacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.production.ProductionJwtConfiguration;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;

class ProductionJwtTest {
    Jwt token(String issuer, String audience, boolean verified, Instant expires) {
        return Jwt.withTokenValue("test")
                .header("alg", "RS256")
                .issuer(issuer)
                .subject("opaque-provider-id")
                .audience(List.of(audience))
                .issuedAt(Instant.now().minusSeconds(3600))
                .expiresAt(expires)
                .claim("email", "compte@example.invalid")
                .claim("email_verified", verified)
                .build();
    }

    @Test
    void verifieIdentiteIssuerAudienceEtExpiration() {
        var validator = ProductionJwtConfiguration.claims("https://issuer.invalid", "api");
        assertFalse(
                validator
                        .validate(
                                token(
                                        "https://issuer.invalid",
                                        "api",
                                        true,
                                        Instant.now().plusSeconds(300)))
                        .hasErrors());
        assertTrue(
                validator
                        .validate(
                                token(
                                        "https://autre.invalid",
                                        "api",
                                        true,
                                        Instant.now().plusSeconds(300)))
                        .hasErrors());
        assertTrue(
                validator
                        .validate(
                                token(
                                        "https://issuer.invalid",
                                        "autre",
                                        true,
                                        Instant.now().plusSeconds(300)))
                        .hasErrors());
        assertTrue(
                validator
                        .validate(
                                token(
                                        "https://issuer.invalid",
                                        "api",
                                        false,
                                        Instant.now().plusSeconds(300)))
                        .hasErrors());
        assertTrue(
                validator
                        .validate(
                                token(
                                        "https://issuer.invalid",
                                        "api",
                                        true,
                                        Instant.now().minusSeconds(300)))
                        .hasErrors());
    }
}
