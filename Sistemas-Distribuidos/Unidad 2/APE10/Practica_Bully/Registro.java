import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Registra mensajes y calcula sus totales. */
public class Registro {
    public enum TipoMensaje { ELECTION, OK, COORDINATOR }

    private final List<String> eventos = new ArrayList<>();
    private final Map<TipoMensaje, Integer> totales = new EnumMap<>(TipoMensaje.class);
    private int tiempoMs;

    public Registro() {
        for (TipoMensaje tipo : TipoMensaje.values()) totales.put(tipo, 0);
    }

    public void registrar(TipoMensaje tipo, Proceso origen, Proceso destino) {
        totales.put(tipo, totales.get(tipo) + 1);
        tiempoMs += 10;
        String evento = String.format("%-11s %s -> %s", tipo, origen, destino);
        eventos.add(evento);
        System.out.println(evento);
    }

    public void registrarSinRespuesta(Proceso proceso) {
        String evento = "            (sin respuesta: " + proceso + " está inactivo)";
        eventos.add(evento);
        System.out.println(evento);
    }

    public void registrarTimeout() { tiempoMs += 50; }
    public int totalMensajes() { return totales.values().stream().mapToInt(Integer::intValue).sum(); }
    public int total(TipoMensaje tipo) { return totales.get(tipo); }
    public int tiempoMs() { return tiempoMs; }
    public List<String> eventos() { return List.copyOf(eventos); }

    public void imprimirTotales() {
        System.out.printf("Totales: %d ELECTION + %d OK + %d COORDINATOR = %d mensajes%n",
                total(TipoMensaje.ELECTION), total(TipoMensaje.OK),
                total(TipoMensaje.COORDINATOR), totalMensajes());
    }
}
