package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Botón personalizado con estética Cyberpunk.
 * Variantes:
 *   PRIMARIO   — borde cian, texto cian, glow cian
 *   PELIGRO    — borde rojo, texto rojo, glow rojo
 *   SECUNDARIO — borde gris, texto gris
 *   AMBAR      — borde ámbar, texto ámbar
 */
public class CyberButton extends JButton {

    public enum Variante { PRIMARIO, PELIGRO, SECUNDARIO, AMBAR }

    private final Variante variante;
    private boolean hovered = false;

    public CyberButton(String texto, Variante variante) {
        super(texto);
        this.variante = variante;
        configurar();
    }

    private void configurar() {
        setOpaque(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setBackground(new Color(0, 0, 0, 0));
        setFont(Theme.FONT_BOTON);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 20, 8, 20));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    private Color getColorAccento() {
        switch (variante) {
            case PRIMARIO:   return new Color(0x00, 0x8B, 0xD1); // azul oscuro profesional
            case PELIGRO:    return new Color(0xFF, 0x4D, 0x4D); // rojo profesional
            case AMBAR:      return new Color(0xFF, 0xB3, 0x00); // naranja/ámbar
            case SECUNDARIO: return new Color(0x99, 0x99, 0x99); // gris
            default:         return new Color(0x00, 0x8B, 0xD1);
        }
    }
    
    private Color getColorFondo() {
        switch (variante) {
            case PRIMARIO:   return new Color(0xE3, 0xF2, 0xFD); // azul muy claro
            case PELIGRO:    return new Color(0xFF, 0xE0, 0xE0); // rojo muy claro  
            case AMBAR:      return new Color(0xFF, 0xF3, 0xE0); // ámbar muy claro
            case SECUNDARIO: return new Color(0xF5, 0xF5, 0xF5); // gris muy claro
            default:         return new Color(0xE3, 0xF2, 0xFD);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Color acento = getColorAccento();
        Color fondo = getColorFondo();

        // Fondo claro
        if (isEnabled()) {
            if (hovered) {
                g2.setColor(fondo);
            } else {
                g2.setColor(Color.WHITE);
            }
        } else {
            g2.setColor(new Color(0xF0, 0xF0, 0xF0));
        }
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 8, 8));

        // Borde con color de acento
        if (isEnabled()) {
            g2.setColor(acento);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 8, 8));
        } else {
            g2.setColor(new Color(0xCC, 0xCC, 0xCC));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 8, 8));
        }

        // Texto en negro o color de acento
        g2.setFont(getFont());
        Color textColor = isEnabled() ? acento : new Color(0x99, 0x99, 0x99);
        g2.setColor(textColor);

        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(getText());
        int textH = fm.getHeight();
        g2.drawString(getText(), (w - textW) / 2, (h - textH) / 2 + fm.getAscent());

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int textW = fm.stringWidth(getText());
        return new Dimension(textW + 44, 36);
    }
}
