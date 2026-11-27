package juego.reglas;

public class Criatura extends Entidad {
    private int ataque;
    private int recompensaPuntos;

    public Criatura(String nombre, int vidaMaxima, int ataque, int recompensaPuntos) {
        super(nombre, vidaMaxima);
        if (ataque <= 0) {
            throw new IllegalArgumentException("El ataque de la criatura debe ser mayor a cero.");
        }
        if (recompensaPuntos < 0) {
            throw new IllegalArgumentException("La recompensa no puede ser negativa.");
        }
        this.ataque = ataque;
        this.recompensaPuntos = recompensaPuntos;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getRecompensaPuntos() {
        return recompensaPuntos;
    }

    @Override
    public String ejecutarTurno(EstadoPartida partida) {
        if (!estaViva()) {
            return getNombre() + " ya se disipo en cenizas.";
        }
        Jugador jugador = partida.getJugador();
        jugador.recibirDano(ataque);
        return getNombre() + " contraataca y causa " + ataque + " de dano a " + jugador.getNombre() + ".";
    }

    @Override
    public String describirEstado() {
        return getNombre() + " [HP: " + getVida() + "/" + getVidaMaxima() + " | ATQ: " + ataque + "]";
    }
}