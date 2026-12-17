package com.diegoall.franchises.model.common;

import com.diegoall.franchises.model.exception.InvalidDataException;

import java.util.UUID;

/**
 * Los identificadores son UUID generados por el dominio. Validarlos evita consultar la base de datos
 * con valores arbitrarios que llegan en la URL.
 */
public final class Ids {

    private Ids() {
    }

    public static String newId() {
        return UUID.randomUUID().toString();
    }

    public static String requireValid(String value, String field) {
        if (value == null) {
            throw new InvalidDataException(field + " must be a valid UUID");
        }
        try {
            return UUID.fromString(value).toString();
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException(field + " must be a valid UUID");
        }
    }
}
