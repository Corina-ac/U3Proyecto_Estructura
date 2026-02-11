package model;

import java.util.List;

/**
 * Resumen académico calculado a partir de la lista de materias.
 * Se recomputa cada vez que cambia el estado de una materia.
 */
public class ResumenAcademico {
    private final int creditosAprobados;
    private final int creditosTotales;
    private final int materiaspendientes;
    private final int materiasArrastre;
    private final int materiasAprobadas;

    private ResumenAcademico(int aprobados, int totales, int pendientes, int arrastres, int aprobadas) {
        this.creditosAprobados  = aprobados;
        this.creditosTotales    = totales;
        this.materiaspendientes = pendientes;
        this.materiasArrastre   = arrastres;
        this.materiasAprobadas  = aprobadas;
    }

    /** Factory: calcula el resumen a partir de la lista actual de materias */
    public static ResumenAcademico calcular(List<Materia> materias) {
        int aprobados  = 0;
        int totales    = 0;
        int pendientes = 0;
        int arrastres  = 0;
        int aprobadas  = 0;

        for (Materia m : materias) {
            totales += m.getCreditos();
            switch (m.getEstado()) {
                case APROBADA:
                    aprobados += m.getCreditos();
                    aprobadas++;
                    break;
                case REPROBADA:
                    arrastres++;
                    break;
                case PENDIENTE:
                    pendientes++;
                    break;
            }
        }
        return new ResumenAcademico(aprobados, totales, pendientes, arrastres, aprobadas);
    }

    // ── Getters ──
    public int getCreditosAprobados()  { return creditosAprobados; }
    public int getCreditosTotales()    { return creditosTotales; }
    public int getMateriaspendientes() { return materiaspendientes; }
    public int getMateriasArrastre()   { return materiasArrastre; }
    public int getMateriasAprobadas()  { return materiasAprobadas; }

    /** Porcentaje de avance académico */
    public double getPorcentajeAvance() {
        return creditosTotales > 0
                ? (creditosAprobados * 100.0) / creditosTotales
                : 0.0;
    }
}
