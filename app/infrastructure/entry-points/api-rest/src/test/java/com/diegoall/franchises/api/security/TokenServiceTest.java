package com.diegoall.franchises.api.security;

import com.diegoall.franchises.api.dto.TokenResponse;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    private static final AuthProperties PROPERTIES = new AuthProperties(
            new AuthProperties.Jwt("nequi-franchises-api", "nequi-franchises", Duration.ofMinutes(15),
                    "unit-test-jwt-signing-key-000000000000000000"), // gitleaks:allow
            Map.of("reader", new AuthProperties.Client("{noop}reader-test", List.of("franchises:read")))); // gitleaks:allow

    private final TokenService tokenService = new TokenService(PROPERTIES,
            PasswordEncoderFactories.createDelegatingPasswordEncoder(),
            new NimbusJwtEncoder(new ImmutableSecret<>(PROPERTIES.jwt().secretKey())));

    private final NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(PROPERTIES.jwt().secretKey())
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

    @Test
    void issuesAJwtWithTheRegisteredClaimsAndTheClientScopes() {
        TokenResponse response = tokenService.issue("reader", "reader-test");
        Jwt jwt = decoder.decode(response.accessToken());

        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
        assertEquals("nequi-franchises-api", jwt.getClaimAsString("iss"));
        assertEquals("reader", jwt.getSubject());
        assertEquals(List.of("nequi-franchises"), jwt.getAudience());
        assertEquals("franchises:read", jwt.getClaimAsString("scope"));
        assertNotNull(jwt.getId());
        assertEquals(Duration.ofMinutes(15), Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()));
    }

    @Test
    void rejectsAWrongSecret() {
        assertThrows(BadCredentialsException.class, () -> tokenService.issue("reader", "wrong"));
    }

    @Test
    void rejectsAnUnknownClient() {
        assertThrows(BadCredentialsException.class, () -> tokenService.issue("intruder", "reader-test"));
    }
}
