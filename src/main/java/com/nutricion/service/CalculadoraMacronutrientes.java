package com.nutricion.service;

import com.nutricion.model.Alimento;
import com.nutricion.model.DistribucionMacros;

/**
 * Reparte un objetivo calórico diario en proteínas, carbohidratos y grasas según porcentajes que deben sumar 100%.
 */
public class CalculadoraMacronutrientes {

    private static final double SUMA_ESPERADA_PORCENTAJES = 100.0;
    private static final double TOLERANCIA_PORCENTAJE = 1e-6;

    /**
     * Calcula la distribución de calorías y gramos para cada macronutriente.
     *
     * @param caloriasTotales         calorías diarias objetivo (finito y > 0)
     * @param porcentajeProteinas     porcentaje destinado a proteínas [0, 100]
     * @param porcentajeCarbohidratos porcentaje destinado a carbohidratos [0, 100]
     * @param porcentajeGrasas        porcentaje destinado a grasas [0, 100]
     * @return distribución con calorías y gramos exactos por macronutriente
     * @throws IllegalArgumentException si las calorías son <= 0, algún porcentaje está fuera de [0, 100]
     *                                  o la suma de los porcentajes no es igual a 100
     */
    public DistribucionMacros calcular(
            double caloriasTotales,
            double porcentajeProteinas,
            double porcentajeCarbohidratos,
            double porcentajeGrasas) {

        if (!Double.isFinite(caloriasTotales) || caloriasTotales <= 0) {
            throw new IllegalArgumentException("Las calorías totales deben ser un número finito mayor que 0.");
        }

        validarPorcentaje(porcentajeProteinas, "proteínas");
        validarPorcentaje(porcentajeCarbohidratos, "carbohidratos");
        validarPorcentaje(porcentajeGrasas, "grasas");

        double suma = porcentajeProteinas + porcentajeCarbohidratos + porcentajeGrasas;
        if (Math.abs(suma - SUMA_ESPERADA_PORCENTAJES) > TOLERANCIA_PORCENTAJE) {
            throw new IllegalArgumentException(
                    String.format("Los porcentajes deben sumar 100%% (suma actual: %.2f%%).", suma));
        }

        double kcalProteinas = caloriasTotales * (porcentajeProteinas / 100.0);
        double kcalCarbohidratos = caloriasTotales * (porcentajeCarbohidratos / 100.0);
        double kcalGrasas = caloriasTotales * (porcentajeGrasas / 100.0);

        double gramosProteinas = kcalProteinas / Alimento.KCAL_POR_GRAMO_PROTEINA;
        double gramosCarbohidratos = kcalCarbohidratos / Alimento.KCAL_POR_GRAMO_CARBOHIDRATO;
        double gramosGrasas = kcalGrasas / Alimento.KCAL_POR_GRAMO_GRASA;

        return new DistribucionMacros(
                caloriasTotales,
                porcentajeProteinas,
                porcentajeCarbohidratos,
                porcentajeGrasas,
                kcalProteinas,
                kcalCarbohidratos,
                kcalGrasas,
                gramosProteinas,
                gramosCarbohidratos,
                gramosGrasas
        );
    }

    private void validarPorcentaje(double porcentaje, String nombreMacro) {
        if (!Double.isFinite(porcentaje) || porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException(
                    "El porcentaje de " + nombreMacro + " debe estar entre 0 y 100.");
        }
    }
}
