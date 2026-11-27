package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

public final class Texto {

    // Sin instancias
    private Texto() {
    }

    // Alineado a la izquierda
    public static void izquierda(Graphics2D g, String texto, double x, double y, int tamanio, Color color) {
        preparar(g, tamanio, color);
        dibujar(g, texto, (float) x, (float) y, color);
    }

    // Centrado en x
    public static void centrado(Graphics2D g, String texto, double x, double y, int tamanio, Color color) {
        preparar(g, tamanio, color);
        FontMetrics medidas = g.getFontMetrics();
        dibujar(g, texto, (float) (x - medidas.stringWidth(texto) / 2.0), (float) y, color);
    }

    // Alineado a la derecha
    public static void derecha(Graphics2D g, String texto, double x, double y, int tamanio, Color color) {
        preparar(g, tamanio, color);
        FontMetrics medidas = g.getFontMetrics();
        dibujar(g, texto, (float) (x - medidas.stringWidth(texto)), (float) y, color);
    }

    // Fuente única del juego: monoespaciada y en negrita, de aspecto cuadrado (sirve para medir el texto)
    public static Font fuente(int tamanio) {
        return new Font(Font.MONOSPACED, Font.BOLD, tamanio);
    }

    // Fuente y color
    private static void preparar(Graphics2D g, int tamanio, Color color) {
        g.setFont(fuente(tamanio));
        g.setColor(color);
    }

    // Los textos claros llevan una sombra de un píxel, como en los juegos de 8 bits
    private static void dibujar(Graphics2D g, String texto, float x, float y, Color color) {
        int brillo = (color.getRed() * 3 + color.getGreen() * 6 + color.getBlue()) / 10;
        if (brillo > 130) {
            g.setColor(new Color(10, 6, 20, 230));
            g.drawString(texto, Math.round(x) + 1, Math.round(y) + 1);
            g.setColor(color);
        }
        g.drawString(texto, Math.round(x), Math.round(y));
    }
}
