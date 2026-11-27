package juego.pantallas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import juego.interfaz.Boton;
import juego.interfaz.Estilo;
import juego.interfaz.FuentePixel;
import juego.interfaz.Sprites;
import juego.reglas.EstadoPartida;
import juego.reglas.Jugador;
import juego.reglas.Sesion;
import motor.Entrada;
import motor.Escena;
import persistencia.RegistroRanking;
import ui.Texto;

public class EscenaFin extends Escena {

    // Constantes
    private static final int FILAS_RANKING = 12;

    // Atributos
    private final Sesion sesion;
    private final EstadoPartida partida;
    private final Boton botonReintentar = new Boton("Jugar de Nuevo", 330, 620, 200, 44);
    private final Boton botonMenu = new Boton("Volver al Menú", 590, 620, 200, 44);
    private Lista<RegistroRanking> ranking = new ListaEnlazada<>();
    private RegistroRanking propio;
    private boolean saliendo;

    // Constructor
    public EscenaFin(Sesion sesion, EstadoPartida partida) {
        if (sesion == null || partida == null) {
            throw new IllegalArgumentException("la sesión y la partida son obligatorias");
        }
        this.sesion = sesion;
        this.partida = partida;
        botonReintentar.setDestacado(true);
    }

    // Entrada a la escena
    @Override
    public void alEntrar() {
        ranking = sesion.getRanking().inOrdenIterativo();
        Jugador jugador = partida.getJugador();
        propio = new RegistroRanking(jugador.getNombre(), jugador.getPuntaje());
    }

    // Actualización
    @Override
    public void actualizar(double dt) {
        if (saliendo) {
            return;
        }
        Entrada entrada = getEntrada();
        boolean reintentar = botonReintentar.fuePulsado(entrada);
        boolean menu = botonMenu.fuePulsado(entrada);

        if (reintentar || entrada.fuePresionada(KeyEvent.VK_ENTER)) {
            saliendo = true;
            EstadoPartida nueva = new EstadoPartida(sesion, partida.getJugador().getNombre(),
                    partida.getMarkov().getOrdenK());
            getContexto().irA(new EscenaPartida(sesion, nueva));
        } else if (menu || entrada.fuePresionada(KeyEvent.VK_ESCAPE)) {
            saliendo = true;
            getContexto().irA(new EscenaMenu(sesion));
        }
    }

    // Dibujo
    @Override
    public void dibujar(Graphics2D g) {
        int ancho = getContexto().getAncho();
        int alto = getContexto().getAlto();
        Estilo.modoPixel(g);
        Estilo.fondoNoche(g, ancho, alto, false);

        boolean victoria = partida.isVictoria();
        if (victoria) {
            confeti(g, ancho, alto);
        }
        String titulo = victoria ? "¡VICTORIA EN EL SANTUARIO ECLIPSE!" : "FIN DE LA EXPEDICIÓN";
        if (victoria) {
            FuentePixel.centrado(g, titulo, ancho / 2, 46, 3,
                    new Color(255, 236, 130), new Color(240, 150, 40), new Color(70, 26, 10));
        } else {
            FuentePixel.centrado(g, titulo, ancho / 2, 40, 5,
                    new Color(255, 140, 120), new Color(200, 48, 56), new Color(50, 8, 20));
        }
        int salto = ((int) (Estilo.tiempo() * 2.5) % 2) * 4;
        String emblema = victoria ? "trofeo" : "calavera";
        Sprites.dibujar(g, emblema, 50, 14 - salto, 5);
        Sprites.dibujar(g, emblema, ancho - 130, 14 - salto, 5);
        Estilo.antorcha(g, 160, 28, 2);
        Estilo.antorcha(g, ancho - 184, 28, 2);

        // Resumen de la partida
        Jugador jugador = partida.getJugador();
        Estilo.marco(g, 60, 120, 480, 400, "Resumen", Estilo.DORADO);
        fila(g, 0, "Alquimista", jugador.getNombre(), "mago", 1);
        fila(g, 1, "Puntaje final", jugador.getPuntaje() + " pts", "estrella", 2);
        fila(g, 2, "Salas visitadas", String.valueOf(partida.getSalasVisitadas()), "torre", 1);
        fila(g, 3, "Criaturas derrotadas", String.valueOf(jugador.getCriaturasDerrotadas()), "calavera", 1);
        fila(g, 4, "Respaldos Markov", String.valueOf(partida.getMarkov().getContadorRespaldos()), "cristal", 2);

        // Ranking de la sesión (la fila propia se resalta)
        Estilo.marco(g, 570, 120, 490, 400, "Ranking de esta sesión (ABB in-orden)", Estilo.DORADO);
        int puesto = 1;
        for (RegistroRanking registro : ranking) {
            if (puesto > FILAS_RANKING) {
                Texto.izquierda(g, "... y " + (ranking.tamanio() - FILAS_RANKING) + " más", 592,
                        170 + FILAS_RANKING * 28, 14, Estilo.TEXTO_SUAVE);
                break;
            }
            boolean esPropio = registro.equals(propio);
            Color color = esPropio ? Estilo.DORADO : Estilo.TEXTO;
            if (esPropio) {
                g.setColor(new Color(248, 200, 72, 40));
                g.fillRect(584, 170 + (puesto - 1) * 28 - 19, 462, 25);
            }
            Texto.izquierda(g, (puesto < 10 ? " " : "") + puesto + ". " + registro + (esPropio ? "   <" : ""), 592,
                    170 + (puesto - 1) * 28, 16, color);
            puesto++;
        }

        botonReintentar.dibujar(g);
        botonMenu.dibujar(g);
        g.setColor(new Color(8, 5, 18));
        g.fillRect(0, 684, ancho, alto - 684);
        g.setColor(new Color(88, 76, 120));
        g.fillRect(0, 684, ancho, 2);
        Texto.centrado(g, "ENTER: jugar de nuevo     ESC: menú", ancho / 2.0, 716, 13, Estilo.TEXTO_SUAVE);
        Estilo.escaneo(g, ancho, alto);
    }

    // Papelitos de colores que caen en la victoria
    private void confeti(Graphics2D g, int ancho, int alto) {
        Color[] colores = {new Color(255, 214, 72), new Color(236, 88, 88), new Color(110, 220, 245),
                           new Color(176, 104, 240), new Color(112, 220, 124)};
        double t = Estilo.tiempo();
        for (int i = 0; i < 60; i++) {
            int x = (i * 197) % ancho;
            double velocidad = 40 + (i % 4) * 22;
            int y = (int) ((t * velocidad + i * 53) % alto);
            int bamboleo = (int) (Math.sin(t * 2 + i) * 6);
            g.setColor(colores[i % colores.length]);
            g.fillRect(x + bamboleo, y, 5, 5);
        }
    }

    // Fila etiqueta / valor del resumen, con un icono a la izquierda
    private void fila(Graphics2D g, int numero, String etiqueta, String valor, String icono, int escala) {
        double y = 180 + numero * 56;
        int tamanio = Sprites.tamanio(icono, escala);
        Sprites.dibujar(g, icono, 84, (int) y - 8 - tamanio / 2, escala);
        Texto.izquierda(g, etiqueta, 120, y, 18, Estilo.TEXTO_SUAVE);
        Texto.derecha(g, valor, 510, y, 20, Estilo.TEXTO);
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect(84, (int) y + 18, 426, 2);
    }
}
