package juego.interfaz;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import ui.Texto;

/**
 * Corta un texto en renglones que caben en un ancho dado.
 * Usa la misma fuente que ui.Texto para que las medidas coincidan con lo que se dibuja.
 */
public final class TextoAjustado {

    // Sin instancias
    private TextoAjustado() {
    }

    // Fuente que usa ui.Texto
    public static FontMetrics medidas(Graphics2D g, int tamanio) {
        return g.getFontMetrics(Texto.fuente(tamanio));
    }

    // Agrega a destino los renglones de texto (palabras separadas por espacio)
    public static void ajustar(FontMetrics medidas, String texto, int ancho, Lista<String> destino) {
        StringBuilder linea = new StringBuilder();
        int posicion = 0;
        while (posicion < texto.length()) {
            int espacio = texto.indexOf(' ', posicion);
            String palabra = espacio < 0 ? texto.substring(posicion) : texto.substring(posicion, espacio);
            posicion = espacio < 0 ? texto.length() : espacio + 1;
            if (palabra.isEmpty()) {
                continue;
            }

            String candidata = linea.length() == 0 ? palabra : linea + " " + palabra;
            if (medidas.stringWidth(candidata) <= ancho) {
                linea = new StringBuilder(candidata);
                continue;
            }
            if (linea.length() > 0) {
                destino.agregar(linea.toString());
                linea = new StringBuilder();
            }
            // Palabra más ancha que el renglón: se parte por caracteres
            palabra = partirPalabraLarga(medidas, palabra, ancho, destino);
            linea = new StringBuilder(palabra);
        }
        destino.agregar(linea.toString());
    }

    // Dibuja el texto ajustado y devuelve la y siguiente
    public static int dibujar(Graphics2D g, String texto, int x, int y, int ancho, int tamanio,
                              int interlineado, Color color) {
        Lista<String> renglones = new ListaEnlazada<>();
        ajustar(medidas(g, tamanio), texto, ancho, renglones);
        int actual = y;
        for (String renglon : renglones) {
            Texto.izquierda(g, renglon, x, actual, tamanio, color);
            actual += interlineado;
        }
        return actual;
    }

    // Deja en destino los trozos completos y devuelve el resto que sí cabe
    private static String partirPalabraLarga(FontMetrics medidas, String palabra, int ancho, Lista<String> destino) {
        String resto = palabra;
        while (medidas.stringWidth(resto) > ancho && resto.length() > 1) {
            int corte = 1;
            while (corte < resto.length() && medidas.stringWidth(resto.substring(0, corte + 1)) <= ancho) {
                corte++;
            }
            destino.agregar(resto.substring(0, corte));
            resto = resto.substring(corte);
        }
        return resto;
    }
}
