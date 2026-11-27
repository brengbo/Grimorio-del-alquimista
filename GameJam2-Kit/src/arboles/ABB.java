package arboles;

import estructuras.Lista;
import estructuras.ListaEnlazada;
import estructuras.Pila;
import estructuras.PilaEnlazada;

public class ABB<T extends Comparable<T>> extends ArbolBinario<T> {

    @Override
    public void insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("No se puede insertar un dato nulo en el ABB.");
        }
        raiz = insertarABBRec(raiz, dato);
    }

    private NodoArbol<T> insertarABBRec(NodoArbol<T> actual, T dato) {
        if (actual == null) {
            return new NodoArbol<>(dato);
        }
        int cmp = dato.compareTo(actual.getDato());
        if (cmp < 0) {
            actual.setIzquierdo(insertarABBRec(actual.getIzquierdo(), dato));
        } else if (cmp > 0) {
            actual.setDerecho(insertarABBRec(actual.getDerecho(), dato));
        }
        // Politica para repetidos: se ignoran duplicados exactos (documentar en el informe)
        return actual;
    }

    public T buscarElemento(T clave) {
        if (clave == null) return null;
        return buscarElementoRec(raiz, clave);
    }

    private T buscarElementoRec(NodoArbol<T> actual, T clave) {
        if (actual == null) return null;
        int cmp = clave.compareTo(actual.getDato());
        if (cmp == 0) return actual.getDato();
        if (cmp < 0) return buscarElementoRec(actual.getIzquierdo(), clave);
        return buscarElementoRec(actual.getDerecho(), clave);
    }

    @Override
    public boolean buscar(T dato) {
        return buscarElemento(dato) != null;
    }

    public void eliminar(T dato) {
        if (dato == null) return;
        raiz = eliminarRec(raiz, dato);
    }

    private NodoArbol<T> eliminarRec(NodoArbol<T> actual, T dato) {
        if (actual == null) return null;

        int cmp = dato.compareTo(actual.getDato());
        if (cmp < 0) {
            actual.setIzquierdo(eliminarRec(actual.getIzquierdo(), dato));
        } else if (cmp > 0) {
            actual.setDerecho(eliminarRec(actual.getDerecho(), dato));
        } else {
            // Caso 1 y 2: cero o un hijo
            if (actual.getIzquierdo() == null) return actual.getDerecho();
            if (actual.getDerecho() == null) return actual.getIzquierdo();
            // Caso 3: dos hijos -> reemplazo por el minimo del subarbol derecho
            T sucesor = encontrarMinimo(actual.getDerecho());
            actual.setDato(sucesor);
            actual.setDerecho(eliminarRec(actual.getDerecho(), sucesor));
        }
        return actual;
    }

    private T encontrarMinimo(NodoArbol<T> nodo) {
        while (nodo.getIzquierdo() != null) {
            nodo = nodo.getIzquierdo();
        }
        return nodo.getDato();
    }

    // Recorrido in-orden iterativo usando Pila propia
    public Lista<T> inOrdenIterativo() {
        Lista<T> resultado = new ListaEnlazada<>();
        Pila<NodoArbol<T>> pila = new PilaEnlazada<>();
        NodoArbol<T> actual = raiz;

        while (actual != null || !pila.estaVacia()) {
            while (actual != null) {
                pila.apilar(actual);
                actual = actual.getIzquierdo();
            }
            actual = pila.desapilar();
            resultado.agregar(actual.getDato());
            actual = actual.getDerecho();
        }
        return resultado;
    }
}