package semantic;

import java.util.List;
import java.util.Objects;

public class Simbolo {
    private final String nombre;
    private final TipoVariable tipo;
    private final boolean esFuncion;
    private final List<TipoVariable> parametros; // Solo para funciones

    public Simbolo(String nombre, TipoVariable tipo) {
        this.nombre = Objects.requireNonNull(nombre, "Nombre no puede ser null");
        this.tipo = Objects.requireNonNull(tipo, "Tipo no puede ser null");
        this.esFuncion = false;
        this.parametros = null;
    }

    public Simbolo(String nombre, TipoVariable tipo, List<TipoVariable> parametros) {
        this.nombre = Objects.requireNonNull(nombre, "Nombre no puede ser null");
        this.tipo = Objects.requireNonNull(tipo, "Tipo no puede ser null");
        this.esFuncion = true;
        this.parametros = parametros == null ? List.of() : List.copyOf(parametros);
    }

    public String getNombre() { return nombre; }
    public TipoVariable getTipo() { return tipo; }
    public boolean esFuncion() { return esFuncion; }
    // Alias para evitar errores si el llamador usa estilo "isFuncion"
    public boolean isFuncion() { return esFuncion(); }
    public List<TipoVariable> getParametros() { return parametros; }

    @Override
    public String toString() {
        if (esFuncion) {
            return String.format("Func %s(%s): %s", nombre, parametros, tipo);
        } else {
            return String.format("Var %s: %s", nombre, tipo);
        }
    }
}