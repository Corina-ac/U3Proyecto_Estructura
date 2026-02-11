package view;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

/**
 * JTabbedPane con estética Cyberpunk.
 * - Fondo transparente/oscuro
 * - Tab activo: texto cian con glow, borde inferior cian
 * - Tabs inactivos: texto gris
 * - Sin los bordes/redondes estándar de Swing
 */
public class CyberTabbedPane extends JTabbedPane {

    public CyberTabbedPane() {
        super(JTabbedPane.TOP);
        setUI(new CyberTabbedPaneUI());
        setBackground(Theme.BG_PRINCIPAL);
        setForeground(Theme.TEXT_SECUNDARIO);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
    }

    // ── UI personalizada ──
    private static class CyberTabbedPaneUI extends BasicTabbedPaneUI {

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabPane.setBackground(Theme.BG_PRINCIPAL);
        }

        protected void paintTab(Graphics g, int tabPlacement, Rectangle tabRect,
                                int tabIndex, boolean isSelected, boolean isMouseOver) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Fondo del tab
            if (isSelected) {
                g2.setColor(new Color(0x00, 0xE5, 0xFF, 0x18));
            } else {
                g2.setColor(isMouseOver
                    ? new Color(0x1A, 0x1A, 0x2E)
                    : new Color(0, 0, 0, 0));
            }
            g2.fillRoundRect(tabRect.x, tabRect.y, tabRect.width, tabRect.height, 8, 8);

            // Borde inferior si está seleccionado
            if (isSelected) {
                g2.setColor(Theme.CIAN_NEON);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(tabRect.x + 4, tabRect.y + tabRect.height - 1,
                            tabRect.x + tabRect.width - 4, tabRect.y + tabRect.height - 1);
            }

            // Texto
            Font font = Theme.FONT_SECCION;
            g2.setFont(font);
            g2.setColor(isSelected ? Theme.CIAN_NEON : Theme.TEXT_SECUNDARIO);

            String titulo = tabPane.getTitleAt(tabIndex);
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(titulo);
            int textX = tabRect.x + (tabRect.width - textW) / 2;
            int textY = tabRect.y + (tabRect.height + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(titulo, textX, textY);
        }

        protected int getTabLabelY(int tabPlacement, Rectangle tabRect, boolean isSelected) {
            return tabRect.y + (tabRect.height + getFontMetrics().getAscent()) / 2 - 2;
        }

        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            // Sin borde del contenido
        }

        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                           int selectedIndex, Rectangle selRect, boolean focused) {
            // Sin indicador de foco
        }

        protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
            return 140; // Ancho fijo uniforme por tab
        }

        @Override
        protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
            return 38;
        }
    }
}
