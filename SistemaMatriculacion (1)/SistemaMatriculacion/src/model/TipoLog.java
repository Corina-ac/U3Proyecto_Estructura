package model;

import java.awt.Color;

public enum TipoLog {
    INTENTO   ("→", new Color(106, 138, 170)),   // azul apagado
    EXITO     ("✓", new Color(0, 229, 255)),     // cian neón
    CONFLICTO ("⚠", new Color(240, 165, 0)),    // ámbar
    PODA      ("⚡", new Color(255, 59, 82)),    // rojo eléctrico
    BACKTRACK ("↩", new Color(192, 132, 252)),   // violeta
    ERROR     ("✗", new Color(255, 59, 82)),     // rojo eléctrico
    INFO      ("ℹ", new Color(0, 255, 0));       // verde

    private final String icono;
    private final Color color;

    TipoLog(String icono, Color color) {
        this.icono = icono;
        this.color = color;
    }

    public String getIcono()  { return icono; }
    public Color  getColor()  { return color; }
}
