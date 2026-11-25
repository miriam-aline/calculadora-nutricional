package com.nutricion.model;

/**
 * Niveles de actividad física con su factor multiplicador estándar para calcular el gasto calórico diario (TDEE).
 */
public enum NivelActividad {
    SEDENTARIO(1.2, "Sedentario", "Poco o ningún ejercicio"),
    LIGERO(1.375, "Ligero", "Ejercicio ligero 1-3 días por semana"),
    MODERADO(1.55, "Moderado", "Ejercicio moderado 3-5 días por semana"),
    INTENSO(1.725, "Intenso", "Ejercicio fuerte 6-7 días por semana"),
    MUY_INTENSO(1.9, "Muy intenso", "Ejercicio muy intenso diario o trabajo físico exigente");

    private final double factor;
    private final String nombre;
    private final String descripcion;

    NivelActividad(double factor, String nombre, String descripcion) {
        this.factor = factor;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public double getFactor() {
        return factor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
