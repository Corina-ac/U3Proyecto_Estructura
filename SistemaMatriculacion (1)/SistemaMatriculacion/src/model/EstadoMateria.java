package model;

public enum EstadoMateria {
    PENDIENTE("Pendiente"),
    APROBADA("Aprobada"),
    REPROBADA("Reprobada");

    private final String etiqueta;

    EstadoMateria(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Cicla al siguiente estado: PENDIENTE -> APROBADA -> REPROBADA -> PENDIENTE */
    public EstadoMateria siguiente() {
        switch (this) {
            case PENDIENTE: return APROBADA;
            case APROBADA:  return REPROBADA;
            case REPROBADA: return PENDIENTE;
            default:        return PENDIENTE;
        }
    }
}
