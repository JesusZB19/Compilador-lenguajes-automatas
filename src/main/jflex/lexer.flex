package com.proyecto.compilador;

import java_cup.runtime.*;

%%

/* --- OPCIONES DE CONFIGURACIÓN --- */
/* Genera la clase Lexer.java */
%class Lexer
%public                   /* Clase pública */
%cup                      /* Genera tokens compatibles con CUP */
%line                     /* Rastreo de número de línea */
%column                   /* Rastreo de número de columna */
%char                     /* Rastreo de offset de carácter */

%{
    /* Cuenta caracteres inválidos para que la aplicación pueda marcar el
       análisis como fallido, aunque el lexer continúe recuperándose. */
    private int erroresLexicos = 0;

    /**
     * Devuelve cuántos caracteres no reconoció el lexer desde que fue creado.
     *
     * @return cantidad de errores léxicos registrados.
     */
    public int getErroresLexicos() {
        return erroresLexicos;
    }
%}

/* --- DEFINICIONES REGULARES (MACROS) --- */
Letra         = [a-zA-Z_]
Digito        = [0-9]
Identificador = {Letra}({Letra}|{Digito})*
Entero        = {Digito}+
Decimal       = {Digito}+"."{Digito}+
Cadena        = \"([^\"\\\r\n]|\\.)*\"
Espacio       = [ \t\r\n]+
ComentarioLinea = "//".*
ComentarioBloque= "/*" [^*]* "*"+ ([^/*] [^*]* "*"+)* "/"

%%

/* --- PALABRAS RESERVADAS (EN ESPAÑOL) --- */
"funcion"     { return new Token(sym.FUNCION, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"retornar"    { return new Token(sym.RETORNAR, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"si"          { return new Token(sym.SI, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"sino"        { return new Token(sym.SINO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"mientras"    { return new Token(sym.MIENTRAS, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"para"        { return new Token(sym.PARA, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"hacer"       { return new Token(sym.HACER, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"romper"      { return new Token(sym.ROMPER, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"continuar"   { return new Token(sym.CONTINUAR, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"constante"   { return new Token(sym.CONSTANTE, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"imprimir"    { return new Token(sym.IMPRIMIR, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"entero"      { return new Token(sym.TIPO_ENTERO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"decimal"     { return new Token(sym.TIPO_DECIMAL, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"booleano"    { return new Token(sym.TIPO_BOOLEANO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"cadena"      { return new Token(sym.TIPO_CADENA, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"vacio"       { return new Token(sym.TIPO_VACIO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"verdadero"   { return new Token(sym.LITERAL_VERDADERO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"falso"       { return new Token(sym.LITERAL_FALSO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }

/* --- OPERADORES Y SÍMBOLOS DE PUNTUACIÓN --- */
"=="          { return new Token(sym.IGUALDAD, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"!="          { return new Token(sym.DIFERENTE, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"<="          { return new Token(sym.MENOR_IGUAL, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
">="          { return new Token(sym.MAYOR_IGUAL, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"&&"          { return new Token(sym.Y, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"||"          { return new Token(sym.O, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"++"          { return new Token(sym.INCREMENTO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"--"          { return new Token(sym.DECREMENTO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"!"           { return new Token(sym.NEGACION, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"+"           { return new Token(sym.MAS, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"-"           { return new Token(sym.MENOS, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"/"           { return new Token(sym.DIVISION, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"*"           { return new Token(sym.MULTIPLICACION, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"%"           { return new Token(sym.MODULO, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"="           { return new Token(sym.ASIGNACION, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"<"           { return new Token(sym.MENOR, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
">"           { return new Token(sym.MAYOR, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"("           { return new Token(sym.PAR_IZQ, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
")"           { return new Token(sym.PAR_DER, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"{"           { return new Token(sym.LLAVE_IZQ, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
"}"           { return new Token(sym.LLAVE_DER, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
";"           { return new Token(sym.PUNTO_COMA, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
","           { return new Token(sym.COMA, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }

/* --- LITERALES E IDENTIFICADORES --- */
{Entero}        { return new Token(sym.LITERAL_ENTERO, (int) yychar, (int) (yychar + yylength() - 1), Integer.parseInt(yytext()), yyline + 1, yycolumn + 1); }
{Decimal}       { return new Token(sym.LITERAL_DECIMAL, (int) yychar, (int) (yychar + yylength() - 1), Double.parseDouble(yytext()), yyline + 1, yycolumn + 1); }
{Cadena}        { return new Token(sym.LITERAL_CADENA, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }
{Identificador} { return new Token(sym.IDENTIFICADOR, (int) yychar, (int) (yychar + yylength() - 1), yytext(), yyline + 1, yycolumn + 1); }

/* --- IGNORAR ESPACIOS Y COMENTARIOS --- */
{Espacio}           { /* Ignorar */ }
{ComentarioLinea}   { /* Ignorar */ }
{ComentarioBloque}  { /* Ignorar */ }

/* --- MANEJO DE ERRORES LÉXICOS --- */
.             {
                /* Se descarta el carácter y se continúa para detectar posibles
                   errores posteriores; el contador impide declarar válida la entrada. */
                erroresLexicos++;
                System.err.println("Error léxico: Carácter no reconocido '" + yytext() + "' en línea " + (yyline + 1) + ", columna " + (yycolumn + 1));
              }
