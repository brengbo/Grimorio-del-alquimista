package persistencia;

import arboles.ABB;
import arboles.ArbolBinario;
import arboles.NodoArbol;
import estructuras.Lista;
import estructuras.ListaEnlazada;
import grafos.Arista;
import grafos.GrafoDirigido;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Gestiona la persistencia en archivos de texto usando exclusivamente java.io y try-with-resources.
 *
 * FORMATO DE ARCHIVOS EN datos/:
 * 1) arbol_decision.txt (Arbol binario guardado en pre-orden con marcador de nulos):
 *    Cada linea representa un nodo visitado en pre-orden. El simbolo "#" indica subarbol nulo.
 *    Ejemplo:
 *      Altar antiguo: ¿Beber el elixir carmesi? (Izq=SI / Der=NO)
 *      Tu mana arde con fuerza (+25 mana)
 *      #
 *      #
 *      Encuentras una runa sellada (+20 puntos)
 *      #
 *      #
 *
 * 2) corpus_lore.txt:
 *    Texto plano en parrafos utilizado para entrenar el modelo de Markov.
 *
 * 3) grafo_mapa.txt (Una arista dirigida y ponderada por linea):
 *    Formato: origen;destino;peso
 *    Ejemplo: Torre Inicial;Bosque Umbral;10
 *
 * 4) ranking.txt (Un puntaje por linea, solo lectura: los puntajes nuevos viven en memoria durante la sesion):
 *    Formato: jugador;puntaje
 *    Ejemplo: Alquimista;340
 */
public class GestorPersistencia {
    private static final String MARCADOR_NULO = "#";
    private final String carpetaDatos;
    private final Lista<String> advertencias;

    private static class Cursor {
        int indice = 0;
    }

    public GestorPersistencia(String carpetaDatos) {
        if (carpetaDatos == null || carpetaDatos.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta de datos no puede estar vacia.");
        }
        this.carpetaDatos = carpetaDatos;
        this.advertencias = new ListaEnlazada<>();
        File dir = new File(carpetaDatos);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public Lista<String> obtenerAdvertencias() {
        return advertencias;
    }

    public void limpiarAdvertencias() {
        advertencias.vaciar();
    }

    // Apertura de archivos siempre en UTF-8
    private static BufferedReader abrirLectura(File archivo) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8));
    }

    private static BufferedWriter abrirEscritura(File archivo) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
    }

    private void registrarAdvertencia(String mensaje) {
        advertencias.agregar(mensaje);
    }

    // Copia de seguridad (.bak) antes de sobrescribir un archivo existente
    private void crearBackup(File original) {
        if (!original.exists()) return;
        File backup = new File(original.getPath() + ".bak");
        try (BufferedReader br = abrirLectura(original);
             BufferedWriter bw = abrirEscritura(backup)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            registrarAdvertencia("No se pudo crear backup de " + original.getName() + ": " + e.getMessage());
        }
    }

    // ==================== 1. ARBOL DE DECISION (PRE-ORDEN) ====================

    public void guardarArbol(ArbolBinario<String> arbol, String nombreArchivo) {
        File archivo = new File(carpetaDatos, nombreArchivo);
        crearBackup(archivo);
        try (BufferedWriter bw = abrirEscritura(archivo)) {
            escribirPreOrdenRec(arbol.getRaiz(), bw);
        } catch (IOException e) {
            registrarAdvertencia("Error al guardar arbol (" + nombreArchivo + "): " + e.getMessage());
        }
    }

    private void escribirPreOrdenRec(NodoArbol<String> nodo, BufferedWriter bw) throws IOException {
        if (nodo == null) {
            bw.write(MARCADOR_NULO);
            bw.newLine();
            return;
        }
        bw.write(nodo.getDato().replace("\n", " ").replace("\r", " "));
        bw.newLine();
        escribirPreOrdenRec(nodo.getIzquierdo(), bw);
        escribirPreOrdenRec(nodo.getDerecho(), bw);
    }

    public ArbolBinario<String> cargarArbol(String nombreArchivo) {
        File archivo = new File(carpetaDatos, nombreArchivo);
        if (!archivo.exists()) {
            registrarAdvertencia("Falta " + nombreArchivo + ": se cargo el arbol de decision por defecto.");
            ArbolBinario<String> defecto = crearArbolPorDefecto();
            guardarArbol(defecto, nombreArchivo);
            return defecto;
        }

        Lista<String> lineas = new ListaEnlazada<>();
        try (BufferedReader br = abrirLectura(archivo)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String limpia = linea.trim();
                if (!limpia.isEmpty()) {
                    lineas.agregar(limpia);
                }
            }
        } catch (IOException e) {
            registrarAdvertencia("Error al leer " + nombreArchivo + ": se uso arbol por defecto.");
            return crearArbolPorDefecto();
        }

        if (lineas.estaVacia()) {
            registrarAdvertencia("Archivo " + nombreArchivo + " vacio o danado: se uso arbol por defecto.");
            return crearArbolPorDefecto();
        }

        Cursor cursor = new Cursor();
        NodoArbol<String> raiz = reconstruirPreOrdenRec(lineas, cursor);
        if (raiz == null) {
            registrarAdvertencia("Estructura invalida en " + nombreArchivo + ": se uso arbol por defecto.");
            return crearArbolPorDefecto();
        }

        ArbolBinario<String> arbol = new ArbolBinario<>();
        arbol.setRaiz(raiz);
        return arbol;
    }

    private NodoArbol<String> reconstruirPreOrdenRec(Lista<String> lineas, Cursor cursor) {
        if (cursor.indice >= lineas.tamanio()) {
            return null;
        }
        String token = lineas.obtener(cursor.indice);
        cursor.indice++;
        if (MARCADOR_NULO.equals(token)) {
            return null;
        }
        NodoArbol<String> nodo = new NodoArbol<>(token);
        nodo.setIzquierdo(reconstruirPreOrdenRec(lineas, cursor));
        nodo.setDerecho(reconstruirPreOrdenRec(lineas, cursor));
        return nodo;
    }

    public ArbolBinario<String> crearArbolPorDefecto() {
        ArbolBinario<String> arbol = new ArbolBinario<>();
        NodoArbol<String> raiz = new NodoArbol<>("Un altar antiguo vibra ante ti. ¿Ofreces tu mana al cristal?");
        NodoArbol<String> izq = new NodoArbol<>("El cristal te bendice. ¿Prefieres poder arcano (SI) o sanacion (NO)?");
        NodoArbol<String> der = new NodoArbol<>("Una sombra susurra un trato. ¿Aceptas leer el sello prohibido?");

        izq.setIzquierdo(new NodoArbol<>("EFECTO:PUNTOS:35|El cristal amplifica tu grimorio (+35 pts)."));
        izq.setDerecho(new NodoArbol<>("EFECTO:CURAR:25|Una luz verde restaura tus heridas (+25 HP)."));
        der.setIzquierdo(new NodoArbol<>("EFECTO:TRAMPA:15|El sello drena tu energia (-15 HP), pero aprendes su secreto."));
        der.setDerecho(new NodoArbol<>("EFECTO:MANA:20|Rechazas la sombra con calma y recuperas concentracion (+20 Mana)."));

        raiz.setIzquierdo(izq);
        raiz.setDerecho(der);
        arbol.setRaiz(raiz);
        return arbol;
    }

    // ==================== 2. CORPUS DE MARKOV ====================

    public String cargarCorpus(String nombreArchivo) {
        File archivo = new File(carpetaDatos, nombreArchivo);
        if (!archivo.exists()) {
            registrarAdvertencia("Falta " + nombreArchivo + ": se cargo el corpus alquimico inicial.");
            String defecto = crearCorpusPorDefecto();
            guardarCorpus(defecto, nombreArchivo);
            return defecto;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = abrirLectura(archivo)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    sb.append(linea.trim()).append(" ");
                }
            }
        } catch (IOException e) {
            registrarAdvertencia("Error al leer " + nombreArchivo + ": se uso corpus por defecto.");
            return crearCorpusPorDefecto();
        }

        String texto = sb.toString().trim();
        if (texto.length() < 15) {
            registrarAdvertencia("Corpus demasiado corto en " + nombreArchivo + ": se uso corpus por defecto.");
            return crearCorpusPorDefecto();
        }
        return texto;
    }

    public void guardarCorpus(String corpus, String nombreArchivo) {
        File archivo = new File(carpetaDatos, nombreArchivo);
        crearBackup(archivo);
        try (BufferedWriter bw = abrirEscritura(archivo)) {
            bw.write(corpus);
            bw.newLine();
        } catch (IOException e) {
            registrarAdvertencia("Error al guardar corpus: " + e.getMessage());
        }
    }

    public String crearCorpusPorDefecto() {
        return "Vaelor el Ceniciento vigila las cámaras de obsidiana donde fluye el éter dorado. "
             + "Los alquimistas de Drakmoor forjaron runas de ignis, aqua, lux y umbra bajo la luna pálida. "
             + "Malakor despierta entre nieblas eternas mientras los cristales de azufre cantan en el abismo. "
             + "Quien cruza el puente de mercurio debe templar su grimorio con fuego astral y escarcha pura. "
             + "Zephira custodia el santuario del eclipse donde los espejos devoran el tiempo y el silencio arde.";
    }

    // ==================== 3. GRAFO DEL MAPA ====================

    public GrafoDirigido<String> cargarGrafo(String nombreArchivo) {
        File archivo = new File(carpetaDatos, nombreArchivo);
        if (!archivo.exists()) {
            registrarAdvertencia("Falta " + nombreArchivo + ": se cargo el mapa magico inicial.");
            GrafoDirigido<String> defecto = crearGrafoPorDefecto();
            guardarGrafo(defecto, nombreArchivo);
            return defecto;
        }

        GrafoDirigido<String> grafo = new GrafoDirigido<>();
        int numeroLinea = 0;
        try (BufferedReader br = abrirLectura(archivo)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                numeroLinea++;
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) continue;

                int corte1 = limpia.indexOf(';');
                int corte2 = corte1 < 0 ? -1 : limpia.indexOf(';', corte1 + 1);
                if (corte1 < 0 || corte2 < 0 || limpia.indexOf(';', corte2 + 1) >= 0) {
                    registrarAdvertencia("Linea danada en " + nombreArchivo + " (linea " + numeroLinea + "): formato invalido.");
                    continue;
                }
                String origen = limpia.substring(0, corte1).trim();
                String destino = limpia.substring(corte1 + 1, corte2).trim();
                try {
                    int peso = Integer.parseInt(limpia.substring(corte2 + 1).trim());
                    if (origen.isEmpty() || destino.isEmpty() || peso < 0) {
                        registrarAdvertencia("Linea danada en " + nombreArchivo + " (linea " + numeroLinea + "): datos invalidos.");
                        continue;
                    }
                    grafo.agregarArista(origen, destino, peso);
                } catch (NumberFormatException e) {
                    registrarAdvertencia("Linea danada en " + nombreArchivo + " (linea " + numeroLinea + "): peso no numerico.");
                }
            }
        } catch (IOException e) {
            registrarAdvertencia("Error al leer " + nombreArchivo + ": se uso mapa por defecto.");
            return crearGrafoPorDefecto();
        }

        if (grafo.cantidadVertices() == 0) {
            registrarAdvertencia("Mapa vacio tras leer " + nombreArchivo + ": se cargo mapa por defecto.");
            return crearGrafoPorDefecto();
        }
        return grafo;
    }

    public void guardarGrafo(GrafoDirigido<String> grafo, String nombreArchivo) {
        File archivo = new File(carpetaDatos, nombreArchivo);
        crearBackup(archivo);
        try (BufferedWriter bw = abrirEscritura(archivo)) {
            Lista<String> vertices = grafo.obtenerVertices();
            for (int i = 0; i < vertices.tamanio(); i++) {
                String origen = vertices.obtener(i);
                Lista<Arista<String>> ady = grafo.obtenerAdyacentes(origen);
                for (int j = 0; j < ady.tamanio(); j++) {
                    Arista<String> a = ady.obtener(j);
                    bw.write(origen + ";" + a.getDestino() + ";" + a.getPeso());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            registrarAdvertencia("Error al guardar grafo: " + e.getMessage());
        }
    }

    public GrafoDirigido<String> crearGrafoPorDefecto() {
        GrafoDirigido<String> g = new GrafoDirigido<>();
        g.agregarArista("Torre Inicial", "Bosque Umbral", 8);
        g.agregarArista("Torre Inicial", "Pantano Mercurio", 15);
        g.agregarArista("Bosque Umbral", "Cripta Ceniza", 10);
        g.agregarArista("Bosque Umbral", "Niebla Infinita", 6);
        g.agregarArista("Niebla Infinita", "Bosque Umbral", 6); // Ciclo intencional
        g.agregarArista("Niebla Infinita", "Torre Astral", 12);
        g.agregarArista("Pantano Mercurio", "Cripta Ceniza", 7);
        g.agregarArista("Pantano Mercurio", "Torre Astral", 14);
        g.agregarArista("Cripta Ceniza", "Santuario Eclipse", 11);
        g.agregarArista("Torre Astral", "Santuario Eclipse", 9);
        return g;
    }

    // ==================== 4. RANKING (ABB DE REGISTROS) ====================

    public ABB<RegistroRanking> cargarRanking(String nombreArchivo) {
        ABB<RegistroRanking> ranking = new ABB<>();
        File archivo = new File(carpetaDatos, nombreArchivo);
        if (!archivo.exists()) {
            registrarAdvertencia("Falta " + nombreArchivo + ": se uso un ranking inicial (solo en memoria).");
            ranking.insertar(new RegistroRanking("Maestro Vaelor", 250));
            ranking.insertar(new RegistroRanking("Aprendiz Lyra", 140));
            return ranking;
        }

        int numeroLinea = 0;
        try (BufferedReader br = abrirLectura(archivo)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                numeroLinea++;
                String limpia = linea.trim();
                if (limpia.isEmpty()) continue;

                int corte = limpia.indexOf(';');
                if (corte < 0 || limpia.indexOf(';', corte + 1) >= 0) {
                    registrarAdvertencia("Linea danada en " + nombreArchivo + " (linea " + numeroLinea + ").");
                    continue;
                }
                try {
                    int pts = Integer.parseInt(limpia.substring(corte + 1).trim());
                    ranking.insertar(new RegistroRanking(limpia.substring(0, corte).trim(), pts));
                } catch (IllegalArgumentException e) {
                    registrarAdvertencia("Registro invalido en " + nombreArchivo + " (linea " + numeroLinea + ").");
                }
            }
        } catch (IOException e) {
            registrarAdvertencia("Error al leer " + nombreArchivo + ": " + e.getMessage());
        }
        return ranking;
    }
}
