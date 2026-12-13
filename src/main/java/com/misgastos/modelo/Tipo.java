package com.misgastos.modelo;

/** Tipo de movimiento o de categoría. */
public enum Tipo {
    GASTO("Gasto"),
    INGRESO("Ingreso");

    private final String etiqueta;

    Tipo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
