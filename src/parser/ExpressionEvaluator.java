
package parser;

import semantic.*;

import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpressionEvaluator {

    /**
     * Infier el tipo de una expresión dada.
     * @param expr La expresión como String
     * @param semantic El SemanticAnalyzer para buscar variables
     * @return TipoVariable resultante
     * @throws Exception si hay error de tipo o variable desconocida
     */
    public static TipoVariable inferirTipo(String expr, SemanticAnalyzer semantic) throws Exception {
        expr = expr.trim();
        if (expr.isEmpty()) throw new Exception("Expresión vacía");

        // Caso literal
        if (expr.matches("\\d+")) return TipoVariable.INT;
        if (expr.matches("\\d+\\.\\d+")) return TipoVariable.DOUBLE;
        if (expr.equals("true") || expr.equals("false")) return TipoVariable.BOOLEAN;
        if (expr.startsWith("\"") && expr.endsWith("\"")) return TipoVariable.STRING;

        // Caso variable
        Simbolo simbolo = semantic.buscarSimbolo(expr);
        if (simbolo != null && !simbolo.esFuncion()) return simbolo.getTipo();

        // Expresiones con paréntesis
        if (expr.startsWith("(") && expr.endsWith(")")) {
            return inferirTipo(expr.substring(1, expr.length() - 1), semantic);
        }

        // Operadores: lógica, comparación y aritmética
        String[] operadoresLogicos = {"&&", "\\|\\|"};
        String[] operadoresComparacion = {"==", "!=", "<=", ">=", "<", ">"};
        String[] operadoresAritmeticos = {"\\+", "-", "\\*", "/"};

        // 1. Evaluar operadores lógicos
        for (String op : operadoresLogicos) {
            String[] partes = splitByOperator(expr, op);
            if (partes != null) {
                TipoVariable t1 = inferirTipo(partes[0], semantic);
                TipoVariable t2 = inferirTipo(partes[1], semantic);
                if (t1 != TipoVariable.BOOLEAN || t2 != TipoVariable.BOOLEAN) {
                    throw new Exception("Operador lógico requiere boolean: " + expr);
                }
                return TipoVariable.BOOLEAN;
            }
        }

        // 2. Evaluar operadores de comparación
        for (String op : operadoresComparacion) {
            String[] partes = splitByOperator(expr, op);
            if (partes != null) {
                TipoVariable t1 = inferirTipo(partes[0], semantic);
                TipoVariable t2 = inferirTipo(partes[1], semantic);
                if (!semantic.esCompatible(t1, t2) && !semantic.esCompatible(t2, t1)) {
                    throw new Exception("Operador de comparación incompatible: " + expr);
                }
                return TipoVariable.BOOLEAN;
            }
        }

        // 3. Evaluar operadores aritméticos
        for (String op : operadoresAritmeticos) {
            String[] partes = splitByOperator(expr, op);
            if (partes != null) {
                TipoVariable t1 = inferirTipo(partes[0], semantic);
                TipoVariable t2 = inferirTipo(partes[1], semantic);

                if ((t1 == TipoVariable.INT || t1 == TipoVariable.DOUBLE) &&
                    (t2 == TipoVariable.INT || t2 == TipoVariable.DOUBLE)) {
                    if (t1 == TipoVariable.DOUBLE || t2 == TipoVariable.DOUBLE) return TipoVariable.DOUBLE;
                    return TipoVariable.INT;
                } else {
                    throw new Exception("Operación aritmética inválida entre tipos: " + t1 + " y " + t2);
                }
            }
        }

        throw new Exception("No se pudo inferir el tipo de la expresión: " + expr);
    }

    // ------------------ Helpers ------------------

    /**
     * Divide la expresión por el operador principal.
     * Devuelve null si no se encuentra el operador fuera de paréntesis.
     */
    private static String[] splitByOperator(String expr, String operadorRegex) {
        int paren = 0;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') paren++;
            else if (c == ')') paren--;
            else {
                if (paren == 0) {
                    Matcher m = Pattern.compile(operadorRegex).matcher(expr.substring(i));
                    if (m.lookingAt()) {
                        String left = expr.substring(0, i).trim();
                        String right = expr.substring(i + m.group().length()).trim();
                        return new String[]{left, right};
                    }
                }
            }
        }
        return null;
    }
}
