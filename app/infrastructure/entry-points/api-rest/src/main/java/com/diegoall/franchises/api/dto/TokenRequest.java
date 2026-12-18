package com.diegoall.franchises.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Credenciales de un cliente de la API (esquema TokenRequest del contrato).
 */
public record TokenRequest(
        @NotBlank
        @Size(max = 50)
        String clientId,
        @NotBlank
        @Size(max = 200)
        String clientSecret) {

    /** El secreto nunca aparece en logs. */
    @Override
    public String toString() {
        return "TokenRequest[clientId=" + clientId + ", clientSecret=****]";
    }
}
