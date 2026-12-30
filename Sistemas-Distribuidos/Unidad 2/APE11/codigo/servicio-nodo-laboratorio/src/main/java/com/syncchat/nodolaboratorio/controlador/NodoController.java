package com.syncchat.nodolaboratorio.controlador;

import com.syncchat.nodolaboratorio.modelo.EstadoNodo;
import com.syncchat.nodolaboratorio.modelo.ResultadoEleccion;
import com.syncchat.nodolaboratorio.modelo.Voto;
import com.syncchat.nodolaboratorio.servicio.EstadoLocalNodo;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/nodo")
public class NodoController {
    private final EstadoLocalNodo nodo;

    public NodoController(EstadoLocalNodo nodo) {
        this.nodo = nodo;
    }

    @GetMapping("/estado")
    public EstadoNodo estado() {
        return nodo.estado();
    }

    @PostMapping("/iniciar-eleccion")
    public ResultadoEleccion iniciarEleccion() {
        return nodo.iniciarEleccion();
    }

    @PostMapping("/eleccion")
    public String recibirEleccion(@RequestParam int iniciador) {
        nodo.recibirEleccion(iniciador);
        return "OK";
    }

    @PostMapping("/coordinador")
    public EstadoNodo anunciarCoordinador(@RequestParam int id) {
        nodo.anunciarCoordinador(id);
        return nodo.estado();
    }

    @PostMapping("/anunciar")
    public EstadoNodo anunciarse() {
        nodo.anunciarse();
        return nodo.estado();
    }

    @PostMapping("/activo")
    public EstadoNodo activo(@RequestParam boolean valor) {
        nodo.fijarActivo(valor);
        return nodo.estado();
    }

    @PostMapping("/configuracion")
    public EstadoNodo configurar(@RequestParam boolean bizantino, @RequestParam(defaultValue = "SI") String voto) {
        nodo.configurar(bizantino, voto);
        return nodo.estado();
    }

    @PostMapping("/emitir-voto")
    public Voto emitirVoto(@RequestParam int receptor) {
        return nodo.emitirVoto(receptor);
    }

    @PostMapping("/recibir-voto")
    public EstadoNodo recibirVoto(@RequestBody Voto voto) {
        nodo.recibirVoto(voto);
        return nodo.estado();
    }

    @PostMapping("/limpiar-votos")
    public EstadoNodo limpiarVotos() {
        nodo.limpiarVotos();
        return nodo.estado();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String errorSolicitud(IllegalArgumentException error) {
        return error.getMessage();
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String errorEstado(IllegalStateException error) {
        return error.getMessage();
    }
}
