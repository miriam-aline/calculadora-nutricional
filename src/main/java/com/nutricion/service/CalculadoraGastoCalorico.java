package com.nutricion.service;

import com.nutricion.model.NivelActividad;
import com.nutricion.model.PerfilUsuario;

/**
 * Calcula el gasto calórico diario total (TDEE) multiplicando la TMB por el factor de actividad física.
 */
public class CalculadoraGastoCalorico {

    private final CalculadoraTmb calculadoraTmb;

    public CalculadoraGastoCalorico() {
        this(new CalculadoraTmb());
    }

    public CalculadoraGastoCalorico(CalculadoraTmb calculadoraTmb) {
        if (calculadoraTmb == null) {
            throw new IllegalArgumentException("La calculadora de TMB no puede ser nula.");
        }
        this.calculadoraTmb = calculadoraTmb;
    }

    /**
     * Calcula el gasto calórico diario a partir de una TMB previamente calculada y un nivel de actividad.
     *
     * @param tmb            tasa metabólica basal en kcal/día (> 0 y finita)
     * @param nivelActividad nivel de actividad física
     * @return gasto calórico diario total en kcal/día
     */
    public double calcular(double tmb, NivelActividad nivelActividad) {
        if (!Double.isFinite(tmb) || tmb <= 0) {
            throw new IllegalArgumentException("La TMB debe ser un número finito mayor que 0.");
        }
        if (nivelActividad == null) {
            throw new IllegalArgumentException("El nivel de actividad no puede ser nulo.");
        }
        return tmb * nivelActividad.getFactor();
    }

    /**
     * Calcula directamente el gasto calórico diario a partir del perfil del usuario y su nivel de actividad.
     *
     * @param perfil         perfil antropométrico del usuario
     * @param nivelActividad nivel de actividad física
     * @return gasto calórico diario total en kcal/día
     */
    public double calcular(PerfilUsuario perfil, NivelActividad nivelActividad) {
        double tmb = calculadoraTmb.calcular(perfil);
        return calcular(tmb, nivelActividad);
    }
}
