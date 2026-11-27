package grafos;

import arboles.ABB;
import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.Lista;
import estructuras.ListaEnlazada;

public class GrafoDirigido<T> {
    private final Lista<Vertice<T>> vertices;

    private static class NodoDistancia<T> implements Comparable<NodoDistancia<T>> {
        final T vertice;
        final int distancia;

        NodoDistancia(T vertice, int distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }

        @Override
        public int compareTo(NodoDistancia<T> otro) {
            int cmp = Integer.compare(this.distancia, otro.distancia);
            if (cmp != 0) return cmp;
            int cmpStr = this.vertice.toString().compareTo(otro.vertice.toString());
            if (cmpStr != 0) return cmpStr;
            return Integer.compare(this.vertice.hashCode(), otro.vertice.hashCode());
        }
    }

    private static class RegistroCamino<T> {
        final T vertice;
        int distancia;
        T predecesor;

        RegistroCamino(T vertice) {
            this.vertice = vertice;
            this.distancia = Integer.MAX_VALUE;
            this.predecesor = null;
        }
    }

    public GrafoDirigido() {
        this.vertices = new ListaEnlazada<>();
    }

    private Vertice<T> buscarVertice(T dato) {
        if (dato == null) return null;
        for (int i = 0; i < vertices.tamanio(); i++) {
            Vertice<T> v = vertices.obtener(i);
            if (v.getDato().equals(dato)) {
                return v;
            }
        }
        return null;
    }

    public void agregarVertice(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El vertice no puede ser nulo.");
        }
        if (buscarVertice(dato) == null) {
            vertices.agregar(new Vertice<>(dato));
        }
    }

    public void agregarArista(T origen, T destino, int peso) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Origen y destino no pueden ser nulos.");
        }
        agregarVertice(origen);
        agregarVertice(destino);
        Vertice<T> vOrigen = buscarVertice(origen);
        vOrigen.agregarArista(destino, peso);
    }

    public boolean contieneVertice(T dato) {
        return buscarVertice(dato) != null;
    }

    public int cantidadVertices() {
        return vertices.tamanio();
    }

    public Lista<T> obtenerVertices() {
        Lista<T> resultado = new ListaEnlazada<>();
        for (int i = 0; i < vertices.tamanio(); i++) {
            resultado.agregar(vertices.obtener(i).getDato());
        }
        return resultado;
    }

    public Lista<Arista<T>> obtenerAdyacentes(T origen) {
        Vertice<T> v = buscarVertice(origen);
        if (v == null) return new ListaEnlazada<>();
        return v.getAdyacentes();
    }

    public int obtenerPesoArista(T origen, T destino) {
        Vertice<T> v = buscarVertice(origen);
        if (v == null) return -1;
        Lista<Arista<T>> ady = v.getAdyacentes();
        for (int i = 0; i < ady.tamanio(); i++) {
            Arista<T> a = ady.obtener(i);
            if (a.getDestino().equals(destino)) {
                return a.getPeso();
            }
        }
        return -1;
    }

    // Recorrido en anchura (BFS) con Cola propia
    public Lista<T> bfs(T inicio) {
        Lista<T> visitados = new ListaEnlazada<>();
        if (buscarVertice(inicio) == null) return visitados;

        Cola<T> cola = new ColaEnlazada<>();
        visitados.agregar(inicio);
        cola.encolar(inicio);

        while (!cola.estaVacia()) {
            T actual = cola.desencolar();
            Lista<Arista<T>> ady = obtenerAdyacentes(actual);
            for (int i = 0; i < ady.tamanio(); i++) {
                T vecino = ady.obtener(i).getDestino();
                if (!visitados.contiene(vecino)) {
                    visitados.agregar(vecino);
                    cola.encolar(vecino);
                }
            }
        }
        return visitados;
    }

    // Recorrido en profundidad (DFS) recursivo
    public Lista<T> dfs(T inicio) {
        Lista<T> visitados = new ListaEnlazada<>();
        if (buscarVertice(inicio) == null) return visitados;
        dfsRec(inicio, visitados);
        return visitados;
    }

    private void dfsRec(T actual, Lista<T> visitados) {
        visitados.agregar(actual);
        Lista<Arista<T>> ady = obtenerAdyacentes(actual);
        for (int i = 0; i < ady.tamanio(); i++) {
            T vecino = ady.obtener(i).getDestino();
            if (!visitados.contiene(vecino)) {
                dfsRec(vecino, visitados);
            }
        }
    }

    // Camino minimo con Dijkstra usando ABB como estructura de prioridad
    public Lista<T> caminoMinimo(T origen, T destino) {
        Lista<T> camino = new ListaEnlazada<>();
        if (buscarVertice(origen) == null || buscarVertice(destino) == null) {
            return camino;
        }
        if (origen.equals(destino)) {
            camino.agregar(origen);
            return camino;
        }

        Lista<RegistroCamino<T>> registros = new ListaEnlazada<>();
        for (int i = 0; i < vertices.tamanio(); i++) {
            registros.agregar(new RegistroCamino<>(vertices.obtener(i).getDato()));
        }

        RegistroCamino<T> regOrigen = buscarRegistro(registros, origen);
        regOrigen.distancia = 0;

        ABB<NodoDistancia<T>> colaPrioridad = new ABB<>();
        colaPrioridad.insertar(new NodoDistancia<>(origen, 0));
        Lista<T> visitados = new ListaEnlazada<>();

        while (!colaPrioridad.estaVacio()) {
            NodoDistancia<T> actual = colaPrioridad.inOrden().obtener(0);
            colaPrioridad.eliminar(actual);

            if (visitados.contiene(actual.vertice)) continue;
            visitados.agregar(actual.vertice);

            if (actual.vertice.equals(destino)) break;

            Lista<Arista<T>> ady = obtenerAdyacentes(actual.vertice);
            for (int i = 0; i < ady.tamanio(); i++) {
                Arista<T> arista = ady.obtener(i);
                T vecino = arista.getDestino();
                if (!visitados.contiene(vecino)) {
                    int nuevaDist = actual.distancia + arista.getPeso();
                    RegistroCamino<T> regVecino = buscarRegistro(registros, vecino);
                    if (nuevaDist < regVecino.distancia) {
                        regVecino.distancia = nuevaDist;
                        regVecino.predecesor = actual.vertice;
                        colaPrioridad.insertar(new NodoDistancia<>(vecino, nuevaDist));
                    }
                }
            }
        }

        RegistroCamino<T> regDestino = buscarRegistro(registros, destino);
        if (regDestino.distancia == Integer.MAX_VALUE) {
            return camino;
        }

        T paso = destino;
        while (paso != null) {
            camino.insertar(0, paso);
            paso = buscarRegistro(registros, paso).predecesor;
        }
        return camino;
    }

    public int calcularCostoCamino(Lista<T> camino) {
        if (camino == null || camino.tamanio() < 2) return 0;
        int total = 0;
        for (int i = 0; i < camino.tamanio() - 1; i++) {
            int peso = obtenerPesoArista(camino.obtener(i), camino.obtener(i + 1));
            if (peso < 0) return -1;
            total += peso;
        }
        return total;
    }

    private RegistroCamino<T> buscarRegistro(Lista<RegistroCamino<T>> registros, T dato) {
        for (int i = 0; i < registros.tamanio(); i++) {
            RegistroCamino<T> r = registros.obtener(i);
            if (r.vertice.equals(dato)) return r;
        }
        return null;
    }

    // Deteccion de ciclos en grafo dirigido (DFS con conjunto de recursion activa)
    public boolean tieneCiclos() {
        Lista<T> visitados = new ListaEnlazada<>();
        Lista<T> enRecursion = new ListaEnlazada<>();

        for (int i = 0; i < vertices.tamanio(); i++) {
            T v = vertices.obtener(i).getDato();
            if (!visitados.contiene(v)) {
                if (detectarCicloRec(v, visitados, enRecursion)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean detectarCicloRec(T actual, Lista<T> visitados, Lista<T> enRecursion) {
        visitados.agregar(actual);
        enRecursion.agregar(actual);

        Lista<Arista<T>> ady = obtenerAdyacentes(actual);
        for (int i = 0; i < ady.tamanio(); i++) {
            T vecino = ady.obtener(i).getDestino();
            if (enRecursion.contiene(vecino)) {
                return true;
            }
            if (!visitados.contiene(vecino)) {
                if (detectarCicloRec(vecino, visitados, enRecursion)) {
                    return true;
                }
            }
        }

        enRecursion.quitar(actual);
        return false;
    }

    // Indica si un vertice especifico puede volver a si mismo (zona de niebla infinita)
    public boolean perteneceACiclo(T inicio) {
        if (buscarVertice(inicio) == null) return false;
        Lista<Arista<T>> ady = obtenerAdyacentes(inicio);
        for (int i = 0; i < ady.tamanio(); i++) {
            Lista<T> alcanzables = bfs(ady.obtener(i).getDestino());
            if (alcanzables.contiene(inicio)) {
                return true;
            }
        }
        return false;
    }
}