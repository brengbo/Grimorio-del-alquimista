package juego.interfaz;

import contratos.Actualizable;
import contratos.Dibujable;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import motor.Entrada;
import ui.Texto;

/**
 * Campo de texto de una línea. El kit entrega teclas, no caracteres, así que acepta
 * letras sin tilde, dígitos y espacio (Shift para mayúsculas) y Retroceso para borrar.
 */
public class CampoTexto implements Actualizable, Dibujable {

    // Atributos
    private final Rectangle area;
    private final int maximo;
    private final StringBuilder texto = new StringBuilder();
    private double reloj;

    // Constructor
    public CampoTexto(String inicial, int maximo, int x, int y, int ancho, int alto) {
        if (maximo <= 0) {
            throw new IllegalArgumentException("el máximo debe ser positivo: " + maximo);
        }
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("dimensiones inválidas");
        }
        this.maximo = maximo;
        this.area = new Rectangle(x, y, ancho, alto);
        setTexto(inicial);
    }

    // Contenido
    public String getTexto() {
        return texto.toString();
    }

    public final void setTexto(String nuevo) {
        texto.setLength(0);
        if (nuevo != null) {
            texto.append(nuevo.length() > maximo ? nuevo.substring(0, maximo) : nuevo);
        }
    }

    // Lectura del teclado en este cuadro
    public void procesar(Entrada entrada) {
        boolean mayuscula = entrada.estaPresionada(KeyEvent.VK_SHIFT);
        for (int i = 0; i < 26; i++) {
            if (entrada.fuePresionada(KeyEvent.VK_A + i)) {
                agregar((char) ((mayuscula ? 'A' : 'a') + i));
            }
        }
        for (int i = 0; i < 10; i++) {
            if (entrada.fuePresionada(KeyEvent.VK_0 + i)) {
                agregar((char) ('0' + i));
            }
        }
        if (entrada.fuePresionada(KeyEvent.VK_SPACE)) {
            agregar(' ');
        }
        if (entrada.fuePresionada(KeyEvent.VK_BACK_SPACE) && texto.length() > 0) {
            texto.deleteCharAt(texto.length() - 1);
        }
    }

    // Parpadeo del cursor
    @Override
    public void actualizar(double dt) {
        reloj += dt;
    }

    // Dibujo: ranura hundida con cursor de bloque parpadeante
    @Override
    public void dibujar(Graphics2D g) {
        Estilo.bisel(g, area.x, area.y, area.width, area.height, Estilo.CAMPO, true);
        g.setColor(Estilo.DORADO);
        g.fillRect(area.x + 3, area.y + 3, 2, 2);
        g.fillRect(area.x + area.width - 5, area.y + 3, 2, 2);
        g.fillRect(area.x + 3, area.y + area.height - 5, 2, 2);
        g.fillRect(area.x + area.width - 5, area.y + area.height - 5, 2, 2);

        double baseline = area.y + area.height / 2.0 + 6;
        Texto.izquierda(g, texto.toString(), area.x + 12, baseline, 16, Estilo.TEXTO);
        if (((int) (reloj * 2)) % 2 == 0) {
            int ancho = TextoAjustado.medidas(g, 16).stringWidth(texto.toString());
            g.setColor(Estilo.DORADO);
            g.fillRect(area.x + 13 + ancho, area.y + area.height / 2 - 1, 9, 9);
        }
    }

    // Auxiliar
    private void agregar(char c) {
        if (texto.length() < maximo) {
            texto.append(c);
        }
    }
}
