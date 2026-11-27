package persistencia;

public class RegistroRanking implements Comparable<RegistroRanking> {
    private final String jugador;
    private final int puntaje;

    public RegistroRanking(String jugador, int puntaje) {
        if (jugador == null || jugador.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacio.");
        }
        if (puntaje < 0) {
            throw new IllegalArgumentException("El puntaje no puede ser negativo.");
        }
        this.jugador = jugador.trim().replace(";", "");
        this.puntaje = puntaje;
    }

    public String getJugador() {
        return jugador;
    }

    public int getPuntaje() {
        return puntaje;
    }

    // Orden descendente por puntaje; en empate, orden alfabetico por jugador
    @Override
    public int compareTo(RegistroRanking otro) {
        int cmp = Integer.compare(otro.puntaje, this.puntaje);
        if (cmp != 0) return cmp;
        return this.jugador.compareToIgnoreCase(otro.jugador);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegistroRanking)) return false;
        RegistroRanking that = (RegistroRanking) o;
        return puntaje == that.puntaje && jugador.equalsIgnoreCase(that.jugador);
    }

    @Override
    public int hashCode() {
        return 31 * jugador.toLowerCase().hashCode() + puntaje;
    }

    @Override
    public String toString() {
        return jugador + " - " + puntaje + " pts";
    }
}