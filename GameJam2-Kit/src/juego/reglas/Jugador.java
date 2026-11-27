package juego.reglas;

public class Jugador extends Entidad {
    private int mana;
    private int manaMaximo;
    private int puntaje;
    private int criaturasDerrotadas;

    public Jugador(String nombre, int vidaMaxima, int manaMaximo) {
        super(nombre, vidaMaxima);
        if (manaMaximo <= 0) {
            throw new IllegalArgumentException("El mana maximo debe ser mayor que cero.");
        }
        this.manaMaximo = manaMaximo;
        this.mana = manaMaximo;
        this.puntaje = 0;
        this.criaturasDerrotadas = 0;
    }

    public int getMana() {
        return mana;
    }

    public int getManaMaximo() {
        return manaMaximo;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getCriaturasDerrotadas() {
        return criaturasDerrotadas;
    }

    public void gastarMana(int costo) throws ExcepcionJuego {
        if (costo < 0) {
            throw new IllegalArgumentException("El costo de mana no puede ser negativo.");
        }
        if (mana < costo) {
            throw new ExcepcionJuego("Mana insuficiente: necesitas " + costo + " y tienes " + mana + ".");
        }
        mana -= costo;
    }

    public void consumirManaSeguro(int cantidad) {
        if (cantidad < 0) return;
        mana = Math.max(0, mana - cantidad);
    }

    public void recuperarMana(int cantidad) {
        if (cantidad < 0) return;
        mana = Math.min(manaMaximo, mana + cantidad);
    }

    public void sumarPuntaje(int puntos) {
        if (puntos > 0) {
            puntaje += puntos;
        }
    }

    public void registrarVictoriaCombate() {
        criaturasDerrotadas++;
    }

    @Override
    public String ejecutarTurno(EstadoPartida partida) {
        int dano = partida.consumirDanoPendiente();
        Criatura objetivo = partida.getCriaturaActual();
        if (objetivo == null || !objetivo.estaViva()) {
            return getNombre() + " canaliza el grimorio en calma.";
        }
        objetivo.recibirDano(dano);
        String msg = getNombre() + " impacta a " + objetivo.getNombre() + " por " + dano + " de dano.";
        if (!objetivo.estaViva()) {
            sumarPuntaje(objetivo.getRecompensaPuntos());
            registrarVictoriaCombate();
            msg += " ¡" + objetivo.getNombre() + " fue derrotado (+" + objetivo.getRecompensaPuntos() + " pts)!";
        }
        return msg;
    }

    @Override
    public String describirEstado() {
        return getNombre() + " | HP: " + getVida() + "/" + getVidaMaxima()
             + " | Mana: " + mana + "/" + manaMaximo + " | Pts: " + puntaje;
    }
}