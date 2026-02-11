package model;

import java.util.Arrays;
import java.util.List;

public class Materia {
    private final String id;
    private final String nombre;
    private final int creditos;
    private final int semestre;
    private final List<String> prerequisitos;
    private EstadoMateria estado;
    private boolean esArrastre;
    private boolean habilitada;  // ← nueva: se actualiza según prerequisitos

    public Materia(String id, String nombre, int creditos, int semestre, String... prerequisitos) {
        this.id = id;
        this.nombre = nombre;
        this.creditos = creditos;
        this.semestre = semestre;
        this.prerequisitos = Arrays.asList(prerequisitos);
        this.estado = EstadoMateria.PENDIENTE;
        this.esArrastre = false;
        // Sin prerequisitos (semestre 1) → habilitada por defecto
        this.habilitada = prerequisitos.length == 0;
    }

    // ── Getters ──
    public String getId()                  { return id; }
    public String getNombre()              { return nombre; }
    public int getCreditos()               { return creditos; }
    public int getSemestre()               { return semestre; }
    public List<String> getPrerequisitos() { return prerequisitos; }
    public EstadoMateria getEstado()       { return estado; }
    public boolean isEsArrastre()          { return esArrastre; }
    public boolean isHabilitada()          { return habilitada; }

    // ── Setters con lógica ──
    public void setEstado(EstadoMateria estado) {
        this.estado = estado;
        // Si se marca como reprobada, automáticamente se convierte en arrastre
        this.esArrastre = (estado == EstadoMateria.REPROBADA);
    }

    /** Actualiza el flag de habilitación según los estados de los prerequisitos */
    public void setHabilitada(boolean habilitada) {
        this.habilitada = habilitada;
    }

    /** Cicla el estado al siguiente y actualiza el flag de arrastre */
    public void ciclarEstado() {
        setEstado(estado.siguiente());
    }

    public void setEsArrastre(boolean esArrastre) {
        this.esArrastre = esArrastre;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (Sem %d, %d cr) - %s%s",
                id, nombre, semestre, creditos, estado.getEtiqueta(),
                esArrastre ? " ⚡ARRASTRE" : "");
    }
}
