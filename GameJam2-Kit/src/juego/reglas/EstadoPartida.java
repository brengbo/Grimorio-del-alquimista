package juego.reglas;

import arboles.ABB;
import arboles.ArbolBinario;
import arboles.NodoArbol;
import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.Lista;
import estructuras.Pila;
import estructuras.PilaEnlazada;
import grafos.GrafoDirigido;
import markov.ModeloMarkov;
import persistencia.GestorPersistencia;
import persistencia.RegistroRanking;
import tokens.Trie;

public class EstadoPartida {
    public static final String ARCHIVO_ARBOL = "arbol_decision.txt";
    public static final String ARCHIVO_CORPUS = "corpus_lore.txt";
    public static final String ARCHIVO_GRAFO = "grafo_mapa.txt";
    public static final String ARCHIVO_RANKING = "ranking.txt";

    private final GestorPersistencia persistencia;
    private final GrafoDirigido<String> mapa;
    private final ArbolBinario<String> arbolDecision;
    private final ModeloMarkov markov;
    private final Trie trieRunas;
    private final ABB<RegistroRanking> ranking;

    private final Pila<String> historialViajes;
    private final Pila<Integer> historialCostos;
    private final Cola<Entidad> colaTurnos;

    private Jugador jugador;
    private String salaActual;
    private String salaMeta;
    private String corpusActual;
    private NodoArbol<String> nodoAltarActual;
    private boolean altarResueltoEnSala;
    private Criatura criaturaActual;
    private int danoPendiente;
    private int salasVisitadas;
    private boolean victoria;
    private boolean terminada;
    private boolean rankingRegistrado;

    public EstadoPartida(Sesion sesion, String nombreJugador, int ordenMarkov) {
        if (sesion == null) {
            throw new IllegalArgumentException("La sesion no puede ser nula.");
        }
        this.persistencia = new GestorPersistencia(sesion.getCarpetaDatos());
        this.mapa = persistencia.cargarGrafo(ARCHIVO_GRAFO);
        this.arbolDecision = persistencia.cargarArbol(ARCHIVO_ARBOL);
        this.corpusActual = persistencia.cargarCorpus(ARCHIVO_CORPUS);
        this.ranking = sesion.getRanking();

        this.markov = new ModeloMarkov(ordenMarkov);
        this.markov.entrenar(corpusActual);

        this.trieRunas = new Trie();
        cargarVocabularioRunas();

        this.historialViajes = new PilaEnlazada<>();
        this.historialCostos = new PilaEnlazada<>();
        this.colaTurnos = new ColaEnlazada<>();

        this.jugador = new Jugador(nombreJugador, 100, 60);
        Lista<String> vertices = mapa.obtenerVertices();
        this.salaActual = mapa.contieneVertice("Torre Inicial")
                ? "Torre Inicial"
                : vertices.obtener(0);
        this.salaMeta = mapa.contieneVertice("Santuario Eclipse")
                ? "Santuario Eclipse"
                : vertices.obtener(vertices.tamanio() - 1);

        this.nodoAltarActual = arbolDecision.getRaiz();
        this.altarResueltoEnSala = false;
        this.salasVisitadas = 1;
        this.victoria = false;
        this.terminada = false;
        this.rankingRegistrado = false;

        generarCriaturaEnSala();
    }

    private void cargarVocabularioRunas() {
        trieRunas.insertar("ignis");
        trieRunas.insertar("ignismax");
        trieRunas.insertar("aqua");
        trieRunas.insertar("aquavita");
        trieRunas.insertar("lux");
        trieRunas.insertar("umbra");
        trieRunas.insertar("fulgor");
        trieRunas.insertar("escarcha");
    }

    public String viajarA(String destino) throws ExcepcionJuego {
        if (terminada) {
            throw new ExcepcionJuego("La partida ya finalizo.");
        }
        int costo = mapa.obtenerPesoArista(salaActual, destino);
        if (costo < 0) {
            throw new ExcepcionJuego("No existe ruta directa desde " + salaActual + " hacia " + destino + ".");
        }
        jugador.gastarMana(costo);
        historialViajes.apilar(salaActual);
        historialCostos.apilar(costo);

        salaActual = destino;
        salasVisitadas++;
        jugador.sumarPuntaje(15);
        nodoAltarActual = arbolDecision.getRaiz();
        altarResueltoEnSala = false;

        StringBuilder reporte = new StringBuilder();
        reporte.append("Viajaste a ").append(salaActual).append(" (-").append(costo).append(" Mana).\n");
        reporte.append("Lore [Markov k=").append(markov.getOrdenK()).append("]: ")
               .append(markov.generar(95)).append("\n");

        if (mapa.perteneceACiclo(salaActual)) {
            reporte.append("[ALERTA CICLO] ").append(salaActual)
                   .append(" pertenece a un bucle de Niebla Infinita. Las criaturas aqui son mas fuertes.\n");
        }

        if (salaActual.equals(salaMeta)) {
            jugador.sumarPuntaje(150);
            victoria = true;
            terminada = true;
            criaturaActual = null;
            registrarEnRanking();
            reporte.append("¡Alcanzaste ").append(salaMeta).append("! (+150 pts). ¡Expedicion completada!");
        } else {
            generarCriaturaEnSala();
            reporte.append("Aparece ").append(criaturaActual.describirEstado()).append(".");
        }
        return reporte.toString();
    }

    public String deshacerUltimoViaje() throws ExcepcionJuego {
        if (terminada) {
            throw new ExcepcionJuego("No se puede deshacer una partida terminada.");
        }
        if (historialViajes.estaVacia()) {
            throw new ExcepcionJuego("No hay viajes previos en la Pila para deshacer.");
        }
        String salaPrevia = historialViajes.desapilar();
        int costoDevuelto = historialCostos.desapilar();
        salaActual = salaPrevia;
        jugador.recuperarMana(costoDevuelto);
        nodoAltarActual = arbolDecision.getRaiz();
        altarResueltoEnSala = false;
        generarCriaturaEnSala();
        return "[Pila - Deshacer] Regresaste a " + salaActual + " y recuperaste " + costoDevuelto + " de Mana.";
    }

    public String lanzarConjuro(String entradaRunas) throws ExcepcionJuego {
        if (terminada) {
            throw new ExcepcionJuego("La partida ya finalizo.");
        }
        if (entradaRunas == null || entradaRunas.trim().isEmpty()) {
            throw new ExcepcionJuego("Escribe una combinacion de runas (ej: ignismaxlux, aquavita).");
        }

        Lista<String> tokens = trieRunas.tokenizarMasLargo(entradaRunas);
        if (tokens.estaVacia()) {
            throw new ExcepcionJuego("El Trie no reconocio ninguna runa valida en '" + entradaRunas + "'.");
        }

        int danoTotal = 0;
        int curaTotal = 0;
        int manaRecuperado = 0;
        StringBuilder detalleTokens = new StringBuilder();

        for (int i = 0; i < tokens.tamanio(); i++) {
            String tok = tokens.obtener(i);
            if (i > 0) detalleTokens.append(" + ");
            detalleTokens.append(tok);

            if (tok.equals("ignismax")) {
                danoTotal += 34;
            } else if (tok.equals("ignis")) {
                danoTotal += 14;
            } else if (tok.equals("aquavita")) {
                curaTotal += 24;
                manaRecuperado += 12;
            } else if (tok.equals("aqua")) {
                curaTotal += 10;
            } else if (tok.equals("lux")) {
                danoTotal += 12;
                manaRecuperado += 10;
            } else if (tok.equals("umbra")) {
                danoTotal += 18;
            } else if (tok.equals("fulgor")) {
                danoTotal += 22;
            } else if (tok.equals("escarcha")) {
                danoTotal += 16;
                manaRecuperado += 6;
            }
        }

        if (curaTotal > 0) jugador.curar(curaTotal);
        if (manaRecuperado > 0) jugador.recuperarMana(manaRecuperado);

        this.danoPendiente = danoTotal;
        StringBuilder log = new StringBuilder();
        log.append("[Trie Longest-Match] Tokens: ").append(detalleTokens).append("\n");
        if (curaTotal > 0 || manaRecuperado > 0) {
            log.append("Efecto alquimico: +").append(curaTotal).append(" HP, +")
               .append(manaRecuperado).append(" Mana.\n");
        }

        // Simulacion de turnos con Cola propia y polimorfismo real (sin instanceof)
        colaTurnos.vaciar();
        colaTurnos.encolar(jugador);
        if (criaturaActual != null && criaturaActual.estaViva()) {
            colaTurnos.encolar(criaturaActual);
        }

        while (!colaTurnos.estaVacia()) {
            Entidad turnoActual = colaTurnos.desencolar();
            log.append("  > ").append(turnoActual.ejecutarTurno(this)).append("\n");
        }

        if (!jugador.estaViva()) {
            terminada = true;
            victoria = false;
            registrarEnRanking();
            log.append("Has caido en el laberinto alquimico. Fin de la partida.");
        }
        return log.toString().trim();
    }

    public String responderAltar(boolean elegirSi) throws ExcepcionJuego {
        if (terminada) {
            throw new ExcepcionJuego("La partida ya finalizo.");
        }
        if (altarResueltoEnSala || nodoAltarActual == null) {
            throw new ExcepcionJuego("Ya resolviste el altar de esta sala. Viaja a otra zona.");
        }

        NodoArbol<String> siguiente = elegirSi
                ? nodoAltarActual.getIzquierdo()
                : nodoAltarActual.getDerecho();

        if (siguiente == null) {
            altarResueltoEnSala = true;
            return "El altar permanece en silencio.";
        }

        nodoAltarActual = siguiente;
        if (nodoAltarActual.esHoja()) {
            altarResueltoEnSala = true;
            EfectoSala efecto = interpretarEfectoHoja(nodoAltarActual.getDato());
            String mensaje = efecto.aplicar(jugador);
            if (!jugador.estaViva()) {
                terminada = true;
                victoria = false;
                registrarEnRanking();
                mensaje += "\nLa trampa del altar acabo con tu expedicion.";
            }
            return mensaje;
        }
        return "El altar responde: " + nodoAltarActual.getDato();
    }

    private EfectoSala interpretarEfectoHoja(String textoHoja) {
        if (textoHoja.startsWith("EFECTO:")) {
            int sepBarra = textoHoja.indexOf('|');
            if (sepBarra > 7) {
                String cabecera = textoHoja.substring(7, sepBarra);
                String desc = textoHoja.substring(sepBarra + 1);
                int sepDosPuntos = cabecera.indexOf(':');
                if (sepDosPuntos > 0) {
                    String tipo = cabecera.substring(0, sepDosPuntos).trim().toUpperCase();
                    int valor = parseEnteroSeguro(cabecera.substring(sepDosPuntos + 1).trim(), 15);
                    if (tipo.equals("TRAMPA")) {
                        return new EfectoTrampa(valor, 5, 10, desc);
                    } else if (tipo.equals("CURAR")) {
                        return new EfectoCuracion(valor, 0, 0, desc);
                    } else if (tipo.equals("MANA")) {
                        return new EfectoCuracion(0, valor, 0, desc);
                    } else if (tipo.equals("PUNTOS")) {
                        return new EfectoCuracion(0, 0, valor, desc);
                    }
                }
            }
        }
        return new EfectoCuracion(5, 5, 10, textoHoja);
    }

    private int parseEnteroSeguro(String texto, int defecto) {
        try {
            return Math.max(0, Integer.parseInt(texto));
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    public String cambiarOrdenMarkov(int nuevoK) {
        markov.setOrdenK(nuevoK);
        markov.entrenar(corpusActual);
        return "Markov reentrenado con k=" + nuevoK + " (" + markov.getCantidadEstados()
             + " estados). Muestra: " + markov.generar(90);
    }

    public String generarLoreActual() {
        return "[Markov k=" + markov.getOrdenK() + "] " + markov.generar(95)
             + " | Control calidad: " + markov.getUltimoEventoCalidad();
    }

    public String obtenerResumenRecorridosArbol() {
        return "Pre-orden (" + arbolDecision.preOrden().tamanio() + " nodos): "
             + formatearLista(arbolDecision.preOrden(), " -> ") + "\n"
             + "In-orden: " + formatearLista(arbolDecision.inOrden(), " -> ") + "\n"
             + "Post-orden: " + formatearLista(arbolDecision.postOrden(), " -> ") + "\n"
             + "Por niveles (Cola): " + formatearLista(arbolDecision.porNiveles(), " -> ");
    }

    public String guardarTodo() {
        persistencia.guardarArbol(arbolDecision, ARCHIVO_ARBOL);
        persistencia.guardarGrafo(mapa, ARCHIVO_GRAFO);
        return "Arbol y mapa guardados en datos/ (con copias .bak previas).";
    }

    public void finalizarVoluntariamente() {
        terminada = true;
        registrarEnRanking();
    }

    private void registrarEnRanking() {
        if (rankingRegistrado) return;
        rankingRegistrado = true;
        ranking.insertar(new RegistroRanking(jugador.getNombre(), jugador.getPuntaje()));
    }

    private void generarCriaturaEnSala() {
        String nombre = markov.generarNombreCriatura();
        boolean enCiclo = mapa.perteneceACiclo(salaActual);
        int vida = enCiclo ? 55 : 38;
        int ataque = enCiclo ? 14 : 9;
        int puntos = enCiclo ? 60 : 40;
        this.criaturaActual = new Criatura(nombre, vida, ataque, puntos);
    }

    public int consumirDanoPendiente() {
        int d = danoPendiente;
        danoPendiente = 0;
        return d;
    }

    public static String formatearLista(Lista<String> lista, String separador) {
        if (lista == null || lista.estaVacia()) return "(vacio)";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.tamanio(); i++) {
            if (i > 0) sb.append(separador);
            String item = lista.obtener(i);
            sb.append(item.length() > 28 ? item.substring(0, 28) + "..." : item);
        }
        return sb.toString();
    }

    // Getters de estado
    public Jugador getJugador() { return jugador; }
    public Criatura getCriaturaActual() { return criaturaActual; }
    public GrafoDirigido<String> getMapa() { return mapa; }
    public ArbolBinario<String> getArbolDecision() { return arbolDecision; }
    public ModeloMarkov getMarkov() { return markov; }
    public ABB<RegistroRanking> getRanking() { return ranking; }
    public GestorPersistencia getPersistencia() { return persistencia; }
    public String getSalaActual() { return salaActual; }
    public String getSalaMeta() { return salaMeta; }
    public NodoArbol<String> getNodoAltarActual() { return nodoAltarActual; }
    public boolean isAltarResueltoEnSala() { return altarResueltoEnSala; }
    public int getSalasVisitadas() { return salasVisitadas; }
    public boolean isVictoria() { return victoria; }
    public boolean isTerminada() { return terminada; }
}