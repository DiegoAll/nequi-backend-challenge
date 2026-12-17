package com.diegoall.franchises.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de la creación de un producto (esquema CreateProductRequest del contrato).
 */
public record CreateProductRequest(
        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        @Min(0)
        Integer stock) {
}
