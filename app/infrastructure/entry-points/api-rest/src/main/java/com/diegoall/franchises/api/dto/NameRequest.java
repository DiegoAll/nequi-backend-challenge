package com.diegoall.franchises.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de las operaciones que crean o renombran un recurso (esquema NameRequest del contrato).
 */
public record NameRequest(
        @NotBlank
        @Size(max = 100)
        String name) {
}
