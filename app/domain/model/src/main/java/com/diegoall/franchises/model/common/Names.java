package com.diegoall.franchises.model.common;

import com.diegoall.franchises.model.exception.InvalidDataException;

/**
 * Regla común para los nombres de franquicias, sucursales y productos: obligatorio, sin espacios
 * al inicio ni al final y con un máximo de 100 caracteres (igual que el contrato OpenAPI).
 */
public final class Names {

    public static final int MAX_LENGTH = 100;

    private Names() {
    }

    public static String normalize(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataException("name must not be blank");
        }
        String normalized = value.strip();
        if (normalized.length() > MAX_LENGTH) {
            throw new InvalidDataException("name must have at most " + MAX_LENGTH + " characters");
        }
        return normalized;
    }
}
