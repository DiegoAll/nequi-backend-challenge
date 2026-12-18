package com.diegoall.franchises.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Respuesta del endpoint de token con los nombres de OAuth 2.0 (RFC 6749, sección 5.1).
 */
public record TokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("expires_in") long expiresIn) {
}
