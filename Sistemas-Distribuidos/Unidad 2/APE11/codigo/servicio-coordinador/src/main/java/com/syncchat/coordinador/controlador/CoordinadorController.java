package com.syncchat.coordinador.controlador;

import com.syncchat.coordinador.modelo.EstadoEleccion;
import com.syncchat.coordinador.servicio.EleccionBully;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coordinador")
public class CoordinadorController {
    private final EleccionBully eleccion;

    public CoordinadorController(EleccionBully eleccion) {
        this.eleccion = eleccion;
    }

    @GetMapping("/estado")
    public EstadoEleccion estado() {
        return eleccion.estado();
    }

    @PostMapping("/eleccion")
    public EstadoEleccion elegir(@RequestParam(defaultValue = "1") int iniciador) {
        return eleccion.elegir(iniciador);
    }

    @PostMapping("/nodos/{id}/caida")
    public EstadoEleccion simularCaida(@PathVariable int id) {
        return eleccion.cambiarDisponibilidad(id, false);
    }

    @PostMapping("/nodos/{id}/recuperacion")
    public EstadoEleccion recuperar(@PathVariable int id) {
        return eleccion.cambiarDisponibilidad(id, true);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalArgumentException.class)
    public String errorSolicitud(IllegalArgumentException error) {
        return error.getMessage();
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalStateException.class)
    public String errorEstado(IllegalStateException error) {
        return error.getMessage();
    }
}
