package view;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import model.EstadoNodo;
import model.NodoArbol;
import model.RegistroLog;
import model.TipoLog;

/**
 * PanelArbol — Visualiza la ejecución del Backtracking como árbol jerárquico.
 * Muestra cómo el algoritmo explora el espacio de estados para encontrar
 * la mejor combinación de materias sin conflictos horarios.
 *
 * Se actualiza automáticamente desde el SwingWorker vía métodos thread-safe.
 */
public class PanelArbol extends JPanel {

    private final List<RegistroLog> logs = new ArrayList<>();
    private NodoArbol raizArbol;
    private ArbolPanel panelArbol;
    private JScrollPane scrollPane;
    private double zoom = 1.0;

    public PanelArbol() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        construirInterfaz();
    }

    /**
     * Construye la interfaz del panel
     */
    private void construirInterfaz() {
        // ---- Encabezado ----
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PRINCIPAL);

        JLabel lblTitulo = new JLabel("ÁRBOL DE EJECUCIÓN - Visualización del Backtracking");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(Color.BLACK);
        header.add(lblTitulo, BorderLayout.WEST);

        JLabel lblDescripcion = new JLabel("Muestra cómo el algoritmo explora el espacio de soluciones");
        lblDescripcion.setFont(Theme.FONT_TINY);
        lblDescripcion.setForeground(Color.DARK_GRAY);

        // Panel derecho: descripción + controles (zoom)
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(lblDescripcion, BorderLayout.CENTER);

        // Controles de Zoom
        JPanel zoomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        zoomPanel.setOpaque(false);
        JLabel lblZoom = new JLabel("Zoom:");
        lblZoom.setForeground(Theme.TEXT_APAGADO);
        JSlider sliderZoom = new JSlider(50, 200, 100);
        sliderZoom.setPreferredSize(new Dimension(120, 16));
        sliderZoom.setOpaque(false);
        JLabel lblZoomVal = new JLabel("100%");
        lblZoomVal.setForeground(Theme.CIAN_NEON);
        sliderZoom.addChangeListener(e -> {
            int v = sliderZoom.getValue();
            lblZoomVal.setText(v + "%");
            setZoom(v / 100.0);
        });

        zoomPanel.add(lblZoom);
        zoomPanel.add(sliderZoom);
        zoomPanel.add(lblZoomVal);

        rightPanel.add(zoomPanel, BorderLayout.SOUTH);
        header.add(rightPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ---- Panel del árbol ----
        panelArbol = new ArbolPanel();
        scrollPane = new JScrollPane(panelArbol);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1, true));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Ajusta el zoom del visualizador (0.5 = 50%, 2.0 = 200%)
     */
    public void setZoom(double z) {
        if (z <= 0) return;
        this.zoom = z;
        SwingUtilities.invokeLater(() -> {
            if (panelArbol != null) panelArbol.actualizarContenido();
        });
    }

    // ================================================================
    // MÉTODOS THREAD-SAFE (llamados desde SwingWorker)
    // ================================================================

    /**
     * Añade un registro de log a la lista (thread-safe)
     */
    public void agregarLog(RegistroLog log) {
        logs.add(log);
    }

    /**
     * Actualiza el árbol de ejecución (thread-safe)
     */
    public void actualizarArbol(NodoArbol raiz) {
        this.raizArbol = raiz;
        SwingUtilities.invokeLater(() -> {
            panelArbol.actualizarContenido();
        });
    }

    /**
     * Reinicia el panel (limpia logs y árbol)
     */
    public void resetear() {
        logs.clear();
        raizArbol = null;
        SwingUtilities.invokeLater(() -> {
            panelArbol.actualizarContenido();
        });
    }

    // ================================================================

    // ================================================================
    // INNER CLASS: ArbolPanel — Dibuja el árbol de ejecución con explicación
    // ================================================================
    class ArbolPanel extends JPanel {
        private ArbolVisualizer visualizador;

        ArbolPanel() {
            setBackground(Color.WHITE);
            setDoubleBuffered(true);
        }

        void actualizarContenido() {
            visualizador = new ArbolVisualizer(raizArbol);
            visualizador.setZoom(PanelArbol.this.zoom);
            if (raizArbol != null && raizArbol.getCantHijos() > 0) {
                Dimension dim = visualizador.getDimension();
                setPreferredSize(new Dimension(Math.max(700, dim.width), Math.max(500, dim.height)));
            } else {
                setPreferredSize(new Dimension(700, 500));
            }
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (raizArbol == null || raizArbol.getCantHijos() == 0) {
                g2.setColor(Theme.TEXT_APAGADO);
                g2.setFont(Theme.FONT_BODY);
                String msg = "Inicia la simulación para ver el árbol jerárquico...";
                int msgWidth = g2.getFontMetrics().stringWidth(msg);
                g2.drawString(msg, (getWidth() - msgWidth) / 2, getHeight() / 2 - 40);
                
                // Mostrar leyenda incluso sin árbol
                dibujarLeyenda(g2);
                return;
            }

            if (visualizador != null) {
                visualizador.dibujar(g2);
                dibujarLeyenda(g2);
            }
        }

        private void dibujarLeyenda(Graphics2D g2) {
            int y = getHeight() - 160;
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString("LEYENDA DEL ÁRBOL:", 12, y);

            y += 22;

            // EXITOSO (pastel verde)
            g2.setColor(new Color(206, 255, 210));
            g2.fillRect(12, y - 12, 16, 16);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(12, y - 12, 16, 16);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString("EXITOSO: Materia asignada sin conflictos", 36, y);

            y += 24;

            // PODADO (pastel naranja)
            g2.setColor(new Color(255, 235, 205));
            g2.fillRect(12, y - 12, 16, 16);
            g2.setColor(Color.BLACK);
            g2.drawRect(12, y - 12, 16, 16);
            g2.drawString("PODADO: Rama descartada (conflicto horario)", 36, y);

            y += 24;

            // BACKTRACK (pastel violeta)
            g2.setColor(new Color(235, 220, 255));
            g2.fillRect(12, y - 12, 16, 16);
            g2.setColor(Color.BLACK);
            g2.drawRect(12, y - 12, 16, 16);
            g2.drawString("BACKTRACK: Rama explorada sin solución", 36, y);

            y += 26;
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Camino de la solución final (resaltado)", 12, y);
        }
    }

    /**
     * Utilidad privada: Color con alfa (transparencia)
     */
    private static Color conAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
