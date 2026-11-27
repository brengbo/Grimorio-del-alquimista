package tokens;

import estructuras.Lista;
import estructuras.ListaEnlazada;

public class Trie {
    private final NodoTrie raiz;

    public Trie() {
        this.raiz = new NodoTrie('\0');
    }

    public void insertar(String palabra) {
        if (palabra == null || palabra.isEmpty()) {
            throw new IllegalArgumentException("La palabra no puede estar vacia.");
        }
        String limpia = palabra.toLowerCase();
        NodoTrie actual = raiz;
        for (int i = 0; i < limpia.length(); i++) {
            actual = actual.agregarHijo(limpia.charAt(i));
        }
        actual.setFinDePalabra(true);
    }

    public boolean buscarExacto(String palabra) {
        if (palabra == null || palabra.isEmpty()) return false;
        NodoTrie nodo = navegar(palabra.toLowerCase());
        return nodo != null && nodo.esFinDePalabra();
    }

    public boolean buscarPorPrefijo(String prefijo) {
        if (prefijo == null || prefijo.isEmpty()) return false;
        return navegar(prefijo.toLowerCase()) != null;
    }

    private NodoTrie navegar(String texto) {
        NodoTrie actual = raiz;
        for (int i = 0; i < texto.length(); i++) {
            actual = actual.buscarHijo(texto.charAt(i));
            if (actual == null) return null;
        }
        return actual;
    }

    // Tokenizacion greedy por coincidencia mas larga (Longest Match)
    public Lista<String> tokenizarMasLargo(String entrada) {
        Lista<String> tokens = new ListaEnlazada<>();
        if (entrada == null || entrada.isEmpty()) return tokens;

        String texto = entrada.toLowerCase().replace(" ", "");
        int i = 0;
        while (i < texto.length()) {
            NodoTrie actual = raiz;
            int ultimoFinValido = -1;
            int j = i;

            while (j < texto.length()) {
                actual = actual.buscarHijo(texto.charAt(j));
                if (actual == null) break;
                if (actual.esFinDePalabra()) {
                    ultimoFinValido = j;
                }
                j++;
            }

            if (ultimoFinValido != -1) {
                tokens.agregar(texto.substring(i, ultimoFinValido + 1));
                i = ultimoFinValido + 1;
            } else {
                // Caracter no reconocido: se descarta y avanza 1
                i++;
            }
        }
        return tokens;
    }
}