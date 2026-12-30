package com.syncchat.nodolaboratorio.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EstadoLocalNodoTest {
    private static final String PEERS = "http://nodo-1:8087,http://nodo-2:8087,http://nodo-3:8087,http://nodo-4:8087";

    @Test
    void nodoEmiteVotoHonestoConfigurado() {
        EstadoLocalNodo nodo = new EstadoLocalNodo(3, PEERS);
        nodo.configurar(false, "NO");

        assertThat(nodo.emitirVoto(1).decision()).isEqualTo("NO");
        assertThat(nodo.emitirVoto(1).bizantino()).isFalse();
    }

    @Test
    void nodoBizantinoPuedeEnviarVotosContradictorios() {
        EstadoLocalNodo nodo = new EstadoLocalNodo(1, PEERS);
        nodo.configurar(true, "SI");

        assertThat(nodo.emitirVoto(1).decision()).isEqualTo("SI");
        assertThat(nodo.emitirVoto(2).decision()).isEqualTo("NO");
        assertThat(nodo.emitirVoto(1).bizantino()).isTrue();
    }

    @Test
    void anunciandoElGanadorSoloEseNodoQuedaComoCoordinador() {
        EstadoLocalNodo nodo = new EstadoLocalNodo(4, PEERS);
        nodo.anunciarCoordinador(4);

        assertThat(nodo.estado().coordinador()).isTrue();
    }
}
