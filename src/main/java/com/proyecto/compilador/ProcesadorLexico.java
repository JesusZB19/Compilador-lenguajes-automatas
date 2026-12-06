package com.proyecto.compilador;

import java_cup.runtime.Symbol;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Procesa archivos fuente mediante el lexer generado por JFlex.
 *
 * <p>Los tokens se devuelven como {@link Token}, una extensión de
 * {@code Symbol} que conserva la ubicación de cada elemento. El método
 * {@link #analizar(String)} también informa cuántos caracteres no reconocidos
 * encontró el lexer.</p>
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
     *
     * <p>El lexer continúa después de cada carácter inválido para poder informar
     * otros errores. Por ello, un resultado con errores puede contener una lista
     * parcial de tokens y no representa una entrada válida.</p>
     *
     * @param rutaArchivo ruta del archivo fuente a analizar.
     * @return resultado con los tokens y la cantidad de caracteres no reconocidos.
     * @throws IOException si el archivo no se puede leer o falla el lexer.
     */
    public static ResultadoLexico analizar(String rutaArchivo) throws IOException {
        List<Token> tokens = new ArrayList<>();
        int erroresLexicos;

        try (BufferedReader lector = new BufferedReader(new FileReader(rutaArchivo))) {
            Lexer lexer = new Lexer(lector);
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
