package com.proyecto.compilador;

import java.util.List;

/**
 * Imprime una tabla con la información de los tokens producidos por el lexer.
 *
 * <p>La clase es utilitaria: no se instancia y sólo expone
 * {@link #imprimir(List)}.</p>
 */
public final class TablaTokens {

    /** Línea horizontal que enmarca la cabecera y el final de la tabla. */
    private static final String SEPARADOR =
            "====================================================================================================";

    /** Constructor privado: impide crear instancias de una clase utilitaria. */
    private TablaTokens() {
    }

    /**
     * Imprime en la salida estándar una fila por token con su id, nombre, valor,
     * línea, columna y offsets de inicio y fin.
     *
     * @param tokens lista de tokens devuelta por el lexer.
     */
    public static void imprimir(List<Token> tokens) {
        System.out.println(SEPARADOR);
        System.out.printf("| %-5s | %-18s | %-25s | %-6s | %-7s | %-6s | %-6s |%n",
                "ID", "NOMBRE TOKEN", "VALOR", "LÍNEA", "COLUMNA", "INICIO", "FIN");
        System.out.println(SEPARADOR);

        for (Token token : tokens) {
            String nombre = obtenerNombreToken(token.sym);
            String valor = (token.value != null) ? token.value.toString() : "null";

            System.out.printf(
                "| %-5d | %-18s | %-25s | %-6d | %-7d | %-6d | %-6d |%n",
                token.sym,
                nombre,
                valor,
                token.linea,
                token.columna,
                token.left,
                token.right
            );
        }

        System.out.println(SEPARADOR);
    }

    /**
     * Obtiene el nombre del terminal desde el arreglo generado por CUP.
     *
     * @param id constante del terminal, por ejemplo {@code sym.FUNCION}.
     * @return nombre del terminal, o {@code "DESCONOCIDO"} si el id está fuera de rango.
     */
    private static String obtenerNombreToken(int id) {
        if (id >= 0 && id < sym.terminalNames.length) {
            return sym.terminalNames[id];
        }
        return "DESCONOCIDO";
    }
}
