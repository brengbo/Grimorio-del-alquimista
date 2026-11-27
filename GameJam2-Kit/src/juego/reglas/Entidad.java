package juego.reglas;

public abstract class Entidad {
    private String nombre;
    private int vida;
    private int vidaMaxima;

    public Entidad(String nombre, int vidaMaxima) {
        setNombre(nombre);
        if (vidaMaxima <= 0) {
            throw new IllegalArgumentException("La vida maxima debe ser mayor que cero.");
        }
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la entidad no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public boolean estaViva() {
        return vida > 0;
    }

    public void recibirDano(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("El dano no puede ser negativo.");
        }
        this.vida = Math.max(0, this.vida - cantidad);
    }

    public void curar(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La curacion no puede ser negativa.");
        }
        this.vida = Math.min(this.vidaMaxima, this.vida + cantidad);
    }

    public abstract String ejecutarTurno(EstadoPartida partida);

    public abstract String describirEstado();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entidad)) return false;
        Entidad otra = (Entidad) o;
        return this.nombre.equalsIgnoreCase(otra.nombre);
    }

    @Override
    public int hashCode() {
        return nombre.toLowerCase().hashCode();
    }
}