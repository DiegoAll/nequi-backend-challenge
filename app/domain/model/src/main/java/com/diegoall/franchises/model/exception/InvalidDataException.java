package com.diegoall.franchises.model.exception;

/**
 * Datos de entrada que no cumplen las reglas del dominio. La capa REST la traduce a 400.
 */
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }
}
