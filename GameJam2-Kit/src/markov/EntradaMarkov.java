package markov;

import estructuras.Lista;
import estructuras.ListaEnlazada;

public class EntradaMarkov implements Comparable<EntradaMarkov> {
    private final String estado;
    private final Lista<String> sucesores;

    public EntradaMarkov(String estado) {
        if (estado == null || estado.isEmpty()) {
            throw new IllegalArgumentException("El estado de Markov no puede ser nulo ni vacio.");
        }
        this.estado = estado;
        this.sucesores = new ListaEnlazada<>();
    }

    public String getEstado() {
        return estado;
    }

    public Lista<String> getSucesores() {
        return sucesores;
    }

    public void agregarSucesor(String sucesor) {
        if (sucesor != null && !sucesor.isEmpty()) {
            sucesores.agregar(sucesor);
        }
    }

    @Override
    public int compareTo(EntradaMarkov otra) {
        return this.estado.compareTo(otra.estado);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EntradaMarkov)) return false;
        EntradaMarkov that = (EntradaMarkov) o;
        return this.estado.equals(that.estado);
    }

    @Override
    public int hashCode() {
        return estado.hashCode();
    }
}