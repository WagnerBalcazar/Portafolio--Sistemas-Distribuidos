package com.syncchat.coordinador.controlador;

import com.syncchat.coordinador.modelo.ResultadoConsenso;
import com.syncchat.coordinador.servicio.EleccionBully;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/laboratorio")
public class LaboratorioController {
    private final EleccionBully laboratorio;

    public LaboratorioController(EleccionBully laboratorio) {
        this.laboratorio = laboratorio;
    }

    @PostMapping("/consenso")
    public ResultadoConsenso consenso(@RequestParam int bizantinos) {
        return laboratorio.ejecutarConsenso(bizantinos);
    }

    @GetMapping("/consenso/ultimo")
    public ResultadoConsenso ultimoConsenso() {
        return laboratorio.ultimoConsenso();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String errorSolicitud(IllegalArgumentException error) {
        return error.getMessage();
    }
}
