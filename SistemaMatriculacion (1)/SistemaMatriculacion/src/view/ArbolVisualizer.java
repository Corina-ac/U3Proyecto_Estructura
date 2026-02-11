package view;

import model.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.*;

/**
 * Visualizador del árbol de ejecución del algoritmo de asignación.
 * Dibuja un árbol jerárquico mostrando las materias y su estado de asignación.
 */
public class ArbolVisualizer {
    private NodoArbol raiz;
    private double zoom = 1.0;
    // Ajuste: tamaño moderado para nodos, suficiente para texto sin exagerar
    private static final int ANCHO_NODO = 150;
    private static final int ALTO_NODO = 60;
    private static final int ESPACIO_VERTICAL = 120;
    private static final int ESPACIO_HORIZONTAL = 220;

    public ArbolVisualizer(NodoArbol raiz) {
        this.raiz = raiz;
    }

    public Dimension getDimension() {
        if (raiz == null) return new Dimension(700, 500);
        Dimension base = calcularDimension(raiz, 0, 0);
        return new Dimension(Math.max(700, (int)(base.width * zoom)), Math.max(500, (int)(base.height * zoom)));
    }

    public void setZoom(double z) {
        if (z <= 0) return;
        this.zoom = z;
    }

    private Dimension calcularDimension(NodoArbol nodo, int profundidad, int posX) {
        if (nodo == null) return new Dimension(0, 0);

        int ancho = ANCHO_NODO;
        int alto = ALTO_NODO + ESPACIO_VERTICAL;

        if (nodo.getCantHijos() > 0) {
            int anchoHijos = 0;
            for (NodoArbol hijo : nodo.getHijos()) {
                Dimension dimHijo = calcularDimension(hijo, profundidad + 1, posX + anchoHijos);
                anchoHijos += dimHijo.width;
                alto = Math.max(alto, ALTO_NODO + ESPACIO_VERTICAL + dimHijo.height);
            }
            ancho = Math.max(ancho, anchoHijos);
        }

        return new Dimension(ancho + ESPACIO_HORIZONTAL, alto);
    }

    public void dibujar(Graphics2D g2) {
        if (raiz == null) return;

        // Obtener bounds de dibujo en dispositivo
        Rectangle clip = g2.getClipBounds();
        double deviceCenterX = (clip != null) ? clip.getWidth() / 2.0 : 350.0;

        // Guardar transform y aplicar escala para zoom
        AffineTransform at = g2.getTransform();
        g2.scale(zoom, zoom);

        // Centro lógico en coordenadas del sistema escalado
        int centroX = (int) (deviceCenterX / zoom);
        int y = 20;

        // Espacio horizontal inicial mayor para evitar solapamientos
        int espacioInicial = Math.max(400, (int) (deviceCenterX * 1.2 / zoom));

        dibujarNodo(g2, raiz, centroX, y, espacioInicial);

        // Restaurar transform
        g2.setTransform(at);
    }

    private void dibujarNodo(Graphics2D g2, NodoArbol nodo, int x, int y, int espacioHorizontal) {
        if (nodo == null) return;

        // Obtener color según estado
        Color colorNodo;
        String estadoTexto;
        
        // Colores pastel suaves para mejor legibilidad sobre fondo blanco
        switch (nodo.getEstado()) {
            case EXITOSO:
                colorNodo = new Color(206, 255, 210); // pastel verde
                estadoTexto = "EXITOSO";
                break;
            case PODADO:
                colorNodo = new Color(255, 235, 205); // pastel naranja
                estadoTexto = "PODADO";
                break;
            case BACKTRACK:
                colorNodo = new Color(235, 220, 255); // pastel violeta
                estadoTexto = "BACKTRACK";
                break;
            default:
                colorNodo = new Color(220, 235, 255); // pastel azul
                estadoTexto = "PENDIENTE";
        }

        // Dibujar nodo redondeado con fondo pastel y borde negro (tamaño moderado)
        g2.setColor(colorNodo);
        g2.fillRoundRect(x - ANCHO_NODO/2, y, ANCHO_NODO, ALTO_NODO, 10, 10);

        // Borde negro para contraste (más fino)
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(x - ANCHO_NODO/2, y, ANCHO_NODO, ALTO_NODO, 10, 10);

        // Información del nodo en negro sobre fondo pastel
        g2.setColor(Color.BLACK);

        FontMetrics fm = g2.getFontMetrics();

        // Nombre de la materia (truncado si es muy largo)
        String etiqueta = nodo.getEtiqueta();
        if (etiqueta == null) etiqueta = "Raíz";
        if (etiqueta.length() > 14) {
            etiqueta = etiqueta.substring(0, 14) + "...";
        }

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        fm = g2.getFontMetrics();
        g2.drawString(etiqueta, x - fm.stringWidth(etiqueta)/2, y + 40);

        // Estado (discreto)
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        fm = g2.getFontMetrics();
        g2.drawString(estadoTexto, x - fm.stringWidth(estadoTexto)/2, y + 54);

        // Dibujar líneas hacia hijos
        if (nodo.getCantHijos() > 0) {
            int cantHijos = nodo.getCantHijos();
            int espacioEntreHijos = espacioHorizontal / (cantHijos + 1);
            
            int index = 0;
            for (NodoArbol hijo : nodo.getHijos()) {
                int xHijo = x - espacioHorizontal/2 + espacioEntreHijos * (index + 1);
                int yHijo = y + ESPACIO_VERTICAL;

                // Línea conectora con gradiente
                g2.setColor(new Color(100, 100, 150, 100));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(x, y + ALTO_NODO, xHijo, yHijo);

                // Recursar
                dibujarNodo(g2, hijo, xHijo, yHijo, espacioHorizontal / 2);
                
                index++;
            }
        }
    }
}
