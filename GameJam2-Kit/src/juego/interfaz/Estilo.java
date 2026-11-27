package juego.interfaz;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;
import ui.Texto;

/**
 * Estilo visual común: fantasía medieval en pixel art de 8 bits.
 * Paleta oscura de mazmorra, marcos de piedra con remaches, fondos nocturnos y antorchas.
 */
public final class Estilo {

    // Paleta
    public static final Color NEGRO = new Color(12, 8, 20);
    public static final Color FONDO = new Color(16, 12, 30);
    public static final Color PANEL = new Color(36, 31, 56);
    public static final Color CAMPO = new Color(20, 16, 34);
    public static final Color DORADO = new Color(248, 200, 72);
    public static final Color TEXTO = new Color(240, 232, 208);
    public static final Color TEXTO_SUAVE = new Color(176, 166, 198);
    public static final Color BORDE = new Color(124, 106, 160);
    public static final Color EXITO = new Color(112, 220, 124);
    public static final Color PELIGRO = new Color(236, 88, 88);
    public static final Color AVISO = new Color(255, 170, 84);
    public static final Color VIOLETA = new Color(176, 104, 240);
    public static final Color CELESTE = new Color(110, 220, 245);

    // Texturas guardadas para no regenerarlas en cada cuadro
    private static final Paint LADRILLOS_PANEL = ladrillos(new Color(36, 31, 56), new Color(26, 22, 42),
            new Color(46, 40, 68), 11);
    private static final Paint LADRILLOS_MURO = ladrillos(new Color(24, 20, 40), new Color(16, 12, 28),
            new Color(30, 26, 48), 23);

    // Estrellas del cielo: posiciones fijas
    private static final int ESTRELLAS = 90;
    private static final int[] ESTRELLA_X = new int[ESTRELLAS];
    private static final int[] ESTRELLA_Y = new int[ESTRELLAS];

    static {
        Random azar = new Random(7);
        for (int i = 0; i < ESTRELLAS; i++) {
            ESTRELLA_X[i] = azar.nextInt(1120);
            ESTRELLA_Y[i] = azar.nextInt(560);
        }
    }

    // Sin instancias
    private Estilo() {
    }

    // ---------------------------------------------------------------- utilidades

    // Desactiva el suavizado para que todo se vea en píxeles nítidos
    public static void modoPixel(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setStroke(new java.awt.BasicStroke(1f));
    }

    // Segundos desde el arranque: sirve para las animaciones
    public static double tiempo() {
        return System.nanoTime() / 1e9;
    }

    public static Color oscuro(Color c, double factor) {
        return new Color((int) (c.getRed() * factor), (int) (c.getGreen() * factor), (int) (c.getBlue() * factor));
    }

    public static Color claro(Color c, double mezcla) {
        return new Color((int) (c.getRed() + (255 - c.getRed()) * mezcla),
                (int) (c.getGreen() + (255 - c.getGreen()) * mezcla),
                (int) (c.getBlue() + (255 - c.getBlue()) * mezcla));
    }

    // Textura de ladrillos de 32x16 que se repite
    private static Paint ladrillos(Color base, Color junta, Color luz, long semilla) {
        BufferedImage tile = new BufferedImage(32, 16, BufferedImage.TYPE_INT_RGB);
        Random azar = new Random(semilla);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 32; x++) {
                int fila = y / 8;
                int desfase = fila == 0 ? 0 : 16;
                int bx = (x + desfase) % 32 % 16;
                int by = y % 8;
                Color c = base;
                if (by == 0 || bx == 0) {
                    c = junta;
                } else if (by == 1 || bx == 1) {
                    c = luz;
                } else if (azar.nextInt(14) == 0) {
                    c = azar.nextBoolean() ? luz : junta;
                }
                tile.setRGB(x, y, c.getRGB());
            }
        }
        return new TexturePaint(tile, new Rectangle(0, 0, 32, 16));
    }

    // ---------------------------------------------------------------- formas

    // Rectángulo con bisel: luz arriba y a la izquierda, sombra abajo y a la derecha
    public static void bisel(Graphics2D g, int x, int y, int ancho, int alto, Color base, boolean hundido) {
        g.setColor(NEGRO);
        g.fillRect(x, y, ancho, alto);
        g.setColor(base);
        g.fillRect(x + 1, y + 1, ancho - 2, alto - 2);
        Color luz = claro(base, 0.35);
        Color sombra = oscuro(base, 0.55);
        g.setColor(hundido ? sombra : luz);
        g.fillRect(x + 1, y + 1, ancho - 2, 2);
        g.fillRect(x + 1, y + 1, 2, alto - 2);
        g.setColor(hundido ? luz : sombra);
        g.fillRect(x + 1, y + alto - 3, ancho - 2, 2);
        g.fillRect(x + ancho - 3, y + 1, 2, alto - 2);
    }

    // Panel de piedra con borde doble, remaches en las esquinas y título
    public static void marco(Graphics2D g, int x, int y, int ancho, int alto, String titulo, Color borde) {
        marcoSobre(g, x, y, ancho, alto, borde, LADRILLOS_PANEL);
        if (titulo != null) {
            Texto.izquierda(g, titulo, x + 16, y + 21, 13, DORADO);
            g.setColor(oscuro(borde, 0.45));
            g.fillRect(x + 8, y + 27, ancho - 16, 1);
            g.setColor(oscuro(borde, 0.75));
            g.fillRect(x + 8, y + 28, ancho - 16, 1);
        }
    }

    private static void marcoSobre(Graphics2D g, int x, int y, int ancho, int alto, Color borde, Paint relleno) {
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRect(x + 4, y + 4, ancho, alto);
        g.setColor(NEGRO);
        g.fillRect(x, y, ancho, alto);
        g.setColor(oscuro(borde, 0.55));
        g.fillRect(x + 1, y + 1, ancho - 2, alto - 2);
        g.setColor(borde);
        g.fillRect(x + 2, y + 2, ancho - 4, alto - 4);
        g.setColor(oscuro(borde, 0.4));
        g.fillRect(x + 4, y + 4, ancho - 8, alto - 8);
        g.setPaint(relleno);
        g.fillRect(x + 5, y + 5, ancho - 10, alto - 10);
        // luz suave en el borde superior interno
        g.setColor(new Color(255, 255, 255, 14));
        g.fillRect(x + 5, y + 5, ancho - 10, 2);
        // remaches
        remache(g, x, y, borde);
        remache(g, x + ancho - 8, y, borde);
        remache(g, x, y + alto - 8, borde);
        remache(g, x + ancho - 8, y + alto - 8, borde);
    }

    private static void remache(Graphics2D g, int x, int y, Color borde) {
        g.setColor(NEGRO);
        g.fillRect(x, y, 8, 8);
        g.setColor(claro(borde, 0.25));
        g.fillRect(x + 1, y + 1, 6, 6);
        g.setColor(oscuro(borde, 0.6));
        g.fillRect(x + 4, y + 4, 3, 3);
        g.setColor(Color.WHITE);
        g.fillRect(x + 2, y + 2, 2, 2);
    }

    // Barra de vida o mana en segmentos, con etiqueta centrada
    public static void barra(Graphics2D g, int x, int y, int ancho, int alto, int valor, int maximo,
                             Color relleno, String etiqueta) {
        g.setColor(NEGRO);
        g.fillRect(x, y, ancho, alto);
        g.setColor(oscuro(relleno, 0.22));
        g.fillRect(x + 2, y + 2, ancho - 4, alto - 4);
        int interior = ancho - 4;
        int lleno = maximo <= 0 ? 0 : (int) Math.round(interior * Math.max(0, Math.min(valor, maximo)) / (double) maximo);
        if (lleno > 0) {
            g.setColor(relleno);
            g.fillRect(x + 2, y + 2, lleno, alto - 4);
            g.setColor(claro(relleno, 0.45));
            g.fillRect(x + 2, y + 2, lleno, 3);
            g.setColor(oscuro(relleno, 0.65));
            g.fillRect(x + 2, y + alto - 5, lleno, 3);
        }
        // separadores de segmentos
        g.setColor(new Color(0, 0, 0, 120));
        for (int sx = x + 2 + 10; sx < x + 2 + interior; sx += 10) {
            g.fillRect(sx, y + 2, 1, alto - 4);
        }
        g.setColor(oscuro(BORDE, 0.9));
        g.fillRect(x, y, ancho, 1);
        g.fillRect(x, y + alto - 1, ancho, 1);
        Texto.centrado(g, etiqueta, x + ancho / 2.0, y + alto / 2.0 + 5, 13, Color.WHITE);
    }

    // Cursor de selección: triángulo apuntando a la derecha
    public static void cursor(Graphics2D g, int x, int y, Color color) {
        for (int pasada = 0; pasada < 2; pasada++) {
            g.setColor(pasada == 0 ? NEGRO : color);
            int desplazamiento = pasada == 0 ? 1 : 0;
            for (int i = 0; i < 7; i++) {
                int ancho = (i < 4 ? i + 1 : 7 - i) * 2;
                g.fillRect(x + desplazamiento, y + i * 2 + desplazamiento, ancho, 2);
            }
        }
    }

    // ---------------------------------------------------------------- fondos

    // Muro de mazmorra para las pantallas de juego
    public static void fondoMuro(Graphics2D g, int ancho, int alto) {
        g.setPaint(LADRILLOS_MURO);
        g.fillRect(0, 0, ancho, alto);
    }

    // Cielo nocturno por franjas, estrellas que titilan, luna y castillo
    public static void fondoNoche(Graphics2D g, int ancho, int alto) {
        fondoNoche(g, ancho, alto, true);
    }

    public static void fondoNoche(Graphics2D g, int ancho, int alto, boolean conLuna) {
        Color[] franjas = {
            new Color(8, 6, 24), new Color(12, 8, 32), new Color(16, 10, 40), new Color(22, 12, 48),
            new Color(28, 14, 56), new Color(36, 16, 64), new Color(46, 20, 72), new Color(58, 24, 78)
        };
        int altoFranja = alto / franjas.length + 1;
        for (int i = 0; i < franjas.length; i++) {
            g.setColor(franjas[i]);
            g.fillRect(0, i * altoFranja, ancho, altoFranja);
        }

        double t = tiempo();
        for (int i = 0; i < ESTRELLAS; i++) {
            int fase = (int) (t * 1.6 + i * 0.7) % 6;
            if (fase == 0) {
                continue;
            }
            int sx = ESTRELLA_X[i] * ancho / 1120;
            int sy = ESTRELLA_Y[i] * alto / 740;
            g.setColor(i % 5 == 0 ? new Color(255, 236, 160) : new Color(200, 200, 240));
            g.fillRect(sx, sy, 2, 2);
            if (i % 9 == 0 && fase > 2) {
                g.fillRect(sx - 2, sy, 2, 2);
                g.fillRect(sx + 2, sy, 2, 2);
                g.fillRect(sx, sy - 2, 2, 2);
                g.fillRect(sx, sy + 2, 2, 2);
            }
        }

        // luna
        if (conLuna) {
            luna(g, ancho);
        }

        castillo(g, ancho, alto);
    }

    private static void luna(Graphics2D g, int ancho) {
        int lx = ancho - 150;
        int ly = 18;
        g.setColor(new Color(252, 240, 196));
        int[] mitad = {6, 10, 12, 14, 14, 14, 14, 14, 12, 10, 6};
        for (int i = 0; i < mitad.length; i++) {
            g.fillRect(lx + 30 - mitad[i] * 2, ly + i * 4 + 4, mitad[i] * 4, 4);
        }
        g.setColor(new Color(214, 200, 160));
        g.fillRect(lx + 16, ly + 16, 8, 8);
        g.fillRect(lx + 36, ly + 28, 12, 8);
        g.fillRect(lx + 20, ly + 34, 4, 4);
    }

    // Silueta de castillo en el borde inferior, con ventanas encendidas
    private static void castillo(Graphics2D g, int ancho, int alto) {
        int base = alto - 44;
        Color silueta = new Color(8, 5, 18);
        int[][] torres = {{30, 40, 70}, {120, 50, 40}, {260, 36, 86}, {420, 60, 50}, {600, 44, 90},
                          {760, 56, 46}, {900, 40, 80}, {1030, 50, 56}};
        for (int[] torre : torres) {
            int tx = torre[0] * ancho / 1120;
            int th = torre[2];
            g.setColor(silueta);
            g.fillRect(tx, base - th + 44, torre[1], th);
            for (int ax = tx; ax < tx + torre[1]; ax += 12) {
                g.fillRect(ax, base - th + 36, 8, 10);
            }
            int fase = (int) (tiempo() * 2 + tx) % 7;
            if (fase != 0) {
                g.setColor(new Color(255, 200, 80));
                g.fillRect(tx + torre[1] / 2 - 2, base - th + 60, 4, 8);
            }
        }
        g.setColor(silueta);
        g.fillRect(0, base + 20, ancho, alto - base);
    }

    // Antorcha animada. (x, y) es la esquina superior izquierda de un espacio de 12x30 píxeles base.
    public static void antorcha(Graphics2D g, int x, int y, int escala) {
        int cuadro = (int) (tiempo() * 9 + x) % 3;
        // resplandor
        g.setColor(new Color(255, 150, 40, 14));
        g.fillRect(x - 8 * escala, y + 2 * escala, 28 * escala, 14 * escala);
        g.fillRect(x - 2 * escala, y - 6 * escala, 16 * escala, 30 * escala);
        // mango y soporte
        g.setColor(NEGRO);
        g.fillRect(x + 3 * escala, y + 12 * escala, 6 * escala, 18 * escala);
        g.setColor(new Color(120, 76, 44));
        g.fillRect(x + 4 * escala, y + 13 * escala, 4 * escala, 16 * escala);
        g.setColor(new Color(176, 120, 72));
        g.fillRect(x + 4 * escala, y + 13 * escala, escala, 16 * escala);
        g.setColor(NEGRO);
        g.fillRect(x + 1 * escala, y + 10 * escala, 10 * escala, 4 * escala);
        g.setColor(new Color(150, 150, 170));
        g.fillRect(x + 2 * escala, y + 11 * escala, 8 * escala, 2 * escala);
        // llama
        int alta = cuadro == 1 ? 1 : 0;
        g.setColor(new Color(200, 40, 30));
        g.fillRect(x + 2 * escala, y + (4 - alta) * escala, 8 * escala, (6 + alta) * escala);
        g.fillRect(x + 4 * escala, y + (1 - alta) * escala, 4 * escala, (4 + alta) * escala);
        g.setColor(new Color(255, 140, 30));
        g.fillRect(x + 3 * escala, y + (5 - alta) * escala, 6 * escala, (5 + alta) * escala);
        g.fillRect(x + 5 * escala, y + (2 - alta) * escala, 2 * escala, (4 + alta) * escala);
        g.setColor(new Color(255, 230, 100));
        g.fillRect(x + 4 * escala, y + 6 * escala, 4 * escala, 4 * escala);
        if (cuadro == 2) {
            g.setColor(new Color(255, 200, 80));
            g.fillRect(x + 9 * escala, y - 2 * escala, escala, escala);
        }
    }

    // Líneas de barrido muy suaves, como en un monitor antiguo
    public static void escaneo(Graphics2D g, int ancho, int alto) {
        g.setColor(new Color(0, 0, 0, 26));
        for (int y = 0; y < alto; y += 3) {
            g.fillRect(0, y, ancho, 1);
        }
    }
}
