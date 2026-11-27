package pruebas;

import arboles.ABB;
import arboles.ArbolBinario;
import arboles.NodoArbol;
import estructuras.Cola;
import estructuras.ColaEnlazada;
import estructuras.Lista;
import estructuras.Pila;
import estructuras.PilaEnlazada;
import grafos.GrafoDirigido;
import markov.ModeloMarkov;
import persistencia.GestorPersistencia;
import tokens.Trie;

public class PruebaEstructuras {
    private static int aprobadas = 0;
    private static int fallidas = 0;

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            aprobadas++;
            System.out.println("[OK]    " + nombre);
        } else {
            fallidas++;
            System.out.println("[FALLO] " + nombre);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== BATERIA DE PRUEBAS DE ESTRUCTURAS ===");

        // 1. Arbol binario vacio
        ArbolBinario<Integer> arbolVacio = new ArbolBinario<>();
        verificar("1. Arbol vacio (altura=0, nodos=0, hojas=0, recorridos vacios)",
                arbolVacio.estaVacio()
                && arbolVacio.altura() == 0
                && arbolVacio.cantidadNodos() == 0
                && arbolVacio.cantidadHojas() == 0
                && arbolVacio.preOrden().estaVacia()
                && arbolVacio.porNiveles().estaVacia());

        // 2. Arbol binario de un solo nodo
        ArbolBinario<Integer> arbolUno = new ArbolBinario<>();
        arbolUno.insertar(42);
        verificar("2. Arbol de un nodo (altura=1, nodos=1, hojas=1, buscar=true)",
                arbolUno.altura() == 1
                && arbolUno.cantidadNodos() == 1
                && arbolUno.cantidadHojas() == 1
                && arbolUno.buscar(42)
                && !arbolUno.buscar(99));

        // 3. Cuatro recorridos de ArbolBinario devolviendo Lista propia
        ArbolBinario<String> ab = new ArbolBinario<>();
        NodoArbol<String> r = new NodoArbol<>("A");
        r.setIzquierdo(new NodoArbol<>("B"));
        r.setDerecho(new NodoArbol<>("C"));
        ab.setRaiz(r);
        verificar("3. Cuatro recorridos (pre, in, post, niveles) devuelven Lista",
                ab.preOrden().obtener(0).equals("A")
                && ab.inOrden().obtener(0).equals("B")
                && ab.postOrden().obtener(2).equals("A")
                && ab.porNiveles().obtener(2).equals("C"));

        // 4. ABB insercion y busqueda
        ABB<Integer> abb = new ABB<>();
        abb.insertar(50);
        abb.insertar(30);
        abb.insertar(70);
        abb.insertar(20);
        abb.insertar(40);
        abb.insertar(60);
        abb.insertar(80);
        verificar("4. ABB insercion y busqueda (existente e inexistente)",
                abb.cantidadNodos() == 7 && abb.buscar(40) && !abb.buscar(999));

        // 5. ABB recorrido in-orden iterativo con Pila propia
        Lista<Integer> inIter = abb.inOrdenIterativo();
        verificar("5. ABB in-orden iterativo con Pila mantiene orden ascendente",
                inIter.tamanio() == 7
                && inIter.obtener(0) == 20
                && inIter.obtener(3) == 50
                && inIter.obtener(6) == 80);

        // 6. ABB eliminacion de hoja
        abb.eliminar(20);
        verificar("6. ABB eliminacion de hoja (20)",
                !abb.buscar(20) && abb.cantidadNodos() == 6);

        // 7. ABB eliminacion de nodo con un hijo
        abb.eliminar(30);
        verificar("7. ABB eliminacion de nodo con un hijo (30)",
                !abb.buscar(30) && abb.buscar(40) && abb.cantidadNodos() == 5);

        // 8. ABB eliminacion de nodo con dos hijos (raiz 50)
        abb.eliminar(50);
        Lista<Integer> trasBorrar = abb.inOrdenIterativo();
        verificar("8. ABB eliminacion de nodo con dos hijos (50) preserva orden",
                !abb.buscar(50) && trasBorrar.tamanio() == 4
                && trasBorrar.obtener(0) == 40 && trasBorrar.obtener(1) == 60);

        // 9. Grafo sin aristas
        GrafoDirigido<String> grafoAislado = new GrafoDirigido<>();
        grafoAislado.agregarVertice("N1");
        grafoAislado.agregarVertice("N2");
        verificar("9. Grafo sin aristas (BFS/DFS solo origen, sin ciclos)",
                grafoAislado.bfs("N1").tamanio() == 1
                && grafoAislado.dfs("N1").tamanio() == 1
                && !grafoAislado.tieneCiclos());

        // 10. Grafo camino inexistente con Dijkstra
        verificar("10. Grafo camino inexistente devuelve lista vacia",
                grafoAislado.caminoMinimo("N1", "N2").estaVacia());

        // 11. Grafo Dijkstra elige camino mas barato sobre el mas corto en saltos
        GrafoDirigido<String> g = new GrafoDirigido<>();
        g.agregarArista("A", "C", 20);
        g.agregarArista("A", "B", 4);
        g.agregarArista("B", "C", 5);
        Lista<String> min = g.caminoMinimo("A", "C");
        verificar("11. Grafo Dijkstra elige ruta minima (A->B->C costo 9 vs 20)",
                min.tamanio() == 3
                && min.obtener(1).equals("B")
                && g.calcularCostoCamino(min) == 9);

        // 12. Grafo deteccion de ciclos
        g.agregarArista("C", "A", 3);
        verificar("12. Grafo deteccion de ciclos en grafo dirigido",
                g.tieneCiclos() && g.perteneceACiclo("A"));

        // 13. Markov estado sin sucesores (control de calidad no vacio)
        ModeloMarkov mk = new ModeloMarkov(3);
        mk.entrenar("abracadabra magica");
        String genForzado = mk.generarDesde("zzz", 25);
        verificar("13. Markov sin sucesores aplica respaldo y no devuelve vacio",
                genForzado != null && !genForzado.isEmpty() && mk.getContadorRespaldos() > 0);

        // 14. Markov parametrizable con k=1..4
        ModeloMarkov mk1 = new ModeloMarkov(1);
        ModeloMarkov mk4 = new ModeloMarkov(4);
        String textoPrueba = "Alquimistas de Drakmoor forjan runas de fuego y escarcha en la torre.";
        mk1.entrenar(textoPrueba);
        mk4.entrenar(textoPrueba);
        verificar("14. Markov parametrizable genera salidas validas para k=1 y k=4",
                mk1.generar(30).length() > 0 && mk4.generar(30).length() > 0);

        // 15. Trie sin coincidencias
        Trie trie = new Trie();
        trie.insertar("ignis");
        trie.insertar("ignismax");
        trie.insertar("aqua");
        verificar("15. Trie sin coincidencias retorna false y tokenizacion vacia",
                !trie.buscarExacto("fuego")
                && !trie.buscarPorPrefijo("xyz")
                && trie.tokenizarMasLargo("xyz123").estaVacia());

        // 16. Trie coincidencia mas larga (Longest Match)
        Lista<String> toks = trie.tokenizarMasLargo("ignismaxaqua");
        verificar("16. Trie tokenizacion por coincidencia mas larga (ignismax + aqua)",
                toks.tamanio() == 2
                && toks.obtener(0).equals("ignismax")
                && toks.obtener(1).equals("aqua"));

        // 17. Pila (LIFO) y Cola (FIFO) propias
        Pila<String> pila = new PilaEnlazada<>();
        pila.apilar("uno");
        pila.apilar("dos");
        Cola<String> cola = new ColaEnlazada<>();
        cola.encolar("primero");
        cola.encolar("segundo");
        verificar("17. Pila LIFO y Cola FIFO funcionan correctamente",
                pila.desapilar().equals("dos") && cola.desencolar().equals("primero"));

        // 18. Persistencia: guardar y reconstruir arbol desde archivo
        GestorPersistencia gp = new GestorPersistencia("datos_test_tmp");
        ArbolBinario<String> orig = gp.crearArbolPorDefecto();
        gp.guardarArbol(orig, "test_arbol.txt");
        ArbolBinario<String> rec = gp.cargarArbol("test_arbol.txt");
        verificar("18. Persistencia reconstruye arbol identico en nodos y hojas",
                orig.cantidadNodos() == rec.cantidadNodos()
                && orig.cantidadHojas() == rec.cantidadHojas()
                && orig.preOrden().obtener(0).equals(rec.preOrden().obtener(0)));

        System.out.println("-----------------------------------------");
        System.out.println("RESULTADO: " + aprobadas + " aprobadas, " + fallidas + " fallidas.");
        if (fallidas > 0) {
            System.exit(1);
        }
    }
}