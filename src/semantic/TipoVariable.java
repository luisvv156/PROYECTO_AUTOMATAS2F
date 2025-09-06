package semantic;

public enum TipoVariable {
    INT, DOUBLE, BOOLEAN, STRING, VOID, ARRAY, DESCONOCIDO;

    public static TipoVariable fromString(String tipo) {
        if (tipo == null) return DESCONOCIDO;
        return switch (tipo) {
            case "int" -> INT;
            case "double" -> DOUBLE;
            case "boolean" -> BOOLEAN;
            case "String" -> STRING;
            case "void" -> VOID;
            default -> DESCONOCIDO;
        };
    }

    @Override
    public String toString() {
        return switch (this) {
            case INT -> "int";
            case DOUBLE -> "double";
            case BOOLEAN -> "boolean";
            case STRING -> "String";
            case VOID -> "void";
            case ARRAY -> "array";
            default -> "desconocido";
        };
    }
}