package com.nutricion.model;

/**
 * Entrada individual en el registro diario, asociando un alimento con un tipo de comida.
 */
public record EntradaComida(TipoComida tipoComida, Alimento alimento) {

    public EntradaComida {
        if (tipoComida == null) {
            throw new IllegalArgumentException("El tipo de comida no puede ser nulo.");
        }
        if (alimento == null) {
            throw new IllegalArgumentException("El alimento no puede ser nulo.");
        }
    }
}
