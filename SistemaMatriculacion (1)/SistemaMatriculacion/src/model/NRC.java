package model;

public class NRC {
    private final String codigo;
    private final String materiaId;
    private final String docente;
    private final String aula;
    private final String dia;
    private final String hora;
    private final int diaIdx;   // 0=LUN, 1=MAR, 2=MIE, 3=JUE, 4=VIE
    private final int horaIdx;  // 0=07:00, 1=09:00, 2=11:00, 3=13:00, 4=15:00

    public NRC(String codigo, String materiaId, String docente, String aula,
               String dia, String hora, int diaIdx, int horaIdx) {
        this.codigo   = codigo;
        this.materiaId = materiaId;
        this.docente  = docente;
        this.aula     = aula;
        this.dia      = dia;
        this.hora     = hora;
        this.diaIdx   = diaIdx;
        this.horaIdx  = horaIdx;
    }

    // ── Getters ──
    public String getCodigo()    { return codigo; }
    public String getMateriaId() { return materiaId; }
    public String getDocente()   { return docente; }
    public String getAula()      { return aula; }
    public String getDia()       { return dia; }
    public String getHora()      { return hora; }
    public int getDiaIdx()       { return diaIdx; }
    public int getHoraIdx()      { return horaIdx; }

    /** Verifica conflicto de horario con otro NRC */
    public boolean conflictaCon(NRC otro) {
        return this.diaIdx == otro.diaIdx && this.horaIdx == otro.horaIdx;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s %s", codigo, docente, aula, dia, hora);
    }
}
