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

Si la sintaxis es válida, el programa termina con código `0` e imprime:

```text
El archivo es sintácticamente válido.
```

Para ver también la tabla de tokens:

```bash
java -jar target/compilador-1.0.jar src/test/resources/sintactico-valido.txt --tabla
```

También puedes ejecutarlo con Maven:

```bash
mvn compile exec:java -Dexec.args="src/test/resources/sintactico-valido.txt --tabla"
```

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

funcion entero suma() {
    retornar 1 + 2 * 3;
}

funcion decimal promedio() {
    retornar (10 + 20) / 2;
}
```

En las expresiones se admite aritmética (`+`, `-`, `*`, `/`), comparaciones
(`==`, `!=`, `<`, `>`) y paréntesis, con la precedencia habitual de Java.

Las variables se declaran con `entero` o `decimal`; `vacio` solo se usa como
tipo de retorno de una función. Los parámetros, `si` y `mientras` todavía no
están implementados; un archivo que los use se reporta como error de sintaxis.

## Archivos de prueba

En `src/test/resources/` hay tres casos listos para ejecutar:

| Archivo | Contenido | Resultado esperado |
|---------|-----------|--------------------|
| `sintactico-valido.txt` | todas las construcciones sintácticamente válidas hasta ahora | `0` |
| `sintactica-invalido.txt` | errores de sintaxis representativos | `3` |
| `tokens-validos.txt` | todos los tokens válidos declarados en el léxico (para probar con `--tabla`; falla en el parser mientras haya tokens sin regla sintáctica) | `3` |

## Probar errores de sintaxis

```bash
java -jar target/compilador-1.0.jar src/test/resources/sintactica-invalido.txt
```

Los errores se muestran con la línea y la columna del token problemático, y el
programa termina con código `3`. El parser se detiene en el primer error
sintáctico.

## Probar errores léxicos

Cualquier carácter fuera del lenguaje, como `@` o `#`, se informa en la etapa
léxica. Puedes probarlo creando un archivo con uno de ellos y ejecutando el
programa con `--tabla`:

```bash
java -jar target/compilador-1.0.jar mi_archivo.txt --tabla
```

Los errores se muestran en la salida de error. El programa no continúa con el
análisis sintáctico y termina con código `3`.

## Códigos de salida

- `0`: la sintaxis es válida.
- `1`: error al abrir, leer o procesar el archivo.
- `2`: argumentos inválidos; se muestra el uso.
- `3`: se encontraron errores léxicos o sintácticos.
