package juego.interfaz;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Sprites de pixel art definidos como texto. Cada sprite se escribe solo con su mitad izquierda
 * (8 columnas para los de 16x16) y se refleja, así siempre quedan simétricos.
 * Cada letra es un color de la paleta; el punto es transparente.
 */
public final class Sprites {

    // Paleta compartida
    private static final Map<Character, Color> PALETA = new HashMap<>();
    private static final Map<String, BufferedImage> IMAGENES = new HashMap<>();

    static {
        color('k', 16, 10, 24);
        color('w', 248, 244, 232);
        color('f', 226, 210, 170);
        color('F', 168, 148, 120);
        color('y', 255, 226, 96);
        color('g', 248, 184, 48);
        color('G', 176, 112, 24);
        color('o', 240, 120, 40);
        color('r', 216, 56, 56);
        color('R', 128, 24, 48);
        color('p', 150, 90, 226);
        color('P', 88, 50, 150);
        color('b', 72, 128, 240);
        color('B', 40, 64, 152);
        color('c', 112, 228, 244);
        color('C', 48, 144, 176);
        color('n', 104, 208, 104);
        color('N', 44, 124, 70);
        color('e', 26, 76, 52);
        color('s', 248, 204, 156);
        color('S', 200, 140, 104);
        color('t', 176, 120, 72);
        color('T', 104, 64, 40);
        color('l', 204, 204, 220);
        color('m', 138, 138, 164);
        color('d', 76, 76, 100);
        color('x', 42, 38, 62);
        color('v', 70, 160, 190);
        color('h', 255, 255, 255);

        // ---------------- Personajes (16x16) ----------------
        definir("mago",
                ".......k",
                "......kp",
                ".....kpp",
                ".....kpy",
                "....kppp",
                "...kgggg",
                "..kPPPPP",
                "...kssss",
                "...kssks",
                "...kssss",
                "..kkwwww",
                ".kbbwwww",
                ".kbbbwww",
                ".kbgbbww",
                ".kbbbbbb",
                ".kkkkkkk");
        definir("slime",
                "........",
                "........",
                "........",
                "......kk",
                "....kknn",
                "...knnnn",
                "..knnnnn",
                "..knwknn",
                ".knnwknn",
                ".knnnnnn",
                ".knnnnnn",
                ".kNnnnnn",
                ".kNNnnnn",
                "..kNNNNN",
                "...kkkkk",
                "........");
        definir("calavera",
                "........",
                "....kkkk",
                "...kwwww",
                "..kwwwww",
                "..kwwwww",
                "..kwkkww",
                "..kwkkkw",
                "..kwkkkw",
                "..kfwwww",
                "...kfwkw",
                "....kwww",
                "....kfkw",
                "....kkkk",
                "........",
                "........",
                "........");
        definir("murcielago",
                "........",
                "........",
                "kk....k.",
                "kPk..kPk",
                "kPPkkPPk",
                "kPPPPPPk",
                "kPPPPPPP",
                ".kPPPrPP",
                "..kPPPPP",
                "...kPPwP",
                "....kPPk",
                ".....kkP",
                "........",
                "........",
                "........",
                "........");
        definir("fantasma",
                "........",
                "....kkkk",
                "...kllll",
                "..klllll",
                "..klllll",
                "..klkkll",
                "..klkkll",
                "..klllll",
                "..kllkkl",
                "..klllll",
                "..klllll",
                "..kllllk",
                "..kllkll",
                "..kkk.kk",
                "........",
                "........");

        // ---------------- Lugares del mapa (16x16) ----------------
        definir("torre",
                "........",
                "..k.k.k.",
                "..kkkkkk",
                "..kmmmmm",
                "..kmmmmm",
                "..kmddmm",
                "..kmddmm",
                "..kmmmmm",
                "..kmmmmm",
                "..kmmmmm",
                "..kmmkkk",
                "..kmmkdd",
                "..kmmkdd",
                "..kmmkdd",
                "..kkkkkk",
                "........");
        definir("bosque",
                "........",
                ".......k",
                "......kN",
                ".....kNN",
                "....kNNn",
                ".....kNN",
                "....kNNn",
                "...kNNNn",
                "..kNNNnn",
                "...kNNNn",
                "..kNNNnn",
                ".kNNNnnn",
                ".kkkkTTk",
                ".....kTT",
                ".....kTT",
                "........");
        definir("pantano",
                "........",
                "........",
                "........",
                ".....k.k",
                ".....kNk",
                "....k.Nk",
                "....kkNk",
                "..kkvvvv",
                ".kvvccvv",
                "kvvvvvvC",
                "kvvcccvC",
                "kvvvvvCC",
                ".kvvvCCC",
                "..kkCCCC",
                "........",
                "........");
        definir("cripta",
                "........",
                "....kkkk",
                "...kmmmm",
                "..kmmllm",
                "..kmmllm",
                "..kmlllm",
                "..kmmllm",
                "..kmmllm",
                "..kmmllm",
                "..kmmmmm",
                "..kmmmmm",
                ".kkkkkkk",
                ".kdddddd",
                ".kkkkkkk",
                "........",
                "........");
        definir("niebla",
                "........",
                "........",
                "........",
                "....kkkk",
                "..kkllll",
                ".kllwwww",
                ".klwwwww",
                "kllwwwww",
                "klwwwwww",
                "kllwwwww",
                ".kllllll",
                "..kkkkkk",
                "........",
                "........",
                "........",
                "........");
        definir("astral",
                ".......y",
                "......yh",
                ".......y",
                "..k.k.k.",
                "..kkkkkk",
                "..kPPPPP",
                "..kPppPP",
                "..kPppPP",
                "..kPPPPP",
                "..kPPPPP",
                "..kPPPPP",
                "..kPPkkk",
                "..kPPkpp",
                "..kPPkpp",
                "..kkkkkk",
                "........");
        definir("santuario",
                "........",
                ".......k",
                "......kg",
                ".....kgg",
                "....kggg",
                "...kkkkk",
                "..kffffk",
                "...kffff",
                "...kfyyy",
                "...kffyk",
                "...kffyk",
                "...kfkkk",
                "..kfffff",
                ".kkkkkkk",
                "........",
                "........");

        // ---------------- Objetos y símbolos ----------------
        definir("trofeo",
                "........",
                "kkkkkkkk",
                "kgyyyyyy",
                "kgyyhyyy",
                "kgkyyyyy",
                ".kkgyyyy",
                "...kgyyy",
                "....kgyy",
                ".....kgg",
                ".....kgg",
                "....kkGG",
                "...kgggg",
                "...kGGGG",
                "..kkkkkk",
                "........",
                "........");
        definir("corazon",
                ".kk.",
                "krrr",
                "krwr",
                "krrr",
                ".krr",
                "..kr",
                "...k",
                "....");
        definir("cristal",
                "...k",
                "..kc",
                ".kcw",
                "kccw",
                "kccc",
                ".kcc",
                "..kc",
                "...k");
        definir("estrella",
                "...y",
                "...y",
                "yyyy",
                ".yyy",
                "..yy",
                "..yy",
                ".yy.",
                ".y..");
    }

    // Sin instancias
    private Sprites() {
    }

    private static void color(char letra, int r, int g, int b) {
        PALETA.put(letra, new Color(r, g, b));
    }

    // Arma la imagen reflejando la mitad izquierda
    private static void definir(String nombre, String... mitad) {
        int altoSprite = mitad.length;
        int mitadAncho = mitad[0].length();
        int anchoSprite = mitadAncho * 2;
        BufferedImage imagen = new BufferedImage(anchoSprite, altoSprite, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < altoSprite; y++) {
            if (mitad[y].length() != mitadAncho) {
                throw new IllegalStateException("Fila de ancho distinto en el sprite " + nombre + ", fila " + y);
            }
            for (int x = 0; x < mitadAncho; x++) {
                Color c = PALETA.get(mitad[y].charAt(x));
                if (c != null) {
                    imagen.setRGB(x, y, c.getRGB());
                    imagen.setRGB(anchoSprite - 1 - x, y, c.getRGB());
                }
            }
        }
        IMAGENES.put(nombre, imagen);
    }

    // Dibuja el sprite con la esquina superior izquierda en (x, y) y cada píxel de lado "escala"
    public static void dibujar(Graphics2D g, String nombre, int x, int y, int escala) {
        BufferedImage imagen = IMAGENES.get(nombre);
        if (imagen == null) {
            return;
        }
        g.drawImage(imagen, x, y, imagen.getWidth() * escala, imagen.getHeight() * escala, null);
    }

    public static int tamanio(String nombre, int escala) {
        BufferedImage imagen = IMAGENES.get(nombre);
        return imagen == null ? 0 : imagen.getWidth() * escala;
    }

    // Criatura según el nombre generado (siempre la misma para el mismo nombre)
    public static String criaturaPara(String nombre) {
        String[] opciones = {"slime", "calavera", "murcielago", "fantasma"};
        int indice = Math.abs(nombre.hashCode()) % opciones.length;
        return opciones[indice];
    }

    // Icono de una sala según su nombre
    public static String lugarPara(String sala) {
        String s = sala.toLowerCase();
        if (s.contains("bosque")) {
            return "bosque";
        }
        if (s.contains("pantano")) {
            return "pantano";
        }
        if (s.contains("cripta")) {
            return "cripta";
        }
        if (s.contains("niebla")) {
            return "niebla";
        }
        if (s.contains("astral")) {
            return "astral";
        }
        if (s.contains("santuario")) {
            return "santuario";
        }
        return "torre";
    }
}
