package view;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.function.BiConsumer;

/**
 * Tab 1: Malla Curricular Dinámica.
 * - Muestra todas las materias agrupadas por semestre.
 * - Click en una materia cicla su estado.
 * - Las reprobadas se etiquetan como "Arrastre" con badge rojo.
 * - El resumen académico se actualiza en tiempo real.
 */
public class PanelMallaCurricular extends JPanel {

    private final java.util.List<Materia> materias;
    private BiConsumer<String, EstadoMateria> onEstadoChange; // callback al controller

    // Sub-paneles que se recronstruyen al cambiar estado
    private JPanel panelResumen;
    private JPanel panelMateriasList;

    public PanelMallaCurricular(java.util.List<Materia> materias) {
        this.materias = materias;
        setBackground(Theme.BG_PRINCIPAL);
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        panelResumen = new JPanel();
        panelMateriasList = new JPanel();

        add(panelResumen, BorderLayout.NORTH);
        add(panelMateriasList, BorderLayout.CENTER);

        refrescar();
    }

    public void setOnEstadoChange(BiConsumer<String, EstadoMateria> callback) {
        this.onEstadoChange = callback;
    }

    /** Reconstruye la vista completa (llamado cuando cambia un estado) */
    public void refrescar() {
        reconstruirResumen();
        reconstruirMaterias();
        revalidate();
        repaint();
    }

    // ─────────────────────────────────────────────────────────────
    // RESUMEN ACADÉMICO (3 cards superiores)
    // ─────────────────────────────────────────────────────────────
    private void reconstruirResumen() {
        panelResumen.removeAll();
        panelResumen.setBackground(Theme.BG_PRINCIPAL);
        panelResumen.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

        ResumenAcademico res = ResumenAcademico.calcular(materias);

        // Card 1: Créditos aprobados
        panelResumen.add(crearCardResumen("CRÉDITOS APROBADOS",
                res.getCreditosAprobados() + " / " + res.getCreditosTotales(),
                Theme.CIAN_NEON, true));

        // Card 2: Materias pendientes
        panelResumen.add(crearCardResumen("PENDIENTES",
                String.valueOf(res.getMateriaspendientes()),
                Theme.AMBAR, false));

        // Card 3: Arrastres activos
        panelResumen.add(crearCardResumen("ARRASTRES",
                String.valueOf(res.getMateriasArrastre()),
                Theme.ROJO_ELECTRICO, false));
    }

    private JPanel crearCardResumen(String titulo, String valor, Color color, boolean highlight) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(highlight ? Theme.BG_EXITO : Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                // Borde
                g2.setColor(highlight ? new Color(0x00, 0xE5, 0xFF, 0x66) : Theme.BORDE_NORMAL);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(160, 80));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 8, 14));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Theme.FONT_TINY);
        lblTitulo.setForeground(Theme.TEXT_SECUNDARIO);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(4));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(Theme.FONT_TITULO);
        lblValor.setForeground(color);
        lblValor.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblValor);

        return card;
    }

    // ─────────────────────────────────────────────────────────────
    // MATERIAS AGRUPADAS POR SEMESTRE
    // ─────────────────────────────────────────────────────────────
    private void reconstruirMaterias() {
        panelMateriasList.removeAll();
        panelMateriasList.setBackground(Theme.BG_PRINCIPAL);
        panelMateriasList.setLayout(new BoxLayout(panelMateriasList, BoxLayout.Y_AXIS));

        // Agrupar por semestre
        Map<Integer, java.util.List<Materia>> porSemestre = new TreeMap<>();
        for (Materia m : materias) {
            porSemestre.computeIfAbsent(m.getSemestre(), k -> new ArrayList<>()).add(m);
        }

        for (Map.Entry<Integer, java.util.List<Materia>> entry : porSemestre.entrySet()) {
            // Etiqueta de semestre
            JLabel lblSem = new JLabel("◆  SEMESTRE " + entry.getKey());
            lblSem.setFont(Theme.FONT_TINY);
            lblSem.setForeground(new Color(0x00, 0xE5, 0xFF, 0x88));
            lblSem.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
            lblSem.setAlignmentX(Component.LEFT_ALIGNMENT);
            panelMateriasList.add(lblSem);

            // Row de materias
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            rowPanel.setBackground(Theme.BG_PRINCIPAL);
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

            for (Materia m : entry.getValue()) {
                rowPanel.add(crearTarjetaMateria(m));
            }
            panelMateriasList.add(rowPanel);
        }

        // Nota de uso
        JLabel nota = new JLabel("Haz clic en una materia para ciclar su estado: Pendiente → Aprobada → Reprobada");
        nota.setFont(Theme.FONT_TINY);
        nota.setForeground(Theme.TEXT_APAGADO);
        nota.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        nota.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMateriasList.add(nota);
    }

    private JPanel crearTarjetaMateria(Materia m) {
        EstadoMateria estado = m.getEstado();
        boolean habilitada = m.isHabilitada();

        // Seleccionar colores según habilitación y estado
        Color bgColor, borderColor, textColor;

        if (!habilitada) {
            // Materia deshabilitada: colores claros y apagados para mejor visualización
            bgColor = new Color(0xE8, 0xE8, 0xEB);      // gris muy claro
            borderColor = new Color(0xBB, 0xBB, 0xC5);  // borde gris suave
            textColor = new Color(0x99, 0x99, 0xA5);    // texto gris claro
        } else {
            // Materia habilitada: colores según estado
            Color[] colores;
            switch (estado) {
                case APROBADA:  colores = Theme.ESTADO_APROBADA;  break;
                case REPROBADA: colores = Theme.ESTADO_REPROBADA; break;
                default:        colores = Theme.ESTADO_PENDIENTE; break;
            }
            bgColor = colores[0];
            borderColor = colores[1];
            textColor = colores[2];
        }

        final Color finalBgColor = bgColor;
        final Color finalBorderColor = borderColor;
        final Color finalTextColor = textColor;
        final boolean finalHabilitada = habilitada;

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(finalBgColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(finalBorderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 8, 8));
                // Shadow si es arrastre Y está habilitada
                if (finalHabilitada && m.isEsArrastre()) {
                    g2.setColor(new Color(0xFF, 0x3B, 0x52, 0x40));
                    g2.setStroke(new BasicStroke(3f));
                    g2.draw(new RoundRectangle2D.Float(1, 1, getWidth()-2, getHeight()-2, 8, 8));
                }
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(175, 72));
        card.setLayout(new BorderLayout(0, 2));
        card.setBorder(BorderFactory.createEmptyBorder(8, 10, 6, 10));
        // Cursor solo si está habilitada
        if (habilitada) {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            card.setCursor(Cursor.getDefaultCursor());
        }

        // Contenido superior: nombre + badge arrastre
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblNombre = new JLabel(m.getNombre());
        lblNombre.setFont(Theme.FONT_MATERIA);
        lblNombre.setForeground(finalTextColor);
        top.add(lblNombre, BorderLayout.CENTER);

        // Badge arrastre (solo si está habilitada)
        if (habilitada && m.isEsArrastre()) {
            JLabel badge = new JLabel("⚡ ARRASTRE");
            badge.setFont(Theme.FONT_BADGE);
            badge.setForeground(Color.WHITE);
            badge.setBackground(Theme.ROJO_ELECTRICO);
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createEmptyBorder(1, 5, 1, 5));
            top.add(badge, BorderLayout.EAST);
        }
        card.add(top, BorderLayout.NORTH);

        // ID + créditos
        JLabel lblInfo = new JLabel(m.getId() + "  ·  " + m.getCreditos() + " créditos");
        lblInfo.setFont(Theme.FONT_TINY);
        lblInfo.setForeground(finalTextColor);
        card.add(lblInfo, BorderLayout.CENTER);

        // Badge de estado
        JLabel lblEstado = new JLabel(estado.getEtiqueta());
        lblEstado.setFont(Theme.FONT_BADGE);
        lblEstado.setForeground(finalTextColor);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        card.add(lblEstado, BorderLayout.SOUTH);

        // Click handler: solo si está habilitada
        if (habilitada) {
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    EstadoMateria siguiente = m.getEstado().siguiente();
                    if (onEstadoChange != null) {
                        onEstadoChange.accept(m.getId(), siguiente);
                    }
                }
            });
        }

        return card;
    }
}
