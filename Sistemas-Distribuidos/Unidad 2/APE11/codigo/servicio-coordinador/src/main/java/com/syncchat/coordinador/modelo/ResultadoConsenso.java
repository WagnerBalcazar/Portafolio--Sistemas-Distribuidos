package com.syncchat.coordinador.modelo;

import java.util.List;

public record ResultadoConsenso(
        int nodos,
        int bizantinos,
        int maximoTolerable,
        boolean cumpleCondicionByzantina,
        String conclusion,
        List<DecisionNodo> decisiones,
        List<Voto> votos,
        List<String> inconsistencias,
        List<String> eventos) {
    public record DecisionNodo(int nodoId, String decision, int votosSi, int votosNo) {}
}
