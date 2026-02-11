package model;

/**
 * RegistroLog — Representa un evento importante durante la ejecución
 * del algoritmo de Backtracking.
 *
 * Cada registro contiene:
 *   - El tipo de evento (EXITO, ERROR, ARRASTRE, PODA, CRITICO)
 *   - El mensaje descriptivo del evento
 *   - Timestamp para ordenamiento
 */
public class RegistroLog {

    private TipoLog tipo;
    private String mensaje;
    private long timestamp;

    public RegistroLog(TipoLog tipo, String mensaje) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.timestamp = System.currentTimeMillis();
    }

    // ---- Getters ----
    public TipoLog getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + tipo + "] " + mensaje;
    }
}
