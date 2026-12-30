/** Proceso distribuido identificado por un ID único. */
public class Proceso {
    private final int id;
    private boolean activo = true;
    private boolean eleccionIniciada;

    public Proceso(int id) { this.id = id; }
    public int getId() { return id; }
    public boolean estaActivo() { return activo; }
    public void desactivar() { activo = false; }

    public boolean iniciarEleccion() {
        if (!activo || eleccionIniciada) return false;
        eleccionIniciada = true;
        return true;
    }

    public void enviarEleccionA(Proceso destino, Registro registro) {
        registro.registrar(Registro.TipoMensaje.ELECTION, this, destino);
        if (destino.estaActivo()) {
            registro.registrar(Registro.TipoMensaje.OK, destino, this);
        } else {
            registro.registrarSinRespuesta(destino);
        }
    }

    public void anunciarCoordinadorA(Proceso destino, Registro registro) {
        registro.registrar(Registro.TipoMensaje.COORDINATOR, this, destino);
    }

    @Override public String toString() { return "P" + id; }
}
