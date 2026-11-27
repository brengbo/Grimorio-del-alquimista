package ui;

import contratos.Dibujable;
import contratos.Estadisticas;
import java.awt.Color;
import java.awt.Graphics2D;

public class HudBasico implements Dibujable {

    // Atributos
    private final Estadisticas estadisticas;
    private final int ancho;

    // Constructor
    public HudBasico(Estadisticas estadisticas, int ancho) {
        if (estadisticas == null) {
            throw new IllegalArgumentException("las estadísticas no pueden ser nulas");
        }
        this.estadisticas = estadisticas;
        this.ancho = ancho;
    }

    // Dibujo
    @Override
    public void dibujar(Graphics2D g) {
        Color crema = new Color(240, 232, 208);
        Texto.izquierda(g, "Puntaje: " + estadisticas.getPuntaje(), 40, 29, 18, new Color(248, 200, 72));
        Texto.centrado(g, estadisticas.getMensaje(), ancho / 2.0, 29, 16, new Color(190, 180, 210));
        String derecha = "Vidas: " + estadisticas.getVidas() + "   Nivel: " + estadisticas.getNivel();
        Texto.derecha(g, derecha, ancho - 16, 29, 18, crema);
    }
}
