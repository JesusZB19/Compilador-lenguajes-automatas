package com.proyecto.compilador;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada del compilador.
 *
 * <p>Uso: {@code compilador <archivo-fuente> [--tabla]} o
 * {@code compilador --gui}.</p>
 *
 * <p>Códigos de salida: {@code 0} si la sintaxis es válida, {@code 1} si el
 * archivo no se puede leer, {@code 2} si los argumentos no son válidos y
 * {@code 3} si se encontraron errores léxicos o sintácticos.</p>
 */
public class Main {

    /** Constructor privado: la clase sólo se usa a través de {@link #main(String[])}. */
    private Main() {
    }

    /** Código de salida para fallos de archivo o de lectura. */
    private static final int ERROR_EJECUCION = 1;

    /** Código de salida cuando los argumentos no son válidos. */
    private static final int ERROR_USO = 2;

    /**
     * Ejecuta el compilador y termina la JVM con el código de salida resultante.
     *
     * <p>Con {@code --gui} se muestra la interfaz gráfica y el método termina
     * sin llamar a {@code System.exit}, para que la JVM siga viva mientras la
     * ventana esté abierta.</p>
     *
     * @param args argumentos de la línea de comandos; ver {@link #ejecutar(String[])}.
     */
    public static void main(String[] args) {
        if (args.length == 1 && "--gui".equals(args[0])) {
            SwingUtilities.invokeLater(GuiCompilador::new);
            return;
        }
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
     * terminan con {@link AnalizadorTexto#ERROR_ANALISIS}.</p>
     *
     * <p>El resultado de cada etapa se informa por separado: los casos correctos
     * van a la salida estándar y los errores (con su detalle y resumen) a la
     * salida de error.</p>
     *
     * @param args argumentos de la línea de comandos.
     * @return {@link AnalizadorTexto#EXITO} si la sintaxis es válida,
     *         {@link #ERROR_EJECUCION} si el archivo no se pudo leer,
     *         {@link #ERROR_USO} si los argumentos no son válidos o
     *         {@link AnalizadorTexto#ERROR_ANALISIS} si hubo errores léxicos o
     *         sintácticos.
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
            String contenido = Files.readString(Paths.get(ruta), Charset.defaultCharset());
            return AnalizadorTexto.analizar(contenido, tabla,
                    System.out::println, System.err::println);
        } catch (NoSuchFileException e) {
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
        System.err.println("     compilador --gui");
        System.err.println();
        System.err.println("  --tabla   imprime además la tabla de tokens en la consola");
        System.err.println("  --gui     abre la interfaz gráfica");
    }
}
