package controller;

import model.*;
import view.PanelMallaCurricular;

import java.util.List;

/**
 * Controlador de la Malla Curricular.
 *
 * Responsabilidades:
 *   - Recibir el evento de click (materia + nuevo estado) desde PanelMallaCurricular
 *   - Actualizar el modelo (Materia.setEstado)
 *   - Ordenar al panel que se refrescar
 *   - Notificar al controlador principal si es necesario (ej. para actualizar otros paneles)
 */
public class ControladorMalla {

    private final List<Materia> materias;
    private final PanelMallaCurricular panelMalla;
    private Runnable onMallaChanged; // callback hacia el controlador principal

    public ControladorMalla(List<Materia> materias, PanelMallaCurricular panelMalla) {
        this.materias  = materias;
        this.panelMalla = panelMalla;

        // Conectar callback del panel
        panelMalla.setOnEstadoChange((id, nuevoEstado) -> {
            cambiarEstado(id, nuevoEstado);
        });
    }

    public void setOnMallaChanged(Runnable callback) {
        this.onMallaChanged = callback;
    }

    /**
     * Cambia el estado de una materia por su ID y notifica a la vista.
     */
    private void cambiarEstado(String materiaId, EstadoMateria nuevoEstado) {
        for (Materia m : materias) {
            if (m.getId().equals(materiaId)) {
                m.setEstado(nuevoEstado);
                break;
            }
        }
        // Recalcular habilitación de todas las materias (algunos prerequisitos cambiaron)
        recalcularHabilitacion(materias);

        // Refrescar la vista de la malla
        panelMalla.refrescar();

        // Notificar al controlador principal
        if (onMallaChanged != null) {
            onMallaChanged.run();
        }
    }

    /**
     * Recalcula el flag 'habilitada' para todas las materias.
     * Una materia se habilita si TODOS sus prerequisitos tienen estado APROBADA.
     * Las materias sin prerequisitos siempre están habilitadas.
     */
    private void recalcularHabilitacion(List<Materia> materias) {
        for (Materia m : materias) {
            if (m.getPrerequisitos().isEmpty()) {
                // Sin prerequisitos → siempre habilitada
                m.setHabilitada(true);
            } else {
                // Verificar que TODOS los prerequisitos estén aprobados
                boolean todoAprobado = true;
                for (String prereqId : m.getPrerequisitos()) {
                    Materia prereq = buscarMateria(prereqId);
                    if (prereq == null || prereq.getEstado() != EstadoMateria.APROBADA) {
                        todoAprobado = false;
                        break;
                    }
                }
                m.setHabilitada(todoAprobado);
            }
        }
    }

    /** Obtiene la materia por ID */
    public Materia buscarMateria(String id) {
        for (Materia m : materias) {
            if (m.getId().equals(id)) return m;
        }
        return null;
    }
}
