package juego.interfaz;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

/**
 * Fuente de mapa de bits de 5x7 píxeles para los títulos (mayúsculas, números y algunos signos).
 * Cada "píxel" del glifo se dibuja como un cuadrado de lado "escala", como en una consola de 8 bits.
 */
public final class FuentePixel {

    // Glifos: siete filas de cinco columnas ('#' = píxel encendido)
    private static final Map<Character, String[]> GLIFOS = new HashMap<>();

    static {
        glifo('A', ".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
        glifo('B', "####.", "#...#", "#...#", "####.", "#...#", "#...#", "####.");
        glifo('C', ".###.", "#...#", "#....", "#....", "#....", "#...#", ".###.");
        glifo('D', "####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####.");
        glifo('E', "#####", "#....", "#....", "####.", "#....", "#....", "#####");
        glifo('F', "#####", "#....", "#....", "####.", "#....", "#....", "#....");
        glifo('G', ".###.", "#...#", "#....", "#.###", "#...#", "#...#", ".###.");
        glifo('H', "#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
        glifo('I', ".###.", "..#..", "..#..", "..#..", "..#..", "..#..", ".###.");
        glifo('J', "..###", "...#.", "...#.", "...#.", "...#.", "#..#.", ".##..");
        glifo('K', "#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#");
        glifo('L', "#....", "#....", "#....", "#....", "#....", "#....", "#####");
        glifo('M', "#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#");
        glifo('N', "#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#");
        glifo('O', ".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
        glifo('P', "####.", "#...#", "#...#", "####.", "#....", "#....", "#....");
        glifo('Q', ".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#");
        glifo('R', "####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#");
        glifo('S', ".####", "#....", "#....", ".###.", "....#", "....#", "####.");
        glifo('T', "#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..");
        glifo('U', "#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
        glifo('V', "#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#..");
        glifo('W', "#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#");
        glifo('X', "#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#");
        glifo('Y', "#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#..");
        glifo('Z', "#####", "....#", "...#.", "..#..", ".#...", "#....", "#####");
        glifo('0', ".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###.");
        glifo('1', "..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###.");
        glifo('2', ".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####");
        glifo('3', "####.", "....#", "....#", ".###.", "....#", "....#", "####.");
        glifo('4', "...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#.");
        glifo('5', "#####", "#....", "####.", "....#", "....#", "#...#", ".###.");
        glifo('6', ".###.", "#....", "#....", "####.", "#...#", "#...#", ".###.");
        glifo('7', "#####", "....#", "...#.", "..#..", ".#...", ".#...", ".#...");
        glifo('8', ".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###.");
        glifo('9', ".###.", "#...#", "#...#", ".####", "....#", "....#", ".###.");
        glifo(' ', ".....", ".....", ".....", ".....", ".....", ".....", ".....");
        glifo('!', "..#..", "..#..", "..#..", "..#..", "..#..", ".....", "..#..");
        glifo('¡', "..#..", ".....", "..#..", "..#..", "..#..", "..#..", "..#..");
        glifo('?', ".###.", "#...#", "....#", "...#.", "..#..", ".....", "..#..");
        glifo('.', ".....", ".....", ".....", ".....", ".....", ".##..", ".##..");
        glifo(',', ".....", ".....", ".....", ".....", ".##..", "..#..", ".#...");
        glifo(':', ".....", "..#..", ".....", ".....", ".....", "..#..", ".....");
        glifo('-', ".....", ".....", ".....", "#####", ".....", ".....", ".....");
        glifo('\'', "..#..", "..#..", ".#...", ".....", ".....", ".....", ".....");
    }

    // Sin instancias
    private FuentePixel() {
    }

    // Registra un glifo: siete filas de cinco caracteres
    private static void glifo(char letra, String... filas) {
        GLIFOS.put(letra, filas);
    }

    // Ancho en píxeles de pantalla
    public static int ancho(String texto, int escala) {
        return texto.isEmpty() ? 0 : texto.length() * 6 * escala - escala;
    }

    // Centrado en x. "y" es la fila superior del cuerpo de las letras.
    public static void centrado(Graphics2D g, String texto, int x, int y, int escala,
                                Color arriba, Color abajo, Color sombra) {
        dibujar(g, texto, x - ancho(texto, escala) / 2, y, escala, arriba, abajo, sombra);
    }

    // Dibuja el texto con degradado de dos tonos y sombra desplazada un píxel
    public static void dibujar(Graphics2D g, String texto, int x, int y, int escala,
                               Color arriba, Color abajo, Color sombra) {
        String mayusculas = texto.toUpperCase();
        for (int pasada = 0; pasada < 2; pasada++) {
            int cursor = x;
            for (int i = 0; i < mayusculas.length(); i++) {
                char c = mayusculas.charAt(i);
                char base = quitarAcento(c);
                String[] filas = GLIFOS.get(base);
                if (filas == null) {
                    filas = GLIFOS.get(' ');
                }
                for (int f = 0; f < 7; f++) {
                    for (int col = 0; col < 5; col++) {
                        if (filas[f].charAt(col) == '#') {
                            pixel(g, pasada, cursor + col * escala, y + f * escala, escala,
                                    f < 3 ? arriba : abajo, sombra);
                        }
                    }
                }
                if (base != c) {
                    acento(g, pasada, c, cursor, y, escala, arriba, sombra);
                }
                cursor += 6 * escala;
            }
        }
    }

    // Una pasada dibuja la sombra y la otra el color
    private static void pixel(Graphics2D g, int pasada, int px, int py, int escala, Color color, Color sombra) {
        if (pasada == 0) {
            g.setColor(sombra);
            g.fillRect(px + escala, py + escala, escala, escala);
        } else {
            g.setColor(color);
            g.fillRect(px, py, escala, escala);
        }
    }

    private static void acento(Graphics2D g, int pasada, char c, int cursor, int y, int escala,
                               Color color, Color sombra) {
        if (c == 'Ñ') {
            pixel(g, pasada, cursor + 1 * escala, y - 2 * escala, escala, color, sombra);
            pixel(g, pasada, cursor + 2 * escala, y - 3 * escala, escala, color, sombra);
            pixel(g, pasada, cursor + 3 * escala, y - 2 * escala, escala, color, sombra);
            pixel(g, pasada, cursor + 4 * escala, y - 3 * escala, escala, color, sombra);
        } else {
            pixel(g, pasada, cursor + 3 * escala, y - 3 * escala, escala, color, sombra);
            pixel(g, pasada, cursor + 2 * escala, y - 2 * escala, escala, color, sombra);
        }
    }

    private static char quitarAcento(char c) {
        switch (c) {
            case 'Á': return 'A';
            case 'É': return 'E';
            case 'Í': return 'I';
            case 'Ó': return 'O';
            case 'Ú': return 'U';
            case 'Ñ': return 'N';
            default: return c;
        }
    }
}
