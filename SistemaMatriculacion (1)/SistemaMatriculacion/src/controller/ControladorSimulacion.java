package controller;

import model.*;
import view.PanelSimulacion;
import view.PanelResultados;
import view.PanelArbol;
import view.Theme;

import javax.swing.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controlador de la Simulación.
 *
 * Responsabilidades:
 *   - Crear y ejecutar el SwingWorker que llama a AlgoritmosProcesos
 *   - Puente entre el algoritmo (hilo separado) y la vista (EDT)
 *   - Controlar pausa / cancelación
 *   - Entregar los resultados al PanelResultados cuando la simulación termina
 */
public class ControladorSimulacion {

    private final List<Materia>              materias;
    private final Map<String, List<NRC>>     nrcs;
    private final PanelSimulacion            panelSim;
    private final PanelResultados            panelRes;
    private final PanelArbol                 panelArbol;

    private AlgoritmosProcesos motor;
    private SimuladorWorker    worker;
    private String             estadoSim = "idle"; // idle | running | paused | done | cancelled

    // Referencia mutable al mapa de NRCs (puede cambiar si se regenera)
    private Map<String, List<NRC>> nrcsActuales;

    public ControladorSimulacion(List<Materia> materias,
                                  Map<String, List<NRC>> nrcs,
                                  PanelSimulacion panelSim,
                                  PanelResultados panelRes,
                                  PanelArbol panelArbol) {
        this.materias       = materias;
        this.nrcs           = nrcs;
        this.nrcsActuales   = nrcs;
        this.panelSim       = panelSim;
        this.panelRes       = panelRes;
        this.panelArbol     = panelArbol;

        conectarCallbacks();
    }

    /** Actualiza la referencia de NRCs (tras regeneración) */
    public void setNrcs(Map<String, List<NRC>> nuevosNrcs) {
        this.nrcsActuales = nuevosNrcs;
    }

    private void conectarCallbacks() {
        panelSim.setOnIniciar(this::iniciar);
        panelSim.setOnPausar(this::pausar);
        panelSim.setOnCancelar(this::cancelar);
        panelSim.setOnReset(this::resetear);
    }

    // ─────────────────────────────────────────────────────────────
    // ACCIONES
    // ─────────────────────────────────────────────────────────────

    private void iniciar() {
        if ("running".equals(estadoSim) || "paused".equals(estadoSim)) return;

        // Filtrar materias que necesitan matriculación
        List<Materia> paraMatricula = materias.stream()
            .filter(m -> m.getEstado() == EstadoMateria.REPROBADA || m.getEstado() == EstadoMateria.PENDIENTE)
            .collect(Collectors.toList());

        if (paraMatricula.isEmpty()) {
            panelSim.resetSimulacion();
            panelSim.agregarLog(new LogAlgoritmo(TipoLog.ERROR,
                "No hay materias pendientes o en arrastre para matricular.", null));
            panelSim.setEstadoSimulacion("done");
            estadoSim = "done";
            return;
        }

        // Limpiar estados previos en UI (logs, arbol, resultados)
        panelArbol.resetear();
        panelRes.setResultados(null);

        // Info de cuántas materias
        long arrastres = paraMatricula.stream().filter(Materia::isEsArrastre).count();
        panelSim.setInfoText(paraMatricula.size() + " materias  ·  " + arrastres + " arrastres");

        // Reset visual
        panelSim.resetSimulacion();
        panelSim.setEstadoSimulacion("running");
        estadoSim = "running";

        // Crear motor con callbacks
        motor = new AlgoritmosProcesos(
            log -> {
                // Log callback: ejecutar en EDT
                SwingUtilities.invokeLater(() -> panelSim.agregarLog(log));
            },
            grid -> {
                // Grid callback: ejecutar en EDT
                SwingUtilities.invokeLater(() -> panelSim.actualizarGrid(grid));
            },
            raiz -> {
                // Tree callback: ejecutar en EDT y actualizar PanelArbol
                SwingUtilities.invokeLater(() -> panelArbol.actualizarArbol(raiz));
            }
        );

        // Crear y lanzar SwingWorker
        worker = new SimuladorWorker(motor, paraMatricula, nrcsActuales, Theme.LIMITE_CREDITOS);
        worker.execute();
    }

    private void pausar() {
        if (motor == null) return;
        motor.pausar();
        if ("running".equals(estadoSim)) {
            estadoSim = "paused";
            panelSim.setEstadoSimulacion("paused");
        } else if ("paused".equals(estadoSim)) {
            estadoSim = "running";
            panelSim.setEstadoSimulacion("running");
        }
    }

    private void cancelar() {
        if (motor == null) return;
        motor.cancelar();
        estadoSim = "cancelled";
        panelSim.setEstadoSimulacion("cancelled");
    }

    private void resetear() {
        if (motor != null) {
            motor.cancelar();
            motor = null;
        }
        worker = null;
        estadoSim = "idle";
        panelSim.resetSimulacion();
        panelSim.setEstadoSimulacion("idle");
        panelRes.setResultados(null);
    }

    // ─────────────────────────────────────────────────────────────
    // SWING WORKER
    // ─────────────────────────────────────────────────────────────

    /**
     * SwingWorker que ejecuta el algoritmo en un hilo separado
     * y entrega los resultados cuando termina.
     */
    private class SimuladorWorker extends SwingWorker<List<Asignacion>, Void> {

        private final AlgoritmosProcesos        motor;
        private final List<Materia>             paraMatricula;
        private final Map<String, List<NRC>>    nrcs;
        private final int                        maxCreditos;

        SimuladorWorker(AlgoritmosProcesos motor,
                        List<Materia> paraMatricula,
                        Map<String, List<NRC>> nrcs,
                        int maxCreditos) {
            this.motor         = motor;
            this.paraMatricula = paraMatricula;
            this.nrcs          = nrcs;
            this.maxCreditos   = maxCreditos;
        }

        @Override
        protected List<Asignacion> doInBackground() throws Exception {
            // Ejecuta el backtracking completo (bloquea este hilo hasta terminar)
            return motor.ejecutar(paraMatricula, nrcs, maxCreditos);
        }

        @Override
        protected void done() {
            try {
                List<Asignacion> resultados = get();

                if (resultados == null || resultados.isEmpty()) {
                    // Sin solución o cancelado
                    if (!"cancelled".equals(estadoSim)) {
                        estadoSim = "done";
                        panelSim.setEstadoSimulacion("done");
                    }
                    panelRes.setResultados(null);
                } else {
                    // ¡Solución encontrada!
                    estadoSim = "done";
                    panelSim.setEstadoSimulacion("done");
                    panelSim.actualizarGridFinal(construirGridFinal(resultados));

                    // Post-procesar: asegurar máximo de creditos y prioridad a arrastres
                    List<Asignacion> ordenadas = new ArrayList<>(resultados);
                    // Orden: arrastres primero
                    ordenadas.sort((a, b) -> Boolean.compare(!a.isEsArrastre(), !b.isEsArrastre()));

                    List<Asignacion> finales = new ArrayList<>();
                    int creditos = 0;
                    int maxCred = Theme.LIMITE_CREDITOS;
                    int maxItems = 5;

                    for (Asignacion a : ordenadas) {
                        if (finales.size() >= maxItems) break;
                        if (creditos + a.getMateria().getCreditos() > maxCred) continue;
                        finales.add(a);
                        creditos += a.getMateria().getCreditos();
                    }

                    // Entregar resultados limpios al panel (4-5 óptimos)
                    panelRes.setResultados(finales);

                    // Redirigir automáticamente al tab de Resultados (tab index 3)
                    if (onSimulacionDone != null) {
                        onSimulacionDone.run();
                    }
                }
            } catch (Exception e) {
                estadoSim = "done";
                panelSim.setEstadoSimulacion("done");
                panelSim.agregarLog(new LogAlgoritmo(TipoLog.ERROR,
                    "Error interno: " + e.getMessage(), null));
            }
        }
    }

    // Callback para notificar que la simulación terminó exitosamente
    private Runnable onSimulacionDone;

    public void setOnSimulacionDone(Runnable callback) {
        this.onSimulacionDone = callback;
    }

    /** Construye el mapa de grid a partir de las asignaciones finales */
    private Map<String, Asignacion> construirGridFinal(List<Asignacion> asignaciones) {
        Map<String, Asignacion> grid = new LinkedHashMap<>();
        for (Asignacion a : asignaciones) {
            String key = a.getNrc().getDiaIdx() + "-" + a.getNrc().getHoraIdx();
            grid.put(key, a);
        }
        return grid;
    }
}
