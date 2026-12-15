package be.profacile.menagefacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.menagefacile.production.ProductionJwtConfiguration;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

class ProductionSignatureTest {
    @Test
    void decodeUnVraiJetonSigneEtRefuseUneSignatureEtrangere() throws Exception {
        var key = new RSAKeyGenerator(2048).keyID("test-key").generate();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var bytes = new JWKSet(key.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);
        server.createContext(
                "/jwks",
                exchange -> {
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (var output = exchange.getResponseBody()) {
                        output.write(bytes);
                    }
                });
        server.start();
        try {
            var decoder =
                    new ProductionJwtConfiguration()
                            .productionJwtDecoder(
                                    "http://127.0.0.1:" + server.getAddress().getPort() + "/jwks",
                                    "https://issuer.invalid",
                                    "api");
            var claims =
                    JwtClaimsSet.builder()
                            .issuer("https://issuer.invalid")
                            .subject("opaque-id")
                            .issuedAt(Instant.now())
                            .expiresAt(Instant.now().plusSeconds(300))
                            .audience(List.of("api"))
                            .claim("email", "compte@example.invalid")
                            .claim("email_verified", true)
                            .build();
            var header = JwsHeader.with(SignatureAlgorithm.RS256).keyId("test-key").build();
            var encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
            var token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
            assertEquals("opaque-id", decoder.decode(token).getSubject());
            var other = new RSAKeyGenerator(2048).keyID("test-key").generate();
            var wrongEncoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(other)));
            var forged =
                    wrongEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
            assertThrows(JwtException.class, () -> decoder.decode(forged));
        } finally {
            server.stop(0);
        }
    }
}
