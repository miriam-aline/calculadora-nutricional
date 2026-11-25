package com.nutricion.service;

import com.nutricion.model.PerfilUsuario;
import com.nutricion.model.Sexo;

/**
 * Calcula la Tasa Metabólica Basal (TMB) utilizando la fórmula de Mifflin-St Jeor:
 * <ul>
 *   <li>Hombres: (10 × peso en kg) + (6.25 × altura en cm) − (5 × edad en años) + 5</li>
 *   <li>Mujeres: (10 × peso en kg) + (6.25 × altura en cm) − (5 × edad en años) − 161</li>
 * </ul>
 */
public class CalculadoraTmb {

    private static final double FACTOR_PESO = 10.0;
    private static final double FACTOR_ALTURA = 6.25;
    private static final double FACTOR_EDAD = 5.0;
    private static final double AJUSTE_MASCULINO = 5.0;
    private static final double AJUSTE_FEMENINO = -161.0;

    /**
     * Calcula la TMB en kcal/día a partir de un {@link PerfilUsuario}.
     *
     * @param perfil perfil validado del usuario
     * @return TMB en kcal/día (siempre mayor que 0)
     * @throws IllegalArgumentException si el perfil es nulo o los valores producen una TMB no positiva
     */
    public double calcular(PerfilUsuario perfil) {
        if (perfil == null) {
            throw new IllegalArgumentException("El perfil de usuario no puede ser nulo.");
        }
        return calcular(perfil.pesoKg(), perfil.alturaCm(), perfil.edadAnios(), perfil.sexo());
    }

    /**
     * Calcula la TMB en kcal/día usando la fórmula Mifflin-St Jeor según el sexo.
     *
     * @param pesoKg    peso corporal en kilogramos (0 < pesoKg <= 500)
     * @param alturaCm  altura en centímetros (0 < alturaCm <= 300)
     * @param edadAnios edad en años (1 <= edadAnios <= 120)
     * @param sexo      sexo biológico ({@link Sexo#MASCULINO} o {@link Sexo#FEMENINO})
     * @return TMB en kcal/día
     * @throws IllegalArgumentException si algún parámetro es inválido o la TMB resultante es <= 0
     */
    public double calcular(double pesoKg, double alturaCm, int edadAnios, Sexo sexo) {
        // Reutiliza la validación estricta de PerfilUsuario
        PerfilUsuario perfilValidado = new PerfilUsuario(pesoKg, alturaCm, edadAnios, sexo);

        double base = (FACTOR_PESO * perfilValidado.pesoKg())
                + (FACTOR_ALTURA * perfilValidado.alturaCm())
                - (FACTOR_EDAD * perfilValidado.edadAnios());

        double ajusteSexo = switch (perfilValidado.sexo()) {
            case MASCULINO -> AJUSTE_MASCULINO;
            case FEMENINO -> AJUSTE_FEMENINO;
        };

        double tmb = base + ajusteSexo;
        if (tmb <= 0) {
            throw new IllegalArgumentException(
                    "Los datos ingresados producen una TMB no fisiológica (<= 0 kcal/día). Verifica peso, altura y edad.");
        }
        return tmb;
    }
}
