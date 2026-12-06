package com.proyecto.compilador;

import java_cup.runtime.Symbol;

/**
 * Token producido por el lexer con su ubicación completa en el archivo.
 *
 * <p>Hereda de {@link Symbol} para que CUP lo acepte como token, y agrega la
 * línea y la columna, que no entran en {@code left}/{@code right}: esos dos
 * campos guardan los offsets de caracteres que cubre el token.</p>
 */
public class Token extends Symbol {

    /** Línea del primer carácter del token (1-based). */
    public final int linea;

    /** Columna del primer carácter del token (1-based). */
    public final int columna;

    /**
     * Construye un token con su tipo, su posición en el archivo y su valor semántico.
     *
     * @param tipo      constante del terminal, por ejemplo {@code sym.FUNCION}.
     * @param izquierda offset del primer carácter del token (0-based).
     * @param derecha   offset del último carácter del token (0-based).
     * @param valor     valor semántico: texto, entero o decimal.
     * @param linea     línea del primer carácter (1-based).
     * @param columna   columna del primer carácter (1-based).
     */
    public Token(int tipo, int izquierda, int derecha, Object valor, int linea, int columna) {
        super(tipo, izquierda, derecha, valor);
        this.linea = linea;
        this.columna = columna;
    }
}
