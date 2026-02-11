import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Map;
import java.awt.image.BufferedImage;
import java.awt.*;
import javax.swing.*;
import controller.*;
import model.*;
import view.*;

/**
 * ═══════════════════════════════════════════════════════════════════
 *  SISTEMA INTELIGENTE DE MATRICULACIÓN
 *  con Backtracking y Priorización de Arrastres
 * ═══════════════════════════════════════════════════════════════════
 *
 *  Entry point de la aplicación.
 *  Crea el JFrame, los 5 tabs, y conecta el controlador principal.
 *
 *  Compilar:
 *      javac -d bin -sourcepath src src/Main.java
 *
 *  Ejecutar:
 *      java -cp bin Main
 * ═══════════════════════════════════════════════════════════════════
 */
public class Main {

    public static void main(String[] args) {
        // Ejecutar en el EDT
        SwingUtilities.invokeLater(Main::iniciarAplicacion);
    }

    private static void iniciarAplicacion() {
        // Configurar look & feel del sistema para que no interfiera
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.err.println("Error al configurar el Look & Feel: " + e.getMessage());
        }

        // Datos maestros
        List<Materia> materias = GeneradorNRCs.crearMallaCurricular();
        Map<String, java.util.List<NRC>> nrcs = GeneradorNRCs.generarNRCs(materias);

        // ── Crear paneles ──
        PanelMallaCurricular panelMalla = new PanelMallaCurricular(materias);
        PanelConsultaNRCs panelNRCs = new PanelConsultaNRCs(materias, nrcs);
        PanelSimulacion panelSim = new PanelSimulacion();
        PanelResultados panelRes = new PanelResultados();
        PanelConfiguracion panelConfig = new PanelConfiguracion(materias, nrcs);
        PanelArbol panelArbol = new PanelArbol();

        // ── CyberTabbedPane ──
        CyberTabbedPane tabbedPane = new CyberTabbedPane();
        tabbedPane.addTab("Malla Curricular", panelMalla);
        tabbedPane.addTab("Consulta NRCs", panelNRCs);
        tabbedPane.addTab("Simulación", panelSim);
        tabbedPane.addTab("Resultados", panelRes);
        tabbedPane.addTab("Árbol Ejecución", panelArbol);
        tabbedPane.addTab("Configuración", panelConfig);

        // ── Frame principal ──
        JFrame frame = new JFrame("Sistema de Matriculación");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1024, 768);
        frame.setLocationRelativeTo(null);
        frame.setIconImage(crearIconoApp());

        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.setVisible(true);

        // ── Conectar controlador principal ──
        // IMPORTANTE: pasar la MISMA lista de materias para que los cambios sean consistentes
        new ControladorPrincipal(tabbedPane, materias, nrcs, panelMalla, panelNRCs, panelSim, panelRes, panelArbol, panelConfig);
    }

    // ── Icono de la aplicación (generado en memoria) ──
    private static Image crearIconoApp() {
        int size = 64;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint grad = new GradientPaint(0, 0, new Color(0, 229, 255), 30, 30, new Color(0x00, 0x66, 0xAA));
        g2.setPaint(grad);
        g2.fill(new RoundRectangle2D.Double(0, 0, size, size, 16, 16));

        g2.setColor(new Color(0x88, 0x88, 0x88));
        g2.setFont(new Font("Arial", Font.BOLD, 24));
        g2.drawString("SM", 16, 40);

        g2.dispose();
        return image;
    }
}
