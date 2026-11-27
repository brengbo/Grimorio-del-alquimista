package juego.reglas;

import arboles.ABB;
import estructuras.Lista;
import persistencia.GestorPersistencia;
import persistencia.RegistroRanking;

/**
 * Datos que viven mientras la aplicación está abierta y se comparten entre escenas:
 * la carpeta de datos y el ranking (un ABB). El ranking se lee una vez de datos/ranking.txt
 * y las partidas nuevas se suman en memoria; el puntaje no se escribe en ningún archivo.
 */
public class Sesion {

    // Atributos
    private final String carpetaDatos;
    private final ABB<RegistroRanking> ranking;
    private final Lista<String> advertencias;

    // Constructor
    public Sesion(String carpetaDatos) {
        if (carpetaDatos == null || carpetaDatos.trim().isEmpty()) {
            throw new IllegalArgumentException("La carpeta de datos no puede estar vacía.");
        }
        this.carpetaDatos = carpetaDatos.trim();
        GestorPersistencia gestor = new GestorPersistencia(this.carpetaDatos);
        // Revisión inicial de todos los archivos: los problemas quedan como advertencias
        gestor.cargarGrafo(EstadoPartida.ARCHIVO_GRAFO);
        gestor.cargarArbol(EstadoPartida.ARCHIVO_ARBOL);
        gestor.cargarCorpus(EstadoPartida.ARCHIVO_CORPUS);
        this.ranking = gestor.cargarRanking(EstadoPartida.ARCHIVO_RANKING);
        this.advertencias = gestor.obtenerAdvertencias();
    }

    // Consultas
    public String getCarpetaDatos() {
        return carpetaDatos;
    }

    public ABB<RegistroRanking> getRanking() {
        return ranking;
    }

    public Lista<String> getAdvertencias() {
        return advertencias;
    }
}
