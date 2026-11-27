package grafos;

public class Arista<T> {
    private final T destino;
    private final int peso;

    public Arista(T destino, int peso) {
        if (destino == null) {
            throw new IllegalArgumentException("El destino de la arista no puede ser nulo.");
        }
        if (peso < 0) {
            throw new IllegalArgumentException("El peso de la arista no puede ser negativo.");
        }
        this.destino = destino;
        this.peso = peso;
    }

    public T getDestino() {
        return destino;
    }

    public int getPeso() {
        return peso;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Arista<?>)) return false;
        Arista<?> otra = (Arista<?>) o;
        return peso == otra.peso && destino.equals(otra.destino);
    }

    @Override
    public int hashCode() {
        return 31 * destino.hashCode() + peso;
    }
}