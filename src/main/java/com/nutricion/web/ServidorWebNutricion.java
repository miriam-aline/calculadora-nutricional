package com.nutricion.web;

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
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Servidor HTTP embebido nativo de Java (sin dependencias externas) que expone la interfaz web
 * y los endpoints JSON de la calculadora de nutrición estrictamente sobre 127.0.0.1.
 *
 * TODO(security): Esta aplicación está diseñada para uso local de un solo usuario en 127.0.0.1
 * sin persistencia externa ni cuentas de usuario. Si alguna vez se despliega en red/producción,
 * agregar HTTPS/TLS, autenticación multiusuario con sesiones persistentes y gestión de secretos en KMS.
 */
public class ServidorWebNutricion {

    public static final String HOST_LOCAL = "127.0.0.1";
    public static final int PUERTO_DEFECTO = 8080;

    private static final int MAX_BODY_BYTES = 16 * 1024;
    private static final int MAX_PETICIONES_POR_MINUTO = 180;
    private static final long VENTANA_RATE_LIMIT_MS = 60_000L;

    private static final String CSP_ESTRICTA =
            "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; "
                    + "font-src 'self'; connect-src 'self'; object-src 'none'; frame-ancestors 'none'; "
                    + "base-uri 'self'; form-action 'self'";

    private static final Map<String, RecursoEstatico> RECURSOS_ESTATICOS = Map.of(
            "/", new RecursoEstatico("/web/index.html", "text/html; charset=UTF-8"),
            "/index.html", new RecursoEstatico("/web/index.html", "text/html; charset=UTF-8"),
            "/styles.css", new RecursoEstatico("/web/styles.css", "text/css; charset=UTF-8"),
            "/app.js", new RecursoEstatico("/web/app.js", "application/javascript; charset=UTF-8")
    );

    private final int puerto;
    private final CalculadoraTmb calculadoraTmb;
    private final CalculadoraGastoCalorico calculadoraGasto;
    private final CalculadoraMacronutrientes calculadoraMacros;
    private final RegistroComidas registroComidas;
    private final String csrfToken;
    private final Deque<Long> marcasTiempoPeticiones;

    private DistribucionMacros metaActual;
    private HttpServer servidor;

    public ServidorWebNutricion(int puerto) {
        if (puerto < 1024 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 1024 y 65535.");
        }
        this.puerto = puerto;
        this.calculadoraTmb = new CalculadoraTmb();
        this.calculadoraGasto = new CalculadoraGastoCalorico(calculadoraTmb);
        this.calculadoraMacros = new CalculadoraMacronutrientes();
        this.registroComidas = new RegistroComidas();
        this.csrfToken = generarTokenSeguro();
        this.marcasTiempoPeticiones = new ArrayDeque<>();
    }

    public void iniciar() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(HOST_LOCAL, puerto), 0);
        servidor.setExecutor(Executors.newFixedThreadPool(4));

        servidor.createContext("/", this::manejarEstaticos);
        servidor.createContext("/api/config", exchange -> ejecutarApi(exchange, "GET", this::manejarConfig));
        servidor.createContext("/api/tmb", exchange -> ejecutarApi(exchange, "POST", this::manejarTmb));
        servidor.createContext("/api/gasto-calorico", exchange -> ejecutarApi(exchange, "POST", this::manejarGastoCalorico));
        servidor.createContext("/api/macros", exchange -> ejecutarApi(exchange, "POST", this::manejarMacros));
        servidor.createContext("/api/comidas", exchange -> ejecutarApi(exchange, "GET", this::manejarObtenerComidas));
        servidor.createContext("/api/comidas/agregar", exchange -> ejecutarApi(exchange, "POST", this::manejarAgregarComida));
        servidor.createContext("/api/comidas/eliminar", exchange -> ejecutarApi(exchange, "POST", this::manejarEliminarComida));
        servidor.createContext("/api/comidas/limpiar", exchange -> ejecutarApi(exchange, "POST", this::manejarLimpiarComidas));

        servidor.start();
    }

    public void detener() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    public String getUrlBase() {
        return "http://" + HOST_LOCAL + ":" + puerto;
    }

    private void manejarEstaticos(HttpExchange exchange) throws IOException {
        try {
            aplicarCabecerasSeguridad(exchange.getResponseHeaders());
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                enviarJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
                return;
            }
            if (!validarHostLocal(exchange)) {
                enviarJson(exchange, 403, "{\"error\":\"Host no autorizado\"}");
                return;
            }

            String ruta = exchange.getRequestURI().getPath();
            RecursoEstatico recurso = RECURSOS_ESTATICOS.get(ruta);
            if (recurso == null) {
                enviarJson(exchange, 404, "{\"error\":\"Recurso no encontrado\"}");
                return;
            }

            byte[] contenido = leerRecursoClasspath(recurso.rutaClasspath());
            if (contenido == null) {
                enviarJson(exchange, 404, "{\"error\":\"Recurso no disponible\"}");
                return;
            }

            exchange.getResponseHeaders().set("Content-Type", recurso.contentType());
            exchange.sendResponseHeaders(200, contenido.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(contenido);
            }
        } catch (Exception e) {
            enviarJson(exchange, 500, "{\"error\":\"Error interno del servidor\"}");
        } finally {
            exchange.close();
        }
    }

    private void ejecutarApi(HttpExchange exchange, String metodoPermitido, ManejadorApi manejador) throws IOException {
        try {
            aplicarCabecerasSeguridad(exchange.getResponseHeaders());

            if (!metodoPermitido.equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", metodoPermitido);
                enviarJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
                return;
            }

            if (!validarHostLocal(exchange) || !validarOrigenLocal(exchange)) {
                enviarJson(exchange, 403, "{\"error\":\"Origen o host no autorizado\"}");
                return;
            }

            if (!permitirPorRateLimit()) {
                enviarJson(exchange, 429, "{\"error\":\"Demasiadas peticiones. Intenta de nuevo en unos segundos.\"}");
                return;
            }

            if ("POST".equalsIgnoreCase(metodoPermitido) && !validarCsrf(exchange)) {
                enviarJson(exchange, 403, "{\"error\":\"Token CSRF inválido o ausente\"}");
                return;
            }

            manejador.manejar(exchange);
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            enviarJson(exchange, 400, "{\"error\":" + JsonUtil.escapar(e.getMessage()) + "}");
        } catch (Exception e) {
            enviarJson(exchange, 500, "{\"error\":\"Error interno del servidor\"}");
        } finally {
            exchange.close();
        }
    }

    private void manejarConfig(HttpExchange exchange) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"csrfToken\":").append(JsonUtil.escapar(csrfToken)).append(",");
        sb.append("\"nivelesActividad\":[");
        NivelActividad[] niveles = NivelActividad.values();
        for (int i = 0; i < niveles.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            NivelActividad n = niveles[i];
            sb.append("{")
                    .append("\"codigo\":").append(JsonUtil.escapar(n.name())).append(",")
                    .append("\"nombre\":").append(JsonUtil.escapar(n.getNombre())).append(",")
                    .append("\"descripcion\":").append(JsonUtil.escapar(n.getDescripcion())).append(",")
                    .append("\"factor\":").append(JsonUtil.numero(n.getFactor()))
                    .append("}");
        }
        sb.append("],\"tiposComida\":[");
        TipoComida[] tipos = TipoComida.values();
        for (int i = 0; i < tipos.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            TipoComida t = tipos[i];
            sb.append("{")
                    .append("\"codigo\":").append(JsonUtil.escapar(t.name())).append(",")
                    .append("\"etiqueta\":").append(JsonUtil.escapar(t.getEtiqueta()))
                    .append("}");
        }
        sb.append("]}");
        enviarJson(exchange, 200, sb.toString());
    }

    private void manejarTmb(HttpExchange exchange) throws IOException {
        Map<String, Object> body = leerJsonBody(exchange);
        double pesoKg = JsonUtil.obtenerDouble(body, "pesoKg");
        double alturaCm = JsonUtil.obtenerDouble(body, "alturaCm");
        int edadAnios = JsonUtil.obtenerEntero(body, "edadAnios");
        Sexo sexo = parsearSexo(JsonUtil.obtenerTexto(body, "sexo"));

        PerfilUsuario perfil = new PerfilUsuario(pesoKg, alturaCm, edadAnios, sexo);
        double tmb = calculadoraTmb.calcular(perfil);

        String respuesta = "{"
                + "\"tmb\":" + JsonUtil.numero(tmb) + ","
                + "\"sexo\":" + JsonUtil.escapar(sexo.name()) + ","
                + "\"sexoEtiqueta\":" + JsonUtil.escapar(sexo.getEtiqueta())
                + "}";
        enviarJson(exchange, 200, respuesta);
    }

    private void manejarGastoCalorico(HttpExchange exchange) throws IOException {
        Map<String, Object> body = leerJsonBody(exchange);
        double tmb = JsonUtil.obtenerDouble(body, "tmb");
        NivelActividad nivel = parsearNivelActividad(JsonUtil.obtenerTexto(body, "nivelActividad"));

        double gasto = calculadoraGasto.calcular(tmb, nivel);
        String respuesta = "{"
                + "\"tmb\":" + JsonUtil.numero(tmb) + ","
                + "\"nivelActividad\":" + JsonUtil.escapar(nivel.name()) + ","
                + "\"nivelNombre\":" + JsonUtil.escapar(nivel.getNombre()) + ","
                + "\"factor\":" + JsonUtil.numero(nivel.getFactor()) + ","
                + "\"gastoCalorico\":" + JsonUtil.numero(gasto)
                + "}";
        enviarJson(exchange, 200, respuesta);
    }

    private void manejarMacros(HttpExchange exchange) throws IOException {
        Map<String, Object> body = leerJsonBody(exchange);
        double calorias = JsonUtil.obtenerDouble(body, "caloriasTotales");
        double pctProteinas = JsonUtil.obtenerDouble(body, "porcentajeProteinas");
        double pctCarbohidratos = JsonUtil.obtenerDouble(body, "porcentajeCarbohidratos");
        double pctGrasas = JsonUtil.obtenerDouble(body, "porcentajeGrasas");

        DistribucionMacros distribucion = calculadoraMacros.calcular(
                calorias, pctProteinas, pctCarbohidratos, pctGrasas);

        synchronized (registroComidas) {
            this.metaActual = distribucion;
        }

        enviarJson(exchange, 200, serializarDistribucionMacros(distribucion));
    }

    private void manejarObtenerComidas(HttpExchange exchange) throws IOException {
        String respuesta;
        synchronized (registroComidas) {
            respuesta = serializarEstadoRegistro();
        }
        enviarJson(exchange, 200, respuesta);
    }

    private void manejarAgregarComida(HttpExchange exchange) throws IOException {
        Map<String, Object> body = leerJsonBody(exchange);
        TipoComida tipo = parsearTipoComida(JsonUtil.obtenerTexto(body, "tipoComida"));
        String nombre = JsonUtil.obtenerTexto(body, "nombre");
        double proteinasG = JsonUtil.obtenerDouble(body, "proteinasG");
        double carbohidratosG = JsonUtil.obtenerDouble(body, "carbohidratosG");
        double grasasG = JsonUtil.obtenerDouble(body, "grasasG");
        boolean calcularCaloriasAuto = JsonUtil.obtenerBooleano(body, "calcularCaloriasAuto", true);

        Alimento alimento;
        if (calcularCaloriasAuto) {
            alimento = Alimento.desdeMacros(nombre, proteinasG, carbohidratosG, grasasG);
        } else {
            double calorias = JsonUtil.obtenerDouble(body, "calorias");
            alimento = new Alimento(nombre, calorias, proteinasG, carbohidratosG, grasasG);
        }

        String respuesta;
        synchronized (registroComidas) {
            registroComidas.agregarAlimento(tipo, alimento);
            respuesta = serializarEstadoRegistro();
        }
        enviarJson(exchange, 200, respuesta);
    }

    private void manejarEliminarComida(HttpExchange exchange) throws IOException {
        Map<String, Object> body = leerJsonBody(exchange);
        int indice = JsonUtil.obtenerEntero(body, "indice");

        String respuesta;
        synchronized (registroComidas) {
            registroComidas.eliminarEntrada(indice);
            respuesta = serializarEstadoRegistro();
        }
        enviarJson(exchange, 200, respuesta);
    }

    private void manejarLimpiarComidas(HttpExchange exchange) throws IOException {
        String respuesta;
        synchronized (registroComidas) {
            registroComidas.limpiar();
            respuesta = serializarEstadoRegistro();
        }
        enviarJson(exchange, 200, respuesta);
    }

    private String serializarEstadoRegistro() {
        ResumenDiario resumen = registroComidas.obtenerResumen();
        List<EntradaComida> entradas = registroComidas.obtenerEntradas();

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"fecha\":").append(JsonUtil.escapar(resumen.fecha().toString())).append(",");
        sb.append("\"vacio\":").append(resumen.estaVacio()).append(",");
        sb.append("\"cantidadAlimentos\":").append(resumen.cantidadAlimentos()).append(",");
        sb.append("\"totalCalorias\":").append(JsonUtil.numero(resumen.totalCalorias())).append(",");
        sb.append("\"totalProteinasG\":").append(JsonUtil.numero(resumen.totalProteinasG())).append(",");
        sb.append("\"totalCarbohidratosG\":").append(JsonUtil.numero(resumen.totalCarbohidratosG())).append(",");
        sb.append("\"totalGrasasG\":").append(JsonUtil.numero(resumen.totalGrasasG())).append(",");

        sb.append("\"entradas\":[");
        for (int i = 0; i < entradas.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            EntradaComida e = entradas.get(i);
            Alimento a = e.alimento();
            sb.append("{")
                    .append("\"indice\":").append(i).append(",")
                    .append("\"tipoComida\":").append(JsonUtil.escapar(e.tipoComida().name())).append(",")
                    .append("\"tipoEtiqueta\":").append(JsonUtil.escapar(e.tipoComida().getEtiqueta())).append(",")
                    .append("\"nombre\":").append(JsonUtil.escapar(a.nombre())).append(",")
                    .append("\"calorias\":").append(JsonUtil.numero(a.calorias())).append(",")
                    .append("\"proteinasG\":").append(JsonUtil.numero(a.proteinasG())).append(",")
                    .append("\"carbohidratosG\":").append(JsonUtil.numero(a.carbohidratosG())).append(",")
                    .append("\"grasasG\":").append(JsonUtil.numero(a.grasasG()))
                    .append("}");
        }
        sb.append("],");

        if (metaActual != null) {
            BalanceDiario balance = registroComidas.compararConObjetivo(metaActual);
            sb.append("\"meta\":").append(serializarDistribucionMacros(metaActual)).append(",");
            sb.append("\"balance\":{")
                    .append("\"caloriasRestantes\":").append(JsonUtil.numero(balance.caloriasRestantes())).append(",")
                    .append("\"proteinasRestantesG\":").append(JsonUtil.numero(balance.proteinasRestantesG())).append(",")
                    .append("\"carbohidratosRestantesG\":").append(JsonUtil.numero(balance.carbohidratosRestantesG())).append(",")
                    .append("\"grasasRestantesG\":").append(JsonUtil.numero(balance.grasasRestantesG()))
                    .append("}");
        } else {
            sb.append("\"meta\":null,\"balance\":null");
        }

        sb.append("}");
        return sb.toString();
    }

    private String serializarDistribucionMacros(DistribucionMacros d) {
        return "{"
                + "\"caloriasTotales\":" + JsonUtil.numero(d.caloriasTotales()) + ","
                + "\"porcentajeProteinas\":" + JsonUtil.numero(d.porcentajeProteinas()) + ","
                + "\"porcentajeCarbohidratos\":" + JsonUtil.numero(d.porcentajeCarbohidratos()) + ","
                + "\"porcentajeGrasas\":" + JsonUtil.numero(d.porcentajeGrasas()) + ","
                + "\"caloriasProteinas\":" + JsonUtil.numero(d.caloriasProteinas()) + ","
                + "\"caloriasCarbohidratos\":" + JsonUtil.numero(d.caloriasCarbohidratos()) + ","
                + "\"caloriasGrasas\":" + JsonUtil.numero(d.caloriasGrasas()) + ","
                + "\"gramosProteinas\":" + JsonUtil.numero(d.gramosProteinas()) + ","
                + "\"gramosCarbohidratos\":" + JsonUtil.numero(d.gramosCarbohidratos()) + ","
                + "\"gramosGrasas\":" + JsonUtil.numero(d.gramosGrasas())
                + "}";
    }

    private Map<String, Object> leerJsonBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[2048];
            int total = 0;
            int leidos;
            while ((leidos = is.read(buffer)) != -1) {
                total += leidos;
                if (total > MAX_BODY_BYTES) {
                    throw new IllegalArgumentException("El cuerpo de la petición excede el tamaño máximo permitido.");
                }
                baos.write(buffer, 0, leidos);
            }
            return JsonUtil.parsearObjetoPlano(baos.toString(StandardCharsets.UTF_8));
        }
    }

    private void aplicarCabecerasSeguridad(Headers headers) {
        headers.set("Content-Security-Policy", CSP_ESTRICTA);
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("X-Frame-Options", "DENY");
        headers.set("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
        headers.set("Referrer-Policy", "no-referrer");
        headers.set("Cache-Control", "no-store");
    }

    private boolean validarHostLocal(HttpExchange exchange) {
        String host = exchange.getRequestHeaders().getFirst("Host");
        if (host == null) {
            return false;
        }
        String esperadoIp = HOST_LOCAL + ":" + puerto;
        String esperadoLocalhost = "localhost:" + puerto;
        return host.equalsIgnoreCase(esperadoIp) || host.equalsIgnoreCase(esperadoLocalhost);
    }

    private boolean validarOrigenLocal(HttpExchange exchange) {
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        if (origin == null || origin.isBlank()) {
            return true;
        }
        String esperadoIp = "http://" + HOST_LOCAL + ":" + puerto;
        String esperadoLocalhost = "http://localhost:" + puerto;
        return origin.equalsIgnoreCase(esperadoIp) || origin.equalsIgnoreCase(esperadoLocalhost);
    }

    private boolean validarCsrf(HttpExchange exchange) {
        String recibido = exchange.getRequestHeaders().getFirst("X-CSRF-Token");
        if (recibido == null || recibido.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                csrfToken.getBytes(StandardCharsets.UTF_8),
                recibido.getBytes(StandardCharsets.UTF_8));
    }

    private synchronized boolean permitirPorRateLimit() {
        long ahora = System.currentTimeMillis();
        while (!marcasTiempoPeticiones.isEmpty() && (ahora - marcasTiempoPeticiones.peekFirst()) > VENTANA_RATE_LIMIT_MS) {
            marcasTiempoPeticiones.removeFirst();
        }
        if (marcasTiempoPeticiones.size() >= MAX_PETICIONES_POR_MINUTO) {
            return false;
        }
        marcasTiempoPeticiones.addLast(ahora);
        return true;
    }

    private void enviarJson(HttpExchange exchange, int codigoEstado, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(codigoEstado, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private byte[] leerRecursoClasspath(String ruta) throws IOException {
        try (InputStream is = getClass().getResourceAsStream(ruta)) {
            if (is == null) {
                return null;
            }
            return is.readAllBytes();
        }
    }

    private static Sexo parsearSexo(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El sexo es obligatorio.");
        }
        try {
            return Sexo.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Sexo inválido. Valores permitidos: MASCULINO, FEMENINO.");
        }
    }

    private static NivelActividad parsearNivelActividad(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El nivel de actividad es obligatorio.");
        }
        try {
            return NivelActividad.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Nivel de actividad inválido.");
        }
    }

    private static TipoComida parsearTipoComida(String valor) {
        if (valor == null || valor.isBlank()) {
            return TipoComida.OTRO;
        }
        try {
            return TipoComida.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tipo de comida inválido.");
        }
    }

    private static String generarTokenSeguro() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private record RecursoEstatico(String rutaClasspath, String contentType) {
    }

    @FunctionalInterface
    private interface ManejadorApi {
        void manejar(HttpExchange exchange) throws IOException;
    }
}
