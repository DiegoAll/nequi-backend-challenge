package com.diegoall.franchises.model.exception;

/**
 * El recurso pedido no existe. La capa REST la traduce a 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
