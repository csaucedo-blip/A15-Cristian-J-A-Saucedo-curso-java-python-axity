package com.axity.rentavehiculos.exception;

/**
 * Se lanza cuando no se cumple una regla de negocio
 * (ej. rentar un vehiculo que no esta disponible).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
