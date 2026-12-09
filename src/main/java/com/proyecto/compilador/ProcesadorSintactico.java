package com.proyecto.compilador;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.function.Consumer;

import java_cup.runtime.DefaultSymbolFactory;

/**
 * Ejecuta el análisis sintáctico de un fuente con el parser de CUP.
 *
 * <p>{@link #analizar(Reader, Consumer)} crea un {@link Lexer} y lo entrega al
 * {@link Parser}; el parser consume los tokens directamente del lexer. El
 * resultado es la cantidad de errores sintácticos detectados. Cada error se
 * informa en el destino indicado con la línea y la columna del token donde se
 * encontró.</p>
 */
public class ProcesadorSintactico {

    /**
     * Constructor privado: esta clase utilitaria se usa mediante sus métodos
     * estáticos.
     */
    private ProcesadorSintactico() {
    }

    /**
     * Analiza sintácticamente un archivo fuente, informando los errores en la
     * salida de error estándar.
     *
     * @param rutaArchivo ruta del archivo fuente a analizar.
     * @return cantidad de errores sintácticos; cero si la sintaxis es válida.
     * @throws java.io.FileNotFoundException si el archivo no existe o no se puede abrir.
     * @throws IOException si falla la lectura o el parser no puede continuar.
     */
    public static int analizar(String rutaArchivo) throws IOException {
        try (Reader lector = new BufferedReader(new FileReader(rutaArchivo))) {
            return analizar(lector, System.err::println);
        }
    }

    /**
     * Analiza sintácticamente el contenido de un lector. El lector no se cierra:
     * su propiedad es de quien lo creó.
     *
     * @param lector lector con el fuente a analizar.
     * @param reportadorErrores destino de los mensajes de error sintáctico.
     * @return cantidad de errores sintácticos; cero si la sintaxis es válida.
     * @throws IOException si falla la lectura o el parser no puede continuar.
     */
    @SuppressWarnings("deprecation")
    public static int analizar(Reader lector, Consumer<String> reportadorErrores)
            throws IOException {
        try {
            Lexer lexer = new Lexer(lector);
            lexer.setReportadorErrores(reportadorErrores);
            // DefaultSymbolFactory conserva Symbol simples, compatibles con Token.
            // ComplexSymbolFactory no sirve aquí: sus reducciones convierten los
            // símbolos a ComplexSymbol y Token no hereda de esa clase.
            Parser parser = new Parser(lexer, new DefaultSymbolFactory());
            parser.setReportadorErrores(reportadorErrores);
            parser.parse();
            return parser.getErroresSintacticos();
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Error durante el análisis sintáctico: " + e.getMessage(), e);
        }
    }
}
