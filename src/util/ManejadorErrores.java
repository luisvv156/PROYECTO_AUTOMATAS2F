package util;

import java.util.ArrayList;
import java.util.List;

public class ManejadorErrores {
    private final List<String> errores = new ArrayList<>();

    public void agregar(String error) { errores.add(error); }
    public void limpiar() { errores.clear(); }
    public boolean hayErrores() { return !errores.isEmpty(); }
    public List<String> getErrores() { return new ArrayList<>(errores); }
}