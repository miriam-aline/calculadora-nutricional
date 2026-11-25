package com.nutricion;

import com.nutricion.cli.ConsolaNutricion;
import com.nutricion.model.Alimento;
import com.nutricion.model.BalanceDiario;
import com.nutricion.model.DistribucionMacros;
import com.nutricion.model.NivelActividad;
import com.nutricion.model.PerfilUsuario;
import com.nutricion.model.ResumenDiario;
import com.nutricion.model.Sexo;
import com.nutricion.model.TipoComida;
import com.nutricion.service.CalculadoraGastoCalorico;
import com.nutricion.service.CalculadoraMacronutrientes;
import com.nutricion.service.CalculadoraTmb;
import com.nutricion.service.RegistroComidas;
import com.nutricion.web.ServidorWebNutricion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

/**
 * Punto de entrada de la aplicación de nutrición.
 * <ul>
 *   <li>Sin argumentos (o {@code --port <puerto>}): inicia la interfaz web local en {@code http://127.0.0.1:8080}.</li>
 *   <li>{@code --cli}: inicia la interfaz interactiva en consola.</li>
 *   <li>{@code --demo}: ejecuta una demostración rápida en consola.</li>
 * </ul>
 */
public class Main {

    public static void main(String[] args) {
        if (tieneBandera(args, "--demo")) {
            ejecutarDemo();
            return;
        }
        if (tieneBandera(args, "--cli")) {
            try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
                new ConsolaNutricion(scanner, System.out).iniciar();
            }
            return;
        }

        int puerto = obtenerPuerto(args);
        iniciarServidorWeb(puerto);
    }

    private static void iniciarServidorWeb(int puerto) {
        ServidorWebNutricion servidor = new ServidorWebNutricion(puerto);
        CountDownLatch cierre = new CountDownLatch(1);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            servidor.detener();
            cierre.countDown();
        }));

        try {
            servidor.iniciar();
            System.out.println("====================================================");
            System.out.println("  NutriCalc — Interfaz Web iniciada correctamente   ");
            System.out.println("  Abre en tu navegador: " + servidor.getUrlBase());
            System.out.println("  Presiona Ctrl+C para detener el servidor          ");
            System.out.println("====================================================");
            cierre.await();
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor web en el puerto " + puerto + ": " + e.getMessage());
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            servidor.detener();
        }
    }

    private static boolean tieneBandera(String[] args, String bandera) {
        for (String arg : args) {
            if (bandera.equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    private static int obtenerPuerto(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("--port".equalsIgnoreCase(args[i])) {
                try {
                    return Integer.parseInt(args[i + 1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Puerto inválido: '" + args[i + 1] + "'.");
                }
            }
        }
        return ServidorWebNutricion.PUERTO_DEFECTO;
    }

    private static void ejecutarDemo() {
        CalculadoraTmb calcTmb = new CalculadoraTmb();
        CalculadoraGastoCalorico calcGasto = new CalculadoraGastoCalorico(calcTmb);
        CalculadoraMacronutrientes calcMacros = new CalculadoraMacronutrientes();

        PerfilUsuario perfil = new PerfilUsuario(72.0, 176.0, 29, Sexo.MASCULINO);
        double tmb = calcTmb.calcular(perfil);
        double tdee = calcGasto.calcular(tmb, NivelActividad.MODERADO);
        DistribucionMacros objetivo = calcMacros.calcular(tdee, 30, 45, 25);

        RegistroComidas registro = new RegistroComidas();
        registro.agregarAlimento(TipoComida.DESAYUNO, Alimento.desdeMacros("Avena con proteína", 32, 55, 8));
        registro.agregarAlimento(TipoComida.ALMUERZO, Alimento.desdeMacros("Pechuga de pollo con arroz", 48, 65, 10));
        registro.agregarAlimento(TipoComida.CENA, Alimento.desdeMacros("Salmón con ensalada", 38, 18, 20));

        ResumenDiario resumen = registro.obtenerResumen();
        BalanceDiario balance = registro.compararConObjetivo(objetivo);

        System.out.println("=== DEMO CALCULADORA DE NUTRICIÓN ===");
        System.out.printf(Locale.US, "Perfil: %.1f kg, %.1f cm, %d años (%s)%n",
                perfil.pesoKg(), perfil.alturaCm(), perfil.edadAnios(), perfil.sexo().getEtiqueta());
        System.out.printf(Locale.US, "TMB (Mifflin-St Jeor): %.2f kcal/día%n", tmb);
        System.out.printf(Locale.US, "Gasto Calórico (%s): %.2f kcal/día%n",
                NivelActividad.MODERADO.getNombre(), tdee);
        System.out.printf(Locale.US, "Meta Macros (30/45/25): P %.1fg | C %.1fg | G %.1fg%n",
                objetivo.gramosProteinas(), objetivo.gramosCarbohidratos(), objetivo.gramosGrasas());
        System.out.printf(Locale.US, "Consumido (%d alimentos): %.1f kcal | P %.1fg | C %.1fg | G %.1fg%n",
                resumen.cantidadAlimentos(), resumen.totalCalorias(),
                resumen.totalProteinasG(), resumen.totalCarbohidratosG(), resumen.totalGrasasG());
        System.out.printf(Locale.US, "Restante del día: %.1f kcal | P %.1fg | C %.1fg | G %.1fg%n",
                balance.caloriasRestantes(), balance.proteinasRestantesG(),
                balance.carbohidratosRestantesG(), balance.grasasRestantesG());
    }
}
