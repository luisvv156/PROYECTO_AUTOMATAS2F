package parser;

import semantic.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AnalizadorSemanticoAvanzado {
    private final SemanticAnalyzer semantic;
    private final List<String> errores = new ArrayList<>();
    private int lineaActual = 0;

    public AnalizadorSemanticoAvanzado(SemanticAnalyzer semantic) {
        this.semantic = semantic;
    }

    public List<String> analizar(String codigo) {
        errores.clear();
        semantic.reiniciar();
        semantic.abrirAmbito("Global");
        lineaActual = 0;

        String[] lineas = codigo.split("\\n");
        Deque<String> bloqueStack = new ArrayDeque<>();

        for (String linea : lineas) {
            lineaActual++;
            linea = linea.trim();
            if (linea.isEmpty()) continue;

            try {
                // Manejo de apertura y cierre de bloques
                if (linea.endsWith("{")) {
                    semantic.abrirAmbito("Bloque_" + lineaActual);
                    bloqueStack.push("{");
                    linea = linea.substring(0, linea.length() - 1).trim();
                    if (!linea.isEmpty()) analizarLinea(linea);
                } else if (linea.equals("}")) {
                    if (bloqueStack.isEmpty()) {
                        errores.add("[Error línea " + lineaActual + "] Cierre de bloque sin apertura");
                    } else {
                        bloqueStack.pop();
                        semantic.cerrarAmbito();
                    }
                } else {
                    analizarLinea(linea);
                }
            } catch (Exception ex) {
                errores.add("[Error línea " + lineaActual + "] " + ex.getMessage());
            }
        }

        // Cerrar bloques abiertos automáticamente
        while (!bloqueStack.isEmpty()) {
            bloqueStack.pop();
            semantic.cerrarAmbito();
        }

        return errores;
    }

    private void analizarLinea(String linea) throws Exception {
        if (esDeclaracionFuncion(linea)) {
            analizarFuncion(linea);
        } else if (esDeclaracionVariable(linea)) {
            analizarDeclaracion(linea);
        } else if (linea.contains("=")) {
            analizarAsignacion(linea);
        } else if (linea.startsWith("if")) {
            analizarIf(linea);
        } else if (linea.startsWith("while")) {
            analizarWhile(linea);
        } else if (!linea.equals("{") && !linea.equals("}")) {
            throw new Exception("Sentencia no reconocida");
        }
    }

    // ------------------ Declaraciones ------------------

    private boolean esDeclaracionVariable(String linea) {
        return linea.matches("^(int|double|boolean|String)\\s+\\w+(\\s*=.*)?;");
    }

    private boolean esDeclaracionFuncion(String linea) {
        return linea.matches("^(int|double|boolean|String|void)\\s+\\w+\\s*\\(.*\\)\\s*\\{?");
    }

    private void analizarDeclaracion(String linea) throws Exception {
        String sinPuntoYComa = linea.endsWith(";") ? linea.substring(0, linea.length() - 1) : linea;
        String[] partes = sinPuntoYComa.split("=", 2);

        String declaracion = partes[0].trim();
        String valor = partes.length == 2 ? partes[1].trim() : null;

        String[] tokens = declaracion.split("\\s+");
        if (tokens.length != 2) throw new Exception("Declaración mal formada");

        String tipoStr = tokens[0];
        String id = tokens[1];

        TipoVariable tipo = TipoVariable.fromString(tipoStr);
        if (tipo == TipoVariable.DESCONOCIDO) throw new Exception("Tipo desconocido: " + tipoStr);

        semantic.declararVariable(id, tipo);

        if (valor != null) {
            TipoVariable tipoValor = ExpressionEvaluator.inferirTipo(valor, semantic);
            if (!semantic.esCompatible(tipo, tipoValor)) {
                throw new Exception("Asignación incompatible en declaración: " + id);
            }
        }
    }

    // ------------------ Funciones ------------------

    private void analizarFuncion(String linea) throws Exception {
        Pattern p = Pattern.compile("^(int|double|boolean|String|void)\\s+(\\w+)\\s*\\((.*)\\)\\s*\\{?");
        Matcher m = p.matcher(linea);
        if (!m.matches()) throw new Exception("Declaración de función inválida");

        String tipoStr = m.group(1);
        String nombre = m.group(2);
        String params = m.group(3);

        TipoVariable tipoRetorno = TipoVariable.fromString(tipoStr);
        List<TipoVariable> listaParams = new ArrayList<>();

        if (!params.isBlank()) {
            String[] paramTokens = params.split(",");
            for (String param : paramTokens) {
                String[] partes = param.trim().split("\\s+");
                if (partes.length != 2) throw new Exception("Parámetro mal formado: " + param);
                TipoVariable tp = TipoVariable.fromString(partes[0]);
                if (tp == TipoVariable.DESCONOCIDO) throw new Exception("Tipo de parámetro desconocido: " + partes[0]);
                listaParams.add(tp);
            }
        }

        Simbolo func = new Simbolo(nombre, tipoRetorno, listaParams);
        semantic.declararVariable(nombre, tipoRetorno); // Guardar la función como símbolo
    }

    // ------------------ Asignaciones ------------------

    private void analizarAsignacion(String linea) throws Exception {
        String sinPuntoYComa = linea.endsWith(";") ? linea.substring(0, linea.length() - 1) : linea;
        String[] partes = sinPuntoYComa.split("=", 2);
        if (partes.length != 2) throw new Exception("Asignación mal formada");

        String id = partes[0].trim();
        String expr = partes[1].trim();

        TipoVariable tipoVar = semantic.obtenerTipoVariable(id);
        TipoVariable tipoExpr = ExpressionEvaluator.inferirTipo(expr, semantic);

        if (!semantic.esCompatible(tipoVar, tipoExpr)) {
            throw new Exception("Error de tipo en asignación a '" + id + "'");
        }
    }

    // ------------------ Condicionales y bucles ------------------

    private void analizarIf(String linea) throws Exception {
        String condicion = extraerCondicion(linea, "if");
        TipoVariable tipoCond = ExpressionEvaluator.inferirTipo(condicion, semantic);
        if (tipoCond != TipoVariable.BOOLEAN) {
            throw new Exception("Condición del if debe ser boolean");
        }
    }

    private void analizarWhile(String linea) throws Exception {
        String condicion = extraerCondicion(linea, "while");
        TipoVariable tipoCond = ExpressionEvaluator.inferirTipo(condicion, semantic);
        if (tipoCond != TipoVariable.BOOLEAN) {
            throw new Exception("Condición del while debe ser boolean");
        }
    }

    private String extraerCondicion(String linea, String keyword) throws Exception {
        int start = linea.indexOf('(');
        int end = linea.lastIndexOf(')');
        if (start < 0 || end < 0 || end <= start) throw new Exception("Sintaxis inválida en " + keyword);
        return linea.substring(start + 1, end).trim();
    }
}
