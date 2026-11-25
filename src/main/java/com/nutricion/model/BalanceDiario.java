package com.nutricion.model;

/**
 * Diferencia entre lo consumido en el día y la meta de macronutrientes.
 * Valores positivos indican lo que aún falta por consumir; valores negativos indican exceso.
 */
public record BalanceDiario(
        double caloriasRestantes,
        double proteinasRestantesG,
        double carbohidratosRestantesG,
        double grasasRestantesG
) {
}
