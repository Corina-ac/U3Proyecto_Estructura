package view;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;

/**
 * Tab 2: Consulta de NRCs.
 * - JTextField de filtro live
 * - Para cada materia: nombre, cantidad de opciones, y una fila de NRC-cards
 *   con docente, aula y horario
 */
public class PanelConsultaNRCs extends JPanel {

    // Ajuste de campos
    private java.util.List<Materia> materias;
    private Map<String, java.util.List<NRC>> nrcs;

    private final JTextField txtFiltro;
    private final JPanel panelContenido;

    public PanelConsultaNRCs(java.util.List<Materia> materias, Map<String, java.util.List<NRC>> nrcs) {
        this.materias = materias;
        this.nrcs = nrcs;

        setBackground(Theme.BG_PRINCIPAL);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        txtFiltro = new JTextField();
        txtFiltro.setBackground(Theme.BG_INPUT);
        txtFiltro.setForeground(Theme.TEXT_PRINCIPAL);
        txtFiltro.setCaretColor(Theme.CIAN_NEON);
        txtFiltro.setFont(Theme.FONT_BODY);
        txtFiltro.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDE_NORMAL, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        txtFiltro.setToolTipText("Buscar materia o código...");

        txtFiltro.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
            @Override
            public void focusLost(java.awt.event.FocusEvent e)   { repaint(); }
        });

        txtFiltro.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { refrescar(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { refrescar(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { refrescar(); }
        });

        add(txtFiltro, BorderLayout.NORTH);

        panelContenido = new JPanel();
        panelContenido.setBackground(Theme.BG_PRINCIPAL);
        panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(panelContenido);
        scroll.setBackground(Theme.BG_PRINCIPAL);
        scroll.getViewport().setBackground(Theme.BG_PRINCIPAL);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scroll, BorderLayout.CENTER);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        refrescar();
    }

    /** Actualiza los datos de NRCs (ej. tras regenerar) */
    public void setNrcs(Map<String, java.util.List<NRC>> nrcs) {
        this.nrcs = nrcs;
        refrescar();
    }

    // Corrección de referencia ambigua en métodos
    public void setMaterias(java.util.List<Materia> materias) {
        this.materias = materias;
    }

    public void refrescar() {
        panelContenido.removeAll();
        String filtro = txtFiltro.getText().trim().toLowerCase();

        for (Materia m : materias) {
            // Filtro
            if (!filtro.isEmpty()
                && !m.getNombre().toLowerCase().contains(filtro)
                && !m.getId().toLowerCase().contains(filtro)) {
                continue;
            }

            java.util.List<NRC> opciones = nrcs.getOrDefault(m.getId(), java.util.Collections.emptyList());

            // Card contenedora con estilo claro
            JPanel card = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                    
                    // Borde claro/pastel según estado
                    if (m.isEsArrastre()) {
                        g2.setColor(new Color(0xFF, 0xB3, 0xA8)); // rojo pastel suave
                        g2.setStroke(new BasicStroke(2f));
                    } else {
                        g2.setColor(Theme.BORDE_NORMAL);
                        g2.setStroke(new BasicStroke(1f));
                    }
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setLayout(new BorderLayout(0, 6));
            card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

            // Header: nombre + cantidad + badge arrastre
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);

            JLabel lblNombre = new JLabel(m.getNombre());
            lblNombre.setFont(Theme.FONT_SUBTITULO);
            lblNombre.setForeground(Color.BLACK);
            header.add(lblNombre, BorderLayout.WEST);

            JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            headerRight.setOpaque(false);
            
            if (m.isEsArrastre()) {
                JLabel badgeArrastre = new JLabel("PRIORIDAD: ARRASTRE");
                badgeArrastre.setFont(Theme.FONT_BADGE);
                badgeArrastre.setForeground(Color.BLACK);
                badgeArrastre.setBackground(new Color(0xFF, 0xB3, 0xA8)); // coral pastel
                badgeArrastre.setOpaque(true);
                badgeArrastre.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
                headerRight.add(badgeArrastre);
            }

            JLabel lblCantidad = new JLabel(m.getId() + "  ·  " + opciones.size() + " opciones");
            lblCantidad.setFont(Theme.FONT_TINY);
            lblCantidad.setForeground(Theme.TEXT_APAGADO);
            headerRight.add(lblCantidad);
            
            header.add(headerRight, BorderLayout.EAST);
            card.add(header, BorderLayout.NORTH);

            // NRC cards con scroll si hay muchas
            JPanel nrcRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            nrcRow.setOpaque(false);

            for (NRC nrc : opciones) {
                nrcRow.add(crearNrcCard(nrc));
            }
            card.add(nrcRow, BorderLayout.CENTER);

            panelContenido.add(card);
            panelContenido.add(Box.createVerticalStrut(8));
        }

        panelContenido.revalidate();
        panelContenido.repaint();
    }

    private JPanel crearNrcCard(NRC nrc) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xF0, 0xF2, 0xF5)); // gris claro pastel
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 6, 6));
                g2.setColor(new Color(0xD0, 0xD5, 0xDD)); // borde gris suave
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 6, 6));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(155, 100));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        // Código NRC
        JLabel lblCodigo = new JLabel(nrc.getCodigo());
        lblCodigo.setFont(Theme.FONT_SMALL);
        lblCodigo.setForeground(Color.BLACK);
        card.add(lblCodigo);
        card.add(Box.createVerticalStrut(3));

        // Docente
        JLabel lblDocente = new JLabel("Docente: " + nrc.getDocente());
        lblDocente.setFont(Theme.FONT_TINY);
        lblDocente.setForeground(new Color(0x55, 0x55, 0x5A)); // gris oscuro suave
        card.add(lblDocente);

        // Aula
        JLabel lblAula = new JLabel("Aula: " + nrc.getAula());
        lblAula.setFont(Theme.FONT_TINY);
        lblAula.setForeground(new Color(0x55, 0x55, 0x5A)); // gris oscuro suave
        card.add(lblAula);

        // Horario
        JLabel lblHorario = new JLabel("Horario: " + nrc.getDia() + " " + nrc.getHora());
        lblHorario.setFont(Theme.FONT_TINY);
        lblHorario.setForeground(new Color(0xFF, 0xC8, 0x80)); // amarillo suave
        card.add(lblHorario);

        return card;
    }
}
