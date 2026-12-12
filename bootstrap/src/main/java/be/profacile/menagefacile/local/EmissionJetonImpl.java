package be.profacile.menagefacile.local;

import be.profacile.menagefacile.domain.security.EmissionJeton;
import be.profacile.menagefacile.domain.security.JetonConnexion;

import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Profile("local")
public class EmissionJetonImpl implements EmissionJeton {
    private final JwtEncoder encoder;

    public EmissionJetonImpl(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    @Override
    public JetonConnexion emettre(String email) {
        Instant maintenant = Instant.now();
        var claims =
                JwtClaimsSet.builder()
                        .issuer(JwtLocalConfiguration.ISSUER)
                        .audience(List.of(JwtLocalConfiguration.AUDIENCE))
                        .subject(email)
                        .issuedAt(maintenant)
                        .expiresAt(maintenant.plusSeconds(900))
                        .id(UUID.randomUUID().toString())
                        .build();
        var jeton =
                encoder.encode(
                        JwtEncoderParameters.from(
                                JwsHeader.with(MacAlgorithm.HS256).build(), claims));
        return new JetonConnexion(jeton.getTokenValue(), 900);
    }
}
