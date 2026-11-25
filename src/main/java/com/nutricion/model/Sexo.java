package com.nutricion.model;

/**
 * Sexo biológico utilizado en la fórmula de Mifflin-St Jeor para calcular la TMB.
 */
public enum Sexo {
    MASCULINO("Masculino"),
    FEMENINO("Femenino");

    private final String etiqueta;

    Sexo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
