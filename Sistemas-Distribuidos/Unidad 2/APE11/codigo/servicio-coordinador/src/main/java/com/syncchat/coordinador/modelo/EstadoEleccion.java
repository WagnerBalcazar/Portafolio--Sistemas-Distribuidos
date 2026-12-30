package com.syncchat.coordinador.modelo;

import java.util.List;

public record EstadoEleccion(
        String algoritmo,
        Integer coordinadorId,
        String coordinador,
        int rondas,
        List<Nodo> nodos,
        List<String> eventos) {}
