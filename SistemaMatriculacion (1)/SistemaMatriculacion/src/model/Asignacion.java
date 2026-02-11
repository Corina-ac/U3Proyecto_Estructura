package model;

/**
 * Representa una asignación exitosa producida por el algoritmo:
 * una Materia asignada a un NRC específico.
 */
public class Asignacion {
    private final Materia materia;
    private final NRC nrc;
    private final boolean esArrastre;

    public Asignacion(Materia materia, NRC nrc, boolean esArrastre) {
        this.materia    = materia;
        this.nrc        = nrc;
        this.esArrastre = esArrastre;
    }

    public Materia getMateria()      { return materia; }
    public NRC getNrc()              { return nrc; }
    public boolean isEsArrastre()    { return esArrastre; }

    @Override
    public String toString() {
        return String.format("%s → %s [%s %s]%s",
                materia.getNombre(), nrc.getCodigo(),
                nrc.getDia(), nrc.getHora(),
                esArrastre ? " ⚡ARRASTRE" : "");
    }
}
