package com.nutricion.model;

/**
 * Datos antropométricos de una persona necesarios para el cálculo de la TMB.
 */
public record PerfilUsuario(double pesoKg, double alturaCm, int edadAnios, Sexo sexo) {

    public static final double PESO_MAX_KG = 500.0;
    public static final double ALTURA_MAX_CM = 300.0;
    public static final int EDAD_MIN_ANIOS = 1;
    public static final int EDAD_MAX_ANIOS = 120;

    public PerfilUsuario {
        if (!Double.isFinite(pesoKg) || pesoKg <= 0 || pesoKg > PESO_MAX_KG) {
            throw new IllegalArgumentException(
                    "El peso debe ser un número finito mayor que 0 y menor o igual a " + PESO_MAX_KG + " kg.");
        }
        if (!Double.isFinite(alturaCm) || alturaCm <= 0 || alturaCm > ALTURA_MAX_CM) {
            throw new IllegalArgumentException(
                    "La altura debe ser un número finito mayor que 0 y menor o igual a " + ALTURA_MAX_CM + " cm.");
        }
        if (edadAnios < EDAD_MIN_ANIOS || edadAnios > EDAD_MAX_ANIOS) {
            throw new IllegalArgumentException(
                    "La edad debe estar entre " + EDAD_MIN_ANIOS + " y " + EDAD_MAX_ANIOS + " años.");
        }
        if (sexo == null) {
            throw new IllegalArgumentException("El sexo no puede ser nulo.");
        }
    }
}
