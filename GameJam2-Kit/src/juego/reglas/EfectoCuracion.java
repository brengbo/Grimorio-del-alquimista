package juego.reglas;

public class EfectoCuracion implements EfectoSala {
    private final int curaVida;
    private final int curaMana;
    private final int bonusPuntos;
    private final String descripcion;

    public EfectoCuracion(int curaVida, int curaMana, int bonusPuntos, String descripcion) {
        if (curaVida < 0 || curaMana < 0 || bonusPuntos < 0) {
            throw new IllegalArgumentException("Los valores de bendicion no pueden ser negativos.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripcion del efecto no puede estar vacia.");
        }
        this.curaVida = curaVida;
        this.curaMana = curaMana;
        this.bonusPuntos = bonusPuntos;
        this.descripcion = descripcion.trim();
    }

    @Override
    public String aplicar(Jugador jugador) {
        if (curaVida > 0) jugador.curar(curaVida);
        if (curaMana > 0) jugador.recuperarMana(curaMana);
        if (bonusPuntos > 0) jugador.sumarPuntaje(bonusPuntos);
        return "[Altar - Bendicion] " + descripcion;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }
}