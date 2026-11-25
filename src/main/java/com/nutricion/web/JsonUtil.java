package com.nutricion.web;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Utilidad ligera y sin dependencias para serializar respuestas JSON seguras
 * y analizar objetos JSON planos enviados por el frontend.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String escapar(String texto) {
        if (texto == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(texto.length() + 2);
        sb.append('"');
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    public static String numero(double valor) {
        if (!Double.isFinite(valor)) {
            return "0";
        }
        if (valor == Math.rint(valor) && Math.abs(valor) < 1e15) {
            return String.format(Locale.US, "%.1f", valor);
        }
        return String.format(Locale.US, "%.4f", valor);
    }

    /**
     * Analiza un objeto JSON plano ({ "clave": valor, ... }) con valores string, número, booleano o null.
     */
    public static Map<String, Object> parsearObjetoPlano(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("El cuerpo JSON no puede estar vacío.");
        }
        Parser parser = new Parser(json);
        Map<String, Object> resultado = parser.leerObjeto();
        parser.saltarEspacios();
        if (!parser.esFin()) {
            throw new IllegalArgumentException("Contenido inesperado al final del JSON.");
        }
        return resultado;
    }

    public static String obtenerTexto(Map<String, Object> mapa, String clave) {
        Object valor = mapa.get(clave);
        if (valor == null) {
            return null;
        }
        if (valor instanceof String s) {
            return s;
        }
        throw new IllegalArgumentException("El campo '" + clave + "' debe ser texto.");
    }

    public static double obtenerDouble(Map<String, Object> mapa, String clave) {
        Object valor = mapa.get(clave);
        if (valor instanceof Number n) {
            return n.doubleValue();
        }
        if (valor instanceof String s && !s.isBlank()) {
            try {
                return Double.parseDouble(s.trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El campo '" + clave + "' debe ser un número válido.");
            }
        }
        throw new IllegalArgumentException("El campo numérico '" + clave + "' es obligatorio.");
    }

    public static int obtenerEntero(Map<String, Object> mapa, String clave) {
        double valor = obtenerDouble(mapa, clave);
        if (!Double.isFinite(valor) || valor != Math.floor(valor) || valor < Integer.MIN_VALUE || valor > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("El campo '" + clave + "' debe ser un número entero.");
        }
        return (int) valor;
    }

    public static boolean obtenerBooleano(Map<String, Object> mapa, String clave, boolean defecto) {
        Object valor = mapa.get(clave);
        if (valor == null) {
            return defecto;
        }
        if (valor instanceof Boolean b) {
            return b;
        }
        throw new IllegalArgumentException("El campo '" + clave + "' debe ser booleano.");
    }

    private static final class Parser {
        private final String src;
        private int pos;

        Parser(String src) {
            this.src = src;
        }

        boolean esFin() {
            return pos >= src.length();
        }

        void saltarEspacios() {
            while (!esFin() && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }

        Map<String, Object> leerObjeto() {
            saltarEspacios();
            esperar('{');
            Map<String, Object> mapa = new LinkedHashMap<>();
            saltarEspacios();
            if (!esFin() && src.charAt(pos) == '}') {
                pos++;
                return mapa;
            }
            while (true) {
                saltarEspacios();
                String clave = leerCadena();
                saltarEspacios();
                esperar(':');
                saltarEspacios();
                Object valor = leerValor();
                mapa.put(clave, valor);
                saltarEspacios();
                if (esFin()) {
                    throw new IllegalArgumentException("JSON incompleto: se esperaba '}' o ','.");
                }
                char c = src.charAt(pos);
                if (c == '}') {
                    pos++;
                    return mapa;
                }
                if (c == ',') {
                    pos++;
                } else {
                    throw new IllegalArgumentException("Carácter inesperado en JSON: '" + c + "'.");
                }
            }
        }

        private Object leerValor() {
            if (esFin()) {
                throw new IllegalArgumentException("Se esperaba un valor JSON.");
            }
            char c = src.charAt(pos);
            if (c == '"') {
                return leerCadena();
            }
            if (c == 't' && src.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (c == 'f' && src.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            if (c == 'n' && src.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            if (c == '-' || (c >= '0' && c <= '9')) {
                return leerNumero();
            }
            throw new IllegalArgumentException("Valor JSON no soportado cerca de la posición " + pos + ".");
        }

        private String leerCadena() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (!esFin()) {
                char c = src.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (esFin()) {
                        throw new IllegalArgumentException("Escape JSON incompleto.");
                    }
                    char esc = src.charAt(pos++);
                    switch (esc) {
                        case '"', '\\', '/' -> sb.append(esc);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 > src.length()) {
                                throw new IllegalArgumentException("Secuencia unicode inválida en JSON.");
                            }
                            String hex = src.substring(pos, pos + 4);
                            pos += 4;
                            sb.append((char) Integer.parseInt(hex, 16));
                        }
                        default -> throw new IllegalArgumentException("Secuencia de escape inválida: \\" + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Cadena JSON sin cerrar.");
        }

        private Double leerNumero() {
            int inicio = pos;
            if (src.charAt(pos) == '-') {
                pos++;
            }
            while (!esFin()) {
                char c = src.charAt(pos);
                if ((c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                    pos++;
                } else {
                    break;
                }
            }
            String token = src.substring(inicio, pos);
            try {
                double numero = Double.parseDouble(token);
                if (!Double.isFinite(numero)) {
                    throw new IllegalArgumentException("Número JSON no finito.");
                }
                return numero;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Número JSON inválido: '" + token + "'.");
            }
        }

        private void esperar(char esperado) {
            if (esFin() || src.charAt(pos) != esperado) {
                throw new IllegalArgumentException("Se esperaba '" + esperado + "' en la posición " + pos + ".");
            }
            pos++;
        }
    }
}
