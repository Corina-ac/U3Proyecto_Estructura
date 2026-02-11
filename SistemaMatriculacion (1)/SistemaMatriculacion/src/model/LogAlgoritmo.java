package model;

/**
 * Representa un evento de log emitido por el motor de backtracking.
 * Cada log tiene un tipo (con color e icono), un mensaje descriptivo,
 * y opcionalmente la materia involucrada.
 */
public class LogAlgoritmo {
    private static int contador = 0;

    private final int id;
    private final TipoLog tipo;
    private final String mensaje;
    private final String materiaId; // puede ser null

    public LogAlgoritmo(TipoLog tipo, String mensaje, String materiaId) {
        this.id         = ++contador;
        this.tipo       = tipo;
        this.mensaje    = mensaje;
        this.materiaId  = materiaId;
    }

    public static void resetContador() { contador = 0; }

    public int getId()           { return id; }
    public TipoLog getTipo()     { return tipo; }
    public String getMensaje()   { return mensaje; }
    public String getMateriaId() { return materiaId; }
}
