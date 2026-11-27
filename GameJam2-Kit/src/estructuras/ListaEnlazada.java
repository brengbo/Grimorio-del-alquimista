package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista simplemente enlazada con referencia a la cola.
 * agregar() es O(1); obtener(), insertar() y eliminar() recorren desde la cabeza.
 * Rechaza elementos nulos para evitar estados ambiguos en los recorridos.
 */
public class ListaEnlazada<T> extends ListaBase<T> {

    // Nodo interno
    private static class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    // Atributos
    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamanio;

    // Altas
    @Override
    public void agregar(T elemento) {
        validarElemento(elemento);
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            cola.siguiente = nuevo;
        }
        cola = nuevo;
        tamanio++;
    }

    @Override
    public void insertar(int indice, T elemento) {
        if (indice < 0 || indice > tamanio) {
            throw new IndexOutOfBoundsException("índice " + indice + ", tamaño " + tamanio);
        }
        validarElemento(elemento);
        if (indice == tamanio) {
            agregar(elemento);
            return;
        }
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (indice == 0) {
            nuevo.siguiente = cabeza;
            cabeza = nuevo;
        } else {
            Nodo<T> anterior = nodoEn(indice - 1);
            nuevo.siguiente = anterior.siguiente;
            anterior.siguiente = nuevo;
        }
        tamanio++;
    }

    // Consultas
    @Override
    public T obtener(int indice) {
        validarIndice(indice);
        return nodoEn(indice).dato;
    }

    @Override
    public int indiceDe(T elemento) {
        int posicion = 0;
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            if (actual.dato.equals(elemento)) {
                return posicion;
            }
            posicion++;
        }
        return -1;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    // Bajas
    @Override
    public T eliminar(int indice) {
        validarIndice(indice);
        Nodo<T> quitado;
        if (indice == 0) {
            quitado = cabeza;
            cabeza = cabeza.siguiente;
            if (cabeza == null) {
                cola = null;
            }
        } else {
            Nodo<T> anterior = nodoEn(indice - 1);
            quitado = anterior.siguiente;
            anterior.siguiente = quitado.siguiente;
            if (quitado == cola) {
                cola = anterior;
            }
        }
        tamanio--;
        return quitado.dato;
    }

    @Override
    public void vaciar() {
        cabeza = null;
        cola = null;
        tamanio = 0;
    }

    // Recorrido con for-each en O(n) (la versión de ListaBase sería O(n^2))
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cabeza;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }

    // Auxiliares
    private Nodo<T> nodoEn(int indice) {
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual;
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("índice " + indice + ", tamaño " + tamanio);
        }
    }

    private void validarElemento(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se permiten elementos nulos en la Lista.");
        }
    }
}
