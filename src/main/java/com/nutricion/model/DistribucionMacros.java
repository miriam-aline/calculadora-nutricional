package com.nutricion.model;

/**
 * Resultado del reparto de calorías diarias en proteínas, carbohidratos y grasas.
 */
public record DistribucionMacros(
        double caloriasTotales,
        double porcentajeProteinas,
        double porcentajeCarbohidratos,
        double porcentajeGrasas,
        double caloriasProteinas,
        double caloriasCarbohidratos,
        double caloriasGrasas,
        double gramosProteinas,
        double gramosCarbohidratos,
        double gramosGrasas
) {
}
