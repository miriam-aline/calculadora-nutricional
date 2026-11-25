package com.nutricion.model;

/**
 * Momento o categoría de comida dentro del registro diario.
 */
public enum TipoComida {
    DESAYUNO("Desayuno"),
    ALMUERZO("Almuerzo"),
    CENA("Cena"),
    SNACK("Snack"),
    OTRO("Otro");

    private final String etiqueta;

    TipoComida(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
