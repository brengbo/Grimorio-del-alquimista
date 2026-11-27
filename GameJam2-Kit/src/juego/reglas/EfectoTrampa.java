package juego.reglas;

public class EfectoTrampa implements EfectoSala {
    private final int danoVida;
    private final int drenajeMana;
    private final int bonusConocimiento;
    private final String descripcion;

    public EfectoTrampa(int danoVida, int drenajeMana, int bonusConocimiento, String descripcion) {
        if (danoVida < 0 || drenajeMana < 0 || bonusConocimiento < 0) {
            throw new IllegalArgumentException("Los valores de la trampa no pueden ser negativos.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripcion de la trampa no puede estar vacia.");
        }
        this.danoVida = danoVida;
        this.drenajeMana = drenajeMana;
        this.bonusConocimiento = bonusConocimiento;
        this.descripcion = descripcion.trim();
    }

    @Override
    public String aplicar(Jugador jugador) {
        if (danoVida > 0) jugador.recibirDano(danoVida);
        if (drenajeMana > 0) jugador.consumirManaSeguro(drenajeMana);
        if (bonusConocimiento > 0) jugador.sumarPuntaje(bonusConocimiento);
        return "[Altar - Trampa] " + descripcion;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }
}