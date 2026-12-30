package com.syncchat.coordinador.servicio;

import com.syncchat.coordinador.modelo.EstadoEleccion;
import com.syncchat.coordinador.modelo.Nodo;
import com.syncchat.coordinador.modelo.ResultadoConsenso;
import com.syncchat.coordinador.modelo.ResultadoEleccion;
import com.syncchat.coordinador.modelo.Voto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/** Orquesta los mensajes HTTP entre cuatro contenedores nodo independientes. */
@Service
public class EleccionBully {
    private final RestClient http = RestClient.create();
    private final Map<Integer, String> urls = new LinkedHashMap<>();
    private Integer coordinadorId;
    private int rondas;
    private List<String> eventos = new ArrayList<>();
    private ResultadoConsenso ultimoConsenso;

    public EleccionBully(@Value("${lab.nodos:http://nodo-1:8087,http://nodo-2:8087,http://nodo-3:8087,http://nodo-4:8087}") String urlsNodos) {
        String[] lista = urlsNodos.split(",");
        if (lista.length != 4) throw new IllegalArgumentException("El laboratorio requiere exactamente cuatro nodos.");
        for (int i = 0; i < lista.length; i++) urls.put(i + 1, lista[i].trim());
    }

    @EventListener(ApplicationReadyEvent.class)
    public void elegirAlIniciar() {
        try {
            // Al iniciar el servicio, hacemos una elección para no dejar el laboratorio sin líder.
            elegir(1);
        } catch (RuntimeException error) {
            eventos = List.of("Elección inicial pendiente: " + error.getMessage());
        }
    }

    public synchronized EstadoEleccion estado() {
        return new EstadoEleccion("Bully", coordinadorId, nombre(coordinadorId), rondas, obtenerNodos(), List.copyOf(eventos));
    }

    public synchronized EstadoEleccion elegir(int iniciadorId) {
        comprobarId(iniciadorId);
        Map<Integer, Nodo> actuales = nodosPorId();
        if (!actuales.get(iniciadorId).activo()) throw new IllegalStateException("El nodo iniciador está inactivo.");
        rondas++;
        // El coordinador solo dispara el protocolo: el nodo iniciador ejecuta Bully.
        ResultadoEleccion resultado = http.post().uri(urls.get(iniciadorId) + "/api/nodo/iniciar-eleccion")
                .retrieve().body(ResultadoEleccion.class);
        coordinadorId = resultado.coordinadorId();
        eventos = new ArrayList<>(resultado.eventos());
        return estado();
    }

    public synchronized EstadoEleccion cambiarDisponibilidad(int id, boolean activo) {
        comprobarId(id);
        http.post().uri(urls.get(id) + "/api/nodo/activo?valor=" + activo).retrieve().toBodilessEntity();
        eventos = new ArrayList<>(List.of(nombre(id) + (activo ? " se recupera." : " queda inactivo.")));
        if (!activo && id == coordinadorId) {
            int iniciador = obtenerNodos().stream().filter(Nodo::activo).map(Nodo::id).min(Integer::compareTo)
                    .orElseThrow(() -> new IllegalStateException("No hay nodos activos."));
            EstadoEleccion resultado = elegir(iniciador);
            eventos.add(0, nombre(id) + " queda inactivo; se inicia una nueva elección.");
            return new EstadoEleccion(resultado.algoritmo(), resultado.coordinadorId(), resultado.coordinador(), resultado.rondas(), resultado.nodos(), List.copyOf(eventos));
        }
        if (activo && (coordinadorId == null || id > coordinadorId)) return elegir(id);
        if (!activo && id == coordinadorId) coordinadorId = null;
        return estado();
    }

    public synchronized ResultadoConsenso ejecutarConsenso(int bizantinos) {
        if (bizantinos < 0 || bizantinos > 2) throw new IllegalArgumentException("Use 0, 1 o 2 nodos bizantinos.");
        // Preparamos los cuatro contenedores para el escenario pedido y limpiamos sus votos previos.
        for (int id : urls.keySet()) {
            http.post().uri(urls.get(id) + "/api/nodo/activo?valor=true").retrieve().toBodilessEntity();
            String votoHonesto = (bizantinos == 2 && id == 4) ? "NO" : "SI";
            boolean esBizantino = id <= bizantinos;
            http.post().uri(urls.get(id) + "/api/nodo/configuracion?bizantino=" + esBizantino + "&voto=" + votoHonesto)
                    .retrieve().toBodilessEntity();
        }
        if (coordinadorId == null || coordinadorId < 4) elegir(1);

        // Simulamos el intercambio de mensajes: cada emisor manda un voto a cada receptor.
        // La colección local del coordinador representa los votos recopilados en esta ronda.
        List<Voto> votos = new ArrayList<>();
        for (int receptor : urls.keySet()) {
            for (int emisor : urls.keySet()) {
                Voto voto = http.post().uri(urls.get(emisor) + "/api/nodo/emitir-voto?receptor=" + receptor)
                        .retrieve().body(Voto.class);
                http.post().uri(urls.get(receptor) + "/api/nodo/recibir-voto")
                        .body(voto).retrieve().toBodilessEntity();
                votos.add(voto);
            }
        }

        // Evaluamos la mayoría en cada nodo honesto; los nodos bizantinos no cuentan
        // como decisores honestos para el análisis de acuerdo.
        List<ResultadoConsenso.DecisionNodo> decisiones = new ArrayList<>();
        for (int id : urls.keySet()) {
            if (id <= bizantinos) continue;
            List<Voto> recibidos = votos.stream().filter(v -> v.receptorId() == id).toList();
            long si = recibidos.stream().filter(v -> "SI".equals(v.decision())).count();
            long no = recibidos.size() - si;
            String decision = si >= 3 ? "APROBAR" : no >= 3 ? "RECHAZAR" : "SIN CONSENSO";
            decisiones.add(new ResultadoConsenso.DecisionNodo(id, decision, (int) si, (int) no));
        }
        // Si los honestos terminan con decisiones distintas, registramos una violación de acuerdo.
        List<String> inconsistencias = decisiones.stream().map(ResultadoConsenso.DecisionNodo::decision).distinct().count() > 1
                ? List.of("Los nodos honestos tomaron decisiones diferentes: se rompe la propiedad de acuerdo.")
                : List.of();
        // Comprobación teórica solicitada por la guía: N >= 3f + 1, aquí N=4.
        boolean dentroDelLimite = 4 >= (3 * bizantinos + 1);
        String conclusion = dentroDelLimite
                ? "N ≥ 3f + 1 se cumple; el escenario está dentro del límite teórico."
                : "N ≥ 3f + 1 no se cumple; con cuatro nodos no se garantiza consenso para dos fallas bizantinas.";
        List<String> bitacora = new ArrayList<>();
        bitacora.add("Ronda de consenso para aprobar transacción; N=4, f=" + bizantinos + ".");
        bitacora.add("Cada nodo envía un voto a cada nodo mediante HTTP entre contenedores.");
        if (bizantinos > 0) bitacora.add("Los nodos bizantinos (" + idsBizantinos(bizantinos) + ") envían SI a receptores impares y NO a receptores pares.");
        if (bizantinos == 2) bitacora.add("Para exhibir la falta de garantía, N3 propone SI y N4 propone NO; ambos son honestos.");
        bitacora.add(conclusion);
        ultimoConsenso = new ResultadoConsenso(4, bizantinos, 1, dentroDelLimite, conclusion, decisiones, votos, inconsistencias, bitacora);
        return ultimoConsenso;
    }

    public synchronized ResultadoConsenso ultimoConsenso() {
        return ultimoConsenso;
    }

    private List<Nodo> obtenerNodos() {
        return urls.keySet().stream().map(this::obtenerNodo).toList();
    }

    private Map<Integer, Nodo> nodosPorId() {
        Map<Integer, Nodo> result = new LinkedHashMap<>();
        obtenerNodos().forEach(n -> result.put(n.id(), n));
        return result;
    }

    private Nodo obtenerNodo(int id) {
        return http.get().uri(urls.get(id) + "/api/nodo/estado").retrieve().body(Nodo.class);
    }

    private void comprobarId(int id) {
        if (!urls.containsKey(id)) throw new IllegalArgumentException("El nodo debe estar entre 1 y 4.");
    }

    private String nombre(Integer id) {
        return id == null ? null : "Nodo-" + id;
    }

    private String idsBizantinos(int cantidad) {
        return java.util.stream.IntStream.rangeClosed(1, cantidad).mapToObj(i -> "Nodo-" + i).reduce((a, b) -> a + ", " + b).orElse("");
    }
}
