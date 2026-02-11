package controller;

import model.*;
import view.*;

import javax.swing.*;
import java.util.List;
import java.util.Map;

/**
 * Controlador Principal.
 *
 * Orquestra:
 *   - Inicialización de datos (malla + NRCs)
 *   - Conexión entre ControladorMalla y ControladorSimulacion
 *   - Regeneración de NRCs (actualiza todos los paneles)
 *   - Redirección de tabs (ej. al terminar la simulación → ir a Resultados)
 */
public class ControladorPrincipal {

    private final CyberTabbedPane    tabbedPane;
    private final List<Materia>      materias;
    private Map<String, List<NRC>>   nrcs;

    private final PanelMallaCurricular panelMalla;
    private final PanelConsultaNRCs    panelNRCs;
    private final PanelSimulacion      panelSim;
    private final PanelResultados      panelRes;
    private final PanelArbol           panelArbol;
    private final PanelConfiguracion   panelConfig;

    private final ControladorMalla      ctrlMalla;
    private final ControladorSimulacion ctrlSim;

    public ControladorPrincipal(CyberTabbedPane tabbedPane,
                                 List<Materia> materias,
                                 Map<String, List<NRC>> nrcs,
                                 PanelMallaCurricular panelMalla,
                                 PanelConsultaNRCs    panelNRCs,
                                 PanelSimulacion      panelSim,
                                 PanelResultados      panelRes,
                                 PanelArbol           panelArbol,
                                 PanelConfiguracion   panelConfig) {
        this.tabbedPane  = tabbedPane;
        this.materias    = materias;     // ← Usar la misma lista que se pasó a los paneles
        this.nrcs        = nrcs;         // ← Usar la misma que se pasó a los paneles
        this.panelMalla  = panelMalla;
        this.panelNRCs   = panelNRCs;
        this.panelSim    = panelSim;
        this.panelRes    = panelRes;
        this.panelArbol  = panelArbol;
        this.panelConfig = panelConfig;

        // Controladores (usan la MISMA lista de materias)
        ctrlMalla = new ControladorMalla(materias, panelMalla);
        ctrlSim   = new ControladorSimulacion(materias, nrcs, panelSim, panelRes, panelArbol);

        conectarEventos();
    }

    private void conectarEventos() {
        // Cuando cambia la malla → actualizar info del panel de simulación
        ctrlMalla.setOnMallaChanged(() -> {
            // Actualizar el texto informativo en la simulación
            // (se hace cuando se inicia, así que solo notificamos)
        });

        // Cuando la simulación termina exitosamente → ir al tab de Árbol Ejecución
        ctrlSim.setOnSimulacionDone(() -> {
            SwingUtilities.invokeLater(() -> {
                tabbedPane.setSelectedIndex(4); // Tab de Árbol Ejecución
            });
        });

        // Regenerar NRCs desde el panel de configuración
        panelConfig.setOnRegenerarNRCs(() -> {
            regenerarNRCs();
        });
    }

    /** Regenera los NRCs y actualiza todos los paneles que los usan */
    private void regenerarNRCs() {
        nrcs = GeneradorNRCs.generarNRCs(materias);

        // Actualizar paneles
        panelNRCs.setNrcs(nrcs);
        panelConfig.setNrcs(nrcs);
        ctrlSim.setNrcs(nrcs);

        // Reset la simulación (los NRCs cambiaron, los resultados anteriores no son válidos)
        panelSim.resetSimulacion();
        panelSim.setEstadoSimulacion("idle");
        panelRes.setResultados(null);
    }
}
