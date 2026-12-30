package com.syncchat.nodolaboratorio.modelo;

import java.util.List;

public record ResultadoEleccion(int nodoIniciador, int coordinadorId, List<String> eventos) {}
