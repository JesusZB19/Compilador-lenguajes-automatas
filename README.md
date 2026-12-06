# Compilador de lenguaje básico en español

Proyecto académico para analizar archivos escritos en un lenguaje imperativo
básico en español, inspirado en Java y sin objetos. Por ahora, el programa
reconoce tokens e imprime una tabla; todavía no valida la sintaxis completa.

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

Indica la ruta del archivo fuente y la opción obligatoria `--tabla`. Se pueden
escribir en cualquier orden:

```bash
java -jar target/compilador-1.0.jar src/test/resources/prueba_lexer.txt --tabla
```

También puedes ejecutarlo con Maven:

```bash
mvn compile exec:java -Dexec.args="src/test/resources/prueba_lexer.txt --tabla"
```

La tabla muestra los tokens reconocidos y su ubicación en el archivo.

## Probar errores léxicos

Este archivo contiene ejemplos de tokens válidos y cuatro caracteres no
reconocidos:

```bash
java -jar target/compilador-1.0.jar src/test/resources/prueba_tokens_invalidos.txt --tabla
```

Los errores se muestran en la salida de error. El programa continúa el análisis
para reportarlos y termina con código `3`.

## Códigos de salida

- `0`: archivo procesado sin errores léxicos.
- `1`: error al abrir o leer el archivo.
- `2`: argumentos inválidos; se muestra el uso.
- `3`: se encontraron caracteres no reconocidos.
