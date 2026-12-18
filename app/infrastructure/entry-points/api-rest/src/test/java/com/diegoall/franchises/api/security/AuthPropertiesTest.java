package com.diegoall.franchises.api.security;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthPropertiesTest {

    private static final String KEY = "unit-test-jwt-signing-key-000000000000000000"; // gitleaks:allow

    @Test
    void aShortSigningKeyStopsTheStartup() {
        assertThrows(IllegalStateException.class,
                () -> new AuthProperties.Jwt("issuer", "audience", Duration.ofMinutes(15), "CHANGE_ME"));
    }

    @Test
    void aSecretWithoutEncoderIdStopsTheStartup() {
        assertThrows(IllegalStateException.class,
                () -> new AuthProperties.Client("plain-secret", List.of("franchises:read")));
    }

    @Test
    void withoutClientsTheStartupStops() {
        AuthProperties.Jwt jwt = new AuthProperties.Jwt("issuer", "audience", Duration.ofMinutes(15), KEY);
        assertThrows(IllegalStateException.class, () -> new AuthProperties(jwt, Map.of()));
    }

    @Test
    void toStringNeverExposesTheSecrets() {
        AuthProperties.Jwt jwt = new AuthProperties.Jwt("issuer", "audience", Duration.ofMinutes(15), KEY);
        AuthProperties.Client client = new AuthProperties.Client("{noop}reader-test", List.of("franchises:read")); // gitleaks:allow

        assertFalse(jwt.toString().contains(KEY));
        assertFalse(client.toString().contains("reader-test"));
    }
}
