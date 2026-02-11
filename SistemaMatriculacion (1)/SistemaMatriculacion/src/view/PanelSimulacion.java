package view;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import javax.swing.*;
import model.*;

/**
 * Tab 3: Panel de Simulación.
 *
 * Estructura:
 *   [Toolbar: Iniciar | Pausar | Cancelar | Reset]  [Info: N materias, M arrastres]
 *   ┌──────────────────────────┐  ┌──────────────────────────┐
 *   │  Horario Semanal Grid    │  │  Visualizador de Árbol   │
 *   │  (parpadea en tiempo     │  │  (logs con código de     │
 *   │   real durante búsqueda) │  │   color: verde/rojo/     │
 *   │                          │  │   violeta)               │
 *   └──────────────────────────┘  └──────────────────────────┘
 */
public class PanelSimulacion extends JPanel {

    // Callbacks al controlador
    private Runnable onIniciar, onPausar, onCancelar, onReset;

    // Sub-paneles
    private final JPanel panelGrid;
    private final JPanel panelLogs;
    private final JLabel lblInfo;
    private final CyberButton btnIniciar, btnPausar, btnCancelar, btnReset;

    // Estado actual del grid y logs
    private Map<String, Asignacion> gridActual = new HashMap<>();
    private final java.util.List<LogAlgoritmo> logs = new java.util.ArrayList<>();
    private boolean solucionCompleta = false;

    public PanelSimulacion() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // ── Toolbar ──
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);

        btnIniciar  = new CyberButton("INICIAR",  CyberButton.Variante.PRIMARIO);
        btnPausar   = new CyberButton("PAUSAR",   CyberButton.Variante.AMBAR);
        btnCancelar = new CyberButton("CANCELAR", CyberButton.Variante.PELIGRO);
        btnReset    = new CyberButton("RESET",    CyberButton.Variante.SECUNDARIO);

        btnPausar.setEnabled(false);
        btnCancelar.setEnabled(false);

        btnIniciar.addActionListener(e  -> { if (onIniciar  != null) onIniciar.run(); });
        btnPausar.addActionListener(e   -> { if (onPausar   != null) onPausar.run(); });
        btnCancelar.addActionListener(e -> { if (onCancelar != null) onCancelar.run(); });
        btnReset.addActionListener(e    -> { if (onReset    != null) onReset.run(); });

        toolbar.add(btnIniciar);
        toolbar.add(btnPausar);
        toolbar.add(btnCancelar);
        toolbar.add(btnReset);

        lblInfo = new JLabel("");
        lblInfo.setFont(Theme.FONT_TINY);
        lblInfo.setForeground(new Color(0x55, 0x55, 0x5A)); // gris oscuro suave
        lblInfo.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        toolbar.add(lblInfo);

        add(toolbar, BorderLayout.NORTH);

        // ── Cuerpo: Grid + Logs side by side ──
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets = new Insets(0, 0, 0, 10);

        // Grid panel (izquierda)
        panelGrid = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintGrid((Graphics2D) g);
            }
        };
        panelGrid.setBackground(new Color(0xF5, 0xF5, 0xF5)); // gris muy claro
        panelGrid.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC), 1, true),
                "HORARIO SEMANAL",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                Theme.FONT_SECCION,
                Color.BLACK
            ),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        gbc.gridx = 0;
        body.add(panelGrid, gbc);

        // Logs panel (derecha) — scrollable
        panelLogs = new JPanel();
        panelLogs.setBackground(new Color(0xF5, 0xF5, 0xF5)); // gris muy claro
        panelLogs.setLayout(new BoxLayout(panelLogs, BoxLayout.Y_AXIS));

        JScrollPane scrollLogs = new JScrollPane(panelLogs);
        scrollLogs.setBackground(new Color(0xF5, 0xF5, 0xF5)); // gris muy claro
        scrollLogs.getViewport().setBackground(new Color(0xF5, 0xF5, 0xF5)); // gris muy claro
        scrollLogs.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC), 1, true),
            "VISUALIZADOR DE ÁRBOL",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            Theme.FONT_SECCION,
            Color.BLACK
        ));
        scrollLogs.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollLogs.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        gbc.gridx   = 1;
        gbc.insets  = new Insets(0, 0, 0, 0);
        body.add(scrollLogs, gbc);

        add(body, BorderLayout.CENTER);
    }

    // ── Setters de callbacks ──
    public void setOnIniciar(Runnable r)  { this.onIniciar  = r; }
    public void setOnPausar(Runnable r)   { this.onPausar   = r; }
    public void setOnCancelar(Runnable r) { this.onCancelar = r; }
    public void setOnReset(Runnable r)    { this.onReset    = r; }

    // ── Métodos llamados por el controlador desde el EDT ──

    public void actualizarGrid(Map<String, Asignacion> grid) {
        this.gridActual = grid;
        this.solucionCompleta = false;
        panelGrid.repaint();
    }

    public void actualizarGridFinal(Map<String, Asignacion> grid) {
        this.gridActual = grid;
        this.solucionCompleta = true;
        panelGrid.repaint();
    }

    public void agregarLog(LogAlgoritmo log) {
        logs.add(log);
        // Agregar componente de log
        JPanel logEntry = crearEntryLog(log);
        panelLogs.add(logEntry);
        panelLogs.revalidate();

        // Auto-scroll al final
        SwingUtilities.invokeLater(() -> {
            JScrollPane sp = (JScrollPane) panelLogs.getParent().getParent();
            sp.getVerticalScrollBar().setValue(sp.getVerticalScrollBar().getMaximum());
        });
    }

    public void resetSimulacion() {
        gridActual.clear();
        logs.clear();
        solucionCompleta = false;
        panelLogs.removeAll();
        panelLogs.revalidate();
        panelGrid.repaint();
    }

    /** Actualiza el texto informativo sobre cuántas materias se matricularán */
    public void setInfoText(String texto) {
        lblInfo.setText(texto);
    }

    /** Controla el estado de los botones según el estado de la simulación */
    public void setEstadoSimulacion(String estado) {
        // Verificación de null para estado antes del switch
        if (estado != null) {
            String mensaje = switch (estado) {
                case "idle" -> "Simulación en espera";
                case "running" -> "Simulación en progreso";
                case "paused" -> "Simulación en pausa";
                case "done" -> "Simulación completada";
                case "cancelled" -> "Simulación cancelada";
                default -> "Estado desconocido";
            };
            lblInfo.setText(mensaje);
        } else {
            lblInfo.setText("Estado no definido");
        }

        switch (estado) {
            case "idle":
                btnIniciar.setEnabled(true);
                btnPausar.setEnabled(false);
                btnPausar.setText("PAUSAR");
                btnCancelar.setEnabled(false);
                break;
            case "running":
                btnIniciar.setEnabled(false);
                btnPausar.setEnabled(true);
                btnPausar.setText("PAUSAR");
                btnCancelar.setEnabled(true);
                break;
            case "paused":
                btnIniciar.setEnabled(false);
                btnPausar.setEnabled(true);
                btnPausar.setText("REANUDAR");
                btnCancelar.setEnabled(true);
                break;
            case "done":
            case "cancelled":
                btnIniciar.setEnabled(true);
                btnPausar.setEnabled(false);
                btnPausar.setText("PAUSAR");
                btnCancelar.setEnabled(false);
                break;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PAINT DEL HORARIO SEMANAL GRID
    // ─────────────────────────────────────────────────────────────
    private static final String[] DIAS  = {"", "LUN", "MAR", "MIÉ", "JUE", "VIE"};
    private static final String[] HORAS = {"07:00", "09:00", "11:00", "13:00", "15:00"};

    private void paintGrid(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int panelW = panelGrid.getWidth();
        int panelH = panelGrid.getHeight();

        // Márgenes para el título del panel (TitledBorder)
        int marginTop  = 28;
        int marginLeft = 12;
        int marginBot  = 8;
        int marginRight = 8;

        int gridW = panelW - marginLeft - marginRight;
        int gridH = panelH - marginTop - marginBot;

        int cols = 6;  // hora + 5 días
        int rows = 6;  // header + 5 horas

        int cellW = gridW / cols;
        int cellH = gridH / rows;

        // Header row (días)
        for (int c = 0; c < cols; c++) {
            int x = marginLeft + c * cellW;
            int y = marginTop;

            // Fondo header claro
            g2.setColor(new Color(0xE8, 0xEA, 0xED)); // gris muy claro
            g2.fillRect(x, y, cellW, cellH);

            // Texto día en negro
            g2.setFont(Theme.FONT_TINY);
            g2.setColor(Color.BLACK);
            String texto = DIAS[c];
            int tw = g2.getFontMetrics().stringWidth(texto);
            g2.drawString(texto, x + (cellW - tw) / 2, y + cellH / 2 + 3);

            // Borde gris
            g2.setColor(new Color(0xCC, 0xCC, 0xCC));
            g2.drawRect(x, y, cellW, cellH);
        }

        // Filas de datos
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < cols; c++) {
                int x = marginLeft + c * cellW;
                int y = marginTop + (r + 1) * cellH;

                // Fondo celda blanco/muy claro
                g2.setColor(Color.WHITE);
                g2.fillRect(x, y, cellW, cellH);

                if (c == 0) {
                    // Columna de horas - texto negro
                    g2.setFont(Theme.FONT_TINY);
                    g2.setColor(Color.BLACK);
                    String hora = HORAS[r];
                    int tw = g2.getFontMetrics().stringWidth(hora);
                    g2.drawString(hora, x + (cellW - tw) / 2, y + cellH / 2 + 3);
                } else {
                    // Celda de datos: buscar si hay asignación
                    String key = (c - 1) + "-" + r;
                    Asignacion asig = gridActual.get(key);

                    if (asig != null) {
                        boolean esArrastre = asig.isEsArrastre();
                        Color acento = esArrastre ? new Color(0xFF, 0x4D, 0x4D) : new Color(0x00, 0x8B, 0xD1);
                        Color fondoCell = solucionCompleta
                            ? (esArrastre ? new Color(0xFF, 0xE0, 0xE0) : new Color(0xE3, 0xF2, 0xFD))
                            : (esArrastre
                                ? new Color(0xFF, 0xE0, 0xE0, 0xC0)
                                : new Color(0xE3, 0xF2, 0xFD, 0xC0));

                        // Fondo de la celda ocupada
                        g2.setColor(fondoCell);
                        g2.fill(new RoundRectangle2D.Float(x + 2, y + 2, cellW - 4, cellH - 4, 4, 4));

                        // Borde de la celda ocupada
                        g2.setColor(acento);
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.draw(new RoundRectangle2D.Float(x + 2, y + 2, cellW - 4, cellH - 4, 4, 4));

                        // Nombre de materia (primera palabra) - texto negro
                        String nombre = asig.getMateria().getNombre();
                        String[] palabras = nombre.split(" ");
                        g2.setFont(Theme.FONT_TINY);
                        g2.setColor(Color.BLACK);
                        int tw = g2.getFontMetrics().stringWidth(palabras[0]);
                        g2.drawString(palabras[0], x + (cellW - tw) / 2, y + cellH / 2);

                        // Badge arrastre
                        if (esArrastre) {
                            g2.setFont(new Font("Monospaced", Font.BOLD, 7));
                            g2.setColor(new Color(0xFF, 0x4D, 0x4D)); // rojo profesional
                            g2.drawString("AR", x + (cellW - 12) / 2, y + cellH / 2 + 10);
                        }
                    }
                }

                // Borde celda gris suave
                g2.setColor(new Color(0xDD, 0xDD, 0xDD));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRect(x, y, cellW, cellH);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ENTRY DE LOG
    // ─────────────────────────────────────────────────────────────
    private JPanel crearEntryLog(LogAlgoritmo log) {
        Color color = log.getTipo().getColor();
        String icono = log.getTipo().getIcono();

        JPanel entry = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                // Fondo tenue según tipo
                Color bg;
                // Corrección del switch para log.getTipo()
                switch (log.getTipo()) {
                    case TipoLog.INFO -> bg = new Color(0, 255, 0, 50); // Verde transparente
                    case TipoLog.ERROR -> bg = new Color(255, 0, 0, 50); // Rojo transparente
                    default -> bg = new Color(0, 0, 0, 0); // Transparente
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                // Borde izquierdo
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(0, 0, 0, getHeight());
                g2.dispose();
            }
        };
        entry.setOpaque(false);
        entry.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 2));
        entry.setBorder(BorderFactory.createEmptyBorder(1, 8, 1, 4));
        entry.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        entry.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(Theme.FONT_SMALL);
        lblIcono.setForeground(color);
        entry.add(lblIcono);

        JLabel lblMensaje = new JLabel(log.getMensaje());
        lblMensaje.setFont(Theme.FONT_TINY);
        lblMensaje.setForeground(color);
        entry.add(lblMensaje);

        return entry;
    }
}
