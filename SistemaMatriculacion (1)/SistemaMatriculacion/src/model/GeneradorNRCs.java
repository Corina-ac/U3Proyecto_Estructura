package model;

import java.util.*;

/**
 * Factory que genera los datos maestros del sistema:
 * - La malla curricular fija (12 materias, 4 semestres)
 * - Los NRCs aleatorios (2-3 por materia) con docentes, aulas y horarios
 */
public class GeneradorNRCs {

    public static final String[] DIAS  = {"LUN", "MAR", "MIÉ", "JUE", "VIE"};
    public static final String[] HORAS = {"07:00", "09:00", "11:00", "13:00", "15:00"};

    private static final String[] DOCENTES = {
        "Dr. Morales", "Dra. Vega", "Prof. Castro",
        "Dra. López", "Prof. Ríos", "Dra. Mejía"
    };
    private static final String[] AULAS = {
        "Aula 301", "Aula 204", "Lab 101",
        "Aula 402", "Lab 202", "Sala 105"
    };

    private static final Random random = new Random();

    /** Crea la malla curricular completa con estados iniciales de demo */
    public static List<Materia> crearMallaCurricular() {
        List<Materia> malla = new ArrayList<>();

        // ── SEMESTRE 1 (sin prerequisitos) ──
        malla.add(new Materia("MAT101", "Cálculo I",              4, 1));
        malla.add(new Materia("FIS101", "Física I",               4, 1));
        malla.add(new Materia("INF101", "Programación I",         3, 1));
        malla.add(new Materia("QUI101", "Química General",        3, 1));
        malla.add(new Materia("ING101", "Inglés Técnico I",       2, 1));

        // ── SEMESTRE 2 (prerequisitos del semestre 1) ──
        malla.add(new Materia("MAT201", "Cálculo II",             4, 2, "MAT101"));
        malla.add(new Materia("FIS201", "Física II",              4, 2, "FIS101"));
        malla.add(new Materia("INF201", "Estructuras de Datos",   3, 2, "INF101"));
        malla.add(new Materia("QUI201", "Química Orgánica",       3, 2, "QUI101"));
        malla.add(new Materia("ING201", "Inglés Técnico II",      2, 2, "ING101"));

        // ── SEMESTRE 3 ──
        malla.add(new Materia("MAT301", "Álgebra Lineal",         3, 3, "MAT201"));
        malla.add(new Materia("INF301", "Algoritmos",             3, 3, "INF201"));
        malla.add(new Materia("INF302", "Bases de Datos",         3, 3, "INF201"));
        malla.add(new Materia("FIS301", "Termodinámica",          3, 3, "FIS201"));
        malla.add(new Materia("MAT302", "Estadística",            3, 3, "MAT201"));

        // ── SEMESTRE 4 ──
        malla.add(new Materia("INF401", "Sistemas Operativos",    3, 4, "INF301"));
        malla.add(new Materia("INF402", "Redes de Computadores",  3, 4, "INF301"));
        malla.add(new Materia("INF403", "Ingeniería de Software",  3, 4, "INF302"));
        malla.add(new Materia("INF404", "Inteligencia Artificial", 3, 4, "INF301", "MAT302"));
        malla.add(new Materia("FIS401", "Física Moderna",          3, 4, "FIS301"));

        // ── SEMESTRE 5 ──
        malla.add(new Materia("INF501", "Compiladores",           3, 5, "INF401"));
        malla.add(new Materia("INF502", "Ciberseguridad",         3, 5, "INF402"));
        malla.add(new Materia("INF503", "Desarrollo Web",         3, 5, "INF403"));
        malla.add(new Materia("INF504", "Machine Learning",       3, 5, "INF404", "MAT301"));
        malla.add(new Materia("MAT401", "Investigación de Operaciones", 3, 5, "MAT302", "MAT301"));

        // ── ESTADOS INICIALES DE DEMO ──
        // Semestre 1: todas APROBADA excepto INF101 (arrastre)
        setEstado(malla, "MAT101", EstadoMateria.APROBADA);
        setEstado(malla, "FIS101", EstadoMateria.APROBADA);
        setEstado(malla, "INF101", EstadoMateria.REPROBADA);
        setEstado(malla, "QUI101", EstadoMateria.APROBADA);
        setEstado(malla, "ING101", EstadoMateria.APROBADA);

        // Semestre 2: MAT201 APROBADA, FIS201 REPROBADA (arrastre), resto PENDIENTE
        setEstado(malla, "MAT201", EstadoMateria.APROBADA);
        setEstado(malla, "FIS201", EstadoMateria.REPROBADA);
        // INF201, QUI201, ING201 quedan PENDIENTE por defecto

        // Semestres 3, 4, 5: todas PENDIENTE por defecto
        // (se habilitarán solo si todos sus prerequisitos están aprobados)

        return malla;
    }

    private static void setEstado(List<Materia> malla, String id, EstadoMateria estado) {
        for (Materia m : malla) {
            if (m.getId().equals(id)) {
                m.setEstado(estado);
                return;
            }
        }
    }

    /** Genera NRCs aleatorios para todas las materias de la malla */
    public static Map<String, List<NRC>> generarNRCs(List<Materia> malla) {
        Map<String, List<NRC>> nrcs = new LinkedHashMap<>();

        for (Materia m : malla) {
            int cantidad = 2 + random.nextInt(2); // 2 o 3 opciones
            List<NRC> opciones = new ArrayList<>();

            for (int i = 0; i < cantidad; i++) {
                int diaIdx  = random.nextInt(5);
                int horaIdx = random.nextInt(5);
                String codigo = "NRC" + m.getId().substring(m.getId().length() - 3) + (i + 1);

                opciones.add(new NRC(
                    codigo,
                    m.getId(),
                    DOCENTES[random.nextInt(DOCENTES.length)],
                    AULAS[random.nextInt(AULAS.length)],
                    DIAS[diaIdx],
                    HORAS[horaIdx],
                    diaIdx,
                    horaIdx
                ));
            }
            nrcs.put(m.getId(), opciones);
        }
        return nrcs;
    }
}
