package com.nutricion.service;

import com.nutricion.model.Alimento;
import com.nutricion.model.BalanceDiario;
import com.nutricion.model.DistribucionMacros;
import com.nutricion.model.EntradaComida;
import com.nutricion.model.ResumenDiario;
import com.nutricion.model.TipoComida;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona el registro diario de comidas, manteniendo el estado de los alimentos consumidos
 * y calculando sumatorias de calorías y macronutrientes (incluyendo manejo seguro de estado vacío).
 */
public class RegistroComidas {

    private final LocalDate fecha;
    private final List<EntradaComida> entradas;

    public RegistroComidas() {
        this(LocalDate.now());
    }

    public RegistroComidas(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del registro no puede ser nula.");
        }
        this.fecha = fecha;
        this.entradas = new ArrayList<>();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Agrega un alimento con categoría {@link TipoComida#OTRO}.
     */
    public void agregarAlimento(Alimento alimento) {
        agregarAlimento(TipoComida.OTRO, alimento);
    }

    /**
     * Agrega un alimento asociado a un momento de comida específico.
     */
    public void agregarAlimento(TipoComida tipoComida, Alimento alimento) {
        entradas.add(new EntradaComida(tipoComida, alimento));
    }

    /**
     * Elimina la entrada en la posición indicada (0-indexada).
     *
     * @param indice índice de la entrada a eliminar
     * @return la entrada eliminada
     * @throws IndexOutOfBoundsException si el registro está vacío o el índice está fuera de rango
     */
    public EntradaComida eliminarEntrada(int indice) {
        if (indice < 0 || indice >= entradas.size()) {
            throw new IndexOutOfBoundsException(
                    "Índice fuera de rango: " + indice + " (elementos registrados: " + entradas.size() + ").");
        }
        return entradas.remove(indice);
    }

    /**
     * Elimina todos los alimentos registrados del día, devolviendo el registro al estado vacío.
     */
    public void limpiar() {
        entradas.clear();
    }

    public boolean estaVacio() {
        return entradas.isEmpty();
    }

    public int cantidadAlimentos() {
        return entradas.size();
    }

    /**
     * Devuelve una vista inmutable de todas las entradas registradas en el día.
     */
    public List<EntradaComida> obtenerEntradas() {
        return List.copyOf(entradas);
    }

    /**
     * Devuelve una lista inmutable con todos los alimentos registrados.
     */
    public List<Alimento> obtenerAlimentos() {
        return entradas.stream()
                .map(EntradaComida::alimento)
                .toList();
    }

    /**
     * Devuelve una lista inmutable con los alimentos filtrados por tipo de comida.
     */
    public List<Alimento> obtenerAlimentosPorTipo(TipoComida tipoComida) {
        if (tipoComida == null) {
            throw new IllegalArgumentException("El tipo de comida no puede ser nulo.");
        }
        return entradas.stream()
                .filter(e -> e.tipoComida() == tipoComida)
                .map(EntradaComida::alimento)
                .toList();
    }

    public double totalCalorias() {
        return entradas.stream()
                .mapToDouble(e -> e.alimento().calorias())
                .sum();
    }

    public double totalProteinas() {
        return entradas.stream()
                .mapToDouble(e -> e.alimento().proteinasG())
                .sum();
    }

    public double totalCarbohidratos() {
        return entradas.stream()
                .mapToDouble(e -> e.alimento().carbohidratosG())
                .sum();
    }

    public double totalGrasas() {
        return entradas.stream()
                .mapToDouble(e -> e.alimento().grasasG())
                .sum();
    }

    /**
     * Genera un resumen consolidado del día. Si no hay alimentos registrados, todos los totales son 0.0.
     */
    public ResumenDiario obtenerResumen() {
        return new ResumenDiario(
                fecha,
                entradas.size(),
                totalCalorias(),
                totalProteinas(),
                totalCarbohidratos(),
                totalGrasas()
        );
    }

    /**
     * Compara lo consumido hasta el momento contra una meta de macronutrientes.
     * Valores positivos indican cuánto falta para alcanzar la meta; valores negativos indican exceso.
     */
    public BalanceDiario compararConObjetivo(DistribucionMacros objetivo) {
        if (objetivo == null) {
            throw new IllegalArgumentException("El objetivo de macronutrientes no puede ser nulo.");
        }
        return new BalanceDiario(
                objetivo.caloriasTotales() - totalCalorias(),
                objetivo.gramosProteinas() - totalProteinas(),
                objetivo.gramosCarbohidratos() - totalCarbohidratos(),
                objetivo.gramosGrasas() - totalGrasas()
        );
    }
}
