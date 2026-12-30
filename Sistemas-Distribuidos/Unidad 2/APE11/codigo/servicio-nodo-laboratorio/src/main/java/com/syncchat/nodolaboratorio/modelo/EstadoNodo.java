package com.syncchat.nodolaboratorio.modelo;

import java.util.List;

public record EstadoNodo(
        int id,
        String nombre,
        boolean activo,
        boolean coordinador,
        boolean bizantino,
        String votoHonesto,
        List<Voto> votosRecibidos) {}
