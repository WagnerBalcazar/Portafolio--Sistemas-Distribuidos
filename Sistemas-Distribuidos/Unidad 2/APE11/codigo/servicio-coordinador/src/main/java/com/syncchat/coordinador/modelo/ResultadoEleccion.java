package com.syncchat.coordinador.modelo;

import java.util.List;

/** Respuesta JSON recibida del nodo que ejecutó la elección Bully. */
public record ResultadoEleccion(int nodoIniciador, int coordinadorId, List<String> eventos) {}
