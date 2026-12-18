package com.diegoall.franchises.api.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Configuración de la autenticación (prefijo auth del application.yaml). Los valores sensibles llegan por
 * variables de entorno: el docker compose en local y ECS desde Parameter Store en la nube.
 *
 * Las validaciones corren al arrancar: si falta un secreto o la llave es corta, la aplicación no levanta,
 * en lugar de quedar expuesta con una configuración débil.
 */
@ConfigurationProperties(prefix = "auth")
public record AuthProperties(Jwt jwt, Map<String, Client> clients) {

    /** HS256 exige una llave de al menos 256 bits. */
    static final int MIN_SIGNING_KEY_BYTES = 32;

    private static final String HIDDEN = "****";

    public AuthProperties {
        if (jwt == null) {
            throw new IllegalStateException("auth.jwt must be configured");
        }
        if (clients == null || clients.isEmpty()) {
            throw new IllegalStateException("auth.clients must define at least one client");
        }
        clients = Map.copyOf(clients);
    }

    public record Jwt(String issuer, String audience, Duration ttl, String signingKey) {

        public Jwt {
            requireText(issuer, "auth.jwt.issuer");
            requireText(audience, "auth.jwt.audience");
            if (ttl == null || ttl.isNegative() || ttl.isZero()) {
                throw new IllegalStateException("auth.jwt.ttl must be a positive duration");
            }
            if (signingKey == null || signingKey.getBytes(StandardCharsets.UTF_8).length < MIN_SIGNING_KEY_BYTES) {
                throw new IllegalStateException(
                        "auth.jwt.signing-key must have at least " + MIN_SIGNING_KEY_BYTES + " bytes");
            }
        }

        public SecretKey secretKey() {
            return new SecretKeySpec(signingKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        }

        /** La llave nunca aparece en logs ni en mensajes de error. */
        @Override
        public String toString() {
            return "Jwt[issuer=" + issuer + ", audience=" + audience + ", ttl=" + ttl + ", signingKey=" + HIDDEN + "]";
        }
    }

    /**
     * Cliente de la API. El secreto lleva el prefijo del algoritmo con que se guardó: {bcrypt} en la nube y
     * {noop} solo en el entorno local. El prefijo es obligatorio porque el PasswordEncoder lo usa para elegir
     * con qué comparar.
     */
    public record Client(String secret, List<String> scopes) {

        public Client {
            requireText(secret, "auth.clients.*.secret");
            if (!secret.startsWith("{")) {
                throw new IllegalStateException("auth.clients.*.secret must start with the encoder id, e.g. {bcrypt}");
            }
            scopes = scopes == null ? List.of() : List.copyOf(scopes);
        }

        @Override
        public String toString() {
            return "Client[secret=" + HIDDEN + ", scopes=" + scopes + "]";
        }
    }

    private static void requireText(String value, String property) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(property + " must be configured");
        }
    }
}
