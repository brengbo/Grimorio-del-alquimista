package juego.pantallas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import juego.interfaz.Boton;
import juego.interfaz.CampoTexto;
import juego.interfaz.Estilo;
import juego.interfaz.FuentePixel;
import juego.interfaz.PanelTexto;
import juego.interfaz.Sprites;
import juego.interfaz.TextoAjustado;
import juego.reglas.EstadoPartida;
import juego.reglas.Sesion;
import motor.Entrada;
import motor.Escena;
import persistencia.RegistroRanking;
import ui.Texto;

public class EscenaMenu extends Escena {

    // Constantes
    private static final int K_MINIMO = 1;
    private static final int K_MAXIMO = 4;
    private static final int K_INICIAL = 3;
    private static final int FILAS_RANKING = 12;

    // Atributos
    private final Sesion sesion;
    private final CampoTexto campoNombre = new CampoTexto("Alquimista", 16, 52, 150, 460, 36);
    private final Lista<Boton> botonesK = new ListaEnlazada<>();
    private final Boton botonIniciar = new Boton("Iniciar Expedición", 52, 470, 460, 46);
    private final PanelTexto alertas = new PanelTexto(new Rectangle(32, 580, 1056, 100), 12, 16, Estilo.AVISO);
    private Lista<RegistroRanking> ranking = new ListaEnlazada<>();
    private int ordenK = K_INICIAL;

    // Constructor
    public EscenaMenu(Sesion sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("la sesión no puede ser nula");
        }
        this.sesion = sesion;
        for (int k = K_MINIMO; k <= K_MAXIMO; k++) {
            botonesK.agregar(new Boton(String.valueOf(k), 52 + (k - K_MINIMO) * 56, 246, 46, 36));
        }
        botonIniciar.setDestacado(true);
        if (sesion.getAdvertencias().estaVacia()) {
            alertas.agregar("Todos los archivos de datos/ verificados correctamente.");
        } else {
            for (String aviso : sesion.getAdvertencias()) {
                alertas.agregar("[AVISO] " + aviso);
            }
        }
    }

    // Entrada a la escena: el ranking puede haber cambiado desde la última partida
    @Override
    public void alEntrar() {
        ranking = sesion.getRanking().inOrdenIterativo();
    }

    // Actualización
    @Override
    public void actualizar(double dt) {
        Entrada entrada = getEntrada();
        campoNombre.actualizar(dt);
        campoNombre.procesar(entrada);

        if (entrada.fuePresionada(KeyEvent.VK_LEFT)) {
            ordenK = Math.max(K_MINIMO, ordenK - 1);
        }
        if (entrada.fuePresionada(KeyEvent.VK_RIGHT)) {
            ordenK = Math.min(K_MAXIMO, ordenK + 1);
        }
        int k = K_MINIMO;
        for (Boton boton : botonesK) {
            if (boton.fuePulsado(entrada)) {
                ordenK = k;
            }
            boton.setDestacado(k == ordenK);
            k++;
        }

        boolean iniciar = botonIniciar.fuePulsado(entrada);
        if (iniciar || entrada.fuePresionada(KeyEvent.VK_ENTER)) {
            iniciarPartida();
        } else if (entrada.fuePresionada(KeyEvent.VK_ESCAPE)) {
            getContexto().salir();
        }
    }

    // Dibujo
    @Override
    public void dibujar(Graphics2D g) {
        int ancho = getContexto().getAncho();
        int alto = getContexto().getAlto();
        Estilo.modoPixel(g);
        Estilo.fondoNoche(g, ancho, alto);

        // Título con antorchas
        Estilo.antorcha(g, 214, 20, 2);
        Estilo.antorcha(g, ancho - 238, 20, 2);
        FuentePixel.centrado(g, "GRIMORIO DEL ALQUIMISTA", ancho / 2, 26, 4,
                new Color(255, 236, 130), new Color(240, 150, 40), new Color(70, 26, 10));
        Texto.centrado(g, "~ Laberinto alquímico de mazmorras ~", ancho / 2.0, 82, 14, new Color(200, 190, 224));

        // Configuración de la partida
        Estilo.marco(g, 32, 100, 500, 440, "Nueva Expedición", Estilo.DORADO);
        Texto.izquierda(g, "Nombre del Alquimista:", 52, 140, 15, Estilo.TEXTO);
        campoNombre.dibujar(g);
        Texto.izquierda(g, "Orden k de Markov (palabras de contexto):", 52, 236, 15, Estilo.TEXTO);
        for (Boton boton : botonesK) {
            boton.dibujar(g);
        }
        TextoAjustado.dibujar(g, "Llega desde la Torre Inicial hasta el Santuario Eclipse. Usa Dijkstra para ahorrar "
                + "mana, runas con el Trie para combatir y el Altar (Árbol Binario) para decidir tu destino.",
                52, 322, 460, 14, 20, Estilo.TEXTO_SUAVE);
        dibujarGrupo(g);
        botonIniciar.dibujar(g);

        // Ranking (recorrido in-orden del ABB)
        Estilo.marco(g, 560, 100, 528, 440, "Ranking Histórico (ABB in-orden)", Estilo.DORADO);
        if (ranking.estaVacia()) {
            Texto.izquierda(g, "Sin registros aún.", 582, 150, 15, Estilo.TEXTO_SUAVE);
        }
        int puesto = 1;
        for (RegistroRanking registro : ranking) {
            if (puesto > FILAS_RANKING) {
                Texto.izquierda(g, "... y " + (ranking.tamanio() - FILAS_RANKING) + " más", 582,
                        150 + FILAS_RANKING * 28, 14, Estilo.TEXTO_SUAVE);
                break;
            }
            Color color = puesto == 1 ? Estilo.DORADO : puesto == 2 ? new Color(214, 218, 232)
                    : puesto == 3 ? new Color(222, 146, 84) : Estilo.TEXTO;
            Texto.izquierda(g, (puesto < 10 ? " " : "") + puesto + ". " + registro, 600, 150 + (puesto - 1) * 28,
                    16, color);
            if (puesto <= 3) {
                Sprites.dibujar(g, "estrella", 578, 137 + (puesto - 1) * 28, 1);
            }
            puesto++;
        }

        // Estado de la persistencia
        Estilo.marco(g, 32, 556, 1056, 130, "Estado de Persistencia (datos/)", Estilo.AVISO);
        alertas.dibujar(g);

        g.setColor(new Color(8, 5, 18));
        g.fillRect(0, 696, ancho, alto - 696);
        g.setColor(new Color(88, 76, 120));
        g.fillRect(0, 696, ancho, 2);
        Texto.centrado(g, "ENTER: iniciar     IZQ/DER: cambiar k     ESC: salir", ancho / 2.0, 716, 13, Estilo.TEXTO_SUAVE);
        Estilo.escaneo(g, ancho, alto);
    }

    // Friso con el héroe y las criaturas que lo esperan en la mazmorra
    private void dibujarGrupo(Graphics2D g) {
        double t = Estilo.tiempo();
        g.setColor(Estilo.NEGRO);
        g.fillRect(52, 444, 460, 8);
        g.setColor(new Color(88, 76, 120));
        g.fillRect(53, 445, 458, 3);
        g.setColor(new Color(52, 44, 76));
        g.fillRect(53, 448, 458, 3);
        String[] criaturas = {"slime", "calavera", "murcielago", "fantasma"};
        Sprites.dibujar(g, "mago", 64, 394 - ((int) (t * 2.5) % 2) * 2, 3);
        for (int i = 0; i < criaturas.length; i++) {
            int salto = ((int) (t * 3 + i) % 2) * 2;
            Sprites.dibujar(g, criaturas[i], 200 + i * 80, 394 - salto, 3);
        }
    }

    // Arranque de una partida nueva
    private void iniciarPartida() {
        String nombre = campoNombre.getTexto().trim();
        if (nombre.isEmpty()) {
            nombre = "Alquimista";
        }
        EstadoPartida partida = new EstadoPartida(sesion, nombre, ordenK);
        getContexto().irA(new EscenaPartida(sesion, partida));
    }
}
