package com.nutricion.model;

/**
 * Representa un alimento con su aporte calórico y de macronutrientes en gramos.
 */
public record Alimento(
        String nombre,
        double calorias,
        double proteinasG,
        double carbohidratosG,
        double grasasG
) {

    public static final double KCAL_POR_GRAMO_PROTEINA = 4.0;
    public static final double KCAL_POR_GRAMO_CARBOHIDRATO = 4.0;
    public static final double KCAL_POR_GRAMO_GRASA = 9.0;

    public Alimento {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del alimento no puede estar vacío.");
        }
        nombre = nombre.trim();
        validarNoNegativo(calorias, "Las calorías");
        validarNoNegativo(proteinasG, "Las proteínas");
        validarNoNegativo(carbohidratosG, "Los carbohidratos");
        validarNoNegativo(grasasG, "Las grasas");
    }

    /**
     * Crea un alimento calculando sus calorías automáticamente a partir de los gramos de macronutrientes
     * (4 kcal/g proteínas, 4 kcal/g carbohidratos, 9 kcal/g grasas).
     */
    public static Alimento desdeMacros(String nombre, double proteinasG, double carbohidratosG, double grasasG) {
        validarNoNegativo(proteinasG, "Las proteínas");
        validarNoNegativo(carbohidratosG, "Los carbohidratos");
        validarNoNegativo(grasasG, "Las grasas");
        double caloriasCalculadas = (proteinasG * KCAL_POR_GRAMO_PROTEINA)
                + (carbohidratosG * KCAL_POR_GRAMO_CARBOHIDRATO)
                + (grasasG * KCAL_POR_GRAMO_GRASA);
        return new Alimento(nombre, caloriasCalculadas, proteinasG, carbohidratosG, grasasG);
    }

    private static void validarNoNegativo(double valor, String campo) {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException(campo + " deben ser un número finito mayor o igual a 0.");
        }
    }
}
