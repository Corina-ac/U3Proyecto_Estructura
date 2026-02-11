package model;

/**
 * Enumeración que representa los posibles estados de un nodo en el árbol
 * de ejecución del algoritmo de Backtracking.
 */
public enum EstadoNodo {
    /**
     * El nodo representa una ruta exitosa de matriculación válida
     */
    EXITOSO,

    /**
     * El nodo fue explorado pero no llevó a una solución completa
     */
    BACKTRACK,

    /**
     * El nodo fue podado debido a conflictos (choque de horario, cupo lleno)
     */
    PODADO,

    /**
     * Estado inicial o indefinido
     */
    PENDIENTE
}
