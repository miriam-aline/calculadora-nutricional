package com.nutricion.model;

import java.time.LocalDate;

/**
 * Resumen consolidado de calorías y macronutrientes consumidos en un día.
 */
public record ResumenDiario(
        LocalDate fecha,
        int cantidadAlimentos,
        double totalCalorias,
        double totalProteinasG,
        double totalCarbohidratosG,
        double totalGrasasG
) {

    public boolean estaVacio() {
        return cantidadAlimentos == 0;
    }
}
