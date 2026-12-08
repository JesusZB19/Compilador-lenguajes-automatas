package com.proyecto.compilador;

import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Punto de entrada del compilador.
 *
 * <p>Uso: {@code compilador <archivo-fuente> [--tabla]}</p>
 *
 * <p>Códigos de salida: {@code 0} si la sintaxis es válida, {@code 1} si el
 * archivo no se puede leer, {@code 2} si los argumentos no son válidos y
 * {@code 3} si se encontraron errores léxicos o sintácticos.</p>
 */
public class Main {

    /** Constructor privado: la clase sólo se usa a través de {@link #main(String[])}. */
    private Main() {
    }

    /** Código de salida cuando el análisis termina correctamente. */
    private static final int EXITO = 0;

    /** Código de salida para fallos de archivo o de lectura. */
    private static final int ERROR_EJECUCION = 1;

    /** Código de salida cuando los argumentos no son válidos. */
    private static final int ERROR_USO = 2;

    /** Código de salida cuando se encuentran errores léxicos o sintácticos. */
    private static final int ERROR_ANALISIS = 3;

    /**
     * Ejecuta el compilador y termina la JVM con el código de salida resultante.
     *
     * @param args argumentos de la línea de comandos; ver {@link #ejecutar(String[])}.
     */
    public static void main(String[] args) {
        System.exit(ejecutar(args));
    }

    /**
     * Interpreta los argumentos, analiza léxica y sintácticamente el archivo
     * indicado y, si se solicita, imprime la tabla de tokens.
     *
     * <p>Los argumentos se aceptan en cualquier orden: una ruta de archivo y la
     * opción opcional {@code --tabla}. Cualquier otra combinación (falta la ruta,
     * una opción desconocida o más de una ruta) imprime el uso y devuelve
     * {@link #ERROR_USO}.</p>
     *
     * <p>Si el análisis léxico encuentra caracteres inválidos, se informan y no
     * se ejecuta el sintáctico, porque los tokens estarían incompletos. Si el
     * léxico es correcto, el parser valida la sintaxis; ambos tipos de error
     * terminan con {@link #ERROR_ANALISIS}.</p>
     *
     * <p>El resultado de cada etapa se informa por separado: los casos correctos
     * van a la salida estándar y los errores (con su detalle y resumen) a la
     * salida de error.</p>
     *
     * @param args argumentos de la línea de comandos.
     * @return {@link #EXITO} si la sintaxis es válida,
     *         {@link #ERROR_EJECUCION} si el archivo no se pudo leer,
     *         {@link #ERROR_USO} si los argumentos no son válidos o
     *         {@link #ERROR_ANALISIS} si hubo errores léxicos o sintácticos.
     */
    private static int ejecutar(String[] args) {
        String ruta = null;
        boolean tabla = false;

        for (String arg : args) {
            if ("--tabla".equals(arg)) {
                tabla = true;
            } else if (arg.startsWith("-") || ruta != null) {
                imprimirUso();
                return ERROR_USO;
            } else {
                ruta = arg;
            }
        }

        if (ruta == null) {
            imprimirUso();
            return ERROR_USO;
        }

        try {
            ResultadoLexico resultado = ProcesadorLexico.analizar(ruta);
            if (tabla) {
                TablaTokens.imprimir(resultado.getTokens());
            }
            if (resultado.tieneErroresLexicos()) {
                // El lexer ya informó cada carácter no reconocido; este resumen
                // comunica que la tabla impresa no implica una validación exitosa.
                System.err.println("El archivo no es léxicamente válido: "
                        + resultado.getErroresLexicos() + " error(es) léxico(s).");
                return ERROR_ANALISIS;
            }
            System.out.println("El archivo es léxicamente válido.");

            int erroresSintacticos = ProcesadorSintactico.analizar(ruta);
            if (erroresSintacticos > 0) {
                System.err.println("El archivo no es sintácticamente válido: "
                        + erroresSintacticos + " error(es) sintáctico(s).");
                return ERROR_ANALISIS;
            }

            System.out.println("El archivo es sintácticamente válido.");
            return EXITO;
        } catch (FileNotFoundException e) {
            System.err.println("No se encontró el archivo: " + ruta);
            return ERROR_EJECUCION;
        } catch (IOException e) {
            System.err.println("Error al procesar '" + ruta + "': " + e.getMessage());
            return ERROR_EJECUCION;
        }
    }

    /** Escribe el uso del programa en la salida de error. */
    private static void imprimirUso() {
        System.err.println();
        System.err.println("Uso: compilador <archivo-fuente> [--tabla]");
        System.err.println();
        System.err.println("  --tabla   imprime además la tabla de tokens en la consola");
    }
}
