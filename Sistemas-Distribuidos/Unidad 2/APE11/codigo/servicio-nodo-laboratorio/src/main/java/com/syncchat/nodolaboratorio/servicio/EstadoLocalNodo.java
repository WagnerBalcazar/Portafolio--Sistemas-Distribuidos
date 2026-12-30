package com.syncchat.nodolaboratorio.servicio;

import com.syncchat.nodolaboratorio.modelo.EstadoNodo;
import com.syncchat.nodolaboratorio.modelo.ResultadoEleccion;
import com.syncchat.nodolaboratorio.modelo.Voto;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class EstadoLocalNodo {
    // Cada contenedor recibe un ID distinto desde Docker Compose (NODE_ID).
    private final int id;
    // Direcciones DNS internas de Compose: nodo-1, nodo-2, nodo-3 y nodo-4.
    private final Map<Integer, String> peers = new LinkedHashMap<>();
    private final RestClient http = RestClient.create();

    // Estado local de esta instancia del nodo; no se comparte en memoria con los otros contenedores.
    private boolean activo = true;
    private boolean coordinador;
    private boolean bizantino;
    private String votoHonesto = "SI";
    private final List<Voto> votosRecibidos = new ArrayList<>();

    public EstadoLocalNodo(
            @Value("${NODE_ID:1}") int id,
            @Value("${NODE_PEERS:http://nodo-1:8087,http://nodo-2:8087,http://nodo-3:8087,http://nodo-4:8087}") String peerUrls) {
        // Validamos la configuración y asociamos cada ID con la URL correspondiente.
        if (id < 1 || id > 4) throw new IllegalArgumentException("NODE_ID debe estar entre 1 y 4.");
        this.id = id;
        String[] urls = peerUrls.split(",");
        if (urls.length != 4) throw new IllegalArgumentException("NODE_PEERS debe contener las direcciones de los cuatro nodos.");
        for (int i = 0; i < urls.length; i++) peers.put(i + 1, urls[i].trim());
    }

    public synchronized EstadoNodo estado() {
        return new EstadoNodo(id, "Nodo-" + id, activo, coordinador, bizantino, votoHonesto, List.copyOf(votosRecibidos));
    }

    public synchronized void configurar(boolean bizantino, String votoHonesto) {
        this.bizantino = bizantino;
        this.votoHonesto = validarDecision(votoHonesto);
        votosRecibidos.clear();
    }

    public synchronized void fijarActivo(boolean activo) {
        this.activo = activo;
        if (!activo) coordinador = false;
    }

    public synchronized boolean recibirEleccion(int iniciadorId) {
        if (!activo) throw new IllegalStateException("El nodo está inactivo.");
        if (iniciadorId < 1 || iniciadorId >= id) throw new IllegalArgumentException("El iniciador debe tener un ID menor.");
        coordinador = false;
        return true;
    }

    /**
     * Adaptación didáctica de Bully ejecutada por un nodo real.
     * Consulta nodos de ID superior, determina el mayor ID activo y hace que
     * ese nodo anuncie el liderazgo a los demás por HTTP.
     */
    public ResultadoEleccion iniciarEleccion() {
        synchronized (this) {
            if (!activo) throw new IllegalStateException("El nodo iniciador está inactivo.");
        }
        List<String> eventos = new ArrayList<>();
        eventos.add("Nodo-" + id + " inicia la elección Bully.");
        // En Bully, el iniciador envía mensajes ELECCIÓN a los nodos con ID mayor.
        for (int peerId = id + 1; peerId <= peers.size(); peerId++) {
            if (!estaActivo(peerId)) continue;
            eventos.add("Nodo-" + id + " envía ELECCIÓN a Nodo-" + peerId + ".");
            http.post().uri(peers.get(peerId) + "/api/nodo/eleccion?iniciador=" + id).retrieve().toBodilessEntity();
            eventos.add("Nodo-" + peerId + " responde OK.");
        }

        // La instancia activa con el ID más alto es la ganadora de esta elección.
        int ganador = id;
        for (int peerId = 1; peerId <= peers.size(); peerId++) {
            if (estaActivo(peerId)) ganador = Math.max(ganador, peerId);
        }
        // Si el ganador soy yo, anuncio el liderazgo; si no, pido al ganador que lo haga.
        if (ganador == id) anunciarse();
        else http.post().uri(peers.get(ganador) + "/api/nodo/anunciar").retrieve().toBodilessEntity();
        eventos.add("Nodo-" + ganador + " anuncia COORDINADOR a los nodos activos.");
        return new ResultadoEleccion(id, ganador, List.copyOf(eventos));
    }

    public void anunciarse() {
        synchronized (this) {
            if (!activo) throw new IllegalStateException("Un nodo inactivo no puede anunciarse como coordinador.");
            coordinador = true;
        }
        // El coordinador comunica su ID a cada participante que sigue activo.
        for (int peerId = 1; peerId <= peers.size(); peerId++) {
            if (peerId == id || !estaActivo(peerId)) continue;
            http.post().uri(peers.get(peerId) + "/api/nodo/coordinador?id=" + id).retrieve().toBodilessEntity();
        }
    }

    public synchronized void anunciarCoordinador(int coordinadorId) {
        if (!activo) return;
        coordinador = id == coordinadorId;
    }

    public synchronized Voto emitirVoto(int receptorId) {
        if (!activo) throw new IllegalStateException("El nodo está inactivo.");
        // Comportamiento bizantino deliberado: el voto depende del receptor;
        // así un mismo emisor puede decir SI a unos nodos y NO a otros.
        String decision = bizantino ? ((receptorId % 2 == 1) ? "SI" : "NO") : votoHonesto;
        return new Voto(id, receptorId, decision, bizantino);
    }

    public synchronized void recibirVoto(Voto voto) {
        if (!activo) throw new IllegalStateException("El nodo está inactivo.");
        // Conserva un solo voto por emisor para este nodo receptor.
        votosRecibidos.removeIf(actual -> actual.nodoId() == voto.nodoId());
        votosRecibidos.add(voto);
    }

    public synchronized void limpiarVotos() {
        votosRecibidos.clear();
    }

    private String validarDecision(String decision) {
        if (!"SI".equalsIgnoreCase(decision) && !"NO".equalsIgnoreCase(decision)) {
            throw new IllegalArgumentException("La decisión debe ser SI o NO.");
        }
        return decision.toUpperCase();
    }

    private boolean estaActivo(int peerId) {
        try {
            // Una respuesta HTTP con activo=true indica que el proceso del contenedor vive.
            EstadoNodo estado = http.get().uri(peers.get(peerId) + "/api/nodo/estado").retrieve().body(EstadoNodo.class);
            return estado != null && estado.activo();
        } catch (RestClientException error) {
            return false;
        }
    }
}
