# Compilador de lenguaje básico en español

Proyecto académico para analizar archivos escritos en un lenguaje imperativo
básico en español, inspirado en Java y sin objetos. Valida el análisis léxico y
sintáctico de funciones, variables, retornos y expresiones; todavía no ejecuta
programas ni genera código.

## Requisitos

- JDK 11 o superior.
- Maven 3.9 o superior.
- Conexión a internet durante la primera compilación para descargar
  dependencias.

## Preparar el programa

Desde la raíz del proyecto, compila y crea el JAR ejecutable:

```bash
mvn clean package
```

El ejecutable queda en `target/compilador-1.0.jar`.

## Ejecutar

Indica la ruta del archivo fuente. La opción `--tabla` es opcional y muestra
además los tokens reconocidos:

```bash
java -jar target/compilador-1.0.jar src/test/resources/sintactico-valido.txt
```

Si el archivo pasa ambas etapas, el programa termina con código `0` e imprime,
en la salida estándar:

```text
El archivo es léxicamente válido.
El archivo es sintácticamente válido.
```

Los mensajes de éxito van a la salida estándar y los errores a la salida de
error, con el detalle de cada etapa.

Para ver también la tabla de tokens:

```bash
java -jar target/compilador-1.0.jar src/test/resources/sintactico-valido.txt --tabla
```

También puedes ejecutarlo con Maven:

```bash
mvn compile exec:java -Dexec.args="src/test/resources/sintactico-valido.txt --tabla"
```

## Interfaz gráfica

El mismo JAR abre una ventana con `--gui`:

```bash
java -jar target/compilador-1.0.jar --gui
```

En algunos entornos Linux con un gestor de ventanas que no hace
*reparenting* (por ejemplo, administradores de mosaicos o XWayland), Swing no
renderiza los componentes. Si la ventana aparece en blanco, define esta
variable antes de arrancar la JVM:

```bash
export _JAVA_AWT_WM_NONREPARENTING=1
java -jar target/compilador-1.0.jar --gui
```

También puedes poner el comando en una sola línea, sin guardar ningún script:

```bash
_JAVA_AWT_WM_NONREPARENTING=1 java -jar target/compilador-1.0.jar --gui
```

La ventana tiene dos paneles: escribes el código en el de la izquierda, con los
números de línea en el margen, y el resultado de la prueba aparece en el de la
derecha. El botón **Probar** ejecuta
el análisis léxico y el sintáctico sobre ese texto; la casilla **Mostrar tabla
de tokens** añade la tabla al resultado. Cada prueba reemplaza el contenido del
panel derecho y muestra los mismos mensajes y códigos que la línea de comandos.

## Alcance actual de la sintaxis

La gramática acepta una o más funciones. El cuerpo de cada función es un bloque
que puede estar vacío o contener sentencias `retornar`, declaraciones,
asignaciones e impresiones:

```text
funcion vacio principal() {
    entero a;
    entero b = 2;
    a = b + 3;
    imprimir(a);
}

funcion entero suma(entero a, entero b) {
    retornar a + b;
}

funcion vacio principal() {
    entero x = suma(1, 2);
    imprimir(x);
}

funcion vacio control() {
    entero n = 3;
    si (n > 0) {
        imprimir(n);
    } sino si (n == 0) {
        imprimir(0);
    } sino {
        imprimir(-1);
    }
    mientras (n > 0) {
        n = n - 1;
    }
}
```

En las expresiones se admite aritmética (`+`, `-`, `*`, `/`, `%`), comparaciones
(`==`, `!=`, `<`, `<=`, `>`, `>=`), operadores lógicos (`&&`, `||`, `!`),
literales booleanos (`verdadero`, `falso`) y paréntesis, con la precedencia
habitual de Java. Las comparaciones no se encadenan. Las funciones pueden tener
parámetros (`entero`, `decimal`, `booleano`, `cadena`) y se pueden llamar dentro
de una expresión, incluso con llamadas anidadas.

Las variables se declaran con `entero`, `decimal`, `booleano` o `cadena`;
`vacio` solo se usa como tipo de retorno de una función. En `si` y `mientras` la
condición va entre paréntesis y el cuerpo **siempre** entre llaves; se admite
`sino` y `sino si` encadenado. También se permiten bloques anidados como
sentencia. Los literales de texto todavía no se pueden usar dentro de una
expresión, aunque el lexer sí los reconoce. `constante`, `para`, `hacer` y los
incrementos (`++`, `--`) todavía no están implementados; un archivo que los use
se reporta como error de sintaxis.

## Archivos de prueba

En `src/test/resources/` hay cinco casos listos para ejecutar:

| Archivo | Contenido | Resultado esperado |
|---------|-----------|--------------------|
| `sintactico-valido.txt` | todas las construcciones sintácticamente válidas hasta ahora | `0` |
| `sintactica-invalido.txt` | errores de sintaxis representativos | `3` |
| `tokens-validos.txt` | todos los tokens válidos declarados en el léxico (para probar con `--tabla`; falla en el parser mientras haya tokens sin regla sintáctica) | `3` |
| `lexico-invalido.txt` | caracteres no reconocidos (`@`, `#`, `?`, `&`) | `3` |
| `tokens-invalidos.txt` | lexemas mal formados que antes se partían en tokens válidos (`1a`, `0x1F`, `1.5e3`, `===`, `!==`, escape inválido, `*/` suelto, comentario sin cerrar) | `3` |

## Probar errores de sintaxis

```bash
java -jar target/compilador-1.0.jar src/test/resources/sintactica-invalido.txt
```

Los errores se muestran con la línea y la columna del token problemático, y el
programa termina con código `3`. La salida es, por ejemplo:

```text
Error sintáctico cerca de ';' en línea 6, columna 18
El archivo no es sintácticamente válido: 1 error(es) sintáctico(s).
```

Antes del error se habrá impreso `El archivo es léxicamente válido.`. El parser
se detiene en el primer error sintáctico.

## Probar errores léxicos

Este caso incluye `@`, `#`, `?` y `&`, que no pertenecen al lenguaje:

```bash
java -jar target/compilador-1.0.jar src/test/resources/lexico-invalido.txt --tabla
```

Los errores se muestran en la salida de error, junto con el resumen:

```text
Error léxico: Carácter no reconocido '@' en línea 7, columna 5
...
El archivo no es léxicamente válido: 4 error(es) léxico(s).
```

El programa no continúa con el análisis sintáctico y termina con código `3`.

## Códigos de salida

- `0`: la sintaxis es válida.
- `1`: error al abrir, leer o procesar el archivo.
- `2`: argumentos inválidos; se muestra el uso.
- `3`: se encontraron errores léxicos o sintácticos.
