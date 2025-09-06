package semantic;

import java.util.*;

public class TablaSimbolos {
    private final Deque<Map<String, Simbolo>> pilaAmbitos = new ArrayDeque<>();
    private final Deque<String> nombresAmbitos = new ArrayDeque<>();
    private final List<SimboloConAmbito> simbolos = new ArrayList<>(); // Histórico plano para GUI

    public TablaSimbolos() {
        abrirAmbito("Global");
    }

    public void abrirAmbito(String nombre) {
        pilaAmbitos.push(new HashMap<>());
        nombresAmbitos.push(nombre == null ? "Bloque" : nombre);
    }

    public void cerrarAmbito() {
        if (!pilaAmbitos.isEmpty()) {
            pilaAmbitos.pop();
        }
        if (!nombresAmbitos.isEmpty()) {
            nombresAmbitos.pop();
        }
    }

    public void reiniciar() {
        pilaAmbitos.clear();
        nombresAmbitos.clear();
        simbolos.clear();
        abrirAmbito("Global");
    }

    public boolean existeEnAmbitoActual(String nombre) {
        if (pilaAmbitos.isEmpty()) return false;
        Map<String, Simbolo> actual = pilaAmbitos.peek();
        return actual != null && actual.containsKey(nombre);
    }

    public boolean declarar(Simbolo simbolo) {
        if (pilaAmbitos.isEmpty()) abrirAmbito("Global");
        Map<String, Simbolo> actual = pilaAmbitos.peek();
        if (actual.containsKey(simbolo.getNombre())) return false;
        actual.put(simbolo.getNombre(), simbolo);
        simbolos.add(new SimboloConAmbito(simbolo, nombresAmbitos.peek()));
        return true;
    }

    public Simbolo buscar(String nombre) {
        for (Map<String, Simbolo> ambito : pilaAmbitos) {
            if (ambito.containsKey(nombre)) return ambito.get(nombre);
        }
        return null;
    }

    public List<Simbolo> getSimbolos() {
        // Devuelve todos los símbolos únicos actuales (aplanado)
        List<Simbolo> res = new ArrayList<>();
        for (Map<String, Simbolo> ambito : pilaAmbitos) res.addAll(ambito.values());
        return res;
    }

    public static class SimboloConAmbito {
        private final Simbolo simbolo;
        private final String ambito;
        public SimboloConAmbito(Simbolo simbolo, String ambito) {
            this.simbolo = simbolo;
            this.ambito = ambito;
        }
        public Simbolo getSimbolo() { return simbolo; }
        public String getAmbito() { return ambito; }
    }

    public List<SimboloConAmbito> obtenerSimbolosConAmbito() {
        return new ArrayList<>(simbolos);
    }
}