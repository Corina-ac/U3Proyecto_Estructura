package view;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tab 4: Panel de Resultados.
 *
 * - 3 cards summary: créditos inscritos / materias / arrastres
 * - Sección "Arrastres (Prioridad Absoluta)" con cards rojas
 * - Sección "Materias Nuevas" con cards cian
 * - Validación: si excede el límite de créditos, se muestra alerta
 */
public class PanelResultados extends JPanel {

    private List<Asignacion> resultados = java.util.Collections.emptyList();

    public PanelResultados() {
        setBackground(Theme.BG_PRINCIPAL);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        mostrarEstadoVacio();
    }

    /** Actualiza los resultados y reconstruye la vista */
    public void setResultados(java.util.List<Asignacion> resultados) {
        this.resultados = resultados != null ? resultados : java.util.Collections.emptyList();
        removeAll();
        if (this.resultados.isEmpty()) {
            mostrarEstadoVacio();
        } else {
            construirResultados();
        }
        revalidate();
        repaint();
    }

    private void mostrarEstadoVacio() {
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        JLabel icono = new JLabel("📋");
        icono.setFont(new Font("Dialog", Font.PLAIN, 48));
        icono.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(Box.createVerticalGlue());
        centro.add(icono);
        centro.add(Box.createVerticalStrut(12));

        JLabel texto = new JLabel("Ejecuta la simulación para ver los resultados aquí.");
        texto.setFont(Theme.FONT_BODY);
        texto.setForeground(Theme.TEXT_APAGADO);
        texto.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(texto);
        centro.add(Box.createVerticalGlue());

        add(centro, BorderLayout.CENTER);
    }

    private void construirResultados() {
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        List<Asignacion> arrastres = resultados.stream().filter(Asignacion::isEsArrastre).collect(Collectors.toList());
        List<Asignacion> nuevas    = resultados.stream().filter(a -> !a.isEsArrastre()).collect(Collectors.toList());
        int totalCreditos = resultados.stream().mapToInt(a -> a.getMateria().getCreditos()).sum();
        boolean excedeLimite = totalCreditos > Theme.LIMITE_CREDITOS;

        // ── Summary Cards ──
        JPanel summaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        summaryRow.setOpaque(false);
        summaryRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        summaryRow.add(crearSummaryCard("CRÉDITOS INSCRITOS",
            totalCreditos + " / " + Theme.LIMITE_CREDITOS,
            excedeLimite ? Theme.ROJO_ELECTRICO : Theme.CIAN_NEON, true,
            excedeLimite ? "⚠ EXCEDE LÍMITE" : null));

        summaryRow.add(crearSummaryCard("MATERIAS",
            String.valueOf(resultados.size()), Theme.CIAN_NEON, false, null));

        summaryRow.add(crearSummaryCard("ARRASTRES",
            String.valueOf(arrastres.size()), Theme.ROJO_ELECTRICO, false, null));

        contenido.add(summaryRow);
        contenido.add(Box.createVerticalStrut(16));

        // ── Sección Arrastres ──
        if (!arrastres.isEmpty()) {
            JLabel lblSeccion = new JLabel("⚡  MATERIAS DE ARRASTRE (PRIORIDAD ABSOLUTA)");
            lblSeccion.setFont(Theme.FONT_SECCION);
            lblSeccion.setForeground(Theme.ROJO_ELECTRICO);
            lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
            contenido.add(lblSeccion);
            contenido.add(Box.createVerticalStrut(8));

            JPanel rowArrastres = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            rowArrastres.setOpaque(false);
            rowArrastres.setAlignmentX(Component.LEFT_ALIGNMENT);
            rowArrastres.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

            for (Asignacion a : arrastres) {
                rowArrastres.add(crearCardAsignacion(a));
            }
            contenido.add(rowArrastres);
            contenido.add(Box.createVerticalStrut(16));
        }

        // ── Sección Nuevas ──
        if (!nuevas.isEmpty()) {
            JLabel lblSeccion = new JLabel("◆  MATERIAS NUEVAS");
            lblSeccion.setFont(Theme.FONT_SECCION);
            lblSeccion.setForeground(new Color(0x00, 0xE5, 0xFF, 0x88));
            lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
            contenido.add(lblSeccion);
            contenido.add(Box.createVerticalStrut(8));

            JPanel rowNuevas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            rowNuevas.setOpaque(false);
            rowNuevas.setAlignmentX(Component.LEFT_ALIGNMENT);
            rowNuevas.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

            for (Asignacion a : nuevas) {
                rowNuevas.add(crearCardAsignacion(a));
            }
            contenido.add(rowNuevas);
        }

        // Scroll
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(Theme.BG_PRINCIPAL);
        scroll.setBackground(Theme.BG_PRINCIPAL);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scroll, BorderLayout.CENTER);
    }

    // ── Summary Card ──
    private JPanel crearSummaryCard(String titulo, String valor, Color color, boolean highlight, String alerta) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(highlight ? Theme.BG_EXITO : Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(highlight
                    ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 80)
                    : Theme.BORDE_NORMAL);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(170, alerta != null ? 90 : 78));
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

        if (alerta != null) {
            card.add(Box.createVerticalStrut(3));
            JLabel lblAlerta = new JLabel(alerta);
            lblAlerta.setFont(Theme.FONT_BADGE);
            lblAlerta.setForeground(Theme.ROJO_ELECTRICO);
            lblAlerta.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(lblAlerta);
        }

        return card;
    }

    // ── Card de Asignación ──
    private JPanel crearCardAsignacion(Asignacion a) {
        boolean esArrastre = a.isEsArrastre();
        Color acento  = esArrastre ? Theme.ROJO_ELECTRICO : Theme.CIAN_NEON;
        Color fondoBg = esArrastre ? Theme.BG_ARRASTRE    : Theme.BG_CARD;
        Color borde   = esArrastre ? Theme.BORDE_ARRASTRE : Theme.BORDE_HIGHLIGHT;

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondoBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(200, 150));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Header: nombre + badge
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel lblNombre = new JLabel(a.getMateria().getNombre());
        lblNombre.setFont(Theme.FONT_SUBTITULO);
        lblNombre.setForeground(acento);
        header.add(lblNombre, BorderLayout.WEST);

        if (esArrastre) {
            JLabel badge = new JLabel("ARRASTRE");
            badge.setFont(Theme.FONT_BADGE);
            badge.setForeground(Color.WHITE);
            badge.setBackground(Theme.ROJO_ELECTRICO);
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createEmptyBorder(1, 5, 1, 5));
            header.add(badge, BorderLayout.EAST);
        }
        card.add(header);
        card.add(Box.createVerticalStrut(8));

        // Datos
        String[][] datos = {
            {"NRC:",     a.getNrc().getCodigo()},
            {"Docente:", a.getNrc().getDocente()},
            {"Horario:", a.getNrc().getDia() + " " + a.getNrc().getHora()},
            {"Aula:",    a.getNrc().getAula()},
            {"Créditos:", String.valueOf(a.getMateria().getCreditos())}
        };

        for (String[] dato : datos) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

            JLabel lblKey = new JLabel(dato[0]);
            lblKey.setFont(Theme.FONT_TINY);
            lblKey.setForeground(Theme.TEXT_APAGADO);
            row.add(lblKey);

            JLabel lblVal = new JLabel(dato[1]);
            lblVal.setFont(Theme.FONT_TINY);
            lblVal.setForeground(dato[0].equals("NRC:") ? acento : Theme.TEXT_SECUNDARIO);
            row.add(lblVal);

            card.add(row);
        }

        return card;
    }
}
