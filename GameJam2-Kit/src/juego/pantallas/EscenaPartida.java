package juego.pantallas;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.GrafoDirigido;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Random;
import juego.interfaz.Boton;
import juego.interfaz.CampoTexto;
import juego.interfaz.Estilo;
import juego.interfaz.ListaOpciones;
import juego.interfaz.PanelTexto;
import juego.interfaz.Sprites;
import juego.interfaz.TextoAjustado;
import juego.reglas.Criatura;
import juego.reglas.EstadoPartida;
import juego.reglas.ExcepcionJuego;
import juego.reglas.Jugador;
import juego.reglas.Sesion;
import motor.Entrada;
import motor.Escena;
import ui.HudBasico;
import ui.Texto;

public class EscenaPartida extends Escena {

    // Constantes
    private static final Rectangle MAPA = new Rectangle(12, 104, 540, 456);
    private static final int K_MINIMO = 1;
    private static final int K_MAXIMO = 4;

    // Nodo del mapa ya ubicado en pantalla
    private static class PosicionNodo {
        private final String nombre;
        private final int x;
        private final int y;
        private final boolean enCiclo;

        private PosicionNodo(String nombre, int x, int y, boolean enCiclo) {
            this.nombre = nombre;
            this.x = x;
            this.y = y;
            this.enCiclo = enCiclo;
        }
    }

    // Datos de la partida
    private final Sesion sesion;
    private final EstadoPartida partida;
    private HudBasico hud;
    private final Lista<PosicionNodo> posiciones = new ListaEnlazada<>();
    private final Lista<String> nombresDestino = new ListaEnlazada<>();
    private Lista<String> caminoDijkstra = new ListaEnlazada<>();
    private String textoAltar = "";
    private String textoCriatura = "";
    private int ordenK;
    private boolean saliendo;
    private BufferedImage fondoMapa;
    private int vidaPrevia;
    private double destelloHasta;
    private Color destelloColor = Estilo.PELIGRO;

    // Elementos de pantalla
    private final PanelTexto bitacora = new PanelTexto(new Rectangle(12, 592, 1096, 138), 13, 17, Estilo.TEXTO);
    private final ListaOpciones destinos = new ListaOpciones(576, 134, 330, 90, 30);
    private final CampoTexto campoRunas = new CampoTexto("ignismaxlux", 32, 576, 488, 330, 34);
    private final Lista<Boton> botonesK = new ListaEnlazada<>();
    private final Boton botonLore = new Boton("Generar Lore", 600, 56, 112, 30);
    private final Boton botonGuardar = new Boton("Guardar", 720, 56, 84, 30);
    private final Boton botonTerminar = new Boton("Terminar", 812, 56, 90, 30);
    private final Boton botonViajar = new Boton("Viajar", 918, 134, 178, 40);
    private final Boton botonDeshacer = new Boton("Deshacer (Pila)", 918, 184, 178, 40);
    private final Boton botonDijkstra = new Boton("Pista Dijkstra", 576, 238, 124, 32);
    private final Boton botonBfs = new Boton("Escanear BFS", 708, 238, 124, 32);
    private final Boton botonDfs = new Boton("Explorar DFS", 840, 238, 124, 32);
    private final Boton botonCiclos = new Boton("Detectar Ciclos", 972, 238, 124, 32);
    private final Boton botonSi = new Boton("Elegir SÍ (Izq)", 576, 384, 160, 32);
    private final Boton botonNo = new Boton("Elegir NO (Der)", 744, 384, 160, 32);
    private final Boton botonRecorridos = new Boton("Ver 4 Recorridos", 912, 384, 184, 32);
    private final Boton botonLanzar = new Boton("Lanzar Conjuro (Trie)", 916, 488, 180, 34);

    // Constructor
    public EscenaPartida(Sesion sesion, EstadoPartida partida) {
        if (sesion == null || partida == null) {
            throw new IllegalArgumentException("la sesión y la partida son obligatorias");
        }
        this.sesion = sesion;
        this.partida = partida;
        this.ordenK = partida.getMarkov().getOrdenK();
        for (int k = K_MINIMO; k <= K_MAXIMO; k++) {
            botonesK.agregar(new Boton(String.valueOf(k), 500 + (k - K_MINIMO) * 24, 56, 22, 30));
        }
        botonLanzar.setDestacado(true);
        botonViajar.setDestacado(true);
        ubicarNodosDelMapa();
        fondoMapa = construirFondoMapa();
    }

    // Entrada a la escena
    @Override
    public void alEntrar() {
        hud = new HudBasico(new EstadisticasPartida(partida), getContexto().getAncho());
        for (String aviso : partida.getPersistencia().obtenerAdvertencias()) {
            bitacora.agregar("[PERSISTENCIA] " + aviso);
        }
        bitacora.agregar("=== Expedición iniciada en " + partida.getSalaActual() + " ===");
        bitacora.agregar(partida.generarLoreActual());
        refrescarVista();
        vidaPrevia = partida.getJugador().getVida();
    }

    // Actualización
    @Override
    public void actualizar(double dt) {
        if (saliendo) {
            return;
        }
        Entrada entrada = getEntrada();
        detectarCambioDeVida();
        campoRunas.actualizar(dt);
        campoRunas.procesar(entrada);
        destinos.procesar(entrada);

        if (entrada.fuePresionada(KeyEvent.VK_UP)) {
            destinos.mover(-1);
        }
        if (entrada.fuePresionada(KeyEvent.VK_DOWN)) {
            destinos.mover(1);
        }
        if (entrada.fuePresionada(KeyEvent.VK_PAGE_UP)) {
            bitacora.desplazar(5);
        }
        if (entrada.fuePresionada(KeyEvent.VK_PAGE_DOWN)) {
            bitacora.desplazar(-5);
        }

        int k = K_MINIMO;
        for (Boton boton : botonesK) {
            if (boton.fuePulsado(entrada)) {
                ordenK = k;
            }
            boton.setDestacado(k == ordenK);
            k++;
        }

        boolean lore = botonLore.fuePulsado(entrada);
        boolean guardar = botonGuardar.fuePulsado(entrada) || entrada.fuePresionada(KeyEvent.VK_F5);
        boolean terminar = botonTerminar.fuePulsado(entrada);
        boolean viajar = botonViajar.fuePulsado(entrada);
        boolean deshacer = botonDeshacer.fuePulsado(entrada);
        boolean dijkstra = botonDijkstra.fuePulsado(entrada);
        boolean bfs = botonBfs.fuePulsado(entrada);
        boolean dfs = botonDfs.fuePulsado(entrada);
        boolean ciclos = botonCiclos.fuePulsado(entrada);
        boolean si = botonSi.fuePulsado(entrada);
        boolean no = botonNo.fuePulsado(entrada);
        boolean recorridos = botonRecorridos.fuePulsado(entrada);
        boolean lanzar = botonLanzar.fuePulsado(entrada) || entrada.fuePresionada(KeyEvent.VK_ENTER);

        if (lore) {
            accionLore();
        } else if (guardar) {
            bitacora.agregar(partida.guardarTodo());
        } else if (terminar) {
            partida.finalizarVoluntariamente();
            irAlFin();
        } else if (viajar) {
            accionViajar();
        } else if (deshacer) {
            accionDeshacer();
        } else if (dijkstra) {
            accionDijkstra();
        } else if (bfs) {
            bitacora.agregar("[BFS desde " + partida.getSalaActual() + "] "
                    + EstadoPartida.formatearLista(partida.getMapa().bfs(partida.getSalaActual()), " -> "));
        } else if (dfs) {
            bitacora.agregar("[DFS desde " + partida.getSalaActual() + "] "
                    + EstadoPartida.formatearLista(partida.getMapa().dfs(partida.getSalaActual()), " -> "));
        } else if (ciclos) {
            accionCiclos();
        } else if (si || no) {
            accionAltar(si);
        } else if (recorridos) {
            bitacora.agregar(partida.obtenerResumenRecorridosArbol());
        } else if (lanzar) {
            accionConjuro();
        }
    }

    // Dibujo
    @Override
    public void dibujar(Graphics2D g) {
        int ancho = getContexto().getAncho();
        int alto = getContexto().getAlto();
        Estilo.modoPixel(g);
        Estilo.fondoMuro(g, ancho, alto);

        dibujarBarraSuperior(g, ancho);
        dibujarMapa(g);
        dibujarRutas(g);
        dibujarAltar(g);
        dibujarCombate(g);

        // Bitácora
        Estilo.marco(g, 12, 570, 1096, 160, "Bitácora Alquímica", Estilo.DORADO);
        Texto.derecha(g, "RePág/AvPág: desplazar   F5: guardar   ARR/ABA: destino   ENTER: lanzar conjuro",
                1096, 590, 11, Estilo.TEXTO_SUAVE);
        bitacora.dibujar(g);

        // Destello al perder o recuperar vida
        double restante = destelloHasta - Estilo.tiempo();
        if (restante > 0) {
            int alfa = (int) Math.min(90, restante / 0.35 * 90);
            g.setColor(new Color(destelloColor.getRed(), destelloColor.getGreen(), destelloColor.getBlue(), alfa));
            g.fillRect(0, 0, ancho, alto);
        }
        Estilo.escaneo(g, ancho, alto);
    }

    // Franja superior: puntaje, mensaje, retrato y barras de vida y mana
    private void dibujarBarraSuperior(Graphics2D g, int ancho) {
        g.setColor(new Color(24, 20, 40));
        g.fillRect(0, 0, ancho, 98);
        g.setColor(Estilo.NEGRO);
        g.fillRect(0, 96, ancho, 8);
        g.setColor(new Color(176, 112, 24));
        g.fillRect(0, 96, ancho, 2);
        g.setColor(Estilo.DORADO);
        g.fillRect(0, 98, ancho, 2);
        g.setColor(new Color(176, 112, 24));
        g.fillRect(0, 100, ancho, 2);
        g.setColor(new Color(255, 255, 255, 18));
        g.fillRect(0, 0, ancho, 2);
        g.setColor(new Color(0, 0, 0, 80));
        g.fillRect(0, 46, ancho, 2);

        Sprites.dibujar(g, "estrella", 16, 14, 2);
        hud.dibujar(g);

        Jugador jugador = partida.getJugador();
        Estilo.bisel(g, 12, 52, 40, 40, new Color(48, 40, 78), true);
        int salto = ((int) (Estilo.tiempo() * 2.5) % 2) * 2;
        Sprites.dibujar(g, "mago", 16, 56 - salto / 2, 2);

        Sprites.dibujar(g, "corazon", 60, 63, 2);
        Estilo.barra(g, 80, 56, 150, 30, jugador.getVida(), jugador.getVidaMaxima(), new Color(214, 58, 62),
                "HP " + jugador.getVida() + "/" + jugador.getVidaMaxima());
        Sprites.dibujar(g, "cristal", 240, 63, 2);
        Estilo.barra(g, 260, 56, 150, 30, jugador.getMana(), jugador.getManaMaximo(), new Color(66, 118, 232),
                "Mana " + jugador.getMana() + "/" + jugador.getManaMaximo());

        Texto.derecha(g, "Markov k:", 494, 76, 13, Estilo.TEXTO);
        for (Boton boton : botonesK) {
            boton.dibujar(g);
        }
        botonLore.dibujar(g);
        botonGuardar.dibujar(g);
        botonTerminar.dibujar(g);
    }

    // Sección 1: rutas del mapa (Grafo + Pila)
    private void dibujarRutas(Graphics2D g) {
        Estilo.marco(g, 564, 104, 544, 190, "1. Rutas del Mapa (Grafo + Pila)", Estilo.BORDE);
        destinos.dibujar(g);
        botonViajar.dibujar(g);
        botonDeshacer.dibujar(g);
        botonDijkstra.dibujar(g);
        botonBfs.dibujar(g);
        botonDfs.dibujar(g);
        botonCiclos.dibujar(g);
        Texto.izquierda(g, "Meta: llegar a " + partida.getSalaMeta() + " antes de quedarte sin HP.", 576, 286, 12,
                Estilo.TEXTO_SUAVE);
    }

    // Sección 2: altar de decisiones (Árbol Binario)
    private void dibujarAltar(Graphics2D g) {
        Estilo.marco(g, 564, 304, 544, 120, "2. Altar de Decisiones (Árbol Binario)", Estilo.BORDE);
        TextoAjustado.dibujar(g, textoAltar, 576, 346, 520, 14, 18, Estilo.TEXTO);
        botonSi.dibujar(g);
        botonNo.dibujar(g);
        botonRecorridos.dibujar(g);
    }

    // Sección 3: combate con conjuros (Trie + Cola de turnos)
    private void dibujarCombate(Graphics2D g) {
        Estilo.marco(g, 564, 434, 544, 126, "3. Grimorio de Conjuros (Trie + Cola de Turnos)", Estilo.BORDE);
        TextoAjustado.dibujar(g, textoCriatura, 576, 482, 466, 14, 18, new Color(255, 150, 145));
        campoRunas.dibujar(g);
        botonLanzar.dibujar(g);
        TextoAjustado.dibujar(g, "Runas: ignis, ignismax, aqua, aquavita, lux, umbra, fulgor, escarcha", 576, 548, 520,
                11, 14, Estilo.TEXTO_SUAVE);

        // Retrato de la criatura
        Criatura criatura = partida.getCriaturaActual();
        Estilo.bisel(g, 1056, 440, 44, 44, new Color(48, 24, 40), true);
        if (criatura != null && criatura.estaViva()) {
            int salto = ((int) (Estilo.tiempo() * 3) % 2) * 2;
            Sprites.dibujar(g, Sprites.criaturaPara(criatura.getNombre()), 1060, 444 - salto / 2, 2);
        }
    }

    // Mapa mágico: tablero de exploración con grafo dirigido y ponderado
    private void dibujarMapa(Graphics2D g) {
        Estilo.marco(g, MAPA.x, MAPA.y, MAPA.width, MAPA.height, "Mapa Mágico (Grafo Dirigido Ponderado)", Estilo.DORADO);
        int ix = MAPA.x + 6;
        int iy = MAPA.y + 32;
        g.drawImage(fondoMapa, ix, iy, null);
        g.setColor(Estilo.NEGRO);
        g.fillRect(ix - 1, iy - 1, fondoMapa.getWidth() + 2, 1);
        g.fillRect(ix - 1, iy + fondoMapa.getHeight(), fondoMapa.getWidth() + 2, 1);
        g.fillRect(ix - 1, iy, 1, fondoMapa.getHeight());
        g.fillRect(ix + fondoMapa.getWidth(), iy, 1, fondoMapa.getHeight());

        GrafoDirigido<String> mapa = partida.getMapa();
        for (PosicionNodo origen : posiciones) {
            for (Arista<String> arista : mapa.obtenerAdyacentes(origen.nombre)) {
                PosicionNodo destino = buscarPosicion(arista.getDestino());
                if (destino == null) {
                    continue;
                }
                boolean enCamino = esAristaEnCamino(origen.nombre, destino.nombre);
                dibujarCamino(g, origen.x, origen.y, destino.x, destino.y, arista.getPeso(), enCamino);
            }
        }

        Criatura criatura = partida.getCriaturaActual();
        boolean hayCriatura = criatura != null && criatura.estaViva();
        double t = Estilo.tiempo();
        for (PosicionNodo nodo : posiciones) {
            boolean actual = nodo.nombre.equals(partida.getSalaActual());
            boolean meta = nodo.nombre.equals(partida.getSalaMeta());

            g.setColor(new Color(0, 0, 0, 90));
            g.fillRect(nodo.x - 22, nodo.y + 16, 44, 7);
            Sprites.dibujar(g, Sprites.lugarPara(nodo.nombre), nodo.x - 24, nodo.y - 30, 3);

            if (nodo.enCiclo) {
                esquinas(g, nodo.x - 34, nodo.y - 40, 68, 66, Estilo.VIOLETA);
            }
            if (actual) {
                Color parpadeo = ((int) (t * 3) % 2 == 0) ? Estilo.CELESTE : Color.WHITE;
                esquinas(g, nodo.x - 30, nodo.y - 36, 60, 58, parpadeo);
            }
            if (meta) {
                int vuelo = ((int) (t * 2) % 2) * 2;
                Sprites.dibujar(g, "estrella", nodo.x + 14, nodo.y - 50 - vuelo, 2);
            }

            int ancho = nodo.nombre.length() * 7 + 10;
            g.setColor(Estilo.NEGRO);
            g.fillRect(nodo.x - ancho / 2, nodo.y + 26, ancho, 16);
            g.setColor(actual ? new Color(20, 70, 90) : new Color(40, 34, 66));
            g.fillRect(nodo.x - ancho / 2 + 1, nodo.y + 27, ancho - 2, 14);
            Texto.centrado(g, nodo.nombre, nodo.x, nodo.y + 39, 11, actual ? Estilo.CELESTE : Estilo.TEXTO);

            if (actual) {
                int salto = ((int) (t * 3) % 2) * 2;
                Sprites.dibujar(g, "mago", nodo.x + 24, nodo.y - 18 - salto / 2, 2);
                if (hayCriatura) {
                    int salto2 = ((int) (t * 3 + 1) % 2) * 2;
                    Sprites.dibujar(g, Sprites.criaturaPara(criatura.getNombre()), nodo.x - 56, nodo.y - 18 - salto2 / 2, 2);
                }
            }
        }

        // Leyenda
        int baseY = iy + fondoMapa.getHeight();
        g.setColor(new Color(8, 6, 18, 190));
        g.fillRect(ix, baseY - 34, fondoMapa.getWidth(), 34);
        Texto.izquierda(g, "Mago: sala actual  |  Estrella: meta  |  Esquinas violetas: ciclo", ix + 10, baseY - 20, 11,
                Estilo.TEXTO_SUAVE);
        Texto.izquierda(g, "Camino dorado: ruta mínima de Dijkstra", ix + 10, baseY - 7, 11, Estilo.TEXTO_SUAVE);
    }

    // Cuatro esquinas en L alrededor de un rectángulo
    private void esquinas(Graphics2D g, int x, int y, int ancho, int alto, Color color) {
        int largo = 12;
        for (int pasada = 0; pasada < 2; pasada++) {
            g.setColor(pasada == 0 ? Estilo.NEGRO : color);
            int d = pasada == 0 ? 1 : 0;
            int grosor = pasada == 0 ? 5 : 3;
            int o = pasada == 0 ? -1 : 0;
            g.fillRect(x + o + d, y + o + d, largo, grosor);
            g.fillRect(x + o + d, y + o + d, grosor, largo);
            g.fillRect(x + ancho - largo + d - o, y + o + d, largo, grosor);
            g.fillRect(x + ancho - grosor + d - o, y + o + d, grosor, largo);
            g.fillRect(x + o + d, y + alto - grosor + d - o, largo, grosor);
            g.fillRect(x + o + d, y + alto - largo + d - o, grosor, largo);
            g.fillRect(x + ancho - largo + d - o, y + alto - grosor + d - o, largo, grosor);
            g.fillRect(x + ancho - grosor + d - o, y + alto - largo + d - o, grosor, largo);
        }
    }

    // Camino de puntos con punta de flecha y cartel con el costo
    private void dibujarCamino(Graphics2D g, int x1, int y1, int x2, int y2, int peso, boolean dorado) {
        double angulo = Math.atan2(y2 - y1, x2 - x1);
        double cos = Math.cos(angulo);
        double sin = Math.sin(angulo);
        double lateralX = -sin * 6;
        double lateralY = cos * 6;
        double margen = 36;
        double sx = x1 + cos * margen + lateralX;
        double sy = y1 + sin * margen + lateralY;
        double ex = x2 - cos * (margen + 4) + lateralX;
        double ey = y2 - sin * (margen + 4) + lateralY;
        double largo = Math.hypot(ex - sx, ey - sy);

        Color color = dorado ? new Color(255, 214, 72) : new Color(176, 150, 108);
        int lado = dorado ? 4 : 3;
        double desfase = dorado ? (Estilo.tiempo() * 28) % 10 : 0;
        for (double d = desfase; d < largo - 6; d += 10) {
            int px = (int) Math.round(sx + cos * d) - lado / 2;
            int py = (int) Math.round(sy + sin * d) - lado / 2;
            g.setColor(Estilo.NEGRO);
            g.fillRect(px + 1, py + 1, lado, lado);
            g.setColor(color);
            g.fillRect(px, py, lado, lado);
        }

        // punta de flecha rellena
        Polygon punta = new Polygon();
        punta.addPoint((int) Math.round(ex + cos * 6), (int) Math.round(ey + sin * 6));
        punta.addPoint((int) Math.round(ex - cos * 4 - sin * 6), (int) Math.round(ey - sin * 4 + cos * 6));
        punta.addPoint((int) Math.round(ex - cos * 4 + sin * 6), (int) Math.round(ey - sin * 4 - cos * 6));
        g.setColor(Estilo.NEGRO);
        g.translate(1, 1);
        g.fillPolygon(punta);
        g.translate(-1, -1);
        g.setColor(color);
        g.fillPolygon(punta);

        // cartel con el costo, del lado de su propio carril
        String texto = String.valueOf(peso);
        int ancho = texto.length() * 8 + 8;
        int mx = (int) Math.round((sx + ex) / 2 + lateralX * 1.7) - ancho / 2;
        int my = (int) Math.round((sy + ey) / 2 + lateralY * 1.7) - 8;
        g.setColor(Estilo.NEGRO);
        g.fillRect(mx, my, ancho, 16);
        g.setColor(dorado ? new Color(110, 70, 10) : new Color(52, 44, 72));
        g.fillRect(mx + 1, my + 1, ancho - 2, 14);
        Texto.centrado(g, texto, mx + ancho / 2.0, my + 12, 11, dorado ? Estilo.DORADO : Estilo.TEXTO);
    }

    // Suelo del mapa: pasto nocturno, flores, piedras y pinos que esquivan las salas
    private BufferedImage construirFondoMapa() {
        int ancho = MAPA.width - 12;
        int alto = MAPA.height - 38;
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        Random azar = new Random(42);
        Color[] suelo = {new Color(30, 58, 56), new Color(34, 64, 60), new Color(27, 52, 52)};
        for (int ty = 0; ty < alto; ty += 16) {
            for (int tx = 0; tx < ancho; tx += 16) {
                g.setColor(suelo[azar.nextInt(suelo.length)]);
                g.fillRect(tx, ty, 16, 16);
            }
        }
        for (int i = 0; i < 260; i++) {
            int x = azar.nextInt(ancho - 6);
            int y = azar.nextInt(alto - 6);
            g.setColor(new Color(54, 104, 80));
            g.fillRect(x, y + 2, 2, 2);
            g.fillRect(x + 2, y, 2, 4);
            g.fillRect(x + 4, y + 2, 2, 2);
        }
        for (int i = 0; i < 40; i++) {
            g.setColor(i % 2 == 0 ? new Color(240, 204, 96) : new Color(214, 110, 210));
            g.fillRect(azar.nextInt(ancho - 2), azar.nextInt(alto - 2), 2, 2);
        }
        int ox = MAPA.x + 6;
        int oy = MAPA.y + 32;
        int colocados = 0;
        int intentos = 0;
        while (colocados < 26 && intentos < 600) {
            intentos++;
            int x = 8 + azar.nextInt(ancho - 40);
            int y = 14 + azar.nextInt(alto - 90);
            if (muyCercaDeUnaSala(x + ox + 8, y + oy + 12, 74)) {
                continue;
            }
            if (colocados % 4 == 3) {
                g.setColor(Estilo.NEGRO);
                g.fillRect(x, y + 6, 14, 8);
                g.setColor(new Color(128, 124, 150));
                g.fillRect(x + 1, y + 7, 12, 6);
                g.setColor(new Color(176, 172, 196));
                g.fillRect(x + 2, y + 7, 6, 2);
            } else {
                pino(g, x, y);
            }
            colocados++;
        }
        // bordes oscurecidos
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRect(0, 0, ancho, 6);
        g.fillRect(0, 0, 6, alto);
        g.fillRect(ancho - 6, 0, 6, alto);
        g.dispose();
        return imagen;
    }

    private boolean muyCercaDeUnaSala(int x, int y, int distancia) {
        for (PosicionNodo nodo : posiciones) {
            if (Math.abs(nodo.x - x) < distancia + 22 && Math.abs(nodo.y - y) < distancia) {
                return true;
            }
        }
        return false;
    }

    private void pino(Graphics2D g, int x, int y) {
        g.setColor(Estilo.NEGRO);
        g.fillRect(x + 5, y + 18, 6, 8);
        g.setColor(new Color(100, 62, 38));
        g.fillRect(x + 6, y + 18, 4, 7);
        int[][] capas = {{6, 2, 4}, {3, 8, 10}, {0, 14, 16}};
        for (int[] capa : capas) {
            g.setColor(Estilo.NEGRO);
            g.fillRect(x + capa[0] - 1, y + capa[1] - 1, capa[2] + 2, 9);
            g.setColor(new Color(40, 118, 66));
            g.fillRect(x + capa[0], y + capa[1], capa[2], 7);
            g.setColor(new Color(72, 168, 90));
            g.fillRect(x + capa[0], y + capa[1], capa[2], 2);
        }
    }

    // Destello rojo si se pierde vida y verde si se recupera
    private void detectarCambioDeVida() {
        int vida = partida.getJugador().getVida();
        if (vida < vidaPrevia) {
            destelloColor = Estilo.PELIGRO;
            destelloHasta = Estilo.tiempo() + 0.35;
        } else if (vida > vidaPrevia) {
            destelloColor = Estilo.EXITO;
            destelloHasta = Estilo.tiempo() + 0.35;
        }
        vidaPrevia = vida;
    }

    // Los nodos se reparten en círculo una sola vez: el mapa no cambia durante la partida
    private void ubicarNodosDelMapa() {
        GrafoDirigido<String> mapa = partida.getMapa();
        Lista<String> vertices = mapa.obtenerVertices();
        int cantidad = vertices.tamanio();
        int cx = MAPA.x + MAPA.width / 2;
        int cy = MAPA.y + MAPA.height / 2 - 2;
        int radio = Math.max(85, Math.min(MAPA.width, MAPA.height) / 2 - 82);
        int i = 0;
        for (String nombre : vertices) {
            double angulo = (2.0 * Math.PI * i / cantidad) - (Math.PI / 2.0);
            posiciones.agregar(new PosicionNodo(nombre, cx + (int) (radio * Math.cos(angulo)),
                    cy + (int) (radio * Math.sin(angulo)), mapa.perteneceACiclo(nombre)));
            i++;
        }
    }

    private PosicionNodo buscarPosicion(String nombre) {
        for (PosicionNodo nodo : posiciones) {
            if (nodo.nombre.equals(nombre)) {
                return nodo;
            }
        }
        return null;
    }

    private boolean esAristaEnCamino(String origen, String destino) {
        for (int i = 0; i < caminoDijkstra.tamanio() - 1; i++) {
            if (caminoDijkstra.obtener(i).equals(origen) && caminoDijkstra.obtener(i + 1).equals(destino)) {
                return true;
            }
        }
        return false;
    }

    // Acciones del jugador
    private void accionLore() {
        if (ordenK != partida.getMarkov().getOrdenK()) {
            bitacora.agregar(partida.cambiarOrdenMarkov(ordenK));
        } else {
            bitacora.agregar(partida.generarLoreActual());
        }
    }

    private void accionViajar() {
        int elegido = destinos.getSeleccionada();
        if (elegido < 0) {
            bitacora.agregar("No hay destinos salientes desde esta sala.");
            return;
        }
        try {
            bitacora.agregar(partida.viajarA(nombresDestino.obtener(elegido)));
            caminoDijkstra = new ListaEnlazada<>();
            refrescarVista();
            verificarFin();
        } catch (ExcepcionJuego ex) {
            bitacora.agregar("[Error] " + ex.getMessage());
        }
    }

    private void accionDeshacer() {
        try {
            bitacora.agregar(partida.deshacerUltimoViaje());
            caminoDijkstra = new ListaEnlazada<>();
            refrescarVista();
        } catch (ExcepcionJuego ex) {
            bitacora.agregar("[Pila] " + ex.getMessage());
        }
    }

    private void accionDijkstra() {
        caminoDijkstra = partida.getMapa().caminoMinimo(partida.getSalaActual(), partida.getSalaMeta());
        if (caminoDijkstra.estaVacia()) {
            bitacora.agregar("[Dijkstra] No existe camino hacia " + partida.getSalaMeta() + ".");
        } else {
            int costo = partida.getMapa().calcularCostoCamino(caminoDijkstra);
            bitacora.agregar("[Dijkstra - Camino Mínimo] " + EstadoPartida.formatearLista(caminoDijkstra, " -> ")
                    + " (Costo total: " + costo + " Mana)");
        }
    }

    private void accionCiclos() {
        boolean hay = partida.getMapa().tieneCiclos();
        boolean aca = partida.getMapa().perteneceACiclo(partida.getSalaActual());
        bitacora.agregar("[Ciclos] Grafo con ciclos: " + (hay ? "SÍ" : "NO")
                + " | Sala actual en Niebla Infinita: " + (aca ? "SÍ" : "NO"));
    }

    private void accionAltar(boolean elegirSi) {
        try {
            bitacora.agregar(partida.responderAltar(elegirSi));
            refrescarVista();
            verificarFin();
        } catch (ExcepcionJuego ex) {
            bitacora.agregar("[Altar] " + ex.getMessage());
        }
    }

    private void accionConjuro() {
        try {
            bitacora.agregar(partida.lanzarConjuro(campoRunas.getTexto()));
            refrescarVista();
            verificarFin();
        } catch (ExcepcionJuego ex) {
            bitacora.agregar("[Grimorio] " + ex.getMessage());
        }
    }

    // Fin de la partida
    private void verificarFin() {
        if (partida.isTerminada()) {
            irAlFin();
        }
    }

    private void irAlFin() {
        saliendo = true;
        getContexto().irA(new EscenaFin(sesion, partida));
    }

    // Datos que dependen del estado y no cambian entre cuadros
    private void refrescarVista() {
        nombresDestino.vaciar();
        Lista<String> etiquetas = new ListaEnlazada<>();
        for (Arista<String> arista : partida.getMapa().obtenerAdyacentes(partida.getSalaActual())) {
            nombresDestino.agregar(arista.getDestino());
            etiquetas.agregar(arista.getDestino() + " (" + arista.getPeso() + " Mana)");
        }
        destinos.setOpciones(etiquetas);

        if (partida.isAltarResueltoEnSala() || partida.getNodoAltarActual() == null) {
            textoAltar = "Altar de esta sala resuelto.";
        } else {
            textoAltar = partida.getNodoAltarActual().getDato();
        }

        Criatura criatura = partida.getCriaturaActual();
        if (criatura == null || !criatura.estaViva()) {
            textoCriatura = "Zona despejada. Puedes avanzar o recuperar mana con 'lux' / 'aquavita'.";
        } else {
            textoCriatura = "Enemigo (Markov): " + criatura.describirEstado();
        }
    }
}
