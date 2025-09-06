package semantic;

import java.util.ArrayList;
import java.util.List;

public class SemanticAnalyzer {
    private final TablaSimbolos tablaSimbolos;

    public SemanticAnalyzer() {
        this.tablaSimbolos = new TablaSimbolos();
    }
    public SemanticAnalyzer(TablaSimbolos ts) {
        this.tablaSimbolos = ts == null ? new TablaSimbolos() : ts;
    }

    public void abrirAmbito() { tablaSimbolos.abrirAmbito("Bloque"); }
    public void abrirAmbito(String nombreAmbito) { tablaSimbolos.abrirAmbito(nombreAmbito); }
    public void cerrarAmbito() { tablaSimbolos.cerrarAmbito(); }
    public void reiniciar() { tablaSimbolos.reiniciar(); }

    public boolean existeEnAmbitoActual(String nombre) { return tablaSimbolos.existeEnAmbitoActual(nombre); }

    public void declararVariable(String nombre, TipoVariable tipo) throws Exception {
        if (existeEnAmbitoActual(nombre)) {
            throw new Exception("Variable ya declarada en este ámbito: " + nombre);
        }
        boolean ok = tablaSimbolos.declarar(new Simbolo(nombre, tipo));
        if (!ok) throw new Exception("Variable ya declarada en este ámbito: " + nombre);
    }

    public Simbolo buscarSimbolo(String nombre) { return tablaSimbolos.buscar(nombre); }

    public TipoVariable obtenerTipoVariable(String nombre) throws Exception {
        Simbolo s = tablaSimbolos.buscar(nombre);
        if (s == null) throw new Exception("Variable no declarada: " + nombre);
        if (s.esFuncion()) throw new Exception(nombre + " es una función, no una variable");
        return s.getTipo();
    }

    public boolean esCompatible(TipoVariable destino, TipoVariable origen) {
        if (destino == origen) return true;
        return destino == TipoVariable.DOUBLE && origen == TipoVariable.INT;
    }

    public List<TablaSimbolos.SimboloConAmbito> obtenerSimbolosConAmbito() {
        return tablaSimbolos.obtenerSimbolosConAmbito();
    }

    public List<Simbolo> getSimbolos() {
        return tablaSimbolos.getSimbolos();
    }

    public TablaSimbolos getTablaSimbolos() { return tablaSimbolos; }
}