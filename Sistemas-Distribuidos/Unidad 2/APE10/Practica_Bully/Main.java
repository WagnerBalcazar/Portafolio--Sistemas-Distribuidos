import java.util.ArrayList;
import java.util.List;

/** Ejecuta los escenarios del algoritmo Bully. */
public class Main {
    private final List<Proceso> procesos = new ArrayList<>();
    private final Registro registro = new Registro();
    private int rondas;
    private Proceso coordinador;

    private Main(int cantidad) {
        for (int id = 1; id <= cantidad; id++) procesos.add(new Proceso(id));
    }

    private Proceso obtener(int id) { return procesos.get(id - 1); }

    private void elegir(Proceso actual) {
        if (!actual.iniciarEleccion()) return;
        System.out.println("\n" + actual + " inicia una elección:");
        boolean respondio = false;
        for (int id = actual.getId() + 1; id <= procesos.size(); id++) {
            Proceso superior = obtener(id);
            actual.enviarEleccionA(superior, registro);
            if (superior.estaActivo()) respondio = true;
        }
        rondas++;
        if (respondio) {
            for (int id = actual.getId() + 1; id <= procesos.size(); id++) {
                if (obtener(id).estaActivo()) elegir(obtener(id));
            }
        } else {
            registro.registrarTimeout();
            coordinador = actual;
            System.out.println("\n" + actual + " es el proceso activo de mayor ID y se proclama coordinador:");
            for (Proceso destino : procesos) {
                if (destino.estaActivo() && destino != actual) actual.anunciarCoordinadorA(destino, registro);
            }
        }
    }

    private void ejecutarEscenario(String titulo, int[] fallidos, int detector) {
        System.out.println("\n========================================");
        System.out.println(titulo);
        System.out.println("========================================");
        for (int id : fallidos) {
            obtener(id).desactivar();
            System.out.println("Falla simulada: P" + id + " queda inactivo.");
        }
        if (!obtener(detector).estaActivo()) throw new IllegalArgumentException("El detector debe estar activo.");
        System.out.println("P" + detector + " detecta la falla del coordinador.");
        elegir(obtener(detector));
        System.out.println("\n--- Resultado ---");
        System.out.println("Nuevo coordinador: " + coordinador);
        registro.imprimirTotales();
        System.out.println("Tiempo de convergencia simulado: " + registro.tiempoMs() + " ms");
        System.out.println("(10 ms por mensaje enviado + 50 ms por elección sin respuestas OK; no es tiempo real.)");
    }

    private static int[] simular(int cantidad) {
        Main simulacion = new Main(cantidad);
        simulacion.ejecutarEscenario("Comparación: " + cantidad + " procesos", new int[]{cantidad}, 2);
        return new int[]{simulacion.registro.totalMensajes(), simulacion.registro.tiempoMs(),
                simulacion.coordinador.getId()};
    }

    private static void mostrarComparacion() {
        System.out.println("\n=== Comparación por cantidad de procesos (falla el de mayor ID; detecta P2) ===");
        System.out.printf("%-12s %-12s %-12s %-12s%n", "Procesos", "Mensajes", "Tiempo (ms)", "Coordinador");
        for (int cantidad : new int[]{4, 5, 6}) {
            int[] resultado = simular(cantidad);
            System.out.printf("%-12d %-12d %-12d P%d%n", cantidad, resultado[0], resultado[1], resultado[2]);
        }
    }

    public static void main(String[] args) {
        int cantidad = args.length > 0 ? Integer.parseInt(args[0]) : 5;
        if (cantidad < 3) {
            System.err.println("Se requieren al menos 3 procesos.");
            System.exit(1);
        }
        new Main(cantidad).ejecutarEscenario("Escenario base", new int[]{cantidad}, 2);
        new Main(cantidad).ejecutarEscenario("Falla múltiple", new int[]{cantidad, cantidad - 1}, 2);
        mostrarComparacion();
    }
}
