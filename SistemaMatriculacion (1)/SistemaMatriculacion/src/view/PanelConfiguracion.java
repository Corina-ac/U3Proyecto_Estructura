package view;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;

/**
 * Tab 5: Panel de Configuración.
 *
 * - Card de parámetros del sistema (read-only)
 * - Botón "Regenerar datos de NRCs"
 * - Grid resumen de NRCs actuales (por materia)
 */
public class PanelConfiguracion extends JPanel {

    private Runnable onRegenerarNRCs;

    // Ajuste de campos
    private final JPanel panelNRCsResumen;
    private final java.util.List<Materia> materias;
    private Map<String, java.util.List<NRC>> nrcs;

    public PanelConfiguracion(java.util.List<Materia> materias, Map<String, java.util.List<NRC>> nrcs) {
        this.materias = materias;
        this.nrcs = nrcs;

        setBackground(Theme.BG_PRINCIPAL);
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // ── Card de parámetros ──
        JPanel cardParams = crearCardParametros();
        add(cardParams, BorderLayout.NORTH);

        // ── Centro: botón + resumen NRCs ──
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        // Botón regenerar
        CyberButton btnRegenerar = new CyberButton("↺  Regenerar datos de NRCs", CyberButton.Variante.PRIMARIO);
        btnRegenerar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegenerar.addActionListener(e -> { if (onRegenerarNRCs != null) onRegenerarNRCs.run(); });
        centro.add(btnRegenerar);
        centro.add(Box.createVerticalStrut(16));

        // Etiqueta sección
        JLabel lblSeccion = new JLabel("◆  RESUMEN DE NRCs ACTUALES");
        lblSeccion.setFont(Theme.FONT_SECCION);
        lblSeccion.setForeground(new Color(0x00, 0xE5, 0xFF, 0x88));
        lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        centro.add(lblSeccion);
        centro.add(Box.createVerticalStrut(8));

        // Grid de NRCs
        panelNRCsResumen = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelNRCsResumen.setOpaque(false);
        centro.add(panelNRCsResumen);

        // Scroll
        JScrollPane scroll = new JScrollPane(centro);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(Theme.BG_PRINCIPAL);
        scroll.setBackground(Theme.BG_PRINCIPAL);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(scroll, BorderLayout.CENTER);

        // Mover llamada a método sobrescribible fuera del constructor
        SwingUtilities.invokeLater(this::inicializarComponentes);
    }

    private void inicializarComponentes() {
        refrescarNRCs();
    }

    public void setOnRegenerarNRCs(Runnable callback) {
        this.onRegenerarNRCs = callback;
    }

    /** Actualiza los datos mostrados tras regenerar NRCs */
    public void setNrcs(Map<String, java.util.List<NRC>> nrcs) {
        this.nrcs = nrcs;
        refrescarNRCs();
    }

    public void refrescarNRCs() {
        panelNRCsResumen.removeAll();

        for (Materia m : materias) {
            java.util.List<NRC> opciones = nrcs.getOrDefault(m.getId(), java.util.Collections.emptyList());

            JPanel card = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.BG_CARD_DARK);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 6, 6));
                    g2.setColor(Theme.BORDE_NORMAL);
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 6, 6));
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setPreferredSize(new Dimension(210, 80));
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            JLabel lblNombre = new JLabel(m.getNombre());
            lblNombre.setFont(Theme.FONT_SMALL);
            lblNombre.setForeground(Theme.CIAN_NEON);
            card.add(lblNombre);

            JLabel lblCantidad = new JLabel(opciones.size() + " NRCs disponibles");
            lblCantidad.setFont(Theme.FONT_TINY);
            lblCantidad.setForeground(Theme.TEXT_APAGADO);
            card.add(lblCantidad);

            card.add(Box.createVerticalStrut(3));

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < opciones.size(); i++) {
                sb.append(opciones.get(i).getCodigo());
                if (i < opciones.size() - 1) sb.append(", ");
            }
            JLabel lblCodigos = new JLabel(sb.toString());
            lblCodigos.setFont(Theme.FONT_TINY);
            lblCodigos.setForeground(Theme.TEXT_APAGADO);
            card.add(lblCodigos);

            panelNRCsResumen.add(card);
        }

        panelNRCsResumen.revalidate();
        panelNRCsResumen.repaint();
    }

    // ── Card de parámetros del sistema ──
    private JPanel crearCardParametros() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Theme.BORDE_HIGHLIGHT);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titulo = new JLabel("◆  PARÁMETROS DEL SISTEMA");
        titulo.setFont(Theme.FONT_SUBTITULO);
        titulo.setForeground(Theme.CIAN_NEON);
        card.add(titulo, BorderLayout.NORTH);

        JPanel params = new JPanel(new GridLayout(2, 2, 20, 4));
        params.setOpaque(false);

        String[][] datos = {
            {"Algoritmo:",       "Backtracking con Heurísticas de Prioridad"},
            {"Estrategia Poda:", "Restricción Absoluta (Arrastres Inamovibles)"},
            {"Límite Créditos:", String.valueOf(Theme.LIMITE_CREDITOS)},
            {"Materias en Malla:", String.valueOf(materias.size())}
        };

        for (String[] dato : datos) {
            JLabel key = new JLabel(dato[0]);
            key.setFont(Theme.FONT_TINY);
            key.setForeground(Theme.TEXT_APAGADO);

            JLabel val = new JLabel(dato[1]);
            val.setFont(Theme.FONT_SMALL);
            val.setForeground(Theme.TEXT_SECUNDARIO);

            params.add(key);
            params.add(val);
        }
        card.add(params, BorderLayout.CENTER);

        return card;
    }
}
