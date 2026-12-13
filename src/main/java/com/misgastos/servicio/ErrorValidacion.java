package com.misgastos.servicio;

/** Datos de entrada no válidos. El mensaje se muestra tal cual al usuario. */
public class ErrorValidacion extends RuntimeException {

    public ErrorValidacion(String mensaje) {
        super(mensaje);
    }
}
