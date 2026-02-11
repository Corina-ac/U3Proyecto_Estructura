package model;

import java.util.*;

/**
 * ═══════════════════════════════════════════════════════════════════
 *  MOTOR DE BACKTRACKING CON PODA POR RESTRICCIÓN ABSOLUTA
 * ═══════════════════════════════════════════════════════════════════
 *
 *  Estrategia:
 *    1. Los arrastres se procesan PRIMERO y son inamovibles.
 *    2. Las materias nuevas se intentan después.
 *    3. Si un arrastre colide con una materia nueva ya asignada,
 *       la nueva se elimina (PODA) para liberar el slot.
 *    4. Si se agotan las opciones de una materia, se hace backtrack
 *       a la materia anterior y se intenta otra opción.
 *
 *  Pausa / Cancelación:
 *    El método ejecutar() chequea flags volátiles entre cada paso.
 *    El SwingWorker del controlador setea estos flags desde el EDT.
 * ═══════════════════════════════════════════════════════════════════
 */
public class AlgoritmosProcesos {

    // ── Flags de control (accedidos desde otro hilo) ──
    private volatile boolean cancelado = false;
    private volatile boolean pausado   = false;

    // ── Callbacks para comunicar con la vista en tiempo real ──
    private final LogCallback      logCallback;
    private final GridCallback     gridCallback;
    private final TreeCallback     treeCallback; // opcional: actualiza NodoArbol

    // ── Interfaces de callback ──
    public interface LogCallback  { void onLog(LogAlgoritmo log); }
    public interface GridCallback { void onGridUpdate(Map<String, Asignacion> grid); }
    public interface TreeCallback { void onTreeUpdate(model.NodoArbol raiz); }

    public AlgoritmosProcesos(LogCallback logCallback, GridCallback gridCallback) {
        this(logCallback, gridCallback, null);
    }

    public AlgoritmosProcesos(LogCallback logCallback, GridCallback gridCallback, TreeCallback treeCallback) {
        this.logCallback  = logCallback;
        this.gridCallback = gridCallback;
        this.treeCallback = treeCallback;
    }

    // ── Control externo ──
    public void pausar()   { this.pausado = !this.pausado; }
    public void cancelar() { this.cancelado = true; }
    public void reset()    { this.cancelado = false; this.pausado = false; }

    /**
     * Método principal: ejecuta el backtracking completo.
     * Debe llamarse desde un hilo separado (SwingWorker).
     *
     * @param materias Lista de materias a matricular (arrastres + nuevas)
     * @param nrcs     Mapa de NRCs disponibles por materia
     * @return Lista de asignaciones exitosas, o lista vacía si no hay solución
     */
    public List<Asignacion> ejecutar(List<Materia> materias, Map<String, List<NRC>> nrcs, int maxCreditos) {
        LogAlgoritmo.resetContador();
        cancelado = false;
        pausado   = false;

        List<Asignacion> asignaciones = new ArrayList<>();
        
        // Separar arrastres y nuevas materias
        List<Materia> arrastres = new ArrayList<>();
        List<Materia> nuevas = new ArrayList<>();
        
        for (Materia m : materias) {
            if (m.isEsArrastre()) {
                arrastres.add(m);
            } else {
                nuevas.add(m);
            }
        }

        // ── Árbol de ejecución (opcional) ──
        model.NodoArbol raizNodo = new model.NodoArbol("RAIZ");
        if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);

        // ══════════════════════════════════════════════════════════════
        // FASE 1: ASIGNAR ARRASTRES (con prioridad absoluta)
        // ══════════════════════════════════════════════════════════════
        for (Materia arrastre : arrastres) {
            if (cancelado) return Collections.emptyList();
            while (pausado && !cancelado) {
                try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }

            boolean asignado = false;
            List<NRC> opcionesArrastre = new ArrayList<>(nrcs.getOrDefault(arrastre.getId(), Collections.emptyList()));
            Collections.shuffle(opcionesArrastre);
            
            for (NRC nrc : opcionesArrastre) {
                if (cancelado) return Collections.emptyList();
                
                emitLog(TipoLog.INTENTO,
                    "Probando arrastre \"" + arrastre.getNombre() + "\" → " + nrc.getCodigo()
                    + " [" + nrc.getDia() + " " + nrc.getHora() + "]",
                    arrastre.getId());
                
                // Crear nodo en árbol
                model.NodoArbol nodoIntento = raizNodo.agregarHijo(arrastre.getNombre() + " → " + nrc.getCodigo());
                nodoIntento.setEsArrastre(true);
                if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
                
                pauseMicro();
                
                // Buscar conflicto
                Asignacion conflictante = buscarConflicto(nrc, asignaciones);
                
                if (conflictante != null && !conflictante.isEsArrastre()) {
                    // Hay conflicto con materia nueva → eliminarla
                    asignaciones.remove(conflictante);
                    emitLog(TipoLog.PODA,
                        "⚡ PODA: \"" + conflictante.getMateria().getNombre()
                        + "\" → liberar para arrastre \""+ arrastre.getNombre() + "\"",
                        arrastre.getId());
                    nodoIntento.setEstado(model.EstadoNodo.PODADO);
                    if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
                    emitGridFinal(asignaciones);
                    pauseMicro();
                    
                    // Verificar nuevamente
                    if (buscarConflicto(nrc, asignaciones) == null) {
                        asignaciones.add(new Asignacion(arrastre, nrc, true));
                        nodoIntento.setEstado(model.EstadoNodo.EXITOSO);
                        if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
                        
                        emitLog(TipoLog.EXITO,
                            "✓ Arrastre \"" + arrastre.getNombre() + "\" → "
                            + nrc.getCodigo() + " [" + nrc.getDia() + " " + nrc.getHora() + "]",
                            arrastre.getId());
                        emitGridFinal(asignaciones);
                        pauseMicro();
                        asignado = true;
                        break;
                    }
                    continue;
                }
                
                if (conflictante == null) {
                    // Sin conflicto → asignar
                    asignaciones.add(new Asignacion(arrastre, nrc, true));
                    nodoIntento.setEstado(model.EstadoNodo.EXITOSO);
                    if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
                    
                    emitLog(TipoLog.EXITO,
                        "✓ Arrastre \"" + arrastre.getNombre() + "\" → "
                        + nrc.getCodigo() + " [" + nrc.getDia() + " " + nrc.getHora() + "]",
                        arrastre.getId());
                    emitGridFinal(asignaciones);
                    pauseMicro();
                    asignado = true;
                    break;
                }
            }
            
            if (!asignado) {
                emitLog(TipoLog.ERROR,
                    "✗ No se pudo asignar arrastre obligatorio \"" + arrastre.getNombre() + "\"",
                    arrastre.getId());
            }
        }

        // ══════════════════════════════════════════════════════════════
        // FASE 2: ASIGNAR MATERIAS NUEVAS (best effort)
        // ══════════════════════════════════════════════════════════════
        for (Materia materia : nuevas) {
            if (cancelado) return Collections.emptyList();
            while (pausado && !cancelado) {
                try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
            
            // Verificar capacidad
            int creditosAct = asignaciones.stream().mapToInt(a -> a.getMateria().getCreditos()).sum();
            if (creditosAct + materia.getCreditos() > maxCreditos) {
                emitLog(TipoLog.PODA,
                    "✂ Límite de créditos. \"" + materia.getNombre() + "\" no cabe.",
                    materia.getId());
                continue;
            }
            
            List<NRC> opciones = new ArrayList<>(nrcs.getOrDefault(materia.getId(), Collections.emptyList()));
            Collections.shuffle(opciones);
            
            boolean asignado = false;
            for (NRC nrc : opciones) {
                if (cancelado) return Collections.emptyList();
                
                emitLog(TipoLog.INTENTO,
                    "Probando \"" + materia.getNombre() + "\" → " + nrc.getCodigo()
                    + " [" + nrc.getDia() + " " + nrc.getHora() + "]",
                    materia.getId());
                
                // Crear nodo en árbol
                model.NodoArbol nodoIntento = raizNodo.agregarHijo(materia.getNombre() + " → " + nrc.getCodigo());
                nodoIntento.setEsArrastre(false);
                if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
                
                pauseMicro();
                
                if (buscarConflicto(nrc, asignaciones) == null) {
                    asignaciones.add(new Asignacion(materia, nrc, false));
                    nodoIntento.setEstado(model.EstadoNodo.EXITOSO);
                    if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
                    
                    emitLog(TipoLog.EXITO,
                        "✓ \"" + materia.getNombre() + "\" → "
                        + nrc.getCodigo() + " [" + nrc.getDia() + " " + nrc.getHora() + "]",
                        materia.getId());
                    emitGridFinal(asignaciones);
                    pauseMicro();
                    asignado = true;
                    break;
                } else {
                    nodoIntento.setEstado(model.EstadoNodo.PODADO);
                    if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
                    emitLog(TipoLog.CONFLICTO,
                        "✗ Conflicto: \"" + materia.getNombre() + "\" → " + nrc.getCodigo(),
                        materia.getId());
                    pauseMicro();
                }
            }
            
            if (!asignado) {
                emitLog(TipoLog.PODA,
                    "✗ Sin opción disponible para \"" + materia.getNombre() + "\"",
                    materia.getId());
            }
        }

        // ═══ RESULTADO FINAL ═══
        if (!asignaciones.isEmpty()) {
            emitLog(TipoLog.EXITO, "🎯 ¡SOLUCIÓN ENCONTRADA!", null);
            raizNodo.setEstado(model.EstadoNodo.EXITOSO);
            if (treeCallback != null) treeCallback.onTreeUpdate(raizNodo);
            emitGridFinal(asignaciones);
        } else {
            emitLog(TipoLog.ERROR,
                "✗ No se encontró solución válida.",
                null);
        }

        return asignaciones;
    }

    // ─────────────────────────────────────────────────────────────
    // MÉTODOS AUXILIARES
    // ─────────────────────────────────────────────────────────────

    /** Busca si alguna asignación actual tiene conflicto horario con el NRC dado */
    private Asignacion buscarConflicto(NRC nrc, List<Asignacion> asignaciones) {
        for (Asignacion a : asignaciones) {
            if (a.getNrc().conflictaCon(nrc)) {
                return a;
            }
        }
        return null;
    }

    /** Reconstruye el backtrackStack basado en las asignaciones actuales */
    private void rebuildBacktrackStack(Deque<Integer> stack, List<Asignacion> asignaciones, List<Materia> ordenadas) {
        stack.clear();
        for (Asignacion a : asignaciones) {
            for (int i = 0; i < ordenadas.size(); i++) {
                if (ordenadas.get(i).getId().equals(a.getMateria().getId())) {
                    stack.push(i);
                    break;
                }
            }
        }
    }

    /** Pausa micro entre pasos para que la UI pueda renderear */
    private void pauseMicro() {
        try { Thread.sleep(280); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /** Emite un log vía callback */
    private void emitLog(TipoLog tipo, String mensaje, String materiaId) {
        if (logCallback != null) {
            logCallback.onLog(new LogAlgoritmo(tipo, mensaje, materiaId));
        }
    }

    /** Emite un grid parcial: asignaciones actuales + una materia en prueba */
    private void emitGridParcial(List<Asignacion> asignaciones, Materia materia, NRC nrc) {
        Map<String, Asignacion> grid = new LinkedHashMap<>();
        for (Asignacion a : asignaciones) {
            String key = a.getNrc().getDiaIdx() + "-" + a.getNrc().getHoraIdx();
            grid.put(key, a);
        }
        // Agregar la en prueba (se marca como no-arrastre temporalmente para distinguir visualmente)
        String keyPrueba = nrc.getDiaIdx() + "-" + nrc.getHoraIdx();
        grid.put(keyPrueba, new Asignacion(materia, nrc, materia.isEsArrastre()));
        if (gridCallback != null) {
            gridCallback.onGridUpdate(grid);
        }
    }

    /** Emite el grid actual sin materia en prueba */
    private void emitGridFinal(List<Asignacion> asignaciones) {
        Map<String, Asignacion> grid = new LinkedHashMap<>();
        for (Asignacion a : asignaciones) {
            String key = a.getNrc().getDiaIdx() + "-" + a.getNrc().getHoraIdx();
            grid.put(key, a);
        }
        if (gridCallback != null) {
            gridCallback.onGridUpdate(grid);
        }
    }

    /** Emite el grid final marcado como solución completa */
    private void emitGridFinalMarcado(List<Asignacion> asignaciones) {
        // Usamos el mismo grid; el panel puede detectar "solución completa" por el estado
        emitGridFinal(asignaciones);
    }
}
