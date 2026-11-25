# Calculadora de Nutrición en Java

Proyecto Java 21 + Maven con arquitectura modular e **interfaz web local nativa** (sin dependencias externas) que implementa:

1. **TMB (Metabolismo Basal — Fórmula Mifflin-St Jeor)**
   - Hombres: `(10 × peso_kg) + (6.25 × altura_cm) − (5 × edad) + 5`
   - Mujeres: `(10 × peso_kg) + (6.25 × altura_cm) − (5 × edad) − 161`
   - Validación estricta de rangos, valores finitos y sexo no nulo.
2. **Gasto Calórico Diario (TDEE)**
   - `TMB × factor de actividad` mediante el enum `NivelActividad`:
     - `SEDENTARIO` (`1.2`)
     - `LIGERO` (`1.375`)
     - `MODERADO` (`1.55`)
     - `INTENSO` (`1.725`)
     - `MUY_INTENSO` (`1.9`)
3. **Calculadora de Macronutrientes**
   - Reparte calorías totales en proteínas (`4 kcal/g`), carbohidratos (`4 kcal/g`) y grasas (`9 kcal/g`) según porcentajes.
   - Valida que los porcentajes estén en `[0, 100]` y **sumen exactamente 100%**.
4. **Registro de Comidas**
   - Administra el estado diario mediante listas encapsuladas e inmutables al exterior.
   - Suma calorías y macronutrientes del día, filtra por `TipoComida`, permite eliminar o limpiar entradas, maneja **casos vacíos** devolviendo totales en `0.0` y compara lo consumido contra la meta diaria.

## Estructura del proyecto

```text
src/main/
├── java/com/nutricion/
│   ├── Main.java
│   ├── cli/ConsolaNutricion.java
│   ├── model/
│   │   ├── Alimento.java
│   │   ├── BalanceDiario.java
│   │   ├── DistribucionMacros.java
│   │   ├── EntradaComida.java
│   │   ├── NivelActividad.java
│   │   ├── PerfilUsuario.java
│   │   ├── ResumenDiario.java
│   │   ├── Sexo.java
│   │   └── TipoComida.java
│   ├── service/
│   │   ├── CalculadoraGastoCalorico.java
│   │   ├── CalculadoraMacronutrientes.java
│   │   ├── CalculadoraTmb.java
│   │   └── RegistroComidas.java
│   └── web/
│       ├── JsonUtil.java
│       └── ServidorWebNutricion.java
└── resources/web/
    ├── index.html
    ├── styles.css
    └── app.js
```

## Requisitos

- Java 21+
- Maven 3.9+

## Compilar y ejecutar

```bash
mvn compile
```

### 1. Interfaz Web (por defecto)

Inicia el servidor HTTP embebido en `http://127.0.0.1:8080`:

```bash
java -cp target/classes com.nutricion.Main
```

O en otro puerto:

```bash
java -cp target/classes com.nutricion.Main --port 9090
```

### 2. Interfaz de Consola Interactiva

```bash
java -cp target/classes com.nutricion.Main --cli
```

### 3. Modo Demostración Rápida

```bash
java -cp target/classes com.nutricion.Main --demo
```
