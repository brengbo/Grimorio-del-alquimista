package tokens;

import estructuras.Lista;
import estructuras.ListaEnlazada;

public class NodoTrie {
    private final char caracter;
    private boolean finDePalabra;
    private final Lista<NodoTrie> hijos;

    public NodoTrie(char caracter) {
        this.caracter = caracter;
        this.finDePalabra = false;
        this.hijos = new ListaEnlazada<>();
    }

    public char getCaracter() {
        return caracter;
    }

    public boolean esFinDePalabra() {
        return finDePalabra;
    }

    public void setFinDePalabra(boolean finDePalabra) {
        this.finDePalabra = finDePalabra;
    }

    public Lista<NodoTrie> getHijos() {
        return hijos;
    }

    public NodoTrie buscarHijo(char c) {
        for (int i = 0; i < hijos.tamanio(); i++) {
            NodoTrie hijo = hijos.obtener(i);
            if (hijo.getCaracter() == c) {
                return hijo;
            }
        }
        return null;
    }

    public NodoTrie agregarHijo(char c) {
        NodoTrie existente = buscarHijo(c);
        if (existente != null) return existente;
        NodoTrie nuevo = new NodoTrie(c);
        hijos.agregar(nuevo);
        return nuevo;
    }
}