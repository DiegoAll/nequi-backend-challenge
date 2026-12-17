package com.diegoall.franchises.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo de la actualización de stock (esquema StockRequest del contrato). El valor reemplaza al actual.
 */
public record StockRequest(
        @NotNull
        @Min(0)
        Integer stock) {
}
