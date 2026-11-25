package com.nutricion.cli;

import com.nutricion.model.Alimento;
import com.nutricion.model.BalanceDiario;
import com.nutricion.model.DistribucionMacros;
import com.nutricion.model.EntradaComida;
import com.nutricion.model.NivelActividad;
import com.nutricion.model.PerfilUsuario;
import com.nutricion.model.ResumenDiario;
import com.nutricion.model.Sexo;
import com.nutricion.model.TipoComida;
import com.nutricion.service.CalculadoraGastoCalorico;
import com.nutricion.service.CalculadoraMacronutrientes;
import com.nutricion.service.CalculadoraTmb;
import com.nutricion.service.RegistroComidas;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Interfaz de consola interactiva para usar las calculadoras de nutrición y el registro diario de comidas.
 */
public class ConsolaNutricion {

    private final Scanner scanner;
    private final PrintStream salida;
    private final CalculadoraTmb calculadoraTmb;
    private final CalculadoraGastoCalorico calculadoraGasto;
    private final CalculadoraMacronutrientes calculadoraMacros;
    private final RegistroComidas registroComidas;

    private Double ultimaTmb;
    private Double ultimoGastoCalorico;
    private DistribucionMacros ultimoObjetivoMacros;

    public ConsolaNutricion(Scanner scanner, PrintStream salida) {
        this.scanner = scanner;
        this.salida = salida;
        this.calculadoraTmb = new CalculadoraTmb();
        this.calculadoraGasto = new CalculadoraGastoCalorico(calculadoraTmb);
        this.calculadoraMacros = new CalculadoraMacronutrientes();
        this.registroComidas = new RegistroComidas();
    }

    public void iniciar() {
        salida.println("====================================================");
        salida.println("       CALCULADORA DE NUTRICIÓN Y MACROS (JAVA)     ");
        salida.println("====================================================");

        boolean ejecutando = true;
        while (ejecutando) {
            mostrarMenu();
            String opcion = leerLinea("Selecciona una opción: ");
            if (opcion == null) {
                break;
            }

            switch (opcion.trim()) {
                case "1" -> flujoCalcularTmb();
                case "2" -> flujoCalcularGastoCalorico();
                case "3" -> flujoCalcularMacros();
                case "4" -> flujoAgregarAlimento();
                case "5" -> mostrarRegistroYResumen();
                case "6" -> flujoEliminarAlimento();
                case "7" -> flujoLimpiarRegistro();
                case "0" -> {
                    salida.println("¡Hasta pronto!");
                    ejecutando = false;
                }
                default -> salida.println("Opción no válida. Elige un número entre 0 y 7.");
            }
        }
    }

    private void mostrarMenu() {
        salida.println();
        salida.println("-------------------- MENÚ --------------------");
        salida.println("1. Calcular TMB (Fórmula Mifflin-St Jeor)");
        salida.println("2. Calcular Gasto Calórico Diario (TMB × actividad)");
        salida.println("3. Calcular distribución de Macronutrientes");
        salida.println("4. Registrar alimento del día");
        salida.println("5. Ver registro de comidas y resumen diario");
        salida.println("6. Eliminar alimento del registro");
        salida.println("7. Limpiar registro del día");
        salida.println("0. Salir");
        salida.println("----------------------------------------------");
    }

    private void flujoCalcularTmb() {
        try {
            double peso = leerDouble("Peso (kg): ");
            double altura = leerDouble("Altura (cm): ");
            int edad = leerEntero("Edad (años): ");
            Sexo sexo = leerSexo();

            PerfilUsuario perfil = new PerfilUsuario(peso, altura, edad, sexo);
            double tmb = calculadoraTmb.calcular(perfil);
            ultimaTmb = tmb;

            salida.printf(Locale.US, "-> TMB (%s): %.2f kcal/día%n", sexo.getEtiqueta(), tmb);
        } catch (IllegalArgumentException e) {
            salida.println("Error de validación: " + e.getMessage());
        }
    }

    private void flujoCalcularGastoCalorico() {
        try {
            double tmb;
            if (ultimaTmb != null) {
                String usarAnterior = leerLinea(String.format(
                        Locale.US, "¿Usar última TMB calculada (%.2f kcal)? (s/n): ", ultimaTmb));
                if (usarAnterior != null && usarAnterior.trim().equalsIgnoreCase("s")) {
                    tmb = ultimaTmb;
                } else {
                    tmb = leerDouble("Ingresa tu TMB (kcal/día): ");
                }
            } else {
                tmb = leerDouble("Ingresa tu TMB (kcal/día): ");
            }

            NivelActividad nivel = leerNivelActividad();
            double gasto = calculadoraGasto.calcular(tmb, nivel);
            ultimoGastoCalorico = gasto;

            salida.printf(Locale.US, "-> Gasto calórico diario (%s, factor %.3f): %.2f kcal/día%n",
                    nivel.getNombre(), nivel.getFactor(), gasto);
        } catch (IllegalArgumentException e) {
            salida.println("Error de validación: " + e.getMessage());
        }
    }

    private void flujoCalcularMacros() {
        try {
            double calorias;
            if (ultimoGastoCalorico != null) {
                String usarAnterior = leerLinea(String.format(
                        Locale.US, "¿Usar último gasto calórico calculado (%.2f kcal)? (s/n): ", ultimoGastoCalorico));
                if (usarAnterior != null && usarAnterior.trim().equalsIgnoreCase("s")) {
                    calorias = ultimoGastoCalorico;
                } else {
                    calorias = leerDouble("Calorías objetivo diarias: ");
                }
            } else {
                calorias = leerDouble("Calorías objetivo diarias: ");
            }

            double pctProt = leerDouble("Porcentaje de proteínas (%): ");
            double pctCarb = leerDouble("Porcentaje de carbohidratos (%): ");
            double pctGrasas = leerDouble("Porcentaje de grasas (%): ");

            DistribucionMacros distribucion = calculadoraMacros.calcular(calorias, pctProt, pctCarb, pctGrasas);
            ultimoObjetivoMacros = distribucion;

            salida.println("-> Distribución diaria de macronutrientes:");
            salida.printf(Locale.US, "   Proteínas (%.1f%%):      %.1f g (%.1f kcal)%n",
                    distribucion.porcentajeProteinas(), distribucion.gramosProteinas(), distribucion.caloriasProteinas());
            salida.printf(Locale.US, "   Carbohidratos (%.1f%%):  %.1f g (%.1f kcal)%n",
                    distribucion.porcentajeCarbohidratos(), distribucion.gramosCarbohidratos(), distribucion.caloriasCarbohidratos());
            salida.printf(Locale.US, "   Grasas (%.1f%%):         %.1f g (%.1f kcal)%n",
                    distribucion.porcentajeGrasas(), distribucion.gramosGrasas(), distribucion.caloriasGrasas());
        } catch (IllegalArgumentException e) {
            salida.println("Error de validación: " + e.getMessage());
        }
    }

    private void flujoAgregarAlimento() {
        try {
            TipoComida tipo = leerTipoComida();
            String nombre = leerLinea("Nombre del alimento: ");
            double proteinas = leerDouble("Proteínas (g): ");
            double carbohidratos = leerDouble("Carbohidratos (g): ");
            double grasas = leerDouble("Grasas (g): ");

            String calcularAuto = leerLinea("¿Calcular calorías automáticamente desde macros (4/4/9)? (s/n): ");
            Alimento alimento;
            if (calcularAuto != null && calcularAuto.trim().equalsIgnoreCase("n")) {
                double calorias = leerDouble("Calorías (kcal): ");
                alimento = new Alimento(nombre, calorias, proteinas, carbohidratos, grasas);
            } else {
                alimento = Alimento.desdeMacros(nombre, proteinas, carbohidratos, grasas);
            }

            registroComidas.agregarAlimento(tipo, alimento);
            salida.printf(Locale.US, "-> Alimento agregado [%s]: %s (%.1f kcal)%n",
                    tipo.getEtiqueta(), alimento.nombre(), alimento.calorias());
        } catch (IllegalArgumentException e) {
            salida.println("Error de validación: " + e.getMessage());
        }
    }

    private void mostrarRegistroYResumen() {
        ResumenDiario resumen = registroComidas.obtenerResumen();
        salida.println("Registro del día: " + resumen.fecha());

        if (resumen.estaVacio()) {
            salida.println("No hay alimentos registrados hoy.");
            salida.println("Totales: 0.0 kcal | P: 0.0 g | C: 0.0 g | G: 0.0 g");
            return;
        }

        List<EntradaComida> entradas = registroComidas.obtenerEntradas();
        for (int i = 0; i < entradas.size(); i++) {
            EntradaComida entrada = entradas.get(i);
            Alimento a = entrada.alimento();
            salida.printf(Locale.US, "  %d. [%s] %s - %.1f kcal (P: %.1fg, C: %.1fg, G: %.1fg)%n",
                    i + 1, entrada.tipoComida().getEtiqueta(), a.nombre(),
                    a.calorias(), a.proteinasG(), a.carbohidratosG(), a.grasasG());
        }

        salida.printf(Locale.US, "Totales (%d alimentos): %.1f kcal | P: %.1fg | C: %.1fg | G: %.1fg%n",
                resumen.cantidadAlimentos(),
                resumen.totalCalorias(),
                resumen.totalProteinasG(),
                resumen.totalCarbohidratosG(),
                resumen.totalGrasasG());

        if (ultimoObjetivoMacros != null) {
            BalanceDiario balance = registroComidas.compararConObjetivo(ultimoObjetivoMacros);
            salida.printf(Locale.US, "Restante vs meta: %.1f kcal | P: %.1fg | C: %.1fg | G: %.1fg%n",
                    balance.caloriasRestantes(),
                    balance.proteinasRestantesG(),
                    balance.carbohidratosRestantesG(),
                    balance.grasasRestantesG());
        }
    }

    private void flujoEliminarAlimento() {
        if (registroComidas.estaVacio()) {
            salida.println("El registro está vacío; no hay alimentos para eliminar.");
            return;
        }
        mostrarRegistroYResumen();
        try {
            int numero = leerEntero("Número de alimento a eliminar: ");
            EntradaComida eliminada = registroComidas.eliminarEntrada(numero - 1);
            salida.println("-> Eliminado: " + eliminada.alimento().nombre());
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            salida.println("No se pudo eliminar: " + e.getMessage());
        }
    }

    private void flujoLimpiarRegistro() {
        registroComidas.limpiar();
        salida.println("-> Registro diario limpiado.");
    }

    private Sexo leerSexo() {
        salida.println("Sexo: 1) Masculino  2) Femenino");
        String opcion = leerLinea("Elige opción (1-2): ");
        if ("1".equals(opcion != null ? opcion.trim() : "")) {
            return Sexo.MASCULINO;
        }
        if ("2".equals(opcion != null ? opcion.trim() : "")) {
            return Sexo.FEMENINO;
        }
        throw new IllegalArgumentException("Selección de sexo inválida. Usa 1 o 2.");
    }

    private NivelActividad leerNivelActividad() {
        NivelActividad[] niveles = NivelActividad.values();
        salida.println("Niveles de actividad:");
        for (int i = 0; i < niveles.length; i++) {
            salida.printf(Locale.US, "  %d) %s (×%.3f) - %s%n",
                    i + 1, niveles[i].getNombre(), niveles[i].getFactor(), niveles[i].getDescripcion());
        }
        int seleccion = leerEntero("Elige nivel (1-" + niveles.length + "): ");
        if (seleccion < 1 || seleccion > niveles.length) {
            throw new IllegalArgumentException("Selección de nivel de actividad fuera de rango.");
        }
        return niveles[seleccion - 1];
    }

    private TipoComida leerTipoComida() {
        TipoComida[] tipos = TipoComida.values();
        salida.println("Tipo de comida:");
        for (int i = 0; i < tipos.length; i++) {
            salida.printf("  %d) %s%n", i + 1, tipos[i].getEtiqueta());
        }
        int seleccion = leerEntero("Elige tipo (1-" + tipos.length + "): ");
        if (seleccion < 1 || seleccion > tipos.length) {
            throw new IllegalArgumentException("Selección de tipo de comida fuera de rango.");
        }
        return tipos[seleccion - 1];
    }

    private String leerLinea(String prompt) {
        salida.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    private double leerDouble(String prompt) {
        String entrada = leerLinea(prompt);
        if (entrada == null || entrada.isBlank()) {
            throw new IllegalArgumentException("Se esperaba un valor numérico.");
        }
        try {
            return Double.parseDouble(entrada.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numérico inválido: '" + entrada.trim() + "'.");
        }
    }

    private int leerEntero(String prompt) {
        String entrada = leerLinea(prompt);
        if (entrada == null || entrada.isBlank()) {
            throw new IllegalArgumentException("Se esperaba un número entero.");
        }
        try {
            return Integer.parseInt(entrada.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número entero inválido: '" + entrada.trim() + "'.");
        }
    }
}
