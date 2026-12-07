# Compilador de lenguaje básico en español

Proyecto académico para analizar archivos escritos en un lenguaje imperativo
básico en español, inspirado en Java y sin objetos. Por ahora valida el análisis
léxico y una gramática inicial de funciones; todavía no admite sentencias ni
ejecuta programas.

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
java -jar target/compilador-1.0.jar src/test/resources/prueba_sintaxis_valida.txt
```

Si la sintaxis es válida, el programa termina con código `0` e imprime:

```text
El archivo es sintácticamente válido.
```

Para ver también la tabla de tokens:

```bash
java -jar target/compilador-1.0.jar src/test/resources/prueba_sintaxis_valida.txt --tabla
```

También puedes ejecutarlo con Maven:

```bash
mvn compile exec:java -Dexec.args="src/test/resources/prueba_sintaxis_valida.txt --tabla"
```

## Alcance actual de la sintaxis

La gramática acepta una o más funciones con bloque vacío:

```text
funcion vacio principal() {}
funcion entero sumar() {}
```

Las sentencias, los parámetros y las expresiones todavía no están
implementados; un archivo que los use se reporta como error de sintaxis.

## Probar errores de sintaxis

```bash
java -jar target/compilador-1.0.jar src/test/resources/prueba_sintaxis_invalida.txt
```

Los errores se muestran con la línea y la columna del token problemático, y el
programa termina con código `3`.

## Probar errores léxicos

Este archivo contiene ejemplos de tokens válidos y cuatro caracteres no
reconocidos:

```bash
java -jar target/compilador-1.0.jar src/test/resources/prueba_tokens_invalidos.txt --tabla
```

Los errores se muestran en la salida de error. El programa no continúa con el
análisis sintáctico y termina con código `3`.

## Códigos de salida

- `0`: la sintaxis es válida.
- `1`: error al abrir, leer o procesar el archivo.
- `2`: argumentos inválidos; se muestra el uso.
- `3`: se encontraron errores léxicos o sintácticos.
