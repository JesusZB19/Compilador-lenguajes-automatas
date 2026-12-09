package com.proyecto.compilador;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import java_cup.runtime.Symbol;

/**
 * Procesa fuentes mediante el lexer generado por JFlex.
 *
 * <p>Los tokens se devuelven como {@link Token}, una extensión de
 * {@code Symbol} que conserva la ubicación de cada elemento. El método
 * {@link #analizar(Reader, Consumer)} también informa cuántos caracteres no
 * reconocidos encontró el lexer y permite elegir dónde se informan los
 * errores.</p>
 */
public class ProcesadorLexico {

    /**
     * Constructor privado: esta clase utilitaria se usa mediante sus métodos
     * estáticos.
     */
    private ProcesadorLexico() {
    }

    /**
     * Procesa un archivo y devuelve los tokens reconocidos hasta el fin de
     * archivo. Este método conserva la interfaz que devuelve únicamente los
     * tokens; para saber si hubo caracteres inválidos, debe usarse
     * {@link #analizar(String)}.
     *
     * @param rutaArchivo ruta del archivo fuente a analizar.
     * @return tokens reconocidos, en el orden en que aparecen.
     * @throws java.io.FileNotFoundException si el archivo no existe o no se puede abrir.
     * @throws IOException si falla la lectura o el propio lexer.
     */
    public static List<Token> obtenerTokens(String rutaArchivo) throws IOException {
        return analizar(rutaArchivo).getTokens();
    }

    /**
     * Tokeniza un archivo y reúne los tokens reconocidos y los errores léxicos.
     * Los errores se informan en la salida de error estándar.
     *
     * @param rutaArchivo ruta del archivo fuente a analizar.
     * @return resultado con los tokens y la cantidad de caracteres no reconocidos.
     * @throws IOException si el archivo no se puede leer o falla el lexer.
     */
    public static ResultadoLexico analizar(String rutaArchivo) throws IOException {
        try (Reader lector = new BufferedReader(new FileReader(rutaArchivo))) {
            return analizar(lector, System.err::println);
        }
    }

    /**
     * Tokeniza el contenido de un lector, informando los errores en el destino
     * indicado. El lector no se cierra: su propiedad es de quien lo creó.
     *
     * <p>El lexer continúa después de cada carácter inválido para poder informar
     * otros errores. Por ello, un resultado con errores puede contener una lista
     * parcial de tokens y no representa una entrada válida.</p>
     *
     * @param lector lector con el fuente a analizar.
     * @param reportadorErrores destino de los mensajes de error léxico.
     * @return resultado con los tokens y la cantidad de caracteres no reconocidos.
     * @throws IOException si falla la lectura o el lexer.
     */
    public static ResultadoLexico analizar(Reader lector, Consumer<String> reportadorErrores)
            throws IOException {
        List<Token> tokens = new ArrayList<>();
        int erroresLexicos;

        try {
            Lexer lexer = new Lexer(lector);
            lexer.setReportadorErrores(reportadorErrores);
            Symbol token;

            // Leer hasta EOF; next_token() puede omitir espacios, comentarios
            // y caracteres inválidos antes de devolver el siguiente token.
            while ((token = lexer.next_token()) != null && token.sym != sym.EOF) {
                tokens.add((Token) token);
            }
            // Consultar el contador después de llegar a EOF para incluir todos
            // los errores detectados durante el recorrido completo.
            erroresLexicos = lexer.getErroresLexicos();

        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Error durante el análisis léxico: " + e.getMessage(), e);
        }

        return new ResultadoLexico(tokens, erroresLexicos);
    }
}
