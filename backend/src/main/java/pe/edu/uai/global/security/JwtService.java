package pe.edu.uai.global.security;

import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.config.JwtProperties;

@Service
@RequiredArgsConstructor
public class JwtService {

    public static final String ISSUER = "uai-global";
    public static final String CLAIM_ROL = "rol";

    private final JwtEncoder encoder;
    private final JwtProperties properties;

    public Token emitir(String email, String rol) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(properties.expiration());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(email)
                .issuedAt(ahora)
                .expiresAt(expira)
                .claim(CLAIM_ROL, rol)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String valor = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(valor, expira);
    }

    public record Token(String valor, Instant expiraEn) {
    }
}
