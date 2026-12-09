package com.proyecto.compilador;

import java.util.List;

/**
 * Imprime una tabla con la información de los tokens producidos por el lexer.
 *
 * <p>La clase es utilitaria: no se instancia. {@link #formatear(List)} devuelve
 * la tabla como texto (para la GUI) y {@link #imprimir(List)} la escribe en la
 * consola.</p>
 */
public final class TablaTokens {

    /** Línea horizontal que enmarca la cabecera y el final de la tabla. */
    private static final String SEPARADOR =
            "====================================================================================================";

    /** Constructor privado: impide crear instancias de una clase utilitaria. */
    private TablaTokens() {
    }

    /**
     * Imprime en la salida estándar la tabla de tokens.
     *
     * @param tokens lista de tokens devuelta por el lexer.
     */
    public static void imprimir(List<Token> tokens) {
        System.out.println(formatear(tokens));
    }

    /**
     * Devuelve como texto una fila por token con su id, nombre, valor, línea,
     * columna y offsets de inicio y fin. El texto no termina en salto de línea.
     *
     * @param tokens lista de tokens devuelta por el lexer.
     * @return la tabla completa, con el mismo formato que usa la consola.
     */
    public static String formatear(List<Token> tokens) {
        StringBuilder tabla = new StringBuilder();
        String salto = System.lineSeparator();

        tabla.append(SEPARADOR).append(salto);
        tabla.append(String.format("| %-5s | %-18s | %-25s | %-6s | %-7s | %-6s | %-6s |%n",
                "ID", "NOMBRE TOKEN", "VALOR", "LÍNEA", "COLUMNA", "INICIO", "FIN"));
        tabla.append(SEPARADOR).append(salto);

        for (Token token : tokens) {
            String nombre = obtenerNombreToken(token.sym);
            String valor = (token.value != null) ? token.value.toString() : "null";

            tabla.append(String.format(
                "| %-5d | %-18s | %-25s | %-6d | %-7d | %-6d | %-6d |%n",
                token.sym,
                nombre,
                valor,
                token.linea,
                token.columna,
                token.left,
                token.right
            ));
        }

        tabla.append(SEPARADOR);
        return tabla.toString();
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
