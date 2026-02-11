package model;

import java.util.ArrayList;
import java.util.List;

/**
 * NodoArbol — Representa un nodo en el árbol de ejecución del Backtracking.
 *
 * Cada nodo representa:
 *   - El intento de inscribir una Materia en un NRC específico
 *   - El estado del proceso de búsqueda en ese punto
 *   - Los nodos hijos corresponden a intentos posteriores con otras materias
 */
public class NodoArbol {

    private String etiqueta;              // Nombre de la materia
    private EstadoNodo estado;            // Estado del nodo (EXITOSO, BACKTRACK, PODADO, etc)
    private boolean esArrastre;           // Si es materia de arrastre
    private NodoArbol padre;              // Referencia al nodo padre
    private List<NodoArbol> hijos;        // Nodos hijos

    public NodoArbol(String etiqueta) {
        this.etiqueta = etiqueta;
        this.estado = EstadoNodo.PENDIENTE;
        this.esArrastre = false;
        this.padre = null;
        this.hijos = new ArrayList<>();
    }

    /**
     * Crea un nuevo nodo hijo y lo añade a este nodo
     */
    public NodoArbol agregarHijo(String etiqueta) {
        NodoArbol hijo = new NodoArbol(etiqueta);
        hijo.padre = this;
        this.hijos.add(hijo);
        return hijo;
    }

    /**
     * Obtiene un hijo específico por índice
     */
    public NodoArbol getHijo(int indice) {
        if (indice >= 0 && indice < hijos.size()) {
            return hijos.get(indice);
        }
        return null;
    }

    /**
     * Retorna la cantidad de hijos de este nodo
     */
    public int getCantHijos() {
        return hijos.size();
    }

    // ---- Getters y Setters ----
    public String getEtiqueta() {
        return etiqueta;
    }

    public void setEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public EstadoNodo getEstado() {
        return estado;
    }

    public void setEstado(EstadoNodo estado) {
        this.estado = estado;
    }

    public boolean getEsArrastre() {
        return esArrastre;
    }

    public void setEsArrastre(boolean esArrastre) {
        this.esArrastre = esArrastre;
    }

    public NodoArbol getPadre() {
        return padre;
    }

    public List<NodoArbol> getHijos() {
        return hijos;
    }
}
