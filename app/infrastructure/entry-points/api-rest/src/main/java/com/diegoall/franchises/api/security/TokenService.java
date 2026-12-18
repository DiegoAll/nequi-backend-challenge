package com.diegoall.franchises.api.security;

import com.diegoall.franchises.api.dto.TokenResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Emite el access token de un cliente (flujo client credentials). No hay refresh token: cuando el token
 * vence, el cliente vuelve a pedir uno con sus credenciales.
 *
 * Claims registrados del RFC 7519: iss, sub (el clientId), aud, iat, exp y jti; más scope con los permisos
 * del cliente separados por espacio, que es el formato que Spring convierte en autoridades SCOPE_*.
 */
@Component
public class TokenService {

    private static final String TOKEN_TYPE = "Bearer";
    private static final String SCOPE_CLAIM = "scope";

    private final AuthProperties properties;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public TokenService(AuthProperties properties, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.properties = properties;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public TokenResponse issue(String clientId, String clientSecret) {
        AuthProperties.Client client = properties.clients().get(clientId);
        // Mismo error para cliente inexistente y secreto incorrecto: no se revela cuál de los dos falló.
        if (client == null || !passwordEncoder.matches(clientSecret, client.secret())) {
            throw new BadCredentialsException("Invalid client credentials");
        }

        Instant now = Instant.now();
        Duration ttl = properties.jwt().ttl();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.jwt().issuer())
                .subject(clientId)
                .audience(List.of(properties.jwt().audience()))
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .id(UUID.randomUUID().toString())
                .claim(SCOPE_CLAIM, String.join(" ", client.scopes()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, TOKEN_TYPE, ttl.toSeconds());
    }
}
