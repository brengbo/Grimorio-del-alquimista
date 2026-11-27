package juego.interfaz;

import contratos.Dibujable;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import motor.Entrada;
import ui.Texto;

/**
 * Botón rectangular que se acciona con el click izquierdo.
 */
public class Boton implements Dibujable {

    // Atributos
    private final Rectangle area;
    private String texto;
    private boolean habilitado = true;
    private boolean destacado;
    private boolean encima;
    private boolean pulsado;

    // Constructor
    public Boton(String texto, int x, int y, int ancho, int alto) {
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("dimensiones inválidas");
        }
        this.area = new Rectangle(x, y, ancho, alto);
        setTexto(texto);
    }

    // Propiedades
    public final void setTexto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("el texto del botón no puede estar vacío");
        }
        this.texto = texto;
    }

    public void setHabilitado(boolean habilitado) {
        this.habilitado = habilitado;
    }

    public void setDestacado(boolean destacado) {
        this.destacado = destacado;
    }

    // Lectura del mouse: devuelve true si se hizo click sobre el botón en este cuadro
    public boolean fuePulsado(Entrada entrada) {
        encima = area.contains(entrada.getMouseX(), entrada.getMouseY());
        pulsado = encima && entrada.mouseAbajo();
        return habilitado && encima && entrada.huboClick();
    }

    // Dibujo: botón de piedra con bisel; el destacado es dorado
    @Override
    public void dibujar(Graphics2D g) {
        Color base = destacado ? new Color(222, 164, 48) : new Color(74, 66, 108);
        if (!habilitado) {
            base = new Color(52, 48, 66);
        } else if (encima) {
            base = Estilo.claro(base, 0.2);
        }
        int hundir = (habilitado && encima && pulsado) ? 2 : 0;
        Estilo.bisel(g, area.x, area.y, area.width, area.height, base, hundir > 0);

        Color letra = !habilitado ? new Color(120, 114, 136) : (destacado ? new Color(44, 24, 8) : Estilo.TEXTO);
        if (habilitado && encima && !destacado) {
            Estilo.cursor(g, area.x + 6, area.y + area.height / 2 - 7 + hundir, Estilo.DORADO);
        }
        Texto.centrado(g, texto, area.x + area.width / 2.0, area.y + area.height / 2.0 + 5 + hundir, 13, letra);
    }
}
