package com.diegoall.franchises.model.common;

import com.diegoall.franchises.model.exception.InvalidDataException;

/**
 * Regla del stock: obligatorio y nunca negativo (ver la decisión en docs/openapi.yaml).
 */
public final class Stock {

    private Stock() {
    }

    public static int requireValid(Integer value) {
        if (value == null || value < 0) {
            throw new InvalidDataException("stock must be zero or greater");
        }
        return value;
    }
}
