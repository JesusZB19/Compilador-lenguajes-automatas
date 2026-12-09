package com.proyecto.compilador;

import java.io.IOException;
import java.io.StringReader;
import java.util.function.Consumer;

/**
 * Analiza un fuente que ya está en memoria, compartiendo la lógica entre la
 * línea de comandos y la interfaz gráfica.
 *
 * <p>Ejecuta el análisis léxico, muestra opcionalmente la tabla de tokens y,
 * si el léxico es correcto, ejecuta el análisis sintáctico. Los mensajes se
 * entregan a dos destinos separados para que la consola pueda usar la salida
 * estándar y la de error, mientras la GUI los muestra en el mismo panel.</p>
 */
public final class AnalizadorTexto {

    /** Código de salida cuando el análisis termina correctamente. */
    public static final int EXITO = 0;

    /** Código de salida cuando hay errores léxicos o sintácticos. */
    public static final int ERROR_ANALISIS = 3;

    /** Constructor privado: la clase sólo se usa mediante su método estático. */
    private AnalizadorTexto() {
    }

    /**
     * Analiza el texto indicado.
     *
     * @param texto fuente a analizar.
     * @param conTabla si se debe incluir la tabla de tokens en {@code salida}.
     * @param salida destino de los mensajes correctos y de la tabla.
     * @param errores destino de los errores léxicos, sintácticos y de los
     *                resúmenes de fallo.
     * @return {@link #EXITO} si la sintaxis es válida,
     *         {@link #ERROR_ANALISIS} si hubo errores léxicos o sintácticos.
     * @throws IOException si falla el lexer o el parser.
     */
    public static int analizar(String texto, boolean conTabla,
                               Consumer<String> salida, Consumer<String> errores)
            throws IOException {
        ResultadoLexico resultado;
        try (StringReader lector = new StringReader(texto)) {
            resultado = ProcesadorLexico.analizar(lector, errores);
        }

        if (conTabla) {
            salida.accept(TablaTokens.formatear(resultado.getTokens()));
        }

        if (resultado.tieneErroresLexicos()) {
            // El lexer ya informó cada carácter no reconocido; este resumen
            // comunica que la tabla impresa no implica una validación exitosa.
            errores.accept("El archivo no es léxicamente válido: "
                    + resultado.getErroresLexicos() + " error(es) léxico(s).");
            return ERROR_ANALISIS;
        }
        salida.accept("El archivo es léxicamente válido.");

        int erroresSintacticos;
        try (StringReader lector = new StringReader(texto)) {
            erroresSintacticos = ProcesadorSintactico.analizar(lector, errores);
        }

        if (erroresSintacticos > 0) {
            errores.accept("El archivo no es sintácticamente válido: "
                    + erroresSintacticos + " error(es) sintáctico(s).");
            return ERROR_ANALISIS;
        }

        salida.accept("El archivo es sintácticamente válido.");
        return EXITO;
    }
}
