package com.proyecto.compilador;

import java.util.List;

/**
 * Resultado de procesar un archivo con el lexer.
 *
 * <p>Contiene los tokens que pudieron reconocerse y la cantidad de caracteres
 * inválidos encontrados. El lexer puede recuperar esos errores y continuar, por
 * lo que la lista de tokens puede ser parcial cuando
 * {@link #tieneErroresLexicos()} devuelve {@code true}. En ese caso, el archivo
 * no debe considerarse léxicamente válido.</p>
 */
public final class ResultadoLexico {

    /** Tokens reconocidos por el lexer, en el orden en que aparecen. */
    private final List<Token> tokens;

    /** Cantidad de caracteres que el lexer no pudo reconocer. */
    private final int erroresLexicos;

    /**
     * Construye un resultado inmutable del análisis léxico.
     *
     * @param tokens tokens reconocidos; se conserva una copia inmutable de la lista.
     * @param erroresLexicos cantidad de caracteres no reconocidos por el lexer.
     * @throws NullPointerException si {@code tokens} es {@code null}.
     */
    public ResultadoLexico(List<Token> tokens, int erroresLexicos) {
        this.tokens = List.copyOf(tokens);
        this.erroresLexicos = erroresLexicos;
    }

    /**
     * Devuelve los tokens reconocidos, en el orden de aparición.
     *
     * @return lista inmutable; puede estar incompleta si hubo errores léxicos.
     */
    public List<Token> getTokens() {
        return tokens;
    }

    /**
     * Devuelve cuántos caracteres no reconoció el lexer.
     *
     * @return cantidad de errores léxicos; cero si no hubo ninguno.
     */
    public int getErroresLexicos() {
        return erroresLexicos;
    }

    /**
     * Indica si el lexer encontró caracteres que no pertenecen al lenguaje.
     *
     * @return {@code true} si se encontró uno o más errores léxicos.
     */
    public boolean tieneErroresLexicos() {
        return erroresLexicos > 0;
    }
}
