package juego.reglas;

public class ExcepcionJuego extends Exception {
    private static final long serialVersionUID = 1L;

    public ExcepcionJuego(String mensaje) {
        super(mensaje);
    }
}