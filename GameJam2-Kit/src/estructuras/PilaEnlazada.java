package estructuras;

/**
 * Pila (LIFO) con nodos enlazados: el tope es el primer nodo.
 */
public class PilaEnlazada<T> implements Pila<T> {

    // Nodo interno
    private static class Nodo<T> {
        private final T dato;
        private final Nodo<T> debajo;

        private Nodo(T dato, Nodo<T> debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    // Atributos
    private Nodo<T> tope;
    private int tamanio;

    // Operaciones
    @Override
    public void apilar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se permiten nulos en la Pila.");
        }
        tope = new Nodo<>(elemento, tope);
        tamanio++;
    }

    @Override
    public T desapilar() {
        if (tope == null) {
            throw new IllegalStateException("La pila está vacía.");
        }
        T dato = tope.dato;
        tope = tope.debajo;
        tamanio--;
        return dato;
    }

    @Override
    public T tope() {
        if (tope == null) {
            throw new IllegalStateException("La pila está vacía.");
        }
        return tope.dato;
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
        tope = null;
        tamanio = 0;
    }
}
