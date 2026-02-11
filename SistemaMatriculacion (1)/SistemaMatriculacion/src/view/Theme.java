package view;

import java.awt.*;

/**
 * Constantes globales de diseño: paleta Light / Pastel profesional.
 *
 *   Fondos:   Blanco puro y cartas en gris muy claro
 *   Acentos:  Colores pastel suaves y profesionales para estados
 *             (verde pastel, coral pastel, azul pastel, violeta pastel)
 */
public final class Theme {

    // ── Fondos ──
    public static final Color BG_PRINCIPAL    = Color.WHITE;
    public static final Color BG_CARD         = new Color(0xFB, 0xFB, 0xFD); // very light
    public static final Color BG_CARD_DARK    = new Color(0xF0, 0xF2, 0xF5);
    public static final Color BG_OXFORD       = new Color(0xF4, 0xF6, 0xF9);
    public static final Color BG_ARRASTRE     = new Color(0xFF, 0xF5, 0xF3);
    public static final Color BG_EXITO        = new Color(0xF3, 0xFF, 0xF6);
    public static final Color BG_INPUT        = new Color(0xFF, 0xFF, 0xFF);

    // ── Texto ──
    public static final Color TEXT_PRINCIPAL  = Color.BLACK;
    public static final Color TEXT_SECUNDARIO = new Color(0x55, 0x55, 0x5A);
    public static final Color TEXT_APAGADO    = new Color(0x88, 0x88, 0x8E);

    // ── Acentos (pastel profesional) ──
    public static final Color PASTEL_VERDE    = new Color(0xC6, 0xFF, 0xD2); // éxito
    public static final Color PASTEL_CORAL    = new Color(0xFF, 0xEB, 0xE0); // podado
    public static final Color PASTEL_AZUL     = new Color(0xDC, 0xEE, 0xFF); // pendiente
    public static final Color PASTEL_VIOLETA  = new Color(0xEB, 0xDC, 0xFF); // backtrack
    public static final Color ACCENT_PRIMARY  = new Color(0x6E, 0x96, 0xFF); // destacado

    // Compatibilidad con nombres antiguos (mapear a tonos pastel/ejecutivos)
    public static final Color CIAN_NEON       = ACCENT_PRIMARY;
    public static final Color ROJO_ELECTRICO  = new Color(0xFF, 0x6B, 0x6B); // coral suave
    public static final Color AMBAR           = new Color(0xFF, 0xC8, 0x80); // ámbar suave
    public static final Color VIOLETA         = PASTEL_VIOLETA;

    // ── Bordes ──
    public static final Color BORDE_NORMAL    = new Color(0xDD, 0xDD, 0xE6);
    public static final Color BORDE_HIGHLIGHT = new Color(0x6E, 0x96, 0xFF, 0xCC);
    public static final Color BORDE_ARRASTRE  = new Color(0xFF, 0xB3, 0xA8, 0xCC);

    // ── Estados de materia (fondo, borde, texto) ──
    public static final Color[] ESTADO_PENDIENTE  = { BG_CARD,     BORDE_NORMAL,    TEXT_PRINCIPAL };
    public static final Color[] ESTADO_APROBADA   = { BG_EXITO,    BORDE_HIGHLIGHT, TEXT_PRINCIPAL };
    public static final Color[] ESTADO_REPROBADA  = { BG_ARRASTRE, BORDE_ARRASTRE,  TEXT_PRINCIPAL };

    // ── Fuentes ──
    public static final Font FONT_TITULO     = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITULO  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SECCION    = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font FONT_TINY       = new Font("Segoe UI", Font.PLAIN, 9);
    public static final Font FONT_BOTON      = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_MATERIA    = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BADGE      = new Font("Segoe UI", Font.BOLD, 9);

    // ── Límites ──
    public static final int LIMITE_CREDITOS  = 18;

    private Theme() {} // no instanciar
}
