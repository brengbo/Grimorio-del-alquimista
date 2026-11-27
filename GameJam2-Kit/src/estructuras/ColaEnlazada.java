package estructuras;

/**
 * Cola (FIFO) con nodos enlazados y referencias al frente y al final.
 */
public class ColaEnlazada<T> implements Cola<T> {

    // Nodo interno
    private static class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    // Atributos
    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamanio;

    // Operaciones
    @Override
    public void encolar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se permiten nulos en la Cola.");
        }
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (frente == null) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamanio++;
    }

    @Override
    public T desencolar() {
        if (frente == null) {
            throw new IllegalStateException("La cola está vacía.");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    @Override
    public T frente() {
        if (frente == null) {
            throw new IllegalStateException("La cola está vacía.");
        }
        return frente.dato;
    }

    // Consultas
    @Override
    public boolean estaVacia() {
        return tamanio == 0;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public void vaciar() {
        frente = null;
        fin = null;
        tamanio = 0;
    }
}
