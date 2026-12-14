package com.misgastos;

import org.junit.jupiter.api.extension.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Extensión JUnit 5 que genera un log técnico ordenado por prioridad (ALTA → MEDIA).
 * Acumula los resultados en memoria y los vuelca al archivo al finalizar la JVM.
 */
public class TestResultLogger implements TestWatcher, BeforeAllCallback, AfterAllCallback {

    private static final String LOG_FILE = "target/test-logs/resultados.log";

    // ── Buffer global compartido entre todas las instancias ───────────────────
    private static final List<ResultadoClase> todoLosResultados = new CopyOnWriteArrayList<>();
    private static final AtomicBoolean hookRegistrado = new AtomicBoolean(false);

    // ── Estado por clase ──────────────────────────────────────────────────────
    private String prioridad     = "";
    private String tipoTest      = "";
    private String funcionalidad = "";
    private int pasados  = 0;
    private int fallados = 0;

    private ResultadoClase resultadoActual;
    private final Map<String, List<String>> codigoPorMetodo = new LinkedHashMap<>();

    // =========================================================================
    // Ciclo de vida
    // =========================================================================

    @Override
    public void beforeAll(ExtensionContext ctx) throws Exception {
        // Registrar shutdown hook una sola vez: ordena y escribe al finalizar la JVM
        if (hookRegistrado.compareAndSet(false, true)) {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { escribirLogFinal(); } catch (Exception e) { e.printStackTrace(); }
            }));
        }

        Class<?> clase = ctx.getRequiredTestClass();

        TestInfo info = clase.getAnnotation(TestInfo.class);
        if (info != null) {
            prioridad     = info.prioridad();
            tipoTest      = info.tipo();
            funcionalidad = info.funcionalidad();
        }

        // Leer fuente y extraer cuerpos de métodos
        String paquete = clase.getPackageName().replace('.', '/');
        Path fuente = Paths.get("src/test/java/" + paquete + "/" + clase.getSimpleName() + ".java");
        codigoPorMetodo.clear();
        if (Files.exists(fuente)) {
            extraerMetodos(Files.readAllLines(fuente));
        }

        resultadoActual = new ResultadoClase(prioridad, tipoTest, funcionalidad,
                clase.getSimpleName() + ".java");
        pasados  = 0;
        fallados = 0;
    }

    @Override
    public void testSuccessful(ExtensionContext ctx) {
        pasados++;
        resultadoActual.addLinea(formatearResultado("✅ PASADO ", ctx, null));
    }

    @Override
    public void testFailed(ExtensionContext ctx, Throwable causa) {
        fallados++;
        String bloque = formatearResultado("❌ FALLADO", ctx, null)
                .stripTrailing()
                + "\n     Error   : " + causa.getMessage() + "\n\n";
        resultadoActual.addLinea(bloque);
    }

    @Override
    public void testAborted(ExtensionContext ctx, Throwable causa) {
        resultadoActual.addLinea(formatearResultado("⚠ ABORTADO", ctx, null));
    }

    @Override
    public void testDisabled(ExtensionContext ctx, Optional<String> razon) {
        resultadoActual.addLinea("  ⏭ OMITIDO  | " + ctx.getDisplayName() + "\n\n");
    }

    @Override
    public void afterAll(ExtensionContext ctx) {
        resultadoActual.setPasados(pasados);
        resultadoActual.setFallados(fallados);
        todoLosResultados.add(resultadoActual);
    }

    // =========================================================================
    // Escritura final ordenada (ALTA primero, luego MEDIA)
    // =========================================================================

    private static void escribirLogFinal() throws Exception {
        Files.createDirectories(Paths.get("target/test-logs"));

        List<ResultadoClase> ordenados = new ArrayList<>(todoLosResultados);
        ordenados.sort(Comparator
                .comparingInt((ResultadoClase r) -> switch (r.getPrioridad()) {
                    case "ALTA"  -> 0;
                    case "MEDIA" -> 1;
                    default      -> 2;
                })
                .thenComparing(ResultadoClase::getArchivo));

        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(LOG_FILE, false), StandardCharsets.UTF_8))) {
            w.println("=".repeat(70));
            w.println("REPORTE DE TESTS — MisGastos");
            w.println("=".repeat(70));
            w.println();

            for (ResultadoClase r : ordenados) {
                w.println("=".repeat(70));
                w.printf("[%s] [%s]%n", r.getPrioridad(), r.getTipoTest());
                w.printf("Funcionalidad : %s%n", r.getFuncionalidad());
                w.printf("Archivo       : %s%n", r.getArchivo());
                w.println("-".repeat(70));
                r.getLineas().forEach(w::print);
                w.println("-".repeat(70));
                w.printf("Total: %d tests | ✅ %d pasados | ❌ %d fallados%n",
                        r.getPasados() + r.getFallados(), r.getPasados(), r.getFallados());
                w.println();
            }
        }
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private String formatearResultado(String estado, ExtensionContext ctx, String extra) {
        String nombre = ctx.getDisplayName();
        String metodo = ctx.getRequiredTestMethod().getName();
        List<String> codigo = codigoPorMetodo.getOrDefault(metodo, List.of());

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  %s | %s%n", estado, nombre));
        sb.append(String.format("     Método  : %s()%n", metodo));

        if (!codigo.isEmpty()) {
            sb.append("     Código  :\n");
            codigo.forEach(linea -> sb.append("       ").append(linea).append("\n"));
        }

        sb.append("\n");
        return sb.toString();
    }

    private void extraerMetodos(List<String> lineas) {
        String metodoActual = null;
        List<String> cuerpo = new ArrayList<>();
        int profundidad = 0;
        boolean dentroDeMetodo = false;

        for (String linea : lineas) {
            String t = linea.trim();

            if (!dentroDeMetodo && t.startsWith("void ") && t.contains("()")) {
                metodoActual = t.substring(5, t.indexOf("()")).trim();
                cuerpo = new ArrayList<>();
                profundidad = 0;
                dentroDeMetodo = true;
            }

            if (dentroDeMetodo) {
                for (char c : t.toCharArray()) {
                    if (c == '{') profundidad++;
                    if (c == '}') profundidad--;
                }

                if (profundidad > 0 && !t.isEmpty() && !t.equals("{") && !t.equals("}")) {
                    boolean esRelevante =
                            t.startsWith("assert")        ||
                            t.startsWith("var ")          ||
                            t.startsWith("assertEquals")  ||
                            t.startsWith("assertTrue")    ||
                            t.startsWith("assertFalse")   ||
                            t.startsWith("assertNull")    ||
                            t.startsWith("assertNotNull") ||
                            t.startsWith("assertThrows")  ||
                            t.contains("Service.")        ||
                            t.contains("Importes.")       ||
                            t.contains("Validaciones.")   ||
                            t.contains("ResumenService.");

                    if (esRelevante) {
                        cuerpo.add(t);
                    }
                }

                if (profundidad == 0 && metodoActual != null) {
                    codigoPorMetodo.put(metodoActual, new ArrayList<>(cuerpo));
                    metodoActual   = null;
                    dentroDeMetodo = false;
                }
            }
        }
    }

    // =========================================================================
    // Clase interna: agrupa el resultado completo de una clase de test
    // =========================================================================

    private static class ResultadoClase {
        private final String prioridad;
        private final String tipoTest;
        private final String funcionalidad;
        private final String archivo;
        private final List<String> lineas = new ArrayList<>();
        private int pasados;
        private int fallados;

        ResultadoClase(String prioridad, String tipoTest, String funcionalidad, String archivo) {
            this.prioridad     = prioridad;
            this.tipoTest      = tipoTest;
            this.funcionalidad = funcionalidad;
            this.archivo       = archivo;
        }

        void addLinea(String linea)   { lineas.add(linea); }
        void setPasados(int p)        { pasados = p; }
        void setFallados(int f)       { fallados = f; }
        String getPrioridad()         { return prioridad; }
        String getTipoTest()          { return tipoTest; }
        String getFuncionalidad()     { return funcionalidad; }
        String getArchivo()           { return archivo; }
        List<String> getLineas()      { return lineas; }
        int getPasados()              { return pasados; }
        int getFallados()             { return fallados; }
    }
}
