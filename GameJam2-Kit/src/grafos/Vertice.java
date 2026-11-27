package grafos;

import estructuras.Lista;
import estructuras.ListaEnlazada;

public class Vertice<T> {
    private final T dato;
    private final Lista<Arista<T>> adyacentes;

    public Vertice(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El dato del vertice no puede ser nulo.");
        }
        this.dato = dato;
        this.adyacentes = new ListaEnlazada<>();
    }

    public T getDato() {
        return dato;
    }

    public Lista<Arista<T>> getAdyacentes() {
        return adyacentes;
    }

    public void agregarArista(T destino, int peso) {
        for (int i = 0; i < adyacentes.tamanio(); i++) {
            Arista<T> existente = adyacentes.obtener(i);
            if (existente.getDestino().equals(destino)) {
                adyacentes.quitar(existente);
                break;
            }
        }
        adyacentes.agregar(new Arista<>(destino, peso));
    }
}