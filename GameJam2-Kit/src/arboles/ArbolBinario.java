package arboles;

import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.Lista;
import estructuras.ListaEnlazada;

public class ArbolBinario<T> {
    protected NodoArbol<T> raiz;

    public ArbolBinario() {
        this.raiz = null;
    }

    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public void setRaiz(NodoArbol<T> raiz) {
        this.raiz = raiz;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    // Insercion recursiva por rama de menor altura para mantenerlo equilibrado
    public void insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("No se puede insertar un dato nulo.");
        }
        raiz = insertarRec(raiz, dato);
    }

    private NodoArbol<T> insertarRec(NodoArbol<T> actual, T dato) {
        if (actual == null) {
            return new NodoArbol<>(dato);
        }
        if (alturaRec(actual.getIzquierdo()) <= alturaRec(actual.getDerecho())) {
            actual.setIzquierdo(insertarRec(actual.getIzquierdo(), dato));
        } else {
            actual.setDerecho(insertarRec(actual.getDerecho(), dato));
        }
        return actual;
    }

    public boolean buscar(T dato) {
        if (dato == null) return false;
        return buscarRec(raiz, dato);
    }

    private boolean buscarRec(NodoArbol<T> actual, T dato) {
        if (actual == null) {
            return false;
        }
        if (actual.getDato().equals(dato)) {
            return true;
        }
        return buscarRec(actual.getIzquierdo(), dato) || buscarRec(actual.getDerecho(), dato);
    }

    public int altura() {
        return alturaRec(raiz);
    }

    private int alturaRec(NodoArbol<T> actual) {
        if (actual == null) {
            return 0;
        }
        int altIzq = alturaRec(actual.getIzquierdo());
        int altDer = alturaRec(actual.getDerecho());
        return 1 + Math.max(altIzq, altDer);
    }

    public int cantidadNodos() {
        return cantidadNodosRec(raiz);
    }

    private int cantidadNodosRec(NodoArbol<T> actual) {
        if (actual == null) {
            return 0;
        }
        return 1 + cantidadNodosRec(actual.getIzquierdo()) + cantidadNodosRec(actual.getDerecho());
    }

    public int cantidadHojas() {
        return cantidadHojasRec(raiz);
    }

    private int cantidadHojasRec(NodoArbol<T> actual) {
        if (actual == null) {
            return 0;
        }
        if (actual.esHoja()) {
            return 1;
        }
        return cantidadHojasRec(actual.getIzquierdo()) + cantidadHojasRec(actual.getDerecho());
    }

    public Lista<T> preOrden() {
        Lista<T> resultado = new ListaEnlazada<>();
        preOrdenRec(raiz, resultado);
        return resultado;
    }

    private void preOrdenRec(NodoArbol<T> actual, Lista<T> resultado) {
        if (actual == null) return;
        resultado.agregar(actual.getDato());
        preOrdenRec(actual.getIzquierdo(), resultado);
        preOrdenRec(actual.getDerecho(), resultado);
    }

    public Lista<T> inOrden() {
        Lista<T> resultado = new ListaEnlazada<>();
        inOrdenRec(raiz, resultado);
        return resultado;
    }

    private void inOrdenRec(NodoArbol<T> actual, Lista<T> resultado) {
        if (actual == null) return;
        inOrdenRec(actual.getIzquierdo(), resultado);
        resultado.agregar(actual.getDato());
        inOrdenRec(actual.getDerecho(), resultado);
    }

    public Lista<T> postOrden() {
        Lista<T> resultado = new ListaEnlazada<>();
        postOrdenRec(raiz, resultado);
        return resultado;
    }

    private void postOrdenRec(NodoArbol<T> actual, Lista<T> resultado) {
        if (actual == null) return;
        postOrdenRec(actual.getIzquierdo(), resultado);
        postOrdenRec(actual.getDerecho(), resultado);
        resultado.agregar(actual.getDato());
    }

    public Lista<T> porNiveles() {
        Lista<T> resultado = new ListaEnlazada<>();
        if (raiz == null) return resultado;

        Cola<NodoArbol<T>> cola = new ColaEnlazada<>();
        cola.encolar(raiz);
        while (!cola.estaVacia()) {
            NodoArbol<T> actual = cola.desencolar();
            resultado.agregar(actual.getDato());
            if (actual.getIzquierdo() != null) cola.encolar(actual.getIzquierdo());
            if (actual.getDerecho() != null) cola.encolar(actual.getDerecho());
        }
        return resultado;
    }
}