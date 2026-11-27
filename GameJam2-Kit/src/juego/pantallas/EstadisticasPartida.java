package juego.pantallas;

import contratos.Estadisticas;
import juego.reglas.EstadoPartida;

/**
 * Adapta una partida a las estadísticas que muestra el HudBasico del kit:
 * "Vidas" son los puntos de vida y "Nivel" las salas visitadas.
 */
public class EstadisticasPartida implements Estadisticas {

    // Atributos
    private final EstadoPartida partida;

    // Constructor
    public EstadisticasPartida(EstadoPartida partida) {
        if (partida == null) {
            throw new IllegalArgumentException("la partida no puede ser nula");
        }
        this.partida = partida;
    }

    // Estadisticas
    @Override
    public int getPuntaje() {
        return partida.getJugador().getPuntaje();
    }

    @Override
    public int getVidas() {
        return partida.getJugador().getVida();
    }

    @Override
    public int getNivel() {
        return partida.getSalasVisitadas();
    }

    @Override
    public String getMensaje() {
        return "Sala: " + partida.getSalaActual();
    }
}
